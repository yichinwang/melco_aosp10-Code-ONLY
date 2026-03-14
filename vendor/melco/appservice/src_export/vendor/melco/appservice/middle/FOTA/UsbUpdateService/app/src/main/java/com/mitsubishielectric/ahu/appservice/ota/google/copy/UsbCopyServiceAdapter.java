/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.copy;

import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.USBAbstractSM;

public class UsbCopyServiceAdapter {

    private Context mContext;
    private IUsbCopyService mUsbCopyService;
    private USBAbstractSM mStateMachine;

    private ServiceConnection mUsbCopyServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            mUsbCopyService = IUsbCopyService.Stub.asInterface(service);
            notifyUsbCopyServiceConnected();
        }

        @Override
        public void onServiceDisconnected(ComponentName className) {
            mUsbCopyService = null;
        }
    };

    public UsbCopyServiceAdapter(Context c) {
        mContext = c;
    }

    public void setStateMachne(USBAbstractSM stateMachine) {
        mStateMachine = stateMachine;
    }

    public int copy(String src, String dst) {
        int result = Error.ERROR_GENERAL;
        if (mUsbCopyService != null) {
            try {
                result = mUsbCopyService.copy(src, dst);
            } catch (RemoteException e) {
                result = Error.ERROR_USB_COPY;
            }
        }
        return result;
    }

    public void connect() {
        if (mUsbCopyService != null) {
            notifyUsbCopyServiceConnected();
        } else if (mUsbCopyService == null && mContext != null) {
            Intent intent = new Intent();
            intent.setClassName(mContext.getPackageName(), UsbCopyService.class.getName());
            mContext.bindService(intent, mUsbCopyServiceConnection, Context.BIND_AUTO_CREATE);
        } else {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral,
                    "UsbCopyServiceAdapter: connect: mUsbCopyService: " + mUsbCopyService + " mContext: " + mContext);
        }
    }

    public void disconnect() {
        if (mUsbCopyService != null && mContext != null) {
            mContext.unbindService(mUsbCopyServiceConnection);
            mUsbCopyService = null;
        } else {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral,
                    "UsbCopyServiceAdapter: disconnect: mUsbCopyService: " + mUsbCopyService + " mContext: " + mContext);
        }
    }

    private void notifyUsbCopyServiceConnected() {
        if (mStateMachine != null) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_USB_COPY_SERVICE_CONNECTED);
        }
    }
}
