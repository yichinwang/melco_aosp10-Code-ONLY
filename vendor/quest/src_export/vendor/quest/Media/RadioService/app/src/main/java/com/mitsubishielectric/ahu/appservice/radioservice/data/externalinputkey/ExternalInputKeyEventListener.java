/**
 * @file      ExternalInputKeyEventListener.java
 * @brief     Class for communicating with the ExternalInputKeyServiceHandler.
 *            Provides the external input keys events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey;

import android.os.Handler;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.KeySenseServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Listener class for notifying aidl broadcast from external input key service.
 *        This will avoid concurrent notification.
 */
public class ExternalInputKeyEventListener {

    /**
     * Member variable for keeping the instances of Handler.
     */
    public final Handler mExtInputKeyHandler;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the ExternalInputKeyServiceManager instance.
     */
    private ExternalInputKeyServiceManager mExtInputKeyServiceManager;

    private KeySenseServiceManager mKeySenseManager = KeySenseServiceManager.getKeySenseManagerInstance();

    /**
     * @brief Listener class for notifying aidl broadcast from infotainment service.
     *        This will notify screen off / on notifications.
     */
    private IAvailabilityChangeListener mAvailabilityChangeListener = new IAvailabilityChangeListener
            .Stub() {
        /**
         * @brief     Listener method for getting screen on / off notifications.
         * @param     eAvailabilityType : Key event type.
         * @param     action : Key action.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean action)
                throws RemoteException {
            mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_AVAILABILITY_CHANGE,
                    "AvailabilityType: " + eAvailabilityType);
            TraceLog.log(Log.INFO, RadioConstants.TAG, " Infotainment:" + eAvailabilityType + " boolean:" + action);
            if (mExtInputKeyHandler != null && mExtInputKeyServiceManager != null
                    && eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                cancelSeekProgress();
                cancelFastSeekProgress();
                cancelScanStationList();
                mExtInputKeyHandler.sendMessage(mExtInputKeyHandler.obtainMessage(
                         RadioConstants.ExtInputKeyAidlNotification.SCREEN_ON_OFF, action));
                mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_ACTION_SCREEN_ON);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Screen on/off event notified");


            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mExtInputKeyHandler");
            }
        }
    };

    /**
     * @brief Listener class for notifying aidl broadcast from external input key service.
     *        This will notify registered notification.
     */
    private IExternalInputKeyServiceListener mExtInputKeyServiceListener = new
            IExternalInputKeyServiceListener.Stub() {

        /**
         * @brief     Listener method for getting external input key press notifications.
         * @param     key : Pressed key name.
         * @param     value : Pressed key action.
         * @param     priority : pressed key priority.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onKeyCB(int key, int value, int priority) throws RemoteException {
            mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_KEY_CB,
                    new Integer[]{key, value, priority});
            TraceLog.log(Log.INFO, RadioConstants.TAG, " External:" + key + " value:" + value + " prio:" + priority);
            if (mExtInputKeyHandler != null && mExtInputKeyServiceManager != null) {
                if (mKeySenseManager.getKeySenseEntertainmentMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON
                        && RadioCommonInfo.getInstance().getVehicleModelString()
                        .equals(Constants.VehicleModelString.RU)) {
                    mExtInputKeyServiceManager.notifyKeySensePopupStatus(RadioConstants.KeySenseMuteStatus.MUTE_ON);
                } else {
                    mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_KEY_SNS_STATUS_IN_EXTERNAL_INPUT_KEY,
                            mKeySenseManager.getKeySenseEntertainmentMuteStatus());
                    switch (key) {
                        case EKey.TUNE_SCROLL:
                            // Method for handling external tune knob scroll.
                            if (priority == EKeyPriority.PRIORITY_RESIDENT
                                    && RadioCommonInfo.getInstance().isRadioSource()
                                    && (RadioCommonInfo.getInstance().getActiveButtonAction()
                                    != RadioConstants.ActiveButtonAction.TOUCH_FAST_SEEK)) {
                                // Tune knob scroll action for radio.
                                manageRadioTuneKnobScroll(value);
                            } else {
                                mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_TUNE_SCROLL_NOT_HANDLED);
                                TraceLog.log(Log.INFO, RadioConstants.TAG, "Tune scroll event not handled");
                            }
                            break;

                        case EKey.SEEK_UP:
                            if (RadioCommonInfo.getInstance() != null && RadioCommonInfo.getInstance().isRadioSource()
                                    && !RadioCommonInfo.getInstance().getCallStatus()
                                    && (RadioCommonInfo.getInstance().getActiveButtonAction()
                                    != RadioConstants.ActiveButtonAction.TOUCH_FAST_SEEK)) {
                                // Method for handling external seek up key.
                                manageSeekUpEvent(value);
                            } else if (RadioCommonInfo.getInstance().getSwcFastSeekStatus()) {
                                RadioCommonInfo.getInstance().setSwcFastSeekStatus(false);
                            } else {
                                mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_SEEK_UP_NOT_HANDLED);
                                TraceLog.log(Log.INFO, RadioConstants.TAG, "seek up event not handled");
                            }
                            break;

                        case EKey.SEEK_DOWN:
                            if (RadioCommonInfo.getInstance() != null && RadioCommonInfo.getInstance().isRadioSource()
                                    && !RadioCommonInfo.getInstance().getCallStatus()
                                    && (RadioCommonInfo.getInstance().getActiveButtonAction()
                                    != RadioConstants.ActiveButtonAction.TOUCH_FAST_SEEK)) {
                                // Method for handling external seek down key.
                                manageSeekDownEvent(value);
                            } else if (RadioCommonInfo.getInstance().getSwcFastSeekStatus()) {
                                RadioCommonInfo.getInstance().setSwcFastSeekStatus(false);
                            } else {
                                mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_SEEK_DOWN_NOT_HANDLED);
                                TraceLog.log(Log.INFO, RadioConstants.TAG,
                                        "seek down event not handled");
                            }
                            break;

                        case EKey.RIGHT:
                        case EKey.LEFT:
                        case EKey.PRESET:
                            if (value == EKeyAction.PRESS && RadioCommonInfo.getInstance() != null
                                    && RadioCommonInfo.getInstance().isRadioSource()
                                    && !RadioCommonInfo.getInstance().getCallStatus()) {
                                mLogUtility.info(RadioServiceLogIds
                                        .EXT_INPUT_LISTENER_PRESET_PRESS_EVENT);
                                TraceLog.log(Log.INFO, RadioConstants.TAG, "Preset advance press event notified");
                                cancelScanStationList();
                                cancelSeekProgress();
                                cancelFastSeekProgress();
                                unMuteAudio();
                                mExtInputKeyHandler.sendMessage(mExtInputKeyHandler.obtainMessage(
                                        RadioConstants.ExtInputKeyAidlNotification.PRESET_ADVANCE_PRESS, key));
                            }
                            break;

                        default:
                            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                    "External input key event not handled");
                            break;
                    }
                }

            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mExtInputKeyHandler");
            }
        }

        /**
         * @brief     Listener method for getting external input long key press notifications.
         * @param     key : Pressed key name.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onKeyLongPressCB(int key) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }
        /**
         * @brief     Listener method for getting external input short key press notifications.
         * @param     key : Pressed key name.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */

        @Override
        public void onKeyShortPressCB(int key) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Method for handling external tune knob scroll action for radio.
         * @param stepSize : Rotated step size of tune knob.
         */
        private void manageRadioTuneKnobScroll(int stepSize) {
            mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_RADIO_TUNE_KNOB_SCROLL, stepSize);
            stopSeekProgress();
            stopFastSeekProgress();
            unMuteAudio();
            if (stepSize > RadioConstants.ZERO_VALUE) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Tune knob scroll right event notified");
                mExtInputKeyServiceManager.onTuneKnobScrollRight(Math.abs(stepSize));
            } else if (stepSize < RadioConstants.ZERO_VALUE) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Tune knob scroll left event notified");
                mExtInputKeyServiceManager.onTuneKnobScrollLeft(Math.abs(stepSize));
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Tune knob scroll else");
            }
        }

        /**
         * @brief Method for handling external seek up input key press notifications.
         * @param action : Pressed key action.
         */
        private void manageSeekUpEvent(int action) {
            mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_SEEK_UP_EVENT, action);
            unMuteAudio();
            switch (action) {
                case EKeyAction.SHORT_PRESS:
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "Seek up press event notified");
                    mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_SEEK_UP_PRESS_EVENT);
                    cancelScanStationList();
                    if (mExtInputKeyServiceManager.isRadioFastSeeking()) {
                        mExtInputKeyServiceManager.cancelTuneScan();
                    } else {
                        mExtInputKeyServiceManager.onSeekUpPressed();
                    }
                    break;

                case EKeyAction.LONG_PRESS:
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "Seek up long press event notified");
                    mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_SEEK_UP_LONG_PRESS_EVENT);
                    if (RadioCommonInfo.getInstance().getSourceType() != RadioConstants.Band.BAND_DAB) {
                        //SWC fast seek started for AM/FM.
                        RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants
                                .ActiveButtonAction.SWC_FAST_SEEK);
                        if (mExtInputKeyServiceManager.isRadioSeeking()) {
                            mExtInputKeyServiceManager.cancelSeek();
                        } else {
                            // Enabling long press.
                            RadioCommonInfo.getInstance().setSwcFastSeekStatus(true);
                            mExtInputKeyServiceManager.onSeekUpLongPressed();
                        }
                    } else {
                        // DAB Fast seek not supported, hence skipping one station after long press
                        if (mExtInputKeyServiceManager != null) {
                            mExtInputKeyServiceManager.onSeekUpPressed();
                        }
                    }
                    break;

                case EKeyAction.RELEASE:
                    if (RadioCommonInfo.getInstance().getSwcFastSeekStatus()
                            && (RadioCommonInfo.getInstance().getActiveButtonAction()
                            == RadioConstants.ActiveButtonAction.SWC_FAST_SEEK)) {
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "Seek up long release event notified");
                        mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_SEEK_UP_LONG_RELEASE_EVENT);
                        RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants
                                .ActiveButtonAction.NO_ACTION);
                        // Disabling long press.
                        RadioCommonInfo.getInstance().setSwcFastSeekStatus(false);
                        if (mExtInputKeyServiceManager.isRadioFastSeeking()) {
                            mExtInputKeyServiceManager.onSeekUpPressed();
                        }
                    } else {
                        RadioCommonInfo.getInstance().setSwcFastSeekStatus(false);
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "Seek up long press not enabled");
                    }
                    break;

                default:

                    mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Seek up key action not handled");
                    break;
            }

        }

        /**
         * @brief Method for handling external seek down input key press notifications.
         * @param action : Pressed key action.
         */
        private void manageSeekDownEvent(int action) {
            TraceLog.entryLog();
            mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_SEEK_DOWN_EVENT, action);
            unMuteAudio();
            switch (action) {
                case EKeyAction.SHORT_PRESS:
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "Seek down press event notified");
                    mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_SEEK_DOWN_PRESS_EVENT);
                    cancelScanStationList();
                    if (mExtInputKeyServiceManager.isRadioFastSeeking()) {
                        mExtInputKeyServiceManager.cancelTuneScan();
                    } else {
                        mExtInputKeyServiceManager.onSeekDownPressed();
                    }
                    break;

                case EKeyAction.LONG_PRESS:
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "Seek down long press event notified");
                    mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_SEEK_DOWN_LONG_PRESS_EVENT);
                    if (RadioCommonInfo.getInstance().getSourceType() != RadioConstants.Band.BAND_DAB) {
                        //SWC fast seek started for AM/FM.
                        RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants
                                .ActiveButtonAction.SWC_FAST_SEEK);
                        if (mExtInputKeyServiceManager.isRadioSeeking()) {
                            mExtInputKeyServiceManager.cancelSeek();
                        } else {
                            // Enabling long press.
                            RadioCommonInfo.getInstance().setSwcFastSeekStatus(true);
                            mExtInputKeyServiceManager.onSeekDownLongPressed();
                        }
                    } else {
                        // DAB Fast seek not supported, hence skipping one station after long press
                        if (mExtInputKeyServiceManager != null) {
                            mExtInputKeyServiceManager.onSeekDownPressed();
                        }
                    }
                    break;

                case EKeyAction.RELEASE:
                    if (RadioCommonInfo.getInstance().getSwcFastSeekStatus()
                            && (RadioCommonInfo.getInstance().getActiveButtonAction()
                            == RadioConstants.ActiveButtonAction.SWC_FAST_SEEK)) {
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "Seek down long release event notified");
                        mLogUtility.info(RadioServiceLogIds.EXT_INPUT_LISTENER_SEEK_DOWN_LONG_RELEASE_EVENT);
                        RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants
                                .ActiveButtonAction.NO_ACTION);
                        // Disabling long press.
                        RadioCommonInfo.getInstance().setSwcFastSeekStatus(false);
                        if (mExtInputKeyServiceManager.isRadioFastSeeking()) {
                            mExtInputKeyServiceManager.onSeekDownPressed();
                        }
                    } else {
                        RadioCommonInfo.getInstance().setSwcFastSeekStatus(false);
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "Seek down long press not enabled");
                    }
                    break;

                default:

                    mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Seek down key action not handled");
                    break;
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called to stop the fast seek when hard key event is
         *        received.
         */
        private void stopFastSeekProgress() {
            TraceLog.entryLog();
            if (mExtInputKeyServiceManager.isRadioFastSeeking()) {
                mExtInputKeyServiceManager.stopTuneScan();
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called to stop the seek when hard key event is
         *        received.
         */
        private void stopSeekProgress() {
            TraceLog.entryLog();
            if (mExtInputKeyServiceManager.isRadioSeeking()) {
                mExtInputKeyServiceManager.stopSeek();
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief This is the default constructor for ExternalInputKeyEventListener.
     * @param externalInputKeyHandler : Instance of ExternalInputKeyServiceHandler.
     * @param extInputKeyServiceManager : Instance of ExternalInputKeyServiceManager.
     */
    public ExternalInputKeyEventListener(Handler externalInputKeyHandler,
                                         ExternalInputKeyServiceManager extInputKeyServiceManager) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        this.mExtInputKeyHandler = externalInputKeyHandler;
        this.mExtInputKeyServiceManager = extInputKeyServiceManager;
        TraceLog.exitLog();
    }

    /**
     * @brief  This is the default constructor for radio IAvailabilityChangeListener.
     * @return IAvailabilityChangeListener: Instance of IAvailabilityChangeListener.
     */
    public IAvailabilityChangeListener getInfotainmentServiceListener() {
        return mAvailabilityChangeListener;
    }

    /**
     * @brief  This is the default constructor for radio IExternalInputKeyServiceListener.
     * @return IExternalInputKeyServiceListener: Instance of IExternalInputKeyServiceListener
     */
    public IExternalInputKeyServiceListener getExtInputKeyServiceListener() {
        return mExtInputKeyServiceListener;
    }

    /**
     * @brief This method is called to stop the fast seek when hard key event is
     *        received.
     */
    private void cancelFastSeekProgress() {
        TraceLog.entryLog();
        if (mExtInputKeyServiceManager.isRadioFastSeeking()) {
            mExtInputKeyServiceManager.cancelTuneScan();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to cancel the seek when hard key event is
     *        received.
     */
    private void cancelSeekProgress() {
        TraceLog.entryLog();
        if (mExtInputKeyServiceManager.isRadioSeeking()) {
            mExtInputKeyServiceManager.cancelSeek();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to stop the cancel station list scan.
     */
    private void cancelScanStationList() {
        TraceLog.entryLog();
        mExtInputKeyServiceManager.cancelRequestScanStationList();
        TraceLog.exitLog();
    }

    /**
     * @brief This method to call unmute the audio while tune frequency.
     */
    private void unMuteAudio() {
        mExtInputKeyServiceManager.unMuteAudio();
    }
}
