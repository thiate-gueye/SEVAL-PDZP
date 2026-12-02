let travaux = [];

$.getJSON("/marches/travaux/api/suivi-travaux",
    function(data) {
        travaux = data.map(function(item) {
            return {
                id: item.id,
                planningId: item.planningId,
                code: item.code,
                titre: item.titre,
                commune: item.commune,
                prestataire: item.prestataire,
                village: item.village,
                infrastructure: item.infrastructure,
                statut: item.statut,
                ordreService: item.ordreService,
                nombre: item.nombre,
                tauxExecution: item.tauxExecution,
                suivis: buildSuivis(item.niveaux)
            };
        });

        populateCommunes();
        renderTable();
    }
);

function buildSuivis(niveaux) {
    const suivis = {};
    (niveaux || []).forEach(function(niveau) {
        const year = Number(niveau.annee);
        const monthIndex = Number(niveau.mois) - 1;
        const monthKey = MONTH_KEYS[monthIndex];
        if (!suivis[year]) {
            suivis[year] = {};
        }
        suivis[year][monthKey] = {
            taux: Number(niveau.taux)
        };
    });
    return suivis;
}

const MONTH_KEYS = [ "Jan", "Fev", "Mar", "Avr", "Mai", "Jun", "Jul", "Aou", "Sep", "Oct", "Nov", "Dec" ];
const MONTH_LABELS = {
    Jan: "Jan", Fev: "Fév", Mar: "Mar", Avr: "Avr", Mai: "Mai", Jun: "Juin", Jul: "Juil", Aou: "Aoû",
    Sep: "Sep", Oct: "Oct", Nov: "Nov", Dec: "Déc"
};

const MONTH_ORDER = {};
MONTH_KEYS.forEach(function(month, index) {
    MONTH_ORDER[month] = index;
});

let expandedWorkIds = new Set();


function clampRate(value) {
    let rate = Number(value);
    if (isNaN(rate)) {
        return 0;
    }

    if (rate < 0) {
        return 0;
    }

    if (rate > 100) {
        return 100;
    }
    return rate;
}


function formatRate(value) {
    const rate = Number(value);
    if (isNaN(rate)) {
        return "0";
    }

    if (Number.isInteger(rate)) {
        return String(rate);
    }
    return rate.toFixed(1).replace(".", ",");
}


function getStartYear(work) {
    const years = Object.keys(work.suivis || {})
        .map(Number)
        .filter(year => !isNaN(year));
    if (years.length === 0) {
        return new Date().getFullYear();
    }
    return Math.min(...years);
}


function isTrackingLocked(work) {
    return ( work.statut === "Terminé" || work.statut === "Suspendu" || work.statut === "Planifié" );
}


function canSuivreTravaux() {
    return $("#canSuivreTravaux").length > 0;
}


function isMonthTimeLocked(work, year, monthKey) {
    const now = new Date();
    const monthIndex = MONTH_ORDER[monthKey];
    if (year > now.getFullYear() ||
        (year === now.getFullYear() && monthIndex > now.getMonth())) {
        return true;
    }
    if (work.ordreService) {
        const parts = work.ordreService.split("-");
        const osYear = Number(parts[0]);
        const osMonth = Number(parts[1]) - 1;
        if (year < osYear || (year === osYear && monthIndex < osMonth)) {
            return true;
        }
    }
    return false;
}


function parseErrorMessage(xhr) {
    try {
        const resp = JSON.parse(xhr.responseText);
        if (resp && resp.message) { return resp.message; }
    } catch (e) { /* réponse non JSON */ }
    return "Une erreur est survenue lors de l'enregistrement du taux.";
}


