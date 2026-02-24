import { useState, useEffect } from 'react'
import { transactionsApi } from '../services/api'

function Transactions() {
    const [transactions, setTransactions] = useState([])
    const [loading, setLoading] = useState(true)
    const [meta, setMeta] = useState({ current_page: 1, last_page: 1, total: 0 })
    const [search, setSearch] = useState('')
    const [typeFilter, setTypeFilter] = useState('')

    useEffect(() => {
        fetchTransactions()
    }, [meta.current_page, typeFilter])

    const fetchTransactions = async () => {
        try {
            setLoading(true)
            const response = await transactionsApi.getAll({
                page: meta.current_page,
                search,
                type: typeFilter,
                per_page: 10,
            })
            setTransactions(response.data.data || [])
            setMeta(response.data.meta || { current_page: 1, last_page: 1, total: 0 })
        } catch (err) {
            console.error('Failed to fetch transactions:', err)
            // Fallback to mock data
            setTransactions([
                { id: 'TRX-9921', user: { name: 'Sarah J.', email: 'sarah@example.com' }, created_at: '2024-12-24', type: 'topup', amount: 65000, currency: 'coin', description: 'Coin Pack (Large)' },
                { id: 'TRX-9920', user: { name: 'Michael Chen', email: 'm.chen@example.com' }, created_at: '2024-12-24', type: 'spend', amount: 10, currency: 'coin', description: 'Chapter unlock' },
                { id: 'TRX-9919', user: { name: 'Emma Davis', email: 'emma@example.com' }, created_at: '2024-12-23', type: 'redeem', amount: 500, currency: 'point', description: 'Reward redemption' },
            ])
            setMeta({ current_page: 1, last_page: 1, total: 3 })
        } finally {
            setLoading(false)
        }
    }

    const handleSearch = (e) => {
        e.preventDefault()
        setMeta({ ...meta, current_page: 1 })
        fetchTransactions()
    }

    const getTypeBadge = (type) => {
        const styles = {
            topup: 'bg-green-500/10 text-green-400',
            spend: 'bg-red-500/10 text-red-400',
            earn: 'bg-blue-500/10 text-blue-400',
            redeem: 'bg-purple-500/10 text-purple-400',
        }
        return styles[type] || 'bg-gray-500/10 text-gray-400'
    }

    const exportToCSV = () => {
        const headers = ['ID', 'User', 'Email', 'Date', 'Type', 'Amount', 'Currency', 'Description']
        const csvData = transactions.map(tx => [
            tx.id,
            tx.user?.name || 'Unknown',
            tx.user?.email || '',
            new Date(tx.created_at).toLocaleDateString(),
            tx.type,
            tx.amount,
            tx.currency,
            tx.description
        ])

        const csvContent = [
            headers.join(','),
            ...csvData.map(row => row.map(cell => `"${cell}"`).join(','))
        ].join('\n')

        const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
        const link = document.createElement('a')
        link.href = URL.createObjectURL(blob)
        link.download = `transactions_${new Date().toISOString().split('T')[0]}.csv`
        link.click()
    }

    return (
        <div className="space-y-8 max-w-7xl mx-auto pb-8 animate-fade-in-up">
            {/* Header */}
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Transaction Logs</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">View all purchase and spending history.</p>
                </div>
                <button
                    onClick={exportToCSV}
                    className="flex items-center gap-2 bg-white/60 dark:bg-black/20 hover:bg-white dark:hover:bg-black/40 text-text-main dark:text-text-light px-4 py-2.5 rounded-full shadow-sm border border-glass-border transition-all duration-200 text-sm font-medium h-11"
                >
                    <span className="material-symbols-outlined text-[18px]">download</span>
                    Export CSV
                </button>
            </div>

            {/* Filters */}
            <form onSubmit={handleSearch} className="md-card p-5 bg-gradient-to-r from-surface-light to-surface-variant/20 dark:from-surface-dark dark:to-surface-variant-dark/20 flex flex-wrap gap-4 items-center">
                <div className="relative flex-1 min-w-[200px]">
                    <span className="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-text-muted">search</span>
                    <input
                        className="w-full h-11 bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light rounded-full pl-10 pr-5 border border-border-light dark:border-border-dark focus:border-primary focus:ring-1 focus:ring-primary placeholder-text-text-muted text-sm transition-all"
                        placeholder="Search by ID or user..."
                        value={search}
                        onChange={(e) => setSearch(e.target.value)}
                    />
                </div>
                <select
                    className="h-11 bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light rounded-full px-4 border border-border-light dark:border-border-dark focus:border-primary text-sm min-w-[150px] transition-all cursor-pointer"
                    value={typeFilter}
                    onChange={(e) => setTypeFilter(e.target.value)}
                >
                    <option value="">All Types</option>
                    <option value="topup">Top Up</option>
                    <option value="spend">Spend</option>
                    <option value="earn">Earn</option>
                    <option value="redeem">Redeem</option>
                </select>
                <button type="submit" className="md-button md-button-primary h-11 px-6 text-sm flex items-center justify-center shrink-0">
                    Search
                </button>
            </form>

            {/* Table */}
            <div className="md-card overflow-hidden">
                {loading ? (
                    <div className="flex items-center justify-center py-12">
                        <div className="w-10 h-10 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
                    </div>
                ) : (
                    <>
                        <div className="overflow-x-auto">
                            <table className="w-full text-left border-collapse">
                                <thead className="">
                                    <tr className="text-text-muted text-[10px] uppercase tracking-widest border-b border-border-light dark:border-border-dark bg-glass-surface">
                                        <th className="py-3 px-6 font-semibold">ID</th>
                                        <th className="py-3 px-6 font-semibold">User</th>
                                        <th className="py-3 px-6 font-semibold">Date</th>
                                        <th className="py-3 px-6 font-semibold">Type</th>
                                        <th className="py-3 px-6 font-semibold">Amount</th>
                                        <th className="py-3 px-6 font-semibold">Description</th>
                                    </tr>
                                </thead>
                                <tbody className="divide-y divide-surface-light">
                                    {transactions.map((tx) => (
                                        <tr key={tx.id} className="hover:bg-surface-variant dark:bg-surface-dark/30 transition-colors">
                                            <td className="py-4 px-6 text-text-muted font-mono text-sm">{tx.id}</td>
                                            <td className="py-4 px-6">
                                                <div className="flex items-center gap-3">
                                                    <div className="w-8 h-8 rounded-full bg-primary/20 flex items-center justify-center text-primary text-xs font-bold">
                                                        {tx.user?.name?.charAt(0) || 'U'}
                                                    </div>
                                                    <span className="text-text-main dark:text-text-light font-medium text-sm">{tx.user?.name || 'Unknown'}</span>
                                                </div>
                                            </td>
                                            <td className="py-4 px-6 text-text-muted text-sm">
                                                {new Date(tx.created_at).toLocaleDateString()}
                                            </td>
                                            <td className="py-4 px-6">
                                                <span className={`px-2 py-1 rounded text-xs font-medium ${getTypeBadge(tx.type)}`}>
                                                    {tx.type}
                                                </span>
                                            </td>
                                            <td className="py-4 px-6 text-text-main dark:text-text-light font-medium">
                                                {tx.currency === 'coin' ? (
                                                    <span className="flex items-center gap-1 text-yellow-400">
                                                        <span className="material-symbols-outlined text-sm">monetization_on</span>
                                                        {tx.amount.toLocaleString()}
                                                    </span>
                                                ) : tx.currency === 'point' ? (
                                                    <span className="flex items-center gap-1 text-purple-400">
                                                        <span className="material-symbols-outlined text-sm">stars</span>
                                                        {tx.amount.toLocaleString()}
                                                    </span>
                                                ) : (
                                                    `Rp ${tx.amount.toLocaleString()}`
                                                )}
                                            </td>
                                            <td className="py-4 px-6 text-text-muted text-sm">{tx.description}</td>
                                        </tr>
                                    ))}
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
                                    className="px-4 py-2 rounded-full border border-border-light dark:border-border-dark text-sm font-medium text-text-muted hover:bg-surface-variant dark:bg-surface-dark hover:text-text-main dark:text-text-light disabled:opacity-50 transition-all"
                                    disabled={meta.current_page <= 1}
                                    onClick={() => setMeta({ ...meta, current_page: meta.current_page - 1 })}
                                >
                                    Previous
                                </button>
                                <button
                                    className="px-4 py-2 rounded-full border border-border-light dark:border-border-dark text-sm font-medium text-text-muted hover:bg-surface-variant dark:bg-surface-dark hover:text-text-main dark:text-text-light disabled:opacity-50 transition-all"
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

export default Transactions
