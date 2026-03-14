package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMIEP_BLACK_SCREEN_DATE_TIME_IS_DISPLAYED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMIEP_BLACK_SCREEN_IS_DISPLAYED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMIEP_DISCLAIMER_IS_DISPLAYED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMIEP_FULL_HMI_IS_DISPLAYED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMIEP_ON_SPLASH_DIPLAY_END;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMIEP_READY_TO_DISPLAY_FULL_HMI;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMIEP_SCREEN_OFF_IS_DISPLAYED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMIEP_SHUTDOWN_SCREEN_DISPLAY_END;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMIEP_STARTUP_ANIMATION_DIPLAY_END;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IHmiEventReceiver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** This class is responsible for notifying events from SystemUI to internal listeners */
public final class HmiEventProcessor implements IHmiEventReceiver {

    private List<IHmiEventListener> mListeners;
    private final VehiclePowerServiceManager mVehiclePowerServiceManager;

    public HmiEventProcessor(
            List<IHmiEventListener> listeners,
            VehiclePowerServiceManager vehiclePowerServiceManager) {
        mListeners = new ArrayList<>(listeners);
        if (mListeners.contains(null)) {
            throw new IllegalArgumentException(
                    "HmiEventProcessor: list of listeners contains null");
        }
        mVehiclePowerServiceManager =
                Objects.requireNonNull(
                        vehiclePowerServiceManager,
                        "HmiEventProcessor: VehiclePowerServiceManager instance is null");
    }

    @Override
    public void splashScreenDisplayEnd() {
        MLog.i(ISM_FUNCTION_ID, HMIEP_ON_SPLASH_DIPLAY_END);
        printMarker("splashScreenDisplayEnd");
        for (IHmiEventListener listener : mListeners) {
            listener.splashScreenDisplayEnd();
        }
    }

    @Override
    public void startupAnimationDisplayEnd() {
        MLog.i(ISM_FUNCTION_ID, HMIEP_STARTUP_ANIMATION_DIPLAY_END);
        printMarker("startupAnimationDisplayEnd");
        for (IHmiEventListener listener : mListeners) {
            listener.startupAnimationDisplayEnd();
        }
    }

    @Override
    public void readyToDisplayFullHmi() {
        MLog.i(ISM_FUNCTION_ID, HMIEP_READY_TO_DISPLAY_FULL_HMI);
        printMarker("readyToDisplayFullHmi");
        for (IHmiEventListener listener : mListeners) {
            listener.readyToDisplayFullHmi();
        }
    }

    @Override
    public void shutdownScreenDisplayEnd() {
        MLog.i(ISM_FUNCTION_ID, HMIEP_SHUTDOWN_SCREEN_DISPLAY_END);
        for (IHmiEventListener listener : mListeners) {
            listener.shutdownScreenDisplayEnd();
        }
    }

    @Override
    public void fullHmiIsDisplayed() {
        MLog.i(ISM_FUNCTION_ID, HMIEP_FULL_HMI_IS_DISPLAYED);
        printMarker("fullHmiDisplayed");
        for (IHmiEventListener listener : mListeners) {
            listener.fullHmiIsDisplayed();
        }
    }

    @Override
    public void blackScreenIsDisplayed() {
        MLog.i(ISM_FUNCTION_ID, HMIEP_BLACK_SCREEN_IS_DISPLAYED);
        printMarker("blackScreenDisplayed");
        for (IHmiEventListener listener : mListeners) {
            listener.blackScreenIsDisplayed();
        }
    }

    @Override
    public void blackScreenDateAndTimeDisplayed() {
        MLog.i(ISM_FUNCTION_ID, HMIEP_BLACK_SCREEN_DATE_TIME_IS_DISPLAYED);
        printMarker("blackScreenDateAndTimeDisplayed");
        for (IHmiEventListener listener : mListeners) {
            listener.blackScreenDateAndTimeDisplayed();
        }
    }

    @Override
    public void screenOffDisplayed() {
        MLog.i(ISM_FUNCTION_ID, HMIEP_SCREEN_OFF_IS_DISPLAYED);
        printMarker("screenOffDisplayed");
        for (IHmiEventListener listener : mListeners) {
            listener.screenOffDisplayed();
        }
    }

    private void printMarker(String markerTag) {
        try {
            mVehiclePowerServiceManager.printMarker("ISM: " + markerTag);
        } catch (RemoteException e) {
            // there is no need to handle this exception
        }
    }

    @Override
    public void disclaimerDisplayed() {
        MLog.i(ISM_FUNCTION_ID, HMIEP_DISCLAIMER_IS_DISPLAYED);
        printMarker("disclaimerDisplayed");
        for (IHmiEventListener listener : mListeners) {
            listener.disclaimerDisplayed();
        }
    }
}
