import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

function Login() {
    const navigate = useNavigate();
    const { login, loading, error, clearError } = useAuth();
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [passwordVisible, setPasswordVisible] = useState(false);

    const handleSubmit = async (e) => {
        e.preventDefault();
        clearError();
        const success = await login(email, password);
        if (success) {
            navigate('/dashboard');
        }
    };

    return (
        <div className="login-page">
            {/* Animated Background Blobs (matching Android BackgroundBlobs) */}
            <div className="login-blob login-blob-1" />
            <div className="login-blob login-blob-2" />
            <div className="login-blob login-blob-3" />

            <div className="login-container">
                {/* Header – Logo + Branding */}
                <div className="login-header">
                    <div className="login-logo-glow">
                        <div className="login-logo-box">
                            <img src="/kgn-logo.png" alt="KGN Logo" style={{ width: '48px', height: '48px', objectFit: 'cover', borderRadius: '12px' }} />
                        </div>
                    </div>
                    <h1 className="login-title">Ruang KGN</h1>
                    <p className="login-subtitle">Writing, Training, Sharing, Giving</p>
                </div>

                {/* Form Card */}
                <form onSubmit={handleSubmit} className="login-form-card">
                    {/* Error Message */}
                    {error && (
                        <div className="login-error">
                            <span className="material-symbols-outlined" style={{ fontSize: 18 }}>error</span>
                            {error}
                        </div>
                    )}

                    {/* Email */}
                    <div className="login-field">
                        <label className="login-label">Email</label>
                        <div className="login-input-wrap">
                            <span className="material-symbols-outlined login-input-icon">mail</span>
                            <input
                                id="login-email"
                                type="email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                className="login-input"
                                placeholder="admin@ruangkgn.id"
                                required
                            />
                        </div>
                    </div>

                    {/* Password */}
                    <div className="login-field">
                        <label className="login-label">Kata Sandi</label>
                        <div className="login-input-wrap">
                            <span className="material-symbols-outlined login-input-icon">lock</span>
                            <input
                                id="login-password"
                                type={passwordVisible ? 'text' : 'password'}
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                className="login-input login-input-password"
                                placeholder="Masukkan kata sandi"
                                required
                            />
                            <button
                                type="button"
                                className="login-toggle-pw"
                                tabIndex={-1}
                                onClick={() => setPasswordVisible(!passwordVisible)}
                            >
                                <span className="material-symbols-outlined">
                                    {passwordVisible ? 'visibility_off' : 'visibility'}
                                </span>
                            </button>
                        </div>
                    </div>

                    {/* Forgot Password */}
                    <div className="login-forgot-row">
                        <a href="/forgot-password" className="login-forgot-link">Lupa Kata Sandi?</a>
                    </div>

                    {/* Submit Button – Gradient like Android */}
                    <button
                        type="submit"
                        disabled={loading}
                        className="login-submit-btn"
                    >
                        {loading ? (
                            <>
                                <span className="material-symbols-outlined animate-spin" style={{ fontSize: 20 }}>progress_activity</span>
                                <span>Signing in…</span>
                            </>
                        ) : (
                            <>
                                <span>MASUK</span>
                                <span className="material-symbols-outlined" style={{ fontSize: 20 }}>arrow_forward</span>
                            </>
                        )}
                    </button>
                </form>

                {/* Footer */}
                <p className="login-footer">
                    © {new Date().getFullYear()} Ruang KGN (Komunitas Guru Ngopi). All rights reserved.
                </p>
            </div>
        </div>
    );
}

export default Login;
