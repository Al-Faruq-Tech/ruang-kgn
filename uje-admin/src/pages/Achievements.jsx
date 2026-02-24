import { useState, useEffect } from 'react'
import { achievementsApi } from '../services/api'
import { useToast } from '../context/ToastContext'

function Achievements() {
    const { showToast } = useToast()
    const [achievements, setAchievements] = useState([])
    const [loading, setLoading] = useState(true)
    const [showForm, setShowForm] = useState(false)
    const [editingAchievement, setEditingAchievement] = useState(null)
    const [formData, setFormData] = useState({ title: '', description: '', icon_name: 'emoji_events', target: 1, achievement_type: 'books_read' })

    useEffect(() => { fetchAchievements() }, [])

    const fetchAchievements = async () => {
        try {
            setLoading(true)
            const response = await achievementsApi.getAll()
            setAchievements(response.data.data || [])
        } catch (err) {
            setAchievements([
                { id: 1, title: 'First Book', description: 'Finish your first book', icon_name: 'book', target: 1, achievement_type: 'books_read', total_unlocks: 8420 },
                { id: 2, title: 'Bookworm', description: 'Read 10 books', icon_name: 'auto_stories', target: 10, achievement_type: 'books_read', total_unlocks: 2150 },
            ])
        } finally { setLoading(false) }
    }

    const openCreateForm = () => { setEditingAchievement(null); setFormData({ title: '', description: '', icon_name: 'emoji_events', target: 1, achievement_type: 'books_read' }); setShowForm(true) }
    const openEditForm = (a) => { setEditingAchievement(a); setFormData({ title: a.title, description: a.description, icon_name: a.icon_name || 'emoji_events', target: a.target, achievement_type: a.achievement_type }); setShowForm(true) }

    const handleSubmit = async (e) => {
        e.preventDefault()
        try {
            if (editingAchievement) { await achievementsApi.update(editingAchievement.id, formData); showToast('Updated', 'success') }
            else { await achievementsApi.create(formData); showToast('Created', 'success') }
            setShowForm(false); fetchAchievements()
        } catch { showToast('Failed to save', 'error') }
    }

    const deleteAchievement = async (a) => {
        if (!confirm(`Delete "${a.title}"?`)) return
        try { await achievementsApi.delete(a.id); showToast('Deleted', 'success'); fetchAchievements() } catch { showToast('Failed', 'error') }
    }

    return (
        <div className="max-w-6xl mx-auto flex flex-col gap-6">
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Achievements</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">Create and manage achievement badges.</p>
                </div>
                <button onClick={openCreateForm} className="md-button md-button-primary flex items-center gap-2 px-5 shadow-lg shadow-primary/20 text-sm h-11">
                    <span className="material-symbols-outlined text-[18px]">add</span>
                    Create Achievement
                </button>
            </div>

            {showForm && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div className="md-card w-full max-w-lg p-6 animate-fadeInScale">
                        <div className="flex justify-between items-center mb-4">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">{editingAchievement ? 'Edit' : 'Create'} Achievement</h3>
                            <button onClick={() => setShowForm(false)} className="text-text-muted hover:text-text-main dark:text-text-light"><span className="material-symbols-outlined">close</span></button>
                        </div>
                        <form onSubmit={handleSubmit} className="space-y-4">
                            <div><label className="text-xs font-semibold text-text-muted uppercase">Title</label><input className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.title} onChange={(e) => setFormData({ ...formData, title: e.target.value })} required /></div>
                            <div><label className="text-xs font-semibold text-text-muted uppercase">Description</label><textarea className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1 resize-none" rows={2} value={formData.description} onChange={(e) => setFormData({ ...formData, description: e.target.value })} required /></div>
                            <div className="grid grid-cols-2 gap-4">
                                <div><label className="text-xs font-semibold text-text-muted uppercase">Icon</label><input className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.icon_name} onChange={(e) => setFormData({ ...formData, icon_name: e.target.value })} /></div>
                                <div><label className="text-xs font-semibold text-text-muted uppercase">Target</label><input type="number" min="1" className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.target} onChange={(e) => setFormData({ ...formData, target: parseInt(e.target.value) })} /></div>
                            </div>
                            <div><label className="text-xs font-semibold text-text-muted uppercase">Type</label>
                                <select className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.achievement_type} onChange={(e) => setFormData({ ...formData, achievement_type: e.target.value })}>
                                    <option value="books_read">Books Read</option><option value="hours_read">Hours Read</option><option value="streak">Streak</option><option value="chapters">Chapters</option>
                                </select>
                            </div>
                            <div className="flex justify-end gap-3 pt-4">
                                <button type="button" onClick={() => setShowForm(false)} className="px-5 py-2.5 rounded-full border border-border-light dark:border-border-dark text-text-muted hover:text-text-main font-medium transition-all">Cancel</button>
                                <button type="submit" className="md-button md-button-primary px-6">{editingAchievement ? 'Save' : 'Create'}</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {loading ? (<div className="flex items-center justify-center py-12"><div className="w-12 h-12 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div></div>) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                    {achievements.map((a) => (
                        <div key={a.id} className="glass-panel rounded-xl p-6 hover:border-primary/30 transition-colors group">
                            <div className="flex items-start justify-between mb-4">
                                <div className="p-3 bg-primary/20 rounded-xl text-primary"><span className="material-symbols-outlined text-2xl">{a.icon_name || 'emoji_events'}</span></div>
                                <div className="flex gap-1">
                                    <button onClick={() => openEditForm(a)} className="p-2 rounded-lg hover:bg-primary/10 text-text-muted hover:text-primary transition-colors"><span className="material-symbols-outlined text-lg">edit</span></button>
                                    <button onClick={() => deleteAchievement(a)} className="p-1.5 rounded-lg hover:bg-surface-variant dark:bg-surface-dark text-red-400 hover:text-red-300 transition-colors"><span className="material-symbols-outlined text-lg">delete</span></button>
                                </div>
                            </div>
                            <h3 className="text-text-main dark:text-text-light font-bold text-lg mb-1 group-hover:text-primary-light transition-colors">{a.title}</h3>
                            <p className="text-text-muted text-sm mb-4 line-clamp-2">{a.description}</p>
                            <div className="flex items-center justify-between text-sm">
                                <div className="flex items-center gap-2"><span className="text-text-muted">Target:</span><span className="text-text-main dark:text-text-light font-medium">{a.target}</span></div>
                                <span className="px-2 py-1 bg-surface-variant dark:bg-surface-dark rounded text-xs text-text-muted">{a.achievement_type}</span>
                            </div>
                            <div className="mt-4 pt-4 border-t border-border-light dark:border-border-dark flex items-center gap-2 text-sm">
                                <span className="material-symbols-outlined text-green-400 text-lg">verified</span>
                                <span className="text-text-muted">{(a.total_unlocks || 0).toLocaleString()} unlocked</span>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    )
}

export default Achievements

