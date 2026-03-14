/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcahardkeylib;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFcaHardKeyService;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFCAIHardKeyCallback;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFCAIScrollKnobCallback;

import com.fca.uconnect.managers.IHardKeyManager;

import java.util.Set;
import java.util.HashSet;

public final class HardKeyManager implements IHardKeyManager {

    private final IFcaHardKeyService mService;

    private final Set<FCAIHardKeyCallback> mFCAIHardKeyCallbackList = new HashSet<>();
    private final Set<FCAIScrollKnobCallback> mFCAIScrollKnobCallbackList = new HashSet<>();

    private final IFCAIHardKeyCallback mFCAIHardKeyCallback =
            new IFCAIHardKeyCallback.Stub() {

                @Override
                public void onKeyPress(int KeyCode) {
                    for (FCAIHardKeyCallback cb : mFCAIHardKeyCallbackList) {
                        cb.onKeyPress(KeyCode);
                    }
                }

                @Override
                public void onKeyUp(int KeyCode) {
                    for (FCAIHardKeyCallback cb : mFCAIHardKeyCallbackList) {
                        cb.onKeyUp(KeyCode);
                    }
                }
            };

    private final IFCAIScrollKnobCallback mFCAIScrollKnobCallback =
            new IFCAIScrollKnobCallback.Stub() {

                @Override
                public void onSteps(int KeyCode, int steps) {
                    for (FCAIScrollKnobCallback cb : mFCAIScrollKnobCallbackList) {
                        cb.onSteps(KeyCode, steps);
                    }
                }
            };

    public HardKeyManager(IFcaHardKeyService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public boolean registerKeyChange(int KeyCode, FCAIHardKeyCallback callBack) {
        try {
            boolean isRegister = true;

            if (callBack == null ||
                    KeyCode != IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS) {
                return false;
            }

            // Register this callback if list is empty
            if (mFCAIHardKeyCallbackList.isEmpty()) {
                isRegister = mService.registerKeyChange(KeyCode, mFCAIHardKeyCallback);
            }

            boolean isAdd = mFCAIHardKeyCallbackList.add(callBack);
            return isRegister && isAdd;

        } catch (RemoteException e) {
            return false;
        }
    }

    @Override
    public boolean unregisterKeyChange(int KeyCode, FCAIHardKeyCallback callBack) {
        try {
           if (callBack == null ||
                    KeyCode != IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS) {
                return false;
            }

            boolean isRemove = mFCAIHardKeyCallbackList.remove(callBack);
            boolean isEmpty = mFCAIHardKeyCallbackList.isEmpty();

            // Unregister this callback if list is now empty
            if (isRemove && isEmpty) {
                return mService.unregisterKeyChange(KeyCode, mFCAIHardKeyCallback);
            }

            return false;

        } catch (RemoteException e) {
            return false;
        }
    }

    @Override
    public boolean registerScrollKnobChange(int KeyCode, FCAIScrollKnobCallback callBack) {
        try {
            boolean isRegister = true;

            if (callBack == null ||
                    KeyCode != IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB) {
                return false;
            }

            // Register this callback if list is empty
            if (mFCAIScrollKnobCallbackList.isEmpty()) {
                isRegister = mService.registerScrollKnobChange(KeyCode, mFCAIScrollKnobCallback);
            }

            boolean isAdd = mFCAIScrollKnobCallbackList.add(callBack);
            return isRegister && isAdd;

        } catch (RemoteException e) {
            return false;
        }
    }

    @Override
    public boolean unregisterScrollKnobChange(int KeyCode, FCAIScrollKnobCallback callBack) {
        try {
            if (callBack == null ||
                    KeyCode != IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB) {
                return false;
            }

            boolean isRemove = mFCAIScrollKnobCallbackList.remove(callBack);
            boolean isEmpty = mFCAIScrollKnobCallbackList.isEmpty();

            // Unregister this callback if list is now empty
            if (isRemove && isEmpty) {
                return mService.unregisterScrollKnobChange(KeyCode, mFCAIScrollKnobCallback);
            }

            return false;

        } catch (RemoteException e) {
            return false;
        }
    }
}