function getCurrentRate(work) {
    const records = [];
    Object.keys(work.suivis || {}).forEach(function(year) {
        const numericYear = Number(year);
        const yearData = work.suivis[year] || {};
        MONTH_KEYS.forEach(function(month) {
            const data = yearData[month];
            if (data && data.taux !== undefined && data.taux !== null) {
                records.push({
                    year: numericYear,
                    monthIndex: MONTH_ORDER[month],
                    taux: clampRate(data.taux)
                });
            }
        });
    });

    if (records.length === 0) {
        return 0;
    }

    records.sort(function(a, b) {
        if (a.year !== b.year) {
            return a.year - b.year;
        }
        return a.monthIndex - b.monthIndex;
    });
    return records[records.length - 1].taux;
}


function isFutureMonth(work, year, monthKey) {
    const now = new Date();
    return year > now.getFullYear() ||
        (year === now.getFullYear() && MONTH_ORDER[monthKey] > now.getMonth());
}


function getYearMaximum(work, year) {
    const yearData = work.suivis && work.suivis[year] ? work.suivis[year] : {};
    let maximum = null;
    MONTH_KEYS.forEach(function(monthKey) {
        const data = yearData[monthKey];
        if (data && data.taux !== undefined && data.taux !== null) {
            const rate = clampRate(data.taux);
            if (maximum === null ||rate > maximum) {
                maximum = rate;
            }
        }
    });
    return maximum;
}


function getPreviousChronologicalRate(work, targetYear, targetMonth) {
    const records = [];
    Object.keys(work.suivis || {}).forEach(function(year) {
        const numericYear = Number(year);
        const yearData = work.suivis[year] || {};
        MONTH_KEYS.forEach(function(month) {
            const data = yearData[month];
            if (data && data.taux !== undefined && data.taux !== null) {
                const monthIndex = MONTH_ORDER[month];

                if (numericYear < targetYear || (numericYear === targetYear && monthIndex < MONTH_ORDER[targetMonth])) {
                    records.push({
                        year: numericYear,
                        monthIndex: monthIndex,
                        taux: clampRate(data.taux)
                    });
                }
            }
        });
    });

    if (records.length === 0) {
        return null;
    }

    records.sort(function(a, b) {
        if (a.year !== b.year) {
            return a.year - b.year;
        }
        return a.monthIndex - b.monthIndex;
    });
    return records[records.length - 1].taux;
}


function getNextChronologicalRate(work, targetYear, targetMonth) {
    const records = [];
    Object.keys(work.suivis || {}).forEach(function(year) {
        const numericYear = Number(year);
        const yearData = work.suivis[year] || {};
        MONTH_KEYS.forEach(function(month) {
            const data = yearData[month];
            if (data && data.taux !== undefined && data.taux !== null) {
                const monthIndex = MONTH_ORDER[month];
                if (numericYear > targetYear || (numericYear === targetYear && monthIndex > MONTH_ORDER[targetMonth])) {
                    records.push({ year: numericYear, monthIndex: monthIndex, taux: clampRate(data.taux)
                    });
                }
            }
        });
    });

    if (records.length === 0) {
        return null;
    }

    records.sort(function(a, b) {
        if (a.year !== b.year) {
            return a.year - b.year;
        }
        return a.monthIndex - b.monthIndex;
    });
    return records[0].taux;
}


function getYearsToDisplay(work) {
    const years = new Set();
    const startYear = getStartYear(work);
    years.add(startYear);
    Object.keys(work.suivis || {}).forEach(function(year) {
        years.add(Number(year));
    });

    const currentCalendarYear = new Date().getFullYear();
    const currentRate = getCurrentRate(work);
    const storedYears = Object.keys(work.suivis || {}).map(Number).filter(year => !isNaN(year));
    const lastStoredYear = storedYears.length > 0 ? Math.max(...storedYears) : startYear;

    if (currentRate < 100 && lastStoredYear < currentCalendarYear) {
        years.add(lastStoredYear + 1);
    }
    return Array.from(years).filter(year => !isNaN(year)).sort((a, b) => a - b);
}


