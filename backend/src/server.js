import express from 'express'; import pg from 'pg'; import bcrypt from 'bcryptjs'; import jwt from 'jsonwebtoken'; import crypto from 'crypto'; import fs from 'fs'; import extra from './extra.js';
const { DATABASE_URL, JWT_SECRET, ADMIN_EMAIL, ADMIN_PASSWORD, ADMIN_CODE } = process.env;
if (!DATABASE_URL || !JWT_SECRET) throw new Error('Set DATABASE_URL and JWT_SECRET');
const adminEmail = (ADMIN_EMAIL || '').trim().toLowerCase();
const db = new pg.Pool({ connectionString: DATABASE_URL, max: 5, idleTimeoutMillis: 30000, connectionTimeoutMillis: 10000, query_timeout: 20000, keepAlive: true });
db.on('error', e => console.error('pool error:', e.message)); // idle connections can be dropped by Neon when it sleeps
const app = express(); app.set('trust proxy', 1); app.use(express.json());
const deleted = new Set(); // ids of deleted accounts: their old tokens stop working at once
const audit = (c, actor, action, detail) => c.query('INSERT INTO audit_log(actor,action,detail) VALUES($1,$2,$3)', [actor, action, detail]);
const err = (status, message) => Object.assign(new Error(message), { status });
const wrap = f => (q, s) => f(q, s).catch(e => { if (!e.status) console.error('request error:', q.method, q.path, e.message); s.status(e.status || 500).json({ error: e.status ? e.message : 'server error' }); });
// role 'admin' also requires the second step (mfa) to have been completed; a "pre" token (after password only) is never accepted here
const auth = (role) => (q, s, n) => { try { q.user = jwt.verify((q.headers.authorization || '').slice(7), JWT_SECRET);
  if (q.user.pre || deleted.has(q.user.id)) return s.sendStatus(401);
  if (role && (q.user.role !== role || !q.user.mfa)) return s.sendStatus(403); n(); } catch { s.sendStatus(401); } };
const tx = async fn => { const c = await db.connect(); try { await c.query('BEGIN'); const r = await fn(c); await c.query('COMMIT'); return r; }
  catch (e) { await c.query('ROLLBACK'); throw e; } finally { c.release(); } };
const token = (u, mfa) => jwt.sign({ id: u.id, role: u.role, mfa: !!mfa }, JWT_SECRET, { expiresIn: u.role === 'admin' ? '12h' : '30d' });
const sha = t => crypto.createHash('sha256').update(String(t)).digest();
const safeEq = (a, b) => crypto.timingSafeEqual(sha(a), sha(b));
const hits = new Map(); // in-memory rate limit (single instance); use Redis if you scale out
const limit = (key, max, ms) => { const now = Date.now(), a = (hits.get(key) || []).filter(t => now - t < ms); if (a.length >= max) throw err(429, 'too many attempts, try later'); a.push(now); hits.set(key, a); };

// Phone numbers are compared by their last 9 digits, so 0555..., +966555... and 00966555... count as the same number.
const normPhone = v => { const p = String(v || '').replace(/[\s\-().]/g, ''); return /^(\+|00)?\d{8,15}$/.test(p) ? p.replace(/^00/, '+') : ''; };
const phoneKey = v => String(v || '').replace(/\D/g, '').slice(-9);
const normDev = v => { const d = String(v || '').trim(); return /^[A-Za-z0-9_-]{8,64}$/.test(d) ? d : ''; };
const PHONE_KEY_SQL = "right(regexp_replace(phone,'[^0-9]','','g'),9)";
app.post('/auth/register', wrap(async (q, s) => { limit('reg:' + q.ip, 10, 36e5); const email = String(q.body.email || '').trim().toLowerCase(), password = q.body.password || '';
  const phone = normPhone(q.body.phone), dev = normDev(q.body.device_id);
  if (!/^\S+@\S+$/.test(email) || password.length < 8) throw err(400, 'invalid input');
  if (!phone) throw err(400, 'invalid phone');
  if (!dev) throw err(400, 'device required');
  if (email === adminEmail) throw err(409, 'email taken'); // the admin account can never be registered by anyone
  if ((await db.query('SELECT 1 FROM users WHERE device_id=$1', [dev])).rows[0]) throw err(409, 'device taken'); // one account per device
  if ((await db.query(`SELECT 1 FROM users WHERE ${PHONE_KEY_SQL}=$1`, [phoneKey(phone)])).rows[0]) throw err(409, 'phone taken');
  const r = await db.query('INSERT INTO users(email,pass_hash,phone,device_id) VALUES($1,$2,$3,$4) RETURNING id,role', [email, await bcrypt.hash(password, 12), phone, dev]).catch(e => {
    throw e.code === '23505' ? err(409, /device/.test(e.constraint || '') ? 'device taken' : /phone/.test(e.constraint || '') ? 'phone taken' : 'email taken') : e; });
  s.json({ token: token(r.rows[0]) }); }));
