/**
 * @file        MediaNowPlayingFragment.java
 * @brief       This file contains the implementation of media now playing view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.PlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.FavoriteBarFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.IPlayingView;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.PlayingFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for MediaNowPlayingFragment class.
 *          This class contains the implementations for media now playing view
 */
public class MediaNowPlayingFragment extends MediaBaseFragment implements IPlayingView, IBasePager {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * variable to hold playback control fragment
     */
    PlaybackControlFragment mPlayControlFragment;
    /**
     * variable to hold playback control fragment
     */
    PlaybackControlAlexaFragment mPlayControlAlexaFragment;
    /**
     * variable to hold playback control inactive fragment
     */
    PlayControlInactiveFragment mPlayControlInactiveFragment;
    /**
     * Variable to hold metadata info of a media fragment
     */
    MetadataFragment mMetaDataFragment;
    /**
     * Variable to hold metadata info of a Aux playing fragment
     */
    AuxPlayingFragment mAuxPlayingFragment;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * variable to store object of IPlayingPresenter
     */
    private IPlayingPresenter mPlayingPresenter;

    /**
     * Variable to hold favorite sources
     */
    private LinearLayout mFavoriteBarContainer;

    /**
     * Variable to hold playing fragment root view to update theme.
     */
    private ConstraintLayout mTracksPopup;

    /**
     * Variable to hold MetaData
     */
    private LinearLayout mMetaDataContainer;

    /**
     * Variable to hold PlayBack
     */
    private LinearLayout mPlayBackContainer;

    /**
     * Holds value auth state value
     */
    private boolean mAuthState = false;

    /**
     * Variable to change the metadata height.
     */
    private Guideline mMetadataHeight;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to hold selecte value.
     */
    private boolean mIsFragmentSelected;

    /**
     * Variable to keep the object of track list fragment.
     */
    private TracksPopupFragment mTracksPopupFragment;

