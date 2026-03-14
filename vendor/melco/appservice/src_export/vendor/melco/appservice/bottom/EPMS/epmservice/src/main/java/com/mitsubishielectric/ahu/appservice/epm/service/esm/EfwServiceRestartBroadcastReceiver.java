package com.mitsubishielectric.ahu.appservice.epm.service.esm;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPM_INTENT_NULL;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FW_SERV_RESTART_BUND_NULL;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FW_SERV_RESTART_SRV_NAME;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * This class is responsible for notification internal listeners about restarting service that was
 * crashed before
 */
public class EfwServiceRestartBroadcastReceiver extends BroadcastReceiver {
    private final List<IEfwServiceRestartEventReceiver> mEfwServiceRestartEventReceivers;

    public EfwServiceRestartBroadcastReceiver(List<IEfwServiceRestartEventReceiver> receiver) {
        mEfwServiceRestartEventReceivers =
                new ArrayList<>(
                        Objects.requireNonNull(
                                receiver, "List IFwServiceRestartEventReceivers is null"));
    }

    public synchronized void subscribe(IEfwServiceRestartEventReceiver listener) {
        mEfwServiceRestartEventReceivers.add(listener);
    }

    @Override
    public synchronized void onReceive(Context context, Intent intent) {
        MLog.w(
                EPMS_FUNCTION_ID,
                EndPointServiceLog.LogID.EPMS_DEBUG,
                "EFW service restart broadcast is received");

        if (intent == null) {
            MLog.w(EPMS_FUNCTION_ID, EPM_INTENT_NULL);
            return;
        }

        final Bundle bundle = intent.getExtras();
        if (bundle != null) {
            Iterator<String> it = bundle.keySet().iterator();
            it.forEachRemaining(
                    serviceName -> {
                        MLog.i(EPMS_FUNCTION_ID, FW_SERV_RESTART_SRV_NAME, serviceName);
                        IBinder binder = bundle.getBinder(serviceName);

                        for (IEfwServiceRestartEventReceiver receiver :
                                mEfwServiceRestartEventReceivers) {
                            receiver.onEfwServiceRestarted(serviceName, binder);
                        }
                    });
        } else {
            MLog.w(EPMS_FUNCTION_ID, FW_SERV_RESTART_BUND_NULL);
        }
    }
}
