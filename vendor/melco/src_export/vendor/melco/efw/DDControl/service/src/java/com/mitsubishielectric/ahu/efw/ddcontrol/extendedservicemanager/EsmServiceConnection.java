/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.CONN_TO_ESM;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_REST_FAIL;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_REST_SUCCESS;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.ESM_DISCONNECT;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * EsmServiceConnection class implements callbacks when {@link DdControlService} binds to {@link
 * com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager}
 */
public final class EsmServiceConnection implements ServiceConnection {
    private final IEsmConnectionSubscriber mIEsmConnectionSubscriber;

    public EsmServiceConnection(IEsmConnectionSubscriber onEsmConnection) {
        mIEsmConnectionSubscriber =
                Objects.requireNonNull(
                        onEsmConnection,
                        "DDC" + ".EsmServiceConnection(): IEsmConnectionSubscriber is NULL");
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        if (iBinder != null) {
            MLog.i(DDC_SRV_FUNCTION_ID, CONN_TO_ESM);

            mIEsmConnectionSubscriber.onEsmConnection(iBinder);

            MLog.i(DDC_SRV_FUNCTION_ID, DDC_REST_SUCCESS);
        } else {
            MLog.w(DDC_SRV_FUNCTION_ID, DDC_REST_FAIL);
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        MLog.i(DDC_SRV_FUNCTION_ID, ESM_DISCONNECT);
    }
}
