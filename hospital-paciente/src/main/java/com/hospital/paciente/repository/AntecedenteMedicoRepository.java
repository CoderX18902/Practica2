package com.hospital.paciente.repository;

import com.hospital.paciente.model.AntecedenteMedico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AntecedenteMedicoRepository extends JpaRepository<AntecedenteMedico, Integer> {

    @Query("SELECT a FROM AntecedenteMedico a WHERE a.historiaClinica.idHistoria = :idHistoria")
    List<AntecedenteMedico> findByHistoriaClinicaId(@Param("idHistoria") Integer idHistoria);
}