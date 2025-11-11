package com.tecsup.SaborGournet.service;

import com.tecsup.SaborGournet.entity.Bitacora;
import com.tecsup.SaborGournet.entity.Mesa;
import com.tecsup.SaborGournet.entity.Usuario;
import com.tecsup.SaborGournet.exception.ConcurrencyConflictException;
import com.tecsup.SaborGournet.exception.MesaNoDisponibleException;
import com.tecsup.SaborGournet.repository.BitacoraRepository;
import com.tecsup.SaborGournet.repository.ClienteRepository;
import com.tecsup.SaborGournet.repository.MesaRepository;
import com.tecsup.SaborGournet.repository.UsuarioRepository;
import com.tecsup.SaborGournet.service.impl.MesaServiceImpl;
import jakarta.persistence.PessimisticLockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MesaServiceImplTest {

    @Mock
    private MesaRepository mesaRepository;
    @Mock
    private BitacoraRepository bitacoraRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private MesaServiceImpl mesaService;

    @Captor
    ArgumentCaptor<Bitacora> bitacoraCaptor;

    @BeforeEach
    void setup() {
        mesaService = new MesaServiceImpl(mesaRepository, bitacoraRepository, usuarioRepository, clienteRepository);
    }

    @Test
    void asignarMesa_disponible_cambiaEstadoYRegistraBitacora() {
        Mesa mesa = new Mesa();
        mesa.setId(1L);
        mesa.setNumero(5);
        mesa.setCapacidad(4);
        mesa.setEstado(Mesa.Estado.DISPONIBLE);

        when(mesaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(mesa));
        Usuario u = new Usuario();
        u.setId(2L);
        u.setCorreo("mozo1@test.com");
        when(usuarioRepository.findByCorreo("mozo1@test.com")).thenReturn(Optional.of(u));

        mesaService.asignarMesa(1L, 99L, "mozo1@test.com");

        assertEquals(Mesa.Estado.OCUPADA, mesa.getEstado());
        verify(mesaRepository, times(1)).save(mesa);
        verify(bitacoraRepository).save(bitacoraCaptor.capture());
        Bitacora b = bitacoraCaptor.getValue();
        assertEquals("Mesa", b.getEntidad());
        assertEquals("ASIGNAR", b.getAccion());
    }

    @Test
    void asignarMesa_noDisponible_lanzaExcepcionYNoRegistra() {
        Mesa mesa = new Mesa();
        mesa.setId(1L);
        mesa.setNumero(5);
        mesa.setCapacidad(4);
        mesa.setEstado(Mesa.Estado.OCUPADA);
        when(mesaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(mesa));

        assertThrows(MesaNoDisponibleException.class, () -> mesaService.asignarMesa(1L, null, "mozo1"));
        verify(mesaRepository, never()).save(any());
        verify(bitacoraRepository, never()).save(any());
    }

    @Test
    void asignarMesa_bloqueoConcurrencia_manejaExcepcion() {
        when(mesaRepository.findByIdForUpdate(1L)).thenThrow(new PessimisticLockException("lock"));
        assertThrows(ConcurrencyConflictException.class, () -> mesaService.asignarMesa(1L, null, "mozo1"));
        verify(mesaRepository, never()).save(any());
        verify(bitacoraRepository, never()).save(any());
    }
}
