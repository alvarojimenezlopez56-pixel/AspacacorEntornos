package com.aspacacor.gestion_socios.services;

import com.aspacacor.gestion_socios.models.Actividad;
import com.aspacacor.gestion_socios.models.Inscripcion;
import com.aspacacor.gestion_socios.models.Socio;
import com.aspacacor.gestion_socios.repositories.ActividadRepository;
import com.aspacacor.gestion_socios.repositories.InscripcionRepository;
import com.aspacacor.gestion_socios.repositories.SocioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InscripcionServiceTest {

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private SocioRepository socioRepository;

    @Mock
    private ActividadRepository actividadRepository;

    @InjectMocks
    private InscripcionService inscripcionService;

    private Socio socio;
    private Actividad actividad;
    private Inscripcion request;

    @BeforeEach
    void setUp() {
        socio = new Socio();
        socio.setIdSocio(1L);
        socio.setNombre("Juan");
        socio.setApellidos("Pérez");

        actividad = new Actividad();
        actividad.setIdActividad(10L);
        actividad.setTitulo("Taller de manualidades");
        actividad.setPlazasMaximas(5);

        request = new Inscripcion();
        request.setSocio(socio);
        request.setActividad(actividad);
        request.setAsistenciaConfirmada(true);
    }

    @Test
    void testInscribirSocio_Exito() {
        // Arrange
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(actividadRepository.findById(10L)).thenReturn(Optional.of(actividad));
        when(inscripcionRepository.findAll()).thenReturn(Collections.emptyList());
        
        Inscripcion savedInscripcion = new Inscripcion();
        savedInscripcion.setIdInscripcion(100L);
        savedInscripcion.setSocio(socio);
        savedInscripcion.setActividad(actividad);
        savedInscripcion.setAsistenciaConfirmada(true);
        savedInscripcion.setFechaRegistro(LocalDateTime.now());
        
        when(inscripcionRepository.save(any(Inscripcion.class))).thenReturn(savedInscripcion);

        // Act
        Inscripcion resultado = inscripcionService.inscribirSocio(request);

        // Assert
        assertNotNull(resultado);
        assertEquals(100L, resultado.getIdInscripcion());
        assertEquals(socio, resultado.getSocio());
        assertEquals(actividad, resultado.getActividad());
        assertTrue(resultado.getAsistenciaConfirmada());
        verify(inscripcionRepository, times(1)).save(any(Inscripcion.class));
    }

    @Test
    void testInscribirSocio_FallaSinPlazas() {
        // Arrange
        actividad.setPlazasMaximas(1);
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(actividadRepository.findById(10L)).thenReturn(Optional.of(actividad));

        // Simulamos que ya hay una inscripción (completando las plazas máximas = 1)
        Socio otroSocio = new Socio();
        otroSocio.setIdSocio(2L);
        Inscripcion inscripcionExistente = new Inscripcion();
        inscripcionExistente.setSocio(otroSocio);
        inscripcionExistente.setActividad(actividad);

        List<Inscripcion> inscripcionesEnSistema = new ArrayList<>();
        inscripcionesEnSistema.add(inscripcionExistente);
        when(inscripcionRepository.findAll()).thenReturn(inscripcionesEnSistema);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            inscripcionService.inscribirSocio(request);
        });

        assertEquals("No hay plazas disponibles para esta actividad.", exception.getMessage());
        verify(inscripcionRepository, never()).save(any(Inscripcion.class));
    }

    @Test
    void testInscribirSocio_FallaYaInscrito() {
        // Arrange
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(actividadRepository.findById(10L)).thenReturn(Optional.of(actividad));

        // Simulamos que el mismo socio ya está inscrito
        Inscripcion inscripcionExistente = new Inscripcion();
        inscripcionExistente.setSocio(socio);
        inscripcionExistente.setActividad(actividad);

        List<Inscripcion> inscripcionesEnSistema = new ArrayList<>();
        inscripcionesEnSistema.add(inscripcionExistente);
        when(inscripcionRepository.findAll()).thenReturn(inscripcionesEnSistema);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            inscripcionService.inscribirSocio(request);
        });

        assertEquals("El socio ya está inscrito en esta actividad.", exception.getMessage());
        verify(inscripcionRepository, never()).save(any(Inscripcion.class));
    }
}
