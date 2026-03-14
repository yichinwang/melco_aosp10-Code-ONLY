/**
 * @file        DabNowPlayingFragment.java
 * @brief       This file contains the implementation of dab now playing view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabUtilities;
import com.mitsubishielectric.ahu.app.media.common.utilities.IDispatchTouchEventListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.PlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.FavoriteBarFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.IPlayingView;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.PlayingFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.MixedPresetFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   Implementation for DabNowPlayingFragment class.
 *          This class contains the implementations for dab now playing view
 */
public class DabNowPlayingFragment extends MediaBaseFragment implements IPlayingView, IBasePager,
        IDabInfoPopup, IDispatchTouchEventListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * String to store the trace tag string.
     */
    private static final String LOG_CONSTANT_FRAGMENT_NOT_ATTACHED = "Fragment is not attached";

    /**
     * String to store the trace tag string.
     */
    private static final String LOG_CONSTANT_ACTIVE_SOURCE_TYPE = "activeSourceType : ";

    /**
     * String to store the trace tag string.
     */
    private static final String LOG_CONSTANT_CURRENT_SOURCE_STATUS_IS_NULL = "currentSourceStatus is null";

    /**
     * variable to hold mixed preset fragment
     */
    MixedPresetFragment mMixedPresetFragment;

    /**
     * variable to hold object of DabMetadataAndPlaybackControlFragment
     */
    DabMetadataAndPlaybackControlFragment mDabMetadataAndPlaybackControlFragment;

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
    private RelativeLayout mPlayingFragemtRootView;

    /**
     * Variable to hold preset items
     */
    private FrameLayout mPresetContainer;

    /**
     * Variable to hold dab presets ,favourites,playback control,metadata
     */
    private RelativeLayout mDabContainer;

    /**
     * Variable to hold the reference of metadata container.
     */
    private View mMetaDataContainer;

    /**
     * Instance of DabEpgListFragment.
     */
    private DabEpgListFragment mDabEpgListFragment;

    /**
     * Variable to store EPG list visibility status
     */
    private boolean mIsEpgListShown = MediaConstants.CONST_FALSE;

    /**
     * Variable to hold dab info popup
     */
    private FrameLayout mInfoPopup;

    /**
     * Variable to hold EPG list container layout
     */
    private FrameLayout mEpgContainer;

    /**
     * Variable to store page selected status.
     */
    private boolean mIsPageSelected;

    /**
     * Variable to store info button press status.
     */
    private int mInfoPressStatus = MediaConstants.DAB_INFO_PRESS_FLAG;

    /**
     * MetaInfo Instance
     */
    private MetaInfo mMetaDataInfo;

    /**
     * Variable to store DabLinkingStatus.
     */
    private Boolean mDabLinkingStatus;

    /**
     * Variable to store Fm,LinkingStatus.
     */
    private Boolean mFmLinkingStatus;

    /**
     * Dl text status when antenna is disconnected.
     */
    private String mDlTextStatus;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store previous source state info.
     */
    private int mPreviousSource = MediaConstants.ITEM_INVALID;

    /**
     * Variable to store Dab Info fragment.
     */
    private DabInfoPopupFragment mDabInfoPopupFragment;

    /**
     * Instance of IBasePager interface.
     */
    private IDabInfoPopup mDabInfoPopup;

    /**
     * Variable to hold info button
     */
    private LinearLayout mInfoContainer;

    /**
     * @brief Constructor of dab playing fragment
     */
    public DabNowPlayingFragment() {
        mPlayingPresenter = new PlayingPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                PlayingFragment.class.getSimpleName());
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
        View view = inflater.inflate(R.layout.fragment_dab_now_playing, container, false);
        mDabContainer = view.findViewById(R.id.relative_layout_dab_playing_container);
        mFavoriteBarContainer = view.findViewById(R.id.linear_layout_favorite_container);
        mPlayingFragemtRootView = view.findViewById(R.id.relative_layout_media_info_container);
        mInfoPopup = view.findViewById(R.id.frame_layout_dab_info_popup_container);
        mPresetContainer = view.findViewById(R.id.frame_layout_presets_container);
        mMetaDataContainer = view.findViewById(R.id.linear_layout_metadata_container);
        mEpgContainer = view.findViewById(R.id.frame_layout_dab_epg_list_container);
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            mInfoContainer = view.findViewById(R.id.linear_layout_info_container);
        }
        mContext = view.getContext();
        mInfoPopup.setVisibility(View.GONE);
        mEpgContainer.setVisibility(View.GONE);
        mDabContainer.setVisibility(View.VISIBLE);
        int favoriteVisibility = mPlayingPresenter.getFavoriteBarVisibility() ? View.VISIBLE : View.INVISIBLE;
        mFavoriteBarContainer.setVisibility(favoriteVisibility);
        Activity activity = getActivity();
        if (activity != null) {
            if (activity instanceof MediaMainActivity) {
                MediaMainActivity mainActivity = (MediaMainActivity) activity;
                mainActivity.registerTouchDispatchListener(this);
            }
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
        TraceLog.entryLog();
        mFragmentLog.logOnDestroyView();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_DESTROY);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        closeEpgListFragment();
        super.onPause();
        mFragmentLog.logOnPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        mFragmentLog.logOnDestroy();
        Activity activity = getActivity();
        if (activity != null) {
            if (activity instanceof MediaMainActivity) {
                MediaMainActivity mainActivity = (MediaMainActivity) activity;
                mainActivity.unregisterTouchDispatchListener(this);
            }
        }
        TraceLog.exitLog();
    }

    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be called when a page in the view pager start swiping.
     */
    @Override
    public void onPageSwipeInitiated() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        mIsPageSelected = true;
        if (isAdded()) {
            if (mDabMetadataAndPlaybackControlFragment != null) {
                mDabMetadataAndPlaybackControlFragment.onPageSelected();
            }
            if (mMixedPresetFragment != null) {
                mMixedPresetFragment.onPageSelected();
            }
            if (DabUtilities.isEpgListShown() && getActivity() != null) {
                MediaFragment mediaFragment = (MediaFragment) getActivity()
                        .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
                mediaFragment.showHideMediaTab(MediaConstants.CONST_FALSE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_FRAGMENT_NOT_ATTACHED);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_PAGE_SELECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a page is selected.
     * @param position : Position of the selected page.
     */
    public void onPageSelected(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_SELECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        mIsPageSelected = false;
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_UNSELECTED);
            if (mDabMetadataAndPlaybackControlFragment != null) {
                mDabMetadataAndPlaybackControlFragment.onPageUnSelected();
            }
        }
    }

    /**
     * @brief method called when Info button is  pressed
     */
    @Override
    public void onInfoClicked() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.DAB_INFO_POPUP_OPEN_STATUS,
                DabInfoPopupFragment.isInfoPopupShown());
        if (DabInfoPopupFragment.isInfoPopupShown()) {
            mDabContainer.setVisibility(View.VISIBLE);
            if (MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                mFavoriteBarContainer.setVisibility(View.VISIBLE);
                mMetaDataContainer.setVisibility(View.VISIBLE);
                mPresetContainer.setVisibility(View.VISIBLE);
            } else {
                mFavoriteBarContainer.setVisibility(View.INVISIBLE);
                mMetaDataContainer.setVisibility(View.INVISIBLE);
                mPresetContainer.setVisibility(View.INVISIBLE);
            }
            mInfoPopup.setVisibility(View.VISIBLE);
            mDabInfoPopupFragment = new DabInfoPopupFragment();
            mDabInfoPopupFragment.setContext(this);
            Bundle bundle = new Bundle();
            bundle.putParcelable(MediaStringConstants.DAB_META_INFO_BUNDLE_KEY, mMetaDataInfo);
            bundle.putBoolean(RadioConstants.DAB_LINKING_VALUE, mDabLinkingStatus);
            bundle.putBoolean(RadioConstants.FM_LINKING_VALUE, mFmLinkingStatus);
            bundle.putString(MediaConstants.DB_DL_TXT_STATUS, mDlTextStatus);
            mDabInfoPopupFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_dab_info_popup_container, mDabInfoPopupFragment)
                    .commitAllowingStateLoss();
        } else {
            mInfoPopup.setVisibility(View.GONE);
            mMetaDataContainer.setVisibility(View.VISIBLE);
            mDabContainer.setVisibility(View.VISIBLE);
            mPresetContainer.setVisibility(View.VISIBLE);
            mFavoriteBarContainer.setVisibility(View.VISIBLE);
        }
        setbackgroundIcon();
        TraceLog.exitLog();
    }

    @Override
    public void setAlbumArtBitmap(Bitmap albumArt) {
        TraceLog.entryLog();
        if (mDabMetadataAndPlaybackControlFragment != null) {
            TraceLog.log(Log.INFO, TAG, "setAlbumArtBitmap");
            mDabMetadataAndPlaybackControlFragment.setAlbumArt(albumArt);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function will be invoked when the another fragment is selected
     *        in the Multi Page view
     * @param dabLinkingStatus : Store dab linking active status.
     * @param fmLinkingStatus  : Store fm linking active status.
     * @param dlTextStatus     : Store dl text status.
     */
    @Override
    public void setMetaDataInfo(MetaInfo metaDataInfo, Boolean dabLinkingStatus,
                                boolean fmLinkingStatus, String dlTextStatus) {
        TraceLog.entryLog();
        mMetaDataInfo = metaDataInfo;
        mDabLinkingStatus = dabLinkingStatus;
        mFmLinkingStatus = fmLinkingStatus;
        mDlTextStatus = dlTextStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Tab state change notification.
     * @param status : status of tab state enabled/disabled.
     */
    @Override
    public void onTabStateChanged(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_TAB_STATE_CHANGED, status);
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "onTabStateChanged : status : " + status);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_TABSTATE_CHANGE, status);
            if (status) {
                mPlayingFragemtRootView.setVisibility(View.VISIBLE);
            } else {
                mPlayingFragemtRootView.setVisibility(View.GONE);
                //Switch tab to now playing if browse page is visible and tab status is disabled
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_SWITCH_TO_SOURCE_TAB, mIsPageSelected);
                if (mIsPageSelected && getActivity() != null) {
                    MediaFragment mediaFragment = (MediaFragment) (getActivity())
                            .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
                    mediaFragment.switchTab(MediaConstants.TabIndex.SOURCE);
                }
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_TAB_STATE_CHANGED);
        }
        TraceLog.exitLog();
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
                TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ACTIVE_SOURCE_TYPE + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE,
                        activeSourceType);
                closeInfoPopupOnSourceChange(activeSourceType);

            } else {
                TraceLog.log(Log.INFO, TAG, "currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onNotifySourceStateChange sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_FRAGMENT_NOT_ATTACHED);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @param sourceStateInfo : Object of SourceStateInfo class
     * @brief Method for notify source change from radio service
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (DabInfoPopupFragment.isInfoPopupShown()) {
            // Clearing the DAB info popup
            DabInfoPopupFragment.setsInfoPopupShown(false);
            onInfoClicked();
        }
        if (isAdded()) {
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ACTIVE_SOURCE_TYPE + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE,
                        activeSourceType);
                if (!MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_PLAYING_FRAGMENT, activeSourceType);
                    loadDabNowPlayingFragment(activeSourceType);
                    mPreviousSource = sourceStateInfo.getSourceType();
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onWaveBandChanged sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_FRAGMENT_NOT_ATTACHED);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_WAVE_BAND_CHNGD);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     * @param presetKey : Preset key of the selected preset.
     * @param band : Band of the selected preset.
    */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        TraceLog.entryLog();
        if (stationIdInfo != null && SiriusxmConstants.BandType.BAND_SIRIUS != band) {
            TraceLog.log(Log.INFO, TAG, "Index : " + index);
            mLogUtility.info(MediaHmiLogIds.RADIO_HMI_PLAYING_FRAG_PRESET_TUNED_INDEX, index);
            SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
            if (sourceState != null) {
                int currentSource = sourceState.getSourceType();
                if (stationIdInfo.getBand() != RadioConstants.INVALID_VALUE) {
                    if (currentSource != stationIdInfo.getBand()) {
                        mPlayingPresenter.switchSource(stationIdInfo.getBand());
                    }
                    mPlayingPresenter.requestRadioMuteState();
                    int result = mPlayingPresenter.tunePreset(index, stationIdInfo);
                    if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                        mPlayingPresenter.setHighlightedIndex(index);
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the screen from Sirius to Radio when tune is completed.
     * @param stationInfo  : Object of StationInfo.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_TUNE_COMPLETE_SERVICE_LINK_ENTRY);
        if (isAdded()) {
            if (stationInfo != null) {
                int activeSourceType = stationInfo.getBandMode();
                TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ACTIVE_SOURCE_TYPE + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE,
                        activeSourceType);
                mLogUtility.info(DabHmiLogIds.DAB_TUNE_COMPLETE_SERVICE_LINK_STATUS,
                        stationInfo.isServiceLink());
                if (!MediaUtils.isMediaSource(stationInfo.getBandMode())) {
                    SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
                    TraceLog.log(Log.INFO, TAG, "onTuneComplete : stationInfo.getBandMode() : " + stationInfo
                            .getBandMode() + " mPreviousSource : " + mPreviousSource);
                    if (!stationInfo.isServiceLink() && mPreviousSource != stationInfo.getBandMode()) {
                        loadDabNowPlayingFragment(activeSourceType);
                        mPreviousSource = sourceState.getSourceType();
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onWaveBandChanged sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_FRAGMENT_NOT_ATTACHED);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_WAVE_BAND_CHNGD);
        }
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


    /**
     * @brief Method to update the metadata dl text on antenna disconnect.
     * @param text : dl text reflect in info popup fragment when station is lost.
     */
    @Override
    public void updateFailureText(String text) {
        if (mDabInfoPopupFragment != null) {
            mDabInfoPopupFragment.updateFailureMsg(text);
        }
    }

    /**
     * @brief Method to update playing view
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ADDED_UPDATE_VIEW);
            updateDabNowPlayingFragment();
            loadFavoriteFragment();
        } else {
            TraceLog.log(Log.INFO, TAG, "PlayingFragment updateView is not updated");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_IS_NOT_ADDED_UPDATE_VIEW);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method called on clicking extra button in metadata fragment.
     * @param context : Application context.
     */
    public void onExtraButtonClick(Context context) {
        TraceLog.entryLog();
        if (context != null && !DabUtilities.isEpgListShown()) {
            mLogUtility.info(DabHmiLogIds.DAB_NOW_PLAY_ON_EXTRA_BUTTON_CLICKED);
            mDabContainer.setVisibility(View.GONE);
            mEpgContainer.setVisibility(View.VISIBLE);
            mDabEpgListFragment = new DabEpgListFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_dab_epg_list_container,
                    mDabEpgListFragment, DabEpgListFragment.class.getSimpleName())
                    .addToBackStack(null).commitAllowingStateLoss();
            if (mDabMetadataAndPlaybackControlFragment != null) {
                mDabMetadataAndPlaybackControlFragment.setAlbumArtBgVisibility(MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set EPG list visibility.
     * @param isEpgListShown : boolean to set slideshow visibility.
     */
    public void setEpgListVisibility(boolean isEpgListShown) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_NOW_PLAY_SET_EPG_LIST_VISIBILITY, isEpgListShown);
        mIsEpgListShown = isEpgListShown;
        DabUtilities.setEpgListVisibilityStatus(isEpgListShown);
        if (!isEpgListShown && getActivity() != null) {
            mDabContainer.setVisibility(View.VISIBLE);
            mEpgContainer.setVisibility(View.GONE);
            MediaFragment mediaFragment = (MediaFragment) getActivity()
                    .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
            mediaFragment.showHideMediaTab(MediaConstants.CONST_TRUE);
            if (mDabMetadataAndPlaybackControlFragment != null) {
                mDabMetadataAndPlaybackControlFragment.setAlbumArtBgVisibility(MediaConstants.CONST_TRUE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to close EPG list fragment.
     */
    public void closeEpgListFragment() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_NOW_PLAY_CLOSE_EPG_LIST);
        if (mDabEpgListFragment != null && DabUtilities.isEpgListShown()) {
            mDabEpgListFragment.onCloseFragment();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mDabEpgListFragment is null in close epg");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to load Dab PlayingFragment based on the current source type
     * @param sourceType : source type
     */
    private void loadDabNowPlayingFragment(int sourceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_PLAYING_FRAGMENT, sourceType);
        switch (sourceType) {
            case Constants.SourceType.DAB:
                loadDabMetadataAndPlayBackControlsFragment();
                addMixedPresetFragment();
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "Source not handled : " + sourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_SRC_NOT_HANDLED, sourceType);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update the Dab now playing fragment view
     */
    private void updateDabNowPlayingFragment() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLAYING_FRAGMENT);
        SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "currentSource " + currentSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLYING_FRAG_CRNT_SRC, currentSource);
            loadDabNowPlayingFragment(currentSource);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment updateDabNowPlayingFragment sourceState");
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
     * @brief Method is used to load Dab Playing fragment
     */
    private void loadDabMetadataAndPlayBackControlsFragment() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_RADIO_FRAGMENT);
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_metadata_container);
        if (fragment instanceof DabMetadataAndPlaybackControlFragment) {
            return;
        } else {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mDabMetadataAndPlaybackControlFragment = new DabMetadataAndPlaybackControlFragment();
            mDabMetadataAndPlaybackControlFragment.setContext(this);
            fragmentTransaction.replace(R.id.linear_layout_metadata_container,
                    mDabMetadataAndPlaybackControlFragment).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add mixed preset fragment.
     */
    private void addMixedPresetFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.frame_layout_presets_container);
        if (fragment instanceof MixedPresetFragment) {
            mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "DabNowPlayingFragment addMixedPresetFragment() Not Added");
            return;
        } else {
            mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "DabNowPlayingFragment addMixedPresetFragment() Added");
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mMixedPresetFragment = new MixedPresetFragment();
            fragmentTransaction.replace(R.id.frame_layout_presets_container,
                    mMixedPresetFragment, MixedPresetFragment.class.getSimpleName()).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for closing popup when source change.101:8
     */
    private void closeInfoPopupOnSourceChange(int mCurrentSourceType) {
        TraceLog.entryLog();
        if (mCurrentSourceType != Constants.SourceType.DAB) {
            if (DabInfoPopupFragment.isInfoPopupShown()) {
                DabInfoPopupFragment.setsInfoPopupShown(false);
                onInfoClicked();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set context of IBasePager Interface
     */
    public void setContext(IDabInfoPopup iDabInfoPopup) {
        mDabInfoPopup = iDabInfoPopup;
    }

    /**
     * @brief Function used to set background of info icon
     */
    @Override
    public void setbackgroundIcon() {
        if (mDabMetadataAndPlaybackControlFragment != null) {
            mDabMetadataAndPlaybackControlFragment.setbackgroundIcon();
        }
    }

    /**
     * @brief Method to find whether touch area within dab now playing screen.
     * @param event :Instance of MotionEvent.
     */
    @Override
    public void dispatchTouchEvent(MotionEvent event) {
        TraceLog.entryLog();
        if (isAdded()) {
            int x = (int) event.getRawX();
            int y = (int) event.getRawY();
            TraceLog.log(Log.INFO, TAG, "DAB now play touch position" + x + " " + y);
            handleInfoPopupTouchArea(event);
        } else {
            TraceLog.log(Log.INFO, TAG, "Fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether touch area within info popup.
     * @param event :Instance of MotionEvent.
     */
    private void handleInfoPopupTouchArea(MotionEvent event) {
        TraceLog.entryLog();
        int x = (int) event.getRawX();
        int y = (int) event.getRawY();
        if (!isOnInfoButtonTouch(x, y) && DabInfoPopupFragment.isInfoPopupShown()) {
            DabInfoPopupFragment.setsInfoPopupShown(false);
            onInfoClicked();
            TraceLog.log(Log.INFO, TAG, "Info popup closed");
            mLogUtility.info(MediaHmiLogIds.DAB_INFO_POPUP_CLOSED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether touch area is within info icon layout.
     * @param x : x position.
     * @param y : y position.
     * @return boolean : position of touch area.
     */
    private boolean isOnInfoButtonTouch(int x, int y) {
        TraceLog.entryLog();
        boolean position = false;
        if (isAdded()) {
            Rect viewRect = new Rect();
            if (mInfoPopup != null) {
                mInfoPopup.getGlobalVisibleRect(viewRect);
            }
            if (viewRect.contains(x, y)) {
                position = true;
            }
            if (mInfoContainer != null) {
                mInfoContainer.getGlobalVisibleRect(viewRect);
            }
            if (viewRect.contains(x, y)) {
                position = true;
            }
        }
        TraceLog.log(Log.INFO, TAG, "Touch area is within info icon layout " + position);
        TraceLog.exitLog();
        return position;
    }

    /**
     * @brief Method to hide DAB info popup while source popup is opened.
     */
    public void hideDabInfoPopup() {
        TraceLog.entryLog();
        DabInfoPopupFragment.setsInfoPopupShown(false);
        onInfoClicked();
        TraceLog.log(Log.INFO, TAG, "Info popup closed while source popup is opened");
        mLogUtility.info(MediaHmiLogIds.DAB_INFO_POPUP_CLOSED_FOR_SOURCE_POPUP);
        TraceLog.exitLog();
    }
}
