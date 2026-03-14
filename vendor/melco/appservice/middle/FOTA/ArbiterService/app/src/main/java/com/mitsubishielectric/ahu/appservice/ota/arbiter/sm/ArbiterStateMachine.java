/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import android.content.Context;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;

public class ArbiterStateMachine extends ArbiterAbstractSM {
    private static final String TAG = ArbiterStateMachine.class.getSimpleName();

    // Initial state of the state machine after power on
    private AbstractState mIdleState;
    private long mConnectionRetryCounter = 0;
    private static final long ISM_CONNECTION_RETRY_TIMEOUT = 3000;

    public ArbiterStateMachine(String machineName, Context c) {
        super(machineName, c);
        mIdleState = new IdleState("IdleState");
        addState(mIdleState);
        setInitialState(mIdleState);
    }

    class IdleState extends AbstractState {
        public IdleState(String name) {
            super(name);
        }


        @Override
        public void enter() {
            super.enter();
            sendSMMessageDelayed(ASMMessage.SM_MESSAGE_ISM_CONNECTION_RETRY, ISM_CONNECTION_RETRY_TIMEOUT);
        }

        @Override
        public boolean processMessage(Message message) {
            super.processMessage(message);
            switch (ASMMessage.from(message.what)) {
                case SM_MESSAGE_ISM_CONNECTED:
                    getFacade().getInstallationController().setIsmConnected(true);
                    removeSMMessages(ASMMessage.SM_MESSAGE_ISM_CONNECTION_RETRY);
                    getFacade().getInstallationController().notifyInstallationGrantedIfInstallationPendingApprovalListenerExist();
                    return HANDLED;
                case SM_CANNOT_NOTIFY_ISM_IT_IS_NOT_CONNECTED:
                    return HANDLED;
                case SM_MESSAGE_ISM_CONNECTION_RETRY:
                    connectToISMRetry();
                    return HANDLED;
                case SM_USB_MEDIA_STORAGE_DEVICE_MOUNTED:
                    getFacade().getUSBontroller().checkISSystemUpdateFileExist();
                    return HANDLED;
                case SM_USB_SYSTEM_LISTENER_ADD:
                    // Check is system update exist if USB_SYSTEM listener connected after system media mounted
                    getFacade().getUSBontroller().checkISSystemUpdateFileExist();
                    return HANDLED;
                case SM_USB_MEDIA_STORAGE_DEVICE_UNMOUNTED:
                    getFacade().getUSBontroller().notifyUSBDetached();
                    return HANDLED;
                case SM_SYSTEM_UPDATE_FILE_FOUND:
                    getFacade().getUSBontroller().notifyUSBListenerStorageAttached(UPDATE_TYPE.USB_SYSTEM);
                    return HANDLED;
                case SM_SYSTEM_UPDATE_FILE_NOT_FOUND:
                    getFacade().getUSBontroller().checkIsMapsUpdateExist();
                    return HANDLED;
                case SM_USB_MAPS_LISTENER_ADD:
                    // Check is maps update exist if USB_MAPS listener connected after system media mounted
                    getFacade().getUSBontroller().checkIsMapsUpdateExist();
                    return HANDLED;
                case SM_MAPS_UPDATE_FILE_FOUND:
                    getFacade().getUSBontroller().notifyUSBListenerStorageAttached(UPDATE_TYPE.USB_MAPS);
                    return HANDLED;
                case SM_USB_SYSTEM_INSTALLATION_GRANTED:
                case SM_USB_SYSTEM_INSTALLATION_ALLOWED:
                case SM_OTA_SYSTEM_INSTALLATION_GRANTED:
                case SM_OTA_SYSTEM_INSTALLATION_ALLOWED:
                    getFacade().getIsmController().notifyFotaUpdateStateChanged(EFotaUpdateState.AVAILABLE);
                    return HANDLED;
                case SM_USB_SYSTEM_INSTALLATION_FINISHED:
                case SM_USB_SYSTEM_INSTALLATION_DENIED:
                case SM_OTA_SYSTEM_INSTALLATION_FINISHED:
                case SM_OTA_SYSTEM_INSTALLATION_DENIED:
                    getFacade().getIsmController().notifyFotaUpdateStateChanged(EFotaUpdateState.NOT_AVAILABLE);
                    return HANDLED;
                case SM_USB_MAPS_INSTALLATION_GRANTED:
                case SM_USB_MAPS_INSTALLATION_ALLOWED:
                case SM_OTA_MAPS_INSTALLATION_GRANTED:
                case SM_OTA_MAPS_INSTALLATION_ALLOWED:
                    getFacade().getIsmController().notifyMotaUpdateStateChanged(EMotaUpdateStatus.AVAILABLE);
                    return HANDLED;
                case SM_USB_MAPS_INSTALLATION_FINISHED:
                case SM_USB_MAPS_INSTALLATION_DENIED:
                case SM_OTA_MAPS_INSTALLATION_FINISHED:
                case SM_OTA_MAPS_INSTALLATION_DENIED:
                    getFacade().getIsmController().notifyMotaUpdateStateChanged(EMotaUpdateStatus.NOT_AVAILABLE);
                    return HANDLED;
                case SM_ROV_INSTALLATION_GRANTED:
                case SM_ROV_INSTALLATION_ALLOWED:
                case SM_OTA_TBM_INSTALLATION_GRANTED:
                case SM_OTA_TBM_INSTALLATION_ALLOWED:
                    getFacade().getIsmController().notifyTBMFotaUpdateStateChanged(ETbmFotaUpdateStatus.AVAILABLE);
                    return HANDLED;
                case SM_ROV_INSTALLATION_FINISHED:
                case SM_ROV_INSTALLATION_DENIED:
                case SM_OTA_TBM_INSTALLATION_FINISHED:
                case SM_OTA_TBM_INSTALLATION_DENIED:
                    getFacade().getIsmController().notifyTBMFotaUpdateStateChanged(ETbmFotaUpdateStatus.NOT_AVAILABLE);
                    return HANDLED;

                default:
                    return NOT_HANDLED;
            }
        }

        private void connectToISMRetry() {
            if (mConnectionRetryCounter < 2) {
                mConnectionRetryCounter += 1;
                getFacade().getIsmController().reconnectToISM(mContext);
                sendSMMessageDelayed(ASMMessage.SM_MESSAGE_ISM_CONNECTION_RETRY, ISM_CONNECTION_RETRY_TIMEOUT);
            } else {
                removeSMMessages(ASMMessage.SM_MESSAGE_ISM_CONNECTION_RETRY);
                logState("Reconnection retry counter reached max value");
            }
        }
    }
}
