package com.aspacacor.gestion_socios.controller;

import com.aspacacor.gestion_socios.models.Socio;
import com.aspacacor.gestion_socios.services.SocioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/socios")
public class SocioController {

    @Autowired
    private SocioService socioService;

    // Alta de registros (Insertar un nuevo socio)
    @PostMapping
    public ResponseEntity<Socio> darAltaSocio(@RequestBody Socio socio) {
        Socio nuevoSocio = socioService.darAltaSocio(socio);
        return ResponseEntity.ok(nuevoSocio);
    }

    // Visualización de datos (Consultar todos los socios)
    @GetMapping
    public List<Socio> visualizarSocios() {
        return socioService.visualizarSocios();
    }

    // Consultar un socio por ID
    @GetMapping("/{id}")
    public ResponseEntity<Socio> obtenerSocio(@PathVariable("id") Long id) {
        return socioService.obtenerSocio(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Modificar un registro existente (Actualizar datos por ID)
    @PutMapping("/{id}")
    public ResponseEntity<Socio> modificarSocio(@PathVariable("id") Long id, @RequestBody Socio socioDetalles) {
        return socioService.modificarSocio(id, socioDetalles)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Eliminar un registro (Borrar por ID)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarSocio(@PathVariable("id") Long id) {
        if (socioService.eliminarSocio(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}