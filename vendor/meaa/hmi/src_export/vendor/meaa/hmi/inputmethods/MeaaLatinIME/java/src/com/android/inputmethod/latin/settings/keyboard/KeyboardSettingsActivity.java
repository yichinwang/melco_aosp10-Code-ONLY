/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.settings.keyboard;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;

import com.android.inputmethod.latin.R;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class KeyboardSettingsActivity extends FragmentActivity implements NavigationListener {

    private static final String TAG = KeyboardSettingsActivity.class.getSimpleName();

    public static final String KEY_EXTRA_STARTER = "starter_fragment";
    public static final int ARG_SETTINGS = 0;
    public static final int ARG_FAVORITE_LANGUAGE = 1;

    private static final int RES_FADE_IN = hmi.common.resources.R.anim.fade_in;
    private static final int RES_FADE_OUT = hmi.common.resources.R.anim.fade_out;

    private Fragment mSettingsFragment;
    private Fragment mFavoriteLanguageFragment;
    private VehiclePowerServiceManagerHelper.VehiclePowerServiceListener mVehiclePowerServiceListener;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG, "onCreate()");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_keyboard_settings);

        initSettingFragment();
        initFavoriteFragment();
        initStarterFragment();
        initVehiclePowerServiceManagerHelper();
    }

    private void initVehiclePowerServiceManagerHelper() {
        VehiclePowerServiceManagerHelper vehiclePowerServiceManagerHelper = VehiclePowerServiceManagerHelper.getInstance();
        vehiclePowerServiceManagerHelper.init(this.getApplicationContext());
        mVehiclePowerServiceListener = state -> {
            if (state == VehiclePowerServiceManagerHelper.VehiclePowerServiceState.VPM_ON_APP_STOP) {
                finish();
            }
        };
        vehiclePowerServiceManagerHelper.subscribeVehiclePowerService(mVehiclePowerServiceListener);
    }

    private void initFavoriteFragment() {
        mFavoriteLanguageFragment = getSupportFragmentManager().findFragmentByTag(FavoriteLanguageFragment.TAG);
        if (mFavoriteLanguageFragment == null) {
            mFavoriteLanguageFragment = new FavoriteLanguageFragment();
        }
    }

    private void initSettingFragment() {
        mSettingsFragment = getSupportFragmentManager().findFragmentByTag(SettingsFragment.TAG);
        if (mSettingsFragment == null) {
            mSettingsFragment = new SettingsFragment();
        }

    }

    private void initStarterFragment() {
        Log.d(TAG, "initStarterFragment()");
        int starter = ARG_SETTINGS;
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            starter = extras.getInt(KEY_EXTRA_STARTER, ARG_SETTINGS);
        }

        if (starter == ARG_FAVORITE_LANGUAGE) {
            openFavoriteLanguages();
        } else {
            openSettings();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        VehiclePowerServiceManagerHelper vehiclePowerServiceManagerHelper = VehiclePowerServiceManagerHelper.getInstance();
        vehiclePowerServiceManagerHelper.unsubscribeVehiclePowerService(mVehiclePowerServiceListener);
    }

    @Override
    protected void onStart() {
        Log.d(TAG, "onStart()");
        super.onStart();

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
    }

    private void openSettings() {
        Log.d(TAG, "openSettings()");
        if (getSupportFragmentManager().findFragmentByTag(SettingsFragment.TAG) == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .setCustomAnimations(RES_FADE_IN, RES_FADE_OUT, RES_FADE_IN, RES_FADE_OUT)
                    .add(R.id.root_frame, mSettingsFragment, SettingsFragment.TAG)
                    .commit();
        }
    }

    @Override
    public void openFavoriteLanguages() {
        Log.d(TAG, "openFavoriteLanguages()");
        if (getSupportFragmentManager().findFragmentByTag(FavoriteLanguageFragment.TAG) == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .setCustomAnimations(RES_FADE_IN, RES_FADE_OUT, RES_FADE_IN, RES_FADE_OUT)
                    .add(R.id.root_frame, mFavoriteLanguageFragment, FavoriteLanguageFragment.TAG)
                    .commit();
        }
    }
}
