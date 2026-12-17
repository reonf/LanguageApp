// Vite's config file. Vitest reads the same file, so the app and its tests are built the same way.
import react from "@vitejs/plugin-react";
import { defineConfig } from "vitest/config";

export default defineConfig({
  // Compiles JSX/TSX and enables Fast Refresh (component edits appear without losing state).
  plugins: [react()],
  test: {
    // Component tests need a DOM; jsdom emulates one inside Node.
    environment: "jsdom",
    // Runs before every test file (adds jest-dom matchers, cleans up rendered components).
    setupFiles: ["./src/test/setup.ts"],
  },
});
