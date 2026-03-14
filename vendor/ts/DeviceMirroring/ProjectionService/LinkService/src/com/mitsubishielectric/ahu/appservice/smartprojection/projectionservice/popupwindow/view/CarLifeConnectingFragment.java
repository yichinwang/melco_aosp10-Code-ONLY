/**
 * Copyright (c) 2018-2019
 * All Rights Reserved by Thunder Software Technology Co., Ltd and its affiliates.
 * You may not use, copy, distribute, modify, transmit in any form this file
 * except in compliance with THUNDERSOFT in writing by applicable law.
 *
 */

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.TextView;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.R;

public class CarLifeConnectingFragment extends BaseFragment {
    private static final String TAG = CarLifeConnectingFragment.class.getSimpleName();

    private static final float ROTATE_FROM_DEGREES = 0.0f;
    private static final float ROTATE_TO_DEGREES = 360.0f;
    private static final float RELATIVE_TO_SELF_VALUE = 0.5f;
    private static final int ANIMATION_DURATION_TIME = 800;

    private ImageView mAnimationImageview;
    private TextView mConnectStatusTv;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.cl_connecting_fragment, container, false);
        initView(view);
        showRotateAnimation();
        return view;
    }

    private void initView(View view) {
        LogUtil.debug(TAG, "initView");
        mAnimationImageview = (ImageView) view.findViewById(R.id.icon_loading_animation);
        mConnectStatusTv = (TextView) view.findViewById(R.id.connect_status_text);
    }

    /**
     * Show rotate animation.
     *
     */
    private void showRotateAnimation() {
        LogUtil.debug(TAG, "showRotateAnimation");
        if (mAnimationImageview != null) {
            RotateAnimation rotateAnimation = new RotateAnimation(
                ROTATE_FROM_DEGREES, +ROTATE_TO_DEGREES,
                Animation.RELATIVE_TO_SELF, RELATIVE_TO_SELF_VALUE,
                Animation.RELATIVE_TO_SELF, RELATIVE_TO_SELF_VALUE);

            rotateAnimation.setDuration(ANIMATION_DURATION_TIME);
            rotateAnimation.setRepeatMode(Animation.RESTART);
            rotateAnimation.setRepeatCount(Animation.INFINITE);
            rotateAnimation.setInterpolator(new LinearInterpolator());

            mAnimationImageview.startAnimation(rotateAnimation);
        }
    }

    /**
     * Set progress bar.
     *
     * @param progress  progress of CarLife connecting.
     */
    @Override
    public void setProgressBar(int progress) {
        LogUtil.debug(TAG, "setProgressBar --- progress: " + progress);
        if (mActivity == null) {
            LogUtil.debug(TAG, "Fragment not attach activity, so do nothing!");
            return;
        }
        String progressStr = String.format(mActivity.getResources()
            .getString(R.string.connecting_process), progress);
        if (mConnectStatusTv != null) {
            mConnectStatusTv.setText(progressStr);
        }
    }
}
