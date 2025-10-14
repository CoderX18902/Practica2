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

    // ⭐ BÚSQUEDA SOLO POR DNI Y NOMBRE ⭐
    @GetMapping
    public String listar(@RequestParam(required = false) String dni,
                         @RequestParam(required = false) String nombre,
                         Model model) {
        List<Paciente> pacientes;

        if ((dni != null && !dni.trim().isEmpty()) || (nombre != null && !nombre.trim().isEmpty())) {
            pacientes = servicio.buscarPacientes(dni, nombre);
        } else {
            pacientes = servicio.listarPacientes();
        }

        model.addAttribute("pacientes", pacientes);
        model.addAttribute("dni", dni);
        model.addAttribute("nombre", nombre);
        return "pacientes/lista";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("paciente", new Paciente());
        return "pacientes/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute Paciente paciente) {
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
        servicio.actualizarPaciente(paciente);
        return "redirect:/pacientes";
    }

    @GetMapping("/desactivar/{id}")
    public String desactivar(@PathVariable Integer id) {
        servicio.desactivarPaciente(id);
        return "redirect:/pacientes";
    }

    @GetMapping("/{idPaciente}/historia")
    public String verHistoriaClinica(@PathVariable Integer idPaciente, Model model) {
        Paciente paciente = servicio.obtenerPorId(idPaciente).orElseThrow();
        HistoriaClinica historia = servicio.obtenerHistoriaPorPacienteId(idPaciente);
        List<AntecedenteMedico> antecedentes = servicio.obtenerAntecedentesPorPacienteId(idPaciente);

        model.addAttribute("paciente", paciente);
        model.addAttribute("historia", historia);
        model.addAttribute("antecedentes", antecedentes);

        return "pacientes/historia";
    }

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

    @GetMapping("/{idPaciente}/antecedentes/eliminar/{idAntecedente}")
    public String eliminarAntecedente(@PathVariable Integer idPaciente,
                                      @PathVariable Integer idAntecedente) {
        servicio.eliminarAntecedente(idAntecedente);
        return "redirect:/pacientes/" + idPaciente + "/antecedentes";
    }
}