/**
 * @file      ExternalInputKeyEventListener.java
 * @brief     Class for communicating with the ServiceEventHandler.
 *            Provides the external input keys events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Remyamol.V
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Listener class for notifying aidl broadcast from external input key service.
 *        This will avoid concurrent notification.
 */
public class ExternalInputKeyEventListener {

    /**
     * Variable to store object of ServiceEventHandler.
     */
    private ServiceEventHandler mServiceEventHandler;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the ExternalInputKeyServiceManager instance.
     */
    private ExternalInputKeyServiceManager mExtInputKeyServiceManager;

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
            mLogUtility.info(MediaHmiLogIds.EXT_INPUT_LISTENER_KEY_CB,
                    new Integer[]{key, value, priority});

            TraceLog.log(Log.INFO, MediaConstants.TAG, " External:" + key + " value:" + value + " prio:" + priority);
            if (mServiceEventHandler != null && mExtInputKeyServiceManager != null) {
                switch (key) {
                    case EKey.BROWSE_ENTER:
                        if (value == EKeyAction.RELEASE) {
                            TraceLog.entryLog();
                            mLogUtility.info(MediaHmiLogIds.EXT_INPUT_LISTENER_TUNE_BROWSE);
                            TraceLog.log(Log.DEBUG, MediaConstants.TAG, "tune knob browse enter pressed");
                            Message msg = mServiceEventHandler.obtainMessage(
                                    MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_BROWSE_ENTER);

                            if (getRadioHmiServiceInterface().getSeekProgressStatus()) {
                                getRadioHmiServiceInterface().cancelSeek();
                            }
                            if (getRadioHmiServiceInterface().getFastSeekProgressStatus()) {
                                getRadioHmiServiceInterface().cancelTuneScan();
                            }
                            mServiceEventHandler.sendMessage(msg);
                            TraceLog.exitLog();
                        }
                        break;

                    case EKey.TUNE_SCROLL:
                        TraceLog.entryLog();
                        manageTuneKnobScroll(value);
                        TraceLog.entryLog();
                        break;

                    case EKey.SEEK_UP:
                        // Registered only for SXM
                        TraceLog.entryLog();
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "SEEK_UP Source Type : "
                                + getSourceType());
                        if (!(ServiceInterfaceManager.getInstance()
                                .getSiriusxmHmiServiceInterface().isActiveCallAvailable())
                                && (getSourceType() == Constants.SourceType.SIRIUS_XM)) {
                            // Seek up must work if no call is active.
                            switch (value) {
                                case EKeyAction.SHORT_PRESS:
                                    manageTuneKnobScroll(MediaConstants.DIGIT_ONE);
                                    break;

                                case EKeyAction.LONG_PRESS:
                                    manageTuneKnobLongPressSeekUp();
                                    break;

                                case EKeyAction.RELEASE:
                                    manageTuneKnobSeekRelease();
                                    break;

                                default:
                                    TraceLog.log(Log.INFO, MediaConstants.TAG, "Seek up key action not handled");
                                    break;
                            }
                        }
                        TraceLog.entryLog();
                        break;

                    case EKey.SEEK_DOWN:
                        // Registered only for SXM
                        TraceLog.entryLog();
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "SEEK_DOWN Source Type : "
                                + getSourceType());
                        if (!(ServiceInterfaceManager.getInstance()
                                .getSiriusxmHmiServiceInterface().isActiveCallAvailable())
                                && (getSourceType() == Constants.SourceType.SIRIUS_XM)) {
                            // Seek down must work if no call is active.
                            switch (value) {
                                case EKeyAction.SHORT_PRESS:
                                    manageTuneKnobScroll(MediaConstants.INVALID_POSITION);
                                    break;

                                case EKeyAction.LONG_PRESS:
                                    manageTuneKnobLongPressSeekDown();
                                    break;

                                case EKeyAction.RELEASE:
                                    manageTuneKnobSeekRelease();
                                    break;

                                default:
                                    TraceLog.log(Log.INFO, MediaConstants.TAG, "Seek up key action not handled");
                                    break;
                            }
                        }
                        TraceLog.entryLog();
                        break;

