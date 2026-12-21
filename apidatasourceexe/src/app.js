import express from "express";

const app = express();

app.use(express.json());

app.get("/", (req, res) => {
  res.json({
    name: "apidatasourceexe",
    message: "API is running",
  });
});

app.get("/health", (req, res) => {
  res.json({ status: "ok" });
});

app.use((req, res) => {
  res.status(404).json({ error: "Not found" });
});

app.use((err, req, res, next) => {
  console.error(err);
  res.status(500).json({ error: "Internal server error" });
});

export default app;
