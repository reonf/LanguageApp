import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { App } from "./App";

describe("App", () => {
  it("renders the app title", () => {
    render(<App />);
    expect(
      screen.getByRole("heading", { name: "LanguageApp" }),
    ).toBeInTheDocument();
  });

  it("shows content from the core package", () => {
    render(<App />);
    expect(screen.getByText(/@languageapp\/core/)).toBeInTheDocument();
  });
});
