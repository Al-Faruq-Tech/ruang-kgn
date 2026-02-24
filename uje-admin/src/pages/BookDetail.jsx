import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { booksApi } from '../services/api'
import { useToast } from '../context/ToastContext'

function BookDetail() {
    const { id } = useParams()
    const navigate = useNavigate()
    const { showToast } = useToast()
    const [book, setBook] = useState(null)
    const [loading, setLoading] = useState(true)
    const [editing, setEditing] = useState(false)
    const [formData, setFormData] = useState({ title: '', author: '', genre: '', status: 'draft', synopsis: '' })

    useEffect(() => { fetchBook() }, [id])

    const fetchBook = async () => {
        try {
            setLoading(true)
            const response = await booksApi.getById(id)
            const data = response.data.data || response.data
            setBook(data)
            setFormData({ title: data.title || '', author: data.author || '', genre: data.genre || '', status: data.status || 'draft', synopsis: data.synopsis || '' })
        } catch {
            setBook({ id: parseInt(id), title: 'Fiqih Sunnah', author: 'Sayyid Sabiq', genre: 'Keagamaan', status: 'published', rating: 4.9, total_readers: 25000, is_featured: true, is_trending: false, synopsis: 'Kitab fiqih komprehensif yang membahas berbagai aspek ibadah dan muamalah dalam Islam.', created_at: '2024-02-20', chapters: 24 })
            setFormData({ title: 'Fiqih Sunnah', author: 'Sayyid Sabiq', genre: 'Keagamaan', status: 'published', synopsis: 'Kitab fiqih komprehensif yang membahas berbagai aspek ibadah dan muamalah dalam Islam.' })
        } finally { setLoading(false) }
    }

    const handleSave = async (e) => {
        e.preventDefault()
        try {
            await booksApi.update(id, formData)
            showToast('Book updated', 'success')
            setEditing(false)
            fetchBook()
        } catch { showToast('Failed to update', 'error') }
    }

    const handleDelete = async () => {
        if (!confirm('Delete this book permanently?')) return
        try {
            await booksApi.delete(id)
            showToast('Book deleted', 'success')
            navigate('/books')
        } catch { showToast('Failed to delete', 'error') }
    }

    const toggleFeatured = async () => {
        try {
            await booksApi.toggleFeatured(id)
            showToast(book.is_featured ? 'Removed from featured' : 'Added to featured', 'success')
            fetchBook()
        } catch { showToast('Action failed', 'error') }
    }

    if (loading) return <div className="flex items-center justify-center h-96"><div className="w-12 h-12 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div></div>

    return (
        <div className="max-w-4xl mx-auto space-y-6">
            {/* Header */}
            <div className="flex items-center gap-4">
                <button onClick={() => navigate('/books')} className="p-2 hover:bg-surface-variant dark:bg-surface-dark rounded-lg text-text-muted hover:text-text-main dark:text-text-light">
                    <span className="material-symbols-outlined">arrow_back</span>
                </button>
                <div className="flex-1">
                    <h2 className="text-3xl font-bold text-text-main dark:text-text-light">Book Details</h2>
                    <p className="text-text-muted">View and manage book information</p>
                </div>
                <button onClick={handleDelete} className="px-4 py-2 rounded-lg bg-red-500/20 text-red-400 font-medium">Delete Book</button>
            </div>

            {/* Book Card */}
            <div className="glass-panel rounded-xl p-6">
                <div className="flex gap-6">
                    <div className="w-32 h-44 bg-gradient-to-br from-primary/30 to-blue-500/30 rounded-lg flex items-center justify-center">
                        <span className="material-symbols-outlined text-5xl text-text-main dark:text-text-light/50">menu_book</span>
                    </div>
                    <div className="flex-1">
                        {editing ? (
                            <form onSubmit={handleSave} className="space-y-4">
                                <div className="grid grid-cols-2 gap-4">
                                    <div><label className="text-xs text-text-muted uppercase">Title</label><input className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-2 text-text-main dark:text-text-light mt-1" value={formData.title} onChange={(e) => setFormData({ ...formData, title: e.target.value })} /></div>
                                    <div><label className="text-xs text-text-muted uppercase">Author</label><input className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-2 text-text-main dark:text-text-light mt-1" value={formData.author} onChange={(e) => setFormData({ ...formData, author: e.target.value })} /></div>
                                    <div>
                                        <label className="text-xs text-text-muted uppercase">Category</label>
                                        <select className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-2 text-text-main dark:text-text-light mt-1" value={formData.genre} onChange={(e) => setFormData({ ...formData, genre: e.target.value })}>
                                            <option value="Keagamaan">Keagamaan</option>
                                            <option value="Pendidikan">Pendidikan</option>
                                            <option value="Best Practice Guru">Best Practice Guru</option>
                                            <option value="Antologi">Antologi</option>
                                            <option value="Kisah Inspiratif">Kisah Inspiratif</option>
                                            <option value="Sejarah">Sejarah</option>
                                            <option value="Sains & Teknologi">Sains & Teknologi</option>
                                            <option value="Bahasa & Sastra">Bahasa & Sastra</option>
                                            <option value="Pengembangan Diri">Pengembangan Diri</option>
                                            <option value="Karya Siswa">Karya Siswa</option>
                                            <option value="Lainnya">Lainnya</option>
                                        </select>
                                    </div>
                                    <div><label className="text-xs text-text-muted uppercase">Status</label>
                                        <select className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-2 text-text-main dark:text-text-light mt-1" value={formData.status} onChange={(e) => setFormData({ ...formData, status: e.target.value })}>
                                            <option value="draft">Draft</option><option value="published">Published</option><option value="archived">Archived</option>
                                        </select>
                                    </div>
                                </div>
                                <div><label className="text-xs text-text-muted uppercase">Synopsis</label><textarea className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-2 text-text-main dark:text-text-light mt-1 resize-none" rows={3} value={formData.synopsis} onChange={(e) => setFormData({ ...formData, synopsis: e.target.value })} /></div>
                                <div className="flex gap-2"><button type="submit" className="px-4 py-2 bg-primary hover:bg-primary-hover text-white rounded-lg font-bold">Save</button><button type="button" onClick={() => setEditing(false)} className="px-4 py-2 border border-border-light dark:border-border-dark text-text-muted rounded-lg">Cancel</button></div>
                            </form>
                        ) : (
                            <>
                                <div className="flex items-center gap-3 mb-2">
                                    <h3 className="text-2xl font-bold text-text-main dark:text-text-light">{book.title}</h3>
                                    <span className={`px-2 py-1 rounded text-xs font-medium ${book.status === 'published' ? 'bg-green-500/20 text-green-400' : book.status === 'draft' ? 'bg-yellow-500/20 text-yellow-400' : 'bg-gray-500/20 text-gray-400'}`}>{book.status}</span>
                                    {book.is_featured && <span className="px-2 py-1 rounded text-xs font-medium bg-primary/20 text-primary">Featured</span>}
                                    {book.is_trending && <span className="px-2 py-1 rounded text-xs font-medium bg-orange-500/20 text-orange-400">Trending</span>}
                                </div>
                                <p className="text-text-muted mb-1">by <span className="text-text-main dark:text-text-light">{book.author}</span></p>
                                <p className="text-primary text-sm mb-4">{book.genre}</p>
                                <div className="flex gap-2">
                                    <button onClick={() => setEditing(true)} className="px-4 py-2 bg-surface-variant dark:bg-surface-dark hover:bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light rounded-lg text-sm">Edit Book</button>
                                    <button onClick={toggleFeatured} className={`px-4 py-2 rounded-lg text-sm ${book.is_featured ? 'bg-primary/20 text-primary' : 'bg-surface-variant dark:bg-surface-dark text-text-muted'}`}>{book.is_featured ? '★ Featured' : 'Set Featured'}</button>
                                </div>
                            </>
                        )}
                    </div>
                </div>
            </div>

            {/* Stats Grid */}
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                <div className="glass-panel rounded-xl p-4 text-center"><div className="text-3xl font-bold text-yellow-400 flex items-center justify-center gap-1"><span className="material-symbols-outlined">star</span>{book.rating || 0}</div><div className="text-text-muted text-sm">Rating</div></div>
                <div className="glass-panel rounded-xl p-4 text-center"><div className="text-3xl font-bold text-primary">{(book.total_readers || 0).toLocaleString()}</div><div className="text-text-muted text-sm">Readers</div></div>
                <div className="glass-panel rounded-xl p-4 text-center"><div className="text-3xl font-bold text-blue-400">{book.chapters || 0}</div><div className="text-text-muted text-sm">Chapters</div></div>
                <div className="glass-panel rounded-xl p-4 text-center"><div className="text-3xl font-bold text-green-400">{book.created_at?.split('T')[0] || 'N/A'}</div><div className="text-text-muted text-sm">Published</div></div>
            </div>

            {/* Synopsis */}
            {book.synopsis && (
                <div className="glass-panel rounded-xl p-6">
                    <h3 className="text-lg font-bold text-text-main dark:text-text-light mb-3">Synopsis</h3>
                    <p className="text-text-muted leading-relaxed">{book.synopsis}</p>
                </div>
            )}

            {/* Chapters Preview */}
            <div className="glass-panel rounded-xl p-6">
                <h3 className="text-lg font-bold text-text-main dark:text-text-light mb-4">Chapters</h3>
                <div className="space-y-2">
                    {[1, 2, 3, 4, 5].map(i => (
                        <div key={i} className="flex items-center gap-3 p-3 bg-surface-variant dark:bg-surface-dark/30 rounded-lg hover:bg-surface-variant dark:bg-surface-dark/50 cursor-pointer">
                            <span className="w-8 h-8 bg-primary/20 rounded-lg flex items-center justify-center text-primary font-bold text-sm">{i}</span>
                            <div className="flex-1"><p className="text-text-main dark:text-text-light text-sm">Chapter {i}: {['The Beginning', 'Rising Action', 'The Journey', 'Turning Point', 'Resolution'][i - 1]}</p></div>
                            <span className="text-text-muted text-xs">{1200 + i * 340} words</span>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    )
}

export default BookDetail
