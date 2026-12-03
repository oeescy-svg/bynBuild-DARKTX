import express from "express";
import cors from "cors";
import dotenv from "dotenv";
import rateLimit from "express-rate-limit";
import fs from "node:fs";

dotenv.config();
const app = express();
const systemPrompt = fs.readFileSync(new URL("./system_prompt.txt", import.meta.url), "utf8");

app.use(cors({
  origin: process.env.ALLOWED_ORIGIN ? process.env.ALLOWED_ORIGIN.split(",") : false
}));
app.use(express.json({ limit: "32kb" }));
app.use("/v1/", rateLimit({ windowMs: 60_000, limit: 20 }));

app.get("/health", (_req, res) => res.json({ ok: true, service: "DARK GPT XT" }));

app.post("/v1/chat", async (req, res) => {
  try {
    const message = String(req.body?.message ?? "").trim();
    if (!message || message.length > 8000) {
      return res.status(400).json({ error: "Message must be 1–8000 characters." });
    }
    if (!process.env.AI_API_KEY) {
      return res.status(503).json({ error: "AI service is not configured." });
    }

    const upstream = await fetch(
      `${process.env.AI_BASE_URL || "https://api.openai.com/v1"}/chat/completions`,
      {
        method: "POST",
        headers: {
          "Authorization": `Bearer ${process.env.AI_API_KEY}`,
          "Content-Type": "application/json"
        },
        body: JSON.stringify({
          model: process.env.AI_MODEL || "gpt-4o-mini",
          messages: [
            { role: "system", content: systemPrompt },
            { role: "user", content: message }
          ],
          temperature: 0.7
        })
      }
    );

    const data = await upstream.json();
    if (!upstream.ok) {
      console.error("AI provider error:", upstream.status);
      return res.status(502).json({ error: "AI provider request failed." });
    }
    return res.json({
      reply: data.choices?.[0]?.message?.content ?? "No response returned."
    });
  } catch (err) {
    console.error("chat error:", err);
    return res.status(500).json({ error: "Internal server error." });
  }
});

const port = Number(process.env.PORT || 8080);
app.listen(port, () => console.log(`DARK GPT XT API listening on ${port}`));
