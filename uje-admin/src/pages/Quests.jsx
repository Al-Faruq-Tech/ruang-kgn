import { useState, useEffect } from 'react'
import { questsApi } from '../services/api'
import { useToast } from '../context/ToastContext'

function Quests() {
    const { showToast } = useToast()
    const [quests, setQuests] = useState([])
    const [loading, setLoading] = useState(true)
    const [showForm, setShowForm] = useState(false)
    const [editingQuest, setEditingQuest] = useState(null)
    const [formData, setFormData] = useState({
        title: '',
        description: '',
        quest_type: 'daily',
        action_type: 'read_article',
        target: 1,
        reward: 50,
        reward_type: 'coins',
    })

    useEffect(() => {
        fetchQuests()
    }, [])

    const fetchQuests = async () => {
        try {
            setLoading(true)
            const response = await questsApi.getAll()
            setQuests(response.data.data || [])
        } catch (err) {
            console.error('Failed to fetch quests:', err)
            setQuests([
                { id: 1, title: 'Morning Reader', description: 'Read 3 articles before noon', quest_type: 'daily', target: 3, reward: 50, reward_type: 'coins', is_active: true },
                { id: 2, title: 'Daily Devotion', description: 'Read for 30 minutes today', quest_type: 'daily', target: 30, reward: 75, reward_type: 'coins', is_active: true },
            ])
        } finally {
            setLoading(false)
        }
    }

    const openCreateForm = () => {
        setEditingQuest(null)
        setFormData({ title: '', description: '', quest_type: 'daily', action_type: 'read_article', target: 1, reward: 50, reward_type: 'coins' })
        setShowForm(true)
    }

    const openEditForm = (quest) => {
        setEditingQuest(quest)
        setFormData({
            title: quest.title,
            description: quest.description,
            quest_type: quest.quest_type,
            action_type: quest.action_type || 'read_article',
            target: quest.target,
            reward: quest.reward,
            reward_type: quest.reward_type,
        })
        setShowForm(true)
    }

    const handleSubmit = async (e) => {
        e.preventDefault()
        try {
            if (editingQuest) {
                await questsApi.update(editingQuest.id, formData)
                showToast('Quest updated successfully', 'success')
            } else {
                await questsApi.create(formData)
                showToast('Quest created successfully', 'success')
            }
            setShowForm(false)
            setFormData({ title: '', description: '', quest_type: 'daily', action_type: 'read_article', target: 1, reward: 50, reward_type: 'coins' })
            fetchQuests()
        } catch (err) {
            console.error('Failed to save quest:', err)
            showToast('Failed to save quest', 'error')
        }
    }

    const toggleActive = async (quest) => {
        try {
            await questsApi.toggleActive(quest.id)
            fetchQuests()
        } catch (err) {
            console.error('Failed to toggle quest:', err)
        }
    }

    const deleteQuest = async (quest) => {
        if (!confirm(`Delete quest "${quest.title}"? This action cannot be undone.`)) return
        try {
            await questsApi.delete(quest.id)
            showToast('Quest deleted successfully', 'success')
            fetchQuests()
        } catch (err) {
            console.error('Failed to delete quest:', err)
            showToast('Failed to delete quest', 'error')
        }
    }

    return (
        <div className="max-w-6xl mx-auto flex flex-col gap-6">
            {/* Header */}
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Quest Configurator</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">Create and manage daily and weekly quests.</p>
                </div>
                <button
                    onClick={() => showForm ? setShowForm(false) : openCreateForm()}
                    className="md-button md-button-primary flex items-center gap-2 px-5 shadow-lg shadow-primary/20 text-sm h-11"
                >
                    <span className="material-symbols-outlined text-[18px]">{showForm ? 'close' : 'add'}</span>
                    {showForm ? 'Cancel' : 'Create Quest'}
                </button>
            </div>

            {/* Create/Edit Modal */}
            {showForm && (
                <div className="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 p-4">
                    <div className="bg-background dark:bg-background-dark border border-border-light dark:border-border-dark rounded-2xl w-full max-w-2xl max-h-[90vh] overflow-y-auto shadow-2xl">
                        <div className="p-6 border-b border-border-light dark:border-border-dark flex items-center justify-between sticky top-0 bg-background dark:bg-background-dark">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">{editingQuest ? 'Edit Quest' : 'Create New Quest'}</h3>
                            <button
                                onClick={() => setShowForm(false)}
                                className="p-2 hover:bg-surface-variant dark:bg-surface-dark rounded-lg transition-colors text-text-muted hover:text-text-main dark:text-text-light"
                            >
                                <span className="material-symbols-outlined">close</span>
                            </button>
                        </div>
                        <form onSubmit={handleSubmit} className="p-6">
                            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase">Title</label>
                                    <input
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                        placeholder="Quest title..."
                                        value={formData.title}
                                        onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                                        required
                                    />
                                </div>
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase">Type</label>
                                    <select
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                        value={formData.quest_type}
                                        onChange={(e) => setFormData({ ...formData, quest_type: e.target.value })}
                                    >
                                        <option value="daily">Daily</option>
                                        <option value="weekly">Weekly</option>
                                    </select>
                                </div>
                                <div className="md:col-span-2 space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase">Description</label>
                                    <textarea
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary resize-none"
                                        rows={2}
                                        placeholder="Quest description..."
                                        value={formData.description}
                                        onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                                        required
                                    />
                                </div>
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase">Action Type</label>
                                    <select
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary transition-all"
                                        value={formData.action_type}
                                        onChange={(e) => setFormData({ ...formData, action_type: e.target.value })}
                                    >
                                        <option value="read_article">Read Article</option>
                                        <option value="read_minutes">Read Minutes</option>
                                        <option value="share_quote">Share Quote</option>
                                        <option value="login_streak">Login Streak</option>
                                    </select>
                                </div>
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase">Target</label>
                                    <input
                                        type="number"
                                        min="1"
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary transition-all"
                                        value={formData.target}
                                        onChange={(e) => setFormData({ ...formData, target: parseInt(e.target.value) })}
                                    />
                                </div>
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase">Reward Amount</label>
                                    <input
                                        type="number"
                                        min="1"
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary transition-all"
                                        value={formData.reward}
                                        onChange={(e) => setFormData({ ...formData, reward: parseInt(e.target.value) })}
                                    />
                                </div>

                            </div>
                            <div className="flex justify-end gap-3 mt-6 pt-6 border-t border-border-light dark:border-border-dark">
                                <button
                                    type="button"
                                    onClick={() => setShowForm(false)}
                                    className="px-6 py-2.5 text-text-muted hover:text-text-main dark:text-text-light font-medium rounded-lg transition-colors"
                                >
                                    Cancel
                                </button>
                                <button type="submit" className="px-6 py-2.5 bg-primary hover:bg-primary-hover text-white font-bold rounded-lg transition-colors shadow-lg shadow-primary/20">
                                    {editingQuest ? 'Save Changes' : 'Create Quest'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {/* Quests Table */}
            <div className="md-card overflow-hidden">
                {loading ? (
                    <div className="flex items-center justify-center py-12">
                        <div className="w-10 h-10 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
                    </div>
                ) : (
                    <div className="overflow-x-auto">
                        <table className="w-full text-left border-collapse">
                            <thead className="">
                                <tr className="text-text-muted text-[10px] uppercase tracking-widest border-b border-border-light dark:border-border-dark bg-glass-surface">
                                    <th className="py-3 px-6 font-semibold">Quest</th>
                                    <th className="py-3 px-6 font-semibold">Type</th>
                                    <th className="py-3 px-6 font-semibold">Target</th>
                                    <th className="py-3 px-6 font-semibold">Reward</th>
                                    <th className="py-3 px-6 font-semibold">Status</th>
                                    <th className="py-3 px-6 font-semibold text-right">Actions</th>
                                </tr>
                            </thead>
                            <tbody className="divide-y divide-surface-light">
                                {quests.map((quest) => (
                                    <tr key={quest.id} className="hover:bg-surface-variant dark:bg-surface-dark/30 transition-colors">
                                        <td className="py-4 px-6">
                                            <p className="text-text-main dark:text-text-light font-medium">{quest.title}</p>
                                            <p className="text-text-muted text-xs line-clamp-1">{quest.description}</p>
                                        </td>
                                        <td className="py-4 px-6">
                                            <span className={`px-2 py-1 rounded text-xs font-medium ${quest.quest_type === 'daily' ? 'bg-blue-500/10 text-blue-400' : 'bg-purple-500/10 text-purple-400'}`}>
                                                {quest.quest_type}
                                            </span>
                                        </td>
                                        <td className="py-4 px-6 text-text-main dark:text-text-light">{quest.target}</td>
                                        <td className="py-4 px-6">
                                            <span className="text-primary font-medium">{quest.reward}</span>
                                            <span className="text-text-muted text-xs ml-1">Biji Kopi</span>
                                        </td>
                                        <td className="py-4 px-6">
                                            <button
                                                onClick={() => toggleActive(quest)}
                                                className={`relative inline-flex h-6 w-11 items-center rounded-full transition-colors ${quest.is_active ? 'bg-green-500' : 'bg-surface-variant dark:bg-surface-dark'}`}
                                            >
                                                <span className={`inline-block h-4 w-4 transform rounded-full bg-white transition-transform ${quest.is_active ? 'translate-x-6' : 'translate-x-1'}`} />
                                            </button>
                                        </td>
                                        <td className="py-4 px-6">
                                            <div className="flex justify-end gap-2">
                                                <button onClick={() => openEditForm(quest)} className="p-2 rounded-lg hover:bg-primary/10 text-text-muted hover:text-primary transition-colors">
                                                    <span className="material-symbols-outlined text-lg">edit</span>
                                                </button>
                                                <button
                                                    onClick={() => deleteQuest(quest)}
                                                    className="p-1.5 rounded-lg hover:bg-surface-variant dark:bg-surface-dark text-red-400 hover:text-red-300 transition-colors"
                                                >
                                                    <span className="material-symbols-outlined text-lg">delete</span>
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>
        </div>
    )
}

export default Quests
