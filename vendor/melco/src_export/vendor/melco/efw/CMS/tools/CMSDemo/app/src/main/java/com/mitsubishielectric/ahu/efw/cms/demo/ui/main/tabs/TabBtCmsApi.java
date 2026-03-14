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
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.btapi.DialogSetBtVisibleForPair;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.btapi.DialogSwitchBtMode;
import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;

public class TabBtCmsApi extends MainMenuTabItem {
    @Override
    public void prepareTabToShow(View view, Context context) {
        prepareGetBluetoothOobInfo(view, context);
        prepareSwitchBtMode(view, context);
        prepareSetBtVisibleForPairDialog(view, context);
    }

    private void prepareGetBluetoothOobInfo(View view, Context context) {
        Button getBluetoothOobInfo = view.findViewById(R.id.idGetBluetoothOobInfo);
        getBluetoothOobInfo.setOnClickListener(arg0 -> {

            final Dialog dialog = new Dialog(context);
            dialog.setContentView(R.layout.dlg_get_bluetooth_oob_info);
            dialog.setTitle(R.string.get_bluetooth_oob_info);

            Button cancelButton = dialog.findViewById(R.id.idCancelGetBluetoothOobInfo);
            cancelButton.setOnClickListener(v -> dialog.dismiss());

            Button getBluetoothOobInfoButton = dialog.findViewById(R.id.idBtnGetBluetoothOobInfo);
            getBluetoothOobInfoButton.setOnClickListener(v -> {
                TextView txtOob = dialog.findViewById(R.id.idTxtBluetoothOob);
                BluetoothOobInfo oobInfo =
                        ConnectionManagementServiceManager.getInstance().getBluetoothOobInfo();
                String oob = "name=" + oobInfo.getName() + "\nmac=" + oobInfo.getMacAddress()
                        + "\ndeviceClass=" + oobInfo.getDeviceClass();
                txtOob.setText(oob);
            });
            dialog.show();

        });
    }

    private void prepareSwitchBtMode(View view, Context context) {
        Button switchBtMode = view.findViewById(R.id.idSwitchBtMode);
        switchBtMode.setOnClickListener(v -> {
            Dialog dialog = new DialogSwitchBtMode(context);
            dialog.show();
        });
    }

    private void prepareSetBtVisibleForPairDialog(View view, Context context) {
        Button setBtVisibleForPair = view.findViewById(R.id.idSetVisibleForPair);
        setBtVisibleForPair.setOnClickListener(v -> {
            Dialog dialog = new DialogSetBtVisibleForPair(context);
            dialog.show();
        });
    }
}
