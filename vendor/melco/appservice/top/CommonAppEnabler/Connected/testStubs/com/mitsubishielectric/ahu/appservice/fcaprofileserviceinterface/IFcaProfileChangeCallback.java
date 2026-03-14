/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaProfileChangeCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.ParselFCAProfile;

public interface IFcaProfileChangeCallback extends IInterface {

    /**
     * Callback interface to register for changes to the current profile and profile list.
     */
    void onCurrentProfileChange(ParselFCAProfile currentProfile) throws RemoteException;
    void onProfileListChange(ParselFCAProfile[] updatedProfiles) throws RemoteException;

    /**
     * Notification of the profile data change. The app will need to request the
     * data using the getConnectedProfileData(int) method.
     */
    void onProfileDataChange() throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaProfileChangeCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}
