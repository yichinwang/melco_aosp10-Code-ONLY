/**
 * @file        BrowseMultiPaneHorizontalFragment.java
 * @brief       This is the multipane horizontal fragment of browse fragments.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jithin J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.BrowsePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IBrowsePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabBrowseMultiPaneHorizontalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.MediaBrowseMultiPaneHorizontalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioBrowseMultiPaneHorizontalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusXmBrowseLastMode;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmBrowseMultiPaneHorizontalFragment;

import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for BrowseMultiPaneHorizontalFragment class.
 *          This Fragment is to add multipane horizontal browse view.
 */
public class BrowseMultiPaneHorizontalFragment extends BrowseFragment  implements IBrowseView, IBasePager,
        IRadioBrowseLastMode, ISiriusXmBrowseLastMode {

    /**
     * Static final string to store name of BrowseFragment class.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Container for the BrowseCategoryView fragment.
     */
    private LinearLayout mBrowseCategoryView;

    /**
     * Container of the Progress layout.
     */
    private View mProgressLayout;

    /**
     * Variable to store object of IMediaBasePresenter.
     */
    private IBrowsePresenter mBrowsePresenter;

    /**
     * Variable to store object of MediaFragment.
     */
    @Nullable
    private MediaFragment mMediaFragment;

    /**
     * Variable to store object of MediaBrowseMultiPaneHorizontalFragment.
     */
    private MediaBrowseMultiPaneHorizontalFragment mMediaBrowseMultiPaneHorizontalFragment;

    /**
     * Variable to store object of SiriusxmBrowseMultiPaneHorizontalFragment.
     */
    private SiriusxmBrowseMultiPaneHorizontalFragment mSiriusxmBrowseMultiPaneHorizontalFragment;

    /**
     * Variable to store object of DabBrowseMultiPaneHorizontalFragment.
     */
    private DabBrowseMultiPaneHorizontalFragment mDabBrowseMultiPaneHorizontalFragment;

    /**
     * Variable to store page selected status.
     */
    private boolean mIsPageSelected;

    /**
     * Variable for keeping last browse fragment of FM.
     */
    private int mFmLastBrowseFragment;

    /**
     * Variable for keeping last browse fragment of AM.
     */
    private int mAmLastBrowseFragment;

    /**
     * Variable for keeping last browse fragment of SiriusBrowse.
     */
    private int mSiriusXmLastBrowseFragment;

    /**
     * Variable to store the status of AM scan.
     */
    private boolean mIsAmScanned = MediaConstants.CONST_FALSE;

    /**
     * Variable to store the status of FM scan.
     */
    private boolean mIsFmScanned = MediaConstants.CONST_FALSE;

    /**
     * Variable for keeping instance of RadioBrowseMultiPaneHorizontalFragment.
     */
    private RadioBrowseMultiPaneHorizontalFragment mRadioBrowseMultiPaneHorizontalFragment;

    /**
     * Variable for keeping instance of fragment load delay handler
     */
    private Handler mViewReloadDelayHandler = new Handler();

    /**
     * @brief BrowseMultiPaneHorizontalFragment constructor.
     */
    public BrowseMultiPaneHorizontalFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mBrowsePresenter = new BrowsePresenterImpl(this);
        initBaseFragment(mBrowsePresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : Object of LayoutInflater.
     * @param container : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return view : Object of the View.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        Fragment fragment = getParentFragment();
        if (fragment instanceof MediaFragment) {
            mMediaFragment = (MediaFragment) fragment;
        } else {
            TraceLog.log(Log.INFO, TAG, "fragment not instance of MediaFragment");
        }
        // Inflate the layout for this fragment.
        View view = inflater.inflate(R.layout.fragment_browse_multi_pane_horizontal, container, false);
        mBrowseCategoryView = view.findViewById(R.id.linear_layout_browse_multi_pane_horizontal_container);
        mProgressLayout = view.findViewById(R.id.layout_progress_bar);
        updateView();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Page selected notification.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();

        //To stop the seek when switched to browse tab in radio
        if (mBrowsePresenter.getSeekProgress()) {
            mBrowsePresenter.stopSeek();
        }
        //To stop fast seek when switched to browse tab in radio
        if (mBrowsePresenter.getFastSeekProgress()) {
            mBrowsePresenter.stopTuneScan();
        }

        MediaIndexingStatus indexingStatusObj = mBrowsePresenter.getIndexingStatus();
        mIsPageSelected = true;
        if (isAdded()) {
            // Assigning current selected fragment as browse fragment
            mBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
            if (mRadioBrowseMultiPaneHorizontalFragment != null) {
                mRadioBrowseMultiPaneHorizontalFragment.setBandMode(
                        ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getCurrentBand());
                mRadioBrowseMultiPaneHorizontalFragment.setFm2Presence(mBrowsePresenter.getFm2Presence());
                mRadioBrowseMultiPaneHorizontalFragment.onPageSelected();
            }
            if (mDabBrowseMultiPaneHorizontalFragment != null) {
                mDabBrowseMultiPaneHorizontalFragment.onPageSelected();
            }
            if (mSiriusxmBrowseMultiPaneHorizontalFragment != null
                    && mSiriusxmBrowseMultiPaneHorizontalFragment.isAdded()) {
                mSiriusxmBrowseMultiPaneHorizontalFragment.onPageSelected();
            }
            if (mMediaBrowseMultiPaneHorizontalFragment != null) {
                mMediaBrowseMultiPaneHorizontalFragment.onPageSelected();
            }
            if (indexingStatusObj != null) {
                int indexingStatus = indexingStatusObj.getIndexingProgress();
                TraceLog.log(Log.INFO, TAG, "indexingStatus :" + indexingStatus);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_PAGE_SELECTED_INDEXING_STATUS,
                        indexingStatus);
                if (indexingStatus != Constants.IndexingStatus.COMPLETED) {
                    //If indexing is in progress, then confirmation tone 2 is played
                    mBrowsePresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                            .CONFIRMATION_TONE_2);
                }
            }
            setMediaTabVisibility();
        }
        TraceLog.exitLog();
    }

    /**
     * @bried Method to pass the browse presenter to the parent.
     * @return IBrowsePresenter object.
     */
    @Override
    public IBrowsePresenter getPresenter() {
        return mBrowsePresenter;
    }

    /**
     * @brief Page unselected notification.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onPageUnSelected");
        mIsPageSelected = false;
        if (mRadioBrowseMultiPaneHorizontalFragment != null) {
            mRadioBrowseMultiPaneHorizontalFragment.onPageUnSelected();
        }
        if (mMediaBrowseMultiPaneHorizontalFragment != null) {
            mMediaBrowseMultiPaneHorizontalFragment.onPageUnSelected();
        }
        if (mDabBrowseMultiPaneHorizontalFragment != null) {
            mDabBrowseMultiPaneHorizontalFragment.onPageUnSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tab clicked notification.
     * @param status : status of tab whether enabled/disabled.
     */
    @Override
    public void onTabClicked(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onTabClicked : status : " + status);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_TAB_CLICKED_STATUS, status);
        if (!status) {
            mBrowsePresenter.playConfirmationTone(
                    Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
            int currentSource = mBrowsePresenter.getCurrentSourceState().getSourceType();
            if (MediaUtils.isMediaSource(currentSource)
                    && currentSource != Constants.SourceType.AUX) {
                MediaIndexingStatus indexingStatusObj = mBrowsePresenter
                        .getIndexingStatus();
                if (indexingStatusObj != null) {
                    int indexingStatus = indexingStatusObj.getIndexingProgress();
                    if (indexingStatus == Constants.IndexingStatus.IN_PROGRESS) {
                        showIndexingProgressPopup();
                    }
                }
            }
        } else {
            setMediaTabVisibility();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tab state change notification.
     * @param status : status of tab state enabled/disabled.
     */
    @Override
    public void onTabStateChanged(boolean status) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "onTabStateChanged : status : " + status);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_TAB_STATE_CHANGE_STATUS, status);
            if (status) {
                mBrowseCategoryView.setVisibility(View.VISIBLE);
            } else {
                mBrowseCategoryView.setVisibility(View.GONE);
                //Switch tab to now playing if browse page is visible and tab status is disabled
                if (mIsPageSelected) {
                    switchTab(MediaConstants.TabIndex.PLAYING);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be called when a page in the view pager start swiping.
     */
    @Override
    public void onPageSwipeInitiated() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onPageSwipeInitiated");
        setMediaTabVisibility();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change.
     * @param sourceStateInfo : Source state info.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (sourceStateInfo != null) {
                TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange before resetBrowseLevel");
                resetBrowseLevel();
                int sourceType = sourceStateInfo.getSourceType();
                int sourceStatus = sourceStateInfo.getSourceStatus();
                TraceLog.log(Log.INFO, TAG, "sourceType :" + sourceType + "SourceStatus" + sourceStatus);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_NOTIFY_SRC_STATE_CHNG_SRC_TYPE,
                        new Integer[]{sourceType, sourceStatus});
                if (sourceType == Constants.SourceType.SIRIUS_XM) {
                    //Reload view with a delay on source change
                    showLoadingScreen(MediaConstants.CONST_TRUE);
                    mViewReloadDelayHandler.removeCallbacksAndMessages(null);
                    mViewReloadDelayHandler.postDelayed(this::updateView,
                            MediaConstants.SRC_CHANGE_FRAG_LOAD_DELAY);
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "onNotifySourceStateChange: Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify indexing status.
     * @param indexingStatus : indexing status.
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
            int sourceType = currentSourceState.getSourceType();
            if (MediaUtils.isMediaSource(sourceType)) {
                notifyIndexingStatus(indexingStatus);
            } else {
                mViewReloadDelayHandler.postDelayed(() -> notifyIndexingStatus(indexingStatus),
                        MediaConstants.SRC_CHANGE_FRAG_LOAD_DELAY);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "onNotifyIndexingStatus: Is added failed");
        }
        TraceLog.exitLog();
    }

    /**
     * Notify load initial browse screen
     */
    @Override
    public void notifyLoadInitialBrowseScreen() {
        TraceLog.entryLog();
        if (isAdded() && mBrowsePresenter != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_LD_INTL_BRW_SCRN);
            SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
            if (currentSourceState != null) {
                int sourceType = currentSourceState.getSourceType();
                if (sourceType == Constants.SourceType.BTA
                        && mMediaBrowseMultiPaneHorizontalFragment != null) {
                    mMediaBrowseMultiPaneHorizontalFragment.loadBrowseInitialScreen();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify source change from radio service
     * @param sourceStateInfo : Object of SourceStateInfo class
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                TraceLog.log(Log.INFO, TAG, "activeSourceType : " + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE,
                        activeSourceType);
                if (!MediaUtils.isMediaSource(activeSourceType)) {
                    showLoadingScreen(MediaConstants.CONST_TRUE);
                    //Reload view with a delay on source change
                    mViewReloadDelayHandler.removeCallbacksAndMessages(null);
                    mViewReloadDelayHandler.postDelayed(this::updateView,
                            MediaConstants.SRC_CHANGE_FRAG_LOAD_DELAY);
                }
            } else {
                TraceLog.log(Log.ERROR, TAG, "currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BrowseFragment onWaveBandChanged sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ON_WAVE_BAND_CHNGD);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set UpdateBrowseStatus.
     * @param status : status of browse update.
     */
    public void updateBrowseStatus(boolean status) {
        TraceLog.entryLog();
        SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
        int sourceType = currentSourceState.getSourceType();
        if (sourceType == Constants.SourceType.BTA && mMediaBrowseMultiPaneHorizontalFragment != null) {
            mMediaBrowseMultiPaneHorizontalFragment.setUpdateBrowseStatus(status);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set reset browse level.
     */
    public void resetBrowseLevel() {
        TraceLog.entryLog();
        if (mMediaBrowseMultiPaneHorizontalFragment != null) {
            if (mMediaBrowseMultiPaneHorizontalFragment.getActiveBrowseCategoryInfo() != null) {
                mMediaBrowseMultiPaneHorizontalFragment.getActiveBrowseCategoryInfo()
                        .setBrowseLevel(Constants.DEFAULT_INT_VALUE_ZERO);
                TraceLog.log(Log.INFO, TAG, "resetBrowseLevel set to zero");
            } else {
                TraceLog.log(Log.WARN, TAG, "getActiveBrowseCategoryInfo() is null");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "mMediaBrowseMultiPaneHorizontalFragment is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mMediaBrowseMultiPaneHorizontalFragment is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update the browse view based on current source.
     */
    public void updateView() {
        TraceLog.entryLog();
        showLoadingScreen(MediaConstants.CONST_FALSE);
        SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
        if (currentSourceState != null && isAdded()) {
            int sourceType = currentSourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "updateView  :sourceType " + sourceType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_UPDATE_VIEW_SRC_TYPE, sourceType);
            switch (sourceType) {
                case Constants.SourceType.USB1:
                case Constants.SourceType.USB2:
                case Constants.SourceType.BTA:
                case Constants.SourceType.CP_PROJECTION:
                    addMediaBrowseCategory();
                    break;
                case Constants.SourceType.SIRIUS_XM:
                    addSiriusBrowseFragment();
                    break;
                case Constants.SourceType.RADIO_AM:
                case Constants.SourceType.RADIO_FM:
                    addRadioBrowseCategory();
                    break;

                case Constants.SourceType.DAB:
                    addDabBrowseFragment();
                    break;

                case Constants.SourceType.AUX:
                    removeMediaBrowseFragment();
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "updateView Browse not handled for source:"
                            + sourceType);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_UPDATE_VIEW_DEFAULT_NOT_HANDLED,
                            sourceType);
                    break;
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BrowseFragment updateView currentSourceState");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Dab browse category to the view.
     */
    public void addDabBrowseFragment() {
        TraceLog.entryLog();
        if (isAdded()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mDabBrowseMultiPaneHorizontalFragment = new DabBrowseMultiPaneHorizontalFragment();
            mDabBrowseMultiPaneHorizontalFragment.setRadioBrowseLastMode(this);
            fragmentTransaction.replace(R.id.linear_layout_browse_multi_pane_horizontal_container,
                    mDabBrowseMultiPaneHorizontalFragment).commitAllowingStateLoss();
        } else {
            TraceLog.log(Log.WARN, TAG, "addDabBrowseFragment Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ADD_BROWSE_CAT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set media tab visibility
     */
    public void setMediaTabVisibility() {
        TraceLog.entryLog();
        if (mMediaFragment != null && mMediaFragment.getCurrentTabIndex() == MediaConstants.TabIndex.BROWSE) {
            if (mMediaBrowseMultiPaneHorizontalFragment != null) {
                if (mMediaBrowseMultiPaneHorizontalFragment.getActiveBrowseCategoryInfo() != null) {
                    int browseLevel = mMediaBrowseMultiPaneHorizontalFragment
                            .getActiveBrowseCategoryInfo().getBrowseLevel();
                    TraceLog.log(Log.INFO, TAG, "getBrowseLevel() is " + browseLevel);
                    if (browseLevel > MediaConstants.CONST_ONE) {
                        setMediaTabVisibility(MediaConstants.CONST_FALSE);
                    } else {
                        setMediaTabVisibility(MediaConstants.CONST_TRUE);
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "getActiveBrowseCategoryInfo() is null");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "mMediaBrowseMultiPaneHorizontalFragment is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mMediaBrowseMultiPaneHorizontalFragment is null");
            }
        } else {
            setMediaTabVisibility(MediaConstants.CONST_TRUE);
            TraceLog.log(Log.WARN, TAG, "getCurrentTabIndex() is not Browse");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set AM scanned at least once status in parent.
     * @param isAmScanned : AM scanned or not.
     */
    public void setAmScannedStatus(boolean isAmScanned) {
        mIsAmScanned = isAmScanned;
    }

    /**
     * @brief Method to set FM scanned at least once status in parent.
     * @param isFmScanned : FM scanned or not.
     */
    public void setFmScannedStatus(boolean isFmScanned) {
        mIsFmScanned = isFmScanned;
    }

    /**
     * @brief Function used to add Browse Category view.
     */
    private void addRadioBrowseCategory() {
        TraceLog.entryLog();
        if (isAdded()) {
            Bundle args = new Bundle();
            args.putBoolean(MediaConstants.BUNDLE_AM_SCAN_STATUS, mIsAmScanned);
            args.putBoolean(MediaConstants.BUNDLE_FM_SCAN_STATUS, mIsFmScanned);
            mRadioBrowseMultiPaneHorizontalFragment = new RadioBrowseMultiPaneHorizontalFragment();
            mRadioBrowseMultiPaneHorizontalFragment.setRadioBrowseLastMode(this);
            mRadioBrowseMultiPaneHorizontalFragment.setArguments(args);
            FragmentTransaction fragmentTransaction = getChildFragmentManager()
                    .beginTransaction();
            fragmentTransaction.replace(R.id.linear_layout_browse_multi_pane_horizontal_container,
                    mRadioBrowseMultiPaneHorizontalFragment).commitAllowingStateLoss();
        } else {
            TraceLog.log(Log.WARN, TAG, "addRadioBrowseCategory Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ADD_BROWSE_CAT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to shoe and hide LoadingScreen.
     * @param visibility : Visibility of Progress layout.
     */
    private void showLoadingScreen(boolean visibility) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (visibility) {
                mProgressLayout.setVisibility(View.VISIBLE);
                mBrowseCategoryView.setVisibility(View.GONE);
            } else {
                mProgressLayout.setVisibility(View.GONE);
                mBrowseCategoryView.setVisibility(View.VISIBLE);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "addMediaBrowseCategory Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ADD_BROWSE_CAT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Media Browse Fragment view.
     */
    private void addMediaBrowseCategory() {
        TraceLog.entryLog();
        if (isAdded()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mMediaBrowseMultiPaneHorizontalFragment = new MediaBrowseMultiPaneHorizontalFragment();
            fragmentTransaction.replace(R.id.linear_layout_browse_multi_pane_horizontal_container,
                    mMediaBrowseMultiPaneHorizontalFragment,
                    MediaBrowseMultiPaneHorizontalFragment.class.getSimpleName()).commitAllowingStateLoss();
        } else {
            TraceLog.log(Log.WARN, TAG, "addMediaBrowseCategory Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ADD_BROWSE_CAT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add siriusxm Browse Fragment to the view.
     */
    public void addSiriusBrowseFragment() {
        TraceLog.entryLog();
        if (isAdded()) {
            final FragmentTransaction fragmentTransaction = getChildFragmentManager()
                    .beginTransaction();
            if (fragmentTransaction != null) {
                mSiriusxmBrowseMultiPaneHorizontalFragment = new SiriusxmBrowseMultiPaneHorizontalFragment();
                fragmentTransaction.replace(R.id.linear_layout_browse_multi_pane_horizontal_container,
                        mSiriusxmBrowseMultiPaneHorizontalFragment).commitAllowingStateLoss();
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "addSiriusBrowseFragment Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ADD_BROWSE_CAT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio browse last fragment.
     * @param lastFragment : Last fragment.
     */
    @Override
    public void setRadioBrowseLastMode(int lastFragment) {
        TraceLog.entryLog();
        SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
        if (currentSourceState != null) {
            int sourceType = currentSourceState.getSourceType();
            if (sourceType == Constants.SourceType.RADIO_AM) {
                mAmLastBrowseFragment = lastFragment;
            } else if (sourceType == Constants.SourceType.RADIO_FM) {
                mFmLastBrowseFragment = lastFragment;
            } else {
                mFmLastBrowseFragment = RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT;
                mAmLastBrowseFragment = RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT;
                TraceLog.log(Log.INFO, TAG, "setRadioBrowseLastMode Browse not handled for source:" + sourceType);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_SET_RAD_BROWSE_LAST_MODE_NOT_HANDLED,
                        sourceType);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get Radio browse last fragment.
     * @return int : Last fragment.
     */
    @Override
    public int getRadioBrowseLastMode() {
        TraceLog.entryLog();
        int lastFragment = 0;
        SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
        if (currentSourceState != null) {
            int sourceType = currentSourceState.getSourceType();
            if (sourceType == Constants.SourceType.RADIO_AM) {
                lastFragment = mAmLastBrowseFragment;
            } else if (sourceType == Constants.SourceType.RADIO_FM) {
                lastFragment = mFmLastBrowseFragment;
            } else {
                TraceLog.log(Log.INFO, TAG, "getRadioBrowseLastMode Browse not handled for source:" + sourceType);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_GET_RAD_BROWSE_LAST_MODE_NOT_HANDLED,
                        sourceType);
            }
        }
        TraceLog.exitLog();
        return lastFragment;
    }

    /**
     * @brief Method call to show popup while indexing not complete
     */
    private void showIndexingProgressPopup() {
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.BROWSE_LOADING);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.ONE_BUTTON);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
        mediaPopupInfo.setPopupTitle(MediaUtils.getStringResource(getContext(), hmi.common.resources.R.string
                .media_text_popup_title_browse));
        mediaPopupInfo.setPopupMessage(MediaUtils.getStringResource(getContext(), hmi.common.resources.R.string
                .media_text_popup_body_browse));
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.DEFAULT_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_text_popup_ok)});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_SHOW_INDEXING_PROGRESS_POPUP_TIMEOUT, popupId);

                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId : popup Id.
             * @param buttonId : button Id.
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_SHOW_INDEXING_PROGRESS_POPUP_BUTTON_SELECTED,
                        new Integer[]{popupId, buttonId});
                if (popupId == MediaConstants.MediaPopupId.BROWSE_LOADING) {
                    if (buttonId == MediaConstants.MediaPopupButtonId.SINGLE_BUTTON) {
                        TraceLog.log(Log.INFO, TAG, "OK button pressed");
                    }
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BROWSE_LOADING);
                }
                TraceLog.exitLog();
            }
        });
    }

    /**
     * @brief Method to remove MediaBrowseMultiPaneHorizontalFragment
     */
    private void removeMediaBrowseFragment() {
        TraceLog.entryLog();
        if (mMediaBrowseMultiPaneHorizontalFragment != null) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.remove(mMediaBrowseMultiPaneHorizontalFragment);
            fragmentTransaction.commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update view after indexing status.
     * @param indexingStatus : Media Indexing Status.
     */
    private void notifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            int indexingProgress = Constants.IndexingStatus.NOT_AVAILABLE;
            int indexingEventTrigger = Constants.IndexingEventTrigger.INDEXING;
            if (indexingStatus != null) {
                indexingProgress = indexingStatus.getIndexingProgress();
                indexingEventTrigger = indexingStatus.getIndexingEventTrigger();
            } else {
                TraceLog.log(Log.ERROR, TAG, "indexingStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BrowseMultiPaneHorizontalFragment onNotifyIndexingStatus indexingStatus");
            }
            TraceLog.log(Log.INFO, TAG, "indexingEventTrigger---> " + indexingEventTrigger
                    + " indexingProgress" + indexingProgress);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MULTIPANE_BROWSE_FRAG_ON_NOTIFY_INDEXING_STATUS_TRIGGER,
                    indexingEventTrigger);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MULTIPANE_BROWSE_FRAG_ON_NOTIFY_INDEXING_STATUS,
                    indexingProgress);
            int finalIndexingProgress = indexingProgress;
            int finalIndexingEventTrigger = indexingEventTrigger;
            //Reload view without delay on indexing status change
            new Handler().post(() -> {
                if (isAdded()) {
                    SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
                    int sourceType = currentSourceState.getSourceType();
                    if (sourceType == Constants.SourceType.BTA
                            && finalIndexingProgress == Constants.IndexingStatus.COMPLETED) {
                        if (finalIndexingEventTrigger != Constants.IndexingEventTrigger.INDEXING
                                && mMediaBrowseMultiPaneHorizontalFragment != null) {
                            mMediaBrowseMultiPaneHorizontalFragment.clearBtaBrowse(finalIndexingEventTrigger);
                        } else  {
                            mViewReloadDelayHandler.removeCallbacksAndMessages(null);
                            updateView();
                        }
                    } else if (MediaUtils.isMediaSource(sourceType)
                            && finalIndexingProgress == Constants.IndexingStatus.COMPLETED) {
                        mViewReloadDelayHandler.removeCallbacksAndMessages(null);
                        updateView();
                    } else {
                        TraceLog.log(Log.INFO, TAG, "notifyIndexingStatus not a media source");
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "notifyIndexingStatus Fragment is not attached");
                }
            });
        } else {
            TraceLog.log(Log.WARN, TAG, "notifyIndexingStatus Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ADD_BROWSE_CAT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Sirius browse last fragment.
     * @param lastFragment : Last fragment.
     */
    @Override
    public void setSiriusBrowseLastMode(int lastFragment) {
        TraceLog.entryLog();
        SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
        if (currentSourceState != null) {
            int sourceType = currentSourceState.getSourceType();
            if (sourceType == Constants.SourceType.SIRIUS_XM) {
                mSiriusXmLastBrowseFragment = lastFragment;
            } else {
                TraceLog.log(Log.INFO, TAG, "setSiriusBrowseLastMode Browse not handled for source:" + sourceType);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get Sirius browse last fragment.
     * @return int : Last fragment.
     */
    @Override
    public int getSiriusBrowseLastMode() {
        TraceLog.entryLog();
        int lastSelectedFragment = 0;
        SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
        if (currentSourceState != null) {
            int sourceType = currentSourceState.getSourceType();
            if (sourceType == Constants.SourceType.SIRIUS_XM) {
                lastSelectedFragment = mSiriusXmLastBrowseFragment;
            } else {
                TraceLog.log(Log.INFO, TAG, "getSiriusBrowseLastMode Browse not handled for source:" + sourceType);
            }
        }
        TraceLog.exitLog();
        return lastSelectedFragment;
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        mMediaFragment = null;
        mRadioBrowseMultiPaneHorizontalFragment = null;
        mSiriusxmBrowseMultiPaneHorizontalFragment = null;
        mMediaBrowseMultiPaneHorizontalFragment = null;
        TraceLog.exitLog();
    }
}
