 $(document).ready(function () {
    $("#multi-filter-select").DataTable({
      pageLength: 10,
      initComplete: function () {
        this.api()
          .columns()
          .every(function () {
            var column = this;
            var select = $(
              '<select class="form-select"><option value=""></option></select>'
            )
              .appendTo($(column.footer()).empty())
              .on("change", function () {
                var val = $.fn.dataTable.util.escapeRegex($(this).val());

                column
                  .search(val ? "^" + val + "$" : "", true, false)
                  .draw();
              });

            column
              .data()
              .unique()
              .sort()
              .each(function (d, j) {
                var text = $("<div>").html(d).text();
                select.append(
                  '<option value="' + text + '">' + text + "</option>"
                );
              });
          });
      },
    });

 // Liste des tables avec leur onglet associé
 const tablesConfig = [
   { id: "#tasksEnCours", tab: "#enCours", visibleByDefault: true },
   { id: "#tasksRealisees", tab: "#realisees", visibleByDefault: false }
 ];

 const tables = {};

 // Initialisation des DataTables
 tablesConfig.forEach(cfg => {
   tables[cfg.id] = $(cfg.id).DataTable({
     paging: true,
     searching: true,
     ordering: true,
     autoWidth: false,
     pageLength: 10,
    dom: 'frtip',
     buttons: [
         { extend: 'excel', className: 'buttons-excel', title: function() { return window.exportTitle; }},
         { extend: 'csv', className: 'buttons-csv', title: function() { return window.exportTitle; }, charset: 'utf-8', bom: true, fieldSeparator: ';' },
         { extend: 'pdf', className: 'buttons-pdf', title: function() { return window.exportTitle; }}
     ],
     initComplete: function () {
       if (cfg.visibleByDefault) {
         initColumnFilters(this.api()); // seulement si visible au départ
       }
     }
   });
 });

 $('.btn-export').on('click', function(e) {
     e.preventDefault(); // bloque la navigation
     var type = $(this).data('type');
     var name = $(this).data('name')
     var table = tables['#tasksEnCours'];

     window.exportTitle = name;
     if(type === 'excel') {
         table.button('.buttons-excel').trigger();
     } else if(type === 'csv') {
         table.button('.buttons-csv').trigger();
     } else if(type === 'pdf') {
         table.button('.buttons-pdf').trigger();
     }
 });

 // Gestion des onglets Bootstrap
 $('button[data-bs-toggle="tab"]').on('shown.bs.tab', function (e) {
   const target = $(e.target).data("bs-target");

   tablesConfig.forEach(cfg => {
     if (target === cfg.tab) {
       const table = tables[cfg.id];
       table.columns.adjust().draw();

       // Lazy loading des filtres si pas encore créés
       const hasFilters = $(table.table().footer()).find("select").length > 0;
       if (!hasFilters) {
         initColumnFilters(table);
       }
     }
   });
 });
 });

  // Fonction de création des filtres
  function initColumnFilters(api) {
  console.log("Init filters sur table:", api.table().node().id);
    if (api.data().count() === 0) {
      return;
    }

    api.columns().every(function () {
      const column = this;
      const footerEl = column.footer();
      if (!footerEl) return;

      const footer = $(footerEl);
      footer.empty();

      const select = $('<select class="form-select"><option value=""></option></select>')
        .appendTo(footer)
        .on("change", function () {
          const val = $.fn.dataTable.util.escapeRegex($(this).val());
          column.search(val ? "^" + val + "$" : "", true, false).draw();
        });

      column.data().unique().sort().each(function (d) {
        const text = $("<div>").html(d).text();
        select.append(`<option value="${text}">${text}</option>`);
      });
    });
  }
