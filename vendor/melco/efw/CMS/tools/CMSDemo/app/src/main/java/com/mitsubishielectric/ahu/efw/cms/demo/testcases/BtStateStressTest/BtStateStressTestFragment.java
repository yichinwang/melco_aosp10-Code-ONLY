package com.mitsubishielectric.ahu.efw.cms.demo.testcases.BtStateStressTest;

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


public class BtStateStressTestFragment extends Fragment {
    TestCallback mCb = new TestCallback();
    TextView mLog;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bt_state_stress_test, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.bt_start_stress_test).setOnClickListener(view1 -> {
            mLog.append('\n' + "turn off and turn on bt adapter");
            ConnectionManagementServiceManager.getInstance().turnOffWireless(mCb);
            ConnectionManagementServiceManager.getInstance().turnOnWireless(mCb);
            ConnectionManagementServiceManager.getInstance().turnOffWireless(mCb);
            ConnectionManagementServiceManager.getInstance().turnOnWireless(mCb);
            ConnectionManagementServiceManager.getInstance().turnOffWireless(mCb);
        });
        view.findViewById(R.id.bt_stress_test_clear).setOnClickListener(view1 -> {
            mLog.append('\n' + "turn off and turn on bt adapter");
            mLog.setText(" ");
        });
        mLog = view.findViewById(R.id.bt_stress_log);
    }

    class TestCallback extends IConnectionManagementServiceCallback.Stub {

        @Override
        public void onFinish(int i) {
            mLog.append('\n' + getWirelessSwitcherEvent(i));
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
