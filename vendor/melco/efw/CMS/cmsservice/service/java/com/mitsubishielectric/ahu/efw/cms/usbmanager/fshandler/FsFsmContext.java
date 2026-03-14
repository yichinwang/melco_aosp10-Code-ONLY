/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import android.content.SharedPreferences;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.android.CmsUEventObserver;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.IFsmContext;
import java.util.Objects;

public class FsFsmContext implements IFsmContext {

    private final SharedPreferences mContext;
    private final CmsUEventObserver mObserver;
    private final FilesystemObserver mFsObserver;

    public FsFsmContext(
            @NonNull SharedPreferences context,
            @NonNull CmsUEventObserver observer,
            @NonNull FilesystemObserver fsObserver) {
        mContext = Objects.requireNonNull(context);
        mObserver = Objects.requireNonNull(observer);
        mFsObserver = Objects.requireNonNull(fsObserver);
    }

    @Nullable
    @Override
    public <T> T getResource(@NonNull Class<T> clazz) {
        Objects.requireNonNull(clazz);
        T obj;
        if (clazz.equals(SharedPreferences.class)) {
            obj = clazz.cast(mContext);
        } else if (clazz.equals(CmsUEventObserver.class)) {
            obj = clazz.cast(mObserver);
        } else if (clazz.equals(FilesystemObserver.class)) {
            obj = clazz.cast(mFsObserver);
        } else {
            throw new IllegalArgumentException("No available object for this class");
        }
        return obj;
    }
}
