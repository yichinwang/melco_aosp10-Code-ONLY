/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;

/**
 * This abstract class provides methods to convert TBM_SCHEDULE_FD_2 notification message data
 * to TBM Service's internal format. This class is for Atlantis High CAN architecture
 */
public abstract class AbstractAtlHiReceiver implements ICpuNotificationReceiver {
    /**
     * Method to be called to get provisioning status from V-CPU command data
     * @param value - byte value which corresponds to provisioning status
     * @return true if provisioning is enabled, false otherwise
     */
    protected boolean provisioningFromBinary(byte value) {
        boolean status = false;

        switch (value) {
            case 0x0:
            case 0x7:
                status = false;
                break;
            case 0x1:
                status = true;
                break;
            default:
                break;
        }
        return status;
    }

    /**
     * Method to be called to get call type from V-CPU command data
     * @param value - byte value which corresponds to call type
     * @return {@link ECallType}
     */
    protected ECallType callTypeFromBinary(byte value) {
        ECallType callType = ECallType.TYPE_CALL_SNA;
        switch(value) {
            case 0x0:
                callType = ECallType.TYPE_CALL_NO_CALL;
                break;
            case 0x1:
                callType = ECallType.TYPE_CALL_ECALL;
                break;
            case 0x2:
                callType = ECallType.TYPE_CALL_ACNCALL;
                break;
            case 0x3:
                callType = ECallType.TYPE_CALL_ASSIST;
                break;
            case 0x4:
                callType = ECallType.TYPE_CALL_ASSIST_1;
                break;
            case 0x5:
                callType = ECallType.TYPE_CALL_ASSIST_2;
                break;
            case 0x6:
                callType = ECallType.TYPE_CALL_ASSIST_3;
                break;
            case 0x7:
                callType = ECallType.TYPE_CALL_SNA;
                break;
            default:
                break;
        }
        return callType;
    }

    /**
     * Method to be called to get call status from V-CPU command data
     * @param value - byte value which corresponds to call status
     * @return {@link ECallStatus}
     */
    protected ECallStatus callStateFromBinary(byte value) {
        ECallStatus callState = ECallStatus.STATE_CALL_SNA;
        switch (value) {
            case 0x0:
                callState = ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE;
                break;
            case 0x1:
                callState = ECallStatus.STATE_CALL_IDLE;
                break;
            case 0x2:
                callState = ECallStatus.STATE_CALL_DIALING;
                break;
            case 0x3:
                callState = ECallStatus.STATE_CALL_ATTEMPT_FAIL;
                break;
            case 0x4:
                callState = ECallStatus.STATE_CALL_CALL_ESTABLISHED;
                break;
            case 0x5:
                callState = ECallStatus.STATE_CALL_CALL_FAIL;
                break;
            case 0x6:
                callState = ECallStatus.STATE_CALL_CALL_ENDED;
                break;
            case 0x7:
                callState = ECallStatus.STATE_CALL_CALLBACK_WAIT;
                break;
            case 0x8:
                callState = ECallStatus.STATE_CALL_INCOMING_CALL;
                break;
            case 0x9:
                callState = ECallStatus.STATE_CALL_LOADING;
                break;
            case 0xA:
                callState = ECallStatus.STATE_CALL_MENU;
                break;
            case 0xB:
                callState = ECallStatus.STATE_CALL_AUTO_BCALL_LOADING;
                break;
            case 0xF:
                callState = ECallStatus.STATE_CALL_SNA;
                break;
            default:
                break;
        }
        return callState;
    }

}
