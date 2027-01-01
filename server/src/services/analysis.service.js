import fs from "node:fs/promises";

export async function analyzeAudio(path) {
  const baseUrl = process.env.ML_SERVICE_URL || "http://localhost:8000";
  const bytes = await fs.readFile(path);
  const response = await fetch(`${baseUrl}/analyze`, {
    method: "POST",
    body: (() => { const form = new FormData(); form.append("audio", new Blob([bytes], { type: "audio/wav" }), "recording.wav"); return form; })()
  });
  if (!response.ok) throw new Error(`Analiz servisi ${response.status} döndürdü.`);
  return response.json();
}
