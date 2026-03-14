package com.mitsubishielectric.ahu.efw.cms.demo.testcases.switchwifi;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

import java.util.ArrayList;
import java.util.List;

public class SwitchWifiFragment extends Fragment implements AdapterView.OnItemSelectedListener {

    private boolean mEnable = false;
    private WirelessModeInfo.WirelessMode mMode = WirelessModeInfo.WirelessMode.MODE_NONE;
    private Spinner mModes;
    private Spinner mListActivities;
    private TextView mLog;
    IConnectionManagementServiceListener mListener = new TestListener();

    public SwitchWifiFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_switch_wifi, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ConnectionManagementServiceManager.getInstance().registerListener(mListener);
        mLog = view.findViewById(R.id.log);
        mModes = view.findViewById(R.id.modes);
        List<String> modes = new ArrayList<>();
        modes.add("AP");
        modes.add("STA");
        modes.add("DIRECT");
        modes.add("ALL");

        mModes.setAdapter(new ArrayAdapter<>(view.getContext(),
                android.R.layout.simple_spinner_item,
                modes));
        mModes.setOnItemSelectedListener(this);

        mListActivities = view.findViewById(R.id.list_of_activity);
        List<String> activities = new ArrayList<>();
        activities.add("enable");
        activities.add("disable");

        mListActivities.setAdapter(new ArrayAdapter<>(view.getContext(),
                android.R.layout.simple_spinner_item,
                activities));
        mListActivities.setOnItemSelectedListener(this);

        view.findViewById(R.id.switch_wifi_switch_on_button).setOnClickListener(view1 -> {
            ConnectionManagementServiceManager.getInstance()
                    .switchWifiMode(mMode.getMask(), mEnable);
        });
        view.findViewById(R.id.clear_btn).setOnClickListener(view1 -> {
            mLog.setText("");
        });

        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        getContext().registerReceiver(mReceiver, intentFilter);
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        String mode = (String) adapterView.getSelectedItem();
        switch (mode) {
            case "AP":
                mMode = WirelessModeInfo.WirelessMode.MODE_WIFI_AP;
                break;
            case "STA":
                mMode = WirelessModeInfo.WirelessMode.MODE_WIFI_STA;
                break;
            case "DIRECT":
                mMode = WirelessModeInfo.WirelessMode.MODE_WIFI_DIRECT;
                break;
            case "ALL":
                mMode = WirelessModeInfo.WirelessMode.MODE_WIFI_ALL;
                break;
            case "enable":
                mEnable = true;
                break;
            case "disable":
                mEnable = false;
                break;
            default:
                mMode = WirelessModeInfo.WirelessMode.MODE_NONE;
                mEnable = false;
        }
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {
        mMode = WirelessModeInfo.WirelessMode.MODE_NONE;
        mEnable = false;
    }

    private class TestListener extends CmsListenerAdapter {

        @Override
        public void notifyWifiApInfo(WifiConfiguration wifiConfiguration, int i) throws RemoteException {
            mLog.append('\n' + getWifiManagerEvents(i));
        }
    }

    BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (WifiManager.WIFI_STATE_CHANGED_ACTION.equals(action)) {
                int apState = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, -1);
                if (apState == WifiManager.WIFI_STATE_DISABLED) {
                    mLog.append('\n' + getWifiManagerEvents(apState));
                }
                if (apState == WifiManager.WIFI_STATE_ENABLED) {
                    mLog.append('\n' + getWifiManagerEvents(apState));
                }
            }
        }
    };

    private String getWifiManagerEvents(int event) {
        String result = "Unknown";

        switch (event) {
            case 1:
                result = "WIFI_STATE_DISABLED";
                break;
            case 3:
                result = "WIFI_STATE_ENABLED";
                break;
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
        }

        return result;
    }
}
