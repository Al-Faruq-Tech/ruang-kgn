import os

target_dir = '/home/umarullah/Projects/Bismillah-UJE/uje-admin/src/pages'

replacements = [
    # 1. Main container
    ('<div className="max-w-7xl mx-auto flex flex-col gap-6">', '<div className="space-y-8 max-w-7xl mx-auto pb-8 animate-fade-in-up">'),
    # 2. Page titles
    ('<h2 className="text-3xl font-bold text-text-main dark:text-text-light tracking-tight">', '<h2 className="text-3xl font-extrabold text-primary-coffee dark:text-highlight-latte tracking-tight drop-shadow-sm">'),
    ('<h3 className="text-xl font-bold text-text-main dark:text-text-light">', '<h3 className="text-xl font-bold text-primary-coffee dark:text-highlight-latte">'),
    ('<h3 className="text-lg font-bold text-text-main dark:text-text-light">', '<h3 className="text-lg font-bold text-primary-coffee dark:text-highlight-latte">'),
    # 3. Subtitles
    ('<p className="text-text-muted mt-1">', '<p className="text-text-muted text-sm leading-relaxed mt-1">'),
    # 4. Filter / Search wrapper
    ('<form onSubmit={handleSearch} className="glass-panel rounded-xl p-4 flex flex-wrap gap-4">', '<form onSubmit={handleSearch} className="md-card p-5 bg-gradient-to-r from-surface-light to-surface-variant/20 dark:from-surface-dark dark:to-surface-variant-dark/20 flex flex-wrap gap-4 items-center">'),
    # 5. Search input
    ('className="w-full h-11 bg-background dark:bg-background-dark text-text-main dark:text-text-light rounded-lg pl-10 pr-4 border border-border-light dark:border-border-dark focus:border-primary focus:ring-1 focus:ring-primary placeholder-text-text-muted text-sm"',
     'className="w-full h-11 bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light rounded-full pl-10 pr-5 border border-border-light dark:border-border-dark focus:border-primary focus:ring-1 focus:ring-primary placeholder-text-text-muted text-sm transition-all"'),
    # 6. Select inputs
    ('className="h-11 bg-background dark:bg-background-dark text-text-main dark:text-text-light rounded-lg px-3 border border-border-light dark:border-border-dark focus:border-primary focus:ring-1 focus:ring-primary text-sm min-w-[150px]"',
     'className="h-11 bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light rounded-full px-4 border border-border-light dark:border-border-dark focus:border-primary focus:ring-1 focus:ring-primary text-sm min-w-[150px] transition-all cursor-pointer"'),
    ('className="h-11 bg-background dark:bg-background-dark text-text-main dark:text-text-light rounded-lg px-3 border border-border-light dark:border-border-dark focus:border-primary text-sm min-w-[150px]"',
     'className="h-11 bg-surface-variant dark:bg-surface-variant-dark text-text-main dark:text-text-light rounded-full px-4 border border-border-light dark:border-border-dark focus:border-primary text-sm min-w-[150px] transition-all cursor-pointer"'),
    # 7. Add Buttons (Primary)
    ('className="flex items-center gap-2 h-10 px-4 rounded-lg bg-primary hover:bg-primary-hover text-white text-sm font-bold shadow-lg shadow-primary/20 transition-colors"',
     'className="md-button md-button-primary flex items-center gap-2 px-5 shadow-lg shadow-primary/20 text-sm h-11"'),
    # 8. Secondary Buttons (Export / Import)
    ('className="flex items-center gap-2 h-10 px-4 rounded-lg bg-surface-variant dark:bg-surface-variant-dark hover:bg-surface-variant dark:bg-surface-dark text-text-main dark:text-text-light text-sm font-medium border border-border-light dark:border-border-dark transition-colors"',
     'className="flex items-center gap-2 bg-white/60 dark:bg-black/20 hover:bg-white dark:hover:bg-black/40 text-text-main dark:text-text-light px-4 py-2.5 rounded-full shadow-sm border border-glass-border transition-all duration-200 text-sm font-medium h-11"'),
    # 9. Table Panel
    ('className="glass-panel rounded-xl overflow-hidden"', 'className="md-card overflow-hidden"'),
    # 10. Thead TR
    ('className="text-text-muted text-xs uppercase tracking-wider"', 'className="text-text-muted text-[10px] uppercase tracking-widest border-b border-border-light dark:border-border-dark bg-glass-surface"'),
    ('className="bg-surface-variant dark:bg-surface-variant-dark/50"', 'className=""'),
    # 11. Modal Wrappers
    ('className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4"', 'className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4 animate-fade-in"'),
    ('className="bg-surface-dark border border-border-light dark:border-border-dark rounded-xl p-6 w-full max-w-lg"', 'className="md-card w-full max-w-lg p-6 animate-fadeInScale"'),
    ('className="bg-surface-dark border border-border-light dark:border-border-dark rounded-xl p-6 w-full max-w-lg max-h-[90vh] overflow-y-auto"', 'className="md-card w-full max-w-lg p-6 max-h-[90vh] overflow-y-auto animate-fadeInScale scrollbar-hide"'),
    ('className="bg-surface-dark border border-border-light dark:border-border-dark rounded-xl p-6 w-full max-w-md"', 'className="md-card w-full max-w-md p-6 animate-fadeInScale"'),
    ('className="bg-surface-dark border border-border-light dark:border-border-dark rounded-xl p-6 w-full max-w-2xl"', 'className="md-card w-full max-w-2xl p-6 animate-fadeInScale"'),
    ('className="bg-surface-dark border border-border-light dark:border-border-dark rounded-xl p-6 w-full max-w-2xl max-h-[90vh] overflow-y-auto"', 'className="md-card w-full max-w-2xl p-6 max-h-[90vh] overflow-y-auto animate-fadeInScale scrollbar-hide"'),
    # 12. Modal Inputs
    ('className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light"',
     'className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all"'),
    ('className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary"',
     'className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary transition-all"'),
    ('className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-lg px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary resize-none"',
     'className="w-full bg-surface-variant dark:bg-surface-variant-dark border border-border-light dark:border-border-dark rounded-xl px-4 py-3 text-text-main dark:text-text-light focus:outline-none focus:border-primary transition-all resize-none"'),
    # 13. Search/Submit inside search form
    ('className="h-11 px-4 bg-primary hover:bg-primary-hover text-white rounded-lg text-sm font-medium transition-colors"',
     'className="md-button md-button-primary h-11 px-6 text-sm flex items-center justify-center shrink-0"'),
    # 14. Pagination
    ('className="px-3 py-1.5 rounded-lg border border-border-light dark:border-border-dark text-sm text-text-muted hover:bg-surface-variant dark:bg-surface-dark hover:text-text-main dark:text-text-light disabled:opacity-50"',
     'className="px-4 py-2 rounded-full border border-border-light dark:border-border-dark text-sm font-medium text-text-muted hover:bg-surface-variant dark:bg-surface-dark hover:text-text-main dark:text-text-light disabled:opacity-50 transition-all"'),
    # 15. Modal primary submit button
    ('className="px-4 py-2 rounded-lg bg-primary hover:bg-primary-hover text-white font-bold"',
     'className="md-button md-button-primary px-6"'),
    ('className="px-4 py-2 rounded-lg bg-primary hover:bg-primary-hover text-white font-bold transition-colors"',
     'className="md-button md-button-primary px-6"'),    
    # 16. Modal secondary cancel button
    ('className="px-4 py-2 rounded-lg border border-border-light dark:border-border-dark text-text-muted hover:text-text-main dark:text-text-light"',
     'className="px-5 py-2.5 rounded-full border border-border-light dark:border-border-dark text-text-muted hover:text-text-main font-medium transition-all"'),
    ('className="px-4 py-2 rounded-lg border border-border-light dark:border-border-dark text-text-muted hover:text-text-main dark:text-text-light hover:bg-surface-variant dark:bg-surface-dark transition-colors"',
     'className="px-5 py-2.5 rounded-full border border-border-light dark:border-border-dark text-text-muted hover:text-text-main hover:bg-surface-variant dark:hover:bg-surface-dark font-medium transition-all"'),
    # 17. Button small icons
    ('className="p-1.5 rounded-lg hover:bg-surface-variant dark:bg-surface-dark text-text-muted hover:text-text-main dark:text-text-light transition-colors"',
     'className="p-2 rounded-lg hover:bg-primary/10 text-text-muted hover:text-primary transition-colors"'),
]

for filename in os.listdir(target_dir):
    if filename.endswith(".jsx") and filename != "Dashboard.jsx":
        filepath = os.path.join(target_dir, filename)
        with open(filepath, 'r') as f:
            content = f.read()
        
        for old, new in replacements:
            content = content.replace(old, new)
            
        with open(filepath, 'w') as f:
            f.write(content)
            
print("Done upgrading pages.")
