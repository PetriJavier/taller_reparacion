package com.example.taller_reparacion.controllers;

import com.example.taller_reparacion.entities.Averia;
import com.example.taller_reparacion.entities.Vehiculo;
import com.example.taller_reparacion.repositories.AveriaRepository;
import com.example.taller_reparacion.repositories.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController //Para escuchar peticiones y responder con JSON.
@RequestMapping("/api/averias") //Con esto defino la dirección base para todas las rutas de averías.
public class AveriaController {

    @Autowired //Para realizar la inyección automática de dependencias.
    private AveriaRepository averiaRepository;

    @Autowired //También necesito el repositorio de vehículos para buscar el coche al que pertenece la avería.
    private VehiculoRepository vehiculoRepository;

    @GetMapping //Cuando alguien hace una petición GET devuelve la lista de todas las averías.
    public List<Averia> listarAverias() {
        return averiaRepository.findAll();
    }

    @GetMapping("/{id}") //Busca la avería por el id que hemos puesto, si existe saldrá 200 y sino error 404.
    public ResponseEntity<Averia> obtenerAveria(@PathVariable Long id) {
        Optional<Averia> averia = averiaRepository.findById(id);
        if (averia.isPresent()) {
            return ResponseEntity.ok(averia.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping //Para crear una avería nueva asociada a un vehículo.
    public ResponseEntity<Averia> crearAveria(@RequestBody Averia averia) {
        //Si no nos mandan ningún vehículo o viene sin id, devolvemos error 400 Bad Request.
        if (averia.getVehiculo() == null || averia.getVehiculo().getId() == null) {
            return ResponseEntity.badRequest().build();
        }
        //Buscamos si el vehículo indicado existe en la base de datos.
        Optional<Vehiculo> vehiculo = vehiculoRepository.findById(averia.getVehiculo().getId());
        if (vehiculo.isPresent()) {
            //Asignamos el vehículo encontrado a la avería y la metemos en la lista del vehículo.
            Vehiculo vehiculoEncontrado = vehiculo.get();
            averia.setVehiculo(vehiculoEncontrado);
            vehiculoEncontrado.getAverias().add(averia);
            Averia nuevaAveria = averiaRepository.save(averia);
            return ResponseEntity.status(201).body(nuevaAveria);
        } else {
            //Si el vehículo no existe, devolvemos error 404.
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}") //Si la avería existe se cambian solo descripcion y estado, sino devuelve error 404.
    public ResponseEntity<Averia> actualizarAveria(@PathVariable Long id, @RequestBody Averia averiaNueva) {
        Optional<Averia> averia = averiaRepository.findById(id);
        if (averia.isPresent()) {
            Averia averiaExistente = averia.get();
            averiaExistente.setDescripcion(averiaNueva.getDescripcion());
            averiaExistente.setEstado(averiaNueva.getEstado());
            Averia guardada = averiaRepository.save(averiaExistente);
            return ResponseEntity.ok(guardada);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}") //Si la avería existe se quita de la lista de su vehículo y se borra (204), sino 404.
    public ResponseEntity<Void> eliminarAveria(@PathVariable Long id) {
        Optional<Averia> averia = averiaRepository.findById(id);
        if (averia.isPresent()) {
            Averia averiaExistente = averia.get();
            Vehiculo vehiculo = averiaExistente.getVehiculo();
            if (vehiculo != null) {
                vehiculo.getAverias().remove(averiaExistente);
            }
            averiaRepository.delete(averiaExistente);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}