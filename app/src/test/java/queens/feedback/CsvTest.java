package queens.feedback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.Instant;
import java.util.List;

public class CsvTest {

    private static String row(String comment) {
        Feedback entry = new Feedback(Instant.parse("2026-01-02T03:04:05Z"), Rating.SAD, comment);
        return Csv.from(List.of(entry)).split("\r\n", 2)[1];
    }

    @Test
    public void emptyExportStillHasHeader() {
        assertEquals("time_utc,rating,comment\r\n", Csv.from(List.of()));
    }

    @Test
    public void quotesCommasQuotesAndNewLines() {
        assertEquals("2026-01-02T03:04:05Z,SAD,\"slow, \"\"very\"\"\nslow\"\r\n", row("slow, \"very\"\nslow"));
    }

    @Test
    public void formulasAreNeutralised() {
        for (String formula : List.of("=1+1", "+1", "-1", "@SUM(A1)", "\t=1+1")) {
            assertTrue(formula, row(formula).contains(",\"'" + formula));
        }
    }
}
