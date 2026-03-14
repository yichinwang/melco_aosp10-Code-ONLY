/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.settings.keyboard;


import android.content.Context;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RadioGroup;

import com.android.inputmethod.latin.R;


/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class SettingsFragment extends Fragment {

    static final String TAG = SettingsFragment.class.getSimpleName();

    private View mRootView;
    private ImageView mBtnBack;

    private FrameLayout mAlternateKeyboardSizeFl;
    private RadioGroup mAlternateKeyboardSizeRg;
    private FrameLayout mBtnFavoriteLanguage;

    private NavigationListener mNavigationListener;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView()");
        mRootView = inflater.inflate(R.layout.fragment_settings, container, false);
        return mRootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onViewCreated()");
        super.onViewCreated(view, savedInstanceState);
        initViews();
        initListeners();
    }

    @Override
    public void onAttach(final Context context) {
        Log.d(TAG, "onAttach()");
        if ((context instanceof NavigationListener)) {
            mNavigationListener = (NavigationListener) context;
        } else {
            Log.d(TAG, "onAttach() error! NavigationListener context required!");
        }
        super.onAttach(context);
    }

    @Override
    public void onStart() {
        Log.d(TAG, "onStart()");
        super.onStart();
        updateViews();
    }

    @Override
    public void onStop() {
        Log.d(TAG, "onStop()");
        super.onStop();
        saveState();
    }

    private void initViews() {
        Log.d(TAG, "initViews()");
        mBtnBack = mRootView.findViewById(R.id.btn_back);

        mAlternateKeyboardSizeFl = mRootView.findViewById(R.id.fl_alternate_keyboard_size);
        mAlternateKeyboardSizeRg = mRootView.findViewById(R.id.rg_alternate_keyboard_size);
        mBtnFavoriteLanguage = mRootView.findViewById(R.id.btn_favorite_language);
    }

    private void initListeners() {
        Log.d(TAG, "initListeners()");
        mBtnBack.setOnClickListener(v -> {
            Log.d(TAG, "initListeners() onBackPressed");
            FragmentActivity activity = getActivity();
            if (activity != null) {
                activity.onBackPressed();
            }
        });

        mBtnFavoriteLanguage.setOnClickListener(v -> {
            Log.d(TAG, "initListeners() onLanguageFavorite clicked");
            if (mNavigationListener != null) {
                mNavigationListener.openFavoriteLanguages();
            }
        });

        mAlternateKeyboardSizeFl.setOnClickListener(v -> {
            Log.d(TAG, "initListeners() onAlternateKeyboardSize clicked");
            if (mAlternateKeyboardSizeRg.getCheckedRadioButtonId() == R.id.rb_alternate_keyboard_size_on) {
                mAlternateKeyboardSizeRg.check(R.id.rb_alternate_keyboard_size_off);
            } else {
                mAlternateKeyboardSizeRg.check(R.id.rb_alternate_keyboard_size_on);
            }
        });
    }

    private void updateViews() {
        Log.d(TAG, "updateViews()");
        // TODO: 11/12/20 to be implemented
    }

    private void saveState() {
        Log.d(TAG, "saveState()");
        // TODO: 11/12/20 to be implemented
    }
}
