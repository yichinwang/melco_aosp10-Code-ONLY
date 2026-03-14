package com.siriusxm.emmademo.preferences;

import android.os.Bundle;
import android.preference.PreferenceFragment;
import android.preference.SwitchPreference;

import com.siriusxm.emma.PalInitialization;
import com.siriusxm.emma.platform.connectionstatus.AndroidConnectionStatus;
import com.siriusxm.emma.platform.connectionstatus.IConnectionStatus;
import com.siriusxm.emmademo.R;

public class NetworkPreferencesFragment extends PreferenceFragment {
    private static final String TAG = NetworkPreferencesFragment.class.getSimpleName();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.preferences_network);
    }

    @Override
    public void onStop() {
        super.onStop();

        SwitchPreference overridesPref = (SwitchPreference) findPreference("network_setting_overrides");
        SwitchPreference connectedPref = (SwitchPreference) findPreference("network_setting_connected");

        AndroidConnectionStatus androidConnectionStatus = PalInitialization.INSTANCE.getAndroidConnectionStatus();
        if(androidConnectionStatus != null) {
            if(!overridesPref.isChecked()) {
                androidConnectionStatus.clearAllOverrides();
            }
            else {
                androidConnectionStatus.override(connectedPref.isChecked() ? IConnectionStatus.ConnectivityState.CONNECTED : IConnectionStatus.ConnectivityState.DISCONNECTED);
            }
        }
    }
}
