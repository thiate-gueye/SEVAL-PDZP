 /* DONNEES SECTEURS  */
const dashboardData = {
    secteurs: [
        {
            code: "MCH",
            nom: "Marchés Ruraux",
            prevu: 15,
            realise: 10
        },
        {
            code: "BG",
            nom: "Bergerie",
            prevu: 12,
            realise: 8
        },
        {
            code: "PL",
            nom: "Poulailler",
            prevu: 10,
            realise: 7
        },
        {
            code: "MS",
            nom: "Magasin de Stockage",
            prevu: 8,
            realise: 5
        },
        {
            code: "PV",
            nom: "Parc de Vaccination",
            prevu: 14,
            realise: 11
        },
        {
            code: "CSMLD",
            nom: "Centre Mécanisation Lourde",
            prevu: 6,
            realise: 3
        },
        {
            code: "CSMLG",
            nom: "Centre Mécanisation Légère",
            prevu: 9,
            realise: 6
        }
    ]
};

/* INITIALISATION */
$(document).ready(function () {
    initDashboard();
});

function observeSection(sectionId, callback, options = {}) {
    const section = document.getElementById(sectionId);
    if (!section) {
        console.warn("Section #" + sectionId + " introuvable.");
        return;
    }
    const observer = new IntersectionObserver(function(entries, observer) {
        entries.forEach(function(entry) {
            if (entry.isIntersecting) {
                callback();
                observer.unobserve(entry.target);
            }
        });
    }, {
        threshold: options.threshold || 0.50
    });
    observer.observe(section);
}

function initDashboard() {
    /* INITIALISATIONS IMMÉDIATES  */
    initFilters();

    /* SITUATION FINANCIERE  */
    observeSection(
        "financialSection",
        function () {
            initCounters("#financialSection .counter");
        }
    );

    /* PERFORMANCE PAR COMPOSANTE  */
    observeSection(
        "perfCompoSection",
        function () {
            initCounters("#perfCompoSection .counter");
        }
    );

    /* SUIVI PHYSIQUE, TECHNIQUE ET FINANCIER  */
    observeSection(
        "executionEvolutionSection",
        function () {
            initExecutionEvolutionChart();
            initCounters("#executionEvolutionSection .counter");
        }
    );

    /* DECAISSEMENT PAR BAILLEUR ET REPARTITION MARCHE  */
    observeSection(
        "decMarcheSection",
        function () {
            initDecaissementBarChart();
            initMarchesPieChart();
            initCounters("#decMarcheSection .counter");
        }
    );

    /* SECTEURS D'INTERVENTION  */
    observeSection(
        "secteursSection",
        function () {
            renderSecteurs();
             initCounters("#secteursSection .counter");
        }
    );

    /* FIRST GROUPE D'INDICATEUR   */
    observeSection(
        "firstGroupIndSection",
        function () {
            initCounters("#firstGroupIndSection .counter");
        }
    );

    /* ISE-CVA ET CGE  */
    observeSection(
        "iseCvaCgeSection",
        function () {
            initCgeHorizontalBarChart();
            initIseCvaPieChart();
            initCounters("#iseCvaCgeSection .counter");
        }
    );

    /* SECOND GROUPE D'INDICATEUR  */
    observeSection(
        "secondGroupIndSection",
        function () {
            initRenforcementCapacite();
             initCounters("#secondGroupIndSection .counter");
        }
    );

    /* PERFORMANCE ENVIRONNEMENTAL  */
    observeSection(
        "perfEnvSection",
        function () {
            initCounters("#perfEnvSection .counter");
        }
    );
}

/* INITIALISATION DES VARIABLES  */
let decaissementBarChart = null;
let iseCvaPieChart = null;
let marchesPieChart = null;
let executionEvolutionChart = null;
let cgeHorizontalBarChart = null;


