package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.generalcmsapi;

import android.app.Dialog;
import android.content.Context;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

/**
 * CACDF-98018: StressTestOnInvalidDevice
 */
public class DialogProjectionStressTest extends Dialog {
    private final TestCallback mCb = new TestCallback();
    private TextView mLog;

    public DialogProjectionStressTest(
            @NonNull Context context) {
        super(context);
        prepareDialog();
    }

    private void prepareDialog() {
        this.setContentView(R.layout.dlg_projection_stress_test_invalid_device);
        this.setTitle(R.string.projection_stress_test_invalid_device);
        Button cancelButton = this.findViewById(R.id.idCancelProjectionStressTest);
        cancelButton.setOnClickListener(v -> this.dismiss());

        mLog = this.findViewById(R.id.idProjectionStressTestText);

        Button projectionStressTestButton = this.findViewById(R.id.idProjectionStressTestButton);
        projectionStressTestButton.setOnClickListener(v -> {
            mLog.clearComposingText();
            mLog.setText(null);
            mLog.append('\n' + "projection_stress_test_invalid_device begin");

            ConnectionManagementServiceManager cms =
                    ConnectionManagementServiceManager.getInstance();
            AddBtDeviceResult result = cms.addBtDevice("name", "00:00:00:00:00:00");
            cms.setCapability(result.getDeviceId(), "wifi_AA");
            for (int i = 0; i < 3; i++) {
                cms.requestProjection(result.getDeviceId(), 22, mCb);
            }
        });
    }


    class TestCallback extends IConnectionManagementServiceCallback.Stub {
        @Override
        public void onFinish(int i) throws RemoteException {
            String result = "finish result: " + i + ": " + getProjectionEvent(i) + "\n";
            mLog.append(result);
        }

        private String getProjectionEvent(int event) {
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
