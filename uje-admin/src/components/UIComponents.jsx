import { useState, useEffect } from 'react'

// Skeleton components for loading states
export function SkeletonCard({ className = '' }) {
    return (
        <div className={`glass-panel rounded-xl p-6 ${className}`}>
            <div className="flex items-center gap-4">
                <div className="w-12 h-12 rounded-lg skeleton" />
                <div className="flex-1 space-y-2">
                    <div className="h-4 w-24 skeleton" />
                    <div className="h-6 w-16 skeleton" />
                </div>
            </div>
        </div>
    )
}

export function SkeletonTable({ rows = 5 }) {
    return (
        <div className="glass-panel rounded-xl overflow-hidden">
            <div className="p-4 border-b border-border-light dark:border-border-dark">
                <div className="h-6 w-32 skeleton" />
            </div>
            <div className="divide-y divide-surface-light">
                {Array.from({ length: rows }).map((_, i) => (
                    <div key={i} className="p-4 flex items-center gap-4">
                        <div className="w-10 h-10 rounded-full skeleton" />
                        <div className="flex-1 space-y-2">
                            <div className="h-4 w-40 skeleton" />
                            <div className="h-3 w-24 skeleton" />
                        </div>
                        <div className="h-6 w-16 skeleton rounded-full" />
                    </div>
                ))}
            </div>
        </div>
    )
}

export function SkeletonText({ width = 'w-24', height = 'h-4' }) {
    return <div className={`${width} ${height} skeleton`} />
}

export function SkeletonAvatar({ size = 'w-10 h-10' }) {
    return <div className={`${size} rounded-full skeleton`} />
}

// Empty state component
export function EmptyState({
    icon = 'inbox',
    title = 'No data found',
    description = 'There are no items to display.',
    action = null,
    actionLabel = 'Add New'
}) {
    return (
        <div className="flex flex-col items-center justify-center py-16 px-4 text-center animate-fadeIn">
            <div className="w-20 h-20 rounded-full bg-surface-variant dark:bg-surface-dark/30 flex items-center justify-center mb-4">
                <span className="material-symbols-outlined text-4xl text-text-muted">{icon}</span>
            </div>
            <h3 className="text-lg font-bold text-text-main dark:text-text-light mb-2">{title}</h3>
            <p className="text-text-muted text-sm max-w-sm mb-6">{description}</p>
            {action && (
                <button
                    onClick={action}
                    className="md-button md-button-primary flex items-center gap-2"
                >
                    <span className="material-symbols-outlined text-lg">add</span>
                    {actionLabel}
                </button>
            )}
        </div>
    )
}

// Error state component
export function ErrorState({
    message = 'Something went wrong',
    onRetry = null
}) {
    return (
        <div className="flex flex-col items-center justify-center py-16 px-4 text-center animate-fadeIn">
            <div className="w-20 h-20 rounded-full bg-red-500/10 flex items-center justify-center mb-4">
                <span className="material-symbols-outlined text-4xl text-red-400">error</span>
            </div>
            <h3 className="text-lg font-bold text-text-main dark:text-text-light mb-2">Error</h3>
            <p className="text-text-muted text-sm max-w-sm mb-6">{message}</p>
            {onRetry && (
                <button
                    onClick={onRetry}
                    className="flex items-center gap-2 px-4 py-2 bg-surface-variant dark:bg-surface-variant-dark hover:bg-surface-variant dark:bg-surface-dark text-text-main dark:text-text-light rounded-lg font-medium transition-colors border border-border-light dark:border-border-dark"
                >
                    <span className="material-symbols-outlined text-lg">refresh</span>
                    Try Again
                </button>
            )}
        </div>
    )
}

// Loading spinner
export function LoadingSpinner({ size = 'w-8 h-8', color = 'border-primary' }) {
    return (
        <div className={`${size} border-4 border-border-light dark:border-border-dark ${color.replace('border-', 'border-t-')} rounded-full animate-spin`} />
    )
}

// Animated counter for stats
export function AnimatedNumber({ value, duration = 1000 }) {
    const [displayValue, setDisplayValue] = useState(0)

    useEffect(() => {
        const numericValue = typeof value === 'string' ? parseInt(value.replace(/,/g, '')) : value
        if (isNaN(numericValue)) {
            setDisplayValue(value)
            return
        }

        let startTime
        const animate = (currentTime) => {
            if (!startTime) startTime = currentTime
            const progress = Math.min((currentTime - startTime) / duration, 1)

            const easeOutQuart = 1 - Math.pow(1 - progress, 4)
            setDisplayValue(Math.floor(easeOutQuart * numericValue))

            if (progress < 1) {
                requestAnimationFrame(animate)
            }
        }

        requestAnimationFrame(animate)
    }, [value, duration])

    return <span>{displayValue.toLocaleString()}</span>
}