/* DECAISSEMENT PAR BAILLEUR  */
function initDecaissementBarChart() {
    const canvas = document.getElementById("decaissementBarChart");
    if (!canvas) {
        console.warn("Canvas #decaissementBarChart introuvable.");
        return;
    }

    if (decaissementBarChart) {
        decaissementBarChart.destroy();
    }

    /* DONNÉES  */
    const fad = 94.7;
    const ofid = 95.17;
    const etat = 68;
    const ct = 43;

    const couleurBailleur = "#007bff";
    const couleurContrepartie = "#fd7e14";
    const valeurs = [ fad, ofid, etat, ct ];
    const couleurs = [ couleurBailleur, couleurBailleur, couleurContrepartie, couleurContrepartie ];

    decaissementBarChart = new Chart(canvas, {
        type: "bar",
        data: {
            labels: [ "FAD", "OFID", "ÉTAT",  "CT" ],
            datasets: [
                {
                    data: [ 0, 0, 0, 0 ],
                    backgroundColor: couleurs,
                    borderColor: couleurs,
                    borderWidth: 0,
                    borderRadius: 6,
                    borderSkipped: false,
                    barThickness: 42,
                    grouped: false
                }
            ]
        },

        options: {
            responsive: true,
            maintainAspectRatio: false,
            categoryPercentage: 0.7,
            barPercentage: 0.9,
            animation: false,
            plugins: {
                 legend: {
                    display: true,
                    position: "top",
                    align: "center",
                    labels: {
                        usePointStyle: true,
                        pointStyle: "rectRounded",
                        boxWidth: 18,
                        boxHeight: 10,
                        padding: 16,
                        color: "#172033",
                        font: {
                            size: 12,
                            weight: "600"
                        },

                        generateLabels: function(chart) {
                            return [
                                {
                                    text: "Bailleurs",
                                    fillStyle:
                                        couleurBailleur,
                                    strokeStyle:
                                        couleurBailleur,
                                    lineWidth: 0,
                                    hidden: false,
                                    index: 0
                                },

                                {
                                    text: "Contreparties",
                                    fillStyle:
                                        couleurContrepartie,
                                    strokeStyle:
                                        couleurContrepartie,
                                    lineWidth: 0,
                                    hidden: false,
                                    index: 1
                                }
                            ];
                        }
                    }
                },

                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const valeur = valeurs[context.dataIndex];
                            const categorie = context.dataIndex < 2 ? "Bailleur"  : "Contrepartie";

                            return (categorie + " — " + context.label + " : " +
                                valeur.toLocaleString("fr-FR",
                                    { maximumFractionDigits: 2 }
                                ) + " %");
                        }
                    }
                }
            },

            scales: {
                y: {
                    beginAtZero: true,
                    max: 100,

                    ticks: {
                        callback: function(value) {
                            return value + " %";
                        },
                        color: "#6c757d",
                        font: {
                            size: 11
                        }
                    },

                    grid: {
                        color: "#edf0f3"
                    }
                },

                x: {
                    offset: true,
                    ticks: {
                        color: "#172033",
                        font: {
                            size: 12,
                            weight: "600"
                        },
                        align: "center"
                    },

                    grid: {
                        display: false
                    }
                }
            }
        }
    });

    const duree = 1500;
    const debut = performance.now();

    function animationMontante(tempsActuel) {
        const progression = Math.min((tempsActuel - debut) / duree, 1);
        const easing = 1 - Math.pow(1 - progression, 3);

        decaissementBarChart.data.datasets[0].data = [
        fad * easing, ofid * easing, etat * easing, ct * easing
        ];

        decaissementBarChart.update("none");
        if (progression < 1) {
            requestAnimationFrame(animationMontante);
        }
    }
    requestAnimationFrame(animationMontante);
}

