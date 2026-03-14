/*
 * COPYRIGHT (c) 2022. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.wifiapi;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.usbapi.utils.Utils;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IActionListener;

public class DialogNetworkInfo extends Dialog {


    private TextView mLogTextView;
    private EditText netIdEditText;

    ConnectionManagementServiceManager cmsManager;

    public DialogNetworkInfo(@NonNull Context context) {
        super(context);

        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }

        prepareDialog();
    }

    private void prepareDialog() {
        this.setContentView(R.layout.dlg_network_info);
        this.setTitle(R.string.network_info);

        cmsManager = ConnectionManagementServiceManager.getInstance();

        setupUI();
        setupClickListeners();
    }

    private void setupUI() {
        mLogTextView = this.findViewById(R.id.idLog);
        netIdEditText = this.findViewById(R.id.netIdET);
    }

    private void setupClickListeners() {
        Button btnStartScan = this.findViewById(R.id.idBtnStartScan);
        btnStartScan.setOnClickListener(v -> {
            showLogs("startScan()", String.valueOf(cmsManager.startScan()));
        });

        Button btnGetConfiguredNetworks = this.findViewById(R.id.idBtnGetConfiguredNetworks);
        btnGetConfiguredNetworks.setOnClickListener(v -> {
            showLogs("getConfiguredNetworks()", cmsManager.getConfiguredNetworks().toString());
        });

        Button btnGetConnectionInfo = this.findViewById(R.id.idBtnGetConnectionInfo);
        btnGetConnectionInfo.setOnClickListener(v -> {
            showLogs("getConnectionInfo()", cmsManager.getConnectionInfo().toString());
        });

        Button btnGetPrivilegedConfiguredNetworks = this.findViewById(
                R.id.idBtnGetPrivilegedConfiguredNetworks);
        btnGetPrivilegedConfiguredNetworks.setOnClickListener(v -> {
            showLogs("getPrivilegedConfiguredNetworks()",
                    cmsManager.getPrivilegedConfiguredNetworks().toString());
        });

        Button btnGetScanResults = this.findViewById(R.id.idBtnGetScanResults);
        btnGetScanResults.setOnClickListener(v -> {
            showLogs("getScanResults()", cmsManager.getScanResults().toString());
        });

        Button btnForget = this.findViewById(R.id.idForgetButton);
        btnForget.setOnClickListener(v -> {
            int netId = Integer.parseInt(netIdEditText.getText().toString());
            IActionListener listener = generateActionListener();
            cmsManager.forget(netId, listener);
            showLogs("forget()", " = " + netId + " + listener: " + listener.hashCode());
        });

        Button btnForgetNull = this.findViewById(R.id.idForgetNullButton);
        btnForgetNull.setOnClickListener(v -> {
            int netId = Integer.parseInt(netIdEditText.getText().toString());
            cmsManager.forget(Integer.parseInt(netIdEditText.getText().toString()), null);
            showLogs("forget()", " = " + netId + " + listener: null");
        });
    }

    private void showLogs(String methodName, String results) {
        mLogTextView.append("\n" + Utils.getTimeStamp() + " - " + methodName + ": "
                + results);
    }

    private IActionListener generateActionListener() {
        return new IActionListener.Stub() {
            @Override
            public void onSuccess() throws RemoteException {
                showLogs("IActionListener", "onSuccess()");
            }

            @Override
            public void onFailure(int i) throws RemoteException {
                showLogs("IActionListener", "onFailure(" + i + ")");
            }
        };
    }
}