function populateCommunes() {
    const communes = [
        ...new Set(travaux.map(work => work.commune).filter(Boolean))
    ].sort();

    const select = $("#filterCommune");
    select.find("option:not(:first)").remove();
    communes.forEach(function(commune) {
        select.append(
            `<option value="${escapeHtml(commune)}">
                ${escapeHtml(commune)}
            </option>`
        );
    });
}


function escapeHtml(value) {
    if (value === null || value === undefined) {
        return "";
    }
    return String(value)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}


function getFilteredWorks() {
    const search = $("#searchWork").val().toLowerCase().trim();
    const status = $("#filterStatus").val();
    const commune = $("#filterCommune").val();

    return travaux.filter(function(work) {
        const searchText = [
        work.code, work.titre, work.commune, work.village, work.infrastructure, work.prestataire
        ].filter(Boolean).join(" ").toLowerCase();
        const matchesSearch = !search || searchText.includes(search);
        const matchesStatus = !status || work.statut === status;
        const matchesCommune = !commune || work.commune === commune;
        return (matchesSearch && matchesStatus && matchesCommune);
    });
}


function renderStatusSelect(work) {
    const disabled = canSuivreTravaux() ? "" : " disabled";
    return `
        <select class="form-select form-select-sm status-select" data-work-id="${work.id}"${disabled}>
            ${work.statut === "Planifié" ?
            `<option value="Planifié" ${work.statut === "Planifié" ? "selected" : ""}>
                Planifié</option>` : ""}
            <option value="En cours" ${work.statut === "En cours" ? "selected" : ""}>
                En cours
            </option>
            <option value="Suspendu" ${work.statut === "Suspendu" ? "selected" : ""}>
                Suspendu
            </option>
            <option value="Terminé" ${work.statut === "Terminé" ? "selected" : ""}>
                Terminé
            </option>
        </select>
        ${canSuivreTravaux() ? "" : `<i class="fas fa-lock text-secondary ms-1" title="Non autorisé"></i>`}
    `;
}


function renderTable() {
    const filteredWorks = getFilteredWorks();
    $("#workCount").text(filteredWorks.length);
    const tbody = $("#travauxTableBody");
    tbody.empty();
    if (filteredWorks.length === 0) {
        tbody.html(`
            <tr>
                <td colspan="7" class="empty-state">
                    <i class="fas fa-search"></i>
                    <div>Aucun chantier trouvé.</div>
                </td>
            </tr>
        `);
        return;
    }

    filteredWorks.forEach(function(work) {
        const currentRate = getCurrentRate(work);
        const isExpanded = expandedWorkIds.has(work.id);
        const locked = isTrackingLocked(work);
        const rowClass = isExpanded ? "work-row active"  : "work-row";
        tbody.append(`
            <tr class="${rowClass}" data-work-id="${work.id}">
                <td>
                    <span class="work-code">${escapeHtml(work.code)}</span>
                </td>
                <td>
                    <div class="work-title">${escapeHtml(work.titre)}</div>
                    <div class="work-provider">${escapeHtml(work.prestataire)}</div>
                </td>
                <td>${escapeHtml(work.commune)}</td>
                <td>${escapeHtml(work.village)}</td>
                <td>${escapeHtml(work.infrastructure)}</td>
                <td>${renderStatusSelect(work)}</td>
                <td>
                    <span class="current-rate-table">
                        ${locked ? `<i class="fas fa-lock text-secondary"></i>`  : ""}
                        ${formatRate(currentRate)}%
                    </span>
                </td>
            </tr>
        `);

        if (isExpanded) {
            tbody.append(`
                <tr class="detail-row">
                    <td colspan="7">${renderWorkDetail(work)}</td>
                </tr>
            `);
        }
    });
}


