/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.concurrent.Future;

/**
 * スキャン情報.
 */
class ScanItem {
    @NonNull
    private final String mUuid;
    @NonNull
    private final String mMountPath;
    @NonNull
    private final Runnable mTask;
    @Nullable
    private Future mCancelSignal;

    ScanItem(@NonNull String uuid, @NonNull String mountPath, @NonNull Runnable task) {
        this.mUuid = uuid;
        this.mMountPath = mountPath;
        this.mTask = task;
    }

    @NonNull
    public String getUuid() {
        return mUuid;
    }

    @NonNull
    public String getMountPath() {
        return mMountPath;
    }

    @NonNull
    Runnable getTask() {
        return mTask;
    }

    @Nullable
    Future getCancelSignal() {
        return mCancelSignal;
    }

    void setCancelSignal(@NonNull Future signal) {
        mCancelSignal = signal;
    }
}
