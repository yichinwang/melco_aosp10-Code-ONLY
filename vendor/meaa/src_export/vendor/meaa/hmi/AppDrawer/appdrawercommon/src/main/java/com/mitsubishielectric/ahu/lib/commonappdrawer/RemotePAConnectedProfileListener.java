/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer;

import android.os.RemoteException;

import java.lang.ref.WeakReference;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;

/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 */
public class RemotePAConnectedProfileListener extends IPersonalAccountConnectedProfileListener.Stub {

    private static final String TAG = RemotePAConnectedProfileListener.class.getSimpleName();
    private final WeakReference<PAConnectedProfileListener> mOnPAConnectedProfileListener;

    public RemotePAConnectedProfileListener(PAConnectedProfileListener onPAConnectedProfileListener) {
        mOnPAConnectedProfileListener = new WeakReference<>(onPAConnectedProfileListener);
    }

    @Override
    public void notifyProfilePropertyChangeFromCloud(String profilePropertyData) throws RemoteException {
        GLog.d(TAG, "notifyProfilePropertyChangeFromCloud");
        PAConnectedProfileListener onPAConnectedProfileListener = mOnPAConnectedProfileListener.get();
        if (onPAConnectedProfileListener == null) {
            GLog.w(TAG, "Callback was killed by GC");
            return;
        }
        onPAConnectedProfileListener.notifyProfilePropertyChangeFromCloud(profilePropertyData);
    }

    @Override
    public void notifyProfilePropertyChanges(int type) throws RemoteException {
        GLog.d(TAG, "notifyProfilePropertyChanges");
        PAConnectedProfileListener onPAConnectedProfileListener = mOnPAConnectedProfileListener.get();
        if (onPAConnectedProfileListener == null) {
            GLog.w(TAG, "Callback was killed by GC");
            return;
        }
        onPAConnectedProfileListener.notifyProfilePropertyChanges(type);
    }

    public interface PAConnectedProfileListener {
        void notifyProfilePropertyChangeFromCloud(String profilePropertyData);
        void notifyProfilePropertyChanges(int type);
    }

}
