package es.uclm.iso2.parking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

/**
 * TU1 - ParkingStay constructor and getters (test design ISO2-2025-Grupo3A04G1-Testing-P1, sections 4.1, 6.1, 7.3, 8, 9.2).
 * "TU1-PW (Tn, Xn)" are the pairwise cases of section 7.3, which have no ID in the design.
 * Cases with the same inputs are implemented once and keep all their IDs.
 */
class ParkingStayTest {

    private static LocalDateTime time(String value) {
        return "null".equals(value) ? null : LocalDateTime.parse(value);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "EU-S-1 / EU-01 / PW-09 / DC-4 / MCDC-2 / TU1-PW (T1 X4), null, 2025-01-15T10:00:00, NullPointerException, Entry time cannot be null",
            "TU1-PW (T1 X5), null, 2025-01-15T10:00:00.000000001, NullPointerException, Entry time cannot be null",
            "TU1-PW (T1 X6), null, 2025-01-15T10:01:00, NullPointerException, Entry time cannot be null",
            "EU-S-2 / EU-02 / PW-01 / DC-5 / MCDC-3 / TU1-PW (T2 X1), 2025-01-15T10:00:00, null, NullPointerException, Exit time cannot be null",
            "EU-S-3 / DC-6 / MCDC-4 / TU1-PW (T2 X2), 2025-01-15T10:00:00, 2025-01-15T09:59:00, IllegalArgumentException, Exit time cannot be earlier than entry time",
            "EU-S-4 / TU1-PW (T2 X3), 2025-01-15T10:00:00, 2025-01-15T09:59:59.999999999, IllegalArgumentException, Exit time cannot be earlier than entry time"
    })
    void invalidStayThrowsTheExpectedException(String ids, String entry, String exit,
                                               String expectedException, String expectedMessage) {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> new ParkingStay(time(entry), time(exit)), ids);

        assertEquals(expectedException, exception.getClass().getSimpleName(), ids);
        assertEquals(expectedMessage, exception.getMessage(), ids);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "EU-S-5 / TU1-PW (T2 X5), 2025-01-15T10:00:00, 2025-01-15T10:00:00.000000001",
            "EU-S-6 / TU1-PW (T2 X6), 2025-01-15T10:00:00, 2025-01-15T10:01:00"
    })
    void validStayKeepsTheGivenValues(String ids, String entry, String exit) {
        ParkingStay stay = new ParkingStay(time(entry), time(exit));

        assertEquals(time(entry), stay.getEntryTime(), ids);
        assertEquals(time(exit), stay.getExitTime(), ids);
    }

    @Test
    void mcdc1_tu1pwT2X4_exitEqualToEntryIsValidAndCostsZero() {
        LocalDateTime entry = LocalDateTime.parse("2025-01-15T10:00:00");
        LocalDateTime exit = LocalDateTime.parse("2025-01-15T10:00:00");

        ParkingStay stay = new ParkingStay(entry, exit);

        assertEquals(entry, stay.getEntryTime());
        assertEquals(exit, stay.getExitTime());
        assertEquals(new BigDecimal("0.00"), new ParkingFeeCalculator().calculate(stay));
    }
}