app.post('/auth/login', wrap(async (q, s) => { const email = String(q.body.email || '').trim().toLowerCase(); limit('login:' + q.ip + ':' + email, 10, 9e5);
  const r = await db.query('SELECT * FROM users WHERE email=$1', [email]); const u = r.rows[0];
  if (!u) throw err(404, 'not registered');
  if (!await bcrypt.compare(q.body.password || '', u.pass_hash)) throw err(401, 'bad credentials');
  if (u.deleted_at) throw err(404, 'not registered');
  const dev = normDev(q.body.device_id); // first login on a device binds it to the account when the account has none yet
  if (dev && u.role !== 'admin' && !u.device_id) await db.query('UPDATE users SET device_id=$1 WHERE id=$2 AND device_id IS NULL', [dev, u.id]).catch(() => {});
  if (u.role === 'admin') return s.json({ step: 'admin_code', pre: jwt.sign({ id: u.id, pre: true }, JWT_SECRET, { expiresIn: '5m' }) });
  s.json({ token: token(u) }); }));
app.post('/auth/admin-code', wrap(async (q, s) => { limit('adm:' + q.ip, 5, 9e5); if (!ADMIN_CODE) throw err(503, 'admin code not configured');
  let p; try { p = jwt.verify(String(q.body.pre || ''), JWT_SECRET); } catch { throw err(401, 'login again'); }
  if (!p.pre || !safeEq(q.body.code || '', ADMIN_CODE)) throw err(401, 'bad code');
  const u = (await db.query('SELECT id,role FROM users WHERE id=$1', [p.id])).rows[0]; if (!u || u.role !== 'admin') throw err(403, 'forbidden');
  await audit(db, u.id, 'admin_login', {}); s.json({ token: token(u, true) }); }));
app.get('/me', auth(), wrap(async (q, s) => { const r = await db.query(
  `SELECT id,email,role,balance,device_id,CASE WHEN phone IS NULL THEN NULL ELSE '***' || right(regexp_replace(phone,'[^0-9]','','g'),3) END AS phone_mask,(SELECT COALESCE(SUM(amount),0) FROM ledger WHERE user_id=u.id AND kind='ad_reward') earned,(SELECT COALESCE(SUM(cost),0) FROM orders WHERE user_id=u.id AND status='completed') redeemed FROM users u WHERE id=$1`, [q.user.id]); s.json(r.rows[0]); }));
app.post('/me/password', auth(), wrap(async (q, s) => { limit('pw:' + q.user.id, 5, 9e5); const { current, password } = q.body;
  if ((password || '').length < 8) throw err(400, 'invalid input');
  const u = (await db.query('SELECT pass_hash,role FROM users WHERE id=$1', [q.user.id])).rows[0];
  if (u.role === 'admin') throw err(403, 'admin password is managed by the server');
  if (!await bcrypt.compare(current || '', u.pass_hash)) throw err(401, 'bad credentials');
  await db.query('UPDATE users SET pass_hash=$1 WHERE id=$2', [await bcrypt.hash(password, 12), q.user.id]); s.sendStatus(204); }));
app.post('/me/phone', auth(), wrap(async (q, s) => { limit('ph:' + q.user.id, 5, 9e5); const phone = normPhone(q.body.phone); if (!phone) throw err(400, 'invalid phone');
  const u = (await db.query('SELECT pass_hash,role FROM users WHERE id=$1', [q.user.id])).rows[0]; if (u.role === 'admin') throw err(403, 'forbidden');
  if (!await bcrypt.compare(q.body.password || '', u.pass_hash)) throw err(401, 'bad credentials');
  await db.query('UPDATE users SET phone=$1 WHERE id=$2', [phone, q.user.id]).catch(e => { throw e.code === '23505' ? err(409, 'phone taken') : e; }); s.sendStatus(204); }));
