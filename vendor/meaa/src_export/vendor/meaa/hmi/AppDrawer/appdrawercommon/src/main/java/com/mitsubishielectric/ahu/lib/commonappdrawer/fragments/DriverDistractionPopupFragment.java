/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.fragments;

import android.app.Dialog;
import android.app.DialogFragment;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.RemoteException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.JudgementTypeUtil;
import com.mitsubishielectric.ahu.lib.commonappdrawer.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnStateChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AudioManager;

/**
 * Created by dmytro.s.morozov@globallogic.com on 28.01.20.
 */
public class DriverDistractionPopupFragment extends DialogFragment {

    public static final String LOG_TAG = DriverDistractionPopupFragment.class.getSimpleName();
    private EJudgmentType mJudgmentType;

    private DdControlServiceManager mDdControlServiceManager;
    private IJudgmentListener mCarInMotionStateChangeListener;

    private final View.OnClickListener mClosePopupClickListener = view -> finishActivity();
    private PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback;
    private RemoteOnStateChangeListener.OnStateChangeListener mOnStateChangeListener;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initCarInMotionStateListener();
    }

    private void initCarInMotionStateListener() {
        mOnStateChangeListener = eRestrictionState -> {
            GLog.d(LOG_TAG, "DDC onStatusChanged()");
            boolean isCarInMotion = eRestrictionState == ERestrictionState.RESTRICTED;
            if (!isCarInMotion) {
                finishActivity();
            }
        };
        mCarInMotionStateChangeListener = new RemoteOnStateChangeListener(mOnStateChangeListener);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_driver_distraction_popup, container, false);
    }


    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.icon_close_bar).setOnClickListener(mClosePopupClickListener);
        view.findViewById(R.id.button_ddl_ok).setOnClickListener(mClosePopupClickListener);

        subscribeCarInMotionStateListener();
    }

    private void subscribeCarInMotionStateListener() {
        mJudgmentType = JudgementTypeUtil.chooseJudgmentType();
        GLog.d(LOG_TAG, "mJudgmentType = " + mJudgmentType.name());

        PlatformServicesManager platformServicesManager = getPlatformServiceManager();
        initDriveDistractionControlService();
        platformServicesManager.subscribeDriverDistractionControlService(mServiceStateChangedCallback);
    }

    private PlatformServicesManager getPlatformServiceManager() {
        return PlatformServicesManagerProvider.getInstance().getPlatformServicesManager();
    }

    private void initDriveDistractionControlService() {
        if (mServiceStateChangedCallback != null) {
            return;
        }
        mServiceStateChangedCallback = binder -> {
            GLog.d(LOG_TAG, "Attempt to subscribe to DdControlServiceManager");
            if (binder != null) {
                DdControlServiceManager.setBinder(binder);
                try {
                    mDdControlServiceManager = DdControlServiceManager.getInstance();
                    mDdControlServiceManager.subscribe(mJudgmentType, mCarInMotionStateChangeListener);
                    GLog.d(LOG_TAG, "Attempt to subscribe to DdControlServiceManager: success");
                } catch (RemoteException e) {
                    GLog.d(LOG_TAG, "Failed to subscribe to DdControlServiceManager");
                }
            }
        };
    }

    @Override
    public void onStart() {
        super.onStart();
        AudioManager.getInstance().playRejectionToneForced(LOG_TAG);
    }

    @Override
    public void onStop() {
        super.onStop();
        finishActivity();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unsubscribeCarInMotionStateListener();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mOnStateChangeListener = null;
    }

    private void unsubscribeCarInMotionStateListener() {
        if (mDdControlServiceManager == null || mCarInMotionStateChangeListener == null) {
            return;
        }

        try {
            mDdControlServiceManager.unsubscribe(mJudgmentType, mCarInMotionStateChangeListener);
            GLog.d(LOG_TAG, "Unsubscribe from DdControlServiceManager: success");
        } catch (RemoteException e) {
            GLog.d(LOG_TAG, "Failed to unsubscribe from DdControlServiceManager");
        }
        PlatformServicesManager platformServicesManager = getPlatformServiceManager();
        platformServicesManager.unsubscribe(mServiceStateChangedCallback);
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        if (dialog != null && dialog.getWindow() != null) {
            dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        }

        return dialog;
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        finishActivity();
    }

    private void finishActivity() {
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}

