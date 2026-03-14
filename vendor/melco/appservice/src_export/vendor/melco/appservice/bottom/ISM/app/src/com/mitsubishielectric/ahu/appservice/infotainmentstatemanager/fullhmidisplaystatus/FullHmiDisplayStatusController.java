/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FULL_HMI_CONTROLLER_NEW_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.HmiEventListenerStub;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This class is responsible for updating Full HMI display status */
public final class FullHmiDisplayStatusController extends HmiEventListenerStub
        implements IVehiclePowerServiceStateListener {
    private IFullHmiDisplayStatusMode mListener;
    private boolean mFullHmiDisplayStatus = false;

    public FullHmiDisplayStatusController(IFullHmiDisplayStatusMode listener) {
        mListener =
                Objects.requireNonNull(
                        listener,
                        "ISM. FullHmiDisplayStatusController."
                                + "IFullHmiDisplayStatus listener is null");
    }

    @Override
    public void fullHmiIsDisplayed() {
        if (!mFullHmiDisplayStatus) {
            mFullHmiDisplayStatus = true;
            MLog.i(ISM_FUNCTION_ID, FULL_HMI_CONTROLLER_NEW_STATUS, "TRUE");

            mListener.fullHmiDisplayStatusChanged(true);
        }
    }

    @Override
    public void onAppStart() {
        // do nothing
    }

    @Override
    public void onAppRestart() {
        // do nothing
    }

    @Override
    public void onAppStop() {
        if (mFullHmiDisplayStatus) {
            mFullHmiDisplayStatus = false;
            MLog.i(ISM_FUNCTION_ID, FULL_HMI_CONTROLLER_NEW_STATUS, "FALSE");
            mListener.fullHmiDisplayStatusChanged(false);
        }
    }

    @Override
    public void onAppResume() {
        // do nothing
    }
}