// Confirmation dialog
export function ConfirmDialog({
    isOpen,
    onClose,
    onConfirm,
    title = 'Confirm Action',
    message = 'Are you sure you want to proceed?',
    confirmLabel = 'Confirm',
    confirmColor = 'bg-primary hover:bg-primary-hover',
    danger = false
}) {
    if (!isOpen) return null

    return (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4" onClick={onClose}>
            <div
                className="bg-surface-dark border border-border-light dark:border-border-dark rounded-xl p-6 w-full max-w-md animate-fadeInScale"
                onClick={e => e.stopPropagation()}
            >
                <div className="flex items-center gap-3 mb-4">
                    <div className={`p-2 rounded-lg ${danger ? 'bg-red-500/20 text-red-400' : 'bg-primary/20 text-primary'}`}>
                        <span className="material-symbols-outlined">{danger ? 'warning' : 'help'}</span>
                    </div>
                    <h3 className="text-lg font-bold text-text-main dark:text-text-light">{title}</h3>
                </div>
                <p className="text-text-muted mb-6">{message}</p>
                <div className="flex justify-end gap-3">
                    <button
                        onClick={onClose}
                        className="md-button border border-border-light dark:border-border-dark text-text-muted hover:text-text-main dark:text-text-light hover:bg-surface-variant dark:bg-surface-dark"
                    >
                        Cancel
                    </button>
                    <button
                        onClick={() => { onConfirm(); onClose(); }}
                        className={`md-button text-white shadow-md hover:shadow-lg active:scale-95 ${danger ? 'bg-red-500 hover:bg-red-600' : confirmColor}`}
                    >
                        {confirmLabel}
                    </button>
                </div>
            </div>
        </div>
    )
}

// Badge component
export function Badge({ children, color = 'primary', size = 'sm' }) {
    const colors = {
        primary: 'bg-primary/20 text-primary ring-primary/30',
        success: 'bg-green-500/20 text-green-400 ring-green-500/30',
        warning: 'bg-amber-500/20 text-amber-400 ring-amber-500/30',
        danger: 'bg-red-500/20 text-red-400 ring-red-500/30',
        info: 'bg-blue-500/20 text-blue-400 ring-blue-500/30',
        gray: 'bg-gray-500/20 text-gray-400 ring-gray-500/30',
    }

    const sizes = {
        xs: 'px-1.5 py-0.5 text-[10px]',
        sm: 'px-2 py-0.5 text-xs',
        md: 'px-2.5 py-1 text-sm',
    }

    return (
        <span className={`inline-flex items-center font-medium rounded-full ring-1 ring-inset ${colors[color]} ${sizes[size]}`}>
            {children}
        </span>
    )
}

// Tooltip component
export function Tooltip({ children, text, position = 'top' }) {
    const [show, setShow] = useState(false)

    const positions = {
        top: 'bottom-full left-1/2 -translate-x-1/2 mb-2',
        bottom: 'top-full left-1/2 -translate-x-1/2 mt-2',
        left: 'right-full top-1/2 -translate-y-1/2 mr-2',
        right: 'left-full top-1/2 -translate-y-1/2 ml-2',
    }

    return (
        <div
            className="relative inline-block"
            onMouseEnter={() => setShow(true)}
            onMouseLeave={() => setShow(false)}
        >
            {children}
            {show && (
                <div className={`absolute z-50 px-2 py-1 text-xs text-text-main dark:text-text-light bg-gray-900 rounded whitespace-nowrap ${positions[position]} animate-fadeIn`}>
                    {text}
                    <div className={`absolute w-2 h-2 bg-gray-900 rotate-45 ${position === 'top' ? 'top-full left-1/2 -translate-x-1/2 -mt-1' :
                        position === 'bottom' ? 'bottom-full left-1/2 -translate-x-1/2 -mb-1' :
                            position === 'left' ? 'left-full top-1/2 -translate-y-1/2 -ml-1' :
                                'right-full top-1/2 -translate-y-1/2 -mr-1'
                        }`} />
                </div>
            )}
        </div>
    )
}
