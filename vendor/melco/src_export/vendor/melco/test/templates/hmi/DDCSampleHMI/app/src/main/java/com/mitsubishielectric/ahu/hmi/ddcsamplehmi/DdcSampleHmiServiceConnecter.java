package com.mitsubishielectric.ahu.hmi.ddcsamplehmi;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.lib.efwutils.ServiceConnecter;

public class DdcSampleHmiServiceConnecter extends ServiceConnecter {

    private static final String TAG = "DdcSampleHMI:DdcSampleHmiServiceConnecter";

    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    public DdcSampleHmiServiceConnecter(Context context) {
        super(context);
    }

    /**
     * This API notifies that ESM is connected.
     * So, application can request to obtain other Extended FW's IBinder by connectToExtendedFw().
     */
    @Override
    public void onEsmConnected() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onEsmConnected()");

        // **********************************************************
        //   Should implement for each accessing Extended FW service.
        // **********************************************************
        connectToExtendedFw(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
    }

    /**
     * This API notifies that an Extended FW is connected with its IBinder.
     * So, application can access it after setting the IBinder by setBinder().
     * @param serviceName Name of Extended FW which is connected.
     * @param iBinder IBinder of Extended FW which is connected.
     */
    @Override
    public void onExtendedFwConnected(String serviceName, IBinder iBinder) {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onExtendedFwConnected(" + serviceName + ", " + iBinder + ")");

        switch (serviceName) {
            // **********************************************************
            //   Should implement for each accessing Extended FW service.
            // **********************************************************
            case Const.DRIVER_DISTRACTION_CONTROL_SERVICE:
                DdControlServiceManager.setBinder(iBinder);
                break;

            default:
                LogdogSerialExt.w(SAMPLE_BUFFER_ID, TAG, "Unknown service: " + serviceName);
                return;
        }
        LogdogSerialExt.i(SAMPLE_BUFFER_ID, TAG, "Connected service: " + serviceName);
    }
}

