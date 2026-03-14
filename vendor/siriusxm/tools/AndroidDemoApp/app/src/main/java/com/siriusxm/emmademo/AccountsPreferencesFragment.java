package com.siriusxm.emmademo;

import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.util.Log;


import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.IConversionService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.Int;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.SubscriptionPackage;
import com.siriusxm.emma.generated.SubscriptionPlan;
import com.siriusxm.emma.generated.VectorSubscriptionPackage;
import com.siriusxm.emma.generated.VectorSubscriptionPlan;
import android.preference.PreferenceManager;
import android.content.SharedPreferences;

public class AccountsPreferencesFragment extends PreferenceFragment
{
    private static final String KEY_ACCOUNTS = "pref_accounts";
    private static final String KEY_ACCOUNT_STATUS = "account_status";
    private static final String KEY_ACCOUNT_BODY = "account_body";
    private static final String KEY_ACCOUNT_BUTTON = "account_button";
    private static final String KEY_ACCOUNT_FOLLOW_ON_PLAN = "account_followOnPlan";
    private static final String TAG = AccountsPreferencesFragment.class.getSimpleName();
    private SharedPreferences sharedPref;

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.preferences_accounts);
        sharedPref = PreferenceManager.getDefaultSharedPreferences(getActivity());

        findPreference(KEY_ACCOUNT_BUTTON).setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
        @Override
        public boolean onPreferenceClick(Preference preference) {
            SharedPreferences.Editor editor = sharedPref.edit();

            editor.putBoolean("account_button", true);
            editor.commit();
            getActivity().onBackPressed();
            return false;
        }
    });
    }

    @Override
    public void onResume() {
        super.onResume();
        ServiceManager serviceManager = MainActivity.getServiceManager();
        if (serviceManager != null) {
            String packageName = "";
            String followOnPackageName = "";

            boolean isSubscribed = DiagnosticsUtil.getInstance(serviceManager).isSubscribed();
            Log.d(TAG,"radioSubscribeStatus: " + isSubscribed);

            boolean freeToAirPeriod = false;
            boolean streamingAccess = false;
            boolean isTrial = false;
            boolean isAccountSubscribed = false;

            Int trialDaysRemaining = new Int();

            // get SubscriptionPackages, getPlans, getFollowonPlans
            // get the packageName
            IUserDataService userDataService = ServiceUtil.getUserDataService();
            IConversionService conversionService = ServiceUtil.getConversionService();
            VectorSubscriptionPackage subscriptionPackages = new VectorSubscriptionPackage();
            StatusCode statusCode = userDataService.getSubscriptionPackages(subscriptionPackages);
            Log.d(TAG,"getSubscriptionPackages call statusCode;: " + statusCode.getMStatusCode());

            if (statusCode.isSuccessful()) {
                if (!subscriptionPackages.isNull()) {
                    if (!subscriptionPackages.empty()) {
                        SubscriptionPackage subscriptionPackage = subscriptionPackages.at(0);
                        if (!subscriptionPackage.isNull()) {
                            VectorSubscriptionPlan subscriptionPlans = new VectorSubscriptionPlan();
                            // getPlans
                            if (subscriptionPackage.getPlans(subscriptionPlans) == Status.OK) {
                                if (!subscriptionPlans.isNull()) {
                                    if (!subscriptionPlans.empty()) {
                                        SubscriptionPlan subscriptionPlan = subscriptionPlans.at(0);
                                        if (!subscriptionPlan.isNull()) {
                                            packageName = subscriptionPlan.packageName();
                                        } else {
                                            Log.e(TAG, "Subscription Plan is null");
                                        }
                                    } else {
                                        Log.e(TAG, "Subscription Plans are empty");
                                    }
                                } else {
                                    Log.e(TAG, "Subscription Plans are null");
                                }
                            } else {
                                Log.e(TAG, "getPlans failed");
                            }

                            // get FollowOnPlans
                            VectorSubscriptionPlan followOnPlans = new VectorSubscriptionPlan();
                            if (subscriptionPackage.getFollowOnPlans(followOnPlans) == Status.OK) {
                                if (!followOnPlans.isNull() && !followOnPlans.empty()) {
                                    SubscriptionPlan followOnPlan = followOnPlans.at(0);
                                    if (!followOnPlan.isNull()) {
                                        followOnPackageName = followOnPlan.packageName();
                                    } else {
                                        Log.e(TAG,"Follow on plan is null");
                                    }
                                } else {
                                    Log.e(TAG, "getFollowOnPlans returned null or empty values");
                                }
                            } else {
                                Log.e(TAG, "getFollowOnPlans failed");
                            }
                        } else {
                            Log.e(TAG, "subscriptionPackage is null");
                        }
                    } else {
                        Log.e(TAG,"SubscriptionPackages are empty");
                    }
                } else {
                    Log.e(TAG, "SubscriptionPackages are null");
                }
            } else {
                Log.e(TAG,"getSubscriptionPackages failed");
            }

            // get TrialDaysRemaining
            if (!userDataService.getTrialDaysRemaining(trialDaysRemaining).isSuccessful()) {
                trialDaysRemaining.set(0);
            }
            Log.d(TAG,"TrialDaysRemaining: " + trialDaysRemaining.get());

            // get the FreeToAirPeriodState
            Bool isFreeToAir = new Bool(false);
            if (userDataService.getFreeToAirPeriodState(isFreeToAir).isSuccessful()) {
                freeToAirPeriod = isFreeToAir.get();
            }
            Log.d(TAG,"FreeToAir Period from api: " + isFreeToAir.get());
            Log.d(TAG,"FreeToAir Period: " + freeToAirPeriod);

            // Account Status Text based on radioSubscriptionStatus
            if (isSubscribed) {
                findPreference(KEY_ACCOUNT_STATUS).setTitle(packageName);
            } else {
                 String accountStatus = "No Subscription";
                 findPreference(KEY_ACCOUNT_STATUS).setTitle(accountStatus);
            }

            // set the body text
            if (freeToAirPeriod) {
                if (isSubscribed) {
                    // ftaProfileSetting
                    findPreference(KEY_ACCOUNT_BODY).setTitle(getString(R.string.id_profile_outside_package_text));
                } else {
                    // profleFreeListening
                    findPreference(KEY_ACCOUNT_BODY).setTitle(getString(R.string.id_profile_free_listening));
                }
            } else {
                if (isSubscribed) {
                    // check it is in trial or not
                    if (trialDaysRemaining.get() > 0) {
                        // set body text as trialDaysRemining
                        String text = getString(R.string.id_profile_trial_expires, trialDaysRemaining.get());
                        findPreference(KEY_ACCOUNT_BODY).setTitle(text);
                        // show followOnPackageName text
                        findPreference(KEY_ACCOUNT_FOLLOW_ON_PLAN).setTitle(followOnPackageName);
                    } else {
                        // nothing to show
                    }
                } else {
                   // show please subscribe to enjoy sxm
                   findPreference(KEY_ACCOUNT_BODY).setTitle(getString(R.string.id_profile_subscribe_to_enjoy));
                }
            }


            // get AccountSubscribed
            Bool accountSubscribe = new Bool(false);
            if (conversionService.isSubscribed(accountSubscribe).isSuccessful()) {
                isAccountSubscribed = accountSubscribe.get();
            }
            Log.d(TAG,"AccountSubscriptionStatus: " + isAccountSubscribed);

            // Button
            if ((!isSubscribed) || (!isAccountSubscribed)) {
                if ((trialDaysRemaining.get() > 0) && (!followOnPackageName.isEmpty())) {
                    // show Manage button
                    findPreference(KEY_ACCOUNT_BUTTON).setTitle(getString(R.string.id_profile_manage_button));
                } else {
                    // show subscribe
                    findPreference(KEY_ACCOUNT_BUTTON).setTitle(getString(R.string.id_profile_subscribe_button));
                }
            } else {
                // show manage button
                findPreference(KEY_ACCOUNT_BUTTON).setTitle(getString(R.string.id_profile_manage_button));
            }
        }
    }
}
