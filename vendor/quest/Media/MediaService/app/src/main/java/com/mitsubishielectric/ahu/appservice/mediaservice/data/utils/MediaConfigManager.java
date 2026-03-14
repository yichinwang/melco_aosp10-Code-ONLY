/**
 * @file       MediaConfigManager.java
 * @brief      MediaConfigManager class interacts with VehicleConfigManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Syamlal
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.featureset.FeatureSetManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MediaConfigManager {
    /**
     * Member variable to hold the static instance of MediaConfigManager.
     */
    private static MediaConfigManager sInstance;

    /**
     * Member variable to keep the object of VehicleConfigManager
     */
    private VehicleConfigManager mVehicleConfigManager;

    /**
     * Member variable for keeping the instance of VehicleFuncServiceManager
     */
    private VehicleFuncServiceManager mVehicleFuncServiceManager = VehicleFuncServiceManager.getInstance();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Handler
     */
    private Handler mHandler;

    /**
     * Variable to store vehicle config manager binder runnable.
     */
    private final Runnable mCheckVehicleConfigManagerBinderAction = () -> {
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder vehicleConfigReaderService
                    = extSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
            setBinder(vehicleConfigReaderService);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaConfigManager mCheckVehicleConfigManagerBinderAction");
        }
    };

    /**
     * Member variable to keep the object of current VehicleConfig
     */
    private VehicleConfig mVehicleConfig;

    /**
     * Member variable to keep list of port numbers for the source USB1
     */
    private List<String> mUsb1PortList = new ArrayList<>();

    /**
     * Member variable to keep list of port numbers for the source USB2
     */
    private List<String> mUsb2PortList = new ArrayList<>();

    /**
     * @brief Default constructor
     */
    private MediaConfigManager() {
        mVehicleConfig = new VehicleConfig();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mHandler = new Handler();
    }

    /**
     * @brief Method to get static instance of MediaConfigManager.
     * @return MediaConfigManager : Instance of MediaConfigManager.
     */
    public static synchronized MediaConfigManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaConfigManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize Media Config Manager
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder vehicleConfigReaderService
                    = extSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
            setBinder(vehicleConfigReaderService);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaConfigManager init extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current vehicleConfig Object
     * @return VehicleConfig : VehicleConfig object
     */
    public VehicleConfig getVehicleConfiguration() {
        return mVehicleConfig;
    }

    /**
     * @brief Method to set DAB presence value
     * @param isDabPresence : DAB presence value
     */
    public void setDabPresence(boolean isDabPresence) {
        mVehicleConfig.setDabPresence(isDabPresence);
    }

    /**
     * @brief Method to get DAB presence value
     * @return boolean: DAB presence
     */
    public boolean getDabPresence() {
        return mVehicleConfig.getDabPresence();
    }

    /**
     * @brief Method to set Alexa presence value
     * @param alexaPresence : Alexa presence value
     */
    public void setAlexaPresence(int alexaPresence) {
        mVehicleConfig.setAlexaPresence(alexaPresence);
    }

    /**
     * @brief Method to get Alexa presence value
     * @return int: Alexa presence
     */
    public int getAlexaPresence() {
        return mVehicleConfig.getAlexaPresence();
    }

    /**
     * @brief Method to check for port number
     * @param sourceType : source type
     * @param portNumber : port number
     * @return boolean : port number status
     */
    public boolean isValidUsbPort(int sourceType, String portNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "portNumber:" + portNumber + "sourceType:" + sourceType);
        String changedPortNumber = Constants.MEDIA_HUB_ID + "." + portNumber;
        boolean isPortNumberExist;
        if (sourceType == Constants.SourceType.USB2) {
            isPortNumberExist = mUsb2PortList.contains(changedPortNumber);
        } else if (sourceType == Constants.SourceType.USB1) {
            isPortNumberExist = mUsb1PortList.contains(changedPortNumber);
        } else {
            isPortNumberExist = false;
            TraceLog.log(Log.WARN, TAG, "invalid source type");
        }
        TraceLog.log(Log.INFO, TAG, "isPortNumberExists" + isPortNumberExist
                + "changedPortNumber:" + changedPortNumber);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_IS_PORT_NUM_EXIST, "portNumber:"
                + portNumber + "sourceType:" + sourceType
                + "isPortNumberExists" + isPortNumberExist);
        TraceLog.exitLog();
        return isPortNumberExist;
    }


    /**
     * @brief Method to get port lists
     * @param sourceType : source type
     * @return List Strings : port Ids
     */
    public List<String> getValidUsbPorts(int sourceType) {
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_PORT_NUM, sourceType);
        TraceLog.log(Log.INFO, TAG, "sourceType" + sourceType);
        List<String> portList;
        if (sourceType == Constants.SourceType.USB2) {
            portList = mUsb2PortList;
        } else if (sourceType == Constants.SourceType.USB1) {
            portList = mUsb1PortList;
        } else {
            portList = null;
            TraceLog.log(Log.WARN, TAG, "invalid source type port list is null");
        }
        if (portList != null) {
            TraceLog.log(Log.INFO, TAG, "portList" + portList.toString());
        }
        return portList;
    }

    /**
     * @brief Method to get vehicle configurations
     */
    public VehicleConfig getVehicleConfig() {
        TraceLog.entryLog();
        FeatureSetManager featureSetManager = FeatureSetManager.getInstance();
        VehicleConfig vehicleConfig = new VehicleConfig();
        boolean siriusxmStatus;
        boolean dabStatus;
        siriusxmStatus = featureSetManager.requestFeaturesAvailability(
                FeatureSet.FEATURE_MEDIA_SIRIUSXM.getFeatureId());
        vehicleConfig.setSiriusxmPresence(siriusxmStatus);
        dabStatus = getDabPresence();
        boolean auxStatus;
        auxStatus = featureSetManager.requestFeaturesAvailability(
                FeatureSet.FEATURE_MEDIA_AUX_CABLE.getFeatureId());
        TraceLog.log(Log.INFO, TAG, "siriusxmStatus" + siriusxmStatus);
        TraceLog.log(Log.INFO, TAG, "dabStatus" + dabStatus);
        TraceLog.log(Log.INFO, TAG, "auxStatus" + auxStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_PRESENCE, dabStatus);
        if (siriusxmStatus) {
            mVehicleFuncServiceManager.setSiriusxmSettings(Constants.SIRIUSXM_SETTINGS_AVAILABLE);
        } else {
            mVehicleFuncServiceManager.setSiriusxmSettings(Constants.SIRIUSXM_SETTINGS_NOT_AVAILABLE);
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_SXM_PRESENCE, siriusxmStatus);
        if (auxStatus) {
            vehicleConfig.setAuxPresence(Constants.AuxPresence.PRESENT);
        } else {
            vehicleConfig.setAuxPresence(Constants.AuxPresence.ABSENT);
        }
        vehicleConfig.setDabPresence(dabStatus);
        int alexaPresence = getAlexaPresence();
        vehicleConfig.setAlexaPresence(alexaPresence);
        int usbPresence = DEFAULT_INT_VALUE_ZERO;
        if (featureSetManager.requestFeaturesAvailability(
                FeatureSet.FEATURE_MEDIA_USB_1.getFeatureId())) {
            usbPresence++;
        }
        if (featureSetManager.requestFeaturesAvailability(
                FeatureSet.FEATURE_MEDIA_USB_2.getFeatureId())) {
            usbPresence++;
        }
        TraceLog.log(Log.INFO, TAG, "USB feature availability" + usbPresence);
        vehicleConfig.setUsbPresence(usbPresence);

        boolean navPresence = featureSetManager.requestFeaturesAvailability(
                FeatureSet.FEATURE_NAVI_NAV.getFeatureId());
        vehicleConfig.setNavPresence(navPresence);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_USB_PRESENCE, "USB : " + usbPresence
                + " Nav presence : " + navPresence);

        vehicleConfig.setExternalPorts(Constants.ExternalPorts.AUX_USB2);

        VCByte canArchitectureByte = new VCByte();
        mVehicleConfigManager.getByte(Constants.VehicleProxy.PROXI_CAN_ARCHITECTURE, canArchitectureByte);
        TraceLog.log(Log.INFO, TAG, "CAN Architecture value :" + canArchitectureByte.value);
        vehicleConfig.setPNetArchStatus((int) canArchitectureByte.value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_CAN_ARCHITECTURE,
                "CAN Architecture value :" + canArchitectureByte.value);

        if (vehicleConfig.getPNetArchStatus() != Constants.ICanArchitecture.P_NET) {
            VCByte marketAreaValue = new VCByte();
            mVehicleConfigManager.getByte(Constants.VehicleProxy.MARKET_AREA, marketAreaValue);
            TraceLog.log(Log.INFO, TAG, "marketArea" + marketAreaValue.value);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_MARKET_AREA,
                    "marketArea" + marketAreaValue.value);
            vehicleConfig.setMarketArea((int) marketAreaValue.value);

            VCByte countryCode = new VCByte();
            mVehicleConfigManager.getByte(Constants.VehicleProxy.COUNTRY_CODE, countryCode);
            TraceLog.log(Log.INFO, TAG, "countryCode" + countryCode.value);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_COUNTRY_CODE,
                    countryCode.value);
            vehicleConfig.setCountryCode((int) countryCode.value);
        } else {
            int marketArea = featureSetManager.getIntFeature(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());
            TraceLog.log(Log.INFO, TAG, "Pnet marketArea" + marketArea);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_MARKET_AREA,
                    "Pnet marketArea" + marketArea);
            vehicleConfig.setMarketArea(marketArea);

            VCByte countryCode = new VCByte();
            mVehicleConfigManager.getByte(Constants.VehicleProxy.PNET_COUNTRY_CODE, countryCode);
            TraceLog.log(Log.INFO, TAG, "Pnet countryCode" + countryCode.value);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_COUNTRY_CODE,
                    "Pnet countryCode " + countryCode.value);
            vehicleConfig.setCountryCode((int) countryCode.value);
        }

        VCByte auxPresenceValue = new VCByte();
        mVehicleConfigManager.getByte(Constants.VehicleProxy.AUX_PRESENCE, auxPresenceValue);
        TraceLog.log(Log.INFO, TAG, "auxPresenceValue" + auxPresenceValue.value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_AUX_PRESENCE_VALUE,
                auxPresenceValue.value);

        VCByte usbPresenceValue = new VCByte();
        mVehicleConfigManager.getByte(Constants.VehicleProxy.USB_PRESENCE, usbPresenceValue);
        TraceLog.log(Log.INFO, TAG, "usbPresenceVaue" + usbPresenceValue.value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_USB_PRESENCE_VALUE,
                usbPresenceValue.value);

        VCByte externalPortType = new VCByte();
        mVehicleConfigManager.getByte(Constants.VehicleProxy.EXTERNAL_PORT_TYPE,
                externalPortType);
        TraceLog.log(Log.INFO, TAG, "externalPortType" + externalPortType.value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_EXTERNAL_PORT_TYPE,
                externalPortType.value);

        VCByte audioRepetition = new VCByte();
        mVehicleConfigManager.getByte(Constants.VehicleProxy.AUDIO_REPETITION, audioRepetition);
        TraceLog.log(Log.INFO, TAG, "audioRepetition" + audioRepetition.value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_AUDIO_REPETITION,
                audioRepetition.value);
        vehicleConfig.setAudioRepetition((int) audioRepetition.value);

        VCByte projectionMode = new VCByte();
        mVehicleConfigManager.getByte(Constants.VehicleProxy.PROJECTION_MODE, projectionMode);
        TraceLog.log(Log.INFO, TAG, "projectionMode" + projectionMode.value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_PROJECTION_MODE,
                projectionMode.value);
        vehicleConfig.setProjectionMode((int) projectionMode.value);


        VCByte vehicleLineConfiguration = new VCByte();
        mVehicleConfigManager.getByte(Constants.VehicleProxy.VEHICLE_LINE_CONFIGURATION, vehicleLineConfiguration);
        TraceLog.log(Log.INFO, TAG, "vehicleLine" + vehicleLineConfiguration.value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_VEHICLE_LINE_CONFIGURATION,
                vehicleLineConfiguration.value);
        vehicleConfig.setVehicleLineConfiguration((int) vehicleLineConfiguration.value);

        VCString vehicleModel = new VCString();
        mVehicleConfigManager.getString(Constants.VehicleProxy.VEHICLE_MODEL, vehicleModel);
        TraceLog.log(Log.INFO, TAG, "vehicleModel" + vehicleModel.value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_VEHICLE_MODEL,
                vehicleModel.value);
        vehicleConfig.setVehicleModel(vehicleModel.value);

        VCByte vehicleModelYear = new VCByte();
        if (canArchitectureByte.value == Constants.ICanArchitecture.P_NET) {
            mVehicleConfigManager.getByte(Constants.VehicleProxy.PNET_PROXI_MODEL_YEAR, vehicleModelYear);
        } else {
            mVehicleConfigManager.getByte(Constants.VehicleProxy.MODEL_YEAR, vehicleModelYear);
        }
        vehicleConfig.setModelYear(vehicleModelYear.value);
        TraceLog.log(Log.INFO, TAG, "vehicleModel" + vehicleModelYear.value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_VEHICLE_MODEL_YEAR,
                vehicleModelYear.value);
        TraceLog.exitLog();
        return vehicleConfig;
    }

    /**
     * @brief Method to update port list for sources
     */
    private void initUsbPorts() {
        TraceLog.entryLog();
        String vehicleModel = mVehicleConfig.getVehicleModel();
        TraceLog.log(Log.INFO, TAG, "vehicleModel" + vehicleModel);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_UPDT_PORT_LIST_VHCL_MODEL, vehicleModel);
        mUsb1PortList.clear();
        mUsb2PortList.clear();
        switch (vehicleModel) {
            case Constants.VehicleModelString.TORO:
            case Constants.VehicleModelString.STRADA:
            case Constants.VehicleModelString.RENEGADE:
            case Constants.VehicleModelString.JUNIOR_JEEP:
                mUsb1PortList.add("3-1.3");
                mUsb2PortList.add("3-1.2");
                break;
            case Constants.VehicleModelString.BEV:
            case Constants.VehicleModelString.TIPO:
            case Constants.VehicleModelString.DUCATO:
                mUsb1PortList.add("3-1.1");
                break;
            case Constants.VehicleModelString.G_CHEROKEE:
                mUsb1PortList.add("3-1.4");
                mUsb1PortList.add("3-1.2");
                mUsb2PortList.add("3-1.3");
                mUsb2PortList.add("3-1.1");
                break;
            case Constants.VehicleModelString.DT:
            case Constants.VehicleModelString.RU:
            case Constants.VehicleModelString.HDCC:
                mUsb1PortList.add("3-1.1");
                mUsb1PortList.add("3-1.2");
                mUsb2PortList.add("3-1.3");
                mUsb2PortList.add("3-1.4");
                break;
            case Constants.VehicleModelString.DS:
                mUsb1PortList.add("3-1.3");
                mUsb2PortList.add("3-1.4");
                break;
            case Constants.VehicleModelString.TORO_MCA:
            case Constants.VehicleModelString.COMPASS:
            case Constants.VehicleModelString.DUV:
            case Constants.VehicleModelString.BUV:
            case Constants.VehicleModelString.PROMASTER:
                mUsb1PortList.add("3-1.4");
                mUsb1PortList.add("3-1.3");
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "vehicleLineConfig not handled");
                break;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CONFIG_MGR_UPDT_PORT_LIST,
                "mUsb1PortList :" + mUsb1PortList.toString() + "mUsb2PortList :" + mUsb2PortList.toString());
        TraceLog.log(Log.INFO, TAG, "mUsb1PortList :" + mUsb1PortList.toString());
        TraceLog.log(Log.INFO, TAG, "mUsb2PortList :" + mUsb2PortList.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reload Vehicle Config object
     */
    public void reloadVehicleConfig() {
        TraceLog.entryLog();
        mVehicleConfig = getVehicleConfig();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to setBinder after fw reboot broadcast is received.
     * @param binder : binder object
     */
    public void setBinder(IBinder binder) {
        TraceLog.entryLog();
        if (binder == null) {
            mLogUtility.info(MediaServiceLogIds
                    .MEDIA_SRV_MEDIA_VEHICLE_CONFIG_MNGR_SET_BINDER_NULL);
            TraceLog.log(Log.INFO, TAG,
                    "CHECK MediaConfigManager binder is null");
            if (mHandler != null) {
                mHandler.postDelayed(mCheckVehicleConfigManagerBinderAction,
                        Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                TraceLog.log(Log.INFO, TAG, "mHandler is null");
            }
        } else {
            mHandler.removeCallbacks(mCheckVehicleConfigManagerBinderAction);
            TraceLog.log(Log.INFO, TAG,
                    "CHECK MediaConfigManager service binder is not null");
            mLogUtility.info(MediaServiceLogIds
                    .MEDIA_SRV_MEDIA_VEHICLE_CONFIG_MNGR_SET_BINDER);
            VehicleConfigManager.setReaderBinder(binder);
            mVehicleConfigManager = VehicleConfigManager.getInstance();
            TraceLog.log(Log.INFO, TAG, "MediaConfigManager initialized...");
            mVehicleConfig = getVehicleConfig();
            if (mVehicleConfig != null) {
                TraceLog.log(Log.INFO, TAG, "vehicleConfig " + mVehicleConfig.toString());
                initUsbPorts();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaConfigManager init vehicleConfig");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check vehicle model is valid or not
     * @param vehicleModelArray : vehicle model string Array
     * @return boolean : vehicle model status
     */
    public boolean validateVehicleModel(String[] vehicleModelArray) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "vehicleModelArray:" + Arrays.toString(vehicleModelArray));
        VehicleConfig vehicleConfig = getVehicleConfiguration();
        String vehicleModel;
        boolean vehicleModelStatus = false;
        if (vehicleConfig != null) {
            vehicleModel = vehicleConfig.getVehicleModel();
            if (vehicleModel != null) {
                mLogUtility.info(MediaServiceLogIds
                                .MEDIA_SRV_MEDIA_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_WL_MX,
                        "validateVehicleModel : " + vehicleModel);
                TraceLog.log(Log.INFO, TAG, "getVehicleModel  : " + vehicleModel);
                if (Arrays.asList(vehicleModelArray).contains(vehicleModel)) {
                    vehicleModelStatus = true;
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaConfigManager validateVehicleModel vehicleModel is null");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaConfigManager validateVehicleModel vehicleConfig is null");
        }
        TraceLog.log(Log.INFO, TAG, "validateVehicleModel value " + vehicleModelStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MEDIA_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_WL_MX,
                "validateVehicleModel value " + vehicleModelStatus);
        TraceLog.exitLog();
        return vehicleModelStatus;
    }
}
