/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter.ism;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.sm.ASMMessage;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.sm.ArbiterAbstractSM;

public class ISMController extends ISMAdapter {
    private final ArbiterAbstractSM mArbiterStateMachine;
    private boolean mIsmConnected = false;

    public ISMController(ArbiterAbstractSM sm) {
        mArbiterStateMachine = sm;
    }
    @Override
    public void onIsmConnectAction(IInfotainmentStateManagerService ismService) throws RemoteException {
        mIsmConnected = true;
        mArbiterStateMachine.sendSMMessage(ASMMessage.SM_MESSAGE_ISM_CONNECTED);
    }

    public void notifyFotaUpdateStateChanged(EFotaUpdateState state) {
        if (mIsmConnected) {
            mArbiterStateMachine.sendSMMessage(getFotaNotifyMessage(state));
            fotaUpdateStateChanged(state);
        } else {
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_ISM_IT_IS_NOT_CONNECTED);
        }
    }

    public void notifyMotaUpdateStateChanged(EMotaUpdateStatus state) {
        if (mIsmConnected) {
            mArbiterStateMachine.sendSMMessage(getMotaNotifyMessage(state));
            motaUpdateStateChanged(state);
        } else {
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_ISM_IT_IS_NOT_CONNECTED);
        }
    }

    public void notifyTBMFotaUpdateStateChanged(ETbmFotaUpdateStatus state) {
        if (mIsmConnected) {
            mArbiterStateMachine.sendSMMessage(getTBMNotifyMessage(state));
            tbmFotaUpdateStateChanged(state);
        } else {
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_ISM_IT_IS_NOT_CONNECTED);
        }
    }

    public void notifyROVFotaUpdateStateChanged(ETbmFotaUpdateStatus state) {
        if (mIsmConnected) {
            mArbiterStateMachine.sendSMMessage(getROVNotifyMessage(state));
            tbmFotaUpdateStateChanged(state);
        } else {
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_ISM_IT_IS_NOT_CONNECTED);
        }
    }

    private ASMMessage getFotaNotifyMessage(EFotaUpdateState state) {
        switch (state) {
            case AVAILABLE: return ASMMessage.SM_NOTIFY_FOTA_UPDATE_STATE_AVAILABLE;
            case NOT_AVAILABLE: return ASMMessage.SM_NOTIFY_FOTA_UPDATE_STATE_NOT_AVAILABLE;
            default: return ASMMessage.SM_NO_MESSAGE_FOUND;
        }
    }

    private ASMMessage getMotaNotifyMessage(EMotaUpdateStatus state) {
        switch (state) {
            case AVAILABLE: return ASMMessage.SM_NOTIFY_MOTA_UPDATE_STATE_AVAILABLE;
            case NOT_AVAILABLE: return ASMMessage.SM_NOTIFY_MOTA_UPDATE_STATE_NOT_AVAILABLE;
            default: return ASMMessage.SM_NO_MESSAGE_FOUND;
        }
    }

    private ASMMessage getTBMNotifyMessage(ETbmFotaUpdateStatus state) {
        switch (state) {
            case AVAILABLE: return ASMMessage.SM_NOTIFY_TBM_UPDATE_STATE_AVAILABLE;
            case NOT_AVAILABLE: return ASMMessage.SM_NOTIFY_TBM_UPDATE_STATE_NOT_AVAILABLE;
            default: return ASMMessage.SM_NO_MESSAGE_FOUND;
        }
    }

    private ASMMessage getROVNotifyMessage(ETbmFotaUpdateStatus state) {
        switch (state) {
            case AVAILABLE: return ASMMessage.SM_NOTIFY_ROV_UPDATE_STATE_AVAILABLE;
            case NOT_AVAILABLE: return ASMMessage.SM_NOTIFY_ROV_UPDATE_STATE_NOT_AVAILABLE;
            default: return ASMMessage.SM_NO_MESSAGE_FOUND;
        }
    }
}
