package queens.feedback;

import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;

/** Draws each screen to app/build/screenshots. The README pictures come from here. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 35, qualifiers = "en-rGB-w411dp-h731dp-xhdpi")
public class ScreenshotTest {

    private final Context context = ApplicationProvider.getApplicationContext();

    private void capture(String name, Intent intent) {
        try (ActivityScenario<Activity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                View view = activity.getWindow().getDecorView();
                Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
                view.draw(new Canvas(bitmap));
                File folder = new File("build/screenshots");
                assertTrue(folder.isDirectory() || folder.mkdirs());
                try (FileOutputStream out = new FileOutputStream(new File(folder, name + ".png"))) {
                    assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out));
                } catch (IOException e) {
                    throw new AssertionError(e);
                }
            });
        }
    }

    @Test
    public void mainScreen() {
        capture("main", new Intent(context, MainActivity.class));
    }

    @Test
    public void commentScreen() {
        capture("comment", CommentActivity.intent(context, Rating.SAD));
    }

    @Test
    public void resultsScreen() {
        try (FeedbackStore store = new FeedbackStore(context)) {
            Instant start = Instant.parse("2026-01-12T09:00:00Z");
            String[] comments = {"", "Laptop sorted in ten minutes", "", "Long queue at lunchtime", "Really friendly staff"};
            for (int i = 0; i < comments.length; i++) {
                store.add(new Feedback(start.plusSeconds(i * 2400L), i == 3 ? Rating.SAD : Rating.HAPPY, comments[i]));
            }
        }
        capture("results", new Intent(context, ResultsActivity.class));
    }
}
