/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Message;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.IUsbModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;

public class UsbModeUpdateCallback extends IUsbModeCallback.Stub {
    private final static String FORMAT = "Status: %s\nDevId: %d";
    private TextView mUsbModeUpdateCallback;
    private final Handler myHandlerUsbModeChanged =
            new Handler() {
                @SuppressLint("HandlerLeak")
                public void handleMessage(Message msg) {
                    String message = (String) msg.obj;
                    mUsbModeUpdateCallback.setText(message);
                }
            };

    @Override
    public void onFinish(UsbModeResponse response) {
        Message ms = Message.obtain();
        String status;
        String message;
        switch (response.getStatus()) {
            case 0:
                status = "SUCCEED";
                break;
            case 1:
                status = "CMS_TIMEOUT";
                break;
            case 2:
                status = "STATUS_FAILED";
                break;
            case 3:
                status = "APP_ERR_BAD_REQUEST";
                break;
            case 4:
                status = "REQUESTED_DEVICE_IS_NULL";
                break;
            case 5:
                status = "DEPRECATED";
                break;
            default:
                status = "UNKNOWN RESPONSE";
                break;
        }

        message = String.format(FORMAT, status, response.getDeviceId());
        message = message + "\nUsbDevice: " + response.getUsbDevice();
        message = message + "\nUsbPath: " + response.getUsbPath();
        ms.obj = message;
        ms.setTarget(myHandlerUsbModeChanged);
        ms.sendToTarget();
    }

    public void setEditText(TextView usbModeUpdateCallback) {
        mUsbModeUpdateCallback = usbModeUpdateCallback;
    }
}
