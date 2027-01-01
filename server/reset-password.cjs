const readline = require('readline');
const bcrypt = require('bcryptjs');
const { Pool } = require('pg');
require('dotenv').config();
const email = process.argv[2]?.trim().toLowerCase();
if (!email || !process.stdin.isTTY) { console.error('Kullanım: node reset-password.cjs e-posta'); process.exit(1); }
const input = readline.createInterface({ input: process.stdin, output: process.stdout });
process.stdout.write('Yeni parola (yazarken görünmez): ');
process.stdin.setRawMode(true);
let password = '';
process.stdin.on('data', async function onData(chunk) {
  const text = chunk.toString();
  if (text === '\u0003') { process.stdin.setRawMode(false); process.exit(1); }
  if (text === '\r' || text === '\n') {
    process.stdin.removeListener('data', onData); process.stdin.setRawMode(false); input.close(); console.log();
    if (password.length < 8) { console.error('Parola en az 8 karakter olmalı.'); process.exit(1); }
    const pool = new Pool({ connectionString: process.env.DATABASE_URL });
    try { const hash = await bcrypt.hash(password, 12); const result = await pool.query('UPDATE users SET password_hash=$1 WHERE email=$2', [hash, email]); console.log(result.rowCount ? 'Parola güncellendi.' : 'Bu e-posta ile hesap bulunamadı.'); }
    catch { console.error('Veritabanına bağlanılamadı.'); process.exitCode = 1; }
    finally { await pool.end(); }
  } else if (text === '\u007f' || text === '\b') password = password.slice(0, -1);
  else password += text;
});
