package com.aspacacor.gestion_socios.services;

import com.aspacacor.gestion_socios.models.Actividad;
import com.aspacacor.gestion_socios.repositories.ActividadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ActividadService {

    @Autowired
    private ActividadRepository actividadRepository;

    public Actividad darAltaActividad(Actividad actividad) {
        return actividadRepository.save(actividad);
    }

    public List<Actividad> visualizarActividades() {
        return actividadRepository.findAll();
    }

    public Optional<Actividad> obtenerActividad(Long id) {
        return actividadRepository.findById(id);
    }

    public Optional<Actividad> modificarActividad(Long id, Actividad detalles) {
        return actividadRepository.findById(id)
                .map(actividadExistente -> {
                    actividadExistente.setTitulo(detalles.getTitulo());
                    actividadExistente.setFechaHora(detalles.getFechaHora());
                    actividadExistente.setLugar(detalles.getLugar());
                    actividadExistente.setPlazasMaximas(detalles.getPlazasMaximas());
                    return actividadRepository.save(actividadExistente);
                });
    }

    public boolean eliminarActividad(Long id) {
        if (actividadRepository.existsById(id)) {
            actividadRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
