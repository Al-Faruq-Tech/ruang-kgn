import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { usersApi } from '../services/api'
import { useToast } from '../context/ToastContext'

function UserDetail() {
    const { id } = useParams()
    const navigate = useNavigate()
    const { showToast } = useToast()
    const [user, setUser] = useState(null)
    const [loading, setLoading] = useState(true)
    const [editing, setEditing] = useState(false)
    const [formData, setFormData] = useState({ name: '', email: '', is_admin: false, is_creator: false })

    useEffect(() => { fetchUser() }, [id])

    const fetchUser = async () => {
        try {
            setLoading(true)
            const response = await usersApi.getById(id)
            setUser(response.data.data || response.data)
            setFormData({ name: response.data.data?.name || '', email: response.data.data?.email || '', is_admin: response.data.data?.is_admin || false, is_creator: response.data.data?.is_creator || false })
        } catch {
            setUser({ id: parseInt(id), name: 'Demo User', email: 'demo@example.com', is_admin: false, is_creator: false, coin_balance: 1500, current_streak: 15, is_banned: false, created_at: '2024-01-15' })
            setFormData({ name: 'Demo User', email: 'demo@example.com', is_admin: false, is_creator: false })
        } finally { setLoading(false) }
    }

    const handleSave = async (e) => {
        e.preventDefault()
        try {
            await usersApi.update(id, formData)
            showToast('User updated', 'success')
            setEditing(false)
            fetchUser()
        } catch { showToast('Failed to update', 'error') }
    }

    const handleBan = async () => {
        if (!confirm(`${user.is_banned ? 'Unban' : 'Ban'} this user?`)) return
        try {
            await usersApi.toggleBan(id)
            showToast(user.is_banned ? 'User unbanned' : 'User banned', 'success')
            fetchUser()
        } catch { showToast('Action failed', 'error') }
    }

    if (loading) return <div className="flex items-center justify-center h-96"><div className="w-12 h-12 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div></div>

    return (
        <div className="max-w-4xl mx-auto space-y-6">
            {/* Header */}
            <div className="flex items-center gap-4">
                <button onClick={() => navigate('/users')} className="p-2 hover:bg-surface-variant dark:bg-surface-dark rounded-lg text-text-muted hover:text-text-main dark:text-text-light">
                    <span className="material-symbols-outlined">arrow_back</span>
                </button>
                <div className="flex-1">
                    <h2 className="text-3xl font-bold text-text-main dark:text-text-light">User Details</h2>
                    <p className="text-text-muted">View and manage user information</p>
                </div>
                <button onClick={handleBan} className={`px-4 py-2 rounded-lg font-medium ${user.is_banned ? 'bg-green-500/20 text-green-400' : 'bg-red-500/20 text-red-400'}`}>
                    {user.is_banned ? 'Unban User' : 'Ban User'}
                </button>
            </div>

            {/* Profile Card */}
            <div className="glass-panel rounded-xl p-6">
                <div className="flex items-start gap-6">
                    <div className="w-24 h-24 bg-primary/20 rounded-full flex items-center justify-center text-primary text-4xl font-bold">{user.name?.charAt(0)}</div>
                    <div className="flex-1">
                        {editing ? (
                            <form onSubmit={handleSave} className="space-y-4">
                                <div className="grid grid-cols-2 gap-4">
                                    <div><label className="text-xs text-text-muted uppercase">Name</label><input className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-2 text-text-main dark:text-text-light mt-1" value={formData.name} onChange={(e) => setFormData({ ...formData, name: e.target.value })} /></div>
                                    <div><label className="text-xs text-text-muted uppercase">Email</label><input className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-2 text-text-main dark:text-text-light mt-1" value={formData.email} onChange={(e) => setFormData({ ...formData, email: e.target.value })} /></div>
                                </div>
                                <div className="flex gap-4">
                                    <label className="flex items-center gap-2"><input type="checkbox" checked={formData.is_admin} onChange={(e) => setFormData({ ...formData, is_admin: e.target.checked })} className="accent-primary" /><span className="text-text-main dark:text-text-light">Admin</span></label>
                                    <label className="flex items-center gap-2"><input type="checkbox" checked={formData.is_creator} onChange={(e) => setFormData({ ...formData, is_creator: e.target.checked })} className="accent-primary" /><span className="text-text-main dark:text-text-light">Creator</span></label>
                                </div>
                                <div className="flex gap-2"><button type="submit" className="px-4 py-2 bg-primary hover:bg-primary-hover text-white rounded-lg font-bold">Save</button><button type="button" onClick={() => setEditing(false)} className="px-4 py-2 border border-border-light dark:border-border-dark text-text-muted rounded-lg">Cancel</button></div>
                            </form>
                        ) : (
                            <>
                                <div className="flex items-center gap-3 mb-2">
                                    <h3 className="text-2xl font-bold text-text-main dark:text-text-light">{user.name}</h3>
                                    <span className={`px-2 py-1 rounded text-xs font-medium ${user.is_admin ? 'bg-purple-500/20 text-purple-400' : user.is_creator ? 'bg-blue-500/20 text-blue-400' : 'bg-gray-500/20 text-gray-400'}`}>{user.is_admin ? 'Admin' : user.is_creator ? 'Creator' : 'Reader'}</span>
                                    {user.is_banned && <span className="px-2 py-1 rounded text-xs font-medium bg-red-500/20 text-red-400">Banned</span>}
                                </div>
                                <p className="text-text-muted mb-4">{user.email}</p>
                                <button onClick={() => setEditing(true)} className="px-4 py-2 bg-surface-variant dark:bg-surface-dark hover:bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light rounded-lg text-sm">Edit Profile</button>
                            </>
                        )}
                    </div>
                </div>
            </div>

            {/* Stats Grid */}
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                <div className="glass-panel rounded-xl p-4 text-center"><div className="text-3xl font-bold text-yellow-400">{(user.coin_balance || 0).toLocaleString()}</div><div className="text-text-muted text-sm">Biji Kopi</div></div>

                <div className="glass-panel rounded-xl p-4 text-center"><div className="text-3xl font-bold text-orange-400 flex items-center justify-center gap-1"><span className="material-symbols-outlined">local_fire_department</span>{user.current_streak || 0}</div><div className="text-text-muted text-sm">Day Streak</div></div>
                <div className="glass-panel rounded-xl p-4 text-center"><div className="text-3xl font-bold text-green-400">{user.created_at?.split('T')[0] || 'N/A'}</div><div className="text-text-muted text-sm">Joined</div></div>
            </div>

            {/* Activity Section */}
            <div className="glass-panel rounded-xl p-6">
                <h3 className="text-lg font-bold text-text-main dark:text-text-light mb-4">Recent Activity</h3>
                <div className="space-y-3">
                    <div className="flex items-center gap-3 p-3 bg-surface-variant dark:bg-surface-dark/30 rounded-lg"><span className="material-symbols-outlined text-primary">menu_book</span><div className="flex-1"><p className="text-text-main dark:text-text-light text-sm">Read "Filosofi Kopi"</p><p className="text-text-muted text-xs">2 hours ago</p></div></div>
                    <div className="flex items-center gap-3 p-3 bg-surface-variant dark:bg-surface-dark/30 rounded-lg"><span className="material-symbols-outlined text-green-400">emoji_events</span><div className="flex-1"><p className="text-text-main dark:text-text-light text-sm">Earned "Bookworm" achievement</p><p className="text-text-muted text-xs">1 day ago</p></div></div>
                    <div className="flex items-center gap-3 p-3 bg-surface-variant dark:bg-surface-dark/30 rounded-lg"><span className="material-symbols-outlined text-yellow-400">monetization_on</span><div className="flex-1"><p className="text-text-main dark:text-text-light text-sm">Purchased 500 coins</p><p className="text-text-muted text-xs">3 days ago</p></div></div>
                </div>
            </div>
        </div>
    )
}

export default UserDetail
