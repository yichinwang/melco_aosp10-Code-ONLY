/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.receiver;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_FSRBR_ON_RECEIVE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_FSRBR_ON_RECEIVE_NOTIFY_LISTENERS;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_FSRBR_ON_RECEIVE_NULL_INTENT_BUNDLE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * This class is responsible for handle notification about fw services restart and notify internal
 * subscribers about this event.
 */
public final class FwServiceRestartBroadcastReceiver extends BroadcastReceiver {

    private final List<IFwServiceRestartEventReceiver> mReceivers; // Internal subscribers

    public FwServiceRestartBroadcastReceiver(List<IFwServiceRestartEventReceiver> receivers) {
        mReceivers =
                new ArrayList<>(
                        Objects.requireNonNull(
                                receivers,
                                "DDC.FwServiceRestartBroadcastReceiver: List<IFwServiceRestartEventReceiver> "
                                        + "should be not null"));
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        MLog.i(DDC_SRV_FUNCTION_ID, DDC_FSRBR_ON_RECEIVE);

        final Bundle bundle = intent.getExtras();

        if (bundle != null) {
            Set<String> services = bundle.keySet();

            for (String serviceName : services) {
                IBinder binder = bundle.getBinder(serviceName);

                MLog.i(
                        DDC_SRV_FUNCTION_ID,
                        DDC_FSRBR_ON_RECEIVE_NOTIFY_LISTENERS,
                        String.format("Service name: '%s'; IBinder: '%s'", serviceName, binder));

                for (IFwServiceRestartEventReceiver receiver : mReceivers) {
                    receiver.onFwServiceRestarted(serviceName, binder);
                }
            }
        } else {
            MLog.w(DDC_SRV_FUNCTION_ID, DDC_FSRBR_ON_RECEIVE_NULL_INTENT_BUNDLE);
        }
    }
}
