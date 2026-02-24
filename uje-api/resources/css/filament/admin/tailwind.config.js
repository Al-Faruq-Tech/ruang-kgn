import preset from '../../../../vendor/filament/filament/tailwind.config.preset'

export default {
    presets: [preset],
    content: [
        './app/Filament/**/*.php',
        './resources/views/filament/**/*.blade.php',
        './vendor/filament/**/*.blade.php',
    ],
    theme: {
        extend: {
            colors: {
                // UJE Coffee Brown Theme
                'uje-primary': '#a76e39',
                'uje-primary-light': '#c68e59',
                'uje-background': '#161412',
                'uje-surface': '#1e1914',
                'uje-border': '#35302c',
            },
            fontFamily: {
                'sans': ['Inter', 'system-ui', 'sans-serif'],
            },
        },
    },
}
