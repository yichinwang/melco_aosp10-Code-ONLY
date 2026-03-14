/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import static com.mitsubishielectric.ahu.appservice.ota.common.usb.UsbUpdateFileChecker.USB_MAPS_UPDATE_FILE_REGEX;
import static com.mitsubishielectric.ahu.appservice.ota.common.usb.UsbUpdateFileChecker.USB_SYSTEM_UPDATE_FILE_REGEX;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.IUSBListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.ota.common.usb.USBReceiver;
import com.mitsubishielectric.ahu.appservice.ota.common.usb.UsbUpdateFileChecker;

import java.util.HashMap;

public class USBController extends USBReceiver {

    private ArbiterAbstractSM mArbiterStateMachine;
    private HashMap<UPDATE_TYPE, IUSBListener> mUSBAttachListeners = new HashMap<>();
    private boolean mEsmConnected = false;
    private boolean mIsSystemUpdateFileExistCheckRequired = false;

    public USBController(Context context, ArbiterAbstractSM stateMachine) {
        super(new USBListenerProxy(stateMachine), context);
        mArbiterStateMachine = stateMachine;
    }

    public void addUSBListener(UPDATE_TYPE type, IUSBListener listener) {
        mUSBAttachListeners.put(type, listener);
        // Next expected UPDATE_TYPE: USB_SYSTEM, USB_MAPS
        // Need to be handled from ArbiterStateMachine side: checkISSystemUpdateFileExist() or checkIsMapsUpdateExist()
        mArbiterStateMachine.sendSMMessage(getUSBAddListenerMessage(type));
    }

    public void notifyESMConnectionStateChangeded(boolean bConnected) {
        if (!mEsmConnected && bConnected && mIsSystemUpdateFileExistCheckRequired) {
            mIsSystemUpdateFileExistCheckRequired = false;
            checkISSystemUpdateFileExistInternal();
        }
        mEsmConnected = bConnected;
    }

    public void checkISSystemUpdateFileExist() {
        if (mEsmConnected) {
            checkISSystemUpdateFileExistInternal();
        } else {
            mIsSystemUpdateFileExistCheckRequired = true;
        }
    }

    private void checkISSystemUpdateFileExistInternal() {
        UsbUpdateFileChecker.checkUSBUpdateFileNonBlock(getPathToUsb(), USB_SYSTEM_UPDATE_FILE_REGEX, pathToUpdateFile -> {
            if (pathToUpdateFile != null) {
                // Need to be handled from ArbiterStateMachine side: notifyUSBListenerStorageAttached(UPDATE_TYPE.USB_SYSTEM)
                mArbiterStateMachine.sendSMMessage(ASMMessage.SM_SYSTEM_UPDATE_FILE_FOUND);
            } else {
                // Need to be handled from ArbiterStateMachine side: checkIsMapsUpdateExist()
                mArbiterStateMachine.sendSMMessage(ASMMessage.SM_SYSTEM_UPDATE_FILE_NOT_FOUND);
            }
        });
    }

    public void checkIsMapsUpdateExist() {
        UsbUpdateFileChecker.checkUSBUpdateFileNonBlock(getPathToUsb(), USB_MAPS_UPDATE_FILE_REGEX, pathToUpdateFile -> {
            if (pathToUpdateFile != null) {
                // Need to be handled from ArbiterStateMachine side: notifyUSBListenerStorageAttached(UPDATE_TYPE.USB_MAPS)
                mArbiterStateMachine.sendSMMessage(ASMMessage.SM_MAPS_UPDATE_FILE_FOUND);
            } else {
                // Not need to be handled from ArbiterStateMachine side
                mArbiterStateMachine.sendSMMessage(ASMMessage.SM_MAPS_UPDATE_FILE_NOT_FOUND);
            }
        });
    }

    public void notifyUSBListenerStorageAttached(UPDATE_TYPE type) {
        HashMap<UPDATE_TYPE, IUSBListener> usbListeners = getUSBAttachListenersCopy();
        if (usbListeners.containsKey(type)) {
            // Notify corresponding listener that USB media device attached
            usbAttached(type, getPathToUsb(), usbListeners.get(type));
        }
    }

    public void notifyUSBDetached() {
        HashMap<UPDATE_TYPE, IUSBListener> usbAttachListeners = getUSBAttachListenersCopy();
        // Notify all listeners that USB media device attached
        for (UPDATE_TYPE type : usbAttachListeners.keySet()) {
            usbDetached(type, usbAttachListeners.get(type));
        }
    }

    private boolean isUpdateFileExist(String regExpr) {
        if (getPathToUsb() != null && UsbUpdateFileChecker.checkUSBUpdateFile(getPathToUsb(), regExpr) != null) {
            return true;
        }
        return false;
    }

    private ASMMessage getUSBAddListenerMessage(UPDATE_TYPE type) {
        switch (type) {
            case USB_SYSTEM: return ASMMessage.SM_USB_SYSTEM_LISTENER_ADD;
            case USB_MAPS: return ASMMessage.SM_USB_MAPS_LISTENER_ADD;
            default: return ASMMessage.SM_NO_MESSAGE_FOUND;
        }
    }

    private ASMMessage getUSBNotifyUpdateFoundMessage(UPDATE_TYPE type) {
        switch (type) {
            case USB_SYSTEM: return ASMMessage.SM_NOTIFY_SYSTEM_UPDATE_FILE_FOUND;
            case USB_MAPS: return ASMMessage.SM_NOTIFY_MAPS_UPDATE_FILE_FOUND;
            default: return ASMMessage.SM_NO_MESSAGE_FOUND;
        }
    }

    private void usbAttached(UPDATE_TYPE type, String pathToUsb, IUSBListener listener) {
        if (listener == null) {
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_LISTENER_IS_NULL);
            return;
        }
        try {
            mArbiterStateMachine.sendSMMessage(getUSBNotifyUpdateFoundMessage(type));
            listener.onUSBAttached(pathToUsb);
        } catch (RemoteException e) {
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_LISTENER_NOTIFY_REMOTE_EXCEPTION);
        }
    }

    private void usbDetached(UPDATE_TYPE type, IUSBListener listener) {
        if (listener == null) {
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_LISTENER_IS_NULL);
            return;
        }
        try {
            listener.onUSBDetached();
        } catch (RemoteException e) {
            mArbiterStateMachine.sendSMMessage(ASMMessage.SM_LISTENER_NOTIFY_REMOTE_EXCEPTION);
        }
    }

    synchronized private HashMap<UPDATE_TYPE, IUSBListener> getUSBAttachListenersCopy() {
        return new HashMap<UPDATE_TYPE, IUSBListener>(mUSBAttachListeners);
    }
}