function renderWorkDetail(work) {
    const currentRate = getCurrentRate(work);
    const locked = isTrackingLocked(work);
    let yearsHtml = "";
    const years = getYearsToDisplay(work);
    years.forEach(function(year) {
        yearsHtml += renderYearSection(work, year);
    });

    return `
        <div class="work-detail">
            <div class="detail-top">
                <div>
                    <div class="detail-reference">${escapeHtml(work.code)}</div>
                    <h3 class="detail-title">${escapeHtml(work.titre)}</h3>
                </div>
            </div>

            <div class="row g-3">
                <div class="col">
                    <div class="detail-info-card">
                        <div class="detail-info-label">Infrastructure</div>
                        <div class="detail-info-value">${escapeHtml(work.infrastructure)}</div>
                    </div>
                </div>

                <div class="col">
                    <div class="detail-info-card">
                        <div class="detail-info-label">Commune</div>
                        <div class="detail-info-value">${escapeHtml(work.commune)}</div>
                    </div>
                </div>

                <div class="col">
                    <div class="detail-info-card">
                        <div class="detail-info-label">Village</div>
                        <div class="detail-info-value">${escapeHtml(work.village)}</div>
                    </div>
                </div>

                <div class="col">
                    <div class="detail-info-card">
                        <div class="detail-info-label">Prestataire</div>
                        <div class="detail-info-value">${escapeHtml(work.prestataire)}</div>
                    </div>
                </div>

                <div class="col">
                    <div class="detail-info-card">
                        <div class="detail-info-label">Nombre / Linéaire</div>
                        <div class="detail-info-value">${escapeHtml(work.nombre)}</div>
                    </div>
                </div>
            </div>

            ${yearsHtml}
            ${locked ?
                ` <div class="tracking-info locked-info">
                        <i class="fas fa-lock"></i>
                        <span>Le suivi mensuel est verrouillé car le chantier est ${work.statut.toLowerCase()}.
                            Pour modifier les taux, ramenez le statut à <strong>En cours</strong>.
                        </span>
                    </div>
                `
                :
                ` <div class="tracking-info">
                        <i class="fas fa-info-circle"></i>
                        <span>Cliquez sur un mois pour saisir ou modifier son taux d'avancement.</span>
                    </div>
                `
            }
        </div>
    `;
}


function renderYearSection(work, year) {
    const maximum = getYearMaximum(work, year);
    const maximumText = maximum === null ? "Aucun suivi" : `Taux annuel ${formatRate(maximum)}%`;
    return `
        <div class="year-section">
            <div class="year-header">
                <div class="year-title">
                    <img src="/icon/calendar.png" /> ANNÉE ${year}
                </div>
                <div class="year-maximum">
                    ${maximumText}
                </div>
            </div>

            <div class="months-scroll">
                <div class="annual-months row g-2"  id="annualMonths-${work.id}-${year}">
                    ${renderMonths(work, year)}
                </div>
            </div>
        </div>
    `;
}


