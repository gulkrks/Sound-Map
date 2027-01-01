import express from "express";
import cors from "cors";
import { authRouter } from "./routes/auth.routes.js";
import { recordingsRouter } from "./routes/recordings.routes.js";
export const app = express();
app.use(cors()); app.use(express.json()); app.use("/uploads", express.static(process.env.UPLOAD_DIR || "uploads"));
app.get("/health", (_,res) => res.json({ status:"ok" })); app.use("/auth", authRouter); app.use("/recordings", recordingsRouter);
app.use((err,_,res,__) => { console.error(err); res.status(500).json({error:"Sunucu hatası."}); });
