package android.database;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.Bundle;

public interface Cursor {
    int getCount();

    int getPosition();

    boolean move(int i);

    boolean moveToPosition(int i);

    boolean moveToFirst();

    boolean moveToPrevious();

    boolean isFirst();

    boolean isLast();

    boolean isBeforeFirst();

    boolean isAfterLast();

    boolean moveToLast();

    boolean moveToNext();

    int getColumnIndexOrThrow(String s) throws IllegalArgumentException;

    String getColumnName(int i);

    String[] getColumnNames();

    int getColumnCount();

    byte[] getBlob(int i);

    String getString(int columnId);

    long getLong(int i);

    float getFloat(int i);

    double getDouble(int i);

    int getType(int i);

    boolean isNull(int i);

    void deactivate();

    boolean requery();

    void close();

    void copyStringToBuffer(int i, CharArrayBuffer charArrayBuffer);

    short getShort(int i);

    int getInt(int columnId);

    int getColumnIndex(String column);

    boolean isClosed();

    void registerContentObserver(ContentObserver contentObserver);

    void unregisterContentObserver(ContentObserver contentObserver);

    void registerDataSetObserver(DataSetObserver dataSetObserver);

    void unregisterDataSetObserver(DataSetObserver dataSetObserver);

    void setNotificationUri(ContentResolver contentResolver, Uri uri);

    Uri getNotificationUri();

    boolean getWantsAllOnMoveCalls();

    Bundle getExtras();

    void setExtras(Bundle bundle);

    Bundle respond(Bundle bundle);
}
