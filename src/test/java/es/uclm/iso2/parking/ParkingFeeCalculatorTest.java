package es.uclm.iso2.parking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * TU2 - ParkingFeeCalculator.calculate (test design ISO2-2025-Grupo3A04G1-Testing-P1, sections 4.2, 6.2, 7.2, 8).
 * Cases with the same inputs are implemented once and keep all their IDs.
 */
class ParkingFeeCalculatorTest {

    private final ParkingFeeCalculator calculator = new ParkingFeeCalculator();

    private static LocalDateTime time(String value) {
        return "null".equals(value) ? null : LocalDateTime.parse(value);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "EU-04, 2025-01-15T23:50:00, 2025-01-15T23:51:59, 0.00",
            "EU-05 / PW-23, 2024-02-28T23:50:00, 2024-02-29T00:19:00, 0.00",
            "EU-06 / PW-25, 2025-01-15T10:00:00, 2025-01-15T10:30:00, 0.00",
            "EU-07, 2025-01-15T00:00:00, 2025-01-15T00:31:59, 0.05",
            "EU-08 / PW-37, 2025-01-15T23:50:00, 2025-01-16T06:59:00, 19.95",
            "EU-09, 2024-02-28T23:50:00, 2024-02-29T07:00:59, 20.00",
            "EU-10 / PW-45, 2025-01-15T10:00:00, 2025-01-15T17:11:00, 20.00",
            "EU-11, 2025-01-15T00:00:00, 2025-01-16T00:00:59, 20.00",
            "EU-12 / PW-57, 2025-01-15T23:50:00, 2025-01-18T23:50:00, 60.00",
            "PW-10, 2025-01-15T10:00:00, 2025-01-15T10:00:59, 0.00",
            "PW-11, 2025-01-15T00:00:00, 2025-01-15T00:00:00, 0.00",
            "PW-12, 2025-01-15T23:50:00, 2025-01-15T23:50:59, 0.00",
            "PW-13, 2024-02-28T23:50:00, 2024-02-28T23:50:00, 0.00",
            "PW-15, 2025-01-15T10:00:00, 2025-01-15T10:01:00, 0.00",
            "PW-16, 2025-01-15T00:00:00, 2025-01-15T00:01:59, 0.00",
            "PW-17, 2025-01-15T23:50:00, 2025-01-15T23:51:00, 0.00",
            "PW-18, 2024-02-28T23:50:00, 2024-02-28T23:51:59, 0.00",
            "PW-20, 2025-01-15T10:00:00, 2025-01-15T10:29:59, 0.00",
            "PW-21, 2025-01-15T00:00:00, 2025-01-15T00:29:00, 0.00",
            "PW-22, 2025-01-15T23:50:00, 2025-01-16T00:19:59, 0.00",
            "PW-26, 2025-01-15T00:00:00, 2025-01-15T00:30:59, 0.00",
            "PW-27, 2025-01-15T23:50:00, 2025-01-16T00:20:00, 0.00",
            "PW-28, 2024-02-28T23:50:00, 2024-02-29T00:20:59, 0.00",
            "PW-30, 2025-01-15T10:00:00, 2025-01-15T10:31:59, 0.05",
            "PW-31, 2025-01-15T00:00:00, 2025-01-15T00:31:00, 0.05",
            "PW-32, 2025-01-15T23:50:00, 2025-01-16T00:21:59, 0.05",
            "PW-33, 2024-02-28T23:50:00, 2024-02-29T00:21:00, 0.05",
            "PW-35, 2025-01-15T10:00:00, 2025-01-15T17:09:00, 19.95",
            "PW-36, 2025-01-15T00:00:00, 2025-01-15T07:09:59, 19.95",
            "PW-38, 2024-02-28T23:50:00, 2024-02-29T06:59:59, 19.95",
            "PW-40, 2025-01-15T10:00:00, 2025-01-15T17:10:59, 20.00",
            "PW-41, 2025-01-15T00:00:00, 2025-01-15T07:10:00, 20.00",
            "PW-42, 2025-01-15T23:50:00, 2025-01-16T07:00:59, 20.00",
            "PW-43, 2024-02-28T23:50:00, 2024-02-29T07:00:00, 20.00",
            "PW-46, 2025-01-15T00:00:00, 2025-01-15T07:11:59, 20.00",
            "PW-47, 2025-01-15T23:50:00, 2025-01-16T07:01:00, 20.00",
            "PW-48, 2024-02-28T23:50:00, 2024-02-29T07:01:59, 20.00",
            "PW-50, 2025-01-15T10:00:00, 2025-01-16T10:00:59, 40.00",
            "PW-51, 2025-01-15T00:00:00, 2025-01-16T00:00:00, 20.00",
            "PW-52, 2025-01-15T23:50:00, 2025-01-16T23:50:59, 20.00",
            "PW-53, 2024-02-28T23:50:00, 2024-02-29T23:50:00, 20.00",
            "PW-55, 2025-01-15T10:00:00, 2025-01-18T10:00:00, 80.00",
            "PW-56, 2025-01-15T00:00:00, 2025-01-18T00:00:59, 60.00",
            "PW-58, 2024-02-28T23:50:00, 2024-03-02T23:50:59, 60.00",
            "DC-2, 2025-01-15T23:50:00, 2025-01-16T00:21:00, 0.05",
            "DC-3, 2025-01-15T10:00:00, 2025-01-16T10:00:00, 40.00",
            "EG-1 / EU-14, 2024-12-31T23:45:00, 2025-01-01T00:45:00, 1.50",
            "EG-2 / EU-15, 2025-01-15T23:59:30, 2025-01-16T00:31:00, 0.05",
            "EG-3 / EU-16, 2025-01-15T10:00:30, 2025-01-15T10:31:00, 0.00",
            "EG-4 / EU-17, 2025-01-15T12:00:00, 2025-01-16T12:00:00, 40.00",
            "EG-5 / EU-18, 2025-01-01T10:00:00, 2026-01-01T10:00:00, 7320.00"
    })
    void calculatesTheExpectedFee(String ids, String entry, String exit, String expectedFee) {
        BigDecimal fee = calculator.calculate(new ParkingStay(time(entry), time(exit)));

        assertEquals(new BigDecimal(expectedFee), fee, ids);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "EU-03 / PW-06, 2025-01-15T00:00:00, 2025-01-14T23:59:00, IllegalArgumentException, Exit time cannot be earlier than entry time",
            "PW-02, 2025-01-15T00:00:00, null, NullPointerException, Exit time cannot be null",
            "PW-03, 2025-01-15T23:50:00, null, NullPointerException, Exit time cannot be null",
            "PW-04, 2024-02-28T23:50:00, null, NullPointerException, Exit time cannot be null",
            "PW-05, 2025-01-15T10:00:00, 2025-01-15T09:59:59, IllegalArgumentException, Exit time cannot be earlier than entry time",
            "PW-07, 2025-01-15T23:50:00, 2025-01-15T23:49:59, IllegalArgumentException, Exit time cannot be earlier than entry time",
            "PW-08, 2024-02-28T23:50:00, 2024-02-28T23:49:00, IllegalArgumentException, Exit time cannot be earlier than entry time",
            "PW-14, null, 2025-01-15T10:01:59, NullPointerException, Entry time cannot be null",
            "PW-19, null, 2025-01-15T10:29:00, NullPointerException, Entry time cannot be null",
            "PW-24, null, 2025-01-15T10:30:59, NullPointerException, Entry time cannot be null",
            "PW-29, null, 2025-01-15T10:31:00, NullPointerException, Entry time cannot be null",
            "PW-34, null, 2025-01-15T17:09:59, NullPointerException, Entry time cannot be null",
            "PW-39, null, 2025-01-15T17:10:00, NullPointerException, Entry time cannot be null",
            "PW-44, null, 2025-01-15T17:11:59, NullPointerException, Entry time cannot be null",
            "PW-49, null, 2025-01-16T10:00:00, NullPointerException, Entry time cannot be null",
            "PW-54, null, 2025-01-18T10:00:59, NullPointerException, Entry time cannot be null"
    })
    void throwsTheExpectedException(String ids, String entry, String exit,
                                    String expectedException, String expectedMessage) {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> calculator.calculate(new ParkingStay(time(entry), time(exit))), ids);

        assertEquals(expectedException, exception.getClass().getSimpleName(), ids);
        assertEquals(expectedMessage, exception.getMessage(), ids);
    }

    @Test
    void eu13_dc1_nullStayThrowsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> calculator.calculate(null));

        assertEquals(NullPointerException.class, exception.getClass());
        assertEquals("Parking stay cannot be null", exception.getMessage());
    }

    @Test
    void eg6_eu19_maximumDateThrowsDateTimeException() {
        ParkingStay stay = new ParkingStay(LocalDateTime.MAX.minusHours(1), LocalDateTime.MAX);

        DateTimeException exception = assertThrows(DateTimeException.class,
                () -> calculator.calculate(stay));

        assertEquals(DateTimeException.class, exception.getClass());
    }
}
