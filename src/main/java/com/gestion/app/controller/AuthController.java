package com.gestion.app.controller;

import com.gestion.app.model.PermissionCode;
import com.gestion.app.model.Roles;
import com.gestion.app.model.User;
import com.gestion.app.service.DashboardService;
import com.gestion.app.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class AuthController {

    private final UserService userService;
    private final DashboardService dashboardService;

    public AuthController(UserService userService, DashboardService dashboardService) {
        this.userService = userService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/login")
    public String login(Model model, HttpSession session) {
        model.addAttribute("inactif", session.getAttribute("inactif"));
        return "auth/login";
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "auth/403";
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
            session.setAttribute("username", user.getFirstName()+" "+user.getLastName());
            session.setAttribute("id", user.getId());
            session.setAttribute("role", user.getRole());
            session.setAttribute("admin", user.isAdmin());
            session.setAttribute("inactif", false);
            return "redirect:/dashboard";
        } else{
            session.removeAttribute("username");
            session.setAttribute("inactif", true);
            return "redirect:/login";
        }
    }

    @PostMapping("/users/ajout")
    @PreAuthorize("hasAuthority('UTILISATEURS_AJOUTER')")
    public String registerUser(@Valid @ModelAttribute("user") User user, BindingResult result, RedirectAttributes redirectAttributes) {
        user.setPassword("Passer123");
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur sur la requête");
        } try {
            Long id = userService.registerNewUser(user).getId();
            redirectAttributes.addFlashAttribute("selectedId", id);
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
    @PreAuthorize("hasAuthority('UTILISATEURS_CONSULTER')")
    public String users(Model modal, HttpSession session){
       modal.addAttribute("users", userService.users((Long)session.getAttribute("id")));
       modal.addAttribute("user", new User());
        return "auth/users";
    }

    @ResponseBody
    @GetMapping("/utilisateurs")
    @PreAuthorize("hasAuthority('UTILISATEURS_CONSULTER')")
    public List<User> utilisateurs(HttpSession session){
        return userService.users((Long)session.getAttribute("id"));
    }

    @PostMapping("/users/modif")
    @PreAuthorize("hasAuthority('UTILISATEURS_MODIFIER')")
    public String update_user(@RequestParam Long id, @RequestParam String firstName, @RequestParam String lastName,
                              @RequestParam String username, @RequestParam String phone, @RequestParam Roles role,
                              @RequestParam(defaultValue = "false") boolean resetPassword, RedirectAttributes redirectAttributes){
        try{
            userService.update_user(id, firstName, lastName, username, phone, role, resetPassword);
            redirectAttributes.addFlashAttribute("selectedId", id);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès");
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur : Ce email a déjà un compte");
        } catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "La modification n'a pas pu être appliquée");
        }
        return "redirect:/users";
    }

    @PostMapping("/users/update_profile")
    public String update_profile(@RequestParam Long id, @RequestParam String username, @RequestParam String phone,
                              @RequestParam String firstName,  @RequestParam String lastName, @RequestParam String oldPass,
                              @RequestParam String newPass, RedirectAttributes redirectAttributes, HttpSession session){
        try{
            userService.update_user(id, username, firstName, lastName, phone, oldPass, newPass);
            redirectAttributes.addFlashAttribute("successMessage", "Modification enregistrée avec succès");
            session.setAttribute("username", firstName+" "+lastName);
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

    @ResponseBody
    @PostMapping("/changestatus")
    @PreAuthorize("hasAuthority('UTILISATEURS_SUIVRE')")
    public void updateStatus(@RequestParam boolean actif, @RequestParam Long id) {
        userService.updateStatus(actif, id);
    }

    @PostMapping("/users/suppression")
    @PreAuthorize("hasAuthority('UTILISATEURS_SUPPRIMER')")
    public String delete_user(@RequestParam Long id, RedirectAttributes redirectAttributes){
        try{
            userService.delete_user(id);
            redirectAttributes.addFlashAttribute("successMessage", "Suppression effectuée avec succès.");
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Échec de la suppression. Veuillez réessayer.");
        }
        return "redirect:/users";
    }

    @ResponseBody
    @GetMapping("/permissions/catalogue")
    @PreAuthorize("hasAuthority('UTILISATEURS_CONSULTER')")
    public Set<PermissionCode> getCatalogue() {
        return Set.copyOf(Arrays.asList(PermissionCode.values()));
    }

    @ResponseBody
    @GetMapping("/{userId}/permissions")
    @PreAuthorize("hasAuthority('UTILISATEURS_CONSULTER')")
    public Set<PermissionCode> getPermissions(@PathVariable Long userId) {
        return userService.getPermissions(userId);
    }

    @ResponseBody
    @PutMapping("/{userId}/permissions")
    @PreAuthorize("hasAuthority('UTILISATEURS_SUIVRE')")
    public Set<PermissionCode> remplacerPermissions(@PathVariable Long userId, @RequestBody Set<PermissionCode> permissions) {
        return userService.remplacerPermissions(userId, permissions);
    }
    @ResponseBody
    @PostMapping("/{userId}/permissions/{permission}")
    @PreAuthorize("hasAuthority('UTILISATEURS_SUIVRE')")
    public Set<PermissionCode> ajouterPermission(@PathVariable Long userId, @PathVariable PermissionCode permission) {
        return userService.ajouterPermission(userId, permission);
    }
    @ResponseBody
    @DeleteMapping("/{userId}/permissions/{permission}")
    @PreAuthorize("hasAuthority('UTILISATEURS_SUIVRE')")
    public Set<PermissionCode> retirerPermission(@PathVariable Long userId, @PathVariable PermissionCode permission) {
        return userService.retirerPermission(userId, permission);
    }
}