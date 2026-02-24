import { useState, useRef, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function UserProfileDropdown() {
    const navigate = useNavigate()
    const { user, logout } = useAuth()
    const [isOpen, setIsOpen] = useState(false)
    const dropdownRef = useRef(null)

    useEffect(() => {
        function handleClickOutside(event) {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
                setIsOpen(false)
            }
        }
        document.addEventListener('mousedown', handleClickOutside)
        return () => document.removeEventListener('mousedown', handleClickOutside)
    }, [])

    const [theme, setTheme] = useState(() => {
        // Initialize theme based on current localStorage or system preference
        if (localStorage.getItem('theme') === 'dark' || (!('theme' in localStorage) && window.matchMedia('(prefers-color-scheme: dark)').matches)) {
            document.documentElement.classList.add('dark');
            return 'dark';
        } else {
            document.documentElement.classList.remove('dark');
            return 'light';
        }
    });

    const toggleTheme = () => {
        if (theme === 'light') {
            document.documentElement.classList.add('dark');
            localStorage.setItem('theme', 'dark');
            setTheme('dark');
        } else {
            document.documentElement.classList.remove('dark');
            localStorage.setItem('theme', 'light');
            setTheme('light');
        }
    };

    const handleLogout = async () => {
        await logout()
        navigate('/login')
    }

    const menuItems = [
        { icon: 'person', label: 'My Profile', action: () => navigate('/profile') },
        { icon: 'settings', label: 'Settings', action: () => navigate('/settings') },
        { icon: theme === 'light' ? 'dark_mode' : 'light_mode', label: 'Toggle Theme', action: toggleTheme },
        { divider: true },
        { icon: 'logout', label: 'Logout', action: handleLogout, danger: true },
    ]

    return (
        <div className="relative" ref={dropdownRef}>
            {/* Trigger */}
            <button
                onClick={() => setIsOpen(!isOpen)}
                className="flex items-center gap-3 p-2 rounded-lg hover:bg-surface-variant dark:hover:bg-surface-dark/50 cursor-pointer transition-colors"
            >
                <div className="w-8 h-8 rounded-full bg-primary/20 flex items-center justify-center text-primary font-bold text-sm">
                    {user?.name?.charAt(0) || 'A'}
                </div>
                <div className="flex flex-col overflow-hidden text-left hidden lg:block">
                    <p className="text-sm font-medium text-text-main dark:text-text-light truncate">{user?.name || 'Admin User'}</p>
                    <p className="text-xs text-text-muted truncate">{user?.email || 'admin@ruangkgn.id'}</p>
                </div>
                <span className={`material-symbols-outlined text-text-muted text-sm transition-transform ${isOpen ? 'rotate-180' : ''}`}>
                    expand_more
                </span>
            </button>

            {/* Dropdown */}
            {isOpen && (
                <div className="absolute bottom-full left-0 mb-2 w-56 bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl shadow-2xl z-50 overflow-hidden">
                    {/* User Info Header */}
                    <div className="px-4 py-3 border-b border-border-light dark:border-border-dark">
                        <p className="text-sm font-medium text-text-main dark:text-text-light">{user?.name || 'Admin User'}</p>
                        <p className="text-xs text-text-muted">{user?.email || 'admin@ruangkgn.id'}</p>
                        <span className="inline-block mt-2 px-2 py-0.5 bg-primary/20 text-primary text-[10px] font-bold rounded-full">
                            ADMIN
                        </span>
                    </div>

                    {/* Menu Items */}
                    <div className="py-1">
                        {menuItems.map((item, index) =>
                            item.divider ? (
                                <div key={index} className="my-1 border-t border-border-light dark:border-border-dark" />
                            ) : (
                                <button
                                    key={index}
                                    onClick={() => { item.action(); setIsOpen(false); }}
                                    className={`w-full flex items-center gap-3 px-4 py-2 text-sm transition-colors ${item.danger
                                        ? 'text-red-400 hover:bg-red-500/10'
                                        : 'text-text-main dark:text-text-light hover:bg-surface-variant dark:hover:bg-surface-variant-dark hover:text-primary dark:hover:text-primary-light'
                                        }`}
                                >
                                    <span className="material-symbols-outlined text-lg">{item.icon}</span>
                                    {item.label}
                                </button>
                            )
                        )}
                    </div>
                </div>
            )}
        </div>
    )
}
