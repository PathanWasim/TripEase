/**
 * TripEase Application JavaScript
 * Handles client-side interactions and enhancements
 */

// Application namespace
const TripEase = {
    // CSRF token for secure requests
    csrfToken: null,
    csrfHeader: null,

    // Initialize the application
    init: function () {
        this.setupCSRF();
        this.setupEventListeners();
        this.initializeComponents();
        this.setupFormValidation();
        console.log('TripEase application initialized');
    },

    // Setup CSRF token for AJAX requests
    setupCSRF: function () {
        const token = document.querySelector('meta[name="_csrf"]');
        const header = document.querySelector('meta[name="_csrf_header"]');

        if (token && header) {
            this.csrfToken = token.getAttribute('content');
            this.csrfHeader = header.getAttribute('content');

            // Set default CSRF header for all AJAX requests
            if (window.jQuery) {
                $.ajaxSetup({
                    beforeSend: function (xhr) {
                        xhr.setRequestHeader(TripEase.csrfHeader, TripEase.csrfToken);
                    }
                });
            }
        }
    },

    // Set up global event listeners
    setupEventListeners: function () {
        // Delete confirmation
        document.addEventListener('click', function (e) {
            if (e.target.classList.contains('delete-btn') || e.target.closest('.delete-btn')) {
                e.preventDefault();
                const button = e.target.classList.contains('delete-btn') ? e.target : e.target.closest('.delete-btn');
                TripEase.confirmDelete(button);
            }
        });

        // Search form auto-submit (with debounce)
        const searchInputs = document.querySelectorAll('.auto-search');
        searchInputs.forEach(input => {
            let timeout;
            input.addEventListener('input', function () {
                clearTimeout(timeout);
                timeout = setTimeout(() => {
                    if (this.form) {
                        this.form.submit();
                    }
                }, 500);
            });
        });

        // Clear search functionality
        document.addEventListener('click', function (e) {
            if (e.target.classList.contains('clear-search-btn')) {
                e.preventDefault();
                TripEase.clearSearch();
            }
        });

        // Advanced search toggle
        document.addEventListener('click', function (e) {
            if (e.target.closest('[data-bs-target="#advancedSearch"]')) {
                const button = e.target.closest('button');
                const icon = button.querySelector('i');

                // Toggle icon after collapse animation
                setTimeout(() => {
                    const isExpanded = button.getAttribute('aria-expanded') === 'true';
                    if (isExpanded) {
                        icon.className = 'bi bi-chevron-up me-1';
                        button.innerHTML = '<i class="bi bi-chevron-up me-1"></i>Hide Advanced Options';
                    } else {
                        icon.className = 'bi bi-chevron-down me-1';
                        button.innerHTML = '<i class="bi bi-chevron-down me-1"></i>Advanced Search Options';
                    }
                }, 150);
            }
        });

        // Form submission loading states
        document.addEventListener('submit', function (e) {
            const form = e.target;
            const submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn) {
                TripEase.setLoadingState(submitBtn, true);
            }
        });
    },

    // Initialize Bootstrap components and other UI elements
    initializeComponents: function () {
        // Initialize tooltips
        const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
        tooltipTriggerList.map(function (tooltipTriggerEl) {
            return new bootstrap.Tooltip(tooltipTriggerEl);
        });

        // Initialize popovers
        const popoverTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="popover"]'));
        popoverTriggerList.map(function (popoverTriggerEl) {
            return new bootstrap.Popover(popoverTriggerEl);
        });

        // Auto-hide alerts after 5 seconds
        const alerts = document.querySelectorAll('.alert:not(.alert-permanent)');
        alerts.forEach(alert => {
            setTimeout(() => {
                const bsAlert = new bootstrap.Alert(alert);
                bsAlert.close();
            }, 5000);
        });

        // Add fade-in animation to cards
        const cards = document.querySelectorAll('.card');
        cards.forEach((card, index) => {
            setTimeout(() => {
                card.classList.add('fade-in');
            }, index * 100);
        });
    },

    // Set up client-side form validation
    setupFormValidation: function () {
        const forms = document.querySelectorAll('.needs-validation');
        forms.forEach(form => {
            form.addEventListener('submit', function (event) {
                if (!form.checkValidity()) {
                    event.preventDefault();
                    event.stopPropagation();
                }
                form.classList.add('was-validated');
            });
        });

        // Custom date validation
        const startDateInputs = document.querySelectorAll('input[name="startDate"]');
        const endDateInputs = document.querySelectorAll('input[name="endDate"]');

        startDateInputs.forEach(startInput => {
            startInput.addEventListener('change', function () {
                TripEase.validateDateRange(this);
            });
        });

        endDateInputs.forEach(endInput => {
            endInput.addEventListener('change', function () {
                TripEase.validateDateRange(this);
            });
        });
    },

    // Confirm delete action
    confirmDelete: function (button) {
        const tripId = button.dataset.tripId;
        const destination = button.dataset.destination || 'this trip';

        const modal = document.createElement('div');
        modal.className = 'modal fade';
        modal.innerHTML = `
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">
                            <i class="bi bi-exclamation-triangle-fill text-warning me-2"></i>
                            Confirm Delete
                        </h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <p>Are you sure you want to delete the trip to <strong>${destination}</strong>?</p>
                        <p class="text-muted small">This action cannot be undone.</p>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                        <button type="button" class="btn btn-danger" onclick="TripEase.deleteTrip(${tripId})">
                            <i class="bi bi-trash-fill me-1"></i>Delete Trip
                        </button>
                    </div>
                </div>
            </div>
        `;

        document.body.appendChild(modal);
        const bsModal = new bootstrap.Modal(modal);
        bsModal.show();

        // Clean up modal after hiding
        modal.addEventListener('hidden.bs.modal', function () {
            document.body.removeChild(modal);
        });
    },

    // Delete trip
    deleteTrip: function (tripId) {
        // Show loading state on confirm button
        const confirmBtn = document.getElementById('confirmDeleteBtn');
        if (confirmBtn) {
            TripEase.setLoadingState(confirmBtn, true);
        }

        // Hide the modal
        const modal = document.getElementById('deleteConfirmModal');
        if (modal) {
            const bsModal = bootstrap.Modal.getInstance(modal);
            if (bsModal) {
                bsModal.hide();
            }
        }

        // Create and submit form
        const form = document.createElement('form');
        form.method = 'POST';
        form.action = `/delete/${tripId}`;

        // Add CSRF token if available
        const csrfToken = document.querySelector('meta[name="_csrf"]');
        if (csrfToken) {
            const csrfInput = document.createElement('input');
            csrfInput.type = 'hidden';
            csrfInput.name = '_csrf';
            csrfInput.value = csrfToken.content;
            form.appendChild(csrfInput);
        }

        document.body.appendChild(form);

        // Show toast notification
        TripEase.showToast('Deleting trip...', 'info');

        form.submit();
    },

    // Clear search form
    clearSearch: function () {
        const searchForm = document.querySelector('.search-form form');
        if (searchForm) {
            const inputs = searchForm.querySelectorAll('input, select');
            inputs.forEach(input => {
                if (input.type === 'text' || input.type === 'date' || input.type === 'number') {
                    input.value = '';
                } else if (input.type === 'select-one') {
                    input.selectedIndex = 0;
                }
            });

            // Collapse advanced search if expanded
            const advancedSearch = document.getElementById('advancedSearch');
            if (advancedSearch && advancedSearch.classList.contains('show')) {
                const bsCollapse = new bootstrap.Collapse(advancedSearch, {
                    toggle: false
                });
                bsCollapse.hide();
            }

            // Redirect to clear search instead of submitting empty form
            window.location.href = '/';
        }
    },

    // Validate date range
    validateDateRange: function (input) {
        const form = input.closest('form');
        if (!form) return;

        const startDateInput = form.querySelector('input[name="startDate"]');
        const endDateInput = form.querySelector('input[name="endDate"]');

        if (startDateInput && endDateInput && startDateInput.value && endDateInput.value) {
            const startDate = new Date(startDateInput.value);
            const endDate = new Date(endDateInput.value);

            if (startDate > endDate) {
                endDateInput.setCustomValidity('End date must be after start date');
                endDateInput.classList.add('is-invalid');

                // Show custom error message
                let feedback = endDateInput.parentNode.querySelector('.invalid-feedback');
                if (!feedback) {
                    feedback = document.createElement('div');
                    feedback.className = 'invalid-feedback';
                    endDateInput.parentNode.appendChild(feedback);
                }
                feedback.textContent = 'End date must be after start date';
            } else {
                endDateInput.setCustomValidity('');
                endDateInput.classList.remove('is-invalid');

                const feedback = endDateInput.parentNode.querySelector('.invalid-feedback');
                if (feedback) {
                    feedback.remove();
                }
            }
        }
    },

    // Set loading state for buttons
    setLoadingState: function (button, loading) {
        if (loading) {
            button.disabled = true;
            const originalText = button.innerHTML;
            button.dataset.originalText = originalText;
            button.innerHTML = `
                <span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
                Loading...
            `;
        } else {
            button.disabled = false;
            if (button.dataset.originalText) {
                button.innerHTML = button.dataset.originalText;
            }
        }
    },

    // Format currency
    formatCurrency: function (amount) {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD'
        }).format(amount);
    },

    // Format date
    formatDate: function (dateString) {
        const date = new Date(dateString);
        return date.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    },

    // Show toast notification
    showToast: function (message, type = 'info') {
        const toastContainer = document.querySelector('.toast-container') || this.createToastContainer();

        const toast = document.createElement('div');
        toast.className = `toast align-items-center text-white bg-${type} border-0`;
        toast.setAttribute('role', 'alert');
        toast.innerHTML = `
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        `;

        toastContainer.appendChild(toast);
        const bsToast = new bootstrap.Toast(toast);
        bsToast.show();

        // Remove toast after hiding
        toast.addEventListener('hidden.bs.toast', function () {
            toastContainer.removeChild(toast);
        });
    },

    // Create toast container if it doesn't exist
    createToastContainer: function () {
        const container = document.createElement('div');
        container.className = 'toast-container position-fixed bottom-0 end-0 p-3';
        document.body.appendChild(container);
        return container;
    },

    // Search helper functions
    hasActiveFilters: function () {
        const searchForm = document.querySelector('.search-form form');
        if (!searchForm) return false;

        const inputs = searchForm.querySelectorAll('input[type="text"], input[type="date"], input[type="number"]');
        return Array.from(inputs).some(input => input.value.trim() !== '');
    },

    // Get search summary text
    getSearchSummary: function () {
        const searchForm = document.querySelector('.search-form form');
        if (!searchForm) return '';

        const filters = [];
        const destination = searchForm.querySelector('input[name="destination"]')?.value;
        const startDate = searchForm.querySelector('input[name="startDate"]')?.value;
        const endDate = searchForm.querySelector('input[name="endDate"]')?.value;
        const minCost = searchForm.querySelector('input[name="minCost"]')?.value;
        const maxCost = searchForm.querySelector('input[name="maxCost"]')?.value;
        const minDuration = searchForm.querySelector('input[name="minDuration"]')?.value;
        const maxDuration = searchForm.querySelector('input[name="maxDuration"]')?.value;

        if (destination) filters.push(`destination: "${destination}"`);
        if (startDate && endDate) filters.push(`dates: ${startDate} to ${endDate}`);
        else if (startDate) filters.push(`from: ${startDate}`);
        else if (endDate) filters.push(`until: ${endDate}`);
        if (minCost && maxCost) filters.push(`cost: $${minCost} - $${maxCost}`);
        else if (minCost) filters.push(`cost: $${minCost}+`);
        else if (maxCost) filters.push(`cost: up to $${maxCost}`);
        if (minDuration && maxDuration) filters.push(`duration: ${minDuration}-${maxDuration} days`);
        else if (minDuration) filters.push(`duration: ${minDuration}+ days`);
        else if (maxDuration) filters.push(`duration: up to ${maxDuration} days`);

        return filters.length > 0 ? `Filtered by: ${filters.join(', ')}` : '';
    },

    // Highlight search terms in results
    highlightSearchTerms: function () {
        const searchTerm = document.querySelector('input[name="destination"]')?.value;
        if (!searchTerm) return;

        const destinations = document.querySelectorAll('.trip-destination');
        destinations.forEach(dest => {
            const text = dest.textContent;
            const regex = new RegExp(`(${searchTerm})`, 'gi');
            const highlighted = text.replace(regex, '<mark>$1</mark>');
            dest.innerHTML = highlighted;
        });
    },

    // Secure AJAX request with CSRF token
    secureAjax: function (options) {
        const defaultOptions = {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            }
        };

        // Add CSRF token to headers if available
        if (this.csrfToken && this.csrfHeader) {
            defaultOptions.headers[this.csrfHeader] = this.csrfToken;
        }

        // Merge options
        const finalOptions = Object.assign({}, defaultOptions, options);
        if (options.headers) {
            finalOptions.headers = Object.assign({}, defaultOptions.headers, options.headers);
        }

        return fetch(finalOptions.url, finalOptions);
    }
};

