package com.tecsup.SaborGournet.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDuplicateKey(DataIntegrityViolationException ex, HttpServletRequest request, RedirectAttributes ra) {
        ra.addFlashAttribute("error", "Error de datos duplicados (409): " + mensajeUsuario(ex));
        return redir(request);
    }

    @ExceptionHandler(MesaNoDisponibleException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleMesaNoDisponible(MesaNoDisponibleException ex, HttpServletRequest request, RedirectAttributes ra) {
        ra.addFlashAttribute("error", ex.getMessage());
        return redir(request);
    }

    @ExceptionHandler(ConcurrencyConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleLock(ConcurrencyConflictException ex, HttpServletRequest request, RedirectAttributes ra) {
        ra.addFlashAttribute("error", "Conflicto de concurrencia. Intente nuevamente.");
        return redir(request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleForbidden(AccessDeniedException ex, Model model) {
        model.addAttribute("error", "Acceso no autorizado (403)");
        return "error/403";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBadRequest(IllegalArgumentException ex, HttpServletRequest request, RedirectAttributes ra) {
        ra.addFlashAttribute("error", ex.getMessage());
        return redir(request);
    }

    private String redir(HttpServletRequest request) {
        String ref = request.getHeader("Referer");
        if (ref != null && !ref.isBlank()) {
            return "redirect:" + ref;
        }
        return "redirect:/";
    }

    private String mensajeUsuario(Exception ex) {
        String m = ex.getMessage();
        if (m == null) return "";
        if (m.contains("cliente") && m.contains("dni")) return "DNI repetido";
        if (m.contains("mesa") && m.contains("numero")) return "Número de mesa repetido";
        return m;
    }
}
