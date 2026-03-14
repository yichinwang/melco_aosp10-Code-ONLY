/**
 * @file       MediaConnectionManager.java
 * @brief      MediaConnectionManager class interacts with Connection Management class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Anu
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_PID_0117;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_PID_14E;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_PID_4912;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_PID_4916;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_VID_2996;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_VID_424;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HubType;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INDEX_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP2;

import android.os.Handler;
import android.os.IBinder;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mtpservice.MtpServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient.MtpServiceClient;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MediaConnectionManager {
    /**
     * Member variable to hold the static instance of MediaConnectionManager.
     */
    private static MediaConnectionManager sInstance;
    /**
     * Instance of ConnectionManagementService.
     */
    private ConnectionManagementServiceManager mCmsManager;

    /**
     * Member variable to keep list of port numbers for the source USB1
     */
    private List<String> mUsb1PortList = new ArrayList<>();

    /**
     * Member variable to keep list of port numbers for the source USB2
     */
    private List<String> mUsb2PortList = new ArrayList<>();
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * @brief Default constructor
     */

    private MediaConnectionManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of MediaConnectionManager.
     * @return MediaConnectionManager : Instance of MediaConnectionManager.
     */
    public static synchronized MediaConnectionManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaConnectionManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize Media Connection Manager
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder cmsBinder
                    = extSrvManager.getService(Const.CMS_SERVICE);
            if (cmsBinder != null) {
                mUsb1PortList.clear();
                mUsb2PortList.clear();
                ConnectionManagementServiceManager.setBinder(cmsBinder);
                mCmsManager = ConnectionManagementServiceManager.getInstance();
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_MED_CONN_MGR_INIT_CMS_BIND);
                TraceLog.log(Log.INFO, TAG, "mCmsManager initialized for MTP service");
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaConnectionManager init cmsBinder");
                TraceLog.log(Log.ERROR, TAG, "cmsBinder object is null, Retry to get binder!");
                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        init();
                    }
                }, MtpServiceConstants.DELAY_GET_CMS_BINDER_RETRY);
            }
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MED_CONN_MGR_INIT);
            TraceLog.log(Log.INFO, TAG, "ConnectionManagementServiceManager initialized...");
        } else {
            TraceLog.log(Log.ERROR, TAG, "extSrvManager object is null for MtpService");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaConnectionManager init extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get source type from port id
     * @param portId : port id
     * @return int : source type
     */
    public int getSourceType(String portId) {
        TraceLog.entryLog();
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MED_CONN_MGR_GET_SRC_TYPE_PORT, portId);
        TraceLog.log(Log.INFO, TAG, "portId" + portId);
        int sourceType = SourceType.USB1;
        if (mUsb1PortList.contains(portId)) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MED_CONN_MGR_GET_SRC_USB1,
                    "USB1 list:" + Arrays.toString(mUsb1PortList.toArray()));
            sourceType = SourceType.USB1;
        } else if (mUsb2PortList.contains(portId)) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MED_CONN_MGR_GET_SRC_USB2,
                    "USB2 list:" + Arrays.toString(mUsb2PortList.toArray()));
            sourceType = SourceType.USB2;
        } else {
            if (mCmsManager != null) {
                mLogUtility.info(MtpServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_GET_DVC_LIST);
                MediaHubInfoResult result = mCmsManager.getMediaHubInformation();
                boolean isNotExpectedHub = result != null && !result.isExpectedHub();
                List<DeviceInformation> devicesList = mCmsManager.getDevicesByQuery(new DeviceQuery()
                        .isConnected(Constants.ConnectionMethodKey.CONN_USB)
                        .matchExtra(Constants.DeviceInfoKey.USB_HUBPORTNUM, portId));
                if (devicesList != null && !devicesList.isEmpty() && !isNotExpectedHub) {
                    sourceType = getSourceTypeFromDeviceList(portId, devicesList);
                } else if (isNotExpectedHub) {
                    mLogUtility.info(MtpServiceLogIds.MEDIA_MTP_SRV_MED_CONN_MGR_HUB_INFO,
                            " actualPID :" + result.getActualProductId()
                                    + " actualVID :" + result.getActualVendorId()
                                    + " isExpectedHub :" + result.isExpectedHub());
                    int hubType = getVehicleModelOfActualHub(result);
                    mLogUtility.info(MtpServiceLogIds.MEDIA_MTP_SRV_MED_CONN_MGR_HUB_TYPE, hubType);
                    sourceType = getSourceTypeFromPortId(hubType, portId, result);
                } else {
                    sourceType = getSourceTypeFromHubDescriptors(portId, sourceType);
                }
            } else {
                TraceLog.log(Log.ERROR, TAG, "mCmsManager object is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaConnectionManager getSourceType mCmsManager");
                sourceType = getSourceFromVehicleConfig(portId);
            }
            updateUsbPortListOfSource(portId, sourceType);
        }
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MED_CONN_MGR_GET_SRC_TYPE_SRC_TYPE, sourceType);
        TraceLog.log(Log.INFO, TAG, "Source Type:" + sourceType);
        TraceLog.exitLog();
        return sourceType;
    }

    /**
     * @brief Method to update usb port list of sources
     * @param portId : port id
     * @return int : source type
     */
    private void updateUsbPortListOfSource(String portId, int sourceType) {
        TraceLog.entryLog();
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MED_CONN_MGR_UPDT_USB_PORT_LIST,
                "portId:" + portId + "sourceType:" + sourceType);
        if (portId != null) {
            if (sourceType == SourceType.USB2) {
                mUsb2PortList.add(portId);
            } else {
                mUsb1PortList.add(portId);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the source type from media hub descriptor.
     * @param portId : port id.
     * @param sourceType : deviceList.
     * @return sourceType.
     */
    private int getSourceTypeFromHubDescriptors(String portId, int sourceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, TAG, "devicesList object is null");
        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                "MediaConnectionManager getSourceType devicesList");
        mLogUtility.info(MtpServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_GET_MHD_LIST);
        List<MediaHubDescriptor> mediaHubList = mCmsManager.getMediaHubDescriptors();
        if (mediaHubList != null && !mediaHubList.isEmpty()) {
            mLogUtility.info(MtpServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_HUB_LIST,
                    "mediaHubList:" + mediaHubList.toString());
            TraceLog.log(Log.INFO, TAG, "mediaHubList:" + mediaHubList.toString());
            for (int i = 0; i < mediaHubList.size(); i++) {
                if (TextUtils.equals(portId, String.valueOf(mediaHubList.get(i).getPort()))) {
                    if (mediaHubList.get(i).getUsb() == MediaHubDescriptor.Usb.USB2) {
                        sourceType = SourceType.USB2;
                    } else {
                        sourceType = SourceType.USB1;
                    }
                    break;
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "mediaHubList object is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaConnectionManager getSourceType mediaHubList");
            sourceType  = getSourceFromVehicleConfig(portId);
        }
        TraceLog.exitLog();
        return sourceType;
    }

    /**
     * @brief Method to get the source type from device list.
     * @param portId : port id.
     * @param devicesList : deviceList.
     * @return sourceType.
     */
    private int getSourceTypeFromDeviceList(String portId, List<DeviceInformation> devicesList) {
        TraceLog.entryLog();
        int sourceType;
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MED_CONN_MGR_GET_SRC_TYPE_DEVICE_LIST,
                "devicesList:" + devicesList.toString());
        TraceLog.log(Log.INFO, TAG, "devicesList:" + devicesList.toString());
        DeviceInformation dev = devicesList.get(INDEX_ZERO);
        String usbGroup = dev.getExtraData(Constants.DeviceInfoKey.USB_GROUP);
        String usbLoc = dev.getExtraData(Constants.DeviceInfoKey.USB_LOC);
        TraceLog.log(Log.INFO, TAG, "usbGroup:" + usbGroup + "usbLoc:" + usbLoc);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MED_CONN_MGR_GET_SRC_TYPE_DEV_INFO,
                "usbGroup:" + usbGroup + "usbLoc:" + usbLoc);
        if (TextUtils.equals(usbGroup, USB_GROUP1)) {
            sourceType = SourceType.USB1;
        } else if (TextUtils.equals(usbGroup, USB_GROUP2)) {
            sourceType = SourceType.USB2;
        } else {
            sourceType = getSourceFromVehicleConfig(portId);
        }
        TraceLog.exitLog();
        return sourceType;
    }

    /**
     * @brief Method to get the source type from port id.
     * @param hubType : hub type.
     * @param portId : source group.
     * @param result : MediaHubInfoResult.
     * @return hub list information.
     */
    private int getSourceTypeFromPortId(int hubType, String portId, MediaHubInfoResult result) {
        TraceLog.entryLog();
        mLogUtility.info(MtpServiceLogIds.MEDIA_MTP_SRV_MED_CONN_MGR_HUB_TYPE, hubType);
        int sourceType = SourceType.NONE;
        List<String> usb1PortList = getPortIdListFromActualHub(result, USB_GROUP1);
        List<String> usb2PortList = getPortIdListFromActualHub(result, USB_GROUP2);
        if (!usb1PortList.isEmpty() && usb1PortList.contains(portId)) {
            sourceType = SourceType.USB1;
        } else if (!usb2PortList.isEmpty() && usb2PortList.contains(portId)) {
            sourceType = SourceType.USB2;
        } else {
            TraceLog.log(TAG, "getSourceTypeFromPortId: invalid source type");
        }
        TraceLog.exitLog();
        return sourceType;
    }

    /**
     * @brief Method to get current port list from information from actual hub.
     * @param result : media hub info result.
     * @param sourceGroup : source group.
     * @return list of usb string.
     */
    private List<String> getPortIdListFromActualHub(MediaHubInfoResult result, String sourceGroup) {
        TraceLog.entryLog();
        List<String> correctedPortIdList = new ArrayList<>();
        int hubType = getVehicleModelOfActualHub(result);
        mLogUtility.info(MtpServiceLogIds.MEDIA_MTP_SRV_MED_CONN_MGR_HUB_TYPE, hubType);
        switch (hubType) {
            case HubType.VID_2996_PID_0117:
                if (sourceGroup.equals(USB_GROUP1)) {
                    correctedPortIdList.add("3");
                } else if (sourceGroup.equals(USB_GROUP2)) {
                    correctedPortIdList.add("2");
                } else {
                    TraceLog.log(TAG, "portPortListFromGroup: TORO invalid group");
                }
                break;
            case HubType.VID_0424_PID_4912:
                if (sourceGroup.equals(USB_GROUP1)) {
                    correctedPortIdList.add("1");
                } else {
                    TraceLog.log(TAG, "portPortListFromGroup: BEV_500 invalid group");
                }
                break;
            case HubType.VID_0424_PID_4916:
                if (sourceGroup.equals(USB_GROUP1)) {
                    correctedPortIdList.add("2");
                    correctedPortIdList.add("4");
                } else if (sourceGroup.equals(USB_GROUP2)) {
                    correctedPortIdList.add("1");
                    correctedPortIdList.add("3");
                } else {
                    TraceLog.log(TAG, "portPortListFromGroup: G_CHEROKEE invalid group");
                }
                break;
            case HubType.VID_2996_PID_014E:
                if (sourceGroup.equals(USB_GROUP1)) {
                    correctedPortIdList.add("3");
                    correctedPortIdList.add("4");
                } else {
                    TraceLog.log(TAG, "portPortListFromGroup: COMPASS invalid group");
                }
                break;
            default:
                TraceLog.log(TAG, "portPortListFromGroup: action not handled");
                break;
        }
        TraceLog.exitLog();
        return correctedPortIdList;
    }

    /**
     * @brief Method to get current port information.
     * @param result : media hub info result.
     * @return list of usb string.
     */
    private int getVehicleModelOfActualHub(MediaHubInfoResult result) {
        TraceLog.entryLog();
        int hubType = Constants.INVALID_DEVICE_ID;
        if (result != null && !result.isExpectedHub()) {
            int actualProductId = result.getActualProductId();
            int actualVendorId = result.getActualVendorId();
            if (HUB_VID_2996 == actualVendorId && HUB_PID_0117 == actualProductId) {
                hubType = HubType.VID_2996_PID_0117;
            } else if (HUB_VID_424 == actualVendorId && HUB_PID_4912 == actualProductId) {
                hubType = HubType.VID_0424_PID_4912;
            } else if (HUB_VID_424 == actualVendorId && HUB_PID_4916 == actualProductId) {
                hubType = HubType.VID_0424_PID_4916;
            } else if (HUB_VID_2996 == actualVendorId && HUB_PID_14E == actualProductId) {
                hubType = HubType.VID_2996_PID_014E;
            } else {
                TraceLog.log(Log.WARN, TAG, "getPortIdListFromActualHub: event not handled");
            }
        } else {
            mLogUtility.info(MtpServiceLogIds.MEDIA_MTP_SRV_MED_CONN_MGR_EXPECTED_HUB_RECEIVED);
        }
        TraceLog.exitLog();
        return hubType;
    }

    /**
     * @brief Function to get source type from vehicle config
     * @param portId : port ID
     * @return int : source type
     */
    private int getSourceFromVehicleConfig(String portId) {
        TraceLog.entryLog();
        int sourceType = SourceType.USB1;
        MtpServiceClient mtpServiceClient = MtpServiceClient.getInstance();
        if (mtpServiceClient.isValidUsbPort(SourceType.USB2, portId)) {
            sourceType =  SourceType.USB2;
        }
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MED_CONN_MGR_GET_SRC_FROM_VEH_CNFG, sourceType);
        TraceLog.log(Log.INFO, TAG, "Source Type:" + sourceType);
        TraceLog.exitLog();
        return sourceType;

    }
}