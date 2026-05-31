package com.aspacacor.gestion_socios.controller;

import com.aspacacor.gestion_socios.models.Actividad;
import com.aspacacor.gestion_socios.models.Inscripcion;
import com.aspacacor.gestion_socios.models.Socio;
import com.aspacacor.gestion_socios.repositories.ActividadRepository;
import com.aspacacor.gestion_socios.repositories.InscripcionRepository;
import com.aspacacor.gestion_socios.repositories.SocioRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
public class InscripcionControllerIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private SocioRepository socioRepository;

    @Autowired
    private ActividadRepository actividadRepository;

    @Autowired
    private InscripcionRepository inscripcionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Socio socioGuardado;
    private Actividad actividadGuardada;

    @BeforeEach
    void setUp() {
        // Inicialización manual de MockMvc para evitar problemas de compatibilidad con paquetes autoconfigurados en Spring Boot 4
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        // Limpiamos los repositorios para garantizar el aislamiento de la prueba
        inscripcionRepository.deleteAll();
        socioRepository.deleteAll();
        actividadRepository.deleteAll();

        // Creamos y guardamos un socio de prueba
        Socio socio = new Socio();
        socio.setDni("12345678A");
        socio.setNombre("Carlos");
        socio.setApellidos("García");
        socio.setTelefono("600123456");
        socio.setFechaNacimiento(LocalDate.of(1990, 5, 15));
        socio.setNecesitaAsistencia(false);
        socioGuardado = socioRepository.save(socio);

        // Creamos y guardamos una actividad de prueba
        Actividad actividad = new Actividad();
        actividad.setTitulo("Senderismo Sierra");
        actividad.setFechaHora(LocalDateTime.of(2026, 6, 10, 9, 0));
        actividad.setLugar("Sierra Morena");
        actividad.setPlazasMaximas(10);
        actividadGuardada = actividadRepository.save(actividad);
    }

    @Test
    void testInscripcionFlujoCompleto_Integracion() throws Exception {
        // Preparar la petición JSON de inscripción
        Inscripcion request = new Inscripcion();
        
        Socio refSocio = new Socio();
        refSocio.setIdSocio(socioGuardado.getIdSocio());
        request.setSocio(refSocio);

        Actividad refActividad = new Actividad();
        refActividad.setIdActividad(actividadGuardada.getIdActividad());
        request.setActividad(refActividad);

        request.setAsistenciaConfirmada(false);
        request.setFechaRegistro(LocalDateTime.now());

        // Ejecutar petición HTTP POST a través de MockMvc
        mockMvc.perform(post("/api/inscripciones")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idInscripcion", notNullValue()))
                .andExpect(jsonPath("$.socio.idSocio", is(socioGuardado.getIdSocio().intValue())))
                .andExpect(jsonPath("$.actividad.idActividad", is(actividadGuardada.getIdActividad().intValue())))
                .andExpect(jsonPath("$.asistenciaConfirmada", is(false)));

        // Verificar en la Base de Datos H2 que el registro realmente existe
        List<Inscripcion> inscripciones = inscripcionRepository.findAll();
        assertEquals(1, inscripciones.size());
        
        Inscripcion inscripcionEnBD = inscripciones.get(0);
        assertEquals(socioGuardado.getIdSocio(), inscripcionEnBD.getSocio().getIdSocio());
        assertEquals(actividadGuardada.getIdActividad(), inscripcionEnBD.getActividad().getIdActividad());
        assertFalse(inscripcionEnBD.getAsistenciaConfirmada());
    }
}
