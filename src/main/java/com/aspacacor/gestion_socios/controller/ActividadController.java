package com.aspacacor.gestion_socios.controller;

import com.aspacacor.gestion_socios.models.Actividad;
import com.aspacacor.gestion_socios.services.ActividadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/actividades")
public class ActividadController {

    @Autowired
    private ActividadService actividadService;

    @PostMapping
    public ResponseEntity<Actividad> darAltaActividad(@RequestBody Actividad actividad) {
        Actividad nuevaActividad = actividadService.darAltaActividad(actividad);
        return ResponseEntity.ok(nuevaActividad);
    }

    @GetMapping
    public List<Actividad> visualizarActividades() {
        return actividadService.visualizarActividades();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Actividad> obtenerActividad(@PathVariable("id") Long id) {
        return actividadService.obtenerActividad(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Actividad> modificarActividad(@PathVariable("id") Long id, @RequestBody Actividad detalles) {
        return actividadService.modificarActividad(id, detalles)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarActividad(@PathVariable("id") Long id) {
        if (actividadService.eliminarActividad(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
