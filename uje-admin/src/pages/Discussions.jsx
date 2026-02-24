import React, { useState, useEffect } from 'react';

const Discussions = () => {
    const [activeTab, setActiveTab] = useState('rooms');
    const [rooms, setRooms] = useState([]);
    const [threads, setThreads] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showRoomModal, setShowRoomModal] = useState(false);
    const [editingRoom, setEditingRoom] = useState(null);
    const [selectedRoomId, setSelectedRoomId] = useState(null);

    const [roomForm, setRoomForm] = useState({
        name: '',
        description: '',
        icon: 'forum',
        color: '#A76E39',
        sort_order: 0,
        is_active: true,
        members_only: false
    });

    useEffect(() => {
        if (activeTab === 'rooms') {
            fetchRooms();
        } else {
            fetchThreads();
        }
    }, [activeTab, selectedRoomId]);

    const fetchRooms = async () => {
        setLoading(true);
        try {
            const token = localStorage.getItem('admin_token');
            const response = await fetch('/api/v1/admin/discussions/rooms', {
                headers: { Authorization: `Bearer ${token}` }
            });
            const data = await response.json();
            setRooms(data.data || []);
        } catch (error) {
            console.error('Error fetching rooms:', error);
        } finally {
            setLoading(false);
        }
    };

    const fetchThreads = async () => {
        setLoading(true);
        try {
            const token = localStorage.getItem('admin_token');
            const url = selectedRoomId
                ? `/api/v1/admin/discussions/threads?room_id=${selectedRoomId}`
                : '/api/v1/admin/discussions/threads';
            const response = await fetch(url, {
                headers: { Authorization: `Bearer ${token}` }
            });
            const data = await response.json();
            setThreads(data.data || []);
        } catch (error) {
            console.error('Error fetching threads:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleRoomSubmit = async (e) => {
        e.preventDefault();
        try {
            const token = localStorage.getItem('admin_token');
            const url = editingRoom
                ? `/api/v1/admin/discussions/rooms/${editingRoom.id}`
                : '/api/v1/admin/discussions/rooms';
            const method = editingRoom ? 'PUT' : 'POST';

            const payload = {
                ...roomForm,
                sort_order: roomForm.sort_order ? parseInt(roomForm.sort_order) : 0
            };

            const response = await fetch(url, {
                method,
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify(payload)
            });

            const data = await response.json();

            if (!response.ok) {
                let errorMessage = data.message || 'Terjadi kesalahan saat menyimpan ruang diskusi';
                if (data.errors) {
                    const errorList = Object.values(data.errors).flat().join('\n');
                    errorMessage += `\n${errorList}`;
                }
                throw new Error(errorMessage);
            }

            alert(editingRoom ? 'Ruang diskusi berhasil diupdate!' : 'Ruang diskusi berhasil dibuat!');
            setShowRoomModal(false);
            setEditingRoom(null);
            resetRoomForm();
            fetchRooms();
        } catch (error) {
            console.error('Error saving room:', error);
            alert(error.message);
        }
    };

    const handleDeleteRoom = async (id) => {
        if (!confirm('Hapus ruang diskusi ini? Semua thread akan ikut terhapus.')) return;
        try {
            const token = localStorage.getItem('admin_token');
            const response = await fetch(`/api/v1/admin/discussions/rooms/${id}`, {
                method: 'DELETE',
                headers: { Authorization: `Bearer ${token}` }
            });
            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || 'Terjadi kesalahan saat menghapus ruang diskusi');
            }

            alert('Ruang diskusi berhasil dihapus!');
            fetchRooms();
        } catch (error) {
            console.error('Error deleting room:', error);
            alert(error.message);
        }
    };

    const handleTogglePin = async (threadId) => {
        try {
            const token = localStorage.getItem('admin_token');
            const response = await fetch(`/api/v1/admin/discussions/threads/${threadId}/pin`, {
                method: 'POST',
                headers: { Authorization: `Bearer ${token}` }
            });
            const data = await response.json();

            if (!response.ok) throw new Error(data.message || 'Gagal mengubah status pin');

            fetchThreads();
        } catch (error) {
            console.error('Error toggling pin:', error);
            alert(error.message);
        }
    };

    const handleToggleLock = async (threadId) => {
        try {
            const token = localStorage.getItem('admin_token');
            const response = await fetch(`/api/v1/admin/discussions/threads/${threadId}/lock`, {
                method: 'POST',
                headers: { Authorization: `Bearer ${token}` }
            });
            const data = await response.json();

            if (!response.ok) throw new Error(data.message || 'Gagal mengubah status lock');

            fetchThreads();
        } catch (error) {
            console.error('Error toggling lock:', error);
            alert(error.message);
        }
    };

    const handleDeleteThread = async (threadId) => {
        if (!confirm('Hapus thread ini?')) return;
        try {
            const token = localStorage.getItem('admin_token');
            const response = await fetch(`/api/v1/admin/discussions/threads/${threadId}`, {
                method: 'DELETE',
                headers: { Authorization: `Bearer ${token}` }
            });
            const data = await response.json();

            if (!response.ok) throw new Error(data.message || 'Gagal menghapus thread');

            alert('Thread berhasil dihapus');
            fetchThreads();
        } catch (error) {
            console.error('Error deleting thread:', error);
            alert(error.message);
        }
    };

    const resetRoomForm = () => {
        setRoomForm({
            name: '',
            description: '',
            icon: 'forum',
            color: '#A76E39',
            sort_order: 0,
            is_active: true,
            members_only: false
        });
    };

    const openEditRoomModal = (room) => {
        setEditingRoom(room);
        setRoomForm({
            name: room.name,
            description: room.description || '',
            icon: room.icon,
            color: room.color,
            sort_order: room.sort_order,
            is_active: room.is_active,
            members_only: room.members_only
        });
        setShowRoomModal(true);
    };

    return (
        <div className="space-y-8 max-w-7xl mx-auto pb-8 animate-fade-in-up">
            {/* Header */}
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Moderasi Diskusi</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">Kelola ruang diskusi dan moderasi thread</p>
                </div>
            </div>

            {/* Tabs */}
            <div className="glass-panel rounded-xl p-2 flex gap-2">
                <button
                    onClick={() => setActiveTab('rooms')}
                    className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors flex items-center gap-2 ${activeTab === 'rooms'
                        ? 'bg-primary hover:bg-primary-hover text-white shadow-lg shadow-primary/20'
                        : 'bg-transparent text-text-muted hover:bg-surface-variant dark:hover:bg-surface-variant-dark hover:text-text-main dark:hover:text-text-light'
                        }`}
                >
                    <span className="material-symbols-outlined text-[18px]">folder</span>
                    Ruang Diskusi
                </button>
                <button
                    onClick={() => setActiveTab('threads')}
                    className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors flex items-center gap-2 ${activeTab === 'threads'
                        ? 'bg-primary hover:bg-primary-hover text-white shadow-lg shadow-primary/20'
                        : 'bg-transparent text-text-muted hover:bg-surface-variant dark:hover:bg-surface-variant-dark hover:text-text-main dark:hover:text-text-light'
                        }`}
                >
                    <span className="material-symbols-outlined text-[18px]">forum</span>
                    Thread
                </button>
            </div>

            {/* Content */}
            {loading ? (
                <div className="flex items-center justify-center py-12">
                    <div className="w-10 h-10 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
                </div>
            ) : activeTab === 'rooms' ? (
                <>
                    <div className="flex justify-end mb-4">
                        <button
                            onClick={() => {
                                resetRoomForm();
                                setEditingRoom(null);
                                setShowRoomModal(true);
                            }}
                            className="md-button md-button-primary flex items-center gap-2 px-5 shadow-lg shadow-primary/20 text-sm h-11"
                        >
                            <span className="material-symbols-outlined text-[18px]">add_circle</span>
                            Tambah Ruang
                        </button>
                    </div>

                    <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                        {rooms.map((room) => (
                            <div
                                key={room.id}
                                className="md-card rounded-xl p-5 hover:border-primary/30 transition-colors flex flex-col justify-between"
                            >
                                <div className="flex items-start gap-4 mb-4">
                                    <div
                                        className="w-12 h-12 rounded-xl flex items-center justify-center text-white shadow-md flex-shrink-0"
                                        style={{ backgroundColor: room.color || '#A66E38' }}
                                    >
                                        <span className="material-symbols-outlined text-2xl">{room.icon || 'folder'}</span>
                                    </div>
                                    <div className="flex-1 min-w-0">
                                        <div className="flex items-center gap-2 flex-wrap">
                                            <h3 className="font-bold text-lg text-text-main dark:text-text-light truncate">{room.name}</h3>
                                        </div>
                                        <div className="flex gap-1 mt-1 flex-wrap">
                                            {!room.is_active && (
                                                <span className="px-2 py-0.5 bg-red-500/10 text-red-400 text-xs font-medium rounded-full ring-1 ring-inset ring-red-500/20">Non-aktif</span>
                                            )}
                                            {room.members_only && (
                                                <span className="px-2 py-0.5 bg-yellow-500/10 text-yellow-400 text-xs font-medium rounded-full ring-1 ring-inset ring-yellow-500/20 flex items-center gap-1">
                                                    <span className="material-symbols-outlined text-[10px]">lock</span> Member
                                                </span>
                                            )}
                                        </div>
                                    </div>
                                </div>
                                <p className="text-text-muted text-sm mb-4 line-clamp-2 min-h-[40px]">{room.description || '-'}</p>
                                <div className="flex items-center justify-between pt-4 border-t border-border-light dark:border-border-dark mt-auto">
                                    <div className="flex items-center gap-1 text-text-muted">
                                        <span className="material-symbols-outlined text-sm">chat_bubble</span>
                                        <span className="text-xs font-medium">{room.threads_count || 0} diskusi</span>
                                    </div>
                                    <div className="flex gap-1">
                                        <button
                                            onClick={() => openEditRoomModal(room)}
                                            className="p-1.5 rounded-lg text-text-muted hover:text-text-main dark:hover:text-text-light hover:bg-surface-variant dark:hover:bg-surface-variant-dark transition-colors"
                                            title="Edit"
                                        >
                                            <span className="material-symbols-outlined text-[18px]">edit</span>
                                        </button>
                                        <button
                                            onClick={() => handleDeleteRoom(room.id)}
                                            className="p-1.5 rounded-lg text-text-muted hover:text-red-400 hover:bg-surface-variant dark:hover:bg-surface-variant-dark transition-colors"
                                            title="Hapus"
                                        >
                                            <span className="material-symbols-outlined text-[18px]">delete</span>
                                        </button>
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                </>
            ) : (
                <>
                    {/* Room filter for Threads view */}
                    <div className="glass-panel rounded-xl p-4 mb-4 overflow-x-auto flex gap-2">
                        <button
                            onClick={() => setSelectedRoomId(null)}
                            className={`px-4 py-2 rounded-lg text-sm font-medium whitespace-nowrap transition-colors ${!selectedRoomId
                                ? 'bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light border border-border-light dark:border-border-dark'
                                : 'text-text-muted hover:text-text-main dark:hover:text-text-light hover:bg-surface-variant dark:hover:bg-surface-variant-dark transparent'
                                }`}
                        >
                            Semua Ruang
                        </button>
                        {rooms.map((room) => (
                            <button
                                key={room.id}
                                onClick={() => setSelectedRoomId(room.id)}
                                className={`px-4 py-2 rounded-lg text-sm font-medium whitespace-nowrap transition-colors flex items-center gap-2 ${selectedRoomId === room.id
                                    ? 'bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light border border-border-light dark:border-border-dark'
                                    : 'text-text-muted hover:text-text-main dark:hover:text-text-light hover:bg-surface-variant dark:hover:bg-surface-variant-dark transparent'
                                    }`}
                            >
                                <span className="material-symbols-outlined text-[14px]">{room.icon}</span>
                                {room.name}
                            </button>
                        ))}
                    </div>

                    <div className="space-y-4">
                        {threads.length === 0 ? (
                            <div className="glass-panel rounded-xl text-center py-12 text-text-muted">
                                <span className="material-symbols-outlined text-5xl mb-4 block opacity-50">forum</span>
                                <p>Tidak ada thread</p>
                            </div>
                        ) : (
                            threads.map((thread) => (
                                <div
                                    key={thread.id}
                                    className="md-card rounded-xl p-5 hover:border-primary/30 transition-colors"
                                >
                                    <div className="flex justify-between items-start gap-4">
                                        <div className="flex-1">
                                            <div className="flex items-center gap-2 mb-2">
                                                {thread.is_pinned && <span className="material-symbols-outlined text-[18px] text-yellow-500" title="Pinned">push_pin</span>}
                                                {thread.is_locked && <span className="material-symbols-outlined text-[18px] text-red-400" title="Locked">lock</span>}
                                                <h3 className="font-bold text-lg text-text-main dark:text-text-light leading-tight">{thread.title}</h3>
                                            </div>
                                            <p className="text-text-muted text-sm line-clamp-2 leading-relaxed mb-4">{thread.content}</p>
                                            <div className="flex flex-wrap items-center gap-4 text-xs font-medium text-text-muted border-t border-border-light dark:border-border-dark pt-3">
                                                <span className="flex items-center gap-1.5 bg-surface-variant dark:bg-surface-variant-dark px-2 py-1 rounded-md">
                                                    <div className="w-4 h-4 rounded-full bg-primary/20 flex items-center justify-center text-primary text-[8px] font-bold">
                                                        {thread.user?.name?.charAt(0) || '?'}
                                                    </div>
                                                    {thread.user?.name || 'Anonim'}
                                                </span>
                                                <span className="flex items-center gap-1">
                                                    <span className="material-symbols-outlined text-[14px] text-primary">folder</span>
                                                    {thread.room?.name || '-'}
                                                </span>
                                                <span className="flex items-center gap-1">
                                                    <span className="material-symbols-outlined text-[14px]">chat</span>
                                                    {thread.replies_count || 0} balasan
                                                </span>
                                            </div>
                                        </div>
                                        <div className="flex gap-1 bg-surface-variant dark:bg-surface-variant-dark p-1 rounded-lg">
                                            <button
                                                onClick={() => handleTogglePin(thread.id)}
                                                className={`p-2 rounded-md transition-colors flex items-center justify-center ${thread.is_pinned ? 'bg-yellow-500/20 text-yellow-500' : 'text-text-muted hover:bg-background dark:hover:bg-background-dark hover:text-text-main dark:hover:text-text-light'
                                                    }`}
                                                title={thread.is_pinned ? 'Unpin' : 'Pin'}
                                            >
                                                <span className="material-symbols-outlined text-[18px]">push_pin</span>
                                            </button>
                                            <button
                                                onClick={() => handleToggleLock(thread.id)}
                                                className={`p-2 rounded-md transition-colors flex items-center justify-center ${thread.is_locked ? 'bg-red-500/20 text-red-500' : 'text-text-muted hover:bg-background dark:hover:bg-background-dark hover:text-text-main dark:hover:text-text-light'
                                                    }`}
                                                title={thread.is_locked ? 'Unlock' : 'Lock'}
                                            >
                                                <span className="material-symbols-outlined text-[18px]">{thread.is_locked ? 'lock' : 'lock_open'}</span>
                                            </button>
                                            <div className="w-px bg-border-light dark:bg-border-dark mx-1 my-1"></div>
                                            <button
                                                onClick={() => handleDeleteThread(thread.id)}
                                                className="p-2 rounded-md text-text-muted hover:bg-red-500/10 hover:text-red-500 transition-colors flex items-center justify-center"
                                                title="Hapus"
                                            >
                                                <span className="material-symbols-outlined text-[18px]">delete</span>
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            ))
                        )}
                    </div>
                </>
            )}

            {/* Room Modal */}
            {showRoomModal && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div className="bg-surface-dark border border-border-light dark:border-border-dark rounded-xl w-full max-w-md">
                        <div className="flex justify-between items-center p-6 border-b border-border-light dark:border-border-dark">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">
                                {editingRoom ? 'Edit Ruang' : 'Tambah Ruang Diskusi'}
                            </h3>
                            <button onClick={() => { setShowRoomModal(false); setEditingRoom(null); resetRoomForm(); }} className="text-text-muted hover:text-text-main dark:hover:text-text-light">
                                <span className="material-symbols-outlined">close</span>
                            </button>
                        </div>
                        <form onSubmit={handleRoomSubmit} className="p-6 space-y-4">
                            <div className="space-y-2">
                                <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Nama Ruang</label>
                                <input
                                    type="text"
                                    value={roomForm.name}
                                    onChange={(e) => setRoomForm({ ...roomForm, name: e.target.value })}
                                    className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                    required
                                />
                            </div>
                            <div className="space-y-2">
                                <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Deskripsi</label>
                                <textarea
                                    value={roomForm.description}
                                    onChange={(e) => setRoomForm({ ...roomForm, description: e.target.value })}
                                    className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary h-20"
                                />
                            </div>
                            <div className="grid grid-cols-2 gap-4">
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Warna Pembeda</label>
                                    <input
                                        type="color"
                                        value={roomForm.color}
                                        onChange={(e) => setRoomForm({ ...roomForm, color: e.target.value })}
                                        className="w-full h-11 border-0 p-1 bg-surface-variant dark:bg-surface-variant-dark rounded-lg cursor-pointer"
                                    />
                                </div>
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Urutan (Rank)</label>
                                    <input
                                        type="number"
                                        value={roomForm.sort_order}
                                        onChange={(e) => setRoomForm({ ...roomForm, sort_order: parseInt(e.target.value) })}
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-2.5 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                    />
                                </div>
                            </div>

                            <div className="space-y-2">
                                <label className="text-xs font-semibold text-text-muted uppercase tracking-wider">Ikon (Material Symbol)</label>
                                <input
                                    type="text"
                                    value={roomForm.icon}
                                    onChange={(e) => setRoomForm({ ...roomForm, icon: e.target.value })}
                                    className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary"
                                    placeholder="e.g. forum, local_cafe"
                                />
                                <p className="text-xs text-text-muted">Gunakan nama ikon dari <a href="https://fonts.google.com/icons" target="_blank" rel="noreferrer" className="text-primary hover:underline">Google Material Symbols</a></p>
                            </div>

                            <div className="flex gap-4 pt-2">
                                <label className="flex items-center gap-3 p-3 bg-surface-variant dark:bg-surface-variant-dark rounded-lg cursor-pointer flex-1">
                                    <input
                                        type="checkbox"
                                        checked={roomForm.is_active}
                                        onChange={(e) => setRoomForm({ ...roomForm, is_active: e.target.checked })}
                                        className="w-4 h-4 accent-primary"
                                    />
                                    <span className="text-text-main dark:text-text-light text-sm font-medium">Aktif</span>
                                </label>
                                <label className="flex items-center gap-3 p-3 bg-surface-variant dark:bg-surface-variant-dark rounded-lg cursor-pointer flex-1">
                                    <input
                                        type="checkbox"
                                        checked={roomForm.members_only}
                                        onChange={(e) => setRoomForm({ ...roomForm, members_only: e.target.checked })}
                                        className="w-4 h-4 accent-primary"
                                    />
                                    <span className="text-text-main dark:text-text-light text-sm font-medium">Khusus Member</span>
                                </label>
                            </div>

                            <div className="flex justify-end gap-3 pt-4 border-t border-border-light dark:border-border-dark mt-6">
                                <button
                                    type="button"
                                    onClick={() => {
                                        setShowRoomModal(false);
                                        setEditingRoom(null);
                                        resetRoomForm();
                                    }}
                                    className="px-4 py-2 rounded-lg border border-border-light dark:border-border-dark text-text-muted hover:text-text-main dark:hover:text-text-light transition-colors"
                                >
                                    Batal
                                </button>
                                <button
                                    type="submit"
                                    className="px-6 py-2 bg-primary hover:bg-primary-hover text-white rounded-lg font-bold transition-colors shadow-lg shadow-primary/20"
                                >
                                    {editingRoom ? 'Simpan' : 'Tambah'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Discussions;
