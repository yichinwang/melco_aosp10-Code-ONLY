package com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiApStressTest;

import static java.lang.Thread.sleep;

import android.net.wifi.WifiConfiguration;
import android.os.Bundle;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

public class WifiApStressTestFragment extends Fragment {

    TextView mLog;
    IConnectionManagementServiceListener mListener = new TestListener();

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stress_test, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ConnectionManagementServiceManager.getInstance().registerListener(mListener);
        view.findViewById(R.id.start_stress_test).setOnClickListener(view1 -> {
            mLog.append('\n' + "turn_off_wireless_btn");
            ConnectionManagementServiceManager instance =
                    ConnectionManagementServiceManager.getInstance();
            instance.stopWifiAp();
            try {
                sleep(3000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            instance.setupWifiApWithMode(0, "wifi_CP");
            instance.setupWifiApWithMode(0, "wifi_CP");
            instance.setupWifiApWithMode(0, "wifi_CP");
        });
        mLog = view.findViewById(R.id.stress_log);
    }

    private class TestListener extends CmsListenerAdapter {

        @Override
        public void notifyWifiApInfo(WifiConfiguration wifiConfiguration, int i) throws RemoteException {
            mLog.append('\n' + getWifiManagerEvents(i));
        }
    }

    private String getWifiManagerEvents(int event) {
        String result = "Unknown";

        switch (event) {
            case 10:
                result = "WIFI_AP_STATE_DISABLING";
                break;
            case 11:
                result = "WIFI_AP_STATE_DISABLED";
                break;
            case 12:
                result = "WIFI_AP_STATE_ENABLING";
                break;
            case 13:
                result = "WIFI_AP_STATE_ENABLED";
                break;
            case 14:
                result = "WIFI_AP_STATE_FAILED";
                break;
        }

        return result;
    }
}
