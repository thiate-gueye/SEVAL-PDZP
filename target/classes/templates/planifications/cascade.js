document.addEventListener("DOMContentLoaded", function() {
fetch("/params/regions")
.then(res => res.json())
.then(data => {
const regionSelect = document.getElementById("region-select");
data.forEach(region => {
regionSelect.innerHTML += `<option value="${region}">${region}</option>`;
});
});

document.getElementById("region-select").addEventListener("change", function() {
let region = this.value;
fetch(`/params/departements?region=${region}`)
.then(res => res.json())
.then(data => {
let depSelect = document.getElementById("departement-select");
depSelect.innerHTML = '<option value="">-- Sélectionner un département --</option>';
data.forEach(dep => depSelect.innerHTML += `<option value="${dep}">${dep}</option>`);
depSelect.disabled = false;
});
});

document.getElementById("departement-select").addEventListener("change", function() {
let region = document.getElementById("region-select").value;
let departement = this.value;
fetch(`/params/arrondissements?region=${region}&departement=${departement}`)
.then(res => res.json())
.then(data => {
let arrSelect = document.getElementById("arrondissement-select");
arrSelect.innerHTML = '<option value="">-- Sélectionner un arrondissement --</option>';
data.forEach(arr => arrSelect.innerHTML += `<option value="${arr}">${arr}</option>`);
arrSelect.disabled = false;
});
});

document.getElementById("arrondissement-select").addEventListener("change", function() {
let region = document.getElementById("region-select").value;
let departement = document.getElementById("departement-select").value;
let arrondissement = this.value;
fetch(`/params/communes?region=${region}&departement=${departement}&arrondissement=${arrondissement}`)
.then(res => res.json())
.then(data => {
let comSelect = document.getElementById("commune-select");
comSelect.innerHTML = '<option value="">-- Sélectionner une commune --</option>';
data.forEach(com => comSelect.innerHTML += `<option value="${com}">${com}</option>`);
comSelect.disabled = false;
});
});
});

@Query("SELECT DISTINCT l.region FROM ZonesInterventions l")
    List<String> findRegions();

    @Query("SELECT DISTINCT l.departement FROM ZonesInterventions l WHERE l.region = ?1")
    List<String> findDepartements(String region);

    @Query("SELECT DISTINCT l.arrondissement FROM ZonesInterventions l WHERE l.region = ?1 AND l.departement = ?2")
    List<String> findArrondissements(String region, String departement);

    @Query("SELECT DISTINCT l.commune FROM ZonesInterventions l WHERE l.region = ?1 AND l.departement = ?2 AND l.arrondissement = ?3")
    List<String> findCommunes(String region,  String departement,  String arrondissement);

    public List<String> regions(){
             return zonesInterventionsRepo.findRegions();
        }

        public List<String> departements(String region){
            return zonesInterventionsRepo.findDepartements(region);
        }

        public List<String> arrondissements(String region, String departement){
            return zonesInterventionsRepo.findArrondissements(region, departement);
        }

        public List<String> communes(String region, String departement, String arrondissement){
            return zonesInterventionsRepo.findCommunes(region, departement, arrondissement);
        }

         @GetMapping("/regions")
            @ResponseBody
            public List<String> getRegions() {
                return zonesInterventionsService.regions();
            }

            @GetMapping("/departements")
            @ResponseBody
            public List<String> getDepartements(@RequestParam String region) {
                return zonesInterventionsService.departements(region);
            }

            @GetMapping("/arrondissements")
            @ResponseBody
            public List<String> getArrondissements(@RequestParam String region, @RequestParam String departement) {
                return zonesInterventionsService.arrondissements(region, departement);
            }

            @GetMapping("/communes")
            @ResponseBody
            public List<String> getCommunes(@RequestParam String region, @RequestParam String departement, @RequestParam String arrondissement) {
                return zonesInterventionsService.communes(region, departement, arrondissement);
            }