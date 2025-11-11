package com.tecsup.SaborGournet.service.impl;

import com.tecsup.SaborGournet.dto.MesaForm;
import com.tecsup.SaborGournet.entity.Bitacora;
import com.tecsup.SaborGournet.entity.Cliente;
import com.tecsup.SaborGournet.entity.Mesa;
import com.tecsup.SaborGournet.entity.Usuario;
import com.tecsup.SaborGournet.exception.ConcurrencyConflictException;
import com.tecsup.SaborGournet.exception.MesaNoDisponibleException;
import com.tecsup.SaborGournet.repository.BitacoraRepository;
import com.tecsup.SaborGournet.repository.ClienteRepository;
import com.tecsup.SaborGournet.repository.MesaRepository;
import com.tecsup.SaborGournet.repository.UsuarioRepository;
import com.tecsup.SaborGournet.service.MesaService;
import jakarta.persistence.LockTimeoutException;
import jakarta.persistence.PessimisticLockException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class MesaServiceImpl implements MesaService {

    private final MesaRepository mesaRepository;
    private final BitacoraRepository bitacoraRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;

    public MesaServiceImpl(MesaRepository mesaRepository, BitacoraRepository bitacoraRepository, 
                          UsuarioRepository usuarioRepository, ClienteRepository clienteRepository) {
        this.mesaRepository = mesaRepository;
        this.bitacoraRepository = bitacoraRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
    }

    @Override
    public Page<Mesa> listar(Pageable pageable) {
        return mesaRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public Mesa crear(MesaForm form, String actorUsername) {
        Mesa m = new Mesa();
        m.setNumero(form.getNumero());
        m.setCapacidad(form.getCapacidad());
        Mesa saved = mesaRepository.save(m);
        registrarBitacora(actorUsername, "Mesa", "CREAR", "Crear mesa " + saved.getNumero());
        return saved;
    }

    @Override
    @Transactional
    public Mesa actualizar(Long id, MesaForm form, String actorUsername) {
        Mesa m = mesaRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada"));
        m.setNumero(form.getNumero());
        m.setCapacidad(form.getCapacidad());
        Mesa saved = mesaRepository.save(m);
        registrarBitacora(actorUsername, "Mesa", "EDITAR", "Editar mesa " + saved.getNumero());
        return saved;
    }

    @Override
    @Transactional
    public void asignarMesa(Long idMesa, Long idCliente, String actorUsername) {
        try {
            Mesa mesa = mesaRepository.findByIdForUpdate(idMesa)
                    .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada"));
            if (mesa.getEstado() != Mesa.Estado.DISPONIBLE) {
                throw new MesaNoDisponibleException("La mesa ya no está disponible. Actualice la lista.");
            }
            
            // Asignar cliente si se proporcionó ID
            if (idCliente != null) {
                Cliente cliente = clienteRepository.findById(idCliente)
                        .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
                
                // Verificar que el cliente esté activo
                if (cliente.getEstado() != Cliente.Estado.ACTIVO) {
                    throw new IllegalArgumentException("El cliente seleccionado está inactivo y no puede ser asignado");
                }
                
                mesa.setCliente(cliente);
            } else {
                mesa.setCliente(null); // Atención rápida sin cliente
            }
            
            mesa.setEstado(Mesa.Estado.OCUPADA);
            mesaRepository.save(mesa);
            
            String clienteInfo = idCliente != null ? 
                " a cliente " + mesa.getCliente().getNombres() + " " + mesa.getCliente().getApellidos() + " (DNI: " + mesa.getCliente().getDni() + ")" : 
                " sin cliente (atención rápida)";
            registrarBitacora(actorUsername, "Mesa", "ASIGNAR", "Asignar mesa " + mesa.getNumero() + clienteInfo);
        } catch (PessimisticLockException | LockTimeoutException ex) {
            throw new ConcurrencyConflictException("Conflicto de concurrencia al asignar mesa", ex);
        }
    }

    @Override
    @Transactional
    public void liberarMesa(Long idMesa, String actorUsername) {
        Mesa mesa = mesaRepository.findByIdForUpdate(idMesa)
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada"));
        mesa.setEstado(Mesa.Estado.DISPONIBLE);
        mesa.setCliente(null); // Quitar cliente asignado
        mesaRepository.save(mesa);
        registrarBitacora(actorUsername, "Mesa", "LIBERAR", "Liberar mesa " + mesa.getNumero());
    }

    @Override
    public Optional<Mesa> buscarPorId(Long id) {
        return mesaRepository.findById(id);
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
