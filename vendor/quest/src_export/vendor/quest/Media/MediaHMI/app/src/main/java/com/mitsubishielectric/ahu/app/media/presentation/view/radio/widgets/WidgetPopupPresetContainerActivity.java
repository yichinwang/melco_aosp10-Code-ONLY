/**
 * @file      WidgetPopupPresetContainerActivity.java
 * @brief     This file contains the implementation of the WidgetPopupPresetContainerActivity
 *            to hold  radio widget preset popup.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.widgets;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcel;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPopupPresetPagerPlayingFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPopupPresetPlayingFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.listener.RefreshPresetListListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for WidgetPopupPresetContainerActivity class.
 */
public class WidgetPopupPresetContainerActivity extends FragmentActivity implements RefreshPresetListListener,
        RadioPopupPresetPlayingFragment.IWidgetStateListener, IMediaView {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<WidgetPopupPresetContainerActivity> CREATOR =
            new Creator<WidgetPopupPresetContainerActivity>() {
            // Return the instances of  StationInfo Parcelable class.
            @Override
            public WidgetPopupPresetContainerActivity createFromParcel(Parcel in) {
                return new WidgetPopupPresetContainerActivity(in);
            }

            //Return the the size of StationInfo.
            @Override
            public WidgetPopupPresetContainerActivity[] newArray(int size) {
                return new WidgetPopupPresetContainerActivity[size];
            }
    };

    /**
     * Variable to store object of IMediaPresenter interface.
     */
    private IMediaPresenter mMediaPresenter;


    /**
     * Variable to store instance of RadioPopupPresetPlayingFragment.
     */
    private RadioPopupPresetPlayingFragment mRadioPopupPresetPlayingFragment;

    /**
     * Variable to store instance of RadioPopupPresetPlayingFragment.
     */
    private RadioPopupPresetPagerPlayingFragment mRadioPopupPresetPagerPlayingFragment;

    /**
     * Instance of progress bar Constraint layout container
     */
    private ConstraintLayout mProgressBarConstraintLayoutContainer;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor for WidgetPopupPresetContainerActivity.
     */
    public WidgetPopupPresetContainerActivity() {

    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    public WidgetPopupPresetContainerActivity(Parcel in) {
    }

    /**
     * @brief Activity lifecycle method.
     * @param savedInstanceState : object of Bundle.It has the position of Current Playing preset index,
     *        passed from RadioPlayingFragment.
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_media);
        mProgressBarConstraintLayoutContainer = findViewById(R.id.constraint_layout_media_progress_container);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mMediaPresenter = new MediaPresenterImpl(this);
        mMediaPresenter.start();
        if (!mMediaPresenter.isRadioServiceBound()) {
            mMediaPresenter.initialize(this, MediaConstants.ApplicationType.MEDIA_HMI);
        } else {
            addDialogFragment();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        // Notify when preset popup page in pause state.
        mMediaPresenter.onMediaPause();
        finishAndRemoveTask();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Preset dialog Fragment to the view.
     */
    private void addDialogFragment() {
        TraceLog.entryLog();
        // Notify when preset popup page in resume state.
        mMediaPresenter.onMediaResume();
        mProgressBarConstraintLayoutContainer.setVisibility(View.GONE);
        if (getSupportFragmentManager() != null) {
            if (MediaUtils.isSeven(getApplicationContext())
                    || MediaUtils.isTenPointTwoFive(getApplicationContext())
                    || MediaUtils.isTenPointOneP(getApplicationContext())) {
                mRadioPopupPresetPlayingFragment = RadioPopupPresetPlayingFragment
                        .initRadioPopupPresetPlayingFragment(getSupportFragmentManager(), this);
                mRadioPopupPresetPlayingFragment.setWidgetStateListener(this);
            } else if (MediaUtils.isEightPointFour(getApplicationContext())
                    || MediaUtils.isTenPointOneL(getApplicationContext())) {
                mRadioPopupPresetPagerPlayingFragment = RadioPopupPresetPagerPlayingFragment
                        .initRadioPopupPresetPagerPlayingFragment(getSupportFragmentManager(), this);
                mRadioPopupPresetPagerPlayingFragment.setWidgetStateListener(this);
                mRadioPopupPresetPagerPlayingFragment.setPopupFromWidget(true);
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid Screen Size");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to refresh adapter and list.
     *        Callback happens from RadioPopupPreset during tune up and navigate back to this screen
     *        This refreshes the adapter and highlight appropriate item.
     */
    @Override
    public void refreshPresetInfoItemHighlightion(int currentPresetIndex) {
        // Implement refresh logic here
    }

    @Override
    public void presetPopupDialogClose() {
        // Implementation not needed
    }

    /**
     * @brief Method to remove secondary station highlight in preset.
     */
    @Override
    public void removeSecondaryPresetHighlight() {
        // Implementation not needed
    }

    /**
     * @brief Callback method for Parcelable.
     *        Implementation not needed.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Callback method for Parcelable.
     *        Implementation not needed.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        // Do not add logic.
    }

    /**
     * @brief Method gets notified when preset popup closes.
     * @param dialog : Object of Dialog
     */
    @Override
    public void onClose(Dialog dialog) {
        TraceLog.entryLog();
        onClose(dialog, true);
        TraceLog.exitLog();
    }

    /**
     * @brief Method gets notified when preset popup closes.
     * @param dialog : Object of Dialog
     */
    @Override
    public void onClose(Dialog dialog, boolean shouldNavigateToWidget) {
        TraceLog.entryLog();
        if (dialog != null) {
            finish();
            if (shouldNavigateToWidget) {
                Intent launchIntent = getPackageManager()
                        .getLaunchIntentForPackage(MediaConstants.HOME_APP_PACKAGE_NAME);
                //Null pointer check in case package name was not found
                if (launchIntent != null) {
                    startActivity(launchIntent);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "onClose not navigating back to hmi");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Dialog object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Activity life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        mMediaPresenter.stop();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch tab view.
     * @param position : Tab position.
     */
    @Override
    public void switchTab(int position) {
        // Implement logic for tab switching
    }

    /**
     * @brief Method to update view pager.
     */
    @Override
    public void updateViewPager() {
        // Implement logic for updateViewPager
    }

    /**
     * @brief Method to notify media initialize.
     * @param status : Media initialise status.
     */
    @Override
    public void onMediaInitialize(boolean status) {
        TraceLog.entryLog();
        if (status) {
            addDialogFragment();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify source change from radio service
     * @param sourceStateInfo : Object of SourceStateInfo class
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        // Implement logic for onWaveBandChanged
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "widget onWaveBandChanged entry");
        screenVariantCheck();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change
     * @param sourceStateInfo : Source state info
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (sourceStateInfo != null) {
            int activeSourceType = sourceStateInfo.getSourceType();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE,
                    activeSourceType);
            if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())
                    || sourceStateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                screenVariantCheck();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check screen variant
     */
    public void screenVariantCheck() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "widget screenVariantCheck");
        if (MediaUtils.isSeven(getApplicationContext())
                || MediaUtils.isTenPointTwoFive(getApplicationContext())
                || MediaUtils.isTenPointOneP(getApplicationContext())) {
            if (mRadioPopupPresetPlayingFragment != null && mRadioPopupPresetPlayingFragment.isAdded()
                    && mRadioPopupPresetPlayingFragment.getDialog() != null) {
                mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "widget onClose mRadioPopupPresetPlayingFragment");
                onClose(mRadioPopupPresetPlayingFragment.getDialog());
            }
        } else if (MediaUtils.isEightPointFour(getApplicationContext())
                || MediaUtils.isTenPointOneL(getApplicationContext())) {
            if (mRadioPopupPresetPagerPlayingFragment != null && mRadioPopupPresetPagerPlayingFragment.isAdded()
                    && mRadioPopupPresetPagerPlayingFragment.getDialog() != null) {
                mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "widget onClose mRadioPopupPresetPagerPlayingFragment");
                onClose(mRadioPopupPresetPagerPlayingFragment.getDialog());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid Screen Size");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        // Implement logic here
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.entryLog();
        // Checking whether the RadioPopupPresetPlayingFragment fragment instance is there or not.
        if (mRadioPopupPresetPlayingFragment != null) {
            // Checking whether the current fragment is visible or not.
            if (mMediaPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_DIALOG_FRAGMENT) {
                // Event of browse enter key press.
                TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action in radio preset");
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_BROWSE_ENTER_ACTION);
                mRadioPopupPresetPlayingFragment.onTuneKnobBrowseEnterPressed();
            } else {
                // Event of browse enter key press.
                TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action not required:"
                        + mMediaPresenter.getCurrentFragment());
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ);
            }

        } else if (mRadioPopupPresetPagerPlayingFragment != null) {
            if (mMediaPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_PAGER_DIALOG_FRAGMENT) {
                TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action in radio preset");
                mRadioPopupPresetPagerPlayingFragment.onTuneKnobBrowseEnterPressed();
            } else {
                // Event of browse enter key press.
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Tune knob browse enter action in radio preset"
                        + mMediaPresenter.getCurrentFragment());
            }
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "RadioPopupPresetPagerPlayingFragment  is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.entryLog();
        // Checking whether the RadioPopupPresetPlayingFragment fragment instance is there or not.
        if (mRadioPopupPresetPlayingFragment != null) {
            // Checking whether the current fragment is visible or not.
            if (mMediaPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_DIALOG_FRAGMENT) {
                mRadioPopupPresetPlayingFragment.onTuneKnobScrolledRightSide(stepSize);
                // Event of scroll right.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in radio preset");
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION);
            } else {
                // Event of scroll right.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required:"
                        + mMediaPresenter.getCurrentFragment());
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ);
            }
        } else if (mRadioPopupPresetPagerPlayingFragment != null) {
            if (mMediaPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_PAGER_DIALOG_FRAGMENT) {
                mRadioPopupPresetPagerPlayingFragment.onTuneKnobScrolledRightSide(stepSize);
            } else {
                // Event of scroll right.
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Tune knob scroll right action not required:"
                        + mMediaPresenter.getCurrentFragment());
            }
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "RadioPopupPresetPagerPlayingFragment  is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.entryLog();
        // Checking whether the RadioPopupPresetPlayingFragment fragment instance is there or not.
        if (mRadioPopupPresetPlayingFragment != null) {
            // Checking whether the current fragment is visible or not.
            if (mMediaPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_DIALOG_FRAGMENT) {
                mRadioPopupPresetPlayingFragment.onTuneKnobScrolledLeftSide(stepSize);
                // Event of scroll right.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in radio preset");
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_LEFT_ACTION);
            } else {
                // Event of scroll right.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:"
                        + mMediaPresenter.getCurrentFragment());
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ);
            }
        } else if (mRadioPopupPresetPagerPlayingFragment != null) {
            if (mMediaPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_PAGER_DIALOG_FRAGMENT) {
                mRadioPopupPresetPagerPlayingFragment.onTuneKnobScrolledLeftSide(stepSize);
            } else {
                // Event of scroll left.
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Tune knob scroll left action not required:"
                        + mMediaPresenter.getCurrentFragment());
            }
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "mRadioPopupPresetPagerPlayingFragment  is null");
        }
        TraceLog.exitLog();
    }
}