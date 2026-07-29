/*
$(document).ready(function() {generateTable();});
const moisLabels = ["JAN","FEV","MAR","AVR","MAI","JUN","JUL","AOÛ","SEP","OCT","NOV","DEC"];

    function generateTable() {
      const select = document.getElementById('annees');
      const years = Array.from(select.selectedOptions).map(opt => parseInt(opt.value));
      const regions = $('#regions').val();

      const head = document.getElementById('tableHead');
      const body = document.getElementById('tableBody');
      head.innerHTML = '';
      body.innerHTML = '';

      if(years.length === 0) {
        head.innerHTML = '<tr><th>Aucune année sélectionnée</th></tr>';
        return;
      }

      // Construire l'en-tête
      let row1 = '<tr><th style="min-width: 110px;" rowspan="2">Planning</th><th style="min-width: 120px;" rowspan="2">Région</th>'+
      '<th style="min-width: 140px;" rowspan="2">Commune</th><th style="min-width: 130px;" rowspan="2">Village</th>'+
      '<th style="min-width: 160px;" rowspan="2">Type d\'infrastructures</th>';
      years.forEach(y => row1 += `<th colspan="12" class="text-center">Niveaux d'exécution ${y}</th>`);
      row1 += '</tr>';

      let row2 = '<tr>';
      years.forEach(() => moisLabels.forEach(m => row2 += `<th style="min-width: 80px;" >${m}</th>`));
      row2 += '</tr>';

      head.innerHTML = row1 + row2;

      fetch('/marches/travaux/suivi')
          .then(resp => resp.json())
          .then(data => {
            // Filtrer par région
            let filtered = filteredPlans = (!regions || regions.length === 0) ? data : data.filter(p => regions.includes(p.region));

            // Remplir le corps
            filteredPlans.forEach(p => {
                const tr = document.createElement('tr');
                tr.innerHTML += `<td class="flex-grow-1 text-truncate" style="max-width: 110px;">${p.codePlanning}</td>`;
                tr.innerHTML += `<td class="flex-grow-1 text-truncate" style="max-width: 120px;">${p.region}</td>`;
                tr.innerHTML += `<td class="flex-grow-1 text-truncate" style="max-width: 140px;">${p.commune}</td>`;
                tr.innerHTML += `<td class="flex-grow-1 text-truncate" style="max-width: 130px;">${p.village}</td>`;
                tr.innerHTML += `<td class="flex-grow-1 text-truncate" style="max-width: 160px;">${p.typeInfrastructure}</td>`;

                const today = new Date();
                const currentYear = today.getFullYear();
                const currentMonth = today.getMonth() + 1;

                const os = new Date(p.os);
                const osYear = os.getFullYear();
                const osMonth = os.getMonth() + 1;

                years.forEach(y => {
                  for(let m=1;m<=12;m++){
                    const niveau = p.niveauxExecs.find(n => n.annee === y && n.mois === m);
                    const taux = niveau ? niveau.taux+' %' : '--';
                    const editable =  (y > osYear || (y === osYear && m >= osMonth)) // après OS
                       && (y < currentYear || (y === currentYear && m <= currentMonth)); // avant aujourd’hui
                    tr.innerHTML += `<td class="${editable ? 'editable' : ''}" ${editable ? 'contenteditable="true"' : ''} data-annee="${y}"
                    data-mois="${m}" data-id="${niveau ? niveau.id : ''}" data-suivi="${p.id}" data-old="${taux}"> ${taux}</td>`;
                  }
                });
                body.appendChild(tr);
            });
        });


        document.addEventListener('blur', function(e) {
          if (e.target.classList.contains('editable')) {
            const newValue = e.target.innerText.replace('%','').trim();
            const num = parseFloat(newValue);
            if (isNaN(num) || num < 0 || num > 100) {
              alert("Veuillez entrer un nombre entre 0 et 100");
              e.target.innerText = 0+' %'; // revenir à l’ancienne valeur
              return;
            }

            value = Math.round(num * 10) / 10;
            const annee = e.target.dataset.annee;
            const mois = e.target.dataset.mois;
            const id = e.target.dataset.id;
            const suivi = e.target.dataset.suivi;
            const old = e.target.dataset.old;
            if(old.replace('%','').trim() != newValue)
                updateTaux(id, annee, mois, newValue, suivi, e);
          }
        }, true);

        function updateTaux(id, annee, mois, taux, suivi, e) {
           $.ajax({
                type: 'GET',
                url: '/marches/travaux/updateTaux',
                data: {
                    id: id,
                    annee:annee,
                    mois:mois,
                    taux:taux,
                    suivi:suivi
                },
                success: function (res) {
                  e.target.style.backgroundColor = "#d4edda";
                  e.target.innerText = taux+" %";
                  setTimeout(() => {
                    e.target.style.backgroundColor = "";
                  }, 2000);
                },
                error: function (xhr, status, error) {
                   e.target.style.backgroundColor = "#f8d7da";
                  setTimeout(() => {
                    e.target.style.backgroundColor = "";
                  }, 2000);
                }
            });
        }
  }
  */

let suivisTravaux = [];
let currentYear = new Date().getFullYear();

function loadSuiviTravaux(){

    $.ajax({

        url : "/marches/travaux/suivi",

        type : "GET",

        dataType : "json",

        success:function(response){

            suivisTravaux = response;

            $("#yearLabel").text(currentYear);

            renderTable();

        },

        error:function(xhr){

            console.error(xhr);

        }

    });

}

function renderTable(data = suivisTravaux){

    const $body = $("#tableBody");

    $body.empty();

    const today = new Date();

    const currentMonth = today.getMonth()+1;

    data.forEach(p=>{

        let row = `
            <tr>

                <td class="sticky-col-3">${p.codePlanning}</td>

                <td class="sticky-col-4">${p.region}</td>

                <td class="sticky-col-5">${p.commune}</td>

                <td class="sticky-col-6">${p.village}</td>

                <td class="sticky-col-7">${p.typeInfrastructure}</td>
        `;

        const os = new Date(p.os);

        const osYear = os.getFullYear();

        const osMonth = os.getMonth()+1;

        for(let month=1;month<=12;month++){

            const niveau = p.niveauxExecs.find(n=>

                n.annee===currentYear &&
                n.mois===month

            );

            const taux = niveau ? niveau.taux : 0;

            const editable =

                (
                    currentYear > osYear ||

                    (currentYear===osYear && month>=osMonth)

                )

                &&

                (

                    currentYear < today.getFullYear()

                    ||

                    (

                        currentYear===today.getFullYear()

                        &&

                        month<=currentMonth

                    )

                );

            row += `

                <td

                    class="${editable?'editable':''}"

                    ${editable?'contenteditable="true"':''}

                    data-id="${niveau?niveau.id:''}"

                    data-suivi="${p.id}"

                    data-annee="${currentYear}"

                    data-mois="${month}"

                    data-old="${taux}"

                >

                    ${taux} %

                </td>

            `;

        }

        row += "</tr>";

        $body.append(row);

    });

}

$('#prevYear').on('click',function(){

    currentYear--;

    $('#yearLabel').text(currentYear);

    renderTable();

});

$('#nextYear').on('click',function(){

    currentYear++;

    $('#yearLabel').text(currentYear);

    renderTable();

});

$(function(){

    loadSuiviTravaux();

});

















