/**
 * @file        IDeviceListCallbacks.java
 * @brief       This interface will notify the
 *              data changes in DeviceListManager to DeviceServiceManage
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Athira Sabu
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This interface contains the methods to notify the
 *        data changes in DeviceListManager to ConnectionPolicyManager
 */
public interface IDeviceListCallbacks {
    /**
     * @brief notifySortedDeviceListChanged to HMI
     * @param sortedDeviceList : ArrayList - ArrayList with DeviceId
     */
    void notifySortedDeviceListChanged(ArrayList<String> sortedDeviceList);

    /**
     * @brief Function to disconnect device from a profile
     * @param deviceId : Device Address
     * @param profile : Profile type
     */
    void disconnectDevice(String deviceId, int profile);

    /**
     *  @brief Function to get connected device list
     *  @param profile : Profile type
     *  @return List&lt;DeviceData&gt; : list of devices
     *  @exception RemoteException : throws {@link RemoteException}
     */
    List<DeviceData> getConnectedDeviceList(int profile) throws RemoteException;

    /**
     * @brief Method to get Active Phone
     * @return String: Device Address
     * @throws RemoteException : To catch remote exception
     */
    String getActivePhone() throws RemoteException;

    /**
     * @brief Method for getting the Favourite List.
     * @return List: Represents the list of favourite device ids.
     * @throws RemoteException : throws {@link RemoteException}
     */
    List<String> getFavoriteList() throws RemoteException;

    /**
     * @brief Method called when there is a change in favorite device list.
     * @param favoriteList : Represents list with favorite device ids.
     */
    void favoriteDeviceListChanged(List<String> favoriteList);

    /**
     * @brief Returns current active call list from Phone Service
     * @return List of {@link CallData}
     */
    List<CallData> getCurrentCallList();

    /**
     * @brief Method to get device list from HU.
     */
    void getBondedDeviceListFromHu();
}
