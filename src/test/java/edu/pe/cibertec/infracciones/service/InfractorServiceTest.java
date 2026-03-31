package edu.pe.cibertec.infracciones.service;

import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.VehiculoRepository;
import edu.pe.cibertec.infracciones.service.impl.InfractorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InfractorServiceTest {

    @Mock
    private InfractorRepository infractorRepository;

    @Mock
    private MultaRepository multaRepository;

    @Mock
    private VehiculoRepository vehiculoRepository;

    @InjectMocks
    private InfractorServiceImpl infractorService;

    private Infractor infractor;

    @BeforeEach
    void setUp() {
        infractor = new Infractor();
        infractor.setId(1L);
        infractor.setDni("74839201");
        infractor.setNombre("Miguel");
        infractor.setApellido("Quispe");
        infractor.setEmail("miguel.quispe@gmail.com");
        infractor.setBloqueado(false);
    }

    @Test
    @DisplayName("Infractor con 2 vencidas no debe ser bloqueado")
    void verificarBloqueo_noDebeBloquear_cuandoTieneMenosDeTresVencidas() {
        Multa multaUno = crearMulta(EstadoMulta.VENCIDA);
        Multa multaDos = crearMulta(EstadoMulta.VENCIDA);

        when(infractorRepository.findById(1L)).thenReturn(Optional.of(infractor));
        when(multaRepository.findByInfractor_IdAndEstado(1L, EstadoMulta.VENCIDA))
                .thenReturn(List.of(multaUno, multaDos));

        infractorService.verificarBloqueo(1L);

        assertFalse(infractor.isBloqueado(), "No se esperaba bloqueo con solo 2 multas vencidas");
        verify(infractorRepository, never()).save(any());
    }

    @Test
    @DisplayName("Infractor con 3 vencidas debe bloquearse")
    void verificarBloqueo_debeBloquear_cuandoAlcanzaTresVencidas() {
        Multa multaUno = crearMulta(EstadoMulta.VENCIDA);
        Multa multaDos = crearMulta(EstadoMulta.VENCIDA);
        Multa multaTres = crearMulta(EstadoMulta.VENCIDA);

        when(infractorRepository.findById(1L)).thenReturn(Optional.of(infractor));
        when(multaRepository.findByInfractor_IdAndEstado(1L, EstadoMulta.VENCIDA))
                .thenReturn(List.of(multaUno, multaDos, multaTres));

        infractorService.verificarBloqueo(1L);

        assertTrue(infractor.isBloqueado(), "El infractor debe bloquearse al llegar a 3 vencidas");
        verify(infractorRepository, times(1)).save(infractor);
    }

    @Test
    @DisplayName("Infractor con más de 3 vencidas  debe bloquearse")
    void verificarBloqueo_debeBloquear_cuandoSuperaTresVencidas() {
        List<Multa> vencidas = List.of(
                crearMulta(EstadoMulta.VENCIDA),
                crearMulta(EstadoMulta.VENCIDA),
                crearMulta(EstadoMulta.VENCIDA),
                crearMulta(EstadoMulta.VENCIDA)
        );

        when(infractorRepository.findById(1L)).thenReturn(Optional.of(infractor));
        when(multaRepository.findByInfractor_IdAndEstado(1L, EstadoMulta.VENCIDA))
                .thenReturn(vencidas);

        infractorService.verificarBloqueo(1L);

        assertTrue(infractor.isBloqueado(), "Con 4 vencidas el bloqueo debe aplicarse");
        verify(infractorRepository, times(1)).save(infractor);
    }

    private Multa crearMulta(EstadoMulta estado) {
        Multa multa = new Multa();
        multa.setEstado(estado);
        multa.setInfractor(infractor);
        return multa;
    }
}