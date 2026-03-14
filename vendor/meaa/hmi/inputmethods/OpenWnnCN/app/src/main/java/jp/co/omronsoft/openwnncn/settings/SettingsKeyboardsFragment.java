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
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.Objects;

import jp.co.omronsoft.openwnncn.R;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class SettingsKeyboardsFragment extends Fragment {

    private View mRootView;

    private ImageView mBtnBack;

    private LinearLayout mKeyboardList;
    private CheckBox mEnglishCb;
    private CheckBox mPinyinCb;
    private CheckBox mPinyinHandCb;
    private Settings mSettings;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        mRootView = inflater.inflate(R.layout.fragment_settings_keyboards, container, false);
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

    private void initWidgets() {
        mBtnBack = mRootView.findViewById(R.id.btnBack);

        mKeyboardList = mRootView.findViewById(R.id.llKeyboards);
        mEnglishCb = mRootView.findViewById(R.id.cbEnglish);
        mPinyinCb = mRootView.findViewById(R.id.cbPinyin);
        mPinyinHandCb = mRootView.findViewById(R.id.cbPinyinHand);
    }

    private void initListeners() {
        mBtnBack.setOnClickListener(v -> Objects.requireNonNull(getActivity()).onBackPressed());

        CompoundButton.OnCheckedChangeListener onCheckedChangeListener = (buttonView, isChecked) -> {
            if (isChecked) {
                return;
            }

            for (int i = 0; i < mKeyboardList.getChildCount(); i++) {
                View child = mKeyboardList.getChildAt(i);
                if (child instanceof CheckBox && ((CheckBox) child).isChecked()) {
                    return;
                }
            }
            buttonView.setChecked(true);
        };

        for (int i = 0; i < mKeyboardList.getChildCount(); i++) {
            View child = mKeyboardList.getChildAt(i);
            if (child instanceof CheckBox) {
                ((CheckBox) child).setOnCheckedChangeListener(onCheckedChangeListener);
            }
        }
    }

    private void updateWidgets() {
        mEnglishCb.setChecked(mSettings.isEnglishKeyboardEnabled());
        mPinyinCb.setChecked(mSettings.isChineseKeyboardEnabled());
        mPinyinHandCb.setChecked(mSettings.isChineseHandwritingKeyboardEnabled());
    }

    private void saveState() {
        mSettings.setEnglishKeyboardEnabled(mEnglishCb.isChecked());
        mSettings.setChineseKeyboardEnabled(mPinyinCb.isChecked());
        mSettings.setChineseHandwritingKeyboardEnabled(mPinyinHandCb.isChecked());

        mSettings.writeBack();
    }
}
