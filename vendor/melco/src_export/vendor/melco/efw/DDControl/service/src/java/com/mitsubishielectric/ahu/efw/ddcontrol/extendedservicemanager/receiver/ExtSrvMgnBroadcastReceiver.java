/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.receiver;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_RECEIVE_ESM_RESTART;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_RECEIVE_ESM_RESTART_NULL;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.RE_REGISTER_IN_ESM_MESSAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.DRIVER_DISTRACTION_CONTROL_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.ExtendedServiceManagerAdapter;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.IEsmRestartSubscriber;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * ExtSrvMgnBroadcastReceiver class serve to reinitialize {@link ExtendedServiceManagerAdapter} in
 * {@link DdControlService} class when receive ESM_REBOOT_ACTION_INTENT (intent with new ESM Binder
 * after ESM restart)
 */
public final class ExtSrvMgnBroadcastReceiver extends BroadcastReceiver {
    private final IEsmRestartSubscriber mIEsmRestartSubscriber;

    public ExtSrvMgnBroadcastReceiver(IEsmRestartSubscriber esmAdapterInitializer) {
        mIEsmRestartSubscriber =
                Objects.requireNonNull(
                        esmAdapterInitializer,
                        "DDC" + ".ExtSrvMgnBroadcastReceiver(): IEsmRestartSubscriber is NULL.");
    }

    /**
     * Reinitialize {@link ExtendedServiceManagerAdapter} after ESM restart
     *
     * @param context not used
     * @param intent initially ESM_REBOOT_ACTION_INTENT
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        MLog.i(DDC_SRV_FUNCTION_ID, DDC_RECEIVE_ESM_RESTART);

        IBinder esmBinder = intent.getExtras().getBinder(ESM_SERVICE);
        if (esmBinder != null) {
            mIEsmRestartSubscriber.onEsmRestart(esmBinder);

            MLog.i(
                    DDC_SRV_FUNCTION_ID,
                    RE_REGISTER_IN_ESM_MESSAGE,
                    DRIVER_DISTRACTION_CONTROL_SERVICE);
        } else {
            MLog.w(DDC_SRV_FUNCTION_ID, DDC_RECEIVE_ESM_RESTART_NULL);
        }
    }
}
