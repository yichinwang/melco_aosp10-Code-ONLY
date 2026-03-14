/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer;

import android.os.RemoteException;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;

import java.lang.ref.WeakReference;

/**
 * Created by sergii.muzychuk@globallogic.com on 14.09.20.
 */
public class RemoteOnStateChangeListener extends IJudgmentListener.Stub {

    private static final String TAG = RemoteOnStateChangeListener.class.getSimpleName();
    private final WeakReference<OnStateChangeListener> mOnStateChangeListener;

    public RemoteOnStateChangeListener(@Nullable OnStateChangeListener onStateChangeListener) {
        mOnStateChangeListener = new WeakReference<>(onStateChangeListener);
    }

    @Override
    public void onStateChanged(EJudgmentType eJudgmentType, ERestrictionState eRestrictionState)
            throws RemoteException {
        GLog.d(TAG, "DDC onStatusChanged()");
        OnStateChangeListener onStateChangeListener = mOnStateChangeListener.get();
        if (onStateChangeListener == null) {
            GLog.w(TAG, "Callback was killed by GC");
            return;
        }
        onStateChangeListener.onStateChange(eRestrictionState);
    }

    public interface OnStateChangeListener {
        void onStateChange(ERestrictionState eRestrictionState);
    }
}
