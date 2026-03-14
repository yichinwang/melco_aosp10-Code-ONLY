/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs;

import android.app.Dialog;
import android.content.Context;
import android.support.v4.app.DialogFragment;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.generalcmsapi.DialogProjectionStressTest;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.generalcmsapi.ForceWirelessDisableEnableDialog;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.generalcmsapi.NotificationsDialog;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode;

import java.util.List;

import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_BT_ALL;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_STA;

public class TabGeneralCmsApi extends MainMenuTabItem {

    @Override
    public void prepareTabToShow(View view, Context context) {
        prepareNotificationsView(view, context);
        turnOnOffWireless(view, context);
        suspendRestoreWireless(view, context);
        getWirelessState(view, context);
        prepateProjectionStressTestInvalidDevice(view, context);
        forceWirelessControl(view, context);
    }

    private void forceWirelessControl(View view, Context context) {
        View.OnClickListener listener = v -> new ForceWirelessDisableEnableDialog(context).show();
        view.findViewById(R.id.idForceWirelessEnable).setOnClickListener(listener);
        view.findViewById(R.id.idForceWirelessDisable).setOnClickListener(listener);
        view.findViewById(R.id.idGetOffMode).setOnClickListener(listener);
    }

    private void prepateProjectionStressTestInvalidDevice(View view, Context context) {
        Button b = view.findViewById(R.id.idProjectionStressTestInvalidDevice);
        b.setOnClickListener(v -> {
            DialogProjectionStressTest dialog = new DialogProjectionStressTest(context);
            dialog.show();
        });
    }

    void prepareNotificationsView(View view, Context context) {
        Button b = view.findViewById(R.id.idShowNotifications);
        b.setOnClickListener(v -> {
            DialogFragment fragment = new NotificationsDialog(context);
            AppCompatActivity a = (AppCompatActivity) context;
            fragment.show(a.getSupportFragmentManager(), "");
        });
    }

    private void turnOnOffWireless(View view, Context context) {
        Button b = view.findViewById(R.id.idTurnOnOffWireless);
        b.setOnClickListener(arg0 -> {
            final Dialog dialog = new Dialog(context);
            dialog.setContentView(R.layout.dlg_turn_on_off_wireless);
            dialog.setTitle(R.string.turn_on_off_wireless);
            Button cancelButton = dialog.findViewById(R.id.idCancelTurnOnOffWireless);
            cancelButton.setOnClickListener(v -> dialog.dismiss());
            TextView log = dialog.findViewById(R.id.idTxtTurnOnOffWireless);
            TestCallback callback = new TestCallback(log);

            Button turnOnWirelessButton = dialog.findViewById(R.id.idBtnTurnOnWireless);
            turnOnWirelessButton.setOnClickListener(v -> {
                setStartMessaage(log, "turn_on_wireless_btn");
                ConnectionManagementServiceManager.getInstance().turnOnWireless(callback);
            });

            Button turnOffWirelessButton = dialog.findViewById(R.id.idBtnTurnOffWireless);
            turnOffWirelessButton.setOnClickListener(v -> {
                setStartMessaage(log, "turn_off_wireless_btn");
                ConnectionManagementServiceManager.getInstance().turnOffWireless(callback);
            });

            Button turnOffBluetoothAdapter = dialog.findViewById(R.id.idBtnTurnOffBt);
            turnOffBluetoothAdapter.setOnClickListener(v -> {
                setStartMessaage(log, "turn_off_bt_adapter");
                ConnectionManagementServiceManager.getInstance().turnOffBluetooth(callback);
            });

            dialog.show();
        });
    }

    private void getWirelessState(View view, Context context) {
        Button b = view.findViewById(R.id.idGetWirelessState);
        b.setOnClickListener(arg0 -> {
            final Dialog dialog = new Dialog(context);
            dialog.setContentView(R.layout.dlg_get_wireless_mode);
            dialog.setTitle(R.string.get_wireless_mode);
            Button cancelButton = dialog.findViewById(R.id.idCancelGetWirelessMode);
            cancelButton.setOnClickListener(v -> dialog.dismiss());
            TextView txtModes = dialog.findViewById(R.id.idTxtGetWirelessMode);

            Button getWirelessMode = dialog.findViewById(R.id.idGetWirelessMode);
            getWirelessMode.setOnClickListener(v -> {
                txtModes.setText(null);
                WirelessModeInfo info = ConnectionManagementServiceManager.getInstance().getWirelessMode();

                List<WirelessMode> modes = WirelessMode.getModes(info.getEnabled());
                txtModes.append("\n");
                txtModes.append("Wi-Fi AP: " + getState(modes, MODE_WIFI_AP) + "\n");
                txtModes.append("Wi-Fi STA: " + getState(modes, MODE_WIFI_STA) + "\n");
                txtModes.append("Bluetooth: " + getState(modes, MODE_BT_ALL) + "\n");
            });

            dialog.show();
        });
    }

