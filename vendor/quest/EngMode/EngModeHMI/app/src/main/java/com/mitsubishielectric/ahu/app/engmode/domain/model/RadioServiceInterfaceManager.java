/**
 * @file       RadioServiceInterfaceManager.java
 * @brief      RadioServiceInterfaceManager This class creates a connection with Radio Services
 *             class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.SEQUENCE_NUM;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioConnectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioDeviceInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceDiagCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.VenderInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 *  @brief  RadioServiceInterfaceManager This class creates a connection with Radio Services class
 */
public class RadioServiceInterfaceManager implements ServiceConnection {

    /**
     * Instance variable for EngModeRadioServiceInterfaceManager.
     */
    private static RadioServiceInterfaceManager sInstance
            = new RadioServiceInterfaceManager();

    /**
     * Instance of Handler.
     */
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * Runnable Instance for Am Signal Strength Request.
     */
    private final Runnable mGetAmSignalStrength = new Runnable() {
        @Override
        public void run() {
            sendRequestAmSignalStrength();
        }
    };

    /**
     * Runnable Instance for Fm Signal Strength Request .
     */
    private final Runnable mGetFmSignalStrength = new Runnable() {
        @Override
        public void run() {
            sendRequestFmSignalStrength();
        }
    };

    /**
     * Runnable Instance for Fm Signal Strength Request .
     */
    private final Runnable mGetDabTunerInfo = new Runnable() {
        @Override
        public void run() {
            sendRequestGetSignalQualityDab();
        }
    };

    /**
     * Member variable for keeping AntennaStatus.
     */
    private int mAntennaStatus = EngModeHmiConstants.INT_INVALID_VALUE;
    /**
     * Member variable for keeping SID value.
     */
    private int mSid = EngModeHmiConstants.INT_INVALID_VALUE;

    /**
     * Member variable for keeping Level(dBM).
     */
    private int mLeveldbm = EngModeHmiConstants.INT_INVALID_VALUE;

    /**
     * Member variable for keeping Bit Error Rate Significant.
     */
    private int mBerSignificant = EngModeHmiConstants.INT_INVALID_VALUE;

    /**
     * Member variable for keeping Bit Error Rate Exponent .
     */
    private int mBerExponent = EngModeHmiConstants.INT_INVALID_VALUE;

    /**
     * Member variable for keeping Audio Decode Status .
     */
    private int mDecodingStatus = EngModeHmiConstants.INT_INVALID_VALUE;

    /**
     * Member variable for mRadioService log value
     */
    private String mRadioService = "RadioService";

    /**
     * Member variable for mRemoteException log value
     */
    private String mRemoteException = "remoteException";

    /**
     * Member variable for service bound check
     */
    private boolean mIsBound = false;

    /**
     * Instance of IRadioDeviceInfoCallback.
     */
    private IRadioDeviceInfoCallback mRadioServiceDeviceInfoCallbacak = new IRadioDeviceInfoCallback.Stub() {

        @Override
        public void onSignalQualityFm(int sequenceNo, List<DiagFmSignalQuality> signalQualityList)
                throws RemoteException {
            if (!signalQualityList.isEmpty()) {
                mLogerInstance.info(EngModeLogIds
                                .RADIOSERVICE_INTERFACE_MANAGER_ONSIGNALQTYFM_NOTIFIED,
                        String.valueOf(signalQualityList.get(0).getLevel()));
                Log.d(EngModeHmiConstants.TAG, "Signal Quality fm notified " + " Signal Quality fm : "
                        + signalQualityList.get(0).getLevel());
                mHandler.removeCallbacks(mGetFmSignalStrength);
                if (EngModeHmiConstants.getFmSignalStrengthRequest()) {
                    for (DiagFmSignalQuality qualityList : signalQualityList) {
                        if (qualityList.getTypeTuner() == RadioConstants.TunerType.TUNER_TYPE_SUB) {
                            updateData(EngModeHmiConstants.EngModeMainList.FMTUNER_SIGNAL_STRENGTH_FM2,
                                    String.valueOf(qualityList.getLevel()));
                            updateData(EngModeHmiConstants.EngModeMainList.FMTUNER_CURRENT_FREQ_FM2,
                                    String.valueOf(convertKhzToMhz(qualityList.getFrequency())));
                        } else {
                            updateData(EngModeHmiConstants.EngModeMainList.FMTUNER_SIGNAL_STRENGTH_AM_FM,
                                    String.valueOf(qualityList.getLevel()));
                            updateData(EngModeHmiConstants.EngModeMainList.FMTUNER_CURRENT_FREQ_AM_FM,
                                    String.valueOf(convertKhzToMhz(qualityList.getFrequency())));
                        }
                        mHandler.postDelayed(mGetFmSignalStrength, EngModeHmiConstants.AM_FM_SIGNAL_STRENGTH_REQ_TIME);
                    }
                }
            }
        }

        @Override
        public void onSignalQualityAm(int sequenceNo, List<DiagAmSignalQuality> signalQualityList)
                throws RemoteException {
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_ONSIGNALQTYAM_NOTIFIED,
                    String.valueOf(signalQualityList.get(0).getLevel()));
            Log.d(EngModeHmiConstants.TAG, "Signal Quality am new : " + SEQUENCE_NUM + sequenceNo
                    + "\n Signal Quality am list :" + signalQualityList + " Signal quality am : "
                    + signalQualityList.get(0).getLevel());
            mHandler.removeCallbacks(mGetAmSignalStrength);
            if (EngModeHmiConstants.getAmSignalStrengthRequest()) {
                updateData(EngModeHmiConstants.EngModeMainList.AMTUNER_SIGNAL_STRENGTH,
                        String.valueOf(signalQualityList.get(0).getLevel()));
                updateData(EngModeHmiConstants.EngModeMainList.MWTUNER_SIGNAL_STRENGTH,
                        String.valueOf(signalQualityList.get(0).getLevel()));
                mHandler.postDelayed(mGetAmSignalStrength, EngModeHmiConstants.AM_FM_SIGNAL_STRENGTH_REQ_TIME);
            }
        }

