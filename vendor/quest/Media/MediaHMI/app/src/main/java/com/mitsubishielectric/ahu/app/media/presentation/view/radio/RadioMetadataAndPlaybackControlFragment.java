/**
 * @file        RadioMetadataAndPlaybackControlFragment.java
 * @brief       This file contains the implementation of playing radio fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This file contains the implementation of playing Radio Am/Fm fragment.
 *        RadioMetadataAndPlaybackControlFragment is used for loading playback control and metadata fragments.
 */
public class RadioMetadataAndPlaybackControlFragment extends MediaBaseFragment implements IRadioPlayingView {

    /**
     * variable to hold object of RadioPlaybackControlFragment
     */
    RadioPlaybackControlFragment mRadioPlaybackControlFragment;

    /**
     * Bitmap to store album art of current song
     */
    @Nullable
    private Bitmap mBitmapBackground;
    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store inflated view constant.
     */
    private View mInflatedView;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * @brief Constructor of RadioMetadataAndPlaybackControlFragment.
     */
    public RadioMetadataAndPlaybackControlFragment() {
        //  Required empty public constructor
        IRadioPlayingPresenter playingPresenter =
                new RadioPlayingPresenterImpl(this);
        initBaseFragment(playingPresenter);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioMetadataAndPlaybackControlFragment.class.getSimpleName());
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : object of LayoutInflater.
     * @param  container : object of ViewGroup.
     * @param  savedInstanceState : object of Bundle.
     * @return View : return view.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_radio_playing, container, false);
        mContext = mInflatedView.getContext();

        new Handler().post(new Runnable() {
            public void run() {
                if (isVisible()) {
                    addMetadataFragment();
                }
            }
        });
        addPlaybackControlFragment();
        return mInflatedView;
    }

    /**
     * @brief Fragment life cycle method onViewCreated.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        if (mBitmapBackground != null) {
            mBitmapBackground.recycle();
        }
    }

    /**
     * @brief Fragment Lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        TraceLog.log(Log.INFO, TAG, "onDestroyView");
        mInflatedView = null;
        mContext = null;
        mRadioPlaybackControlFragment = null;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
    }

    /**
     * @brief This method will be invoked when a page is selected.
     * @param position : Position of the selected page.
     */
    public void onPageSelected(int position) {
        TraceLog.entryLog();
        if (mRadioPlaybackControlFragment != null) {
            mRadioPlaybackControlFragment. onPageSelected(position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be called when a page in the view pager start swiping.
     */
    public void onPageSwipeInitiated() {
        TraceLog.entryLog();
        if (mRadioPlaybackControlFragment != null) {
            mRadioPlaybackControlFragment.onPageSwipeInitiated();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method is used when the page is unselected to update background image with null.
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (mRadioPlaybackControlFragment != null) {
            mRadioPlaybackControlFragment. onPageUnSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Metadata Fragment to the playing Radio Am/Fm view.
     */
    private void addMetadataFragment() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_metadata_fragment_container,
                new RadioMetadataFragment()).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Playback Control Fragment to the playing Radio Am Fm View.
     */
    private void addPlaybackControlFragment() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mRadioPlaybackControlFragment = new RadioPlaybackControlFragment();
        fragmentTransaction.replace(R.id.frame_layout_playback_control_container,
                mRadioPlaybackControlFragment).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss direct tune fragment if added.
     */
    public void dismissDirectTune() {
        TraceLog.entryLog();
        if (mRadioPlaybackControlFragment != null) {
            mRadioPlaybackControlFragment.dismissDirectTune();
        }
        TraceLog.exitLog();
    }
}
