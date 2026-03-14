/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaRSESettingsChange.aidl
package com.mitsubishielectric.ahu.appservice.fcarseserviceinterface;

import android.os.RemoteException;

public interface IFcaRSESettingsChange {

    /**
    * Notification that the video read back button setting has changed.
    *
    * @param videoReadbackOn, true if the video read back Button is on, and
    * false if it is off or greyed out.
    */
    void onVideoReadbackButtonChanged(boolean videoReadbackOn) throws RemoteException;

    /**
    * Notification that the Rear Seat Screen Permissions -> Navigation [ON/OFF] setting has changed.
    *
    * @param rearSeatNavigationOn, true if the rear seat navigation setting is on, and
    * false if it is off or greyed out.
    */
    void onRearSeatNavigationChanged(boolean rearSeatNavigationOn) throws RemoteException;

    /**
    * Notification that the Passenger Screen Permissions -> Uconnect Theater [ON/OFF] setting has changed.
    *
    * @param passengerScreenUconnectTheaterOn, true if the passenger screen Uconnect theater setting is on, and
    * false if it is off or greyed out.
    */
    void onPassengerScreenUconnectTheaterChanged(boolean passengerScreenUconnectTheaterOn) throws RemoteException;

}