        @Override
        public void onSignalQualityDab(int sequenceNo, List<DiagDabSignalQuality> signalQualityList)
                throws RemoteException {
            mLogerInstance.info(EngModeLogIds
                            .RADIOSERVICE_INTERFACE_MANAGER_ONSIGNAL_QUALITY_NOTIFIED_SEQ,
                    sequenceNo);

            String signalQueData = "getSid = " + signalQualityList.get(0).getSid()
                    + " getLevel = " + signalQualityList.get(0).getLevel()
                    + " getBerSignificant = " + signalQualityList.get(0).getBerSignificant()
                    + " getBerExponent = " + signalQualityList.get(0).getBerExponent()
                    + " getDecodingStatus = " + signalQualityList.get(0).getDecodingStatus();

            mLogerInstance.info(EngModeLogIds
                            .RADIOSERVICE_INTERFACE_MANAGER_ONSIGNAL_QUALITY_NOTIFIED_DATA,
                    signalQueData);

            mHandler.removeCallbacks(mGetDabTunerInfo);
            if (EngModeHmiConstants.getDabTunerReq()) {
                if (mSid != signalQualityList.get(0).getSid()) {
                    mSid = signalQualityList.get(0).getSid();
                    updateData(EngModeHmiConstants.EngModeMainList.DAB_SERVICE_NUMBER,
                            String.valueOf(mSid));
                }
                if (mLeveldbm != signalQualityList.get(0).getLevel()) {
                    mLeveldbm = signalQualityList.get(0).getLevel();
                    updateData(EngModeHmiConstants.EngModeMainList.DAB_BAND_3_SIGNAL_STRENGTH,
                            String.valueOf(mLeveldbm));
                }
                if (mBerSignificant != signalQualityList.get(0).getBerSignificant()) {
                    mBerSignificant = signalQualityList.get(0).getBerSignificant();
                    updateData(EngModeHmiConstants.EngModeMainList.DAB_BER_SIGNIFICANT,
                            String.valueOf(mBerSignificant));
                }
                if (mBerExponent != signalQualityList.get(0).getBerExponent()) {
                    mBerExponent = signalQualityList.get(0).getBerExponent();
                    updateData(EngModeHmiConstants.EngModeMainList.DAB_BER_EXPONENT,
                            String.valueOf(mBerExponent));
                }
                if (mDecodingStatus != signalQualityList.get(0).getDecodingStatus()) {
                    mDecodingStatus = signalQualityList.get(0).getDecodingStatus();
                    updateData(EngModeHmiConstants.EngModeMainList.DAB_MUTE_STATUS,
                            String.valueOf(mDecodingStatus));
                }
                mHandler.postDelayed(mGetDabTunerInfo, EngModeHmiConstants.DAB_TUNER_INFO_REQ_TIME);
            }
        }

