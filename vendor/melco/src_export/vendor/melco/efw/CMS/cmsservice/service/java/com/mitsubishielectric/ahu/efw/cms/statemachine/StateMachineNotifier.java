/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.support.annotation.Nullable;

/** Contains numeric representation for {@link IDeferedTriggers} calls */
public enum StateMachineNotifier {
    unknown(-1),
    notifyBtDeviceAddForUsbConnectedDevice(1);

    private final int mrIndex;

    StateMachineNotifier(int value) {
        mrIndex = value;
    }

    public int getIndex() {
        return mrIndex;
    }

    /**
     * Find notification by name. Method wraps standard {@link #valueOf(String)}and handle possible
     * exception.
     *
     * @param state is a String representation of Notifier enum value.
     * @return found value or <code>null</code> if there is no Notifier enum value for passed
     *     string.
     */
    @Nullable
    public static StateMachineNotifier findStateByName(@Nullable String state) {
        StateMachineNotifier result = null;
        if (state != null) {
            try {
                result = valueOf(state);
            } catch (IllegalArgumentException e) {
                // result is already null
            }
        }
        return result;
    }
}
