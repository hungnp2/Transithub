import type { Config } from "tailwindcss";

export default {
  content: ["./index.html", "./src/**/*.{ts,tsx}"],
  theme: {
    extend: {
      fontFamily: {
        sans: ["Inter", "ui-sans-serif", "system-ui", "sans-serif"]
      },
      boxShadow: {
        soft: "0 18px 60px rgba(15, 23, 42, 0.12)",
        line: "0 1px 0 rgba(15, 23, 42, 0.08)"
      },
      colors: {
        ink: "#17202a",
        lagoon: "#0f766e",
        coral: "#f9735b",
        sun: "#f4b63f"
      }
    }
  },
  plugins: []
} satisfies Config;
