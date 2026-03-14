/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs;

import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.wifiapi.DialogNetworkInfo;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.wifiapi.DialogRequestSwitchWifiAdapters;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.wifiapi.DialogSetupWiFiAp;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.wifiapi.DialogSwitchWiFiMode;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;

public class TabWiFiCmsApi extends MainMenuTabItem {
    @Override
    public void prepareTabToShow(View view, Context context) {
        prepareGetApInterfaceName(view, context);
        prepareRequestSwitchWifiAdapters(view, context);
        prepareSwitchWifiMode(view, context);
        prepareSetupWiFiAp(view, context);
        prepareNetworkInfo(view, context);
    }

    private void prepareRequestSwitchWifiAdapters(View view, Context context) {
        Button button = view.findViewById(R.id.idRequestSwitchWifiAdapters);
        button.setOnClickListener(v -> {
            Dialog dialog = new DialogRequestSwitchWifiAdapters(context);
            dialog.show();
        });
    }

    private void prepareGetApInterfaceName(View view, Context context) {
        Button getApInterfaceNameButton = view.findViewById(R.id.idGetApInterfaceName);
        getApInterfaceNameButton.setOnClickListener(arg0 -> {
            final Dialog dialog = new Dialog(context);
            dialog.setContentView(R.layout.dlg_get_ap_interface_name);
            dialog.setTitle("Get AP interface Name");

            Button cancelButton = dialog.findViewById(R.id.idCancelGetAPInterfaceNameDialog);
            cancelButton.setOnClickListener(v -> dialog.dismiss());

            Button getNameButton = dialog.findViewById(R.id.idBtnGetAPInterfaceName);
            getNameButton.setOnClickListener(v -> {
                TextView txtAPName = dialog.findViewById(R.id.idTxtAPInterfaceName);
                String name = ConnectionManagementServiceManager.getInstance().getApInterfaceName();
                txtAPName.setText(name);
            });
            dialog.show();
        });
    }

    private void prepareSwitchWifiMode(View view, Context context) {
        Button button = view.findViewById(R.id.idSwitchWifiMode);
        button.setOnClickListener(v -> {
            Dialog dialog = new DialogSwitchWiFiMode(context);
            dialog.show();
        });
    }

    private void prepareSetupWiFiAp(View view, Context context) {
        Button button = view.findViewById(R.id.idSetupWifiAp);
        button.setOnClickListener(v -> {
            Dialog dialog = new DialogSetupWiFiAp(context);
            dialog.show();
        });
    }

    private void prepareNetworkInfo(View view, Context context) {
        Button button = view.findViewById(R.id.idSetupNetworkInfo);
        button.setOnClickListener(v -> {
            Dialog dialog = new DialogNetworkInfo(context);
            dialog.show();
        });
    }
}
