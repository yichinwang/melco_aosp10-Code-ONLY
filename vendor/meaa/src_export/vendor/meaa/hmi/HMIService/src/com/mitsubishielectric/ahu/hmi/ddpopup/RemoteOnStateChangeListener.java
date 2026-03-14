/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import android.os.RemoteException;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.lang.ref.WeakReference;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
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
