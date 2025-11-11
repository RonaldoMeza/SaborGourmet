package com.tecsup.SaborGournet.controller;

import com.tecsup.SaborGournet.dto.ClienteForm;
import com.tecsup.SaborGournet.entity.Cliente;
import com.tecsup.SaborGournet.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model model) {
        Page<Cliente> clientes = clienteService.listar(PageRequest.of(page, size));
        model.addAttribute("clientes", clientes);
        return "clientes/list";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("clienteForm", new ClienteForm());
        return "clientes/form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("clienteForm") ClienteForm form,
                        BindingResult bindingResult,
                        Principal principal,
                        RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            return "clientes/form";
        }
        String actor = principal != null ? principal.getName() : null;
        clienteService.crear(form, actor);
        ra.addFlashAttribute("success", "Cliente creado correctamente");
        return "redirect:/clientes";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Cliente c = clienteService.buscarPorId(id).orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
        ClienteForm form = new ClienteForm();
        form.setId(c.getId());
        form.setDni(c.getDni());
        form.setNombres(c.getNombres());
        form.setApellidos(c.getApellidos());
        form.setTelefono(c.getTelefono());
        form.setCorreo(c.getCorreo());
        model.addAttribute("clienteForm", form);
        return "clientes/form";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("clienteForm") ClienteForm form,
                             BindingResult bindingResult,
                             Principal principal,
                             RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            return "clientes/form";
        }
        String actor = principal != null ? principal.getName() : null;
        clienteService.actualizar(id, form, actor);
        ra.addFlashAttribute("success", "Cliente actualizado correctamente");
        return "redirect:/clientes";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        String actor = principal != null ? principal.getName() : null;
        clienteService.inactivar(id, actor);
        ra.addFlashAttribute("success", "Cliente desactivado correctamente");
        return "redirect:/clientes";
    }

    @PostMapping("/{id}/activar")
    public String activar(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        String actor = principal != null ? principal.getName() : null;
        Cliente cliente = clienteService.buscarPorId(id)
            .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
        cliente.setEstado(Cliente.Estado.ACTIVO);
        // Usar actualizar pero necesitamos convertir a form
        ClienteForm form = new ClienteForm();
        form.setId(cliente.getId());
        form.setDni(cliente.getDni());
        form.setNombres(cliente.getNombres());
        form.setApellidos(cliente.getApellidos());
        form.setTelefono(cliente.getTelefono());
        form.setCorreo(cliente.getCorreo());
        clienteService.actualizar(id, form, actor);
        ra.addFlashAttribute("success", "Cliente activado correctamente");
        return "redirect:/clientes";
    }
}
