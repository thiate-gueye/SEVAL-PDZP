package com.gestion.app.exception;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final String MSG_INTEGRITY = "Erreur : cet enregistrement est déjà utilisé ou existe déjà.";
    private static final String MSG_GENERIC = "Une erreur inattendue est survenue. Veuillez réessayer.";

    private boolean wantsJson(Exception e) {
        for (StackTraceElement ste : e.getStackTrace()) {
            try {
                Class<?> clazz = Class.forName(ste.getClassName());
                if (clazz.isAnnotationPresent(org.springframework.web.bind.annotation.ResponseBody.class)) {
                    return true;
                }
            } catch (ClassNotFoundException ignored) {
                // classe non chargeable : on continue
            }
        }
        return false;
    }

    private Object json(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "success", false,
                "message", message
        ));
    }

    @ExceptionHandler({BusinessException.class, jakarta.persistence.EntityNotFoundException.class})
    public Object handleBusiness(Exception e, RedirectAttributes redirectAttributes) {
        log.warn("Erreur métier : {}", e.getMessage());
        if (wantsJson(e)) return json(HttpStatus.BAD_REQUEST, e.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return new ModelAndView("redirect:/403");
    }

    @ExceptionHandler({ConstraintViolationException.class, DataIntegrityViolationException.class})
    public Object handleIntegrity(Exception e, RedirectAttributes redirectAttributes) {
        log.warn("Violation d'intégrité : {}", e.getMessage());
        if (wantsJson(e)) return json(HttpStatus.CONFLICT, MSG_INTEGRITY);
        redirectAttributes.addFlashAttribute("errorMessage", MSG_INTEGRITY);
        return new ModelAndView("redirect:/403");
    }

    @ExceptionHandler(Exception.class)
    public Object handleGeneric(Exception e, RedirectAttributes redirectAttributes) {
        log.error("Erreur inattendue", e);
        if (wantsJson(e)) return json(HttpStatus.INTERNAL_SERVER_ERROR, MSG_GENERIC);
        redirectAttributes.addFlashAttribute("errorMessage", MSG_GENERIC);
        return new ModelAndView("redirect:/403");
    }
}
