import { createContext, useContext, useState, useEffect } from 'react';
import { authApi } from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    // Check if user is authenticated on mount
    useEffect(() => {
        const token = localStorage.getItem('admin_token');
        if (token) {
            checkAuth();
        } else {
            setLoading(false);
        }
    }, []);

    const checkAuth = async () => {
        try {
            const response = await authApi.me();
            if (response.data.data?.is_admin) {
                setUser(response.data.data);
            } else {
                // Not an admin, clear token
                localStorage.removeItem('admin_token');
                setError('Access denied. Admin privileges required.');
            }
        } catch (err) {
            localStorage.removeItem('admin_token');
            setError('Session expired. Please login again.');
        } finally {
            setLoading(false);
        }
    };

    const login = async (email, password) => {
        setLoading(true);
        setError(null);
        try {
            const response = await authApi.login(email, password);
            const { access_token, user: userData } = response.data;

            if (!userData.is_admin) {
                setError('Access denied. Admin privileges required.');
                setLoading(false);
                return false;
            }

            localStorage.setItem('admin_token', access_token);
            setUser(userData);
            setLoading(false);
            return true;
        } catch (err) {
            setError(err.response?.data?.message || 'Login failed. Please check your credentials.');
            setLoading(false);
            return false;
        }
    };

    const logout = async () => {
        try {
            await authApi.logout();
        } catch (err) {
            // Ignore logout errors
        } finally {
            localStorage.removeItem('admin_token');
            setUser(null);
        }
    };

    const value = {
        user,
        loading,
        error,
        isAuthenticated: !!user,
        login,
        logout,
        clearError: () => setError(null),
    };

    return (
        <AuthContext.Provider value={value}>
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error('useAuth must be used within an AuthProvider');
    }
    return context;
}

export default AuthContext;
