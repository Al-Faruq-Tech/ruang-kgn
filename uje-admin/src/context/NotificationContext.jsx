import React, { createContext, useEffect, useContext } from 'react';
import echo from '../echo';
import { useAuth } from './AuthContext';
import { useToast } from './ToastContext';

const NotificationContext = createContext();

export const NotificationProvider = ({ children }) => {
    const { user } = useAuth();
    const userId = user?.id;
    const isAdmin = user?.role === 'admin'; // Adjust based on actual user object structure

    const { showToast } = useToast();

    useEffect(() => {
        // Admin Notifications
        if (isAdmin) {
            echo.private('admin-channel')
                .listen('VerificationRequested', (e) => {
                    showToast(`New Verification Request: ${e.userName}`, 'info');
                })
                .listen('StoryCreated', (e) => {
                    showToast(`New Story Published: ${e.storyTitle} by ${e.authorName}`, 'info');
                });
        }

        // User Notifications
        if (userId) {
            echo.private(`user.${userId}`)
                .listen('VerificationReviewed', (e) => {
                    const type = e.status === 'approved' ? 'success' : 'error';
                    showToast(`Verification ${e.status}: ${e.message || ''}`, type);
                })
                .listen('StoryReviewed', (e) => {
                    const type = e.status === 'approved' ? 'success' : 'error';
                    showToast(`Story ${e.status}: ${e.storyTitle} - ${e.message}`, type);
                });
        }

        return () => {
            if (isAdmin) echo.leave('admin-channel');
            if (userId) echo.leave(`user.${userId}`);
        };
    }, [userId, isAdmin, showToast]);

    return (
        <NotificationContext.Provider value={{}}>
            {children}
        </NotificationContext.Provider>
    );
};

export const useNotification = () => useContext(NotificationContext);
