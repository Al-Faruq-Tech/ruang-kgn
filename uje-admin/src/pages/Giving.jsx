import React, { useState, useEffect } from 'react';

const Giving = () => {
    const [campaigns, setCampaigns] = useState([]);
    const [transactions, setTransactions] = useState([]);
    const [loading, setLoading] = useState(false);
    const [showModal, setShowModal] = useState(false);
    const [submitting, setSubmitting] = useState(false);
    const [errorMsg, setErrorMsg] = useState('');

    const [formData, setFormData] = useState({
        title: '',
        description: '',
        target_amount: '',
        end_date: ''
    });

    useEffect(() => {
        fetchData();
    }, []);

    const fetchData = async () => {
        setLoading(true);
        try {
            const token = localStorage.getItem('admin_token');
            const [campaignsRes, transactionsRes] = await Promise.all([
                fetch('/api/v1/admin/donations/campaigns', {
                    headers: { Authorization: `Bearer ${token}` }
                }),
                fetch('/api/v1/admin/donations/transactions', {
                    headers: { Authorization: `Bearer ${token}` }
                })
            ]);

            const campaignsData = await campaignsRes.json();
            const transactionsData = await transactionsRes.json();

            if (campaignsData.status === 'success') {
                setCampaigns(campaignsData.data || []);
            }
            if (transactionsData.status === 'success') {
                setTransactions(transactionsData.data || []);
            }
        } catch (error) {
            console.error('Error fetching giving data:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleCreateCampaign = async (e) => {
        e.preventDefault();
        setSubmitting(true);
        setErrorMsg('');

        try {
            const token = localStorage.getItem('admin_token');
            const response = await fetch('/api/v1/admin/donations/campaigns', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify({
                    title: formData.title,
                    description: formData.description,
                    target_amount: parseFloat(formData.target_amount),
                    end_date: formData.end_date || null
                })
            });

            const data = await response.json();

            if (!response.ok || data.status !== 'success') {
                throw new Error(data.message || 'Terjadi kesalahan saat membuat program donasi');
            }

            alert('Program donasi berhasil dibuat!');
            setShowModal(false);
            setFormData({ title: '', description: '', target_amount: '', end_date: '' });
            fetchData();
        } catch (error) {
            setErrorMsg(error.message);
        } finally {
            setSubmitting(false);
        }
    };

    const formatCurrency = (amount) => {
        return new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR', maximumFractionDigits: 0 }).format(amount || 0);
    };

    // Calculate totals for stats
    const totalCollected = campaigns.reduce((sum, camp) => sum + parseFloat(camp.current_amount || 0), 0);
    const activeCampaignsCount = campaigns.filter(c => c.status === 'active').length;
    // Donors count approach (sum of unique donors if possible, or sum of donors_count)
    const totalDonors = campaigns.reduce((sum, camp) => sum + parseInt(camp.donors_count || 0), 0);

    return (
        <div className="space-y-8 max-w-7xl mx-auto pb-8 animate-fade-in-up">
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Kotak Amal & Wakaf</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">Kelola program donasi dan pantau transaksi</p>
                </div>
                <button
                    onClick={() => setShowModal(true)}
                    className="flex items-center gap-2 h-10 px-4 rounded-lg bg-green-600 hover:bg-green-700 text-white text-sm font-bold shadow-lg shadow-green-600/20 transition-colors"
                >
                    <span className="material-symbols-outlined text-[18px]">add_circle</span>
                    Program Baru
                </button>
            </div>

            {/* Campaign Summary Cards */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                <div className="md-card p-6 bg-gradient-to-br from-green-600 to-green-800 text-white rounded-2xl">
                    <div className="flex justify-between items-start mb-4">
                        <div className="p-2 bg-white/20 rounded-lg">
                            <span className="material-symbols-outlined text-3xl">account_balance_wallet</span>
                        </div>
                    </div>
                    <div>
                        <p className="text-green-100 text-sm font-medium">Total Dana Terkumpul</p>
                        <p className="text-3xl font-bold mt-1">{formatCurrency(totalCollected)}</p>
                    </div>
                </div>
                <div className="md-card p-6 rounded-2xl relative overflow-hidden group">
                    <div className="absolute top-0 right-0 p-4 opacity-10 group-hover:opacity-20 transition-opacity">
                        <span className="material-symbols-outlined text-6xl text-primary">volunteer_activism</span>
                    </div>
                    <div className="relative z-10">
                        <div className="p-2 bg-primary/10 w-fit rounded-lg text-primary mb-4">
                            <span className="material-symbols-outlined">campaign</span>
                        </div>
                        <p className="text-text-muted text-sm font-medium">Program Aktif</p>
                        <p className="text-3xl font-bold text-text-main dark:text-text-light mt-1">{activeCampaignsCount} Program</p>
                    </div>
                </div>
                <div className="md-card p-6 rounded-2xl relative overflow-hidden group">
                    <div className="absolute top-0 right-0 p-4 opacity-10 group-hover:opacity-20 transition-opacity">
                        <span className="material-symbols-outlined text-6xl text-blue-500">group</span>
                    </div>
                    <div className="relative z-10">
                        <div className="p-2 bg-blue-500/10 w-fit rounded-lg text-blue-500 mb-4">
                            <span className="material-symbols-outlined">favorite</span>
                        </div>
                        <p className="text-text-muted text-sm font-medium">Total Donatur</p>
                        <p className="text-3xl font-bold text-text-main dark:text-text-light mt-1">{totalDonors} Kasus</p>
                    </div>
                </div>
            </div>

            {/* Campaigns List */}
            <h3 className="text-xl font-bold text-text-main dark:text-text-light mt-4">Program Donasi</h3>

            {loading ? (
                <div className="flex items-center justify-center py-12">
                    <div className="w-10 h-10 border-4 border-green-600/30 border-t-green-600 rounded-full animate-spin"></div>
                </div>
            ) : campaigns.length === 0 ? (
                <div className="glass-panel rounded-xl text-center py-12 text-text-muted">
                    <span className="material-symbols-outlined text-5xl mb-4 block opacity-50">volunteer_activism</span>
                    <p>Belum ada program donasi</p>
                </div>
            ) : (
                <div className="grid gap-6 md:grid-cols-2">
                    {campaigns.map((campaign) => {
                        const current = parseFloat(campaign.current_amount || 0);
                        const target = parseFloat(campaign.target_amount || 1);
                        const percentage = Math.min(100, Math.round((current / target) * 100));
                        return (
                            <div key={campaign.id} className="md-card rounded-2xl overflow-hidden shadow-sm hover:shadow-md transition-shadow">
                                <div className="h-2 bg-surface-variant dark:bg-surface-variant-dark relative">
                                    <div
                                        className={`absolute top-0 left-0 h-full ${campaign.status === 'completed' ? 'bg-blue-500' : 'bg-green-500'}`}
                                        style={{ width: `${percentage}%` }}
                                    ></div>
                                </div>
                                <div className="p-6">
                                    <div className="flex justify-between items-start mb-2">
                                        <h4 className="font-bold text-lg text-text-main dark:text-text-light line-clamp-1">{campaign.title}</h4>
                                        <span className={`px-2 py-1 rounded text-xs font-bold ${campaign.status === 'active' ? 'bg-green-500/10 text-green-500' : 'bg-blue-500/10 text-blue-500'
                                            }`}>
                                            {campaign.status.toUpperCase()}
                                        </span>
                                    </div>
                                    <p className="text-text-muted text-sm line-clamp-2 mb-6 h-10">{campaign.description}</p>

                                    <div className="flex justify-between items-end mb-1">
                                        <div>
                                            <p className="text-2xl font-bold text-green-600 dark:text-green-500">{formatCurrency(current)}</p>
                                            <p className="text-xs text-text-muted">terkumpul dari {formatCurrency(target)}</p>
                                        </div>
                                        <div className="text-right">
                                            <p className="text-xl font-bold text-text-main dark:text-text-light">{percentage}%</p>
                                        </div>
                                    </div>

                                    <div className="border-t border-border-light dark:border-border-dark pt-4 mt-6 flex justify-between text-xs text-text-muted">
                                        <span className="flex items-center gap-1 font-medium"><span className="material-symbols-outlined text-[16px]">group</span> {campaign.donors_count || 0} Donatur</span>
                                        <span className="flex items-center gap-1"><span className="material-symbols-outlined text-[16px]">event</span> Berakhir: {campaign.end_date ? new Date(campaign.end_date).toLocaleDateString() : 'Tidak dibatasi'}</span>
                                    </div>
                                </div>
                            </div>
                        );
                    })}
                </div>
            )}

            {/* Recent Transactions */}
            <h3 className="text-xl font-bold text-text-main dark:text-text-light mt-4">Transaksi Terbaru</h3>
            <div className="md-card rounded-2xl overflow-hidden">
                <div className="overflow-x-auto">
                    {loading ? (
                        <div className="flex items-center justify-center py-12">
                            <div className="w-8 h-8 border-4 border-green-600/30 border-t-green-600 rounded-full animate-spin"></div>
                        </div>
                    ) : transactions.length === 0 ? (
                        <div className="text-center py-8 text-text-muted text-sm">
                            Belum ada transaksi donasi
                        </div>
                    ) : (
                        <table className="w-full text-left">
                            <thead>
                                <tr className="text-text-muted text-xs uppercase tracking-wider border-b border-border-light dark:border-border-dark bg-surface-light dark:bg-surface-dark/50">
                                    <th className="px-6 py-4 font-medium">ID / Tanggal</th>
                                    <th className="px-6 py-4 font-medium">Donatur</th>
                                    <th className="px-6 py-4 font-medium">Program</th>
                                    <th className="px-6 py-4 font-medium">Nominal</th>
                                    <th className="px-6 py-4 font-medium">Status</th>
                                </tr>
                            </thead>
                            <tbody className="text-sm divide-y divide-surface-light">
                                {transactions.map(trx => (
                                    <tr key={trx.id} className="hover:bg-surface-variant dark:hover:bg-surface-dark/30 transition-colors">
                                        <td className="px-6 py-4">
                                            <div className="font-mono text-text-main dark:text-text-light">#{trx.id}</div>
                                            <div className="text-xs text-text-muted">{new Date(trx.created_at).toLocaleString('id-ID', { year: 'numeric', month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })}</div>
                                        </td>
                                        <td className="px-6 py-4 font-medium text-text-main dark:text-text-light">
                                            {trx.is_anonymous ? 'Hamba Allah' : (trx.user?.name || 'Anonim')}
                                        </td>
                                        <td className="px-6 py-4 text-text-muted">
                                            <div className="truncate max-w-[200px]">{trx.campaign?.title || 'Program Tidak Diketahui'}</div>
                                        </td>
                                        <td className="px-6 py-4 font-bold text-text-main dark:text-text-light">
                                            {formatCurrency(trx.amount)}
                                        </td>
                                        <td className="px-6 py-4">
                                            <span className={`px-2 py-1 rounded text-xs font-bold ${trx.status === 'success' ? 'bg-green-500/10 text-green-500' : trx.status === 'pending' ? 'bg-yellow-500/10 text-yellow-500' : 'bg-red-500/10 text-red-500'
                                                }`}>
                                                {trx.status.toUpperCase()}
                                            </span>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    )}
                </div>
            </div>

            {/* Modal Campaign */}
            {showModal && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div className="bg-surface-light dark:bg-surface-dark rounded-xl w-full max-w-lg border border-border-light dark:border-border-dark flex flex-col max-h-[90vh]">
                        <div className="flex justify-between items-center p-6 border-b border-border-light dark:border-border-dark shrink-0">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">Buat Program Donasi Baru</h3>
                            <button onClick={() => setShowModal(false)} className="text-text-muted hover:text-text-main dark:hover:text-text-light">
                                <span className="material-symbols-outlined">close</span>
                            </button>
                        </div>
                        <div className="p-6 overflow-y-auto">
                            {errorMsg && (
                                <div className="mb-4 p-3 bg-red-500/10 border border-red-500/20 text-red-500 rounded-lg text-sm">
                                    {errorMsg}
                                </div>
                            )}
                            <form id="campaign-form" onSubmit={handleCreateCampaign} className="space-y-4">
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Judul Program</label>
                                    <input
                                        type="text"
                                        value={formData.title}
                                        onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-green-500/50 focus:border-green-500"
                                        required
                                        disabled={submitting}
                                    />
                                </div>
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Deskripsi Singkat</label>
                                    <textarea
                                        value={formData.description}
                                        onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-green-500/50 focus:border-green-500 h-24"
                                        required
                                        disabled={submitting}
                                    />
                                </div>
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Target Dana (Rp)</label>
                                    <input
                                        type="number"
                                        value={formData.target_amount}
                                        onChange={(e) => setFormData({ ...formData, target_amount: e.target.value })}
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-green-500/50 focus:border-green-500"
                                        required
                                        min="1000"
                                        disabled={submitting}
                                    />
                                </div>
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Batas Waktu (Opsional)</label>
                                    <input
                                        type="date"
                                        value={formData.end_date}
                                        onChange={(e) => setFormData({ ...formData, end_date: e.target.value })}
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-green-500/50 focus:border-green-500 form-input-date"
                                        disabled={submitting}
                                    />
                                </div>
                            </form>
                        </div>
                        <div className="p-6 border-t border-border-light dark:border-border-dark flex justify-end gap-3 shrink-0">
                            <button
                                onClick={() => setShowModal(false)}
                                type="button"
                                className="px-4 py-2 border border-border-light dark:border-border-dark rounded-lg text-text-muted hover:text-text-main dark:hover:text-text-light"
                                disabled={submitting}
                            >
                                Batal
                            </button>
                            <button
                                type="submit"
                                form="campaign-form"
                                className="px-6 py-2 bg-green-600 hover:bg-green-700 text-white font-bold rounded-lg shadow-lg shadow-green-600/20 disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-2"
                                disabled={submitting}
                            >
                                {submitting && <div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></div>}
                                Simpan Program
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Giving;

