/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs;

import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.widget.Button;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi.DialogForceCheckSuspendUsbState;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi.DialogRequestUsbMode;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi.DialogUsbPortChangeCallback;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi.DialogUsbPortData;

public class TabUsbCmsApi extends MainMenuTabItem {

    @Override
    public void prepareTabToShow(View view, Context context) {
        prepareUsbSwitchMode(view, context);
        prepareDialogForceCheckSuspendState(view, context);
        prepareUsbPortChangeCallback(view, context);
        prepareUsbPortData(view, context);
    }

    private void prepareDialogForceCheckSuspendState(View view, Context context) {
        Button button = view.findViewById(R.id.forceCheckSuspendedUsbState);
        button.setOnClickListener(arg0 -> {
           Dialog dialog = new DialogForceCheckSuspendUsbState(context);
           dialog.show();
        });
    }

    private void prepareUsbSwitchMode(View view, Context context) {
        Button buttonUsbSwitchMode = view.findViewById(R.id.switchUsbMode);
        buttonUsbSwitchMode.setOnClickListener(arg0 -> {
            final Dialog dialog = new DialogRequestUsbMode(context);
            dialog.show();
        });
    }

    private void prepareUsbPortChangeCallback(View view, Context context) {
        Button buttonUsbPortChangeCallback = view.findViewById(R.id.UsbPortChangeCallback);
        buttonUsbPortChangeCallback.setOnClickListener(v -> {
            final Dialog dialog = new DialogUsbPortChangeCallback(context);
            dialog.show();
        });
    }

    private void prepareUsbPortData(View view, Context context) {
        Button buttonUsbPortData = view.findViewById(R.id.usbPortData);
        buttonUsbPortData.setOnClickListener(v -> {
            final Dialog dialog = new DialogUsbPortData(context);
            dialog.show();
        });
    }
}
