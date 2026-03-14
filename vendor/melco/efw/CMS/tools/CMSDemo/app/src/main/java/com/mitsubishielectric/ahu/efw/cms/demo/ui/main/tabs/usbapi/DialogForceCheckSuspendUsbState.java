package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi;

import android.app.Dialog;
import android.content.Context;
import android.support.annotation.NonNull;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;

public class DialogForceCheckSuspendUsbState extends Dialog {
    private TextView mLog;

    public DialogForceCheckSuspendUsbState(
            @NonNull Context context) {
        super(context);
        prepareDialog();
    }

    private void prepareDialog() {
        this.setContentView(R.layout.dlg_force_check_suspend_usb_state);
        this.setTitle(R.string.projection_stress_test_invalid_device);
        Button cancelButton = this.findViewById(R.id.idCancelForceCheckSuspendUsbState);
        cancelButton.setOnClickListener(v -> this.dismiss());

        mLog = this.findViewById(R.id.idCancelForceCheckSuspendUsbText);

        Button projectionStressTestButton = this.findViewById(R.id.idForceCheckSuspendUsbStateBtn);
        projectionStressTestButton.setOnClickListener(v -> {
            mLog.clearComposingText();
            mLog.setText(null);
            mLog.append('\n' + "projection_stress_test_invalid_device begin\n");

            ConnectionManagementServiceManager cms =
                    ConnectionManagementServiceManager.getInstance();
            String result = "" + cms.forceCheckSuspendedUsbState();
            mLog.append(result);
        });
    }
}
