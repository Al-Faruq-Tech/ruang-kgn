import React, { useState, useEffect } from 'react';

const BedahKarya = () => {
    const [activeTab, setActiveTab] = useState('pending');
    const [submissions, setSubmissions] = useState([]);
    const [loading, setLoading] = useState(false);
    const [selectedSubmission, setSelectedSubmission] = useState(null);

    // Mock data for UI development
    const MOCK_DATA = [
        {
            id: 1,
            author: 'Ahmad Faisal',
            title: 'Membangun Kebiasaan Membaca di Era Digital',
            content: 'Di era digital ini, perhatian kita sering terganggu oleh notifikasi...',
            submitted_at: '2023-11-15T10:30:00Z',
            status: 'pending',
        },
        {
            id: 2,
            author: 'Siti Aminah',
            title: 'Resensi Buku: Laskar Pelangi',
            content: 'Novel Laskar Pelangi karya Andrea Hirata adalah sebuah karya monumental...',
            submitted_at: '2023-11-14T14:45:00Z',
            status: 'reviewed',
            feedback: 'Analisis yang bagus, namun perlu ditambahkan perbandingan dengan karya lain.',
            reviewer: 'Admin Uje'
        },
        {
            id: 3,
            author: 'Budi Santoso',
            title: 'Pentingnya Literasi Keuangan Sejak Dini',
            content: 'Banyak pemuda saat ini terjebak utang karena kurangnya literasi keuangan...',
            submitted_at: '2023-11-10T09:15:00Z',
            status: 'approved',
            feedback: 'Tulisan yang sangat inspiratif dan relevan. Layak dipublikasikan.',
            reviewer: 'Admin KGN'
        }
    ];

    useEffect(() => {
        fetchSubmissions();
    }, [activeTab]);

    const fetchSubmissions = async () => {
        setLoading(true);
        try {
            // In a real app, fetch from API with status filter
            // const token = localStorage.getItem('admin_token');
            // const response = await fetch(`/api/v1/admin/bedah-karya?status=${activeTab}`, {
            //     headers: { Authorization: `Bearer ${token}` }
            // });
            // const data = await response.json();

            // Using mock data for now
            setTimeout(() => {
                const filtered = MOCK_DATA.filter(item => item.status === activeTab);
                setSubmissions(filtered);
                setLoading(false);
            }, 500);
        } catch (error) {
            console.error('Error fetching submissions:', error);
            setLoading(false);
        }
    };

    const handleStatusChange = async (id, newStatus, feedback = '') => {
        try {
            // In a real app, update via API
            // await fetch(`/api/v1/admin/bedah-karya/${id}/status`, {
            //     method: 'PUT',
            //     headers: { 'Content-Type': 'application/json', ... }
            //     body: JSON.stringify({ status: newStatus, feedback })
            // });

            alert(`Berhasil memperbarui status menjadi ${newStatus}`);
            setSelectedSubmission(null);
            fetchSubmissions(); // refresh list
        } catch (error) {
            console.error('Error updating status:', error);
        }
    };

    return (
        <div className="space-y-8 max-w-7xl mx-auto pb-8 animate-fade-in-up">
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Program Bedah Karya</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">Review dan berikan masukan untuk tulisan member</p>
                </div>
            </div>

            {/* Tabs */}
            <div className="glass-panel rounded-xl p-2 flex gap-2">
                <button
                    onClick={() => setActiveTab('pending')}
                    className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors flex items-center gap-2 ${activeTab === 'pending'
                        ? 'bg-primary hover:bg-primary-hover text-white shadow-lg shadow-primary/20'
                        : 'bg-transparent text-text-muted hover:bg-surface-variant dark:hover:bg-surface-variant-dark hover:text-text-main dark:hover:text-text-light'
                        }`}
                >
                    <span className="material-symbols-outlined text-[18px]">pending_actions</span>
                    Menunggu Review
                </button>
                <button
                    onClick={() => setActiveTab('reviewed')}
                    className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors flex items-center gap-2 ${activeTab === 'reviewed'
                        ? 'bg-blue-500 text-white shadow-lg shadow-blue-500/20'
                        : 'bg-transparent text-text-muted hover:bg-surface-variant dark:hover:bg-surface-variant-dark hover:text-text-main dark:hover:text-text-light'
                        }`}
                >
                    <span className="material-symbols-outlined text-[18px]">rate_review</span>
                    Sedang Direvisi
                </button>
                <button
                    onClick={() => setActiveTab('approved')}
                    className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors flex items-center gap-2 ${activeTab === 'approved'
                        ? 'bg-green-500 text-white shadow-lg shadow-green-500/20'
                        : 'bg-transparent text-text-muted hover:bg-surface-variant dark:hover:bg-surface-variant-dark hover:text-text-main dark:hover:text-text-light'
                        }`}
                >
                    <span className="material-symbols-outlined text-[18px]">verified</span>
                    Disetujui
                </button>
            </div>

            {/* Content List */}
            {loading ? (
                <div className="flex items-center justify-center py-12">
                    <div className="w-10 h-10 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
                </div>
            ) : (
                <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                    {submissions.length === 0 ? (
                        <div className="col-span-full glass-panel rounded-xl text-center py-12 text-text-muted">
                            <span className="material-symbols-outlined text-5xl mb-4 block opacity-50">drafts</span>
                            <p>Tidak ada tulisan di kategori ini</p>
                        </div>
                    ) : (
                        submissions.map((item) => (
                            <div key={item.id} className="md-card rounded-xl p-5 hover:border-primary/30 transition-colors flex flex-col justify-between">
                                <div>
                                    <div className="flex justify-between items-start mb-3">
                                        <h3 className="font-bold text-lg text-text-main dark:text-text-light line-clamp-2">{item.title}</h3>
                                        <span className={`px-2 py-1 rounded text-xs font-bold ${item.status === 'pending' ? 'bg-orange-500/20 text-orange-500' :
                                            item.status === 'reviewed' ? 'bg-blue-500/20 text-blue-500' :
                                                'bg-green-500/20 text-green-500'
                                            }`}>
                                            {item.status.toUpperCase()}
                                        </span>
                                    </div>
                                    <p className="text-text-muted text-sm line-clamp-3 mb-4">{item.content}</p>
                                </div>
                                <div className="border-t border-border-light dark:border-border-dark pt-4 mt-auto">
                                    <div className="flex justify-between items-center text-xs text-text-muted mb-3">
                                        <span className="flex items-center gap-1"><span className="material-symbols-outlined text-[14px]">person</span> {item.author}</span>
                                        <span className="flex items-center gap-1"><span className="material-symbols-outlined text-[14px]">event</span> {new Date(item.submitted_at).toLocaleDateString()}</span>
                                    </div>
                                    <button
                                        onClick={() => setSelectedSubmission(item)}
                                        className="w-full md-button md-button-primary bg-primary/10 text-primary hover:bg-primary hover:text-white"
                                    >
                                        Buka & Review
                                    </button>
                                </div>
                            </div>
                        ))
                    )}
                </div>
            )}

            {/* Review Modal */}
            {selectedSubmission && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div className="bg-surface-light dark:bg-surface-dark rounded-xl w-full max-w-3xl max-h-[90vh] flex flex-col overflow-hidden border border-border-light dark:border-border-dark">
                        {/* Header */}
                        <div className="flex justify-between items-center p-6 border-b border-border-light dark:border-border-dark">
                            <div>
                                <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">{selectedSubmission.title}</h3>
                                <p className="text-text-muted text-sm mt-1">Oleh {selectedSubmission.author} • {new Date(selectedSubmission.submitted_at).toLocaleString()}</p>
                            </div>
                            <button onClick={() => setSelectedSubmission(null)} className="text-text-muted hover:text-text-main dark:hover:text-text-light">
                                <span className="material-symbols-outlined">close</span>
                            </button>
                        </div>

                        {/* Body - scrollable */}
                        <div className="p-6 overflow-y-auto flex-1 space-y-6">
                            <div className="p-4 bg-surface-variant dark:bg-surface-variant-dark rounded-lg border border-border-light dark:border-border-dark">
                                <p className="text-text-main dark:text-text-light whitespace-pre-wrap font-serif leading-relaxed">
                                    {selectedSubmission.content}
                                    {/* Mocking long content */}
                                    <br /><br />
                                    [Ini adalah contoh isi naskah tulisan yang dikirimkan oleh member. Di bagian ini admin dapat membaca keseluruhan isi tulisan untuk kemudian memberikan feedback atau catatan perbaikan yang diperlukan.]
                                </p>
                            </div>

                            {selectedSubmission.status !== 'pending' && (
                                <div className="p-4 bg-primary/5 rounded-lg border border-primary/20">
                                    <h4 className="font-bold text-sm text-primary flex items-center gap-2 mb-2">
                                        <span className="material-symbols-outlined text-[16px]">rate_review</span>
                                        Feedback Sebelumnya (oleh {selectedSubmission.reviewer})
                                    </h4>
                                    <p className="text-sm text-text-main dark:text-text-light italic">"{selectedSubmission.feedback}"</p>
                                </div>
                            )}

                            <div className="space-y-2">
                                <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Berikan Feedback / Catatan</label>
                                <textarea
                                    id="review-feedback"
                                    className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary h-32"
                                    placeholder="Tuliskan masukan untuk penulis..."
                                    defaultValue={selectedSubmission.status === 'pending' ? '' : selectedSubmission.feedback}
                                />
                            </div>
                        </div>

                        {/* Footer Actions */}
                        <div className="flex justify-between items-center p-6 border-t border-border-light dark:border-border-dark bg-surface-variant dark:bg-surface-dark">
                            <button
                                onClick={() => setSelectedSubmission(null)}
                                className="px-4 py-2 rounded-lg border border-border-light dark:border-border-dark text-text-muted hover:text-text-main dark:hover:text-text-light transition-colors"
                            >
                                Tutup
                            </button>
                            <div className="flex gap-3">
                                <button
                                    onClick={() => handleStatusChange(selectedSubmission.id, 'reviewed', document.getElementById('review-feedback').value)}
                                    className="px-6 py-2 bg-blue-500 hover:bg-blue-600 text-white rounded-lg font-bold transition-colors shadow-lg shadow-blue-500/20 flex items-center gap-2"
                                >
                                    <span className="material-symbols-outlined text-[18px]">replay</span>
                                    Minta Revisi
                                </button>
                                <button
                                    onClick={() => handleStatusChange(selectedSubmission.id, 'approved', document.getElementById('review-feedback').value)}
                                    className="px-6 py-2 bg-green-500 hover:bg-green-600 text-white rounded-lg font-bold transition-colors shadow-lg shadow-green-500/20 flex items-center gap-2"
                                >
                                    <span className="material-symbols-outlined text-[18px]">check_circle</span>
                                    Setujui Tulisan
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default BedahKarya;
