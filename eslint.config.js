// @ts-check
// ESLint "flat config": an ordered list of config objects. Later entries override earlier ones.
import js from "@eslint/js";
import prettier from "eslint-config-prettier";
import { importX } from "eslint-plugin-import-x";
import { defineConfig, globalIgnores } from "eslint/config";
import tseslint from "typescript-eslint";

export default defineConfig([
  // Never lint generated output or the Java backend.
  globalIgnores(["**/dist/", "**/coverage/", "backend/"]),

  // ESLint's own recommended rules for JavaScript (unused variables, unreachable code, ...).
  js.configs.recommended,

  // TypeScript support: the parser plus TypeScript-specific recommended rules.
  tseslint.configs.recommended,

  // Phantom-dependency guard (ADR 0002): every imported package must be declared
  // in the nearest package.json, so packages/core can't silently use web's libraries.
  {
    plugins: { "import-x": importX },
    rules: {
      "import-x/no-extraneous-dependencies": "error",
    },
  },

  // Last: switch off every rule that would fight with Prettier's formatting.
  prettier,
]);
