package br.edu.ifs.ads.logica.asteroidmonitor;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class ValidacaoTest {

    @ParameterizedTest
    @CsvSource({
        "15/12/2026, 15/12/2026, true",
        "15/12/2026, 18/12/2026, true",
        "15/12/2026, 22/12/2026, false"
    })
    void deveValidarPeriodoDatas(
        String inicio,
        String fim,
        boolean expect
    ) {
        assertEquals(
            expect,
            Utilidades.validarPeriodo(inicio, fim, 7)
        );
    }

    @ParameterizedTest
    @CsvSource({
        "31/02/2026, 05/03/2026",
        "abc, 17/12/2026",
        "15/12/2026, abc",
        "15/12/2026, 32/12/2026"
    })
    void deveRejeitarDatasInvalidas(
        String inicio,
        String fim
    ) {
        assertThrows(
            IllegalArgumentException.class,
            () -> Utilidades.validarPeriodo(inicio, fim, 7)
        );
    }

    @ParameterizedTest
    @CsvSource({
        "15/12/2026, 12/12/2026",
        "20/12/2026, 10/12/2026"
    })
    void deveRejeitarDatasInvertidas(
        String inicio,
        String fim
    ) {
        assertThrows(
            IllegalArgumentException.class,
            () -> Utilidades.validarPeriodo(inicio, fim, 7)
        );
    }
}