                    case EKey.BACK:

                        switch (value) {
                            case EKeyAction.SHORT_PRESS:
                                /* FALLTHROUGH */
                            case EKeyAction.LONG_PRESS:
                                manageBackButtonEvent();
                                break;

                            default:
                                TraceLog.log(Log.INFO, MediaConstants.TAG, "BACK key action not handled");
                                break;

                        }
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "Key action -->" + value);
                        break;

                    default:
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "External input key event not handled");
                        break;
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mExtInputKeyHandler");
            }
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
         * @brief     Listener method for getting external input long key press notifications.
         * @param     key : Pressed key name.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onKeyLongPressCB(int key) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "onKeyLongPressCB" + key);
            TraceLog.exitLog();
        }

        /**
         * @brief Method for handling external tune knob scroll action for radio.
         * @param stepSize : Rotated step size of tune knob.
         */
        private void manageTuneKnobScroll(int stepSize) {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.EXT_INPUT_LISTENER_TUNE_KNOB_SCROLL, stepSize);
            if (stepSize > MediaConstants.CONST_ZERO) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Tune knob scroll right event notified");
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SCROLL_RIGHT, Math.abs(stepSize));
                mServiceEventHandler.sendMessage(msg);
            } else if (stepSize < MediaConstants.CONST_ZERO) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Tune knob scroll left event notified");
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SCROLL_LEFT, Math.abs(stepSize));
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.info(MediaHmiLogIds.EXT_INPUT_LISTENER_TUNE_KNOB_SCROLL, "step size is zero");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method for handling external tune knob seek up long press action for SiriusXM.
         */
        private void manageTuneKnobLongPressSeekUp() {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.EXT_INPUT_LISTENER_LONG_PRESS_SEEK_UP);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_UP);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Method for handling external tune knob seek down long press action for SiriusXM.
         */
        private void manageTuneKnobLongPressSeekDown() {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.EXT_INPUT_LISTENER_LONG_PRESS_SEEK_DOWN);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_DOWN);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Method for handling external tune knob seek release action for SiriusXM.
         */
        private void manageTuneKnobSeekRelease() {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.EXT_INPUT_LISTENER_SEEK_RELEASE);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SEEK_RELEASE);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to get object of RadioHmiServiceInterface class.
         * @return RadioHmiServiceInterface : object of RadioHmiServiceInterface
         */
        private RadioHmiServiceInterface getRadioHmiServiceInterface() {
            return ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface();
        }
    };

    /**
     * @brief This is the default constructor for ExternalInputKeyEventListener.
     * @param serviceEventHandler : Instance of ServiceEventHandler.
     * @param extInputKeyServiceManager : Instance of ExternalInputKeyServiceManager.
     */
    public ExternalInputKeyEventListener(ServiceEventHandler serviceEventHandler,
                                         ExternalInputKeyServiceManager extInputKeyServiceManager) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mServiceEventHandler = serviceEventHandler;
        mExtInputKeyServiceManager = extInputKeyServiceManager;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle back button event for DS vehicle
     */
    private void manageBackButtonEvent() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.EXT_INPUT_LISTENER_BACK_BUTTON);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_BACK_BUTTON_EVENT);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current source type.
     * @return int : current source type
     */
    private int getSourceType() {
        return getMediaHmiData().getCurrentSourceStateData().getSourceType();
    }

    /**
     * @brief Method to get object of MediaHmiData class.
     * @return MediaHmiData : object of MediaHmiData
     */
    private MediaHmiData getMediaHmiData() {
        return ServiceInterfaceManager.getInstance().getMediaHmiData();
    }

    /**
     * @brief  This is the default constructor for radio IExternalInputKeyServiceListener.
     * @return IExternalInputKeyServiceListener: Instance of IExternalInputKeyServiceListener
     */
    public IExternalInputKeyServiceListener getExtInputKeyServiceListener() {
        return mExtInputKeyServiceListener;
    }
}
