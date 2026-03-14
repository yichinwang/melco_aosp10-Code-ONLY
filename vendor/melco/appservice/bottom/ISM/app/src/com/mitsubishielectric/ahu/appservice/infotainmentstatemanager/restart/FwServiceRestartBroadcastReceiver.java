/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.restart;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FW_SERV_RESTART_BUND_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FW_SERV_RESTART_SRV_NAME;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * This class is responsible for notification internal listeners about restarting service that was
 * crashed before
 */
public class FwServiceRestartBroadcastReceiver extends BroadcastReceiver {
    private final List<IFwServiceRestartEventReceiver> mFwServiceRestartEventReceivers;

    public FwServiceRestartBroadcastReceiver(List<IFwServiceRestartEventReceiver> receiver) {
        mFwServiceRestartEventReceivers =
                new ArrayList<>(
                        Objects.requireNonNull(
                                receiver, "List IFwServiceRestartEventReceivers is null"));
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        final Bundle bundle = intent.getExtras();
        if (bundle != null) {
            Iterator<String> it = bundle.keySet().iterator();
            it.forEachRemaining(
                    serviceName -> {
                        MLog.i(ISM_FUNCTION_ID, FW_SERV_RESTART_SRV_NAME, serviceName);
                        IBinder binder = bundle.getBinder(serviceName);

                        for (IFwServiceRestartEventReceiver receiver :
                                mFwServiceRestartEventReceivers) {
                            receiver.onFwServiceRestarted(serviceName, binder);
                        }
                    });
        } else {
            MLog.w(ISM_FUNCTION_ID, FW_SERV_RESTART_BUND_NULL);
        }
    }
}
