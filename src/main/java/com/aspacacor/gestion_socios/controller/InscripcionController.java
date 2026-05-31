package com.aspacacor.gestion_socios.controller;

import com.aspacacor.gestion_socios.models.Inscripcion;
import com.aspacacor.gestion_socios.services.InscripcionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inscripciones")
public class InscripcionController {

    @Autowired
    private InscripcionService inscripcionService;

    @PostMapping
    public ResponseEntity<?> inscribirSocio(@RequestBody Inscripcion request) {
        try {
            Inscripcion guardada = inscripcionService.inscribirSocio(request);
            return ResponseEntity.ok(guardada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public List<Inscripcion> visualizarInscripciones() {
        return inscripcionService.visualizarInscripciones();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Inscripcion> obtenerInscripcion(@PathVariable("id") Long id) {
        return inscripcionService.obtenerInscripcion(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modificarInscripcion(@PathVariable("id") Long id, @RequestBody Inscripcion detalles) {
        return inscripcionService.modificarInscripcion(id, detalles)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarInscripcion(@PathVariable("id") Long id) {
        if (inscripcionService.eliminarInscripcion(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
