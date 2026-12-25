package queens.feedback;

import java.util.List;

/** Totals for the staff results screen. */
public record Summary(int happy, int sad) {

    public static Summary of(List<Feedback> entries) {
        int happy = 0;
        for (Feedback entry : entries) {
            if (entry.rating() == Rating.HAPPY) {
                happy++;
            }
        }
        return new Summary(happy, entries.size() - happy);
    }

    public int total() {
        return happy + sad;
    }

    /** Share of happy responses as a whole percentage, or 0 when there are none. */
    public int satisfaction() {
        return total() == 0 ? 0 : Math.round(100f * happy / total());
    }
}