/* SUIVI PHYSIQUE, TECHNIQUE, FINANCIER  */
function initExecutionEvolutionChart() {
    const canvas = document.getElementById("executionEvolutionChart");
    if (!canvas) {
        console.warn("Canvas #executionEvolutionChart introuvable.");
        return;
    }

    if (executionEvolutionChart) {
        executionEvolutionChart.destroy();
        executionEvolutionChart = null;
    }

    const couleurPhysique = "#fd7e14";
    const couleurTechnique = "#007bff";
    const couleurFinancier = "#14d967";
    const mois = [ "Jan", "Fév", "Mar", "Avr",  "Mai",  "Juin", "Juil", "Août", "Sep", "Oct", "Nov", "Déc" ];

    const tauxPhysique = [ 8, 16, 23, 31, 39, 47, 55, 62, 68, 74, 81, 88 ];
    const tauxTechnique = [ 6, 14, 25, 30, 42, 45, 57, 60, 71, 73, 83, 90 ];
    const tauxFinancier = [ 10, 12, 20, 28, 37, 53, 50, 68, 66, 78, 80, 95 ];

    executionEvolutionChart = new Chart(canvas, {
        type: "line",
        data: {
            labels: mois,
            datasets: [
                 /* PHYSIQUE */
                {
                    label: "Taux d'exécution physique",
                    data: new Array(12).fill(null),
                    borderColor: couleurPhysique,
                    backgroundColor: couleurPhysique,
                    borderWidth: 3,
                    pointBackgroundColor: couleurPhysique,
                    pointBorderColor: "#ffffff",
                    pointBorderWidth: 2,
                    pointRadius: 4,
                    pointHoverRadius: 7,
                    tension: 0.35,
                    fill: false
                },

                /* TECHNIQUE */
                {
                    label: "Taux d'exécution technique",
                    data: new Array(12).fill(null),
                    borderColor: couleurTechnique,
                    backgroundColor: couleurTechnique,
                    borderWidth: 3,
                    pointBackgroundColor: couleurTechnique,
                    pointBorderColor: "#ffffff",
                    pointBorderWidth: 2,
                    pointRadius: 4,
                    pointHoverRadius: 7,
                    tension: 0.35,
                    fill: false
                },

                 /* FINANCIER */
                {
                    label: "Taux d'exécution financier",
                    data: new Array(12).fill(null),
                    borderColor: couleurFinancier,
                    backgroundColor: couleurFinancier,
                    borderWidth: 3,
                    pointBackgroundColor: couleurFinancier,
                    pointBorderColor: "#ffffff",
                    pointBorderWidth: 2,
                    pointRadius: 4,
                    pointHoverRadius: 7,
                    tension: 0.35,
                    fill: false
                }
            ]
        },

        options: {
            responsive: true,
            maintainAspectRatio: false,

            interaction: {
                mode: "index",
                intersect: false
            },
            animation: false,

            plugins: {
                legend: {
                    display: true,
                    position: "top",
                    align: "center",
                    labels: {
                        usePointStyle: true,
                        pointStyle: "circle",
                        boxWidth: 10,
                        boxHeight: 10,
                        padding: 24,
                        color: "#172033",
                        font: {
                            size: 12,
                            weight: "600"
                        }
                    }
                },

                tooltip: {
                    enabled: true,
                    backgroundColor: "rgba(23, 32, 51, 0.95)",
                    titleColor: "#ffffff",
                    bodyColor: "#ffffff",
                    padding: 12,
                    cornerRadius: 6,
                    displayColors: true,
                    callbacks: {
                        label: function(context) {
                            if (context.raw === null) {
                                return null;
                            }
                            return (context.dataset.label + " : " + Number(context.raw).toLocaleString("fr-FR") + " %");
                        }
                    }
                }
            },

            scales: {
                y: {
                    beginAtZero: true,
                    max: 100,
                    ticks: {
                        stepSize: 10,
                        callback: function(value) {
                            return value + " %";
                        },
                        color: "#6c757d",
                        font: {
                            size: 11
                        }
                    },
                    grid: {
                        color: "#edf0f3",
                        drawBorder: false
                    },
                    title: {
                        display: true,
                        text: "Taux d'exécution (%)",
                        color: "#6c757d",
                        font: {
                            size: 12,
                            weight: "600"
                        }
                    }
                },
                x: {
                    ticks: {
                        color: "#172033",
                        font: {
                            size: 11,
                            weight: "600"
                        }
                    },
                    grid: {
                        display: false
                    },
                    title: {
                        display: true,
                        text: "Mois",
                        color: "#6c757d",
                        font: {
                            size: 12,
                            weight: "600"
                        }
                    }
                }
            }
        }
    });

    const duree = 3000;
    const debut = performance.now();

    function animerCourbes(tempsActuel) {
        const progression = Math.min((tempsActuel - debut) / duree, 1);
        const easing = 1 - Math.pow(1 - progression, 2);
        const nombrePoints = Math.floor(easing * mois.length);

        const physiqueAnime = tauxPhysique.map(
            function(valeur, index) {
                return index < nombrePoints ? valeur : null;
            }
        );

        const techniqueAnime = tauxTechnique.map(
            function(valeur, index) {
                return index < nombrePoints ? valeur  : null;
            }
        );

        const financierAnime = tauxFinancier.map(
            function(valeur, index) {
                return index < nombrePoints ? valeur : null;
            }
        );

        executionEvolutionChart.data.datasets[0].data = physiqueAnime;
        executionEvolutionChart.data.datasets[1].data = techniqueAnime;
        executionEvolutionChart.data.datasets[2].data = financierAnime;
        executionEvolutionChart.update("none");
        if (progression < 1) {
            requestAnimationFrame(animerCourbes);
        }
    }
    requestAnimationFrame(animerCourbes);
}

