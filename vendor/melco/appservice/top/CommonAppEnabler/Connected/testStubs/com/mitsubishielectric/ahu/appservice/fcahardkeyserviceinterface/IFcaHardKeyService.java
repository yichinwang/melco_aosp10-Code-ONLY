/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaHardKeyService.aidl
package com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFCAIHardKeyCallback;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFCAIScrollKnobCallback;

public interface IFcaHardKeyService {

    /**
     * Registers listening to changes to hard keys.
     *
     * @param KeyCode identifying the hard key.
     * @param callBack for the hard key.
     * @return boolean value to determine success
     */
    boolean registerKeyChange(int KeyCode, IFCAIHardKeyCallback callBack) throws RemoteException;

    /**
     * Unregisters listening to changes to hard keys.
     *
     * @param KeyCode identifying the hard key.
     * @param callBack for the hard key.
     * @return boolean value to determine success
     */
    boolean unregisterKeyChange(int KeyCode, IFCAIHardKeyCallback callBack) throws RemoteException;

    /**
     * Registers listening to changes to the scroll knob.
     *
     * @param KeyCode identifying the scroll knob.
     * @param callBack for the scroll knob.
     * @return boolean value to determine success
     */
    boolean registerScrollKnobChange(int KeyCode, IFCAIScrollKnobCallback callBack) throws RemoteException;

    /**
     * Unregisters listening to changes to the scroll knob.
     *
     * @param KeyCode identifying the scroll knob.
     * @param callBack for the scroll knob.
     * @return boolean value to determine success
     */
    boolean unregisterScrollKnobChange(int KeyCode, IFCAIScrollKnobCallback callBack) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaHardKeyService {

    }
}
