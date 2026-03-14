/**
 * @file        DabMetadataAndPlaybackControlFragment.java
 * @brief       This file contains the implementation of playing Dab fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlayingView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This file contains the implementation of playing Dab fragment.
 *        DabMetadataAndPlaybackControlFragment is used for loading playback control and metadata fragments.
 */

public class DabMetadataAndPlaybackControlFragment extends MediaBaseFragment implements IRadioPlayingView {

    /**
     * Instance of IBasePager interface.
     */
    private IDabInfoPopup mDabInfoPopup;

    /**
     * Variable to store the object of DabMetadataFragment.
     */
    private DabMetadataFragment mDabMetadataFragment;

    /**
     * @brief Constructor of DabMetadataAndPlaybackControlFragment.
     */
    public DabMetadataAndPlaybackControlFragment() {
        IRadioPlayingPresenter playingPresenter = new RadioPlayingPresenterImpl(this);
        initBaseFragment(playingPresenter);
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater           : Object of LayoutInflater.
     * @param  container          : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View               : Return view.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_dab_playing, container, false);
        new Handler().post(new Runnable() {
            public void run() {
                if (isVisible()) {
                    addMetadataFragment();
                }
            }
        });
        addPlaybackControlFragment();
        return view;
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
    }


    /**
     * @brief Function used to add Metadata Fragment to the playing Dab view.
     */
    private void addMetadataFragment() {
        TraceLog.entryLog();
        mDabMetadataFragment = new DabMetadataFragment();
        mDabMetadataFragment.setContext(mDabInfoPopup);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_metadata_fragment_container,
                mDabMetadataFragment).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Playback Control Fragment to the playing Dab View.
     */
    private void addPlaybackControlFragment() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_playback_control_fragment_container,
                new DabPlaybackControlFragment()).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set context of IBasePager Interface
     */
    public void setContext(IDabInfoPopup iDabInfoPopup) {
        mDabInfoPopup = iDabInfoPopup;
    }

    /**
     * @brief Method is used when the page is selected to update Album art.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        if (mDabMetadataFragment != null) {
            mDabMetadataFragment.pageSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used when the page is unselected to update Album art with null.
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (mDabMetadataFragment != null) {
            mDabMetadataFragment.pageUnselected();
        }
        if (getActivity() != null) {
            ((MediaMainActivity) getActivity()).updateAlbumArtWithDelay(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to set album art when closed
     * @param albumArt  : Album art image.
     */
    public void setAlbumArt(Bitmap albumArt) {
        TraceLog.entryLog();
        if (mDabMetadataFragment != null) {
            mDabMetadataFragment.setAlbumArt(albumArt);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to set background of info button
     */
    public void setbackgroundIcon() {
        TraceLog.entryLog();
        if (mDabMetadataFragment != null) {
            mDabMetadataFragment.setbackgroundIcon();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to set visibility of  album art in background.
     * @param showHide : visibility of album art in background.
     */
    public void setAlbumArtBgVisibility(boolean showHide) {
        TraceLog.entryLog();
        if (mDabMetadataFragment != null) {
            mDabMetadataFragment.setAlbumArtBgVisibility(showHide);
        }
        TraceLog.exitLog();
    }
}
