/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.btapi;

import android.app.Activity;
import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.support.annotation.NonNull;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;

public class DialogSwitchBtMode extends Dialog {
    private TextView mLog;

    public DialogSwitchBtMode(@NonNull Context context) {
        super(context);
        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }
        prepareDialog();
    }

    private void prepareDialog() {
        this.setContentView(R.layout.dlg_switch_bt);
        this.setTitle(R.string.switch_bt_mode);
        mLog = this.findViewById(R.id.switch_bt_mode_text);
        mLog.setText("");

        Button switchBtOffButton = this.findViewById(R.id.switch_bt_off_button);
        switchBtOffButton.setOnClickListener(view1 -> {
            mLog.append('\n' + "disable bluetooth");
            boolean result = ConnectionManagementServiceManager.getInstance()
                    .switchBtMode(WirelessModeInfo.WirelessMode.MODE_NONE.getMask(), true);

            mLog.append(". Operation result = " + result);
            logCurrentBtState();
        });

        Button switchBtOnButton = this.findViewById(R.id.switch_bt_on_button);
        switchBtOnButton.setOnClickListener(v -> {
            mLog.append('\n' + "enable bluetooth");
            boolean result = ConnectionManagementServiceManager.getInstance()
                    .switchBtMode(WirelessModeInfo.WirelessMode.MODE_BT_ALL.getMask(), true);
            mLog.append(". Operation result = " + result);
            logCurrentBtState();
        });

        Button getCurrentBtStateButton = this.findViewById(R.id.switch_bt_get_current_state_btn);
        getCurrentBtStateButton.setOnClickListener(v -> {
            mLog.append('\n' + "get current state");
            logCurrentBtState();
        });

        Button clearButton = this.findViewById(R.id.switch_bt_mode_clear_log_btn);
        clearButton.setOnClickListener(v -> mLog.setText(""));

        Button closeButton = this.findViewById(R.id.switch_bt_close_btn);
        closeButton.setOnClickListener(v -> this.dismiss());
    }

    private void logCurrentBtState() {
        boolean btState = BluetoothAdapter.getDefaultAdapter().isEnabled();
        mLog.append(". current bt state = " + (btState ? "enabled" : "disabled"));
    }
}
