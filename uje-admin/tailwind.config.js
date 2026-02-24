/** @type {import('tailwindcss').Config} */
export default {
    content: [
        "./index.html",
        "./src/**/*.{js,ts,jsx,tsx}",
    ],
    darkMode: "class",
    theme: {
        extend: {
            colors: {
                "primary": "#A66E38",        // Primary Coffee
                "primary-light": "#E6A866",  // Latte
                "primary-hover": "#8B6B4D",  // Primary Coffee Darker

                // Backgrounds
                "background": "#FFFBF5",     // Light Background
                "background-dark": "#2C1F17", // Dark Background

                // Surfaces
                "surface": "#FFFFFF",        // Light Surface
                "surface-dark": "#3E2C22",   // Dark Surface
                "surface-variant": "#F5EDE4", // Light Variant
                "surface-variant-dark": "#523A2D", // Dark Variant

                // Interaction
                "glass-dark": "rgba(44, 31, 23, 0.6)",
                "glass-light": "rgba(255, 251, 245, 0.7)",
                "border-light": "rgba(166, 110, 56, 0.15)",
                "border-dark": "rgba(255, 255, 255, 0.1)",

                // Text
                "text-main": "#2C1F17",
                "text-muted": "#887563",
                "text-light": "#FFFFFF",
                "text-light-muted": "#D7CCC8",
            },
            fontFamily: {
                "display": ["Inter", "sans-serif"]
            },
            borderRadius: {
                "DEFAULT": "0.25rem",
                "lg": "0.5rem",
                "xl": "0.75rem",
                "2xl": "1rem"
            },
        },
    },
    plugins: [],
}
