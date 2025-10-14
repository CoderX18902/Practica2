package com.hospital.paciente.service;

import com.hospital.paciente.model.*;
import com.hospital.paciente.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PacienteService {

    @Autowired
    private PacienteRepository pacienteRepo;

    @Autowired
    private HistoriaClinicaRepository historiaRepo;

    @Autowired
    private AntecedenteMedicoRepository antecedenteRepo;

    // === CREAR PACIENTE (solo para nuevos) ===
    @Transactional
    public Paciente crearPaciente(Paciente paciente) {
        // Validar DNI único
        if (pacienteRepo.existsByDni(paciente.getDni())) {
            throw new RuntimeException("Ya existe un paciente con ese DNI");
        }
        // Guardar paciente
        Paciente nuevo = pacienteRepo.save(paciente);

        // Crear historia clínica SOLO una vez
        HistoriaClinica historia = new HistoriaClinica();
        historia.setPaciente(nuevo);
        historiaRepo.save(historia);

        return nuevo;
    }

    public List<Paciente> buscarPacientes(String dni, String nombre) {
        return pacienteRepo.buscarPorDniYNombre(dni, nombre);
    }

    @Transactional
    public void eliminarAntecedente(Integer idAntecedente) {
        antecedenteRepo.deleteById(idAntecedente);
    }



    // === ACTUALIZAR PACIENTE (solo para existentes) ===
    @Transactional
    public void actualizarPaciente(Paciente paciente) {
        // Verificar que el paciente exista
        Paciente pacienteExistente = pacienteRepo.findById(paciente.getIdPaciente())
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

        // Validar DNI solo si cambió
        if (!pacienteExistente.getDni().equals(paciente.getDni())) {
            if (pacienteRepo.existsByDni(paciente.getDni())) {
                throw new RuntimeException("Ya existe otro paciente con ese DNI");
            }
        }
        // Actualizar sin crear nueva historia
        pacienteRepo.save(paciente);
    }

    // === MÉTODOS DE CONSULTA ===
    public List<Paciente> listarPacientes() {
        return pacienteRepo.findAll();
    }

    public Optional<Paciente> obtenerPorId(Integer id) {
        return pacienteRepo.findById(id);
    }

    public void desactivarPaciente(Integer id) {
        Paciente p = pacienteRepo.findById(id).orElseThrow();
        p.setEstado("inactivo");
        pacienteRepo.save(p);
    }

    // === MÉTODOS PARA ANTECEDENTES ===
    public HistoriaClinica obtenerHistoriaPorPacienteId(Integer idPaciente) {
        // Usa el método seguro que devuelve solo UN resultado
        return historiaRepo.findFirstByPacienteIdPacienteOrderByFechaAperturaDesc(idPaciente)
                .orElseThrow(() -> new RuntimeException("No se encontró historia clínica para el paciente ID: " + idPaciente));
    }

    public List<AntecedenteMedico> obtenerAntecedentesPorPacienteId(Integer idPaciente) {
        HistoriaClinica historia = obtenerHistoriaPorPacienteId(idPaciente);
        return antecedenteRepo.findByHistoriaClinicaId(historia.getIdHistoria());
    }

    @Transactional
    public void guardarAntecedente(AntecedenteMedico antecedente) {
        antecedenteRepo.save(antecedente);
    }
}