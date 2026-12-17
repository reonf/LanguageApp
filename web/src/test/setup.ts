// Vitest setup for component tests (see vite.config.ts "setupFiles").
import { cleanup } from "@testing-library/react";
import { afterEach } from "vitest";

// Adds DOM matchers such as toBeInTheDocument() and their TypeScript types to Vitest's expect().
import "@testing-library/jest-dom/vitest";

// Unmount rendered components after each test so tests can't affect each other. React Testing
// Library only does this automatically when test functions are globals, which we keep off.
afterEach(() => {
  cleanup();
});