    /**
     * @brief Constructor of playing fragment
     */
    public MediaNowPlayingFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                PlayingFragment.class.getSimpleName());
        mPlayingPresenter = new PlayingPresenterImpl(this);
        initBaseFragment(mPlayingPresenter);
    }


    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater : object of LayoutInflater
     * @param container : object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View : view object
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_media_now_playing, container, false);
        mFavoriteBarContainer = view.findViewById(R.id.linear_layout_favorite_container);
        mMetaDataContainer = view.findViewById(R.id.linear_layout_metadata_container);
        mPlayBackContainer = view.findViewById(R.id.linear_layout_playback_control_container);
        mMetadataHeight = view.findViewById(R.id.gd_height_metadata);
        mContext = view.getContext();
        int favoriteVisibility = mPlayingPresenter.getFavoriteBarVisibility() ? View.VISIBLE : View.INVISIBLE;
        mFavoriteBarContainer.setVisibility(favoriteVisibility);
        mMetaDataContainer.setVisibility(View.VISIBLE);
        mPlayBackContainer.setVisibility(View.VISIBLE);
        if (MediaUtils.isTenPointOneL(mContext)
                || MediaUtils.isEightPointFour(mContext)) {
            mTracksPopup = view.findViewById(R.id.constraint_layout_track_list_container);
        }
        // Update playing view .
        updateView();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment Lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        mFavoriteBarContainer = null;
        mMetaDataContainer = null;
        mPlayBackContainer = null;
        TraceLog.log(Log.INFO, TAG, "onDestroyView");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_DESTROY);
    }

    /**
     * @brief Fragment Lifecycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        mFragmentLog.logOnPause();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            if (mMetaDataFragment != null) {
                mMetaDataFragment.updateTrackInfoBackground();
            } else {
                TraceLog.log(Log.INFO, TAG, "mMetaDataFragment is null");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen size other than 8.4 and 10.1");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "onPageSelected");
            mIsFragmentSelected = true;
            if (mMetaDataFragment != null) {
                mMetaDataFragment.onPageSelected();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onPageSelected Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_PAGE_SELECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "onPageUnSelected");
            mIsFragmentSelected = false;
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_UNSELECTED);
            if (mMetaDataFragment != null) {
                mMetaDataFragment.onPageUnSelected();
            }
        }
    }

    /**
     * @brief Method to notify source change
     * @param sourceStateInfo : Source state info
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                TraceLog.log(Log.INFO, TAG, "activeSourceType : " + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE,
                        activeSourceType);
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    hidePopupOnSourceChange();
                }
                if (MediaUtils.isMediaSource(activeSourceType)) {
                    loadMediaNowPlayingFragment(activeSourceType);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaNowPlayingFragment onNotifySourceStateChange sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify track change
     * @param trackInfo : metadata information
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            //updateMediaNowPlayingFragment();
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyTrackChange Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_NOTIFY_TRK_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify file error in current source.
     * @param errorType : file error type.
     */
    @Override
    public void onNotifyFileError(int errorType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Error Type" + errorType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_FILE_ERROR, errorType);
        //Fix for CACDF-62775
        if (isAdded()) {
            SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
            TraceLog.log(Log.INFO, TAG, "onNotifyFileError sourceStateInfo : " + sourceStateInfo);
            if ((errorType != Constants.ErrorStatus.NO_ERROR
                    && errorType != Constants.ErrorStatus.FILE_READING_ERROR)
                    && errorType != Constants.ErrorStatus.PRESS_PLAY_MESSAGE) {
                handlePlayControl();
            } else {
                if (isPlaybackReady(sourceStateInfo)) {
                    addActiveMediaPlaybackControl();
                } else {
                    handlePlayControl();
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyFileError : Fragment not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update playing view
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ADDED_UPDATE_VIEW);
            updateMediaNowPlayingFragment();
            loadFavoriteFragment();
        } else {
            TraceLog.log(Log.INFO, TAG, "PlayingFragment updateView is not updated");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_IS_NOT_ADDED_UPDATE_VIEW);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide favorites bar
     * @param showHideFavBar : Flag to show/hide favorites bar
     */
    public void showHideFavoritesBar(boolean showHideFavBar) {
        TraceLog.entryLog();
        if (isAdded() && mFavoriteBarContainer != null) {
            TraceLog.log(Log.INFO, TAG, "showHideFavBar :" + showHideFavBar);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_SHOW_HIDE_FAV_BAR, showHideFavBar);
            int visibility = View.INVISIBLE;
            if (showHideFavBar) {
                visibility = View.VISIBLE;
            }
            mFavoriteBarContainer.setVisibility(visibility);
        }
        TraceLog.exitLog();
    }

    @Override
    public void notifyCurrentPlayListChanged() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NTFY_CUR_PLAY_LIST_CHG,
                "notifyCurrentPlayListChanged");
        if (isIdevicePlaying()) {
            if (MediaUtils.isTenPointOneL(mContext) || MediaUtils.isEightPointFour(mContext)) {
                if (isVisibleTracksPopup()) {
                    setTracksPopup();
                } else {
                    TraceLog.log(Log.INFO, TAG, "notifyCurrentPlayListChanged TracksPopup invisible");
                }
            } else if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                if (mMetaDataFragment != null) {
                    mMetaDataFragment.updateTrackListView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "notifyCurrentPlayListChanged mMetaDataFragment is null");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "notifyCurrentPlayListChanged not handled");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Tracks Popup.
     */
    public void setTracksPopup() {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_SET_TRACK_POPUP,
                    "notifyCurrentPlayListChanged");
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mTracksPopupFragment = new TracksPopupFragment();
            fragmentTransaction.replace(R.id.relative_layout_track_list_container,
                    mTracksPopupFragment, TrackListFragment.class.getSimpleName()).commitAllowingStateLoss();
        } else {
            TraceLog.log(Log.INFO, TAG, "setTracksPopup Is added failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide Tracks Popup.
     * @param visibility : visibility.
     */
    public void showHideTracksPopup(int visibility) {
        TraceLog.entryLog();
        if (isAdded() && mTracksPopup != null) {
            if (visibility == View.VISIBLE) {
                if (mPlayingPresenter != null) {
                    mPlayingPresenter.setCurrentFragment(
                            MediaConstants.FragmentsTag.TRACK_LIST_POPUP_DIALOG_FRAGMENT);
                }
                setTracksPopup();
            } else if (visibility == View.GONE && mTracksPopupFragment != null
                    && mTracksPopupFragment.isAdded() && mPlayingPresenter != null) {
                mTracksPopupFragment.clearTracks();
                mLogUtility.info(MediaHmiLogIds.MEDIA_NOW_PLAYING_FRAG_SHOW_HIDE_TRACKS_CURRENT_FRAGMENT,
                        mPlayingPresenter.getCurrentFragment());
                if (mPlayingPresenter.getCurrentFragment()
                        == MediaConstants.FragmentsTag.TRACK_LIST_POPUP_DIALOG_FRAGMENT) {
                    mPlayingPresenter.setCurrentFragment(
                            MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "showHideTracksPopup not processed");
            }
            mTracksPopup.setVisibility(visibility);
        } else {
            TraceLog.log(Log.INFO, TAG, "Tracks Popup not initialised");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the visibility of the tracks popup.
     * @return boolean : true or false.
     */
    public boolean isVisibleTracksPopup() {
        boolean visibility = false;
        TraceLog.entryLog();
        if (isAdded() && mTracksPopup != null) {
            visibility = (mTracksPopup.getVisibility() == View.VISIBLE);
        } else {
            TraceLog.log(Log.INFO, TAG, "Tracks Popup not visible");
        }
        if (mIsFragmentSelected && !visibility) {
            if (mPlayingPresenter != null) {
                mPlayingPresenter.setCurrentFragment(
                        MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
            }
        }
        TraceLog.log(Log.INFO, TAG, "Tracks Popup visibility : " + visibility
                + "PageSelected Value : " + mIsFragmentSelected);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_IS_TRK_POP_VSBL,
                "isVisibleTracksPopup" + visibility);
        TraceLog.exitLog();
        return visibility;
    }

    /**
     * @brief Method to set the background of the tracks info.
     * @param isVisibleInfo : boolean true/false.
     * @param isVisibleTrack : boolean true/false.
     */
    public void showHideTracksInfo(boolean isVisibleInfo, boolean isVisibleTrack) {
        TraceLog.entryLog();
        if (isAdded() && mMetaDataFragment != null && mMetaDataFragment.isAdded()) {
            mMetaDataFragment.showHideTracksInfo(isVisibleInfo, isVisibleTrack);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the metadata container height.
     * @param heightPercent : Height percentage of the meta data layout.
     */
    public void updateMetadataHeight(float heightPercent) {
        if (isAdded() && mMetadataHeight != null) {
            ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) mMetadataHeight.getLayoutParams();
            params.guidePercent = heightPercent;
            mMetadataHeight.post(() -> mMetadataHeight.setLayoutParams(params));
        }
    }

    /**
     * @brief Method to update preset container visibility.
     * @param visibility : visibility of preset container.
     */
    public void updatePlayControlContainer(int visibility) {
        TraceLog.entryLog();
        if (isAdded() && mPlayBackContainer != null) {
            mPlayBackContainer.setVisibility(visibility);
        } else {
            TraceLog.log(Log.INFO, TAG, "mPlayBackContainer not initialized");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update track icon color.
     */
    public void updateTrackIconColor() {
        TraceLog.entryLog();
        if (isAdded() && mMetaDataFragment != null) {
            mMetaDataFragment.showHideTracksInfo(false, true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update browse tab state
     * @param isEnable : enable/disable
     */
    public void updateBrowseTab(boolean isEnable) {
        TraceLog.entryLog();
        if (isAdded() && getActivity() != null) {
            MediaFragment mediaFragment = (MediaFragment) getActivity()
                    .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
            if (mediaFragment != null) {
                mediaFragment.updateBrowseTab(isEnable);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Parent fragment NULL");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to load MediaNowPlayingFragment based on the current source type
     * @param sourceType : source type
     */
    private void loadMediaNowPlayingFragment(int sourceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_PLAYING_FRAGMENT, sourceType);
        updateBrowseTabVisibility(mPlayingPresenter.getIndexingStatus());
        switch (sourceType) {
            case Constants.SourceType.BTA:
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
            case Constants.SourceType.AUX:
            case Constants.SourceType.CP_PROJECTION:
            case Constants.SourceType.AA_PROJECTION:
            case Constants.SourceType.CL_PROJECTION:
            case Constants.SourceType.ALEXA:
                loadMetadataFragment();
                loadPlayControlFragment();
                break;
            default:
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_SRC_NOT_HANDLED, sourceType);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update the playing fragment view
     */
    private void updateMediaNowPlayingFragment() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLAYING_FRAGMENT);
        SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "currentSource " + currentSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLYING_FRAG_CRNT_SRC, currentSource);
            loadMediaNowPlayingFragment(currentSource);
        } else {
            TraceLog.log(Log.INFO, TAG, "updateMediaNowPlayingFragment currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment updateMediaNowPlayingFragment sourceState");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to load FavoriteFragment
     */
    private void loadFavoriteFragment() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_FAV_FRAGMENT);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.linear_layout_favorite_container,
                new FavoriteBarFragment()).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connect
     * @param deviceConnectInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_DEVICE_CONNECTION);
        if (isAdded()) {
            SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
            if (sourceState != null && deviceConnectInfo != null) {
                int currentSource = sourceState.getSourceType();
                int connectedDevice = deviceConnectInfo.getSourceType();

                TraceLog.log(Log.INFO, TAG, "connectedDevice : " + connectedDevice);
                TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_DEV_CONN_AND_CRNT_SRC,
                        new Integer[]{connectedDevice, currentSource});
                if (connectedDevice == currentSource) {
                    updateView();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onNotifyDeviceConnection sourceState");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyDeviceConnection Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_NOTIFY_DEV_CONN);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to enable/gray out browse tab
     * @param indexingStatus :indexing status
     */
    private void updateBrowseTabVisibility(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_BROWSE_TAB_VISIBILITY);
        // Logic for enabling BROWSE tab based on selected source
        SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
        updateBrowseTab(isEnableBrowse(sourceStateInfo, indexingStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide info/tracks popup on source change.
     */
    private void hidePopupOnSourceChange() {
        TraceLog.entryLog();
        if (MediaPopupManager.getInstance().isPopupVisible(MediaConstants.MediaPopupId.INFO_POPUP)) {
            TraceLog.log(Log.INFO, TAG, "Hiding info popup on Source change...!!!!!");
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.INFO_POPUP);
        }
        if (isVisibleTracksPopup()) {
            TraceLog.log(Log.INFO, TAG, "Hiding tracks popup on Source change...!!!!!");
            showHideTracksPopup(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the browse tab active status
     * @param sourceState : Current source state
     * @param indexingStatus : Media indexing status
     * @return boolean : browse tab active status
     */
    private boolean isEnableBrowse(SourceStateInfo sourceState, MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        boolean status = false;
        if (sourceState != null) {
            int sourceType = sourceState.getSourceType();
            if (sourceType == Constants.SourceType.AUX || sourceType == Constants.SourceType.ALEXA) {
                status = false;
            } else {
                status = isPlaybackReady(sourceState);
                if (status && MediaUtils.isMediaSource(sourceType) && indexingStatus != null) {
                    int indexingProgress = indexingStatus.getIndexingProgress();
                    TraceLog.log(TAG, "sourceState = [" + sourceState + "], indexingStatus = ["
                            + indexingStatus.getIndexingProgress() + "]");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_IS_ENABLE,
                            "indexingProgress: " + indexingProgress);
                    status = MediaUtils.getScanStatus(indexingProgress);
                } else if (mPlayingPresenter.isProjection(sourceState.getSourceType())) {
                    status = false;
                } else {
                    TraceLog.log(Log.INFO, TAG, "isEnableBrowse default status");
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "isEnableBrowse sourceState is null");
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_IS_ENABLE,
                "isEnableBrowse: " + status);
        TraceLog.log(TAG, "isEnableBrowse [" + status + "]");
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to update the play control fragment
     */
    private void loadPlayControlFragment() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_PLAY_CONTROL_FRAGMENT);
        SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
        if (sourceStateInfo != null) {
            int fileError = mPlayingPresenter.getErrorStatus();
            int currentSource = sourceStateInfo.getSourceType();
            if ((currentSource == Constants.SourceType.USB1
                    || currentSource == Constants.SourceType.USB2)
                    && mPlayingPresenter.getConnectedDeviceType(currentSource)
                    == Constants.DeviceType.MSC
                    && fileError == Constants.ErrorStatus.FILE_ERROR) {
                handlePlayControl();
            } else if (currentSource == Constants.SourceType.ALEXA
                    && isPlaybackReady(sourceStateInfo)) {
                addAlexaMediaPlaybackControl();
            } else if (isPlaybackReady(sourceStateInfo)
                    && currentSource != Constants.SourceType.AUX) {
                addActiveMediaPlaybackControl();
            } else {
                handlePlayControl();
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment loadPlayControlFragment sourceStateInfo");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to remove the play control fragment
     */
    private void removePlayControlFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_playback_control_container);
        if (mPlayControlInactiveFragment != null) {
            fragmentManager.beginTransaction()
                    .remove(mPlayControlInactiveFragment).commitNowAllowingStateLoss();
        } else {
            if (fragment instanceof PlayControlInactiveFragment) {
                mPlayControlInactiveFragment = (PlayControlInactiveFragment) fragment;
                fragmentManager.beginTransaction()
                        .remove(mPlayControlInactiveFragment).commitNowAllowingStateLoss();
            } else {
                TraceLog.log(Log.INFO, TAG, "PlayInactiveControl fragment not removed");
            }
        }
        if (mPlayControlFragment != null) {
            fragmentManager.beginTransaction().remove(mPlayControlFragment).commitNowAllowingStateLoss();
        } else {
            if (fragment instanceof PlaybackControlFragment) {
                mPlayControlFragment = (PlaybackControlFragment) fragment;
                fragmentManager.beginTransaction()
                        .remove(mPlayControlFragment).commitNowAllowingStateLoss();
            } else {
                TraceLog.log(Log.INFO, TAG, "PlayControl fragment not removed");
            }
        }
        if (mPlayControlAlexaFragment != null) {
            fragmentManager.beginTransaction().remove(mPlayControlAlexaFragment).commitNowAllowingStateLoss();
        } else {
            if (fragment instanceof PlaybackControlAlexaFragment) {
                mPlayControlAlexaFragment = (PlaybackControlAlexaFragment) fragment;
                fragmentManager.beginTransaction()
                        .remove(mPlayControlAlexaFragment).commitNowAllowingStateLoss();
            } else {
                TraceLog.log(Log.INFO, TAG, "PlayControl fragment not removed");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add active Playback Control view.
     */
    private void addActiveMediaPlaybackControl() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_playback_control_container);
        if (fragment instanceof PlaybackControlFragment) {
            mPlayControlFragment = (PlaybackControlFragment) fragment;
            return;
        } else {
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mPlayControlFragment = new PlaybackControlFragment();
            fragmentTransaction.replace(R.id.linear_layout_playback_control_container,
                    mPlayControlFragment).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Alexa Playback Control view.
     */
    private void addAlexaMediaPlaybackControl() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_NOW_PLAYING_ADD_ALEXA_PLAY_CONTROLS);
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_playback_control_container);
        if (fragment instanceof PlaybackControlAlexaFragment) {
            mPlayControlAlexaFragment = (PlaybackControlAlexaFragment) fragment;
            return;
        } else {
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mPlayControlAlexaFragment = new PlaybackControlAlexaFragment();
            fragmentTransaction.replace(R.id.linear_layout_playback_control_container,
                    mPlayControlAlexaFragment).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Inactive Playback Control view.
     */
    private void addInactiveMediaPlaybackControl() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_playback_control_container);
        if (fragment instanceof PlayControlInactiveFragment) {
            mPlayControlInactiveFragment = (PlayControlInactiveFragment) fragment;
            return;
        } else {
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mPlayControlInactiveFragment = new PlayControlInactiveFragment();
            fragmentTransaction.replace(R.id.linear_layout_playback_control_container,
                    mPlayControlInactiveFragment).commitNowAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the status message or metadata
     */
    private void loadMetadataFragment() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_METADATA_FRAGMENT);
        SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
        if (sourceStateInfo != null) {
            int currentSource = sourceStateInfo.getSourceType();
            if (isPlaybackReady(sourceStateInfo)) {
                if ((MediaUtils.isTenPointOneL(mContext)
                        || MediaUtils.isEightPointFour(mContext))
                        && currentSource == Constants.SourceType.AUX) {
                    removePlayControlFragment();
                    addAuxPlayingMetadata();
                } else {
                    addMediaMetadata();
                    if (currentSource == Constants.SourceType.AUX) {
                        addInactiveMediaPlaybackControl();
                    }
                }
            } else {
                addMediaStatusMessage();
                if (MediaUtils.isTenPointOneL(mContext)
                        || MediaUtils.isEightPointFour(mContext)
                        || currentSource == Constants.SourceType.ALEXA) {
                    removePlayControlFragment();
                }
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to add media metadata view.r
     */
    private void addMediaMetadata() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mMetaDataFragment = new MetadataFragment();
        fragmentTransaction.replace(R.id.linear_layout_metadata_container, mMetaDataFragment,
                MetadataFragment.class.getSimpleName())
                .commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add aux playing metadata view.
     */
    private void addAuxPlayingMetadata() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mAuxPlayingFragment = new AuxPlayingFragment();
        fragmentTransaction.replace(R.id.linear_layout_metadata_container, mAuxPlayingFragment,
                AuxPlayingFragment.class.getSimpleName()).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Media StatusMessage view.
     */
    private void addMediaStatusMessage() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.linear_layout_metadata_container,
                new StatusMessageFragment()).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify auth state change.
     * @param authState : authState info.
     */
    @Override
    public void onNotifyAuthStateChange(boolean authState) {
        TraceLog.entryLog();
        mAuthState = authState;
        TraceLog.log(Log.INFO, TAG, "notifyAuthStateChange " + authState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_NOW_PLAYING_AUTH_STATE_CHANGE, authState);
        SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
        if (sourceState != null) {
            if (isAdded() && mPlayingPresenter != null) {
                int sourceType = sourceState.getSourceType();
                if (sourceType == Constants.SourceType.ALEXA) {
                    loadMediaNowPlayingFragment(sourceType);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "onNotifyAuthStateChange isAdded is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onNotifyAuthStateChange sourceState");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the playback ready status
     * @return boolean : playback ready status
     */
    private boolean isPlaybackReady(SourceStateInfo sourceState) {
        TraceLog.entryLog();
        boolean status = false;
        if (sourceState != null) {
            int currentSourceStatus = sourceState.getSourceStatus();
            TraceLog.log(Log.INFO, TAG, "currentSourceStatus: " + currentSourceStatus);

            int sourceType = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "sourceType: " + sourceType);

            int connStatus = mPlayingPresenter.getConnectionStatus(sourceType);
            TraceLog.log(Log.INFO, TAG, "connStatus: " + connStatus);

            if (sourceType == Constants.SourceType.ALEXA) {
                status = mPlayingPresenter.isAlexaLinked();
            } else {
                status = MediaUtils.getPlaybackStatus(connStatus, currentSourceStatus, sourceType);
                TraceLog.log(Log.INFO, TAG, "Current source is ready: " + status);

                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ISPLAYBACK_READY,
                        new Integer[]{currentSourceStatus, sourceType, connStatus});
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "isPlaybackReady currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment isPlaybackReady sourceState");
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, TAG, " isPlaybackReady: " + status);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ISPLAYBACK_READY_STATUS, status);
        return status;
    }

    /**
     * @brief Method to show or hide PlaybackControl Fragment when info popup is loading.
     * @param isVisible visibility of play back control container.
     */
    public void showHidePlayControls(boolean isVisible) {
        TraceLog.entryLog();
        if (isAdded() && mPlayBackContainer != null) {
            if (isVisible) {
                mPlayBackContainer.setVisibility(View.GONE);
            } else {
                mPlayBackContainer.setVisibility(View.VISIBLE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether touch area within info popup.
     * @param event :Instance of MotionEvent.
     */
    public void handleInfoPopupTouchArea(MotionEvent event) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mMetaDataFragment != null && mMetaDataFragment.isAdded()) {
                int x = (int) event.getRawX();
                int y = (int) event.getRawY();
                if (!mMetaDataFragment.isOnInfoButtonTouch(x, y) && !mMetaDataFragment.isOnTrackButtonTouch(x, y)) {
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.INFO_POPUP);
                    handleInfoPopupBackground(false);
                    TraceLog.log(Log.INFO, TAG, "Hiding Info Popup...!!!");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "mMetaDataFragment is not attached");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether touch area within tracks popup.
     * @param event :Instance of MotionEvent.
     */
    public void handleTracksPopupTouchArea(MotionEvent event) {
        TraceLog.entryLog();
        if (isAdded()) {
            Rect viewRect = new Rect();
            if (mMetaDataFragment != null && mTracksPopup != null && mMetaDataFragment.isAdded()) {
                mTracksPopup.getGlobalVisibleRect(viewRect);
                int x = (int) event.getRawX();
                int y = (int) event.getRawY();
                if (!viewRect.contains(x, y)
                        && !mMetaDataFragment.isOnTrackButtonTouch(x, y)
                        && !mMetaDataFragment.isOnInfoButtonTouch(x, y)) {
                    mMetaDataFragment.showHideTracksInfo(MediaConstants.CONST_FALSE, MediaConstants.CONST_TRUE);
                    TraceLog.log(Log.INFO, TAG, "Hiding Tracks Popup...!!!");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "mTracksPopup is null or mMetaDataFragment is not attached");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "handleTracksPopupTouchArea Fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Play control fragment.
     */
    public void handlePlayControl() {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (currentSource != Constants.SourceType.ALEXA) {
                if (MediaUtils.isTenPointOneL(mContext)
                        || MediaUtils.isEightPointFour(mContext)) {
                    removePlayControlFragment();
                } else {
                    addInactiveMediaPlaybackControl();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the background of info layout.
     * @param isVisibleInfo : boolean true/false.
     */
    public void handleInfoPopupBackground(boolean isVisibleInfo) {
        TraceLog.entryLog();
        if (isAdded() && mMetaDataFragment != null && mMetaDataFragment.isAdded()) {
            mMetaDataFragment.handleInfoPopupBackground(isVisibleInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check device is idevice
     * @return : idevice playing status
     */
    private boolean isIdevicePlaying() {
        TraceLog.entryLog();
        boolean status = false;
        SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
        if (sourceStateInfo != null) {
            int sourceType = sourceStateInfo.getSourceType();
            int deviceType = mPlayingPresenter.getConnectedDeviceType(sourceType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_IS_DEVICE,
                    "isIdevicePlaying Device: " + deviceType);
            if (deviceType == Constants.DeviceType.IPOD
                    || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                    || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP) {
                status = true;
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "isIdevicePlaying sourceStateInfo is null");
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_IS_DEVICE,
                "isIdevicePlaying status: " + status);
        TraceLog.exitLog();
        return status;
    }
}