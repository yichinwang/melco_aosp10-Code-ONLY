/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import com.fca.uconnect.managers.IUserDataManager.BTProfile;
import com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus;

public class LogUtil {

    public static final String ordinalToBtProfileString(int ordinal) {
        if (BTProfile.HFP.ordinal() == ordinal) {
            return BTProfile.HFP.toString();
        } else if (BTProfile.A2DP.ordinal() == ordinal) {
            return BTProfile.A2DP.toString();
        } else if (BTProfile.PBAP.ordinal() == ordinal) {
            return BTProfile.PBAP.toString();
        } else {
            return "BTProfile(" + ordinal + ")";
        }
    }

    public static final String ordinalToPhoneCallStatusString(int ordinal) {
        if (PhoneCallStatus.IDLE.ordinal() == ordinal) {
            return PhoneCallStatus.IDLE.toString();
        } else if (PhoneCallStatus.DIALING.ordinal() == ordinal) {
            return PhoneCallStatus.DIALING.toString();
        } else if (PhoneCallStatus.ACTIVE.ordinal() == ordinal) {
            return PhoneCallStatus.ACTIVE.toString();
        } else if (PhoneCallStatus.ON_HOLD.ordinal() == ordinal) {
            return PhoneCallStatus.ON_HOLD.toString();
        } else if (PhoneCallStatus.RINGING.ordinal() == ordinal) {
            return PhoneCallStatus.RINGING.toString();
        } else if (PhoneCallStatus.WAITING.ordinal() == ordinal) {
            return PhoneCallStatus.WAITING.toString();
        } else {
            return "PhoneCallStatus(" + ordinal + ")";
        }
    }

    public static String ordinalToDmPhoneStatusString(int ordinal) {
        if (PhoneStatus.PHONE_READY.toNumber() == ordinal) {
            return PhoneStatus.PHONE_READY.toString();
        } else if (PhoneStatus.PHONE_DISCONNECTED.toNumber() == ordinal) {
            return PhoneStatus.PHONE_DISCONNECTED.toString();
        } else if (PhoneStatus.INCOMING_CALL.toNumber() == ordinal) {
            return PhoneStatus.INCOMING_CALL.toString();
        } else if (PhoneStatus.OUTGOING_CALL.toNumber() == ordinal) {
            return PhoneStatus.OUTGOING_CALL.toString();
        } else if (PhoneStatus.CALL_ACTIVED.toNumber() == ordinal) {
            return PhoneStatus.CALL_ACTIVED.toString();
        } else if (PhoneStatus.CALL_HELD.toNumber() == ordinal) {
            return PhoneStatus.CALL_HELD.toString();
        } else if (PhoneStatus.CALL_ENDED.toNumber() == ordinal) {
            return PhoneStatus.CALL_ENDED.toString();
        } else {
            return "PhoneStatus(" + ordinal + ")";
        }
    }

}
