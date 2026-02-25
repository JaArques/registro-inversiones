package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.CuentaDTO;
import org.example.model.entity.Cuenta;
import org.example.model.repository.CuentaRepository;
import org.example.service.CuentaService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJsonTesters;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureJsonTesters
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PreguntasRestControllerIntegrationMVCTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    private JacksonTester<CuentaDTO> preguntaDTO;

    @Autowired
    private CuentaService cuentaService;

    @Autowired
    private CuentaRepository cuentaRepository;

    Cuenta cuenta1 = new Cuenta("Cartera Yellow", "My Investor (Cartera Yellow)", 2770.41, 0.0, 400.0, LocalDate.parse("2026-02-20"));
    Cuenta cuenta2 = new Cuenta("ES17 1544 7889 7166 5349 4792", "My Investor", 250.00, 0.0, 0.0, LocalDate.parse("2026-02-20"));
    Cuenta cuenta3 = new Cuenta("ES21 2100 8184 0313 0000 3795", "CaixaBank", 669.98, 0.0, 0.0, LocalDate.parse("2026-02-20"));
    Cuenta cuenta4 = new Cuenta("ES32 1544 7889 7166 5349 4910", "My Investor (Remunerada)", 250.00, 0.0, 0.0, LocalDate.parse("2026-02-20"));
    Cuenta cuenta5 = new Cuenta("ES90 6719 0001 6877 8908 5259", "B2M (Cuenta Crypto)", 242.68, 0.0, 0.0, LocalDate.parse("2026-02-20"));
    Cuenta cuenta6 = new Cuenta("ES93 1586 0001 4607 1495 2611", "Trade Republic", 22317.23, 0.02, 1000.0, LocalDate.parse("2026-02-20"));
    Cuenta cuentaBorrar = new Cuenta("ES00 0000 0000 0000 0000 0000", "Cuenta Test", 100.0, 0.0, 0.0, LocalDate.parse("2026-02-20"));

    @BeforeEach
    void setUp() {
        cuentaRepository.saveAll(List.of(cuenta1, cuenta2, cuenta3, cuenta4, cuenta5, cuenta6));
        cuentaRepository.delete(cuentaBorrar);
    }

    @Test
    void findAllCuentas() throws Exception {

        MockHttpServletResponse response = mockMvc.perform(
                        get("/cuentas/mis-cuentas")
                                .accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();

        List<CuentaDTO> misCuentas = Arrays.asList(objectMapper.readValue(response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8), CuentaDTO[].class));

        assertAll(
                () -> assertEquals(response.getStatus(), HttpStatus.OK.value()),
                () -> assertTrue(response.getContentAsString().contains(cuenta1.getIban())),
                () -> assertTrue(response.getContentAsString().contains(cuenta2.getIban())),
                () -> assertTrue(response.getContentAsString().contains(cuenta3.getIban())),
                () -> assertTrue(response.getContentAsString().contains(cuenta4.getIban())),
                () -> assertTrue(response.getContentAsString().contains(cuenta5.getIban())),
                () -> assertTrue(response.getContentAsString().contains(cuenta6.getIban()))
        );
    }

    @Test
    void crearCuentaOK() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(
                        post("/cuentas/crear-cuenta")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(cuentaBorrar))
                                .accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();

        CuentaDTO respuesta = objectMapper.readValue(response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8), CuentaDTO.class);

        assertAll(
                () -> assertEquals(response.getStatus(), HttpStatus.OK.value()),
                () -> assertEquals(cuentaBorrar.getIban(), respuesta.getIban()),
                () -> assertEquals(cuentaBorrar.getNombreBanco(), respuesta.getNombreBanco()),
                () -> assertEquals(cuentaBorrar.getPatrimonioActual(), respuesta.getPatrimonioActual()),
                () -> assertEquals(cuentaBorrar.getRemuneracionAnual(), respuesta.getRemuneracionAnual()),
                () -> assertEquals(cuentaBorrar.getAportacionMensual(), respuesta.getAportacionMensual()),
                () -> assertEquals(cuentaBorrar.getFechaActual(), respuesta.getFechaActual())
        );
    }

    @Test
    void crearCuentaKO() throws Exception {

        String cuentaJSON = "{\n" +
                "    \"nombreBanco\": \"My Investor (Cartera Yellow)\",\n" +
                "    \"patrimonioActual\": 2770.41,\n" +
                "    \"remuneracionAnual\": 0.0,\n" +
                "    \"aportacionMensual\": 400.0,\n" +
                "    \"fechaActual\": \"2026-02-20\"\n" +
                "  }";

        mockMvc.perform(
                post("/cuentas/crear-cuenta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuentaJSON)
                        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
    }

    @Test
    void crearCuentaKOYaExiste() throws Exception {
        mockMvc.perform(
                        post("/cuentas/crear-cuenta")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(cuenta1))
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void modificarCuentaOK() throws Exception {
        cuenta1.setNombreBanco("Nombre de prueba de actualizar");
        MockHttpServletResponse response = mockMvc.perform(
                        patch("/cuentas/modificar-cuenta")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(cuenta1))
                                .accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();

        CuentaDTO respuesta = objectMapper.readValue(response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8), CuentaDTO.class);

        assertAll(
                () -> assertEquals(response.getStatus(), HttpStatus.OK.value()),
                () -> assertEquals(cuenta1.getIban(), respuesta.getIban()),
                () -> assertEquals(cuenta1.getNombreBanco(), respuesta.getNombreBanco()),
                () -> assertEquals(cuenta1.getPatrimonioActual(), respuesta.getPatrimonioActual()),
                () -> assertEquals(cuenta1.getRemuneracionAnual(), respuesta.getRemuneracionAnual()),
                () -> assertEquals(cuenta1.getAportacionMensual(), respuesta.getAportacionMensual()),
                () -> assertEquals(cuenta1.getFechaActual(), respuesta.getFechaActual())
        );
    }

    @Test
    void modificarCuentaKO() throws Exception {
        cuenta1.setIban("Iban inexistente");
        mockMvc.perform(
                patch("/cuentas/modificar-cuenta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cuenta1))
                        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
    }

    @Test
    void patrimonioFuturoOK() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(
                        get("/cuentas/patrimonio-futuro")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("iban", cuenta1.getIban())
                                .param("fecha", "2027-02-20")
                                .accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();

        CuentaDTO respuesta = objectMapper.readValue(response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8), CuentaDTO.class);

        assertAll(
                () -> assertEquals(response.getStatus(), HttpStatus.OK.value()),
                () -> assertEquals(cuenta1.getIban(), respuesta.getIban()),
                () -> assertTrue(cuenta1.getPatrimonioActual() < respuesta.getPatrimonioActual())
        );
    }

    @Test
    void patrimonioFuturoOKConRetribucion() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(
                        get("/cuentas/patrimonio-futuro")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("iban", cuenta6.getIban())
                                .param("fecha", "2027-02-20")
                                .accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();

        CuentaDTO respuesta = objectMapper.readValue(response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8), CuentaDTO.class);

        assertAll(
                () -> assertEquals(response.getStatus(), HttpStatus.OK.value()),
                () -> assertEquals(cuenta6.getIban(), respuesta.getIban()),
                () -> assertTrue(cuenta6.getPatrimonioActual() < respuesta.getPatrimonioActual())
        );
    }

    @Test
    void patrimonioFuturoSinAumentoPatrimonio() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(
                        get("/cuentas/patrimonio-futuro")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("iban", cuenta1.getIban())
                                .param("fecha", "2026-02-20")
                                .accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();

        CuentaDTO respuesta = objectMapper.readValue(response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8), CuentaDTO.class);

        assertAll(
                () -> assertEquals(response.getStatus(), HttpStatus.OK.value()),
                () -> assertEquals(cuenta1.getIban(), respuesta.getIban()),
                () -> assertEquals(cuenta1.getPatrimonioActual(), respuesta.getPatrimonioActual())
        );
    }

    @Test
    void patrimonioFuturoKOErrorDeFecha() throws Exception {
        mockMvc.perform(
                get("/cuentas/patrimonio-futuro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("iban", cuenta1.getIban())
                        .param("fecha", "2026-02-01")
                        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
    }

    @Test
    void patrimonioFuturoKOErrorFormatoDeFecha() throws Exception {
        mockMvc.perform(
                        get("/cuentas/patrimonio-futuro")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("iban", cuenta1.getIban())
                                .param("fecha", "2026-102-01")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patrimonioFuturoKOErrorDeIban() throws Exception {
        mockMvc.perform(
                get("/cuentas/patrimonio-futuro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("iban", "Iban inexistente")
                        .param("fecha", "2026-02-20")
                        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
    }

    @Test
    void eliminarCuentaOK() throws Exception {
        cuentaRepository.save(cuentaBorrar);
        mockMvc.perform(
                        delete("/cuentas/eliminar-cuenta")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("iban", cuentaBorrar.getIban())
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    void eliminarCuentaKO() throws Exception {
        mockMvc.perform(
                        delete("/cuentas/eliminar-cuenta")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("iban", "IBAN INEXISTENTE")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
