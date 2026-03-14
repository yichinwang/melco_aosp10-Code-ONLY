package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SDTRSP_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SDTRSP_NEW_POPUP_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SDTRSP_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IShutDownTimerRequestProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/** This class processes incoming notification about shutdown timer request status change */
public final class ShutDownTimerRequestStatusProcessor
        implements IShutDownTimerRequestProcessor, IVehiclePowerServiceStateListener {
    private final List<IShutDownTimerRequestStatusProcessorListener> mListeners;
    private EShutDownTimerRequest mShutDownTimerRequestStatus = EShutDownTimerRequest.NO_WAIT;

    public ShutDownTimerRequestStatusProcessor(
            List<IShutDownTimerRequestStatusProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (mListeners.contains(null)) {
            throw new IllegalArgumentException(
                    "ShutDownTimerRequestStatusProcessor: " + "list of listeners contains null");
        }
    }

    @Override
    public synchronized void onShutDownTimerRequestStatusNotification(
            EShutDownTimerRequest status) {
        if (mShutDownTimerRequestStatus != status) {
            mShutDownTimerRequestStatus = status;
            MLog.i(ISM_FUNCTION_ID, SDTRSP_NEW_POPUP_STATUS, status.toString());

            for (IShutDownTimerRequestStatusProcessorListener listener : mListeners) {
                try {
                    listener.onShutDownTimerRequestStatusChanged(status);
                } catch (Exception e) {
                    logException(SDTRSP_NOTIF_LISTENER_FAIL, e);
                }
            }
        }
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {}

    /**
     * This method allows to set up transition parameter Shut Down Timer Request Status as NO_WAIT
     */
    @Override
    public synchronized void onAppStop() {
        final EShutDownTimerRequest shutDownTimerRequest = EShutDownTimerRequest.NO_WAIT;
        MLog.i(ISM_FUNCTION_ID, SDTRSP_APP_STOP, shutDownTimerRequest.toString());
        onShutDownTimerRequestStatusNotification(shutDownTimerRequest);
    }

    @Override
    public void onAppResume() {}
}
