package com.example.taller_reparacion.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "averias")
public class Averia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String descripcion;
    @Enumerated(EnumType.STRING)//Para guardar el enum como texto en la base de datos.
    @Column(nullable = false)
    private EstadoReparacion estado = EstadoReparacion.PENDIENTE;//Valor por defecto pendiente como pide el enunciado.
    @Column(updatable = false)//Para que no se pueda modificar la fecha una vez creada la avería.
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaUltimaActualizacion;
    @ManyToOne //Relación muchos a uno.
    @JoinColumn(name = "vehiculo_id", nullable = false) //Para que no haya averías sin vehículo.
    @JsonIgnoreProperties("averias")
    private Vehiculo vehiculo;
    //Disparador para la fecha al crear una avería nueva, guardo la fecha actual y ultima modificación ahora.
    @PrePersist
    public void prePersist() {
        LocalDateTime ahora = LocalDateTime.now();
        this.fechaCreacion = ahora;
        this.fechaUltimaActualizacion = ahora;
        if (this.estado == null) {
            this.estado = EstadoReparacion.PENDIENTE;
        }
    }
    //Segundo disparador en este caso, cuando modifico la avería se cambia la última actualización.
    @PreUpdate
    public void preUpdate() {
        this.fechaUltimaActualizacion = LocalDateTime.now();
    }
}
