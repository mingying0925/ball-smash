/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        'neon-green': '#ccff00',
        'neon-blue': '#00f3ff',
        'dark-bg': '#0a0a0a',
        'dark-surface': '#1a1a1a',
        'dark-card': '#151515',
        'card-bg': 'rgba(255, 255, 255, 0.05)',
      },
      fontFamily: {
        'display': ['"Russo One"', 'sans-serif'],
        'body': ['"Inter"', 'sans-serif'],
      },
      animation: {
        'spin-slow': 'spin 12s linear infinite',
        'pulse-glow': 'pulse-glow 2s ease-in-out infinite',
      },
      keyframes: {
        'pulse-glow': {
          '0%, 100%': { 
            boxShadow: '0 0 20px rgba(204, 255, 0, 0.3)' 
          },
          '50%': { 
            boxShadow: '0 0 40px rgba(204, 255, 0, 0.6)' 
          },
        },
      },
      backgroundImage: {
        'grid-pattern': "linear-gradient(to right, #222 1px, transparent 1px), linear-gradient(to bottom, #222 1px, transparent 1px)",
      }
    },
  },
  plugins: [],
}
