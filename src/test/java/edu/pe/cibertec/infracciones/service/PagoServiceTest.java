package edu.pe.cibertec.infracciones.service;

import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.model.Pago;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.PagoRepository;
import edu.pe.cibertec.infracciones.service.impl.PagoServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private MultaRepository multaRepository;

    @InjectMocks
    private PagoServiceImpl pagoService;

    @Test
    @DisplayName("Pago el mismo dia de emisión aplica 20% de descuento")
    void procesarPago_mismoDiaEmision_aplicaDescuento20() {
        Multa multa = new Multa();
        multa.setId(1L);
        multa.setMonto(500.0);
        multa.setFechaEmision(LocalDate.now());
        multa.setFechaVencimiento(LocalDate.now().plusDays(30));
        multa.setEstado(EstadoMulta.PENDIENTE);

        when(multaRepository.findById(1L)).thenReturn(Optional.of(multa));
        when(pagoRepository.save(any(Pago.class))).thenAnswer(i -> i.getArgument(0));

        var resultado = pagoService.procesarPago(1L);

        assertEquals(400.0, resultado.getMontoPagado());
        assertEquals(EstadoMulta.PAGADA, multa.getEstado());
    }

    @Test
    @DisplayName("Multa vencida hace 2 dias aplica recargo 15% sin descuento")
    void procesarPago_multaVencida_aplicaRecargo_conArgumentCaptor() {
        Multa multa = new Multa();
        multa.setId(2L);
        multa.setMonto(500.0);
        multa.setFechaEmision(LocalDate.now().minusDays(12));
        multa.setFechaVencimiento(LocalDate.now().minusDays(2));
        multa.setEstado(EstadoMulta.PENDIENTE);

        when(multaRepository.findById(2L)).thenReturn(Optional.of(multa));
        when(pagoRepository.save(any(Pago.class))).thenAnswer(i -> i.getArgument(0));

        ArgumentCaptor<Pago> pagoCaptor = ArgumentCaptor.forClass(Pago.class);

        pagoService.procesarPago(2L);

        verify(pagoRepository, times(1)).save(pagoCaptor.capture());

        Pago capturado = pagoCaptor.getValue();
        assertEquals(0.0, capturado.getDescuentoAplicado());
        assertEquals(75.0, capturado.getRecargo());
        assertEquals(575.0, capturado.getMontoPagado());
    }
}