/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.cameras;

import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfigList;

public interface ICamerasListCmdHandler {
    void onCameraListObtained(IEMCameraConfigList cameraList);
}