/* COMITE DE GESTION ET D'ENTRETIEN (CGE) */
function initCgeHorizontalBarChart() {
    const canvas = document.getElementById("cgeHorizontalBarChart");
    if (!canvas) {
        console.warn("Canvas #cgeHorizontalBarChart introuvable.");
        return;
    }

    if (cgeHorizontalBarChart) {
        cgeHorizontalBarChart.destroy();
        cgeHorizontalBarChart = null;
    }

    const couleurCge = "#007bff";
    // Pistes, Infrastructures, Équipements
    const valeursCge = [ 33,   67,   47  ];
    const categories = [ "Pistes", "Infrastructures", "Équipements" ];

    cgeHorizontalBarChart = new Chart(canvas, {
        type: "bar",
        data: {
            labels: categories,
            datasets: [
                {
                    label: "Nombre de CGE",
                    data: [ 0, 0, 0 ],
                    backgroundColor: couleurCge,
                    borderColor: couleurCge,
                    borderWidth: 0,
                    borderRadius: 6,
                    borderSkipped: false,
                    barThickness: 46,
                    maxBarThickness: 46
                }
            ]
        },

        options: {
            indexAxis: "y",
            responsive: true,
            maintainAspectRatio: false,
            animation: false,
            interaction: {
                mode: "nearest",
                intersect: true
            },

            plugins: {
                legend: {
                    display: false
                },

                tooltip: {
                    enabled: true,
                    backgroundColor: "rgba(23, 32, 51, 0.95)",
                    titleColor: "#ffffff",
                    bodyColor: "#ffffff",
                    padding: 12,
                    cornerRadius: 6,
                    displayColors: false,
                    callbacks: {
                        label: function(context) {
                            return (context.raw.toLocaleString("fr-FR") +" CGE");
                        }
                    }
                }
            },

            scales: {
                x: {
                    beginAtZero: true,
                    max: 100,
                    ticks: {
                        stepSize: 10,
                        precision: 0,
                        color: "#6c757d",
                        font: {
                            size: 11,
                            weight: "500"
                        }
                    },

                    grid: {
                        color: "#edf0f3",
                        drawBorder: false
                    },

                    border: {
                        color: "#dfe3e8"
                    },

                    title: {
                        display: true,
                        text: "Nombre de CGE",
                        color: "#6c757d",
                        font: {
                            size: 12,
                            weight: "600"
                        }
                    }
                },

                y: {
                    ticks: {
                        color: "#172033",
                        font: {
                            size: 12,
                            weight: "600"
                        },
                        padding: 10
                    },

                    grid: {
                        display: false
                    },

                    border: {
                        display: false
                    }
                }
            }
        }
    });

    const dureeAnimation = 1400;
    const debutAnimation = performance.now();

    function animerBarres(tempsActuel) {
        const progression = Math.min((tempsActuel - debutAnimation) / dureeAnimation, 1);
        const easing = 1 - Math.pow(1 - progression, 3);
        const valeursAnimees = valeursCge.map(
            function(valeur) {
                return valeur * easing;
            }
        );

        cgeHorizontalBarChart.data.datasets[0].data = valeursAnimees;

        cgeHorizontalBarChart.update("none");
        if (progression < 1) {
            requestAnimationFrame(animerBarres);
        }
    }
    requestAnimationFrame(animerBarres);
}

