/**
 * @file        SourceFactory.java
 * @brief       This class is a Factory implementation for various device manager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.factory;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.AA_PROJ_SRV;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.ALEXA;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.AM;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.AUX;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.BTA;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.CL_PROJ_SRV;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.CP_PROJ_SRV;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.DAB;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.FM;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.IPOD1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.IPOD2;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.SIRIUSXM;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.USB_MSC1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.USB_MSC2;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.USB_MTP1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.USB_MTP2;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.USB_PROJECTION1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.USB_PROJECTION2;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP2;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ISourceBase;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.alexa.AlexaManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.AuxManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.bluetooth.BtManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ipod.IpodManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.mtp.MtpManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.projection.ProjectionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.radio.AmManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.radio.DabManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.radio.FmManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.siriusxm.SiriusxmManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.usb.UsbManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief This class is a Factory implementation for various device manager.
 */
public class SourceFactory {

    /**
     * Static variable for keeping the instance of SourceFactory
     */
    private static SourceFactory sInstance;

    /**
     * Member variable for keeping the sources in the Map
     */
    private LinkedHashMap<String, ISourceBase> mClassMap = new LinkedHashMap<>();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to keep the initialization status of media services
     */
    private boolean mIsServicesRegistered = false;

    /**
     * Member variable for keeping the singleton instance of MediaConfigManager
     */
    private MediaConfigManager mMediaConfigManager = MediaConfigManager.getInstance();

    /**
     * Member variable to hold count of usb1 service connected.
     */
    private int mUsb1ServiceCount = 0;

    /**
     * Member variable to hold count of usb2 service connected.
     */
    private int mUsb2ServiceCount = 0;

