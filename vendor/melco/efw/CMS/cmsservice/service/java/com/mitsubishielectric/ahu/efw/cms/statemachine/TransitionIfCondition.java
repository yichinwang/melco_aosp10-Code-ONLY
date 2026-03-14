/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_A2DP;

import android.os.Message;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

/** Representation for ACT_IF conditions in state transition table. */
public enum TransitionIfCondition {
    AP_IS_5GHZ {
        @Override
        public boolean checkCondition(
                @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
            return actionProvider.is5HGzAp();
        }
    },
    HAS_CAP_IPOD {
        @Override
        public boolean checkCondition(
                @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
            boolean result;
            DeviceInformation device = (DeviceInformation) msg.obj;
            if (device == null) {
                result = actionProvider.hasCapIpod(msg.arg1);
            } else {
                result =
                        device.getCapabilities()
                                .contains(DeviceInformation.DeviceCapability.CAP_USB_IPOD);
            }
            return result;
        }
    },
    HAS_CAP_MTP {
        @Override
        public boolean checkCondition(
                @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
            boolean result;
            DeviceInformation device = (DeviceInformation) msg.obj;
            if (device == null) {
                result = actionProvider.hasCapMtp(msg.arg1);
            } else {
                result =
                        device.getCapabilities()
                                .contains(DeviceInformation.DeviceCapability.CAP_MTP);
            }
            return result;
        }
    },
    IS_A2DP_CONN {
        @Override
        public boolean checkCondition(
                @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
            boolean result;
            DeviceInformation device = (DeviceInformation) msg.obj;
            if (device == null) {
                result = actionProvider.isA2dpConnected(msg.arg1);
            } else {
                result = device.getConnected().contains(CONN_A2DP);
            }
            return result;
        }
    },
    IS_A2DP_AND_HFP_CONN {
        @Override
        public boolean checkCondition(
                @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
            return IS_A2DP_CONN.checkCondition(actionProvider, msg)
                    && IS_HFP_CONN.checkCondition(actionProvider, msg);
        }
    },
    IS_HFP_CONN {
        @Override
        public boolean checkCondition(
                @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
            boolean result;
            DeviceInformation device = (DeviceInformation) msg.obj;
            if (device == null) {
                result = actionProvider.isHfpConnected(msg.arg1);
            } else {
                result = device.getConnected().contains(CONN_A2DP);
            }
            return result;
        }
    },
    IS_CARPLAY_CAP_ACTIVE {
        @Override
        public boolean checkCondition(
                @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
            return actionProvider.checkCapCarplayActive(msg.arg1);
        }
    };

    public abstract boolean checkCondition(
            @NonNull ISmActionProvider actionProvider, @NonNull Message msg);

    @Nullable
    public static TransitionIfCondition findByOrdinal(int ordinal) {
        TransitionIfCondition result = null;
        TransitionIfCondition[] conditions = TransitionIfCondition.values();
        if (ordinal > -1 && ordinal < conditions.length) {
            result = conditions[ordinal];
        }
        return result;
    }

    @Nullable
    public static TransitionIfCondition findByName(@Nullable String name) {
        TransitionIfCondition result = null;
        try {
            result = TransitionIfCondition.valueOf(name);
        } catch (IllegalArgumentException e) {
            // result is already null
        }
        return result;
    }
}
