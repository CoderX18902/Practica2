package com.hospital.paciente.repository;

import com.hospital.paciente.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PacienteRepository extends JpaRepository<Paciente, Integer> {

    boolean existsByDni(String dni);

    // ⭐ NUEVO: Query de búsqueda ⭐
    @Query("SELECT p FROM Paciente p WHERE " +
            "(:dni IS NULL OR :dni = '' OR p.dni LIKE %:dni%) AND " +
            "(:nombre IS NULL OR :nombre = '' OR " +
            "LOWER(CONCAT(p.nombres, ' ', p.apellidos)) LIKE LOWER(CONCAT('%', :nombre, '%')))")
    List<Paciente> buscarPorDniYNombre(@Param("dni") String dni,
                                       @Param("nombre") String nombre);
}