// Password recovery: the e-mail AND the phone number must both match the account. (An e-mailed code would be stronger; add SMTP later.)
app.post('/auth/recover', wrap(async (q, s) => { limit('rec:' + q.ip, 10, 36e5); const email = String(q.body.email || '').trim().toLowerCase(); limit('recm:' + email, 5, 36e5);
  const phone = normPhone(q.body.phone), password = q.body.password || ''; if (password.length < 8) throw err(400, 'invalid input');
  const u = (await db.query('SELECT id,role,phone FROM users WHERE email=$1 AND deleted_at IS NULL', [email])).rows[0];
  if (!u || u.role === 'admin' || !phone || !u.phone || phoneKey(u.phone) !== phoneKey(phone)) throw err(401, 'recovery failed'); // same answer for every mismatch
  const h = await bcrypt.hash(password, 12);
  await tx(async c => { await c.query('UPDATE users SET pass_hash=$1 WHERE id=$2', [h, u.id]); await audit(c, u.id, 'password_recover', {}); }); s.sendStatus(204); }));
// Account deletion: personal data is erased, the append-only ledger/orders stay (financial records) but are no longer linked to any identity.
app.post('/me/delete', auth(), wrap(async (q, s) => { limit('del:' + q.user.id, 5, 9e5);
  await tx(async c => { const u = (await c.query('SELECT * FROM users WHERE id=$1 FOR UPDATE', [q.user.id])).rows[0];
    if (!u || u.deleted_at) throw err(404, 'not found'); if (u.role === 'admin') throw err(403, 'admin account cannot be deleted here');
    if (!await bcrypt.compare(q.body.password || '', u.pass_hash)) throw err(401, 'bad credentials');
    if ((await c.query(`SELECT 1 FROM orders WHERE user_id=$1 AND status IN ('pending','under_review','processing') LIMIT 1`, [u.id])).rows[0]) throw err(409, 'open orders');
    if (Number(u.balance) > 0) await c.query(`INSERT INTO ledger(user_id,kind,amount,ref) VALUES($1,'admin_adjust',$2,$3)`, [u.id, -Number(u.balance), 'delete:' + u.id]);
    await c.query(`UPDATE users SET email=$1, pass_hash=$2, phone=NULL, device_id=NULL, fcm_token=NULL, deleted_at=now() WHERE id=$3`, ['deleted-' + u.id + '@deleted.invalid', await bcrypt.hash(crypto.randomBytes(16).toString('hex'), 4), u.id]);
    await audit(c, u.id, 'account_deleted', {}); });
  deleted.add(q.user.id); s.sendStatus(204); }));
app.get('/packages', wrap(async (q, s) => s.json((await db.query('SELECT * FROM packages WHERE active ORDER BY game,amount')).rows)));

app.post('/orders', auth(), wrap(async (q, s) => { const { package_id, player_id, server } = q.body;
  if (!/^\d{5,15}$/.test(player_id || '')) throw err(400, 'invalid player id');
  const o = await tx(async c => { const p = (await c.query('SELECT * FROM packages WHERE id=$1 AND active', [package_id])).rows[0]; if (!p) throw err(404, 'package unavailable');
    const u = (await c.query('SELECT balance FROM users WHERE id=$1 FOR UPDATE', [q.user.id])).rows[0];
    if (u.balance < p.price_points) throw err(402, 'insufficient points');
    const o = (await c.query('INSERT INTO orders(user_id,package_id,player_id,server,cost) VALUES($1,$2,$3,$4,$5) RETURNING *', [q.user.id, p.id, player_id, server || '', p.price_points])).rows[0];
    await c.query(`INSERT INTO ledger(user_id,kind,amount,ref) VALUES($1,'reserve',$2,$3)`, [q.user.id, -p.price_points, 'order:' + o.id]);
    await audit(c, q.user.id, 'order_created', { order: o.id }); return o; });
  await notifyAdmins(o);
  s.json(o); }));
app.get('/orders', auth(), wrap(async (q, s) => s.json((await db.query('SELECT o.*,p.game,p.amount FROM orders o JOIN packages p ON p.id=o.package_id WHERE o.user_id=$1 ORDER BY o.created_at DESC', [q.user.id])).rows)));

