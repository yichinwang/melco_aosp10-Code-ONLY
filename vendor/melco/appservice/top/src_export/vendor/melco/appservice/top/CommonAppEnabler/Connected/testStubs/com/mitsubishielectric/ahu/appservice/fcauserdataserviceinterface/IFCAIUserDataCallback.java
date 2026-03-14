/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFCAIUserDataCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IFCAIUserDataCallback extends IInterface {

    /**
     * @param isProjectionActive set to true if projection is active
     */
    void onProjectionStatusChange(boolean isProjectionActive) throws RemoteException;

    /**
     * @param plugID is a unique string id for each plug. If plug is an USB port must use same identifier as usbID. (Unicity must be enforced vehicle wise)
     * @param loadValue is a float representing the power load expressed in Watt unit.
     */
    void onPowerPlugLoadChange(String plugID, float loadValue) throws RemoteException;

    /**
     * @param usbID is a USB Identifier (a unique string id for each USB port, unicity must be enforced vehicle wise)
     * @param usage is a USBPortUsage enum value representing current port usage (represented as an ordinal value)
     */
    void onUSBPortUsageChange(String usbID, int usage) throws RemoteException;

    /**
     *
     * @param deviceID is a unique identifier for each device
     * @param btProfile is a struct containing BTProile data represented as an ordinal value
     * @param isConnected is a boolean set to true if the device is currently connected,
     * when the connected state changes isConnected variable is modified accordingly.
     * In case of device disconnection isConnected is set to false. This is used in order to delete related deviceID from Connected devices data structures
     */
    void onBTDeviceStatusChange(String deviceID, int btProfile, boolean isConnected) throws RemoteException;

    /**
     * @param deviceID is a unique identifier for each device
     * @param phoneCallStatus is current status from PhoneCallStatus enum values represented as an ordinal value
     */
    void onPhoneCallStatusChange(String deviceID, int phoneCallStatus) throws RemoteException;

    public static abstract class Stub extends Binder implements IFCAIUserDataCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}
