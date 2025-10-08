package com.hospital.paciente.controller;

import com.hospital.paciente.model.*;
import com.hospital.paciente.service.PacienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/pacientes")
public class PacienteController {

    @Autowired
    private PacienteService servicio;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pacientes", servicio.listarPacientes());
        return "pacientes/lista";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("paciente", new Paciente()); // idPaciente = null
        return "pacientes/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute Paciente paciente) {
        // paciente.idPaciente es null → crear
        servicio.crearPaciente(paciente);
        return "redirect:/pacientes";
    }

    @GetMapping("/editar/{id}")
    public String formularioEditar(@PathVariable Integer id, Model model) {
        model.addAttribute("paciente", servicio.obtenerPorId(id).orElseThrow());
        return "pacientes/form";
    }

    @PostMapping("/actualizar")
    public String actualizar(@ModelAttribute Paciente paciente) {
        // paciente.idPaciente tiene valor → actualizar
        servicio.actualizarPaciente(paciente);
        return "redirect:/pacientes";
    }

    @GetMapping("/desactivar/{id}")
    public String desactivar(@PathVariable Integer id) {
        servicio.desactivarPaciente(id);
        return "redirect:/pacientes";
    }

    // === ANTECEDENTES ===
    @GetMapping("/{idPaciente}/antecedentes")
    public String verAntecedentes(@PathVariable Integer idPaciente, Model model) {
        Paciente paciente = servicio.obtenerPorId(idPaciente).orElseThrow();
        List<AntecedenteMedico> antecedentes = servicio.obtenerAntecedentesPorPacienteId(idPaciente);

        model.addAttribute("paciente", paciente);
        model.addAttribute("antecedentes", antecedentes);
        model.addAttribute("antecedente", new AntecedenteMedico());
        return "pacientes/antecedentes";
    }

    @PostMapping("/{idPaciente}/antecedentes")
    public String agregarAntecedente(@PathVariable Integer idPaciente,
                                     @ModelAttribute AntecedenteMedico antecedente) {
        HistoriaClinica historia = servicio.obtenerHistoriaPorPacienteId(idPaciente);
        antecedente.setHistoriaClinica(historia);
        servicio.guardarAntecedente(antecedente);
        return "redirect:/pacientes/" + idPaciente + "/antecedentes";
    }
}