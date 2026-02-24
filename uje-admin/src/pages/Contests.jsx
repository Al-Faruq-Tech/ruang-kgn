import React, { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';

const Contests = () => {
    const [searchParams, setSearchParams] = useSearchParams();
    const [contests, setContests] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showModal, setShowModal] = useState(false);
    const [editingContest, setEditingContest] = useState(null);
    const [statusFilter, setStatusFilter] = useState(searchParams.get('status') || 'all');

    const [formData, setFormData] = useState({
        title: '',
        description: '',
        theme: '',
        category: 'cerpen',
        start_date: '',
        end_date: '',
        announcement_date: '',
        min_word_count: 500,
        max_word_count: '',
        rules: '',
        prizes: [{ rank: 1, title: 'Juara 1', reward: 'Badge + 1000 XP' }],
        status: 'draft'
    });

    const categories = [
        { value: 'cerpen', label: 'Cerpen' },
        { value: 'puisi', label: 'Puisi' },
        { value: 'artikel', label: 'Artikel' },
        { value: 'esai', label: 'Esai' },
        { value: 'best_practice', label: 'Best Practice' }
    ];

    const statuses = [
        { value: 'draft', label: 'Draft', color: 'bg-gray-500/10 text-gray-400 ring-gray-500/20' },
        { value: 'open', label: 'Buka', color: 'bg-green-500/10 text-green-400 ring-green-500/20' },
        { value: 'judging', label: 'Penilaian', color: 'bg-yellow-500/10 text-yellow-400 ring-yellow-500/20' },
        { value: 'completed', label: 'Selesai', color: 'bg-blue-500/10 text-blue-400 ring-blue-500/20' }
    ];

    useEffect(() => {
        fetchContests();
    }, [statusFilter]);

    const fetchContests = async () => {
        setLoading(true);
        try {
            const token = localStorage.getItem('admin_token');
            const url = statusFilter === 'all'
                ? '/api/v1/admin/contests'
                : `/api/v1/admin/contests?status=${statusFilter}`;
            const response = await fetch(url, {
                headers: { Authorization: `Bearer ${token}` }
            });
            const data = await response.json();
            setContests(data.data || []);
        } catch (error) {
            console.error('Error fetching contests:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            const token = localStorage.getItem('admin_token');
            const url = editingContest
                ? `/api/v1/admin/contests/${editingContest.id}`
                : '/api/v1/admin/contests';
            const method = editingContest ? 'PUT' : 'POST';

            // Clean up empty fields that might cause validation errors
            const payload = { ...formData };
            if (!payload.max_word_count) delete payload.max_word_count;
            if (!payload.min_word_count) delete payload.min_word_count;
            if (!payload.announcement_date) delete payload.announcement_date;
            if (!payload.theme) delete payload.theme;
            if (!payload.rules) delete payload.rules;

            const response = await fetch(url, {
                method,
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify(payload)
            });

            const data = await response.json();

            if (!response.ok) {
                let errorMessage = data.message || 'Terjadi kesalahan saat menyimpan lomba';
                if (data.errors) {
                    const errorList = Object.values(data.errors).flat().join('\n');
                    errorMessage += `\n${errorList}`;
                }
                throw new Error(errorMessage);
            }

            alert(editingContest ? 'Lomba berhasil diupdate!' : 'Lomba berhasil dibuat!');
            setShowModal(false);
            setEditingContest(null);
            resetForm();
            fetchContests();
        } catch (error) {
            console.error('Error saving contest:', error);
            alert(error.message);
        }
    };

    const handleDelete = async (id) => {
        if (!confirm('Hapus lomba ini?')) return;
        try {
            const token = localStorage.getItem('admin_token');
            const response = await fetch(`/api/v1/admin/contests/${id}`, {
                method: 'DELETE',
                headers: { Authorization: `Bearer ${token}` }
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || 'Terjadi kesalahan saat menghapus lomba');
            }

            alert('Lomba berhasil dihapus!');
            fetchContests();
        } catch (error) {
            console.error('Error deleting contest:', error);
            alert(error.message);
        }
    };

    const resetForm = () => {
        setFormData({
            title: '',
            description: '',
            theme: '',
            category: 'cerpen',
            start_date: '',
            end_date: '',
            announcement_date: '',
            min_word_count: 500,
            max_word_count: '',
            rules: '',
            prizes: [{ rank: 1, title: 'Juara 1', reward: 'Badge + 1000 XP' }],
            status: 'draft'
        });
    };

    const openEditModal = (contest) => {
        setEditingContest(contest);
        setFormData({
            title: contest.title,
            description: contest.description,
            theme: contest.theme || '',
            category: contest.category,
            start_date: contest.start_date?.split('T')[0] || '',
            end_date: contest.end_date?.split('T')[0] || '',
            announcement_date: contest.announcement_date?.split('T')[0] || '',
            min_word_count: contest.min_word_count || 500,
            max_word_count: contest.max_word_count || '',
            rules: contest.rules || '',
            prizes: contest.prizes || [{ rank: 1, title: 'Juara 1', reward: 'Badge + 1000 XP' }],
            status: contest.status
        });
        setShowModal(true);
    };

    const formatDate = (dateStr) => {
        if (!dateStr) return '-';
        return new Date(dateStr).toLocaleDateString('id-ID', {
            day: 'numeric',
            month: 'short',
            year: 'numeric'
        });
    };

    return (
        <div className="space-y-8 max-w-7xl mx-auto pb-8 animate-fade-in-up">
            {/* Header */}
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Kelola Lomba</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">Buat dan kelola lomba menulis</p>
                </div>
                <button
                    onClick={() => {
                        resetForm();
                        setEditingContest(null);
                        setShowModal(true);
                    }}
                    className="md-button md-button-primary flex items-center gap-2 px-5 shadow-lg shadow-primary/20 text-sm h-11"
                >
                    <span className="material-symbols-outlined text-[18px]">add</span>
                    Buat Lomba
                </button>
            </div>

            {/* Filters */}
            <div className="glass-panel rounded-xl p-4 flex flex-wrap gap-2">
                {[{ value: 'all', label: 'Semua' }, ...statuses].map((s) => (
                    <button
                        key={s.value}
                        onClick={() => {
                            setStatusFilter(s.value);
                            setSearchParams(s.value === 'all' ? {} : { status: s.value });
                        }}
                        className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${statusFilter === s.value
                            ? 'bg-primary hover:bg-primary-hover text-white shadow-lg shadow-primary/20'
                            : 'bg-surface-variant dark:bg-surface-variant-dark text-text-muted hover:text-text-main dark:hover:text-text-light border border-border-light dark:border-border-dark'
                            }`}
                    >
                        {s.label}
                    </button>
                ))}
            </div>

            {/* Contest List */}
            {loading ? (
                <div className="flex items-center justify-center py-12">
                    <div className="w-10 h-10 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
                </div>
            ) : contests.length === 0 ? (
                <div className="glass-panel rounded-xl text-center py-12 text-text-muted">
                    <span className="material-symbols-outlined text-5xl mb-4 block opacity-50">assignment</span>
                    <p>Belum ada lomba</p>
                </div>
            ) : (
                <div className="grid gap-4">
                    {contests.map((contest) => (
                        <div
                            key={contest.id}
                            className="md-card rounded-xl p-6 hover:border-primary/30 transition-colors"
                        >
                            <div className="flex justify-between items-start">
                                <div className="flex-1">
                                    <div className="flex items-center gap-3 mb-2">
                                        <h3 className="text-lg font-semibold text-text-main dark:text-text-light">{contest.title}</h3>
                                        <span className={`inline-flex items-center px-2 py-1 rounded-full text-xs font-medium ring-1 ring-inset ${statuses.find(s => s.value === contest.status)?.color || 'bg-gray-500/10 text-gray-400 ring-gray-500/20'
                                            }`}>
                                            {statuses.find(s => s.value === contest.status)?.label || contest.status}
                                        </span>
                                        <span className="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-surface-variant dark:bg-surface-variant-dark text-text-muted ring-1 ring-inset ring-border-light dark:ring-border-dark">
                                            {categories.find(c => c.value === contest.category)?.label}
                                        </span>
                                    </div>
                                    <p className="text-text-muted text-sm mb-3 line-clamp-2">{contest.description}</p>
                                    <div className="flex gap-6 text-sm text-text-muted">
                                        <span className="flex items-center gap-1">
                                            <span className="material-symbols-outlined text-sm">calendar_today</span>
                                            {formatDate(contest.start_date)} - {formatDate(contest.end_date)}
                                        </span>
                                        <span className="flex items-center gap-1">
                                            <span className="material-symbols-outlined text-sm">group</span>
                                            {contest.submissions_count || 0} peserta
                                        </span>
                                    </div>
                                </div>
                                <div className="flex gap-2">
                                    <button
                                        onClick={() => openEditModal(contest)}
                                        className="p-1.5 rounded-lg hover:bg-surface-variant dark:hover:bg-surface-variant-dark text-text-muted hover:text-text-main dark:hover:text-text-light transition-colors"
                                        title="Edit"
                                    >
                                        <span className="material-symbols-outlined text-lg">edit</span>
                                    </button>
                                    <button
                                        onClick={() => handleDelete(contest.id)}
                                        className="p-1.5 rounded-lg hover:bg-surface-variant dark:hover:bg-surface-variant-dark text-text-muted hover:text-red-400 transition-colors"
                                        title="Hapus"
                                    >
                                        <span className="material-symbols-outlined text-lg">delete</span>
                                    </button>
                                </div>
                            </div>
                        </div>
                    ))}
                </div>
            )}

            {/* Modal */}
            {showModal && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div className="bg-surface-dark border border-border-light dark:border-border-dark rounded-xl w-full max-w-2xl max-h-[90vh] overflow-y-auto">
                        <div className="flex justify-between items-center p-6 border-b border-border-light dark:border-border-dark">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">
                                {editingContest ? 'Edit Lomba' : 'Buat Lomba Baru'}
                            </h3>
                            <button onClick={() => { setShowModal(false); setEditingContest(null); resetForm(); }} className="text-text-muted hover:text-text-main dark:hover:text-text-light">
                                <span className="material-symbols-outlined">close</span>
                            </button>
                        </div>
                        <form onSubmit={handleSubmit} className="p-6 space-y-4">
                            <div className="space-y-2">
                                <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Judul Lomba</label>
                                <input
                                    type="text"
                                    value={formData.title}
                                    onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                                    className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                    required
                                />
                            </div>

                            <div className="grid grid-cols-2 gap-4">
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Kategori</label>
                                    <select
                                        value={formData.category}
                                        onChange={(e) => setFormData({ ...formData, category: e.target.value })}
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                    >
                                        {categories.map((c) => (
                                            <option key={c.value} value={c.value}>{c.label}</option>
                                        ))}
                                    </select>
                                </div>
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Status</label>
                                    <select
                                        value={formData.status}
                                        onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                    >
                                        {statuses.map((s) => (
                                            <option key={s.value} value={s.value}>{s.label}</option>
                                        ))}
                                    </select>
                                </div>
                            </div>

                            <div className="space-y-2">
                                <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Deskripsi</label>
                                <textarea
                                    value={formData.description}
                                    onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                                    className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary h-24"
                                    required
                                />
                            </div>

                            <div className="grid grid-cols-2 gap-4">
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Tanggal Mulai</label>
                                    <input
                                        type="date"
                                        value={formData.start_date}
                                        onChange={(e) => setFormData({ ...formData, start_date: e.target.value })}
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                        required
                                    />
                                </div>
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Tanggal Selesai</label>
                                    <input
                                        type="date"
                                        value={formData.end_date}
                                        onChange={(e) => setFormData({ ...formData, end_date: e.target.value })}
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                        required
                                    />
                                </div>
                            </div>

                            <div className="grid grid-cols-2 gap-4">
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Min. Kata</label>
                                    <input
                                        type="number"
                                        value={formData.min_word_count}
                                        onChange={(e) => setFormData({ ...formData, min_word_count: parseInt(e.target.value) })}
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                    />
                                </div>
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Max. Kata (opsional)</label>
                                    <input
                                        type="number"
                                        value={formData.max_word_count}
                                        onChange={(e) => setFormData({ ...formData, max_word_count: e.target.value ? parseInt(e.target.value) : '' })}
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                    />
                                </div>
                            </div>

                            <div className="space-y-2">
                                <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Aturan (opsional)</label>
                                <textarea
                                    value={formData.rules}
                                    onChange={(e) => setFormData({ ...formData, rules: e.target.value })}
                                    className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary h-24"
                                    placeholder="Aturan lomba..."
                                />
                            </div>

                            <div className="flex justify-end gap-3 pt-4 border-t border-border-light dark:border-border-dark">
                                <button
                                    type="button"
                                    onClick={() => {
                                        setShowModal(false);
                                        setEditingContest(null);
                                        resetForm();
                                    }}
                                    className="px-4 py-2 rounded-lg border border-border-light dark:border-border-dark text-text-muted hover:text-text-main dark:hover:text-text-light transition-colors"
                                >
                                    Batal
                                </button>
                                <button
                                    type="submit"
                                    className="px-6 py-2 bg-primary hover:bg-primary-hover text-white rounded-lg font-bold transition-colors"
                                >
                                    {editingContest ? 'Simpan' : 'Buat Lomba'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Contests;
