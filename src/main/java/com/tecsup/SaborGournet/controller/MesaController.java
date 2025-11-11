package com.tecsup.SaborGournet.controller;

import com.tecsup.SaborGournet.dto.MesaForm;
import com.tecsup.SaborGournet.entity.Cliente;
import com.tecsup.SaborGournet.entity.Mesa;
import com.tecsup.SaborGournet.service.MesaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/mesas")
public class MesaController {

    private final MesaService mesaService;
    private final com.tecsup.SaborGournet.service.ClienteService clienteService;

    public MesaController(MesaService mesaService, com.tecsup.SaborGournet.service.ClienteService clienteService) {
        this.mesaService = mesaService;
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model model) {
        Page<Mesa> mesas = mesaService.listar(PageRequest.of(page, size));
        model.addAttribute("mesas", mesas);
        return "mesas/list";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("mesaForm", new MesaForm());
        return "mesas/form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("mesaForm") MesaForm form,
                        BindingResult bindingResult,
                        Principal principal,
                        RedirectAttributes ra,
                        Model model) {
        if (bindingResult.hasErrors()) {
            return "mesas/form";
        }
        try {
            String actor = principal != null ? principal.getName() : null;
            mesaService.crear(form, actor);
            ra.addFlashAttribute("success", "Mesa creada correctamente");
            return "redirect:/mesas";
        } catch (Exception e) {
            // Manejar error de número de mesa duplicado
            if (e.getMessage() != null && e.getMessage().contains("Duplicate")) {
                model.addAttribute("error", "La mesa número " + form.getNumero() + " ya existe. Por favor, elige otro número.");
                return "mesas/form";
            }
            model.addAttribute("error", "Error al crear la mesa: " + e.getMessage());
            return "mesas/form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Mesa m = mesaService.buscarPorId(id).orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada"));
        MesaForm form = new MesaForm();
        form.setId(m.getId());
        form.setNumero(m.getNumero());
        form.setCapacidad(m.getCapacidad());
        model.addAttribute("mesaForm", form);
        return "mesas/form";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("mesaForm") MesaForm form,
                             BindingResult bindingResult,
                             Principal principal,
                             RedirectAttributes ra,
                             Model model) {
        if (bindingResult.hasErrors()) {
            return "mesas/form";
        }
        try {
            String actor = principal != null ? principal.getName() : null;
            mesaService.actualizar(id, form, actor);
            ra.addFlashAttribute("success", "Mesa actualizada correctamente");
            return "redirect:/mesas";
        } catch (Exception e) {
            // Manejar error de número de mesa duplicado
            if (e.getMessage() != null && e.getMessage().contains("Duplicate")) {
                model.addAttribute("error", "La mesa número " + form.getNumero() + " ya existe. Por favor, elige otro número.");
                return "mesas/form";
            }
            model.addAttribute("error", "Error al actualizar la mesa: " + e.getMessage());
            return "mesas/form";
        }
    }

    @GetMapping("/{id}/asignar")
    public String mostrarAsignar(@PathVariable Long id, Model model) {
        Mesa mesa = mesaService.buscarPorId(id).orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada"));
        model.addAttribute("mesa", mesa);
        // Cargar SOLO clientes ACTIVOS para el selector
        List<Cliente> clientesActivos = clienteService.listar(PageRequest.of(0, 100))
                .getContent()
                .stream()
                .filter(c -> c.getEstado() == Cliente.Estado.ACTIVO)
                .toList();
        model.addAttribute("clientes", clientesActivos);
        return "mesas/asignar";
    }

    @PostMapping("/{id}/asignar")
    public String asignar(@PathVariable("id") Long idMesa,
                          @RequestParam(value = "idCliente", required = false) Long idCliente,
                          Principal principal,
                          RedirectAttributes ra) {
        try {
            String actor = principal != null ? principal.getName() : null;
            mesaService.asignarMesa(idMesa, idCliente, actor);
            ra.addFlashAttribute("success", "Mesa asignada correctamente");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al asignar mesa: " + e.getMessage());
        }
        return "redirect:/dashboard/mozo";
    }

    @PostMapping("/{id}/liberar")
    public String liberar(@PathVariable("id") Long idMesa,
                          Principal principal,
                          RedirectAttributes ra) {
        String actor = principal != null ? principal.getName() : null;
        mesaService.liberarMesa(idMesa, actor);
        ra.addFlashAttribute("success", "Mesa liberada correctamente");
        return "redirect:/dashboard/mozo";
    }
}
