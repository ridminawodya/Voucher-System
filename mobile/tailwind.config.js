/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ['./app/**/*.{js,jsx,ts,tsx}', './components/**/*.{js,jsx,ts,tsx}'],
  presets: [require('nativewind/preset')],
  theme: {
    extend: {
      colors: {
        ink: '#181A19',
        paper: '#FAF8F4',
        accent: '#1F6F5C',
        neutral: '#5B6B65',
        warn: '#B8562E',
        good: '#2C7A4B',
        amber: '#A87C1E',
      },
    },
  },
  plugins: [],
};
