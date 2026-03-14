/**
 * @file        MediaBaseFragment.java
 * @brief       This file contains the media base fragment implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for MediaBaseFragment class.
 *          MediaBaseFragment contains the base implementations required for MediaFragment class.
 */
public class MediaBaseFragment extends Fragment implements IMediaBaseView {

    /**
     * Variable to contain IMediaBasePresenter interface.
     */
    private IMediaBasePresenter mMediaBasePresenter;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
            MediaBaseFragment.class.getSimpleName());

    /**
     * @brief MediaBaseFragment constructor
     */
    public MediaBaseFragment() {
        /**
         *Default Constructor
         */
    }

    /**
     * @brief Method to initialize base fragment class
     * @param mediaBasePresenter : object of IMediaBasePresenter
     */
    public final void initBaseFragment(IMediaBasePresenter mediaBasePresenter) {
        mMediaBasePresenter = mediaBasePresenter;
    }

    /**
     * @brief Fragment life cycle method onCreate
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mFragmentLog.logOnCreate();
        if (mMediaBasePresenter != null) {
            mMediaBasePresenter.start();
        }
    }

    /**
     * @brief Method to reload preset list on tab switching.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
    }

    /**
     * @brief Fragment life cycle method onDestroy
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        if (mMediaBasePresenter != null) {
            mMediaBasePresenter.stop();
        }
    }
}
