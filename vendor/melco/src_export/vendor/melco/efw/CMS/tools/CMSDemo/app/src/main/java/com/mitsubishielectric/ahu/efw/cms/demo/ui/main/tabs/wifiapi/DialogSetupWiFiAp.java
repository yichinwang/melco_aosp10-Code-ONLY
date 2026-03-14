/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.wifiapi;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiapconfig.WifiApInfoListener;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;

public class DialogSetupWiFiAp extends Dialog implements
        AdapterView.OnItemSelectedListener, WifiApInfoListener.DataChangeListener {
    private final WifiApInfoListener mListener = new WifiApInfoListener();
    private final List<String> mProjectionTypeNames = new ArrayList<>();

    private final Map<String, Integer> mProjectionBands = new HashMap<>();
    private final List<String> mProjectionBandNames = new ArrayList<>();

    private TextView mLog = null;
    private TextView mSetupWifiAp = null;

    private final Handler mViewUpdater = new Handler();

    private int mSetupWifiApResult;
    private String mBandValue;
    private String mProjectionValue;

    public DialogSetupWiFiAp(@NonNull Context context) {
        super(context);
        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }
        prepareDialog();

        ConnectionManagementServiceManager.getInstance().registerListener(mListener);
        mListener.addListener(this);
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
        int idElement = adapterView.getId();
        String value = adapterView.getSelectedItem().toString();
        if (idElement == R.id.wifi_ap_config_band) {
            mBandValue = value;
        } else if (idElement == R.id.wifi_ap_config_projection_type) {
            mProjectionValue = value;
        }
        mSetupWifiApResult = 1000; // invalid value
        updateSetupWifiAp();
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {

    }

    @Override
    public void onDataUpdate() {
        AtomicInteger counter = new AtomicInteger(1);
        String log = mListener.getNotifications().stream()
                .map(i -> "" + counter.getAndIncrement() + ". " + i.toString())
                .collect(Collectors.joining("\n"));
        mViewUpdater.post(() -> mLog.setText(log));
    }

    private void prepareDialog() {
        this.setContentView(R.layout.dlg_wifi_ap_config);
        this.setTitle(R.string.setup_wifi_ap);
        mProjectionTypeNames.addAll(getProjectionTypeNames());
        mProjectionBands.putAll(getProjectionBands());
        mProjectionBandNames.addAll(mProjectionBands.keySet());
        mBandValue = mProjectionBandNames.get(0);
        mProjectionValue = mProjectionTypeNames.get(0);

        mLog = this.findViewById(R.id.wifi_ap_config_log);
        mSetupWifiAp = this.findViewById(R.id.wifi_ap_config_setup_wifi_ap);

        prepareProjectionTypeSpinner();
        prepareBandSpinner();

        Button closeButton = this.findViewById(R.id.idSetupWifiApWithModeCloseButton);
        closeButton.setOnClickListener(v -> this.dismiss());

        Button setupWiFiApButton = this.findViewById(R.id.idSetupWifiApButton);
        setupWiFiApButton.setOnClickListener(l -> {
            Integer band = mProjectionBands.get(mBandValue);
            mSetupWifiApResult = ConnectionManagementServiceManager.getInstance().setupWifiAp(band);
            updateSetupWifiAp();
        });

        Button setupWiFiApWithModeButton = this.findViewById(R.id.idSetupWifiApWithModeButton);
        setupWiFiApWithModeButton.setOnClickListener(l -> {
            Integer band = mProjectionBands.get(mBandValue);
            mSetupWifiApResult = ConnectionManagementServiceManager
                    .getInstance()
                    .setupWifiApWithMode(band, mProjectionValue);
            updateSetupWifiAp();
        });
    }

    private void prepareProjectionTypeSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this.getContext(),
                android.R.layout.simple_spinner_item,
                mProjectionTypeNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        Spinner projectionType = this.findViewById(R.id.wifi_ap_config_projection_type);
        projectionType.setAdapter(adapter);

        projectionType.setOnItemSelectedListener(this);
    }

    private void prepareBandSpinner() {
        ArrayAdapter<String> bands = new ArrayAdapter<>(this.getContext(),
                android.R.layout.simple_spinner_item,
                mProjectionBandNames);
        Spinner band = this.findViewById(R.id.wifi_ap_config_band);
        band.setAdapter(bands);
        band.setOnItemSelectedListener(this);
    }

    private Collection<String> getProjectionTypeNames() {
        return Arrays.asList(CAP_WIFI_ANDROIDAUTO, CAP_WIFI_CARPLAY, CAP_WIFI_CARLIFE);
    }

    private Map<String, Integer> getProjectionBands() {
        Map<String, Integer> result = new HashMap<>();
        result.put("WIFI 5 GHZ", Constants.WIFI_5HGZ_BAND);
        result.put("WIFI 2 GHZ", Constants.WIFI_2HGZ_BAND);
        return result;
    }

    private void updateSetupWifiAp() {
        String setupResult = "setupWifiApWithMode(" + mBandValue + ", " + mProjectionValue + ") = "
                + getSetupWifiApResult(mSetupWifiApResult);
        mSetupWifiAp.setText(setupResult);
    }

    private String getSetupWifiApResult(int setupWifiApResult) {
        String result;
        switch (setupWifiApResult) {
            case Constants.SUCCESS_STATUS:
                result = "SUCCESS";
                break;
            case Constants.FAILURE_STATUS:
                result = "FAILURE";
                break;
            case Constants.BAND_IS_NOT_ALLOWED:
                result = "BAND_IS_NOT_ALLOWED";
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
                result = "UNKNOWN: " + setupWifiApResult;
                break;
        }
        return result;
    }
}
