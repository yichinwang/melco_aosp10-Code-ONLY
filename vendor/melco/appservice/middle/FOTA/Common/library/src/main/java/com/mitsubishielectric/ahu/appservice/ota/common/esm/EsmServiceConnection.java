/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.esm;

import android.annotation.NonNull;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;

import static com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog.*;

public class EsmServiceConnection implements ServiceConnection {
    private IEsmConnectionListener mEsmConnectionListener;

    public EsmServiceConnection(@NonNull IEsmConnectionListener listener) {
        mEsmConnectionListener = listener;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        CommonLog.d(LogID.ESM_CONNECTED);
        if (service != null) {
            mEsmConnectionListener.onEsmConnected(service);
        } else {
            CommonLog.w(LogID.ESM_BINDER_IS_NULL);
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        CommonLog.d(LogID.ESM_DISCONNECTED);
    }
}
