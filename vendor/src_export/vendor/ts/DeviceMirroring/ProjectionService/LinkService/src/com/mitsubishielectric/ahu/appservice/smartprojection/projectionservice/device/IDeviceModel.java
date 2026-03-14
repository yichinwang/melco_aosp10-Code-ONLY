///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IDeviceModel.java
/// @brief   The interface of DeviceModeImpl.
/// @details The interface of DeviceModeImpl.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.device;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

import java.util.List;

/**
 * The interface of DeviceModeImpl.
 */
public interface IDeviceModel {

    /**
     * Check the LinkDevice whether is in the local.
     *
     * @param linkDevice The linkdevice will be checked.
     * @return true:in local, false: not in local.
     */
    public boolean checkDeviceInDeviceList(DeviceMirrorDevice linkDevice);

    /**
     * Add the device into sqlite database.
     *
     * @param linkDevice The phone device.
     * @return true:success,false:fail.
     */
    public boolean addDevice(DeviceMirrorDevice linkDevice);

    /**
     * Add the device list into database.
     *
     * @param deviceList The device list.
     * @return true:success,false:fail.
     */
    public boolean addDeviceList(List<DeviceMirrorDevice> deviceList);

    /**
     * Remove the device from sqlite database.
     *
     * @param linkDevice The phone device.
     * @return true:success,false:fail.
     */
    public boolean removeDevice(DeviceMirrorDevice linkDevice);

    /**
     * Modify the device into database.
     *
     * @param linkDevice The phone device.
     * @return true:success,false:fail.
     */
    public boolean updateDevice(DeviceMirrorDevice linkDevice);

    /**
     * Return all device list from database.
     *
     * @return All device list from database.
     */
    public List<DeviceMirrorDevice> getDeviceList();


}
