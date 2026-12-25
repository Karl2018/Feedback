package queens.feedback;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.time.Instant;
import java.util.List;

public class SummaryTest {

    private static Feedback entry(Rating rating) {
        return new Feedback(Instant.EPOCH, rating, "");
    }

    @Test
    public void noFeedbackDoesNotDivideByZero() {
        assertEquals(0, Summary.of(List.of()).satisfaction());
    }

    @Test
    public void countsAndRounds() {
        Summary summary = Summary.of(List.of(entry(Rating.HAPPY), entry(Rating.HAPPY), entry(Rating.SAD)));
        assertEquals(2, summary.happy());
        assertEquals(1, summary.sad());
        assertEquals(67, summary.satisfaction());
    }
}
