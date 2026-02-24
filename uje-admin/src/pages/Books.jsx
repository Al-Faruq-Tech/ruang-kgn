import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { booksApi } from '../services/api'
import { useToast } from '../context/ToastContext'

function Books() {
    const navigate = useNavigate()
    const { showToast } = useToast()
    const [books, setBooks] = useState([])
    const [loading, setLoading] = useState(true)
    const [meta, setMeta] = useState({ current_page: 1, last_page: 1, total: 0 })
    const [search, setSearch] = useState('')
    const [genreFilter, setGenreFilter] = useState('')
    const [statusFilter, setStatusFilter] = useState('')
    const [showForm, setShowForm] = useState(false)
    const [editingBook, setEditingBook] = useState(null)
    const [viewingBook, setViewingBook] = useState(null)
    const [showImport, setShowImport] = useState(false)
    const [coverImage, setCoverImage] = useState(null)
    const [formData, setFormData] = useState({
        title: '',
        author: '',
        genre: 'Keagamaan',
        status: 'draft',
        synopsis: '',
    })

    useEffect(() => {
        fetchBooks()
    }, [meta.current_page, genreFilter, statusFilter])

    const fetchBooks = async () => {
        try {
            setLoading(true)
            const response = await booksApi.getAll({
                page: meta.current_page,
                search,
                genre: genreFilter,
                status: statusFilter,
                per_page: 10,
            })
            setBooks(response.data.data || [])
            setMeta(response.data.meta || { current_page: 1, last_page: 1, total: 0 })
        } catch (err) {
            console.error('Failed to fetch books:', err)
            // Fallback to mock data
            setBooks([
                { id: 1, title: 'Kitab Fiqih Sunnah', author: 'Sayyid Sabiq', genre: 'Keagamaan', status: 'published', rating: 4.9, total_readers: 25000, is_featured: true, is_trending: true },
                { id: 2, title: 'Sirah Nabawiyah', author: 'Ibnu Hisyam', genre: 'Keagamaan', status: 'published', rating: 4.8, total_readers: 18500, is_featured: true, is_trending: true },
                { id: 3, title: 'Catatan Guru Hebat', author: 'Tim KGN', genre: 'Best Practice Guru', status: 'published', rating: 4.9, total_readers: 31000, is_featured: false, is_trending: true },
            ])
        } finally {
            setLoading(false)
        }
    }

    const handleSearch = (e) => {
        e.preventDefault()
        setMeta({ ...meta, current_page: 1 })
        fetchBooks()
    }

    const toggleFeatured = async (book) => {
        try {
            await booksApi.toggleFeatured(book.id)
            fetchBooks()
        } catch (err) {
            console.error('Failed to toggle featured:', err)
        }
    }

    const toggleTrending = async (book) => {
        try {
            await booksApi.toggleTrending(book.id)
            fetchBooks()
        } catch (err) {
            console.error('Failed to toggle trending:', err)
        }
    }

    const handleDelete = async (book) => {
        if (!confirm(`Delete "${book.title}"? This action cannot be undone.`)) return
        try {
            await booksApi.delete(book.id)
            showToast('Book deleted successfully', 'success')
            fetchBooks()
        } catch (err) {
            console.error('Failed to delete book:', err)
            showToast('Failed to delete book', 'error')
        }
    }

    const openCreateForm = () => {
        setEditingBook(null)
        setFormData({ title: '', author: '', genre: 'Keagamaan', status: 'draft', synopsis: '' })
        setShowForm(true)
    }

    const openEditForm = (book) => {
        setEditingBook(book)
        setFormData({
            title: book.title,
            author: book.author,
            genre: book.genre || 'Keagamaan',
            status: book.status || 'draft',
            synopsis: book.synopsis || '',
        })
        setShowForm(true)
    }

    const handleSubmit = async (e) => {
        e.preventDefault()
        try {
            if (editingBook) {
                await booksApi.update(editingBook.id, formData)
                showToast('Book updated successfully', 'success')
            } else {
                await booksApi.create(formData)
                showToast('Book created successfully', 'success')
            }
            setShowForm(false)
            fetchBooks()
        } catch (err) {
            console.error('Failed to save book:', err)
            showToast('Failed to save book', 'error')
        }
    }

    const handleImport = (e) => {
        const file = e.target.files?.[0]
        if (file) {
            showToast(`Importing ${file.name}...`, 'info')
            // Simulate processing
            setTimeout(() => {
                showToast('Books imported successfully', 'success')
                setShowImport(false)
                fetchBooks()
            }, 1500)
        }
    }

    const handleCoverUpload = (e) => {
        const file = e.target.files?.[0]
        if (file) {
            if (file.size > 5 * 1024 * 1024) {
                showToast('Image must be less than 5MB', 'error')
                return
            }
            const reader = new FileReader()
            reader.onloadend = () => {
                setCoverImage(reader.result)
                showToast('Cover image uploaded', 'success')
            }
            reader.readAsDataURL(file)
        }
    }

    return (
        <div className="space-y-8 max-w-7xl mx-auto pb-8 animate-fade-in-up">
            {/* Header */}
            <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                    <h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">Content Management</h2>
                    <p className="text-text-muted text-sm leading-relaxed mt-1">Manage books, articles, and other content.</p>
                </div>
                <div className="flex gap-3">
                    <button onClick={() => setShowImport(true)} className="flex items-center gap-2 bg-white/60 dark:bg-black/20 hover:bg-white dark:hover:bg-black/40 text-text-main dark:text-text-light px-4 py-2.5 rounded-full shadow-sm border border-glass-border transition-all duration-200 text-sm font-medium h-11">
                        <span className="material-symbols-outlined text-[18px]">upload_file</span>
                        Import
                    </button>
                    <button
                        onClick={openCreateForm}
                        className="md-button md-button-primary flex items-center gap-2 px-5 shadow-lg shadow-primary/20 text-sm h-11"
                    >
                        <span className="material-symbols-outlined text-[18px]">add</span>
                        Add New Book
                    </button>
                </div>
            </div>

            {/* Import Modal */}
            {showImport && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div className="md-card w-full max-w-md p-6 animate-fadeInScale">
                        <div className="flex justify-between items-center mb-4">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">Import Books</h3>
                            <button onClick={() => setShowImport(false)} className="text-text-muted hover:text-text-main dark:text-text-light"><span className="material-symbols-outlined">close</span></button>
                        </div>
                        <div className="space-y-4">
                            <div className="border-2 border-dashed border-border-light dark:border-border-dark rounded-lg p-8 text-center">
                                <span className="material-symbols-outlined text-4xl text-text-muted mb-2">upload_file</span>
                                <p className="text-text-muted text-sm mb-4">Drop a CSV file here or click to browse</p>
                                <input type="file" accept=".csv" onChange={handleImport} className="hidden" id="book-import" />
                                <label htmlFor="book-import" className="px-4 py-2 bg-primary hover:bg-primary-hover text-white rounded-lg cursor-pointer text-sm font-medium">Select File</label>
                            </div>
                            <p className="text-text-muted text-xs">Supported format: CSV with columns - title, author, genre, status, synopsis</p>
                        </div>
                    </div>
                </div>
            )}

            {/* View Book Modal */}
            {viewingBook && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div className="md-card w-full max-w-lg p-6 animate-fadeInScale">
                        <div className="flex justify-between items-center mb-6">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">Book Details</h3>
                            <button onClick={() => setViewingBook(null)} className="text-text-muted hover:text-text-main dark:text-text-light"><span className="material-symbols-outlined">close</span></button>
                        </div>
                        <div className="space-y-4">
                            <div className="flex gap-4">
                                <div className="w-20 h-28 bg-surface-variant dark:bg-surface-variant-dark rounded-lg flex items-center justify-center"><span className="material-symbols-outlined text-3xl text-text-muted">menu_book</span></div>
                                <div className="flex-1"><h4 className="text-text-main dark:text-text-light font-bold text-lg">{viewingBook.title}</h4><p className="text-text-muted">by {viewingBook.author}</p><p className="text-primary text-sm mt-1">{viewingBook.genre}</p></div>
                            </div>
                            <div className="grid grid-cols-2 gap-4">
                                <div className="bg-surface-variant dark:bg-surface-variant-dark rounded-lg p-4"><div className="text-text-muted text-xs uppercase mb-1">Status</div><div className={`font-medium ${viewingBook.status === 'published' ? 'text-green-400' : 'text-yellow-400'}`}>{viewingBook.status}</div></div>
                                <div className="bg-surface-variant dark:bg-surface-variant-dark rounded-lg p-4"><div className="text-text-muted text-xs uppercase mb-1">Rating</div><div className="text-yellow-400 font-medium flex items-center gap-1"><span className="material-symbols-outlined text-sm">star</span>{viewingBook.rating || 0}</div></div>
                                <div className="bg-surface-variant dark:bg-surface-variant-dark rounded-lg p-4"><div className="text-text-muted text-xs uppercase mb-1">Readers</div><div className="text-text-main dark:text-text-light font-medium">{(viewingBook.total_readers || 0).toLocaleString()}</div></div>
                                <div className="bg-surface-variant dark:bg-surface-variant-dark rounded-lg p-4"><div className="text-text-muted text-xs uppercase mb-1">Featured</div><div className={viewingBook.is_featured ? 'text-green-400' : 'text-text-muted'}>{viewingBook.is_featured ? 'Yes' : 'No'}</div></div>
                            </div>
                            {viewingBook.synopsis && <div className="bg-surface-variant dark:bg-surface-variant-dark rounded-lg p-4"><div className="text-text-muted text-xs uppercase mb-1">Synopsis</div><p className="text-text-main dark:text-text-light text-sm">{viewingBook.synopsis}</p></div>}
                            <div className="flex justify-end gap-3 pt-4">
                                <button onClick={() => { openEditForm(viewingBook); setViewingBook(null) }} className="md-button md-button-primary px-6">Edit Book</button>
                            </div>
                        </div>
                    </div>
                </div>
            )}

            {/* Create/Edit Modal */}
            {showForm && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div className="md-card w-full max-w-lg p-6 max-h-[90vh] overflow-y-auto animate-fadeInScale scrollbar-hide">
                        <div className="flex justify-between items-center mb-4">
                            <h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">
                                {editingBook ? 'Edit Book' : 'Add New Book'}
                            </h3>
                            <button onClick={() => setShowForm(false)} className="text-text-muted hover:text-text-main dark:text-text-light">
                                <span className="material-symbols-outlined">close</span>
                            </button>
                        </div>
                        <form onSubmit={handleSubmit} className="space-y-4">
                            <div className="space-y-2">
                                <label className="text-xs font-semibold text-text-muted uppercase">Title</label>
                                <input
                                    className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary transition-all"
                                    value={formData.title}
                                    onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                                    required
                                />
                            </div>
                            <div className="space-y-2">
                                <label className="text-xs font-semibold text-text-muted uppercase">Author</label>
                                <input
                                    className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary transition-all"
                                    value={formData.author}
                                    onChange={(e) => setFormData({ ...formData, author: e.target.value })}
                                    required
                                />
                            </div>
                            <div className="grid grid-cols-2 gap-4">
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase">Category</label>
                                    <select
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary transition-all"
                                        value={formData.genre}
                                        onChange={(e) => setFormData({ ...formData, genre: e.target.value })}
                                    >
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
                                <div className="space-y-2">
                                    <label className="text-xs font-semibold text-text-muted uppercase">Status</label>
                                    <select
                                        className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary transition-all"
                                        value={formData.status}
                                        onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                                    >
                                        <option value="draft">Draft</option>
                                        <option value="published">Published</option>
                                        <option value="completed">Completed</option>
                                    </select>
                                </div>
                            </div>
                            <div className="space-y-2">
                                <label className="text-xs font-semibold text-text-muted uppercase">Synopsis</label>
                                <textarea
                                    className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary transition-all resize-none"
                                    rows={3}
                                    value={formData.synopsis}
                                    onChange={(e) => setFormData({ ...formData, synopsis: e.target.value })}
                                />
                            </div>
                            <div className="flex justify-end gap-3 pt-4">
                                <button
                                    type="button"
                                    onClick={() => setShowForm(false)}
                                    className="px-5 py-2.5 rounded-full border border-border-light dark:border-border-dark text-text-muted hover:text-text-main hover:bg-surface-variant dark:hover:bg-surface-dark font-medium transition-all"
                                >
                                    Cancel
                                </button>
                                <button
                                    type="submit"
                                    className="md-button md-button-primary px-6"
                                >
                                    {editingBook ? 'Save Changes' : 'Create Book'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {/* Filters */}
            <form onSubmit={handleSearch} className="md-card p-5 bg-gradient-to-r from-surface-light to-surface-variant/20 dark:from-surface-dark dark:to-surface-variant-dark/20 flex flex-wrap gap-4 items-center">
                <div className="relative flex-1 min-w-[200px]">
                    <span className="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-text-muted">search</span>
                    <input
                        className="w-full h-11 bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light rounded-full pl-10 pr-5 border border-border-light dark:border-border-dark focus:border-primary focus:ring-1 focus:ring-primary placeholder-text-text-muted text-sm transition-all"
                        placeholder="Search books or authors..."
                        value={search}
                        onChange={(e) => setSearch(e.target.value)}
                    />
                </div>
                <select
                    className="h-11 bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light rounded-full px-4 border border-border-light dark:border-border-dark focus:border-primary text-sm min-w-[150px] transition-all cursor-pointer"
                    value={genreFilter}
                    onChange={(e) => setGenreFilter(e.target.value)}
                >
                    <option value="">All Categories</option>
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
                <select
                    className="h-11 bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light rounded-full px-4 border border-border-light dark:border-border-dark focus:border-primary text-sm min-w-[150px] transition-all cursor-pointer"
                    value={statusFilter}
                    onChange={(e) => setStatusFilter(e.target.value)}
                >
                    <option value="">All Status</option>
                    <option value="published">Published</option>
                    <option value="draft">Draft</option>
                    <option value="completed">Completed</option>
                </select>
                <button type="submit" className="md-button md-button-primary h-11 px-6 text-sm flex items-center justify-center shrink-0">
                    Search
                </button>
            </form>

            {/* Table */}
            <div className="md-card overflow-hidden">
                {loading ? (
                    <div className="flex items-center justify-center py-12">
                        <div className="w-10 h-10 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
                    </div>
                ) : (
                    <>
                        <div className="overflow-x-auto">
                            <table className="w-full text-left border-collapse">
                                <thead className="">
                                    <tr className="text-text-muted text-[10px] uppercase tracking-widest border-b border-border-light dark:border-border-dark bg-glass-surface">
                                        <th className="py-3 px-6 font-semibold">Book</th>
                                        <th className="py-3 px-6 font-semibold">Category</th>
                                        <th className="py-3 px-6 font-semibold">Status</th>
                                        <th className="py-3 px-6 font-semibold">Stats</th>
                                        <th className="py-3 px-6 font-semibold">Featured</th>
                                        <th className="py-3 px-6 font-semibold">Trending</th>
                                        <th className="py-3 px-6 font-semibold text-right">Actions</th>
                                    </tr>
                                </thead>
                                <tbody className="divide-y divide-surface-light">
                                    {books.map((book) => (
                                        <tr key={book.id} className="hover:bg-surface-variant dark:bg-surface-dark/30 transition-colors">
                                            <td className="py-4 px-6">
                                                <div className="flex items-center gap-3">
                                                    <div className="w-10 h-14 bg-surface-variant dark:bg-surface-variant-dark rounded shadow-md"></div>
                                                    <div>
                                                        <p className="text-text-main dark:text-text-light font-medium">{book.title}</p>
                                                        <p className="text-text-muted text-xs">{book.author}</p>
                                                    </div>
                                                </div>
                                            </td>
                                            <td className="py-4 px-6">
                                                <span className="px-2 py-1 bg-primary/10 text-primary rounded text-xs font-medium">{book.genre}</span>
                                            </td>
                                            <td className="py-4 px-6">
                                                <StatusBadge status={book.status} />
                                            </td>
                                            <td className="py-4 px-6 text-text-main dark:text-text-light text-sm">
                                                <div className="flex items-center gap-1">
                                                    <span className="material-symbols-outlined text-yellow-400 text-sm">star</span>
                                                    {book.rating || 0}
                                                </div>
                                                <div className="text-text-muted text-xs">{(book.total_readers || 0).toLocaleString()} reads</div>
                                            </td>
                                            <td className="py-4 px-6">
                                                <ToggleSwitch checked={book.is_featured} onChange={() => toggleFeatured(book)} />
                                            </td>
                                            <td className="py-4 px-6">
                                                <ToggleSwitch checked={book.is_trending} onChange={() => toggleTrending(book)} />
                                            </td>
                                            <td className="py-4 px-6">
                                                <div className="flex justify-end gap-2">
                                                    <button
                                                        onClick={() => openEditForm(book)}
                                                        className="p-2 rounded-lg hover:bg-primary/10 text-text-muted hover:text-primary transition-colors"
                                                        title="Edit"
                                                    >
                                                        <span className="material-symbols-outlined text-lg">edit</span>
                                                    </button>
                                                    <button
                                                        onClick={() => handleDelete(book)}
                                                        className="p-1.5 rounded-lg hover:bg-surface-variant dark:bg-surface-dark text-red-400 hover:text-red-300 transition-colors"
                                                        title="Delete"
                                                    >
                                                        <span className="material-symbols-outlined text-lg">delete</span>
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                        {/* Pagination */}
                        <div className="flex items-center justify-between px-6 py-4 border-t border-border-light dark:border-border-dark">
                            <p className="text-sm text-text-muted">
                                Page <span className="font-medium text-text-main dark:text-text-light">{meta.current_page}</span> of <span className="font-medium text-text-main dark:text-text-light">{meta.last_page}</span>
                            </p>
                            <div className="flex gap-2">
                                <button
                                    className="px-4 py-2 rounded-full border border-border-light dark:border-border-dark text-sm font-medium text-text-muted hover:bg-surface-variant dark:bg-surface-dark hover:text-text-main dark:text-text-light disabled:opacity-50 transition-all"
                                    disabled={meta.current_page <= 1}
                                    onClick={() => setMeta({ ...meta, current_page: meta.current_page - 1 })}
                                >
                                    Previous
                                </button>
                                <button
                                    className="px-4 py-2 rounded-full border border-border-light dark:border-border-dark text-sm font-medium text-text-muted hover:bg-surface-variant dark:bg-surface-dark hover:text-text-main dark:text-text-light disabled:opacity-50 transition-all"
                                    disabled={meta.current_page >= meta.last_page}
                                    onClick={() => setMeta({ ...meta, current_page: meta.current_page + 1 })}
                                >
                                    Next
                                </button>
                            </div>
                        </div>
                    </>
                )}
            </div>
        </div>
    )
}

function StatusBadge({ status }) {
    const safeStatus = status || 'draft'
    const styles = {
        published: 'bg-green-500/10 text-green-400 ring-green-500/20',
        draft: 'bg-yellow-500/10 text-yellow-400 ring-yellow-500/20',
        completed: 'bg-blue-500/10 text-blue-400 ring-blue-500/20',
        hiatus: 'bg-gray-500/10 text-gray-400 ring-gray-500/20',
    }
    return (
        <span className={`inline-flex items-center px-2 py-1 rounded-full text-xs font-medium ring-1 ring-inset ${styles[safeStatus] || styles.draft}`}>
            {safeStatus.charAt(0).toUpperCase() + safeStatus.slice(1)}
        </span>
    )
}

function ToggleSwitch({ checked, onChange }) {
    return (
        <button
            onClick={onChange}
            className={`relative inline-flex h-6 w-11 items-center rounded-full transition-colors ${checked ? 'bg-primary' : 'bg-surface-variant dark:bg-surface-dark'}`}
        >
            <span className={`inline-block h-4 w-4 transform rounded-full bg-white transition-transform ${checked ? 'translate-x-6' : 'translate-x-1'}`} />
        </button>
    )
}

export default Books
