package com.aspacacor.gestion_socios.services;

import com.aspacacor.gestion_socios.models.Socio;
import com.aspacacor.gestion_socios.models.ContactoEmergencia;
import com.aspacacor.gestion_socios.repositories.SocioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SocioService {

    @Autowired
    private SocioRepository socioRepository;

    public Socio darAltaSocio(Socio socio) {
        if (socio.getContactosEmergencia() != null) {
            for (ContactoEmergencia c : socio.getContactosEmergencia()) {
                c.setSocio(socio);
            }
        }
        return socioRepository.save(socio);
    }

    public List<Socio> visualizarSocios() {
        return socioRepository.findAll();
    }

    public Optional<Socio> obtenerSocio(Long id) {
        return socioRepository.findById(id);
    }

    public Optional<Socio> modificarSocio(Long id, Socio socioDetalles) {
        return socioRepository.findById(id)
                .map(socioExistente -> {
                    socioExistente.setDni(socioDetalles.getDni());
                    socioExistente.setNombre(socioDetalles.getNombre());
                    socioExistente.setApellidos(socioDetalles.getApellidos());
                    socioExistente.setTelefono(socioDetalles.getTelefono());
                    socioExistente.setFechaNacimiento(socioDetalles.getFechaNacimiento());
                    socioExistente.setNecesitaAsistencia(socioDetalles.getNecesitaAsistencia());

                    // Limpiar y re-agregar contactos de emergencia
                    socioExistente.getContactosEmergencia().clear();
                    if (socioDetalles.getContactosEmergencia() != null) {
                        for (ContactoEmergencia c : socioDetalles.getContactosEmergencia()) {
                            c.setSocio(socioExistente);
                            socioExistente.getContactosEmergencia().add(c);
                        }
                    }

                    return socioRepository.save(socioExistente);
                });
    }

    public boolean eliminarSocio(Long id) {
        if (socioRepository.existsById(id)) {
            socioRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