function renderMonths(work, year) {
    const locked = isTrackingLocked(work);
    const yearData = work.suivis && work.suivis[year] ? work.suivis[year] : {};

    let html = "";
    MONTH_KEYS.forEach(function(monthKey) {
        const data = yearData[monthKey];
        const rate = data && data.taux !== undefined && data.taux !== null ? clampRate(data.taux) : null;
        const timeLocked = !locked && isMonthTimeLocked(work, year, monthKey);
        const cardLocked = locked || timeLocked;

        html += `
            <div class="col-1">
                <div class="month-card ${cardLocked ? "locked" : "clickable"}${timeLocked ? " time-locked" : ""}" data-year="${year}"
                    data-month="${monthKey}" data-work-id="${work.id}"
                    ${timeLocked ? `title="${work.ordreService && year * 12 + MONTH_ORDER[monthKey] < Number(work.ordreService.split("-")[0]) * 12 + Number(work.ordreService.split("-")[1]) - 1 ? "Mois antérieur à la date d'ordre de service" : "Mois futur : saisie non autorisée"}"` : ""}>
                    <div class="month-name">${MONTH_LABELS[monthKey]}</div>

                    ${ rate !== null ?
                        `<div class="month-rate">${formatRate(rate)}%</div>` :
                        `<div class="month-empty">—</div>`
                    }
                    ${ cardLocked ? `<div class="month-lock"><i class="fas fa-lock"></i></div>` : ""
                    }
                </div>
            </div>
        `;
    });
    return html;
}


function openMonthEditor(work, year, month) {
    if (isTrackingLocked(work)) {
        return;
    }

    if (isMonthTimeLocked(work, year, month)) {
        notify("danger", isFutureMonth(work, year, month)
            ? "Saisie impossible : ce mois est postérieur au mois en cours."
            : "Saisie impossible : ce mois est antérieur à la date d'ordre de service.");
        return;
    }

    if (!work.suivis) {
        work.suivis = {};
    }

    if (!work.suivis[year]) {
        work.suivis[year] = {};
    }

    const yearData = work.suivis[year];
    const data = yearData[month];
    const currentRate = data && data.taux !== undefined && data.taux !== null ? clampRate(data.taux) : "";
    const previousRate = getPreviousChronologicalRate(work, year, month);
    const nextRate = getNextChronologicalRate(work, year, month);
    const maxRate =  nextRate !== null ? nextRate : 100;
    const card = $(`.month-card[data-work-id="${work.id}"][data-year="${year}"][data-month="${month}"]`);
    const targetCard = $(`.month-card[data-work-id="${work.id}"][data-year="${year}"][data-month="${month}"]`);

    targetCard.html(`
        <div class="month-name">${MONTH_LABELS[month]}</div>
        <input type="number" class="form-control form-control-sm month-rate-input" value="${currentRate}"
            min="0" max="${maxRate}" step="0.1" data-work-id="${work.id}" data-year="${year}" data-month="${month}">
        <div class="month-edit-actions">
            <button type="button" class="btn btn-add save-month-rate" title="Enregistrer"><i class="fa fa-check"></i></button>
            <button type="button" class="btn btn-delete cancel-month-rate" title="Annuler">x</button>
        </div>
    `);

    const input = targetCard.find(".month-rate-input");
    input.focus();
    input.select();
}


function saveMonthRate(workId, year, month, inputElement) {
    const work = travaux.find(w => w.id === workId);

    if (!work) { return; }

    if (isTrackingLocked(work)) {
        notify("danger", "Le suivi est verrouillé car le chantier est " + work.statut.toLowerCase() + ".");
        renderTable();
        return;
    }

    if (isMonthTimeLocked(work, year, month)) {
        notify("danger", isFutureMonth(work, year, month)
            ? "Saisie impossible : ce mois est postérieur au mois en cours."
            : "Saisie impossible : ce mois est antérieur à la date d'ordre de service.");
        renderTable();
        return;
    }

    let rate = Number($(inputElement).val());

    if (isNaN(rate)) {
        notify("danger", "Veuillez saisir un taux valide.");
        $(inputElement).focus();
        return;
    }

    rate = clampRate(rate);

    if (rate === 0 &&
        !confirm("En mettant la valeur à zéro, le suivi de " + MONTH_LABELS[month] + " " + year +
            " sera supprimé. Confirmer ?")) {
        renderTable();
        return;
    }

    const previousRate = getPreviousChronologicalRate(work, year, month);

    if (rate !== 0 && previousRate !== null && rate < previousRate) {
        notify("danger", "Le taux de " + MONTH_LABELS[month] + " " + year + " ne peut pas être inférieur au taux précédent (" +
            formatRate(previousRate) + "%).");
        $(inputElement).focus();
        return;
    }

    const nextRate = getNextChronologicalRate(work, year, month);

    if (nextRate !== null && rate > nextRate) {
        notify("danger", "Le taux de " + MONTH_LABELS[month] + " " + year + " ne peut pas dépasser le taux du mois suivant (" +
            formatRate(nextRate) + "%).");
        $(inputElement).focus();
        return;
    }

    const csrfToken = $('meta[name="_csrf"]').attr('content');
    const csrfHeader = $('meta[name="_csrf_header"]').attr('content');
    let mois = MONTH_ORDER[month]+1;

    $.ajax({
        url: "/marches/travaux/updateTaux",
        type: "POST",
        data: {
            suivi: workId,
            annee: year,
            mois: mois,
            taux: rate
        },
          beforeSend: function(xhr) {
              xhr.setRequestHeader(csrfHeader, csrfToken);
          },
        success: function(response) {
            if (!work.suivis) { work.suivis = {}; }
                    if (!work.suivis[year]) { work.suivis[year] = {}; }
                    work.suivis[year][month] = { taux: rate };
            notify("success", "Taux de " + MONTH_LABELS[month] + " " + year + " enregistré avec succès.");
            renderTable();
        },
        error: function(xhr, status, error) {
            console.error("HTTP status :", xhr.status);
            console.error("Status :", status);
            console.error("Error :", error);
            notify("danger", parseErrorMessage(xhr));
            renderTable();
        }
    });
}


function cancelMonthRate(workId) {
    renderTable();
}


$("#travauxTableBody").on(
    "click", ".work-row",
    function(e) {
        if ($(e.target).closest(".status-select").length) {
            return;
        }

        const workId = Number($(this).data("work-id"));
        if (expandedWorkIds.has(workId)) {
            expandedWorkIds.delete(workId);
        } else {
            expandedWorkIds.add(workId);
        }
        renderTable();
    }
);


$("#travauxTableBody").on(
    "change", ".status-select",
    function() {
        const workId = Number($(this).data("work-id"));
        const work = travaux.find(w => w.id === workId);

        if (!work) { return; }
        if (!canSuivreTravaux()) {
            notify("danger", "Vous n'avez pas le droit de modifier le statut d'un suivi.");
            renderTable();
            return;
        }
        work.statut = $(this).val();
        renderTable();
    }
);


$("#travauxTableBody").on(
    "click", ".month-card",
    function(e) {
        if ($(e.target).closest(".month-rate-input") .length ||
            $(e.target).closest(".save-month-rate") .length ||
            $(e.target).closest(".cancel-month-rate").length)
        { return; }

        const workId = Number($(this).data("work-id"));
        const year = Number($(this).data("year"));
        const month = $(this).data("month");
        const work = travaux.find(w => w.id === workId);

        if (!work) { return; }
        if (isTrackingLocked(work)) { return; }
        openMonthEditor(work, year, month
        );
    }
);


$("#travauxTableBody").on(
    "click", ".save-month-rate",
    function(e) {
        e.stopPropagation();
        const input = $(this).closest(".month-card").find(".month-rate-input");
        const workId = Number(input.data("work-id"));
        const year = Number(input.data("year"));
        const month = input.data("month");
        saveMonthRate(workId, year, month,  input);
    }
);


$("#travauxTableBody").on(
    "click", ".cancel-month-rate",
    function(e) {
        e.stopPropagation();
        const input = $(this).closest(".month-card").find(".month-rate-input");
        const workId = Number(input.data("work-id"));
        cancelMonthRate(workId);
    }
);


$("#travauxTableBody").on(
    "keydown", ".month-rate-input",
    function(e) {
        if (e.key === "Enter") {
            e.preventDefault();
            $(this).closest(".month-card").find(".save-month-rate").trigger("click");
        }
        if (e.key === "Escape") {
            e.preventDefault();
            $(this).closest(".month-card").find(".cancel-month-rate").trigger("click");
        }
    }
);


$("#searchWork").on(
    "input",
    function() {
        renderTable();
    }
);


$("#filterStatus").on(
    "change",
    function() {
        renderTable();
    }
);


$("#filterCommune").on(
    "change",
    function() {
        renderTable();
    }
);


$("#btnResetFilters").on(
    "click",
    function() {
        $("#searchWork").val("");
        $("#filterStatus").val("");
        $("#filterCommune").val("");
        renderTable();
    }
);


$(document).ready(function() {
    renderTable();
});
