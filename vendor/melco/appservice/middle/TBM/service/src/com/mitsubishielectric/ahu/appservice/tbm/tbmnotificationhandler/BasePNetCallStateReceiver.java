/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.Utils;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;

public abstract class BasePNetCallStateReceiver implements ICpuNotificationReceiver {

    private static final byte PROVISIONING_ENABLED = 0x01;

    private static final ECallType[] PNET_CALL_TYPES = new ECallType[] {
            ECallType.TYPE_CALL_NO_CALL,
            ECallType.TYPE_CALL_ASSIST,
            ECallType.TYPE_CALL_CONCIERGE,
            ECallType.TYPE_CALL_ECALL,
            ECallType.TYPE_CALL_CALLBACK,
            ECallType.TYPE_CALL_ACNCALL,
            ECallType.TYPE_CALL_SNA,
            ECallType.TYPE_CALL_ASSIST_1,
            ECallType.TYPE_CALL_ASSIST_2,
            ECallType.TYPE_CALL_ASSIST_3,
            ECallType.TYPE_CALL_ASSIST_4
    };

    private static final ECallStatus[] PNET_CALL_STATUSES = new ECallStatus[] {
            ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE,
            ECallStatus.STATE_CALL_IDLE,
            ECallStatus.STATE_CALL_DIALING,
            ECallStatus.STATE_CALL_ATTEMPT_FAIL,
            ECallStatus.STATE_CALL_CALL_ESTABLISHED,
            ECallStatus.STATE_CALL_CALL_FAIL,
            ECallStatus.STATE_CALL_CALL_ENDED,
            ECallStatus.STATE_CALL_CALLBACK_WAIT,
            ECallStatus.STATE_CALL_INCOMING_CALL,
            ECallStatus.STATE_CALL_LOADING,
            ECallStatus.STATE_CALL_MENU,
            ECallStatus.STATE_CALL_CALL_UPGRADE
    };

    protected boolean getProvisioningFromByte(byte value) {
        return value == PROVISIONING_ENABLED;
    }

    protected ECallType getCallTypeFromByte(byte value) {
        return getFromArrayOrDefault(PNET_CALL_TYPES, value, ECallType.TYPE_CALL_SNA);
    }

    protected ECallStatus getCallStatusFromByte(byte value) {
        return getFromArrayOrDefault(PNET_CALL_STATUSES, value, ECallStatus.STATE_CALL_SNA);
    }

    private <T> T getFromArrayOrDefault(T[] array, byte index, T defaultValue) {
        T result = defaultValue;
        if (Utils.matchesArrayBounds(array, index)) {
            result = array[index];
        }
        return result;
    }
}
