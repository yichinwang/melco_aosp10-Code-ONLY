/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer;

import android.os.RemoteException;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Created by sergii.muzychuk@globallogic.com on 14.09.20.
 */
public class RemoteOnAllApplicationChangeListener extends IOnAllApplicationsChangeListener.Stub {

    private static final String TAG = RemoteOnAllApplicationChangeListener.class.getSimpleName();
    private final WeakReference<BiConsumer<List<R1LApplication>, String>> mOnAppChangeListener;

    public RemoteOnAllApplicationChangeListener(@Nullable BiConsumer<List<R1LApplication>,
            String> onStateChangeListener) {
        mOnAppChangeListener = new WeakReference<>(onStateChangeListener);
    }

    @Override
    public void onChanged(List<R1LApplication> list, String lastModifiedItem) throws RemoteException {
        GLog.i(TAG, "onChanged");
        BiConsumer<List<R1LApplication>, String> onAppChangeListener = mOnAppChangeListener.get();
        if (onAppChangeListener == null) {
            GLog.w(TAG, "Callback was killed by GC");
            return;
        }
        onAppChangeListener.accept(list, lastModifiedItem);
    }
}
