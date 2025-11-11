package com.tecsup.SaborGournet.service;

import com.tecsup.SaborGournet.dto.UsuarioForm;
import com.tecsup.SaborGournet.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface UsuarioService {
    Page<Usuario> listar(Pageable pageable);
    Usuario crear(UsuarioForm form, String actorUsername);
    Usuario actualizar(Long id, UsuarioForm form, String actorUsername);
    void inactivar(Long id, String actorUsername);
    Optional<Usuario> buscarPorId(Long id);
}
