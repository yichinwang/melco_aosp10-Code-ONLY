package com.siriusxm.emmademo;

import android.os.Bundle;
import android.preference.PreferenceFragment;
import android.util.Log;

import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emmademo.R;

public class DiagnosticsPreferencesFragment extends PreferenceFragment
{
    private static final String KEY_SAT_DIAGNOSTICS = "sat_diagnostics";
    private static final String KEY_IP_DIAGNOSTICS = "ip_diagnostics";
    private static final String KEY_LINEUP_VERSION = "lineup_version";

    private static final String TAG = DiagnosticsPreferencesFragment.class.getSimpleName();

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.preferences_diagnostics);
    }

    @Override
    public void onResume() {
        super.onResume();
        ServiceManager serviceManager = MainActivity.getServiceManager();
        if (serviceManager != null) {
            StringBuilder str = new StringBuilder();
            String result = DiagnosticsUtil.getInstance(serviceManager).getSATDiagnositcs();
            Log.d(TAG,"SATDiagnostics: " + result);
            findPreference(KEY_SAT_DIAGNOSTICS).setSummary(result);

            str.append(result).append("\n");
            str.append("IP Diagnostics").append("\n");
            str.append(DiagnosticsUtil.getInstance(serviceManager).getIpDiagnostics());
            Log.d(TAG,"IPDiagnostics: " + DiagnosticsUtil.getInstance(serviceManager).getIpDiagnostics());
            findPreference(KEY_IP_DIAGNOSTICS).setSummary(DiagnosticsUtil.getInstance(serviceManager).getIpDiagnostics());

            str.append("\n");
            str.append("Linuep Version").append("\n");
            String lineupResult = DiagnosticsUtil.getInstance(serviceManager).getLineupDiagnostics();
            str.append(lineupResult);
            Log.d(TAG,"LineupDiagnostics: " + lineupResult);
            findPreference(KEY_LINEUP_VERSION).setSummary(lineupResult);
        }
    }
}
