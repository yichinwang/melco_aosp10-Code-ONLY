/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import android.os.FileObserver;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import java.io.File;
import java.util.Objects;

public class SimpleFileObserver extends FileObserver {

    private IFileActionListener mListener;
    private final File mSearchFile;

    public SimpleFileObserver(@NonNull File directory, @NonNull File searchFile, int mask) {
        super(Objects.requireNonNull(directory), mask);
        mSearchFile = searchFile;
    }

    public void addListener(@NonNull IFileActionListener listener) {
        mListener = Objects.requireNonNull(listener);
    }

    public void removeListener() {
        mListener = null;
    }

    @Override
    public void onEvent(int mask, @Nullable String path) {
        if (path != null
                && mListener != null
                && TextUtils.equals(mSearchFile.getAbsolutePath(), path)) {
            mListener.onEvent(mask);
        }
    }

    public boolean fileExists() {
        return mSearchFile.exists();
    }
}
