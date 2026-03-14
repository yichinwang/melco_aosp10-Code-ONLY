/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.base;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.os.Bundle;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.presentation.model.CarInMotionManager;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.INavigatorBridge;

import java.util.Locale;

/**
 * Created by artur.menchenko@globallogic.com on 03.10.18.
 */

public class CommonDialogFragment extends DialogFragment {

    public static final String LOG_TAG = CommonDialogFragment.class.getSimpleName();
    private final CarInMotionManager.Listener mCarInMotionListener = this::carInMotionUpdateUi;
    private INavigatorBridge mNavigatorBridge;
    private int mCurrentUIMode;
    private String mLocale = Locale.getDefault().getLanguage();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            getDialog().getWindow().setBackgroundDrawable(
                    getResources().getDrawable(
                            hmi.common.resources.R.drawable.app_bg,
                            getContext().getTheme())
            );
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setCancelable(true);
        setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        return dialog;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        GLog.d(LOG_TAG, "onViewCreated(); mCarInMotionListener = " + mCarInMotionListener);
        CarInMotionManager.getInstance().add(mCarInMotionListener);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        GLog.d(LOG_TAG, "onDestroyView(); mCarInMotionListener = " + mCarInMotionListener);
        CarInMotionManager.getInstance().remove(mCarInMotionListener);
    }

    protected void carInMotionUpdateUi(boolean isCarInMotion) {
        if (isCarInMotion) {
            if (getUserVisibleHint()) {
                getNavigatorBridge().showDdcPopup(getContext().getApplicationContext());
            }
            dismiss();
        }
    }

    @CallSuper
    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        getNavigatorBridge().onClose(this);
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mCurrentUIMode = getResources().getConfiguration().uiMode;
        Activity activity = getActivity();
        if (activity instanceof INavigatorBridge) {
            mNavigatorBridge = (INavigatorBridge) activity;
        }
    }

    public INavigatorBridge getNavigatorBridge() {
        return mNavigatorBridge;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        GLog.d(LOG_TAG, "onConfigurationChanged(); newConfig = " + newConfig);
        super.onConfigurationChanged(newConfig);

        int newUIMode = newConfig.uiMode;
        GLog.d(LOG_TAG, "onConfigurationChanged(): newUIMode = " + newUIMode);
        boolean uiModeChanged = newUIMode != mCurrentUIMode;
        if (uiModeChanged) {
            GLog.d(LOG_TAG, "newUIMode != mCurrentUIMode");
            mCurrentUIMode = newUIMode;
        }

        boolean isLanguageChanged = !mLocale.equals(Locale.getDefault().getLanguage());
        if (isLanguageChanged){
            GLog.d(LOG_TAG, "onLanguageChanged: old locale = " + mLocale +
                    ", new locale = " + Locale.getDefault().getLanguage());
            mLocale = Locale.getDefault().getLanguage();
        }

        if (uiModeChanged || isLanguageChanged) {
            finish();
        }
    }

    private void finish() {
        finishDragAndDrop();
        dismissAllowingStateLoss();
    }

    protected void finishDragAndDrop(){}
}
