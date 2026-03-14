/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.btapi;

import android.app.Activity;
import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.SharedPreferences;
import android.support.annotation.NonNull;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;

import java.util.ArrayList;
import java.util.List;

public class DialogSetBtVisibleForPair extends Dialog {

    private static final String PREFS_NAME = "devicesMacPrefs";
    private static final String LAST_CUSTOM_MAC_KEY = "lastMacKey";
    private static final String LAST_CUSTOM_NAME_KEY = "lastNameKey";

    private Spinner mDiscoveredBtAddresses;
    private String mSelectedMac = "";
    private TextView mLog;
    private ScrollView mScrollViewLog;
    private EditText customMac = this.findViewById(R.id.etCustomMac);
    private EditText customName = this.findViewById(R.id.etCustomName);

    private final List<DeviceData> mDevicesData = new ArrayList<>();


    public DialogSetBtVisibleForPair(@NonNull Context context) {
        super(context);
        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }
        prepareDialog();
    }

    private void prepareDialog() {
        this.setContentView(R.layout.dlg_set_visible_for_pair_and_connect);
        this.setTitle(R.string.set_bt_visible_for_pair);

        setupUi();
        setOnClickListeners();
        restoreSavedData();
    }

    private void setupUi() {
        mLog = this.findViewById(R.id.tvLog);
        mScrollViewLog = this.findViewById(R.id.scrollViewLog);
        customMac = this.findViewById(R.id.etCustomMac);
        customName = this.findViewById(R.id.etCustomName);
    }

    private void setOnClickListeners() {
        Button set = this.findViewById(R.id.setPairAndConnectTrue);
        Button unset = this.findViewById(R.id.setPairAndConnectFalse);
        Button addMac = this.findViewById(R.id.btnAddMac);
        Button clear = this.findViewById(R.id.btnClear);

        BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        if (btAdapter != null) {
            mDiscoveredBtAddresses = this.findViewById(R.id.idSpinnerPermissionMask);

            btAdapter.getBondedDevices().forEach(
                    d -> mDevicesData.add(new DeviceData(d.getAddress(), d.getName())));

            updateSpinnerData();
        }

        set.setOnClickListener(view1 -> {
            if (mSelectedMac != null) {
                performSetBtVisibleForPairAndConnect(mSelectedMac, true);
            }
        });

        unset.setOnClickListener(view1 -> {
            if (mSelectedMac != null) {
                performSetBtVisibleForPairAndConnect(mSelectedMac, false);
            }
        });

        addMac.setOnClickListener(view1 -> {
            String mac = customMac.getText().toString().trim();
            String name = customName.getText().toString();

            addDeviceToList(mac, name);


            updateSpinnerData();
        });

        mDiscoveredBtAddresses.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent,
                    View itemSelected, int selectedItemPosition, long selectedId) {
                mSelectedMac = mDevicesData.get(selectedItemPosition).getMac();
            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        clear.setOnClickListener(view1 -> {
            mLog.setText("");
        });
    }

    private void restoreSavedData() {
        String mac = getPreference(getContext(), LAST_CUSTOM_MAC_KEY);
        String name = getPreference(getContext(), LAST_CUSTOM_NAME_KEY);

        if (!mac.isEmpty()) {
            customMac.setText(mac);
            showMessage("Saved MAC restored");
        }

        if (!name.isEmpty()) {
            customName.setText(name);
        }
    }

    private void performSetBtVisibleForPairAndConnect(String mac, boolean isActive) {
        ConnectionManagementServiceManager
                .getInstance()
                .setBtVisibleForPairAndConnect(mac, isActive);
        mLog.append("Run: setBtVisibleForPairAndConnect(" + mac + ", " + isActive + ")\n");
        mScrollViewLog.post(() -> mScrollViewLog.fullScroll(View.FOCUS_DOWN));
    }

    private void addDeviceToList(String mac, String name) {
        if (!mac.isEmpty()) {
            if (!mac.matches("^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$")) {
                showMessage("Maybe mac is not valid");
            }

            if (name.isEmpty()) {
                name = "My Device";
            }
            mDevicesData.add(new DeviceData(mac, name));
            showMessage("Added to Spinner");
            //Save last mac and name in preferences
            setPreference(getContext(), LAST_CUSTOM_MAC_KEY, mac);
            setPreference(getContext(), LAST_CUSTOM_NAME_KEY, name);
        } else {
            showMessage("Mac is empty. Skip adding...");
        }
    }

    private void showMessage(String text) {
        Toast.makeText(getOwnerActivity(), text, Toast.LENGTH_SHORT).show();
    }

    private void updateSpinnerData() {
        List<String> spinnerTitles = new ArrayList<>();
        for (DeviceData device : mDevicesData) {
            spinnerTitles.add(device.getTitle());
        }

        ArrayAdapter<String> flagAdapter = new ArrayAdapter<>(this.getContext(),
                android.R.layout.simple_spinner_item,
                spinnerTitles);
        mDiscoveredBtAddresses.setAdapter(flagAdapter);
    }

    private boolean setPreference(Context context, String key, String value) {
        SharedPreferences settings = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = settings.edit();
        editor.putString(key, value);
        return editor.commit();
    }

    private String getPreference(Context context, String key) {
        SharedPreferences settings = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return settings.getString(key, "");
    }

    static class DeviceData {
        private final String mMac;
        private final String mTitle;

        DeviceData(String mac, String deviceName) {
            this.mMac = mac;
            this.mTitle = mac + " (" + deviceName + ")";
        }

        public String getMac() {
            return mMac;
        }

        public String getTitle() {
            return mTitle;
        }
    }
}
