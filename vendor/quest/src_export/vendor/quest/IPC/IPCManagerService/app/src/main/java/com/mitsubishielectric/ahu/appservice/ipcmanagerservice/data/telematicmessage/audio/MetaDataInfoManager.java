/**
 * @file      MetaDataInfoManager.java
 * @brief     MetaDataInfoManager contains functionality to communicate
 *            between IpcManagerService service and other applications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicMessageRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicRequestProvider;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstantsFor500Bev;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @breif This class format meta data info request object for V-CPU.
 */
public class MetaDataInfoManager extends RequestManager {

    /**
     * Instance of MetaDataInfoManager
     */
    private static MetaDataInfoManager sMetaDataInfoManager;

    /**
     * Variable to store current info code.
     */
    private int mCurrentInfoCode = IpcServiceManagerConstants.INVALID_INT_VALUE;

    /**
     * Vaiable to store source change
     */
    private AbstractCommand mSourceChange = null;

    /**
     * Vaiable to store Last received TrafficAnnouncement
     */
    private int mLastRecTrafficAnnouncement = IpcServiceManagerConstants.DEFAULT_INT_VALUE;

    /**
     * Vaiable to store Last received Metadata
     */
    private MetaDataInfoMessage mLastRecMetadata;

    /**
     * Vaiable to store Processing Metadata
     */
    private AbstractCommand mProcessingMetaData;

    /**
     * Variable to store list of requests
     */
    private ArrayList<AbstractCommand> mRequestList = new ArrayList<>();

    /**
     * Default constructor
     */
    private MetaDataInfoManager() {
        entryLog();
        mLastRecMetadata = new MetaDataInfoMessage();
        exitLog();
    }

    /**
     * @brief get instance of PhoneInfoManagerForMx
     * @return Instance of PhoneInfoManagerForMx
     */
    public static synchronized MetaDataInfoManager getInstance() {
        if (sMetaDataInfoManager == null) {
            sMetaDataInfoManager = new MetaDataInfoManager();
        }
        return sMetaDataInfoManager;
    }

    /**
     * @brief Method to format the message to required V-CPU message.
     * @param message : Contains Telematic request object.
     * @return AbstractCommand for V-CPU
     */
    public AbstractCommand prepareMetaDataRequest(IpcRequestData message) {
        entryLog();
        exitLog();
        return prepareRequest(message);
    }

    /**
     * @brief Method to format the request to required V-CPU message.
     * @param message : Contains Telematic request object.
     * @return AbstractCommand for V-CPU
     */
    private AbstractCommand prepareRequest(IpcRequestData message) {
        entryLog();

        MetaDataInfoMessage mMetaDataInfo = (MetaDataInfoMessage) message;

        if (mCurrentInfoCode != IpcServiceManagerConstants.INVALID_INT_VALUE
                && mCurrentInfoCode != mMetaDataInfo.getInfoCode()) {
            if ((isSupportedDisplayTypeForTipo()) || (!Util.getInstance().isVehicleTipo())) {
                setSourceChange(prepareSourceChangeMetaDataRequest());
            } else {
                TraceLog.log("Condition did not match for source change");
            }
        }

        mCurrentInfoCode = mMetaDataInfo.getInfoCode();

        prepareRequestList(mMetaDataInfo);

        exitLog();
        return getMetaDataRequest();
    }

    /**
     * @brief Method to check if display type support meta data or not
     * @return boolean value.
     */
    public boolean isSupportedDisplayTypeForDucatoAndTipo() {
        return (Util.getInstance().isVehicleDucato() || Util.getInstance().isVehicleTipo()
                || Util.getInstance().isVehiclePromaster())
                && (getClusterDisplayTypeValue() == IpcServiceManagerConstants.ClusterDisplayType
                .TFT_COLOR_DISPLAY);
    }

    /**
     * @brief Method to check if display type support meta data or not
     * @return boolean value.
     */
    public boolean isSupportedDisplayTypeForTipo() {
        return (Util.getInstance().isVehicleTipo())
                && (getClusterDisplayTypeValue() == IpcServiceManagerConstants.ClusterDisplayType
                .TFT_COLOR_DISPLAY);
    }

    /**
     * @brief Method to check if Audio source has been changed.
     * @return Abstract command to be sent to VCPU.
     */
    public AbstractCommand getSourceChange() {
        return mSourceChange;
    }

    /**
     * @brief Method to set audio source change
     * @param sourceChangeObject : Contains source change request object.
     */
    public void setSourceChange(AbstractCommand sourceChangeObject) {
        this.mSourceChange = sourceChangeObject;
    }

