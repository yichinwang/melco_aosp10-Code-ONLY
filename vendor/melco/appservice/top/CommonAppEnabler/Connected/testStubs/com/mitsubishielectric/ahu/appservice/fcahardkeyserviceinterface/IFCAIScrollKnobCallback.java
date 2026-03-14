/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFCAIScrollKnobCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IFCAIScrollKnobCallback extends IInterface {

    /**
    * Notification of any rotational changes in the scroll knob.
    *
    * @param KeyCode identifying the scroll knob.
    * @param steps, If steps > 0 then it means knob rotated in clockwise direction
    * and value of steps means total numbers steps of knob rotation.
    * If steps < 0 then it means knob rotated in anti-clockwise direction
    * and value of steps means total numbers steps of knob rotation. E.g.
    * If steps=5 then knob rotated in clockwise direction in 5 steps.
    * A step is the click or indent you feel when rotating the knob.
    */
    void onSteps(int KeyCode, int steps) throws RemoteException;

    public static abstract class Stub extends Binder implements IFCAIScrollKnobCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}
