package com.tecsup.SaborGournet.service.impl;

import com.tecsup.SaborGournet.dto.ClienteForm;
import com.tecsup.SaborGournet.entity.Bitacora;
import com.tecsup.SaborGournet.entity.Cliente;
import com.tecsup.SaborGournet.entity.Usuario;
import com.tecsup.SaborGournet.repository.BitacoraRepository;
import com.tecsup.SaborGournet.repository.ClienteRepository;
import com.tecsup.SaborGournet.repository.UsuarioRepository;
import com.tecsup.SaborGournet.service.ClienteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final BitacoraRepository bitacoraRepository;
    private final UsuarioRepository usuarioRepository;

    public ClienteServiceImpl(ClienteRepository clienteRepository, BitacoraRepository bitacoraRepository, UsuarioRepository usuarioRepository) {
        this.clienteRepository = clienteRepository;
        this.bitacoraRepository = bitacoraRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public Page<Cliente> listar(Pageable pageable) {
        return clienteRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public Cliente crear(ClienteForm form, String actorUsername) {
        Cliente c = new Cliente();
        c.setDni(form.getDni());
        c.setNombres(form.getNombres());
        c.setApellidos(form.getApellidos());
        c.setTelefono(form.getTelefono());
        c.setCorreo(form.getCorreo());
        Cliente saved = clienteRepository.save(c);
        registrarBitacora(actorUsername, "Cliente", "CREAR", "Crear cliente " + saved.getId());
        return saved;
    }

    @Override
    @Transactional
    public Cliente actualizar(Long id, ClienteForm form, String actorUsername) {
        Cliente c = clienteRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
        c.setDni(form.getDni());
        c.setNombres(form.getNombres());
        c.setApellidos(form.getApellidos());
        c.setTelefono(form.getTelefono());
        c.setCorreo(form.getCorreo());
        Cliente saved = clienteRepository.save(c);
        registrarBitacora(actorUsername, "Cliente", "ACTUALIZAR", "Actualizar cliente " + saved.getId());
        return saved;
    }

    @Override
    @Transactional
    public void inactivar(Long id, String actorUsername) {
        Cliente c = clienteRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
        c.setEstado(Cliente.Estado.INACTIVO);
        clienteRepository.save(c);
        registrarBitacora(actorUsername, "Cliente", "INACTIVAR", "Inactivar cliente " + id);
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return clienteRepository.findById(id);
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