    /**
     * @brief Method to get request from request list.
     * @return Abstract command to be sent to V-CPU
     */
    public AbstractCommand getMetaDataRequest() {
        entryLog();
        AbstractCommand request = null;
        if (mRequestList != null && (!mRequestList.isEmpty())) {
            mLogUtility.debug(IpcServiceManagerConstants.META_DATA_REQUEST_LIST_SIZE,
                    "Request list size" + mRequestList.size());
            request = mRequestList.remove(0);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.META_DATA_REQUEST_LIST_SIZE,
                    "Request list is empty");
        }
        exitLog();
        return request;
    }

    /**
     * @brief Method to format the request to required V-CPU message.
     * @param metaDataInfo : message Contains Telematic request object.
     */
    private void prepareRequestList(MetaDataInfoMessage metaDataInfo) {
        int infoCode = metaDataInfo.getInfoCode();
        Byte actualInfo = null;

        try {
            actualInfo = Util.getInstance().getActualInfoCode(infoCode, metaDataInfo.getRequestType());
            mLogUtility.debug(IpcServiceManagerConstants.META_DATA_MANAGER_INFO_CODE,
                    "infoCode :" + infoCode + " actual infoCode :" + actualInfo);
        } catch (DataInitializationError dataInitializationError) {
            TraceLog.exceptionLog("Actual info code not found", dataInitializationError);
        }

        if ((isSupportedDisplayTypeForTipo())
                || (!Util.getInstance().isVehicleTipo())) {
            switch (infoCode) {
                case IpcManagerConstants.MediaInfoCode.FM:
                    prepareFmRequestList(actualInfo, metaDataInfo);
                    break;
                case IpcManagerConstants.MediaInfoCode.DAB:
                    prepareDabRequestList(actualInfo, metaDataInfo);
                    break;
                default:
                    prepareOtherRequestList(actualInfo, metaDataInfo);
                    break;
            }
        } else {
            preparRequestListForOtherDisplayType(actualInfo, metaDataInfo);
        }
    }

    /**
     * @brief Method to format the request to required V-CPU message.
     * @param actualInfo : Actual info code.
     * @param metaDataInfo : message Contains Meta data request object.
     */
    private void preparRequestListForOtherDisplayType(Byte actualInfo,
                                                      MetaDataInfoMessage metaDataInfo) {
        entryLog();
        int infoCode = metaDataInfo.getInfoCode();
        AbstractCommand request;
        switch (infoCode) {
            case IpcManagerConstants.MediaInfoCode.USB1 :
            case IpcManagerConstants.MediaInfoCode.USB2 :
            case IpcManagerConstants.MediaInfoCode.BLUETOOTH :
                request = getTelematicRequest(actualInfo, metaDataInfo.getUtfText3(), null, null);
                break;
            case IpcManagerConstants.MediaInfoCode.ANDROID_AUTO :
            case IpcManagerConstants.MediaInfoCode.CAR_PLAY :
                request = getTelematicRequest(actualInfo, metaDataInfo.getUtfText1(), null, null);
                break;
            case IpcManagerConstants.MediaInfoCode.AUX :
                request = getTelematicRequest(actualInfo, null, null, null);
                break;
            case IpcManagerConstants.MediaInfoCode.APPS :
                request = null;
                break;
            default :
                request = getTelematicRequest(actualInfo, metaDataInfo.getUtfText1(),
                        metaDataInfo.getUtfText2(), metaDataInfo.getUtfText3());
                break;
        }
        mRequestList.add(request);
        exitLog();
    }

    /**
     * @param actualInfo   : Actual info code.
     * @param metaDataInfo : message Contains Meta data request object.
     * @brief Method to format the request of FM data required for V-CPU message.
     */
    private void prepareFmRequestList(Byte actualInfo, MetaDataInfoMessage metaDataInfo) {
        entryLog();
        if (metaDataInfo.getRadioTextList() != null && (!metaDataInfo.getRadioTextList().isEmpty())) {
            mLogUtility.debug(IpcServiceManagerConstants.META_DATA_PREPARE_FM_REQ,
                    "RadioText list size : " + metaDataInfo.getRadioTextList().size());
            for (int index = 0; index < metaDataInfo.getRadioTextList().size(); index++) {
                AbstractCommand request = getAbstractCommandForRadioOrDlsText(metaDataInfo,
                        IpcManagerConstantsFor500Bev.Dls.NO_INFO,
                        metaDataInfo.getRadioTextList().get(index).getRadioOrDlsType(), mLastRecTrafficAnnouncement);
                mRequestList.add(request);

                request = getTelematicRequest(actualInfo, metaDataInfo.getRadioTextList().get(index)
                        .getRadioOrDlsText(), null, null);
                mRequestList.add(request);

                mLogUtility.debug(IpcServiceManagerConstants.META_DATA_RADIO_OR_DLS_TEXT,
                        "RadioText type : "
                                + metaDataInfo.getRadioTextList().get(index).getRadioOrDlsType()
                                + "RadioText text : " + metaDataInfo.getRadioTextList().get(index).getRadioOrDlsText());
            }

            if (!Util.getInstance().isVehicleDucato() && !Util.getInstance().isVehiclePromaster()) {

                mLogUtility.debug(IpcServiceManagerConstants.META_DATA_RADIO_OR_DLS_TEXT,
                        "FmRequest List: not Ducato ");

                AbstractCommand request = getAbstractCommandForRadioOrDlsText(metaDataInfo,
                        IpcManagerConstantsFor500Bev.Dls.NO_INFO,
                        IpcManagerConstantsFor500Bev.RadioText.NO_INFO, mLastRecTrafficAnnouncement);

                mRequestList.add(request);

            } else {
                mLogUtility.debug(IpcServiceManagerConstants.META_DATA_RADIO_OR_DLS_TEXT,
                        "FmRequest List No_info not send");
            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.META_DATA_PREPARE_FM_REQ,
                    "RadioText list size is Zero");
            prepareOtherRequestList(actualInfo, metaDataInfo);

        }
        exitLog();
    }

    /**
     * @param actualInfo   : Actual info code.
     * @param metaDataInfo : message Contains Telematic request object.
     * @brief Method to format the request of FM data required for V-CPU message.
     */
    private void prepareDabRequestList(Byte actualInfo, MetaDataInfoMessage metaDataInfo) {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.META_DATA_PREPARE_DAB_REQ);
        prepareOtherRequestList(actualInfo, metaDataInfo);
        AbstractCommand request;

        if (metaDataInfo.getDlsList() != null && (!metaDataInfo.getDlsList().isEmpty())) {
            mLogUtility.debug(IpcServiceManagerConstants.META_DATA_PREPARE_DAB_REQ_SIZE,
                    "Dls list size : " + metaDataInfo.getDlsList().size());
            for (int index = 0; index < metaDataInfo.getDlsList().size(); index++) {
                request = getAbstractCommandForRadioOrDlsText(metaDataInfo,
                        metaDataInfo.getDlsList().get(index).getRadioOrDlsType(),
                        IpcManagerConstantsFor500Bev.RadioText.NO_INFO, mLastRecTrafficAnnouncement);
                mRequestList.add(request);

                request = getTelematicRequest(actualInfo, metaDataInfo.getDlsList().get(index)
                        .getRadioOrDlsText(), null, null);
                mRequestList.add(request);

                mLogUtility.debug(IpcServiceManagerConstants.META_DATA_RADIO_OR_DLS_TEXT, "Dls "
                        + "type : " + metaDataInfo.getDlsList().get(index).getRadioOrDlsType()
                        + "Dls text : " + metaDataInfo.getDlsList().get(index).getRadioOrDlsText());
            }

            if (!Util.getInstance().isVehicleDucato() && !Util.getInstance().isVehiclePromaster()) {

                mLogUtility.debug(IpcServiceManagerConstants.META_DATA_RADIO_OR_DLS_TEXT,
                        "DabRequest List: not Ducato ");

                request = getAbstractCommandForRadioOrDlsText(metaDataInfo,
                        IpcManagerConstantsFor500Bev.Dls.NO_INFO,
                        IpcManagerConstantsFor500Bev.RadioText.NO_INFO, mLastRecTrafficAnnouncement);

                mRequestList.add(request);

            } else {
                mLogUtility.debug(IpcServiceManagerConstants.META_DATA_RADIO_OR_DLS_TEXT,
                        "DabRequest List No_info not send");
            }
        }
        exitLog();
    }

    /**
     * @brief Method to format the request of other data required for V-CPU message.
     * @param actualInfo : Actual info code.
     * @param metaDataInfo : message Contains Meta data request object.
     */
    private void prepareOtherRequestList(Byte actualInfo, MetaDataInfoMessage metaDataInfo) {
        mLogUtility.debug(IpcServiceManagerConstants.META_DATA_PREPARE_OTHER_REQ);

        AbstractCommand request = getAbstractCommandForRadioOrDlsText(metaDataInfo,
                IpcManagerConstantsFor500Bev.Dls.NO_INFO,
                IpcManagerConstantsFor500Bev.RadioText.NO_INFO, mLastRecTrafficAnnouncement);
        mRequestList.add(request);

        request = getTelematicRequest(actualInfo, metaDataInfo.getUtfText1(),
                metaDataInfo.getUtfText2(), metaDataInfo.getUtfText3());
        mRequestList.add(request);
    }

    /**
     * @brief Method to format the meta data request with all zero values.
     * @return AbstractCommand for V-CPU.
     */
    public AbstractCommand prepareSourceChangeMetaDataRequest() {
        entryLog();
        MetaDataInfoMessage metaDataInfo = new MetaDataInfoMessage();
        AbstractCommand request = getAbstractCommandForRadioOrDlsText(metaDataInfo,
                IpcManagerConstantsFor500Bev.Dls.NO_INFO,
                IpcManagerConstantsFor500Bev.RadioText.NO_INFO,
                IpcManagerConstantsFor500Bev.TrafficAnnouncement.NO_INFO);
        exitLog();
        return request;
    }

    /**
     * @brief Method to format the request of Meta-data of FM data required for V-CPU message.
     * @param metaDataInfo : message Contains Telematic request object.
     * @param dlsText : DLS text.
     * @param radioText : Radio text.
     * @return AbstractCommand for V-CPU.
     */
    public AbstractCommand getAbstractCommandForRadioOrDlsText(MetaDataInfoMessage metaDataInfo,
                                                                int dlsText, int radioText, int trafficAnnouncement) {
        entryLog();
        exitLog();
        return TelematicRequestProvider.Builder.getMetaDataRequestBuilder()
                                    .setCurrentTimeMin(metaDataInfo.getCurrentTimeMin())
                                    .setCurrentTimeSec(metaDataInfo.getCurrentTimeSec())
                                    .setDls(dlsText)
                                    .setPresetNumber(metaDataInfo.getPresetNumber())
                                    .setPreset(metaDataInfo.getPreset())
                                    .setProgressBarPerc(metaDataInfo.getProgressBarPerc())
                                    .setPty(metaDataInfo.getPty())
                                    .setRadioText(radioText)
                                    .setTotalDurMin(metaDataInfo.getTotalDurMin())
                                    .setTotalDurSec(metaDataInfo.getTotalDurSec())
                                    .setTrafficAnnouncement(trafficAnnouncement)
                                    .build();
    }

    /**
     * @brief Method to format the request of Telematic info for V-CPU message.
     * @param actualInfo : ACtual info code.
     * @param utf1 : First string message.
     * @param utf2 : Second string message.
     * @param utf3 : Third string message.
     * @return AbstractCommand for V-CPU
     */
    private TelematicMessageRequest getTelematicRequest(Byte actualInfo, String utf1, String utf2,
                                                        String utf3) {
        return TelematicRequestProvider.Builder.getTelematicBuilder()
                .setInfoCode(actualInfo)
                .setmFirstMessage(utf1)
                .setmSecondMessage(utf2)
                .setmThirdMessage(utf3)
                .build();
    }

    /**
     * @brief Method called when vehicle config binder received.
     */
    @Override
    public void vehicleConfigServiceBinderReceived() {
        entryLog();
        exitLog();
    }

    /**
     * @brief Method to reset request list
     */
    public void resetRequestList() {
        mRequestList = new ArrayList<>();
    }


    /**
     * @brief Method to get last received TrafficAnnouncement
     * @return TrafficAnnouncement value
     */
    public int getLastRecTrafficAnnouncement() {
        return mLastRecTrafficAnnouncement;
    }

    /**
     * @brief Method to set last received TrafficAnnouncement
     * @param lastRecTrafficAnnouncement TrafficAnnouncement value
     */
    public void setLastRecTrafficAnnouncement(int lastRecTrafficAnnouncement) {
        this.mLastRecTrafficAnnouncement = lastRecTrafficAnnouncement;
    }

    /**
     * @brief Method to get last received Metadata
     * @return MetaDataInfoMessage object
     */
    public MetaDataInfoMessage getLastRecMetadata() {
        return mLastRecMetadata;
    }

    /**
     * @brief Method to set last received MetaData
     * @param lastRecMetadata MetaDataInfoMessage object
     */
    public void setLastRecMetadata(MetaDataInfoMessage lastRecMetadata) {
        this.mLastRecMetadata = lastRecMetadata;
    }

    /**
     * @brief Method to get Meta Data request object.
     * @return mProcessingMetaData : AbstractCommand object.
     */
    public AbstractCommand getProcessingMetaData() {
        return mProcessingMetaData;
    }

    /**
     * @brief Method to fill the data.
     * @param processingMetaData : processingMetaData data.
     */
    public void setProcessingMetaData(AbstractCommand processingMetaData) {
        this.mProcessingMetaData = processingMetaData;
    }
}