/* REPARTITION DES MARCHES PAR CATEGORIE  */
function initMarchesPieChart() {
    const canvas = document.getElementById("marchesPieChart");
    if (!canvas) {
        console.warn("Canvas #marchesPieChart introuvable.");
        return;
    }
    if (marchesPieChart) { marchesPieChart.destroy(); }

    const travaux = 180;
    const fournitures = 95;
    const consultances = 72;
    const total = travaux + fournitures + consultances;

    if (total === 0) {
        console.warn("Impossible d'afficher la répartition des marchés : le total est égal à zéro.");
        return;
    }

    const couleurTravaux = "#fd7e14";
    const couleurFournitures = "#007bff";
    const couleurConsultances = "#14d967";

    marchesPieChart = new Chart(canvas, {
        type: "doughnut",
        data: {
            labels: [ "TRAVAUX", "FOURNITURES",  "CONSULTANCES" ],
            datasets: [
                {
                    data: [ travaux, fournitures, consultances ],
                    backgroundColor: [
                        couleurTravaux,
                        couleurFournitures,
                        couleurConsultances
                    ],
                    borderColor: "#ffffff",
                    borderWidth: 3,
                    hoverOffset: 10
                }
            ]
        },

        options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: "58%",
            animation: {
                animateRotate: true,
                animateScale: true,
                duration: 1000
            },

            plugins: {
                legend: {
                    position: "bottom",
                    labels: {
                        usePointStyle: true,
                        pointStyle: "circle",
                        padding: 18,
                        color: "#172033",
                        font: {
                            size: 12,
                            weight: "600"
                        }
                    }
                },

                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const value = context.raw;
                            const percentage = ((value / total) * 100).toFixed(1);
                            return (context.label + " : " + value.toLocaleString("fr-FR") + " (" + percentage + " %)");
                        }
                    }
                }
            }
        },

        plugins: [
            {
                id: "marchesCenterText",
                beforeDraw(chart) {
                    const { ctx, chartArea } = chart;
                    if (!chartArea) { return; }

                    const centerX = (chartArea.left + chartArea.right) / 2;
                    const centerY = (chartArea.top + chartArea.bottom) / 2;
                    ctx.save();
                    ctx.restore();
                }
            }
        ]
    });
}

/* REPARTITION DES ISE-CVA PAR CATEGORIE  */
function initIseCvaPieChart() {
    const canvas = document.getElementById("iseCvaPieChart");

    if (!canvas) { return; }
    if (iseCvaPieChart) {  iseCvaPieChart.destroy(); }

    const travaux = 732;
    const biens = 633;

    iseCvaPieChart = new Chart(canvas, {
        type: "doughnut",
        data: {
            labels: [ "TRAVAUX",  "BIENS" ],
            datasets: [
                {
                    data: [ travaux, biens ],
                    backgroundColor: [ "#fd7e14", "#007bff" ],
                    borderColor: "#ffffff",
                    borderWidth: 3,
                    hoverOffset: 8
                }
            ]
        },

        options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: "58%",

            animation: {
                duration: 1000,
                easing: "easeOutQuart"
            },

            plugins: {
                legend: {
                    position: "bottom",
                    labels: {
                        usePointStyle: true,
                        pointStyle: "circle",
                        padding: 22,
                        color: "#172033",
                        font: {
                            size: 12,
                            weight: "600"
                        }
                    }
                },

                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const dataset = context.dataset;
                            const total = dataset.data.reduce(function(sum, value) { return sum + value; }, 0);
                            const value = context.raw;
                            const percentage = total > 0 ? ((value / total) * 100).toFixed(1)  : 0;
                            return (" " + context.label + " : " + value.toLocaleString("fr-FR") + " (" + percentage + " %)");
                        }
                    }
                }
            }
        }
    });
}

