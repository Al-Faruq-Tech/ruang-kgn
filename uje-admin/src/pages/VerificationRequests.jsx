import { useState, useEffect } from 'react'
import { useToast } from '../context/ToastContext'
import api from '../services/api'

function VerificationRequests() {
    const { showToast } = useToast()
    const [requests, setRequests] = useState([])
    const [loading, setLoading] = useState(true)
    const [meta, setMeta] = useState({ current_page: 1, last_page: 1, total: 0 })
    const [processingId, setProcessingId] = useState(null)
    const [showRejectModal, setShowRejectModal] = useState(null)
    const [rejectReason, setRejectReason] = useState('')

    useEffect(() => {
        fetchRequests()
    }, [meta.current_page])

    const fetchRequests = async () => {
        try {
            setLoading(true)
            const response = await api.get('/admin/users/verification-requests', {
                params: { page: meta.current_page, per_page: 10 }
            })
            setRequests(response.data.data || [])
            setMeta(response.data.meta || { current_page: 1, last_page: 1, total: 0 })
        } catch (err) {
            console.error('Failed to fetch verification requests:', err)
            showToast('Failed to load requests', 'error')
        } finally {
            setLoading(false)
        }
    }

    const handleApprove = async (user) => {
        if (!confirm(`Approve ${user.name} as ${user.creator_type}?`)) return
        try {
            setProcessingId(user.id)
            await api.post(`/admin/users/${user.id}/approve-verification`)
            showToast(`${user.name} approved as ${user.creator_type}`, 'success')
            fetchRequests()
        } catch (err) {
            showToast('Failed to approve', 'error')
        } finally {
            setProcessingId(null)
        }
    }

    const handleReject = async () => {
        if (!showRejectModal) return
        try {
            setProcessingId(showRejectModal.id)
            await api.post(`/admin/users/${showRejectModal.id}/reject-verification`, {
                reason: rejectReason
            })
            showToast('Request rejected', 'success')
            setShowRejectModal(null)
            setRejectReason('')
            fetchRequests()
        } catch (err) {
            showToast('Failed to reject', 'error')
        } finally {
            setProcessingId(null)
        }
    }

    const getTypeBadge = (type) => {
        if (type === 'ustadz') return { label: 'Ustadz', style: 'bg-purple-500/10 text-purple-400 ring-purple-500/20' }
        return { label: 'Santri', style: 'bg-blue-500/10 text-blue-400 ring-blue-500/20' }
    }

    return (
        <div className="space-y-8 max-w-7xl mx-auto pb-8 animate-fade-in-up">
            {/* Header */}
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Verification Requests</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">Review and approve santri/ustadz verification requests.</p>
                </div>
                <div className="flex items-center gap-3">
                    <span className="px-3 py-1.5 rounded-lg bg-yellow-500/20 text-yellow-400 text-sm font-medium">
                        {meta.total} Pending
                    </span>
                </div>
            </div>

            {/* Reject Modal */}
            {showRejectModal && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div className="md-card w-full max-w-md p-6 animate-fadeInScale">
                        <h3 className="text-xl font-bold text-text-main dark:text-text-light mb-4">Reject Verification</h3>
                        <p className="text-text-muted mb-4">
                            Tolak pengajuan <span className="text-text-main dark:text-text-light font-medium">{showRejectModal.name}</span> sebagai {showRejectModal.creator_type}?
                        </p>
                        <div className="space-y-2 mb-4">
                            <label className="text-xs font-semibold text-text-muted uppercase">Reason (Optional)</label>
                            <textarea
                                className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light resize-none"
                                rows={3}
                                placeholder="Alasan penolakan..."
                                value={rejectReason}
                                onChange={(e) => setRejectReason(e.target.value)}
                            />
                        </div>
                        <div className="flex justify-end gap-3">
                            <button
                                onClick={() => { setShowRejectModal(null); setRejectReason('') }}
                                className="px-5 py-2.5 rounded-full border border-border-light dark:border-border-dark text-text-muted hover:text-text-main font-medium transition-all"
                            >
                                Cancel
                            </button>
                            <button
                                onClick={handleReject}
                                disabled={processingId === showRejectModal.id}
                                className="px-4 py-2 rounded-lg bg-red-500 hover:bg-red-600 text-white font-bold"
                            >
                                {processingId === showRejectModal.id ? 'Processing...' : 'Reject'}
                            </button>
                        </div>
                    </div>
                </div>
            )}

            {/* Table */}
            <div className="md-card overflow-hidden">
                {loading ? (
                    <div className="flex items-center justify-center py-12">
                        <div className="w-10 h-10 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
                    </div>
                ) : requests.length === 0 ? (
                    <div className="flex flex-col items-center justify-center py-16 text-center">
                        <span className="material-symbols-outlined text-6xl text-text-muted mb-4">verified_user</span>
                        <h3 className="text-xl font-bold text-text-main dark:text-text-light mb-2">No Pending Requests</h3>
                        <p className="text-text-muted">Semua pengajuan verifikasi sudah diproses.</p>
                    </div>
                ) : (
                    <>
                        <div className="overflow-x-auto">
                            <table className="w-full text-left border-collapse">
                                <thead className="">
                                    <tr className="text-text-muted text-[10px] uppercase tracking-widest border-b border-border-light dark:border-border-dark bg-glass-surface">
                                        <th className="py-3 px-6 font-semibold">User</th>
                                        <th className="py-3 px-6 font-semibold">Type</th>
                                        <th className="py-3 px-6 font-semibold">Institution</th>
                                        <th className="py-3 px-6 font-semibold">Background</th>
                                        <th className="py-3 px-6 font-semibold">Requested</th>
                                        <th className="py-3 px-6 font-semibold text-right">Actions</th>
                                    </tr>
                                </thead>
                                <tbody className="divide-y divide-surface-light">
                                    {requests.map((user) => {
                                        const type = getTypeBadge(user.creator_type)
                                        return (
                                            <tr key={user.id} className="hover:bg-surface-variant dark:bg-surface-dark/30 transition-colors">
                                                <td className="py-4 px-6">
                                                    <div className="flex items-center gap-3">
                                                        <div className="w-10 h-10 rounded-full bg-primary/20 flex items-center justify-center text-primary font-bold">
                                                            {user.name?.charAt(0)}
                                                        </div>
                                                        <div>
                                                            <p className="text-text-main dark:text-text-light font-medium">{user.name}</p>
                                                            <p className="text-text-muted text-xs">{user.email}</p>
                                                        </div>
                                                    </div>
                                                </td>
                                                <td className="py-4 px-6">
                                                    <span className={`inline-flex items-center px-2 py-1 rounded-full text-xs font-medium ring-1 ring-inset ${type.style}`}>
                                                        {type.label}
                                                    </span>
                                                </td>
                                                <td className="py-4 px-6">
                                                    <p className="text-text-main dark:text-text-light text-sm">{user.verification_institution || '-'}</p>
                                                    {user.verification_specialty && (
                                                        <p className="text-text-muted text-xs">Spesialisasi: {user.verification_specialty}</p>
                                                    )}
                                                </td>
                                                <td className="py-4 px-6 max-w-xs">
                                                    <p className="text-text-muted text-sm truncate" title={user.verification_background}>
                                                        {user.verification_background || '-'}
                                                    </p>
                                                </td>
                                                <td className="py-4 px-6 text-text-muted text-sm">
                                                    {user.verification_requested_at ? new Date(user.verification_requested_at).toLocaleDateString('id-ID') : '-'}
                                                </td>
                                                <td className="py-4 px-6">
                                                    <div className="flex justify-end gap-2">
                                                        <button
                                                            onClick={() => handleApprove(user)}
                                                            disabled={processingId === user.id}
                                                            className="flex items-center gap-1 px-3 py-1.5 rounded-lg bg-green-500/20 hover:bg-green-500/30 text-green-400 text-sm font-medium border border-green-500/30 transition-colors disabled:opacity-50"
                                                        >
                                                            <span className="material-symbols-outlined text-sm">check</span>
                                                            Approve
                                                        </button>
                                                        <button
                                                            onClick={() => setShowRejectModal(user)}
                                                            disabled={processingId === user.id}
                                                            className="flex items-center gap-1 px-3 py-1.5 rounded-lg bg-red-500/20 hover:bg-red-500/30 text-red-400 text-sm font-medium border border-red-500/30 transition-colors disabled:opacity-50"
                                                        >
                                                            <span className="material-symbols-outlined text-sm">close</span>
                                                            Reject
                                                        </button>
                                                    </div>
                                                </td>
                                            </tr>
                                        )
                                    })}
                                </tbody>
                            </table>
                        </div>
                        {/* Pagination */}
                        <div className="flex items-center justify-between px-6 py-4 border-t border-border-light dark:border-border-dark">
                            <p className="text-sm text-text-muted">
                                Page <span className="font-medium text-text-main dark:text-text-light">{meta.current_page}</span> of <span className="font-medium text-text-main dark:text-text-light">{meta.last_page}</span>
                            </p>
                            <div className="flex gap-2">
                                <button
                                    className="px-3 py-1.5 rounded-lg border border-border-light dark:border-border-dark text-sm text-text-muted hover:bg-surface-variant dark:bg-surface-dark disabled:opacity-50"
                                    disabled={meta.current_page <= 1}
                                    onClick={() => setMeta({ ...meta, current_page: meta.current_page - 1 })}
                                >
                                    Previous
                                </button>
                                <button
                                    className="px-3 py-1.5 rounded-lg border border-border-light dark:border-border-dark text-sm text-text-muted hover:bg-surface-variant dark:bg-surface-dark disabled:opacity-50"
                                    disabled={meta.current_page >= meta.last_page}
                                    onClick={() => setMeta({ ...meta, current_page: meta.current_page + 1 })}
                                >
                                    Next
                                </button>
                            </div>
                        </div>
                    </>
                )}
            </div>
        </div>
    )
}

export default VerificationRequests
