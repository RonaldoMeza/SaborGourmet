package com.tecsup.SaborGournet.controller;

import com.tecsup.SaborGournet.entity.Mesa;
import com.tecsup.SaborGournet.service.ClienteService;
import com.tecsup.SaborGournet.service.MesaService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final MesaService mesaService;
    private final ClienteService clienteService;

    public DashboardController(MesaService mesaService, ClienteService clienteService) {
        this.mesaService = mesaService;
        this.clienteService = clienteService;
    }

    @GetMapping("/mozo")
    public String dashboardMozo(Model model) {
        // Vista en tiempo real de mesas para el mozo
        List<Mesa> todasMesas = mesaService.listar(PageRequest.of(0, 100)).getContent();
        long disponibles = todasMesas.stream().filter(m -> m.getEstado() == Mesa.Estado.DISPONIBLE).count();
        long ocupadas = todasMesas.stream().filter(m -> m.getEstado() == Mesa.Estado.OCUPADA).count();
        
        model.addAttribute("mesas", todasMesas);
        model.addAttribute("totalDisponibles", disponibles);
        model.addAttribute("totalOcupadas", ocupadas);
        model.addAttribute("clientes", clienteService.listar(PageRequest.of(0, 10)).getContent());
        return "dashboard/mozo";
    }

    @GetMapping("/admin")
    public String dashboardAdmin(Model model) {
        // Panel completo de administración
        List<Mesa> todasMesas = mesaService.listar(PageRequest.of(0, 100)).getContent();
        long disponibles = todasMesas.stream().filter(m -> m.getEstado() == Mesa.Estado.DISPONIBLE).count();
        long ocupadas = todasMesas.stream().filter(m -> m.getEstado() == Mesa.Estado.OCUPADA).count();
        
        model.addAttribute("totalMesas", todasMesas.size());
        model.addAttribute("totalDisponibles", disponibles);
        model.addAttribute("totalOcupadas", ocupadas);
        model.addAttribute("totalClientes", clienteService.listar(PageRequest.of(0, 1)).getTotalElements());
        return "dashboard/admin";
    }
}
