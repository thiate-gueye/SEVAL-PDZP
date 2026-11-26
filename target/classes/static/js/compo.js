
const fmt = n => (Number(n)||0).toString().replace(/\B(?=(\d{3})+(?!\d))/g,' ');

let compos = [];
let selected = null;

// Elements
const masterList = document.getElementById('masterList');
const masterEmpty = document.getElementById('masterEmpty');
const detailEmpty = document.getElementById('detailEmpty');
const detailPanel = document.getElementById('detailPanel');
const dLabel = document.getElementById('dLabel');
const dCode = document.getElementById('dCode');
const dBudget = document.getElementById('dBudget');
const dDesc = document.getElementById('dDesc');
const subsTable = document.getElementById('subsTable');
const dSubsSum = document.getElementById('dSubsSum');
const editBtn = document.getElementById("editBtn");
const deleteBtn = document.getElementById("deleteBtn");
const idComp = document.getElementById("idComp");
const deleteModal = document.getElementById('deleteSC');

function hasPermission(permission) {
    return permissionsUtilisateur.includes(permission);
}

async function loadComposantes() {
  try {
    const res = await fetch("/params/api/composantes");
    compos = await res.json();
    renderMaster();
  } catch (err) {
    console.error("Erreur lors du chargement des composantes :", err);
  }
}

function renderMaster(){
  masterList.innerHTML = '';
  const list = compos.slice().sort((a,b)=>a.libelle.localeCompare(b.libelle));
  masterEmpty.style.display = list.length === 0 ? 'block' : 'none';

  list.forEach(c=>{
    const row = document.createElement('div');
    row.className = 'compo-row';
    if(selected && selected.id === c.id) row.classList.add('active');

    const metaHtml = `<div class="meta-inline">
      <span class="code">${escapeHtml(c.code)}</span>
      <span class="amount">${fmt(c.budget)} TTC</span>
      <span class="subs-count">${c.sousComposantes.length} sous-composantes</span>
    </div>`;

    row.innerHTML = `
      <div style="min-width:0">
        <div style="font-weight:700; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">${escapeHtml(c.libelle)}</div>
        <div class="small-muted">${metaHtml}</div>
      </div>
    `;
    row.addEventListener('click', ()=> selectCompo(c.id));
    masterList.appendChild(row);
  });
}

function escapeHtml(s){ return String(s||'').replace(/[&<>"']/g, m=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m])); }

async function selectCompo(id){
  try {
    const res = await fetch(`/params/api/composantes/${id}`);
    selected = await res.json();

    detailEmpty.style.display = 'none';
    detailPanel.style.display = 'block';
    dLabel.textContent = selected.libelle;
    dCode.textContent = selected.code;
    dBudget.textContent = fmt(selected.budget) + ' TTC';
    dDesc.textContent = selected.description || '';

    if(hasPermission('COMPOSANTES_MODIFIER'))
        editBtn.setAttribute("data-bs-target", "#update" + selected.id);
     if(hasPermission('COMPOSANTES_SUPPRIMER'))
        deleteBtn.setAttribute("data-bs-target", "#delete" + selected.id);
     if(hasPermission('COMPOSANTES_AJOUTER'))
        idComp.setAttribute("value", selected.id);


    renderSubsTable();
    renderMaster();
  } catch (err) {
    console.error("Erreur lors du chargement de la composante :", err);
  }
}

function renderSubsTable(){
  subsTable.innerHTML = '';
  if(!selected) return;
  selected.sousComposantes.forEach(s=>{
    const tr = document.createElement('tr');
    tr.innerHTML = `
     <td>${escapeHtml(s.code)}</td>
      <td>${escapeHtml(s.libelle)}</td>
      <td>${fmt(s.budget)}</td>
      <td>${calcTaux(s, selected)}</td>
      <td class="col-actions">
          ${hasPermission('COMPOSANTES_SUPPRIMER') ? `
              <span data-bs-toggle="modal" data-bs-target="#deleteSC" data-code="${escapeHtml(s.code)}"
               data-id="${s.id}" class="badge badge-annule m-2" style="cursor: pointer" data-action="del">✕</span>` : ''
           }
      </td>
    `;
    subsTable.appendChild(tr);
  });
  updateTauxs();
}

function calcTaux(sub, comp){
  const compBudget = Number(comp.budget) || 0;
  if(compBudget === 0) return 0;
  const pct = Math.round((Number(sub.budget||0) / compBudget) * 10000) / 100;
  return pct;
}

function updateTauxs(){
  if(!selected) return;
  const subsSum = selected.sousComposantes.reduce((a,b)=>a+(Number(b.budget)||0),0);
  dSubsSum.textContent = fmt(subsSum)+' TTC';
}

async function init() {
    await loadComposantes(); // charge toutes les composantes

    const selectedId = document.body.getAttribute("data-selected-id");
    if (selectedId) {
        selectCompo(parseInt(selectedId));
    }
}

// Initial render
init();
if(hasPermission('COMPOSANTES_AJOUTER')){
    document.getElementById("submitForm").addEventListener("click", function() {
        document.getElementById("addSC").submit();
    });
}

deleteModal.addEventListener('show.bs.modal', function (event) {
  const button = event.relatedTarget;
  const scId = button.getAttribute('data-id');
  const scCode = button.getAttribute('data-code');

  document.getElementById('deleteSCId').value = scId;
});