/* CAROUSEL POUR LES SECTEURS  */
function renderSecteurs() {
    const container = $("#secteursContent");

    if (!container.length) { return; }
    container.empty();
    $("#secteursIndicators").empty();

    if (!dashboardData || !Array.isArray(dashboardData.secteurs)) { return; }

    const secteurs = dashboardData.secteurs;
    const groupes = [];
    for (let i = 0; i < secteurs.length; i += 3) {
        groupes.push(secteurs.slice(i, i + 3));
    }

    groupes.forEach(function (groupe, index) {
        const slide = $(`
            <div class="carousel-item ${index === 0 ? "active" : ""}">
                <div class="secteurs-slide"></div>
            </div>
        `);
        const slideContent = slide.find(".secteurs-slide");

        groupe.forEach(function (secteur) {
            let taux = 0;
            if (secteur.prevu > 0) {
                taux = (secteur.realise / secteur.prevu) * 100;
            }

            const tauxBarre = Math.min(taux, 100);
            const tauxAffiche = Math.round(taux);

            const html = `
                <div class="secteur-item">
                    <div class="secteur-card">
                        <div class="secteur-header">
                            <div class="secteur-name-wrapper">
                                <span class="secteur-code">${secteur.code}</span>
                                <span class="secteur-name">${secteur.nom}</span>
                            </div>
                            <span class="secteur-rate counter" data-target="${tauxAffiche}" data-suffix="%"> 0 % </span>
                        </div>

                        <div class="progress secteur-progress">
                            <div class="progress-bar secteur-progress-bar" role="progressbar"
                            style="width: ${tauxBarre}%" data-width="${tauxBarre}%"></div>
                        </div>

                        <div class="secteur-values">
                            <div class="secteur-value">
                                <span class="secteur-number counter" data-target="${secteur.prevu}" data-decimals="0">0</span>
                                <span class="kpi-label">Prévu</span>
                            </div>
                            <div class="secteur-value">
                                <span class="secteur-number realise counter" data-target="${secteur.realise}" data-decimals="0">0</span>
                                <span class="kpi-label">Réalisé</span>
                            </div>
                        </div>
                    </div>
                </div>
            `;
            slideContent.append(html);
        });
        container.append(slide);
        const indicator = $(`
            <button
                type="button"
                data-bs-target="#secteursCarousel"
                data-bs-slide-to="${index}"
                aria-label="Page ${index + 1}"
            ></button>
        `);

        if (index === 0) {
            indicator.addClass("active");
            indicator.attr("aria-current", "true");
        }
        $("#secteursIndicators").append(indicator);
    });

    setTimeout(function () {
        animateSecteurSlide(
            $("#secteursCarousel .carousel-item.active")
        );
    }, 200);

    $("#secteursCarousel")
        .off("slid.bs.carousel")
        .on("slid.bs.carousel",
            function () {
                const slideActif = $(this).find(".carousel-item.active");
                animateSecteurSlide(slideActif);
            }
        );

    const carouselElement = document.getElementById("secteursCarousel");
    if (carouselElement) {
        const carousel = bootstrap.Carousel.getOrCreateInstance(carouselElement,
            {
                interval: 4000,
                ride: "carousel",
                pause: false,
                wrap: true
            }
        );
        carousel.cycle();
    }
}

