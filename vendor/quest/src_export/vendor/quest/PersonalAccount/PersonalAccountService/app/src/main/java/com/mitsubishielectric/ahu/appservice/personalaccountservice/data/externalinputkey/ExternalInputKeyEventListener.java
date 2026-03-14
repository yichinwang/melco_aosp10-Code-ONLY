/**
 * @file        ExternalInputKeyEventListener.java
 * @brief       Class for communicating with the ExternalInputKeyServiceHandler.
 *              Provides the external input keys events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;

import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief Listener class for notifying aidl broadcast from external input key service.
 *        This will avoid concurrent notification.
 */
public class ExternalInputKeyEventListener {

    /**
     * Member variable for keeping the instances of Handler
     */
    public final Handler mExternalInputKeyHandler;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * Member variable for keeping the ExternalInputKeyServiceManager instance.
     */
    private ExternalInputKeyServiceManager mExtInputKeyServiceManager;

    /**
     * Instance to set rvc state change
     */
    private boolean mRvcState = false;

    /**
     * @brief Listener class for notifying aidl broadcast from infotainment service.
     *        This will notify screen off / on notifications.
     */
    private IAvailabilityChangeListener mAvailabilityChangeListener = new IAvailabilityChangeListener.Stub() {

        /**
         * @brief Listener method for getting screen on / off notifications.
         * @param eAvailabilityType : Key event type.
         * @param action : Key action.
         */
        @Override
        public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean action) {
            if (mExternalInputKeyHandler != null && mExtInputKeyServiceManager != null
                    && eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                if (action) {
                    mExtInputKeyServiceManager.onScreenOnEvent();
                } else {
                    mExtInputKeyServiceManager.onScreenOffEvent();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mExtInputKeyHandler");
            }
        }
    };

