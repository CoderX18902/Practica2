package com.hospital.paciente.repository;

import com.hospital.paciente.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PacienteRepository extends JpaRepository<Paciente, Integer> {
    boolean existsByDni(String dni);
}