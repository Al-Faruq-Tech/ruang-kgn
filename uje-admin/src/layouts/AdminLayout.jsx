import { Outlet, NavLink, useLocation, useNavigate } from 'react-router-dom'
import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import NotificationDropdown from '../components/NotificationDropdown'
import GlobalSearch from '../components/GlobalSearch'
import HelpModal from '../components/HelpModal'
import UserProfileDropdown from '../components/UserProfileDropdown'

const navItems = [
    { path: '/dashboard', icon: 'dashboard', label: 'Dashboard' },
    { path: '/users', icon: 'group', label: 'Users' },
    { path: '/books', icon: 'menu_book', label: 'Books' },
    { divider: true, label: 'KGN Features' },
    { path: '/contests', icon: 'emoji_events', label: 'Lomba Menulis' },
    { path: '/discussions', icon: 'forum', label: 'Diskusi' },
    { path: '/bedah-karya', icon: 'rate_review', label: 'Bedah Karya' },
    { divider: true, label: 'Gamification' },
    { path: '/quests', icon: 'trophy', label: 'Quests' },
    { path: '/achievements', icon: 'military_tech', label: 'Achievements' },

    { divider: true, label: 'Economy' },

    { path: '/rewards', icon: 'redeem', label: 'Rewards Store' },
    { path: '/giving', icon: 'volunteer_activism', label: 'Kotak Amal' },
    { path: '/transactions', icon: 'receipt_long', label: 'Transactions' },
    { path: '/moderation', icon: 'shield', label: 'Moderation' },
    { path: '/verification-requests', icon: 'verified_user', label: 'Verifications' },
    { path: '/reports', icon: 'analytics', label: 'Reports' },
    { divider: true },
    { path: '/settings', icon: 'settings', label: 'Settings' },
]