/* RENFORCEMENT DES CAPACITÉS  */
function initRenforcementCapacite() {
    const totalFormes = 16017;
    const cible = 1000;
    const femmesFormees = 8393;
    const jeunesFormes = 9748;

    const pourcentageFemmes = totalFormes > 0 ? (femmesFormees / totalFormes) * 100  : 0;
    const pourcentageJeunes = totalFormes > 0 ? (jeunesFormes / totalFormes) * 100  : 0;
    const tauxAtteinte = cible > 0 ? (totalFormes / cible) * 100 : 0;

    $("#capacityWomenPercent").text(
        formatPourcentage(pourcentageFemmes)
    );

    $("#capacityWomenBar").css("width",
        Math.min(pourcentageFemmes, 100) + "%"
    );

    $("#capacityYouthPercent").text(
        formatPourcentage(pourcentageJeunes)
    );

    $("#capacityYouthBar").css("width",
        Math.min(pourcentageJeunes, 100) + "%"
    );

    $("#capacityAchievement").text(
        formatPourcentage(tauxAtteinte)
    );

    $("#capacityAchievementBar").css("width",
        Math.min(tauxAtteinte, 100) + "%"
    );
    initCounters("#capacity-card .counter");
}

/* INITIALISATION DES CONTEURS */
function initCounters(selector) {
    const elements = selector ? $(selector) : $(".counter");
    elements.each(function () {
        const element = $(this);
        if (element.data("counterInitialized")) {
            return;
        }
        element.data("counterInitialized", true);
        const target = parseFloat(element.attr("data-target")) || 0;
        const decimals = parseInt(element.attr("data-decimals")) || 0;
        const suffix = element.attr("data-suffix") || "";
        animateCounter(element, target, decimals, suffix);
    });
}

/* ANIMATION DES CONTEURS  */
function animateCounter(element, target, decimals, suffix) {
    const duration = 1500;
    const start = performance.now();

    function update(timestamp) {
        const elapsed = timestamp - start;
        const progress = Math.min(elapsed / duration, 1);
        const easedProgress = 1 - Math.pow(1 - progress, 3);
        const currentValue = target * easedProgress;

        element.text(formatNumber(currentValue, decimals));
        if (progress < 1) {
            requestAnimationFrame(update);
        } else {
            element.text(formatNumber(target, decimals) + suffix);
        }
    }
    requestAnimationFrame(update);
}

/* FORMATAGE DES NOMBRES  */
function formatNumber(value, decimals = 0) {
    return value.toLocaleString("fr-FR", {
            minimumFractionDigits: decimals,
            maximumFractionDigits: decimals
        }
    );
}

/* INITIALISATION DES FILTRES */
function initFilters() {
    $("#periode").on("change", function () { refreshDashboard(); });
    $("#composante").on("change", function () { refreshDashboard(); });
    $("#region").on("change", function () { refreshDashboard(); });
}

/* MISE A JOUR DES FILTRES  */
function refreshDashboard() {
    const periode = $("#periode").val();
    const composante = $("#composante").val();
    const region = $("#region").val();
    console.log("Filtres sélectionnés :", {
            periode: periode,
            composante: composante,
            region: region
        }
    );
    resetCounters();
}

/* RESET DES FILTRES  */
function resetCounters() {
    $(".counter").each(function () {
        const element = $(this);
        element.data("counterInitialized", false);
        element.text("0");
    });
    initCounters();
}

/* FORMAT POURCENTAGE  */
function formatPourcentage(value) {
    return value.toLocaleString("fr-FR",
        {
            minimumFractionDigits: 1,
            maximumFractionDigits: 1
        }
    ) + " %";
}

/* RECUPERATION DES SECTEURS PAR API  */
function loadSecteursFromApi(url) {
    $.ajax({
        url: url,
        type: "GET",
        dataType: "json",
        success: function (data) {
            if (!Array.isArray(data)) {
                console.error("Format des données secteurs invalide.");
                return;
            }
            dashboardData.secteurs = data;
            renderSecteurs();
        },
        error: function (xhr) {
            console.error("Erreur lors du chargement des secteurs :", xhr);
        }
    });
}