import { useState, useEffect } from 'react'
import { coinPackagesApi } from '../services/api'
import { useToast } from '../context/ToastContext'

function CoinPackages() {
    const { showToast } = useToast()
    const [packages, setPackages] = useState([])
    const [loading, setLoading] = useState(true)
    const [showForm, setShowForm] = useState(false)
    const [editingPackage, setEditingPackage] = useState(null)
    const [formData, setFormData] = useState({ name: '', coins: 100, bonus_coins: 0, price: 10000, is_popular: false })

    useEffect(() => { fetchPackages() }, [])

    const fetchPackages = async () => {
        try {
            setLoading(true)
            const response = await coinPackagesApi.getAll()
            setPackages(response.data.data || [])
        } catch {
            setPackages([
                { id: 1, name: 'Starter Pack', coins: 100, bonus_coins: 0, price: 15000, is_popular: false },
                { id: 2, name: 'Value Pack', coins: 500, bonus_coins: 50, price: 65000, is_popular: true },
            ])
        } finally { setLoading(false) }
    }

    const openCreateForm = () => { setEditingPackage(null); setFormData({ name: '', coins: 100, bonus_coins: 0, price: 10000, is_popular: false }); setShowForm(true) }
    const openEditForm = (p) => { setEditingPackage(p); setFormData({ name: p.name, coins: p.coins, bonus_coins: p.bonus_coins || 0, price: p.price, is_popular: p.is_popular }); setShowForm(true) }

    const handleSubmit = async (e) => {
        e.preventDefault()
        try {
            if (editingPackage) { await coinPackagesApi.update(editingPackage.id, formData); showToast('Updated', 'success') }
            else { await coinPackagesApi.create(formData); showToast('Created', 'success') }
            setShowForm(false); fetchPackages()
        } catch { showToast('Failed to save', 'error') }
    }

    const togglePopular = async (p) => { try { await coinPackagesApi.togglePopular(p.id); fetchPackages() } catch { showToast('Failed', 'error') } }
    const deletePackage = async (p) => {
        if (!confirm(`Delete "${p.name}"?`)) return
        try { await coinPackagesApi.delete(p.id); showToast('Deleted', 'success'); fetchPackages() } catch { showToast('Failed', 'error') }
    }

    const formatPrice = (p) => new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR', minimumFractionDigits: 0 }).format(p)

    return (
        <div className="max-w-5xl mx-auto flex flex-col gap-6">
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Coin Packages</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">Manage in-app purchase packages.</p>
                </div>
                <button onClick={openCreateForm} className="md-button md-button-primary flex items-center gap-2 px-5 shadow-lg shadow-primary/20 text-sm h-11">
                    <span className="material-symbols-outlined text-[18px]">add</span>
                    Add Package
                </button>
            </div>

            {showForm && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div className="md-card w-full max-w-lg p-6 animate-fadeInScale">
                        <div className="flex justify-between items-center mb-4">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">{editingPackage ? 'Edit' : 'Add'} Package</h3>
                            <button onClick={() => setShowForm(false)} className="text-text-muted hover:text-text-main dark:text-text-light"><span className="material-symbols-outlined">close</span></button>
                        </div>
                        <form onSubmit={handleSubmit} className="space-y-4">
                            <div><label className="text-xs font-semibold text-text-muted uppercase">Name</label><input className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.name} onChange={(e) => setFormData({ ...formData, name: e.target.value })} required /></div>
                            <div className="grid grid-cols-2 gap-4">
                                <div><label className="text-xs font-semibold text-text-muted uppercase">Coins</label><input type="number" min="1" className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.coins} onChange={(e) => setFormData({ ...formData, coins: parseInt(e.target.value) })} required /></div>
                                <div><label className="text-xs font-semibold text-text-muted uppercase">Bonus Coins</label><input type="number" min="0" className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.bonus_coins} onChange={(e) => setFormData({ ...formData, bonus_coins: parseInt(e.target.value) })} /></div>
                            </div>
                            <div><label className="text-xs font-semibold text-text-muted uppercase">Price (IDR)</label><input type="number" min="0" className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light mt-1" value={formData.price} onChange={(e) => setFormData({ ...formData, price: parseInt(e.target.value) })} required /></div>
                            <label className="flex items-center gap-3 p-3 bg-surface-variant dark:bg-surface-variant-dark rounded-lg cursor-pointer"><input type="checkbox" checked={formData.is_popular} onChange={(e) => setFormData({ ...formData, is_popular: e.target.checked })} className="w-4 h-4 accent-primary" /><span className="text-text-main dark:text-text-light text-sm">Mark as Popular</span></label>
                            <div className="flex justify-end gap-3 pt-4">
                                <button type="button" onClick={() => setShowForm(false)} className="px-5 py-2.5 rounded-full border border-border-light dark:border-border-dark text-text-muted hover:text-text-main font-medium transition-all">Cancel</button>
                                <button type="submit" className="md-button md-button-primary px-6">{editingPackage ? 'Save' : 'Create'}</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {loading ? (<div className="flex items-center justify-center py-12"><div className="w-12 h-12 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div></div>) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
                    {packages.map((p) => (
                        <div key={p.id} className={`glass-panel rounded-xl p-6 relative ${p.is_popular ? 'ring-2 ring-yellow-500' : ''}`}>
                            {p.is_popular && <div className="absolute -top-3 left-1/2 -translate-x-1/2 px-3 py-1 bg-gradient-to-r from-yellow-500 to-amber-500 text-black text-xs font-bold rounded-full">POPULAR</div>}
                            <div className="text-center mb-4">
                                <div className="text-4xl font-bold text-text-main dark:text-text-light">{p.coins.toLocaleString()}</div>
                                <div className="text-text-muted text-sm">coins</div>
                                {p.bonus_coins > 0 && <div className="text-green-400 text-sm font-medium mt-1">+{p.bonus_coins} bonus</div>}
                            </div>
                            <div className="text-center mb-4"><div className="text-xl font-bold text-primary">{formatPrice(p.price)}</div></div>
                            <div className="flex flex-col gap-2">
                                <button onClick={() => togglePopular(p)} className={`w-full py-2 rounded-lg text-sm font-medium transition-colors ${p.is_popular ? 'bg-yellow-500/20 text-yellow-400' : 'bg-surface-variant dark:bg-surface-dark text-text-muted hover:text-text-main dark:text-text-light'}`}>{p.is_popular ? '★ Popular' : 'Set Popular'}</button>
                                <div className="flex gap-2">
                                    <button onClick={() => openEditForm(p)} className="flex-1 py-2 rounded-lg bg-surface-variant dark:bg-surface-dark text-text-muted hover:text-text-main dark:text-text-light text-sm">Edit</button>
                                    <button onClick={() => deletePackage(p)} className="flex-1 py-2 rounded-lg bg-red-500/10 text-red-400 hover:bg-red-500/20 text-sm">Delete</button>
                                </div>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    )
}

export default CoinPackages
