/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.wifiapi;

import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.support.annotation.NonNull;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.wifiapi.models.SwitchWifiTestElement;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class DialogSwitchWiFiMode extends Dialog implements
        AdapterView.OnItemSelectedListener {

    public static final String AP = "AP";
    public static final String STA = "STA";
    public static final String DIRECT = "DIRECT";
    public static final String ALL = "ALL";
    public static final String ENABLE = "enable";
    public static final String DISABLE = "disable";

    private boolean mEnable = false;
    private WirelessModeInfo.WirelessMode mMode = WirelessModeInfo.WirelessMode.MODE_NONE;
    private Spinner mModes;
    private Spinner mListActivities;
    private TextView mLog;
    private TextView mApiResult;
    private TextView mStressTestChainTv;

    IConnectionManagementServiceListener mListener = new TestListener();
    private final ArrayList<SwitchWifiTestElement> mStressTestList = new ArrayList<>();

    public DialogSwitchWiFiMode(@NonNull Context context) {
        super(context);
        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }
        prepareDialog();
    }

    private void prepareDialog() {
        this.setContentView(R.layout.dlg_switch_wifi_mode);
        this.setTitle(R.string.switch_wifi_mode);

        ConnectionManagementServiceManager.getInstance().registerListener(mListener);

        setupUI();
        setupClickListeners();
        setupReceiver();
    }

    private void setupUI() {
        mLog = this.findViewById(R.id.idTextSwitchWiFiModeLog);
        mStressTestChainTv = this.findViewById(R.id.chain_list);
        mApiResult = this.findViewById(R.id.idTextSwitchWiFiModeResult);
        mModes = this.findViewById(R.id.modes);
        mListActivities = this.findViewById(R.id.list_of_activity);
        prepareModesSpinner();
        prepareAutoSpinner();
    }

    private void setupClickListeners() {
        Button clearButton = this.findViewById(R.id.idSwitchWiFiModeClearButton);
        clearButton.setOnClickListener(v -> {
            mLog.setText("");
            mApiResult.setText("");
        });

        Button closeButton = this.findViewById(R.id.idSwitchWiFiModeCloseButton);
        closeButton.setOnClickListener(v -> this.dismiss());

        Button switchWiFiModeButton = this.findViewById(R.id.idSwitchWiFiModeButton);
        switchWiFiModeButton.setOnClickListener(v -> {
            boolean result = performSwitchWifiMode(mMode.getMask(), mEnable);
            getAndShowOffMode(result);
        });

        this.findViewById(R.id.add_AP_btn).setOnClickListener(view1 -> {
            mStressTestList.add(
                    new SwitchWifiTestElement(WirelessModeInfo.WirelessMode.MODE_WIFI_AP, true));
            updateStressTestChainInfo();
        });

        this.findViewById(R.id.add_false_AP_btn).setOnClickListener(view1 -> {
            mStressTestList.add(
                    new SwitchWifiTestElement(WirelessModeInfo.WirelessMode.MODE_WIFI_AP, false));
            updateStressTestChainInfo();
        });

        this.findViewById(R.id.add_STA_btn).setOnClickListener(view1 -> {
            mStressTestList.add(
                    new SwitchWifiTestElement(WirelessModeInfo.WirelessMode.MODE_WIFI_STA, true));
            updateStressTestChainInfo();
        });

        this.findViewById(R.id.add_false_STA_btn).setOnClickListener(view1 -> {
            mStressTestList.add(
                    new SwitchWifiTestElement(WirelessModeInfo.WirelessMode.MODE_WIFI_STA, false));
            updateStressTestChainInfo();
        });

        this.findViewById(R.id.remove_last_element_btn).setOnClickListener(view1 -> {
            if (!mStressTestList.isEmpty()) {
                mStressTestList.remove(mStressTestList.size() - 1);
            }
            updateStressTestChainInfo();
        });

        this.findViewById(R.id.stress_test_btn).setOnClickListener(view1 -> {
            startStressTest();
        });
    }

    private void getAndShowOffMode(boolean result) {
        OffModeResult offMode = ConnectionManagementServiceManager.getInstance().getOffMode();
        String resultText = "Result switchWifiMode: " + result + "\n" +
                "Off mode status: " + offMode.asReadableString();
        mApiResult.setText(resultText);
    }

    private void setupReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        getContext().registerReceiver(mReceiver, intentFilter);
    }

    private void prepareModesSpinner() {
        List<String> modes = new ArrayList<>();
        modes.add(AP);
        modes.add(STA);
        modes.add(DIRECT);
        modes.add(ALL);

        mModes.setAdapter(new ArrayAdapter<>(this.getContext(),
                android.R.layout.simple_spinner_item,
                modes));
        mModes.setOnItemSelectedListener(this);
    }

    private void prepareAutoSpinner() {
        List<String> activities = new ArrayList<>();
        activities.add(ENABLE);
        activities.add(DISABLE);

        mListActivities.setAdapter(new ArrayAdapter<>(this.getContext(),
                android.R.layout.simple_spinner_item,
                activities));
        mListActivities.setOnItemSelectedListener(this);
    }

    private void startStressTest() {
        appendLog("\n--------- Start Stress Test ---------");
        mStressTestList.forEach(element -> {
            boolean result = performSwitchWifiMode(element.getMode().getMask(), element.isEnable());
            getAndShowOffMode(result);
            appendLog("\n--------- Exec: " + element.getMode().name() + " " + element.isEnable());
        });
    }

    private boolean performSwitchWifiMode(int mode, boolean auto) {
        return ConnectionManagementServiceManager.getInstance().switchWifiMode(mode, auto);
    }

    private void updateStressTestChainInfo() {
        if (mStressTestList.isEmpty()) {
            mStressTestChainTv.setText(R.string.empty);
        } else {
            mStressTestChainTv.setText("");

            Iterator<SwitchWifiTestElement> iterator = mStressTestList.iterator();
            while (iterator.hasNext()) {
                SwitchWifiTestElement tmpElement = iterator.next();
                mStressTestChainTv.append(
                        tmpElement.getMode().name() + "-" + tmpElement.isEnable());
                if (iterator.hasNext()) {
                    mStressTestChainTv.append(", ");
                }
            }
        }
    }

    private synchronized void appendLog(String text) {
        Objects.requireNonNull(getOwnerActivity()).runOnUiThread(() -> {
            mLog.append(text);
        });
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
        String mode = (String) adapterView.getSelectedItem();
        switch (mode) {
            case AP:
                mMode = WirelessModeInfo.WirelessMode.MODE_WIFI_AP;
                break;
            case STA:
                mMode = WirelessModeInfo.WirelessMode.MODE_WIFI_STA;
                break;
            case DIRECT:
                mMode = WirelessModeInfo.WirelessMode.MODE_WIFI_DIRECT;
                break;
            case ALL:
                mMode = WirelessModeInfo.WirelessMode.MODE_WIFI_ALL;
                break;
            case ENABLE:
                mEnable = true;
                break;
            case DISABLE:
                mEnable = false;
                break;
            default:
                mMode = WirelessModeInfo.WirelessMode.MODE_NONE;
                mEnable = false;
        }
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        mMode = WirelessModeInfo.WirelessMode.MODE_NONE;
        mEnable = false;
    }

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (WifiManager.WIFI_STATE_CHANGED_ACTION.equals(action)) {
                int apState = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, -1);
                if (apState == WifiManager.WIFI_STATE_DISABLED) {
                    appendLog('\n' + getWifiManagerEvents(apState));
                }
                if (apState == WifiManager.WIFI_STATE_ENABLED) {
                    appendLog('\n' + getWifiManagerEvents(apState));
                }
            }
        }
    };

    private String getWifiManagerEvents(int event) {
        String result = "Unknown";

        switch (event) {
            case 1:
                result = "WIFI_STATE_DISABLED(1)";
                break;
            case 3:
                result = "WIFI_STATE_ENABLED(3)";
                break;
            case 10:
                result = "WIFI_AP_STATE_DISABLING(10)";
                break;
            case 11:
                result = "WIFI_AP_STATE_DISABLED(11)";
                break;
            case 12:
                result = "WIFI_AP_STATE_ENABLING(12)";
                break;
            case 13:
                result = "WIFI_AP_STATE_ENABLED(13)";
                break;
            default:
                result = "Event : " + event;
                break;
        }

        return result;
    }

    private class TestListener extends CmsListenerAdapter {
        @Override
        public void notifyWifiApInfo(@NonNull WifiConfiguration wifiConfiguration, int i) {
            appendLog('\n' + getWifiManagerEvents(i));
        }
    }
}
