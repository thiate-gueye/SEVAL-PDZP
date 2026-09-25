package com.gestion.app.controller;

import com.gestion.app.model.Roles;
import com.gestion.app.model.User;
import com.gestion.app.service.DashboardService;
import com.gestion.app.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
public class AuthController {

    private final UserService userService;
    private final DashboardService dashboardService;

    public AuthController(UserService userService, DashboardService dashboardService) {
        this.userService = userService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String register(HttpSession session, Model modal) {
        User user = userService.findUserById((Long)session.getAttribute("id"));
        modal.addAttribute("user", user);
        return "auth/register";
    }

    @GetMapping("/useractif")
    public String verifActifUser(HttpSession session) {
        User user = userService.findUserByUsername((String)session.getAttribute("username"));
        if(user.isActif()){
            session.removeAttribute("username");
            session.setAttribute("username", user.getFullName());
            session.setAttribute("id", user.getId());
            session.setAttribute("role", user.getRole());
            session.setAttribute("admin", user.isAdmin());
            return "redirect:/dashboard";
        }
        else{
            session.removeAttribute("username");
            return "redirect:/login?inactif=true";
        }
    }


    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user, BindingResult result, RedirectAttributes redirectAttributes) {
        user.setPassword("Passer123");
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur sur la requête");
        }
        try {
            userService.registerNewUser(user);
            redirectAttributes.addFlashAttribute("successMessage", "L'utilisateur a été ajouté avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/users";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model modal){
        List<Double> params = dashboardService.getParams();
        modal.addAttribute("params", params);
        return "dashboard";
    }

    @GetMapping("/users")
    public String users(Model modal, HttpSession session){
       modal.addAttribute("users", userService.users((Long)session.getAttribute("id")));
       modal.addAttribute("user", new User());
        return "auth/users";
    }

    @PostMapping("/users/modif")
    public String update_user(@RequestParam Long id, @RequestParam String fullName, @RequestParam String username, @RequestParam String phone,
                              @RequestParam Roles role, RedirectAttributes redirectAttributes){
        try{
            userService.update_user(id, fullName, username, phone, role);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès");
        }catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce email a déjà un compte");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n'a pas pu être appliquée");
        }
        return "redirect:/users";
    }

    @PostMapping("/users/update_profile")
    public String update_profile(@RequestParam Long id, @RequestParam String fullName, @RequestParam String username, @RequestParam String phone,
                              @RequestParam String oldPass, @RequestParam String newPass, RedirectAttributes redirectAttributes, HttpSession session){
        try{
            userService.update_user(id, fullName, username, phone, oldPass, newPass);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès");
            session.setAttribute("username", fullName);
            return "redirect:/dashboard";
        }catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            session.setAttribute("id", id);
            return "redirect:/register";
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n'a pas pu être appliquée");
            return "redirect:/register";
        }
    }

    @GetMapping("/changestatus")
    public ResponseEntity<?> updateStatus(@RequestParam boolean actif, @RequestParam Long id) {
        User user = userService.updateStatus(actif, id);
        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "actif", user.isActif(),
                "label", user.isActif() ? "Désactiver" : "Activer",
                "status", user.isActif() ? "Statut : ✅ Actif" : "Statut : ❌ Inactif"));
    }

    @PostMapping("/users/reset")
    public String reset_user(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            userService.reset_user(id);
            redirectAttributes.addFlashAttribute("successMessage", "Mot de passe réinitialisé avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de la réinitialisation. Veuillez réessayer.");
        }
        return "redirect:/users";
    }

    @PostMapping("/users/suppression")
    public String delete_user(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            userService.delete_user(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/users";
    }
}