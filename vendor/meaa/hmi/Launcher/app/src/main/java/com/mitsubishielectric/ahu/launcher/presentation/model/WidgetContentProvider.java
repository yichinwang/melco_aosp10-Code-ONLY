/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.model;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.List;


/**
 * Created by artur.menchenko@globallogic.com on 3/26/19.
 */
public final class WidgetContentProvider extends ContentProvider {

    private static final String TAG = WidgetContentProvider.class.getSimpleName();

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
    private static final String AUTHORITY = "com.mitsubishielectric.ahu.launcher.Widgets";
    private static final String VISIBLE_WIDGETS_DATASET = "visibleWidgets";
    private static final int VISIBLE_WIDGETS_DATASET_CODE = 2;

    static {
        uriMatcher.addURI(AUTHORITY, VISIBLE_WIDGETS_DATASET, VISIBLE_WIDGETS_DATASET_CODE);
    }

    private HomePagesManager mHomePagesManager;

    @Override
    public boolean onCreate() {
        mHomePagesManager = HomePagesManager.getInstance();
        return true;
    }

    /**
     * Method for retrieving visible widgets
     */
    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        if (uriMatcher.match(uri) == VISIBLE_WIDGETS_DATASET_CODE) {
            MatrixCursor cursor = new MatrixCursor(new String[]{VISIBLE_WIDGETS_DATASET});
            List<String> visibleWidgets = mHomePagesManager.getVisibleWidgets();
            for (String s : visibleWidgets) {
                cursor.newRow().add(s);
            }

            GLog.d(TAG, "query: visibleWidgets = " + visibleWidgets);
            return cursor;
        }

        GLog.d(TAG, "query: visibleWidgets = null");
        return null;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return null;
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        return null;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        return 0;
    }
}
