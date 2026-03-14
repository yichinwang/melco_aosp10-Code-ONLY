/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.startuppopuprestriction;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PRCP_POPUP_RESTRICTION_STATE_CHANGED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.HmiEventListenerStub;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This class manages popup restriction activation/deactivation during startup */
public final class PopupRestrictionControlProcessor extends HmiEventListenerStub
        implements IVehiclePowerServiceStateListener {
    private final IPopupRestrictionControlListener mListener;
    private boolean mPopupRestrictionState;

    public PopupRestrictionControlProcessor(IPopupRestrictionControlListener listener) {
        mListener =
                Objects.requireNonNull(
                        listener, "ISM. PopupRestrictionControlProcessor: listener is null");
    }

    @Override
    public synchronized void fullHmiIsDisplayed() {
        processPopupRestrictionState(false);
    }

    @Override
    public synchronized void blackScreenIsDisplayed() {
        processPopupRestrictionState(false);
    }

    @Override
    public synchronized void blackScreenDateAndTimeDisplayed() {
        processPopupRestrictionState(false);
    }

    @Override
    public synchronized void onAppStart() {
        processPopupRestrictionState(true);
    }

    @Override
    public void onAppRestart() {}

    @Override
    public void onAppStop() {}

    @Override
    public void onAppResume() {}

    private void processPopupRestrictionState(boolean state) {
        if (mPopupRestrictionState != state) {
            mPopupRestrictionState = state;
            MLog.i(ISM_FUNCTION_ID, PRCP_POPUP_RESTRICTION_STATE_CHANGED, Boolean.toString(state));
            mListener.onPopupRestrictionStatusChanged(state);
        }
    }
}
