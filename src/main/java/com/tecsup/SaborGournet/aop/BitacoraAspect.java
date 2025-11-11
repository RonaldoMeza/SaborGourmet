package com.tecsup.SaborGournet.aop;

import com.tecsup.SaborGournet.entity.Bitacora;
import com.tecsup.SaborGournet.entity.Usuario;
import com.tecsup.SaborGournet.repository.BitacoraRepository;
import com.tecsup.SaborGournet.repository.UsuarioRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Aspect
@Component
public class BitacoraAspect {

    private final BitacoraRepository bitacoraRepository;
    private final UsuarioRepository usuarioRepository;

    public BitacoraAspect(BitacoraRepository bitacoraRepository, UsuarioRepository usuarioRepository) {
        this.bitacoraRepository = bitacoraRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Registra en bitácora automáticamente cualquier excepción que ocurra en los servicios
    @AfterThrowing(pointcut = "within(com.tecsup.SaborGournet.service.impl..*)", throwing = "ex")
    public void logServiceErrors(JoinPoint jp, Throwable ex) {
        try {
            String actorUsername = extractActorUsername(jp.getArgs());
            if (actorUsername == null || actorUsername.isBlank()) {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.isAuthenticated()) {
                    actorUsername = auth.getName();
                }
            }

            Bitacora b = new Bitacora();
            if (actorUsername != null && !actorUsername.isBlank()) {
                Optional<Usuario> u = usuarioRepository.findByCorreo(actorUsername);
                u.ifPresent(b::setUsuario);
            }

            String className = jp.getSignature().getDeclaringType().getSimpleName();
            String entidad = deriveEntidad(className);
            String metodo = jp.getSignature().getName();

            b.setEntidad(entidad);
            b.setAccion("ERROR");
            b.setDescripcion("Error en " + metodo + ": " + (ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName()));
            bitacoraRepository.save(b);
        } catch (Exception ignore) {
            // Evitar que el AOP afecte el flujo principal si falla el registro
        }
    }

    private String extractActorUsername(Object[] args) {
        if (args == null) return null;
        String candidate = null;
        for (Object arg : args) {
            if (arg instanceof String s) {
                candidate = s; // normalmente el último String es actorUsername
            }
        }
        return candidate;
    }

    private String deriveEntidad(String classSimpleName) {
        if (classSimpleName == null) return "Sistema";
        if (classSimpleName.contains("Mesa")) return "Mesa";
        if (classSimpleName.contains("Cliente")) return "Cliente";
        if (classSimpleName.contains("Usuario")) return "Usuario";
        return "Sistema";
    }
}
