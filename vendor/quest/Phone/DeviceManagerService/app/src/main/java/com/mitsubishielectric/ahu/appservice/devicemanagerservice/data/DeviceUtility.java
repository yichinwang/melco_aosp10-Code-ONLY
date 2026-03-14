/**
 * @file        DeviceUtility.java
 * @brief       This file handles the common methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.util.Log;
import androidx.core.text.BidiFormatter;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Utility class for Device
 */
public class DeviceUtility {

    /**
     * String constants for repeating log variables
     */
    private static final String LOG_DEVICE_ID = " deviceId=";
    private static final String LOG_TEMP_DEVICE = " isTempDevice=";
    /**
     * Integer representing true value
     */
    private static final int INTEGER_TRUE = 1;

    /**
     * Integer representing false value
     */
    private static final int INTEGER_FALSE = 0;
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * @brief Constructor for DeviceUtility.
     */
    private DeviceUtility() {
        // Empty constructor to hide the implicit public one(SonarQube).
    }

    /**
     * @brief Method used to get the connection status
     * @param deviceData : Instance of DeviceData
     * @param profileType : profile type
     * @return int : Connection status
     */
    public static int getConnectionStatus(DeviceData deviceData, int profileType) {
        TraceLog.entryLog();
        int status = DeviceConstants.ConnectionState.DISCONNECTED;
        if (deviceData != null) {
            HashMap<Integer, Integer> map = deviceData.getProfileMap();
            status = map.get(profileType);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_GET_CONN_STATUS_DEVICE_DATA_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Profile Type : "
                + profileType + "Profile status : " + status);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_CONN_STATUS_PROFTYPE_STATUS,
                new Integer[] {profileType, status},
                "DevConnMgrService DeviceUtility getConnectionStatus Profile type : "
                        + profileType + ",Profile status : " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get profile type name from profile id
     * @param profileTypeId : profile type id
     * @return String : Profile Name
     */
    public static String getProfileTypeId(int profileTypeId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profileTypeId = [" + profileTypeId + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROFILE_TYPE_ID, profileTypeId,
                "profileTypeId = [" + profileTypeId + "]");
        String profileType = DeviceServiceConstants.INVALID_PROFILE;
        if (profileTypeId >= DeviceServiceConstants.ARRAY_INDEX_ZERO
                && profileTypeId < DeviceServiceConstants.PROFILE_STRING_ARRAY.length) {
            profileType = DeviceServiceConstants.PROFILE_STRING_ARRAY[profileTypeId];
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profileType = " + profileType);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROFILE_TYPE, profileType,
                "profileType = " + profileType);
        TraceLog.exitLog();
        return profileType;
    }

    /**
     * @brief Return combined supporting profiles of two devices
     * @param deviceData1 : Instance of DeviceData
     * @param deviceData2 : Instance of DeviceData
     * @return List&lt;Integer&gt; : Return the supporting profiles
     */
    public static List<Integer> getBothSupportingProfiles(DeviceData deviceData1, DeviceData deviceData2) {
        TraceLog.entryLog();
        // It might be better to use Set.
        // Set<Integer> bothSupportingProfiles
        List<Integer> bothSupportingProfiles = null;
        if (deviceData1 != null && deviceData1.getSupportingProfiles() != null
                && deviceData2 != null && deviceData2.getSupportingProfiles() != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "supportingProfiles [device1=(" + deviceData1.getSupportingProfiles()
                            + "), device2=(" + deviceData2.getSupportingProfiles() + ")]");
            bothSupportingProfiles = deviceData1.getSupportingProfiles();
            List<Integer> supportingProfiles = deviceData2.getSupportingProfiles();
            for (Integer supportingProfile : supportingProfiles) {
                if (!bothSupportingProfiles.contains(supportingProfile)) {
                    bothSupportingProfiles.add(supportingProfile);
                }
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData1 or "
                    + "deviceData2 is null");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "bothSupportingProfiles = ["
                + bothSupportingProfiles + "]");
        TraceLog.exitLog();
        return bothSupportingProfiles;
    }

