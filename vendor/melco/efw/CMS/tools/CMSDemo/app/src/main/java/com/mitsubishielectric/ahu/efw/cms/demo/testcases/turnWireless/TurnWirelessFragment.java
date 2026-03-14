package com.mitsubishielectric.ahu.efw.cms.demo.testcases.turnWireless;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

public class TurnWirelessFragment extends Fragment {

    TestCallback mCallback;
    TextView mLog;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mCallback = new TestCallback();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_turn_wireless, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.turn_off_wireless_btn).setOnClickListener(view1 -> {
            mLog.append('\n' + "turn_off_wireless_btn");
            ConnectionManagementServiceManager.getInstance()
                    .turnOffWireless(mCallback);
        });
        view.findViewById(R.id.turn_on_wireless_btn).setOnClickListener(view1 -> {
            mLog.append('\n' + "turn_on_wireless_btn");
            ConnectionManagementServiceManager.getInstance()
                    .turnOnWireless(mCallback);
        });
        view.findViewById(R.id.suspend_btn).setOnClickListener(view1 -> {
            mLog.append('\n' + "suspend_btn");
            ConnectionManagementServiceManager.getInstance()
                    .suspendWireless(mCallback);
        });
        view.findViewById(R.id.restore_btn).setOnClickListener(view1 -> {
            mLog.append('\n' + "restore_btn");
            ConnectionManagementServiceManager.getInstance()
                    .restoreWireless(mCallback);
        });
        view.findViewById(R.id.turn_off_bt_btn).setOnClickListener(view1 -> {
            mLog.append('\n' + "turn_off_bt_btn");
            ConnectionManagementServiceManager.getInstance()
                    .turnOffBluetooth(mCallback);
        });
        view.findViewById(R.id.clear_log_btn).setOnClickListener(view1 -> {
            mLog.append('\n' + "clear" );
            mLog.setText(null);
        });
        mLog = view.findViewById(R.id.turn_wireless_text);
    }

    private class TestCallback extends IConnectionManagementServiceCallback.Stub {

        @Override
        public void onFinish(int i) {
            String result = '\n' + "state: " + getWirelessSwitcherEvent(i);
            mLog.append(result);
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
