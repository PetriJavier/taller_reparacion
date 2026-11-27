package com.example.taller_reparacion.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "vehiculos")
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String matricula;
    @Column(nullable = false)
    private String modelo;
    private LocalDate fechaMatriculacion;
    //Relación uno a muchos. Tipo de cascada ALL, donde inclyo el REMOVE par que se borren las averías al eliminar un vehículo.
    @OneToMany(mappedBy = "vehiculo", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("vehiculo")
    private List<Averia> averias = new ArrayList<>();
}
