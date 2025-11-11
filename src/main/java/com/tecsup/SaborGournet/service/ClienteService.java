package com.tecsup.SaborGournet.service;

import com.tecsup.SaborGournet.dto.ClienteForm;
import com.tecsup.SaborGournet.entity.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ClienteService {
    Page<Cliente> listar(Pageable pageable);
    Cliente crear(ClienteForm form, String actorUsername);
    Cliente actualizar(Long id, ClienteForm form, String actorUsername);
    void inactivar(Long id, String actorUsername);
    Optional<Cliente> buscarPorId(Long id);
}
