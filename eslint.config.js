// @ts-check
// ESLint "flat config": an ordered list of config objects. Later entries override earlier ones.
import js from "@eslint/js";
import prettier from "eslint-config-prettier";
import { importX } from "eslint-plugin-import-x";
import reactHooks from "eslint-plugin-react-hooks";
import reactRefresh from "eslint-plugin-react-refresh";
import { defineConfig, globalIgnores } from "eslint/config";
import globals from "globals";
import tseslint from "typescript-eslint";

export default defineConfig([
  // Never lint generated output or the Java backend.
  globalIgnores([
    "**/dist/",
    "**/coverage/",
    "backend/",
    "packages/core/src/api/schema.ts",
  ]),

  // ESLint's own recommended rules for JavaScript (unused variables, unreachable code, ...).
  js.configs.recommended,

  // TypeScript rules that use type information (ADR 0005): they catch bugs a syntax-only
  // check can't see, such as a Promise that is never awaited or a value typed `any` leaking in.
  tseslint.configs.recommendedTypeChecked,
  {
    languageOptions: {
      parserOptions: {
        // Finds the nearest tsconfig.json for each file, the same way VS Code does.
        projectService: true,
        tsconfigRootDir: import.meta.dirname,
      },
    },
  },
  // Plain JavaScript config files aren't part of any tsconfig, so skip the type-aware rules there.
  {
    files: ["**/*.js"],
    extends: [tseslint.configs.disableTypeChecked],
  },

  // Phantom-dependency guard (ADR 0002): every imported package must be declared
  // in the nearest package.json, so packages/core can't silently use web's libraries.
  {
    plugins: { "import-x": importX },
    rules: {
      "import-x/no-extraneous-dependencies": "error",
    },
  },

  // React rules for the web app only.
  {
    files: ["web/src/**/*.{ts,tsx}"],
    extends: [
      // Enforces the Rules of Hooks (only call hooks at the top level of components).
      reactHooks.configs.flat.recommended,
      // Fast Refresh only works when a file exports nothing but components.
      reactRefresh.configs.vite,
    ],
    languageOptions: {
      globals: globals.browser,
    },
  },

  // Last: switch off every rule that would fight with Prettier's formatting.
  prettier,
]);
