package com.tecsup.SaborGournet.config;

import com.tecsup.SaborGournet.entity.Usuario;
import com.tecsup.SaborGournet.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class StartupUserInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@saborgourmet.com}")
    private String adminEmail;
    @Value("${app.admin.password:password}")
    private String adminPassword;

    @Value("${app.mozo.email:mozo1@saborgourmet.com}")
    private String mozoEmail;
    @Value("${app.mozo.password:password}")
    private String mozoPassword;

    public StartupUserInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        upsertUser(adminEmail, adminPassword, Usuario.Rol.ADMIN);
        upsertUser(mozoEmail, mozoPassword, Usuario.Rol.MOZO);
    }

    private void upsertUser(String correo, String rawPassword, Usuario.Rol rol) {
        Usuario user = usuarioRepository.findByCorreo(correo).orElseGet(Usuario::new);
        user.setCorreo(correo);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRol(rol);
        user.setEstado(Usuario.Estado.ACTIVO);
        usuarioRepository.save(user);
    }
}
