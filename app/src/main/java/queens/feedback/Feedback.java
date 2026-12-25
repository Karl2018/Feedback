package queens.feedback;

import java.time.Instant;

/** One customer's response. The comment is empty when they skipped it. */
public record Feedback(Instant time, Rating rating, String comment) {
}
