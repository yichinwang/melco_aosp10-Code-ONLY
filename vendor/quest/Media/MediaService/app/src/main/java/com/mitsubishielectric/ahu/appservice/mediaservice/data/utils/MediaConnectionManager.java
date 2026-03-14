/**
 * @file       MediaConnectionManager.java
 * @brief      MediaConnectionManager class interacts with Connection Management class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Anu
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ONE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DELAY_GET_CMS_BINDER_RETRY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_PID_0117;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_PID_14E;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_PID_4912;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_PID_4916;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_VID_2996;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HUB_VID_424;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.HubType;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INDEX_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP2;

import android.os.Handler;
import android.os.IBinder;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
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
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Instance to keep port Id list of source group.
     */
    private HashMap<String, List<String>> mPortIdListOfSource = new HashMap<>();

    /**
     * @brief Default constructor
     */
    private MediaConnectionManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of MediaConnectionManager.
     * @return MediaConfigManager : Instance of MediaConnectionManager.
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
            setBinder(cmsBinder);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_INIT);
            TraceLog.log(Log.INFO, TAG, "ConnectionManagementServiceManager initialized...");
        } else {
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_PORT, portId);
        TraceLog.log(Log.INFO, TAG, "portId" + portId);
        int sourceType = SourceType.NONE;
        List<String> usb1PortIdList = mPortIdListOfSource.get(USB_GROUP1);
        List<String> usb2PortIdList = mPortIdListOfSource.get(USB_GROUP2);
        if (usb1PortIdList != null && usb1PortIdList.contains(portId)) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_USB1_PORT_LIST);
            sourceType = SourceType.USB1;
        } else if (usb2PortIdList != null && usb2PortIdList.contains(portId)) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_USB2_PORT_LIST);
            sourceType = SourceType.USB2;
        } else {
            if (mCmsManager != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_GET_DVC_LIST);
                List<DeviceInformation> devicesList = mCmsManager.getDevicesByQuery(new DeviceQuery()
                        .isConnected(Constants.ConnectionMethodKey.CONN_USB)
                        .matchExtra(Constants.DeviceInfoKey.USB_HUBPORTNUM, portId));
                MediaHubInfoResult result = mCmsManager.getMediaHubInformation();
                boolean isNotExpectedHub = result != null && !result.isExpectedHub();
                if (devicesList != null && !devicesList.isEmpty() && !isNotExpectedHub) {
                    sourceType = getSourceTypeFromDeviceList(portId, devicesList);
                } else if (isNotExpectedHub) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_HUB_INFO,
                            "expectedVID :" + result.getExpectedVendorId()
                                    + " expectedPID :" + result.getExpectedProductId()
                                    + " actualPID :" + result.getActualProductId()
                                    + " actualVID :" + result.getActualVendorId()
                                    + " isExpectedHub :" + result.isExpectedHub());
                    int hubType = getVehicleModelOfActualHub(result);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_HUB_TYPE, hubType);
                    sourceType = getSourceTypeFromPortId(hubType, portId, result);
                } else {
                    sourceType = getSourceTypeFromHubDescriptors(portId, sourceType);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaConnectionManager getSourceType mCmsManager");
                sourceType = getSourceFromVehicleConfig(portId);
            }
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_SRC_TYPE, sourceType);
        TraceLog.log(Log.INFO, TAG, "Source Type:" + sourceType);
        TraceLog.exitLog();
        return sourceType;
    }

    /**
     * @brief Method to get the source type from media hub descriptor.
     * @param portId : port id.
     * @param sourceType : deviceList.
     * @return sourceType.
     */
    private int getSourceTypeFromHubDescriptors(String portId, int sourceType) {
        TraceLog.entryLog();
        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                "MediaConnectionManager getSourceType devicesList");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_GET_MHD_LIST);
        List<MediaHubDescriptor> mediaHubList = mCmsManager.getMediaHubDescriptors();
        if (mediaHubList != null && !mediaHubList.isEmpty()) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_HUB_LIST,
                    "getSourceType mediaHubList:" + mediaHubList.toString());
            TraceLog.log(Log.INFO, TAG, "getSourceType: mediaHubList:" + mediaHubList.toString());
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_DEVICE_LIST,
                "devicesList:" + devicesList.toString());
        TraceLog.log(Log.INFO, TAG, "devicesList:" + devicesList.toString());
        DeviceInformation dev = devicesList.get(INDEX_ZERO);
        String usbGroup = dev.getExtraData(Constants.DeviceInfoKey.USB_GROUP);
        String usbLoc = dev.getExtraData(Constants.DeviceInfoKey.USB_LOC);
        TraceLog.log(Log.INFO, TAG, "usbGroup:" + usbGroup + "usbLoc:" + usbLoc);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_DEV_INFO,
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
     * @brief Method to setBinder after fw reboot broadcast is received.
     * @param binder : binder object
     */
    public void setBinder(IBinder binder) {
        TraceLog.entryLog();
        if (binder != null) {
            ConnectionManagementServiceManager.setBinder(binder);
            mCmsManager = ConnectionManagementServiceManager.getInstance();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_SET_BINDER_SUCC);

        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaConnectionManager setBinder cmsBinder");
            final Handler handler = new Handler();
            handler.postDelayed(() -> init(), DELAY_GET_CMS_BINDER_RETRY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get portId list of a usb source group
     * @param sourceGroup : usb source group
     * @return List : list of port ids
     */
    public List<String> getUsbPortIdList(String sourceGroup) {
        TraceLog.entryLog();
        List<String> usbPortIdList;
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_USB_PORT_SRC_GP,
                "sourceGroup:" + sourceGroup);
        TraceLog.log(Log.INFO, TAG, "sourceGroup:" + sourceGroup);
        if (mPortIdListOfSource.get(sourceGroup) == null) {
            if (mCmsManager != null) {
                usbPortIdList = getPortIdListFromHubDescriptor(sourceGroup);
                MediaHubInfoResult result = mCmsManager.getMediaHubInformation();
                if (result != null) {
                    if (!result.isExpectedHub()) {
                        usbPortIdList = getPortIdListFromActualHub(result, sourceGroup);
                    }
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_HUB_INFO,
                            " actualPID :" + result.getActualProductId()
                                    + " actualVID :" + result.getActualVendorId()
                                    + " isExpectedHub :" + result.isExpectedHub());
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MediaConnectionManager getUsbPortIdList mCmsManager");
                }
                if (usbPortIdList.isEmpty()) {
                    usbPortIdList = getPortIdListFromVehicleConfig(sourceGroup);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaConnectionManager getPortIdListFromActualHub MediaHubInfoResult");
                usbPortIdList = getPortIdListFromVehicleConfig(sourceGroup);
            }
            if (!usbPortIdList.isEmpty()) {
                mPortIdListOfSource.put(sourceGroup, usbPortIdList);
            }
        } else {
            usbPortIdList = mPortIdListOfSource.get(sourceGroup);
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_USB_PORT_ID_LIST,
                "mediaHubList :" + usbPortIdList.toString());
        TraceLog.log(Log.INFO, TAG, "mediaHubList:" + usbPortIdList.toString());
        TraceLog.exitLog();
        return usbPortIdList;
    }

    /**
     * @brief Method to verify the port list from hub descriptor.
     * @param sourceGroup : source group.
     * @return port id list of the source.
     */
    private List<String> getPortIdListFromHubDescriptor(String sourceGroup) {
        TraceLog.entryLog();
        List<String> usbPortIdList = new ArrayList<>();
        MediaHubDescriptor.Usb usbGroup = (TextUtils.equals(sourceGroup,
                USB_GROUP2)) ? MediaHubDescriptor.Usb.USB2 : MediaHubDescriptor.Usb.USB1;
        List<MediaHubDescriptor> mediaHubList = mCmsManager.getMediaHubDescriptors();
        if (mediaHubList != null && !mediaHubList.isEmpty()) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_USB_PORT_HUB_LIST,
                    "getUsbPortIdList mediaHubList:" + mediaHubList.toString());
            TraceLog.log(Log.INFO, TAG, "getUsbPortIdList : mediaHubList:" + mediaHubList.toString());
            for (int i = 0; i < mediaHubList.size(); i++) {
                //default port 0 is skipped
                if (mediaHubList.get(i).getPort() != DEFAULT_INT_VALUE_ZERO
                        && usbGroup == mediaHubList.get(i).getUsb()) {
                    usbPortIdList.add(String.valueOf(mediaHubList.get(i).getPort()));
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaConnectionManager getSourceType mediaHubList");
            usbPortIdList = getPortIdListFromVehicleConfig(sourceGroup);
        }
        TraceLog.exitLog();
        return usbPortIdList;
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_HUB_TYPE, hubType);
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
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_EXPECTED_HUB_RECEIVED);
        }
        TraceLog.exitLog();
        return hubType;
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_HUB_TYPE, hubType);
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
     * @brief Function to get source type from vehicle config
     * @param portId : port ID
     * @return int : source type
     */
    private int getSourceFromVehicleConfig(String portId) {
        TraceLog.entryLog();
        int sourceType = SourceType.USB1;
        if (MediaConfigManager.getInstance().isValidUsbPort(SourceType.USB2, portId)) {
            sourceType = SourceType.USB2;
        }
        TraceLog.log(Log.INFO, TAG, "Source Type:" + sourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_SRC_FROM_VEH_CONFG, sourceType);
        TraceLog.exitLog();
        return sourceType;

    }

    /**
     * @brief Function to get portId list of a usb source group from vehicle config
     * @param sourceGroup : usb source group
     * @return List : list of port ids
     */
    List<String> getPortIdListFromVehicleConfig(String sourceGroup) {
        TraceLog.entryLog();
        int sourceType = (TextUtils.equals(sourceGroup, USB_GROUP1)) ? SourceType.USB1 : SourceType.USB2;
        TraceLog.log(Log.INFO, TAG, "getPortIdListFromVehicleConfig : Source Type:" + sourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MED_CONN_MGR_GET_PORT_ID_LIST_FROM_VEH_CONFG, sourceType);
        List<String> correctedPortIdList = new ArrayList<>();
        List<String> usbPortIdList = MediaConfigManager.getInstance().getValidUsbPorts(sourceType);
        if (usbPortIdList != null && !usbPortIdList.isEmpty()) {
            for (String port : usbPortIdList) {
                correctedPortIdList.add(getCorrectedPortNo(port));
            }
        }
        TraceLog.exitLog();
        return correctedPortIdList;

    }

    /**
     * @brief This method used to get port number
     * @param receivedPortNo : port number from volume info
     * @return String : port number
     */
    public String getCorrectedPortNo(String receivedPortNo) {
        TraceLog.entryLog();
        String correctedPortNo = EMPTY_STRING;
        if (receivedPortNo != null) {
            int index = receivedPortNo.indexOf('.');
            if (index != INVALID_VALUE
                    && index < (receivedPortNo.length() - DEFAULT_INT_VALUE_ONE)) {
                correctedPortNo = String.valueOf(receivedPortNo.charAt(index + DEFAULT_INT_VALUE_ONE));
            }
        }
        TraceLog.log(Log.INFO, TAG, "receivedPortNo : " + receivedPortNo);
        TraceLog.log(Log.INFO, TAG, "correctedPortNo : " + correctedPortNo);
        TraceLog.exitLog();
        return correctedPortNo;
    }
}
