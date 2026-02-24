import { useState, useEffect, useCallback, useMemo } from 'react'
import { useNavigate } from 'react-router-dom'
import { dashboardApi, moderationApi } from '../services/api'
import { useToast } from '../context/ToastContext'

function Dashboard() {
    const navigate = useNavigate()
    const { showToast } = useToast()
    const [stats, setStats] = useState(null)
    const [topBooks, setTopBooks] = useState([])
    const [readingActivity, setReadingActivity] = useState([])
    const [pendingActions, setPendingActions] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState(null)
    const [dateRange, setDateRange] = useState('7')
    const [lastUpdated, setLastUpdated] = useState(new Date())

    const fetchDashboardData = useCallback(async (showSpinner = true) => {
        try {
            if (showSpinner) setLoading(true)
            const response = await dashboardApi.getStats(parseInt(dateRange))
            setStats(response.data.stats)
            setTopBooks(response.data.top_books || [])
            setReadingActivity(response.data.reading_activity || [])

            // Fetch pending moderation queue
            const queueResponse = await moderationApi.getQueue({ status: 'pending', limit: 5 })
            setPendingActions(queueResponse.data.data || [])

            setError(null)
            setLastUpdated(new Date())
        } catch (err) {
            setError('Failed to load dashboard data')
            console.error(err)
            // Fallback to mock data for demo
            if (!stats) {
                setStats({
                    total_users: 12450,
                    user_growth: 5,
                    total_books: 840,
                    new_books: 12,
                    total_revenue: 4320000,
                    revenue_growth: 2.4,
                    active_streaks: 890,
                    coins_in_circulation: 540000,
                    quest_completion_rate: 75,
                    total_donation: 54000000,
                    donation_growth: 12,
                })
            }
        } finally {
            if (showSpinner) setLoading(false)
        }
    }, [dateRange])

    useEffect(() => {
        fetchDashboardData()
    }, [dateRange, fetchDashboardData])

    // Auto-refresh every 30 seconds 
    useEffect(() => {
        const interval = setInterval(() => {
            fetchDashboardData(false)
        }, 30000)
        return () => clearInterval(interval)
    }, [fetchDashboardData])

    // Generate chart data from reading activity
    const chartData = useMemo(() => {
        if (readingActivity.length === 0) {
            // Generate placeholder data based on date range
            const days = parseInt(dateRange)
            return Array(Math.min(days, 12)).fill(0).map(() => Math.floor(Math.random() * 40) + 20)
        }
        // Get max count for percentage calculation
        const maxCount = Math.max(...readingActivity.map(a => a.count), 1)
        return readingActivity.map(a => Math.round((a.count / maxCount) * 100))
    }, [readingActivity, dateRange])

    // Generate chart labels based on date range
    const chartLabels = useMemo(() => {
        const days = parseInt(dateRange)
        const labels = []
        for (let i = days - 1; i >= 0; i -= Math.ceil(days / 6)) {
            const date = new Date()
            date.setDate(date.getDate() - i)
            labels.push(date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' }))
        }
        return labels.slice(0, 6)
    }, [dateRange])

    if (loading) {
        return (
            <div className="flex items-center justify-center h-96">
                <div className="w-12 h-12 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
            </div>
        )
    }

    return (
        <div className="space-y-8 max-w-7xl mx-auto pb-8">
            {/* Welcome Banner */}
            <div className="relative md-card overflow-hidden bg-gradient-to-br from-[#FAF8F6] to-[#F5EDE4] dark:from-[#332A22] dark:to-[#221710] border border-primary/10 p-8 flex flex-col md:flex-row items-center justify-between gap-6 animate-fade-in-up">
                {/* Decorative background elements */}
                <div className="absolute top-0 right-0 -mt-16 -mr-16 w-64 h-64 bg-primary/10 dark:bg-primary/5 rounded-full blur-3xl pointer-events-none"></div>
                <div className="absolute bottom-0 left-0 -mb-16 -ml-16 w-48 h-48 bg-highlight-latte/10 rounded-full blur-3xl pointer-events-none"></div>

                <div className="flex flex-col gap-2 z-10">
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">
                        Good Morning, Admin ☕
                    </h2>
                    <p className="text-text-muted text-sm max-w-lg leading-relaxed">
                        Here's what's brewing in the Ruang KGN ecosystem today. Your community is active and growing nicely.
                    </p>
                </div>

                <div className="flex flex-wrap items-center gap-3 z-10 shrink-0">
                    <button
                        onClick={() => { navigate('/books'); showToast('Opening Books List', 'info') }}
                        className="flex items-center gap-2 bg-white/60 dark:bg-black/20 hover:bg-white dark:hover:bg-black/40 text-text-main dark:text-text-light px-4 py-2.5 rounded-full shadow-sm border border-glass-border transition-all duration-200"
                    >
                        <span className="material-symbols-outlined text-sm text-blue-500">menu_book</span>
                        <span className="text-sm font-semibold">Review Books</span>
                    </button>
                    <button
                        onClick={() => { navigate('/donations'); showToast('Opening Kotak Amal', 'info') }}
                        className="md-button md-button-primary flex items-center gap-2 px-5 shadow-lg shadow-primary/20"
                    >
                        <span className="material-symbols-outlined text-sm">volunteer_activism</span>
                        <span className="text-sm">Kotak Amal</span>
                    </button>
                </div>
            </div>

            {error && (
                <div className="bg-amber-500/10 border border-amber-500/30 text-amber-500 dark:text-amber-400 px-4 py-3 rounded-xl text-sm animate-fade-in-up flex items-center gap-3">
                    <span className="material-symbols-outlined text-amber-500">warning</span>
                    {error} - Showing demo data
                </div>
            )}

            {/* KPI Stats - Community */}
            <div className="flex flex-col gap-4 animate-fade-in-up delay-100">
                <div className="flex items-center justify-between px-1">
                    <h3 className="text-xs font-bold uppercase tracking-widest text-text-muted">Community & Platform Activity</h3>
                </div>
                <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
                    <StatsCard
                        icon="group"
                        iconColor="text-primary"
                        iconBg="bg-primary/10 dark:bg-primary/20"
                        label="Total Users"
                        value={stats?.total_users?.toLocaleString() || '0'}
                        trend={`${stats?.user_growth > 0 ? '+' : ''}${stats?.user_growth || 0}%`}
                    />
                    <StatsCard
                        icon="menu_book"
                        iconColor="text-blue-500 dark:text-blue-400"
                        iconBg="bg-blue-500/10 dark:bg-blue-500/20"
                        label="Total Books"
                        value={stats?.total_books?.toLocaleString() || '0'}
                        trend={`+${stats?.new_books || 0}`}
                    />
                    <StatsCard
                        icon="local_fire_department"
                        iconColor="text-orange-500 dark:text-orange-400"
                        iconBg="bg-orange-500/10 dark:bg-orange-500/20"
                        label="Active Streaks"
                        value={stats?.active_streaks?.toLocaleString() || '0'}
                        trend="+10%"
                    />
                </div>
            </div>

            {/* KPI Stats - Financial */}
            <div className="flex flex-col gap-4 animate-fade-in-up delay-200">
                <div className="flex items-center justify-between px-1">
                    <h3 className="text-xs font-bold uppercase tracking-widest text-text-muted">Financial Overview</h3>
                </div>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
                    <FinancialCard
                        icon="account_balance_wallet"
                        title="Total Revenue"
                        amount={`Rp ${(stats?.total_revenue || 0).toLocaleString()}`}
                        trend={`${stats?.revenue_growth > 0 ? '+' : ''}${stats?.revenue_growth || 0}%`}
                        iconColor="text-emerald-600 dark:text-emerald-400"
                        bgGradient="from-emerald-500/10 to-emerald-500/5 dark:from-emerald-500/20 dark:to-transparent"
                        borderColor="border-emerald-500/20"
                    />
                    <FinancialCard
                        icon="volunteer_activism"
                        title="Dana Kotak Amal"
                        amount={`Rp ${(stats?.total_donation || 0).toLocaleString()}`}
                        trend={`${stats?.donation_growth > 0 ? '+' : ''}${stats?.donation_growth || 0}%`}
                        iconColor="text-teal-600 dark:text-teal-400"
                        bgGradient="from-teal-500/10 to-teal-500/5 dark:from-teal-500/20 dark:to-transparent"
                        borderColor="border-teal-500/20"
                    />
                </div>
            </div>

            {/* Main Content Grid */}
            <div className="grid grid-cols-12 gap-6 animate-fade-in-up delay-300">
                {/* Chart + Table Column */}
                <div className="col-span-12 lg:col-span-8 flex flex-col gap-6">
                    {/* Reading Activity Chart */}
                    <div className="md-card p-6 flex flex-col h-[340px]">
                        <div className="flex items-center justify-between mb-6">
                            <h3 className="text-lg font-bold text-text-main dark:text-text-light flex items-center gap-2">
                                <span className="material-symbols-outlined text-primary">monitoring</span>
                                Reading Activity
                            </h3>
                            <select
                                value={dateRange}
                                onChange={(e) => setDateRange(e.target.value)}
                                className="bg-surface-variant dark:bg-surface-variant-dark text-xs text-text-muted font-medium border border-border-light dark:border-border-dark rounded-full px-4 py-1.5 focus:outline-none focus:border-primary cursor-pointer hover:bg-surface-dim transition-colors"
                            >
                                <option value="7">Last 7 Days</option>
                                <option value="30">Last 30 Days</option>
                                <option value="90">Last 90 Days</option>
                            </select>
                        </div>
                        <div className="flex-1 flex items-end justify-between gap-3 px-2 mt-4 relative group">
                            {chartData.map((height, i) => (
                                <div key={i} className="flex-1 relative h-full flex items-end group/bar">
                                    {/* Tooltip on hover */}
                                    <div className="absolute -top-10 left-1/2 -translate-x-1/2 bg-surface-dark dark:bg-surface-light text-white dark:text-black text-[10px] font-bold py-1 px-2 rounded opacity-0 group-hover/bar:opacity-100 transition-opacity whitespace-nowrap z-10 pointer-events-none shadow-lg">
                                        {Math.floor((height / 100) * 1500)} reads
                                    </div>
                                    {/* The animated bar */}
                                    <div
                                        className="w-full bg-gradient-to-t from-primary/20 to-primary/60 dark:from-primary/10 dark:to-primary/50 rounded-full hover:to-primary transition-all duration-300 cursor-pointer shadow-sm"
                                        style={{ height: `${height}%`, minHeight: '4px' }}
                                    />
                                </div>
                            ))}
                        </div>
                        <div className="flex justify-between mt-4 px-2 text-[10px] text-text-muted font-medium uppercase tracking-wider">
                            {chartLabels.map((label, i) => (
                                <span key={i}>{label}</span>
                            ))}
                        </div>
                    </div>

                    {/* Top Books Table */}
                    <div className="md-card overflow-hidden">
                        <div className="p-6 border-b border-border-light dark:border-border-dark flex justify-between items-center bg-glass-surface">
                            <h3 className="text-lg font-bold text-text-main dark:text-text-light flex items-center gap-2">
                                <span className="material-symbols-outlined text-primary">auto_awesome</span>
                                Top Books This Week
                            </h3>
                            <button
                                onClick={() => navigate('/books')}
                                className="text-xs text-primary font-bold hover:text-primary-light transition-colors flex items-center gap-1"
                            >
                                View All
                                <span className="material-symbols-outlined text-[14px]">arrow_forward</span>
                            </button>
                        </div>
                        <div className="overflow-x-auto">
                            <table className="w-full text-left">
                                <thead>
                                    <tr className="text-text-muted text-[10px] uppercase tracking-widest border-b border-border-light dark:border-border-dark bg-surface-light/50 dark:bg-surface-dark/20">
                                        <th className="px-6 py-4 font-bold">Book Info</th>
                                        <th className="px-6 py-4 font-bold">Status</th>
                                        <th className="px-6 py-4 font-bold text-right">Reads</th>
                                    </tr>
                                </thead>
                                <tbody className="text-sm divide-y divide-border-light/50 dark:divide-border-dark/50">
                                    {topBooks.length > 0 ? topBooks.map((book, i) => (
                                        <BookRow
                                            key={book.id || i}
                                            title={book.title}
                                            author={book.author}
                                            reads={book.reads?.toLocaleString() || '0'}
                                            status={book.status === 'published' ? 'trending' : 'stable'}
                                            coverHue={i * 45} // give arbitrary hue based on index
                                        />
                                    )) : (
                                        <>
                                            <BookRow title="The Coffee Brewer" author="J.K. Beans" reads="1,240" status="trending" coverHue={25} />
                                            <BookRow title="Midnight Roast" author="A. Barista" reads="982" status="stable" coverHue={210} />
                                            <BookRow title="Latte Art Mastery" author="M. Foam" reads="756" status="new" coverHue={140} />
                                            <BookRow title="Espresso Tales" author="C. Bean" reads="450" status="stable" coverHue={45} />
                                        </>
                                    )}
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                {/* Right Column */}
                <div className="col-span-12 lg:col-span-4 flex flex-col gap-6">
                    {/* Community Health / Quest Completion */}
                    <div className="md-card p-6 flex flex-col items-center relative overflow-hidden">
                        <div className="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-primary to-highlight-latte" />

                        <h3 className="text-sm font-bold text-text-main dark:text-text-light mb-6 self-start w-full tracking-wide">
                            Community Health
                        </h3>

                        <div className="flex w-full items-center justify-between mb-2">
                            <div className="relative w-28 h-28 flex flex-shrink-0 items-center justify-center">
                                {/* Donut chart */}
                                <div
                                    className="absolute inset-0 rounded-full"
                                    style={{
                                        background: `conic-gradient(
                                            var(--color-primary) 0%,
                                            var(--color-highlight-latte) ${stats?.quest_completion_rate || 75}%,
                                            var(--color-surface-dim) ${stats?.quest_completion_rate || 75}%,
                                            var(--color-surface-dim) 100%
                                        )`,
                                    }}
                                />
                                {/* Center circle */}
                                <div className="absolute inset-[10px] rounded-full bg-glass-surface flex flex-col items-center justify-center shadow-inner">
                                    <span className="text-xl font-bold text-primary">{stats?.quest_completion_rate || 75}%</span>
                                </div>
                            </div>

                            <div className="flex flex-col gap-3 pl-4">
                                <div>
                                    <span className="text-xs text-text-muted font-medium block mb-1">Quest Completion</span>
                                    <div className="flex items-center gap-2">
                                        <div className="w-2 h-2 rounded-full bg-primary shadow-[0_0_8px_var(--color-primary)]"></div>
                                        <span className="text-sm font-bold text-text-main dark:text-text-light">Excellent</span>
                                    </div>
                                </div>
                                <div>
                                    <span className="text-xs text-text-muted font-medium block mb-1">User Retention</span>
                                    <div className="flex items-center gap-2">
                                        <div className="w-2 h-2 rounded-full bg-green-500 shadow-[0_0_8px_#22c55e]"></div>
                                        <span className="text-sm font-bold text-text-main dark:text-text-light">Stable (84%)</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    {/* Pending Actions */}
                    <div className="md-card p-6 flex-1 flex flex-col">
                        <div className="flex justify-between items-center mb-6">
                            <h3 className="text-sm font-bold text-text-main dark:text-text-light tracking-wide">
                                Pending Tasks
                            </h3>
                            {pendingActions.length > 0 && (
                                <span className="bg-red-500/10 border border-red-500/20 text-red-500 text-[10px] font-bold px-2 py-0.5 rounded-full">
                                    {pendingActions.length} Actions
                                </span>
                            )}
                        </div>

                        <div className="space-y-4 flex-1">
                            {pendingActions.length > 0 ? (
                                pendingActions.map(action => (
                                    <ActionItem
                                        key={action.id}
                                        type={action.type === 'Book' ? 'Book Review' : 'Report'}
                                        typeColor={action.type === 'Book' ? 'text-primary' : 'text-red-500'}
                                        icon={action.type === 'Book' ? 'menu_book' : 'flag'}
                                        message={action.type === 'Book'
                                            ? `"${action.title}" requires moderation.`
                                            : `Report: ${action.reason_label || 'Inappropriate.'}`}
                                        time="2 hours ago" // placeholder
                                        onAction={() => {
                                            navigate(action.type === 'Book' ? `/books/${action.content_id}` : `/moderation/${action.id}`);
                                            showToast('Opening task', 'info')
                                        }}
                                    />
                                ))
                            ) : (
                                <div className="h-full flex flex-col items-center justify-center text-center py-6 opacity-60">
                                    <div className="w-16 h-16 bg-surface-variant dark:bg-surface-variant-dark rounded-full flex items-center justify-center mb-3">
                                        <span className="material-symbols-outlined text-3xl text-primary">coffee</span>
                                    </div>
                                    <h4 className="text-sm font-bold text-text-main dark:text-text-light mb-1">All Caught Up!</h4>
                                    <p className="text-xs text-text-muted max-w-[200px]">No pending tasks. Great time to enjoy a fresh cup of coffee.</p>
                                </div>
                            )}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    )
}

function StatsCard({ icon, iconColor, iconBg, label, value, trend }) {
    const isPositive = trend.startsWith('+')

    return (
        <div className="md-card p-5 relative overflow-hidden group hover:border-primary/30 transition-all duration-300 hover:-translate-y-1">
            <div className={`absolute top-0 right-0 w-24 h-24 rounded-full -mr-10 -mt-10 opacity-10 ${iconBg.split(' ')[0]} transition-transform duration-500 group-hover:scale-150`}></div>

            <div className="flex justify-between items-start mb-4 relative z-10">
                <div className={`${iconBg} p-2.5 rounded-xl ${iconColor} shadow-sm border border-black/5 dark:border-white/5`}>
                    <span className="material-symbols-outlined text-[22px]">{icon}</span>
                </div>
                <div className={`flex items-center gap-1 text-[11px] font-bold px-2 py-1 rounded-md bg-glass-surface border border-glass-border shadow-sm ${isPositive ? 'text-green-600 dark:text-green-400' : 'text-red-500'}`}>
                    <span className="material-symbols-outlined text-[12px]">{isPositive ? 'trending_up' : 'trending_down'}</span>
                    {trend}
                </div>
            </div>
            <div className="relative z-10">
                <p className="text-text-muted text-xs font-semibold mb-1 tracking-wide">{label}</p>
                <p className="text-2xl font-extrabold text-text-main dark:text-text-light group-hover:text-primary transition-colors">{value}</p>
            </div>
        </div>
    )
}

function FinancialCard({ icon, title, amount, trend, iconColor, bgGradient, borderColor }) {
    return (
        <div className={`md-card p-5 flex flex-col relative overflow-hidden bg-gradient-to-br ${bgGradient} border ${borderColor} transition-all duration-300 hover:shadow-lg`}>
            <div className="flex justify-between items-center mb-6 z-10">
                <div className="flex items-center gap-3">
                    <div className={`${iconColor} bg-white dark:bg-black/20 p-2 rounded-lg shadow-sm`}>
                        <span className="material-symbols-outlined text-[20px]">{icon}</span>
                    </div>
                    <span className="font-bold text-sm text-text-main dark:text-text-light">{title}</span>
                </div>
                <span className="text-green-600 dark:text-green-400 bg-green-500/10 text-[11px] font-bold px-2 py-1 rounded-md border border-green-500/20">
                    {trend}
                </span>
            </div>

            <div className="z-10 mt-auto">
                <p className="text-2xl md:text-3xl font-extrabold text-text-main dark:text-text-light tracking-tight">{amount}</p>
            </div>

            {/* Pattern/Texture overlay (subtle) */}
            <div className="absolute inset-0 opacity-[0.03] dark:opacity-[0.05]" style={{ backgroundImage: 'radial-gradient(circle at 2px 2px, currentColor 1px, transparent 0)', backgroundSize: '24px 24px' }}></div>
        </div>
    )
}

function BookRow({ title, author, reads, status, coverHue }) {
    const statusStyles = {
        trending: 'bg-green-500/10 border-green-500/20 text-green-600 dark:text-green-400',
        stable: 'bg-blue-500/10 border-blue-500/20 text-blue-600 dark:text-blue-400',
        new: 'bg-orange-500/10 border-orange-500/20 text-orange-600 dark:text-orange-400',
    }
    const statusLabels = {
        trending: 'Trending',
        stable: 'Stable',
        new: 'New',
    }

    // Dynamic cover tint
    const hueColor = `hsl(${coverHue}, 40%, 45%)`

    return (
        <tr className="hover:bg-surface-light dark:hover:bg-surface-variant-dark transition-colors group">
            <td className="px-6 py-4 flex items-center gap-4">
                <div
                    className="w-[42px] h-[60px] rounded shadow-md relative overflow-hidden border border-black/10 dark:border-white/10 shrink-0"
                    style={{ backgroundColor: hueColor }}
                >
                    {/* Spine illusion */}
                    <div className="absolute top-0 left-0 bottom-0 w-1.5 bg-black/20"></div>
                    {/* Simple geometric pattern for "cover" */}
                    <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-4 h-4 rounded-full bg-white/30 mix-blend-overlay"></div>
                </div>
                <div className="flex flex-col">
                    <span className="text-text-main dark:text-text-light text-sm font-bold group-hover:text-primary transition-colors mb-0.5">{title}</span>
                    <span className="text-text-muted text-xs">{author}</span>
                </div>
            </td>
            <td className="px-6 py-4">
                <span className={`inline-flex items-center px-2 py-0.5 rounded-md border text-[11px] font-bold ${statusStyles[status]}`}>
                    {status === 'trending' ? <span className="material-symbols-outlined text-[14px] mr-1">trending_up</span> : null}
                    {statusLabels[status]}
                </span>
            </td>
            <td className="px-6 py-4 text-right">
                <div className="flex items-center justify-end gap-1 font-bold text-text-main dark:text-text-light">
                    {reads}
                    <span className="text-[10px] text-green-500 bg-green-500/10 p-0.5 rounded ml-1">
                        <span className="material-symbols-outlined text-[10px]">arrow_upward</span>
                    </span>
                </div>
            </td>
        </tr>
    )
}

function ActionItem({ type, typeColor, icon, message, time, onAction }) {
    return (
        <div className="group flex flex-col gap-3 p-4 rounded-xl border border-border-light dark:border-border-dark bg-surface-light/50 dark:bg-surface-dark/20 hover:border-primary/30 hover:bg-glass-surface transition-all duration-300">
            <div className="flex items-start justify-between">
                <div className="flex items-center gap-2">
                    <div className={`p-1.5 rounded-lg bg-white dark:bg-black/30 shadow-sm border border-border-light dark:border-border-dark`}>
                        <span className={`material-symbols-outlined text-[16px] ${typeColor}`}>{icon}</span>
                    </div>
                    <div className="flex flex-col">
                        <span className="text-xs font-bold text-text-main dark:text-text-light">{type}</span>
                        <span className="text-[10px] text-text-muted">{time}</span>
                    </div>
                </div>
            </div>

            <p className="text-xs text-text-secondary leading-relaxed bg-surface-variant dark:bg-surface-variant-dark p-2.5 rounded-lg w-full border border-black/5 dark:border-white/5 line-clamp-2">
                {message}
            </p>

            <button
                onClick={onAction}
                className="w-full py-2 bg-white dark:bg-black/20 hover:bg-primary/5 dark:hover:bg-primary/10 border border-border-light dark:border-border-dark hover:border-primary/30 text-xs font-bold text-primary rounded-lg transition-colors flex items-center justify-center gap-1"
            >
                Review Item
                <span className="material-symbols-outlined text-[14px]">arrow_forward</span>
            </button>
        </div>
    )
}

export default Dashboard
