import { useState, useEffect } from 'react'
import { rewardsApi } from '../services/api'
import { useToast } from '../context/ToastContext'

function Rewards() {
    const { showToast } = useToast()
    const [rewards, setRewards] = useState([])
    const [loading, setLoading] = useState(true)
    const [filter, setFilter] = useState('all')
    const [showForm, setShowForm] = useState(false)
    const [editingReward, setEditingReward] = useState(null)
    const [formData, setFormData] = useState({ name: '', description: '', point_cost: 100, reward_type: 'digital', stock: null })

    useEffect(() => { fetchRewards() }, [filter])

    const fetchRewards = async () => {
        try {
            setLoading(true)
            const params = {}
            if (filter !== 'all') { if (filter === 'low_stock') params.low_stock = true; else params.reward_type = filter }
            const response = await rewardsApi.getAll(params)
            setRewards(response.data.data || [])
        } catch {
            setRewards([
                { id: 1, name: 'Premium eBook', description: 'Exclusive digital copy', point_cost: 500, reward_type: 'digital', stock: null },
                { id: 2, name: 'Ruang KGN Coffee Mug', description: 'Limited edition mug', point_cost: 1200, reward_type: 'physical', stock: 45 },
            ])
        } finally { setLoading(false) }
    }

    const openCreateForm = () => { setEditingReward(null); setFormData({ name: '', description: '', point_cost: 100, reward_type: 'digital', stock: null }); setShowForm(true) }
    const openEditForm = (r) => { setEditingReward(r); setFormData({ name: r.name, description: r.description, point_cost: r.point_cost, reward_type: r.reward_type, stock: r.stock }); setShowForm(true) }

    const handleSubmit = async (e) => {
        e.preventDefault()
        try {
            if (editingReward) { await rewardsApi.update(editingReward.id, formData); showToast('Updated', 'success') }
            else { await rewardsApi.create(formData); showToast('Created', 'success') }
            setShowForm(false); fetchRewards()
        } catch { showToast('Failed to save', 'error') }
    }

    const deleteReward = async (r) => {
        if (!confirm(`Delete "${r.name}"?`)) return
        try { await rewardsApi.delete(r.id); showToast('Deleted', 'success'); fetchRewards() } catch { showToast('Failed', 'error') }
    }

    const filters = [{ key: 'all', label: 'All' }, { key: 'digital', label: 'Digital' }, { key: 'physical', label: 'Physical' }, { key: 'low_stock', label: 'Low Stock' }]

    return (
        <div className="max-w-6xl mx-auto flex flex-col gap-6">
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Reward Store</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">Manage redeemable rewards and merchandise.</p>
                </div>
                <button onClick={openCreateForm} className="md-button md-button-primary flex items-center gap-2 px-5 shadow-lg shadow-primary/20 text-sm h-11">
                    <span className="material-symbols-outlined text-[18px]">add</span>
                    Add Reward
                </button>
            </div>

            <div className="flex gap-2 flex-wrap">
                {filters.map((f) => (
                    <button key={f.key} onClick={() => setFilter(f.key)} className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${filter === f.key ? 'bg-primary text-white' : 'bg-surface-variant dark:bg-surface-variant-dark text-text-muted hover:text-white border border-border-light dark:border-border-dark'}`}>{f.label}</button>
                ))}
            </div>

            {showForm && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div className="md-card w-full max-w-lg p-6 animate-fadeInScale">
                        <div className="flex justify-between items-center mb-4">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">{editingReward ? 'Edit' : 'Add'} Reward</h3>
                            <button onClick={() => setShowForm(false)} className="text-text-muted hover:text-text-main dark:text-text-light"><span className="material-symbols-outlined">close</span></button>
                        </div>
                        <form onSubmit={handleSubmit} className="space-y-4">
                            <div><label className="text-xs font-semibold text-text-muted uppercase">Name</label><input className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.name} onChange={(e) => setFormData({ ...formData, name: e.target.value })} required /></div>
                            <div><label className="text-xs font-semibold text-text-muted uppercase">Description</label><textarea className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1 resize-none" rows={2} value={formData.description} onChange={(e) => setFormData({ ...formData, description: e.target.value })} /></div>
                            <div className="grid grid-cols-2 gap-4">
                                <div><label className="text-xs font-semibold text-text-muted uppercase">Price (Biji Kopi)</label><input type="number" min="1" className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.point_cost} onChange={(e) => setFormData({ ...formData, point_cost: parseInt(e.target.value) })} required /></div>
                                <div><label className="text-xs font-semibold text-text-muted uppercase">Stock (blank=unlimited)</label><input type="number" min="0" className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.stock || ''} onChange={(e) => setFormData({ ...formData, stock: e.target.value ? parseInt(e.target.value) : null })} /></div>
                            </div>
                            <div><label className="text-xs font-semibold text-text-muted uppercase">Type</label>
                                <select className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.reward_type} onChange={(e) => setFormData({ ...formData, reward_type: e.target.value })}>
                                    <option value="digital">Digital</option><option value="physical">Physical</option><option value="discount">Discount</option>
                                </select>
                            </div>
                            <div className="flex justify-end gap-3 pt-4">
                                <button type="button" onClick={() => setShowForm(false)} className="px-5 py-2.5 rounded-full border border-border-light dark:border-border-dark text-text-muted hover:text-text-main font-medium transition-all">Cancel</button>
                                <button type="submit" className="md-button md-button-primary px-6">{editingReward ? 'Save' : 'Create'}</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {loading ? (<div className="flex items-center justify-center py-12"><div className="w-12 h-12 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div></div>) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                    {rewards.map((r) => (
                        <div key={r.id} className="glass-panel rounded-xl p-6 hover:border-primary/30 transition-colors group">
                            <div className="flex items-start justify-between mb-4">
                                <span className={`px-2 py-1 rounded text-xs font-medium ${r.reward_type === 'digital' ? 'bg-blue-500/10 text-blue-400' : r.reward_type === 'physical' ? 'bg-green-500/10 text-green-400' : 'bg-purple-500/10 text-purple-400'}`}>{r.reward_type}</span>
                                <div className="flex gap-1">
                                    <button onClick={() => openEditForm(r)} className="p-2 rounded-lg hover:bg-primary/10 text-text-muted hover:text-primary transition-colors"><span className="material-symbols-outlined text-lg">edit</span></button>
                                    <button onClick={() => deleteReward(r)} className="p-1.5 rounded-lg hover:bg-surface-variant dark:bg-surface-dark text-red-400 hover:text-red-300 transition-colors"><span className="material-symbols-outlined text-lg">delete</span></button>
                                </div>
                            </div>
                            <h3 className="text-text-main dark:text-text-light font-bold text-lg mb-2 group-hover:text-primary-light transition-colors">{r.name}</h3>
                            <p className="text-text-muted text-sm mb-4 line-clamp-2">{r.description}</p>
                            <div className="flex items-center justify-between">
                                <div className="flex items-center gap-1 text-primary font-bold"><span className="material-symbols-outlined text-sm">monetization_on</span>{r.point_cost.toLocaleString()} Biji Kopi</div>
                                <span className={`text-xs ${r.stock === null ? 'text-green-400' : r.stock < 10 ? 'text-red-400' : 'text-text-muted'}`}>{r.stock === null ? '∞ Stock' : `${r.stock} left`}</span>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    )
}

export default Rewards
