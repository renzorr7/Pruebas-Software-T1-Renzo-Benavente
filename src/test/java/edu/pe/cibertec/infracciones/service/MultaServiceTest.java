package edu.pe.cibertec.infracciones.service;

import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.TipoInfraccionRepository;
import edu.pe.cibertec.infracciones.repository.VehiculoRepository;
import edu.pe.cibertec.infracciones.service.impl.MultaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MultaServiceTest {

    @Mock
    private MultaRepository multaRepository;

    @Mock
    private InfractorRepository infractorRepository;

    @Mock
    private VehiculoRepository vehiculoRepository;

    @Mock
    private TipoInfraccionRepository tipoInfraccionRepository;

    @InjectMocks
    private MultaServiceImpl multaService;

    private Infractor infractor;

    @BeforeEach
    void setUp() {
        infractor = new Infractor();
        infractor.setId(2L);
        infractor.setNombre("Rosa");
        infractor.setApellido("Martinez");
    }

    @Test
    @DisplayName("Multa pendiente con vencimiento pasado cambia a vencida")
    void actualizarEstados_debeMarcarVencida_cuandoFechaYaPaso() {
        Multa multa = new Multa();
        multa.setId(10L);
        multa.setCodigo("MUL-001");
        multa.setMonto(300.0);
        multa.setFechaEmision(LocalDate.now().minusDays(45));
        multa.setFechaVencimiento(LocalDate.of(2026, 1, 1));
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setInfractor(infractor);

        when(multaRepository.findByEstadoAndFechaVencimiento(
                eq(EstadoMulta.PENDIENTE), any(LocalDate.class)))
                .thenReturn(List.of(multa));

        multaService.actualizarEstado();

        assertEquals(EstadoMulta.VENCIDA, multa.getEstado(), "La multa expirada debe quedar en vencida");
        verify(multaRepository, times(1)).save(multa);
    }

    @Test
    @DisplayName("Multa pendiente con vencimiento futuro no cambia de estado")
    void actualizarEstados_noDebeModificar_multaAunVigente() {
        Multa multaVigente = new Multa();
        multaVigente.setId(20L);
        multaVigente.setCodigo("MUL-002");
        multaVigente.setMonto(180.0);
        multaVigente.setFechaVencimiento(LocalDate.now().plusDays(10));
        multaVigente.setEstado(EstadoMulta.PENDIENTE);

        when(multaRepository.findByEstadoAndFechaVencimiento(
                eq(EstadoMulta.PENDIENTE), any(LocalDate.class)))
                .thenReturn(List.of());

        multaService.actualizarEstado();

        assertEquals(EstadoMulta.PENDIENTE, multaVigente.getEstado(), "La multa vigente no debe cambiar");
        verify(multaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Varias multas vencidas se actualizan  a vencidas todas")
    void actualizarEstados_debeActualizarTodasLasMultasVencidas() {
        Multa m1 = crearMultaPendienteVencida("MUL-LIMA1", LocalDate.now().minusDays(8));
        Multa m2 = crearMultaPendienteVencida("MUL-LIMA2", LocalDate.now().minusDays(4));
        Multa m3 = crearMultaPendienteVencida("MUL-LIMA3", LocalDate.now().minusDays(1));

        when(multaRepository.findByEstadoAndFechaVencimiento(
                eq(EstadoMulta.PENDIENTE), any(LocalDate.class)))
                .thenReturn(List.of(m1, m2, m3));

        multaService.actualizarEstado();

        assertEquals(EstadoMulta.VENCIDA, m1.getEstado());
        assertEquals(EstadoMulta.VENCIDA, m2.getEstado());
        assertEquals(EstadoMulta.VENCIDA, m3.getEstado());
        verify(multaRepository, times(3)).save(any(Multa.class));
    }

    private Multa crearMultaPendienteVencida(String codigo, LocalDate fechaVencimiento) {
        Multa m = new Multa();
        m.setCodigo(codigo);
        m.setMonto(120.0);
        m.setFechaEmision(fechaVencimiento.minusDays(30));
        m.setFechaVencimiento(fechaVencimiento);
        m.setEstado(EstadoMulta.PENDIENTE);
        m.setInfractor(infractor);
        return m;
    }
}