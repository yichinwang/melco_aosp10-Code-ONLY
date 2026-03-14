package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.generalcmsapi;

import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;

public class ForceWirelessDisableEnableDialog extends Dialog {

    public ForceWirelessDisableEnableDialog(@NonNull Context context) {
        super(context);
        prepareDialog();
    }

    private void prepareDialog() {
        setContentView(R.layout.dlg_forece_wireless_disable_enable);

        TextView log = this.findViewById(R.id.idTextOffModeLog);
        log.clearComposingText();
        log.setText(null);

        this.findViewById(R.id.idBtnForceWirelessEnable).setOnClickListener(view -> {
            boolean result = ConnectionManagementServiceManager.getInstance()
                    .forceWirelessEnable(new ForceWirelessSwitchCb(log, "enable"));
            if (!result) {
                new Handler().post(() -> printMsg(log, "enable", "check binder connection"));
            }
        });
        this.findViewById(R.id.idBtnForceWirelessDisable).setOnClickListener(view -> {
            boolean result = ConnectionManagementServiceManager.getInstance()
                    .forceWirelessDisable(new ForceWirelessSwitchCb(log, "disable"));
            if (!result) {
                new Handler().post(() -> printMsg(log, "disable", "check binder connection"));
            }
        });
        this.findViewById(R.id.idBtnForceBtGetOffMode).setOnClickListener(view -> {
            OffModeResult offMode = ConnectionManagementServiceManager.getInstance().getOffMode();
            new Handler().post(() -> printMsg(log, "get", offMode.asReadableString()));
        });
    }

    private static void printMsg(TextView log, String action, String msg) {
        if (log != null) {
            log.append("action: " + action + ":\n" + "msg: " + msg + "\n");
        }
    }

    private static final class ForceWirelessSwitchCb extends IOffModeCallback.Stub {

        private final String mAction;
        private final TextView mLog;

        private ForceWirelessSwitchCb(TextView log, String action) {
            mLog = log;
            mAction = action;
        }

        @Override
        public void onFinish(OffModeResult offModeResult) {
            printMsg(mLog, mAction, "" + offModeResult.asReadableString());
        }
    }
}
