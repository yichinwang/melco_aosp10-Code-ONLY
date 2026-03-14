/**
 * @file        BrowseSinglePaneFragment.java
 * @brief       This is the single pane fragment of browse fragments.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.BrowsePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IBrowsePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabBrowseSinglePaneFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.MediaBrowseSinglePaneFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioBrowseSinglePaneFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusXmBrowseLastMode;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmBrowseSinglePaneFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.TabItemView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for BrowseSinglePaneFragment class.
 *          This Fragment is to add single pane browse view.
 */
public class BrowseSinglePaneFragment extends BrowseFragment  implements IBrowseView, IBasePager,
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
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Container of the Progress layout.
     */
    private View mProgressLayout;

    /**
     * Variable to store object of IBrowsePresenter.
     */
    private IBrowsePresenter mBrowsePresenter;

    /**
     * Container for the BrowseSinglePane fragment.
     */
    private LinearLayout mBrowseSinglePaneView;

    /**
     * Variable to store object of MediaBrowseSinglePaneFragment.
     */
    private MediaBrowseSinglePaneFragment mMediaBrowseSinglePaneFragment;

    /**
     * Variable to store object of SiriusxmBrowseSinglePaneFragment.
     */
    private SiriusxmBrowseSinglePaneFragment mSiriusxmBrowseSinglePaneFragment;

    /**
     * Variable to store object of DabBrowseSinglePaneFragment.
     */
    private DabBrowseSinglePaneFragment mDabBrowseSinglePaneFragment;

    /**
     * Variable for keeping instance of RadioBrowseSinglePaneFragment.
     */
    private RadioBrowseSinglePaneFragment mRadioBrowseSinglePaneFragment;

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
     * Variable to store the value of context.
     */
    private Context mContext;

    /**
     * Variable for keeping instance of fragment load delay handler
     */
    private Handler mViewReloadDelayHandler = new Handler();

    /**
     * @brief BrowseSinglePaneFragment constructor.
     */
    public BrowseSinglePaneFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                BrowseSinglePaneFragment.class.getSimpleName());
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
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment.
        View view = inflater.inflate(R.layout.fragment_browse_single_pane, container, false);
        mBrowseSinglePaneView = view.findViewById(R.id.linear_layout_browse_single_pane_container);
        mProgressLayout = view.findViewById(R.id.layout_progress_bar);
        mContext = view.getContext();
        updateView();
        TraceLog.exitLog();
        return view;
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

    /**
     * @brief Page selected notification.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_PAGE_SELECTED);
        //To stop the seek when switched to browse tab in radio
        if (mBrowsePresenter.getSeekProgress()) {
            mBrowsePresenter.stopSeek();
        }
        //To stop fast seek when switched to browse tab in radio
        if (mBrowsePresenter.getFastSeekProgress()) {
            mBrowsePresenter.stopTuneScan();
        }

        mIsPageSelected = true;
        if (isAdded()) {
            // Assigning current selected fragment as browse fragment
            mBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
            if (mSiriusxmBrowseSinglePaneFragment != null) {
                mSiriusxmBrowseSinglePaneFragment.onPageSelected();
            }
            if (mMediaBrowseSinglePaneFragment != null) {
                if (getUserVisibleHint()) {
                    if (mMediaBrowseSinglePaneFragment.getActiveBrowseCategoryInfo() == null) {
                        setMediaTabVisibility(MediaConstants.CONST_TRUE);
                    } else {
                        setMediaTabVisibility(MediaConstants.CONST_FALSE);
                    }
                }
                mMediaBrowseSinglePaneFragment.onPageSelected();
            }
            if (mRadioBrowseSinglePaneFragment != null) {
                mRadioBrowseSinglePaneFragment.onPageSelected();
            }
            if (mDabBrowseSinglePaneFragment != null) {
                mDabBrowseSinglePaneFragment.onPageSelected();
            }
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
        if (mRadioBrowseSinglePaneFragment != null) {
            mRadioBrowseSinglePaneFragment.onPageUnSelected();
        }
        if (mMediaBrowseSinglePaneFragment != null) {
            mMediaBrowseSinglePaneFragment.onPageUnSelected();
        }
        if (mDabBrowseSinglePaneFragment != null) {
            mDabBrowseSinglePaneFragment.onPageUnSelected();
        }
        if (mMediaBrowseSinglePaneFragment != null) {
            mMediaBrowseSinglePaneFragment.onPageUnSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tab clicked notification.
     * @param tab : object of browse tab view.
     * @param status : status of tab whether enabled/disabled.
     */
    @Override
    public void onTabClicked(TabItemView tab, boolean status) {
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
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_SHOW_INDEXING_PROGRESS_POPUP);
                        showIndexingProgressPopup();
                    }
                }
            }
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
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_TAB_STATE_CHANGED, status);
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "onTabStateChanged : status : " + status);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_TAB_STATE_CHANGE_STATUS, status);
            if (status) {
                mBrowseSinglePaneView.setVisibility(View.VISIBLE);
            } else {
                mBrowseSinglePaneView.setVisibility(View.GONE);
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
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_PAGE_SWIPE_INITIALED);
        TraceLog.log(Log.INFO, TAG, "onPageSwipeInitiated");
        if ((mBrowsePresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.BROWSE_FRAGMENT
                && mMediaBrowseSinglePaneFragment != null)) {
            if (mMediaBrowseSinglePaneFragment.getActiveBrowseCategoryInfo() == null) {
                setMediaTabVisibility(MediaConstants.CONST_TRUE);
            } else {
                setMediaTabVisibility(MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change.
     * @param sourceStateInfo : Source state info.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_NOTIFY_SRC_STATE_CHNG);
        if (isAdded()) {
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                TraceLog.log(Log.INFO, TAG, "sourceType :" + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_NOTIFY_SRC_STATE_CHNG_SRC_TYPE,
                        activeSourceType);
                if (MediaUtils.isMediaSource(activeSourceType)
                        || activeSourceType == Constants.SourceType.SIRIUS_XM) {
                    //Reload view with a delay on source change
                    showLoadingScreen(MediaConstants.CONST_TRUE);
                    mViewReloadDelayHandler.removeCallbacksAndMessages(null);
                    mViewReloadDelayHandler.postDelayed(this::updateView,
                            MediaConstants.SRC_CHANGE_FRAG_LOAD_DELAY);
                }
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "onNotifySourceStateChange: Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify indexing status.
     * @param indexingStatus : Indexing status
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_NOTIFY_INDX_STS_CHNG);
        int indexingProgress = Constants.IndexingStatus.NOT_AVAILABLE;
        int indexingEventTrigger = Constants.IndexingEventTrigger.INDEXING;
        if (indexingStatus != null) {
            indexingProgress = indexingStatus.getIndexingProgress();
            indexingEventTrigger = indexingStatus.getIndexingEventTrigger();
        } else {
            TraceLog.log(Log.ERROR, TAG, "indexingStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BrowseSinglePaneHorizontalFragment onNotifyIndexingStatus indexingStatus");
        }
        TraceLog.log(Log.INFO, TAG, "indexingEventTrigger---> " + indexingEventTrigger
                + "indexingProgress : " + indexingProgress);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_SINGLE_PANE_FRAG_ON_NOTIFY_INDX_STS_EVENT,
                indexingEventTrigger);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_NOTIFY_INDX_STS,
                indexingProgress);
        int finalIndexingEventTrigger = indexingEventTrigger;
        //Reload view without delay on indexing change
        new Handler().post(() -> {
            if (isAdded()) {
                SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
                int sourceType = currentSourceState.getSourceType();
                if (sourceType == Constants.SourceType.BTA && mMediaBrowseSinglePaneFragment != null) {
                    if (finalIndexingEventTrigger != Constants.IndexingEventTrigger.BT_UID_CHANGE
                            && mBrowsePresenter.getCurrentFragment()
                            == MediaConstants.FragmentsTag.BROWSE_FRAGMENT
                            && mBrowsePresenter.getAppActiveStatus()
                            == MediaConstants.ActiveTag.ACTIVE) {
                        switchTab(MediaConstants.TabIndex.PLAYING);
                    }
                    mMediaBrowseSinglePaneFragment.clearBtaBrowse();
                }
            } else {
                TraceLog.log(Log.ERROR, TAG, "onNotifySourceStateChange: Is added failed");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ON_NOTIFY_INDX_STS_CHNG);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * Notify load initial browse screen
     */
    @Override
    public void notifyLoadInitialBrowseScreen() {
        TraceLog.entryLog();
        if (isAdded() && mMediaBrowseSinglePaneFragment != null) {
            mMediaBrowseSinglePaneFragment.clearBtaBrowse();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify source change from radio service
     * @param sourceStateInfo : Object of SourceStateInfo class
     */
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_WAVE_BAND_CHNGD);
        if (isAdded()) {
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                TraceLog.log(Log.INFO, TAG, "activeSourceType : " + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE,
                        activeSourceType);
                if (!MediaUtils.isMediaSource(activeSourceType)) {
                    //Reload view with a delay on source change
                    showLoadingScreen(MediaConstants.CONST_TRUE);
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
     * @brief Function used to update the browse view based on current source.
     */
    public void updateView() {
        TraceLog.entryLog();
        showLoadingScreen(MediaConstants.CONST_FALSE);
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_ADDED_UPDATE_VIEW);
            SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
            if (currentSourceState != null) {
                int sourceType = currentSourceState.getSourceType();
                TraceLog.log(Log.INFO, TAG, "updateView  :sourceType " + sourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_UPDATE_VIEW_SRC_TYPE, sourceType);
                switch (sourceType) {
                    case Constants.SourceType.USB1:
                    case Constants.SourceType.USB2:
                    case Constants.SourceType.BTA:
                    case Constants.SourceType.CP_PROJECTION:
                        addMediaBrowseSinglePaneView();
                        break;
                    case Constants.SourceType.SIRIUS_XM:
                        addSxmBrowseSinglePaneView();
                        break;
                    case Constants.SourceType.RADIO_AM:
                    case Constants.SourceType.RADIO_FM:
                        addRadioBrowseSinglePaneView();
                        break;
                    case Constants.SourceType.DAB:
                        addDabBrowseSinglePaneView();
                        break;
                    case Constants.SourceType.AUX:
                        removeMediaBrowseSinglePaneView();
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
        } else {
            TraceLog.log(Log.INFO, TAG, "BrowseFragment is not updated");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_IS_NOT_ADDED_UPDATE_VIEW);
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
     * @brief Function used to add Dab browse category to the view.
     */
    public void addDabBrowseSinglePaneView() {
        TraceLog.entryLog();
        new Handler().post(new Runnable() {
            public void run() {
                SourceStateInfo currentSourceState = mBrowsePresenter.getCurrentSourceState();
                if (isVisible() && currentSourceState != null
                        && currentSourceState.getSourceType() == Constants.SourceType.DAB) {
                    FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
                    mDabBrowseSinglePaneFragment = new DabBrowseSinglePaneFragment();
                    mDabBrowseSinglePaneFragment.setRadioBrowseLastMode(BrowseSinglePaneFragment.this);
                    fragmentTransaction.replace(R.id.linear_layout_browse_single_pane_container,
                            mDabBrowseSinglePaneFragment).commitAllowingStateLoss();
                }
            }
        });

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
                mBrowseSinglePaneView.setVisibility(View.GONE);
            } else {
                mProgressLayout.setVisibility(View.GONE);
                mBrowseSinglePaneView.setVisibility(View.VISIBLE);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "addMediaBrowseCategory Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ADD_BROWSE_CAT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Browse Category view.
     */
    private void addRadioBrowseSinglePaneView() {
        TraceLog.entryLog();
        Bundle args = new Bundle();
        args.putBoolean(MediaConstants.BUNDLE_AM_SCAN_STATUS, mIsAmScanned);
        args.putBoolean(MediaConstants.BUNDLE_FM_SCAN_STATUS, mIsFmScanned);
        mRadioBrowseSinglePaneFragment = new RadioBrowseSinglePaneFragment();
        mRadioBrowseSinglePaneFragment.setRadioBrowseLastMode(this);
        mRadioBrowseSinglePaneFragment.setArguments(args);
        FragmentTransaction fragmentTransaction = getChildFragmentManager()
                .beginTransaction();
        fragmentTransaction.replace(R.id.linear_layout_browse_single_pane_container,
                mRadioBrowseSinglePaneFragment).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Media Browse Fragment view.
     */
    private void addMediaBrowseSinglePaneView() {
        TraceLog.entryLog();
        if (isAdded()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mMediaBrowseSinglePaneFragment = new MediaBrowseSinglePaneFragment();
            fragmentTransaction.replace(R.id.linear_layout_browse_single_pane_container,
                    mMediaBrowseSinglePaneFragment, MediaBrowseSinglePaneFragment.class.getSimpleName())
                    .commitAllowingStateLoss();
        } else {
            TraceLog.log(Log.ERROR, TAG, "Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ADD_BROWSE_CAT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add siriusxm Browse Fragment to the view.
     */
    public void addSxmBrowseSinglePaneView() {
        TraceLog.log(Log.INFO, TAG, "addSiriusBrowseFragment(singlepane) isAdded called");
        TraceLog.entryLog();
        if (isAdded()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mSiriusxmBrowseSinglePaneFragment = new SiriusxmBrowseSinglePaneFragment(this);
            Bundle bundle = new Bundle();
            mSiriusxmBrowseSinglePaneFragment.setArguments(bundle);
            fragmentTransaction.replace(R.id.linear_layout_browse_single_pane_container,
                    mSiriusxmBrowseSinglePaneFragment).commitAllowingStateLoss();
        } else {
            TraceLog.log(Log.WARN, TAG, "addSiriusBrowseFragment(singlepane) isAdded failed");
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
        mediaPopupInfo.setPopupTitle(MediaUtils.getStringResource(mContext, hmi.common.resources.R.string
                .media_text_popup_title_browse));
        mediaPopupInfo.setPopupMessage(MediaUtils.getStringResource(mContext, hmi.common.resources.R.string
                .media_text_popup_body_browse));
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.DEFAULT_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(mContext,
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
     * @brief Method to remove MediaBrowseSinglePaneFragment
     */
    private void removeMediaBrowseSinglePaneView() {
        TraceLog.entryLog();
        if (mMediaBrowseSinglePaneFragment != null) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.remove(mMediaBrowseSinglePaneFragment);
            fragmentTransaction.commitAllowingStateLoss();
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

}
