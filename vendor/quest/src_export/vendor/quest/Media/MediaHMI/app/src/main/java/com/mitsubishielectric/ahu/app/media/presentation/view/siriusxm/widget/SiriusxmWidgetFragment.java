/**
 * @file      SiriusxmWidgetFragment.java
 * @brief     This file contains the implementation of the siriusxm widget fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhijith
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.widget;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.RemoteException;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IMixedPresetPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.MixedPresetPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmProgressBarPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmProgressBarPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaView;
import com.mitsubishielectric.ahu.app.media.presentation.view.WidgetNowPlayFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IMixedPresetView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.widgets.WidgetPopupPresetContainerActivity;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmMetadataView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmPlaybackControlView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmProgressBarView;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.IOException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
* @brief Implementation for SiriusxmWidgetFragment class.
*/
public class SiriusxmWidgetFragment extends MeaaFragment implements View.OnClickListener,
        View.OnLongClickListener, ISiriusxmMetadataView, ISiriusxmPlaybackControlView, IMediaView,
        ISiriusxmProgressBarView, IMixedPresetView {

    /**
     * Constant for keeping invalid radio band
     */
    private static final int INVALID_RADIO_BAND = -1;

    /**
     * Constant for keeping the Radio band Am.
     */
    private static final String BAND_AM = "AM";

    /**
     * Constant for keeping the Radio band Fm.
     */
    private static final String BAND_FM = "FM";

    /**
     * Constant for keeping the DAB.
     */
    private static final String DAB = "DAB";

    /**
     * Constant for keeping sxm miniwidget height.
     */
    private static final int TWENTYFIVE_WIDGET_HEIGHT = 475;

    /**
     * Variable to store object of IMediaPresenter interface.
     */
    private IMediaPresenter mMediaPresenter;

    /**
     * Variable to contain ISiriusxmMetadataPresenter interface.
     */
    private ISiriusxmMetadataPresenter mSiriusxmMetadataPresenter;

    /**
     * Variable to contain ISiriusxmPlaybackControlPresenter interface.
     */
    private ISiriusxmPlaybackControlPresenter mSiriusxmPlaybackControlPresenter;

    /**
     * Variable to store object of ISiriusxmPlaybackControlPresenter.
     */
    private ISiriusxmProgressBarPresenter mSiriusxmProgressBarPresenter;

    /**
     * Interface of IMixedPresetPresenter.
     */
    private IMixedPresetPresenter mMixedPresetPresenter;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Image view to store siriusxm album art.
     */
    private ImageView mAlbumArt;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Text view to store siriusxm track name.
     */
    private TextView mTrackName;

    /**
     * Text view to store siriusxm artist name.
     */
    private TextView mArtistName;

    /**
     * R1TextView to store siriusxm sports pxp game score.
     */
    private TextView mTextViewSportsScore;

    /**
     * R1TextView to store siriusxm sports pxp game time.
     */
    private TextView mTextViewSportsGameTime;

    /**
     * R1ImageView to keep siriusxm sports pxp home team logo.
     */
    private ImageView mImageViewSportsHomeLogo;

    /**
     * R1TextView to store siriusxm sports pxp home abbreviation text.
     */
    private TextView mTextViewSportsHomeText;

    /**
     * R1ImageView to keep siriusxm sports pxp visitor team logo.
     */
    private ImageView mImageViewSportsVisitorLogo;

    /**
     * RelativeLayout to store siriusxm control layout.
     */
    private RelativeLayout mRelativeLayoutPlaybackControlSiriusContainer;

    /**
     * RelativeLayout to store siriusxm channel control layout.
     */
    private RelativeLayout mRelativeLayoutSiriusxmTuneControlContainer;

    /**
     * R1TextView to store siriusxm sports pxp visitor abbreviation text.
     */
    private TextView mTextViewSportsVisitorText;

    /**
     * Variable to store Siriusxm progress text.
     */
    private TextView mTextProgressTime;

    /**
     * Variable to store siriusxm progress bar.
     */
    private SeekBar mSeekBar;

    /**
     * Variable to store next button image view.
     */
    private ImageView mNextButton;

    /**
     * Variable to store next button layout.
     */
    private RelativeLayout mNextButtonLayout;

    /**
     * Variable to store previous button image view.
     */
    private ImageView mPrevButton;

    /**
     * Variable to store previous button layout.
     */
    private RelativeLayout mPrevButtonLayout;

    /**
     * Variable to store live text.
     */
    private TextView mTextLivePoint;

    /**
     * Variable to store live text layout.
     */
    private RelativeLayout mLivePointLayout;

    /**
     * Variable to store play icon.
     */
    private ImageView mPlayButton;

    /**
     * Variable to store the status of Forward controls.
     */
    private boolean mForwardEnable = true;

    /**
     * Variable to store the status of Backward controls.
     */
    private boolean mBackWardEnable = true;

    /**
     * Variable to store the status of Live controls.
     */
    private boolean mLiveEnable = true;

    /**
     * Variable to store the status of Play controls.
     */
    private boolean mPlayEnable = true;

    /**
     * Variable to store the visibility status of play control layout.
     */
    private boolean mIsVisibleReplay = false;

    /**
     * Variable to store CountDownTimer.
     */
    private CountDownTimer mCountDownTimer;

    /**
     * LinearLayout to keep normal broadcast layout.
     */
    private LinearLayout mLinearLayoutNormal;

    /**
     * R1RelativeLayout to keep sports pxp broadcast layout.
     */
    private RelativeLayout mRelativeLayoutSports;

    /**
     * RelativeLayout to keep progress bar layout.
     */
    private RelativeLayout mProgressBarLayout;

    /**
     * Variable to store channel logo.
     */
    private ImageView mChannelLogo;

    /**
     * Variable to store channel logo uri.
     */
    private Uri mChannelLogoUri;

    /**
     * Variable to store sports home logo uri.
     */
    private Uri mHomeLogoUri;

    /**
     * Variable to store sports visitor uri.
     */
    private Uri mVisitorLogoUri;

    /**
     * Variable to store preset layout container.
     */
    private LinearLayout mPresetLayout;

    /**
     * LinearLayout to switch to source widget screen
     */
    private LinearLayout mSourceSelectionLayout;

    /**
     * Variable to store preset hide/visible text.
     */
    private TextView mPresetControlText;

    /**
     * Variable to store preset arrow icon.
     */
    private ImageView mPresetArrowIcon;

    /**
     * Variable to store whether sxm is playing or pause.
     */
    private boolean mIsPlaying = true;

    /**
     * Text view to store channel number.
     */
    private TextView mChannelNumber;

    /**
     * RelativeLayout to store control layout container.
     */
    private RelativeLayout mControlLayout;

    /**
     * RelativeLayout to store replay layout container.
     */
    private RelativeLayout mReplayLayout;

    /**
     * Variable to store instance replay text
     */
    private TextView mReplayText;

    /**
     * Member variable to store preset data.
     */
    private List<PresetInfo> mPresetList = new ArrayList<>();

    /**
     * Member variable to store the first preset value.
     */
    private RelativeLayout mFirstPreset;

    /**
     * Member variable to store the second preset value.
     */
    private RelativeLayout mSecondPreset;

    /**
     * Member variable to store the third preset value.
     */
    private RelativeLayout mThirdPreset;

    /**
     * Variable to keep status if in current fragment.
     */
    private boolean mIsCurrentFrag = false;

    /**
     * To identify the showhide button status
     */
    private boolean mShowHide = false;

    /**
     * Variable to store instance of onResume.
     */
    private boolean mOnResume;

    /**
     * Boolean to check whether 25% widget or not.
     */
    private boolean mIsTwentyFiveWidget;

    /**
     * Boolean to indicate seven inch screen
     */
    private boolean mIsSeven;

    /**
     * Boolean to indicate play status
     */
    private boolean mPlayStatus = true;

    /**
     * Variable to store previous preset index.
     */
    private int mPreviousIndex = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store object of SiriusxmHmiChannelData.
     */
    private SiriusxmHmiChannelData mChannelContent;

    /**
     * Variable for storing the index of the long pressed item in mixed preset.
     */
    private int mLongPressItemIndex;

    /**
     * Variable to store the object of current channel info
     */
    private ChannelInfo mCurrentChannelInfo;

    /**
     * Variable to keep last received sxm cover art.
     */
    private Bitmap mSxmCoverArtBmp = null;

    /**
     * @brief Default constructor of SiriusxmWidgetFragment.
     */
    public SiriusxmWidgetFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mMediaPresenter = new MediaPresenterImpl(this);
        mSiriusxmMetadataPresenter = new SiriusxmMetadataPresenterImpl(this);
        mSiriusxmPlaybackControlPresenter = new SiriusxmPlaybackControlPresenterImpl(this);
        mSiriusxmProgressBarPresenter =
                new SiriusxmProgressBarPresenterImpl(this);
        mMixedPresetPresenter = new MixedPresetPresenterImpl(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreate.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!mMediaPresenter.isSiriusServiceBound()) {
            mMediaPresenter.initialize(getActivity(), MediaConstants.ApplicationType.MEDIA_WIDGET);
        }
        mSiriusxmMetadataPresenter.start();
        mSiriusxmPlaybackControlPresenter.start();
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  container : Object of ViewGroup.
     * @param  inflater  : Object of LayoutInflater.
     * @return View : View object.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        View view;
        int height = ((WidgetNowPlayFragment) getParentFragment()).getHeight();
        boolean isTenPointOneL = MediaUtils.isTenPointOneL(getActivity());

        TraceLog.log(Log.INFO, TAG, "Sxm widget oncreateview height" + height + " is 10.1l: "
                + isTenPointOneL);
        if (isTenPointOneL && (height > MediaConstants.CONST_ZERO
                && height <= TWENTYFIVE_WIDGET_HEIGHT)) {
            // Mini widget: Used only for 10.1L 25% widget
            view = inflater.inflate(R.layout.fragment_siriusxm_nowplay_mini_widget, container, false);
            mIsTwentyFiveWidget = true;
        } else {
            // Normal widget: Used for both 8.4 50% and 10.1L 50%
            view = inflater.inflate(R.layout.fragment_siriusxm_nowplay_widget, container, false);
        }
        mShowHide = MediaUtils.getHomePresetVisibility();
        mIsSeven = MediaUtils.isSeven(getActivity());
        mContext = view.getContext();
        initViewsAndListeners(view);
        mSxmCoverArtBmp = mSiriusxmMetadataPresenter.getSxmBackGround();
        mSiriusxmMetadataPresenter.onInitialiseView();
        if (!mMixedPresetPresenter.getHardKeyPressStatus() && !mMixedPresetPresenter.getPresetButtonPressStatus()) {
            mMixedPresetPresenter.setLowestIndexPreset(true);
        }
        if (mSiriusxmMetadataPresenter.getReplayToggleState()) {
            mIsVisibleReplay = true;
            mRelativeLayoutPlaybackControlSiriusContainer.setVisibility(View.VISIBLE);
            mRelativeLayoutSiriusxmTuneControlContainer.setVisibility(View.GONE);
            setBackgroundColor();
            mSiriusxmPlaybackControlPresenter.getCurrentPlayState();
            mSiriusxmPlaybackControlPresenter.getForwardButtonStatus();
        } else {
            mIsVisibleReplay = false;
            mRelativeLayoutPlaybackControlSiriusContainer.setVisibility(View.GONE);
            mRelativeLayoutSiriusxmTuneControlContainer.setVisibility(View.VISIBLE);
            removeBackgroundColor();
        }
        if (mContext != null) {
            mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        }
        boolean isEightPointFour = MediaUtils.isEightPointFour(getActivity());
        if (isEightPointFour || isTenPointOneL) {
            onPresetSwitchClick(mShowHide);
            mSourceSelectionLayout = view.findViewById(R.id.linear_layout_widget_source_selection_text);
            mSourceSelectionLayout.setOnClickListener(this);
        } else {
            TraceLog.log(Log.INFO, TAG, "isSeven");
        }
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        if (!mIsTwentyFiveWidget
                && (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
            mMixedPresetPresenter.start();
            // Save to Hmidata.
            List<PresetInfo> presetManagerInfoList = mMixedPresetPresenter.getPresetList();
            mMixedPresetPresenter.setPresetListToHmiData(presetManagerInfoList);
            if (mMixedPresetPresenter.getLowestIndexPreset()) {
                refreshPresetView();
            } else {
                refreshPresetViewOnResume();
                mMixedPresetPresenter.setPresetButtonPressStatus(true);
            }
        }

        mIsCurrentFrag = true;
        mOnResume = true;

        if (mSiriusxmMetadataPresenter != null) {
            mCurrentChannelInfo = mSiriusxmMetadataPresenter.getCurrentChannelInfo();
            MetadataInfo metadataInfo = mSiriusxmMetadataPresenter.getCurrentMetaData();
            if (metadataInfo != null) {
                enablePlayHeadControls();
            } else {
                disablePlayHeadControl();
            }
            // For showing replay controls according to last mode value.
            if (mSiriusxmMetadataPresenter.getReplayToggleState()) {
                mIsVisibleReplay = true;
                mRelativeLayoutPlaybackControlSiriusContainer.setVisibility(View.VISIBLE);
                mRelativeLayoutSiriusxmTuneControlContainer.setVisibility(View.GONE);
                setBackgroundColor();
                mSiriusxmPlaybackControlPresenter.getCurrentPlayState();
                mSiriusxmPlaybackControlPresenter.getForwardButtonStatus();
            } else {
                mIsVisibleReplay = false;
                mRelativeLayoutPlaybackControlSiriusContainer.setVisibility(View.GONE);
                mRelativeLayoutSiriusxmTuneControlContainer.setVisibility(View.VISIBLE);
                removeBackgroundColor();
            }
        }
        setBackgroundImageOnResume();
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, TAG, "onResume");
    }

    /**
     * @brief Method to set the background image when switching from NowPlay.
     */
    private void setBackgroundImageOnResume() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setBackgroundImageOnResume:");
        setImage(true);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        if (!mIsTwentyFiveWidget) {
            mMixedPresetPresenter.stop();
        }
        mIsCurrentFrag = false;
        mOnResume = false;
        TraceLog.log(Log.INFO, TAG, "onPause:");
        setBackgroundImageOnResume();
    }

    /**
     * @brief Method is used to notify band change.
     * @param sourceStateInfo : object of SourceStateInfo class.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Event to notify mixed preset tuning completed.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Event notify preset is changed.
     * @param presetStatus : Status of tune preset.
     */
    @Override
    public void onPresetChanged(int presetStatus) {
        TraceLog.entryLog();
        if (!mIsTwentyFiveWidget
                && (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
            mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_CHANGED_STATUS, presetStatus);
            refreshPresetViewOnResume();
            mMixedPresetPresenter.setPresetButtonPressStatus(false);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE,
                    "onPresetChanged: Not suitable screen");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify sirius xm preset list.
     * @param functionType : Selected functional operation type.
     * @param isBlockExplicitCalled : Is from block explicit event or not.
     */
    @Override
    public void onNotifySiriusxmPresetList(int functionType, boolean isBlockExplicitCalled) {
        boolean lowerStatus = true;
        if (!mIsTwentyFiveWidget
                && (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
            if ((mMixedPresetPresenter.getCurrentSourceState().getSourceType()
                    == Constants.SourceType.SIRIUS_XM || isBlockExplicitCalled)
                    && mMixedPresetPresenter.getNextSourceType() == Constants.SourceType.SIRIUS_XM) {
                lowerStatus = setPlayingStationIndexSirius(mMixedPresetPresenter.getLoadingStateInfoChannel());
            }
            getPresetList(lowerStatus);
            mMixedPresetPresenter.setPresetButtonPressStatus(false);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE,
                    "onNotifySiriusxmPresetList: Not suitable screen");
        }
    }

    /**
     * @brief Fragment life cycle method onAttach
     * @param context : object of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.entryLog();
        mContext = context;
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        MediaUtils.setHomePresetVisibility(mShowHide);
        mSiriusxmMetadataPresenter.stop();
        mSiriusxmPlaybackControlPresenter.stop();
        mSiriusxmProgressBarPresenter.stop();
        mMixedPresetPresenter.stop();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : Object of View.
     */
    @Override
    public void onClick(View view) {
        mMixedPresetPresenter.setHardKeyPressStatus(false);
        int viewId = view.getId();
        if (viewId == R.id.iv_sirius_widget_source_selection_icon
                || viewId == R.id.linear_layout_widget_source_selection_text) {
            WidgetNowPlayFragment widgetNowPlayFragment = (WidgetNowPlayFragment) getParentFragment();
            if (widgetNowPlayFragment != null) {
                widgetNowPlayFragment.switchToSourceFragment();
            }
        } else if (viewId == R.id.relative_layout_sxm_previous_icon) {
            TraceLog.log(Log.INFO, TAG, "KeySense value" + getKeySenseValue());
            if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_KEY_SENSE_MUTE_STATE_ON);
                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            } else {
                mMixedPresetPresenter.setLowestIndexPreset(true);
                mSiriusxmMetadataPresenter
                        .tuneToNextOrPreviousChannel(SiriusxmConstants.SeekDirection.SEEK_PREVIOUS);
            }
        } else if (viewId == R.id.relative_layout_sxm_next_icon) {
            TraceLog.log(Log.INFO, TAG, "KeySense value" + getKeySenseValue());
            if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_KEY_SENSE_MUTE_STATE_ON);
                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            } else {
                mMixedPresetPresenter.setLowestIndexPreset(true);
                mSiriusxmMetadataPresenter
                        .tuneToNextOrPreviousChannel(SiriusxmConstants.SeekDirection.SEEK_NEXT);
            }
        } else if (viewId == R.id.relative_layout_sxm_replay_container) {
            onReplayClick();
        } else if (viewId == R.id.relative_layout_sxm_seekprevious) {
            onClickSeekPrevious();
        } else if (viewId == R.id.relative_layout_sxm_next) {
            onClickSeekNext();
        } else if (viewId == R.id.relative_layout_sxm_play) {
            onClickPlayIcon();
        } else if (viewId == R.id.relative_layout_sxm_live) {
            onClickLiveText();
        } else if (!mIsTwentyFiveWidget && viewId == R.id.preset_control_container) {
            onPresetSwitchClick(!mShowHide);
        } else if (view.getId() == R.id.relative_layout_first_preset) {
            onPresetItemClick(MediaConstants.INDEX_ZERO);
        } else if (view.getId() == R.id.relative_layout_second_preset) {
            onPresetItemClick(MediaConstants.INDEX_ONE);
        } else if (view.getId() == R.id.relative_layout_third_preset) {
            onPresetItemClick(MediaConstants.INDEX_TWO);
        } else if (view.getId() == R.id.relative_layout_all_preset
                || (mIsTwentyFiveWidget && viewId == R.id.text_view_all_preset)) {
            view.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            Intent intent = new Intent(getContext(),
                    WidgetPopupPresetContainerActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CLICK_NOT_HANDLED);

        }
    }

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    public int getKeySenseValue() {
        return mSiriusxmPlaybackControlPresenter.getKeySenseValue();
    }

    /**
     * @brief Method for tune preset item click event.
     * @param position :  Position of the list.
     */
    public void onPresetItemClick(int position) {
        TraceLog.entryLog();
        if (!mPresetList.isEmpty() && mPresetList.get(position).getSourceType() != INVALID_RADIO_BAND) {
            mMixedPresetPresenter.setPresetButtonPressStatus(true);
            itemShortPress(position);
        } else {
            playInvalidTone();
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "Preset is empty or size is greater than the position");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for store preset item long click.
     * @param position : int position of the preset.
     */
    public void onPresetItemLongClick(int position) {
        TraceLog.entryLog();
        mMixedPresetPresenter.setHardKeyPressStatus(false);
        mMixedPresetPresenter.setPresetButtonPressStatus(true);
        itemLongPress(position);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle short press of preset button.
     * @param position : Preset position where station should be stored.
     */
    public void itemShortPress(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_SHORT_PRESS_POS, position);
        int callState = mMixedPresetPresenter.getPhoneCallActiveState();
        TraceLog.log(Log.INFO, TAG, "call state : " + callState);
        if (callState == RadioConstants.CallState.NOT_ACTIVE_STATE) {
            if (mMixedPresetPresenter.requestRadioMuteState()
                    == MediaConstants.RadioMuteState.MUTE_ON) {
                // Call to unmute the audio if it is muted.
                mMixedPresetPresenter
                        .changeRadioMute(MediaConstants.RadioMuteState.MUTE_OFF);
            }
            if (mPresetList.size() > MediaConstants.CONST_ZERO) {
                if (mPresetList.get(position).getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                    itemShortPressSxm(position);
                } else {
                    if (mPresetList.get(position) != null) {
                        if (mAudioManager != null) {
                            mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                        }
                        int presetSelected = mPresetList.get(position).getPresetIndex();
                        mMixedPresetPresenter.setHighlightedIndex(presetSelected - MediaConstants.CONST_ONE);
                        mMixedPresetPresenter.setLowestIndexPreset(false);
                        mMixedPresetPresenter.setSeekProgress(false);
                        mMixedPresetPresenter.setTouchedPresetItemPosition(position);
                        mMixedPresetPresenter.setPresetButtonPressStatus(true);
                        mMixedPresetPresenter.setHighlightedIndex(position);
                        StationIdInfo stationIdInfo = mPresetList.get(position).getId();
                        mMixedPresetPresenter.tunePreset(mPresetList.get(position)
                                .getPresetIndex(), stationIdInfo);
                        setPresetHighLight(position, true);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "no station in preset  : ");
                    }
                }
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE, "unknown call state : " + callState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle short press of preset button when source is SXM.
     * @param position : Preset position where station should be stored.
     */
    public void itemShortPressSxm(int position) {
        TraceLog.entryLog();
        ChannelContent channelContent = mPresetList.get(position).getChannelContent();
        int status = SiriusxmConstants.TunerResult.RESULT_FAIL;
        if (channelContent != null) {
            if (mPresetList.get(position).getChannelContent().isMature()) {
                showExplicitPopUp();
            }  else if (mPresetList.get(position).getChannelContent()
                    .getContentType() == SiriusxmConstants.ChannelType.SPORTS
                    && !mPresetList.get(position).getChannelContent().getChannelAvailability()) {
                playInvalidTone();
                ServiceInterfaceManager.getInstance().getMediaHmiData()
                        .setSxmAllPresetActive(false);
                ServiceInterfaceManager.getInstance().getMediaHmiData()
                        .setApplicationType(MediaConstants.ApplicationType.MEDIA_WIDGET);
                status = tunePreset(position, true);
            } else if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE
                    && !channelContent.getChannelAvailability()) {
                playInvalidTone();
            } else {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
                status = tunePreset(position, false);
            }
            if (status == SiriusxmConstants.TunerResult.RESULT_SUCCESS) {
                mMixedPresetPresenter.setLowestIndexPreset(false);
                mMixedPresetPresenter.setSeekProgress(false);
                mMixedPresetPresenter.setTouchedPresetItemPosition(position);
                mMixedPresetPresenter.setHighlightedIndex(position);
                mMixedPresetPresenter.setPresetButtonPressStatus(true);
                setPresetHighLight(position, true);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE,
                        "itemShortPressSxm : tunePresetWithKey failed widget");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling api tunePresetWithKey.
     * @param position : Preset index.
     * @param presetUnavailable : SXM preset is available or not.
     * @return status : Status of the api call.
     */
    private int tunePreset(int position, boolean presetUnavailable) {
        TraceLog.entryLog();
        int presetKey = mPresetList
                .get(position).getPresetKey();
        int status = mMixedPresetPresenter
                .tunePresetWithKey(presetKey, presetUnavailable);
        TraceLog.log(Log.INFO, TAG, "tunePresetWithKey " + presetKey + " Status: " + status);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "SxmWidgetFragment :tunePresetWithKey"
                + presetKey + " Status: " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is used to show blocked modal popup.
     */
    private void showExplicitPopUp() {
        playInvalidTone();
        if (!mMixedPresetPresenter.getBlockExplicitPopupStatus()) {
            Intent intent = new Intent(getContext(), SiriusxmWidgetPopupActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra(MediaConstants.CHANNEL_CONTENT, mChannelContent);
            intent.putExtra(SiriusXmConstants.POPUP_MODEL_BLOCK_EXPLICIT, true);
            startActivity(intent);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "SxmWidgetFragment >Explicit status is true");
        }
    }

    /**
     * @brief This method is used to play invalid tone.
     */
    private void playInvalidTone() {
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "playInvalidTone : Audio manager is null");
        }
    }

    /**
     * @brief Method to handle long press of preset button.
     * @param index : Preset index.
     * @return int : Store preset call status.
     */
    public int itemLongPress(int index) {
        TraceLog.entryLog();
        int storeStatus = 0;
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_LONG_PRESS_INDEX, index);
        if (mMixedPresetPresenter.requestRadioMuteState() == MediaConstants.RadioMuteState
                .MUTE_ON) {
            // Call to unmute the audio if it is muted.
            mMixedPresetPresenter.changeRadioMute(MediaConstants.RadioMuteState.MUTE_OFF);
        }
        mLongPressItemIndex = index;
        mChannelContent = mMixedPresetPresenter.getChannelContent();
        if (mChannelContent != null && !mMixedPresetPresenter.getPresetFallbackStatus()) {
            int presetContentType = mChannelContent.getContentType();
            if (presetContentType == SiriusxmConstants.ChannelType.LIVE) {
                com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationIdInfo
                        stationIdInfo = new com.mitsubishielectric.ahu.lib
                        .siriusxmserviceinterface.StationIdInfo();
                stationIdInfo.setBand(Constants.INVALID_VALUE);
                stationIdInfo.setLogicalid(Constants.INVALID_VALUE);
                stationIdInfo.setLogicalidtype(Constants.INVALID_VALUE);
                stationIdInfo.setPhysicalid(Constants.INVALID_VALUE);
                stationIdInfo.setPhysicalidtype(Constants.INVALID_VALUE);
                com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationInfo
                        stationInfo = new com.mitsubishielectric.ahu.lib
                        .siriusxmserviceinterface.StationInfo();
                stationInfo.setBandMode(Constants.INVALID_VALUE);
                stationInfo.setFrequency(Constants.INVALID_VALUE);
                stationInfo.setGenreName(MediaConstants.EMPTY_STRING);
                stationInfo.setId(stationIdInfo);
                stationInfo.setSignalStrength(Constants.INVALID_VALUE);
                stationInfo.setStationName(MediaConstants.EMPTY_STRING);
                SiriusxmPresetContent presetContent = new SiriusxmPresetContent();
                presetContent.setStationInfo(stationInfo);
                presetContent.setSetChannelContent(new SiriusxmChannelContent());
                presetContent.getChannelContent().setContentType(SiriusxmConstants
                        .ChannelType.LIVE);
                presetContent.getChannelContent().setChannelNum(mChannelContent.getChannelNum());
                presetContent.getChannelContent().setChannelName(mChannelContent.getChannelName());
                presetContent.getChannelContent().setWSID(mChannelContent.getWsId());
                presetContent.getChannelContent().setChannelLogo(mChannelContent.getChannelLogo());
                presetContent.getChannelContent().setIsMature(mChannelContent.getMature());
                if (mChannelContent.getChannelAvailability() == MediaConstants.CONST_ZERO) {
                    presetContent.getChannelContent().setChannelAvailability(true);
                }
                presetContent.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
                storeStatus = mMixedPresetPresenter.storeMixedPreset(index, presetContent);
                TraceLog.log(Log.INFO, TAG, " SourceType.SIRIUS_XM itemLongPress storeStatus:"
                        + " " + storeStatus);
                mMixedPresetPresenter.setHighlightedIndex(index - MediaConstants.CONST_ONE);
                mMixedPresetPresenter.setTouchedPresetItemPosition(index - MediaConstants.CONST_ONE);
                mMixedPresetPresenter.setPresetButtonPressStatus(true);
                mMixedPresetPresenter.setLowestIndexPreset(false);
            } else if (presetContentType == SiriusxmConstants.ChannelType.SPORTS) {
                Intent intent = new Intent(getContext(), SiriusxmWidgetPopupActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                intent.putExtra(MediaConstants.CHANNEL_CONTENT, mChannelContent);
                intent.putExtra(SiriusXmConstants.POPUP_MODEL_BLOCK_EXPLICIT, false);
                startActivityForResult(intent, MediaConstants.SXM_SPORTS_POPUP_REQUEST_CODE);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "itemLongPress : Invalid channel type");
            }
        }
        TraceLog.exitLog();
        return storeStatus;
    }

    /**
     * @brief  This method is called when an activity you launched exits, giving you the requestCode
     *         you started it with, the resultCode it returned, and any additional data from it.
     * @param  requestCode : The integer request code originally supplied to startActivityForResult(),
     *                       allowing you to identify who this result came from.
     * @param  resultCode  : The integer result code returned by the child activity through its setResult().
     * @param  data        : An Intent, which can return result data to the caller
     *                       (various data can be attached to Intent "extras").
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == MediaConstants.SXM_SPORTS_POPUP_REQUEST_CODE
                && resultCode == Activity.RESULT_OK) {
            int sportsChannelType = data.getIntExtra(MediaConstants.SXM_SPORTS_ITEM_KEY,
                    MediaConstants.ITEM_INVALID);
            onItemSelected(sportsChannelType);
        }
    }

    /**
     * @brief Method to override the long click.
     * @param  view : Object of view.
     * @return boolean : True or false.
     */
    @Override
    public boolean onLongClick(View view) {
        int viewId = view.getId();
        if (viewId == R.id.image_seeknext_icon) {
            mSiriusxmPlaybackControlPresenter.seek(SiriusxmConstants.TimeShift.LIVE, MediaConstants.DIGIT_ONE);
        } else if (viewId == R.id.relative_layout_sxm_next) {
            onLongClickNext();
        } else if (viewId == R.id.relative_layout_sxm_seekprevious) {
            onLongClickPrev();
        } else if (view.getId() == R.id.relative_layout_first_preset) {
            onPresetItemLongClick(MediaConstants.INDEX_ONE);
        } else if (view.getId() == R.id.relative_layout_second_preset) {
            onPresetItemLongClick(MediaConstants.INDEX_TWO);
        } else if (view.getId() == R.id.relative_layout_third_preset) {
            onPresetItemLongClick(MediaConstants.INDEX_THREE);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE, "unhandled case");
        }
        return true;
    }

    /**
     * @brief Method to set live channel artist name in view.
     * @param artistName : Channel artist name.
     */
    @Override
    public void setLiveArtistNameText(String artistName) {
        TraceLog.entryLog();
        if ((artistName != null) && (mArtistName != null)) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_LIVE_ARTIST_NAME, artistName.trim());
            mArtistName.setText(artistName);
            String loading = SiriusxmUtils
                    .textWrapper(getStringResource(hmi.common.resources.R.string.media_siriusxm_loading),
                            SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT);
            if (artistName.equalsIgnoreCase(loading)) {
                if ((mReplayText != null) && (mContext != null) && (mReplayLayout != null)) {
                    mReplayText.setEnabled(false);
                    mReplayLayout.setEnabled(false);
                }
            } else {
                if ((mReplayText != null) && (mContext != null) && (mReplayLayout != null)) {
                    mReplayText.setEnabled(true);
                    mReplayLayout.setEnabled(true);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set live channel track name in view.
     * @param trackName : Channel track name.
     */
    @Override
    public void setLiveTrackNameText(String trackName) {
        TraceLog.entryLog();
        if ((trackName != null) && (mTrackName != null)) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_LIVE_TRACK_NAME, trackName.trim());
            mTrackName.setText(trackName);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set background image.
     */
    public void setBackgroundImage() {
        TraceLog.entryLog();
        setImage(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the image.
     * @param isWidgetResume : True if transit from NowPlay occurs.
     */
    public void setImage(boolean isWidgetResume) {
        TraceLog.entryLog();
        // To load category background.
        Uri categoryImageUri = mSiriusxmMetadataPresenter.getImageUriString();
        mAlbumArt.setVisibility(View.VISIBLE);
        boolean isChannelTuned = mSiriusxmMetadataPresenter.getChannelTunedStatus();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "setImage: swf "
                + isWidgetResume + isChannelTuned);
        if (isWidgetResume || isChannelTuned) {
            setBackGround();
        } else if (SiriusxmUtils.checkUriExists(getContext(), categoryImageUri)) {
            try {
                mSxmCoverArtBmp = MediaStore.Images.Media.getBitmap(mContext.getContentResolver(), categoryImageUri);
                mSiriusxmMetadataPresenter.setSxmBackGround(mSxmCoverArtBmp);
            } catch (IOException exception) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "IOException "
                        + exception);
            }
            setBackGround();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_BACKGROUND_IMAGE, "setImage");
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "setImage: removebackground swf");
            removeBackgroundImage(true);
            mSiriusxmMetadataPresenter.setSxmBackGround(null);
            mAlbumArt.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set the widget background.
     */
    private void setBackGround() {
        if (mSxmCoverArtBmp != null) {
            RoundedBitmapDrawable roundedBitmapDrawable
                    = RoundedBitmapDrawableFactory.create(getResources(), mSxmCoverArtBmp);
            float roundPx = 0;
            if (MediaUtils.isEightPointFour(mContext)) {
                roundPx = (float) mSxmCoverArtBmp.getWidth()
                        * SiriusXmConstants.SXM_EIGHT_POINT_FOUR_WIDGET_ROUND_CORNER;
            } else if (MediaUtils.isTenPointOneL(mContext)) {
                roundPx = (float) mSxmCoverArtBmp.getWidth()
                        * SiriusXmConstants.SXM_TEN_POINT_ONE_WIDGET_ROUND_CORNER;
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "screen size not matched");
            }
            roundedBitmapDrawable.setCornerRadius(roundPx);
            mAlbumArt.setBackground(roundedBitmapDrawable);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_BACKGROUND_IMAGE, "setBackGround");
            TraceLog.log(Log.INFO, MediaConstants.TAG, "setBackGround: image set");
        } else {
            mAlbumArt.setVisibility(View.GONE);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "setBackGround: coverart empty swf");
        }
    }

    /**
     * @brief Method to enable play head control.
     */
    @Override
    public void enablePlayHeadControls() {
        TraceLog.entryLog();
        if (mPlayStatus) {
            updatePlayButton(true);
        } else {
            updatePauseButton(true);
        }
        updateNextButton(true);
        updatePrevButton(true);
        mTextLivePoint.setEnabled(true);
        mPlayEnable = true;
        mForwardEnable = true;
        mBackWardEnable = true;
    }

    /**
     * @brief Method to disable play head control.
     */
    @Override
    public void disablePlayHeadControl() {
        TraceLog.entryLog();
        mPlayEnable = false;
        mForwardEnable = false;
        mBackWardEnable = false;
        if (mPlayStatus) {
            updatePlayButton(false);
        } else {
            updatePauseButton(false);
        }
        updateNextButton(false);
        updatePrevButton(false);
        mTextLivePoint.setEnabled(false);
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        // Do nothing, its just an interface implementation.
    }

    /**
     * @brief Method to set live channel layout visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    @Override
    public void setLiveLayoutVisibility(int status) {
        mLinearLayoutNormal.setVisibility(status);
    }

    /**
     * @brief Method to set sports layout visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    @Override
    public void setSportsLayoutVisibility(int status) {
        mRelativeLayoutSports.setVisibility(status);
    }

    /**
     * @brief Method to set sports channel live game time in view.
     * @param gameTime : Sports channel game time.
     */
    @Override
    public void setSportsGameTimeText(String gameTime) {
        mTextViewSportsGameTime.setText(gameTime);
    }

    /**
     * @brief Method is used set home and visitor team abbreviation.
     * @param homeTeamAbvn : Home team abbreviation.
     * @param awayTeamAbvn : Visitor team abbreviation.
     */
    @Override
    public void setHomeVisitorAbbrev(String homeTeamAbvn, String awayTeamAbvn) {
        if (!TextUtils.isEmpty(homeTeamAbvn) && mImageViewSportsHomeLogo.getDrawable() == null) {
            mTextViewSportsHomeText.setVisibility(View.VISIBLE);
            mTextViewSportsHomeText.setText(homeTeamAbvn.trim());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "setHomeVisitorAbbrev : hometeam abbrev is null");
        }
        if (!TextUtils.isEmpty(awayTeamAbvn) && mImageViewSportsVisitorLogo.getDrawable() == null) {
            mTextViewSportsVisitorText.setVisibility(View.VISIBLE);
            mTextViewSportsVisitorText.setText(awayTeamAbvn.trim());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "setHomeVisitorAbbrev : visitorteam abbrev is null");
        }
    }

    /**
     * @brief Method to set visitor team logo in sports pxp.
     * @param imageUriString : Visitor logo image uri.
     */
    @Override
    public void setVisitorTeamLogo(Uri imageUriString) {
        TraceLog.entryLog();
        mImageViewSportsVisitorLogo.setImageURI(null);
        mTextViewSportsVisitorText.setVisibility(View.GONE);
        mImageViewSportsVisitorLogo.setVisibility(View.GONE);
        if (imageUriString != null) {
            mImageViewSportsVisitorLogo.setImageURI(null);
            mImageViewSportsVisitorLogo.setImageURI(imageUriString);
            mVisitorLogoUri = imageUriString;
            if (mImageViewSportsVisitorLogo.getDrawable() != null) {
                mImageViewSportsVisitorLogo.setVisibility(View.VISIBLE);
            } else {
                mTextViewSportsVisitorText.setVisibility(View.VISIBLE);
            }
        } else {
            mTextViewSportsVisitorText.setVisibility(View.VISIBLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set home team logo in sports pxp.
     * @param imageUriString : Home logo image uri.
     */
    @Override
    public void setHomeTeamLogo(Uri imageUriString) {
        TraceLog.entryLog();
        mImageViewSportsHomeLogo.setImageURI(null);
        mTextViewSportsHomeText.setVisibility(View.GONE);
        mImageViewSportsHomeLogo.setVisibility(View.GONE);
        if (imageUriString != null) {
            mImageViewSportsHomeLogo.setImageURI(null);
            mImageViewSportsHomeLogo.setImageURI(imageUriString);
            mHomeLogoUri = imageUriString;
            if (mImageViewSportsHomeLogo.getDrawable() != null) {
                mImageViewSportsHomeLogo.setVisibility(View.VISIBLE);
            } else {
                mTextViewSportsHomeText.setVisibility(View.VISIBLE);
            }
        } else {
            mTextViewSportsHomeText.setVisibility(View.VISIBLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set sports channel live score in view.
     * @param score : Sports channel score.
     */
    @Override
    public void setSportsScoreText(String score) {
        mTextViewSportsScore.setText(score);
    }

    /**
     * @brief Callback method to notify siriusxm station change.
     * @param channelInfo : current station info.
     */
    @Override
    public void onNotifyChannelChange(ChannelInfo channelInfo) {
        if (!mIsVisibleReplay) {
            if (!mIsTwentyFiveWidget  && mProgressBarLayout.getVisibility() == View.VISIBLE) {
                mProgressBarLayout.setVisibility(View.INVISIBLE);
            }
            mSiriusxmProgressBarPresenter.stop();
            if (mCountDownTimer != null) {
                mCountDownTimer.cancel();
            }
        }
        if (mCurrentChannelInfo != null && channelInfo != null) {
            TraceLog.log(Log.INFO, TAG, "widget: previous channel info= "
                    + mCurrentChannelInfo.getChannelNumber()
                    + " current channel info= " + channelInfo.getChannelNumber());
            if (mCurrentChannelInfo.getChannelNumber() != channelInfo.getChannelNumber()) {
                resetReplayButton();
            } else {
                TraceLog.log(Log.INFO, TAG, "channel changed");
            }
        }
        mCurrentChannelInfo = channelInfo;
        mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE);
    }

    /**
     * @brief Method to set live channel number to the view.
     * @param channelNumber : Live channel number.
     */
    @Override
    public void setLiveChannelNumberText(String channelNumber) {
        if (!mIsSeven) {
            mChannelNumber.setText(String.format(mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_siriusxm_ch_constant).toString(), channelNumber));
        }
    }

    /**
     * @brief Method to set sports channel number to the view.
     * @param channelNumber : Sports channel name.
     */
    @Override
    public void setSportsChannelNumberText(String channelNumber) {
        setLiveChannelNumberText(channelNumber);
    }

    /**
     * @brief Method to notify when the play state changes.
     * @param playState : Playing state.
     */
    @Override
    public void onNotifyPlayState(int playState) {
        TraceLog.entryLog();
        if (mPlayButton != null) {
            TraceLog.log(Log.INFO, TAG, "onNotifyPlayState widget " + playState);
            if (playState == SiriusxmConstants.PlayState.PLAY) {
                mPlayEnable = true;
                mPlayButton.setEnabled(true);
                updatePauseButton(true);
                mIsPlaying = true;
            } else if (playState == SiriusxmConstants.PlayState.PAUSE) {
                mPlayEnable = true;
                mPlayButton.setEnabled(true);
                updatePlayButton(true);
                mIsPlaying = false;
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "playState other than PLAY and PAUSE");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update siriusxm progress bar timestamp text
     * @param timeStamp : Timestamp value to be displayed.
     */
    @Override
    public void updateTimeStamp(String timeStamp) {
        mTextProgressTime.setText(String.format(Locale.ENGLISH, "%s", timeStamp));
    }

    /**
     * @brief Method to update siriusxm progress bar liveTimestamp text
     */
    @Override
    public void updateLiveTimeStamp() {
        mTextProgressTime.setText(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_siriusxm_widget_live_text));
    }

    /**
     * @brief Method to handle the percent that is played.
     * @param playPercent : Percentage played of the total buffer.
     */
    @Override
    public void playPercentOfFilledBuffer(int playPercent) {
        mSeekBar.setProgress(playPercent);
    }

    /**
     * @brief Method to handle the total buffer size.
     * @param bufferPercent : Percentage buffer filled.
     */
    @Override
    public void totalBufferPercent(int bufferPercent) {
        mSeekBar.setSecondaryProgress(bufferPercent);
    }

    /**
     * @brief This method is called to notify to set lowest preset index in radioservice
     *         after Tune scroll (Hardkey).
     */
    @Override
    public void onNotifyUpdateLowestIndexPreset() {
        if (mMixedPresetPresenter != null) {
            // Used for preset highlight in widget- CACDF-48015.
            mMixedPresetPresenter.setLowestIndexPreset(true);
        }
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        mMixedPresetPresenter.setPresetButtonPressStatus(true);
        mMixedPresetPresenter.setLowestIndexPreset(false);
        mMixedPresetPresenter.setTouchedPresetItemPosition(index);
        mMixedPresetPresenter.setHighlightedIndex(index);
        mMixedPresetPresenter.setHardKeyPressStatus(true);
        TraceLog.log(Log.INFO, TAG, "Hardkey press details "
                + "presetButtonPressStatus- true, lowestindexpreset- false, highlightIndex: " + index);
        boolean lowerStatus = true;
        if (!mIsTwentyFiveWidget
                && (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
            if (mMixedPresetPresenter.getCurrentSourceState().getSourceType()
                    == Constants.SourceType.SIRIUS_XM) {
                lowerStatus = setPlayingStationIndexSirius(mMixedPresetPresenter.getLoadingStateInfoChannel());
            }
            getPresetList(lowerStatus);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE,
                    "onNotifySiriusxmPresetList: Not suitable screen");
        }
    }

    /**
     * @brief Method to start the timer task for showing progress bar.
     */
    public void startProgressBarTimer() {
        TraceLog.entryLog();
        if (!mIsTwentyFiveWidget) {
            if (mProgressBarLayout.getVisibility() != View.VISIBLE) {
                mSiriusxmProgressBarPresenter.start();
                mSiriusxmProgressBarPresenter.getCurrentLiveProgress();
            }
            mProgressBarLayout.setVisibility(View.VISIBLE);
            if (mCountDownTimer != null) {
                mCountDownTimer.cancel();
            } else {
                mCountDownTimer = new CountDownTimer(SiriusXmConstants.SIRIUSXM_PROGRESS_BAR_TIMER,
                        SiriusXmConstants.SIRIUSXM_TIMER_INTERVAL) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        TraceLog.log(Log.INFO, MediaConstants.TAG,
                                "Progress countdown timer: " + millisUntilFinished);
                    }

                    @Override
                    public void onFinish() {
                        mProgressBarLayout.setVisibility(View.INVISIBLE);
                        mSiriusxmProgressBarPresenter.stop();
                    }
                };
            }
            mCountDownTimer.start();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show play button.
     */
    @Override
    public void showPlayIcon() {
        TraceLog.entryLog();
        if (mContext != null) {
            mPlayStatus = true;
            updatePlayButton(true);
        }
    }

    /**
     * @brief Method to show the pause icon.
     */
    @Override
    public void showPauseIcon() {
        TraceLog.entryLog();
        if (mContext != null) {
            mPlayStatus = false;
            updatePauseButton(true);
        }
    }

    /**
     * @brief Method to set the skip forward to Live
     */
    @Override
    public void showLiveIcon() {
        TraceLog.entryLog();
        mLiveEnable = true;
        mBackWardEnable = true;
        if (mPrevButton != null) {
            updatePrevButton(true);
        }
        mNextButtonLayout.setVisibility(View.GONE);
        mLivePointLayout.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to set the backward button disabled.
     */
    @Override
    public void disableSkipBackward() {
        TraceLog.entryLog();
        mLivePointLayout.setVisibility(View.GONE);
        mNextButtonLayout.setVisibility(View.VISIBLE);
        mNextButton.setEnabled(true);
        mPrevButton.setEnabled(false);
        updatePrevButton(false);
        updateNextButton(true);
        mBackWardEnable = false;
    }

    /**
     * @brief Method to show the skip forward icon.
     */
    @Override
    public void showSkipForward() {
        TraceLog.entryLog();
        mBackWardEnable = true;
        mNextButtonLayout.setVisibility(View.VISIBLE);
        mNextButton.setEnabled(true);
        mLivePointLayout.setVisibility(View.GONE);
        mPrevButton.setEnabled(true);
        updatePrevButton(true);
        updateNextButton(true);
    }

    /**
     * @brief Method to set the channel logo.
     * @param channelLogoUri : Channel logo uri.
     * @param shortName : short name
     */
    @Override
    public void setChannelLogo(Uri channelLogoUri, String shortName) {
        TraceLog.entryLog();
        if (!MediaUtils.isSeven(mContext)) {
            setNowplayChannelLogo(channelLogoUri);
        } else {
            setSportsLogo(channelLogoUri);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set league logo in sports now play.
     * @param leagueLogoUri : League logo uri.
     * @param channelName : Channel name.
     */
    @Override
    public void setLeagueLogo(Uri leagueLogoUri, String channelName) {
        TraceLog.entryLog();
        setChannelLogo(leagueLogoUri, channelName);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to disable the skip back icon.
     */
    @Override
    public void disableSkipBackIcon() {
        TraceLog.entryLog();
        mBackWardEnable = false;
        mPrevButton.setEnabled(false);
        updatePrevButton(false);

    }

    /**
     * @brief Method to disable the skip forward icon.
     */
    @Override
    public void disableSkipForwardIcon() {
        TraceLog.entryLog();
        mNextButton.setEnabled(false);
        updateNextButton(false);
        mForwardEnable = false;
    }

    /**
     * @brief Method to disable the play icon.
     */
    @Override
    public void disablePlayIcon() {
        TraceLog.entryLog();
        mPlayEnable = false;
        mPlayButton.setEnabled(false);
        if (mPlayStatus) {
            updatePlayButton(false);
        } else {
            updatePauseButton(false);
        }
    }

    /**
     * @brief Method to disable pause icon.
     */
    @Override
    public void disablePauseIcon() {
        TraceLog.entryLog();
        mPlayButton.setEnabled(false);
        if (mPlayStatus) {
            updatePlayButton(false);
        } else {
            updatePauseButton(false);
        }

    }

    /**
     * @brief Method to enable or disable the related button.
     * @param status : True to enable the related button.
     */
    @Override
    public void enableOrDisablePlayControl(boolean status) {
        // Disable or enable play controls by checking status.
        if (status) {
            enablePlayHeadControls();
        } else {
            disablePlayHeadControls();
        }
    }

    /**
     * @brief Method to set sports logo.
     * @param channelLogoUri : Channel logo uri.
     */
    private void setSportsLogo(Uri channelLogoUri) {
        if (mSiriusxmMetadataPresenter.getCurrentChannelType()
                == SiriusxmConstants.ChannelType.SPORTS) {
            if (channelLogoUri != null) {
                mChannelLogo.setImageURI(null);
                mChannelLogoUri = channelLogoUri;
                mChannelLogo.setImageURI(channelLogoUri);
                if (mChannelLogo.getDrawable() != null) {
                    mChannelLogo.setVisibility(View.VISIBLE);
                }
            } else {
                mChannelLogo.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Method to update previous button
     * @param status : disable and enable status.
     */
    public void updatePrevButton(boolean status) {
        TraceLog.log(Log.INFO, TAG, "widget updatePrevButton " + status);
        if (status) {
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                mPrevButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_rewind_40));
            } else if (MediaUtils.isSeven(mContext)) {
                mPrevButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_previous_80));
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "updatePrevButton : invalid screen");
            }
        } else {
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext) || mIsTwentyFiveWidget) {
                mPrevButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_rewind_disabled_40));
            } else if (MediaUtils.isSeven(mContext)) {
                mPrevButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_previous_disabled_80));
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "updatePrevButton : invalid screen");
            }
        }
    }

    /**
     * @brief Method to update next button
     * @param status : disable and enable status.
     */
    public void updateNextButton(boolean status) {
        TraceLog.log(Log.INFO, TAG, "widget :updateNextButton " + status);
        if (status) {
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext) || mIsTwentyFiveWidget) {
                mNextButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_fast_forward_40));
            } else if (MediaUtils.isSeven(mContext)) {
                mNextButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_forward_80));
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "updateNextButton : invalid screen");
            }
        } else {
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext) || mIsTwentyFiveWidget) {
                mNextButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources
                                .R.drawable.ic_fast_forward_disabled_40));
            } else if (!MediaUtils.isSeven(mContext)) {
                mNextButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_forward_disabled_80));
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "updateNextButton : invalid screen");
            }
        }
    }

    /**
     * @brief Method to set now play channel logo.
     * @param channelLogoUri : Channel logo uri.
     */
    private void setNowplayChannelLogo(Uri channelLogoUri) {
        if (mChannelLogo != null) {
            mChannelLogo.setVisibility(View.GONE);
            mChannelNumber.setVisibility(View.GONE);
            if (channelLogoUri != null) {
                mChannelLogo.setImageURI(null);
                mChannelLogoUri = channelLogoUri;
                mChannelLogo.setImageURI(channelLogoUri);
                if (mChannelLogo.getDrawable() != null) {
                    mChannelLogo.setVisibility(View.VISIBLE);
                } else {
                    mChannelNumber.setVisibility(View.VISIBLE);
                }
            } else {
                mChannelNumber.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * @brief Method to update play button
     * @param status : disable and enable status.
     */
    public void updatePlayButton(boolean status) {
        TraceLog.log(Log.INFO, TAG, "widget :updatePlayButton " + status);
        mPlayStatus = true;
        if (status) {
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext) || mIsTwentyFiveWidget) {
                mPlayButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_play_40));
            } else if (MediaUtils.isSeven(mContext)) {
                mPlayButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_play_80));
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "updatePlayButton : invalid screen");
            }
        } else {
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext) || mIsTwentyFiveWidget) {
                mPlayButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_play_disabled_40));
            } else if (MediaUtils.isSeven(mContext)) {
                mPlayButton.setImageDrawable(
                        MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_play_disabled_80));
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "updatePlayButton : invalid screen");
            }
        }
    }

    /**
     * @brief Method to update pause button
     * @param status : disable and enable status.
     */
    public void updatePauseButton(boolean status) {
        TraceLog.log(Log.INFO, TAG, "widget :updatePauseButton " + status);
        mPlayStatus = false;
        if (status) {
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext) || mIsTwentyFiveWidget) {
                mPlayButton.setImageDrawable(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.ic_pause_40));
            } else if (MediaUtils.isSeven(mContext)) {
                mPlayButton.setImageDrawable(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.ic_pause_80));
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "updatePauseButton : invalid screen");
            }
        } else {
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext) || mIsTwentyFiveWidget) {
                mPlayButton.setImageDrawable(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.ic_pause_disabled_40));
            } else if (MediaUtils.isSeven(mContext)) {
                mPlayButton.setImageDrawable(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.ic_pause_disabled_80));
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "updatePauseButton : invalid screen");
            }
        }
    }


    /**
     * @brief Method to disable the play head controls.
     */
    public void disablePlayHeadControls() {
        TraceLog.entryLog();
        if (getView() != null) {
            mForwardEnable = false;
            mBackWardEnable = false;
            mPlayEnable = false;
            if (mPlayStatus) {
                updatePlayButton(false);
            } else {
                updatePauseButton(false);
            }
            updateNextButton(false);
            updatePrevButton(false);
        } else {
            TraceLog.log(Log.INFO, TAG, "disablePlayHeadControls : view not created");
        }
    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    @Override
    public void onNotifyLogoUpdateEvent(int logoItemType) {
        if (logoItemType == SiriusxmConstants.LogoItem.LIVE_CHANNEL
                && mSiriusxmMetadataPresenter.getCurrentChannelType()
                == SiriusxmConstants.ChannelType.LIVE) {
            setChannelLogo(mChannelLogoUri, null);
        } else if (logoItemType == SiriusxmConstants.LogoItem.SPORTS_LEAGUE
                && mSiriusxmMetadataPresenter.getCurrentChannelType()
                == SiriusxmConstants.ChannelType.SPORTS) {
            setLeagueLogo(mChannelLogoUri, null);
        } else if (logoItemType == SiriusxmConstants.LogoItem.SPORTS_TEAM
                && mSiriusxmMetadataPresenter.getCurrentChannelType()
                == SiriusxmConstants.ChannelType.SPORTS) {
            setHomeTeamLogo(mHomeLogoUri);
            setVisitorTeamLogo(mVisitorLogoUri);
        } else if (logoItemType == SiriusxmConstants.LogoItem.CATEGORY) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "onNotifyLogoUpdateEvent: swf");
            setBackgroundImage();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE,
                    "onNotifyLogoUpdateEvent : Logo not updated");
        }
    }

    /**
     *@brief Method to get the screen size.
     */
    @Override
    public int getScreenSize() {
        return ScreenResolution.getInstance(mContext).getScreenSize();
    }

    /**
     * @brief  Method to get the string from Resource handler.
     * @param  resourceName : Resource name.
     * @return String : Resource name.
     */
    @Override
    public String getStringResource(int resourceName) {
        return MediaUtils.getStringResource(getContext(), resourceName);
    }

    /**
     * @brief Method to get and set values for preset list.
     * @param lowerstatus : Set as true if current item is to be highlighted.
     */
    private void getPresetList(boolean lowerstatus) {
        TraceLog.entryLog();
        int initialSize = mMixedPresetPresenter.getVisibleItemCount(mContext);
        mPresetList = mMixedPresetPresenter.getPresetListVisibleItems(initialSize);

        if (mPresetList != null && mPresetList.size() > MediaConstants.CONST_ZERO) {
            int[] bgId = new int[]{R.id.relative_layout_first_preset, R
                    .id.relative_layout_second_preset, R.id.relative_layout_third_preset};
            int[] indexId = new int[]{R.id.text_first_index, R.id.text_second_index, R.id.text_third_index};
            int[] channelId = new int[]{R.id.text_channel_first_index, R.id.text_channel_second_index,
                R.id.text_channel_third_index};
            int[] bandId = new int[]{R.id.text_band_name_first, R.id.text_band_name_second, R.id.text_band_name_third};
            int[] logoId = new int[]{R.id.image_first_index, R.id.image_second_index, R.id.image_third_index};
            TextView index;
            TextView channel;
            TextView band;
            ImageView logo;
            RelativeLayout background;
            for (int i = MediaConstants.INDEX_ZERO; i < MediaConstants.INDEX_THREE; i++) {
                if (getView() != null) {
                    index = getView().findViewById(indexId[i]);
                    channel = getView().findViewById(channelId[i]);
                    band = getView().findViewById(bandId[i]);
                    logo = getView().findViewById(logoId[i]);
                    background = getView().findViewById(bgId[i]);
                    setPreset(i, index, channel, band, logo, background);
                } else {
                    TraceLog.log(Log.INFO, TAG, "getView is null");
                }
            }
            // Lower status is used to set the lowest index when same channels are saved.
            setPresetHighLight(mMixedPresetPresenter.getHighLightedIndex(), lowerstatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "Preset list is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setup the Views and Listeners.
     * @param view : Instance of view.
     */
    private void initViewsAndListeners(View view) {
        LinearLayout mSwitchNextPage = view.findViewById(R.id.iv_sirius_widget_source_selection_icon);
        mSwitchNextPage.setOnClickListener(this);

        mAlbumArt = view.findViewById(R.id.image_album_art_cover);
        mChannelLogo = view.findViewById(R.id.channel_logo);
        mRelativeLayoutSports = view.findViewById(R.id.relative_layout_sports);
        mTextViewSportsScore = view.findViewById(R.id.text_score);
        mTextViewSportsGameTime = view.findViewById(R.id.text_game_time);
        mImageViewSportsHomeLogo = view.findViewById(R.id.image_home_logo);
        mTextViewSportsHomeText = view.findViewById(R.id.text_home_abbrv);
        mImageViewSportsVisitorLogo = view.findViewById(R.id.image_visitor_logo);
        mTextViewSportsVisitorText = view.findViewById(R.id.text_visitor_abbrv);
        mLinearLayoutNormal = view.findViewById(R.id.linear_layout_normal);
        mArtistName = view.findViewById(R.id.text_artistname);
        mTrackName = view.findViewById(R.id.text_siriusxmtrackname);
        mReplayLayout = view.findViewById(R.id.relative_layout_sxm_replay_container);
        mReplayLayout.setOnClickListener(this);
        mReplayText = view.findViewById(R.id.text_view_replay);
        mReplayText.setVisibility(View.VISIBLE);
        mRelativeLayoutPlaybackControlSiriusContainer = view
                .findViewById(R.id.relative_layout_playback_control_sirius_container);
        mRelativeLayoutSiriusxmTuneControlContainer = view
                .findViewById(R.id.relative_layout_siriusxm_tune_control_container);
        mControlLayout = view.findViewById(R.id.control_layout);

        // Tune control
        LinearLayout preButton = view.findViewById(R.id.relative_layout_sxm_previous_icon);
        preButton.setOnClickListener(this);
        LinearLayout nextButton = view.findViewById(R.id.relative_layout_sxm_next_icon);
        nextButton.setOnClickListener(this);

        // Playback control
        RelativeLayout playButtonLayout = view.findViewById(R.id.relative_layout_sxm_play);
        playButtonLayout.setOnClickListener(this);
        mPlayButton = view.findViewById(R.id.image_play_icon);
        mNextButtonLayout = view.findViewById(R.id.relative_layout_sxm_next);
        mNextButton = view.findViewById(R.id.image_seeknext_icon);
        mNextButtonLayout.setOnClickListener(this);
        mNextButtonLayout.setOnLongClickListener(this);
        mPrevButtonLayout = view.findViewById(R.id.relative_layout_sxm_seekprevious);
        mPrevButton = view.findViewById(R.id.image_seekprevious_icon);
        mPrevButtonLayout.setOnClickListener(this);
        mPrevButtonLayout.setOnLongClickListener(this);
        mLivePointLayout = view.findViewById(R.id.relative_layout_sxm_live);
        mTextLivePoint = view.findViewById(R.id.text_view_live_text);
        mTextLivePoint.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_widget_live_text));
        mLivePointLayout.setOnClickListener(this);
        mSiriusxmPlaybackControlPresenter.getCurrentPlayState();
        mSiriusxmPlaybackControlPresenter.getForwardButtonStatus();
        if (mIsTwentyFiveWidget) {
            TextView allPresetButton = view.findViewById(R.id.text_view_all_preset);
            allPresetButton.setOnClickListener(this);
        } else {
            mProgressBarLayout = view.findViewById(R.id.progress_layout);
            mTextProgressTime = view.findViewById(R.id.text_view_siriusxm_progress_time_stamp);
            mSeekBar = view.findViewById(R.id.siriusxm_progress_bar);
            mSeekBar.setEnabled(false);
        }
        if (!mIsTwentyFiveWidget && !MediaUtils.isSeven(mContext)) {
            mPresetControlText = view.findViewById(R.id.preset_control_text);
            LinearLayout presetControlContainer = view.findViewById(R.id.preset_control_container);
            presetControlContainer.setOnClickListener(this);
            mPresetLayout = view.findViewById(R.id.preset_layout);
            mPresetArrowIcon = view.findViewById(R.id.image_arrow);
            mFirstPreset = view.findViewById(R.id.relative_layout_first_preset);
            mSecondPreset = view.findViewById(R.id.relative_layout_second_preset);
            mThirdPreset = view.findViewById(R.id.relative_layout_third_preset);
            mFirstPreset.setOnClickListener(this);
            mSecondPreset.setOnClickListener(this);
            mThirdPreset.setOnClickListener(this);
            mFirstPreset.setOnLongClickListener(this);
            mSecondPreset.setOnLongClickListener(this);
            mThirdPreset.setOnLongClickListener(this);
            mFirstPreset.setSoundEffectsEnabled(false);
            mSecondPreset.setSoundEffectsEnabled(false);
            mThirdPreset.setSoundEffectsEnabled(false);
            RelativeLayout mAllPreset;
            mAllPreset = view.findViewById(R.id.relative_layout_all_preset);
            mAllPreset.setOnClickListener(this);
        }
        if (!MediaUtils.isSeven(mContext)) {
            mChannelNumber = view.findViewById(R.id.text_channel_no);
        }
    }

    /**
     * @brief Method to seek to start on long press.
     */
    private void onLongClickPrev() {
        TraceLog.log(Log.INFO, TAG, "KeySense value" + getKeySenseValue());
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_KEY_SENSE_MUTE_STATE_ON, "onLongClickPrev");
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (mBackWardEnable) {
                startProgressBarTimer();
                mSiriusxmPlaybackControlPresenter.seek(SiriusxmConstants.TimeShift
                        .BEGINNING_OF_BUFFER, MediaConstants.CONST_ONE);
                playSoundEffect(AudioManager.FX_KEY_CLICK);
            } else {
                playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        }
    }

    /**
     * @brief Method to show click on PREVIOUS press.
     */
    private void onClickSeekPrevious() {
        TraceLog.log(Log.INFO, TAG, "KeySense value" + getKeySenseValue());
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_KEY_SENSE_MUTE_STATE_ON, "onClickSeekPrevious");
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (mBackWardEnable) {
                startProgressBarTimer();
                TraceLog.log(Log.INFO, TAG, "Active click");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_SEEK_PREVIOUS_CLICK);
                mSiriusxmPlaybackControlPresenter.seek(SiriusxmConstants.TimeShift.BACKWARD, MediaConstants.CONST_ONE);
                playSoundEffect(AudioManager.FX_KEY_CLICK);
            } else {
                TraceLog.log(Log.INFO, TAG, "inactive click");
                playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                mPrevButtonLayout.setSoundEffectsEnabled(false);
            }
        }
    }

    /**
     * @brief Method to show click on NEXT press.
     */
    private void onClickSeekNext() {
        TraceLog.log(Log.INFO, TAG, "KeySense value" + getKeySenseValue());
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_KEY_SENSE_MUTE_STATE_ON, "onClickSeekNext");
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (mForwardEnable) {
                startProgressBarTimer();
                TraceLog.log(Log.INFO, TAG, "Next icon click");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_SEEK_NEXT_CLICK);
                mSiriusxmPlaybackControlPresenter.seek(SiriusxmConstants.TimeShift.FORWARD, MediaConstants.CONST_ONE);
                playSoundEffect(AudioManager.FX_KEY_CLICK);
            } else {
                playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                mNextButtonLayout.setSoundEffectsEnabled(false);
            }
        }
    }

    /**
     * @brief Method to show click on PLAY press.
     */
    private void onClickPlayIcon() {
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_KEY_SENSE_MUTE_STATE_ON, "onClickPlayIcon");
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (mPlayEnable) {
                startProgressBarTimer();
                if (mIsPlaying) {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_FRAGMENT_CLICK_NOT_HANDLED,
                            "request play state pause from widget");
                    mSiriusxmPlaybackControlPresenter.requestPlayState(SiriusxmConstants.PlayState.PAUSE);
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_FRAGMENT_CLICK_NOT_HANDLED,
                            "request play state play from widget");
                    mSiriusxmPlaybackControlPresenter.requestPlayState(SiriusxmConstants.PlayState.PLAY);
                }
                playSoundEffect(AudioManager.FX_KEY_CLICK);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_PLAY_ICON_CLICK);
            } else {
                playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        }
    }

    /**
     * @brief Method to show click on LIVE press.
     */
    private void onClickLiveText() {
        if (mLiveEnable) {
            playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to seek to LIVE on long press.
     */
    private void onLongClickNext() {
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_KEY_SENSE_MUTE_STATE_ON, "onLongClickNext");
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (mForwardEnable) {
                startProgressBarTimer();
                mSiriusxmPlaybackControlPresenter.seek(SiriusxmConstants.TimeShift
                        .LIVE, MediaConstants.CONST_ONE);
                playSoundEffect(AudioManager.FX_KEY_CLICK);
            } else {
                playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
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
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove the background color for the replay text.
     */
    public void removeBackgroundColor() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_FRAGMENT_REMOVE_BACKGROUND_COLOR);
        if ((mReplayText != null) && (mContext != null) && (mReplayLayout != null)) {
            mReplayText.setSelected(false);
            mReplayLayout.setSelected(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play sound effect.
     * @param effectType : Types of sound effects.
     */
    private void playSoundEffect(int effectType) {
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(effectType);
        }
    }

    /**
     * @brief Method to set the high light to the presets.
     * @param position : int position of the preset.
     * @param isPresetTuned : True when  item is pressed.
     */
    private void setPresetHighLight(int position, boolean isPresetTuned) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SiriusXM source");
        int highlightIndex = MediaConstants.INVALID_POSITION;
        // isPresetTuned is used to discard the below logic in case of item touch.
        if (!isPresetTuned) {
            if (position != RadioConstants.INVALID_VALUE && mPresetList != null
                    && position < mPresetList.size()) {
                highlightIndex = highlightIndexSirius(position);

            } else if (position == MediaConstants.INVALID_POSITION) {
                for (int index = MediaConstants.CONST_ZERO; index <= MediaConstants.CONST_TWO;
                     index++) {
                    if (highlightIndex == RadioConstants.INVALID_VALUE) {
                        highlightIndex = highlightIndexSirius(index);
                    }
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE,
                        "setPresetHighLight : Position and size invalid");
            }
        } else {
            highlightIndex = position;
            TraceLog.log(Log.INFO, TAG, "Preset click handled");
        }
        TraceLog.log(Log.INFO, TAG, "Preset setPresetHighLight SXM " + highlightIndex);
        position = highlightIndex;

        mFirstPreset.setBackground(MediaUtils.getImageResource(
                mContext, hmi.common.resources.R.drawable.widget_preset_bt_bg));
        mSecondPreset.setBackground(MediaUtils.getImageResource(
                mContext, hmi.common.resources.R.drawable.widget_preset_bt_bg));
        mThirdPreset.setBackground(MediaUtils.getImageResource(
                mContext, hmi.common.resources.R.drawable.widget_preset_bt_bg));
        if (position == MediaConstants.INDEX_ZERO) {
            mFirstPreset.setSelected(true);
            mSecondPreset.setSelected(false);
            mThirdPreset.setSelected(false);
        } else if (position == MediaConstants.INDEX_ONE) {
            mFirstPreset.setSelected(false);
            mSecondPreset.setSelected(true);
            mThirdPreset.setSelected(false);
        } else if (position == MediaConstants.INDEX_TWO) {
            mFirstPreset.setSelected(false);
            mSecondPreset.setSelected(false);
            mThirdPreset.setSelected(true);
        } else {
            mFirstPreset.setSelected(false);
            mSecondPreset.setSelected(false);
            mThirdPreset.setSelected(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find current sirius preset index.
     * @param position : highlight index.
     * @return highlightIndex : current channel preset index
     */
    private int highlightIndexSirius(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "touch_preset_position" + position);

        int highlightIndex = SiriusxmConstants.INVALID_VALUE;
        long currentChannel = mMixedPresetPresenter.getCurrentSxmChannel();

        ChannelContent channelContent = mPresetList.get(position).getChannelContent();
        if (channelContent != null && channelContent.getChannelNum() == currentChannel
                && !channelContent.isMature()) {
            highlightIndex = position;
        } else {
            TraceLog.log(Log.INFO, TAG, "chanelContent is null");
        }
        if (highlightIndex != SiriusxmConstants.INVALID_VALUE) {
            mMixedPresetPresenter.setHighlightedIndex(highlightIndex);
        }
        TraceLog.exitLog();
        return highlightIndex;
    }

    /**
     * @brief Method to get the selected channel.
     * @param channelType : Selected channel type.
     */
    private void onItemSelected(int channelType) {
        SiriusxmChannelContent siriusxmChannelContent = new SiriusxmChannelContent();
        if (mChannelContent != null) {
            TraceLog.log(Log.INFO, TAG, "Channel content is" + mChannelContent);
            siriusxmChannelContent.setChannelNum(mChannelContent.getChannelNum());
            siriusxmChannelContent.setChannelName(mChannelContent.getChannelName());
            siriusxmChannelContent.setAwayTeamName(mChannelContent.getAwayTeamName());
            siriusxmChannelContent.setAwayTeamNickName(mChannelContent.getAwayTeamNickName());
            siriusxmChannelContent.setHomeTeamAbvn(mChannelContent.getHomeTeamAbvn());
            siriusxmChannelContent.setHomeTeamName(mChannelContent.getHomeTeamName());
            siriusxmChannelContent.setHomeTeamNickName(mChannelContent.getHomeTeamNickName());
            siriusxmChannelContent.setAwayTeamAbvn(mChannelContent.getAwayTeamAbvn());
            siriusxmChannelContent.setContentType(mChannelContent.getContentType());
            siriusxmChannelContent.setArtist(mChannelContent.getArtist());
            siriusxmChannelContent.setAwayTeamLogo(mChannelContent.getAwayTeamLogo());
            siriusxmChannelContent.setChannelDescription(mChannelContent.getChannelDescription());
            siriusxmChannelContent.setChannelLogo(mChannelContent.getChannelLogo());
            siriusxmChannelContent.setHomeTeamLogo(mChannelContent.getHomeTeamLogo());
            siriusxmChannelContent.setScore(mChannelContent.getScore());
            siriusxmChannelContent.setSelectedCategory(mChannelContent.getSelectedCategory());
            siriusxmChannelContent.setWSID(mChannelContent.getWsId());
            siriusxmChannelContent.setIsMature(mChannelContent.getMature());
            if (mChannelContent.getChannelAvailability() == MediaConstants.CONST_ZERO) {
                siriusxmChannelContent.setChannelAvailability(true);
            }
        }

        com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationIdInfo
                stationIdInfo = new com.mitsubishielectric.ahu.lib
                .siriusxmserviceinterface.StationIdInfo();
        stationIdInfo.setBand(Constants.INVALID_VALUE);
        stationIdInfo.setLogicalid(Constants.INVALID_VALUE);
        stationIdInfo.setLogicalidtype(Constants.INVALID_VALUE);
        stationIdInfo.setPhysicalid(Constants.INVALID_VALUE);
        stationIdInfo.setPhysicalidtype(Constants.INVALID_VALUE);
        com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationInfo
                stationInfo = new com.mitsubishielectric.ahu.lib
                .siriusxmserviceinterface.StationInfo();
        stationInfo.setBandMode(Constants.INVALID_VALUE);
        stationInfo.setFrequency(Constants.INVALID_VALUE);
        stationInfo.setGenreName("");
        stationInfo.setId(stationIdInfo);
        stationInfo.setSignalStrength(Constants.INVALID_VALUE);
        stationInfo.setStationName("");
        SiriusxmPresetContent presetContent = new SiriusxmPresetContent();
        presetContent.setStationInfo(stationInfo);
        presetContent.setSetChannelContent(siriusxmChannelContent);
        presetContent.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
        presetContent.getChannelContent().setContentType(siriusxmChannelContent.getContentType());
        presetContent.getChannelContent().setIsMature(siriusxmChannelContent.isMature());
        mMixedPresetPresenter.getSportsAlerts();
        if (channelType == SiriusxmConstants.VehicleFavType.CHANNEL) {
            siriusxmChannelContent.setSelectedCategory(SiriusxmConstants.VehicleFavType.CHANNEL);
            presetContent.getChannelContent().setChannelAvailability(siriusxmChannelContent.getChannelAvailability());
        } else if (channelType == SiriusxmConstants.VehicleFavType.HOME_TEAM) {
            presetContent.getChannelContent().setChannelAvailability(siriusxmChannelContent.getChannelAvailability());
            presetContent.getChannelContent().setChannelNum(siriusxmChannelContent.getChannelNum());
            presetContent.getChannelContent().setWSID(siriusxmChannelContent.getWSID());
            if (!TextUtils.isEmpty(siriusxmChannelContent.getChannelName())) {
                presetContent.getChannelContent().setChannelName(siriusxmChannelContent.getHomeTeamName());
            } else {
                presetContent.getChannelContent().setChannelName(siriusxmChannelContent.getHomeTeamAbvn());
            }
            presetContent.getChannelContent().setChannelLogo(siriusxmChannelContent.getHomeTeamLogo());
            siriusxmChannelContent.setSelectedCategory(SiriusxmConstants.VehicleFavType.HOME_TEAM);
        } else if (channelType == SiriusxmConstants.VehicleFavType.AWAY_TEAM) {
            presetContent.getChannelContent().setChannelNum(siriusxmChannelContent.getChannelNum());
            presetContent.getChannelContent().setWSID(siriusxmChannelContent.getWSID());
            if (!TextUtils.isEmpty(siriusxmChannelContent.getChannelName())) {
                presetContent.getChannelContent().setChannelName(siriusxmChannelContent.getAwayTeamName());
            } else {
                presetContent.getChannelContent().setChannelName(siriusxmChannelContent.getHomeTeamAbvn());
            }
            presetContent.getChannelContent().setChannelLogo(siriusxmChannelContent.getAwayTeamLogo());
            siriusxmChannelContent.setSelectedCategory(SiriusxmConstants.VehicleFavType.AWAY_TEAM);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE,
                    "onItemSelected : Invalid SXM Channel type");
        }
        presetContent.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
        int storeStatus;
        storeStatus = mMixedPresetPresenter.storeMixedPreset(mLongPressItemIndex, presetContent);
        TraceLog.log(Log.INFO, TAG, " onItemSelected storeStatus: " + storeStatus);
        if (storeStatus == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
            mMixedPresetPresenter.setLowestIndexPreset(false);
            mMixedPresetPresenter.setHighlightedIndex(mLongPressItemIndex - MediaConstants.CONST_ONE);
            mMixedPresetPresenter.setTouchedPresetItemPosition(mLongPressItemIndex - MediaConstants.CONST_ONE);
            mMixedPresetPresenter.setPresetButtonPressStatus(true);
        }
    }

    /**
     * @brief Method to perform preset switch (hide/unhide) button click.
     */
    private void onPresetSwitchClick(boolean status) {
        if (!status) {
            mPresetLayout.setVisibility(View.GONE);
            mPresetArrowIcon.setRotation(SiriusXmConstants.SXM_ROTATE_180);
            mShowHide = status;
            mPresetControlText.setText(mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_textview_fav_bar_show_text));
            setMargins(mControlLayout, MediaConstants.CONST_ZERO,
                    (int) mContext.getResources().getDimension(R.dimen.sxm_widget_control_lay_margin_top),
                    MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
            setMargins(mProgressBarLayout, MediaConstants.CONST_ZERO,
                    (int) mContext.getResources().getDimension(R.dimen.sxm_widget_progress_lay_margin_top),
                    MediaConstants.CONST_ZERO,
                    (int) mContext.getResources().getDimension(R.dimen.sxm_widget_progress_lay_margin_bottom));
        } else {
            mPresetControlText.setText(mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_textview_fav_bar_hide_text));
            mPresetArrowIcon.setRotation(SiriusXmConstants.SXM_ROTATE_ZERO);
            mPresetLayout.setVisibility(View.VISIBLE);
            mShowHide = status;
            setMargins(mControlLayout, MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO,
                    MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
            setMargins(mProgressBarLayout, MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO,
                    MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
        }
    }

    /**
     * @brief Method to set the values to the widget presets.
     * @param position : int position of the preset.
     * @param index : indexing text view.
     * @param channel : channel name text vew.
     * @param frequency : frequency text view.
     * @param logo : Channel logo for sxm.
     * @param background : Background of the preset layout.
     */
    private void setPreset(int position, TextView index, TextView channel, TextView frequency, ImageView logo,
                           RelativeLayout background) {
        TraceLog.entryLog();
        logo.setVisibility(View.GONE);
        frequency.setVisibility(View.VISIBLE);
        background.setBackground(ContextCompat.getDrawable(mContext,
                hmi.common.resources.R.drawable.widget_preset_bt_bg));
        index.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
        logo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
        channel.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
        frequency.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
        frequency.setMaxLines(MediaConstants.CONST_ONE);
        if (mPresetList.get(position).getSourceType() == SiriusxmConstants.PRESET_SOURCE_RADIO) {
            setRadioPreset(position, index, channel, frequency);
        } else if (mPresetList.get(position).getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
            // inflate siriusxm contents
            setSiriusxmPreset(position, index, channel, frequency, logo, background);
        } else {
            index.setVisibility(View.VISIBLE);
            channel.setVisibility(View.VISIBLE);
            ++position;
            index.setText(String.format(Locale.ENGLISH, "%d" + "%S", position, MediaConstants.CHAR_DOT));
            frequency.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));
            frequency.setText(mContext.getResources()
                    .getText(hmi.common.resources.R.string.radio_empty_mixed_preset_text));
            channel.setText(MediaConstants.EMPTY_STRING);
            frequency.setMaxLines(MediaConstants.CONST_TWO);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the values to the widget presets when source is Radio.
     * @param position : int position of the preset.
     * @param index : indexing text view.
     * @param channel : channel name text vew.
     * @param frequency : frequency text view.
     */
    private void setRadioPreset(int position, TextView index, TextView channel, TextView frequency) {
        String presetFrequency = "";
        if (mPresetList.get(position).getBand() == Constants.SourceType.RADIO_FM) {
            if (mMixedPresetPresenter.getFm2Presence() == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT
                    && mPresetList.get(position).getStationName() != null
                    && !mPresetList.get(position).getStationName().isEmpty()) {
                presetFrequency = String.valueOf(mPresetList.get(position).getStationName());
            } else {
                presetFrequency = String.valueOf(RadioUtils.getFreqForPresetInfo(
                        mPresetList.get(position)));
            }
        } else if (mPresetList.get(position).getBand() == Constants.SourceType.RADIO_AM) {
            presetFrequency = String.valueOf(mPresetList.get(position).getFrequency());
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE,
                    "setRadioPreset : Preset not FM or AM");
        }
        TraceLog.log(Log.DEBUG, MediaConstants.RADIO_TAG,
                "Preset frequency : " + presetFrequency);
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_ADAPTER_PRESET_FREQ, presetFrequency);
        int band = mPresetList.get(position).getBand();
        String bandName = "";
        switch (band) {
            case Constants.SourceType.RADIO_AM:
                bandName = BAND_AM;
                break;
            case Constants.SourceType.RADIO_FM:
                bandName = BAND_FM;
                break;
            case Constants.SourceType.DAB:
                bandName = DAB;
                presetFrequency = setDabPreset(position, presetFrequency);
                break;
            case INVALID_RADIO_BAND:
                presetFrequency = mContext.getResources()
                        .getText(hmi.common.resources.R.string.radio_empty_mixed_preset_text).toString();
                bandName = MediaConstants.EMPTY_STRING;
                frequency.setMaxLines(MediaConstants.CONST_TWO);
                break;
            default:
                mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE,
                        "setRadioPreset : Band not defined");
                break;
        }
        index.setVisibility(View.VISIBLE);
        channel.setVisibility(View.VISIBLE);
        ++position;
        index.setText(String.format(Locale.ENGLISH, "%d" + "%S", position, MediaConstants.CHAR_DOT));
        channel.setText(bandName);
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
            frequency.setText(presetFrequency);
        } else if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            frequency.setText(presetFrequency);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Screen size other than available ones");
        }
    }

    /**
     * @brief Method to set the values to the widget presets when source is Dab.
     * @param position : Position of preset
     */
    private String setDabPreset(int position, String presetFrequency) {
        PresetInfo presetInfo = mPresetList.get(position);
        if (presetInfo.getStationShortName() != null && !mPresetList.get(position)
                .getStationShortName().isEmpty()) {
            presetFrequency = presetInfo.getStationShortName();
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "Short label : " + presetFrequency);
            mLogUtility.info(DabHmiLogIds.DAB_STATION_NAME_SHORT_LABEL, presetFrequency);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "Short label not available");
        }
        return presetFrequency;
    }

    /**
     * @brief Method to set the values to the widget presets when source is SiriusXM.
     * @param position : int position of the preset.
     * @param index : indexing text view.
     * @param channel : channel name text vew.
     * @param frequency : frequency text view.
     * @param logo : Channel logo for sxm.
     * @param background : Background of the preset layout.
     */
    private void setSiriusxmPreset(int position, TextView index, TextView channel, TextView frequency, ImageView logo,
                                   RelativeLayout background) {
        background.setSoundEffectsEnabled(false);
        index.setVisibility(View.VISIBLE);
        channel.setVisibility(View.VISIBLE);
        channel.setText(MediaConstants.EMPTY_STRING);
        frequency.setText(MediaConstants.EMPTY_STRING);
        ChannelContent channelContent = mPresetList.get(position).getChannelContent();
        if (channelContent != null) {
            if (checkContentType(channelContent)) {
                Uri imageUri = null;
                if (channelContent.getChannelLogo() != null) {
                    imageUri = Uri.parse(channelContent.getChannelLogo());
                }
                logo.setVisibility(View.GONE);
                frequency.setVisibility(View.GONE);
                if (imageUri != null) {
                    setImageUri(logo, imageUri, frequency, channelContent);
                } else {
                    frequency.setVisibility(View.VISIBLE);
                    frequency.setText(channelContent.getChannelName());
                }
            }
            if (channelContent.isMature()
                    || !SiriusxmUtils.handleTeamAndChannelAvailability(mPresetList.get(position))) {
                int highlightedIndex = mMixedPresetPresenter.getHighLightedIndex();
                if (highlightedIndex == position) {
                    // For removing highlight if preset item is disabled
                    mMixedPresetPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
                }
                background.setBackground(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.widget_preset_bt_bg_disabled));
                index.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));
                logo.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
                channel.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));
                frequency.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));

            } else {
                background.setBackground(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.widget_preset_bt_bg));
                index.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
                logo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                channel.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
                frequency.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
            }
            ++position;
            index.setText(String.valueOf(position));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "setSiriusxmPreset : channelContent");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check the content type of the channel.
     * @param  channelContent : Channel content.
     * @return boolean : True if content type is sports or live.
     */
    private boolean checkContentType(ChannelContent channelContent) {
        boolean status;
        if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE || channelContent
                .getContentType() == SiriusxmConstants.ChannelType.SPORTS) {
            status = true;
        } else {
            status = false;
        }
        return status;
    }

    /**
     * @brief Method to set image uri.
     * @param logo : Channel logo for sxm.
     * @param imageUri : Instance of Uri.
     * @param frequency : frequency text view.
     * @param channelContent : Instance of channel content.
     */
    private void setImageUri(ImageView logo, Uri imageUri, TextView frequency, ChannelContent channelContent) {
        logo.setImageURI(null);
        logo.setImageURI(imageUri);
        if (logo.getDrawable() == null) {
            frequency.setVisibility(View.VISIBLE);
            frequency.setText(channelContent.getChannelName());
        } else {
            logo.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief  Highlight the index of passed station index based on siriusxm channel.
     * @param  channelNumber : Current channel number.
     * @return boolean : True if current item to be highlighted.
     */
    private boolean setPlayingStationIndexSirius(long channelNumber) {
        TraceLog.entryLog();
        boolean lowerStatus = true;
        int initialSize = mMixedPresetPresenter.getVisibleItemCount(mContext);
        mPresetList = mMixedPresetPresenter.getPresetListVisibleItems(initialSize);
        boolean isSeek = false;
        try {
            isSeek = ServiceInterfaceManager.getInstance().getSiriusxmServiceInterface().isSeekEnabled();
            ServiceInterfaceManager.getInstance().getSiriusxmServiceInterface().setSeekEnabled(false);
        } catch (RemoteException e) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR,
                    "isSeekEnabled(): seek not enabled");
        }
        mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE, "isSeek :" + isSeek);
        if (mPresetList != null && (mMixedPresetPresenter.getLowestIndexPreset() || isSeek)) {
            setCurrentStationIndex(channelNumber);
            lowerStatus = false;
        } else {
            mPreviousIndex = mMixedPresetPresenter.getHighLightedIndex();
        }
        TraceLog.exitLog();
        return lowerStatus;
    }

    /**
     * @brief Highlight the current station index.
     * @param channelNumber : Current channel number.
     */
    private void setCurrentStationIndex(long channelNumber) {
        int currentStationIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        int count = MediaConstants.CONST_ZERO;
        for (int index = MediaConstants.INDEX_ZERO; index < mPresetList.size(); index++) {
            ChannelContent channelContent = mPresetList.get(index).getChannelContent();
            if (channelContent != null && channelContent.getChannelNum() == channelNumber) {
                currentStationIndex = index;
                if (channelContent.getChannelNum() == 0L) {
                    count++;
                }
                break;
            }
        }
        mMixedPresetPresenter.setHighlightedIndex(currentStationIndex);
        mPreviousIndex = currentStationIndex;
        if (channelNumber != MediaConstants.CONST_ZERO && count == mPresetList.size()) {
            mMixedPresetPresenter.setLowestIndexPreset(false);
        }
    }

    /**
     *@brief Method to highlight the preset item based on preset position.
     */
    private void highlightPresetItem() {
        mMixedPresetPresenter.setHighlightedIndex(mMixedPresetPresenter.getHighLightedIndex());
    }

    /**
     * @brief Method to perform replay button click.
     */
    private void onReplayClick() {
        TraceLog.log(Log.INFO, TAG, "onReplayClick: " + mIsVisibleReplay);
        if (mIsVisibleReplay) {
            if (!mIsTwentyFiveWidget && mProgressBarLayout.getVisibility() == View.VISIBLE) {
                mProgressBarLayout.setVisibility(View.INVISIBLE);
            }
            resetReplayButton();
        } else {
            if (!mIsTwentyFiveWidget && mProgressBarLayout.getVisibility() != View.VISIBLE) {
                startProgressBarTimer();
            }
            mIsVisibleReplay = true;
            mRelativeLayoutPlaybackControlSiriusContainer.setVisibility(View.VISIBLE);
            mRelativeLayoutSiriusxmTuneControlContainer.setVisibility(View.GONE);
            mSiriusxmMetadataPresenter.setReplayToggleState(true);
            setBackgroundColor();
        }
    }

    /**
     * @brief Method to reset replay button .
     */
    private void resetReplayButton() {
        TraceLog.entryLog();
        mRelativeLayoutPlaybackControlSiriusContainer.setVisibility(View.GONE);
        mRelativeLayoutSiriusxmTuneControlContainer.setVisibility(View.VISIBLE);
        mSiriusxmMetadataPresenter.setReplayToggleState(false);
        removeBackgroundColor();
        mIsVisibleReplay = false;
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to refresh the widget preset list view.
     */
    private void refreshPresetView() {
        boolean lowerStatus = true;
        if (mMixedPresetPresenter.getCurrentSourceState().getSourceType()
                == Constants.SourceType.SIRIUS_XM) {
            lowerStatus = setPlayingStationIndexSirius(mMixedPresetPresenter.getLoadingStateInfoChannel());
        } else {
            TraceLog.log(Log.INFO, TAG, "Source is not siriusxm");
        }
        getPresetList(lowerStatus);
    }

    /**
     * @brief  Method to refresh the widget preset list view.
     */
    private void refreshPresetViewOnResume() {
        if (mMixedPresetPresenter.getCurrentSourceState().getSourceType()
                == Constants.SourceType.SIRIUS_XM) {
            highlightPresetItem();
        } else {
            TraceLog.log(Log.INFO, TAG, "Source is not siriusxm");
        }
        getPresetList(true);
    }

    /**
     * @brief Method to set margin for a view programmatically.
     * @param view : Object of view.
     * @param left : Left margin in px.
     * @param top : Top margin in px.
     * @param right : Right margin in px.
     * @param bottom : Bottom margin in px.
     */
    private void setMargins(View view, int left, int top, int right, int bottom) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            params.setMargins(left, top, right, bottom);
            view.requestLayout();
        }
    }

    /**
     * @brief Method used to notify play head controls.
     * @param playHeadControl : Object containing play head control data.
     */
    @Override
    public void notifyPlayHeadControl(PlayHeadControl playHeadControl) {
        boolean isBackwardSkipAllowed = playHeadControl.isBackwardSkipAllowed();
        boolean isForwardSkipAllowed = playHeadControl.isForwardSkipAllowed();
        TraceLog.log(Log.INFO, TAG, "notifyPlayHeadControl isBackwardSkipAllowed:"
                + isBackwardSkipAllowed + " isForwardSkipAllowed:" + isForwardSkipAllowed);
        mForwardEnable = isForwardSkipAllowed;
        mBackWardEnable = isBackwardSkipAllowed;
        if (isForwardSkipAllowed) {
            showSkipForward();
        } else {
            showLiveIcon();
        }
        if (!isBackwardSkipAllowed) {
            disableSkipBackward();
        }
    }

    /**
     * @brief Method to notify source change.
     * @param sourceStateInfo : current source state.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        if (sourceStateInfo.getSourceType()
                == Constants.SourceType.SIRIUS_XM) {
            refreshPresetView();
            resetReplayButton();
        }
    }

    /**
     * @brief Method to get siriusxm game event.
     * @param presetInfo : preset info
     */
    @Override
    public void onNotifyPresetGameEventInfo(SiriusxmPresetInfo presetInfo) {
        TraceLog.entryLog();
        if (presetInfo != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "onNotifyPresetGameEventInfo widget");

            Intent intent = new Intent(getContext(), SiriusxmWidgetPopupActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra(SiriusXmConstants.PRESET_INFO_CHANNEL_CONTENT, presetInfo.getChannelContent());
            intent.putExtra(SiriusXmConstants.POPUP_MODEL_GAME_SCHEDULED, true);
            startActivity(intent);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onNotifyPresetGameEventInfo : presetInfo is null");
        }
        TraceLog.exitLog();
    }
}