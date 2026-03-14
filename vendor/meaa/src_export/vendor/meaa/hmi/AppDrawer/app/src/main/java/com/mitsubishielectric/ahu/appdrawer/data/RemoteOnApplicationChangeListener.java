/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.data;

import android.os.RemoteException;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnApplicationsChangeListener;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Created by sergii.muzychuk@globallogic.com on 14.09.20.
 */
public class RemoteOnApplicationChangeListener extends IOnApplicationsChangeListener.Stub {

    private static final String TAG = RemoteOnApplicationChangeListener.class.getSimpleName();
    private final WeakReference<BiConsumer<List<String>, String>> mOnAppChangeListener;

    public RemoteOnApplicationChangeListener(@Nullable BiConsumer<List<String>,
            String> onStateChangeListener) {
        mOnAppChangeListener = new WeakReference<>(onStateChangeListener);
    }

    @Override
    public void onChanged(List<String> list, String lastModifiedItem) throws RemoteException {
        GLog.d(TAG, "onChanged");
        BiConsumer<List<String>, String> onAppChangeListener = mOnAppChangeListener.get();
        if (onAppChangeListener == null) {
            GLog.w(TAG, "Callback was killed by GC");
            return;
        }
        onAppChangeListener.accept(list, lastModifiedItem);
    }
}