    /**
     * @brief Return projection related profile from supporting profiles in a device data
     * @param deviceData : Instance of DeviceData
     * @return projection profile
     */
    public static int getProjectionProfile(DeviceData deviceData) {
        int profile = DeviceConstants.DEFAULT_PROFILE_TYPE;
        if (deviceData != null && deviceData.getSupportingProfiles() != null) {
            List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
            if (supportingProfiles.contains(DeviceConstants.PROFILE_CAR_PLAY)) {
                profile = DeviceConstants.PROFILE_CAR_PLAY;
            } else if (supportingProfiles.contains(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                profile = DeviceConstants.PROFILE_ANDROID_AUTO;
            } else if (supportingProfiles.contains(DeviceConstants.PROFILE_CAR_LIFE)) {
                profile = DeviceConstants.PROFILE_CAR_LIFE;
            } else {
                //do nothing
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "supportedProfiles is null");
        }
        return profile;
    }

    /**
     * @brief Return projection related profile from lastActiveCapability
     * @param lastActiveCap : projection capability
     * @return int : projection profile
     */
    public static int getProjectionProfileType(String lastActiveCap) {
        int profile = DeviceConstants.DEFAULT_PROFILE_TYPE;
        if (lastActiveCap != null && !lastActiveCap.isEmpty()) {
            sLogUtility.info(DeviceManagerServiceLogIds.DU_LAST_PROJECTION_CAP, lastActiveCap);
            switch (lastActiveCap) {
                case DeviceConstants.Capability.ANDROID_AUTO:
                case DeviceConstants.Capability.WIFI_ANDROIDAUTO:
                    profile = DeviceConstants.PROFILE_ANDROID_AUTO;
                    break;

                case DeviceConstants.Capability.CARPLAY:
                case DeviceConstants.Capability.WIFI_CARPLAY:
                    profile = DeviceConstants.PROFILE_CAR_PLAY;
                    break;

                case DeviceConstants.Capability.CARLIFE:
                    profile = DeviceConstants.PROFILE_CAR_LIFE;
                    break;

                default:
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                            "lastActiveCap" + lastActiveCap);
                    break;
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "lastActiveCap is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DU_LAST_ACTIVE_CAPABILITY_IS_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.DU_PROJECTION_PROFILE_TYPE, profile);
        return profile;
    }

    /**
     * @brief Returns true if profile is in connected state
     * @param deviceData : Instance of deviceData
     * @param profile : Profile to check connection status
     * @return boolean : true if profile is connected
     */
    public static boolean isConnected(DeviceData deviceData, int profile) {
        boolean isConnected = false;
        if (deviceData != null && deviceData.getProfileMap() != null) {
            isConnected = deviceData.getProfileMap().get(profile) == DeviceConstants.ConnectionState.CONNECTED;
        }
        sLogUtility.info(DeviceManagerServiceLogIds.DU_IS_CONNECTED,
                new Integer[] {profile, isConnected ? INTEGER_TRUE : INTEGER_FALSE});
        return isConnected;
    }

    /**
     * @brief Method to get max paired device list.
     * @param context : represents the context.
     * @return int : return the max paired devices count.
     */
    public static int getMaxPairedDeviceCount(Context context) {
        ScreenResolution screenResolution = ScreenResolution.getInstance(context);
        int screenSize = CommonControlConstants.ScreenSize.SEVEN_INCH;
        if (screenResolution != null) {
            screenSize = screenResolution.getScreenSize();
        }
        int maxPairDeviceCount = DeviceConstants.CONST_MAX_DEVICE_LIST_COUNT_TWENTY;

        // As per CACDF-67569, For 7,10.25,10.1P, Max devices is 15 &
        // For 8.4,10.1L, Max devices is 20.
        if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            maxPairDeviceCount = DeviceConstants.CONST_MAX_DEVICE_LIST_COUNT_FIFTEEN;
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            maxPairDeviceCount = DeviceConstants.CONST_MAX_DEVICE_LIST_COUNT_TWENTY;
        } else {
            // do nothing
        }
        sLogUtility.info(DeviceManagerServiceLogIds.DU_SET_MAX_DEVICE_COUNT,
                new Integer[]{screenSize, maxPairDeviceCount});

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "maximumCount :: " + maxPairDeviceCount);
        return maxPairDeviceCount;
    }

