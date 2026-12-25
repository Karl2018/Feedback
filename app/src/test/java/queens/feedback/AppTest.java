package queens.feedback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Looper;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import com.google.android.material.appbar.MaterialToolbar;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class AppTest {

    private final Context context = ApplicationProvider.getApplicationContext();

    private List<Feedback> saved() {
        try (FeedbackStore store = new FeedbackStore(context)) {
            return store.all();
        }
    }

    private void add(Rating rating, String comment) {
        try (FeedbackStore store = new FeedbackStore(context)) {
            store.add(new Feedback(Instant.now(), rating, comment));
        }
    }

    @Test
    public void tappingAFaceAsksForAComment() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.sad).performClick();
                Intent next = shadowOf(activity).getNextStartedActivity();
                assertEquals(CommentActivity.class.getName(), next.getComponent().getClassName());
            });
        }
        assertTrue("Nothing is saved until they finish", saved().isEmpty());
    }

    @Test
    public void sendSavesRatingAndCommentOnce() {
        try (ActivityScenario<CommentActivity> scenario =
                     ActivityScenario.launch(CommentActivity.intent(context, Rating.SAD))) {
            scenario.onActivity(activity -> {
                ((TextView) activity.findViewById(R.id.comment)).setText("  Long queue ");
                activity.findViewById(R.id.send).performClick();
                activity.findViewById(R.id.send).performClick();
            });
        }
        assertEquals(1, saved().size());
        assertEquals(Rating.SAD, saved().get(0).rating());
        assertEquals("Long queue", saved().get(0).comment());
    }

    @Test
    public void walkingAwaySavesRatingWithoutHalfTypedComment() {
        try (ActivityScenario<CommentActivity> scenario =
                     ActivityScenario.launch(CommentActivity.intent(context, Rating.HAPPY))) {
            scenario.onActivity(activity -> {
                ((TextView) activity.findViewById(R.id.comment)).setText("The staff wer");
                shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(CommentActivity.IDLE_MILLIS));
                assertTrue(activity.isFinishing());
            });
        }
        assertEquals(1, saved().size());
        assertEquals("", saved().get(0).comment());
    }

    @Test
    public void goingBackCancels() {
        try (ActivityScenario<CommentActivity> scenario =
                     ActivityScenario.launch(CommentActivity.intent(context, Rating.HAPPY))) {
            scenario.onActivity(activity -> activity.getOnBackPressedDispatcher().onBackPressed());
        }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMinutes(5));
        assertTrue(saved().isEmpty());
    }

    @Test
    public void resultsNeedTheDeviceScreenLock() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                MaterialToolbar toolbar = activity.findViewById(R.id.toolbar);

                toolbar.getMenu().performIdentifierAction(R.id.action_results, 0);
                assertNull("No screen lock, no results", shadowOf(activity).getNextStartedActivity());

                shadowOf(activity.getSystemService(KeyguardManager.class)).setIsDeviceSecure(true);
                shadowOf(activity.getSystemService(KeyguardManager.class)).setIsKeyguardSecure(true);
                toolbar.getMenu().performIdentifierAction(R.id.action_results, 0);
                Intent confirm = shadowOf(activity).getNextStartedActivityForResult().intent;
                assertEquals("android.app.action.CONFIRM_DEVICE_CREDENTIAL", confirm.getAction());

                shadowOf(activity).clearNextStartedActivities(); // Forget the unlock screen itself

                shadowOf(activity).receiveResult(confirm, Activity.RESULT_CANCELED, null);
                assertNull("Failed unlock, no results", shadowOf(activity).getNextStartedActivity());

                toolbar.getMenu().performIdentifierAction(R.id.action_results, 0);
                confirm = shadowOf(activity).getNextStartedActivityForResult().intent;
                shadowOf(activity).clearNextStartedActivities();
                shadowOf(activity).receiveResult(confirm, Activity.RESULT_OK, null);
                assertEquals(ResultsActivity.class.getName(),
                        shadowOf(activity).getNextStartedActivity().getComponent().getClassName());
            });
        }
    }

    @Test
    public void resultsShowTotalsAndExport() {
        add(Rating.HAPPY, "Quick fix");
        add(Rating.HAPPY, "");
        add(Rating.SAD, "=1+1");
        try (ActivityScenario<ResultsActivity> scenario = ActivityScenario.launch(ResultsActivity.class)) {
            scenario.onActivity(activity -> {
                assertEquals("67% satisfied", ((TextView) activity.findViewById(R.id.satisfaction)).getText().toString());
                assertTrue(((TextView) activity.findViewById(R.id.comments)).getText().toString().contains("Quick fix"));

                activity.findViewById(R.id.export).performClick();
                Intent share = shadowOf(activity).getNextStartedActivity().getParcelableExtra(Intent.EXTRA_INTENT, Intent.class);
                Uri uri = share.getParcelableExtra(Intent.EXTRA_STREAM, Uri.class);
                try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
                    String csv = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    assertEquals(4, csv.split("\r\n").length);
                    assertTrue(csv.contains("\"'=1+1\""));
                } catch (IOException e) {
                    throw new AssertionError(e);
                }
            });
        }
    }

    @Test
    public void emptyResultsCannotBeExported() {
        try (ActivityScenario<ResultsActivity> scenario = ActivityScenario.launch(ResultsActivity.class)) {
            scenario.onActivity(activity -> assertFalse(activity.findViewById(R.id.export).isEnabled()));
        }
    }
}
