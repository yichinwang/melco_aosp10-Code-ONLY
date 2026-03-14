package com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiapconfig;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;

import android.os.Bundle;
import android.os.Handler;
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

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;


public class WifiApConfigFragment extends Fragment implements WifiApInfoListener.DataChangeListener,
        AdapterView.OnItemSelectedListener {

    private final WifiApInfoListener mListener = new WifiApInfoListener();

    private final Map<String, Integer> mProjectionTypes = new HashMap<>();
    private final List<String> mProjectionTypeNames = new ArrayList<>();

    private final Map<String, Integer> mProjectionBands = new HashMap<>();
    private final List<String> mProjectionBandNames = new ArrayList<>();

    private TextView mLog = null;
    private TextView mSetupWifiAp = null;

    private Handler mViewUpdater = new Handler();

    private int mSetupWifiApResult;
    private String mBandValue;
    private String mProjectionValue;

    public WifiApConfigFragment() {
        mProjectionTypeNames.addAll(getProjectionTypeNames());

        mProjectionBands.putAll(getProjectionBands());
        mProjectionBandNames.addAll(mProjectionBands.keySet());

        mBandValue = mProjectionBandNames.get(0);
        mProjectionValue = mProjectionTypeNames.get(0);
    }

    private Collection<String> getProjectionTypeNames() {
        return Arrays.asList(CAP_WIFI_ANDROIDAUTO, CAP_WIFI_CARPLAY, CAP_WIFI_CARLIFE);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle params) {
        ConnectionManagementServiceManager.getInstance().registerListener(mListener);
        mListener.addListener(this);

        return inflater.inflate(R.layout.fragment_wifi_ap_config, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initProjectionTypeSpinner(view);
        initBandSpinner(view);
        mLog = view.findViewById(R.id.wifi_ap_config_log);
        mSetupWifiAp = view.findViewById(R.id.wifi_ap_config_setup_wifi_ap);

        view.findViewById(R.id.wifi_ap_config_start_wifi_ap).setOnClickListener(l -> {
            Integer band = mProjectionBands.get(mBandValue);
            System.out.println("Setup[" + band + ", " + mProjectionValue + "]");
            mSetupWifiApResult = ConnectionManagementServiceManager
                    .getInstance()
                    .setupWifiApWithMode(band, mProjectionValue);
            updateSetupWifiAp();
        });
        view.findViewById(R.id.wifi_ap_config_stop_wifi_ap).setOnClickListener(l -> {
            System.out.println("Stop Wi-Fi AP");
            ConnectionManagementServiceManager.getInstance().stopWifiAp();
        });

        updateSetupWifiAp();
    }

    private void initBandSpinner(@NonNull View view) {
        System.out.println("WifiApConfigFragment.initBandSpinner");
        ArrayAdapter<String> bands = new ArrayAdapter<>(view.getContext(),
                android.R.layout.simple_spinner_item,
                mProjectionBandNames);
        Spinner band = view.findViewById(R.id.wifi_ap_config_band);
        band.setAdapter(bands);

        band.setOnItemSelectedListener(this);
    }

    private void initProjectionTypeSpinner(@NonNull View view) {
        System.out.println("WifiApConfigFragment.initProjectionTypeSpinner");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(view.getContext(),
                android.R.layout.simple_spinner_item,
                mProjectionTypeNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        Spinner projectionType = view.findViewById(R.id.wifi_ap_config_projection_type);
        projectionType.setAdapter(adapter);

        projectionType.setOnItemSelectedListener(this);
    }

    private void updateSetupWifiAp() {
        System.out.println("WifiApConfigFragment.updateSetupWifiAp");
        mSetupWifiAp.setText("setupWifiApWithMode(" + mBandValue + ", " + mProjectionValue + ") = " + getSetupWifiApResult(mSetupWifiApResult));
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

    @Override
    public void onDestroy() {
        System.out.println("WifiApConfigFragment.onDestroy");
        mListener.removeListener(this);
        ConnectionManagementServiceManager.getInstance().unregisterListener(mListener);
        super.onDestroy();
    }

    @Override
    public void onDataUpdate() {
        System.out.println("WifiApConfigFragment.onDataUpdate");
        AtomicInteger counter = new AtomicInteger(1);
        String log =mListener.getNotifications().stream()
                .map(i -> "" + counter.getAndIncrement() + ". " + i.toString())
                .collect(Collectors.joining("\n"));
        mViewUpdater.post(() -> mLog.setText(log));
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        System.out.println("WifiApConfigFragment.onItemSelected");
        int id = adapterView.getId();
        String value = adapterView.getSelectedItem().toString();
        if (id == R.id.wifi_ap_config_band) {
            mBandValue = value;
        } else if (id == R.id.wifi_ap_config_projection_type) {
            mProjectionValue = value;
        }
        mSetupWifiApResult = 1000; // invalid value
        updateSetupWifiAp();
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }

    private static Map<String, Integer> getProjectionBands() {
        Map<String, Integer> result = new HashMap<>();
        result.put("WIFI 5 GHZ", Constants.WIFI_5HGZ_BAND);
        result.put("WIFI 2 GHZ", Constants.WIFI_2HGZ_BAND);
        return result;
    }
}
