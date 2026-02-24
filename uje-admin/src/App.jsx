import { Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import { ToastProvider } from './context/ToastContext'
import { NotificationProvider } from './context/NotificationContext'
import { ToastContainer } from 'react-toastify'
import 'react-toastify/dist/ReactToastify.css'
import ProtectedRoute from './components/ProtectedRoute'
import AdminLayout from './layouts/AdminLayout'
import Login from './pages/Login'
import ForgotPassword from './pages/ForgotPassword'
import ResetPassword from './pages/ResetPassword'
import Dashboard from './pages/Dashboard'
import Users from './pages/Users'
import UserDetail from './pages/UserDetail'
import Books from './pages/Books'
import BookDetail from './pages/BookDetail'
import Quests from './pages/Quests'
import Rewards from './pages/Rewards'
import Transactions from './pages/Transactions'
import Reports from './pages/Reports'
import Moderation from './pages/Moderation'
import VerificationRequests from './pages/VerificationRequests'
import Achievements from './pages/Achievements'
import Settings from './pages/Settings'
import Contests from './pages/Contests'
import Discussions from './pages/Discussions'
import BedahKarya from './pages/BedahKarya'
import Giving from './pages/Giving'
import Profile from './pages/Profile'

function App() {
    return (
        <ToastProvider>
            <AuthProvider>
                <NotificationProvider>
                    <ToastContainer position="top-right" autoClose={5000} />
                    <Routes>
                        {/* Public routes */}
                        <Route path="/login" element={<Login />} />
                        <Route path="/forgot-password" element={<ForgotPassword />} />
                        <Route path="/reset-password" element={<ResetPassword />} />

                        {/* Protected routes */}
                        <Route path="/" element={
                            <ProtectedRoute>
                                <AdminLayout />
                            </ProtectedRoute>
                        }>
                            <Route index element={<Navigate to="/dashboard" replace />} />
                            <Route path="dashboard" element={<Dashboard />} />
                            <Route path="users" element={<Users />} />
                            <Route path="users/:id" element={<UserDetail />} />
                            <Route path="books" element={<Books />} />
                            <Route path="books/:id" element={<BookDetail />} />
                            <Route path="quests" element={<Quests />} />
                            <Route path="rewards" element={<Rewards />} />
                            <Route path="transactions" element={<Transactions />} />
                            <Route path="moderation" element={<Moderation />} />
                            <Route path="verification-requests" element={<VerificationRequests />} />
                            <Route path="reports" element={<Reports />} />
                            <Route path="achievements" element={<Achievements />} />
                            <Route path="settings" element={<Settings />} />
                            <Route path="contests" element={<Contests />} />
                            <Route path="discussions" element={<Discussions />} />
                            <Route path="bedah-karya" element={<BedahKarya />} />
                            <Route path="giving" element={<Giving />} />
                            <Route path="profile" element={<Profile />} />
                        </Route>

                        {/* Fallback */}
                        <Route path="*" element={<Navigate to="/dashboard" replace />} />
                        {/* Fallback */}
                        <Route path="*" element={<Navigate to="/dashboard" replace />} />
                    </Routes>
                </NotificationProvider>
            </AuthProvider>
        </ToastProvider>
    )
}

export default App
