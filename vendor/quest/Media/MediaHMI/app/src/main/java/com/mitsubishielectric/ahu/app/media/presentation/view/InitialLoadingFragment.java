/**
 * @file        InitialLoadingFragment.java
 * @brief       This is the root fragment of loading screen.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_THREE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TWO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.PAGE_POSITION;

import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for InitialLoadingFragment class.
 *          InitialLoadingFragment contains the implementations
 *          required for loading screen during startup.
 */
public class InitialLoadingFragment extends Fragment implements IBasePager {

    /**
     * Constant for keeping init load delay value.
     */
    public static final int INIT_VIEW_LOAD_DELAY_DEFAULT = 500;

    /**
     * Constant for keeping init min delay value.
     */
    public static final int INIT_VIEW_LOAD_DELAY_MIN = 0;

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store page position.
     */
    private int mPagePosition;

    /**
     * Variable to store Handler instance.
     */
    private Handler mHandler = new Handler();

    /**
     * Variable to store parent listener.
     */
    @Nullable
    private MediaFragment mParentListener;

    /**
     * Runnable for replace view pager fragment.
     */
    private Runnable mAction = new Runnable() {
        @Override
        public void run() {
            TraceLog.entryLog();
            if (mParentListener != null) {
                mParentListener.replaceViewPagerFragment(mPagePosition);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * InitialLoadingFragment constructor.
     */
    public InitialLoadingFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief  onCreate Method
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        if (bundle != null) {
            mPagePosition = bundle.getInt(PAGE_POSITION);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_ON_CREATE,
                InitialLoadingFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : Current view instance.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_initial_loading, container, false);
        //No need to display progress indicator in playing tab as it is the default active tab
        //Playing tab view content shall be displayed immediately on view is created.
        View progressBarView = view.findViewById(R.id.progress_bar_init_loading);
        if (progressBarView != null && mPagePosition == MediaConstants.TabIndex.PLAYING) {
            progressBarView.setVisibility(View.INVISIBLE);
        }
        Fragment fragment = getParentFragment();
        if (fragment instanceof MediaFragment) {
            mParentListener = (MediaFragment) fragment;
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method invokes when view is created
     * @param view : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle)
     */
    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_ACTION_POSTED,
                InitialLoadingFragment.class.getSimpleName() + mPagePosition);
        if (mPagePosition != MediaConstants.TabIndex.PLAYING) {
            mHandler.postDelayed(mAction, getLoadingTimeDelay());
        } else {
            TraceLog.log(Log.INFO, TAG, "InitialLoadingFragment: Is playing tab position");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when view is destroyed
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mParentListener = null;
    }

    /**
     * @brief Page selected notification.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (mParentListener != null) {
            mParentListener.initLoadingViewSelected(mPagePosition);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Page unselected notification.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set page position on replacing fragment
     * @param pagePosition : Position of the fragment in the viewpager.
     */
    @Override
    public void setPagePosition(int pagePosition) {
        TraceLog.entryLog();
        mPagePosition = pagePosition;
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_SET_PAGE_POS,
                InitialLoadingFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get page position
     * @return Integer page position.
     */
    @Override
    public int getPagePosition() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_GET_PAGE_POS,
                InitialLoadingFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
        return mPagePosition;
    }

    /**
     * @brief Method to get loading time delay.
     * @return Integer time delay.
     */
    private int getLoadingTimeDelay() {
        TraceLog.entryLog();
        int timeDelay;
        if (mPagePosition == MediaConstants.TabIndex.PLAYING) {
            timeDelay = INIT_VIEW_LOAD_DELAY_MIN; //Default page
        } else if (mPagePosition == MediaConstants.TabIndex.SOURCE) {
            timeDelay = INIT_VIEW_LOAD_DELAY_DEFAULT;
        } else if (mPagePosition == MediaConstants.TabIndex.BROWSE) {
            timeDelay = INIT_VIEW_LOAD_DELAY_DEFAULT * CONST_TWO;
        } else if (mPagePosition == MediaConstants.TabIndex.SETTINGS) {
            timeDelay = INIT_VIEW_LOAD_DELAY_DEFAULT * CONST_THREE;
        } else {
            timeDelay = INIT_VIEW_LOAD_DELAY_MIN;
        }
        TraceLog.exitLog();
        return timeDelay;
    }
}
