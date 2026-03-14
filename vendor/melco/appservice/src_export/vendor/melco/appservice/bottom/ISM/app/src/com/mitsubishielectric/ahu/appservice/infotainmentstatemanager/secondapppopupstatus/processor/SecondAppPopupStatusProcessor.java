/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAPSP_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAPSP_NEW_POPUP_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAPSP_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISecondAppPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/** This class processes incoming notification about second app popup status change */
public final class SecondAppPopupStatusProcessor
        implements ISecondAppPopupStatusProcessor, IVehiclePowerServiceStateListener {
    private final List<ISecondAppPopupStatusProcessorListener> mListeners;
    private ESecondAppPopupStatus mSecondAppPopupStatus = ESecondAppPopupStatus.INACTIVE;

    public SecondAppPopupStatusProcessor(List<ISecondAppPopupStatusProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "SecondAppPopupStatusProcessor: " + "list of listeners contains null");
        }
    }

    @Override
    public synchronized void onSecondAppPopupStatusNotification(ESecondAppPopupStatus status) {
        if (mSecondAppPopupStatus != status) {
            mSecondAppPopupStatus = status;
            MLog.i(ISM_FUNCTION_ID, SAPSP_NEW_POPUP_STATUS, status.toString());

            for (ISecondAppPopupStatusProcessorListener listener : mListeners) {
                try {
                    listener.onSecondAppPopupStatusChanged(status);
                } catch (Exception e) {
                    logException(SAPSP_NOTIF_LISTENER_FAIL, e);
                }
            }
        }
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {}

    /** This method allows to set up transition parameter Second App Popup Status as INACTIVE */
    @Override
    public synchronized void onAppStop() {
        final ESecondAppPopupStatus secondAppPopupStatus = ESecondAppPopupStatus.INACTIVE;
        MLog.i(ISM_FUNCTION_ID, SAPSP_APP_STOP, secondAppPopupStatus.toString());
        onSecondAppPopupStatusNotification(secondAppPopupStatus);
    }

    @Override
    public void onAppResume() {}
}
