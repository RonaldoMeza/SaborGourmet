package com.tecsup.SaborGournet.service.impl;

import com.tecsup.SaborGournet.dto.UsuarioForm;
import com.tecsup.SaborGournet.entity.Bitacora;
import com.tecsup.SaborGournet.entity.Usuario;
import com.tecsup.SaborGournet.repository.BitacoraRepository;
import com.tecsup.SaborGournet.repository.UsuarioRepository;
import com.tecsup.SaborGournet.service.UsuarioService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BitacoraRepository bitacoraRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, BitacoraRepository bitacoraRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.bitacoraRepository = bitacoraRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Page<Usuario> listar(Pageable pageable) {
        return usuarioRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public Usuario crear(UsuarioForm form, String actorUsername) {
        Usuario u = new Usuario();
        u.setCorreo(form.getCorreo());
        u.setPassword(passwordEncoder.encode(form.getPassword()));
        u.setRol(form.getRol());
        Usuario saved = usuarioRepository.save(u);
        registrarBitacora(actorUsername, "Usuario", "CREAR", "Crear usuario " + saved.getCorreo());
        return saved;
    }

    @Override
    @Transactional
    public Usuario actualizar(Long id, UsuarioForm form, String actorUsername) {
        Usuario u = usuarioRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        u.setCorreo(form.getCorreo());
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            u.setPassword(passwordEncoder.encode(form.getPassword()));
        }
        u.setRol(form.getRol());
        Usuario saved = usuarioRepository.save(u);
        registrarBitacora(actorUsername, "Usuario", "ACTUALIZAR", "Actualizar usuario " + saved.getCorreo());
        return saved;
    }

    @Override
    @Transactional
    public void inactivar(Long id, String actorUsername) {
        Usuario u = usuarioRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        u.setEstado(Usuario.Estado.INACTIVO);
        usuarioRepository.save(u);
        registrarBitacora(actorUsername, "Usuario", "INACTIVAR", "Inactivar usuario " + u.getCorreo());
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    private void registrarBitacora(String actorUsername, String entidad, String accion, String descripcion) {
        Bitacora b = new Bitacora();
        if (actorUsername != null) {
            Optional<Usuario> u = usuarioRepository.findByCorreo(actorUsername);
            u.ifPresent(b::setUsuario);
        }
        b.setEntidad(entidad);
        b.setAccion(accion);
        b.setDescripcion(descripcion);
        bitacoraRepository.save(b);
    }
}
