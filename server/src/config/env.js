import "dotenv/config";

const required = ["DATABASE_URL", "JWT_SECRET"];
export function env() {
  const missing = required.filter((key) => !process.env[key]);
  if (missing.length) throw new Error(`Missing environment variables: ${missing.join(", ")}`);
  return { port: Number(process.env.PORT || 3000), databaseUrl: process.env.DATABASE_URL, jwtSecret: process.env.JWT_SECRET, uploadDir: process.env.UPLOAD_DIR || "uploads" };
}
