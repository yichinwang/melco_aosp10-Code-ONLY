/**
 * @file       EngModeDetailModel.java
 * @brief      EngModeDetailModel This class provides data to EngModeDetailsFragment.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.READ_FROM_FILE_IO_EXCEPTION;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.WRITE_TO_FILE_IO_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.StatFs;
import android.util.Log;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.components.IEngModePropertyObserver;
import com.mitsubishielectric.ahu.app.engmode.common.components.UsbBroadcastManager;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeDataSource;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
import com.mitsubishielectric.ahu.app.engmode.data.fotasettingmanager.FotaSettingManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.logdog.LogDogServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.siriusxm.SiriusxmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.external.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.List;

/**
 * @brief EngModeDetailModel class provides data to EngModeDetailsFragment.
 */
public class EngModeDetailModel implements IEngModePropertyObserver,
        IEngModeDetailModel {

    /**
     * Instance variable for EngModeInterfaceManager.
     */
    private EngModeInterfaceManager mEngModeInterfaceManager
            = EngModeInterfaceManager.getInstance();

    private UsbBroadcastManager mUsbBroadcastManager = new UsbBroadcastManager();

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;
    /**
     * Instance of EngMode property pool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Variable to hold context of FragmentActivity.
     */
    private FragmentActivity mContext;

    /**
     * Instance of EngineeringProperty denoting EngMode View.
     */
    private EngModeProperty mEngModeView;

    /**
     * Instance of EngineeringProperty denoting EngMode ID.
     */
    private EngModeProperty mEngModeId;

    /**
     * Instance of EngineeringProperty denoting Changed EngMode ID.
     */
    private EngModeProperty mChangedEngModeId;

    /**
     * Instance of EngMode Container Model notify interface.
     */
    private IEngModeDetailModelNotify mEngModeDetailPresenter;

    /**
     * Instance of EngModeDataStub.
     */
    private EngModeDataSource mEngModeDataStub;

    /**
     * Handler instance for climate front model
     */
    private EngModeDetailModelHandler mDetailModelHandler;


    /**
     * Instance of File.
     */
    private File mFile;

    /**
     * Variable to hold usb folder
     */
    private String mUsbFolder = "";

    /**
     * Instance of Handler.
     */
    private final Handler mHandler = new Handler(Looper.getMainLooper());


    private int mNextWriteStatus = 0;

    private boolean mUsbDetachedStatus = false;


    /**
     * Variable to hold Runnable instance
     */
    private final Runnable mTimerToWait = new Runnable() {
        @Override
        public void run() {
            mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_WAIT_TIMER_STATUS, mNextWriteStatus);
            switch (mNextWriteStatus) {
                case EngModeHmiConstants.WriteStatus.WRITE_USER_PROFILE:
                    if (!mUsbDetachedStatus) {
                        createFileForUserSettingsData();
                    }
                    break;
                case EngModeHmiConstants.WriteStatus.WRITE_USER_SETTING:
                    if (!mUsbDetachedStatus) {
                        unregisterUsbreceiver();
                        mEngModeDetailPresenter.dismissDialog();
                        mEngModeDetailPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                                + EngModeHmiConstants.ENGMODE_DOWNLOAD_COMPLETED);
                    }
                    break;
                case EngModeHmiConstants.WriteStatus.WRITE_USER_PROXY:
                    if (!mUsbDetachedStatus) {
                        unregisterUsbreceiver();
                        mEngModeDetailPresenter.dismissDialog();
                        mEngModeDetailPresenter.displayToast(EngModeHmiConstants.PROXI
                                + EngModeHmiConstants.ENGMODE_DOWNLOAD_COMPLETED);
                    }
                    break;

                case EngModeHmiConstants.WriteStatus.WRITE_ENGMODESETTINGS:
                    if (!mUsbDetachedStatus) {
                        unregisterUsbreceiver();
                        mEngModeDetailPresenter.dismissDialog();
                        mEngModeDetailPresenter.displayToast(EngModeHmiConstants.ENGMODESETTINGS
                                + EngModeHmiConstants.ENGMODE_DOWNLOAD_COMPLETED);
                    }
                    break;

                case EngModeHmiConstants.WriteStatus.WRITE_DEVLOG:
                    if (!mUsbDetachedStatus) {
                        unregisterUsbreceiver();
                        mEngModeDetailPresenter.dismissDialog();
                        mEngModeDetailPresenter.displayToast(EngModeHmiConstants.DEVLOG
                                + EngModeHmiConstants.ENGMODE_DOWNLOAD_COMPLETED);
                    }
                    break;
                default:
                    break;
            }
        }
    };


    /**
     * @brief Listener class for notifying aidl broadcast from infotainment service.
               This will notify screen off / on notifications.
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
            entryLog();

            mLogerInstance.info(EngModeLogIds.EXT_INPUT_LISTENER_AVAILABILITY_CHANGE, action);
            if (eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                if (action) {
                    ExternalInputKeyServiceInterfaceManager.getInstance().subscribeExternalKeyPress();
                } else {
                    ExternalInputKeyServiceInterfaceManager.getInstance().unSubscribeExternalKeyPress();
                }
            } else {
                mLogerInstance.warn(EngModeLogIds.EXT_INPUT_KEY_HANDLER_NULL);
            }
            exitLog();
        }
    };


    /**
     * @brief Constructor of EngModeDetailModel class.
     */
    public EngModeDetailModel() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModePropertyPool = EngModePropertyPool.getInstance();
        mEngModeDataStub = EngModeDataSource.getInstance();
        EngModeInterfaceManager.getInstance().addMainDetailNotifyListener(EngModeDetailModel.this);
        DeviceMirrorInterfaceManager.getInstance().addMainDetailNotifyListener(EngModeDetailModel.this);
        mUsbBroadcastManager.addMainDetailNotifyListener(EngModeDetailModel.this);
        //Get all observable properties for EngMode front
        if (mEngModePropertyPool != null) {
            mEngModeView = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_VIEW);

            mEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_ID);
            mChangedEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_CHANGED_ID);
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_ENGMODE_PROPERTYPOOL_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_DETAIL_MODEL_REGISTER_OBSERVER);
        mChangedEngModeId.registerObserver(this);
        ExternalInputKeyServiceInterfaceManager.getInstance().subscribeExternalKeyPress();
        IsmManager.getInstance().subscribeScreenOff(mAvailabilityChangeListener);
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_DETAIL_MODEL_UNREGISTER_OBSERVER);
        mChangedEngModeId.unRegisterObserver(this);
        ExternalInputKeyServiceInterfaceManager.getInstance().unSubscribeExternalKeyPress();
        IsmManager.getInstance().unSubscribeScreenOff(mAvailabilityChangeListener);
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : object of IEngModeDetailModelNotify.
     */
    public void addPresenterListener(IEngModeDetailModelNotify presenterListener) {
        if (presenterListener != null) {
            mEngModeDetailPresenter = presenterListener;
            mDetailModelHandler = new EngModeDetailModelHandler(presenterListener);
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_PRESENTER_LISTENER_NULL);
        }
    }

    /**
     * @brief Method to get EngMode detail list.
     * @param propertyId : EngMode Property Id
     * @param context : Context of FragmentActivity
     * @return ArrayList of EngModeListItem : ArrayList.
     */
    @Override
    public List<EngModeListItem> getEngModeDetailList(int propertyId,
                                                           FragmentActivity context) {
        this.mContext = context;
        List<EngModeListItem> engModeListItems = mEngModeDataStub.getEngModeDetailList(propertyId, mContext);
        mEngModePropertyPool.setEngModeDetailList(engModeListItems);
        return engModeListItems;
    }

    /**
     * @brief Method to get active EngMode Id.
     * @return int: EngMode Id.
     */
    @Override
    public int getActiveEngModeDetailId() {
        return mEngModeId.getPropertyData();
    }

    /**
     * @brief Method to change EngMode view.
     * @param engModeview : View ID.
     */
    @Override
    public void updateEngModeView(int engModeview) {
        TraceLog.entryLog();
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_UPDATE_VIEW, engModeview);
        if (engModeview >= 0) {
            mEngModeView.setPropertyData(engModeview);
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_UPDATE_ENGMODE_INDEX_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set engMode Toggle Button Status.
     * @param propertyId  int : property id.
     * @param checkedStatus  int : property Value.
     */
    @Override
    public void setEngModeToggleStatus(int propertyId, boolean checkedStatus) {
        TraceLog.entryLog();
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_SET_TOGGLE_STATE_KIND, propertyId);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_SET_TOGGLE_STATE_VALUE, checkedStatus);
        if (propertyId >= 0) {
            mLogerInstance.info(EngModeLogIds.ENG_MODE_CHECK_STATUS, checkedStatus);
            mEngModeDataStub.setEngModeToggleStatus(propertyId, checkedStatus);
        } else {
            mLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_DETAIL_MODEL_SET_ENGMODE_TOGGLE_UPDATE_PROPERTYID_PROPERTYVALUE_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set selected theme Status.
     * @param activeEngModeDetailId  int : property Id.
     * @param propertyValue  int : property id.
     */
    public void setEngModeThemesStatus(int activeEngModeDetailId, int propertyValue) {
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_THEME_SET, propertyValue);
        mEngModeDataStub.setEngModeThemesStatus(propertyValue);
    }


    @Override
    public void setEngModeRadioGroupData(int propertyId, int isEnable) throws RemoteException {
        TraceLog.entryLog();
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_SET_RADIO_GR_DATA,
                new Integer[]{propertyId, isEnable});
        if (propertyId >= 0) {
            if (propertyId == EngModeHmiConstants.EngModeMainList.USB_CONTROLLER_OPTIONS) {
                mEngModeDataStub.setEngModeRadioGroupStatus(propertyId, isEnable);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_DETAIL_MODEL_GET_ENGMODE_RADIOGROUP_UPDATE_PROPERTYID_PROPERTYVALUE_INVALID);
        }
        TraceLog.exitLog();
    }

    @Override
    public void sendHuResetCommand(int propertyId) {
        mEngModeInterfaceManager.setStatus(propertyId, 0);
    }

    @Override
    public void sendIvsmResetSiriusxm() {
        SiriusxmServiceInterfaceManager.getInstance().sendIvsmResetRequest(EngModeDetailModel.this);
    }

    @Override
    public void sendBaselineResetSiriusxm() {
        SiriusxmServiceInterfaceManager.getInstance().sendBaselineResetRequest(EngModeDetailModel.this);
    }

    @Override
    public void notifyBaselineResetComplete(boolean status) {
        mEngModeDetailPresenter.notifyBaselineResetComplete(status);
    }

    @Override
    public void notifyResetIvsm(boolean status) {
        mEngModeDetailPresenter.notifyResetIvsm(status);
    }

    /**
     * @brief Method to notify EngMode property change.
     * @param propertyType : EngMode property type.
     * @param data : EngMode property value.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        TraceLog.entryLog();
        if (propertyType == mChangedEngModeId.getPropertyType()) {
            if (mDetailModelHandler != null) {
                Bundle bundle = new Bundle();
                bundle.putInt("Data", data);
                Message msg = new Message();
                msg.setData(bundle);
                mDetailModelHandler.sendMessage(msg);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_PROPERTYID_DONOT_MATCH);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set EngMode Data.
     * @param propertyId : Property ID.
     */
    public void setEngModeData(int propertyId) {
        if (propertyId > 0) {
            mEngModeId.setPropertyData(propertyId);
        } else {
            String param = "property id is invalid : " + propertyId;
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_HMI_NULL,  param);
        }
    }

    /**
     * @brief Method to get Active view Id.
     * @return  int : Property Id.
     */
    public int getActiveViewId() {
        return mEngModeView.getPropertyData();
    }

    /**
     * @brief Interface to send dtc cmd.
     */
    public void sendDevlogCmd() {
        if (!isValidFolderFound()) {
            mLogerInstance.debug(EngModeLogIds.ENG_MODE_DEVLOG_FOLDER_NOT_FOUND);
            unregisterUsbreceiver();
            if (mEngModeDetailPresenter != null) {
                mEngModeDetailPresenter.dismissDialog();
                mEngModeDetailPresenter.displayToast(EngModeHmiConstants.DEVLOG
                        + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
            }
            return;
        }

        TraceLog.entryLog();
        boolean isFileCreated = createFile(EngModeHmiConstants.MOUNT_FOLDER + mUsbFolder
                + File.separator + EngModeHmiConstants.FILE_DOWNLOAD_DEVLOG);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_DEVLOG_FILE_CR_STATUS, isFileCreated);
        if (isFileCreated) {
            new Handler().postDelayed(() -> mEngModeInterfaceManager
                    .setStatus(EngModeServiceInterfaceConstants
                    .EngModeKindId.DTC_DATA_REQUEST, 0), EngModeHmiConstants.USB_FILE_WRITE_TIME);
        } else {
            if (mEngModeDetailPresenter != null) {
                unregisterUsbreceiver();
                mEngModeDetailPresenter.dismissDialog();
                mEngModeDetailPresenter.displayToast(EngModeHmiConstants.DEVLOG
                        + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED + "File not created");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Data received.
     * @param kind  : int propertyId
     * @param value : int value of Property
     */
    public void notifyDtcData(int kind, String value) {
        TraceLog.entryLog();
        int lDataCount = 0;
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_NOTIFY_DTC_DATA_KIND, kind);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_NOTIFY_DTC_DATA_VALUE, value);
        if (kind == EngModeServiceInterfaceConstants.EngModeKindId.DTC_DATA_RECEIVE) {
            if (!mUsbDetachedStatus) {
                String formattingData = formattingDtcData(value);
                boolean appendRes = appendData(formattingData);
                if (appendRes) {
                    mEngModeInterfaceManager.setStatus(EngModeServiceInterfaceConstants
                            .EngModeKindId.DTC_DATA_REQUEST_NEXT_DATA, 0);
                } else {
                    unregisterUsbreceiver();
                    mEngModeDetailPresenter.dismissDialog();
                    mEngModeDetailPresenter.displayToast(EngModeHmiConstants.DEVLOG
                            + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                }
            }
        } else if (kind == EngModeServiceInterfaceConstants.EngModeKindId.DTC_DATA_END) {
            if (!mUsbDetachedStatus) {
                String formattingData = formattingDtcData(value);
                boolean appendRes = appendData(formattingData);
                if (appendRes) {
                    mNextWriteStatus = EngModeHmiConstants.WriteStatus.WRITE_DEVLOG;
                    mHandler.removeCallbacks(mTimerToWait);
                    mHandler.postDelayed(mTimerToWait, EngModeHmiConstants.USB_WRITING_WAIT_TIME);
                } else {
                    unregisterUsbreceiver();
                    mEngModeDetailPresenter.dismissDialog();
                    mEngModeDetailPresenter.displayToast(EngModeHmiConstants.DEVLOG
                            + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                }
            }
        } else if (kind == EngModeServiceInterfaceConstants.EngModeKindId.DTC_ERROR_DATA) {
            if (!mUsbDetachedStatus) {
                boolean appendRes = appendData(value);
                if (appendRes) {
                    mNextWriteStatus = EngModeHmiConstants.WriteStatus.WRITE_DEVLOG;
                    mHandler.removeCallbacks(mTimerToWait);
                    mHandler.postDelayed(mTimerToWait, EngModeHmiConstants.USB_WRITING_WAIT_TIME);
                } else {
                    unregisterUsbreceiver();
                    mEngModeDetailPresenter.dismissDialog();
                    mEngModeDetailPresenter.displayToast(EngModeHmiConstants.DEVLOG
                            + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                }
            }
        } else if (kind == EngModeServiceInterfaceConstants.EngModeKindId.DTC_NOTIFY_ERROR_DATA
                || kind == EngModeServiceInterfaceConstants.EngModeKindId.DTC_TIME_OUT) {
            unregisterUsbreceiver();
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.DEVLOG
                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
        } else if (kind == EngModeServiceInterfaceConstants.EngModeKindId.DTC_DATA_COUNT) {
            lDataCount = Integer.parseInt(value);
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_INVALID_KIND_ID, lDataCount);
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_INVALID_KIND_ID, kind);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to formatting DTC Data.
     * @param value : String DTC value
     */
    private String formattingDtcData(String value) {
        TraceLog.entryLog();
        String lData = "Data No. : " + value.substring(EngModeServiceConstants.DTC_DATA_NO_START_INDEX,
                EngModeServiceConstants.DTC_DATA_NO_END_INDEX) + "\n"
                + "DTC Code : " + value.substring(EngModeServiceConstants.DTC_CODE_START_INDEX,
                EngModeServiceConstants.DTC_CODE_END_INDEX) + "\n"
                + "DTC Status : " + value.substring(EngModeServiceConstants.DTC_STATUS_START_INDEX,
                EngModeServiceConstants.DTC_STATUS_END_INDEX) + "\n"
                + "DID $1008 : " + value.substring(EngModeServiceConstants.DTC_DID_1008_START_INDEX,
                EngModeServiceConstants.DTC_DID_1008_END_INDEX) + "\n"
                + "ECU Life Time : " + value.substring(EngModeServiceConstants.DTC_ECU_LIFE_TIME_START_INDEX,
                EngModeServiceConstants.DTC_ECU_LIFE_TIME_END_INDEX) + "\n"
                + "DID $1009 : " + value.substring(EngModeServiceConstants.DTC_DID_1009_START_INDEX,
                EngModeServiceConstants.DTC_DID_1009_END_INDEX) + "\n"
                + "ECU time stamp from Ignition ON - " + value.substring(
                EngModeServiceConstants.DTC_ECU_TIME_STAMP_START_INDEX,
                EngModeServiceConstants.DTC_ECU_TIME_STAMP_END_INDEX) + "\n"
                + "DID $200A : " + value.substring(EngModeServiceConstants.DTC_DID_200A_START_INDEX,
                EngModeServiceConstants.DTC_DID_200A_END_INDEX) + "\n"
                + "Ignition ON Counter : " + value.substring(EngModeServiceConstants
                        .DTC_IGNITION_ON_COUNTER_START_INDEX,
                EngModeServiceConstants.DTC_IGNITION_ON_COUNTER_END_INDEX) + "\n"
                + "DID $6082 : " + value.substring(EngModeServiceConstants.DTC_DID_6082_START_INDEX,
                EngModeServiceConstants.DTC_DID_6082_END_INDEX) + "\n"
                + "DTC Failure Type : " + value.substring(EngModeServiceConstants.DTC_FAILURE_START_INDEX,
                EngModeServiceConstants.DTC_FAILURE_END_INDEX) + "\n"
                + "DID $1921 : " + value.substring(EngModeServiceConstants.DTC_DID_1921_START_INDEX,
                EngModeServiceConstants.DTC_DID_1921_END_INDEX) + "\n"
                + "Operation Mode Status : " + value.substring(
                EngModeServiceConstants.DTC_OPERATION_MODE_STATUS_START_INDEX,
                EngModeServiceConstants.DTC_OPERATION_MODE_STATUS_END_INDEX) + "\n"
                + "DID $2001 : " + value.substring(EngModeServiceConstants.DTC_DID_2001_START_INDEX,
                EngModeServiceConstants.DTC_DID_2001_END_INDEX) + "\n"
                + "Odometer : " + value.substring(EngModeServiceConstants.DTC_ODOMETER_START_INDEX,
                EngModeServiceConstants.DTC_ODOMETER_END_INDEX) + "\n"
                + "DID $1002 : " + value.substring(EngModeServiceConstants.DTC_DID_1002_START_INDEX,
                EngModeServiceConstants.DTC_DID_1002_END_INDEX) + "\n"
                + "Vehicle Speed : " + value.substring(EngModeServiceConstants.DTC_VEHICLE_SPEED_START_INDEX,
                EngModeServiceConstants.DTC_VEHICLE_SPEED_END_INDEX) + "\n"
                + "DID $1004 : " + value.substring(EngModeServiceConstants.DTC_DID_1004_START_INDEX,
                EngModeServiceConstants.DTC_DID_1004_END_INDEX) + "\n"
                + "Battery voltage : " + value.substring(EngModeServiceConstants.DTC_BATTERY_VOLTAGE_START_INDEX,
                EngModeServiceConstants.DTC_BATTERY_VOLTAGE_END_INDEX) + "\n"
                + "DID $1823 : " + value.substring(EngModeServiceConstants.DTC_DID_1823_START_INDEX,
                EngModeServiceConstants.DTC_DID_1823_END_INDEX) + "\n"
                + "Internal Temperature : " + value.substring(EngModeServiceConstants.DTC_INTERNAL_TEMP_START_INDEX)
                + "\n\n";
        TraceLog.exitLog();
        return lData;
    }

    /**
     * @brief Method used to toCreate File.
     * @param filePath : String File path
     * @return boolean: isFileCreated.
     */
    private boolean createFile(String filePath) {
        TraceLog.entryLog();
        boolean isFileCreated = false;
        if (isValidFolderFound()) {
            mLogerInstance.debug(EngModeLogIds.ENG_MODE_CREATE_FILE_FOLDER_FOUND);
            try {
                StatFs stat = new StatFs(EngModeHmiConstants.MOUNT_FOLDER + mUsbFolder);
                long freeSpace = stat.getFreeBlocksLong() * stat.getBlockSizeLong();
                if (freeSpace > 0) {

                    mFile = new File(filePath);
                    if (mFile.exists()) {
                        Boolean result = mFile.delete();
                        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_DELETE_FILE_STATUS, result);
                        if (result) {
                            mLogerInstance.debug(EngModeLogIds.ENG_MODE_FILE_DELETED);
                        }
                    }
                    isFileCreated = mFile.createNewFile();
                    if (isFileCreated) {
                        mLogerInstance.debug(EngModeLogIds.ENG_MODE_FILE_CREATED);
                    }
                }
            } catch (IOException e) {
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_CREATE_FILE_ERROR,
                        e.getMessage());
                TraceLog.exceptionLog(EngModeHmiConstants.TAG + WRITE_TO_FILE_IO_EXCEPTION,
                        e);
            }
        }
        TraceLog.exitLog();
        return isFileCreated;
    }

    /**
     * @brief Method used to toCreate File.
     * @param value : String value
     */
    private boolean appendData(String value) {
        TraceLog.entryLog();
        boolean appendRes = false;
        BufferedWriter bufferedWriter = null;
        FileWriter writer = null;
        if (mFile != null && mFile.exists()) {
            try {
                writer = new FileWriter(mFile, true);
                bufferedWriter = new BufferedWriter(writer);
                bufferedWriter.append(value);
                bufferedWriter.flush();
                appendRes = true;
            } catch (IOException e) {
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_APPEND_DATA_ERROR, e.getMessage());
                TraceLog.exceptionLog(EngModeHmiConstants.TAG + WRITE_TO_FILE_IO_EXCEPTION,
                        e);
            } finally {
                try {
                    if (bufferedWriter != null) {
                        bufferedWriter.close();
                    }
                    if (writer != null) {
                        writer.close();
                    }

                } catch (IOException e) {
                    TraceLog.exceptionLog(EngModeHmiConstants.TAG + WRITE_TO_FILE_IO_EXCEPTION,
                            e);
                }
            }
        } else {
            mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_APPEND_FILE_NOT_EXISTS);
        }
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_APPEND_DATA_RESULT, appendRes);
        TraceLog.exitLog();
        return appendRes;
    }

    /**
     * @brief Method to download data.
     * @param propertyId : file name.
     * @param propertyValue : position of selected item.
     */
    public void downloadOrRestoreDataToUsb(int propertyId, String propertyValue) {
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_DOWNLOAD_RESTORE_KIND, propertyId);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_MODEL_DOWNLOAD_RESTORE_STATUS, propertyValue);
        switch (propertyId) {
            case EngModeServiceInterfaceConstants.EngModeKindId.VEHICLE_DATA_DOWNLOAD_PROXY:
                mUsbDetachedStatus = false;
                mNextWriteStatus = EngModeHmiConstants.WriteStatus.WRITE_USER_PROXY;
                registerUsbReceiver();
                writeProxyData(EngModeHmiConstants.FILE_DOWNLOAD_PROXY, propertyValue);
                break;
            case EngModeHmiConstants.EngModeMainList.VEHICLE_DATA_DOWNLOAD_DEVLOG:
                mUsbDetachedStatus = false;
                mNextWriteStatus = EngModeHmiConstants.WriteStatus.WRITE_DEVLOG;
                registerUsbReceiver();
                sendDevlogCmd();
                break;
            case EngModeHmiConstants.EngModeMainList.DOWNLOAD_SETTINGS:
                mUsbDetachedStatus = false;
                mNextWriteStatus = EngModeHmiConstants.WriteStatus.WRITE_ENGMODESETTINGS;
                registerUsbReceiver();
                writeEngSettingData(EngModeHmiConstants.FILE_ENGMODE_SETTINGS, propertyValue);
                break;
            case EngModeHmiConstants.EngModeMainList.RESTORE_SETTINGS:
                mUsbDetachedStatus = false;
                restoreEngModeSettings(EngModeHmiConstants.FILE_ENGMODE_SETTINGS,
                        EngModeHmiConstants.ENGMODESETTINGS);
                break;
            case EngModeHmiConstants.EngModeMainList.VEHICLE_DATA_RESTORE_PROXY:
                mUsbDetachedStatus = false;
                restoreVehicleProxy(EngModeHmiConstants.FILE_DOWNLOAD_PROXY,
                        EngModeHmiConstants.PROXI);
                break;
            default:
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_PROPERTYID_DOWNLOAD_RESTORE_INVALID);

                break;
        }
    }

    /**
     * @brief Method to download user profile data.
     */
    private void createFileForUserSettingsData() {
        TraceLog.entryLog();
        if (!isValidFolderFound()) {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_PROFILE_FOLDER_NOT_FOUND);
            unregisterUsbreceiver();
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
            return;
        }
        String settingsData = PersonalAcctInterfaceManager.getInstance().getPersonalSettingsData();
        String filePath = EngModeHmiConstants.MOUNT_FOLDER + mUsbFolder
                + File.separator + EngModeHmiConstants.FILE_USER_SETTINGS_DATA;

        try {
            File file = new File(filePath);
            if (file.exists()) {
                boolean status = file.delete();
                Log.i(EngModeHmiConstants.TAG, "delete success" + status);
            }
            if (file.createNewFile()) {
                new Handler().postDelayed(() -> {
                    BufferedWriter bufferedWriter = null;
                    FileWriter writer = null;
                    try {
                        writer = new FileWriter(file);
                        bufferedWriter = new BufferedWriter(writer);
                        bufferedWriter.write(settingsData);
                        bufferedWriter.flush();
                        mNextWriteStatus = EngModeHmiConstants.WriteStatus.WRITE_USER_SETTING;
                        mHandler.removeCallbacks(mTimerToWait);
                        mHandler.postDelayed(mTimerToWait, EngModeHmiConstants.USB_WRITING_WAIT_TIME);
                    } catch (IOException ex) {
                        mLogerInstance.warn(EngModeLogIds.ENG_MODE_IO_EXCEPTION_WRITE_TO_FILE_PROFILE);

                        if (!mUsbDetachedStatus) {
                            unregisterUsbreceiver();
                            mEngModeDetailPresenter.dismissDialog();
                            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                        }
                    } finally {
                        try {
                            if (bufferedWriter != null) {
                                bufferedWriter.close();
                            }
                            if (writer != null) {
                                writer.close();
                            }

                        } catch (IOException e) {
                            TraceLog.exceptionLog(EngModeHmiConstants.TAG + "writeToFile: IO exception ",
                                    e);
                            mLogerInstance.warn(EngModeLogIds.ENG_MODE_IO_EXCEPTION_WRITE_TO_FILE_PROFILE);
                        }
                    }

                }, EngModeHmiConstants.USB_FILE_WRITE_TIME);

            } else {
                if (!mUsbDetachedStatus) {
                    mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_USER_PROFILE_FILE_CREATE_ERROR);
                    unregisterUsbreceiver();
                    mEngModeDetailPresenter.dismissDialog();
                    mEngModeDetailPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                            + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                }
            }
        } catch (IOException e) {
            TraceLog.exceptionLog(EngModeHmiConstants.TAG + WRITE_TO_FILE_IO_EXCEPTION, e);
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_IO_EXCEPTION_WRITE_TO_FILE);
            unregisterUsbreceiver();
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
        }
    }

    /**
     * @brief Method to register receiver for USB device detached or attach
     */
    public void registerUsbReceiver() {
        mUsbBroadcastManager.registerUsbAttachReceiver(mContext);
        mUsbBroadcastManager.registerUsbDettachReceiver(mContext);
    }

    /**
     * @brief Method to unregister receiver for USB device detached or attach
     */
    public void unregisterUsbreceiver() {
        mUsbBroadcastManager.unRegisterReceiver(mContext);
    }

    /**
     * @brief Method to restore Vehicle Proxy.
     * @param fileDownloadProxy : file name.
     * @param vehicleProxy : message header
     */
    private void restoreVehicleProxy(String fileDownloadProxy, String vehicleProxy) {
        TraceLog.entryLog();
        String proxyData = readVehicleProxyDataFromUsb(fileDownloadProxy);
        mLogerInstance.warn(EngModeLogIds.ENG_MODE_RESTOREVEHICLE_PROXYDATA, proxyData);

        if (proxyData.isEmpty()) {
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(vehicleProxy + EngModeHmiConstants.ENGMODE_RESTORE_FAILED);
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_RESTORE_SETTINGS_DATA_IS_NULL);
        } else if (proxyData.equals(EngModeHmiConstants.NO_FILE_FOUND)) {
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.ENGMODE_NO_COMPATIBLE_FILE_FOUND);
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_RESTORE_SETTINGS_FILE_NOT_FOUND);
        } else {
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(vehicleProxy + EngModeHmiConstants.ENGMODE_RESTORE_COMPLETED);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to read Vehicle Proxy from usb.
     * @param fileDownloadProxy : file name.
     * @return dataFromFile : if success, will return content written into file else error data
     */
    private String readVehicleProxyDataFromUsb(String fileDownloadProxy) {
        TraceLog.entryLog();

        String dataFromFile = EngModeHmiConstants.NO_FILE_FOUND;
        if (isValidFolderFound()) {
            String filename = EngModeHmiConstants.MOUNT_FOLDER + mUsbFolder;
            File file = new File(filename, fileDownloadProxy);
            StringBuilder text = new StringBuilder();
            BufferedReader bufferedReader = null;
            FileReader fileReader = null;
            if (file.exists()) {
                try {
                    fileReader = new FileReader(file);
                    bufferedReader = new BufferedReader(fileReader);
                    String line;
                    while ((line = bufferedReader.readLine()) != null) {
                        text.append(line);
                        text.append('\n');
                    }
                    dataFromFile = String.valueOf(text);
                    byte[] proxyData = dataFromFile.getBytes();
                    EngModeInterfaceManager.getInstance().setByteArray(EngModeServiceConstants
                            .VehicleConfigProxy.PROXI_ALL_DATA, proxyData);
                } catch (IOException e) {
                    TraceLog.exceptionLog(EngModeHmiConstants.TAG + READ_FROM_FILE_IO_EXCEPTION, e);
                    mLogerInstance.warn(EngModeLogIds.ENG_MODE_IO_EXCEPTION_READ_VEHICLE_PROXY_DATA);
                } finally {
                    try {
                        if (bufferedReader != null) {
                            bufferedReader.close();
                        }

                        if (fileReader != null) {
                            fileReader.close();
                        }
                    } catch (IOException ex) {
                        TraceLog.exceptionLog(EngModeHmiConstants.TAG + READ_FROM_FILE_IO_EXCEPTION, ex);
                        mLogerInstance.warn(EngModeLogIds.ENG_MODE_IO_EXCEPTION_READ_VEHICLE_PROXY_DATA);
                    }

                }
            } else {
                dataFromFile = EngModeHmiConstants.NO_FILE_FOUND;
            }
        }

        TraceLog.exitLog();
        return dataFromFile;
    }

    /**
     * @brief Method to restore Engmode settings.
     * @param fileEngmodeSettings : file name.
     * @param message : message header
     */
    private void restoreEngModeSettings(String fileEngmodeSettings, String message) {
        TraceLog.entryLog();
        String lData = readEngModeSettingsDataFromUsb(fileEngmodeSettings, message);
        mLogerInstance.warn(EngModeLogIds.ENG_MODE_RESTORE_LDATA, lData + "ldata");

        if (lData == null) {
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(message + EngModeHmiConstants.ENGMODE_RESTORE_FAILED);
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_RESTORE_SETTINGS_DATA_IS_NULL);
        } else if (lData.equals(EngModeHmiConstants.NO_FILE_FOUND)) {
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.ENGMODE_NO_COMPATIBLE_FILE_FOUND);
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_RESTORE_SETTINGS_FILE_NOT_FOUND);
        } else {
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(message + EngModeHmiConstants.ENGMODE_RESTORE_COMPLETED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Read EngMode Settings data From USB/SD card.
     * @param downloadUserdataString : file name.
     * @param messageHeader : message header
     * @return dataFromFile : if success, returns content read from file else return error
     */
    public String readEngModeSettingsDataFromUsb(String downloadUserdataString, String messageHeader) {
        TraceLog.entryLog();

        String dataFromFile = EngModeHmiConstants.NO_FILE_FOUND;

        if (isValidFolderFound()) {
            String filename = EngModeHmiConstants.MOUNT_FOLDER + mUsbFolder;
            File file = new File(filename, downloadUserdataString);

            StringBuilder text = new StringBuilder();
            BufferedReader bufferedReader = null;
            FileReader fileReader = null;
            if (file.exists()) {
                try {
                    fileReader = new FileReader(file);
                    bufferedReader = new BufferedReader(fileReader);
                    String line;
                    while ((line = bufferedReader.readLine()) != null) {
                        text.append(line);
                        text.append('\n');
                    }
                    dataFromFile = String.valueOf(text);
                    String data = String.valueOf(text);
                    try {
                        JSONObject jsonObject = new JSONObject(data);
                        String vehicle = jsonObject.getString(EngModeHmiConstants.VEHICLE_SPEED_LOCKOUT);
                        String serialLog = jsonObject.getString(EngModeHmiConstants.SERIAL_LOG);
                        String cyclicLog = jsonObject.getString(EngModeHmiConstants.CYCLIC_LOG);
                        String logcat = jsonObject.getString(EngModeHmiConstants.LOGCAT);
                        String kmsg = jsonObject.getString(EngModeHmiConstants.KMSG);
                        EngModeInterfaceManager.getInstance().setStatus(EngModeServiceInterfaceConstants
                                        .EngModeKindId.VEHICLE_SPEED_LOCKOUT, Integer.valueOf(vehicle));

                        EngModeInterfaceManager.getInstance().setStatus(EngModeServiceInterfaceConstants
                                        .EngModeKindId.SERIAL_LOG, Integer.valueOf(serialLog));

                        EngModeInterfaceManager.getInstance().setStatus(EngModeServiceInterfaceConstants
                                        .EngModeKindId.CYCLIC_LOG, Integer.valueOf(cyclicLog));

                        EngModeInterfaceManager.getInstance().setStatus(EngModeServiceInterfaceConstants
                                        .EngModeKindId.LOG_CAT, Integer.valueOf(logcat));

                        EngModeInterfaceManager.getInstance().setStatus(EngModeServiceInterfaceConstants
                                .EngModeKindId.KMSG, Integer.valueOf(kmsg));

                        String externallogging =  jsonObject.getString(EngModeHmiConstants.EXTERNAL_LOGGING);
                        LogDogServiceInterfaceManager.getInstance().setExtLoggingEnabled(
                                externallogging.equals(EngModeServiceConstants.CHECKED));
                        String mediaHubUdc = jsonObject.getString(EngModeHmiConstants.MEDIA_HUB_UDC_DOWNLOAD);
                        if (mediaHubUdc.equals(EngModeServiceConstants.CHECKED)) {
                            mEngModeDataStub.setEngModeRadioGroupStatus(EngModeHmiConstants
                                    .EngModeMainList.USB_CONTROLLER_OPTIONS, 0);
                        } else {
                            mEngModeDataStub.setEngModeRadioGroupStatus(EngModeHmiConstants
                                    .EngModeMainList.USB_CONTROLLER_OPTIONS, 1);
                        }
                    } catch (JSONException e) {
                        TraceLog.exceptionLog(EngModeHmiConstants.TAG + "Json Exception", e);
                        dataFromFile = null;
                    }
                } catch (IOException e) {
                    TraceLog.exceptionLog(EngModeHmiConstants.TAG + READ_FROM_FILE_IO_EXCEPTION, e);
                    mLogerInstance.warn(EngModeLogIds.ENG_MODE_IO_EXCEPTION_READ_SETTING_DATA);
                    dataFromFile = null;
                } finally {
                    try {
                        if (bufferedReader != null) {
                            bufferedReader.close();
                        }
                        if (fileReader != null) {
                            fileReader.close();
                        }
                    } catch (IOException e) {
                        TraceLog.exceptionLog(EngModeHmiConstants.TAG + "Error while closing the file stream.",
                                e);
                    }

                }
            } else {
                dataFromFile = EngModeHmiConstants.NO_FILE_FOUND;
            }
        }

        TraceLog.exitLog();
        return dataFromFile;
    }

    /**
     * @brief Method to download  proxy data.
     * @param downloadUserdataString : file name.
     * @param proxyData : proxy Data.
     */
    private void writeProxyData(String downloadUserdataString, String proxyData) {
        TraceLog.entryLog();
        if (!isValidFolderFound()) {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_PROXY_FOLDER_NOT_FOUND);
            unregisterUsbreceiver();
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.PROXI
                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
            return;
        }

        boolean isFileCreated = createFile(EngModeHmiConstants.MOUNT_FOLDER + mUsbFolder
                + File.separator + downloadUserdataString);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_PROXY_FILE_CREATE_STATUS, isFileCreated);
        if (isFileCreated) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    boolean appendRes = appendData(proxyData);
                    if (appendRes) {
                        mNextWriteStatus = EngModeHmiConstants.WriteStatus.WRITE_USER_PROXY;
                        mHandler.removeCallbacks(mTimerToWait);
                        mHandler.postDelayed(mTimerToWait, EngModeHmiConstants.USB_WRITING_WAIT_TIME);
                    } else {
                        if (!mUsbDetachedStatus) {
                            unregisterUsbreceiver();
                            mEngModeDetailPresenter.dismissDialog();
                            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.PROXI
                                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                        }
                    }

                }
            }, EngModeHmiConstants.USB_FILE_WRITE_TIME);
        } else {
            unregisterUsbreceiver();
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.DEVLOG
                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to download EngMode setting  data.
     * @param downloadUserdataString : file name.
     * @param engModeSettingData : engMode settings Data.
     */
    private void writeEngSettingData(String downloadUserdataString, String engModeSettingData) {
        TraceLog.entryLog();
        if (!isValidFolderFound()) {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_SETTING_FOLDER_NOT_FOUND);
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.ENGMODESETTINGS
                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
            unregisterUsbreceiver();
            return;
        }
        boolean isFileCreated = createFile(EngModeHmiConstants.MOUNT_FOLDER + mUsbFolder
                + File.separator + downloadUserdataString);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_SETTING_FILE_CREATE_STATUS, isFileCreated);
        if (isFileCreated) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    boolean appendRes = appendData(engModeSettingData);
                    if (appendRes) {
                        mNextWriteStatus = EngModeHmiConstants.WriteStatus.WRITE_ENGMODESETTINGS;
                        mHandler.removeCallbacks(mTimerToWait);
                        mHandler.postDelayed(mTimerToWait, EngModeHmiConstants.USB_WRITING_WAIT_TIME);
                    } else {
                        if (!mUsbDetachedStatus) {
                            unregisterUsbreceiver();
                            mEngModeDetailPresenter.dismissDialog();
                            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.ENGMODESETTINGS
                                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                        }
                    }

                }
            }, EngModeHmiConstants.USB_FILE_WRITE_TIME);
        } else {
            unregisterUsbreceiver();
            mEngModeDetailPresenter.dismissDialog();
            mEngModeDetailPresenter.displayToast(EngModeHmiConstants.ENGMODESETTINGS
                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);

        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to check if valid folder is available inside USB
     * @return boolean  : validFolderFound.
     */
    private boolean isValidFolderFound() {
        boolean validFolderFound = false;
        File directory = new File(EngModeHmiConstants.MOUNT_FOLDER);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_DETAIL_MODEL_USB_CAN_READ, directory.canRead());
        mLogerInstance.info(EngModeLogIds.ENG_MODE_DETAIL_MODEL_USB_CAN_WRITE, directory.canWrite());
        File[] files = directory.listFiles();
        if (files != null) {

            mLogerInstance.warn(EngModeLogIds.ENG_MODE_ISVALIDFOLDERFOUND_FILE_LENGTH, files.length);

            for (int i = 0; i < files.length; i++) {
                if (!(files[i].getName().startsWith("..")) && !(files[i].getName().startsWith("."))
                        && !(files[i].isFile()) && (files[i].isDirectory()) && (files[i].exists())) {
                    mUsbFolder = files[i].getName();
                    validFolderFound = true;
                    break;
                }
            }
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_FILE_IS_NULL);
        }

        TraceLog.exitLog();
        return validFolderFound;
    }

    /**
     * @brief Method to set selected Language Status.
     * @param languageId  int : Language Id.
     */
    public void setEngModeLanguageStatus(int languageId) {
        TraceLog.entryLog();
        mEngModeDataStub.setEngModeLanguageStatus(languageId);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update Data to the property pool.
     */
    public void updateDisplayToast() {
        switch (mNextWriteStatus) {
            case EngModeHmiConstants.WriteStatus.WRITE_USER_PROXY:
                mEngModeDetailPresenter.displayToast(EngModeHmiConstants.PROXI
                        + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                unregisterUsbreceiver();
                break;

            case EngModeHmiConstants.WriteStatus.WRITE_ENGMODESETTINGS:
                mEngModeDetailPresenter.displayToast(EngModeHmiConstants.ENGMODESETTINGS
                        + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                unregisterUsbreceiver();
                break;

            case EngModeHmiConstants.WriteStatus.WRITE_DEVLOG:
                mEngModeDetailPresenter.displayToast(EngModeHmiConstants.DEVLOG
                        + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                unregisterUsbreceiver();
                break;
            case EngModeHmiConstants.WriteStatus.RESTORE_USER_SETTING_DATA:
                mEngModeDetailPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                        + EngModeHmiConstants.ENGMODE_RESTORE_FAILED);
                unregisterUsbreceiver();
                mNextWriteStatus = 0;
                break;
            default:
                break;
        }

    }

    /**
     * @brief This method is used to set Network Path for FOTA settting.
     */
    public void setNetworkPath(ENetPath eNetPath) {
        FotaSettingManager.getInstance().setNetworkPath(eNetPath);
    }

    /**
     * @brief This Class provides implementation details of EndModeDetailModelHandler class.
     */
    private static class EngModeDetailModelHandler extends android.os.Handler {

        /**
         * Weak reference object
         */
        private WeakReference<IEngModeDetailModelNotify> mPresenterInstance;

        /**
         * @param presenter : Object of IEngModeDetailModelNotify interface
         * @brief Parameterized constructor for EndModeDetailModelHandler.
         */
        public EngModeDetailModelHandler(IEngModeDetailModelNotify presenter) {
            mPresenterInstance = new WeakReference<>(presenter);
        }

        /**
         * @param msg : Message from handler
         * @brief Message handler method
         */
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            int data = bundle.getInt("Data");
            IEngModeDetailModelNotify presenterInstance = mPresenterInstance.get();
            if (data == EngModeHmiConstants.BACK_KEY_PRESS) {
                presenterInstance.onExternalInputKeyObserved(data);
            } else {
                presenterInstance.onEngModePropertyChanged(EngModePropertyPool
                        .getInstance().getEngModeDetailList());
            }

        }
    }

    /**
     * @brief method to update usb information.
     */
    public void notifyUsbStatus(boolean usbDetachedStatus) {
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAILS_NOTIFY_USB_DETACHED, usbDetachedStatus);
        mUsbDetachedStatus = usbDetachedStatus;
        if (mUsbDetachedStatus) {
            mEngModeDetailPresenter.dismissDialog();
        }
    }

    /**
     * @brief Method to check usb availability.
     */
    public boolean isUsbAvailable() {
        return mUsbBroadcastManager.isUsbAvailable(mContext);
    }


}

