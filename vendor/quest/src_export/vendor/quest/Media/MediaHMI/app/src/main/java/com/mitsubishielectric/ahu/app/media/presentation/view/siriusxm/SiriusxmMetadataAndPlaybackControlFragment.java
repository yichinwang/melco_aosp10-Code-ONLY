/**
 * @file        SiriusxmMetadataAndPlaybackControlFragment.java
 * @brief       This file contains the implementation of siriusxm playing fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.DirectTuneCallback;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LinearTunerCallback;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This file contains the implementation of playing SiriusXM fragment.
 *        This class is used for loading playback control and metadata fragments.
 */
@SuppressLint("ParcelCreator")
public class SiriusxmMetadataAndPlaybackControlFragment extends MediaBaseFragment implements ISiriusxmPlayingView,
        View.OnClickListener, IBasePager, SiriusxmMetadataPresenterImpl.INotifySuppressControls,
        SiriusxmPlaybackControlFragment.INotifySiriusxmPlaying,
        DirectTuneCallback, Parcelable {

    /**
     * Static final string to store name of SiriusxmPlayingFragment class.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * Variable to store SiriusxmDirectTuneFragment instance.
     */
    private SiriusxmDirectTuneFragment mSiriusxmDirectTuneFragment;

    /**
     * Variable to store object of LinearTunerCallback.
     */
    private LinearTunerCallback mLinearTunerCallback;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store SiriusxmMetadataFragment;
     */
    private SiriusxmMetadataFragment mSiriusxmMetadataFragment;

    /**
     * Variable to store ISiriusxmPlayingPresenter.
     */
    private ISiriusxmPlayingPresenter mPlayingPresenter;

    /**
     * Variable to store SiriusxmPlaybackControlFragment.
     */
    private SiriusxmPlaybackControlFragment mSiriusxmPlaybackControlFragment;

    /**
     * Variable to store SiriusxmTuneControlFragment.
     */
    private SiriusxmTuneControlFragment mSiriusxmTuneControlFragment;

    /**
     * Variable to store Context object.
     */
    private Context mContext;

    /**
     * Variable to store the play head control enabled status.
     */
    private boolean mPlayHeadControlVisibility = false;

    /**
     * Text view to store Boolean value of Related button.
     */
    private Boolean mIsRelatedEnable = false;

    /**
     * Variable to store SiriusxmRelatedContentFragment.
     */
    private SiriusxmRelatedContentFragment mSiriusxmRelatedContentFragment;

    /**
     * Variable to store ISiriusxmPlaybackProgress
     */
    private ISiriusxmPlaybackProgress mSiriusxmPlaybackProgress;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store instance replay text
     */
    private TextView mReplayText;

    /**
     * Variable to store ImageView for related button.
     */
    private TextView mRelatedText;

    /**
     * LinearLayout to store siriusxm related button.
     */
    private LinearLayout mImageRelatedLayout;

    /**
     * Variable to store object of subscribe button.
     */
    private RelativeLayout mSubscribeButton;

    /**
     * Variable to store object of replay button.
     */
    private RelativeLayout mReplayLayout;

    /**
     * Variable to check if onPause is triggered.
     */
    private boolean mIsOnPause;

    /**
     * Variable to store last sxm direct tune button clicked time.
     */
    private long mLastClickTime;

    /**
     * Flag to check if hardkey direction is to left/right.
     */
    private int mHardKeyDirection = MediaConstants.ITEM_INVALID;

    /**
     * Flag to check if page is selected/unselected.
     */
    private boolean mIsPageSelected;

    /**
     * Variable to store lastly click item time.
     */
    private long mTimeTakenLastClick = SiriusxmConstants.ZERO_VALUE;

    /**
     * Variable to store lastly click item time.
     */
    private boolean mLoadingStatus = false;

    /**
     * Broadcast receiver to receiver sxm settings screen transition.
     */
    private BroadcastReceiver mSxmNotificationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.log(Log.INFO, TAG, "onReceive mSxmNotificationReceiver" + mSiriusxmDirectTuneFragment);
            if (mSiriusxmDirectTuneFragment != null && mSiriusxmDirectTuneFragment.isAdded()) {
                mSiriusxmDirectTuneFragment.dismiss();
            }
        }
    };

    /**
     * @brief Constructor of SiriusxmMetadataAndPlaybackControlFragment
     */
    public SiriusxmMetadataAndPlaybackControlFragment() {
        mPlayingPresenter = new SiriusxmPlayingPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mPlayingPresenter);
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : object of LayoutInflater.
     * @param  container : object of ViewGroup.
     * @param  savedInstanceState : object of Bundle.
     * @return View : object of View.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_playing_siriusxm, container, false);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_FRAGMENT_ON_CREATE_VIEW);
        mContext = view.getContext();
        if (getArguments() != null && getArguments()
                .containsKey(MediaConstants.BUNDLE_PROGRESS_PARCEL_KEY)) {
            mSiriusxmPlaybackProgress = getArguments()
                    .getParcelable(MediaConstants.BUNDLE_PROGRESS_PARCEL_KEY);
        }
        if (getArguments() != null && getArguments().containsKey(MediaConstants.BUNDLE_PARCEL_KEY)) {
            mLinearTunerCallback = getArguments().getParcelable(MediaConstants.BUNDLE_PARCEL_KEY);
        }
        if (mContext != null) {
            mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        }
        new Handler().post(() -> {
            if (isVisible()) {
                TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataAndPlaybackControlFragment: addFragments()");
                addFragments();
                if (MediaUtils.isEightPointFour(mContext)
                        || MediaUtils.isTenPointOneL(mContext)) {
                    if (mIsRelatedEnable) {
                        enableRelated();
                    } else {
                        disableRelated();
                    }
                }
            }
        });
        mReplayLayout = view.findViewById(R.id.relative_layout_sxm_replay_container);
        mReplayLayout.setOnClickListener(this);
        mReplayText = view.findViewById(R.id.text_replay);
        mReplayText.setVisibility(View.VISIBLE);
        if (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            mImageRelatedLayout = view.findViewById(R.id.linear_layout_related);
            mRelatedText = view.findViewById(R.id.text_related_button);
            mImageRelatedLayout.setOnClickListener(this);
            mImageRelatedLayout.setVisibility(View.VISIBLE);
            mRelatedText.setVisibility(View.VISIBLE);
        } else if (MediaUtils.isSeven(mContext)) {
            mSubscribeButton = view.findViewById(R.id.relative_layout_contextual_btn);
            mSubscribeButton.setOnClickListener(this);
        } else {
            TraceLog.log(Log.INFO, TAG, "screen size is not correct");
        }
        mPlayingPresenter.getSubscribeStatusService();
        mPlayingPresenter.checkSubscriptionStatus();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataAndPlaybackControlFragment : onResume");
        mIsOnPause = false;
        ExternalInputKeyServiceManager.getInstance().registerSiriusXmSeekKeys();
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                if (((MediaFragment) fragment).getCurrentTabIndex() == MediaConstants.TabIndex.PLAYING) {
                    mIsPageSelected = true;
                    mPlayingPresenter.setCurrentFragment(
                            MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
                    ((MediaFragment) fragment).showHideMediaTab(true);
                }
            }
        }
        if (mContext != null) {
            mContext.registerReceiver(mSxmNotificationReceiver, new IntentFilter(
                    SiriusXmConstants.ACTION_POPUP_SWITCH_SCREEN_SETTINGS));
        }
        if (mPlayingPresenter.getReplayToggleState()) {
            showReplayControlsLastMode();
        } else {
            addSeekbarControlFragment();
            removeBackgroundColor();
        }
    }

    /**
     * @brief Fragment Lifecycle method onAttach.
     * @param context : Context object.
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_FRAGMENT_ON_ATTACH);
        TraceLog.log(Log.DEBUG, TAG, "onAttach");
    }

    /**
     * @brief Android lifecycle function onPause
     */
    @Override
    public void onPause() {
        super.onPause();
        mIsOnPause = true;
        TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataAndPlaybackControlFragment : onPause");
        if (mContext != null) {
            mContext.unregisterReceiver(mSxmNotificationReceiver);
        }
        if (mSiriusxmRelatedContentFragment != null) {
            mSiriusxmRelatedContentFragment.dismiss();
        }
    }

    /**
     * @brief Android lifecycle function onDestroy
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mIsPageSelected = false;
        ExternalInputKeyServiceManager.getInstance().unRegisterSiriusXmSeekKeys();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_FRAGMENT_ON_DESTROY);
        if (mPlayingPresenter != null) {
            mPlayingPresenter.killTimer();
            mPlayingPresenter.cancelRelatedAsyncTask();
        }
        TraceLog.log(Log.DEBUG, TAG, "onDestroy");
    }

    /**
     * @brief Siriusxm playing page selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        mIsPageSelected = true;
        if (mPlayingPresenter != null) {
            String status = "SiriusxmMetadataAndPlayBackControlFragment : onPageSelected "
                    + mPlayingPresenter.getCurrentFragment();
            TraceLog.log(Log.INFO, TAG, status);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
            mPlayingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
        } else {
            TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataAndPlayBackControlFragment : mPlayingPresenter null");
        }
        if (!mIsOnPause) {
            // Register Seek hard keys only when onPause is not triggered.
            // mIsOnPause use: onPageSelected() is triggered after onMediaPause().
            ExternalInputKeyServiceManager.getInstance().registerSiriusXmSeekKeys();
        }
        if (mSiriusxmMetadataFragment != null) {
            mSiriusxmMetadataFragment.onPageSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Siriusxm playing page unselected.
     */
    @Override
    public void onPageUnSelected() {
        mIsPageSelected = false;
        ExternalInputKeyServiceManager.getInstance().unRegisterSiriusXmSeekKeys();
        if (mSiriusxmMetadataFragment != null) {
            mSiriusxmMetadataFragment.onPageUnSelected();
        }
    }

    /**
     * @brief Function used to call addMetadataFragment, addSeekbarControlFragment and addPlaybackControlFragment
     */
    private void addFragments() {
        addMetadataFragment();
        if (mPlayingPresenter.getReplayToggleState()) {
            mPlayHeadControlVisibility = true;
            addPlaybackControlFragment(true);
            setBackgroundColor();
        } else {
            addSeekbarControlFragment();
            removeBackgroundColor();
        }
    }

    /**
     * @brief Function used to add Metadata Fragment to the playing SiriusXM view.
     */
    private void addMetadataFragment() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_FRAGMENT_ADD_META_DATA_FRAGMENT);
        mSiriusxmMetadataFragment = new SiriusxmMetadataFragment();
        DirectTuneCallback directTuneCallback = this;
        Bundle bundle = new Bundle();
        bundle.putParcelable(MediaConstants.BUNDLE_PARCEL_KEY, mLinearTunerCallback);
        bundle.putParcelable(MediaConstants.BUNDLE_DIRECT_TUNE_PARCEL_KEY, directTuneCallback);
        mSiriusxmMetadataFragment.setArguments(bundle);
        FragmentTransaction fragmentTransaction
                = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_metadata_container,
                mSiriusxmMetadataFragment, SiriusxmMetadataFragment.class.getSimpleName())
                .commitAllowingStateLoss();
        mSiriusxmMetadataFragment.setSuppressListener(this);
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to add seekbar Control Fragment to the playing Siriusxm View.
     *        LinearTunerCallback instance is passed to SxmTuneControlFragment
     */
    @Override
    public void addSeekbarControlFragment() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_FRAGMENT_ADD_SEEK_BAR_CONTROL_FRAGMENT);
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.frame_layout_seek_control_container);
        if (fragment instanceof SiriusxmTuneControlFragment) {
            return;
        } else {
            mSiriusxmTuneControlFragment = new SiriusxmTuneControlFragment();
            DirectTuneCallback directTuneCallback = this;
            Bundle bundle = new Bundle();
            bundle.putParcelable(MediaConstants.BUNDLE_PARCEL_KEY, mLinearTunerCallback);
            bundle.putParcelable(MediaConstants.BUNDLE_DIRECT_TUNE_PARCEL_KEY, directTuneCallback);
            mSiriusxmTuneControlFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_seek_control_container,
                    mSiriusxmTuneControlFragment, SiriusxmTuneControlFragment
                            .class.getSimpleName()).commitAllowingStateLoss();
            mPlayingPresenter.setReplayToggleState(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Playback Control Fragment to the playing Siriusxm View.
     * @param isFromLastMode : Is calling from last mode or not.
     */
    private void addPlaybackControlFragment(boolean isFromLastMode) {
        TraceLog.entryLog();
        mSiriusxmPlaybackControlFragment = new SiriusxmPlaybackControlFragment();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_FRAGMENT_ADD_PLAY_BACK_CONTROL_FRAGMENT);
        Bundle bundle = new Bundle();
        DirectTuneCallback directTuneCallback = this;
        bundle.putBoolean(MediaConstants.BUNDLE_PLAYHEAD_CONTROL_STATUS, mPlayHeadControlVisibility);
        bundle.putParcelable(MediaConstants.BUNDLE_PARCEL_KEY, mLinearTunerCallback);
        bundle.putParcelable(MediaConstants.BUNDLE_PLAYHEAD_TOUCH_STATUS, this);
        bundle.putParcelable(MediaConstants.BUNDLE_DIRECT_TUNE_PARCEL_KEY, directTuneCallback);
        mSiriusxmPlaybackControlFragment.setArguments(bundle);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_seek_control_container, mSiriusxmPlaybackControlFragment)
                .commitAllowingStateLoss();
        mPlayingPresenter.setPlaybackPressed(true);
        if (!isFromLastMode && mSiriusxmPlaybackProgress != null) {
            mSiriusxmPlaybackProgress.onClickPlaybackControl();
            mPlayingPresenter.killTimer();
            mPlayingPresenter.startTimer();
        }
        mPlayingPresenter.setReplayToggleState(true);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the click of replay button.
     * @param view : View object.
     */
    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        if (viewId == R.id.relative_layout_sxm_replay_container) {
            if (SystemClock.elapsedRealtime() - mTimeTakenLastClick
                    < SiriusXmConstants.SXM_TOGGLE_SWITCH_DELAY) {
                TraceLog.log(Log.INFO, TAG, "SiriusxmMetaDataFragment : return");
                return;
            }
            mTimeTakenLastClick = SystemClock.elapsedRealtime();
            togglePlaybackControlFragment();
        } else if (viewId == R.id.btn_siriusxm_replay) {
            mPlayingPresenter.showSubscriptionModal();
        } else if (viewId == R.id.linear_layout_related) {
            onRelativeButtonClick();
        } else if (viewId == R.id.relative_layout_contextual_btn) {
            mPlayingPresenter.showSubscriptionModal();
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Replay button click not handled");
        }
    }

    /**
     * @brief Method to handle the click of replay button for playback control fragment.
     */
    private void togglePlaybackControlFragment() {
        TraceLog.exitLog();
        Fragment fragmentInFrame = getChildFragmentManager().findFragmentById(R.id
                .frame_layout_seek_control_container);
        if (fragmentInFrame instanceof SiriusxmPlaybackControlFragment) {
            addSeekbarControlFragment();
            mPlayingPresenter.killTimer();
            removeProgressBar();
            removeBackgroundColor();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "click to removed progress bar");
        } else if (fragmentInFrame instanceof SiriusxmTuneControlFragment) {
            addPlaybackControlFragment(false);
            setBackgroundColor();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "click to add progress bar");
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_FRAGMENT_ONCLICK_FRAGMENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to called when relative button is clicked
     */
    private void onRelativeButtonClick() {
        TraceLog.entryLog();
        if (mIsRelatedEnable) {
            if (getFragmentManager() != null) {
                mSiriusxmRelatedContentFragment = SiriusxmRelatedContentFragment
                        .initSiriusRelatedContent(getFragmentManager());
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ONCLICK_CLICK_NOT_HANDLED);
            }
        } else {
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to disable the related button.
     */
    public void disableRelated() {
        TraceLog.entryLog();
        if (mRelatedText != null && mContext != null) {
            mRelatedText.setEnabled(false);
            mImageRelatedLayout.setEnabled(false);
            mIsRelatedEnable = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable the related button.
     */
    public void enableRelated() {
        TraceLog.entryLog();
        if (!mLoadingStatus) {
            if (mRelatedText != null && mContext != null) {
                mRelatedText.setEnabled(true);
                mImageRelatedLayout.setEnabled(true);
                mIsRelatedEnable = true;
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to show replay buttons according to the value of replay last mode.
     */
    private void showReplayControlsLastMode() {
        Fragment fragmentInFrame = getChildFragmentManager().findFragmentById(R.id
                .frame_layout_seek_control_container);
        if (fragmentInFrame instanceof SiriusxmTuneControlFragment) {
            addPlaybackControlFragment(true);
            setBackgroundColor();
        }
    }

    /**
     * @brief Method to set the background color for the replay text.
     */
    private void setBackgroundColor() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_FRAGMENT_SET_BACKGROUND_COLOR);
        if ((mReplayText != null) && (mContext != null) && (mReplayLayout != null)) {
            mReplayText.setSelected(true);
            mReplayLayout.setSelected(true);
            mReplayText.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_media_sxm_replay_bt_selected_fg_text_color_1));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove the background color for the replay text.
     */
    @Override
    public void removeBackgroundColor() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_FRAGMENT_REMOVE_BACKGROUND_COLOR);
        if ((mReplayText != null) && (mContext != null) && (mReplayLayout != null)) {
            mReplayText.setSelected(false);
            mReplayLayout.setSelected(false);
            mReplayText.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_media_sxm_replay_bt_fg_text_color_1));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show the subscribe button.
     */
    @Override
    public void showSubscribeButton() {
        if (mSubscribeButton != null) {
            mSubscribeButton.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to hide subscribe button.
     */
    @Override
    public void hideSubscribeButton() {
        TraceLog.entryLog();
        if (mSubscribeButton != null) {
            mSubscribeButton.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     *@brief Method to set related button visibility.
     *@param isEnabled : Status of button enabled or disabled.
     */
    @Override
    public void showRelatedIcon(boolean isEnabled) {
        TraceLog.entryLog();
        if (mSiriusxmMetadataFragment != null) {
            if (isEnabled) {
                mSiriusxmMetadataFragment.hideSubscribeButton();
                enableRelated();
            } else {
                mSiriusxmMetadataFragment.showSubscribeButton();
                disableRelated();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove progress bar fragment from Now PLaying fragment.
     */
    @Override
    public void removeProgressBar() {
        if (mSiriusxmPlaybackProgress != null) {
            mSiriusxmPlaybackProgress.removeProgressBar();
        }

    }

    /**
     * @brief Method used for switch mange notification tab.
     * @param position : Tab position.
     * @param clickFrom : It represent the current page artist/sports.
     */
    public void navigateToManageNotification(int position, int clickFrom) {
        TraceLog.entryLog();
        SiriusxmNowPlayingFragment siriusxmNowPlayingFragment = (SiriusxmNowPlayingFragment) getParentFragment();
        if (siriusxmNowPlayingFragment != null) {
            siriusxmNowPlayingFragment.navigateToManageNotification(position, clickFrom);
        } else {
            TraceLog.log(Log.INFO, TAG, "navigateToManageNotification: SiriusxmNowPlayingFragment null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable play head controls based on the status.
     * @param status : True to enable and false to disable.
     */
    @Override
    public void enablePlayHead(boolean status) {
        mPlayHeadControlVisibility = status;
        if (mSiriusxmPlaybackControlFragment != null) {
            if (status) {
                mSiriusxmPlaybackControlFragment.enablePlayHeadControls();
            } else {
                mSiriusxmPlaybackControlFragment.disablePlayHeadControls();
            }
        }

    }

    /**
     * @brief Method to update replay button based on the status.
     * @param status : True to enable and false to disable.
     */
    @Override
    public void updateReplayButton(boolean status) {
        TraceLog.log(Log.INFO, TAG, "updateReplayButton:status " + status);
        if (!status) {
            mReplayLayout.setEnabled(false);
            mReplayText.setSelected(false);
            mReplayText.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_media_sxm_replay_bt_disabled_fg_text_color_1));
            TraceLog.log(Log.INFO, TAG, "updateReplayButton:mLoadingStatus " + mLoadingStatus);
            mLoadingStatus = true;
        } else {
            mReplayLayout.setEnabled(true);
            mReplayText.setSelected(true);
            if (mPlayingPresenter.getReplayToggleState()) {
                mReplayText.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_media_sxm_replay_bt_selected_fg_text_color_1));
            } else {
                mReplayText.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_media_sxm_replay_bt_fg_text_color_1));
            }
            TraceLog.log(Log.INFO, TAG, "updateReplayButton:mLoadingStatus " + mLoadingStatus);
            mLoadingStatus = false;
        }
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            if (status) {
                int subscriptionStatus = ServiceInterfaceManager.getInstance().getSiriusHmiData()
                        .getSubscriptionStatus();
                if (subscriptionStatus == SiriusxmConstants.SubscriptionStatus.SUBSCRIBED) {
                    enableRelated();
                } else {
                    disableRelated();
                }
            } else {
                disableRelated();
            }
        }
    }

    /**
     * @brief Method to notify playing fragment.
     */
    @Override
    public void notifyPlayheadTouch() {
        TraceLog.entryLog();
        if (mSiriusxmPlaybackProgress != null) {
            mSiriusxmPlaybackProgress.onClickPlaybackControl();
            mPlayingPresenter.killTimer();
            mPlayingPresenter.startTimer();
        }
        TraceLog.exitLog();
    }

    /**
     *@brief Method to get the screen size.
     */
    public int getScreenSize() {
        return ScreenResolution.getInstance(getContext()).getScreenSize();
    }

    /**
     * @brief Callback method for Parcelable.
     *        Implementation not needed.
     */
    @Override
    public int describeContents() {
        return MediaConstants.CONST_ZERO;
    }

    /**
     * @brief Callback method for Parcelable.
     *        Implementation not needed.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        // Implementation not required.
    }

    /**
     * @brief Method to set the background image while exiting linear tuner.
     */
    public void setBackgroundOnExit() {
        if (mSiriusxmMetadataFragment != null) {
            mSiriusxmMetadataFragment.setBackgroundOnExit();
        }
    }

    /**
     * @brief Method to remove the background image and lineratuner hide status while launching linear tuner.
     */
    public void linearTunerFragmentCreated() {
        if (mSiriusxmMetadataFragment != null) {
            mSiriusxmMetadataFragment.removeBackgroundImage(false);
            ServiceInterfaceManager.getInstance().getMediaHmiData().setLinearTunerShownStatus(true);
        }
    }

    /**
     * @brief Method to set the background image and lineratuner show status while launching linear tuner.
     */
    public void linearTunerFragmentDestroyed() {
        if (mSiriusxmMetadataFragment != null) {
            mSiriusxmMetadataFragment.showBackgroundImage(true);
            ServiceInterfaceManager.getInstance().getMediaHmiData().setLinearTunerShownStatus(false);
        }
    }

    /**
     * @brief This method will notify the related channel list.
     * @param channelInfoList : The list containing the details of related channels.
     */
    @Override
    public void onNotifyRelatedChannelList(List<ChannelInfo> channelInfoList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SCB onNotifyRelatedChannelList: " + (mSiriusxmRelatedContentFragment != null)
                + "visibility" + (mSiriusxmRelatedContentFragment != null
                && mSiriusxmRelatedContentFragment.isVisible()));
        mLogUtility.info(SiriusxmHmiLogIds
                .SXM_META_DATA_PLAYBACK_FRAGMENT_ON_NOTIFY_RELATED_CHANNEL_LIST_ENTRY);
        if (channelInfoList != null) {
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) && mSiriusxmRelatedContentFragment != null) {
                mSiriusxmRelatedContentFragment.onNotifyRelatedChannelList(channelInfoList);
                int channelSize = channelInfoList.size();
                TraceLog.log(Log.INFO, TAG, "Channel info size " + channelSize);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ON_NOTIFY_RELATED_CHANNEL_LIST_SIZE,
                        "SxmMetadataPlaybackControlFragment" + channelSize);
            } else {
                mSiriusxmMetadataFragment.onNotifyRelatedChannelList(channelInfoList);
                TraceLog.log(Log.INFO, TAG, "mSiriusxmRelatedContentFragment or channelInfoList is null");
                mLogUtility.info(SiriusxmHmiLogIds
                        .SXM_META_DATA_PLAYBACK_FRAGMENT_ON_NOTIFY_RELATED_CHANNEL_LIST_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "sxmScreenNavigationEvent" + screen);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_SCREEN_NAVIGATION_EVENT,
                "SxmMetadataPlaybackControlFragment :" + screen);
        switch (screen) {
            case SiriusxmConstants.Screen.NOW_PLAYING:
                if (mSiriusxmRelatedContentFragment != null
                        && mSiriusxmRelatedContentFragment.isAdded()) {
                    mSiriusxmRelatedContentFragment.dismissDialog();
                }
                break;

            case SiriusxmConstants.Screen.DIRECT_TUNER:
                break;

            case SiriusxmConstants.Screen.LINEAR_TUNER:
                break;

            case SiriusxmConstants.Screen.RECOMMENDED:
                break;

            case SiriusxmConstants.Screen.DIAL_PHONE:
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify antenna state change.
     * @param isAntennaAvailable : Check if antenna is available.
     */
    @Override
    public void onNotifyAntennaStateEvent(Boolean isAntennaAvailable) {
        TraceLog.entryLog();
        if (mSiriusxmRelatedContentFragment != null) {
            mSiriusxmRelatedContentFragment.onAdapterChange();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    @Override
    public void onNotifyLogoUpdateEvent(int logoItemType) {
        if (mSiriusxmRelatedContentFragment != null
                && mSiriusxmRelatedContentFragment.isVisible()) {
            mSiriusxmRelatedContentFragment.onNotifyLogoUpdateEvent();
        }
    }

    /**
     * @brief This method is to add DirectTuneFragment.
     */
    @Override
    public void addDirectTune() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE);
        if (SystemClock.elapsedRealtime() - mLastClickTime
                < MediaConstants.SXM_DIRECT_TUNE_BUTTON_CLICK_INTERVAL) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_CLICK_REJECTED);
            TraceLog.log(Log.INFO, TAG, "addDirectTune : return");
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();
        FragmentManager fragmentManager = getFragmentManager();
        if (fragmentManager != null) {
            TraceLog.log(Log.INFO, TAG, "addDirectTune : fragmentManager is not null");
            Fragment dialogFragment = fragmentManager.findFragmentByTag(TAG);
            if (dialogFragment == null) {
                TraceLog.log(Log.INFO, TAG, "addDirectTune : dialogFragment is not null");
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                mSiriusxmDirectTuneFragment = new SiriusxmDirectTuneFragment();
                mSiriusxmDirectTuneFragment.show(fragmentTransaction, TAG);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_DIALOG_FRAGMENT_NOT_NULL);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_FRAGMENT_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify direct tune when metadata of selected channel changes.
     * @param metaData : Metadata information.
     */
    @Override
    public void onNotifyDirectTuneLiveMetaData(MetaData metaData) {
        if (mSiriusxmDirectTuneFragment != null && isAdded()) {
            if (metaData != null) {
                mSiriusxmDirectTuneFragment
                        .updateNewMetadataView(SiriusxmUtils.textWrapper(metaData.getArtistName(),
                                SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT),
                                SiriusxmUtils.textWrapper(metaData.getTrackName(),
                                        SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT));
            } else {
                mSiriusxmDirectTuneFragment
                        .updateNewMetadataView(MediaConstants.EMPTY_STRING, MediaConstants.EMPTY_STRING);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_FRAGMENT_MANAGER_NULL,
                    "onNotifyDirectTuneLiveMetaData() : Direct tune fragment is null ");
        }
    }

    /**
     * @brief This method is called to notify channel list info change event.\
     */
    @Override
    public void onNotifyChannelListChange() {
        TraceLog.log(Log.INFO, TAG, "MetadataPlayback : onNotifyChannelListChange");
        if (mSiriusxmDirectTuneFragment != null && mSiriusxmDirectTuneFragment.isAdded()) {
            mSiriusxmDirectTuneFragment.onNotifyChannelListChange();
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "direct tune not added");
        }
    }

    /**
     * @brief This method is called to notify Logo update event.
     */
    @Override
    public void onNotifyDirectTuneLogoUpdateEvent() {
        TraceLog.log(Log.INFO, TAG, "MetadataPlayback : onNotifyDirectTuneLogoUpdateEvent");
        if (mSiriusxmDirectTuneFragment != null && mSiriusxmDirectTuneFragment.isVisible()) {
            mSiriusxmDirectTuneFragment.onNotifyLogoUpdateEvent();
        }
    }

    /**
     * @brief This method is to dismiss DirectTuneFragment.
     */
    @Override
    public void dismissDirectTune() {
        if (mSiriusxmDirectTuneFragment != null && mSiriusxmDirectTuneFragment.isAdded()) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_METADATA_AND_PLAYBACK_FRAGMENT_DISMISS_DIREC_TUNE);
            mSiriusxmDirectTuneFragment.dismiss();
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "direct tune not added");
        }
    }

    /**
     * @brief This method will notify the signal is available or not.
     * @param availability : Boolean availability true or false.
     */
    @Override
    public void onNotifySignalStateChangeEvent(boolean availability) {
        TraceLog.log(Log.INFO, TAG, "MetadataPlayback : onNotifySignalStateChangeEvent");
        if (mSiriusxmDirectTuneFragment != null && isAdded()) {
            mSiriusxmDirectTuneFragment.onNotifySignalStateChangeEvent(availability);
        } else {
            mLogUtility.warn(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_ON_NOTIFY_SIGNAL_STATE_DIRECT_TUNE_NULL);
        }

        if (mSiriusxmRelatedContentFragment != null) {
            mSiriusxmRelatedContentFragment.onNotifySignalStateChangeEvent(availability);
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.log(Log.INFO, TAG, "SiriusxmDirectTuneFragment onTuneKnobBrowseEnter ");
        if (mPlayingPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_DIRECT_TUNE_FRAGMENT) {
            if (mSiriusxmDirectTuneFragment != null && isAdded()) {
                mSiriusxmDirectTuneFragment.onTuneKnobBrowseEnter();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_FRAGMENT_MANAGER_NULL,
                        "onTuneKnobBrowseEnter: SiriusxmDirectTuneFragment is null");
            }
        } else if (mPlayingPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_RELATED_FRAGMENT) {
            TraceLog.log(Log.INFO, TAG, "SiriusxmRelatedFragment onTuneKnobBrowseEnter ");
            if (mSiriusxmRelatedContentFragment != null && isAdded()) {
                mSiriusxmRelatedContentFragment.onTuneKnobBrowseEnter();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onTuneKnobBrowseEnter : SiriusxmRelatedFragment instance is null");
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataPlaybackFragment onTuneKnobScrolledLeft: "
                + mPlayingPresenter.getCurrentFragment());
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_TUNE_LEFT,
                mPlayingPresenter.getCurrentFragment());
        mHardKeyDirection = SiriusxmConstants.HardKeyDirection.PREVIOUS;
        tuneScrollToRightOrLeft(stepSize, mHardKeyDirection);

    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataPlaybackFragment onTuneKnobScrolledRight: "
                + mPlayingPresenter.getCurrentFragment());
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_TUNE_RIGHT,
                mPlayingPresenter.getCurrentFragment());
        mHardKeyDirection = SiriusxmConstants.HardKeyDirection.NEXT;
        tuneScrollToRightOrLeft(stepSize, mHardKeyDirection);
    }

    /**
     * @brief Method to do hardkey tune right/left functionality.
     * @param stepSize          : Rotated step size of tune knob.
     * @param hardKeyDirection  : Tune knob direction (towards left/right).
     */
    private void tuneScrollToRightOrLeft(int stepSize, int hardKeyDirection) {
        String status;
        if (mSiriusxmTuneControlFragment != null) {
            if (mIsPageSelected) {
                // CACDF-80604. Set only if NowPlay fragment is visible.
                boolean isLinearTunerShown = ServiceInterfaceManager.getInstance().getMediaHmiData()
                        .getLinearTunerStatus();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_LINEAR_TUNER_SHOWN, isLinearTunerShown);
                if ((mPlayingPresenter.getCurrentFragment() == MediaConstants.FragmentsTag
                        .SXM_FORYOU_FRAGMENT || mPlayingPresenter
                        .getCurrentFragment() == MediaConstants.FragmentsTag.PRESET_FRAGMENT)
                && !isLinearTunerShown) {
                    status = "SiriusxmMetadataAndPlaybackControlFragment : tuneScrollToRightOrLeft "
                            + mPlayingPresenter.getCurrentFragment() + "Linear Tuner" + isLinearTunerShown;
                    TraceLog.log(Log.INFO, TAG, status);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
                    mPlayingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
                }
            }
            switch (hardKeyDirection) {
                case SiriusxmConstants.HardKeyDirection.NEXT:
                    if (mPlayingPresenter.getCurrentFragment()
                            == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) {
                        status = "SxmMetadataAndPlaybackControlFragment hardKeyDirection "
                                + mPlayingPresenter.getCurrentFragment();
                        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
                        mSiriusxmTuneControlFragment.navigateToPlayingFragment(MediaConstants.CONST_NEXT_CHANNEL_MODE);
                    } else if (mPlayingPresenter.getCurrentFragment()
                            == MediaConstants.FragmentsTag.SXM_DIRECT_TUNE_FRAGMENT) {
                        onTuneKnobScrollRightForDirectTune(stepSize);
                    } else if (mPlayingPresenter.getCurrentFragment()
                            == MediaConstants.FragmentsTag.SXM_RELATED_FRAGMENT) {
                        onTuneKnobScrollRightForRelated(stepSize);
                    } else if (mPlayingPresenter.getCurrentFragment()
                            == MediaConstants.FragmentsTag.SOURCE_FRAGMENT) {
                        onTuneKnobScrolledForSource(SiriusxmConstants.HardKeyDirection.NEXT, stepSize);
                    } else {
                        TraceLog.log(Log.INFO, TAG,
                                "SiriusxmMetadataAndPlaybackControlFragment onTuneKnobScrolledRight is null");
                    }
                    break;
                case SiriusxmConstants.HardKeyDirection.PREVIOUS:
                    if (mPlayingPresenter.getCurrentFragment()
                            == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) {
                        status = "SiriusxmMetadataAndPlaybackControlFragment : hardKeyDirection : PREVIOUS";
                        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
                        mSiriusxmTuneControlFragment.navigateToPlayingFragment(MediaConstants.CONST_PREV_CHANNEL_MODE);
                    } else if (mPlayingPresenter.getCurrentFragment()
                            == MediaConstants.FragmentsTag.SXM_DIRECT_TUNE_FRAGMENT) {
                        onTuneKnobScrollLeftForDirectTune(stepSize);
                    } else if (mPlayingPresenter.getCurrentFragment()
                            == MediaConstants.FragmentsTag.SXM_RELATED_FRAGMENT) {
                        onTuneKnobScrollLeftForRelated(stepSize);
                    } else if (mPlayingPresenter.getCurrentFragment()
                            == MediaConstants.FragmentsTag.SOURCE_FRAGMENT) {
                        onTuneKnobScrolledForSource(SiriusxmConstants.HardKeyDirection.PREVIOUS, -(stepSize));
                    } else {
                        TraceLog.log(Log.INFO, TAG,
                                "SiriusxmMetadataAndPlaybackControlFragment onTuneKnobScrolledLeft is null");
                    }
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "NowPlay Tune scroll invalid entry");
                    break;
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_FRAGMENT_MANAGER_NULL,
                    "SiriusxmTuneControlFragment instance is null");
        }
    }

    /**
     * @brief Method to perform tune knob operation in Source tab.
     * @param direction : Direction of scroll.
     * @param stepSize : Scroll step size.
     */
    private void onTuneKnobScrolledForSource(int direction, int stepSize) {
        mPlayingPresenter.tuneChannelWithStep(direction, stepSize);
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrollLeftForDirectTune(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "SiriusxmDirectTuneFragment onTuneKnobScrolledLeft ");
        String status = "onTuneKnobScrollLeftForDirectTune" + stepSize;
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
        if (mSiriusxmDirectTuneFragment != null && isAdded() && isVisible()) {
            mSiriusxmDirectTuneFragment.onTuneKnobScrolledLeft(stepSize);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_FRAGMENT_MANAGER_NULL,
                    "onTuneKnobScrollLeftForDirectTune: SiriusxmDirectTuneFragment is null");
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrollRightForDirectTune(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "SiriusxmDirectTuneFragment onTuneKnobScrolledRight ");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "SiriusxmDirectTuneFragment "
                + "onTuneKnobScrollRightForDirectTune");
        if (mSiriusxmDirectTuneFragment != null && isAdded() && isVisible()) {
            mSiriusxmDirectTuneFragment.onTuneKnobScrolledRight(stepSize);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_FRAGMENT_MANAGER_NULL,
                    "onTuneKnobScrollRightForDirectTune: SiriusxmDirectTuneFragment is null");
        }
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     * @param presetKey : Preset key of the selected preset.
     * @param band : Band of the selected preset.
     */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int
            band) {
        if (mSiriusxmDirectTuneFragment != null && mSiriusxmDirectTuneFragment.isAdded() && isVisible()) {
            mSiriusxmDirectTuneFragment.onPresetButtonPressed(index, stationIdInfo, presetKey, band);
            TraceLog.log(Log.INFO, TAG, "onPresetButtonPressed" + index);
        } else {
            TraceLog.log(Log.INFO, TAG, "Direct tune is null");
        }
    }

    /**
     * @brief Method to notify related list API error.
     */
    @Override
    public void onNotifyRelatedListApiError() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SMPF onNotifyRelatedListApiError call, visibility: "
                + (mSiriusxmRelatedContentFragment != null && mSiriusxmRelatedContentFragment.isVisible()));
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) && mSiriusxmRelatedContentFragment != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_UPDATE_RELATED_AFTER_API_ERROR_CALL,
                    "SxmMetadataPlaybackControlFragment");
            mSiriusxmRelatedContentFragment.onNotifyRelatedListApiError();
        } else {
            mSiriusxmMetadataFragment.onNotifyRelatedListApiError();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void onTuneKnobScrollRightForRelated(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "SiriusxmRelatedContentFragment onTuneKnobScrolledRight ");
        if (mSiriusxmRelatedContentFragment != null && mSiriusxmRelatedContentFragment.isVisible()) {
            mSiriusxmRelatedContentFragment.onHardKeyScrolledRight(stepSize);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_FRAGMENT_MANAGER_NULL,
                    "onTuneKnobScrollRightForRelated: SiriusxmRelatedContentFragment is null");
        }
    }

    /**
     * @brief  Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void onTuneKnobScrollLeftForRelated(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "SiriusxmRelatedContentFragment onTuneKnobScrolledLeft ");
        if (mSiriusxmRelatedContentFragment != null && mSiriusxmRelatedContentFragment.isVisible()) {
            mSiriusxmRelatedContentFragment.onHardKeyScrolledLeft(stepSize);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_FRAGMENT_MANAGER_NULL,
                    "onTuneKnobScrollLeftForRelated: SiriusxmRelatedContentFragment is null");
        }
    }

    /**
     * Interface for performing team selection from list.
     */
    public interface ISiriusxmPlaybackProgress extends Parcelable {

        /**
         * @brief Method to handle click from SiriusxmMetadataAndPlaybackControlFragment to PlayingFragment.
         */
        void onClickPlaybackControl();

        /**
         * @brief Method to remove progress bar fragment from Now PLaying fragment.
         */
        void removeProgressBar();
    }
}