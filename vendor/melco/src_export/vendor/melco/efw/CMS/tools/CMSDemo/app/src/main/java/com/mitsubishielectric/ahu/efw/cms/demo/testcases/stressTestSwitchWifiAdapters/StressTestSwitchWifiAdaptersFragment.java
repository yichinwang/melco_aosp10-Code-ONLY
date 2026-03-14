package com.mitsubishielectric.ahu.efw.cms.demo.testcases.stressTestSwitchWifiAdapters;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

import java.util.Objects;

public class StressTestSwitchWifiAdaptersFragment extends Fragment {

    TextView mLog;
    private TestWifiCallback mCb = new TestWifiCallback();

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stress_test_request_switch_wifi_adapters,
                container,
                false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.stress_test_switch_adapters_btn).setOnClickListener(view1 -> {
            ConnectionManagementServiceManager instance =
                    ConnectionManagementServiceManager.getInstance();
            WifiModeInfo enableInfo = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_STA,
                    WifiModeInfo.FLAG_WIFI_STA,
                    WifiModeInfo.FLAG_WIFI_STA,
                    WifiModeInfo.FLAG_WIFI_STA);

            WifiModeInfo disableInfo = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_STA,
                    WifiModeInfo.FLAG_WIFI_STA,
                    WifiModeInfo.FLAG_WIFI_STA,
                    0);

            instance.requestSwitchWifiAdapters(disableInfo, mCb);
            instance.requestSwitchWifiAdapters(enableInfo, mCb);
            instance.requestSwitchWifiAdapters(enableInfo, mCb);
        });
        mLog = view.findViewById(R.id.stress_log_test_switch_adapters_btn);

        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        getContext().registerReceiver(mReceiver, intentFilter);
    }

    private class TestWifiCallback extends IWifiModeCallback.Stub {

        @Override
        public void onApStateChanged(int i) {

        }

        @Override
        public void onStaStateChanged(int i) {
            String result;
            if (i == 0) {
                result = "SWITCH_STATE_ENABLED(0)";
            } else if (i == 1) {
                result = "SWITCH_STATE_DISABLED(1)";
            } else if (i == 2) {
                result = "SWITCH_STATE_ERROR(2)";
            } else {
                result = "error";
            }

            Objects.requireNonNull(getActivity()).runOnUiThread(
                    () -> mLog.append(result + '\n'));
        }
    }

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (WifiManager.WIFI_STATE_CHANGED_ACTION.equals(action)) {
                int staState = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, -1);
                if (staState == WifiManager.WIFI_STATE_DISABLED) {
                    mLog.append("WIFI_STATE_DISABLED" + '\n');
                }
                if (staState == WifiManager.WIFI_STATE_ENABLED) {
                    mLog.append("WIFI_STATE_ENABLED" + '\n');
                }
            }
        }
    };
}
