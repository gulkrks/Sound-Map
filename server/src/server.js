import { app } from "./app.js";
import { env } from "./config/env.js";
app.listen(env().port, () => console.log(`Sound Map API listening on :${env().port}`));
