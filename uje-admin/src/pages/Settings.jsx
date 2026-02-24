import { useState, useEffect } from 'react'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'

function Settings() {
    const { user } = useAuth()
    const { showToast } = useToast()

    const [profile, setProfile] = useState({
        name: '',
        email: '',
    })
    const [settings, setSettings] = useState({
        maintenanceMode: false,
        allowRegistrations: true,
        enableCreatorMode: true,
    })
    const [saving, setSaving] = useState(false)

    useEffect(() => {
        if (user) {
            setProfile({
                name: user.name || 'Admin User',
                email: user.email || 'admin@ruangkgn.id',
            })
        }
    }, [user])

    const handleSave = async () => {
        setSaving(true)
        try {
            // Simulate API call - in production, connect to real settings API
            await new Promise(resolve => setTimeout(resolve, 500))
            showToast('Settings saved successfully!', 'success')
        } catch (err) {
            console.error('Failed to save settings:', err)
            showToast('Failed to save settings', 'error')
        } finally {
            setSaving(false)
        }
    }

    const handleResetDatabase = () => {
        if (!confirm('Are you sure you want to reset the database? This action cannot be undone!')) return
        if (!confirm('This will DELETE ALL DATA. Type "RESET" in the next prompt to confirm.')) return
        const confirmation = prompt('Type "RESET" to confirm database reset:')
        if (confirmation !== 'RESET') {
            showToast('Database reset cancelled', 'info')
            return
        }
        showToast('Database reset is not implemented for safety reasons', 'warning')
    }

    return (
        <div className="max-w-4xl mx-auto flex flex-col gap-6">
            <div>
                <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Settings</h2>
                <p className="text-text-muted text-sm leading-relaxed mt-1">Manage admin panel and app configuration.</p>
            </div>

            {/* Profile Section */}
            <section className="glass-panel rounded-xl p-6">
                <h3 className="text-lg font-bold text-text-main dark:text-text-light mb-4 flex items-center gap-2">
                    <span className="material-symbols-outlined text-primary">person</span>
                    Admin Profile
                </h3>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div className="space-y-2">
                        <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Full Name</label>
                        <input
                            className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                            value={profile.name}
                            onChange={(e) => setProfile({ ...profile, name: e.target.value })}
                        />
                    </div>
                    <div className="space-y-2">
                        <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Email</label>
                        <input
                            className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                            value={profile.email}
                            onChange={(e) => setProfile({ ...profile, email: e.target.value })}
                        />
                    </div>
                </div>
            </section>

            {/* App Configuration */}
            <section className="glass-panel rounded-xl p-6">
                <h3 className="text-lg font-bold text-text-main dark:text-text-light mb-4 flex items-center gap-2">
                    <span className="material-symbols-outlined text-primary">tune</span>
                    App Configuration
                </h3>
                <div className="space-y-4">
                    <SettingToggle
                        label="Maintenance Mode"
                        description="Disable app access for all users except admins"
                        checked={settings.maintenanceMode}
                        onChange={(checked) => setSettings({ ...settings, maintenanceMode: checked })}
                    />
                    <SettingToggle
                        label="Allow New Registrations"
                        description="Enable new user registration in the app"
                        checked={settings.allowRegistrations}
                        onChange={(checked) => setSettings({ ...settings, allowRegistrations: checked })}
                    />
                    <SettingToggle
                        label="Enable Creator Mode"
                        description="Allow users to apply as content creators"
                        checked={settings.enableCreatorMode}
                        onChange={(checked) => setSettings({ ...settings, enableCreatorMode: checked })}
                    />
                </div>
            </section>

            {/* Danger Zone */}
            <section className="glass-panel rounded-xl p-6 border border-red-900/30">
                <h3 className="text-lg font-bold text-red-400 mb-4 flex items-center gap-2">
                    <span className="material-symbols-outlined">warning</span>
                    Danger Zone
                </h3>
                <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 p-4 bg-red-900/10 rounded-lg border border-red-900/20">
                    <div>
                        <p className="text-text-main dark:text-text-light font-medium">Reset Database</p>
                        <p className="text-text-muted text-sm">This will delete all user data and reset the database.</p>
                    </div>
                    <button
                        onClick={handleResetDatabase}
                        className="px-4 py-2 bg-red-500/20 hover:bg-red-500/30 text-red-400 border border-red-500/30 rounded-lg text-sm font-medium transition-colors"
                    >
                        Reset Database
                    </button>
                </div>
            </section>

            {/* Save Button */}
            <div className="flex justify-end">
                <button
                    onClick={handleSave}
                    disabled={saving}
                    className="px-6 py-3 bg-primary hover:bg-primary-hover disabled:opacity-50 text-white font-bold rounded-lg shadow-lg shadow-primary/20 transition-all flex items-center gap-2"
                >
                    <span className="material-symbols-outlined">{saving ? 'sync' : 'save'}</span>
                    {saving ? 'Saving...' : 'Save Changes'}
                </button>
            </div>
        </div>
    )
}

function SettingToggle({ label, description, checked, onChange }) {
    return (
        <div className="flex items-center justify-between p-4 bg-surface-variant dark:bg-surface-dark/20 rounded-lg border border-border-light dark:border-border-dark">
            <div>
                <p className="text-text-main dark:text-text-light font-medium">{label}</p>
                <p className="text-text-muted text-sm">{description}</p>
            </div>
            <label className="relative inline-flex items-center cursor-pointer">
                <input
                    type="checkbox"
                    className="sr-only peer"
                    checked={checked}
                    onChange={(e) => onChange(e.target.checked)}
                />
                <div className="w-11 h-6 bg-surface-variant dark:bg-surface-dark peer-focus:outline-none peer-focus:ring-2 peer-focus:ring-primary rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:start-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-primary"></div>
            </label>
        </div>
    )
}

export default Settings

