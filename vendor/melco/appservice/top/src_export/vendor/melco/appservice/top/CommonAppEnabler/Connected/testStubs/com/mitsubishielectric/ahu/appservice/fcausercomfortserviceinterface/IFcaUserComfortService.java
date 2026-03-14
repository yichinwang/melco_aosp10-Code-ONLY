/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaUserComfortService.aidl
package com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFCAIUserComfortCallback;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.ParcelCurrentMassageStatus;

public interface IFcaUserComfortService {

    /**
     * Get current request status for Lumbar InOut for driver if isDriver is set to true,
     * for the passenger if isDriver is set to false
     *
     * @return a LumbarInOutStatus value represented as an ordinal value
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW)
     */
    int getLumbarInOutRequestStatus(boolean isDriver) throws RemoteException;

    /**
     * Get current request status for Lumbar UpDown for driver if isDriver is set to true,
     * for the passenger if isDriver is set to false
     *
     * @return a LumbarUpDownStatus value represented as an ordinal value
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW)
     */
    int getLumbarUpDownRequestStatus(boolean isDriver) throws RemoteException;

    /**
     * Get current request status for Bolster Back for driver if isDriver is set to true,
     * for the passenger if isDriver is set to false
     *
     * @return a BolsterBackStatus value represented as an ordinal value
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW)
     */
    int getBolsterBackRequestStatus(boolean isDriver) throws RemoteException;

    /**
     * Get current request status for Bolster Thigh for driver if isDriver is set to true,
     * for the passenger if isDriver is set to false
     *
     * @return a BolsterThighStatus value represented as an ordinal value
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW)
     */
    int getBolsterThighRequestStatus(boolean isDriver) throws RemoteException;

    /**
     * Get current Massage status for driver if isDriver is set to true or for passenger if is isDriver is set to false,
     * MassageControl massageControl set to GENERIC_REQ, UPPERBACK_MASSAGE_REQ or CUSHION_MASSAGE_REQ, but it is passed
     * as ordinal value of the MassageControl enumeration.
     *
     * @return a CurrentMassageStatus
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW)
     */
    ParcelCurrentMassageStatus getMassageStatus(boolean isDriver, int massageControl) throws RemoteException;

    /**
     * Registers listening for User Comfort change callback
     *
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW
     */
    boolean registerUserComfortCallback(IFCAIUserComfortCallback callback) throws RemoteException;

    /**
     * Unregisters listening for User Comfort change callback
     *
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_COMFORT_READ_LOW
     */
    boolean unregisterUserComfortCallback(IFCAIUserComfortCallback callback) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaUserComfortService {

    }
}
