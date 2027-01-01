import { describe, expect, it } from "vitest";
import request from "supertest";
describe("health", () => it("serves health endpoint", async () => { const app = (await import("../src/app.js")).app; const res=await request(app).get("/health"); expect(res.status).toBe(200); expect(res.body.status).toBe("ok"); }));