    /**
     * @brief Private constructor to make class singleton
     */
    private SourceFactory() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to return object for this singleton class
     * @return SourceFactory : single instance of SourceFactory
     */
    public static synchronized SourceFactory getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new SourceFactory();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief function to initialize sources.
     * @param context : Application context
     * @param serviceConnection : IServiceConnection interface.
     * @param isVehiclePwrReady : Vehicle power stop/stop status.
     */
    public void initSources(Context context, IServiceConnection serviceConnection, boolean isVehiclePwrReady) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mSupportServiceCount : " + mClassMap.size());
        TraceLog.log(Log.INFO, TAG, "initSources isVehiclePwrReady : " + isVehiclePwrReady);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_INIT_SRC_SUP_SRV_COUNT, mClassMap.size());
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            ISourceBase sourceBase = entry.getValue();
            if (sourceBase != null && isVehiclePwrReady) {
                sourceBase.init(context, serviceConnection);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief function for EIS State Change
     * @param eisState : EIS State
     */
    public void onEisStateChange(EISState eisState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "EIS State : " + eisState);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_EIS_STATE_CHANGE, eisState.name());
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            ISourceBase sourceBase = entry.getValue();
            if (sourceBase != null) {
                sourceBase.onEisStateChange(eisState);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief function for AudioMode Change
     * @param eAudioMode : Audio mode
     */
    public void onAudioModeChange(EAudioMode eAudioMode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Audio Mode Change : " + eAudioMode);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_AUDIO_MODE_CHANGE, eAudioMode.name());
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            ISourceBase sourceBase = entry.getValue();
            if (sourceBase != null) {
                sourceBase.onAudioModeChange(eAudioMode);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function for system state Change
     * @param eSystemState : system state
     *
     */
    public void onSystemStateChange(ESystemState eSystemState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "system state Change : " + eSystemState);
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            ISourceBase sourceBase = entry.getValue();
            if (sourceBase != null) {
                sourceBase.onSystemStateChange(eSystemState);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief function to destroy sources.
     */
    public void destroySources() {
        TraceLog.entryLog();
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            ISourceBase sourceBase = entry.getValue();
            if (sourceBase != null) {
                sourceBase.destroy();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief function to forcestop Sources.
     */
    public void forceStopServices() {
        TraceLog.entryLog();
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            ISourceBase sourceBase = entry.getValue();
            if (sourceBase != null) {
                sourceBase.forceStopService();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get source manager object
     * @param serviceType : service id to get source manager instance
     * @return ISourceBase : source class
     */
    public ISourceBase getSourceManager(String serviceType) {
        TraceLog.entryLog();
        ISourceBase sourceBase;
        TraceLog.log(Log.INFO, TAG, "serviceType" + serviceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_GET_SRC_MGR_SRV_TYPE, serviceType);
        sourceBase = mClassMap.get(serviceType);
        if (sourceBase == null) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SourceFactory getSourceManager sourceBase");
        }
        TraceLog.exitLog();
        return sourceBase;
    }

    /**
     * @brief Method to get supporting service count
     * @return int : service count
     */
    public int getSupportServiceCount() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mSupportServiceCount : " + mClassMap.size());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_GET_SUP_SRV_COUNT, mClassMap.size());
        TraceLog.exitLog();
        return mClassMap.size();
    }

    /**
     * @brief Method to register available services
     */
    public void registerAvailableServices() {
        TraceLog.entryLog();
        if (!mIsServicesRegistered) {
            mClassMap.put(AM, new AmManager());
            mClassMap.put(FM, new FmManager());
            mClassMap.put(DAB, new DabManager());
            VehicleConfig vehicleConfig = mMediaConfigManager.getVehicleConfiguration();
            if (vehicleConfig != null && vehicleConfig.getSiriusxmPresence()) {
                TraceLog.log(Log.INFO, TAG, "Feature SXM is available");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_SXM_IS_AVAILABLE);
                mClassMap.put(SIRIUSXM, new SiriusxmManager());
            }
            mClassMap.put(ALEXA, new AlexaManager(Constants.SourceType.ALEXA, ALEXA));
            if (vehicleConfig != null
                    && vehicleConfig.getAuxPresence() == Constants.AuxPresence.PRESENT) {
                TraceLog.log(Log.INFO, TAG, "Feature AUX is available");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_AUX_IS_AVAILABLE);
                mClassMap.put(AUX, new AuxManager());
            }

            mClassMap.put(BTA, new BtManager());
            mClassMap.put(CP_PROJ_SRV, new ProjectionManager(Constants.SourceType.CP_PROJECTION,
                    Constants.ServiceType.CP_PROJ_SRV));
            mClassMap.put(AA_PROJ_SRV, new ProjectionManager(Constants.SourceType.AA_PROJECTION,
                    Constants.ServiceType.AA_PROJ_SRV));
            mClassMap.put(CL_PROJ_SRV, new ProjectionManager(Constants.SourceType.CL_PROJECTION,
                    Constants.ServiceType.CL_PROJ_SRV));

            if (vehicleConfig != null && vehicleConfig.getUsbPresence() >= Constants.UsbPresence.USB_1) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_USB_SOURCE_ONE_IS_AVAILABLE);
                TraceLog.log(Log.INFO, TAG, "Feature USB1 is available");
                mUsb1ServiceCount = 0;
                List<String> usb1PortIdList = MediaConnectionManager.getInstance().getUsbPortIdList(USB_GROUP1);
                if (!usb1PortIdList.isEmpty()) {
                    for (String usb1PortId : usb1PortIdList) {
                        mClassMap.put(USB_MSC1.concat(usb1PortId), new UsbManager(
                                Constants.SourceType.USB1, USB_MSC1.concat(usb1PortId), usb1PortId));
                        mUsb1ServiceCount++;
                        mClassMap.put(IPOD1.concat(usb1PortId), new IpodManager(
                                Constants.SourceType.USB1, IPOD1.concat(usb1PortId), usb1PortId));
                        mUsb1ServiceCount++;
                        mClassMap.put(USB_MTP1.concat(usb1PortId), new MtpManager(
                                Constants.SourceType.USB1, USB_MTP1.concat(usb1PortId), usb1PortId));
                        mUsb1ServiceCount++;
                    }
                    mClassMap.put(USB_PROJECTION1, new ProjectionManager(
                            Constants.SourceType.USB1, USB_PROJECTION1));
                    mUsb1ServiceCount++;
                } else {
                    TraceLog.log(Log.WARN, TAG, "USB1 port list is empty");
                }

                TraceLog.log(Log.INFO, TAG, "USB1 port list : " + usb1PortIdList.toString()
                        + "mUsb1ServiceCount : " + mUsb1ServiceCount);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_REG_AVAIL_SOURCE,
                        "USB1 Port list: " + usb1PortIdList.toString()
                                + "mUsb1ServiceCount : " + mUsb1ServiceCount);

                if (vehicleConfig.getUsbPresence() >= Constants.UsbPresence.USB_2) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_USB_SOURCE_TWO_IS_AVAILABLE);
                    TraceLog.log(Log.INFO, TAG, "Feature USB2 is available");
                    mUsb2ServiceCount = 0;
                    List<String> usb2PortIdList = MediaConnectionManager.getInstance().getUsbPortIdList(USB_GROUP2);
                    if (!usb2PortIdList.isEmpty()) {
                        for (String usb2PortId : usb2PortIdList) {
                            mClassMap.put(USB_MSC2.concat(usb2PortId), new UsbManager(
                                    Constants.SourceType.USB2, USB_MSC2.concat(usb2PortId), usb2PortId));
                            mUsb2ServiceCount++;
                            mClassMap.put(IPOD2.concat(usb2PortId), new IpodManager(
                                    Constants.SourceType.USB2, IPOD2.concat(usb2PortId), usb2PortId));
                            mUsb2ServiceCount++;
                            mClassMap.put(USB_MTP2.concat(usb2PortId), new MtpManager(
                                    Constants.SourceType.USB2, USB_MTP2.concat(usb2PortId), usb2PortId));
                            mUsb2ServiceCount++;
                        }
                        mClassMap.put(USB_PROJECTION2, new ProjectionManager(
                                Constants.SourceType.USB2, USB_PROJECTION2));
                        mUsb2ServiceCount++;
                    } else {
                        TraceLog.log(Log.WARN, TAG, "USB2 port list is empty");
                    }
                    TraceLog.log(Log.INFO, TAG, "USB2 port list : " + usb2PortIdList.toString()
                            + "mUsb2ServiceCount : " + mUsb2ServiceCount);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_REG_AVAIL_SOURCE,
                            "USB2 Port list: " + usb2PortIdList.toString()
                                    + "mUsb2ServiceCount : " + mUsb2ServiceCount);
                }
            }
            mIsServicesRegistered = true;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_FAC_REG_AVAIL_SOURCE, "Reg Services : "
                + mClassMap.keySet().toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get usb service count
     * @param sourceType : service type
     * @return int : service count
     */
    public int getUsbServiceCount(int sourceType) {
        TraceLog.entryLog();
        int usbServiceCount = (sourceType == Constants.SourceType.USB2)
                ? mUsb2ServiceCount : mUsb1ServiceCount;
        TraceLog.log(Log.INFO, TAG, "sourceType : " + sourceType
                + "usbServiceCount :" + usbServiceCount);
        TraceLog.exitLog();
        return usbServiceCount;
    }
}