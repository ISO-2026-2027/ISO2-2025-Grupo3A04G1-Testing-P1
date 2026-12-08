package es.uclm.iso2.parking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * TU3 - ParkingApp.main (test design ISO2-2025-Grupo3A04G1-Testing-P1, sections 4.3, 6.3, 7.3, 8).
 * The console is replaced by text in memory. Cases with the same inputs are implemented once and keep all their IDs.
 */
class ParkingAppTest {

    private static final String INVALID_FORMAT = "Error: invalid date/time format. Use dd/MM/yyyy HH:mm.";

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    @BeforeEach
    void redirectOutput() throws Exception {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, "UTF-8"));
    }

    @AfterEach
    void restoreConsole() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    /** Test values of section 4.3. null = end of file (U10, X7). */
    private static String line(String code) {
        switch (code) {
            case "U1": return "15/01/2025 10:00";
            case "U2": return "15-01-2025 10:00";
            case "U3": return "29/02/2024 10:00";
            case "U4": return "29/02/2025 10:00";
            case "U5": return "31/04/2025 10:00";
            case "U6": return "15/01/2025 24:00";
            case "U7": return "15/01/2025 9:00";
            case "U8": return "";
            case "U9": return " 15/01/2025 10:00";
            case "X1": return "15/01/2025 11:00";
            case "X2": return "15/01/2025 09:59";
            case "X3": return "15/01/2025 10:00";
            case "X4": return "15-01-2025 11:00";
            case "X5": return "31/04/2025 10:00";
            case "X6": return "";
            default: return null;
        }
    }

    private static void typeOnKeyboard(String entryCode, String exitCode) {
        StringBuilder keyboard = new StringBuilder();
        if (line(entryCode) != null) {
            keyboard.append(line(entryCode)).append('\n');
            if (line(exitCode) != null) {
                keyboard.append(line(exitCode)).append('\n');
            }
        }
        System.setIn(new ByteArrayInputStream(keyboard.toString().getBytes(StandardCharsets.UTF_8)));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "PU-01 / EU-UI-01 / DC-7, U1, X1, Total parking fee: 1.50 €",
            "PU-02 / EU-UI-02 / DC-9, U1, X2, Error: Exit time cannot be earlier than entry time",
            "PU-03 / EU-UI-03, U1, X3, Total parking fee: 0.00 €",
            "PU-04 / EU-UI-04, U1, X4, " + INVALID_FORMAT,
            "PU-05 / EU-UI-05, U1, X5, " + INVALID_FORMAT,
            "PU-06, U1, X6, " + INVALID_FORMAT,
            "PU-08, U3, X1, Total parking fee: 6440.00 €",
            "PU-09, U3, X2, Total parking fee: 6440.00 €",
            "PU-10, U3, X3, Total parking fee: 6440.00 €",
            "PU-11, U3, X4, " + INVALID_FORMAT,
            "PU-12, U3, X5, " + INVALID_FORMAT,
            "PU-13 / EU-UI-06, U3, X6, " + INVALID_FORMAT,
            "PU-15 / EU-UI-08 / DC-8, U2, X1, " + INVALID_FORMAT,
            "PU-16, U2, X2, " + INVALID_FORMAT,
            "PU-17, U2, X3, " + INVALID_FORMAT,
            "PU-18, U4, X1, " + INVALID_FORMAT,
            "PU-19 / EU-UI-09, U4, X2, " + INVALID_FORMAT,
            "PU-20, U4, X3, " + INVALID_FORMAT,
            "PU-21, U5, X1, " + INVALID_FORMAT,
            "PU-22, U5, X2, " + INVALID_FORMAT,
            "PU-23 / EU-UI-10, U5, X3, " + INVALID_FORMAT,
            "PU-24 / EU-UI-11, U6, X1, " + INVALID_FORMAT,
            "PU-25, U6, X2, " + INVALID_FORMAT,
            "PU-26, U6, X3, " + INVALID_FORMAT,
            "PU-27, U7, X1, " + INVALID_FORMAT,
            "PU-28 / EU-UI-12, U7, X2, " + INVALID_FORMAT,
            "PU-29, U7, X3, " + INVALID_FORMAT,
            "PU-30, U8, X1, " + INVALID_FORMAT,
            "PU-31, U8, X2, " + INVALID_FORMAT,
            "PU-32 / EU-UI-13, U8, X3, " + INVALID_FORMAT,
            "PU-33 / EU-UI-14, U9, X1, " + INVALID_FORMAT,
            "PU-34, U9, X2, " + INVALID_FORMAT,
            "PU-35, U9, X3, " + INVALID_FORMAT
    })
    void printsTheExpectedMessage(String ids, String entryCode, String exitCode, String expectedMessage) {
        typeOnKeyboard(entryCode, exitCode);

        ParkingApp.main(new String[0]);

        String screen = new String(output.toByteArray(), StandardCharsets.UTF_8);
        assertTrue(screen.contains(expectedMessage), ids + " printed: " + screen);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "PU-07, U1, X7",
            "PU-14 / EU-UI-07, U3, X7",
            "PU-36 / PU-37 / PU-38 / EU-UI-15, U10, X2"
    })
    void endOfInputThrowsNoSuchElementException(String ids, String entryCode, String exitCode) {
        typeOnKeyboard(entryCode, exitCode);

        NoSuchElementException exception = assertThrows(NoSuchElementException.class,
                () -> ParkingApp.main(new String[0]), ids);

        assertEquals(NoSuchElementException.class, exception.getClass(), ids);
        assertEquals("No line found", exception.getMessage(), ids);
    }
}
