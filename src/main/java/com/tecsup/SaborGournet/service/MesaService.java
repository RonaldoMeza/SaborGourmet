package com.tecsup.SaborGournet.service;

import com.tecsup.SaborGournet.dto.MesaForm;
import com.tecsup.SaborGournet.entity.Mesa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface MesaService {
    Page<Mesa> listar(Pageable pageable);
    Mesa crear(MesaForm form, String actorUsername);
    Mesa actualizar(Long id, MesaForm form, String actorUsername);
    void asignarMesa(Long idMesa, Long idCliente, String actorUsername);
    void liberarMesa(Long idMesa, String actorUsername);
    Optional<Mesa> buscarPorId(Long id);
}
