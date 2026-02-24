import { useState } from 'react'

export default function HelpModal({ isOpen, onClose }) {
    const [activeTab, setActiveTab] = useState('shortcuts')

    if (!isOpen) return null

    const shortcuts = [
        { keys: ['Ctrl', 'K'], description: 'Open search' },
        { keys: ['Ctrl', 'N'], description: 'Create new user' },
        { keys: ['Ctrl', 'B'], description: 'Create new book' },
        { keys: ['Esc'], description: 'Close modals' },
        { keys: ['?'], description: 'Open this help' },
    ]

    const links = [
        { icon: 'description', title: 'Documentation', url: '#', description: 'Read the admin guide' },
        { icon: 'school', title: 'Video Tutorials', url: '#', description: 'Watch how-to videos' },
        { icon: 'forum', title: 'Community Forum', url: '#', description: 'Ask questions' },
        { icon: 'bug_report', title: 'Report a Bug', url: '#', description: 'Submit an issue' },
        { icon: 'mail', title: 'Contact Support', url: 'mailto:support@ruangkgn.id', description: 'Email our team' },
    ]

    return (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4" onClick={onClose}>
            <div
                className="bg-surface dark:bg-surface-dark border border-border-light dark:border-border-dark rounded-xl w-full max-w-lg shadow-2xl"
                onClick={e => e.stopPropagation()}
            >
                {/* Header */}
                <div className="flex items-center justify-between px-6 py-4 border-b border-border-light dark:border-border-dark">
                    <div className="flex items-center gap-3">
                        <div className="p-2 rounded-lg bg-primary/20 text-primary">
                            <span className="material-symbols-outlined">help</span>
                        </div>
                        <h2 className="text-lg font-bold text-text-main dark:text-text-light">Help & Resources</h2>
                    </div>
                    <button
                        onClick={onClose}
                        className="p-1 rounded-lg hover:bg-surface-variant dark:bg-surface-dark text-text-muted hover:text-text-main dark:text-text-light transition-colors"
                    >
                        <span className="material-symbols-outlined">close</span>
                    </button>
                </div>

                {/* Tabs */}
                <div className="flex border-b border-border-light dark:border-border-dark">
                    <button
                        onClick={() => setActiveTab('shortcuts')}
                        className={`flex-1 py-3 text-sm font-medium transition-colors ${activeTab === 'shortcuts' ? 'text-primary border-b-2 border-primary' : 'text-text-muted hover:text-text-main dark:text-text-light'}`}
                    >
                        Keyboard Shortcuts
                    </button>
                    <button
                        onClick={() => setActiveTab('resources')}
                        className={`flex-1 py-3 text-sm font-medium transition-colors ${activeTab === 'resources' ? 'text-primary border-b-2 border-primary' : 'text-text-muted hover:text-text-main dark:text-text-light'}`}
                    >
                        Resources
                    </button>
                </div>

                {/* Content */}
                <div className="p-6">
                    {activeTab === 'shortcuts' ? (
                        <div className="space-y-3">
                            {shortcuts.map((shortcut, index) => (
                                <div key={index} className="flex items-center justify-between">
                                    <span className="text-sm text-text-muted">{shortcut.description}</span>
                                    <div className="flex items-center gap-1">
                                        {shortcut.keys.map((key, i) => (
                                            <span key={i}>
                                                <kbd className="px-2 py-1 bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded text-xs text-text-main dark:text-text-light font-mono">
                                                    {key}
                                                </kbd>
                                                {i < shortcut.keys.length - 1 && <span className="text-text-muted mx-1">+</span>}
                                            </span>
                                        ))}
                                    </div>
                                </div>
                            ))}
                        </div>
                    ) : (
                        <div className="space-y-2">
                            {links.map((link, index) => (
                                <a
                                    key={index}
                                    href={link.url}
                                    className="flex items-center gap-4 p-3 rounded-lg hover:bg-surface-variant dark:bg-surface-dark/30 transition-colors group"
                                >
                                    <div className="p-2 rounded-lg bg-surface-variant dark:bg-surface-variant-dark text-text-muted group-hover:text-primary transition-colors">
                                        <span className="material-symbols-outlined">{link.icon}</span>
                                    </div>
                                    <div>
                                        <p className="text-sm font-medium text-text-main dark:text-text-light">{link.title}</p>
                                        <p className="text-xs text-text-muted">{link.description}</p>
                                    </div>
                                </a>
                            ))}
                        </div>
                    )}
                </div>

                {/* Footer */}
                <div className="px-6 py-4 border-t border-border-light dark:border-border-dark bg-surface-variant dark:bg-surface-variant-dark/30 rounded-b-xl">
                    <p className="text-xs text-text-muted text-center">
                        Ruang KGN (Komunitas Guru Ngopi) Admin v1.0.0 • © {new Date().getFullYear()} Komunitas Guru Ngopi
                    </p>
                </div>
            </div>
        </div>
    )
}
