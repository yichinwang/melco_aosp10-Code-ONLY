package android.database.sqlite;

import android.content.Context;

public abstract class SQLiteOpenHelper {
    public SQLiteOpenHelper(Context context, String databaseName, Object o, int databaseVersion3) {}

    public abstract void onCreate(SQLiteDatabase database);

    public abstract void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion);

    public SQLiteDatabase getWritableDatabase() {
        return null;
    }
}