    /**
     * @brief Listener class for notifying aidl broadcast from ISStateChangeListener
     */
    private ISStateChangeListener mIsStateChangeListener = new ISStateChangeListener.Stub() {
        @Override
        public void onISStateChange(EISState eisState) {
            if (mExtInputKeyServiceManager != null) {
                if (eisState == EISState.CameraRear) {
                    mRvcState = true;
                } else {
                    if (mRvcState) {
                        mExternalInputKeyHandler.sendMessage(mExternalInputKeyHandler
                                .obtainMessage(PersonalAccountServiceConstants
                                        .ExternalInputKeys.EIS_STATE_CHANGE, null));
                        mRvcState = false;
                    } else {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .EXTERNAL_INPUT_KEY_EVENT_LISTNER_RVC_STATE_FALSE);
                    }
                }
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants.EXTERNAL_INPUT_KEY_SERVICE_MNGR_NULL);
            }
        }
    };

    /**
     * @brief Listener class for notifying aidl broadcast from external input key service.
     *        This will notify registered notification.
     */
    private IExternalInputKeyServiceListener mExternalInputKeyServiceListener = new IExternalInputKeyServiceListener
            .Stub() {

        /**
         * @param key : key pressed
         * @brief Function invoked when a hard key is short pressed
         */
        @Override
        public void onKeyShortPressCB(int key) {
        }

        /**
         * @brief Listener method for getting external input key press notifications.
         * @param key : Pressed key name.
         * @param value : Pressed key action.
         * @param priority : pressed key priority.
         */
        @Override
        public void onKeyCB(int key, int value, int priority) {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_EXTRNL_LISTENER_ON_KEY_CB_ENTRY);
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_EXTRNL_LISTENER_ON_KEY_CB_VALUE, value);
            if (mExternalInputKeyHandler != null) {
                switch (key) {
                    case EKey.BROWSE_ENTER:
                        handleTuneKnobBrowseEnterEvent(value);
                        break;

                    case EKey.TUNE_SCROLL:
                        handleTuneKnobScrollEvent(value);
                        break;

                    case EKey.BACK:
                        handleBackButtonEvent(value);
                        break;

                    default:
                        mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_EXTRNL_LISTENER_ON_KEY_CB_INVALID_KEY);
                        break;
                }
            }
        }

        /**
         * @brief Listener method for getting external input long key press notifications.
         * @param key : Pressed key name.
         */
        @Override
        public void onKeyLongPressCB(int key) {
            throw new UnsupportedOperationException();
        }

        /**
         * @brief Method used to handle scroll actions.
         * @param value : denotes the action taken place in the knob.
         */
        private void handleTuneKnobScrollEvent(int value) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_EXTRNL_LISTENER_HANDLE_TUNESCROLL_ENTRY);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_EXTRNL_LISTENER_HANDLE_TUNESCROLL_VALUE, value);
            if (value > PersonalAccountServiceConstants
                    .DEFAULT_SCROLL) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_EXTRNL_LISTENER_HANDLE_TUNESCROLL_RIGHT);
                mExternalInputKeyHandler.sendMessage(mExternalInputKeyHandler
                        .obtainMessage(PersonalAccountServiceConstants
                                .ExternalInputKeys.TUNE_KNOB_SCROLL_RIGHT, value));
            } else if (value < PersonalAccountServiceConstants
                    .DEFAULT_SCROLL) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_EXTRNL_LISTENER_HANDLE_TUNESCROLL_LEFT);
                mExternalInputKeyHandler.sendMessage(mExternalInputKeyHandler
                        .obtainMessage(PersonalAccountServiceConstants
                                .ExternalInputKeys.TUNE_KNOB_SCROLL_LEFT, value));
            } else {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_EXTRNL_LISTENER_HANDLE_INVALID_SCROLL);
            }
        }

        /**
         * @brief Method used to handle browse enter action.
         * @param value : action event obtained by the knob.
         */
        private void handleTuneKnobBrowseEnterEvent(int value) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_EXTRNL_LISTENER_HANDLE_ENTER_VALUE, value);
            if (value == EKeyAction.PRESS) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .EXTERNAL_INPUT_KEY_EVENT_LISTNER_HNDL_TUNEKNOB_BROWSE_EVENT_NOTIFIED);
                mExternalInputKeyHandler.sendMessage(mExternalInputKeyHandler
                        .obtainMessage(PersonalAccountServiceConstants
                                .ExternalInputKeys.TUNE_KNOB_BROWSE_ENTER));
            } else {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_EXTRNL_LISTENER_HANDLE_INVALID_KEY);
            }
        }

        /**
         * @brief Method used to handle back button action.
         * @param value : action event obtained by the back button.
         */
        private void handleBackButtonEvent(int value) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_EXTRNL_LISTENER_HANDLE_BACKBUTTON_VALUE, value);
            if (value == EKeyAction.PRESS || value == EKeyAction.LONG_PRESS) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .EXTRNL_INPUT_KEY_EVENT_LISTNR_HANDLE_BACKBUTTON_EVENT_NOTIFIED);
                mExternalInputKeyHandler.sendMessage(mExternalInputKeyHandler
                        .obtainMessage(PersonalAccountServiceConstants
                                .ExternalInputKeys.BACK_BUTTON));
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_EXTRNL_LISTENER_HANDLE_BACKBUTTON_INVALID_KEY);
            }
        }
    };


    private ISystemUiWindowsListener mIsWindowChangeListener = new ISystemUiWindowsListener.Stub() {
        private static final long UNDEFINED = 0;
        private long mPreviousResult = UNDEFINED;

        @Override
        public void showHmi(long systemUiWindows) throws RemoteException {
            if (isBlackScreen(systemUiWindows) || isScreenOff(systemUiWindows)) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_EXTRNL_LISTENER_WINDOW_OFF);
                mExternalInputKeyHandler.sendMessage(mExternalInputKeyHandler
                        .obtainMessage(PersonalAccountServiceConstants
                                .ExternalInputKeys.BLACK_SCREEN, null));
            } else if (isBlackScreen(mPreviousResult) || isScreenOff(mPreviousResult)) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_EXTRNL_LISTENER_HANDLE_BLACK_PREVIOUS);
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_EXTRNL_LISTENER_HANDLE_BLACK_PREVIOUS);
            }
        }

        private boolean isScreenOff(long systemUiWindows) {
            return ((systemUiWindows & SCREEN_OFF) != DATA_VALUE_ZERO);
        }

        private boolean isBlackScreen(long systemUiWindows) {
            return ((systemUiWindows & BLACK_SCREEN) != DATA_VALUE_ZERO);
        }
    };


    /**
     * @brief This is the default constructor for ExternalInputKeyEventListener.
     * @param externalInputKeyHandler : Instance of ExternalInputKeyServiceHandler.
     * @param extInputKeyServiceManager : Instance of ExternalInputKeyServiceManager.
     */
    public ExternalInputKeyEventListener(Handler externalInputKeyHandler,
                                         ExternalInputKeyServiceManager extInputKeyServiceManager) {
        this.mExternalInputKeyHandler = externalInputKeyHandler;
        this.mExtInputKeyServiceManager = extInputKeyServiceManager;
    }

    /**
     * @brief This is the default constructor for personal account IAvailabilityChangeListener.
     * @return IAvailabilityChangeListener: Instance of IAvailabilityChangeListener.
     */
    public IAvailabilityChangeListener getInfotainmentServiceListener() {
        return mAvailabilityChangeListener;
    }

    /**
     * @brief This is the default constructor of ISStateChangeListener
     * @return ISStateChangeListener : Instance of ISStateChangeListener
     */
    public ISStateChangeListener getIsStateChangeListener() {
        return mIsStateChangeListener;
    }

    /**
     * @brief This is the default constructor of ISystemUiWindowsListener
     * @return ISystemUiWindowsListener : Instance of ISystemUiWindowsListener
     */
    public ISystemUiWindowsListener getIsWindowChangeListener() {
        return mIsWindowChangeListener;
    }

    /**
     * @brief This is the default constructor for personal account IExternalInputKeyServiceListener.
     * @return IExternalInputKeyServiceListener: Instance of IExternalInputKeyServiceListener
     */
    public IExternalInputKeyServiceListener getExternalInputKeyServiceListener() {
        return mExternalInputKeyServiceListener;
    }
}
