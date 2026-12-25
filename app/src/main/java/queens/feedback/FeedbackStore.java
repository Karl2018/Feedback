package queens.feedback;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Saves feedback in a private database on the device. */
public class FeedbackStore extends SQLiteOpenHelper {

    private static final String TABLE = "feedback";

    public FeedbackStore(Context context) {
        super(context, "feedback.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "time INTEGER NOT NULL, "
                + "rating TEXT NOT NULL, "
                + "comment TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Only one version so far
    }

    /** Throws SQLiteException if the entry cannot be saved, for example when storage is full. */
    public void add(Feedback entry) {
        ContentValues values = new ContentValues();
        values.put("time", entry.time().toEpochMilli());
        values.put("rating", entry.rating().name());
        values.put("comment", entry.comment());
        getWritableDatabase().insertOrThrow(TABLE, null, values);
    }

    /** All feedback, newest first. */
    public List<Feedback> all() {
        List<Feedback> entries = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(TABLE,
                new String[]{"time", "rating", "comment"}, null, null, null, null, "id DESC")) {
            while (cursor.moveToNext()) {
                entries.add(new Feedback(
                        Instant.ofEpochMilli(cursor.getLong(0)),
                        Rating.valueOf(cursor.getString(1)),
                        cursor.getString(2)));
            }
        }
        return entries;
    }

    public void deleteAll() {
        getWritableDatabase().delete(TABLE, null, null);
    }
}
