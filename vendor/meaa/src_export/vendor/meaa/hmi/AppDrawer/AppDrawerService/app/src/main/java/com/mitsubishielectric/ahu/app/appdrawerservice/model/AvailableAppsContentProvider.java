/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.model;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_NAME_TOGGLE_WILDCARD;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public final class AvailableAppsContentProvider extends ContentProvider {

    private static final String TAG = AvailableAppsContentProvider.class.getSimpleName();

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
    private static final String AUTHORITY = "com.mitsubishielectric.ahu.appdrawer.Apps";
    private static final String AVAILABLE_APPS_DATASET = "availableApps";
    private static final int AVAILABLE_APPS_DATASET_CODE = 1;

    static {
        uriMatcher.addURI(AUTHORITY, AVAILABLE_APPS_DATASET, AVAILABLE_APPS_DATASET_CODE);
    }

    private final List<R1LApplication> mApps = new ArrayList<>();
    private final AllApplicationsObserver.Callback mAllApplicationsListChangeCallback =
            (applications, isDataInitialized) -> {
                mApps.clear();
                GLog.d(TAG, "isDataInitialized: " + isDataInitialized);
                if (isDataInitialized) {
                    mApps.addAll(applications
                            .stream()
                            .filter(application ->
                                    !application.getUniqueName()
                                            .startsWith(PACKAGE_NAME_TOGGLE_WILDCARD)
                                            && application.isAvailable()
                            )
                            .collect(Collectors.toList()));
                }
            };

    @Override
    public boolean onCreate() {
        GLog.d(TAG, "onCreate()");
        AllApplicationsObserver.getInstance().subscribeUpdate(mAllApplicationsListChangeCallback);
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        GLog.d(TAG, "query()");

        if (uriMatcher.match(uri) == AVAILABLE_APPS_DATASET_CODE) {
            MatrixCursor cursor = new MatrixCursor(new String[]{AVAILABLE_APPS_DATASET});

            List<String> availableApps = new ArrayList<>();
            for (R1LApplication application : mApps) {
                String name = application.getUniqueName();
                availableApps.add(name);
                cursor.newRow().add(name);
            }

            GLog.d(TAG, "query: availableApps = " + availableApps);
            return cursor;
        }

        GLog.d(TAG, "query: availableApps = null");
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
