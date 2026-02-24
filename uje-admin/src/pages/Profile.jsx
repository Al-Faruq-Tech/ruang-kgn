import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { authApi } from '../services/api'

function Profile() {
    const { user } = useAuth()
    const { showToast } = useToast()

    const [isEditing, setIsEditing] = useState(false)
    const [saving, setSaving] = useState(false)
    const [form, setForm] = useState({
        name: user?.name || '',
        email: user?.email || '',
    })
    const [passwordForm, setPasswordForm] = useState({
        current_password: '',
        new_password: '',
        new_password_confirmation: '',
    })
    const [showPasswordSection, setShowPasswordSection] = useState(false)

    const handleSaveProfile = async () => {
        try {
            setSaving(true)
            // In production, call an API like authApi.updateProfile(form)
            await new Promise(r => setTimeout(r, 800)) // simulate
            showToast('Profile updated successfully!', 'success')
            setIsEditing(false)
        } catch {
            showToast('Failed to update profile', 'error')
        } finally {
            setSaving(false)
        }
    }

    const handleChangePassword = async () => {
        if (passwordForm.new_password !== passwordForm.new_password_confirmation) {
            showToast('Passwords do not match', 'error')
            return
        }
        if (passwordForm.new_password.length < 8) {
            showToast('Password must be at least 8 characters', 'error')
            return
        }
        try {
            setSaving(true)
            await new Promise(r => setTimeout(r, 800)) // simulate
            showToast('Password changed successfully!', 'success')
            setPasswordForm({ current_password: '', new_password: '', new_password_confirmation: '' })
            setShowPasswordSection(false)
        } catch {
            showToast('Failed to change password', 'error')
        } finally {
            setSaving(false)
        }
    }

    const initials = user?.name
        ? user.name.split(' ').map(w => w[0]).join('').toUpperCase().slice(0, 2)
        : 'AD'

    const joinDate = user?.created_at
        ? new Date(user.created_at).toLocaleDateString('id-ID', { year: 'numeric', month: 'long', day: 'numeric' })
        : '—'

    return (
        <div className="space-y-8 max-w-4xl mx-auto pb-8">
            {/* Profile Header Banner */}
            <div className="relative md-card overflow-hidden animate-fade-in-up">
                {/* Gradient background */}
                <div
                    className="h-40 md:h-48 relative"
                    style={{
                        background: 'linear-gradient(135deg, var(--color-coffee-gradient-start), var(--color-coffee-gradient-end))',
                    }}
                >
                    {/* Decorative elements */}
                    <div className="absolute top-0 right-0 -mt-8 -mr-8 w-48 h-48 bg-white/10 rounded-full blur-3xl pointer-events-none"></div>
                    <div className="absolute bottom-0 left-0 -mb-12 -ml-12 w-64 h-64 bg-white/5 rounded-full blur-3xl pointer-events-none"></div>
                    <div className="absolute inset-0 opacity-[0.04]" style={{ backgroundImage: 'radial-gradient(circle at 2px 2px, white 1px, transparent 0)', backgroundSize: '32px 32px' }}></div>

                    {/* Pattern overlay */}
                    <div className="absolute bottom-4 right-6 flex items-center gap-2 text-white/40 text-xs font-semibold">
                        <span className="material-symbols-outlined text-sm">shield</span>
                        ADMINISTRATOR
                    </div>
                </div>

                {/* Avatar & Info */}
                <div className="px-6 md:px-8 pb-6 -mt-16 relative z-10">
                    <div className="flex flex-col md:flex-row items-start md:items-end gap-5">
                        {/* Large Avatar */}
                        <div
                            className="w-28 h-28 rounded-2xl flex items-center justify-center text-3xl font-black text-white shadow-xl border-4 shrink-0"
                            style={{
                                background: 'linear-gradient(135deg, var(--color-progress-start), var(--color-progress-end))',
                                borderColor: 'var(--color-glass-surface)',
                                boxShadow: '0 8px 32px rgba(166, 110, 56, 0.3)',
                            }}
                        >
                            {initials}
                        </div>

                        <div className="flex-1 flex flex-col md:flex-row md:items-end md:justify-between gap-4 w-full pt-2">
                            <div>
                                <h1 className="text-2xl md:text-3xl font-extrabold text-text-main dark:text-text-light tracking-tight">
                                    {user?.name || 'Admin User'}
                                </h1>
                                <p className="text-text-muted text-sm mt-1 flex items-center gap-2">
                                    <span className="material-symbols-outlined text-sm">mail</span>
                                    {user?.email || 'admin@ruangkgn.id'}
                                </p>
                            </div>

                            <button
                                onClick={() => setIsEditing(!isEditing)}
                                className="md-button flex items-center gap-2 text-sm shrink-0"
                                style={{
                                    background: isEditing ? 'var(--color-surface-dim)' : 'linear-gradient(135deg, var(--color-progress-start), var(--color-progress-end))',
                                    color: isEditing ? 'var(--color-text-primary)' : 'white',
                                    boxShadow: isEditing ? 'none' : '0 4px 16px rgba(224, 159, 86, 0.35)',
                                }}
                            >
                                <span className="material-symbols-outlined text-[18px]">{isEditing ? 'close' : 'edit'}</span>
                                {isEditing ? 'Cancel' : 'Edit Profile'}
                            </button>
                        </div>
                    </div>
                </div>
            </div>

            {/* Info Cards Grid */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-5 animate-fade-in-up delay-100">
                <InfoCard icon="badge" label="Role" value="Administrator" iconColor="text-primary" iconBg="bg-primary/10 dark:bg-primary/20" />
                <InfoCard icon="calendar_today" label="Member Since" value={joinDate} iconColor="text-blue-500 dark:text-blue-400" iconBg="bg-blue-500/10 dark:bg-blue-500/20" />
                <InfoCard icon="verified" label="Status" value="Active" iconColor="text-emerald-500 dark:text-emerald-400" iconBg="bg-emerald-500/10 dark:bg-emerald-500/20" badge />
            </div>

            {/* Main Content Row */}
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 animate-fade-in-up delay-200">
                {/* Profile Details / Edit Form */}
                <div className="lg:col-span-2 md-card p-6">
                    <div className="flex items-center gap-2 mb-6">
                        <span className="material-symbols-outlined text-primary">person</span>
                        <h3 className="text-lg font-bold text-text-main dark:text-text-light">
                            {isEditing ? 'Edit Profile' : 'Profile Details'}
                        </h3>
                    </div>

                    {isEditing ? (
                        <div className="space-y-5">
                            <FormField
                                icon="person"
                                label="Full Name"
                                value={form.name}
                                onChange={(v) => setForm({ ...form, name: v })}
                            />
                            <FormField
                                icon="mail"
                                label="Email Address"
                                value={form.email}
                                onChange={(v) => setForm({ ...form, email: v })}
                                type="email"
                            />

                            <div className="flex justify-end pt-2">
                                <button
                                    onClick={handleSaveProfile}
                                    disabled={saving}
                                    className="md-button md-button-primary flex items-center gap-2 text-sm"
                                >
                                    {saving ? (
                                        <div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></div>
                                    ) : (
                                        <span className="material-symbols-outlined text-[18px]">save</span>
                                    )}
                                    {saving ? 'Saving...' : 'Save Changes'}
                                </button>
                            </div>
                        </div>
                    ) : (
                        <div className="space-y-5">
                            <DetailRow icon="person" label="Full Name" value={user?.name || 'Admin User'} />
                            <DetailRow icon="mail" label="Email" value={user?.email || 'admin@ruangkgn.id'} />
                            <DetailRow icon="badge" label="Role" value="Administrator" />
                            <DetailRow icon="calendar_today" label="Joined" value={joinDate} />
                            <DetailRow icon="language" label="Timezone" value="Asia/Jakarta (WIB)" />
                        </div>
                    )}
                </div>

                {/* Quick Actions Sidebar */}
                <div className="flex flex-col gap-6">
                    {/* Security Card */}
                    <div className="md-card p-6">
                        <div className="flex items-center gap-2 mb-5">
                            <span className="material-symbols-outlined text-primary">security</span>
                            <h3 className="text-sm font-bold text-text-main dark:text-text-light tracking-wide">Security</h3>
                        </div>

                        {showPasswordSection ? (
                            <div className="space-y-4">
                                <FormField
                                    icon="lock"
                                    label="Current Password"
                                    value={passwordForm.current_password}
                                    onChange={(v) => setPasswordForm({ ...passwordForm, current_password: v })}
                                    type="password"
                                />
                                <FormField
                                    icon="lock_reset"
                                    label="New Password"
                                    value={passwordForm.new_password}
                                    onChange={(v) => setPasswordForm({ ...passwordForm, new_password: v })}
                                    type="password"
                                />
                                <FormField
                                    icon="lock_reset"
                                    label="Confirm New Password"
                                    value={passwordForm.new_password_confirmation}
                                    onChange={(v) => setPasswordForm({ ...passwordForm, new_password_confirmation: v })}
                                    type="password"
                                />
                                <div className="flex gap-2 pt-1">
                                    <button
                                        onClick={() => setShowPasswordSection(false)}
                                        className="flex-1 py-2.5 rounded-full text-xs font-semibold border transition-colors"
                                        style={{ borderColor: 'var(--color-glass-border)', color: 'var(--color-text-secondary)' }}
                                    >
                                        Cancel
                                    </button>
                                    <button
                                        onClick={handleChangePassword}
                                        disabled={saving}
                                        className="flex-1 md-button md-button-primary text-xs py-2.5"
                                    >
                                        {saving ? 'Saving...' : 'Update'}
                                    </button>
                                </div>
                            </div>
                        ) : (
                            <div className="space-y-3">
                                <ActionButton
                                    icon="lock_reset"
                                    label="Change Password"
                                    onClick={() => setShowPasswordSection(true)}
                                />
                                <ActionButton
                                    icon="devices"
                                    label="Manage Sessions"
                                    onClick={() => showToast('Session management coming soon', 'info')}
                                />
                            </div>
                        )}
                    </div>

                    {/* Activity Summary Card */}
                    <div className="md-card p-6 relative overflow-hidden">
                        <div className="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-primary to-highlight-latte"></div>
                        <div className="flex items-center gap-2 mb-5">
                            <span className="material-symbols-outlined text-primary">insights</span>
                            <h3 className="text-sm font-bold text-text-main dark:text-text-light tracking-wide">Activity</h3>
                        </div>

                        <div className="space-y-4">
                            <ActivityItem icon="login" label="Last Login" value="Just now" />
                            <ActivityItem icon="history" label="Sessions Today" value="3" />
                            <ActivityItem icon="monitor" label="Device" value="Desktop" />
                        </div>
                    </div>
                </div>
            </div>
        </div>
    )
}

/* ─── Sub-components ────────────────────────── */

function InfoCard({ icon, label, value, iconColor, iconBg, badge }) {
    return (
        <div className="md-card p-5 relative overflow-hidden group hover:border-primary/30 transition-all duration-300 hover:-translate-y-1">
            <div className={`absolute top-0 right-0 w-20 h-20 rounded-full -mr-8 -mt-8 opacity-10 ${iconBg.split(' ')[0]} transition-transform duration-500 group-hover:scale-150`}></div>
            <div className="flex items-center gap-3 relative z-10">
                <div className={`${iconBg} p-2.5 rounded-xl ${iconColor} shadow-sm border border-black/5 dark:border-white/5`}>
                    <span className="material-symbols-outlined text-[20px]">{icon}</span>
                </div>
                <div>
                    <p className="text-text-muted text-[11px] font-semibold tracking-wide uppercase">{label}</p>
                    <div className="flex items-center gap-2">
                        <p className="text-sm font-bold text-text-main dark:text-text-light">{value}</p>
                        {badge && (
                            <span className="inline-block w-2 h-2 rounded-full bg-emerald-500 shadow-[0_0_8px_#22c55e]"></span>
                        )}
                    </div>
                </div>
            </div>
        </div>
    )
}

function DetailRow({ icon, label, value }) {
    return (
        <div
            className="flex items-center gap-4 p-3.5 rounded-xl transition-colors"
            style={{ background: 'var(--color-surface-dim)', border: '1px solid var(--color-glass-border)' }}
        >
            <div className="p-2 rounded-lg bg-primary/10 dark:bg-primary/20">
                <span className="material-symbols-outlined text-primary text-[18px]">{icon}</span>
            </div>
            <div className="flex-1 min-w-0">
                <p className="text-[11px] font-semibold text-text-muted uppercase tracking-wide">{label}</p>
                <p className="text-sm font-bold text-text-main dark:text-text-light truncate">{value}</p>
            </div>
        </div>
    )
}

function FormField({ icon, label, value, onChange, type = 'text' }) {
    return (
        <div className="flex flex-col gap-1.5">
            <label className="text-xs font-semibold text-text-muted pl-1">{label}</label>
            <div className="relative">
                <span className="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-primary/60 text-[18px] pointer-events-none">
                    {icon}
                </span>
                <input
                    type={type}
                    value={value}
                    onChange={(e) => onChange(e.target.value)}
                    className="w-full pl-10 pr-4 py-3 rounded-xl text-sm font-medium focus:outline-none transition-all"
                    style={{
                        background: 'var(--color-glass-surface-light)',
                        border: '1px solid var(--color-glass-border)',
                        color: 'var(--color-text-primary)',
                        boxShadow: '0 2px 6px rgba(224, 159, 86, 0.06)',
                    }}
                    onFocus={(e) => {
                        e.target.style.borderColor = 'var(--color-highlight-latte)'
                        e.target.style.boxShadow = '0 0 0 3px rgba(224,159,86,0.15), 0 2px 8px rgba(224,159,86,0.12)'
                    }}
                    onBlur={(e) => {
                        e.target.style.borderColor = 'var(--color-glass-border)'
                        e.target.style.boxShadow = '0 2px 6px rgba(224, 159, 86, 0.06)'
                    }}
                />
            </div>
        </div>
    )
}

function ActionButton({ icon, label, onClick }) {
    return (
        <button
            onClick={onClick}
            className="w-full flex items-center gap-3 p-3 rounded-xl text-sm font-semibold transition-all duration-200 group/btn"
            style={{
                background: 'var(--color-surface-dim)',
                border: '1px solid var(--color-glass-border)',
                color: 'var(--color-text-primary)',
            }}
            onMouseEnter={(e) => {
                e.currentTarget.style.borderColor = 'var(--color-primary)'
                e.currentTarget.style.background = 'rgba(166,110,56,0.06)'
            }}
            onMouseLeave={(e) => {
                e.currentTarget.style.borderColor = 'var(--color-glass-border)'
                e.currentTarget.style.background = 'var(--color-surface-dim)'
            }}
        >
            <div className="p-1.5 rounded-lg bg-primary/10 dark:bg-primary/20">
                <span className="material-symbols-outlined text-primary text-[18px]">{icon}</span>
            </div>
            {label}
            <span className="material-symbols-outlined text-text-muted text-[16px] ml-auto">chevron_right</span>
        </button>
    )
}

function ActivityItem({ icon, label, value }) {
    return (
        <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
                <span className="material-symbols-outlined text-text-muted text-[18px]">{icon}</span>
                <span className="text-xs text-text-muted font-medium">{label}</span>
            </div>
            <span className="text-xs font-bold text-text-main dark:text-text-light">{value}</span>
        </div>
    )
}

export default Profile
