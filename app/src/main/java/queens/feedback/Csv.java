package queens.feedback;

import java.util.List;

/** Turns feedback into CSV that is safe to open in Excel. */
public final class Csv {

    private Csv() {
    }

    public static String from(List<Feedback> entries) {
        StringBuilder csv = new StringBuilder("time_utc,rating,comment\r\n");
        for (Feedback entry : entries) {
            csv.append(entry.time()).append(',')
                    .append(entry.rating()).append(',')
                    .append(quote(entry.comment())).append("\r\n");
        }
        return csv.toString();
    }

    private static String quote(String text) {
        // Customers type this text. A leading = + - or @ would run as a formula in Excel.
        String safe = text.matches("(?s)\\s*[=+\\-@].*") ? "'" + text : text;
        return '"' + safe.replace("\"", "\"\"") + '"';
    }
}
