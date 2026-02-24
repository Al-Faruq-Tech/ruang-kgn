import { useState, useEffect } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { authApi } from '../services/api'
import { useToast } from '../context/ToastContext'

export default function ResetPassword() {
    const [searchParams] = useSearchParams()
    const navigate = useNavigate()
    const { showToast } = useToast()

    const [token, setToken] = useState('')
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [passwordConfirmation, setPasswordConfirmation] = useState('')
    const [isLoading, setIsLoading] = useState(false)

    useEffect(() => {
        const tokenParam = searchParams.get('token')
        const emailParam = searchParams.get('email')
        if (tokenParam) setToken(tokenParam)
        if (emailParam) setEmail(emailParam)
    }, [searchParams])

    const handleSubmit = async (e) => {
        e.preventDefault()
        if (password !== passwordConfirmation) {
            showToast('Konfirmasi password tidak cocok', 'error')
            return
        }
        setIsLoading(true)
        try {
            await authApi.resetPassword(token, email, password, passwordConfirmation)
            showToast('Password berhasil diubah. Silakan login dengan password baru.', 'success')
            navigate('/login')
        } catch (error) {
            showToast(error.response?.data?.message || 'Gagal mereset password', 'error')
        } finally {
            setIsLoading(false)
        }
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
                            <span className="material-symbols-outlined" style={{ fontSize: 36, color: 'var(--color-highlight-latte)' }}>password</span>
                        </div>
                    </div>
                    <h1 className="login-title" style={{ fontSize: 26 }}>Reset Password</h1>
                    <p className="login-subtitle">Buat password baru untuk akun <strong>{email}</strong></p>
                </div>

                <form className="login-form-card" onSubmit={handleSubmit}>
                    <input type="hidden" name="token" value={token} />
                    <input type="hidden" name="email" value={email} />

                    <div className="login-field">
                        <label className="login-label">Password Baru</label>
                        <div className="login-input-wrap">
                            <span className="material-symbols-outlined login-input-icon">lock</span>
                            <input
                                id="password"
                                type="password"
                                required
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                className="login-input"
                                placeholder="Masukkan password baru"
                            />
                        </div>
                    </div>

                    <div className="login-field">
                        <label className="login-label">Konfirmasi Password Baru</label>
                        <div className="login-input-wrap">
                            <span className="material-symbols-outlined login-input-icon">lock</span>
                            <input
                                id="password_confirmation"
                                type="password"
                                required
                                value={passwordConfirmation}
                                onChange={(e) => setPasswordConfirmation(e.target.value)}
                                className="login-input"
                                placeholder="Ulangi password baru"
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
                                <span>Memproses…</span>
                            </>
                        ) : (
                            <>
                                <span>Ubah Password</span>
                                <span className="material-symbols-outlined" style={{ fontSize: 20 }}>check</span>
                            </>
                        )}
                    </button>

                    <div style={{ textAlign: 'center', marginTop: 4 }}>
                        <Link to="/login" className="login-forgot-link">
                            ← Kembali ke Login
                        </Link>
                    </div>
                </form>
            </div>
        </div>
    )
}
