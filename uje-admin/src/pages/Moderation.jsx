import { useState, useEffect } from 'react'
import { moderationApi } from '../services/api'
import { useToast } from '../context/ToastContext'

function Moderation() {
    const { showToast } = useToast()
    const [activeTab, setActiveTab] = useState('queue')
    const [queue, setQueue] = useState([])
    const [reports, setReports] = useState([])
    const [stats, setStats] = useState(null)
    const [ratings, setRatings] = useState([])
    const [loading, setLoading] = useState(true)
    const [statusFilter, setStatusFilter] = useState('pending')

    // Modal states
    const [showApproveModal, setShowApproveModal] = useState(false)
    const [showRejectModal, setShowRejectModal] = useState(false)
    const [showResolveModal, setShowResolveModal] = useState(false)
    const [selectedItem, setSelectedItem] = useState(null)
    const [rejectReason, setRejectReason] = useState('')
    const [selectedRating, setSelectedRating] = useState(null)
    const [resolveNote, setResolveNote] = useState('')
    const [resolveAction, setResolveAction] = useState('dismiss')

    useEffect(() => {
        fetchData()
    }, [activeTab, statusFilter])

    useEffect(() => {
        fetchRatings()
        fetchStats()
    }, [])

    const fetchData = async () => {
        try {
            setLoading(true)
            if (activeTab === 'queue') {
                const response = await moderationApi.getQueue({ status: statusFilter })
                setQueue(response.data.data || [])
            } else {
                const response = await moderationApi.getReports({ status: statusFilter })
                setReports(response.data.data || [])
            }
        } catch (err) {
            console.error('Failed to fetch data:', err)
        } finally {
            setLoading(false)
        }
    }

    const fetchStats = async () => {
        try {
            const response = await moderationApi.getStats()
            setStats(response.data)
        } catch (err) {
            console.error('Failed to fetch stats:', err)
        }
    }

    const fetchRatings = async () => {
        try {
            const response = await moderationApi.getRatings()
            setRatings(response.data.ratings || [])
        } catch (err) {
            console.error('Failed to fetch ratings:', err)
        }
    }

    const openApproveModal = (item) => {
        setSelectedItem(item)
        setSelectedRating(null)
        setShowApproveModal(true)
    }

    const openRejectModal = (item) => {
        setSelectedItem(item)
        setRejectReason('')
        setShowRejectModal(true)
    }

    const openResolveModal = (item) => {
        setSelectedItem(item)
        setResolveNote('')
        setResolveAction('dismiss')
        setShowResolveModal(true)
    }

    const handleApprove = async () => {
        if (!selectedItem) return
        try {
            await moderationApi.approve(selectedItem.id, selectedRating)
            showToast('Konten berhasil disetujui', 'success')
            setShowApproveModal(false)
            fetchData()
            fetchStats()
        } catch (err) {
            showToast('Gagal menyetujui konten', 'error')
        }
    }

    const handleReject = async () => {
        if (!selectedItem || !rejectReason.trim()) return
        try {
            await moderationApi.reject(selectedItem.id, rejectReason)
            showToast('Konten ditolak', 'success')
            setShowRejectModal(false)
            fetchData()
            fetchStats()
        } catch (err) {
            showToast('Gagal menolak konten', 'error')
        }
    }

    const handleResolveReport = async () => {
        if (!selectedItem || !resolveNote.trim()) return
        try {
            await moderationApi.resolveReport(selectedItem.id, resolveAction, resolveNote, resolveAction === 'resolve')
            showToast(resolveAction === 'resolve' ? 'Laporan diselesaikan' : 'Laporan ditolak', 'success')
            setShowResolveModal(false)
            fetchData()
            fetchStats()
        } catch (err) {
            showToast('Gagal memproses laporan', 'error')
        }
    }

    const getStatusBadge = (status) => {
        const styles = {
            pending: 'bg-yellow-500/10 text-yellow-400',
            approved: 'bg-green-500/10 text-green-400',
            rejected: 'bg-red-500/10 text-red-400',
            flagged: 'bg-orange-500/10 text-orange-400',
            resolved: 'bg-green-500/10 text-green-400',
            dismissed: 'bg-gray-500/10 text-gray-400',
        }
        return styles[status] || 'bg-gray-500/10 text-gray-400'
    }

    const getRatingBadge = (code) => {
        const styles = {
            A: 'bg-green-500/20 text-green-400',
            T: 'bg-yellow-500/20 text-yellow-400',
            M: 'bg-orange-500/20 text-orange-400',
            R: 'bg-red-500/20 text-red-400',
        }
        return styles[code] || 'bg-gray-500/20 text-gray-400'
    }

    return (
        <div className="space-y-8 max-w-7xl mx-auto pb-8 animate-fade-in-up">
            {/* Header */}
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Content Moderation</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">Review dan moderasi konten yang masuk.</p>
                </div>
            </div>

            {/* Stats Cards */}
            {stats && (
                <div className="grid grid-cols-2 md:grid-cols-5 gap-4">
                    <div className="glass-panel rounded-xl p-4">
                        <p className="text-text-muted text-xs uppercase">Pending</p>
                        <p className="text-2xl font-bold text-yellow-400">{stats.pending}</p>
                    </div>
                    <div className="glass-panel rounded-xl p-4">
                        <p className="text-text-muted text-xs uppercase">Flagged</p>
                        <p className="text-2xl font-bold text-orange-400">{stats.flagged}</p>
                    </div>
                    <div className="glass-panel rounded-xl p-4">
                        <p className="text-text-muted text-xs uppercase">Approved Today</p>
                        <p className="text-2xl font-bold text-green-400">{stats.approved_today}</p>
                    </div>
                    <div className="glass-panel rounded-xl p-4">
                        <p className="text-text-muted text-xs uppercase">Rejected Today</p>
                        <p className="text-2xl font-bold text-red-400">{stats.rejected_today}</p>
                    </div>
                    <div className="glass-panel rounded-xl p-4">
                        <p className="text-text-muted text-xs uppercase">Pending Reports</p>
                        <p className="text-2xl font-bold text-purple-400">{stats.pending_reports}</p>
                    </div>
                </div>
            )}

            {/* Tabs */}
            <div className="flex gap-2">
                <button
                    onClick={() => setActiveTab('queue')}
                    className={`px-4 py-2 rounded-lg font-medium transition-colors ${activeTab === 'queue'
                            ? 'bg-primary text-white'
                            : 'bg-surface-variant dark:bg-surface-variant-dark text-text-muted hover:text-text-main dark:text-text-light'
                        }`}
                >
                    <span className="material-symbols-outlined text-lg align-middle mr-1">pending_actions</span>
                    Moderation Queue
                </button>
                <button
                    onClick={() => setActiveTab('reports')}
                    className={`px-4 py-2 rounded-lg font-medium transition-colors ${activeTab === 'reports'
                            ? 'bg-primary text-white'
                            : 'bg-surface-variant dark:bg-surface-variant-dark text-text-muted hover:text-text-main dark:text-text-light'
                        }`}
                >
                    <span className="material-symbols-outlined text-lg align-middle mr-1">flag</span>
                    User Reports
                </button>
            </div>

            {/* Filters */}
            <div className="flex gap-3">
                <select
                    value={statusFilter}
                    onChange={(e) => setStatusFilter(e.target.value)}
                    className="bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-2 text-text-main dark:text-text-light focus:outline-none focus:border-primary"
                >
                    <option value="pending">Pending</option>
                    <option value="flagged">Flagged</option>
                    <option value="approved">Approved</option>
                    <option value="rejected">Rejected</option>
                    {activeTab === 'reports' && <option value="resolved">Resolved</option>}
                    {activeTab === 'reports' && <option value="dismissed">Dismissed</option>}
                    <option value="all">All</option>
                </select>
            </div>

            {/* Content */}
            <div className="md-card overflow-hidden">
                {loading ? (
                    <div className="flex items-center justify-center py-12">
                        <div className="w-10 h-10 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
                    </div>
                ) : activeTab === 'queue' ? (
                    /* Queue Table */
                    <div className="overflow-x-auto">
                        <table className="w-full text-left border-collapse">
                            <thead className="">
                                <tr className="text-text-muted text-[10px] uppercase tracking-widest border-b border-border-light dark:border-border-dark bg-glass-surface">
                                    <th className="py-3 px-6 font-semibold">Content</th>
                                    <th className="py-3 px-6 font-semibold">Type</th>
                                    <th className="py-3 px-6 font-semibold">AI Score</th>
                                    <th className="py-3 px-6 font-semibold">Rating</th>
                                    <th className="py-3 px-6 font-semibold">Status</th>
                                    <th className="py-3 px-6 font-semibold">Reports</th>
                                    <th className="py-3 px-6 font-semibold text-right">Actions</th>
                                </tr>
                            </thead>
                            <tbody className="divide-y divide-surface-light">
                                {queue.length === 0 ? (
                                    <tr>
                                        <td colSpan={7} className="py-12 text-center text-text-muted">
                                            <span className="material-symbols-outlined text-4xl mb-2 block">inbox</span>
                                            Tidak ada konten dalam antrian
                                        </td>
                                    </tr>
                                ) : queue.map((item) => (
                                    <tr key={item.id} className="hover:bg-surface-variant dark:bg-surface-dark/30 transition-colors">
                                        <td className="py-4 px-6">
                                            <p className="text-text-main dark:text-text-light font-medium">{item.title}</p>
                                            <p className="text-text-muted text-xs line-clamp-1">{item.preview?.substring(0, 100)}...</p>
                                        </td>
                                        <td className="py-4 px-6">
                                            <span className="px-2 py-1 rounded text-xs font-medium bg-blue-500/10 text-blue-400">
                                                {item.type}
                                            </span>
                                        </td>
                                        <td className="py-4 px-6">
                                            <span className={`font-medium ${item.ai_score >= 0.8 ? 'text-green-400' :
                                                    item.ai_score >= 0.5 ? 'text-yellow-400' : 'text-red-400'
                                                }`}>
                                                {item.ai_score ? `${(item.ai_score * 100).toFixed(0)}%` : '-'}
                                            </span>
                                        </td>
                                        <td className="py-4 px-6">
                                            {item.rating ? (
                                                <span className={`px-2 py-1 rounded text-xs font-bold ${getRatingBadge(item.rating)}`}>
                                                    {item.rating}
                                                </span>
                                            ) : '-'}
                                        </td>
                                        <td className="py-4 px-6">
                                            <span className={`px-2 py-1 rounded text-xs font-medium capitalize ${getStatusBadge(item.status)}`}>
                                                {item.status}
                                            </span>
                                        </td>
                                        <td className="py-4 px-6 text-text-main dark:text-text-light">{item.report_count}</td>
                                        <td className="py-4 px-6">
                                            <div className="flex justify-end gap-2">
                                                {(item.status === 'pending' || item.status === 'flagged') && (
                                                    <>
                                                        <button
                                                            onClick={() => openApproveModal(item)}
                                                            className="p-1.5 rounded-lg hover:bg-green-500/20 text-green-400 transition-colors"
                                                            title="Approve"
                                                        >
                                                            <span className="material-symbols-outlined text-lg">check_circle</span>
                                                        </button>
                                                        <button
                                                            onClick={() => openRejectModal(item)}
                                                            className="p-1.5 rounded-lg hover:bg-red-500/20 text-red-400 transition-colors"
                                                            title="Reject"
                                                        >
                                                            <span className="material-symbols-outlined text-lg">cancel</span>
                                                        </button>
                                                    </>
                                                )}
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                ) : (
                    /* Reports Table */
                    <div className="overflow-x-auto">
                        <table className="w-full text-left border-collapse">
                            <thead className="">
                                <tr className="text-text-muted text-[10px] uppercase tracking-widest border-b border-border-light dark:border-border-dark bg-glass-surface">
                                    <th className="py-3 px-6 font-semibold">Content</th>
                                    <th className="py-3 px-6 font-semibold">Reason</th>
                                    <th className="py-3 px-6 font-semibold">Reporter</th>
                                    <th className="py-3 px-6 font-semibold">Status</th>
                                    <th className="py-3 px-6 font-semibold">Date</th>
                                    <th className="py-3 px-6 font-semibold text-right">Actions</th>
                                </tr>
                            </thead>
                            <tbody className="divide-y divide-surface-light">
                                {reports.length === 0 ? (
                                    <tr>
                                        <td colSpan={6} className="py-12 text-center text-text-muted">
                                            <span className="material-symbols-outlined text-4xl mb-2 block">flag</span>
                                            Tidak ada laporan
                                        </td>
                                    </tr>
                                ) : reports.map((report) => (
                                    <tr key={report.id} className="hover:bg-surface-variant dark:bg-surface-dark/30 transition-colors">
                                        <td className="py-4 px-6">
                                            <p className="text-text-main dark:text-text-light font-medium">{report.content_title}</p>
                                            <p className="text-text-muted text-xs">{report.type}</p>
                                        </td>
                                        <td className="py-4 px-6">
                                            <span className="px-2 py-1 rounded text-xs font-medium bg-red-500/10 text-red-400">
                                                {report.reason_label}
                                            </span>
                                            {report.description && (
                                                <p className="text-text-muted text-xs mt-1 line-clamp-1">{report.description}</p>
                                            )}
                                        </td>
                                        <td className="py-4 px-6 text-text-main dark:text-text-light">{report.reporter}</td>
                                        <td className="py-4 px-6">
                                            <span className={`px-2 py-1 rounded text-xs font-medium capitalize ${getStatusBadge(report.status)}`}>
                                                {report.status}
                                            </span>
                                        </td>
                                        <td className="py-4 px-6 text-text-muted text-xs">
                                            {new Date(report.created_at).toLocaleDateString('id-ID')}
                                        </td>
                                        <td className="py-4 px-6">
                                            <div className="flex justify-end gap-2">
                                                {report.status === 'pending' && (
                                                    <button
                                                        onClick={() => openResolveModal(report)}
                                                        className="p-2 rounded-lg hover:bg-primary/10 text-text-muted hover:text-primary transition-colors"
                                                        title="Resolve"
                                                    >
                                                        <span className="material-symbols-outlined text-lg">gavel</span>
                                                    </button>
                                                )}
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>

            {/* Approve Modal */}
            {showApproveModal && selectedItem && (
                <div className="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 p-4">
                    <div className="bg-background dark:bg-background-dark border border-border-light dark:border-border-dark rounded-2xl w-full max-w-md shadow-2xl">
                        <div className="p-6 border-b border-border-light dark:border-border-dark">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">Approve Content</h3>
                            <p className="text-text-muted text-sm mt-1">{selectedItem.title}</p>
                        </div>
                        <div className="p-6 space-y-4">
                            <div>
                                <label className="text-xs font-semibold text-text-muted uppercase">Content Rating</label>
                                <div className="grid grid-cols-4 gap-2 mt-2">
                                    {ratings.map((rating) => (
                                        <button
                                            key={rating.id}
                                            onClick={() => setSelectedRating(rating.id)}
                                            className={`p-3 rounded-lg border-2 transition-colors ${selectedRating === rating.id
                                                    ? 'border-primary bg-primary/10'
                                                    : 'border-border-light dark:border-border-dark hover:border-surface-medium'
                                                }`}
                                        >
                                            <span className={`text-lg font-bold ${getRatingBadge(rating.code)} px-2 py-1 rounded`}>
                                                {rating.code}
                                            </span>
                                            <p className="text-text-muted text-xs mt-1">{rating.name}</p>
                                        </button>
                                    ))}
                                </div>
                            </div>
                        </div>
                        <div className="p-6 border-t border-border-light dark:border-border-dark flex justify-end gap-3">
                            <button
                                onClick={() => setShowApproveModal(false)}
                                className="px-4 py-2 text-text-muted hover:text-text-main dark:text-text-light transition-colors"
                            >
                                Cancel
                            </button>
                            <button
                                onClick={handleApprove}
                                className="px-4 py-2 bg-green-600 hover:bg-green-700 text-white font-bold rounded-lg transition-colors"
                            >
                                Approve
                            </button>
                        </div>
                    </div>
                </div>
            )}

            {/* Reject Modal */}
            {showRejectModal && selectedItem && (
                <div className="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 p-4">
                    <div className="bg-background dark:bg-background-dark border border-border-light dark:border-border-dark rounded-2xl w-full max-w-md shadow-2xl">
                        <div className="p-6 border-b border-border-light dark:border-border-dark">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">Reject Content</h3>
                            <p className="text-text-muted text-sm mt-1">{selectedItem.title}</p>
                        </div>
                        <div className="p-6 space-y-4">
                            <div>
                                <label className="text-xs font-semibold text-text-muted uppercase">Rejection Reason</label>
                                <textarea
                                    value={rejectReason}
                                    onChange={(e) => setRejectReason(e.target.value)}
                                    placeholder="Jelaskan alasan penolakan konten ini..."
                                    className="w-full mt-2 bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary resize-none"
                                    rows={4}
                                    required
                                />
                            </div>
                        </div>
                        <div className="p-6 border-t border-border-light dark:border-border-dark flex justify-end gap-3">
                            <button
                                onClick={() => setShowRejectModal(false)}
                                className="px-4 py-2 text-text-muted hover:text-text-main dark:text-text-light transition-colors"
                            >
                                Cancel
                            </button>
                            <button
                                onClick={handleReject}
                                disabled={!rejectReason.trim()}
                                className="px-4 py-2 bg-red-600 hover:bg-red-700 text-white font-bold rounded-lg transition-colors disabled:opacity-50"
                            >
                                Reject
                            </button>
                        </div>
                    </div>
                </div>
            )}

            {/* Resolve Report Modal */}
            {showResolveModal && selectedItem && (
                <div className="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 p-4">
                    <div className="bg-background dark:bg-background-dark border border-border-light dark:border-border-dark rounded-2xl w-full max-w-md shadow-2xl">
                        <div className="p-6 border-b border-border-light dark:border-border-dark">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">Resolve Report</h3>
                            <p className="text-text-muted text-sm mt-1">{selectedItem.content_title}</p>
                        </div>
                        <div className="p-6 space-y-4">
                            <div>
                                <label className="text-xs font-semibold text-text-muted uppercase">Action</label>
                                <div className="flex gap-2 mt-2">
                                    <button
                                        onClick={() => setResolveAction('dismiss')}
                                        className={`flex-1 p-3 rounded-lg border-2 transition-colors ${resolveAction === 'dismiss'
                                                ? 'border-primary bg-primary/10 text-white'
                                                : 'border-border-light dark:border-border-dark text-text-muted hover:text-text-main dark:text-text-light'
                                            }`}
                                    >
                                        <span className="material-symbols-outlined">close</span>
                                        <p className="text-sm mt-1">Dismiss</p>
                                    </button>
                                    <button
                                        onClick={() => setResolveAction('resolve')}
                                        className={`flex-1 p-3 rounded-lg border-2 transition-colors ${resolveAction === 'resolve'
                                                ? 'border-orange-500 bg-orange-500/10 text-orange-400'
                                                : 'border-border-light dark:border-border-dark text-text-muted hover:text-text-main dark:text-text-light'
                                            }`}
                                    >
                                        <span className="material-symbols-outlined">flag</span>
                                        <p className="text-sm mt-1">Flag Content</p>
                                    </button>
                                </div>
                            </div>
                            <div>
                                <label className="text-xs font-semibold text-text-muted uppercase">Note</label>
                                <textarea
                                    value={resolveNote}
                                    onChange={(e) => setResolveNote(e.target.value)}
                                    placeholder="Catatan resolusi..."
                                    className="w-full mt-2 bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary resize-none"
                                    rows={3}
                                    required
                                />
                            </div>
                        </div>
                        <div className="p-6 border-t border-border-light dark:border-border-dark flex justify-end gap-3">
                            <button
                                onClick={() => setShowResolveModal(false)}
                                className="px-4 py-2 text-text-muted hover:text-text-main dark:text-text-light transition-colors"
                            >
                                Cancel
                            </button>
                            <button
                                onClick={handleResolveReport}
                                disabled={!resolveNote.trim()}
                                className="px-4 py-2 bg-primary hover:bg-primary-hover text-white font-bold rounded-lg transition-colors disabled:opacity-50"
                            >
                                Submit
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    )
}

export default Moderation
