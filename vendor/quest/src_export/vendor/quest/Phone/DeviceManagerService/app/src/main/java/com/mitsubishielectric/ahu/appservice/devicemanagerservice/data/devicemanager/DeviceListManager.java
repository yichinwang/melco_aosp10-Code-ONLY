/**
 * @file        DeviceListManager.java
 * @brief       Class handles the device list priority and sorting logic.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief Class handles the device list priority and sorting logic
 */
public class DeviceListManager implements IDeviceListManagerListener {

    /**
     * Constant for repeating literal 'mDeviceInfoDbHandler is null'.
     */
    private static final String DLM_DIDH_IS_NULL = "mDeviceInfoDbHandler is null";

    /**
     * Constant for repeating literal 'Insertion Successful'.
     */
    private static final String DLM_INS_SUCCESS = "Insertion Successful";

    /**
     * Constant for repeating literal 'Insertion failed'.
     */
    private static final String DLM_INS_FAIL = "Insertion failed";

    /**
     * Constant for repeating literal 'No need for disconnection'.
     */
    private static final String DLM_NO_NEED_DISC = "No need for disconnection";

    /**
     * Instance to store sorted device list from DB.
     */
    private static ArrayList<String> sSortedArrayList = new ArrayList<>();

    /**
     * Instance of context
     */
    private Context mContext;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * List to hold favorite devices list.
     */
    private CopyOnWriteArrayList<String> mFavoriteDeviceList = new CopyOnWriteArrayList<>();

    /**
     * Instance of DeviceInfoDbHandler
     */
    private DeviceInfoDbHandler mDeviceInfoDbHandler;

    /**
     * Instance of IDeviceListCallbacks
     */
    private IDeviceListCallbacks mDeviceListCallbacks;

    /**
     * Instance to hold user profile id
     */
    private String mUserProfileId = DeviceServiceConstants.USER_PROFILE_DEFAULT_ID;

