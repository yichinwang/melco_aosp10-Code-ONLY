package com.siriusxm.emmademo;


import android.content.SharedPreferences;
import android.preference.PreferenceActivity;
import android.preference.PreferenceManager;
import android.util.Log;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.UserSettings;
import com.siriusxm.emmademo.preferences.NetworkPreferencesFragment;

import java.util.List;

public class PreferencesActivity extends PreferenceActivity implements SharedPreferences.OnSharedPreferenceChangeListener
{
    private static final String TAG = PreferencesActivity.class.getSimpleName();

    @Override
    protected void onPause() {
        super.onPause();
        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(this);
        sharedPref.unregisterOnSharedPreferenceChangeListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(this);
        sharedPref.registerOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onBuildHeaders(List<Header> target)
    {
        loadHeadersFromResource(R.xml.headers_preferences, target);
    }

    @Override
    protected boolean isValidFragment(String fragmentName) {
        return PreferencesFragment.class.getName().equals(fragmentName) ||
                DiagnosticsPreferencesFragment.class.getName().equals(fragmentName) ||
                ContactsPreferencesFragment.class.getName().equals(fragmentName) ||
                AccountsPreferencesFragment.class.getName().equals(fragmentName) ||
                VersionInfoFragment.class.getName().equals(fragmentName) ||
                NetworkPreferencesFragment.class.getName().equals(fragmentName);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        // TODO: Handle tunestart setting changed, handle autoPlay setting changed?
        // (Some vestigial code was sitting around looking at those prefs.)
        Log.i(TAG, "Setting " + key + " changed");
    }
}
