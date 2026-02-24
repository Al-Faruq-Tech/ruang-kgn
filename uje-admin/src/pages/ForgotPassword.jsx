import { useState } from 'react'
import { Link } from 'react-router-dom'
import { authApi } from '../services/api'
import { useToast } from '../context/ToastContext'

export default function ForgotPassword() {
    const [email, setEmail] = useState('')
    const [isLoading, setIsLoading] = useState(false)
    const [isSent, setIsSent] = useState(false)
    const { showToast } = useToast()

    const handleSubmit = async (e) => {
        e.preventDefault()
        setIsLoading(true)
        try {
            await authApi.forgotPassword(email)
            setIsSent(true)
            showToast('Link reset password telah dikirim ke email Anda.', 'success')
        } catch (error) {
            showToast(error.response?.data?.message || 'Gagal mengirim email reset', 'error')
        } finally {
            setIsLoading(false)
        }
    }

    if (isSent) {
        return (
            <div className="login-page">
                <div className="login-blob login-blob-1" />
                <div className="login-blob login-blob-2" />
                <div className="login-blob login-blob-3" />
                <div className="login-container">
                    <div className="login-form-card" style={{ textAlign: 'center' }}>
                        <div style={{ marginBottom: 8 }}>
                            <span className="material-symbols-outlined" style={{ fontSize: 48, color: 'var(--color-highlight-latte)' }}>mark_email_read</span>
                        </div>
                        <h2 style={{ fontSize: 22, fontWeight: 700, color: 'var(--color-primary-coffee)', margin: '0 0 12px' }}>Cek Email Anda</h2>
                        <p style={{ fontSize: 14, color: 'var(--color-text-secondary)', marginBottom: 16, lineHeight: 1.6 }}>
                            Kami telah mengirimkan link untuk mereset password ke <strong>{email}</strong>.
                        </p>
                        <p style={{ fontSize: 12, color: 'var(--color-text-muted)', marginBottom: 20, lineHeight: 1.5 }}>
                            Jika Anda menggunakan environment development, silakan cek <code style={{ background: 'var(--color-surface-dim)', padding: '2px 6px', borderRadius: 6 }}>uje-api/storage/logs/laravel.log</code> untuk mendapatkan link reset.
                        </p>
                        <Link to="/login" className="login-forgot-link" style={{ fontSize: 14 }}>
                            ← Kembali ke Login
                        </Link>
                    </div>
                </div>
            </div>
        )
    }

    return (
        <div className="login-page">
            <div className="login-blob login-blob-1" />
            <div className="login-blob login-blob-2" />
            <div className="login-blob login-blob-3" />

            <div className="login-container">
                <div className="login-header">
                    <div className="login-logo-glow">
                        <div className="login-logo-box">
                            <span className="material-symbols-outlined" style={{ fontSize: 36, color: 'var(--color-highlight-latte)' }}>lock_reset</span>
                        </div>
                    </div>
                    <h1 className="login-title" style={{ fontSize: 26 }}>Lupa Password?</h1>
                    <p className="login-subtitle">Masukkan email Anda untuk mendapatkan link reset.</p>
                </div>

                <form className="login-form-card" onSubmit={handleSubmit}>
                    <div className="login-field">
                        <label className="login-label">Email Address</label>
                        <div className="login-input-wrap">
                            <span className="material-symbols-outlined login-input-icon">mail</span>
                            <input
                                id="email"
                                type="email"
                                autoComplete="email"
                                required
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                className="login-input"
                                placeholder="admin@ruangkgn.id"
                            />
                        </div>
                    </div>

                    <button
                        type="submit"
                        disabled={isLoading}
                        className="login-submit-btn"
                    >
                        {isLoading ? (
                            <>
                                <span className="material-symbols-outlined animate-spin" style={{ fontSize: 20 }}>progress_activity</span>
                                <span>Mengirim…</span>
                            </>
                        ) : (
                            <>
                                <span>Kirim Link Reset</span>
                                <span className="material-symbols-outlined" style={{ fontSize: 20 }}>send</span>
                            </>
                        )}
                    </button>

                    <div style={{ textAlign: 'center', marginTop: 4 }}>
                        <Link to="/login" className="login-forgot-link">
                            ← Kembali ke halaman login
                        </Link>
                    </div>
                </form>
            </div>
        </div>
    )
}
