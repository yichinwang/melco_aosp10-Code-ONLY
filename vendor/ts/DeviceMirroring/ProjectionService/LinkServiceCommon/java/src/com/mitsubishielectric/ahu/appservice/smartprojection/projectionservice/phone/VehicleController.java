///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    VehicleController.java
/// @brief   The interface of callback LinkController.
/// @details The interface of callback LinkController.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;

/**
 * The interface of callback LinkController.
 */

public interface VehicleController {

    /**
     * The request of switch AOA mode.
     *
     * @param linkDevice The device will be switch AOA mode.
     * @param linkMode   The mode of connection.
     * @return true:switch successfully,false:switch fail.
     */
    public boolean reqAoaMode(DeviceMirrorDevice linkDevice, DeviceMirrorConst.DeviceMirrorMode
            linkMode);

    /**
     * The request of setup IAP2 .
     *
     * @param linkDevice The device will be setuped .
     * @param linkMode   The mode of connection.
     * @return true:setup successfully,false:setup fail.
     */
    public boolean reqSetupIap2(DeviceMirrorDevice linkDevice, DeviceMirrorConst.DeviceMirrorMode
            linkMode, boolean isAutoReConnect);

    /**
     * The request of close IAP2.
     *
     * @param linkDevice The device will be closed .
     * @param linkMode   The mode of connection.
     * @return true:close successfully,false:close fail.
     */
    public boolean reqCloseIap2(DeviceMirrorDevice linkDevice, DeviceMirrorConst.DeviceMirrorMode
            linkMode);

    /**
     * The request of reset usb.
     *
     * @param linkDevice The LinkDevice object.
     * @param linkMode   The LinkMode object.
     * @return true:reset usb successfully,false: reset usb fail.
     */
    public boolean reqResetUsb(DeviceMirrorDevice linkDevice, DeviceMirrorConst.DeviceMirrorMode
            linkMode);

    /**
     * The request of role usb to host.
     *
     * @param linkDevice The LinkDevice object.
     * @param linkMode   The LinkMode object.
     * @return true:reset usb successfully,false: reset usb fail.
     */
    public boolean reqRoleUsbToHost(DeviceMirrorDevice linkDevice, DeviceMirrorConst.DeviceMirrorMode
            linkMode);

    /**
     * The request of rfcomm disconnect.
     *
     * @param linkDevice The LinkDevice object.
     */
    public void reqRfcommDisconnect(DeviceMirrorDevice linkDevice);

}
