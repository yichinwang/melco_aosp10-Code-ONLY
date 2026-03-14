/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package jp.co.omronsoft.openwnncn.settings;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import android.view.Window;
import android.view.WindowManager;

import jp.co.omronsoft.openwnncn.R;


/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class SettingsKeyboardActivity extends AppCompatActivity implements SettingsGeneralFragment.NavigationListener {

    public static final String KEY_START_SCREEN = "start_screen";
    public static final int PARAM_START_SETTINGS_ID = 0;
    public static final int PARAM_START_LANGUAGES_ID = 1;

    private Fragment mSettingsGeneralFragment;
    private Fragment mSettingsKeyboardsFragment;
    private int mFadeInRes;
    private int mFadeOutRes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings_keyboard);

        mSettingsGeneralFragment = new SettingsGeneralFragment();
        mSettingsKeyboardsFragment = new SettingsKeyboardsFragment();

        mFadeInRes = hmi.common.resources.R.anim.fade_in;
        mFadeOutRes = hmi.common.resources.R.anim.fade_out;

        initStarterFragment();
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
    }

    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
    }

    @Override
    public void onAttachFragment(Fragment fragment) {
        if (fragment instanceof SettingsGeneralFragment) {
            ((SettingsGeneralFragment) fragment).setActionListener(this);
        }
    }


    private void initStarterFragment() {
        int startScreenId = PARAM_START_SETTINGS_ID;
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            startScreenId = bundle.getInt(KEY_START_SCREEN, PARAM_START_SETTINGS_ID);
        }

        Fragment startFragment = (startScreenId == PARAM_START_LANGUAGES_ID) ? mSettingsKeyboardsFragment : mSettingsGeneralFragment;
        getResources().getAnimation(android.R.anim.fade_in);
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(mFadeInRes, mFadeOutRes, mFadeInRes, mFadeOutRes)
                .replace(R.id.rootFrame, startFragment)
                .commit();
    }

    @Override
    public void openSettingsKeyboards() {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(mFadeInRes, mFadeOutRes, mFadeInRes, mFadeOutRes)
                .replace(R.id.rootFrame, mSettingsKeyboardsFragment)
                .addToBackStack(null)
                .commit();
    }
}
