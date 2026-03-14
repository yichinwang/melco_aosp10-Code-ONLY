/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKIC_FW_SERVICE_RESTARTED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTERNAL_INPUT_KEY_SERVICE;

import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.restart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.ISystemStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class is intended to manage input key interception depending on System state (activate key
 * interception during system state = IDLE)
 */
public final class ExternalInputKeyInterceptorControl
        implements ISystemStateProcessorListener, IFwServiceRestartEventReceiver {
    private final IExternalInputKeyInterceptor mExternalInputKeyInterceptor;
    private boolean mKeyInterceptionOn;

    public ExternalInputKeyInterceptorControl(
            IExternalInputKeyInterceptor externalInputKeyInterceptor) {
        mExternalInputKeyInterceptor =
                Objects.requireNonNull(
                        externalInputKeyInterceptor,
                        "ISM. ExternalInputKeyInterceptorControl. externalInputKeyInterceptor is null");
    }

    @Override
    public synchronized void onStateChanged(ESystemState systemState) {
        if (systemState == ESystemState.IDLE) {
            mExternalInputKeyInterceptor.keyInterceptionOn();
            mKeyInterceptionOn = true;
        } else {
            mExternalInputKeyInterceptor.keyInterceptionOff();
            mKeyInterceptionOn = false;
        }
    }

    @Override
    public synchronized void onFwServiceRestarted(String serviceName, IBinder binder) {
        if (serviceName.equals(EXTERNAL_INPUT_KEY_SERVICE)) {
            MLog.i(ISM_FUNCTION_ID, EIKIC_FW_SERVICE_RESTARTED);
            if (mKeyInterceptionOn) {
                mExternalInputKeyInterceptor.keyInterceptionOn();
            }
        }
    }
}
