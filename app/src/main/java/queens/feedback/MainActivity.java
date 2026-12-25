package queens.feedback;

import android.app.KeyguardManager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

/** The customer's starting screen: tap a face. */
public class MainActivity extends AppCompatActivity {

    private final ActivityResultLauncher<Intent> unlock = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    startActivity(new Intent(this, ResultsActivity.class));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.happy).setOnClickListener(v -> askForComment(Rating.HAPPY));
        findViewById(R.id.sad).setOnClickListener(v -> askForComment(Rating.SAD));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            openResults();
            return true;
        });
    }

    private void askForComment(Rating rating) {
        startActivity(CommentActivity.intent(this, rating));
    }

    /** Customers use this device too, so results need the device's own PIN, pattern or password. */
    @SuppressWarnings("deprecation") // The replacement needs an extra library for the same screen
    private void openResults() {
        KeyguardManager keyguard = getSystemService(KeyguardManager.class);
        Intent confirm = keyguard.createConfirmDeviceCredentialIntent(
                getString(R.string.results), getString(R.string.unlock_reason));
        if (confirm == null) {
            Toast.makeText(this, R.string.lock_needed, Toast.LENGTH_LONG).show();
        } else {
            unlock.launch(confirm);
        }
    }
}
