package com.aspacacor.gestion_socios.services;

import com.aspacacor.gestion_socios.models.Inscripcion;
import com.aspacacor.gestion_socios.models.Socio;
import com.aspacacor.gestion_socios.models.Actividad;
import com.aspacacor.gestion_socios.repositories.InscripcionRepository;
import com.aspacacor.gestion_socios.repositories.SocioRepository;
import com.aspacacor.gestion_socios.repositories.ActividadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class InscripcionService {

    @Autowired
    private InscripcionRepository inscripcionRepository;

    @Autowired
    private SocioRepository socioRepository;

    @Autowired
    private ActividadRepository actividadRepository;

    public Inscripcion inscribirSocio(Inscripcion request) {
        if (request.getSocio() == null || request.getSocio().getIdSocio() == null ||
            request.getActividad() == null || request.getActividad().getIdActividad() == null) {
            throw new IllegalArgumentException("Socio y Actividad son obligatorios.");
        }

        Socio socio = socioRepository.findById(request.getSocio().getIdSocio())
                .orElseThrow(() -> new IllegalArgumentException("El socio no existe."));
        
        Actividad actividad = actividadRepository.findById(request.getActividad().getIdActividad())
                .orElseThrow(() -> new IllegalArgumentException("La actividad no existe."));

        // Comprobar plazas disponibles
        long inscritos = inscripcionRepository.findAll().stream()
                .filter(i -> i.getActividad().getIdActividad().equals(actividad.getIdActividad()))
                .count();
        
        if (actividad.getPlazasMaximas() != null && inscritos >= actividad.getPlazasMaximas()) {
            throw new IllegalArgumentException("No hay plazas disponibles para esta actividad.");
        }

        // Comprobar si ya está inscrito
        boolean yaInscrito = inscripcionRepository.findAll().stream()
                .anyMatch(i -> i.getSocio().getIdSocio().equals(socio.getIdSocio()) && 
                               i.getActividad().getIdActividad().equals(actividad.getIdActividad()));
        if (yaInscrito) {
            throw new IllegalArgumentException("El socio ya está inscrito en esta actividad.");
        }

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setSocio(socio);
        inscripcion.setActividad(actividad);
        inscripcion.setAsistenciaConfirmada(request.getAsistenciaConfirmada() != null ? request.getAsistenciaConfirmada() : false);
        inscripcion.setFechaRegistro(request.getFechaRegistro() != null ? request.getFechaRegistro() : LocalDateTime.now());

        return inscripcionRepository.save(inscripcion);
    }

    public List<Inscripcion> visualizarInscripciones() {
        return inscripcionRepository.findAll();
    }

    public Optional<Inscripcion> obtenerInscripcion(Long id) {
        return inscripcionRepository.findById(id);
    }

    public Optional<Inscripcion> modificarInscripcion(Long id, Inscripcion detalles) {
        return inscripcionRepository.findById(id)
                .map(inscripcionExistente -> {
                    if (detalles.getAsistenciaConfirmada() != null) {
                        inscripcionExistente.setAsistenciaConfirmada(detalles.getAsistenciaConfirmada());
                    }
                    if (detalles.getFechaRegistro() != null) {
                        inscripcionExistente.setFechaRegistro(detalles.getFechaRegistro());
                    }
                    return inscripcionRepository.save(inscripcionExistente);
                });
    }

    public boolean eliminarInscripcion(Long id) {
        if (inscripcionRepository.existsById(id)) {
            inscripcionRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
