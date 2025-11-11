package com.tecsup.SaborGournet.controller;

import com.tecsup.SaborGournet.dto.UsuarioForm;
import com.tecsup.SaborGournet.entity.Usuario;
import com.tecsup.SaborGournet.service.UsuarioService;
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
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model model) {
        Page<Usuario> usuarios = usuarioService.listar(PageRequest.of(page, size));
        model.addAttribute("usuarios", usuarios);
        return "usuarios/list";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuarioForm", new UsuarioForm());
        model.addAttribute("roles", Usuario.Rol.values());
        return "usuarios/form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("usuarioForm") UsuarioForm form,
                        BindingResult bindingResult,
                        Model model,
                        Principal principal,
                        RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", Usuario.Rol.values());
            return "usuarios/form";
        }
        String actor = principal != null ? principal.getName() : null;
        usuarioService.crear(form, actor);
        ra.addFlashAttribute("success", "Usuario creado correctamente");
        return "redirect:/usuarios";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Usuario u = usuarioService.buscarPorId(id).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        UsuarioForm form = new UsuarioForm();
        form.setId(u.getId());
        form.setCorreo(u.getCorreo());
        form.setRol(u.getRol());
        model.addAttribute("usuarioForm", form);
        model.addAttribute("roles", Usuario.Rol.values());
        return "usuarios/form";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("usuarioForm") UsuarioForm form,
                             BindingResult bindingResult,
                             Model model,
                             Principal principal,
                             RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", Usuario.Rol.values());
            return "usuarios/form";
        }
        String actor = principal != null ? principal.getName() : null;
        usuarioService.actualizar(id, form, actor);
        ra.addFlashAttribute("success", "Usuario actualizado correctamente");
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/inactivar")
    public String inactivar(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        String actor = principal != null ? principal.getName() : null;
        usuarioService.inactivar(id, actor);
        ra.addFlashAttribute("success", "Usuario inactivado");
        return "redirect:/usuarios";
    }
}
