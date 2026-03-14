/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaFrontCameraService.aidl
package com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface.IFcaIFrontCameraFailCallback;

public interface IFcaFrontCameraService {
    /**
     * Activates the Front Camera.
     *
     * @return true if request was successful, false if the request failed. Use the callback to
     * determine if the camera failed to activate.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @Triggers onActivateFrontCameraFailed()
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_FRONTCAMERA_WRITE_HIGH)
     */
    boolean activateFrontCamera() throws RemoteException;

    /**
     * Registers listening to changes to the camera.
     *
     * @param callBack for the camera
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_FRONTCAMERA_READ_LOW)
     */
    boolean registerCameraChange(IFcaIFrontCameraFailCallback callBack) throws RemoteException;

    /**
     * Unregisters listening to changes to the camera.
     *
     * @param callBack for the camera
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_FRONTCAMERA_READ_LOW)
     */
    boolean unregisterCameraChange(IFcaIFrontCameraFailCallback callBack) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaFrontCameraService {

    }
}
