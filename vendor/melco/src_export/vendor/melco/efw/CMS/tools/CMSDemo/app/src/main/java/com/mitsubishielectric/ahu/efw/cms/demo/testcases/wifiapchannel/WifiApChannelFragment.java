package com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiapchannel;

import android.os.Bundle;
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
import com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes;
import com.mitsubishielectric.ahu.efw.cms.demo.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class WifiApChannelFragment extends Fragment
        implements View.OnClickListener, AdapterView.OnItemSelectedListener {

    private final Map<String, Integer> mProjectionBands = new HashMap<>();
    private final List<String> mProjectionBandNames = new ArrayList<>();

    private String mProjectionBand;
    private boolean mFilter = false;

    private TextView mExpectedCall;
    private TextView mResult;
    private TextView mInterfaceName;

    public WifiApChannelFragment() {
        mProjectionBands.putAll(initProjectionBands());
        mProjectionBandNames.addAll(mProjectionBands.keySet());
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(view.getContext(),
                android.R.layout.simple_spinner_item,
                mProjectionBandNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        Spinner bandChannelSpinner = view.findViewById(R.id.wifi_ap_channel_projection_band_list);
        bandChannelSpinner.setAdapter(adapter);

        bandChannelSpinner.setOnItemSelectedListener(this);


        view.findViewById(R.id.wifi_ap_channel_invoke).setOnClickListener(this);
        view.findViewById(R.id.wifi_ap_channel_filter_regarding_current_country_code)
                .setOnClickListener(this);
        view.findViewById(R.id.wifi_ap_interface_name).setOnClickListener(this);

        mExpectedCall = view.findViewById(R.id.wifi_ap_channel_expected_call);
        mResult = view.findViewById(R.id.wifi_ap_channel_result);
        mInterfaceName = view.findViewById(R.id.wifi_ap_interfaceName);

        String locale = getResources().getConfiguration().getLocales().get(0).getDisplayCountry();
        String locateString = getString(R.string.wifiApLocationText, locale);
        TextView locationView = view.findViewById(R.id.wifi_ap_location);
        locationView.setText(locateString);
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wifi_ap_channel, container, false);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        switch (id) {
            case R.id.wifi_ap_channel_projection_band_list:
                mProjectionBand = ((Spinner) view).getSelectedItem().toString();
                updateExpectedCall();
                break;
            case R.id.wifi_ap_channel_filter_regarding_current_country_code:
                mFilter = !mFilter;
                updateExpectedCall();
                break;
            case R.id.wifi_ap_channel_invoke:
                updateResult();
                break;
            case R.id.wifi_ap_interface_name:
                updateInterfaceName();
                break;
            default:
        }
    }

    private void updateInterfaceName() {
        if (mInterfaceName != null) {
            String interfaceName = ConnectionManagementServiceManager
                    .getInstance()
                    .getApInterfaceName();
            String result = getString(R.string.wifiApInterfaceResultText, interfaceName);
            mInterfaceName.setText(result);
        }
    }

    private void updateResult() {
        if (mResult != null) {
            Integer projectionBand = mProjectionBands.get(mProjectionBand);
            int[] supportedChannels = ConnectionManagementServiceManager
                    .getInstance()
                    .getSupportedWiFiChannels(projectionBand, mFilter);
            String supportedChannelsText = Arrays.toString(supportedChannels);
            String result = getString(R.string.wifiApChanngelResultText, supportedChannelsText);
            mResult.setText(result);
        }
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        mProjectionBand = adapterView.getItemAtPosition(i).toString();
        updateExpectedCall();
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {
        // This is not used
    }

    private void updateExpectedCall() {
        if (mExpectedCall != null) {
            String expectedCall = getString(R.string.wifiApChannelExpectedCallText,
                    mProjectionBand,
                    mFilter);
            mExpectedCall.setText(expectedCall);
        }
    }

    private Map<String, Integer> initProjectionBands() {
        Map<String, Integer> result = new HashMap<>();
        result.put("WIFI_ANDROID_AUTO_5GHZ", WifiModes.WIFI_ANDROID_AUTO_5GHZ);
        result.put("WIFI_ANDROID_AURO_2_4GHZ", WifiModes.WIFI_ANDROID_AUTO_5GHZ);
        result.put("WIFI_CARPLAY_5GHZ", WifiModes.WIFI_CARPLAY_5GHZ);
        result.put("WIFI_CAPLAY_2_4GHZ", WifiModes.WIFI_CARPLAY_2_4GHZ);
        result.put("WIFI_CARLIFE_5GHZ", WifiModes.WIFI_CARLIFE_5GHZ);
        result.put("WIFI_CARLIFE_2_4_GHZ", WifiModes.WIFI_CARLIFE_2_4GHZ);
        return result;
    }
}