function AdminLayout() {
    const location = useLocation()
    const navigate = useNavigate()
    const { user, logout } = useAuth()
    const [sidebarOpen, setSidebarOpen] = useState(false)
    const [showHelp, setShowHelp] = useState(false)

    const handleLogout = async () => {
        await logout()
        navigate('/login')
    }

    const getPageTitle = () => {
        const item = navItems.find(n => n.path === location.pathname)
        return item?.label || 'Dashboard'
    }

    return (
        <div className="flex h-screen w-full overflow-hidden" style={{ background: 'linear-gradient(180deg, var(--color-background) 0%, var(--color-background-warm-end) 100%)' }}>
            {/* Mobile Overlay */}
            {sidebarOpen && (
                <div
                    className="fixed inset-0 z-30 md:hidden"
                    style={{ background: 'rgba(44, 31, 23, 0.4)', backdropFilter: 'blur(4px)' }}
                    onClick={() => setSidebarOpen(false)}
                />
            )}

            {/* Sidebar */}
            <aside
                className={`
                    fixed md:static inset-y-0 left-0 z-40
                    w-64 h-full flex flex-col shrink-0
                    transform transition-transform duration-300 ease-in-out
                    ${sidebarOpen ? 'translate-x-0' : '-translate-x-full md:translate-x-0'}
                `}
                style={{
                    background: 'var(--color-glass-surface)',
                    borderRight: '1px solid var(--color-glass-border)',
                    boxShadow: '2px 0 12px var(--color-shadow)',
                }}
            >
                {/* Brand – Android HomeHeader-inspired */}
                <div className="sidebar-brand">
                    <div className="sidebar-brand-icon">
                        <img src="/kgn-logo.png" alt="KGN Logo" />
                    </div>
                    <div className="sidebar-brand-text">
                        <h1>RUANG KGN</h1>
                        <span>Writing, Training, Sharing, Giving</span>
                    </div>
                </div>

                {/* Navigation */}
                <nav className="flex-1 flex flex-col gap-0.5 px-2 py-2 overflow-y-auto">
                    {navItems.map((item, index) => {
                        if (item.divider) {
                            return item.label ? (
                                <div key={index} className="nav-divider-label">
                                    {item.label}
                                </div>
                            ) : (
                                <div key={index} className="my-2 mx-4" style={{ borderTop: '1px solid var(--color-glass-border)' }} />
                            )
                        }

                        return (
                            <NavLink
                                key={item.path}
                                to={item.path}
                                onClick={() => setSidebarOpen(false)}
                                className={({ isActive }) =>
                                    `nav-item ${isActive ? 'active' : ''}`
                                }
                            >
                                {({ isActive }) => (
                                    <>
                                        <span className={`material-symbols-outlined ${isActive ? 'fill-1' : ''}`} style={{ fontSize: 20 }}>
                                            {item.icon}
                                        </span>
                                        <span>{item.label}</span>
                                    </>
                                )}
                            </NavLink>
                        )
                    })}
                </nav>

                {/* User Profile */}
                <div className="p-4" style={{ borderTop: '1px solid var(--color-glass-border)' }}>
                    <UserProfileDropdown />
                </div>
            </aside>

            {/* Main Content */}
            <main className="flex-1 flex flex-col h-full overflow-hidden transition-colors duration-300">
                {/* Top Header – glass-style like Android GlassSurface header */}
                <header className="h-16 flex items-center justify-between px-6 shrink-0 z-10 transition-colors duration-300 relative glass-header backdrop-blur-md">
                    <div className="flex items-center gap-4">
                        {/* Mobile Menu Button */}
                        <button
                            className="md:hidden p-1 rounded-lg transition-colors"
                            style={{ color: 'var(--color-text-secondary)' }}
                            onClick={() => setSidebarOpen(true)}
                        >
                            <span className="material-symbols-outlined">menu</span>
                        </button>

                        {/* Breadcrumb */}
                        <div className="hidden md:flex items-center text-sm" style={{ color: 'var(--color-text-secondary)' }}>
                            <button
                                onClick={() => navigate('/dashboard')}
                                className="cursor-pointer transition-colors"
                                style={{ background: 'none', border: 'none', color: 'inherit', fontFamily: 'inherit', fontSize: 'inherit' }}
                                onMouseEnter={(e) => e.target.style.color = 'var(--color-primary-coffee)'}
                                onMouseLeave={(e) => e.target.style.color = 'var(--color-text-secondary)'}
                            >
                                Home
                            </button>
                            <span className="material-symbols-outlined mx-2" style={{ fontSize: 14, opacity: 0.5 }}>chevron_right</span>
                            <span style={{ color: 'var(--color-primary)', fontWeight: 600 }}>{getPageTitle()}</span>
                        </div>

                        {/* Mobile Title */}
                        <span className="md:hidden text-lg font-bold" style={{ color: 'var(--color-primary-coffee)' }}>
                            {getPageTitle()}
                        </span>
                    </div>

                    <div className="flex items-center gap-3">
                        {/* Global Search */}
                        <GlobalSearch />

                        {/* Notifications */}
                        <NotificationDropdown />

                        {/* Help */}
                        <button
                            onClick={() => setShowHelp(true)}
                            className="p-2 rounded-xl transition-all"
                            style={{ color: 'var(--color-text-secondary)' }}
                            onMouseEnter={(e) => {
                                e.currentTarget.style.background = 'rgba(224, 159, 86, 0.08)'
                                e.currentTarget.style.color = 'var(--color-primary-coffee)'
                            }}
                            onMouseLeave={(e) => {
                                e.currentTarget.style.background = 'transparent'
                                e.currentTarget.style.color = 'var(--color-text-secondary)'
                            }}
                        >
                            <span className="material-symbols-outlined">help</span>
                        </button>
                    </div>
                </header>

                {/* Page Content */}
                <div className="flex-1 overflow-y-auto p-6 md:p-8">
                    <Outlet />
                </div>
            </main>

            {/* Help Modal */}
            <HelpModal isOpen={showHelp} onClose={() => setShowHelp(false)} />
        </div>
    )
}

export default AdminLayout
