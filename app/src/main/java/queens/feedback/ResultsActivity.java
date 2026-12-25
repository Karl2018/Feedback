package queens.feedback;

import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;

/** Staff view: totals, recent comments and export. */
public class ResultsActivity extends AppCompatActivity {

    static final long IDLE_MILLIS = 60_000;

    private static final String TAG = "ResultsActivity";
    private static final int RECENT_COMMENTS = 20;

    private final IdleTimer idleTimer = new IdleTimer(IDLE_MILLIS, this::finish);
    private FeedbackStore store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);
        store = new FeedbackStore(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        findViewById(R.id.export).setOnClickListener(v -> export());
        findViewById(R.id.delete).setOnClickListener(v -> confirmDelete());
        showResults();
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

    @Override
    protected void onDestroy() {
        store.close();
        super.onDestroy();
    }

    private void showResults() {
        List<Feedback> entries = store.all();
        Summary summary = Summary.of(entries);
        boolean empty = summary.total() == 0;

        TextView satisfaction = findViewById(R.id.satisfaction);
        satisfaction.setText(empty ? getString(R.string.no_feedback)
                : getString(R.string.satisfaction, summary.satisfaction()));

        TextView totals = findViewById(R.id.totals);
        totals.setText(getString(R.string.totals, summary.happy(), summary.sad()));
        totals.setVisibility(empty ? View.GONE : View.VISIBLE);

        TextView comments = findViewById(R.id.comments);
        comments.setText(recentComments(entries));

        findViewById(R.id.export).setEnabled(!empty);
        findViewById(R.id.delete).setEnabled(!empty);
    }

    private String recentComments(List<Feedback> entries) {
        DateTimeFormatter format = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)
                .withZone(ZoneId.systemDefault());
        StringBuilder text = new StringBuilder();
        int shown = 0;
        for (Feedback entry : entries) {
            if (entry.comment().isEmpty()) {
                continue;
            }
            if (shown++ == RECENT_COMMENTS) {
                break;
            }
            String rating = getString(entry.rating() == Rating.HAPPY ? R.string.happy : R.string.sad);
            text.append(format.format(entry.time())).append('\n')
                    .append(getString(R.string.comment_row, rating, entry.comment())).append("\n\n");
        }
        return shown == 0 ? getString(R.string.no_comments) : text.toString().trim();
    }

    private void export() {
        try {
            File folder = new File(getCacheDir(), "exports");
            Files.createDirectories(folder.toPath());
            File file = new File(folder, "feedback.csv");
            Files.write(file.toPath(), Csv.from(store.all()).getBytes(StandardCharsets.UTF_8));

            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".files", file);
            Intent share = new Intent(Intent.ACTION_SEND)
                    .setType("text/csv")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            share.setClipData(ClipData.newRawUri(null, uri));
            startActivity(Intent.createChooser(share, getString(R.string.export)));
        } catch (IOException e) {
            Log.e(TAG, "Could not write export", e);
            Toast.makeText(this, R.string.export_failed, Toast.LENGTH_LONG).show();
        }
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.delete_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete_all, (dialog, which) -> {
                    store.deleteAll();
                    // The last export holds the same comments
                    File export = new File(getCacheDir(), "exports/feedback.csv");
                    if (export.exists() && !export.delete()) {
                        Log.w(TAG, "Could not delete the last export");
                    }
                    showResults();
                })
                .show();
    }
}
