/**
 * TripEase - Modern Professional JavaScript
 * Enhanced interactions, animations, and user experience
 */

// Application namespace with modern features
const TripEase = {
    // Configuration
    config: {
        animationDuration: 300,
        debounceDelay: 300,
        toastDuration: 4000,
        loadingDelay: 150
    },

    // CSRF token management
    csrfToken: null,
    csrfHeader: null,

    // Initialize the application
    init() {
        this.setupCSRF();
        this.setupEventListeners();
        this.initializeComponents();
        this.setupAnimations();
        this.setupResponsiveFeatures();
        this.setupAccessibility();
        console.log('🚀 TripEase initialized with modern features');
    },

    // Setup CSRF token for secure requests
    setupCSRF() {
        const token = document.querySelector('meta[name="_csrf"]');
        const header = document.querySelector('meta[name="_csrf_header"]');

        if (token && header) {
            this.csrfToken = token.getAttribute('content');
            this.csrfHeader = header.getAttribute('content');
        }
    },

    // Enhanced event listeners with modern patterns
    setupEventListeners() {
        // Smooth scroll for anchor links
        document.addEventListener('click', (e) => {
            const anchor = e.target.closest('a[href^="#"]');
            if (anchor) {
                e.preventDefault();
                const target = document.querySelector(anchor.getAttribute('href'));
                if (target) {
                    target.scrollIntoView({ behavior: 'smooth', block: 'start' });
                }
            }
        });

        // Enhanced search with debouncing
        const searchInputs = document.querySelectorAll('#searchDestination, .search-input');
        searchInputs.forEach(input => {
            input.addEventListener('input', this.debounce((e) => {
                this.performSearch(e.target.value);
            }, this.config.debounceDelay));
        });

        // Sort and filter handlers
        const sortSelect = document.getElementById('sortBy');
        const filterSelect = document.getElementById('filterStatus');

        if (sortSelect) {
            sortSelect.addEventListener('change', (e) => this.handleSort(e.target.value));
        }

        if (filterSelect) {
            filterSelect.addEventListener('change', (e) => this.handleFilter(e.target.value));
        }

        // Form enhancements
        document.addEventListener('submit', (e) => {
            const form = e.target;
            if (form.classList.contains('needs-validation')) {
                this.handleFormSubmission(form, e);
            }
        });

        // Action button handlers
        document.addEventListener('click', (e) => {
            const actionBtn = e.target.closest('.action-btn');
            if (actionBtn) {
                this.handleActionButton(actionBtn, e);
            }
        });

        // Keyboard navigation
        document.addEventListener('keydown', (e) => {
            this.handleKeyboardNavigation(e);
        });
    },

    // Initialize modern UI components
    initializeComponents() {
        // Initialize tooltips with enhanced options
        const tooltips = document.querySelectorAll('[data-bs-toggle="tooltip"]');
        tooltips.forEach(el => {
            new bootstrap.Tooltip(el, {
                animation: true,
                delay: { show: 500, hide: 100 },
                html: true
            });
        });

        // Initialize popovers
        const popovers = document.querySelectorAll('[data-bs-toggle="popover"]');
        popovers.forEach(el => {
            new bootstrap.Popover(el, {
                trigger: 'hover focus',
                html: true
            });
        });

        // Auto-dismiss alerts with animation
        this.setupAlerts();

        // Initialize loading states
        this.setupLoadingStates();

        // Setup intersection observer for animations
        this.setupIntersectionObserver();
    },

    // Enhanced animations and transitions
    setupAnimations() {
        // Staggered card animations
        const cards = document.querySelectorAll('.card, .stat-card');
        cards.forEach((card, index) => {
            card.style.animationDelay = `${index * 0.1}s`;
            card.classList.add('fade-in');
        });

        // Smooth hover effects
        const interactiveElements = document.querySelectorAll('.btn, .card, .action-btn');
        interactiveElements.forEach(el => {
            el.addEventListener('mouseenter', () => {
                el.style.transform = 'translateY(-2px)';
                el.style.transition = 'all 0.2s cubic-bezier(0.4, 0, 0.2, 1)';
            });

            el.addEventListener('mouseleave', () => {
                el.style.transform = 'translateY(0)';
            });
        });

        // Page transition effects
        this.setupPageTransitions();
    },

    // Responsive and mobile enhancements
    setupResponsiveFeatures() {
        // Mobile navigation enhancements
        const navbarToggler = document.querySelector('.navbar-toggler');
        const navbarCollapse = document.querySelector('.navbar-collapse');

        if (navbarToggler && navbarCollapse) {
            // Close mobile menu when clicking outside
            document.addEventListener('click', (e) => {
                if (!e.target.closest('.navbar') && navbarCollapse.classList.contains('show')) {
                    bootstrap.Collapse.getInstance(navbarCollapse)?.hide();
                }
            });

            // Close menu on nav link click (mobile)
            navbarCollapse.querySelectorAll('.nav-link').forEach(link => {
                link.addEventListener('click', () => {
                    if (window.innerWidth < 992) {
                        bootstrap.Collapse.getInstance(navbarCollapse)?.hide();
                    }
                });
            });
        }

        // Touch enhancements
        this.setupTouchEnhancements();

        // Responsive table enhancements
        this.setupResponsiveTables();
    },

    // Accessibility improvements
    setupAccessibility() {
        // Skip to content link
        this.addSkipToContentLink();

        // Enhanced keyboard navigation
        this.setupKeyboardNavigation();

        // ARIA enhancements
        this.enhanceAriaLabels();

        // Focus management
        this.setupFocusManagement();
    },

    // Search functionality with modern UX
    performSearch(query) {
        const rows = document.querySelectorAll('.trip-row, .trip-card');
        const searchResults = document.querySelector('.search-results');

        if (!query.trim()) {
            rows.forEach(row => {
                row.style.display = '';
                row.classList.remove('search-hidden');
            });
            this.updateSearchResults(rows.length, 0);
            return;
        }

        let visibleCount = 0;
        const searchTerm = query.toLowerCase();

        rows.forEach(row => {
            const destination = row.getAttribute('data-destination') ||
                row.querySelector('.destination-cell, .card-title')?.textContent || '';

            const matches = destination.toLowerCase().includes(searchTerm);

            if (matches) {
                row.style.display = '';
                row.classList.remove('search-hidden');
                row.classList.add('search-match');
                visibleCount++;

                // Highlight matching text
                this.highlightSearchTerm(row, searchTerm);
            } else {
                row.style.display = 'none';
                row.classList.add('search-hidden');
                row.classList.remove('search-match');
            }
        });

        this.updateSearchResults(visibleCount, rows.length);
    },

    // Highlight search terms in results
    highlightSearchTerm(element, term) {
        const textElements = element.querySelectorAll('.destination-cell, .card-title');
        textElements.forEach(el => {
            const text = el.textContent;
            const regex = new RegExp(`(${this.escapeRegex(term)})`, 'gi');
            el.innerHTML = text.replace(regex, '<mark class="search-highlight">$1</mark>');
        });
    },

    // Update search results display
    updateSearchResults(visible, total) {
        let resultsEl = document.querySelector('.search-results');
        if (!resultsEl) {
            resultsEl = document.createElement('div');
            resultsEl.className = 'search-results alert alert-info mt-3';
            const searchForm = document.querySelector('.search-form');
            if (searchForm) {
                searchForm.after(resultsEl);
            }
        }

        if (visible === total) {
            resultsEl.style.display = 'none';
        } else {
            resultsEl.style.display = 'block';
            resultsEl.innerHTML = `
                <i class="bi bi-search me-2"></i>
                Showing ${visible} of ${total} trips
                ${visible === 0 ? '<span class="text-muted ms-2">Try a different search term</span>' : ''}
            `;
        }
    },

    // Enhanced sort functionality
    handleSort(sortBy) {
        const container = document.querySelector('.table tbody') || document.querySelector('.row.g-4');
        if (!container) return;

        const items = Array.from(container.children);

        items.sort((a, b) => {
            switch (sortBy) {
                case 'destination':
                    const destA = this.getDestination(a);
                    const destB = this.getDestination(b);
                    return destA.localeCompare(destB);

                case 'cost':
                    const costA = this.getCost(a);
                    const costB = this.getCost(b);
                    return costB - costA; // Descending

                case 'duration':
                    const durA = this.getDuration(a);
                    const durB = this.getDuration(b);
                    return durB - durA; // Descending

                case 'date':
                default:
                    const dateA = this.getStartDate(a);
                    const dateB = this.getStartDate(b);
                    return new Date(dateB) - new Date(dateA); // Most recent first
            }
        });

        // Animate the reordering
        items.forEach((item, index) => {
            item.style.order = index;
            item.style.animation = `slideIn 0.3s ease-out ${index * 0.05}s both`;
        });

        // Reorder DOM elements
        items.forEach(item => container.appendChild(item));
    },

    // Enhanced filter functionality
    handleFilter(status) {
        const rows = document.querySelectorAll('.trip-row, .trip-card');
        let visibleCount = 0;

        rows.forEach(row => {
            const badges = row.querySelectorAll('.badge');
            let shouldShow = status === 'all';

            if (!shouldShow) {
                badges.forEach(badge => {
                    const badgeText = badge.textContent.toLowerCase();
                    if (
                        (status === 'upcoming' && badgeText.includes('upcoming')) ||
                        (status === 'active' && badgeText.includes('active')) ||
                        (status === 'completed' && badgeText.includes('completed'))
                    ) {
                        shouldShow = true;
                    }
                });
            }

            if (shouldShow) {
                row.style.display = '';
                row.classList.add('fade-in');
                visibleCount++;
            } else {
                row.style.display = 'none';
                row.classList.remove('fade-in');
            }
        });

        this.updateFilterResults(status, visibleCount);
    },

    // Update filter results display
    updateFilterResults(status, count) {
        let resultsEl = document.querySelector('.filter-results');
        if (!resultsEl) {
            resultsEl = document.createElement('div');
            resultsEl.className = 'filter-results alert alert-secondary mt-2';
            const searchForm = document.querySelector('.search-form');
            if (searchForm) {
                searchForm.after(resultsEl);
            }
        }

        if (status === 'all') {
            resultsEl.style.display = 'none';
        } else {
            resultsEl.style.display = 'block';
            resultsEl.innerHTML = `
                <i class="bi bi-funnel me-2"></i>
                Filtered by: <strong>${status}</strong> trips (${count} found)
            `;
        }
    },

    // Enhanced form handling
    handleFormSubmission(form, event) {
        if (!form.checkValidity()) {
            event.preventDefault();
            event.stopPropagation();

            // Focus on first invalid field
            const firstInvalid = form.querySelector(':invalid');
            if (firstInvalid) {
                firstInvalid.focus();
                firstInvalid.scrollIntoView({ behavior: 'smooth', block: 'center' });
            }
        } else {
            // Show loading state
            const submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn) {
                this.setLoadingState(submitBtn, true);
            }
        }

        form.classList.add('was-validated');
    },

    // Enhanced action button handling
    handleActionButton(button, event) {
        const action = button.classList.contains('delete') ? 'delete' :
            button.classList.contains('edit') ? 'edit' : 'view';

        if (action === 'delete') {
            event.preventDefault();
            this.showDeleteConfirmation(button);
        } else {
            // Add loading state for navigation
            this.setLoadingState(button, true);

            // Add subtle feedback
            button.style.transform = 'scale(0.95)';
            setTimeout(() => {
                button.style.transform = '';
            }, 150);
        }
    },

    // Modern delete confirmation
    showDeleteConfirmation(button) {
        const tripId = button.getAttribute('href')?.split('/').pop();
        const destination = button.closest('tr, .card')?.querySelector('.destination-cell, .card-title')?.textContent?.trim() || 'this trip';

        // Create modern modal
        const modal = this.createModal({
            title: 'Delete Trip',
            icon: 'bi-exclamation-triangle-fill text-warning',
            body: `
                <div class="text-center">
                    <div class="mb-3">
                        <i class="bi bi-trash3 text-danger" style="font-size: 3rem;"></i>
                    </div>
                    <h5>Delete trip to ${destination}?</h5>
                    <p class="text-muted">This action cannot be undone. All trip data will be permanently removed.</p>
                </div>
            `,
            buttons: [
                {
                    text: 'Cancel',
                    class: 'btn-outline-secondary',
                    dismiss: true
                },
                {
                    text: 'Delete Trip',
                    class: 'btn-danger',
                    action: () => this.deleteTrip(tripId)
                }
            ]
        });

        modal.show();
    },

    // Enhanced delete functionality
    async deleteTrip(tripId) {
        try {
            const response = await fetch(`/delete/${tripId}`, {
                method: 'POST',
                headers: {
                    [this.csrfHeader]: this.csrfToken,
                    'Content-Type': 'application/json'
                }
            });

            if (response.ok) {
                this.showToast('Trip deleted successfully', 'success');

                // Animate row removal
                const row = document.querySelector(`[href*="${tripId}"]`)?.closest('tr, .card');
                if (row) {
                    row.style.animation = 'slideOut 0.3s ease-in forwards';
                    setTimeout(() => {
                        row.remove();
                        this.updateTripCount();
                    }, 300);
                }
            } else {
                throw new Error('Failed to delete trip');
            }
        } catch (error) {
            this.showToast('Failed to delete trip. Please try again.', 'danger');
        }
    },

    // Modern modal creation
    createModal({ title, icon, body, buttons = [] }) {
        const modalId = 'modal-' + Date.now();
        const modal = document.createElement('div');
        modal.className = 'modal fade';
        modal.id = modalId;
        modal.innerHTML = `
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0 shadow-lg">
                    <div class="modal-header border-0 pb-0">
                        <h5 class="modal-title">
                            ${icon ? `<i class="${icon} me-2"></i>` : ''}
                            ${title}
                        </h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        ${body}
                    </div>
                    <div class="modal-footer border-0 pt-0">
                        ${buttons.map(btn => `
                            <button type="button" class="btn ${btn.class}" 
                                    ${btn.dismiss ? 'data-bs-dismiss="modal"' : ''}>
                                ${btn.text}
                            </button>
                        `).join('')}
                    </div>
                </div>
            </div>
        `;

        document.body.appendChild(modal);

        // Add event listeners for action buttons
        buttons.forEach((btn, index) => {
            if (btn.action) {
                const buttonEl = modal.querySelectorAll('.modal-footer .btn')[index];
                buttonEl.addEventListener('click', () => {
                    btn.action();
                    bootstrap.Modal.getInstance(modal).hide();
                });
            }
        });

        // Clean up on hide
        modal.addEventListener('hidden.bs.modal', () => {
            document.body.removeChild(modal);
        });

        return new bootstrap.Modal(modal);
    },

    // Enhanced toast notifications
    showToast(message, type = 'info', duration = null) {
        const toastContainer = this.getToastContainer();
        const toastId = 'toast-' + Date.now();

        const toast = document.createElement('div');
        toast.className = `toast align-items-center text-white bg-${type} border-0 shadow-lg`;
        toast.id = toastId;
        toast.innerHTML = `
            <div class="d-flex">
                <div class="toast-body d-flex align-items-center">
                    <i class="bi ${this.getToastIcon(type)} me-2"></i>
                    ${message}
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        `;

        toastContainer.appendChild(toast);

        const bsToast = new bootstrap.Toast(toast, {
            delay: duration || this.config.toastDuration
        });

        bsToast.show();

        // Remove after hiding
        toast.addEventListener('hidden.bs.toast', () => {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        });

        return bsToast;
    },

    // Get toast container (create if needed)
    getToastContainer() {
        let container = document.querySelector('.toast-container');
        if (!container) {
            container = document.createElement('div');
            container.className = 'toast-container position-fixed top-0 end-0 p-3';
            container.style.zIndex = '1080';
            document.body.appendChild(container);
        }
        return container;
    },

    // Get appropriate icon for toast type
    getToastIcon(type) {
        const icons = {
            success: 'bi-check-circle-fill',
            danger: 'bi-exclamation-triangle-fill',
            warning: 'bi-exclamation-triangle-fill',
            info: 'bi-info-circle-fill'
        };
        return icons[type] || icons.info;
    },

    // Enhanced loading states
    setLoadingState(element, loading) {
        if (loading) {
            element.disabled = true;
            element.dataset.originalContent = element.innerHTML;
            element.innerHTML = `
                <span class="spinner-border spinner-border-sm me-2" role="status"></span>
                Loading...
            `;
            element.classList.add('loading');
        } else {
            element.disabled = false;
            element.innerHTML = element.dataset.originalContent || element.innerHTML;
            element.classList.remove('loading');
        }
    },

    // Setup alerts with auto-dismiss
    setupAlerts() {
        const alerts = document.querySelectorAll('.alert:not(.alert-permanent)');
        alerts.forEach(alert => {
            // Add close button if not present
            if (!alert.querySelector('.btn-close')) {
                const closeBtn = document.createElement('button');
                closeBtn.className = 'btn-close';
                closeBtn.setAttribute('data-bs-dismiss', 'alert');
                alert.appendChild(closeBtn);
            }

            // Auto-dismiss after delay
            setTimeout(() => {
                const bsAlert = bootstrap.Alert.getInstance(alert);
                if (bsAlert) {
                    bsAlert.close();
                }
            }, 5000);
        });
    },

    // Setup intersection observer for scroll animations
    setupIntersectionObserver() {
        const observer = new IntersectionObserver((entries) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    entry.target.classList.add('animate-in');
                }
            });
        }, {
            threshold: 0.1,
            rootMargin: '0px 0px -50px 0px'
        });

        // Observe elements for animation
        document.querySelectorAll('.card, .stat-card, .table-container').forEach(el => {
            observer.observe(el);
        });
    },

    // Utility functions
    debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    },

    escapeRegex(string) {
        return string.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
    },

    // Helper functions for sorting
    getDestination(element) {
        return element.querySelector('.destination-cell, .card-title')?.textContent?.trim() || '';
    },

    getCost(element) {
        const costText = element.querySelector('.cost-cell, .trip-cost')?.textContent?.replace(/[$,]/g, '') || '0';
        return parseFloat(costText) || 0;
    },

    getDuration(element) {
        const durationText = element.querySelector('.badge')?.textContent?.match(/\d+/) || ['0'];
        return parseInt(durationText[0]) || 0;
    },

    getStartDate(element) {
        const dateText = element.querySelector('[data-date]')?.getAttribute('data-date') ||
            element.querySelector('td:nth-child(2), .trip-dates')?.textContent?.trim() || '';
        return dateText;
    },

    // Update trip count after deletion
    updateTripCount() {
        const rows = document.querySelectorAll('.trip-row:not([style*="display: none"]), .trip-card:not([style*="display: none"])');
        const countElements = document.querySelectorAll('.trip-count, .stat-value');

        countElements.forEach(el => {
            if (el.textContent.match(/^\d+$/)) {
                el.textContent = rows.length;
            }
        });

        // Show empty state if no trips
        if (rows.length === 0) {
            const container = document.querySelector('.table-container, .row.g-4');
            if (container) {
                container.innerHTML = `
                    <div class="empty-state text-center py-5">
                        <div class="empty-state-icon mb-4">
                            <i class="bi bi-airplane"></i>
                        </div>
                        <h3>No trips found</h3>
                        <p class="text-muted">Start planning your next adventure!</p>
                        <a href="/add" class="btn btn-primary">
                            <i class="bi bi-plus-circle me-2"></i>
                            Add Your First Trip
                        </a>
                    </div>
                `;
            }
        }
    },

    // Additional accessibility functions
    addSkipToContentLink() {
        const skipLink = document.createElement('a');
        skipLink.href = '#main-content';
        skipLink.className = 'skip-link position-absolute top-0 start-0 bg-primary text-white p-2 text-decoration-none';
        skipLink.textContent = 'Skip to main content';
        skipLink.style.transform = 'translateY(-100%)';
        skipLink.style.transition = 'transform 0.3s';

        skipLink.addEventListener('focus', () => {
            skipLink.style.transform = 'translateY(0)';
        });

        skipLink.addEventListener('blur', () => {
            skipLink.style.transform = 'translateY(-100%)';
        });

        document.body.insertBefore(skipLink, document.body.firstChild);
    },

    setupKeyboardNavigation() {
        // Enhanced keyboard support for custom elements
        document.addEventListener('keydown', (e) => {
            // Escape key to close modals and dropdowns
            if (e.key === 'Escape') {
                const openModal = document.querySelector('.modal.show');
                if (openModal) {
                    bootstrap.Modal.getInstance(openModal)?.hide();
                }
            }
        });
    },

    enhanceAriaLabels() {
        // Add ARIA labels to action buttons
        document.querySelectorAll('.action-btn').forEach(btn => {
            if (!btn.getAttribute('aria-label')) {
                const icon = btn.querySelector('i');
                if (icon?.classList.contains('bi-pencil')) {
                    btn.setAttribute('aria-label', 'Edit trip');
                } else if (icon?.classList.contains('bi-trash')) {
                    btn.setAttribute('aria-label', 'Delete trip');
                } else if (icon?.classList.contains('bi-eye')) {
                    btn.setAttribute('aria-label', 'View trip details');
                }
            }
        });
    },

    setupFocusManagement() {
        // Improve focus visibility
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Tab') {
                document.body.classList.add('keyboard-navigation');
            }
        });

        document.addEventListener('mousedown', () => {
            document.body.classList.remove('keyboard-navigation');
        });
    },

    setupTouchEnhancements() {
        // Add touch feedback
        const touchElements = document.querySelectorAll('.btn, .card, .action-btn');
        touchElements.forEach(el => {
            el.addEventListener('touchstart', () => {
                el.classList.add('touch-active');
            });

            el.addEventListener('touchend', () => {
                setTimeout(() => {
                    el.classList.remove('touch-active');
                }, 150);
            });
        });
    },

    setupResponsiveTables() {
        const tables = document.querySelectorAll('.table-responsive');
        tables.forEach(container => {
            // Add scroll indicators
            const updateScrollIndicators = () => {
                const { scrollLeft, scrollWidth, clientWidth } = container;

                container.classList.toggle('scrolled-left', scrollLeft > 0);
                container.classList.toggle('scrollable-right', scrollLeft < scrollWidth - clientWidth - 1);
            };

            container.addEventListener('scroll', updateScrollIndicators);
            updateScrollIndicators();
        });
    },

    setupPageTransitions() {
        // Add page transition effects
        window.addEventListener('beforeunload', () => {
            document.body.classList.add('page-transition');
        });
    },

    setupLoadingStates() {
        // Global loading state management
        const forms = document.querySelectorAll('form');
        forms.forEach(form => {
            form.addEventListener('submit', () => {
                const submitBtn = form.querySelector('button[type="submit"]');
                if (submitBtn && form.checkValidity()) {
                    this.setLoadingState(submitBtn, true);
                }
            });
        });
    },

    handleKeyboardNavigation(e) {
        // Enhanced keyboard navigation
        if (e.ctrlKey || e.metaKey) {
            switch (e.key) {
                case 'k':
                    e.preventDefault();
                    document.getElementById('searchDestination')?.focus();
                    break;
                case 'n':
                    e.preventDefault();
                    window.location.href = '/add';
                    break;
            }
        }
    }
};

