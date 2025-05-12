package com.gestion.app.controller;

import com.gestion.app.model.*;
import com.gestion.app.repository.*;
import com.gestion.app.util.ExportUtil;
import com.gestion.app.util.ImportUtil;

import com.itextpdf.text.DocumentException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class ExportImportController {

    private final MarcheTravauxRepository marcheTravauxRepository;
    private final MarcheFournituresRepository marcheFournituresRepository;
    private final MarcheConsultanceRepository marcheConsultanceRepository;
    private final ActiviteRepository activiteRepository;
    private final FormationRepository formationRepository;
    private final ResultatRepository resultatRepository;
    private final DecaissementRepository decaissementRepository;

    public ExportImportController(
            MarcheTravauxRepository marcheTravauxRepository,
            MarcheFournituresRepository marcheFournituresRepository,
            MarcheConsultanceRepository marcheConsultanceRepository,
            ActiviteRepository activiteRepository,
            FormationRepository formationRepository,
            ResultatRepository resultatRepository,
            DecaissementRepository decaissementRepository) {
        this.marcheTravauxRepository = marcheTravauxRepository;
        this.marcheFournituresRepository = marcheFournituresRepository;
        this.marcheConsultanceRepository = marcheConsultanceRepository;
        this.activiteRepository = activiteRepository;
        this.formationRepository = formationRepository;
        this.resultatRepository = resultatRepository;
        this.decaissementRepository = decaissementRepository;
    }

    // Export dashboard data
    @GetMapping("/export/dashboard")
    public ResponseEntity<byte[]> exportDashboard(@RequestParam("format") String format) {
        try {
            String filename = "dashboard_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            HttpHeaders headers = new HttpHeaders();
            
            // Prepare data for export
            List<String> headerss = new ArrayList<>();
            headerss.add("Type");
            headerss.add("Nombre");
            
            List<List<Object>> data = new ArrayList<>();
            data.add(List.of("Marchés Travaux", marcheTravauxRepository.count()));
            data.add(List.of("Marchés Fournitures", marcheFournituresRepository.count()));
            data.add(List.of("Marchés Consultances", marcheConsultanceRepository.count()));
            data.add(List.of("Activités", activiteRepository.count()));
            data.add(List.of("Formations", formationRepository.count()));
            data.add(List.of("Résultats", resultatRepository.count()));
            data.add(List.of("Décaissements", decaissementRepository.count()));
            
            byte[] content;
            
            switch (format.toLowerCase()) {
                case "xlsx":
                    headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
                    headers.setContentDispositionFormData("attachment", filename + ".xlsx");
                    ByteArrayOutputStream excelOut = ExportUtil.exportToExcel("Dashboard", headerss, data);
                    content = excelOut.toByteArray();
                    break;
                    
                case "csv":
                    headers.setContentType(MediaType.parseMediaType("text/csv"));
                    headers.setContentDispositionFormData("attachment", filename + ".csv");
                    
                    List<String[]> csvData = new ArrayList<>();
                    csvData.add(headerss.toArray(new String[0]));
                    for (List<Object> row : data) {
                        String[] csvRow = new String[row.size()];
                        for (int i = 0; i < row.size(); i++) {
                            csvRow[i] = row.get(i).toString();
                        }
                        csvData.add(csvRow);
                    }
                    
                    StringWriter csvOut = ExportUtil.exportToCsv(csvData);
                    content = csvOut.toString().getBytes();
                    break;
                    
                case "docx":
                    headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
                    headers.setContentDispositionFormData("attachment", filename + ".docx");
                    ByteArrayOutputStream wordOut = ExportUtil.exportToWord("Tableau de Bord", headerss, data);
                    content = wordOut.toByteArray();
                    break;
                    
                default:
                    return ResponseEntity.badRequest().build();
            }
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(content);
            
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // Export specific data (e.g., marchés travaux)
    @GetMapping("/export/{entity}")
    public ResponseEntity<byte[]> exportEntity(@PathVariable("entity") String entity, @RequestParam("format") String format) {
        try {
            String filename = entity + "_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            HttpHeaders headers = new HttpHeaders();
            
            List<String> columnHeaders = new ArrayList<>();
            List<List<Object>> data = new ArrayList<>();
            String title = "";
            
            // Prepare data based on entity type
            switch (entity) {
                case "marches-travaux":
                    title = "Marchés Travaux";
                    columnHeaders = List.of("Référence", "Titre", "Description", "Montant", "Date Début", "Date Fin", "Statut", "Lieu Exécution", "Type Travaux");
                    data = prepareTravauxData();
                    break;
                    
                case "marches-fournitures":
                    title = "Marchés Fournitures";
                    columnHeaders = List.of("Référence", "Titre", "Description", "Montant", "Date Début", "Date Fin", "Statut", "Lieu Livraison", "Fournisseur");
                    data = prepareFournituresData();
                    break;
                    
                case "marches-consultances":
                    title = "Marchés Consultances";
                    columnHeaders = List.of("Référence", "Titre", "Description", "Montant", "Date Début", "Date Fin", "Statut", "Type Consultation", "Expert Principal");
                    data = prepareConsultancesData();
                    break;
                    
                // Add cases for other entities
                    
                default:
                    return ResponseEntity.badRequest().build();
            }
            
            byte[] content;
            
            switch (format.toLowerCase()) {
                case "xlsx":
                    headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
                    headers.setContentDispositionFormData("attachment", filename + ".xlsx");
                    ByteArrayOutputStream excelOut = ExportUtil.exportToExcel(title, columnHeaders, data);
                    content = excelOut.toByteArray();
                    break;
                    
                case "csv":
                    headers.setContentType(MediaType.parseMediaType("text/csv"));
                    headers.setContentDispositionFormData("attachment", filename + ".csv");
                    
                    List<String[]> csvData = new ArrayList<>();
                    csvData.add(columnHeaders.toArray(new String[0]));
                    for (List<Object> row : data) {
                        String[] csvRow = new String[row.size()];
                        for (int i = 0; i < row.size(); i++) {
                            Object val = row.get(i);
                            csvRow[i] = (val != null) ? val.toString() : "";
                        }
                        csvData.add(csvRow);
                    }
                    
                    StringWriter csvOut = ExportUtil.exportToCsv(csvData);
                    content = csvOut.toString().getBytes();
                    break;

                case "docx":
                    headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
                    headers.setContentDispositionFormData("attachment", filename + ".docx");
                    ByteArrayOutputStream wordOut = ExportUtil.exportToWord(title, columnHeaders, data);
                    content = wordOut.toByteArray();
                    break;
                    
                default:
                    return ResponseEntity.badRequest().build();
            }
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(content);
            
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // Import data
    @PostMapping("/import/{entity}")
    public String importData(@PathVariable("entity") String entity, 
                             @RequestParam("file") MultipartFile file,
                             RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Veuillez sélectionner un fichier à importer.");
            return "redirect:/planifications/" + entity.replace('-', '/');
        }
        
        try {
            List<Map<String, Object>> importedData = ImportUtil.importFromExcel(file);
            
            // Process imported data based on entity type
            switch (entity) {
                case "marches-travaux":
                    importTravauxData(importedData);
                    break;
                    
                case "marches-fournitures":
                    importFournituresData(importedData);
                    break;
                    
                case "marches-consultances":
                    importConsultancesData(importedData);
                    break;
                    
                // Add cases for other entities
                    
                default:
                    redirectAttributes.addFlashAttribute("errorMessage", "Type d'entité non pris en charge pour l'importation.");
                    return "redirect:/dashboard";
            }
            
            redirectAttributes.addFlashAttribute("successMessage", "Données importées avec succès.");
            return "redirect:/planifications/" + entity.replace('-', '/');
            
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de l'importation des données: " + e.getMessage());
            return "redirect:/planifications/" + entity.replace('-', '/');
        }
    }
    
    // Helper methods to prepare data for export
    private List<List<Object>> prepareTravauxData() {
        List<List<Object>> data = new ArrayList<>();
        List<MarcheTravaux> marches = marcheTravauxRepository.findAll();
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (MarcheTravaux marche : marches) {
            List<Object> row = new ArrayList<>();
            row.add(marche.getReference());
            row.add(marche.getTitre());
            row.add(marche.getDescription());
            row.add(marche.getMontant());
            row.add(marche.getDateDebut() != null ? marche.getDateDebut().format(dateFormatter) : "");
            row.add(marche.getDateFin() != null ? marche.getDateFin().format(dateFormatter) : "");
            row.add(marche.getStatut().toString());
            row.add(marche.getLieuExecution());
            row.add(marche.getTypeTravaux());
            data.add(row);
        }
        
        return data;
    }
    
    private List<List<Object>> prepareFournituresData() {
        List<List<Object>> data = new ArrayList<>();
        List<MarcheFournitures> marches = marcheFournituresRepository.findAll();
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (MarcheFournitures marche : marches) {
            List<Object> row = new ArrayList<>();
            row.add(marche.getReference());
            row.add(marche.getTitre());
            row.add(marche.getDescription());
            row.add(marche.getMontant());
            row.add(marche.getDateDebut() != null ? marche.getDateDebut().format(dateFormatter) : "");
            row.add(marche.getDateFin() != null ? marche.getDateFin().format(dateFormatter) : "");
            row.add(marche.getStatut().toString());
            row.add(marche.getLieuLivraison());
            row.add(marche.getFournisseur());
            data.add(row);
        }
        
        return data;
    }
    
    private List<List<Object>> prepareConsultancesData() {
        List<List<Object>> data = new ArrayList<>();
        List<MarcheConsultance> marches = marcheConsultanceRepository.findAll();
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (MarcheConsultance marche : marches) {
            List<Object> row = new ArrayList<>();
            row.add(marche.getReference());
            row.add(marche.getTitre());
            row.add(marche.getDescription());
            row.add(marche.getMontant());
            row.add(marche.getDateDebut() != null ? marche.getDateDebut().format(dateFormatter) : "");
            row.add(marche.getDateFin() != null ? marche.getDateFin().format(dateFormatter) : "");
            row.add(marche.getStatut().toString());
            row.add(marche.getTypeConsultation());
            row.add(marche.getExpertPrincipal());
            data.add(row);
        }
        
        return data;
    }
    
    // Helper methods to import data
    private void importTravauxData(List<Map<String, Object>> data) {
        for (Map<String, Object> row : data) {
            MarcheTravaux marche = new MarcheTravaux();
            marche.setReference((String) row.get("Référence"));
            marche.setTitre((String) row.get("Titre"));
            marche.setDescription((String) row.get("Description"));
            
            if (row.get("Montant") instanceof Number) {
                marche.setMontant(java.math.BigDecimal.valueOf(((Number) row.get("Montant")).doubleValue()));
            }
            
            // Parse dates
            String dateDebut = (String) row.get("Date Début");
            String dateFin = (String) row.get("Date Fin");
            
            if (dateDebut != null && !dateDebut.isEmpty()) {
                marche.setDateDebut(LocalDate.parse(dateDebut, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            
            if (dateFin != null && !dateFin.isEmpty()) {
                marche.setDateFin(LocalDate.parse(dateFin, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            
            // Parse statut
            String statut = (String) row.get("Statut");
            if (statut != null && !statut.isEmpty()) {
                marche.setStatut(MarcheBase.StatutMarche.valueOf(statut));
            }
            
            marche.setLieuExecution((String) row.get("Lieu Exécution"));
            marche.setTypeTravaux((String) row.get("Type Travaux"));
            
            marcheTravauxRepository.save(marche);
        }
    }
    
    private void importFournituresData(List<Map<String, Object>> data) {
        for (Map<String, Object> row : data) {
            MarcheFournitures marche = new MarcheFournitures();
            marche.setReference((String) row.get("Référence"));
            marche.setTitre((String) row.get("Titre"));
            marche.setDescription((String) row.get("Description"));
            
            if (row.get("Montant") instanceof Number) {
                marche.setMontant(java.math.BigDecimal.valueOf(((Number) row.get("Montant")).doubleValue()));
            }
            
            // Parse dates
            String dateDebut = (String) row.get("Date Début");
            String dateFin = (String) row.get("Date Fin");
            
            if (dateDebut != null && !dateDebut.isEmpty()) {
                marche.setDateDebut(LocalDate.parse(dateDebut, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            
            if (dateFin != null && !dateFin.isEmpty()) {
                marche.setDateFin(LocalDate.parse(dateFin, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            
            // Parse statut
            String statut = (String) row.get("Statut");
            if (statut != null && !statut.isEmpty()) {
                marche.setStatut(MarcheBase.StatutMarche.valueOf(statut));
            }
            
            marche.setLieuLivraison((String) row.get("Lieu Livraison"));
            marche.setFournisseur((String) row.get("Fournisseur"));
            
            marcheFournituresRepository.save(marche);
        }
    }
    
    private void importConsultancesData(List<Map<String, Object>> data) {
        for (Map<String, Object> row : data) {
            MarcheConsultance marche = new MarcheConsultance();
            marche.setReference((String) row.get("Référence"));
            marche.setTitre((String) row.get("Titre"));
            marche.setDescription((String) row.get("Description"));
            
            if (row.get("Montant") instanceof Number) {
                marche.setMontant(java.math.BigDecimal.valueOf(((Number) row.get("Montant")).doubleValue()));
            }
            
            // Parse dates
            String dateDebut = (String) row.get("Date Début");
            String dateFin = (String) row.get("Date Fin");
            
            if (dateDebut != null && !dateDebut.isEmpty()) {
                marche.setDateDebut(LocalDate.parse(dateDebut, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            
            if (dateFin != null && !dateFin.isEmpty()) {
                marche.setDateFin(LocalDate.parse(dateFin, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            
            // Parse statut
            String statut = (String) row.get("Statut");
            if (statut != null && !statut.isEmpty()) {
                marche.setStatut(MarcheBase.StatutMarche.valueOf(statut));
            }
            
            marche.setTypeConsultation((String) row.get("Type Consultation"));
            marche.setExpertPrincipal((String) row.get("Expert Principal"));
            
            marcheConsultanceRepository.save(marche);
        }
    }
}