app.get('/admin/orders', auth('admin'), wrap(async (q, s) => s.json((await db.query('SELECT o.*,u.email,p.game,p.amount FROM orders o JOIN users u ON u.id=o.user_id JOIN packages p ON p.id=o.package_id ORDER BY (o.status IN (\'completed\',\'rejected\')), o.created_at DESC')).rows)));
app.post('/admin/orders/:id/status', auth('admin'), wrap(async (q, s) => { const st = q.body.status;
  if (!['completed', 'rejected'].includes(st)) throw err(400, 'bad status');
  await tx(async c => { const o = (await c.query('SELECT * FROM orders WHERE id=$1 FOR UPDATE', [q.params.id])).rows[0]; if (!o) throw err(404, 'not found');
    if (['completed', 'rejected'].includes(o.status)) throw err(409, 'order is final');
    await c.query('UPDATE orders SET status=$1 WHERE id=$2', [st, o.id]);
    if (st === 'rejected') await c.query(`INSERT INTO ledger(user_id,kind,amount,ref) VALUES($1,'release',$2,$3)`, [o.user_id, o.cost, 'release:' + o.id]);
    await c.query('INSERT INTO notifications(user_id,title,body) VALUES($1,$2,$3)', [o.user_id, st === 'completed' ? 'order_completed' : 'order_rejected', o.id]);
    await audit(c, q.user.id, 'order_status', { order: o.id, status: st }); });
  s.sendStatus(204); }));
app.put('/admin/packages/:id', auth('admin'), wrap(async (q, s) => { const { amount, price_points, active } = q.body;
  await tx(async c => { await c.query('UPDATE packages SET amount=$1,price_points=$2,active=$3 WHERE id=$4', [amount, price_points, active, q.params.id]); await audit(c, q.user.id, 'package_edit', { id: q.params.id, ...q.body }); }); s.sendStatus(204); }));

// First start on an empty database: create tables and the initial packages from schema.sql.
if (!(await db.query("SELECT to_regclass('public.users') AS t")).rows[0].t) { await db.query(fs.readFileSync(new URL('../schema.sql', import.meta.url), 'utf8')); console.log('schema applied'); }
await db.query("INSERT INTO settings(key,value) VALUES('ad_interval_seconds','60') ON CONFLICT (key) DO NOTHING");
await db.query("INSERT INTO settings(key,value) VALUES('app_open_enabled','false') ON CONFLICT (key) DO NOTHING");
await db.query("UPDATE settings SET value='60' WHERE key='ad_interval_seconds' AND value='30'");
await db.query("UPDATE settings SET value='200' WHERE key='daily_ad_limit' AND value IN ('20','1000')");
await db.query("ALTER TABLE users ADD COLUMN IF NOT EXISTS phone text");
await db.query("ALTER TABLE users ADD COLUMN IF NOT EXISTS device_id text");
await db.query("ALTER TABLE users ADD COLUMN IF NOT EXISTS deleted_at timestamptz");
await db.query("CREATE UNIQUE INDEX IF NOT EXISTS users_phone_u ON users ((right(regexp_replace(phone,'[^0-9]','','g'),9))) WHERE phone IS NOT NULL");
await db.query("CREATE UNIQUE INDEX IF NOT EXISTS users_device_u ON users (device_id) WHERE device_id IS NOT NULL");
(await db.query('SELECT id FROM users WHERE deleted_at IS NOT NULL')).rows.forEach(r => deleted.add(r.id));
// Admin account comes ONLY from server environment variables (never from app code): ADMIN_EMAIL, ADMIN_PASSWORD, ADMIN_CODE
if (adminEmail && ADMIN_PASSWORD) {
  await db.query(`INSERT INTO users(email,pass_hash,role,email_verified) VALUES($1,$2,'admin',true) ON CONFLICT (email) DO UPDATE SET pass_hash=EXCLUDED.pass_hash, role='admin'`, [adminEmail, await bcrypt.hash(ADMIN_PASSWORD, 12)]);
  console.log('admin account ready');
}
const { notifyAdmins } = await extra({ app, db, auth, tx, audit, err, wrap, bcrypt, token, limit, deleted });
app.listen(process.env.PORT || 3000);
