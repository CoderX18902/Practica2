package com.hospital.paciente.repository;

import com.hospital.paciente.model.HistoriaClinica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface HistoriaClinicaRepository extends JpaRepository<HistoriaClinica, Integer> {

    // Devuelve la historia más reciente (por si hay duplicados)
    @Query("SELECT h FROM HistoriaClinica h WHERE h.paciente.idPaciente = :idPaciente ORDER BY h.fechaApertura DESC")
    Optional<HistoriaClinica> findFirstByPacienteIdPacienteOrderByFechaAperturaDesc(@Param("idPaciente") Integer idPaciente);
}