/**
 * @file       PhoneManager.java
 * @brief      This class is for Phone Manager service interaction.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.phone;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyHMI;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This is Siriusxm manager class which
 *        interact with PhoneManager.
 */
public class PhoneManager {

    /**
     * Member variable for keeping the instance of phone service package name .
     */
    private static final String PHONE_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice."
            + "phoneservice";

    /**
     * Member variable for keeping the phone service class name .
     */
    private static final String PHONE_SERVICE_CLASS_NAME = "com.mitsubishielectric.ahu.appservice."
            + "phoneservice.PhoneService";

    /**
     * Variable to represent application context.
     */
    private Context mContext;

    /**
     * Member variable for keeping the instance of IPhoneService .
     */
    private IPhoneService mPhoneService;

    /**
     * Member variable for keeping the instance of IPhoneServiceListener .
     */
    private IPhoneServiceListener mPhoneServiceListener = new IPhoneServiceListener();

    /**
     * Member variable for keeping the instance of PhoneServiceConnection .
     */
    private PhoneServiceConnection mPhoneServiceConnection = new PhoneServiceConnection();

    /**
     * Member variable for keeping the instance of SiriusxmNotifications.
     */
    private SiriusxmNotifications mSiriusxmNotifications;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor of PhoneManager.
     * @param context : Object of context.
     * @param siriusxmNotifications : Object of SiriusxmNotifications.
     */
    public PhoneManager(Context context, SiriusxmNotifications siriusxmNotifications) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mContext = context;
        mSiriusxmNotifications = siriusxmNotifications;
    }

    /**
     * @brief Method to bind with phone service.
     */
    public void bindService() {
        TraceLog.entryLog();
        Intent intentDeviceManager = new Intent(PHONE_SERVICE_PACKAGE_NAME);
        intentDeviceManager.setClassName(PHONE_SERVICE_PACKAGE_NAME,
                PHONE_SERVICE_CLASS_NAME);
        boolean bRet = mContext.bindService(intentDeviceManager, mPhoneServiceConnection, Context.BIND_AUTO_CREATE);
        TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "bRet " + bRet);
        mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_BIND_SERVICE, bRet);
        if (bRet) {
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "Phone service bind success");
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Phone service bind fail");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to handle connection and disconnection status between Siriusxm and phone.
     */
    private class PhoneServiceConnection implements ServiceConnection {

        /**
         * @brief Method to indicate device manager is connected.
         * @param name : Component name.
         * @param service : Binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "onServiceConnected");
            mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_SRV_CONNECTED);
            mPhoneService
                    = IPhoneService.Stub.asInterface(service);
            try {
                mPhoneService.registerCallbacks(mPhoneServiceListener);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to indicate device manager is disconnected.
         * @param name : Component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            try {
                TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "onServiceConnected");
                mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_SRV_DISCONNECTED);
                mPhoneService.unregisterCallbacks(mPhoneServiceListener);
                mPhoneService = null;
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            }
        }
    }

    /**
     * @brief To start dialing a number.
     * @param number :  Number to be dialed.
     * @param deviceId :  Device address à deviceData.getDeviceId().
     */
    public void dial(String number, String deviceId) {
        if (mPhoneService != null) {
            try {
                if (!number.isEmpty()) {
                    mPhoneService.dial(number, deviceId);
                }
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Phone number is :" + number);
                mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_DIAL, number);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(SiriusxmConstants.TAG + "RemoteException", e);
            }
        }
    }

    /**
     * @brief  This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    public boolean isActiveCallAvailable() {
        boolean isCallAvailable = false;
        if (mPhoneService != null) {
            try {
                isCallAvailable = mPhoneService.isActiveCallAvailable();
                mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_ACTIVE_CALL_AVAILABLE,
                        "isActiveCallAvailable" + isCallAvailable);
            } catch (RemoteException e) {
                mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_ACTIVE_CALL_AVAILABLE,
                        "isActiveCallAvailable - ERROR");
                TraceLog.exceptionLog(SiriusxmConstants.TAG + "RemoteException", e);
            }
            mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_ACTIVE_CALL_AVAILABLE, isCallAvailable);
        }
        return isCallAvailable;
    }

    /**
     * @brief Method to handle notification from phone service to siriusxm service..
     */
    class IPhoneServiceListener extends INotifyHMI.Stub {

        /**
         * @brief call status notification
         * @param callList : List of CallData instance
         */
        @Override
        public void notifyCallStatusChanged(List<CallData> callList) throws RemoteException {
            CallData callData;
            boolean callActive = false;
            if (!callList.isEmpty()) {
                for (int i = 0; i < callList.size(); i++) {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "calldata is :" + callList.get(i));
                    callData = callList.get(i);
                    callActive = callData.getCallStatus() != CallData.CALL_STATE_TERMINATED;
                }
                SiriusxmCommonInfo.getInstance().setIsDeviceCallConnected(callActive);
                mSiriusxmNotifications.notifyCallStatusChanged(callActive);
            }
            mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_CALL_STATUS_CHANGE, callActive);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifyCallStatusChanged ");
        }

        /**
         * @brief Function to send the call duration.
         * @param callId : Call Id.
         * @param duration : Call duration.
         */
        @Override
        public void notifyCallDurationChanged(int callId, long duration) throws RemoteException {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifyCallDurationChanged " + callId);
            mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_CALL_DURATION, "notifyCallDurationChanged");
        }

        /**
         * @brief Function to notify Mute Status.
         */
        @Override
        public void notifyMuteStatusChanged() throws RemoteException {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifyMuteStatusChanged ");
            mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_MUTE_STATUS, "notifyMuteStatusChanged()");
        }

        /**
         * @brief Overridden function called when call mute is changed
         * @param micMuteState : mic mute state.
         */
        @Override
        public void notifyMicMuteStatusChanged(int micMuteState) {

            //the function is called when mute status is changed.

        }

        /**
         * @brief Method used for notifying contacts list changes.
         * @param contactsListSize : Size of the contacts list.
         * @param deviceId : contains active deviceId.
         */
        @Override
        public void notifyContactsListSizeChanged(String deviceId, int contactsListSize) throws
                RemoteException {
            //function called when contacts list changes.

        }

        /**
         * @brief Method used for notifying recents list changes.
         * @param recentslistSize : Size of the recents list.
         * @param deviceId : contains active deviceId.
         */
        @Override
        public void notifyRecentsListSizeChanged(String deviceId, int recentslistSize) throws
                RemoteException {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifyRecentsListSizeChanged ");
        }

        /**
         * @brief Method for notifying Voice recognition
         * @param vrStatus : Voice recognition status
         */
        @Override
        public void notifyVoiceRecognitionStatusChange(int vrStatus) throws RemoteException {
            //method called for notifying voice recognition.
        }

        /**
         * @brief Function to notify update in favorite contacts.
         * @param deviceId : contains active deviceId.
         * @param favoritesList : List of Favorite contacts.
         */
        @Override
        public void notifyFavoriteUpdated(String deviceId, List<FavoriteContactData>
                favoritesList) throws RemoteException {
            //function calledfor updating favorite contacts.
        }

        /**
         * @brief Method for notifying search finished status.
         * @param deviceId : Represents the device id.
         * @param searchText : Represents the search text.
         * @param searchResultCount : Represents the search result count.
         * @param searchType : Represents the search type.
         *                    1 for keypad search and 2 for keyboard search.
         */
        @Override
        public void notifySearchFinished(String deviceId, String searchText, int searchResultCount,
                                         int searchType) throws RemoteException {
            //method called for notifying search finished status.
        }

        /**
         * @brief Method for notifying driver distraction ERestrictionState changed.
         * @param judgementType : Driver Distraction judgement Type.
         * @param restrictionState : Represents the restriction state.
         */
        @Override
        public void notifyERestrictionStateChanged(int judgementType, int restrictionState) throws RemoteException {
            //method is called when notify driver distraction ERestrictionState is changed.
        }

        /**
         * @brief This callback is notified when tune knob scrolling right.
         */
        @Override
        public void notifyTuneKnobScrollRight(int stepSize) throws RemoteException {
            //method called when tune knob scrolled right.
        }

        /**
         * @brief This callback is notified when tune knob scrolling left.
         */
        @Override
        public void notifyTuneKnobScrollLeft(int stepSize) throws RemoteException {
            //method called when tune knob scrolled left.
        }

        /**
         * @brief This callback is notified when tune knob browse enter key is pressed.
         */
        @Override
        public void notifyTuneKnobBrowseEnter() throws RemoteException {
            //the method is called when tune knob browse enter key is pressed.
        }

        /**
         * @brief This callback is notified when vehicle power state changed in VehiclePowerService.
         */
        @Override
        public void notifyVehiclePowerStatus(int powerState) throws RemoteException {
            //method called when vehicle power state is changed.
        }

        /**
         * @brief This callback is notified when recent list count is zero.
         * @param deviceId : Represents the device id.
         */
        @Override
        public void notifyZeroRecentList(String deviceId) throws RemoteException {
            //method called when recent list count is zero.
        }

        /**
         * @breif This call is notifyed when profile is changed.
         * @param emergenceyNumberData : represents list of strings which contains emergency numbers.
         */
        @Override
        public void notifyEmergencyNumberChanged(List<String> emergenceyNumberData) throws RemoteException {
            //method called when profile is changed.
        }

        /**
         * @brief This interface used to notify the missed call notification status.
         * @param value : represents the status of missed call notification
         * @throws RemoteException : represents RemoteException.
         */
        @Override
        public void notifyMissedCallsMessageStatus(boolean value) throws RemoteException {
            // do nothing.
        }

        /**
         * @brief This interface used to notify the market type change.
         * @param marketType : represents the market type.
         */
        @Override
        public void notifyMarketTypeChanged(int marketType) throws RemoteException {
            // do nothing.
        }

        /**
         * @brief This interface used to notify CP recent list changed.
         */
        @Override
        public void notifyCpRecentListChanged() throws RemoteException {
            // do nothing.
        }

        /**
         * @brief This interface used to notify CP favorite list changed.
         */
        @Override
        public void notifyCpFavoriteListChanged() throws RemoteException {
            // do nothing.
        }

        /**
         * @brief method to notify screen off status change.
         */
        @Override
        public void notifyScreenOffStatus(int screenOffStatus) throws RemoteException {
            //Do nothing.
        }

        /**
         * @brief  Call status notification
         * @param  callList         : List of CallData instance after app restarted
         * @throws RemoteException  : Represents RemoteException.
         */
        @Override
        public void notifyCallStatusAppRestarted(List<CallData> callList) throws RemoteException {
            //Do nothing.
        }
    }
}
