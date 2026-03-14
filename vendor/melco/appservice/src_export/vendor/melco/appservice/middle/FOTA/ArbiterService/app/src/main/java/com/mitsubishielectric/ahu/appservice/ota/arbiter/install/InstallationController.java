/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter.install;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.IInstallationRequestApprovalListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.ISystemUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.sm.ASMMessage;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.sm.ArbiterAbstractSM;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

public class InstallationController {

    private boolean mIsmConnected = false;
    private ArbiterAbstractSM mArbiterStateMachine;
    private UPDATE_TYPE mTypeInProgress;
    private UPDATE_TYPE mTypePendingProcessing;
    private IInstallationRequestApprovalListener mListenerPendingProcessing;
    private List<ISystemUpdateListener> mISystemUpdateListeners = new LinkedList<ISystemUpdateListener>();
    private HashMap<UPDATE_TYPE, IInstallationRequestApprovalListener> mInstallationApprovalListeners = new HashMap<>();

    public InstallationController(ArbiterAbstractSM stateMachine) {
        mArbiterStateMachine = stateMachine;
    }

    public boolean installationRequest(UPDATE_TYPE type, IInstallationRequestApprovalListener listener) {
        boolean installationAllowed = false;

        CommonLog.i(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE, "installationRequest: type = " + type.toString());
        if (!mIsmConnected) {
            CommonLog.i(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE, "Installation denied, ISM is not connected");
            // If ISM not connected may not be allowed
            // not need to be handled from ArbiterStateMachine side
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_INSTALLATION_NOT_ALLOWED_ISM_NOT_CONNECTED);
            // not need to be handled from ArbiterStateMachine side
            mArbiterStateMachine.sendSMMessage(getInstallationNotAllowedMessage(type));
            // Save installation request with highest priority
            saveInstallationRequest(type, listener);
        } else if (listener == null) {
            CommonLog.i(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE, "Installation denied, IInstallationRequestApprovalListener is null");
            // Not need to be handled from ArbiterStateMachine side
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_INSTALLATION_REQUEST_LISTENER_NULL);
        } else if (mTypeInProgress == null) {
            CommonLog.i(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE, "Installation allowed, no other update in progress");
            // If there is no update in progress installation allowed
            // need to be handled from ArbiterStateMachine side notifyUpdateStateChanged AVAILABLE
            mArbiterStateMachine.sendSMMessage(getInstallationAllowedMessage(type));
            installationAllowed = true;
        } else if (type.isSamePriority(mTypeInProgress)) {
            CommonLog.i(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE, "Installation allowed, current update type equals with the pending one");
            // Need to be handled from ArbiterStateMachine side notifyUpdateStateChanged AVAILABLE
            mArbiterStateMachine.sendSMMessage(getInstallationAllowedMessage(type));
            installationAllowed = true;
        } else if (type.isHigherPriority(mTypeInProgress)) {
            CommonLog.i(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE, "Installation allowed, current update type has lower priority to the pending one");
            HashMap<UPDATE_TYPE, IInstallationRequestApprovalListener> installationApprovalListeners = getInstallationApprovalListenersCopy();
            IInstallationRequestApprovalListener listenerDenied = installationApprovalListeners.get(mTypeInProgress);
            installationDenied(mTypeInProgress, listenerDenied);
            // Need to be handled from ArbiterStateMachine side notifyUpdateStateChanged AVAILABLE
            mArbiterStateMachine.sendSMMessage(getInstallationAllowedMessage(type));
            installationAllowed = true;
        } else {
            // Not need to be handled from ArbiterStateMachine side
            CommonLog.i(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE, "Installation not allowed");
            mArbiterStateMachine.sendSMMessage(getInstallationNotAllowedMessage(type));
        }

        if (installationAllowed) {
            mTypeInProgress = type;
            mInstallationApprovalListeners.put(type, listener);
        }

        return installationAllowed;
    }

    public void installationFinished(UPDATE_TYPE type) {
        if (mInstallationApprovalListeners.containsKey(type)) {
            mInstallationApprovalListeners.remove(type);
            if (mInstallationApprovalListeners.isEmpty()) {
                mTypeInProgress = null;
            }
            finishSystemUpdate(type);
            // Need to be handled from ArbiterStateMachine side notifyUpdateStateChanged NOT_AVAILABLE
            mArbiterStateMachine.sendSMMessage(getInstallationFinished(type));
        } else {
            // Not need to be handled from ArbiterStateMachine side
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_INSTALLATION_FINISHED_NOT_PROCESSED);
        }
    }

    public void notifyInstallationGrantedIfInstallationPendingApprovalListenerExist() {
        if (mTypePendingProcessing != null) {
            // Send onRequestGranted() if ISM become available after installationRequest
            installationGranted(mTypePendingProcessing, mListenerPendingProcessing);
            mTypeInProgress = mTypePendingProcessing;
            mInstallationApprovalListeners.put(mTypePendingProcessing, mListenerPendingProcessing);
            mTypePendingProcessing = null;
            mListenerPendingProcessing = null;
        }
    }

    public void setIsmConnected(boolean value) {
        mIsmConnected = value;
    }

    public void startSystemUpdate(UPDATE_TYPE type) {
        CommonLog.w(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE,
                "startSystemUpdate UPDATE_TYPE: " + type.toString());
        List<ISystemUpdateListener> systemUpdateListeners = getISystemUpdateListenersCopy();
        for (ISystemUpdateListener listener: systemUpdateListeners) {
            try {
                listener.onUpdateStarted(type);
            } catch (RemoteException e) {
                CommonLog.w(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE,
                        "startSystemUpdate: RemoteException: " + e.toString());
            }
        }
    }

    public void finishSystemUpdate(UPDATE_TYPE type) {
        CommonLog.w(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE,
                "finishSystemUpdate UPDATE_TYPE: " + type.toString());
        if (type == UPDATE_TYPE.OTA_SYSTEM || type == UPDATE_TYPE.USB_SYSTEM) {
            CommonLog.w(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE,
                    "onUpdateFinished UPDATE_TYPE: " + type.toString());
            List<ISystemUpdateListener> systemUpdateListeners = getISystemUpdateListenersCopy();
            for (ISystemUpdateListener listener: systemUpdateListeners) {
                try {
                    listener.onUpdateFinished(type);
                } catch (RemoteException e) {
                    CommonLog.w(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE,
                            "notifySystemUpdateFinished: RemoteException: " + e.toString());
                }
            }
        }
    }

    public void addSystemUpdateListener(ISystemUpdateListener listener) {
        if (!mISystemUpdateListeners.contains(listener)) {
            mISystemUpdateListeners.add(listener);
            CommonLog.w(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE,
                    "addSystemUpdateListener: mISystemUpdateListener.add(listener)");
        } else {
            CommonLog.w(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE,
                    "addSystemUpdateListener: mISystemUpdateListener already contains this listener");
        }
    }

    private void saveInstallationRequest(UPDATE_TYPE type, IInstallationRequestApprovalListener listener) {
        if (mTypePendingProcessing == null) {
            mTypePendingProcessing = type;
            mListenerPendingProcessing = listener;
        } else if (mTypeInProgress.isHigherPriority(type)) {
            mTypePendingProcessing = type;
            mListenerPendingProcessing = listener;
        } else {
            CommonLog.i(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE, "saveInstallationRequest else clause");
        }
    }

    private void installationGranted(UPDATE_TYPE type, IInstallationRequestApprovalListener listener) {
        if (listener == null) {
            // Not need to be handled from ArbiterStateMachine side
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_LISTENER_IS_NULL);
            return;
        }
        try {
            // Need to be handled from ArbiterStateMachine side notifyUpdateStateChanged AVAILABLE
            mArbiterStateMachine.sendSMMessage(getGrantedMessage(type));
            listener.onRequestGranted();
        } catch (RemoteException e) {
            // Not need to be handled from ArbiterStateMachine side
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_LISTENER_NOTIFY_REMOTE_EXCEPTION);
        }
    }

    private void installationDenied(UPDATE_TYPE type, IInstallationRequestApprovalListener listener) {
        if (listener == null) {
            // Not need to be handled from ArbiterStateMachine side
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_LISTENER_IS_NULL);
            return;
        }
        try {
            // Need to be handled from ArbiterStateMachine side notifyUpdateStateChanged NOT_AVAILABLE
            mArbiterStateMachine.sendSMMessage(getDeniedMessage(type));
            listener.onRequestDenied();
        } catch (RemoteException e) {
            // Not need to be handled from ArbiterStateMachine side
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_LISTENER_NOTIFY_REMOTE_EXCEPTION);
        }
    }

    private ASMMessage getGrantedMessage(UPDATE_TYPE type) {
        switch (type) {
            case ROV:        return ASMMessage.SM_ROV_INSTALLATION_GRANTED;
            case USB_SYSTEM: return ASMMessage.SM_USB_SYSTEM_INSTALLATION_GRANTED;
            case USB_MAPS:   return ASMMessage.SM_USB_MAPS_INSTALLATION_GRANTED;
            case OTA_SYSTEM: return ASMMessage.SM_OTA_SYSTEM_INSTALLATION_GRANTED;
            case OTA_MAPS:   return ASMMessage.SM_OTA_MAPS_INSTALLATION_GRANTED;
            case OTA_TBM:    return ASMMessage.SM_OTA_TBM_INSTALLATION_GRANTED;
            default:         return ASMMessage.SM_NO_MESSAGE_FOUND;
        }
    }

    private ASMMessage getDeniedMessage(UPDATE_TYPE type) {
        switch (type) {
            case ROV:        return ASMMessage.SM_ROV_INSTALLATION_DENIED;
            case USB_SYSTEM: return ASMMessage.SM_USB_SYSTEM_INSTALLATION_DENIED;
            case USB_MAPS:   return ASMMessage.SM_USB_MAPS_INSTALLATION_DENIED;
            case OTA_SYSTEM: return ASMMessage.SM_OTA_SYSTEM_INSTALLATION_DENIED;
            case OTA_MAPS:   return ASMMessage.SM_OTA_MAPS_INSTALLATION_DENIED;
            case OTA_TBM:    return ASMMessage.SM_OTA_TBM_INSTALLATION_DENIED;
            default:         return ASMMessage.SM_NO_MESSAGE_FOUND;
        }
    }

    private ASMMessage getInstallationFinished(UPDATE_TYPE type) {
        switch (type) {
            case ROV:        return ASMMessage.SM_ROV_INSTALLATION_FINISHED;
            case USB_SYSTEM: return ASMMessage.SM_USB_SYSTEM_INSTALLATION_FINISHED;
            case USB_MAPS:   return ASMMessage.SM_USB_MAPS_INSTALLATION_FINISHED;
            case OTA_SYSTEM: return ASMMessage.SM_OTA_SYSTEM_INSTALLATION_FINISHED;
            case OTA_MAPS:   return ASMMessage.SM_OTA_MAPS_INSTALLATION_FINISHED;
            case OTA_TBM:    return ASMMessage.SM_OTA_TBM_INSTALLATION_FINISHED;
            default:         return ASMMessage.SM_NO_MESSAGE_FOUND;
        }
    }

    private ASMMessage getInstallationAllowedMessage(UPDATE_TYPE type) {
        switch (type) {
            case ROV:        return ASMMessage.SM_ROV_INSTALLATION_ALLOWED;
            case USB_SYSTEM: return ASMMessage.SM_USB_SYSTEM_INSTALLATION_ALLOWED;
            case USB_MAPS:   return ASMMessage.SM_USB_MAPS_INSTALLATION_ALLOWED;
            case OTA_SYSTEM: return ASMMessage.SM_OTA_SYSTEM_INSTALLATION_ALLOWED;
            case OTA_MAPS:   return ASMMessage.SM_OTA_MAPS_INSTALLATION_ALLOWED;
            case OTA_TBM:    return ASMMessage.SM_OTA_TBM_INSTALLATION_ALLOWED;
            default:         return ASMMessage.SM_NO_MESSAGE_FOUND;
        }
    }

    private ASMMessage getInstallationNotAllowedMessage(UPDATE_TYPE type) {
        switch (type) {
            case ROV:        return ASMMessage.SM_ROV_INSTALLATION_NOT_ALLOWED;
            case USB_SYSTEM: return ASMMessage.SM_USB_SYSTEM_INSTALLATION_NOT_ALLOWED;
            case USB_MAPS:   return ASMMessage.SM_USB_MAPS_INSTALLATION_NOT_ALLOWED;
            case OTA_SYSTEM: return ASMMessage.SM_OTA_SYSTEM_INSTALLATION_NOT_ALLOWED;
            case OTA_MAPS:   return ASMMessage.SM_OTA_MAPS_INSTALLATION_NOT_ALLOWED;
            case OTA_TBM:    return ASMMessage.SM_OTA_TBM_INSTALLATION_NOT_ALLOWED;
            default:         return ASMMessage.SM_NO_MESSAGE_FOUND;
        }
    }

    synchronized private HashMap<UPDATE_TYPE, IInstallationRequestApprovalListener> getInstallationApprovalListenersCopy() {
        return new HashMap<UPDATE_TYPE, IInstallationRequestApprovalListener>(mInstallationApprovalListeners);
    }

    synchronized private LinkedList<ISystemUpdateListener> getISystemUpdateListenersCopy() {
        return new LinkedList<ISystemUpdateListener>(mISystemUpdateListeners);
    }
}
