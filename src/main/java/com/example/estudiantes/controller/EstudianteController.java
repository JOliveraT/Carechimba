package com.example.estudiantes.controller;

import com.example.estudiantes.model.Estudiante;
import com.example.estudiantes.service.EstudianteService;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class EstudianteController {

    private final EstudianteService service;

    public EstudianteController(EstudianteService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String inicio(@RequestParam(required = false) String correo, Model model, RedirectAttributes redirectAttributes) {
        try {
            if (correo != null && !correo.isBlank()) {
                Optional<Estudiante> estudiante = service.buscarPorCorreo(correo);
                model.addAttribute("estudiantes", estudiante.map(java.util.List::of).orElseGet(java.util.List::of));
                if (estudiante.isEmpty()) {
                    model.addAttribute("info", "No se encontró estudiante con el correo: " + correo);
                }
                model.addAttribute("correoBusqueda", correo);
            } else {
                model.addAttribute("estudiantes", service.listar());
            }
            return "index";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Error al cargar estudiantes: " + ex.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/estudiantes/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("estudiante", new Estudiante());
        model.addAttribute("modoEdicion", false);
        return "formulario";
    }

    @PostMapping("/estudiantes/guardar")
    public String guardar(@Valid @ModelAttribute Estudiante estudiante, BindingResult bindingResult, Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("modoEdicion", false);
            return "formulario";
        }
        try {
            service.guardar(estudiante);
            redirectAttributes.addFlashAttribute("success", "Estudiante registrado correctamente.");
            return "redirect:/";
        } catch (Exception ex) {
            model.addAttribute("error", "Error al guardar estudiante: " + ex.getMessage());
            model.addAttribute("modoEdicion", false);
            return "formulario";
        }
    }

    @GetMapping("/estudiantes/editar/{correo}")
    public String editar(@PathVariable String correo, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Estudiante> estudiante = service.buscarPorCorreo(correo);
            if (estudiante.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "No se encontró el estudiante solicitado.");
                return "redirect:/";
            }
            model.addAttribute("estudiante", estudiante.get());
            model.addAttribute("correoOriginal", correo);
            model.addAttribute("modoEdicion", true);
            return "formulario";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Error al cargar estudiante: " + ex.getMessage());
            return "redirect:/";
        }
    }

    @PostMapping("/estudiantes/actualizar/{correoOriginal}")
    public String actualizar(@PathVariable String correoOriginal, @Valid @ModelAttribute Estudiante estudiante,
                             BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("modoEdicion", true);
            model.addAttribute("correoOriginal", correoOriginal);
            return "formulario";
        }
        try {
            service.actualizar(correoOriginal, estudiante);
            redirectAttributes.addFlashAttribute("success", "Estudiante actualizado correctamente.");
            return "redirect:/";
        } catch (Exception ex) {
            model.addAttribute("error", "Error al actualizar estudiante: " + ex.getMessage());
            model.addAttribute("modoEdicion", true);
            model.addAttribute("correoOriginal", correoOriginal);
            return "formulario";
        }
    }

    @PostMapping("/estudiantes/eliminar/{correo}")
    public String eliminar(@PathVariable String correo, RedirectAttributes redirectAttributes) {
        try {
            service.eliminar(correo);
            redirectAttributes.addFlashAttribute("success", "Estudiante eliminado correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar estudiante: " + ex.getMessage());
        }
        return "redirect:/";
    }

    @GetMapping("/estudiantes/importar")
    public String importar() {
        return "importar";
    }

    @PostMapping("/estudiantes/importar")
    public String procesarImportacion(@RequestParam("archivo") MultipartFile archivo, RedirectAttributes redirectAttributes) {
        try {
            int total = service.importarCsv(archivo);
            redirectAttributes.addFlashAttribute("success", "Se importaron " + total + " estudiantes correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Error al importar CSV: " + ex.getMessage());
        }
        return "redirect:/estudiantes/importar";
    }
}
