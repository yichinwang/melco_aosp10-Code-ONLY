/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hwkeyeventhandler;

import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.fssadapter.FssAdapter;
import com.mitsubishielectric.ahu.appservice.tbm.fwrestart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_ECSPLB_ON_FW_RESRART;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTERNAL_INPUT_KEY_SERVICE;

/**
 * ExtInputKeyInterceptorBuilder class serve to build and hold all dependencies and user class.
 * This class delegating initialization from main builder class
 * {@link com.mitsubishielectric.ahu.appservice.tbm.TbmService#onStartCommand(Intent, int, int)}
 */
public final class ExtInputKeyInterceptorBuilder implements IFwServiceRestartEventReceiver {

    private final CallStateProcessorListener mCallStateProcessorListener;

    public ExtInputKeyInterceptorBuilder(
            ExternalInputKeyManager externalInputKeyManager,
            FssAdapter fssAdapter,
            EVehicleModel vehicleModel) {

        ExtInputKeyServiceListener mExtInputKeyServiceListener = new ExtInputKeyServiceListener();
        ExtInputKeyInterceptor extInputKeyInterceptor = new ExtInputKeyInterceptor(
                externalInputKeyManager, mExtInputKeyServiceListener, fssAdapter, vehicleModel);
        mCallStateProcessorListener = new CallStateProcessorListener(extInputKeyInterceptor);
    }

    public ICallStateProcessorListener getCallStateProcessorListener() {
        return mCallStateProcessorListener;
    }

    @Override
    public void onFwServiceRestarted(String serviceName, IBinder binder) {
        if (serviceName.equals(EXTERNAL_INPUT_KEY_SERVICE)) {
            MLog.i(TBM_FUNCTION_ID, TBM_ECSPLB_ON_FW_RESRART);
            mCallStateProcessorListener.resubscribeToExtInpKey();
        }
    }
}