// Initialize the application when DOM is loaded
document.addEventListener('DOMContentLoaded', function () {
    TripEase.init();
});

// Export for global access
window.TripEase = TripEase;
// E
nhanced Responsive and Accessibility Features
TripEase.responsive = {

    // Initialize responsive features
    init: function () {
        this.setupResponsiveNavigation();
        this.setupResponsiveTables();
        this.setupTouchEnhancements();
        this.setupAccessibilityFeatures();
        this.setupResponsiveModals();
        console.log('Responsive features initialized');
    },

    // Enhanced navigation for mobile
    setupResponsiveNavigation: function () {
        const navbar = document.querySelector('.navbar');
        const navbarToggler = document.querySelector('.navbar-toggler');
        const navbarCollapse = document.querySelector('.navbar-collapse');

        if (navbarToggler && navbarCollapse) {
            // Close mobile menu when clicking outside
            document.addEventListener('click', function (e) {
                if (!navbar.contains(e.target) && navbarCollapse.classList.contains('show')) {
                    const bsCollapse = new bootstrap.Collapse(navbarCollapse, {
                        toggle: false
                    });
                    bsCollapse.hide();
                }
            });

            // Close mobile menu when clicking on nav links
            const navLinks = navbarCollapse.querySelectorAll('.nav-link');
            navLinks.forEach(link => {
                link.addEventListener('click', function () {
                    if (window.innerWidth < 992) {
                        const bsCollapse = new bootstrap.Collapse(navbarCollapse, {
                            toggle: false
                        });
                        bsCollapse.hide();
                    }
                });
            });
        }
    },

    // Make tables more responsive
    setupResponsiveTables: function () {
        const tables = document.querySelectorAll('.table-responsive table');

        tables.forEach(table => {
            // Add mobile-friendly data attributes
            const headers = table.querySelectorAll('thead th');
            const rows = table.querySelectorAll('tbody tr');

            rows.forEach(row => {
                const cells = row.querySelectorAll('td');
                cells.forEach((cell, index) => {
                    if (headers[index]) {
                        cell.setAttribute('data-label', headers[index].textContent.trim());
                    }
                });
            });

            // Add horizontal scroll indicator for mobile
            if (window.innerWidth <= 768) {
                const container = table.closest('.table-responsive');
                if (container) {
                    container.addEventListener('scroll', function () {
                        const scrollLeft = this.scrollLeft;
                        const scrollWidth = this.scrollWidth;
                        const clientWidth = this.clientWidth;

                        // Add visual indicators for scrollable content
                        if (scrollLeft > 0) {
                            this.classList.add('scrolled-left');
                        } else {
                            this.classList.remove('scrolled-left');
                        }

                        if (scrollLeft < scrollWidth - clientWidth - 1) {
                            this.classList.add('scrollable-right');
                        } else {
                            this.classList.remove('scrollable-right');
                        }
                    });
                }
            }
        });
    },

    // Enhanced touch interactions
    setupTouchEnhancements: function () {
        // Add touch feedback to interactive elements
        const interactiveElements = document.querySelectorAll('.btn, .card, .nav-link');

        interactiveElements.forEach(element => {
            element.addEventListener('touchstart', function () {
                this.classList.add('touch-active');
            });

            element.addEventListener('touchend', function () {
                setTimeout(() => {
                    this.classList.remove('touch-active');
                }, 150);
            });
        });

        // Improve form interactions on touch devices
        const formControls = document.querySelectorAll('.form-control, .form-select');
        formControls.forEach(control => {
            // Prevent zoom on iOS when focusing inputs
            if (/iPad|iPhone|iPod/.test(navigator.userAgent)) {
                control.addEventListener('focus', function () {
                    this.style.fontSize = '16px';
                });

                control.addEventListener('blur', function () {
                    this.style.fontSize = '';
                });
            }
        });
    },

    // Accessibility enhancements
    setupAccessibilityFeatures: function () {
        // Add skip to content link
        this.addSkipToContentLink();

        // Enhance keyboard navigation
        this.enhanceKeyboardNavigation();

        // Add ARIA labels and descriptions
        this.enhanceAriaLabels();

        // Improve focus management
        this.improveFocusManagement();
    },

    // Add skip to content link for screen readers
    addSkipToContentLink: function () {
        const skipLink = document.createElement('a');
        skipLink.href = '#main-content';
        skipLink.className = 'skip-link';
        skipLink.textContent = 'Skip to main content';

        document.body.insertBefore(skipLink, document.body.firstChild);

        // Add main content ID if it doesn't exist
        const mainContent = document.querySelector('main') || document.querySelector('.container').parentElement;
        if (mainContent && !mainContent.id) {
            mainContent.id = 'main-content';
        }
    },

    // Enhanced keyboard navigation
    enhanceKeyboardNavigation: function () {
        // Add keyboard support for custom interactive elements
        const customButtons = document.querySelectorAll('[role="button"]:not(button)');

        customButtons.forEach(button => {
            button.addEventListener('keydown', function (e) {
                if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    this.click();
                }
            });
        });

        // Improve table keyboard navigation
        const tables = document.querySelectorAll('table');
        tables.forEach(table => {
            const rows = table.querySelectorAll('tbody tr');
            rows.forEach((row, index) => {
                row.setAttribute('tabindex', '0');
                row.addEventListener('keydown', function (e) {
                    if (e.key === 'ArrowDown' && rows[index + 1]) {
                        rows[index + 1].focus();
                    } else if (e.key === 'ArrowUp' && rows[index - 1]) {
                        rows[index - 1].focus();
                    }
                });
            });
        });
    },

    // Enhance ARIA labels and descriptions
    enhanceAriaLabels: function () {
        // Add ARIA labels to form controls without labels
        const formControls = document.querySelectorAll('.form-control, .form-select');
        formControls.forEach(control => {
            if (!control.getAttribute('aria-label') && !control.getAttribute('aria-labelledby')) {
                const label = control.closest('.form-group, .mb-3')?.querySelector('label');
                if (label) {
                    const labelId = 'label-' + Math.random().toString(36).substr(2, 9);
                    label.id = labelId;
                    control.setAttribute('aria-labelledby', labelId);
                }
            }
        });

        // Add ARIA descriptions to validation messages
        const invalidFeedbacks = document.querySelectorAll('.invalid-feedback');
        invalidFeedbacks.forEach(feedback => {
            const control = feedback.previousElementSibling;
            if (control && control.classList.contains('form-control')) {
                const descId = 'desc-' + Math.random().toString(36).substr(2, 9);
                feedback.id = descId;
                control.setAttribute('aria-describedby', descId);
            }
        });

        // Add ARIA labels to action buttons
        const actionButtons = document.querySelectorAll('.action-buttons .btn');
        actionButtons.forEach(button => {
            if (!button.getAttribute('aria-label')) {
                const icon = button.querySelector('i');
                const text = button.textContent.trim();
                if (icon && !text) {
                    // Button has only icon, add descriptive label
                    if (icon.classList.contains('bi-pencil-fill')) {
                        button.setAttribute('aria-label', 'Edit trip');
                    } else if (icon.classList.contains('bi-trash-fill')) {
                        button.setAttribute('aria-label', 'Delete trip');
                    }
                }
            }
        });
    },

    // Improve focus management
    improveFocusManagement: function () {
        // Trap focus in modals
        const modals = document.querySelectorAll('.modal');
        modals.forEach(modal => {
            modal.addEventListener('shown.bs.modal', function () {
                const focusableElements = this.querySelectorAll(
                    'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
                );
                if (focusableElements.length > 0) {
                    focusableElements[0].focus();
                }
            });
        });

        // Manage focus for dynamic content
        const observer = new MutationObserver(function (mutations) {
            mutations.forEach(function (mutation) {
                if (mutation.type === 'childList') {
                    mutation.addedNodes.forEach(function (node) {
                        if (node.nodeType === 1) { // Element node
                            const focusableElement = node.querySelector('button, [href], input, select, textarea');
                            if (focusableElement && node.classList.contains('alert')) {
                                // Focus on new alert messages for screen readers
                                focusableElement.focus();
                            }
                        }
                    });
                }
            });
        });

        observer.observe(document.body, {
            childList: true,
            subtree: true
        });
    },

    // Enhanced modal behavior for mobile
    setupResponsiveModals: function () {
        const modals = document.querySelectorAll('.modal');

        modals.forEach(modal => {
            // Adjust modal size based on screen size
            modal.addEventListener('show.bs.modal', function () {
                if (window.innerWidth <= 576) {
                    const modalDialog = this.querySelector('.modal-dialog');
                    modalDialog.classList.add('modal-fullscreen-sm-down');
                }
            });

            // Improve touch scrolling in modals
            const modalBody = modal.querySelector('.modal-body');
            if (modalBody) {
                modalBody.style.webkitOverflowScrolling = 'touch';
            }
        });
    },

    // Responsive image handling
    setupResponsiveImages: function () {
        const images = document.querySelectorAll('img');

        images.forEach(img => {
            // Add loading="lazy" for performance
            if (!img.hasAttribute('loading')) {
                img.setAttribute('loading', 'lazy');
            }

            // Add responsive classes if not present
            if (!img.classList.contains('img-fluid')) {
                img.classList.add('img-fluid');
            }
        });
    },

    // Handle orientation changes
    handleOrientationChange: function () {
        window.addEventListener('orientationchange', function () {
            // Recalculate layouts after orientation change
            setTimeout(() => {
                // Trigger resize event to recalculate chart sizes
                window.dispatchEvent(new Event('resize'));

                // Refresh any responsive components
                TripEase.responsive.refreshResponsiveComponents();
            }, 100);
        });
    },

    // Refresh responsive components
    refreshResponsiveComponents: function () {
        // Refresh charts if they exist
        if (window.Chart) {
            Chart.helpers.each(Chart.instances, function (instance) {
                instance.resize();
            });
        }

        // Refresh any other responsive components
        const responsiveElements = document.querySelectorAll('[data-responsive]');
        responsiveElements.forEach(element => {
            // Trigger custom refresh event
            element.dispatchEvent(new CustomEvent('responsive-refresh'));
        });
    }
};

// Initialize responsive features when DOM is loaded
document.addEventListener('DOMContentLoaded', function () {
    TripEase.responsive.init();
    TripEase.responsive.handleOrientationChange();
});

// Handle window resize events
window.addEventListener('resize', function () {
    clearTimeout(this.resizeTimeout);
    this.resizeTimeout = setTimeout(() => {
        TripEase.responsive.refreshResponsiveComponents();
    }, 250);
});

// Add CSS classes for touch devices
if ('ontouchstart' in window || navigator.maxTouchPoints > 0) {
    document.documentElement.classList.add('touch-device');
} else {
    document.documentElement.classList.add('no-touch');
}

// Add CSS class for reduced motion preference
if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    document.documentElement.classList.add('reduced-motion');
}