/**
 * @file       IpcManangerBinder.java
 * @brief      IpcManangerBinder contains functionality to provide the ipc binder reference.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing.BrowsingTelematicInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing.PhoneBrowsingDetailsMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.LaneGuidanceMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.TurnByTurnInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio.MetaDataInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneDetailsMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneDisplayManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneInfoMessageForCherokeeAndMx;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhonePopupSettingMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.TelematicRequestListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IIpcDisplayListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.MetaDataInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TurnByTurnInformation;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Class to provide the Ipc manager binder manager.
 */
public class IpcManangerBinder extends Iipcmanagerserviceinterface.Stub {

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * Variable contains reference of IpcServiceCpuComManager.
     */
    private RequestQueueManager mRequestQueueManager;

    /**
     * Instance of TelematicRequestListener.
     */
    private TelematicRequestListener mTelematicRequestListener;

    /**
     * Instance of RequestHandler.
     */
    private RequestHandler mRequestHandler = new RequestHandler(Looper.getMainLooper());

    /**
     * @brief Default constructor.
     */
    private IpcManangerBinder() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        mRequestQueueManager = RequestQueueManager.getInstance();
        mTelematicRequestListener = TelematicRequestListener.getInstance();
    }

    /**
     * @brief Method get the ipc binder.
     * @return Current instance of the IpcManangerBinder.
     */
    public static IpcManangerBinder getBinder() {
        return new IpcManangerBinder();
    }

    /**
     * @brief Implementation of AIDL interface for Compass related IPC communication.
     * @param direction : direction contains compass direction status.
     * @throws RemoteException : remote exception.
     */
    @Override
    public void notifyCompassDirectionStatus(String direction) throws RemoteException {

        mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_NOTIFYING_STATUS_DATA,
                "Navigation data : " + direction);

        if (!Util.getInstance().isVehicleStrada()) {
            NavigationMessage mNavigationMessage = new NavigationMessage(direction);
            mNavigationMessage.setRequestType(IpcServiceManagerConstants.MessageDataType.NAVIGATION);
            enqueMessage(mNavigationMessage);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_NOTIFYING_DATA_DISCARDED,
                    "Vehicle model not supported : ");
        }
    }

    /**
     * @brief Implementation of AIDL interface for Audio related IPC communication.
     * @param infoCode : infoCode contains to audio status.
     * @param utfText1 : utfText1 contains audio info 1.
     * @param utfText2 : utfText2 contains audio info 2.
     * @param utfText3 : utfText3 contains audio info 3.
     * @throws RemoteException : remote exception.
     */
    @Override
    public void notifyAudioStatus(int infoCode, String utfText1, String utfText2,
                                  String utfText3) throws RemoteException {

        mLogUtility.debug(IpcServiceManagerConstants.AUDIO_STATUS_LOG,
                IpcServiceManagerConstants.TAG + infoCode + " " + utfText1 + " "
                        + utfText2 + " " + utfText3);

        Byte actualInfo;
        try {
            actualInfo = Util.getInstance().getActualInfoCode(infoCode, IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_AUDIO);
        } catch (DataInitializationError e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
            actualInfo = null;
        }

        if (infoCode == IpcManagerConstants.MediaInfoCode.SEEKING || actualInfo != null) {
            if (infoCode == IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA) {
                if (Util.getInstance().isVehicleDjD2() || Util.getInstance().isVehicleDt()
                        || Util.getInstance().isVehicleRu() || Util.getInstance().isVehicleDt25()) {
                    TelematicInfoMessage mTelematicInfoMessage = new TelematicInfoMessage(infoCode, utfText1,
                            utfText2, utfText3);
                    mTelematicInfoMessage.setRequestType(IpcServiceManagerConstants
                            .MessageDataType.TELEMATIC_AUDIO);
                    enqueMessage(mTelematicInfoMessage);
                } else {
                    mLogUtility.debug(IpcServiceManagerConstants.CAR_MODEL_NOT_SATISFIED);
                }
            } else {
                TelematicInfoMessage mTelematicInfoMessage = new TelematicInfoMessage(infoCode, utfText1,
                        utfText2, utfText3);
                mTelematicInfoMessage.setRequestType(IpcServiceManagerConstants
                        .MessageDataType.TELEMATIC_AUDIO);
                enqueMessage(mTelematicInfoMessage);
            }
        }
    }


    /**
     * @brief Implementation of AIDL interface for Phone related IPC communication.
     * @param infoCode : infoCode contains to Phone status.
     * @param utfText1 : utfText1 contains Phone info 1.
     * @param utfText2 : utfText2 contains Phone info 2.
     * @param utfText3 : utfText3 contains Phone info 3.
     * @throws RemoteException : remote exception.
     */
    @Override
    public void notifyPhoneStatus(int infoCode, String utfText1, String utfText2,
                                  String utfText3) throws RemoteException {

        mLogUtility.debug(IpcServiceManagerConstants.PHONE_NOTIFYING_STATUS_DATA,
                IpcServiceManagerConstants.TAG + infoCode + " " + utfText1 + " "
                        + utfText2 + " " + utfText3);

        TelematicInfoMessage mTelematicInfoMessage = new TelematicInfoMessage(infoCode, utfText1,
                utfText2, utfText3);
        mTelematicInfoMessage.setRequestType(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_PHONE);
        enqueMessage(mTelematicInfoMessage);
    }


    /**
     * @brief This interface received value from PhoneBrowser.
     * @param infoCode : infoCode contains to PhoneBrowser status.
     * @param callList : Contain call list.
     */
    @Override
    public void notifyPhoneBrowsingStatus(int infoCode, List<CallListItem> callList) throws RemoteException {

        if (callList != null) {
            mLogUtility.debug(IpcServiceManagerConstants.PHONE_BROWSING_NOTIFYING_STATUS_DATA,
                    IpcServiceManagerConstants.TAG + infoCode + " " + callList.toString());
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.PHONE_BROWSING_NOTIFYING_STATUS_DATA,
                    IpcServiceManagerConstants.TAG + infoCode + " " + callList);
        }

        if (Util.getInstance().isVehicleBev() || Util.getInstance().isVehicleRenegade()
                || Util.getInstance().isVehicleToroMca() || Util.getInstance().isVehicleDucato()
                || Util.getInstance().isVehicleTipo()
                || Util.getInstance().isVehiclePromaster()) {
            BrowsingTelematicInfoMessage mBrowsingInfoMessage
                    = new BrowsingTelematicInfoMessage(infoCode, callList);
            mBrowsingInfoMessage.setRequestType(IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PHONE_BROWSER);
            enqueMessage(mBrowsingInfoMessage);
        }
    }

    /**
     * @brief This method received value from Phone about phone status.
     * @param phoneStatus : Phone status.
     * @param infoCode : infoCode contains to Phone status.
     * @param utfText : utfText contains Phone info.
     */
    @Override
    public void notifyPhoneStatusInformation(PhoneStatus phoneStatus, int infoCode,
                                             String utfText) throws RemoteException {
        if ((phoneStatus != null) && (Util.getInstance().isVehicleBev()
                || Util.getInstance().isVehicleDucato() || Util.getInstance().isVehicleTipo()
                || Util.getInstance().isVehiclePromaster())) {
            mLogUtility.debug(IpcServiceManagerConstants.PHONE_NOTIFYING_STATUS_DATA,
                    IpcServiceManagerConstants.TAG + infoCode + " Phone status : " + phoneStatus.toString()
                            + " utf string : " + utfText);

            PhoneDetailsMessage mMessage = new PhoneDetailsMessage(phoneStatus, infoCode, utfText);
            mMessage.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS);
            enqueMessage(mMessage);

        } else {
            mLogUtility.debug(IpcServiceManagerConstants.PHONE_STATUS_NOTIFYING_DATA_DISCARDED,
                    "Vehicle is not 500BEV/Ducato/Tipo or phone status is : " + phoneStatus);
        }

    }

    /**
     * @brief This interface received value from Phone about phone status.
     * @param phoneStatus : Phone status.
     * @param infoCode : infoCode contains to Phone status.
     * @param callList : Contain call list.
     */
    @Override
    public void notifyPhoneBrowsingStatusInformation(PhoneStatus phoneStatus, int infoCode,
                                                     List<CallListItem> callList) throws RemoteException {
        if (phoneStatus != null) {
            mLogUtility.debug(IpcServiceManagerConstants.PHONE_BROWSING_NOTIFYING_STATUS_DATA,
                    IpcServiceManagerConstants.TAG + infoCode + "phone status : " + phoneStatus.toString()
                            + "call list : " + callList);

            if (Util.getInstance().isVehicleBev() || Util.getInstance().isVehicleDucato()
                    || Util.getInstance().isVehicleTipo() || Util.getInstance().isVehicleRenegade()
                    || Util.getInstance().isVehicleToroMca()
                    || Util.getInstance().isVehiclePromaster()) {
                PhoneBrowsingDetailsMessage mMessage = new PhoneBrowsingDetailsMessage(phoneStatus,
                        infoCode, callList);
                mMessage.setRequestType(IpcServiceManagerConstants
                        .MessageDataType.TELEMATIC_PHONE_DETAILS_BROWSER);
                enqueMessage(mMessage);
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.PHONE_BROWSING_STATUS_NOTIFYING_DATA_DISCARDED,
                        "Vehicle model is not supported");
            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.PHONE_BROWSING_STATUS_NOTIFYING_DATA_DISCARDED,
                    "notifyPhoneBrowsingStatusInformation () phoneStatus is notified null");
        }
    }

    /**
     * @brief This interface received value from Navigation turn by turn.
     * @param infoCode : Info code of navigation service
     * @param textualInformation : Name of the road/street.
     * @param turnByTurnInformation : Turn by Turn Information.
     */
    @Override
    public void notifyNavigationTurnByTurn(int infoCode, String textualInformation,
                                           TurnByTurnInformation turnByTurnInformation) throws RemoteException {

        if (turnByTurnInformation != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_NOTIFYING_STATUS_DATA, " infocode" + infoCode
                    + " textualInformation : " + textualInformation
                    + " turnByTurnInformation : " + turnByTurnInformation.toString());

            if (turnByTurnInformation.getDistanceText() == null
                    && turnByTurnInformation.getDistance() == 0
                    && turnByTurnInformation.getLastAnnouncement() == 0
                    && turnByTurnInformation.getPictogramId() == 0
                    && turnByTurnInformation.getResolution() == 0
                    && turnByTurnInformation.getTurnComplete() == 0
                    && turnByTurnInformation.getUnit() == 0
                    && infoCode == 1) {
                mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_DATA_DISCARDED,
                        "notifyNavigationTurnByTurn() method turnByTurnInformation Distance is null");
            } else {
                TurnByTurnInfoMessage turnByTurnInfoMessage = new TurnByTurnInfoMessage(infoCode,
                        textualInformation, turnByTurnInformation);
                turnByTurnInfoMessage.setRequestType(IpcServiceManagerConstants
                        .MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN);
                enqueMessage(turnByTurnInfoMessage);
            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_DATA_DISCARDED,
                    "notifyNavigationTurnByTurn() method turnByTurnInformation is null");
        }
    }

    /**
     * @brief This interface received value from Navigation turn by turn.
     * @param laneGuidanceList : List fo laneGuidance info
     */
    @Override
    public void notifyLaneGuidanceInfo(boolean[] laneGuidanceList) throws RemoteException {

        mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_NOTIFYING_STATUS_DATA,
                " Lane Guidance" + laneGuidanceList);
        if (Util.getInstance().isVehicleDuv() || Util.getInstance().isVehicleMx()) {
            LaneGuidanceMessage laneGuidanceMessage = new LaneGuidanceMessage(laneGuidanceList);
            laneGuidanceMessage.setRequestType(IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_LANE_GUIDANCE);
            enqueMessage(laneGuidanceMessage);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_DATA_DISCARDED,
                    "Lane Guidance - unsupported vehicle");
        }
    }

    /**
     * @brief This interface received value from Phone about phone information for vehicle
     *        line G.Cherokee and MX.
     * @param phoneData1 : Phone data.
     * @param phoneData2 : Phone data.
     * @param phoneData3 : Phone data.
     */
    @Override
    public void notifyPhoneInformation(PhoneData phoneData1, PhoneData phoneData2,
                                                   PhoneData phoneData3) throws RemoteException {

        if (phoneData1 != null && phoneData2 != null && phoneData3 != null) {
            mLogUtility.debug(IpcServiceManagerConstants.PHONE_NOTIFYING_INFO_DATA_FOR_CHEROKEE,
                    IpcServiceManagerConstants.TAG + phoneData1.toString() + " "
                            + phoneData2.toString() + " " + phoneData3.toString());
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.PHONE_NOTIFYING_INFO_DATA_FOR_CHEROKEE,
                    IpcServiceManagerConstants.TAG + phoneData1 + " "
                            + phoneData2 + " " + phoneData3);
        }

        PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessage = new PhoneInfoMessageForCherokeeAndMx(phoneData1,
                phoneData2, phoneData3);
        if (Util.getInstance().isVehicleMx() || Util.getInstance().isVehicleDuv()) {
            mPhoneInfoMessage.setRequestType(IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PHONE_FOR_MX);
        } else if (Util.getInstance().isVehicleCherokee() || Util.getInstance().isVehicleDt25()) {
            mPhoneInfoMessage.setRequestType(IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        } else {
            mPhoneInfoMessage.setRequestType(IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PHONE_TYPE2);
        }

        enqueMessage(mPhoneInfoMessage);
    }

    /**
     * @brief This interface received value of meta data information.
     * @param infoCode : infoCode contains to meidia meta data status.
     * @param utfText1 : utfText1 contains media info 1.
     * @param utfText2 : utfText2 contains media info 2.
     * @param utfText3 : utfText3 contains media info 3.
     * @param metaDataInformation : Meta data.
     */
    @Override
    public void notifyMetaDataInformation(int infoCode, String utfText1, String utfText2,
                                          String utfText3, MetaDataInformation metaDataInformation)
            throws RemoteException {

        if ((metaDataInformation != null) && (Util.getInstance().isVehicleBev()
                || Util.getInstance().isVehicleDucato() || Util.getInstance().isVehicleTipo()
                || Util.getInstance().isVehiclePromaster())) {
            mLogUtility.debug(IpcServiceManagerConstants.META_DATA_NOTIFY, " infocode" + infoCode
                    + " utf1, utf2, utf3 : " + utfText1 + " , " + utfText2 + " , " + utfText3
                    + " metadata : " + metaDataInformation.toString());

            MetaDataInfoMessage metaDataInfoMessage = new MetaDataInfoMessage(infoCode,
                    metaDataInformation, utfText1, utfText2, utfText3);
            metaDataInfoMessage.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA);

            enqueMessage(metaDataInfoMessage);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_META_DATA_DISCARDED,
                    "notifyMetaDataInformation() method metaDataInformation is null");
        }
    }

    /**
     * @brief This interface received value of meta data information.
     * @param metaDataInformation : Meta data.
     */
    @Override
    public void notifyCurrentTimeMetaData(MetaDataInformation metaDataInformation)
            throws RemoteException {
        if ((metaDataInformation != null) && (Util.getInstance().isVehicleBev()
                || Util.getInstance().isVehicleDucato() || Util.getInstance().isVehicleTipo()
                || Util.getInstance().isVehiclePromaster())) {
            mLogUtility.debug(IpcServiceManagerConstants.META_DATA_NOTIFY,
                    "Current time : " + metaDataInformation.toString());

            MetaDataInfoMessage metaDataInfoMessage = new MetaDataInfoMessage(
                    IpcServiceManagerConstants.INVALID_INT_VALUE, metaDataInformation, null,
                    null, null);
            metaDataInfoMessage.setRequestType(IpcServiceManagerConstants.MessageDataType
                    .TELEMATIC_CURR_TIME_META_DATA);

            enqueMessage(metaDataInfoMessage);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_META_DATA_DISCARDED,
                    "notifyCurrentTimeMetaData() method metaDataInformation is null "
                            + "or unsupported vehicle model");
        }
    }

    /**
     * @brief This interface receive value of trafficAnnouncement meta data information.
     * @param metaDataInformation : Meta data.
     */
    @Override
    public void notifyTrafficAnnouncementMetaData(MetaDataInformation metaDataInformation)
            throws RemoteException {
        if (metaDataInformation != null) {
            mLogUtility.debug(IpcServiceManagerConstants.META_DATA_TAFFIC_ANNOUNCEMENT_NOTIFY,
                    " Traffic Announcement : " + metaDataInformation.toString());

            MetaDataInfoMessage metaDataInfoMessage = new MetaDataInfoMessage(
                    IpcServiceManagerConstants.INVALID_INT_VALUE, metaDataInformation, null,
                    null, null);
            metaDataInfoMessage.setRequestType(IpcServiceManagerConstants.MessageDataType
                    .TELEMATIC_TRAFFIC_ANNOUNCEMENT_META_DATA);

            enqueMessage(metaDataInfoMessage);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_META_DATA_DISCARDED,
                    "notifyTrafficAnnouncementMetaData() method metaDataInformation is null");
        }
    }

    /**
     * @brief This interface receive value of phone popup setting.
     * @param phonePopupSetting : Value of phone popup setting whether it is Active or Not_Active.
     */
    @Override
    public void notifyPhonePopupSetting(int phonePopupSetting) throws RemoteException {
        mLogUtility.debug(IpcServiceManagerConstants.NOTIFYING_PHONE_POPUP_SETTING,
                " Phone Popup setting : " + phonePopupSetting);

        if (Util.getInstance().isPhonePopUpSettingSupported()) {
            PhonePopupSettingMessage infoMessage = new PhonePopupSettingMessage(phonePopupSetting);
            infoMessage.setRequestType(IpcServiceManagerConstants.MessageDataType
                    .TELEMATIC_PHONE_POPUP_SETTING);

            enqueMessage(infoMessage);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.NOTIFYING_PHONE_POPUP_SETTING,
                    "not supported vehicle model...");

        }

    }

    /**
     * @brief This interface received subscriber.
     * @param listener : Listner data.
     */
    @Override
    public void subscribePhoneDisplay(IIpcDisplayListener listener) throws RemoteException {

        mLogUtility.debug(IpcServiceManagerConstants.SUBSCRIBE_STATUS_LISTENER,
                "Adding listener" + listener);
        PhoneDisplayManager.getInstance().subscribeListener(listener);
    }

    /**
     * @brief This interface received unSubscriber.
     * @param listener : Listner data.
     */
    @Override
    public void unSubscribePhoneDisplay(IIpcDisplayListener listener) throws RemoteException {
        mLogUtility.debug(IpcServiceManagerConstants.UNSUBSCRIBE_STATUS_LISTENER,
                "Removing listener" + listener);
        PhoneDisplayManager.getInstance().removeListener(listener);
    }

    /**
     * @brief This method provides listener for telematic request.
     * @return IipcManagerTelematicRequestInterface : Listener for telematic request.
     */
    @Override
    public IipcManagerTelematicRequestInterface getBinderForTelematicRequest()
            throws RemoteException {
        return mTelematicRequestListener;
    }

    /**
     * @brief Method to enqueue request
     * @param requestData : Request received from App Services
     */
    private void enqueMessage(IpcRequestData requestData) {
        Bundle bundle = new Bundle();
        bundle.putSerializable(IpcServiceManagerConstants.HANDLER_REQUEST, requestData);
        Message msg = new Message();
        msg.setData(bundle);
        if (mRequestHandler != null) {
            mRequestHandler.sendMessage(msg);
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.IPC_MANAGER_BINDER_HANDLER_NULL);
        }
    }

    /**
     * @brief This Class provides implementation details of CompassModelHandler class.
     */
    private class RequestHandler extends Handler {
        /**
         * @brief Default constructur
         * @param mainLooper : main looper
         */
        public RequestHandler(Looper mainLooper) {
            super(mainLooper);
        }

        /**
         * @brief Message handler method
         * @param msg : Message from handler
         */
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            IpcRequestData request = (IpcRequestData) bundle.get(IpcServiceManagerConstants.HANDLER_REQUEST);
            RequestQueueManager.getInstance().enqueueRequest(request);
        }
    }
}
