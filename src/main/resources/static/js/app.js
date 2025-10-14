/**
 * TripEase Application JavaScript
 * Handles client-side interactions and enhancements
 */

// Application namespace
const TripEase = {

    // Initialize the application
    init: function () {
        this.setupEventListeners();
        this.initializeComponents();
        this.setupFormValidation();
        console.log('TripEase application initialized');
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
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]');
        if (csrfToken && csrfHeader) {
            const csrfInput = document.createElement('input');
            csrfInput.type = 'hidden';
            csrfInput.name = '_token';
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
                if (input.type === 'text' || input.type === 'date') {
                    input.value = '';
                } else if (input.type === 'select-one') {
                    input.selectedIndex = 0;
                }
            });
            searchForm.submit();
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
    }
};

// Initialize the application when DOM is loaded
document.addEventListener('DOMContentLoaded', function () {
    TripEase.init();
});

// Export for global access
window.TripEase = TripEase;