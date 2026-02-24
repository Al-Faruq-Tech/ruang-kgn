import { useState, useRef, useEffect, useCallback } from 'react'
import { notificationsApi } from '../services/api'
// Removed mockNotifications


const iconMap = {
    user: 'person_add',
    book: 'menu_book',
    report: 'flag',
    system: 'settings',
}

const colorMap = {
    user: 'text-green-400 bg-green-500/20',
    book: 'text-blue-400 bg-blue-500/20',
    report: 'text-red-400 bg-red-500/20',
    system: 'text-gray-400 bg-gray-500/20',
}

export default function NotificationDropdown() {
    const [isOpen, setIsOpen] = useState(false)
    const [notifications, setNotifications] = useState([])
    const [unreadCount, setUnreadCount] = useState(0)
    const dropdownRef = useRef(null)

    const fetchNotifications = useCallback(async () => {
        try {
            const response = await notificationsApi.getAll({ limit: 10 })
            const data = response.data.data ? response.data.data : response.data // Handle pagination or flat list
            setNotifications(data || [])

            const countRes = await notificationsApi.getUnreadCount()
            setUnreadCount(countRes.data.count)
        } catch (error) {
            console.error('Failed to fetch notifications', error)
        }
    }, [])

    useEffect(() => {
        fetchNotifications()
        // Poll every minute
        const interval = setInterval(fetchNotifications, 60000)
        return () => clearInterval(interval)
    }, [fetchNotifications])

    useEffect(() => {
        function handleClickOutside(event) {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
                setIsOpen(false)
            }
        }
        document.addEventListener('mousedown', handleClickOutside)
        return () => document.removeEventListener('mousedown', handleClickOutside)
    }, [])

    const markAsRead = async (id, isRead) => {
        if (isRead) return
        try {
            await notificationsApi.markRead(id)
            setNotifications(prev => prev.map(n => n.id === id ? { ...n, read_at: new Date().toISOString() } : n))
            setUnreadCount(prev => Math.max(0, prev - 1))
        } catch (error) {
            console.error(error)
        }
    }

    const markAllAsRead = async () => {
        try {
            await notificationsApi.markAllRead()
            setNotifications(prev => prev.map(n => ({ ...n, read_at: new Date().toISOString() })))
            setUnreadCount(0)
        } catch (error) {
            console.error(error)
        }
    }

    const clearAll = async () => {
        try {
            await notificationsApi.clearAll()
            setNotifications([])
            setUnreadCount(0)
            setIsOpen(false)
        } catch (error) {
            console.error(error)
        }
    }

    return (
        <div className="relative" ref={dropdownRef}>
            {/* Bell Button */}
            <button
                onClick={() => setIsOpen(!isOpen)}
                className="relative p-2 rounded-lg hover:bg-surface-variant dark:hover:bg-surface-dark/50 text-text-muted hover:text-text-main dark:text-text-light transition-colors"
            >
                <span className="material-symbols-outlined">notifications</span>
                {unreadCount > 0 && (
                    <span className="absolute top-1 right-1 min-w-[18px] h-[18px] flex items-center justify-center bg-red-500 text-white text-[10px] font-bold rounded-full border-2 border-background dark:border-background-dark">
                        {unreadCount > 9 ? '9+' : unreadCount}
                    </span>
                )}
            </button>

            {/* Dropdown */}
            {isOpen && (
                <div className="absolute right-0 mt-2 w-80 bg-surface dark:bg-surface-dark border border-border-light dark:border-border-dark rounded-xl shadow-2xl z-50 overflow-hidden animate-fadeIn">
                    {/* Header */}
                    <div className="flex items-center justify-between px-4 py-3 border-b border-border-light dark:border-border-dark">
                        <h3 className="font-bold text-text-main dark:text-text-light">Notifications</h3>
                        {unreadCount > 0 && (
                            <button
                                onClick={markAllAsRead}
                                className="text-xs text-primary hover:text-primary-light transition-colors"
                            >
                                Mark all as read
                            </button>
                        )}
                    </div>

                    {/* Notification List */}
                    <div className="max-h-80 overflow-y-auto">
                        {notifications.length === 0 ? (
                            <div className="py-8 text-center">
                                <span className="material-symbols-outlined text-4xl text-text-muted mb-2">notifications_off</span>
                                <p className="text-text-muted text-sm">No notifications</p>
                            </div>
                        ) : (
                            notifications.map(notification => (
                                <div
                                    key={notification.id}
                                    onClick={() => markAsRead(notification.id, !!notification.read_at)}
                                    className={`flex items-start gap-3 px-4 py-3 hover:bg-surface-variant dark:hover:bg-surface-dark/30 cursor-pointer transition-colors ${!notification.read_at ? 'bg-primary/5' : ''}`}
                                >
                                    <div className={`p-2 rounded-lg ${colorMap[notification.data?.type || 'system'] || colorMap.system}`}>
                                        <span className="material-symbols-outlined text-lg">{iconMap[notification.data?.type || 'system'] || 'notifications'}</span>
                                    </div>
                                    <div className="flex-1 min-w-0">
                                        <div className="flex items-center gap-2">
                                            <p className={`text-sm font-medium truncate ${!notification.read_at ? 'text-text-main dark:text-text-light' : 'text-text-muted'}`}>
                                                {notification.data?.title || 'Notification'}
                                            </p>
                                            {!notification.read_at && (
                                                <span className="w-2 h-2 bg-primary rounded-full shrink-0"></span>
                                            )}
                                        </div>
                                        <p className="text-xs text-text-muted truncate">{notification.data?.message || ''}</p>
                                        <p className="text-[10px] text-text-muted mt-1">{new Date(notification.created_at).toLocaleString()}</p>
                                    </div>
                                </div>
                            ))
                        )}
                    </div>

                    {/* Footer */}
                    {notifications.length > 0 && (
                        <div className="flex items-center justify-between px-4 py-2 border-t border-border-light dark:border-border-dark bg-surface-variant dark:bg-surface-variant-dark/50">
                            <button
                                onClick={clearAll}
                                className="text-xs text-text-muted hover:text-text-main dark:text-text-light transition-colors"
                            >
                                Clear all
                            </button>
                            <button className="text-xs text-primary hover:text-primary-light transition-colors">
                                View all
                            </button>
                        </div>
                    )}
                </div>
            )}
        </div>
    )
}