    private String getState(List<WirelessMode> modes, WirelessMode modeBtAll) {
        return modes.contains(modeBtAll) ? "enabled" : "disabled";
    }

    private void suspendRestoreWireless(View view, Context context) {
        Button b = view.findViewById(R.id.idSuspendRestoreWireless);
        b.setOnClickListener(arg0 -> {
            final Dialog dialog = new Dialog(context);
            dialog.setContentView(R.layout.dlg_suspend_restore_wireless);
            dialog.setTitle(R.string.suspend_restore_wireless);
            Button cancelButton = dialog.findViewById(R.id.idCancelSuspendRestoreWireless);
            cancelButton.setOnClickListener(v -> dialog.dismiss());
            TextView log = dialog.findViewById(R.id.idTxtSuspendRestoreWireless);
            TestCallback callback = new TestCallback(log);

            Button suspendWireless = dialog.findViewById(R.id.idBtnSuspendWireless);
            suspendWireless.setOnClickListener(v -> {
                setStartMessaage(log, "suspend_wireless");
                ConnectionManagementServiceManager.getInstance().suspendWireless(callback);
            });

            Button restoreWireless = dialog.findViewById(R.id.idBtnRestoreWireless);
            restoreWireless.setOnClickListener(v -> {
                setStartMessaage(log, "restore_wireless");
                ConnectionManagementServiceManager.getInstance().restoreWireless(callback);
            });

            dialog.show();
        });
    }

    private void setStartMessaage(TextView view, String msg) {
        view.clearComposingText();
        view.setText(null);
        view.append('\n' + msg);
    }

    private static class TestCallback extends IConnectionManagementServiceCallback.Stub {

        private final TextView mView;

        TestCallback(TextView view) {
            mView = view;
        }

        @Override
        public void onFinish(int i) {
            String result = '\n' + "state: " + getWirelessSwitcherEvent(i);
            mView.append(result);
        }

        private String getWirelessSwitcherEvent(int event) {
            String result;

            switch (event) {
                case Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED:
                    result = "WIFI_ADAPTER_DISABLED";
                    break;
                case Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED:
                    result = "WIFI_AP_DISABLED";
                    break;
                case Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED:
                    result = "BT_ADAPTER_DISABLED";
                    break;
                case Constants.WirelessSwitcherEvent.WIFI_ADAPTER_ENABLED:
                    result = "WIFI_ADAPTER_ENABLED";
                    break;
                case Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED:
                    result = "WIFI_AP_ENABLED";
                    break;
                case Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED:
                    result = "BT_ADAPTER_ENABLED";
                    break;
                case Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR:
                    result = "WIFI_ACTION_ERROR";
                    break;
                case Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR:
                    result = "WIFI_AP_ACTION_ERROR";
                    break;
                case Constants.WirelessSwitcherEvent.BT_ACTION_ERROR:
                    result = "BT_ACTION_ERROR";
                    break;
                case Constants.WirelessSwitcherEvent.BT_ACTION_SKIPPED:
                    result = "BT_ACTION_SKIPPED";
                    break;
                case Constants.WirelessSwitcherEvent.WIFI_ACTION_SKIPPED:
                    result = "WIFI_ACTION_SKIPPED";
                    break;
                case Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_SKIPPED:
                    result = "WIFI_AP_ACTION_SKIPPED";
                    break;
                case Constants.WirelessSwitcherEvent.REJECT_DUE_TO_OFF_MODE:
                    result = "REJECT_DUE_TO_OFF_MODE";
                    break;
                case Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE:
                    result = "STATUS_ONHOLD_DUE_TO_OFF_MODE";
                    break;
                case Constants.WirelessSwitcherEvent.REJECT_AP_ON_DURING_WIRED_PROJECTION:
                    result = "REJECT_AP_ON_DURING_WIRED_PROJECTION";
                    break;
                case Constants.WirelessSwitcherEvent.REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY:
                    result = "REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY";
                    break;
                default:
                    result = "UNKNOWN STATUS";
                    break;
            }

            return result;
        }
    }
}