    /**
     * @brief Constructor DeviceListManager
     * @param context : Context Instance
     * @param deviceListCallbacks : IDeviceConnectionStatus implementation
     */
    public DeviceListManager(Context context,
                             IDeviceListCallbacks deviceListCallbacks) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        mContext = context;
        mDeviceInfoDbHandler = DeviceInfoDbHandler.getInstance(mContext, this);
        mDeviceListCallbacks = deviceListCallbacks;
        TraceLog.exitLog();
    }

    /**
     * @brief This method will return the sorted list of device ID's
     * @return ArrayList&lt;String&gt; : Sorted Device List as a string array
     */
    public ArrayList<String> getSortedDeviceList() {
        TraceLog.entryLog();
        ArrayList<String> sortedDeviceList = new ArrayList<>();
        if (mDeviceInfoDbHandler != null) {
            sortedDeviceList = mDeviceInfoDbHandler.getSortedDeviceList();
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GSDL_MDEVICE_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return sortedDeviceList;
    }

    /**
     * @brief This method will update the device list based on user profile.
     */
    public void updateDeviceListSort() {
        TraceLog.entryLog();
        favoriteDeviceListChanged();
        TraceLog.exitLog();
    }

    /**
     *  @brief Method used to insert favorite data fetched from personal account DB.
     * @param deviceId : Favorite Device ID.
     */
    public void insertPersonalActFavData(String deviceId) {
        TraceLog.entryLog();
        boolean favoriteInsertStatus = mDeviceInfoDbHandler
                .insertDeviceFavorite(mUserProfileId, deviceId);

        if (favoriteInsertStatus) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DLM_INS_SUCCESS);
            mLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_LIST_MANAGER_INSERT_FAVORITE_DATA_SUCCESS,
                    "Inserted", DLM_INS_SUCCESS);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DLM_INS_FAIL);
            mLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_LIST_MANAGER_INSERT_FAVORITE_DATA_FAILED,
                    "Failed", DLM_INS_FAIL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method will update the sorted device arraylist
     *        and notify if there is any change in list
     */
    private void updateSortedDeviceArrayList() {
        TraceLog.entryLog();
        ArrayList<String> updatedSortedList = getSortedDeviceList();

        if (sSortedArrayList.isEmpty()) {
            sSortedArrayList = updatedSortedList;
            notifySortedListChanged();
        } else {
            if (!sSortedArrayList.equals(updatedSortedList)) {
                sSortedArrayList = updatedSortedList;
                notifySortedListChanged();
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify
     *        if there is any change is sorted device list
     */
    private void notifySortedListChanged() {
        TraceLog.entryLog();
        if (mDeviceListCallbacks != null) {
            mDeviceListCallbacks.notifySortedDeviceListChanged(sSortedArrayList);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, "mDeviceConnectionStatus is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_NSLC_MDEVICE_CONNECTION_STATUS_NULL);

        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to set connection manager device id.
     * @param deviceId : Device address.
     * @param connectionManagerDevId : connection manager device id.
     */
    public void setConnectionManagerDevId(String deviceId, int connectionManagerDevId) {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.DLM_SET_CONNECTION_MANAGER_ID, connectionManagerDevId);
        mLogUtility.info(DeviceManagerServiceLogIds.DLM_SET_CONNECTION_MANAGER_ID_DEVICE, deviceId);
        if (mDeviceInfoDbHandler != null) {
            mDeviceInfoDbHandler.setConnectionManagerDevId(deviceId, connectionManagerDevId);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method will set charge only mode
     * @param deviceId : Device Id of the device
     * @param chargeOnlyMode : boolean - true if charge only mode is on
     *        false - if charge only mode is off
     */
    public void setChargeOnlyMode(String deviceId, boolean chargeOnlyMode) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            mDeviceInfoDbHandler.setChargeOnlyMode(deviceId, chargeOnlyMode);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method will enable /disable the phone
     * @param deviceId : Device Id of the device
     * @param profileEnableStatus : Map of profile enable status
     */
    public void setProfileEnableStatus(String deviceId,
                                       HashMap<Integer, Boolean> profileEnableStatus) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            mDeviceInfoDbHandler.setProfileEnableStatus(deviceId, profileEnableStatus);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_SPES_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set / remove favorite for a particular device.
     * @param favoriteIndex : Favorite Index which contains favorite 1 or favorite 2
     * @param deviceId : Device id of the particular device.
     */
    public void setDeviceFavorite(int favoriteIndex, String deviceId) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "favoriteIndex : " + favoriteIndex + "deviceId : " + deviceId);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_LIST_MANAGER_SET_DEVICE_FAVORITE_INDEX,
                favoriteIndex,
                "favoriteIndex : " + favoriteIndex);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_LIST_MANAGER_SET_DEVICE_FAVORITE_ID,
                deviceId,
                "deviceId : " + deviceId);

        boolean favoriteUpdateStatus = false;

        if (favoriteIndex != (mDeviceInfoDbHandler
                .getFavoriteList(mUserProfileId).indexOf(deviceId)
                + DeviceServiceConstants.INDEX_ONE)) {

            if (favoriteIndex < DeviceServiceConstants.INDEX_ONE) {
                favoriteUpdateStatus = mDeviceInfoDbHandler.deleteDeviceFavorite(
                        mUserProfileId, deviceId);

            } else {

                int favCount = mDeviceInfoDbHandler.getFavoriteList(mUserProfileId).size();

                if (validateFavoriteIndex(favoriteIndex, favCount)) {
                    boolean deviceFavoriteAvailable =
                            checkDeviceInFavorite(deviceId, mUserProfileId);

                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Favorite Device Available : " + deviceFavoriteAvailable);
                    mLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_DEVICE_LIST_MANAGER_DEVICE_FAVORITE_AVAILABLE,
                            deviceFavoriteAvailable,
                            "Favorite Device Available ");

                    if (deviceFavoriteAvailable) {
                        if (favoriteIndex <= favCount) {
                            favoriteUpdateStatus = replaceDeviceFavorite(favoriteIndex, deviceId,
                                    true);
                        }

                    } else {
                        if (favoriteIndex > favCount) {
                            favoriteUpdateStatus = mDeviceInfoDbHandler
                                    .insertDeviceFavorite(mUserProfileId, deviceId);
                        } else {
                            favoriteUpdateStatus = replaceDeviceFavorite(favoriteIndex, deviceId,
                                    false);
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Validation failed invalid Favorite index : " + favoriteIndex);
                    mLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_DEVICE_LIST_MANAGER_INVALID_FAVORITE_INDEX,
                            favoriteIndex,
                            "Validation failed invalid Favorite index : " + favoriteIndex);
                }
            }

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "favoriteUpdateStatus : " + favoriteUpdateStatus);

            if (favoriteUpdateStatus) {
                favoriteDeviceListChanged();
            } else {
                TraceLog.log(DeviceServiceConstants.TAG, "Favorite list not updated");
                mLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_LIST_MANAGER_FAVORITE_LIST_NOT_UPDATED,
                        "Fav list not updated",
                        "Favorite list not updated");
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method will add the device to device table
     * @param deviceData : DeviceData instance.
     */
    public void addDevice(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null && deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData = [" + deviceData + "]");
            long result = mDeviceInfoDbHandler.addDevice(deviceData);
            if (result != DeviceServiceConstants.CONST_INSERT_ERROR) {
                TraceLog.log(DeviceServiceConstants.TAG, "Device added " + result);
                mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_LIST_MANAGER_DEVICE_ADDED,
                        deviceData.toString());
                updateSortedDeviceArrayList();
            } else {
                TraceLog.log(DeviceServiceConstants.TAG, "addDevice result - " + result);
                mLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_LIST_MANAGER_ADD_DEVICE, result + "");
            }
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, "mDeviceInfoDbHandler/deviceData"
                    + " is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_AD_MDEVICE_INFO_DB_HANDLER_OR_DEVICE_DATA_NULL);
        }
    }

    /**
     * @brief This method will check a specific device id is in device table.
     * @param deviceId : The deviceId to be passed.
     * @return boolean : true or false.
     */
    public boolean checkDeviceIdInDb(String deviceId) {
        TraceLog.entryLog();
        boolean status = false;
        if (mDeviceInfoDbHandler != null) {
            status = mDeviceInfoDbHandler.checkDeviceIdInDb(deviceId);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_CDIID_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method will check a specific device id is in device table.
     * @param connectionManagerDevId : The connectionManagerDevId to be passed.
     * @return boolean : true or false.
     */
    public boolean checkConnectionManagerIdInDb(int connectionManagerDevId) {
        TraceLog.entryLog();
        boolean status = false;
        if (mDeviceInfoDbHandler != null) {
            status = mDeviceInfoDbHandler.checkConnectionManagerIdInDb(connectionManagerDevId);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CHECK_CM_ID_DB_NULL,
                    "DeviceListManager checkDeviceIdInDb mDeviceInfoDbHandler",
                    "DeviceListManager checkDeviceIdInDb mDeviceInfoDbHandler is null");
        }
        TraceLog.exitLog();
        mLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_CHECK_CONNECTION_MANAGER_ID_IN_DB_STATUS, status);
        return status;
    }

    /**
     * @brief This method will return all the device address from devices table.
     * @return List&lt;String&gt; : list of bluetooth addresses
     */
    @Nullable
    public List<String> getAllDeviceList() {
        TraceLog.entryLog();
        List<String> deviceList = null;
        if (mDeviceInfoDbHandler != null) {
            deviceList = mDeviceInfoDbHandler.getAllDeviceListInDb();
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GADL_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Method to validate the favorite index before updating the favorite status.
     * @param favoriteIndex : Index to represent the favorite 1/favorite 2 /etc.
     * @param favoriteCount : favorite count from Db
     * @return boolean : True if favorite index is valid one or else false.
     */
    private boolean validateFavoriteIndex(int favoriteIndex,
                                          int favoriteCount) {
        TraceLog.entryLog();
        boolean validateStatus = false;
        if (favoriteCount == DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
            if (favoriteIndex == DeviceConstants.DEVICE_FAVORITE_INDEX_ONE) {
                validateStatus = true;
            }
        } else {
            if (favoriteIndex > favoriteCount) {
                if (favoriteIndex == (favoriteCount + DeviceServiceConstants.INDEX_ONE)) {
                    validateStatus = true;
                }
            } else {
                validateStatus = true;
            }
        }
        TraceLog.exitLog();
        return validateStatus;
    }

    /** @brief This method will remove the device to
     *         device table, favorites table and settings table
     * @param deviceId : Device Id of the device
     */
    public void removeDevice(String deviceId) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceId " + deviceId);
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_LIST_MANAGER_REMOVE_DEVICE, deviceId);
            mDeviceInfoDbHandler.removeDevice(deviceId);
            favoriteDeviceListChanged();
            updateSortedDeviceArrayList();
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DeviceInfoDbHandler is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_RD_DEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will delete the entire favorite table data
     * @return boolean : Returns true if favorite table deletion is success or else false.
     */
    public boolean deleteDeviceFavoriteData() {
        TraceLog.entryLog();
        boolean deleteStatus = mDeviceInfoDbHandler.deleteDeviceFavoriteData();
        TraceLog.exitLog();
        return deleteStatus;
    }

    /**
     * @brief This method will set the supported profiles for a device
     * @param deviceId : Device Id of the device
     * @param supportedProfiles : List&lt;Integer&gt; - Supported profiles as a list
     */
    public void setSupportedProfiles(String deviceId, List<Integer> supportedProfiles) {
        TraceLog.entryLog();
        if (deviceId != null && supportedProfiles != null && mDeviceInfoDbHandler != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceId = [" + deviceId
                    + "], supportedProfiles = [" + supportedProfiles + "]");
            mDeviceInfoDbHandler.setSupportedProfiles(deviceId, supportedProfiles);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_SSP_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will get the supported profiles for a device
     * @param deviceId : Device Id of the device
     * @return supportedProfilesList : Supported list
     */
    public List<Integer> getSupportedProfiles(String deviceId) {
        TraceLog.entryLog();
        List<Integer> supportedProfilesList = new ArrayList<>();
        if (mDeviceInfoDbHandler != null) {
            supportedProfilesList = mDeviceInfoDbHandler.getSupportedProfiles(deviceId);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GSP_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return supportedProfilesList;
    }

    /**
     * @brief Method to replace favorite for a particular device.
     * @param favoriteIndex : Index to represent the favorite 1/favorite 2 /etc.
     * @param deviceId : Device id of the particular device.
     * @return boolean : Returns true if favorite update / replace is success or else false.
     */
    private boolean replaceDeviceFavorite(int favoriteIndex, String deviceId,
                                          boolean deviceFavoriteAvailable) {
        TraceLog.entryLog();
        boolean favoriteListChange = false;

        if (deviceFavoriteAvailable) {
            favoriteListChange = validateAndReplaceFavoriteIndex(favoriteIndex, deviceId);
        } else {
            if (mDeviceInfoDbHandler != null) {
                String deviceIdToReplace = getDeviceIdFromFavoriteIndex(favoriteIndex);
                int favUniqueId = getUniqueIdFromFavorite(deviceIdToReplace, mUserProfileId);

                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceIdToReplace value :"
                        + deviceIdToReplace + "favUniqueId : " + favUniqueId);
                mLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_LIST_MANAGER_REPLACE_DEVICE_ID,
                        deviceIdToReplace,
                        "deviceIdToReplace value :"
                                + deviceIdToReplace);
                mLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_LIST_MANAGER_REPLACE_DEVICE_FAVORITE_ID,
                        favUniqueId,
                        "favUniqueId : " + favUniqueId);

                favoriteListChange = mDeviceInfoDbHandler
                        .updateDeviceFavorite(mUserProfileId, deviceId, favUniqueId);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "Device Info DbHandler Instance is null ");
                mLogUtility.warn(DeviceManagerServiceLogIds.DLM_RDF_DEVICE_INFO_DB_HANDLER_INSTANCE_NULL);
            }
        }
        TraceLog.exitLog();
        return favoriteListChange;
    }

    /**
     * @brief This method will set the DND AutoReplyStatus
     * @param deviceId : Device Id of the device
     * @param dndAutoReplyStatus : boolean - DND AutoReplyStatus
     */
    public void setDndAutoReplyStatus(String deviceId, boolean dndAutoReplyStatus) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            mDeviceInfoDbHandler.setDndAutoReplyStatus(deviceId, dndAutoReplyStatus);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_SDARS_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace favorite for a particular device after validating favorite index.
     * @param favoriteIndex : Index to represent the favorite 1/favorite 2 /etc.
     * @param deviceId : Device id of the particular device.
     * @return boolean : Return true if favorite update is success or else false.
     */
    private boolean validateAndReplaceFavoriteIndex(int favoriteIndex, String deviceId) {
        TraceLog.entryLog();
        boolean replaceFavoriteStatus = false;

        String deviceIdToReplace = getDeviceIdFromFavoriteIndex(favoriteIndex);
        int devicePreviousFavoriteIndex = getUniqueIdFromFavorite(deviceIdToReplace,
                mUserProfileId);

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "devicePreviousFavoriteIndex : " + devicePreviousFavoriteIndex
                        + "deviceIdToReplace :  " + deviceIdToReplace);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_LIST_MANAGER_VALIDATE_AND_REPLACE_FAVORITE_INDEX,
                devicePreviousFavoriteIndex,
                "devicePreviousFavoriteIndex :"
                        + devicePreviousFavoriteIndex);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_LIST_MANAGER_VALIDATE_AND_REPLACE_DEVICE_ID,
                deviceIdToReplace,
                "deviceIdToReplace : " + deviceIdToReplace);
        if (mDeviceInfoDbHandler != null) {
            boolean deleteStatus = mDeviceInfoDbHandler
                    .deleteDeviceFavorite(mUserProfileId,
                            deviceId);
            if (deleteStatus) {
                replaceFavoriteStatus = mDeviceInfoDbHandler
                        .updateDeviceFavorite(mUserProfileId,
                                deviceId, devicePreviousFavoriteIndex);

            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Favorite Delete failed. ");
                mLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_LIST_MANAGER_FAVORITE_DELETE_FAILED,
                        "Delete failed",
                        "Favorite Delete failed");
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "DeviceInfoDbHandler value is null ");
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_VARFI_DEVICE_INFO_DB_HANDLER_VALUE_NULL);
        }

        TraceLog.exitLog();

        return replaceFavoriteStatus;
    }

    /**
     * @brief Method to set MultiPhoneSupport status
     * @param status : True if MultiPhone support is enable otherwise false
     * @throws RemoteException : To catch remote exception
     */
    public void setMultiPhoneSupport(boolean status) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "MultiPhoneSupport status " + status);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_LIST_MANAGER_MULTI_PHONE_SUPPORT_STATUS,
                status,
                "MultiPhoneSupport status " + status);

        if (status) {
            //do nothing.
        } else {
            List<DeviceData> connectedDeviceList;
            try {
                connectedDeviceList = mDeviceListCallbacks
                        .getConnectedDeviceList(DeviceConstants.PROFILE_HFP);
                if (connectedDeviceList != null) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectedDeviceList size "
                            + connectedDeviceList.size());
                    mLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_DEVICE_LIST_MANAGER_CONNECTED_DEVICE_LIST_SIZE,
                            connectedDeviceList.size(),
                            "connectedDeviceList size "
                                    + connectedDeviceList.size());
                    handleDeviceDisconnection(status, connectedDeviceList);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectedDeviceList null");
                    mLogUtility.warn(DeviceManagerServiceLogIds.DLM_SMPS_CONNECTED_DEVICE_LIST_NULL);
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("Remote Exception", remoteException);
                mLogUtility.warn(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_LIST_MANAGER_REMOTE_EXCEPTION,
                        remoteException.getMessage(),
                        "Remote Exception" + remoteException.getMessage());
            }


        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get favorite index for particular device using device id.
     * @param deviceId : Device id of a particular device.
     * @param userProfileId :particular user profile id.
     * @return boolean : Returns true if device is already favorite or else false.
     */
    private boolean checkDeviceInFavorite(String deviceId, String userProfileId) {
        TraceLog.entryLog();
        boolean status = false;
        if (mDeviceInfoDbHandler != null) {
            status = mDeviceInfoDbHandler.checkDeviceInFavorite(deviceId, userProfileId);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_CDIF_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get favorite index for particular device using device id.
     * @param deviceId : Device id of a particular device.
     * @return int : Return the favorite index of a particular device.
     */
    private int getUniqueIdFromFavorite(String deviceId, String userProfileId) {
        TraceLog.entryLog();
        int uniqueId = 0;
        if (mDeviceInfoDbHandler != null) {
            uniqueId = mDeviceInfoDbHandler.getUniqueIdFromFavorite(deviceId, userProfileId);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GUIFF_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return uniqueId;
    }

    /**
     * @brief Method to get Device ID from Favorite Index.
     * @param favoriteIndex : favoriteIndex of a particular device.
     * @return String : Return the Device ID of the Index.
     */
    private String getDeviceIdFromFavoriteIndex(int favoriteIndex) {
        TraceLog.entryLog();
        String deviceId = DeviceServiceConstants.STRING_EMPTY;
        if (mFavoriteDeviceList != null && !mFavoriteDeviceList.isEmpty()
                && mFavoriteDeviceList.size() >= favoriteIndex) {
            deviceId = mFavoriteDeviceList.get(favoriteIndex - DeviceServiceConstants.INDEX_ONE);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GDIFFI_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief Method to determine and disconnect device(s)
     * @param status : MultiPhoneSupport status
     * @param connectedDeviceList : List of connected devices
     * @throws RemoteException : throws RemoteException
     */
    public void handleDeviceDisconnection(boolean status, List<DeviceData> connectedDeviceList)
            throws RemoteException {

        List<String> deviceIdList = new ArrayList<>();
        for (DeviceData deviceData : connectedDeviceList) {
            deviceIdList.add(deviceData.getDeviceId());
        }

        if (deviceIdList.size() > DeviceServiceConstants.ARRAY_INDEX_ONE) {
            List<String> favoriteList = getFavoriteList();
            do {
                String deviceIdOne = deviceIdList.get(DeviceServiceConstants.ARRAY_INDEX_ZERO);
                String deviceIdTwo = deviceIdList.get(DeviceServiceConstants.ARRAY_INDEX_ONE);
                String activeCallDevice = getDeviceWithActiveCall();
                if (deviceIdOne != null && deviceIdOne.equals(activeCallDevice)) {
                    disconnectDeviceAndRemoveFromList(status, deviceIdList, deviceIdTwo);
                } else if (deviceIdTwo != null && deviceIdTwo.equals(activeCallDevice)) {
                    disconnectDeviceAndRemoveFromList(status, deviceIdList, deviceIdOne);
                } else if ((favoriteList != null && favoriteList.contains(deviceIdOne))
                        || (mDeviceListCallbacks.getActivePhone() != null
                        && mDeviceListCallbacks.getActivePhone().equals(deviceIdOne))) {
                    disconnectDeviceAndRemoveFromList(status, deviceIdList, deviceIdTwo);
                } else {
                    disconnectDeviceAndRemoveFromList(status, deviceIdList, deviceIdOne);
                }
            } while (deviceIdList.size() > DeviceServiceConstants.ARRAY_INDEX_ONE);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DLM_NO_NEED_DISC);
            mLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_LIST_MANAGER_DISCONNECTION_NOT_NEEDED,
                    DLM_NO_NEED_DISC,
                    DLM_NO_NEED_DISC);
        }
    }

    /**
     * @brief Function used to get device with active call.
     * @return String : Device Address.
     */
    public String getDeviceWithActiveCall() {
        TraceLog.entryLog();
        String callAvailableDevice = DeviceServiceConstants.STRING_EMPTY;

        List<CallData> callDataList = mDeviceListCallbacks.getCurrentCallList();
        if (callDataList != null && callDataList.size() > PhoneConstants.DEFAULT_INDEX_ZERO) {
            mLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_LIST_MANAGER_CALL_DATA_LIST_SIZE,
                    callDataList.size());
            for (CallData callData : callDataList) {
                int status = callData.getCallStatus();
                if (status == CallData.CALL_STATE_DIALING) {
                    callAvailableDevice = callData.getDeviceId();
                    break;
                }
            }
            if (callAvailableDevice.equals(DeviceServiceConstants.STRING_EMPTY)) {
                for (CallData callData : callDataList) {
                    int status = callData.getCallStatus();
                    if (status == CallData.CALL_STATE_ACTIVE
                            || status == CallData.CALL_STATE_HOLD) {
                        callAvailableDevice = callData.getDeviceId();
                        break;
                    }
                }
            }
        } else {
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GDWAC_CALL_DATA_LIST_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Call available device  : " + callAvailableDevice);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_LIST_MANAGER_CALL_AVAILABLE_DEVICE,
                callAvailableDevice,
                "Call available device  : " + callAvailableDevice);

        TraceLog.exitLog();
        return callAvailableDevice;
    }

    /**
     * @brief Method to disconnect a Device And Remove From List
     * @param status : connection status
     * @param deviceIdList : device id's as list
     * @param deviceId : Id of the device to be disconnected.
     */
    private void disconnectDeviceAndRemoveFromList(boolean status, List<String> deviceIdList, String deviceId) {
        TraceLog.entryLog();
        disconnectDevice(deviceId, status);
        deviceIdList.remove(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called when there is a change in favorite device list.
     */
    private void favoriteDeviceListChanged() {
        TraceLog.entryLog();
        List<String> favoriteList = getFavoriteList();
        if (favoriteList != null) {
            if (mDeviceListCallbacks != null) {
                mDeviceListCallbacks.favoriteDeviceListChanged(favoriteList);
                updateSortedDeviceArrayList();
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "ConnectionPolicyManager is null");
                mLogUtility.warn(DeviceManagerServiceLogIds.DLM_FDLC_CONNECTION_POLICY_MANAGER_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "favoriteList is null/empty");
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_FDLC_FAVORITE_LIST_NULL_OR_EMPTY);
        }

        TraceLog.exitLog();
    }


    /**
     * @brief This method will set the DND AutoReplyMsgOption
     * @param  deviceId : Device Id of the device
     * @param autoReplyMsgOption : int - DND AutoReplyMsgOption
     */
    public void setDndAutoReplyMsgOption(String deviceId, int autoReplyMsgOption) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            mDeviceInfoDbHandler.setDndAutoReplyMsgOption(deviceId, autoReplyMsgOption);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_SDARMO_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to disconnect device from Head Unit and to notify Multi Phone Support status
     * @param deviceId : Device Address
     * @param status : Multi Phone Support Status
     */
    private void disconnectDevice(String deviceId, boolean status) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Disconnecting device :" + deviceId + " "
                + "status: " + status);
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_LIST_MANAGER_DISCONNECTION_DEVICE,
                deviceId, "Disconnecting device :" + deviceId);
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_LIST_MANAGER_DISCONNECTION_DEVICE_STATUS,
                status, "Disconnecting device status:" + status);
        mDeviceListCallbacks.disconnectDevice(deviceId, DeviceConstants.PROFILE_HFP);
        mDeviceListCallbacks.disconnectDevice(deviceId, DeviceConstants.PROFILE_PBAP);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to sort the connected device list based on favorite / sorted device list.
     * @param deviceList : List of connected devices.
     * @return List&lt;BluetoothDevice&gt; : Represents the sorted connected devices list.
     */
    public List<BluetoothDevice> getSortedConnectedDeviceList(List<BluetoothDevice> deviceList) {
        TraceLog.entryLog();

        List<BluetoothDevice> list = new ArrayList<>();
        if (sSortedArrayList != null && deviceList != null) {
            for (String deviceId : sSortedArrayList) {

                for (BluetoothDevice bluetoothDevice : deviceList) {
                    if (deviceId.equals(bluetoothDevice.getAddress())) {
                        list.add(bluetoothDevice);
                        break;
                    } else {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                " device not connected ");
                        mLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_SORTED_DEVICE_LIST,
                                "no device", " device not connected ");
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    " sorted list or device list is empty ");
            mLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_SORTED_DEVICE_LIST_EMPTY,
                    "List empty", " sorted list or device list is empty ");
        }

        TraceLog.exitLog();
        return list;
    }

    /**
     * @brief This method will set the DND CustomAutoReplyMessage
     * @param deviceId : Device Id of the device
     * @param customAutoReplyMessage : String - DND CustomAutoReplyMessage
     */
    public void setDndCustomAutoReplyMessage(String deviceId, String customAutoReplyMessage) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            mDeviceInfoDbHandler.setDndCustomAutoReplyMessage(deviceId, customAutoReplyMessage);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_SDCARM_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the DND autoReplyOption
     * @param deviceId : Device Id of the device
     * @param autoReplyOption : int - DND autoReplyOption
     */
    public void setDndAutoReplyOption(String deviceId, int autoReplyOption) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            mDeviceInfoDbHandler.setDndAutoReplyOption(deviceId, autoReplyOption);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_SDARO_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the last active state
     * @param deviceId : Device Id of the device
     * @param profile : profile of connected/disconnected device
     * @param state : int - Active state
     */
    public void setLastActiveState(String deviceId, int profile, int state) {
        TraceLog.entryLog();
        if (state == DeviceConstants.ConnectionState.CONNECTED
                || state == DeviceConstants.ConnectionState.DISCONNECTED) {
            if (mDeviceInfoDbHandler != null) {
                int noOfAffectedRows
                        = DeviceServiceConstants.ARRAY_INDEX_ZERO;

                if (state == DeviceConstants.ConnectionState.CONNECTED) {
                    mDeviceInfoDbHandler.setConnectedProfile(deviceId, profile);
                } else {
                    mDeviceInfoDbHandler.removeConnectedProfiles(deviceId, profile);
                }

                if (state == DeviceConstants.ConnectionState.CONNECTED) {
                    noOfAffectedRows
                            = mDeviceInfoDbHandler.setLastActiveState(deviceId, state);
                } else {
                    List<Integer> connectedProfileList
                            = mDeviceInfoDbHandler.getConnectedProfiles(deviceId);

                    if (connectedProfileList.isEmpty()) {
                        noOfAffectedRows
                                = mDeviceInfoDbHandler.setLastActiveState(deviceId, state);
                    }
                }

                if (noOfAffectedRows > 0) {
                    updateSortedDeviceArrayList();
                }
            } else {
                TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
                mLogUtility.warn(DeviceManagerServiceLogIds.DLM_SLAS_MDEVICE_INFO_DB_HANDLER_NULL);

            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will fetch the all deviceSettings stored in the DB
     * @return ArrayList&lt;DeviceData&gt; : ArrayList for DeviceData
     */
    public ArrayList<DeviceData> getAllDeviceSettings() {
        TraceLog.entryLog();
        ArrayList<DeviceData> allDeviceSettings = new ArrayList<>();
        if (mDeviceInfoDbHandler != null) {
            allDeviceSettings = mDeviceInfoDbHandler.getAllDeviceSettings();
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GADS_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        updateSortedDeviceArrayList();
        TraceLog.exitLog();
        return allDeviceSettings;
    }

    /**
     * @brief Method for getting the Favorite List.
     * @return List&lt;String&gt; : Represents the list of favorite device ids.
     */
    public CopyOnWriteArrayList<String> getFavoriteList() {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            mFavoriteDeviceList = mDeviceInfoDbHandler.getFavoriteList(mUserProfileId);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DeviceInfoDbHandler is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GFL_DEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mFavoriteDeviceList is : "
                + mFavoriteDeviceList);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_FAVORITE_LIST_SIZE,
                mFavoriteDeviceList.size(), "Fav_Dev_List is : "
                        + mFavoriteDeviceList);
        TraceLog.exitLog();
        return new CopyOnWriteArrayList<>(mFavoriteDeviceList);
    }

    /**
     * @brief This method will return profile enable status map
     * @param deviceId : Device Id of the device
     * @return Map&lt;Integer, Boolean&gt; : profile enable status map
     */
    public Map<Integer, Boolean> getProfileEnableStatus(String deviceId) {

        TraceLog.entryLog();
        Map<Integer, Boolean> profileEnableStatus = new HashMap<>();
        if (mDeviceInfoDbHandler != null) {
            profileEnableStatus = mDeviceInfoDbHandler.getProfileEnableStatus(deviceId);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GPES_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return profileEnableStatus;

    }


    /**
     * @brief This method will get the connected profiles
     * @param deviceId : Device Id of the device
     * @return List&lt;Integer&gt; :  Connected profiles for a device as a list
     */
    public List<Integer> getConnectedProfiles(String deviceId) {
        TraceLog.entryLog();
        List<Integer> connectedProfiles = null;
        if (mDeviceInfoDbHandler != null) {
            connectedProfiles = mDeviceInfoDbHandler.getConnectedProfiles(deviceId);
        } else {
            TraceLog.qLog(Log.WARN,
                    DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GCP_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return connectedProfiles;
    }

    /**
     * @brief This method will new global settings to db
     * @param userProfile : String User profile id.
     * @param settingsType : Integer Settings type.
     * @param settingsValue : Integer if it is enabled 1 else 0
     */
    public void addSettings(String userProfile, int settingsType, int settingsValue) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            mDeviceInfoDbHandler.addSettings(userProfile, settingsType, settingsValue);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_AS_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**

     * @brief This method will new disconnection count to db
     * @param ignitionId : Integer ignitionID.
     * @param count : Integer disconnection count.
     */
    public void addDisconnectionCount(int ignitionId, int count) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            mDeviceInfoDbHandler.addDisconnectionCount(ignitionId, count);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_ADC_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will update disconnection count to db
     * @param ignitionId : Integer ignitionID.
     * @param count : Integer disconnection count.
     */
    public void updateDisconnectionCount(int ignitionId, int count) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            mDeviceInfoDbHandler.updateDisconnectionCount(ignitionId, count);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_UDC_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method for Max IgnitionId from the db
     * @return String : return Max IgnitionId
     */
    public int getMaxIgnitionId() {
        TraceLog.entryLog();
        int maxId = DeviceConstants.DEFAULT_INITIALIZE_VALUE;
        if (mDeviceInfoDbHandler != null) {
            maxId = mDeviceInfoDbHandler.getMaxIgnitionId();
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GMII_MDEVICE_INFO_DB_HANDLER_NULL);

        }
        TraceLog.exitLog();
        return maxId;
    }


    /**
     * @brief method for getting last four Disconnection counts from the db
     * @return int[] : return array of Disconnection count.
     */
    public int[] getDisconnectionCountFromDb() {
        TraceLog.entryLog();
        int[] disconnectionCount = new int[DeviceServiceConstants.ROW_LIMIT_TABLE];
        if (mDeviceInfoDbHandler != null) {
            disconnectionCount = mDeviceInfoDbHandler.getDisconnectionCountFromDb();
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GDCFD_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return disconnectionCount;
    }

    /**
     * @brief This method get global settings from db
     * @param userProfile : String User profile id.
     * @param settingsType : Integer Settings type.
     * @return int : Global settings value 1 for enabled 0 for disabled.
     */
    public int getGlobalSettings(String userProfile, int settingsType) {
        TraceLog.entryLog();
        int settingsValue = DeviceServiceConstants.CONST_DISABLED;
        if (mDeviceInfoDbHandler != null) {
            settingsValue = mDeviceInfoDbHandler
                    .getGlobalSettings(userProfile, settingsType);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GGS_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return settingsValue;
    }

    /**
     * @brief Method to clear DB resource.
     */
    public void releaseResources() {
        mDeviceInfoDbHandler.closeDb();
    }

    /**
     * @brief This method will new the last pairing status to db
     * @param deviceId : String device id
     * @param lastParingStatus : Integer pairing status.
     */
    public void addLastPairingStatus(String deviceId, int lastParingStatus) {
        TraceLog.entryLog();
        if (mDeviceInfoDbHandler != null) {
            mDeviceInfoDbHandler.addLastPairingStatus(deviceId, lastParingStatus);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_ALPS_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method for getting last pairing status from the db
     * @return int : return last pairing status.
     */
    public int getLastPairingStatus() {
        TraceLog.entryLog();
        int lastPairingStatus = DeviceServiceConstants.DEFAULT_FINAL_STATUS;
        if (mDeviceInfoDbHandler != null) {
            lastPairingStatus = mDeviceInfoDbHandler.getLastPairingStatus();
            TraceLog.log(DeviceServiceConstants.TAG, "lastPairingStatus: " + lastPairingStatus);
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_LAST_PAIRING_STATUS,
                    lastPairingStatus,
                    "lastPairingStatus: " + lastPairingStatus);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GLPS_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return lastPairingStatus;
    }

    /**
     * @brief method for getting HU Name from the db
     * @return String : return HU Name
     */
    public String getHuName() {
        TraceLog.entryLog();
        String huName = DeviceServiceConstants.STRING_EMPTY;
        if (mDeviceInfoDbHandler != null) {
            huName = mDeviceInfoDbHandler.getHuName();
            TraceLog.log(DeviceServiceConstants.TAG, "huName:: " + huName);
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_HU_NAME,
                    "huName: " + huName);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, DLM_DIDH_IS_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GHN_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return huName;
    }

    /**
     * @brief Method for get device id from USB serial number
     * @param usbSerialNumber : Device Serial number
     * @return String : Device Address.
     */
    public String getDeviceIdFromUsbSerialNumber(String usbSerialNumber) {
        TraceLog.entryLog();
        String deviceId = DeviceServiceConstants.STRING_EMPTY;
        if (mDeviceInfoDbHandler != null && usbSerialNumber != null && !usbSerialNumber.isEmpty()) {
            mLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_USB_SERIAL_NUMBER, usbSerialNumber);
            deviceId = mDeviceInfoDbHandler
                    .getDeviceIdFromUsbSerialNumber(usbSerialNumber);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, "mDeviceInfoDbHandler is null "
                    +  "usbSerialNumber : " + usbSerialNumber);
            mLogUtility.warn(DeviceManagerServiceLogIds.DLM_GDIFUSN_MDEVICE_INFO_DB_HANDLER_NULL);
        }
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief Update Projection capabilities of device
     * @param deviceData : Instance of {@link DeviceData}
     */
    public void updateProjectionCapabilities(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData.projectionCapabilities = ["
                    + deviceData.getProjectionCapabilities() + "]");
            mDeviceInfoDbHandler.updateProjectionCapabilities(deviceData);
            // CACAQ-15531: Device without BT address should be listed in HMI when wired projection cap is added. Hence
            // device list should be updated when projection cap is upadted for a device
            updateSortedDeviceArrayList();
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update Projection capabilities of device
     * @param deviceData : Instance of {@link DeviceData}
     */
    public void updateDeviceName(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData.getDeviceName = ["
                    + deviceData.getDeviceName() + "]");
            mDeviceInfoDbHandler.updateDeviceName(deviceData);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked to update sorted device list
     */
    public void notifySortedDeviceListChange() {
        TraceLog.entryLog();
        notifySortedListChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get device list from HU.
     */
    @Override
    public void getBondedDeviceListFromHu() {
        if (mDeviceListCallbacks != null) {
            mDeviceListCallbacks.getBondedDeviceListFromHu();
        } else {
            mLogUtility.warn(DeviceManagerServiceLogIds.DEVICE_LIST_CALL_BACKS_IS_NULL);
        }
    }

    /**
     * @brief Method used to update IphoneStatus into the DB.
     * @param info : Iphone status device is iphone or not.
     * @param deviceId : DeviceiId of the device.
     */
    public void updateIphoneStatusDbData(boolean info, String deviceId) {
        TraceLog.entryLog();
        boolean deviceInfoInsertStatus = mDeviceInfoDbHandler
                .updateIphoneStatusDb(info, deviceId);
        if (deviceInfoInsertStatus) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DLM_INS_SUCCESS);
            mLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_LIST_MANAGER_INSERT_DEVICE_INFO_DATA_SUCCESS,
                    "Inserted", DLM_INS_SUCCESS);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DLM_INS_FAIL);
            mLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_LIST_MANAGER_INSERT_DEVICE_INFO_FAILURE,
                    "Failed", DLM_INS_FAIL);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the HU Name to DB
     * @param huName : HU Device name
     */
    public void setHuName(String huName) {
        TraceLog.entryLog();
        mDeviceInfoDbHandler.setHuName(huName);
        TraceLog.exitLog();
    }

}
