document.addEventListener('DOMContentLoaded', function() {
    // Init tooltips
    var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
    
    // Init dropdowns
    var dropdownElementList = [].slice.call(document.querySelectorAll('.dropdown-toggle'));
    var dropdownList = dropdownElementList.map(function (dropdownToggleEl) {
        return new bootstrap.Dropdown(dropdownToggleEl);
    });
    
    // Dashboard charts
    initDashboardCharts();
    
    // Import/Export functionality
    initExportImportButtons();
    
    // Confirmation modals
    initConfirmationModals();
});

// Init dashboard charts
function initDashboardCharts() {
    // Check if we're on the dashboard page with charts
    if (document.getElementById('marchesChart')) {
        initMarchesChart();
    }
    
    if (document.getElementById('activitesChart')) {
        initActivitesChart();
    }
    
    if (document.getElementById('decaissementsChart')) {
        initDecaissementsChart();
    }
}

// Initialize Marchés pie chart
function initMarchesChart() {
    const ctx = document.getElementById('marchesChart').getContext('2d');
    
    // Get data from data attributes or use default values
    const el = document.getElementById('marchesChart');
    const travaux = parseInt(el.dataset.travaux) || 0;
    const fournitures = parseInt(el.dataset.fournitures) || 0;
    const consultances = parseInt(el.dataset.consultances) || 0;
    
    const marchesChart = new Chart(ctx, {
        type: 'pie',
        data: {
            labels: ['Travaux', 'Fournitures', 'Consultances'],
            datasets: [{
                data: [travaux, fournitures, consultances],
                backgroundColor: [
                    '#3B82F6', // blue
                    '#10B981', // green
                    '#F59E0B'  // amber
                ],
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'bottom'
                },
                title: {
                    display: true,
                    text: 'Répartition des marchés'
                }
            }
        }
    });
}

// Initialize Activités bar chart
function initActivitesChart() {
    const ctx = document.getElementById('activitesChart').getContext('2d');
    
    // This would typically be populated with actual data from the server
    const activitesChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'],
            datasets: [{
                label: 'Activités',
                data: [12, 19, 3, 5, 2, 3, 7, 8, 9, 10, 11, 5],
                backgroundColor: '#60A5FA'
            }, {
                label: 'Formations',
                data: [5, 10, 2, 3, 1, 2, 4, 6, 5, 4, 7, 3],
                backgroundColor: '#34D399'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'bottom'
                },
                title: {
                    display: true,
                    text: 'Activités par mois'
                }
            }
        }
    });
}

// Initialize Décaissements line chart
function initDecaissementsChart() {
    const ctx = document.getElementById('decaissementsChart').getContext('2d');
    
    const decaissementsChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'],
            datasets: [{
                label: 'Décaissements',
                data: [500000, 700000, 300000, 450000, 200000, 600000, 800000, 900000, 750000, 650000, 400000, 500000],
                borderColor: '#EF4444',
                backgroundColor: 'rgba(239, 68, 68, 0.1)',
                tension: 0.4,
                fill: true
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'bottom'
                },
                title: {
                    display: true,
                    text: 'Décaissements par mois (XOF)'
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return value.toLocaleString() + ' XOF';
                        }
                    }
                }
            }
        }
    });
}

// Initialize export/import buttons
function initExportImportButtons() {
    // Export buttons
    const exportButtons = document.querySelectorAll('.btn-export');
    exportButtons.forEach(btn => {
        btn.addEventListener('click', function(e) {
            const format = this.dataset.format;
            const url = this.dataset.url;
            
            // Redirect to export URL
            window.location.href = url + '?format=' + format;
        });
    });
    
    // Import form submission
    const importForm = document.getElementById('importForm');
    if (importForm) {
        importForm.addEventListener('submit', function(e) {
            const fileInput = document.getElementById('importFile');
            if (!fileInput.files.length) {
                e.preventDefault();
                alert('Veuillez sélectionner un fichier à importer.');
            }
        });
    }
}

// Initialize confirmation modals
function initConfirmationModals() {
    const confirmationModal = document.getElementById('confirmationModal');
    if (confirmationModal) {
        const modal = new bootstrap.Modal(confirmationModal);
        
        document.querySelectorAll('[data-confirm]').forEach(btn => {
            btn.addEventListener('click', function(e) {
                e.preventDefault();
                const targetUrl = this.getAttribute('href');
                const message = this.dataset.confirm || 'Êtes-vous sûr de vouloir effectuer cette action?';
                
                document.getElementById('confirmMessage').textContent = message;
                document.getElementById('confirmAction').setAttribute('href', targetUrl);
                
                modal.show();
            });
        });
    }
}
