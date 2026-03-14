/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package jp.co.omronsoft.openwnncn.settings;


import android.os.Bundle;
import android.preference.PreferenceManager;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RadioGroup;

import jp.co.omronsoft.openwnncn.R;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class SettingsGeneralFragment extends Fragment {

    private View mRootView;

    private ImageView mBtnBack;

    private FrameLayout mBtnSettingsKeyboards;
    private FrameLayout mFuzzyPinyinFl;
    private RadioGroup mFuzzyPinyinRg;

    private NavigationListener mNavigationListener;
    private Settings mSettings;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        mRootView = inflater.inflate(R.layout.fragment_settings_general, container, false);
        return mRootView;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initWidgets();
        initListeners();
    }

    @Override
    public void onStart() {
        super.onStart();
        mSettings = Settings.getInstance(PreferenceManager.getDefaultSharedPreferences(getContext().getApplicationContext()));
        updateWidgets();
    }

    @Override
    public void onStop() {
        super.onStop();
        saveState();
        mSettings.releaseInstance();
    }


    public void setActionListener(SettingsKeyboardActivity settingsKeyboardActivity) {
        mNavigationListener = settingsKeyboardActivity;
    }

    private void initWidgets() {
        mBtnBack = mRootView.findViewById(R.id.btnBack);
        mBtnSettingsKeyboards = mRootView.findViewById(R.id.btnSettingsKeyboards);
        mFuzzyPinyinFl = mRootView.findViewById(R.id.flFuzzyPinyin);
        mFuzzyPinyinRg = mRootView.findViewById(R.id.rgFuzzyPinyin);
    }

    private void initListeners() {
        mBtnBack.setOnClickListener(v -> getActivity().onBackPressed());

        mBtnSettingsKeyboards.setOnClickListener(v -> {
            if (mNavigationListener != null) {
                mNavigationListener.openSettingsKeyboards();
            }
        });

        mFuzzyPinyinFl.setOnClickListener(v -> {
            if (mFuzzyPinyinRg.getCheckedRadioButtonId() == R.id.rbFuzzyPinyinOn) {
                mFuzzyPinyinRg.check(R.id.rbFuzzyPinyinOff);
            } else {
                mFuzzyPinyinRg.check(R.id.rbFuzzyPinyinOn);
            }
        });
    }

    private void updateWidgets() {
        if (mSettings.isFuzzyPinyinEnabled()) {
            mFuzzyPinyinRg.check(R.id.rbFuzzyPinyinOn);
        } else {
            mFuzzyPinyinRg.check(R.id.rbFuzzyPinyinOff);
        }
    }

    private void saveState() {
        mSettings.setFuzzyPinyinEnabled(
                mFuzzyPinyinRg.getCheckedRadioButtonId() == R.id.rbFuzzyPinyinOn);

        mSettings.writeBack();
    }

    interface NavigationListener {
        void openSettingsKeyboards();
    }
}