    /**
     * @brief Method to get profile type id from profile name
     * @param profileName : profile type name
     * @return int : Profile id
     */
    public static int getProfileIdByName(String profileName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "profileTypeName = [" +  profileName + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROFILE_TYPE_NAME,
                profileName);
        int profileType = DeviceServiceConstants.INVALID_OPERATION;
        if (profileName != null && !profileName.isEmpty()
                && DeviceServiceConstants.sProfileHashMap.containsKey(profileName)) {
            profileType = DeviceServiceConstants.sProfileHashMap.get(profileName);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profileType = " + profileType);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_PROFILE_ID,
                profileType);
        TraceLog.exitLog();
        return profileType;
    }

    /**
     * @brief Checks if device has wired AA/Cp capabilities present
     * @param projectionCap : Projection Capabilities of device
     * @return boolean : true if Wired AA/CP is present
     */
    public static boolean isWiredAaCpAvailable(String projectionCap) {
        boolean isWiredAaCpAvailable = false;
        if (projectionCap != null && !projectionCap.isEmpty()) {
            isWiredAaCpAvailable = (projectionCap.contains(DeviceServiceConstants.Capability.CARPLAY)
                    || projectionCap.contains(DeviceServiceConstants.Capability.ANDROID_AUTO));
        }
        sLogUtility.info(DeviceManagerServiceLogIds.DU_IS_WIRED_AA_CP_AVAILABLE, isWiredAaCpAvailable
                + DeviceServiceConstants.STRING_SPACE + projectionCap);
        return isWiredAaCpAvailable;
    }

    /**
     * @brief Convert integer list to integer array
     * @param integerList : List of integer
     * @return int[] array of integer
     */
    public static int[] getIntegerArray(List<Integer> integerList) {
        // If list is null, init as new to avoid crash
        if (integerList == null) {
            integerList = new ArrayList<>();
        }
        int[] profileArray = new int[integerList.size()];
        int counter = DeviceServiceConstants.ARRAY_INDEX_ZERO;
        for (Integer profile : integerList) {
            profileArray[counter] = profile;
            counter++;
        }
        return profileArray;
    }

    /**
     * @brief Method to get unicode wrapped string.
     * @param originalString : string to format.
     * @return String: unicode wrapped string.
     */
    public static String getUnicodeWrapString(String originalString) {
        String unicodeString = DeviceConstants.STRING_EMPTY;
        if (originalString != null) {
            unicodeString = BidiFormatter.getInstance().unicodeWrap(originalString);
        }
        return unicodeString;
    }

    /**
     * @brief Checks enable status of profile in deviceData
     * @param deviceData : Instance of deviceData
     * @param profile : Profile to check enable status
     * @return boolean : profile enable status
     */
    public static boolean isProfileEnabled(DeviceData deviceData, int profile) {
        boolean isProfileEnabled = false;
        if (deviceData != null && deviceData.getProfileEnableStatus() != null) {
            HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
            isProfileEnabled = profileEnableStatus.containsKey(profile) && profileEnableStatus.get(profile);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DU_IS_PROFILE_ENABLED, "deviceData is null");
        }
        String params = "profile=" + profile + ", isProfileEnabled=" + isProfileEnabled + ", deviceData=" + deviceData;
        sLogUtility.info(DeviceManagerServiceLogIds.DU_IS_PROFILE_ENABLED, params);
        return isProfileEnabled;
    }

    /**
     * @brief Checks whether a device have specified capability
     * @param deviceInfo : Instance of DeviceInformation
     * @param cap : Capability
     * @return boolean : true if cap is present
     */
    public static boolean hasCapability(DeviceInformation deviceInfo, String cap) {
        boolean hasCapability = false;
        if (deviceInfo != null) {
            hasCapability = deviceInfo.getCapabilities() != null && deviceInfo.getCapabilities().contains(cap);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DU_HAS_CAPABILITY, "deviceInfo is null");
        }
        String params = "cap=" + cap + ", hasCapability=" + hasCapability + ", deviceInfo=" + deviceInfo;
        sLogUtility.info(DeviceManagerServiceLogIds.DU_HAS_CAPABILITY, params);
        return hasCapability;
    }

    /**
     * @brief Checks if a device qualifies as temporary device for projection
     * @param deviceData : DeviceData instance for device
     * @return boolean : true if device is temporary device
     */
    public static boolean isTempDevice(DeviceData deviceData) {
        boolean isTempDevice = false;
        int deviceIdForLog = DeviceServiceConstants.INDEX_MINUS_ONE;
        if (deviceData != null) {
            deviceIdForLog = deviceData.getConnectionManagerDevId();
            if ((deviceData.getBluetoothAddress() == null
                    || deviceData.getBluetoothAddress().isEmpty())
                    && isWiredAaCpAvailable(deviceData.getProjectionCapabilities())) {
                isTempDevice = true;
            }
        }
        String params = LOG_DEVICE_ID + deviceIdForLog + LOG_TEMP_DEVICE + isTempDevice;
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_TEMP_DEVICE, params);
        return isTempDevice;
    }

    /**
     * @brief Checks if a device is a type 2 temp device
     * @param deviceData : DeviceData instance for device
     * @return boolean : true if device is temporary device
     */
    public static boolean isType2TempDevice(DeviceData deviceData) {
        boolean isTempDevice = false;
        int deviceIdForLog = DeviceServiceConstants.INDEX_MINUS_ONE;
        if (deviceData != null && deviceData.getDeviceType() == DeviceConstants.DEVICE_TEMP) {
            deviceIdForLog = deviceData.getConnectionManagerDevId();
            isTempDevice = true;
        }
        String params = LOG_DEVICE_ID + deviceIdForLog + LOG_TEMP_DEVICE + isTempDevice;
        sLogUtility.info(DeviceManagerServiceLogIds.DU_IS_TYPE2_TEMP_DEVICE, params);
        return isTempDevice;
    }

    /**
     * @brief Function used to close the profile proxy object
     * @param proxy : Proxy Object
     * @param bluetoothProxy : Bluetooth proxy
     */
    public static void closeProfileProxy(Object proxy, int bluetoothProxy) {
        TraceLog.entryLog();
        BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        if (btAdapter != null) {
            btAdapter.closeProfileProxy(bluetoothProxy, (BluetoothProfile) proxy);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DU_BT_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }
}
