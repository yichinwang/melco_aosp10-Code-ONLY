/**
 * @file      ExternalInputKeyEventListener.java
 * @brief     Class for communicating with the ExternalInputKeyServiceHandler.
 *            Provides the external input keys events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey;

import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.os.Handler;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCpuComManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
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
     * Member variable for keeping the ExternalInputKeyServiceManager instance.
     */
    private ExternalInputKeyServiceManager mExtInputKeyServiceManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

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
            TraceLog.log(Log.INFO, TAG, " Infotainment:" + eAvailabilityType + " boolean:" + action);
            if (mExtInputKeyHandler != null && mExtInputKeyServiceManager != null
                    && eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                mExtInputKeyHandler.sendMessage(mExtInputKeyHandler.obtainMessage(
                         SiriusxmConstants.ExtInputKeyAidlNotification.SCREEN_ON_OFF, action));
                TraceLog.log(Log.INFO, TAG, "Screen on/off event notified");
            } else {
                TraceLog.log(Log.INFO, TAG, "External input key handler is null");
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
            TraceLog.log(Log.INFO, TAG, " External:" + key + " value:" + value + " prio:" + priority);
            mLogUtility.info(SiriusServiceLogIds.SXM_EXTERNAL_ONKEY_CB,
                    " External:" + key + " value:" + value + " prio:" + priority);
            mLogUtility.info(SiriusServiceLogIds.SXM_EXTERNAL_CALL_STATUS,
                    SiriusxmCommonInfo.getInstance().getCallStatus());
            if (mExtInputKeyHandler != null && mExtInputKeyServiceManager != null) {
                if (SiriusxmCpuComManager.getInstance().getKeySenseEntertainmentMuteStatus()
                        == SiriusxmConstants.MuteState.ON
                        && SiriusxmCommonInfo.getInstance().getVehicleModelString()
                        .equals(SiriusxmConstants.VEHICLE_MODEL_RU)) {
                    mLogUtility.info(SiriusServiceLogIds.SXM_EXTERNAL_KEY_SENSE_MUTE_ON);
                    TraceLog.log(Log.INFO, TAG, " External input key listener key sense mute state on");
                    SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                            .notifyKeySensePopupStatus(SiriusxmConstants.MuteState.ON);
                } else {
                    switch (key) {
                        case EKey.TUNE_SCROLL:
                            if (priority == EKeyPriority.PRIORITY_RESIDENT) {
                                // Tune knob scroll action for SXM.
                                manageSiriusTuneKnobScroll(value);
                            }
                            break;

                        case EKey.SEEK_UP:
                            if (!SiriusxmCommonInfo.getInstance().getCallStatus()) {
                                manageSeekUpEvent(value);
                            } else {
                                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Call status is active");
                            }
                            break;
                        case EKey.SEEK_DOWN:
                            if (!SiriusxmCommonInfo.getInstance().getCallStatus()) {
                                manageSeekDownEvent(value);
                            }
                            break;
                        case EKey.PRESET:
                        case EKey.RIGHT:
                        case EKey.LEFT:
                            if (value == EKeyAction.PRESS
                                    && !SiriusxmCommonInfo.getInstance().getCallStatus()) {
                                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
                                TraceLog.log(Log.INFO, TAG, "Preset advance press event notified");
                                mExtInputKeyHandler.sendMessage(mExtInputKeyHandler.obtainMessage(SiriusxmConstants
                                                .ExtInputKeyAidlNotification.PRESET_ADVANCE_PRESS, key,
                                        SiriusxmConstants.HANDLER_DUMMY_VALUE));
                            }
                            break;
                        default:
                            TraceLog.log(Log.INFO, TAG, "External input key event not handled");
                            break;
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "External input key handler is null");
            }
        }

        /**
         * @brief     Listener method for getting external input long key press notifications.
         * @param     key : Pressed key name.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onKeyLongPressCB(int key) throws RemoteException {
            TraceLog.log(Log.INFO, TAG, "onKeyLongPressCB");
            mLogUtility.info(SiriusServiceLogIds.EXTERNAL_INPUT_KEY_EVENT_LISTENER_KEY_LONG_PRESS,
                    "onKeyLongPressCB");
        }

        /**
         * @brief     Listener method for getting external input short key press notifications.
         * @param     key : Pressed key name.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onKeyShortPressCB(int key) throws RemoteException {
            TraceLog.log(Log.INFO, TAG, "onKeyShortPressCB");
            mLogUtility.info(SiriusServiceLogIds.EXTERNAL_INPUT_KEY_EVENT_LISTENER_KEY_SHORT_PRESS,
                    "onKeyShortPressCB");
        }

        /**
         * @brief Method for handling external seek down input key press notifications.
         * @param action : Pressed key action.
         */
        private void manageSeekDownEvent(int action) {
            //SonarQube bug fix.
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
            if (action == EKeyAction.SHORT_PRESS) {
                SiriusxmCommonInfo.getInstance().setSeekUpTuning(false);
                SiriusxmCommonInfo.getInstance().setSeekEnabled(true);
                mExtInputKeyServiceManager.onSeekDownPressed();
            } else {
                TraceLog.log(Log.INFO, TAG, "Seek down key action not handled");
            }
        }

        /**
         * @brief Method for handling external seek up input key press notifications.
         * @param action : Pressed key action.
         */
        private void manageSeekUpEvent(int action) {
            //SonarQube bug fix.
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
            if (action == EKeyAction.SHORT_PRESS) {
                SiriusxmCommonInfo.getInstance().setSeekUpTuning(false);
                SiriusxmCommonInfo.getInstance().setSeekEnabled(true);
                mExtInputKeyServiceManager.onSeekUpPressed();
            } else {
                TraceLog.log(Log.INFO, TAG, "Seek up key action not handled");
            }
        }

        /**
         * @brief Method for handling external tune knob scroll action for radio.
         * @param stepSize : Rotated step size of tune knob.
         */
        private void manageSiriusTuneKnobScroll(int stepSize) {
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
            if (stepSize > SiriusxmConstants.ZERO_VALUE) {
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll right event notified");
                SiriusxmCommonInfo.getInstance().setTuneKnobTuning(false);
                mExtInputKeyServiceManager.onTuneKnobScrollRight(Math.abs(stepSize));
            } else if (stepSize < SiriusxmConstants.ZERO_VALUE) {
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll left event notified");
                SiriusxmCommonInfo.getInstance().setTuneKnobTuning(false);
                mExtInputKeyServiceManager.onTuneKnobScrollLeft(stepSize);
            } else {
                //SonarQube bug fix.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll event invalid");
            }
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
        mExtInputKeyHandler = externalInputKeyHandler;
        mExtInputKeyServiceManager = extInputKeyServiceManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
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
}
