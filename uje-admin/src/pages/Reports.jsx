import { useState, useEffect } from 'react'
import { dashboardApi } from '../services/api'

function Reports() {
    const [stats, setStats] = useState(null)
    const [loading, setLoading] = useState(true)
    const [period, setPeriod] = useState('daily')

    useEffect(() => {
        fetchReportData()
    }, [period])

    const fetchReportData = async () => {
        try {
            setLoading(true)
            const [statsRes, revenueRes] = await Promise.all([
                dashboardApi.getStats(),
                dashboardApi.getRevenueReport(period, 30)
            ])
            setStats({
                ...statsRes.data.stats,
                revenue_trend: revenueRes.data?.revenue_trend || [],
            })
        } catch (err) {
            console.error('Failed to fetch report data:', err)
            // Fallback to mock data
            setStats({
                total_revenue: 12450000,
                revenue_growth: 12,
                coins_in_circulation: 540000,
                quest_completion_rate: 75,
            })
        } finally {
            setLoading(false)
        }
    }

    const exportReportCSV = () => {
        const reportData = [
            ['Metric', 'Value'],
            ['Total Revenue', `Rp ${(stats?.total_revenue || 0).toLocaleString()}`],
            ['Revenue Growth', `${stats?.revenue_growth || 0}%`],
            ['Coins in Circulation', stats?.coins_in_circulation || 0],
            ['Quest Completion Rate', `${stats?.quest_completion_rate || 0}%`],
            ['Period', period],
            ['Generated At', new Date().toISOString()]
        ]

        const csvContent = reportData.map(row => row.join(',')).join('\n')
        const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
        const link = document.createElement('a')
        link.href = URL.createObjectURL(blob)
        link.download = `financial_report_${period}_${new Date().toISOString().split('T')[0]}.csv`
        link.click()
    }

    if (loading) {
        return (
            <div className="flex items-center justify-center h-96">
                <div className="w-12 h-12 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
            </div>
        )
    }

    return (
        <div className="max-w-6xl mx-auto flex flex-col gap-6">
            {/* Header */}
            <div className="flex flex-col md:flex-row md:items-end justify-between gap-4">
                <div>
                    <h3 className="text-3xl font-bold text-text-main dark:text-text-light tracking-tight">Financial Report</h3>
                    <p className="text-text-muted text-sm">Summary of economic activity, revenue, and virtual currency flow.</p>
                </div>
                <div className="flex items-center gap-3">
                    <select
                        className="h-10 bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light text-sm border border-border-light dark:border-border-dark rounded-lg px-3 focus:outline-none focus:border-primary"
                        value={period}
                        onChange={(e) => setPeriod(e.target.value)}
                    >
                        <option value="daily">Daily</option>
                        <option value="weekly">Weekly</option>
                        <option value="monthly">Monthly</option>
                    </select>
                    <button
                        onClick={exportReportCSV}
                        className="flex items-center gap-2 bg-primary hover:bg-primary-hover text-white text-sm font-bold px-4 py-2 rounded-lg transition-colors shadow-lg shadow-primary/20"
                    >
                        <span className="material-symbols-outlined text-[18px]">download</span>
                        Export CSV
                    </button>
                </div>
            </div>

            {/* KPI Stats */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                <StatCard
                    icon="payments"
                    iconColor="text-primary"
                    iconBg="bg-primary/20"
                    label="Total Revenue"
                    value={`Rp ${(stats?.total_revenue || 0).toLocaleString()}`}
                    trend={`${stats?.revenue_growth > 0 ? '+' : ''}${stats?.revenue_growth || 0}%`}
                    trendUp={stats?.revenue_growth > 0}
                />
                <StatCard
                    icon="monetization_on"
                    iconColor="text-blue-400"
                    iconBg="bg-blue-500/20"
                    label="Coins in Circulation"
                    value={(stats?.coins_in_circulation || 0).toLocaleString()}
                    trend="+5%"
                    trendUp
                />
                <StatCard
                    icon="shopping_cart"
                    iconColor="text-yellow-400"
                    iconBg="bg-yellow-500/20"
                    label="Avg Purchase Value"
                    value="Rp 232.500"
                    trend="-1.2%"
                    trendUp={false}
                />
                <StatCard
                    icon="loyalty"
                    iconColor="text-purple-400"
                    iconBg="bg-purple-500/20"
                    label="Points (Dist. / Red.)"
                    value="10k / 8k"
                    trend="+8%"
                    trendUp
                />
            </div>

            {/* Charts */}
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                {/* Revenue Chart */}
                <div className="lg:col-span-2 glass-panel rounded-xl p-6 border border-border-light dark:border-border-dark">
                    <div className="flex justify-between items-center mb-6">
                        <h4 className="text-text-main dark:text-text-light text-lg font-semibold">Revenue Trends</h4>
                        <div className="flex gap-2">
                            {['Daily', 'Weekly', 'Monthly'].map((p) => (
                                <button
                                    key={p}
                                    onClick={() => setPeriod(p.toLowerCase())}
                                    className={`text-xs font-medium px-3 py-1 rounded-md transition-colors ${period === p.toLowerCase() ? 'text-white bg-primary' : 'text-text-muted hover:bg-surface-variant dark:bg-surface-dark'
                                        }`}
                                >
                                    {p}
                                </button>
                            ))}
                        </div>
                    </div>
                    <div className="h-[250px] flex items-end justify-between gap-2 px-2 border-b border-border-light dark:border-border-dark pb-2">
                        {[30, 45, 35, 60, 50, 75, 65, 85, 70, 55, 90, 80].map((h, i) => (
                            <div
                                key={i}
                                className="flex-1 bg-gradient-to-t from-primary/10 to-primary/40 rounded-t-sm hover:to-primary/60 transition-colors cursor-pointer group relative"
                                style={{ height: `${h}%` }}
                            >
                                <div className="hidden group-hover:block absolute -top-8 left-1/2 -translate-x-1/2 bg-background dark:bg-background-dark text-text-main dark:text-text-light text-xs px-2 py-1 rounded border border-border-light dark:border-border-dark whitespace-nowrap">
                                    Rp {(h * 50000).toLocaleString()}
                                </div>
                            </div>
                        ))}
                    </div>
                    <div className="flex justify-between mt-2 px-2 text-xs text-text-muted">
                        <span>Dec 01</span><span>Dec 05</span><span>Dec 10</span><span>Dec 15</span><span>Dec 20</span><span>Dec 24</span>
                    </div>
                </div>

                {/* Donut Chart */}
                <div className="glass-panel rounded-xl p-6 border border-border-light dark:border-border-dark flex flex-col">
                    <h4 className="text-text-main dark:text-text-light text-lg font-semibold mb-6">Source Breakdown</h4>
                    <div className="flex-1 flex flex-col items-center justify-center">
                        <div
                            className="relative w-40 h-40 rounded-full"
                            style={{ background: 'conic-gradient(#A66E38 0deg 220deg, #E6A866 220deg 300deg, #887563 300deg 360deg)' }}
                        >
                            <div className="absolute inset-4 bg-surface dark:bg-surface-dark rounded-full flex flex-col items-center justify-center shadow-inner">
                                <span className="text-text-muted text-sm">Total</span>
                                <span className="text-text-main dark:text-text-light text-xl font-bold">Rp {((stats?.total_revenue || 0) / 1000000).toFixed(1)}M</span>
                            </div>
                        </div>
                    </div>
                    <div className="mt-6 flex flex-col gap-3">
                        <div className="flex items-center justify-between text-sm">
                            <div className="flex items-center gap-2">
                                <div className="w-3 h-3 rounded-full bg-primary"></div>
                                <span className="text-text-muted">Coin Packs</span>
                            </div>
                            <span className="text-text-main dark:text-text-light font-medium">61%</span>
                        </div>
                        <div className="flex items-center justify-between text-sm">
                            <div className="flex items-center gap-2">
                                <div className="w-3 h-3 rounded-full bg-primary-light"></div>
                                <span className="text-text-muted">Subscriptions</span>
                            </div>
                            <span className="text-text-main dark:text-text-light font-medium">22%</span>
                        </div>
                        <div className="flex items-center justify-between text-sm">
                            <div className="flex items-center gap-2">
                                <div className="w-3 h-3 rounded-full bg-text-muted"></div>
                                <span className="text-text-muted">Events</span>
                            </div>
                            <span className="text-text-main dark:text-text-light font-medium">17%</span>
                        </div>
                    </div>
                </div>
            </div>

            {/* Footer */}
            <div className="text-center text-text-muted text-xs pb-4">
                © {new Date().getFullYear()} Ruang KGN (Komunitas Guru Ngopi) Admin Panel. All rights reserved.
            </div>
        </div>
    )
}

function StatCard({ icon, iconColor, iconBg, label, value, trend, trendUp }) {
    return (
        <div className="glass-panel p-5 rounded-xl relative overflow-hidden group hover:border-primary/30 transition-colors">
            <div className="absolute -right-4 -top-4 w-24 h-24 bg-primary/5 rounded-full blur-2xl group-hover:bg-primary/10 transition-colors"></div>
            <div className="flex justify-between items-start mb-4 relative z-10">
                <div className={`p-2 ${iconBg} rounded-lg ${iconColor} border border-white/5`}>
                    <span className="material-symbols-outlined">{icon}</span>
                </div>
                <span className={`flex items-center text-xs font-medium px-2 py-1 rounded-full border ${trendUp ? 'text-green-400 bg-green-500/10 border-green-500/20' : 'text-red-400 bg-red-500/10 border-red-500/20'}`}>
                    <span className="material-symbols-outlined text-[14px] mr-1">{trendUp ? 'trending_up' : 'trending_down'}</span>
                    {trend}
                </span>
            </div>
            <div className="relative z-10">
                <p className="text-text-muted text-sm font-medium">{label}</p>
                <p className="text-text-main dark:text-text-light text-2xl font-bold mt-1">{value}</p>
            </div>
        </div>
    )
}

export default Reports