// Global functions for template usage
window.clearFilters = () => {
    document.getElementById('searchDestination').value = '';
    document.getElementById('sortBy').value = 'date';
    document.getElementById('filterStatus').value = 'all';

    document.querySelectorAll('.trip-row, .trip-card').forEach(row => {
        row.style.display = '';
        row.classList.add('fade-in');
    });

    // Clear search highlights
    document.querySelectorAll('.search-highlight').forEach(highlight => {
        const parent = highlight.parentNode;
        parent.replaceChild(document.createTextNode(highlight.textContent), highlight);
        parent.normalize();
    });
};

window.exportTrips = () => {
    const btn = event.target.closest('button');
    const originalText = btn.innerHTML;

    TripEase.setLoadingState(btn, true);

    // Simulate export process
    setTimeout(() => {
        btn.innerHTML = '<i class="bi bi-check-circle me-2"></i>Exported!';
        btn.classList.add('btn-success');
        btn.classList.remove('btn-outline-secondary');

        setTimeout(() => {
            btn.innerHTML = originalText;
            btn.classList.remove('btn-success');
            btn.classList.add('btn-outline-secondary');
            btn.disabled = false;
        }, 2000);
    }, 1500);

    TripEase.showToast('Trip data exported successfully!', 'success');
};

// Initialize when DOM is ready
document.addEventListener('DOMContentLoaded', () => {
    TripEase.init();
});

// Export for global access
window.TripEase = TripEase;