import { useState, useRef, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'

export default function GlobalSearch() {
    const navigate = useNavigate()
    const [isOpen, setIsOpen] = useState(false)
    const [query, setQuery] = useState('')
    const [results, setResults] = useState([])
    const [loading, setLoading] = useState(false)
    const inputRef = useRef(null)
    const dropdownRef = useRef(null)

    // Mock search - in real app would call API
    const searchItems = [
        { type: 'user', icon: 'person', title: 'John Author', subtitle: 'creator@example.com', path: '/users/1' },
        { type: 'user', icon: 'person', title: 'Emily Zhang', subtitle: 'e.zhang@example.com', path: '/users/2' },
        { type: 'book', icon: 'menu_book', title: 'The Coffee Brewer', subtitle: 'by J.K. Beans', path: '/books/1' },
        { type: 'book', icon: 'menu_book', title: 'Midnight Roast', subtitle: 'by A. Barista', path: '/books/2' },
        { type: 'quest', icon: 'trophy', title: 'Read 5 chapters', subtitle: 'Daily Quest', path: '/quests' },
        { type: 'page', icon: 'dashboard', title: 'Dashboard', subtitle: 'Main overview', path: '/dashboard' },
        { type: 'page', icon: 'group', title: 'Users', subtitle: 'User management', path: '/users' },
        { type: 'page', icon: 'menu_book', title: 'Books', subtitle: 'Content management', path: '/books' },
        { type: 'page', icon: 'settings', title: 'Settings', subtitle: 'System configuration', path: '/settings' },
    ]

    useEffect(() => {
        function handleClickOutside(event) {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
                setIsOpen(false)
            }
        }
        document.addEventListener('mousedown', handleClickOutside)
        return () => document.removeEventListener('mousedown', handleClickOutside)
    }, [])

    useEffect(() => {
        if (query.length >= 2) {
            setLoading(true)
            // Simulate API delay
            const timer = setTimeout(() => {
                const filtered = searchItems.filter(item =>
                    item.title.toLowerCase().includes(query.toLowerCase()) ||
                    item.subtitle.toLowerCase().includes(query.toLowerCase())
                )
                setResults(filtered)
                setLoading(false)
            }, 200)
            return () => clearTimeout(timer)
        } else {
            setResults([])
        }
    }, [query])

    const handleSelect = (item) => {
        navigate(item.path)
        setQuery('')
        setIsOpen(false)
    }

    const typeColors = {
        user: 'text-green-400',
        book: 'text-blue-400',
        quest: 'text-orange-400',
        page: 'text-primary',
    }

    return (
        <div className="relative" ref={dropdownRef}>
            <div className="hidden md:flex items-center bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-full px-3 py-1.5 w-64 focus-within:ring-1 focus-within:ring-primary/50 focus-within:border-primary transition-all">
                <span className="material-symbols-outlined text-text-muted text-[20px]">search</span>
                <input
                    ref={inputRef}
                    className="bg-transparent border-none text-sm text-text-main dark:text-text-light placeholder-text-text-muted focus:ring-0 focus:outline-none w-full ml-2"
                    placeholder="Search..."
                    type="text"
                    value={query}
                    onChange={(e) => setQuery(e.target.value)}
                    onFocus={() => setIsOpen(true)}
                />
                {query && (
                    <button onClick={() => setQuery('')} className="text-text-muted hover:text-text-main dark:text-text-light">
                        <span className="material-symbols-outlined text-[18px]">close</span>
                    </button>
                )}
            </div>

            {/* Results Dropdown */}
            {isOpen && query.length >= 2 && (
                <div className="absolute top-full left-0 right-0 mt-2 bg-surface-dark border border-border-light dark:border-border-dark rounded-xl shadow-2xl z-50 overflow-hidden">
                    {loading ? (
                        <div className="py-8 flex items-center justify-center">
                            <div className="w-6 h-6 border-2 border-primary/30 border-t-primary rounded-full animate-spin"></div>
                        </div>
                    ) : results.length === 0 ? (
                        <div className="py-6 text-center">
                            <span className="material-symbols-outlined text-3xl text-text-muted mb-2">search_off</span>
                            <p className="text-text-muted text-sm">No results for "{query}"</p>
                        </div>
                    ) : (
                        <div className="max-h-80 overflow-y-auto">
                            {results.map((item, index) => (
                                <button
                                    key={index}
                                    onClick={() => handleSelect(item)}
                                    className="w-full flex items-center gap-3 px-4 py-3 hover:bg-surface-variant dark:bg-surface-dark/30 transition-colors text-left"
                                >
                                    <span className={`material-symbols-outlined ${typeColors[item.type]}`}>{item.icon}</span>
                                    <div className="flex-1 min-w-0">
                                        <p className="text-sm font-medium text-text-main dark:text-text-light truncate">{item.title}</p>
                                        <p className="text-xs text-text-muted truncate">{item.subtitle}</p>
                                    </div>
                                    <span className="text-[10px] text-text-muted uppercase">{item.type}</span>
                                </button>
                            ))}
                        </div>
                    )}
                </div>
            )}
        </div>
    )
}
