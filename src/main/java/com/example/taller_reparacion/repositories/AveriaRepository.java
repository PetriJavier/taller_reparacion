package com.example.taller_reparacion.repositories;

import com.example.taller_reparacion.entities.Averia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AveriaRepository extends JpaRepository<Averia, Long> {
}