        @Override
        public void onAntennaStatus(int sequenceNo, List<DiagAntennaStatus> status)
                throws RemoteException {
            mLogerInstance.info(EngModeLogIds
                            .RADIOSERVICE_INTERFACE_MANAGER_ONANTENNASTATUS_NOTIFIED_SEQ,
                    sequenceNo);
            if (!status.isEmpty()) {
                mLogerInstance.info(EngModeLogIds
                                .RADIOSERVICE_INTERFACE_MANAGER_ONANTENNASTATUS_NOTIFIED,
                        getConnectionStatus(status.get(0).getAntennaStatus()));

                if (sequenceNo == EngModeHmiConstants.SequenceNum.DABTUNER) {
                    if (mAntennaStatus != status.get(0).getAntennaStatus()) {
                        mAntennaStatus = status.get(0).getAntennaStatus();
                        updateData(EngModeHmiConstants.EngModeMainList.DAB_BAND_3_ANTENNAS_CONNECTED,
                                getConnectionStatus(mAntennaStatus));
                    }
                } else {
                    updateData(EngModeHmiConstants.EngModeMainList.AMTUNER_ANTENNA_CONNECTION_STATUS,
                            getConnectionStatus(status.get(0).getAntennaStatus()));

                }
            } else {
                mLogerInstance.info(EngModeLogIds.RADIO_SERVICE_DIAG_ANTENNA_STATUS_LIST_EMPTY);
            }
        }

        @Override
        public void onCurrentStation(int sequenceNo, StationInfoForDiag station)
                throws RemoteException {
            String radioInformation = "onCurrentStation " + "BandMode : " + station.getBandMode()
                    + "\nCURRENT_FREQUENCY  : " + station.getFrequency()
                    + "\nFM_TUNER_TA_STATION : " + station.getTp()
                    + "\nFM_TUNER_PS_CODE : " +  station.getStationName();
            mLogerInstance.info(EngModeLogIds.RADIOSERVICE_INTERFACE_MANAGER_ONCURRENTSTATION_NOTIFIED,
                    radioInformation);
            if (sequenceNo == EngModeHmiConstants.SequenceNum.MWTUNER) {
                updateData(EngModeHmiConstants.EngModeMainList.MWTUNER_CURRENT_FREQUENCY,
                        String.valueOf(station.getFrequency()));
            } else if (station.getBandMode() == EngModeHmiConstants.Band.BAND_AM) {
                updateData(EngModeHmiConstants.EngModeMainList.AMTUNER_CURRENT_FREQUENCY,
                        String.valueOf(station.getFrequency()));
            } else {
                updateData(EngModeHmiConstants.EngModeMainList.FMTUNER_CURRENT_FREQUENCY,
                        String.valueOf(convertKhzToMhz(station.getFrequency())));
                updateData(EngModeHmiConstants.EngModeMainList.FMTUNER_TA_STATION,
                        String.valueOf(station.getTp()));
                updateData(EngModeHmiConstants.EngModeMainList.FMTUNER_PS_CODE,
                        getPsCode(station));
            }
        }

