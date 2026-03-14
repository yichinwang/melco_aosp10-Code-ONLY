package com.siriusxm.emmademo;

import android.os.Bundle;
import android.preference.PreferenceFragment;

import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emmademo.util.EmmaBiConsumer;

public class ContactsPreferencesFragment extends PreferenceFragment
{
    private static final String KEY_RADIO_ID = "pref_radio_id";
    private static final String KEY_CONTACT_NO = "pref_contact_no";

    private static final String TAG = ContactsPreferencesFragment.class.getSimpleName();

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.preferences_contacts);
    }

    @Override
    public void onResume() {
        super.onResume();

        ServiceManager serviceManager = MainActivity.getServiceManager();
        if (serviceManager != null) {
            String radioId = ControlsUtil.getRadioId(serviceManager);
            findPreference(KEY_RADIO_ID).setSummary(radioId);

            BrowseUtil.getContactPhoneNumber(serviceManager, new EmmaBiConsumer<Boolean, String>() {
                @Override
                public void accept(Boolean success, String phoneNumber) {
                    if (success.booleanValue()) {
                        updateContactPhoneNumber(phoneNumber);
                    }
                }
            });
        }
    }

    public void updateContactPhoneNumber(String phoneNumber) {
        findPreference(KEY_CONTACT_NO).setSummary(phoneNumber);
    }
}