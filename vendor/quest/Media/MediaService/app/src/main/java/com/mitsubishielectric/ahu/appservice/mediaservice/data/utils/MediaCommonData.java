/**
 * @file        MediaCommonData.java
 * @brief       This file contains the common information about all sources.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.IPOD1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.IPOD2;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.USB_MSC1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.USB_MSC2;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.USB_MTP1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ServiceType.USB_MTP2;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP2;

import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;

/**
 * @brief Class for handling the common information about all sources.
 */
public class MediaCommonData {

    /**
     * Member variable for keeping the instance of MediaCommonData
     */
    private static MediaCommonData sInstance;

    /**
     * Member variable for keeping current source.
     */
    private int mCurrentSource;

    /**
     * Member variable to keep current active audio source id.
     */
    private int mCurrentActiveAudioSourceId;

    /**
     * Member variable for keeping current source action
     */
    private int mCurrentAudioSouceAction;

    /**
     * Member variable for keeping ipod A2dp connection status
     */
    private HashMap<String, Integer> mIpodA2dpConnectionStatus;

    /**
     * Member variable for keeping iPod HFP connection status
     */
    private HashMap<String, Integer> mIpodHfpConnectionStatus;

    /**
     * Member variable for keeping port device details
     */
    private HashMap<String, DeviceConnectionInfo> mUsbPortDeviceConnectionInfo = new HashMap<>();

    /**
     * Member variable to keep current active portId.
     */
    private String mCurrentUsb1ActivePortId = Constants.EMPTY_STRING;

    /**
     * Member variable to keep current active portId.
     */
    private String mCurrentUsb2ActivePortId = Constants.EMPTY_STRING;

    /**
     * Member variable for keeping the value of Usb DeviceType.
     */
    private int mUsb1DeviceType;

    /**
     * Member variable for keeping the value of Usb DeviceType.
     */
    private int mUsb2DeviceType;

    /**
     * Member variable to keep the last connected usb source type in IGN off state
     */
    private int mLastConnectedUsbSourceType = Constants.SourceType.NONE;

    /**
     * Member variable to keep the last active service type.
     */
    private String mLastActiveServiceType = Constants.ServiceType.INVALID;

    /**
     * Member variable for keeping the singleton instance of MediaServiceSharedPrefs
     */
    private MediaServiceSharedPrefs mMediaServiceSharedPrefs =  MediaServiceSharedPrefs.getInstance();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store theme mode.
     */
    private int mThemeMode;

