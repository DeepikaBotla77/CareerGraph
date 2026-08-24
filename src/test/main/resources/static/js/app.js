/**
 * CareerGraph — General Application JavaScript
 */

document.addEventListener('DOMContentLoaded', () => {
    // Animate stat values counting up
    animateCounters();

    // Auto-submit search on Enter
    const searchInput = document.getElementById('search-input');
    if (searchInput) {
        let debounceTimer;
        searchInput.addEventListener('input', (e) => {
            clearTimeout(debounceTimer);
            debounceTimer = setTimeout(() => {
                if (e.target.value.length >= 2 || e.target.value.length === 0) {
                    e.target.closest('form')?.submit();
                }
            }, 400);
        });
    }

    // Animate skill bar fills on load
    animateSkillBars();

    // Animate match bar fills
    setTimeout(() => {
        document.querySelectorAll('.match-bar-fill, .skill-bar-fill').forEach(bar => {
            const targetWidth = bar.style.width;
            bar.style.width = '0%';
            setTimeout(() => { bar.style.width = targetWidth; }, 100);
        });
    }, 200);
});

/**
 * Animate numeric stat counters up from 0.
 */
function animateCounters() {
    document.querySelectorAll('.stat-value').forEach(el => {
        const target = parseInt(el.textContent, 10);
        if (isNaN(target) || target === 0) return;
        let current = 0;
        const step = Math.ceil(target / 30);
        const timer = setInterval(() => {
            current = Math.min(current + step, target);
            el.textContent = current;
            if (current >= target) clearInterval(timer);
        }, 30);
    });
}

/**
 * Animate skill bars from 0 to their target width.
 */
function animateSkillBars() {
    const bars = document.querySelectorAll('.skill-bar-fill');
    bars.forEach((bar, i) => {
        const targetWidth = bar.style.width;
        bar.style.width = '0%';
        setTimeout(() => {
            bar.style.transition = 'width 0.8s cubic-bezier(0.4,0,0.2,1)';
            bar.style.width = targetWidth;
        }, 300 + i * 80);
    });
}

/**
 * Toggle mobile sidebar.
 */
function toggleSidebar() {
    document.getElementById('sidebar')?.classList.toggle('open');
}

/**
 * Show a toast notification.
 */
function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `alert alert-${type}`;
    toast.style.cssText = 'position:fixed;bottom:24px;right:24px;z-index:9999;min-width:280px;box-shadow:0 8px 32px rgba(0,0,0,0.4);animation:fadeInUp 0.3s ease;';
    toast.textContent = message;
    document.body.appendChild(toast);
    setTimeout(() => { toast.style.opacity = '0'; toast.style.transition = 'opacity 0.3s'; }, 3000);
    setTimeout(() => toast.remove(), 3400);
}
