/*
 * COPYRIGHT (c) 2022. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.support.annotation.NonNull;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi.utils.Utils;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;

public class DialogUsbPortData extends Dialog {

    private TextView mLogTextView;
    ConnectionManagementServiceManager cmsManager;

    public DialogUsbPortData(@NonNull Context context) {
        super(context);

        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }

        prepareDialog();
    }

    private void prepareDialog() {
        this.setContentView(R.layout.dlg_usb_port_data);
        this.setTitle(R.string.switch_wifi_mode);

        cmsManager = ConnectionManagementServiceManager.getInstance();

        setupUI();
        setupClickListeners();
    }

    private void setupUI() {
        mLogTextView = this.findViewById(R.id.idLog);
    }

    private void setupClickListeners() {
        Button btnGetUsbPowerLoadStatus = this.findViewById(R.id.idBtnGetUsbPowerLoadStatus);
        btnGetUsbPowerLoadStatus.setOnClickListener(v -> {
            mLogTextView.append("\n" + Utils.getTimeStamp() + " - getUsbPowerLoadStatus(). Result: "
                    + cmsManager.getUsbPowerLoadStatus());
        });

        Button btnGetUSBPortUsage = this.findViewById(R.id.idBtnGetUSBPortUsage);
        btnGetUSBPortUsage.setOnClickListener(v -> {
            mLogTextView.append("\n" + Utils.getTimeStamp() + " - getUSBPortUsage(). Result: "
                    + cmsManager.getUSBPortUsage());
        });
    }
}