        @Override
        public void onRadioHistoricalData(int sequenceNo, List<DiagHistoricalData> data)
                throws RemoteException {
            String historicData = "Historical data new : " + SEQUENCE_NUM + sequenceNo
                    + "\n Historical data list :" + data;
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_ONRADIOHISTORICALDATA_NOTIFIED, historicData);
        }
    };


    /**
     * Instance of IRadioServiceDiagCallback.
     */
    private IRadioServiceDiagCallback mRadioServiceDiagCallback = new IRadioServiceDiagCallback.Stub() {

        @Override
        public void onModeStart(int result) throws RemoteException {
            TraceLog.log("onModeStart");
        }

        @Override
        public void onModeEnd(int result) throws RemoteException {
            TraceLog.log("onModeEnd");
        }

        @Override
        public void onDiagRequestResult(int result, int typeRequest) throws RemoteException {
            TraceLog.log("onDiagRequestResult  result:" + result + "typeResquest" + typeRequest);
        }

        @Override
        public void onTuneComplete(StationInfoForDiag station) throws RemoteException {
            TraceLog.log(EngModeHmiConstants.TAG, "onTuneComplete is called");
        }

        @Override
        public void onStepComplete(StationInfoForDiag station) throws RemoteException {
            TraceLog.log(EngModeHmiConstants.TAG, "onStepComplete is called");
        }

        @Override
        public void onSeekComplete(int result, StationInfoForDiag station) throws RemoteException {
            TraceLog.log(EngModeHmiConstants.TAG, "onSeekComplete is called");
        }

        @Override
        public void onReadDevice(int result, int length, String readData) throws RemoteException {
            TraceLog.log(EngModeHmiConstants.TAG, "onReadDevice is called");
        }

        @Override
        public void onChangeBandComplete(StationInfoForDiag station) throws RemoteException {
            String radioInformation = "onChangeBandComplete " + " BandMode : " + station.getBandMode()
                    + "\nCURRENT_FREQUENCY  : " + convertKhzToMhz(station.getFrequency())
                    + "\nFM_TUNER_TA_STATION : " + station.getTp()
                    + "\nFM_TUNER_PS_CODE : " +  station.getStationName();
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_ON_CHANGE_BAND_COMPLETE_NOTIFIED, radioInformation);
            if (station.getBandMode() == EngModeHmiConstants.Band.BAND_AM) {
                updateData(EngModeHmiConstants.EngModeMainList.AMTUNER_CURRENT_FREQUENCY,
                        String.valueOf(station.getFrequency()));
                updateData(EngModeHmiConstants.EngModeMainList.MWTUNER_CURRENT_FREQUENCY,
                        String.valueOf(station.getFrequency()));
                sendRequestAmSignalStrength();
                sendRequestAmAntennaConnectionStatus();
            } else {
                updateData(EngModeHmiConstants.EngModeMainList.FMTUNER_CURRENT_FREQUENCY,
                        String.valueOf(convertKhzToMhz(station.getFrequency())));
                updateData(EngModeHmiConstants.EngModeMainList.FMTUNER_TA_STATION,
                        String.valueOf(station.getTp()));
                updateData(EngModeHmiConstants.EngModeMainList.FMTUNER_PS_CODE,
                        getPsCode(station));
                sendRequestFmSignalStrength();
                String fmAfStatus = getFmAfStation();
                updateData(EngModeHmiConstants.EngModeMainList.FMTUNER_AF_STATUS, fmAfStatus);
            }
        }
    };

    private IRadioConnectionCallback mRadioConnectionCallback = new IRadioConnectionCallback.Stub() {
        @Override
        public void onRadioConnected() throws RemoteException {
            String serviceNotFoundMsg = "Service interface not found";
            if (mRadioServiceInterface != null) {
                try {
                    int result = mRadioServiceInterface.startDiagEngineeringMode(EngModeHmiConstants
                            .DiagMode.ENGMODE, mRadioServiceDiagCallback);
                    TraceLog.log("Add Radio Device info call back method ");
                    mLogerInstance.info(EngModeLogIds
                                    .RADIOSERVICE_INTERFACE_MANAGER_REGISTERED_ADD_RADIOSERVICE_DIAG_CALLBACK_RESULT,
                            result);

                    int resultcode = mRadioServiceInterface.addRadioDeviceInfoCallback(EngModeHmiConstants
                            .DiagMode.ENGMODE, mRadioServiceDeviceInfoCallbacak);
                    mLogerInstance.info(EngModeLogIds
                                    .RADIOSERVICE_INTERFACE_MANAGER_REGISTERED_ADD_RADIODEVICE_INFO_CALLBACK_RESULT,
                            resultcode);
                } catch (RemoteException remoteException) {
                    String exception = serviceNotFoundMsg + remoteException;
                    mLogerInstance.warn(EngModeLogIds
                            .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_INTERFACE_NOTFOUND, exception);
                    TraceLog.exceptionLog(serviceNotFoundMsg, remoteException);
                }
            } else {
                String message = "Null binder received";
                mLogerInstance.info(EngModeLogIds
                        .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_BINDER_RECEIVED, message);
            }
        }

        @Override
        public void onRadioDisconnected() throws RemoteException {
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_ONRADIO_DISCONNECTED);
        }
    };

    /**
     * Instance of EngModePropertyPool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of EngModeProperty.
     */
    private EngModeProperty mChangedEngModeId;

    /**
     * Instance of IRadioServiceInterface.
     */
    private IRadioServiceInterface mRadioServiceInterface = null;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor of RadioServiceInterfaceManager class.
     */
    public RadioServiceInterfaceManager() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModePropertyPool = EngModePropertyPool.getInstance();

        //Get all observable properties for EngMode front
        if (mEngModePropertyPool != null) {
            mChangedEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_CHANGED_ID);
        } else {
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get the stationInfo
     * @return Station name
     */
    private String getPsCode(StationInfoForDiag stationInfo) {
        String stationName = stationInfo.getStationName();
        if (stationName.equalsIgnoreCase("")) {
            stationName = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        }
        return stationName;
    }

    /**
     * @brief method to update Data to the property pool.
     */
    private void updateData(int propertyName, String propertyValue) {
        List<EngModeListItem> detailList = mEngModePropertyPool
                .getEngModeDetailList();
        boolean isIdFound = false;
        for (int i = 0; i < detailList.size(); i++) {
            if (detailList.get(i).getPropertyId() == propertyName) {
                detailList.get(i).setPropertyValue(propertyValue);
                isIdFound = true;
                break;
            }
        }
        if (isIdFound) {
            mEngModePropertyPool.setEngModeDetailList(detailList);
            mChangedEngModeId.setPropertyData(propertyName);
        }
    }

    /**
     * @brief To get the Instance of RadioServiceInterfaceManager.
     * @return Instance of RadioServiceInterfaceManager.
     */
    public static RadioServiceInterfaceManager getInstance() {
        return sInstance;
    }

    /**
     * Method to Bind with radio service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        if (!mIsBound) {
            Intent radioServiceIntent = new Intent();
            radioServiceIntent.setClassName(EngModeHmiConstants.ENG_MODE_RADIO_SERVICE_PACKAGE_NAME,
                    EngModeHmiConstants.ENG_MODE_RADIO_SERVICE_PACKAGE_NAME
                            + EngModeHmiConstants.ENG_MODE_RADIO_SERVICE_CLASS_NAME);
            String className = "class name" + EngModeHmiConstants.ENG_MODE_RADIO_SERVICE_PACKAGE_NAME
                    + EngModeHmiConstants.ENG_MODE_RADIO_SERVICE_CLASS_NAME;
            TraceLog.log("class name", EngModeHmiConstants.ENG_MODE_RADIO_SERVICE_PACKAGE_NAME
                    + EngModeHmiConstants.ENG_MODE_RADIO_SERVICE_CLASS_NAME);
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_CLASS_NAME, className);

            radioServiceIntent.putExtra(EngModeHmiConstants.ENG_MODE_BINDER_TYPE,
                    EngModeHmiConstants.DEFAULT_BUNDLE_INT_VALUE);
            if (context.bindService(radioServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mIsBound = true;
                mLogerInstance.info(EngModeLogIds
                        .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_BINDING_SUCCESSFUL);
            } else {
                mLogerInstance.info(EngModeLogIds
                        .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_BINDING_FAILED);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Get Instance of EngModeMainModel
     * @param engModeMainModel : Instance of EngModeMainModel.
     */
    public void addMainModelNotifyListener(EngModeMainModel engModeMainModel) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.entryLog();
        mLogerInstance.info(EngModeLogIds
                .ENG_MODE_RADIOSERVICE_INTERFACE_MANAGER_ONSERVICE_CONNECTED);
        if (mIsBound) {
            mRadioServiceInterface = IRadioServiceInterface.Stub.asInterface(service);
            if (mRadioServiceInterface != null) {
                try {
                    mRadioServiceInterface.addRadioConnectionCallback(mRadioConnectionCallback);
                    TraceLog.log("Add add Radio Connection Call back added ");
                    mLogerInstance.info(EngModeLogIds
                            .ENG_MODE_RADIOSERVICE_INTERFACE_MANAGER_SERVICE_CONNECTION_SUCCESSFUL);
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog("Service Connection error ", remoteException);
                    mLogerInstance.info(EngModeLogIds
                            .ENG_MODE_RADIOSERVICE_INTERFACE_MANAGER_SERVICE_INTERFACE_NOT_FOUND_EXCEPTION);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        TraceLog.entryLog();
        mRadioServiceInterface = null;
        mLogerInstance.info(EngModeLogIds
                .ENG_MODE_RADIOSERVICE_INTERFACE_MANAGER_ONSERVICE_DISCONNECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Am Tuner Current Frequency.
     */
    public void sendRequestCurrentStationInfo(int sequenceNo) {
        TraceLog.entryLog();
        try {
            int result = mRadioServiceInterface
                    .requestGetCurrentStation(EngModeHmiConstants.DiagMode.ENGMODE,
                            sequenceNo);
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SEND_REQ_CURRENT_STATION_INFO_RESULT,
                    result);
            if (result == RadioConstants.INVALID_VALUE) {
                mLogerInstance.warn(EngModeLogIds
                                .RADIOSERVICE_INTERFACE_MANAGER_SEND_REQ_CURRENT_STATION_RETUENED_FAILED_STATUS,
                        result);
            }
        } catch (RemoteException remoteException) {
            String exception = mRemoteException + remoteException;
            mLogerInstance.warn(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_GET_RADIO_SERVICE_INFO, exception);
            TraceLog.exceptionLog(EngModeHmiConstants.TAG, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Convert Khz to Mhz.
     * @param currentFrequency : frequency of AM/FM
     */
    private double convertKhzToMhz(int currentFrequency) {
        return (currentFrequency / 1000.0);
    }

    /**
     * @brief Method to get Am Signal Strength.
     */
    public void sendRequestAmSignalStrength() {
        TraceLog.entryLog();
        try {
            int result = mRadioServiceInterface
                    .requestGetSignalQualityAm(EngModeHmiConstants.DiagMode.ENGMODE,
                            EngModeHmiConstants.SequenceNum.ENGMODE);
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SENDREQUESTAMSIGNALSTRENGTH_RESULT, result);
            if (result == RadioConstants.INVALID_VALUE) {
                mLogerInstance.warn(EngModeLogIds
                        .RADIOSERVICE_INTERFACE_MANAGER_AMSIGNALSTRENGTH_INVALID);
            }
        } catch (RemoteException remoteException) {
            String exception = mRemoteException + remoteException;
            mLogerInstance.warn(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_GET_RADIO_SERVICE_INFO, exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Am Signal Strength.
     */
    public void sendRequestAmAntennaConnectionStatus() {
        TraceLog.entryLog();
        try {
            int result = mRadioServiceInterface
                    .requestGetAntennaStatus(EngModeHmiConstants.DiagMode.ENGMODE,
                            EngModeHmiConstants.SequenceNum.ENGMODE);
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SEND_REQ_AM_ANTENNA_CONN_STATUS_RESULT, result);
            if (result == RadioConstants.INVALID_VALUE) {
                mLogerInstance.info(EngModeLogIds
                        .RADIOSERVICE_INTERFACE_MANAGER_AMANTENNA_STATUS_INVALID);
            }
        } catch (RemoteException remoteException) {
            String exception = mRemoteException + remoteException;
            mLogerInstance.warn(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_AMANTENNA_STATUS_ERROR, exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Fm Signal Strength.
     */
    public void sendRequestFmSignalStrength() {
        TraceLog.entryLog();
        try {
            int result = mRadioServiceInterface
                    .requestGetSignalQualityFm(EngModeHmiConstants.DiagMode.ENGMODE,
                            EngModeHmiConstants.SequenceNum.ENGMODE);
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SEND_REQ_FM_SIGNAL_STRENGTH_RESULT, result);
        } catch (RemoteException remoteException) {
            String exception = mRemoteException + remoteException;
            mLogerInstance.warn(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_FMSIGNALSTRENGTH_ERROR, exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Fm Af Station.
     */
    public String getFmAfStation() {
        TraceLog.entryLog();
        String fmAfStation = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        try {
            int afStation = mRadioServiceInterface.getAf();
            mLogerInstance.info(EngModeLogIds
                            .RADIOSERVICE_INTERFACE_MANAGER_FMAFSTATION_VALID,
                    fmAfStation);
            if (afStation != RadioConstants.INVALID_VALUE) {
                if (afStation == EngModeHmiConstants.FmTunerAfStatus.AF_STATUS_ONE) {
                    fmAfStation = EngModeHmiConstants.AF_STATUS_ON;
                } else if (afStation == EngModeHmiConstants.FmTunerAfStatus.AF_STATUS_TWO) {
                    fmAfStation = EngModeHmiConstants.AF_STATUS_OFF;
                } else if (afStation == EngModeHmiConstants.FmTunerAfStatus.AF_STATUS_THREE) {
                    fmAfStation = EngModeHmiConstants.AF_STATUS_LOCAL;
                } else {
                    mLogerInstance.info(EngModeLogIds
                            .RADIOSERVICE_GET_FMAFSTATION_ELSE);
                }
                mLogerInstance.info(EngModeLogIds
                                .RADIOSERVICE_INTERFACE_MANAGER_FMAFSTATION_VALID,
                        fmAfStation);
            } else {
                fmAfStation = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
                mLogerInstance.warn(EngModeLogIds
                        .ENG_MODE_DATA_SOURCE_SET_FMAFSTATION_NULL);
            }
        } catch (RemoteException remoteException) {
            String exception = mRemoteException + remoteException;
            mLogerInstance.warn(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SET_FMAFSTATION_ERROR, exception);
        }
        TraceLog.exitLog();
        return fmAfStation;
    }

    /**
     * @brief Method to get antenna connection status
     * @param connectionStatus : antenna connection status.
     * @return String : antenna connection status.
     */
    private String getConnectionStatus(int connectionStatus) {
        String speakerStatus;
        switch (connectionStatus) {
            case EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_NORMAL:
                speakerStatus = EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_NORMAL;
                break;
            case EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_OPEN:
                speakerStatus = EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_OPEN;
                break;
            case EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_SHORT_GROUND:
                speakerStatus = EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_SHORT_GROUND;
                break;
            case EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_SHORT_BATTERY:
                speakerStatus = EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_SHORT_BATTERY;
                break;
            default:
                speakerStatus = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
                break;
        }
        return speakerStatus;
    }


    /**
     * @brief Method to request Change Band
     * @param band : Band Type.
     */
    public void sendRequestChangeBand(int band) {
        TraceLog.entryLog();

        mLogerInstance.info(EngModeLogIds
                .RADIOSERVICE_INTERFACE_MANAGER_SEND_REQ_CHANGE_BAND_TYPE, band);
        try {
            int changeBandResult = mRadioServiceInterface.requestChangeBand(band);
            mLogerInstance.info(EngModeLogIds.RADIOSERVICE_INTERFACE_MANAGER_SEND_REQ_CHANGE_BAND_RESULT,
                    changeBandResult);
        } catch (RemoteException remoteException) {
            String exception = mRemoteException + remoteException.getMessage();
            mLogerInstance.warn(EngModeLogIds.RADIOSERVICE_INTERFACE_MANAGER_SEND_REQ_CHANGE_BAND_ERROR,
                    exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Region
     * @return String : current Region Name.
     */
    public String getRegion() {
        TraceLog.entryLog();
        String regionName = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        try {
            int regionCode = mRadioServiceInterface.getRegion();
            mLogerInstance.info(EngModeLogIds.RADIOSERVICE_INTERFACE_MANAGER_GET_REGION_RESULT,
                    regionCode);
            regionName = getRegionName(regionCode);
        } catch (RemoteException ex) {
            TraceLog.exceptionLog(EngModeHmiConstants.TAG, ex);
            mLogerInstance.warn(EngModeLogIds.RADIOSERVICE_INTERFACE_MANAGER_GET_REGION_ERROR,
                    ex.getMessage());

        }
        TraceLog.exitLog();
        return regionName;
    }

    /**
     * @brief Method to get Region Name
     * @param regionCode : Region code.
     * @return String : Region name.
     */
    private String getRegionName(int regionCode) {
        String regionName;
        switch (regionCode) {
            case EngModeHmiConstants.Region.REGION_VENDOR_AUSTRALIA:
                regionName = EngModeHmiConstants.RegionName.AUSTRALIA;
                break;
            case EngModeHmiConstants.Region.REGION_VENDOR_BRAZIL:
                regionName = EngModeHmiConstants.RegionName.BRAZIL;
                break;
            case EngModeHmiConstants.Region.REGION_VENDOR_CHINA:
                regionName = EngModeHmiConstants.RegionName.CHINA;
                break;
            case EngModeHmiConstants.Region.REGION_VENDOR_EUROPE:
                regionName = EngModeHmiConstants.RegionName.EUROPE;
                break;
            case EngModeHmiConstants.Region.REGION_VENDOR_JAPAN:
                regionName = EngModeHmiConstants.RegionName.VENDOR_JAPAN;
                break;
            case EngModeHmiConstants.Region.REGION_VENDOR_NORTH_AMERICA:
                regionName = EngModeHmiConstants.RegionName.NORTH_AMERICA;
                break;
            case EngModeHmiConstants.Region.REGION_VENDOR_ROW:
                regionName = EngModeHmiConstants.RegionName.ROW;
                break;
            case EngModeHmiConstants.Region.REGION_VENDOR_SOUTH_AMERICA:
                regionName = EngModeHmiConstants.RegionName.SOUTH_AMERICA;
                break;
            case EngModeHmiConstants.Region.REGION_VENDOR_SOUTH_KOREA:
                regionName = EngModeHmiConstants.RegionName.SOUTH_KOREA;
                break;
            default:
                regionName = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
                break;
        }
        return regionName;
    }

    /**
     * @brief Method to get Current Band
     * @return  currentBand : Band Type.
     */
    public int getCurrentBand() {
        int currentBand = -1;
        try {
            currentBand = mRadioServiceInterface.getCurrentBand();
            TraceLog.log("CurrentBand" + currentBand);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(EngModeHmiConstants.ENGMODE_REMOTEEXCEPTION, remoteException);
        }
        return currentBand;
    }


    /**
     * @brief Method to get Get DAB SignalQuality
     */
    public void sendRequestGetSignalQualityDab() {
        TraceLog.entryLog();
        try {
            int result = mRadioServiceInterface
                    .requestGetSignalQualityDab(EngModeHmiConstants.DiagMode.ENGMODE,
                            EngModeHmiConstants.SequenceNum.DABTUNER);
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_GET_DAB_SIGNAL_QUALITY, result);
        } catch (RemoteException remoteException) {
            String exception = mRemoteException + remoteException;
            mLogerInstance.error(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_GET_DAB_SIGNAL_QUALITY_EX, exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Get DAB SignalQuality
     */
    public void sendRequestGetAntennaStatusDab() {
        TraceLog.entryLog();
        try {
            int result = mRadioServiceInterface
                    .requestGetAntennaStatus(EngModeHmiConstants.DiagMode.ENGMODE,
                            EngModeHmiConstants.SequenceNum.DABTUNER);

            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_GET_DAB_ANTENNA_STATUS, result);
        } catch (RemoteException remoteException) {
            String exception = mRemoteException + remoteException;
            mLogerInstance.error(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_GET_DAB_ANTENNA_STATUS_EX, exception);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to unbind service.
     * @param context : Context of current Activity/Fragment.
     */
    public void unbindService(Context context) {
        TraceLog.entryLog();
        if (mIsBound) {
            try {
                if (mRadioServiceInterface != null) {
                    int unregisterCallbackresult = mRadioServiceInterface
                            .endDiagEngineeringMode(EngModeHmiConstants.DiagMode.ENGMODE);
                    mLogerInstance.info(EngModeLogIds.RADIOSERVICE_INTERFACE_MANAGER_UNREGISTERED_CALLBACKS_RESULT,
                            unregisterCallbackresult);
                    mRadioServiceInterface.removeRadioDeviceInfoCallback(EngModeHmiConstants
                            .DiagMode.ENGMODE, mRadioServiceDeviceInfoCallbacak);
                    mRadioServiceInterface.removeRadioConnectionCallback(mRadioConnectionCallback);
                    mHandler.removeCallbacks(mGetAmSignalStrength);
                    mHandler.removeCallbacks(mGetFmSignalStrength);
                }
                context.unbindService(this);
                mRadioServiceInterface = null;
                EngModeHmiConstants.setAmSignalStrengthRequest(false);
                EngModeHmiConstants.setFmSignalStrengthRequest(false);
                EngModeHmiConstants.setDabTunerReq(false);
                mIsBound = false;
                mLogerInstance.info(EngModeLogIds
                        .RADIOSERVICE_INTERFACE_MANAGER_UNREGISTERED_CALLBACKS);
            } catch (RemoteException remoteException) {
                String exception = "Service connection error" + remoteException;
                mLogerInstance.warn(EngModeLogIds
                        .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_UNREGISTERCALLBACKS_EXCEPTION, exception);
                TraceLog.exceptionLog(exception, remoteException);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get AntennaStatus
     * @return String : AntennaStatus.
     */
    public String getAntennaStatus() {
        return  getConnectionStatus(mAntennaStatus);
    }

    /**
     * @brief Method to get Sid
     * @return String : Sid.
     */
    public String getSid() {
        String returnValue;
        if (mSid == EngModeHmiConstants.INT_INVALID_VALUE) {
            returnValue = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        } else {
            returnValue = String.valueOf(mSid);
        }
        return returnValue;
    }

    /**
     * @brief Method to get Leveldbm
     * @return String : Leveldbm.
     */
    public String getLeveldbm() {
        String returnValue;
        if (mLeveldbm == EngModeHmiConstants.INT_INVALID_VALUE) {
            returnValue = "";
        } else {
            returnValue = String.valueOf(mLeveldbm);
        }
        return returnValue;
    }

    /**
     * @brief Method to get BerSignificant
     * @return String : BerSignificant.
     */
    public String getBerSignificant() {
        String returnValue;
        if (mBerSignificant == EngModeHmiConstants.INT_INVALID_VALUE) {
            returnValue = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        } else {
            returnValue = String.valueOf(mBerSignificant);
        }
        return returnValue;
    }

    /**
     * @brief Method to get BerExponent
     * @return String : BerExponent.
     */
    public String getBerExponent() {
        String returnValue;
        if (mBerExponent == EngModeHmiConstants.INT_INVALID_VALUE) {
            returnValue = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        } else {
            returnValue = String.valueOf(mBerExponent);
        }
        return returnValue;
    }

    /**
     * @brief Method to get DecodingStatus
     * @return String : DecodingStatus.
     */
    public String getDecodingStatus() {
        String returnValue;
        if (mDecodingStatus == EngModeHmiConstants.INT_INVALID_VALUE) {
            returnValue = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        } else {
            returnValue = String.valueOf(mDecodingStatus);
        }
        return returnValue;
    }

    /**
     * @brief Method to get DAD Tuner Firmware Version
     * @return  String :  DAD Tuner Firmware Version
     */
    public String getDabTunerFirmwareVersion() {
        VenderInfo venderInfo;
        String dabTunerVer = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        try {
            venderInfo = mRadioServiceInterface.getVenderInfo();
            if (venderInfo != null) {
                dabTunerVer = venderInfo.getVersion();
                mLogerInstance.info(EngModeLogIds
                        .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_DAB_TUNER_VER_VALUE, dabTunerVer);
            } else {
                mLogerInstance.info(EngModeLogIds
                        .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_VENDER_INFO_NULL);

            }
        } catch (RemoteException remoteException) {
            String exception = mRemoteException + remoteException;
            mLogerInstance.warn(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_SERVICE_GET_DAB_TUNER_FIRMWARE_VER_EX, exception);
        }
        return dabTunerVer;
    }


}
