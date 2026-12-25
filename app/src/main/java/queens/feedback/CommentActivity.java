package queens.feedback;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.time.Instant;

/**
 * Offers an optional comment, then saves the rating.
 * Going back cancels, in case the customer tapped the wrong face. Walking away saves the rating alone.
 */
public class CommentActivity extends AppCompatActivity {

    static final long IDLE_MILLIS = 60_000;

    private static final String TAG = "CommentActivity";
    private static final String EXTRA_RATING = "rating";

    private final IdleTimer idleTimer = new IdleTimer(IDLE_MILLIS, () -> save(""));
    private Rating rating;

    static Intent intent(Context context, Rating rating) {
        return new Intent(context, CommentActivity.class).putExtra(EXTRA_RATING, rating.name());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comment);
        rating = Rating.valueOf(getIntent().getStringExtra(EXTRA_RATING));

        boolean happy = rating == Rating.HAPPY;
        ((ImageView) findViewById(R.id.face)).setImageResource(happy ? R.drawable.face_happy : R.drawable.face_sad);
        ((TextView) findViewById(R.id.title)).setText(happy ? R.string.comment_title_happy : R.string.comment_title_sad);

        EditText comment = findViewById(R.id.comment);
        comment.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                idleTimer.restart(); // The on-screen keyboard doesn't count as touching the app
            }
        });

        findViewById(R.id.skip).setOnClickListener(v -> save(""));
        findViewById(R.id.send).setOnClickListener(v -> save(comment.getText().toString().trim()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        idleTimer.restart();
    }

    @Override
    protected void onPause() {
        idleTimer.stop();
        super.onPause();
    }

    @Override
    public void onUserInteraction() {
        super.onUserInteraction();
        idleTimer.restart();
    }

    private void save(String comment) {
        if (isFinishing()) {
            return; // A double tap must not count twice
        }
        int message = R.string.thank_you;
        try (FeedbackStore store = new FeedbackStore(this)) {
            store.add(new Feedback(Instant.now(), rating, comment));
        } catch (SQLiteException e) {
            Log.e(TAG, "Could not save feedback", e);
            message = R.string.save_failed;
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        finish();
    }
}
