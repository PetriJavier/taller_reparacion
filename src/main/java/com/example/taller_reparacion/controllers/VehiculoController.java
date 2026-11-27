package com.example.taller_reparacion.controllers;

import com.example.taller_reparacion.entities.Averia;
import com.example.taller_reparacion.entities.EstadoReparacion;
import com.example.taller_reparacion.entities.Vehiculo;
import com.example.taller_reparacion.repositories.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController //Para escuchar peticiones de internet y responder con JSON.
@RequestMapping("/api/vehiculos") //Con esto defino la dirección base para todos los métodos del archivo.
public class VehiculoController {

    @Autowired //Para realizar la inyección automática de dependencias.
    private VehiculoRepository vehiculoRepository;

    @GetMapping //Cuando alguien hace una peticion GET devuelve una respuesta HTTP completa en la cual su cuerpo sería la lista de vehículos.
    public List<Vehiculo> listarVehiculos() {
        return vehiculoRepository.findAll();
    }

    @GetMapping("/{id}") //En este caso se activa al poner la ruta y el id, busca el id que hemos puesto, si ese id existe saldra el 200 Ok como antes y sino error 404.
    public ResponseEntity<Vehiculo> obtenerVehiculo(@PathVariable Long id) {
        Optional<Vehiculo> vehiculo = vehiculoRepository.findById(id);
        if (vehiculo.isPresent()) {
            return ResponseEntity.ok(vehiculo.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping //Para crear un registro nuevo, coge el JSON escrito y lo convierte en un objeto Vehículo ded Java.
    public ResponseEntity<Vehiculo> crearVehiculo(@RequestBody Vehiculo vehiculo) {
        Vehiculo nuevo = vehiculoRepository.save(vehiculo);
        return ResponseEntity.status(201).body(nuevo);
    }

    @PutMapping("/{id}") // Si el coche existe se cambiarán los datos, sino se devuelve error 404.
    public ResponseEntity<Vehiculo> actualizarVehiculo(@PathVariable Long id, @RequestBody Vehiculo vehiculoNuevo) {
        Optional<Vehiculo> vehiculo = vehiculoRepository.findById(id);
        if (vehiculo.isPresent()) {
            Vehiculo vehiculoExistente = vehiculo.get();
            vehiculoExistente.setMatricula(vehiculoNuevo.getMatricula());
            vehiculoExistente.setModelo(vehiculoNuevo.getModelo());
            vehiculoExistente.setFechaMatriculacion(vehiculoNuevo.getFechaMatriculacion());
            Vehiculo guardado = vehiculoRepository.save(vehiculoExistente);
            return ResponseEntity.ok(guardado);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}") //Se mira si el coche existe y sus averías, si hay alguna avería pendiente se devuelve 409, si el bucle termina y no había ninguna avería pendiente ni en reparación, se borra.
    public ResponseEntity<Void> eliminarVehiculo(@PathVariable Long id) {
        Optional<Vehiculo> vehiculo = vehiculoRepository.findById(id);
        if (vehiculo.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        for (Averia averia : vehiculo.get().getAverias()) {
            if (averia.getEstado() == EstadoReparacion.PENDIENTE || averia.getEstado() == EstadoReparacion.EN_REPARACION) {
                return ResponseEntity.status(409).build();
            }
        }
        vehiculoRepository.delete(vehiculo.get());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/averias") //Para listar las averías de un vehículo.
    public ResponseEntity<List<Averia>> listarAveriasDeVehiculo(@PathVariable Long id) {
        Optional<Vehiculo> vehiculo = vehiculoRepository.findById(id);
        if (vehiculo.isPresent()) {
            return ResponseEntity.ok(vehiculo.get().getAverias());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