    /**
     * @brief Default private constructor.
     */
    private MediaCommonData() {
        TraceLog.entryLog();
        mIpodA2dpConnectionStatus = new HashMap<>();
        mIpodHfpConnectionStatus = new HashMap<>();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static synchronized MediaCommonData getMediaCommonData() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaCommonData();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to set current source.
     * @param currentSource : current source.
     */
    public  void setCurrentSource(int currentSource) {
        TraceLog.entryLog();
        mCurrentSource = currentSource;
        TraceLog.log(Log.INFO, TAG, "mCurrentSource" + mCurrentSource);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current source.
     * @return int : current source.
     */
    public int getCurrentSource() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCurrentSource;
    }

    /**
     * @brief Method to get the ipod A2dp connection status
     * @param portId : port id
     * @return int : connection status
     */
    public int getIpodA2dpConnectionStatus(String portId) {
        TraceLog.entryLog();
        int status = Constants.IpodA2DpConnectionStatus.DISCONNECTED;
        if (mIpodA2dpConnectionStatus.containsKey(portId)) {
            status = mIpodA2dpConnectionStatus.get(portId);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get the ipod A2dp connection status
     * @param sourceType : source type
     * @return int : connection status
     */
    public int getIpodA2dpConnectionStatus(int sourceType) {
        TraceLog.entryLog();
        int status = Constants.IpodA2DpConnectionStatus.DISCONNECTED;
        String currentActivePort = getCurrentActiveUsbPortId(sourceType);
        if (mIpodA2dpConnectionStatus.containsKey(currentActivePort)) {
            status = mIpodA2dpConnectionStatus.get(currentActivePort);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get the iPod HFP connection status
     * @param sourceType : source type
     * @return int : connection status
     */
    public int getIpodHfpConnectionStatus(int sourceType) {
        TraceLog.entryLog();
        int status = Constants.IpodHfpConnectionStatus.DISCONNECTED;
        String currentActivePort = getCurrentActiveUsbPortId(sourceType);
        if (mIpodHfpConnectionStatus.containsKey(currentActivePort)) {
            status = mIpodHfpConnectionStatus.get(currentActivePort);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to set the ipod A2dp connection status
     * @param portId : port id
     * @param status : connection status
     */
    public void setIpodA2dpConnectionStatus(String portId, int status) {
        TraceLog.entryLog();
        mIpodA2dpConnectionStatus.put(portId, status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the ipod A2dp connection status
     * @param usbPort : port id
     * @param connectionStatus : connection status
     */
    public void setIpodHfpConnectionStatus(String usbPort, int connectionStatus) {
        TraceLog.entryLog();
        mIpodHfpConnectionStatus.put(usbPort, connectionStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current active audio source id.
     * @param activeAudioSource : current active source
     * @param action : current source
     */
    public void setCurrentAudioActiveSourceInfo(int activeAudioSource, int action) {
        TraceLog.entryLog();
        mCurrentActiveAudioSourceId = activeAudioSource;
        mCurrentAudioSouceAction = action;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return current active audio source id.
     * @return int : active source
     */
    public int getCurrentActiveAudioSourceId() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCurrentActiveAudioSourceId;
    }

    /**
     * @brief Method to return current audio source action.
     * @return int : audio source action
     */
    public int getCurrentAudioSouceAction() {
        return mCurrentAudioSouceAction;
    }

    /**
     * @brief Method to get  PortDeviceConnectionInfo of usb1
     * @return HashMap : port id device connection info details
     */
    public HashMap<String, DeviceConnectionInfo> getUsbDeviceConnectionInfo() {
        return mUsbPortDeviceConnectionInfo;
    }

    /**
     * @brief Method to add usb deviceConnectionInfo
     * @param deviceConnectionInfo : device connection info
     */
    public void addUsbDeviceConnectionInfo(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        if (mUsbPortDeviceConnectionInfo != null && deviceConnectionInfo != null) {
            String portId = deviceConnectionInfo.getPortId();
            if (portId != null && !TextUtils.isEmpty(portId)) {
                if (!mUsbPortDeviceConnectionInfo.containsKey(portId)) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_USB_DEVICE_ADDED, portId);
                    mUsbPortDeviceConnectionInfo.put(portId, deviceConnectionInfo);
                } else {
                    TraceLog.log(Log.INFO, TAG, "The port id is already available in list");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_PORT_ID_IS_AVAILABLE, portId);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "portId");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mUsbPortDeviceConnectionInfo or deviceConnectionInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove usb deviceConnectionInfo
     * @param deviceConnectionInfo : device connection info
     */
    public void removeUsbDeviceConnectionInfo(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        if (deviceConnectionInfo != null
                && mUsbPortDeviceConnectionInfo != null
                && !mUsbPortDeviceConnectionInfo.isEmpty()) {
            String portId = deviceConnectionInfo.getPortId();
            if (portId != null && !TextUtils.isEmpty(portId)) {
                if (mUsbPortDeviceConnectionInfo.containsKey(portId)) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_USB_DEVICE_REMOVED, portId);
                    mUsbPortDeviceConnectionInfo.remove(portId);
                } else {
                    TraceLog.log(Log.INFO, TAG, "The port id is not available in list");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_PORT_ID_IS_NOT_AVAILABLE, portId);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "The port id is null or empty: " + portId);
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "portId");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mUsbPortDeviceConnectionInfo or deviceConnectionInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get  current active port Id of usb1
     * @param sourceType : source type
     * @return String : current active port id
     */
    public String getCurrentActiveUsbPortId(int sourceType) {
        TraceLog.entryLog();
        String currentActivePortId;
        if (sourceType == Constants.SourceType.USB1) {
            currentActivePortId = mCurrentUsb1ActivePortId;
        } else if (sourceType == Constants.SourceType.USB2) {
            currentActivePortId = mCurrentUsb2ActivePortId;
        } else {
            currentActivePortId = Constants.EMPTY_STRING;
        }
        TraceLog.log(Log.INFO, TAG, "Active port id of source : "
                + sourceType + "is: " + currentActivePortId);
        mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_GET_ACTIVE_PORT_ID_OF_SOURCE,
                "currentActivePortId : " + currentActivePortId + ", source : " + sourceType);
        TraceLog.exitLog();
        return currentActivePortId;
    }

    /**
     * @brief Method to set current active port id of usb
     * @param sourceType : source type
     * @param currentActivePortId : previous active port id
     */
    public void setCurrentActiveUsbPortId(int sourceType, String currentActivePortId) {
        TraceLog.entryLog();
        if (sourceType == Constants.SourceType.USB1) {
            mCurrentUsb1ActivePortId = currentActivePortId;
        } else if (sourceType == Constants.SourceType.USB2) {
            mCurrentUsb2ActivePortId = currentActivePortId;
        } else {
            TraceLog.log(Log.INFO, TAG, "Source type is not valid: " + sourceType);
        }
        TraceLog.log(Log.INFO, TAG, "Set active port id of source : "
                + sourceType + "is: " + currentActivePortId);
        mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_SET_ACTIVE_PORT_ID_OF_SOURCE,
                "currentActivePortId : " + currentActivePortId + ", source : " + sourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update  active port id of usb
     * @param addedDevConnectInfo : connected dev info
     */
    public void updateActiveUsbPortIdOnConnection(DeviceConnectionInfo addedDevConnectInfo) {
        TraceLog.entryLog();
        if (addedDevConnectInfo != null) {
            int sourceType = addedDevConnectInfo.getSourceType();
            String portId = addedDevConnectInfo.getPortId();
            int deviceType = addedDevConnectInfo.getDeviceType();
            DeviceConnectionInfo deviceConnectInfoOtherPort = getNextAvailablePortConnectionInfo(
                    sourceType, portId);
            if (deviceConnectInfoOtherPort == null) {
                setCurrentActiveUsbPortId(sourceType, portId);
                setUsbDeviceType(sourceType, deviceType);
                setLastUsbDeviceTypeToSharedPref(sourceType, deviceType);
                setLastConnectedUsbSourceType(sourceType);
                TraceLog.log(Log.INFO, TAG,
                        "Active port id updated on connection : "
                        + sourceType + "is: " + portId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_ACTIVE_PORT_ID_UPDATED_ON_CONNECTION,
                        "portId : " + portId + ", source :" + sourceType);
            } else {
                TraceLog.log(Log.WARN, TAG, "Active port id not changed for sourceType : "
                        + sourceType + "port: " + portId);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "updateActiveUsbPortIdOnConnection connectedDevConnectInfo is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update  active port id of usb
     * @param removedDevConnectInfo : removed dev info
     */
    public void updateActiveUsbPortIdOnDisconnection(DeviceConnectionInfo removedDevConnectInfo) {
        TraceLog.entryLog();
        if (removedDevConnectInfo != null) {
            int sourceType = removedDevConnectInfo.getSourceType();
            String portId = removedDevConnectInfo.getPortId();
            DeviceConnectionInfo deviceConnectInfoOtherPort = getNextAvailablePortConnectionInfo(
                    sourceType, portId);
            if (deviceConnectInfoOtherPort != null) {
                String currentActivePort = getCurrentActiveUsbPortId(sourceType);
                String nextAvailablePort = deviceConnectInfoOtherPort.getPortId();
                int nextAvailableDevType = deviceConnectInfoOtherPort.getDeviceType();
                if (!isProjectionDevice(nextAvailableDevType)
                        && TextUtils.equals(currentActivePort, portId)
                        && !TextUtils.isEmpty(nextAvailablePort)) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_SET_ACTIVE_PORT_ID,
                            " updateActiveUsbPortIdOnDisconnection " + "nextAvailablePort : "
                                    + nextAvailablePort + ", source : " + sourceType);
                    setCurrentActiveUsbPortId(sourceType, nextAvailablePort);
                    setUsbDeviceType(sourceType, nextAvailableDevType);
                    setLastUsbDeviceTypeToSharedPref(sourceType, nextAvailableDevType);
                    setLastConnectedUsbSourceType(sourceType);
                    TraceLog.log(Log.INFO, TAG, "Active port id updated on disconnection :"
                            + sourceType + "is:" + nextAvailablePort);
                    mLogUtility.info(MediaServiceLogIds
                                    .MEDIA_COMMON_DATA_ACTIVE_PORT_ID_UPDATED_ON_DISCONNECTION,
                            "other portId : " + deviceConnectInfoOtherPort.getPortId()
                                    + ", other source : " + deviceConnectInfoOtherPort.getSourceType());
                } else {
                    mLogUtility.info(MediaServiceLogIds
                                    .MEDIA_COMMON_DATA_ACTIVE_PORT_ID_NOT_UPDATED_ON_DISCONNECTION,
                            "other portId : " + deviceConnectInfoOtherPort.getPortId()
                                    + ", other source : " + deviceConnectInfoOtherPort.getSourceType());
                }
            } else {
                setCurrentActiveUsbPortId(sourceType, EMPTY_STRING);
                setUsbDeviceType(sourceType, Constants.DeviceType.MSC);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "updateActiveUsbPortIdOnDisconnection removedDevConnectInfo is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update  active port id on projection connection
     * @param addedDevConnectInfo : connected dev info
     */
    public void updateActiveUsbPortIdOnProjectionAttach(DeviceConnectionInfo addedDevConnectInfo) {
        TraceLog.entryLog();
        if (addedDevConnectInfo != null) {
            int sourceType = addedDevConnectInfo.getSourceType();
            String portId = addedDevConnectInfo.getPortId();
            int deviceType = addedDevConnectInfo.getDeviceType();
            mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_ACTIVE_PORT_ID_UPDATED_ON_CONNECTION,
                    "portId : " + portId + ", source :" + sourceType);
            setCurrentActiveUsbPortId(sourceType, portId);
            setUsbDeviceType(sourceType, deviceType);
            setLastUsbDeviceTypeToSharedPref(sourceType, deviceType);
            setLastConnectedUsbSourceType(sourceType);

        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "updateActiveUsbPortIdOnConnection connectedDevConnectInfo is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update  active port id on projection disconnection
     * @param removedDevConnectInfo : removed dev info
     */
    public void updateActiveUsbPortIdOnProjectionDetach(DeviceConnectionInfo removedDevConnectInfo) {
        TraceLog.entryLog();
        updateActiveUsbPortIdOnDisconnection(removedDevConnectInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get port ready status
     * @param sourceType : source type
     * @param portId : connected/disconnected port id
     * @return boolean : true/false
     */
    public boolean isHandleConnection(int sourceType, String portId) {
        TraceLog.entryLog();
        boolean status = (getNextAvailablePortConnectionInfo(sourceType, portId) == null);
        TraceLog.log(Log.INFO, TAG, "isHandleConnection : status: " + status);
        mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_HANDLE_CONN_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get next available port
     * @param sourceType : source type
     * @param portId : connected/disconnected port
     * @return String : connected active port id
     */
    public DeviceConnectionInfo getNextAvailablePortConnectionInfo(int sourceType, String portId) {
        String sourceGroup = (sourceType == Constants.SourceType.USB1) ? USB_GROUP1 : USB_GROUP2;
        List<String> usbPortIdList = MediaConnectionManager.getInstance().getUsbPortIdList(sourceGroup);
        DeviceConnectionInfo deviceConnectionInfo = null;
        for (String usbPortId : usbPortIdList) {
            if (!TextUtils.equals(usbPortId, portId)
                    && mUsbPortDeviceConnectionInfo.get(usbPortId) != null) {
                deviceConnectionInfo = mUsbPortDeviceConnectionInfo.get(usbPortId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_NEXT_PORT_DEVICE_CONN_AVAILABLE);
                break;
            }
        }
        TraceLog.log(Log.INFO, TAG, "deviceConnectionInfo: " + deviceConnectionInfo);
        TraceLog.exitLog();
        return deviceConnectionInfo;
    }

    /**
    * @brief Method to get default port Id of usb source
    * @param sourceType : source type
    * @return String : default port id
    */
    public String getUsbDefaultPortId(int sourceType) {
        TraceLog.entryLog();
        String defaultPortId = Constants.EMPTY_STRING;
        String sourceGroup = (sourceType == Constants.SourceType.USB1) ? USB_GROUP1 : USB_GROUP2;
        List<String> usbPortIdList = MediaConnectionManager.getInstance().getUsbPortIdList(sourceGroup);
        if (!usbPortIdList.isEmpty()) {
            defaultPortId = usbPortIdList.get(Constants.INDEX_ZERO);
        }
        TraceLog.exitLog();
        return defaultPortId;
    }

    /**
     * @brief Method to validate service type
     * @param serviceType : service type
     * @return String : source key
     */
    public String validateUsbServiceType(String serviceType) {
        TraceLog.entryLog();
        String correctedServiceType;
        switch (serviceType) {
            case USB_MSC1:
            case USB_MTP1:
            case IPOD1:
                String usb1PortId = getUsbPortId(Constants.SourceType.USB1);
                correctedServiceType = serviceType.concat(usb1PortId);
                break;
            case USB_MSC2:
            case USB_MTP2:
            case IPOD2:
                String usb2PortId = getUsbPortId(Constants.SourceType.USB2);
                correctedServiceType = serviceType.concat(usb2PortId);
                break;
            default:
                correctedServiceType = serviceType;
                break;

        }
        TraceLog.log(Log.INFO, TAG, "correctedServiceType" + correctedServiceType);
        TraceLog.exitLog();
        return correctedServiceType;
    }

    /**
     * @brief Method to get usb1DeviceType
     * @return int : usb1DeviceType
     */
    public int getUsbDeviceType(int sourceType) {
        int usbDeviceType;
        if (sourceType == Constants.SourceType.USB1) {
            usbDeviceType = mUsb1DeviceType;
        } else if (sourceType == Constants.SourceType.USB2) {
            usbDeviceType = mUsb2DeviceType;
        } else {
            usbDeviceType = Constants.DeviceType.NONE;
        }
        return usbDeviceType;
    }

    /**
     * @brief Method to set usb device type
     * @param sourceType : source type
     * @param usbDeviceType : usb device type
     */
    public void setUsbDeviceType(int sourceType, int usbDeviceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_SET_ACTIVE_USB_TYPE, " setUsbDeviceType   "
                + "sourceType : " + sourceType + ", usbDeviceType : " + usbDeviceType);
        if (sourceType == Constants.SourceType.USB1) {
            mUsb1DeviceType = usbDeviceType;
        } else if (sourceType == Constants.SourceType.USB2) {
            mUsb2DeviceType = usbDeviceType;
        } else {
            //DO nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set last usb device type to shared pref
     * @param sourceType : source type
     * @param usbDeviceType : usb device type
     */
    public void setLastUsbDeviceTypeToSharedPref(int sourceType, int usbDeviceType) {
        TraceLog.entryLog();
        if (sourceType == Constants.SourceType.USB1) {
            mMediaServiceSharedPrefs.setSharedPrefInt(Constants.SharedPrefKeys.PREF_KEY_LAST_USB1_DEV_TYPE,
                    mUsb1DeviceType);
        } else if (sourceType == Constants.SourceType.USB2) {
            mMediaServiceSharedPrefs.setSharedPrefInt(Constants.SharedPrefKeys.PREF_KEY_LAST_USB2_DEV_TYPE,
                    mUsb2DeviceType);
        } else {
            //DO nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get last connected service type
     * @return int : last connected source type
     */
    public int getLastConnectedUsbSourceType() {
        return mLastConnectedUsbSourceType;
    }

    /**
     * @brief Method to set last connected service type
     * @param lastConnectedUsbSourceType : last connected usb type
     */
    public void setLastConnectedUsbSourceType(int lastConnectedUsbSourceType) {
        mLastConnectedUsbSourceType = lastConnectedUsbSourceType;
    }

    /**
     * @brief Method to get usb port id
     * @param sourceType : source type
     * @return String : usb port id
     */
    private String getUsbPortId(int sourceType) {
        TraceLog.entryLog();
        String usbPortId = getCurrentActiveUsbPortId(sourceType);
        if (TextUtils.isEmpty(usbPortId)) {
            usbPortId = getUsbDefaultPortId(sourceType);
        }
        TraceLog.exitLog();
        return usbPortId;
    }

    /**
     * @brief Method to get last active service type
     * @return String : last active service type
     */
    public String getLastActiveServiceType() {
        mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_SET_GET_LAST_ACTIVE_SERVICE_TYPE,
                "GET:" + mLastActiveServiceType);
        return mLastActiveServiceType;
    }

    /**
     * @brief Method to set last active service type
     * @param lastActiveServiceType : last active service type
     */
    public void setLastActiveServiceType(String lastActiveServiceType) {
        TraceLog.entryLog();
        mLastActiveServiceType = lastActiveServiceType;
        mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_SET_GET_LAST_ACTIVE_SERVICE_TYPE,
                "SET:" + lastActiveServiceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set last active service type
     * @param lastActiveServiceType : last active service type
     */
    public void setLastActiveServiceTypeToSharedPref(String lastActiveServiceType) {
        TraceLog.entryLog();
        mLastActiveServiceType = lastActiveServiceType;
        mMediaServiceSharedPrefs.setSharedPrefString(Constants.SharedPrefKeys.PREF_KEY_LAST_SRV_TYPE,
                lastActiveServiceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_COMMON_DATA_SET_GET_LAST_ACTIVE_SERVICE_TYPE,
                "SET:" + lastActiveServiceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get projection device status
     * @param deviceType : device type
     */
    public boolean isProjectionDevice(int deviceType) {
        TraceLog.entryLog();
        boolean isProjectionDevice = false;
        if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_AA
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_AA
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
            isProjectionDevice = true;
        }
        TraceLog.exitLog();
        mLogUtility.info(MediaServiceLogIds
                        .MEDIA_COMMON_DATA_IS_PROJECTION_DEVICE, isProjectionDevice);
        return isProjectionDevice;
    }

    /**
     * @brief Method to get the a2dp connected Ipod status
     * @return boolean : A2dp connection status
     */
    public boolean isA2dpConnected() {
        TraceLog.entryLog();
        int a2dpConnectedStatusUsb1 = getIpodA2dpConnectionStatus(Constants.SourceType.USB1);
        int a2dpConnectedStatusUsb2 = getIpodA2dpConnectionStatus(Constants.SourceType.USB2);
        boolean isA2dpConnected = Constants.CONST_FALSE;
        if (a2dpConnectedStatusUsb1 == Constants.IpodA2DpConnectionStatus.CONNECTED
                || a2dpConnectedStatusUsb2 == Constants.IpodA2DpConnectionStatus.CONNECTED) {
            isA2dpConnected = Constants.CONST_TRUE;
        }
        TraceLog.log(Log.INFO, TAG, "isA2dpConnected : " + isA2dpConnected);
        mLogUtility.info(MediaServiceLogIds.BT_MANAGER_IS_A2DPCONNECTED, isA2dpConnected);
        TraceLog.exitLog();
        return isA2dpConnected;
    }

    /**
     * @brief  This method is used to get the theme mode.
     * @return int : themeMode is returned.
     */
    public int getThemeModeValue() {
        return mThemeMode;
    }

    /**
     * @brief This method is used to set the theme mode.
     * @param themeMode : themeMode from system.
     */
    public void setThemeModeValue(int themeMode) {
        mThemeMode = themeMode;
    }

}
