package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.wifiapi;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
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
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class DialogRequestSwitchWifiAdapters extends Dialog implements
        AdapterView.OnItemSelectedListener {
    private static final String FLAG_WIFI_STA = "FLAG_WIFI_STA";
    private static final String FLAG_WIFI_AP = "FLAG_WIFI_AP";
    private static final String FLAG_NULL = "FLAG_NULL";

    private Spinner mPermMask;
    private Spinner mPermState;
    private Spinner mAdapterMask;
    private Spinner mAdapterState;

    private final List<String> mPermMasks = new ArrayList<>();
    private final List<String> mPermStates = new ArrayList<>();
    private final List<String> mAdapterMasks = new ArrayList<>();
    private final List<String> mAdapterStates = new ArrayList<>();

    private TextView mSwitchWirelessLog;
    private TextView mSwitchWirelessInfo;
    private final IWifiModeCallback mCb = new TestWifiCallback();

    public DialogRequestSwitchWifiAdapters(@NonNull Context context) {
        super(context);
        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }
        prepareDialog();
    }

    private void prepareDialog() {
        this.setContentView(R.layout.dlg_request_switch_wifi_adapters);
        this.setTitle(R.string.request_switch_wifi_adapters);

        ConnectionManagementServiceManager.getInstance().registerListener(mCmsListener);

        setupUI();
        setupClickListeners();


        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
    }

    private void setupUI() {
        mAdapterMask = this.findViewById(R.id.idSpinnerAdapterMask);
        mAdapterState = this.findViewById(R.id.idSpinnerAdapterStates);
        mPermMask = this.findViewById(R.id.idSpinnerPermissionMask);
        mPermState = this.findViewById(R.id.idSpinnerPermissionStates);
        mSwitchWirelessInfo = this.findViewById(R.id.idTextSwitchWirelessInfo);
        mSwitchWirelessLog = this.findViewById(R.id.idTextSwitchWirelessLog);

        ArrayAdapter<String> flagAdapter = new ArrayAdapter<>(this.getContext(),
                android.R.layout.simple_spinner_item,
                getListOfFlags());
        mPermMask.setAdapter(flagAdapter);
        mPermState.setAdapter(flagAdapter);
        mAdapterMask.setAdapter(flagAdapter);
        mAdapterState.setAdapter(flagAdapter);
        mPermMask.setOnItemSelectedListener(this);
        mPermState.setOnItemSelectedListener(this);
        mAdapterMask.setOnItemSelectedListener(this);
        mAdapterState.setOnItemSelectedListener(this);

        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
    }

    private void setupClickListeners() {
        Button closeButton = this.findViewById(R.id.idCancelRequestSwitchWifiAdapters);
        closeButton.setOnClickListener(v -> this.dismiss());

        Button clearButton = this.findViewById(R.id.idSwitchWirelessClearButton);
        clearButton.setOnClickListener(v -> mSwitchWirelessLog.setText(""));

        Button stressButton = this.findViewById(R.id.idSwitchWirelessStressTestButton);
        stressButton.setOnClickListener(v -> {
            ConnectionManagementServiceManager cms =
                    ConnectionManagementServiceManager.getInstance();
            int STAandAP = WifiModeInfo.FLAG_WIFI_STA;
            WifiModeInfo modeStaOn;
            for (int i = 0; i < 10; i++) {
                if (new Random().nextBoolean()) {
                    STAandAP = WifiModeInfo.FLAG_WIFI_AP;
                    modeStaOn = new WifiModeInfo(STAandAP, STAandAP, STAandAP, STAandAP);
                } else if (new Random().nextBoolean()) {
                    STAandAP = WifiModeInfo.FLAG_WIFI_STA;
                    modeStaOn = new WifiModeInfo(STAandAP, STAandAP, STAandAP, STAandAP);
                } else {
                    STAandAP = WifiModeInfo.FLAG_WIFI_STA | WifiModeInfo.FLAG_WIFI_AP;
                    modeStaOn = new WifiModeInfo(STAandAP, STAandAP, STAandAP,
                            WifiModeInfo.FLAG_WIFI_STA);
                }

                cms.requestSwitchWifiAdapters(modeStaOn, mCb);

                //Pause
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        Button switchWirelessButton = this.findViewById(R.id.idSwitchWirelessButton);
        switchWirelessButton.setOnClickListener(v -> {

            int permMask = 0;
            for (String mask : mPermMasks) {
                permMask |= convertStringToFlag(mask);
            }
            int permState = 0;
            for (String mask : mPermStates) {
                permState |= convertStringToFlag(mask);
            }
            int adapMask = 0;
            for (String mask : mAdapterMasks) {
                adapMask |= convertStringToFlag(mask);
            }
            int adapState = 0;
            for (String mask : mAdapterStates) {
                adapState |= convertStringToFlag(mask);
            }

            WifiModeInfo info = new WifiModeInfo(permMask, permState, adapMask, adapState);
            ConnectionManagementServiceManager
                    .getInstance()
                    .requestSwitchWifiAdapters(info, mCb);
        });

        Button allAPButton = this.findViewById(R.id.idAllAP);
        allAPButton.setOnClickListener(v -> setAllSpinners(2));
        Button allSTAButton = this.findViewById(R.id.idAllSta);
        allSTAButton.setOnClickListener(v -> setAllSpinners(1));
        Button allNullButton = this.findViewById(R.id.idAllNull);
        allNullButton.setOnClickListener(v -> setAllSpinners(0));
    }

    private List<String> getListOfFlags() {
        List<String> result = new ArrayList<>();
        result.add(FLAG_NULL);
        result.add(FLAG_WIFI_STA);
        result.add(FLAG_WIFI_AP);

        return result;
    }

    private int convertStringToFlag(String flag) {
        int result;
        switch (flag) {
            case FLAG_WIFI_STA:
                result = WifiModeInfo.FLAG_WIFI_STA;
                break;
            case FLAG_WIFI_AP:
                result = WifiModeInfo.FLAG_WIFI_AP;
                break;
            case FLAG_NULL:
            default:
                result = 0;
                break;
        }

        return result;
    }

    private void updateAdapters() {
        String pMask = (String) mPermMask.getSelectedItem();
        String pState = (String) mPermState.getSelectedItem();
        String aMask = (String) mAdapterMask.getSelectedItem();
        String aState = (String) mAdapterState.getSelectedItem();

        if (!mPermMasks.contains(pMask) && !FLAG_NULL.equals(pMask)) {
            mPermMasks.add(pMask);
        }
        if (!mPermStates.contains(pState) && !FLAG_NULL.equals(pState)) {
            mPermStates.add(pState);
        }
        if (!mAdapterMasks.contains(aMask) && !FLAG_NULL.equals(aMask)) {
            mAdapterMasks.add(aMask);
        }
        if (!mAdapterStates.contains(aState) && !FLAG_NULL.equals(aState)) {
            mAdapterStates.add(aState);
        }

        if (FLAG_NULL.equals(pMask)) {
            mPermMasks.clear();
        }
        if (FLAG_NULL.equals(pState)) {
            mPermStates.clear();
        }
        if (FLAG_NULL.equals(aMask)) {
            mAdapterMasks.clear();
        }
        if (FLAG_NULL.equals(aState)) {
            mAdapterStates.clear();
        }

        String result = "pm: " + mPermMasks + '\n' +
                "ps: " + mPermStates + '\n' +
                "am: " + mAdapterMasks + '\n' +
                "as: " + mAdapterStates + '\n';

        mSwitchWirelessInfo.setText(result);
    }

    private void setAllSpinners(int index) {
        mPermMask.setSelection(index);
        mPermState.setSelection(index);
        mAdapterMask.setSelection(index);
        mAdapterState.setSelection(index);

        updateAdapters();
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        updateAdapters();
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }

    private IConnectionManagementServiceListener.Stub mCmsListener = new CmsListenerAdapter() {
        @Override
        public void notifyWifiApInfo(WifiConfiguration wifiConfiguration, int i) {
            if (i == Constants.WIFI_AP_STATE_DISABLING) {
                ConnectionManagementServiceManager cms =
                        ConnectionManagementServiceManager.getInstance();
                int STAandAP = WifiModeInfo.FLAG_WIFI_STA | WifiModeInfo.FLAG_WIFI_AP;
                WifiModeInfo modeStaOn = new WifiModeInfo(STAandAP, STAandAP, STAandAP,
                        WifiModeInfo.FLAG_WIFI_AP);
                cms.requestSwitchWifiAdapters(modeStaOn, mCb);
            }
        }
    };

    private class TestWifiCallback extends IWifiModeCallback.Stub {

        @Override
        public void onApStateChanged(int event) {
            String result;
            if (event == 4) {
                result = "WIFI_AP_ENABLED(4)";
            } else if (event == 1) {
                result = "WIFI_AP_DISABLED(1)";
            } else if (event == 7) {
                result = "WIFI_AP_ACTION_ERROR(7)";
            } else if (event == 11) {
                result = "WIFI_AP_ACTION_SKIPPED(11)";
            } else if (event == 12) {
                result = "REJECT_DUE_TO_OFF_MODE(12)";
            } else if (event == 13) {
                result = "STATUS_ONHOLD_DUE_TO_OFF_MODE(13)";
            } else if (event == 14) {
                result = "REJECT_AP_ON_DURING_WIRED_PROJECTION(14)";
            } else if (event == 15) {
                result = "REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY(15)";
            } else {
                result = "Error. Received code: " + event;
            }

            Objects.requireNonNull(getOwnerActivity()).runOnUiThread(
                    () -> mSwitchWirelessLog.append(result + '\n'));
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
            } else if (i == 3) {
                result = "WIFI_ADAPTER_ENABLED(3)";
            } else {
                result = "Error. Received code: " + i;
            }

            Objects.requireNonNull(getOwnerActivity()).runOnUiThread(
                    () -> mSwitchWirelessLog.append(result + '\n'));
        }
    }
}
