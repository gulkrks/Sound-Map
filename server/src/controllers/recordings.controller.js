import fs from "node:fs/promises";
import path from "node:path";
import { pool } from "../config/db.js";
import { analyzeAudio } from "../services/analysis.service.js";

const select = `SELECT r.id,r.user_id,r.audio_path,r.latitude,r.longitude,r.recorded_at,r.duration,r.is_public,r.description,r.intensity,r.waveform,r.created_at,u.name AS user_name, a.label AS analysis_label,a.confidence AS analysis_confidence FROM recordings r JOIN users u ON u.id=r.user_id LEFT JOIN LATERAL (SELECT label,confidence FROM sound_analyses WHERE recording_id=r.id ORDER BY confidence DESC LIMIT 1) a ON true`;
const map = (r) => ({ ...r, audio_url: `/uploads/${path.basename(r.audio_path)}` });
export async function createRecording(req, res, next) {
  try {
    if (!req.file) return res.status(400).json({ error: "audio dosyası gereklidir." });
    const { latitude, longitude, recordedAt, duration, isPublic = "false", description = "" } = req.body;
    if (typeof description !== "string" || Array.from(description).length > 100) { await fs.unlink(req.file.path).catch(()=>{}); return res.status(400).json({ error: "Açıklama en fazla 100 karakter olabilir." }); }
    const lat = Number(latitude), lng = Number(longitude), seconds = Number(duration);
    if (!Number.isFinite(lat) || !Number.isFinite(lng) || !Number.isInteger(seconds) || !recordedAt) return res.status(400).json({ error: "Geçerli konum, zaman ve süre gereklidir." });
    const bytes = await fs.readFile(req.file.path);
    const waveform = Array.from({ length: 36 }, (_, i) => { const start=Math.floor(i*bytes.length/36), end=Math.floor((i+1)*bytes.length/36); let sum=0; for(let j=start;j<end;j++) sum+=Math.abs(bytes[j]-128); return end>start ? Math.round(sum/(end-start)) : 0; });
    const intensity = Math.min(100, Math.round((waveform.reduce((a,b)=>a+b,0)/Math.max(waveform.length,1))/1.28));
    const { rows } = await pool.query(`INSERT INTO recordings (user_id,audio_path,latitude,longitude,recorded_at,duration,is_public,intensity,waveform,description) VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10) RETURNING *`, [req.user.sub, req.file.path, lat, lng, recordedAt, seconds, isPublic === "true", intensity, JSON.stringify(waveform), description.trim()]);
    await pool.query("INSERT INTO sound_analyses (recording_id,label,confidence) VALUES ($1,$2,$3)", [rows[0].id, "model_pending", 0]);
    analyzeAudio(req.file.path)
      .then(({ label, confidence }) => pool.query("UPDATE sound_analyses SET label=$1, confidence=$2 WHERE recording_id=$3", [label, confidence, rows[0].id]))
      .catch((error) => console.error("Ses analizi tamamlanamadı:", error.message));
    return res.status(201).json({ recording: map(rows[0]) });
  } catch (error) { next(error); }
}
export async function listPublic(req,res,next) { try { const { from, to } = req.query; const { rows }=await pool.query(`${select} WHERE r.is_public=true AND ($1::timestamptz IS NULL OR r.recorded_at >= $1) AND ($2::timestamptz IS NULL OR r.recorded_at <= $2) ORDER BY r.recorded_at DESC`, [from || null, to || null]); res.json({ recordings: rows.map(map) }); } catch(e){next(e);} }
export async function listMine(req,res,next) { try { const { rows }=await pool.query(`${select} WHERE r.user_id=$1 ORDER BY r.recorded_at DESC`,[req.user.sub]); res.json({ recordings: rows.map(map) }); } catch(e){next(e);} }
export async function getOne(req,res,next) { try { const {rows}=await pool.query(`${select} WHERE r.id=$1`,[req.params.id]); if(!rows[0]) return res.status(404).json({error:"Kayıt bulunamadı."}); if(!rows[0].is_public && rows[0].user_id!==req.user?.sub) return res.status(403).json({error:"Bu kayıt özel."}); res.json({recording:map(rows[0])}); }catch(e){next(e);} }
export async function remove(req,res,next) { try { const {rows}=await pool.query("DELETE FROM recordings WHERE id=$1 AND user_id=$2 RETURNING audio_path",[req.params.id,req.user.sub]); if(!rows[0]) return res.status(404).json({error:"Kayıt bulunamadı veya yetkiniz yok."}); await fs.unlink(rows[0].audio_path).catch(()=>{}); res.status(204).end(); }catch(e){next(e);} }
