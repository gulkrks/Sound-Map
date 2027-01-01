import bcrypt from "bcryptjs";
import jwt from "jsonwebtoken";
import { pool } from "../config/db.js";
import { env } from "../config/env.js";

function tokenFor(user) { return jwt.sign({ sub: user.id, email: user.email }, env().jwtSecret, { expiresIn: "7d" }); }
export async function register(req, res, next) {
  try {
    const { name, email, password } = req.body;
    if (!name || !email || !password || password.length < 8) return res.status(400).json({ error: "Ad, e-posta ve en az 8 karakter parola gereklidir." });
    const passwordHash = await bcrypt.hash(password, 12);
    const { rows } = await pool.query("INSERT INTO users (name,email,password_hash) VALUES ($1,$2,$3) RETURNING id,name,email", [name.trim(), email.trim().toLowerCase(), passwordHash]);
    return res.status(201).json({ user: rows[0], token: tokenFor(rows[0]) });
  } catch (error) { if (error.code === "23505") return res.status(409).json({ error: "Bu e-posta zaten kayıtlı." }); next(error); }
}
export async function login(req, res, next) {
  try {
    const { email, password } = req.body;
    const { rows } = await pool.query("SELECT id,name,email,password_hash FROM users WHERE email=$1", [email?.trim().toLowerCase()]);
    const user = rows[0];
    if (!user || !(await bcrypt.compare(password || "", user.password_hash))) return res.status(401).json({ error: "E-posta veya parola hatalı." });
    return res.json({ user: { id:user.id, name:user.name, email:user.email }, token: tokenFor(user) });
  } catch (error) { next(error); }
}
