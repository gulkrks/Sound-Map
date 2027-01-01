import jwt from "jsonwebtoken";
import { env } from "../config/env.js";

export function requireAuth(req, res, next) {
  const token = req.headers.authorization?.replace(/^Bearer\s+/i, "");
  if (!token) return res.status(401).json({ error: "Kimlik doğrulama gerekli." });
  try { req.user = jwt.verify(token, env().jwtSecret); next(); }
  catch { return res.status(401).json({ error: "Geçersiz veya süresi dolmuş token." }); }
}

export function optionalAuth(req, _, next) {
  const token = req.headers.authorization?.replace(/^Bearer\s+/i, "");
  if (token) { try { req.user = jwt.verify(token, env().jwtSecret); } catch { /* Public recordings stay readable. */ } }
  next();
}
