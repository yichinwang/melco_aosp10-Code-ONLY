package com.siriusxm.emmademo;

import android.os.Bundle;
import android.preference.PreferenceFragment;

import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.StringType;

public class VersionInfoFragment extends PreferenceFragment
{
    private static final String SXEDL_VERSION = "sxedl_version";
    private static final String FIRMWARE_VERSION = "firmware_version";
    private static final String APP_VERSION = "app_version";

    private static final String TAG = VersionInfoFragment.class.getSimpleName();

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.preferences_versioninfo);
    }

    @Override
    public void onResume() {
        super.onResume();
        ServiceManager serviceManager = MainActivity.getServiceManager();

        if (serviceManager != null) {
            StringType sxedlVersion = new StringType();
            StringType firmwareVersion = new StringType();
            IUserDataService userDataService = new IUserDataService();
            if (serviceManager.getUserDataService(userDataService).isSuccessful()) {
                if (!userDataService.SAT_getSXeDLVersion(sxedlVersion).isSuccessful() || sxedlVersion.get().isEmpty()) {
                    sxedlVersion.set("Failed to get sxedl version from ccl");
                }

                if (!userDataService.SAT_getModuleFirmwareVersion(firmwareVersion).isSuccessful() || firmwareVersion.get().isEmpty()) {
                    firmwareVersion.set("Failed to get firmware version from ccl");
                }
            } else {
                sxedlVersion.set("Failed to get sxedl version from CCL (Failed to getUserDataService)");
                firmwareVersion.set("Failed to get firmware version from CCL (Failed to getUserDataService)");
            }
            findPreference(SXEDL_VERSION).setSummary(sxedlVersion.get());
            findPreference(FIRMWARE_VERSION).setSummary(firmwareVersion.get());
        } else {
            findPreference(SXEDL_VERSION).setSummary("Failed to get sxedl version from CCL (No ServiceManager)");
            findPreference(FIRMWARE_VERSION).setSummary("Failed to get firmware version from CCL (No ServiceManager)");
        }

        String appVersion = BuildConfig.VERSION_NAME;
        findPreference(APP_VERSION).setSummary(appVersion);
    }
}
