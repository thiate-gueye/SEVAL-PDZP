let indicators = [];
let currentYear = new Date().getFullYear();
let displayMode = 'both';
let editMode = false;
let modifiedRows = [];

$('#btnEdit').click(function () {
    editMode = !editMode;
    $('.cell-value').attr('contenteditable', editMode);
    if(editMode){
        $(this).html('<i class="fas fa-save"></i> Enregistrer');
    }else{
        $(this).html('<i class="fas fa-edit"></i> Modifier');
        saveModifiedCells()
    }
});

$(document).on("blur", ".cell-value", function () {
    let valeur = parseInt($(this).text());
    if(isNaN(valeur) || valeur < 0){ valeur = 0; }
    $(this).text(valeur);
    const objectif = parseInt($(this).data("objectif"));
    const taux = objectif > 0 ? Math.min(Math.round(valeur * 100 / objectif),100) : 0;
    $(this)
        .siblings(".cell-rate")
        .text(taux + "%");

    if(valeur != $(this).data("old")){
        const suivi = {
            indicateurId : $(this).data("indicateur"),
            annee : $(this).data("annee"),
            mois : $(this).data("mois"),
            valeur : valeur || 0
        };
        $(this).closest("td").addClass("modified");
        const index = modifiedRows.findIndex(x =>
            x.indicateurId === suivi.indicateurId &&
            x.annee === suivi.annee &&
            x.mois === suivi.mois
        );
        if(index >= 0)
            modifiedRows[index] = suivi;
        else
             modifiedRows.push(suivi);
    }
});

function renderIndicateurs() {
    const filtre = $("#searchSecteur").val().trim().toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "");
    if (filtre === "") {
        renderTable();
        return;
    }
    const indicateursFiltres = indicators.filter(ind => {
        const nom = (ind.indicateur || "").toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "");
        return nom.includes(filtre);
    });
    renderTable(indicateursFiltres);
}

function renderTable(data = indicators) {
    const $body = $("#tableBody");
    $body.empty();

    data.forEach((ind) => {
     const monthData = Array.from({ length: 12 }, () => ({ valeur: 0, taux: 0  }));
        if (ind.suivis && ind.suivis.length > 0) {
            ind.suivis.forEach(suivi => {
                if (suivi.annee === currentYear) {
                    if (suivi.mois >= 1 && suivi.mois <= 12) {
                        monthData[suivi.mois - 1] = {
                            valeur: suivi.valeur,
                            taux: suivi.taux
                        };
                    }
                }
            });
        }

        let cells = "";
        monthData.forEach((data, monthIndex) => {
                const showVal =
                displayMode === "both" ||
                displayMode === "values";

            const showRate =
                displayMode === "both" ||
                displayMode === "rates";

            cells += `
            <td class="cell-data">
                <div class="cell-inner">
                    <span class="cell-value ${showVal ? "" : "hidden"}"
                          contenteditable="false"
                          data-indicateur="${ind.id}"
                          data-annee="${currentYear}"
                          data-mois="${monthIndex + 1}"
                          data-old="${data.valeur}"
                          data-objectif="${ind.objectifProjet}">
                        ${data.valeur}
                    </span>
                    <span class="cell-rate ${showRate ? "" : "hidden"}"> ${data.taux}% </span>
                </div>
            </td>
            `;
        });

        $body.append(`
            <tr class="filter-ind">
                <td class="cell-indicator sticky-col-1">
                    ${ind.indicateur}
                </td>
                <td class="cell-objectif sticky-col-2">
                    ${Number(ind.objectifProjet).toLocaleString("fr-FR")}
                </td>
                ${cells}
            </tr>
        `);
    });
}

function applyDisplayMode() {
  const showVal  = displayMode === 'both' || displayMode === 'values';
  const showRate = displayMode === 'both' || displayMode === 'rates';

  $('.cell-value').toggleClass('hidden', !showVal);
  $('.cell-rate').toggleClass('hidden', !showRate);
}
function loadIndicators() {
    $.ajax({
        url: "/params/api/indicateurs",
        type: "GET",
        dataType: "json",
        success: function (response) {
            indicators = response;
            console.log("Indicateurs rechargés :", indicators);
            renderTable();
        },
        error: function (xhr) {
            console.error("Erreur de chargement :", xhr);
        }
    });
}

$(function () {
    $('#yearLabel').text(currentYear);
    loadIndicators();

    $('#prevYear').on('click', function () {
        if(currentYear > 2026){
            currentYear--;
            $('#yearLabel').text(currentYear);
            renderTable();
        }
    });

    $('#nextYear').on('click', function () {
        if(currentYear < 2030){
            currentYear++;
            $('#yearLabel').text(currentYear);
            renderTable();
        }
    });

    $('#displayToggle').on('click', '.toggle-btn', function () {
        displayMode = $(this).data('mode');
        $('#displayToggle .toggle-btn').removeClass('active');
        $(this).addClass('active');
        applyDisplayMode();
    });
});

  $('#displayToggle').on('click', '.toggle-btn', function () {
    displayMode = $(this).data('mode');
    $('#displayToggle .toggle-btn').removeClass('active');
    $(this).addClass('active');
    applyDisplayMode();
  });

  function saveModifiedCells() {
      if (modifiedRows.length === 0) {
          console.log("Aucune modification à enregistrer");
          alert("Aucune modification détectée.");
          return;
      }
      const csrfToken = $('meta[name="_csrf"]').attr('content');
      const csrfHeader = $('meta[name="_csrf_header"]').attr('content');

      $.ajax({
          url: "/params/api/suivis/save",
          type: "POST",
          contentType: "application/json",
          data: JSON.stringify(modifiedRows),
          beforeSend: function(xhr) {
              xhr.setRequestHeader(csrfHeader, csrfToken);
          },
          success: function(response) {
              alert("Les données ont été enregistrées avec succès.");
              modifiedRows = [];
              $(".cell-data").removeClass("modified");
              loadIndicators();
              renderTable();
          },
          error: function(xhr) {
              console.error(
                  "Erreur lors de l'enregistrement :",
                  xhr.responseText
              );
              alert("Erreur pendant l'enregistrement.");
          }
      });
  }