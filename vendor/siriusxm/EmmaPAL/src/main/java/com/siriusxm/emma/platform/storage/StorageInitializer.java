package com.siriusxm.emma.platform.storage;

import android.content.Context;
import androidx.annotation.NonNull;

import java.io.File;

/*
 * Singleton pattern from
 * http://sites.google.com/site/io/effective-java-reloaded
 */
public enum StorageInitializer {
    // Our "enum singleton" is just a single instantiation guaranteed by the Java enum implementation
    INSTANCE;

    /**
     * From UserHandle.
     * Range of uids allocated for a user.
     */
    private static final int PER_USER_RANGE = 100000;

    public static final int CURRENT_USER_ID = android.os.Process.myUid() / PER_USER_RANGE;

    public static final String DEFAULT_PREFIX_USER_DATA_FILES = "/data/user/";

    final native void initNative(String dataDir);
    final native void teardownNative();

    public void initWithContext(@NonNull Context context) {
        String dataDir;
        try {
            dataDir = getProfileCanonicalFilesDir(context.getApplicationContext());
        } catch (Exception e) {
            dataDir = "";
        }
        initNative(dataDir);
    }

    public String getProfileCanonicalFilesDir(Context context) {
        String fileDirsPath = null;
        try {
            File fileDirs = context.getFilesDir();
            // Workaround due to in some reason context.getFilesDir() can return root folder instead of
            // DataFiles Folder for this application
            if (fileDirs == null || fileDirs.getCanonicalPath().isEmpty()) {
                fileDirsPath = DEFAULT_PREFIX_USER_DATA_FILES + CURRENT_USER_ID + File.separator + context.getPackageName() + File.separator + "files";
            } else {
                fileDirsPath = fileDirs.getCanonicalPath();
            }
        } catch (Exception e) {
            fileDirsPath = DEFAULT_PREFIX_USER_DATA_FILES + CURRENT_USER_ID + File.separator + context.getPackageName() + File.separator + "files";
        }
        return fileDirsPath;
    }

    public void teardown() {
        teardownNative();
    }
}
