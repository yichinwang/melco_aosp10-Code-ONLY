package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOISP_APP_RESTART;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOISP_APP_RESUME;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOISP_APP_START;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOISP_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOISP_ON_BLACK_SCREEN_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOISP_ON_DMR_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOISP_ON_SCREEN_OFF_CLICKED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOISP_ON_SCREEN_OFF_CLICKED_CAMERA;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOISP_PHONE_CALL_ACTIVE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOISP_PROCESS_SCREEN_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOISP_USER_ON;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor.IAvailabilityStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen.IBlackScreenProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IScreenOffStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.processor.IPhoneCallStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IDeviceMirroringRunningStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IExternalInputKeyNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.processor.IRearCameraDisplayStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class provides control over 'ScreenOff' infotainment state (which is being added to/removed
 * from active states list) depending on 'ScreenOff' Hard Key/Soft key clicked, VehiclePowerService
 * event, RearCamera, DeviceMirroring and PhoneCall status
 */
public class ScreenOffInfotainmentStateProcessor
        implements IExternalInputKeyNotificationProcessor,
                IDeviceMirroringRunningStateProcessor,
                IBlackScreenProcessor,
                IPhoneCallStateProcessorListener,
                IRearCameraDisplayStateProcessorListener,
                IVehiclePowerServiceStateListener,
                IAvailabilityStateProcessorListener {
    private final IInfotainmentStateControl mInfotainmentStateControler;
    private final IScreenOffStateListener mScreenOffStateListener;
    private boolean mIsScreenOffSet = false;
    private boolean mLastScreenOff = false;
    private boolean mCameraDisplayed = false;

    public ScreenOffInfotainmentStateProcessor(
            IInfotainmentStateControl infotainmentStateControler,
            IScreenOffStateListener screenOffStateListener) {
        mInfotainmentStateControler =
                Objects.requireNonNull(
                        infotainmentStateControler,
                        "ISM. IInfotainmentStateControl parameter is null");
        mScreenOffStateListener =
                Objects.requireNonNull(
                        screenOffStateListener, "ISM. IScreenOffStateListener parameter is null");
    }

    @Override
    public synchronized void onAppStart() {
        MLog.i(ISM_FUNCTION_ID, SOISP_APP_START);
        resetScreenOffState();
    }

    @Override
    public synchronized void onAppRestart() {
        MLog.i(ISM_FUNCTION_ID, SOISP_APP_RESTART);
        resetScreenOffState();
    }

    @Override
    public synchronized void onAppStop() {
        MLog.i(ISM_FUNCTION_ID, SOISP_APP_STOP);
        resetScreenOffState();
    }

    @Override
    public synchronized void onAppResume() {
        MLog.i(ISM_FUNCTION_ID, SOISP_APP_RESUME);
        resetScreenOffState();
    }

    @Override
    public synchronized void onStateChanged(EAvailabilityType availabilityType, boolean state) {
        if (availabilityType == EAvailabilityType.UserOnOff && state) {
            MLog.i(ISM_FUNCTION_ID, SOISP_USER_ON);
            resetScreenOffState();
        }
    }

    private void resetScreenOffState() {
        mIsScreenOffSet = false;
        processScreenOffState();
    }

    @Override
    public synchronized void onBlackScreenStateChanged(boolean state) {
        MLog.i(ISM_FUNCTION_ID, SOISP_ON_BLACK_SCREEN_CHANGED, "state: " + state);

        mIsScreenOffSet = state;
        processScreenOffState();
    }

    @Override
    public synchronized void onDeviceMirroringRunningStateChanged(boolean state) {
        MLog.i(
                ISM_FUNCTION_ID,
                SOISP_ON_DMR_STATE_CHANGED,
                "state: " + state + "; mIsScreenOffSet: " + mIsScreenOffSet);

        mIsScreenOffSet = !state;

        processScreenOffState();
    }

    @Override
    public synchronized void onScreenOffKeyClicked() {
        MLog.i(ISM_FUNCTION_ID, SOISP_ON_SCREEN_OFF_CLICKED);

        if (mCameraDisplayed) {
            MLog.i(ISM_FUNCTION_ID, SOISP_ON_SCREEN_OFF_CLICKED_CAMERA);
            return;
        }

        mIsScreenOffSet = !mIsScreenOffSet;
        processScreenOffState();
    }

    private void processScreenOffState() {
        String data = "mIsScreenOffSet: " + mIsScreenOffSet + "; mLastScreenOff: " + mLastScreenOff;
        MLog.i(ISM_FUNCTION_ID, SOISP_PROCESS_SCREEN_OFF, data);

        if (mIsScreenOffSet == mLastScreenOff) {
            // no need to do any further actions if ScreenOff state is not changed
            return;
        }
        // Notification
        if (mIsScreenOffSet) {
            mInfotainmentStateControler.addState(EISState.ScreenOff);
        } else {
            mInfotainmentStateControler.removeState(EISState.ScreenOff);
        }
        mScreenOffStateListener.onScreenOffStateChanged(mIsScreenOffSet);
        mLastScreenOff = mIsScreenOffSet;
    }

    @Override
    public synchronized void onPhoneCallStateChanged(EPhoneCallState callState) {
        if (callState == EPhoneCallState.ACTIVE) {
            MLog.i(ISM_FUNCTION_ID, SOISP_PHONE_CALL_ACTIVE);
            resetScreenOffState();
        }
    }

    @Override
    public synchronized void onRearCameraDisplayStateChanged(ERearCameraDisplayState callState) {
        mCameraDisplayed = (callState == ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
    }
}
