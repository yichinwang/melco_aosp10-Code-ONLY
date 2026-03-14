/**
 * @file      SiriusxmMetadataFragment.java
 * @brief     This file contains the implementation of the siriusxm metadata display fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.BidiFormatter;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.DirectTuneCallback;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief Implementation for SiriusxmMetadataFragment class.
 *        This class contains the implementations of Siriusxm MetaDataFragment and
 *        also extends MediaBaseFragment class.
 */
public class SiriusxmMetadataFragment extends MediaBaseFragment implements ISiriusxmMetadataView,
        View.OnClickListener, IBasePager {

    /**
     * String to store name of this fragment.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * ConstraintLayout to keep normal broadcast layout.
     */
    private ConstraintLayout mConstraintLayoutNormal;

    /**
     * ConstraintLayout to keep sports pxp broadcast layout.
     */
    private ConstraintLayout mConstraintLayoutSports;

    /**
     * Text view to store channel number.
     */
    private TextView mChannelNumber;

    /**
     * Text view to store channel name.
     */
    private TextView mChannelName;

    /**
     * Text view to store Media Fragment instance.
     */
    private MediaFragment mMediaFragment;

    /**
     * Text view to store siriusxm artistname.
     */
    private TextView mArtistName;

    /**
     * Text view to store siriusxm track name.
     */
    private TextView mTrackName;

    /**
     * TextView to store siriusxm sports pxp channel number.
     */
    private TextView mTextViewSportsChannelNumber;

    /**
     * TextView to store siriusxm sports pxp channel name.
     */
    private TextView mTextViewSportsChannelName;

    /**
     * TextView to store siriusxm sports pxp game score.
     */
    private TextView mTextViewSportsScore;

    /**
     * TextView to store siriusxm sports pxp game time.
     */
    private TextView mTextViewSportsGameTime;

    /**
     * ImageView to keep siriusxm sports pxp visitor team ball possession.
     */
    private ImageView mImageViewSportsVisitorPosn;

    /**
     * ImageView to keep siriusxm sports pxp home team ball possession.
     */
    private ImageView mImageViewSportsHomePosn;

    /**
     * ImageView to keep siriusxm sports pxp top/bottom indicator.
     */
    private ImageView mImageViewSportsTopBotIndicator;

    /**
     * ImageView to keep siriusxm sports pxp home team favorite.
     */
    private ImageView mImageViewSportsHomeFav;

    /**
     * ImageView to keep siriusxm sports pxp visitor team favorite.
     */
    private ImageView mImageViewSportsVisitorFav;

    /**
     * RelativeLayout to keep siriusxm sports pxp visitor team logo.
     */
    private RelativeLayout mRelativeLayoutSportsVisitorLogo;

    /**
     * RelativeLayout to keep siriusxm sports pxp home team logo.
     */
    private RelativeLayout mRelativeLayoutSportsHomeLogo;

    /**
     * RelativeLayout to store siriusxm sports pxp visitor abbreviation text.
     */
    private RelativeLayout mRelativeLayoutSportsVisitorText;

    /**
     * RelativeLayout to store siriusxm sports pxp home abbreviation text.
     */
    private RelativeLayout mRelativeLayoutSportsHomeText;

    /**
     * TextView to store siriusxm sports pxp visitor abbreviation text.
     */
    private TextView mTextViewSportsVisitorText;

    /**
     * TextView to store siriusxm sports pxp home abbreviation text.
     */
    private TextView mTextViewSportsHomeText;

    /**
     * ImageView to keep siriusxm sports pxp visitor team logo.
     */
    private ImageView mImageViewSportsVisitorLogo;

    /**
     * ImageView to keep siriusxm sports pxp home team logo.
     */
    private ImageView mImageViewSportsHomeLogo;

    /**
     * ImageView to keep siriusxm sports pxp home feed indicator.
     */
    private ImageView mImageViewSportsHomeFeed;

    /**
     * ImageView to store siriusxm sports pxp visitor feed indicator.
     */
    private ImageView mImageViewSportsVisitorFeed;

    /**
     * Variable to store ImageView for related button.
     */
    private ImageView mImageViewRelated;

    /**
     * Variable to store ImageView for related button.
     */
    private ImageView mImageViewRelatedSports;

    /**
     * Variable to store Linear layout for related button.
     */
    private LinearLayout mRelatedLayout;

    /**
     * Variable to store Linear layout for Sports related button.
     */
    private LinearLayout mRelatedLayoutSports;

    /**
     * Text view to store Boolean value of Related button.
     */
    private Boolean mIsRelatedEnable = false;

    /**
     * ImageView to store siriusxm album art.
     */
    private ImageView mAlbumArt;

    /**
     * Variable to store application Context.
     */
    private Context mContext;

    /**
     * Interface for metadata presenter implementation.
     */
    private ISiriusxmMetadataPresenter mSiriusxmMetadataPresenter;

    /**
     * Boolean to store whether linear tuner currently showing or not.
     */
    private boolean mIsLinearTunerShown;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Instance of SiriusxmSetArtistNotificationFragment.
     */
    private SiriusxmSetArtistNotificationFragment mSiriusxmSetArtistNotificationFragment;

    /**
     * Instance of SiriusxmSetSportsNotificationFragment.
     */
    private SiriusxmSetSportsNotificationFragment mSiriusxmSetSportsNotificationFragment;

    /**
     * Variable to store SiriusxmRelatedContentFragment.
     */
    private SiriusxmRelatedContentFragment mSiriusxmRelatedContentFragment;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store lastly click item time.
     */
    private long mTimeTakenLastClick = SiriusxmConstants.ZERO_VALUE;

    /**
     * Variable to store INotifySuppressControls.
     */
    private SiriusxmMetadataPresenterImpl.INotifySuppressControls mNotifySuppressControls;

    /**
     * Variable to store ArtistSongAlertInfo
     */
    private ArtistSongAlertInfo mArtistSongAlertInfo;

    /**
     * Variable to store notification icon.
     */
    private ImageView mImageNotificationIcon;

    /**
     * Variable to store sports notification icon.
     */
    private ImageView mImageSportsNotificationIcon;

    /**
     * Variable to store notification icon container.
     */
    private LinearLayout mLinearNotificationIcon;

    /**
     * Variable to store sports notification icon container.
     */
    private LinearLayout mLinearSportsNotificationIcon;

    /**
     * Variable to store notification icon status.
     */
    private boolean mNotificationIconStatus;

    /**
     * Member variable to store the antenna availability.
     */
    private boolean mAntennaAvailable = true;

    /**
     * Member variable to store the audio availability.
     */
    private boolean mAudioAvailable = true;

    /**
     * Member variable to store the signal availability.
     */
    private boolean mSignalAvailable = true;

    /**
     * Variable to store channel logo.
     */
    private ImageView mChannelLogo;

    /**
     * Variable to store object of subscribe button.
     */
    private RelativeLayout mSubscribeButton;

    /**
     * Variable to store object of channel name.
     */
    private TextView mTextViewChannelName;


    /**
     * Variable to store object of channel name.
     */
    private TextView mSportsChannelNameSevenInch;

    /**
     * Variable to store object of league logo.
     */
    private ImageView mLeagueLogo;

    /**
     * Variable to store object of sports channel name.
     */
    private TextView mSportsChannelName;

    /**
     * Variable to store channel logo uri.
     */
    private Uri mChannelLogoUri;

    /**
     * Variable to store sports league logo uri.
     */
    private Uri mLeagueLogoUri;

    /**
     * Variable to store sports home logo uri.
     */
    private Uri mHomeLogoUri;

    /**
     * Variable to store sports visitor uri.
     */
    private Uri mVisitorLogoUri;

    /**
     * Variable to store channel category background uri.
     */
    private Uri mCategoryUri;

    /**
     * Variable to store DirectTuneCallback instance.
     */
    private DirectTuneCallback mDirectTuneCallback;

    /**
     * Variable to store Metadata fragment page selected or not.
     */
    private boolean mIsPageSelected = true;

    /**
     * Variable to store background image uri.
     */
    private Uri mBackgroundImageUri;

    /**
     * Variable to store fragment is in onPause.
     */
    private boolean mIsPaused = true;

    /**
     * @brief Variable to get the status of manage button click
     */
    private IManageBtnClickCallBack mManageBtnClickCallBack = clickFrom ->
        navigateToManageNotification(MediaConstants.TabIndex.SETTINGS, clickFrom);

    /**
     * @brief Siriusxm Metadata fragment constructor.
     */
    public SiriusxmMetadataFragment() {
        mSiriusxmMetadataPresenter = new SiriusxmMetadataPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mSiriusxmMetadataPresenter);
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return view : Object of View.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ONCREATE_VIEW);
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_metadata_siriusxm, container, false);
        mContext = view.getContext();
        initView(view);
        mSiriusxmMetadataPresenter.onInitialiseView();
        mSiriusxmMetadataPresenter.checkSubscriptionStatus();
        Bundle bundle = getArguments();
        if (bundle != null && bundle.containsKey(MediaConstants.BUNDLE_DIRECT_TUNE_PARCEL_KEY)) {
            mDirectTuneCallback = bundle.getParcelable(MediaConstants.BUNDLE_DIRECT_TUNE_PARCEL_KEY);
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method to handle the click event.
     * @param view : View object.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ONCLICK, viewId);
        if (viewId == R.id.linear_layout_notification_layout
                || viewId == R.id.linear_layout_sports_notification_layout) {
            // For adding set notification fragment.
            setSportsOrLiveNotificationIcon();
        } else if (viewId == R.id.text_channel_no) {
            mDirectTuneCallback.addDirectTune();
        } else if (viewId == R.id.relative_layout_visitor_logo || viewId == R.id.relative_layout_abbvr) {
            mSiriusxmMetadataPresenter.sportsTeamTuner(SiriusxmConstants.AudioFeed.AWAY);
        } else if (viewId == R.id.relative_layout_home_logo || viewId == R.id.relative_layout_text_home_abbrv) {
            mSiriusxmMetadataPresenter.sportsTeamTuner(SiriusxmConstants.AudioFeed.HOME);
        } else if (viewId == R.id.relative_layout_contextual_btn) {
            mSiriusxmMetadataPresenter.showSubscriptionModal();
        } else if (viewId == R.id.text_channel_no_sirius) {
            mDirectTuneCallback.addDirectTune();
        } else if (viewId == R.id.linear_layout_related
                || viewId == R.id.linear_layout_sports_related) {
            onRelativeButtonClick();
        } else {
            TraceLog.log(Log.INFO, TAG, "Case not handled");
        }
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataFragment : onResume");
        if (mIsPageSelected) {
            if (mSiriusxmMetadataPresenter != null) {
                TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataFragment : onResume"
                        + mSiriusxmMetadataPresenter.getCurrentFragment()
                        + mSiriusxmMetadataPresenter.getChannelTunedStatus());
                mBackgroundImageUri = mSiriusxmMetadataPresenter.getImageUriString();
                if (mBackgroundImageUri == null || mSiriusxmMetadataPresenter.getChannelTunedStatus()) {
                    mBackgroundImageUri = mSiriusxmMetadataPresenter.getPrevChannelUri();
                } else {
                    TraceLog.log(Log.INFO, TAG, "Background uri is null");
                }
                String status = "SiriusxmMetadataFragment : onResume "
                        + mSiriusxmMetadataPresenter.getCurrentFragment();
                TraceLog.log(Log.INFO, TAG, status);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
                mIsLinearTunerShown = ServiceInterfaceManager.getInstance().getMediaHmiData().getLinearTunerStatus();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_LINEAR_TUNER_SHOWN, mIsLinearTunerShown);
                if (!mIsLinearTunerShown) {
                    mSiriusxmMetadataPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_LINEAR_TUNER_SHOWN, mIsLinearTunerShown);
                }
            }
            mIsPaused = false;
            showBackgroundImage(true);
        }
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        mIsPaused = true;
        TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataFragment : onPause");
        removeBackgroundImage(true);
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ON_DESTROY);
        TraceLog.entryLog();
        super.onDestroy();
        if (mSiriusxmMetadataPresenter != null) {
            mSiriusxmMetadataPresenter.killTimer();
            mSiriusxmMetadataPresenter.killBackGroundTimer();
        }
        removeBackgroundImage(true);
        TraceLog.log(Log.INFO, TAG, "onDestroy");
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used when the page is selected to update Album art.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ON_PAGE_SELECTED);
        mIsPageSelected = true;
        mIsLinearTunerShown = ServiceInterfaceManager.getInstance().getMediaHmiData().getLinearTunerStatus();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_LINEAR_TUNER_SHOWN, mIsLinearTunerShown);
        if (mSiriusxmMetadataPresenter != null && !mIsLinearTunerShown && mSiriusxmMetadataPresenter
                .getCurrentSourceState().getSourceType() == Constants.SourceType.SIRIUS_XM) {
            String status = "SiriusxmMetadataFragment : onPageSelected "
                    + mSiriusxmMetadataPresenter.getCurrentFragment();
            TraceLog.log(Log.INFO, TAG, status);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
            mSiriusxmMetadataPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);

            // If linear tuner is shown, no need of update background image at that time.
            showBackgroundImage(true);
        } else {
            TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataFragment : onPageSelected else case");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used when the page is unselected to update Album art with null.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ON_PAGE_UNSELECTED);
        mIsPageSelected = false;
        removeBackgroundImage(true);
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
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_SCREEN_NAVIGATION_EVENT, screen);
        switch (screen) {
            case SiriusxmConstants.Screen.NOW_PLAYING:
                dismissSetArtistNotificationView();
                dismissSetSportsNotificationView();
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
     * @brief Method to display now playing background image.
     * @param isPageSelected  : True if tab switching is occurred.
     */
    public void showBackgroundImage(boolean isPageSelected) {
        boolean isPlayingTab = false;
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                if (((MediaFragment) fragment).getCurrentTabIndex() == MediaConstants.TabIndex.PLAYING) {
                    isPlayingTab = true;
                }
            }
        }
        int currentFragment = mSiriusxmMetadataPresenter.getCurrentFragment();
        boolean bgTimerStatus = mSiriusxmMetadataPresenter.getBackgroundTimerStatus();
        String logMessage = "current Frag: " + currentFragment + "Pause : " + mIsPaused
                + "vis : " + isVisible() + "bgTimer : " + bgTimerStatus
                + "showBackgroundImage: " + isPageSelected + "isPlayingTab: " + isPlayingTab;
        mLogUtility.info(SiriusxmHmiLogIds.SIRIUS_LINEAR_TUNER_BG_UPDATE, logMessage);
        if (isVisible() && !mIsPaused && isPlayingTab) {
            ((MediaMainActivity) mContext).updateAlbumArtForSxm(mBackgroundImageUri, true, isPageSelected);
        } else {
            TraceLog.log(Log.INFO, TAG, "showBackgroundImage: not playing" + currentFragment);
        }
    }

    /**
     * @brief Method to set the background image while exiting linear tuner.
     */
    public void setBackgroundOnExit() {
        int currentFragment = mSiriusxmMetadataPresenter.getCurrentFragment();
        String logMessage = "current Frag on exit: " + currentFragment + "Pause : " + mIsPaused
                + "visibility : " + isVisible();
        mLogUtility.info(SiriusxmHmiLogIds.SIRIUS_LINEAR_TUNER_BG_UPDATE, logMessage);
        if (isVisible() && currentFragment == MediaConstants.FragmentsTag.SXM_LINEAR_TUNER_FRAGMENT && !mIsPaused) {
            ((MediaMainActivity) mContext).updateAlbumArtForSxm(mBackgroundImageUri, true, true);
        } else {
            TraceLog.log(Log.INFO, TAG, "showBackgroundImage: not linear tuner" + currentFragment);
        }
    }

    /**
     * @brief Method to remove now playing background image.
     * @param isThemeUpdate : Whether need to update status bar theme or not.
     */
    @Override
    public void removeBackgroundImage(boolean isThemeUpdate) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SIRIUS_BG_URI_NULL);
        if (isAdded() && mContext != null) {
            ((MediaMainActivity) mContext).updateAlbumArtForSxm(null, isThemeUpdate, false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss set artist notification fragment.
     */
    @Override
    public void dismissSetArtistNotificationView() {
        TraceLog.entryLog();
        if (mSiriusxmSetArtistNotificationFragment != null
                && mSiriusxmSetArtistNotificationFragment.isAdded()) {
            mSiriusxmSetArtistNotificationFragment.dismiss();
        } else {
            TraceLog.log(Log.INFO, TAG, "mSiriusxmSetArtistNotificationFragment is null or not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the related text status.
     * @param status : True or false.
     */
    public void setRelatedTextStatus(boolean status) {
        if (status) {
            enableRelated();
        } else {
            disableRelated();
        }
    }

    /**
     * @brief Method to notify antenna state change.
     * @param isAntennaAvailable : Check if antenna is available.
     */
    @Override
    public void onNotifyAntennaStateEvent(Boolean isAntennaAvailable) {
        TraceLog.entryLog();
        mAntennaAvailable = isAntennaAvailable;
        TraceLog.exitLog();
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
        if (mSiriusxmRelatedContentFragment != null && channelInfoList != null) {
            mSiriusxmRelatedContentFragment.onNotifyRelatedChannelList(channelInfoList);
            int channelListSize = channelInfoList.size();
            TraceLog.log(Log.INFO, TAG, "Channel info size " + channelListSize);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ON_NOTIFY_RELATED_CHANNEL_LIST_SIZE,
                    "onNotifyRelatedChannelList" + channelListSize);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify related list API error.
     */
    @Override
    public void onNotifyRelatedListApiError() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SMPF onNotifyRelatedListApiError call, visibility: "
                + (mSiriusxmRelatedContentFragment != null && mSiriusxmRelatedContentFragment.isVisible()));
        if (mSiriusxmRelatedContentFragment != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_UPDATE_RELATED_AFTER_API_ERROR_CALL);
            mSiriusxmRelatedContentFragment.onNotifyRelatedListApiError();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to called when relative button is clicked
     */
    private void onRelativeButtonClick() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_RELATED_BUTTON_CLICK, mIsRelatedEnable);
        if (mIsRelatedEnable) {
            if (getFragmentManager() != null) {
                mSiriusxmRelatedContentFragment = SiriusxmRelatedContentFragment
                        .initSiriusRelatedContent(getFragmentManager());
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_GET_FRAGMENTMANAGER_IS_NULL);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_RELATED_BUTTON_CLICK_INVALID);
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief This method will notify the signal is available or not.
     * @param availability : Boolean availability true or false.
     */
    public void onNotifySignalStateChangeEvent(boolean availability) {
        mSignalAvailable = availability;
    }

    /**
     * @brief This method will notify the audio is available or not.
     * @param availability : Boolean availability true or false.
     */
    public void onNotifyAudioAvailable(boolean availability) {
        TraceLog.entryLog();
        mAudioAvailable = availability;
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onTuneKnobScrolledRight(int stepSize) {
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
    public void onTuneKnobScrolledLeft(int stepSize) {
        if (mSiriusxmRelatedContentFragment != null && mSiriusxmRelatedContentFragment.isVisible()) {
            mSiriusxmRelatedContentFragment.onHardKeyScrolledLeft(stepSize);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_FRAGMENT_MANAGER_NULL,
                    "onTuneKnobScrollLeftForRelated: SiriusxmRelatedContentFragment is null");
        }
    }

    /**
     * @brief Method to disable the related button.
     */
    public void disableRelated() {
        TraceLog.entryLog();
        if (MediaUtils.isSeven(mContext)) {
            ImageView imageView = null;
            LinearLayout relatedLayout = null;
            if (mSiriusxmMetadataPresenter.getCurrentChannelType()
                    == SiriusxmConstants.ChannelType.SPORTS) {
                imageView = mImageViewRelatedSports;
                relatedLayout = mRelatedLayoutSports;
            } else {
                imageView = mImageViewRelated;
                relatedLayout = mRelatedLayout;
            }
            if (imageView != null && mContext != null && relatedLayout != null) {
                mIsRelatedEnable = false;
                Drawable drawable;
                drawable = ContextCompat.getDrawable(mContext, hmi.common.resources.R.drawable.ic_link_circle_disabled);
                imageView.setImageDrawable(drawable);
                relatedLayout.setEnabled(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable the related button.
     */
    public void enableRelated() {
        TraceLog.entryLog();
        if (MediaUtils.isSeven(mContext)) {
            ImageView imageView = null;
            LinearLayout relatedLayout = null;
            if (mSiriusxmMetadataPresenter.getCurrentChannelType()
                    == SiriusxmConstants.ChannelType.SPORTS) {
                imageView = mImageViewRelatedSports;
                relatedLayout = mRelatedLayoutSports;
            } else {
                imageView = mImageViewRelated;
                relatedLayout = mRelatedLayout;
            }
            if (imageView != null && mContext != null && relatedLayout != null) {
                Drawable drawable;
                drawable = ContextCompat.getDrawable(mContext, hmi.common.resources.R.drawable.ic_link_circle);
                imageView.setImageDrawable(drawable);
                mIsRelatedEnable = true;
                relatedLayout.setEnabled(true);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to dismiss set sports notification fragment.
     */
    @Override
    public void dismissSetSportsNotificationView() {
        TraceLog.entryLog();
        if (mSiriusxmSetSportsNotificationFragment != null
                && mSiriusxmSetSportsNotificationFragment.isAdded()) {
            mSiriusxmSetSportsNotificationFragment.dismiss();
        } else {
            TraceLog.log(Log.INFO, TAG, "mSiriusxmSetSportsNotificationFragment is null or not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set live channel layout visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    @Override
    public void setLiveLayoutVisibility(int status) {
        mConstraintLayoutNormal.setVisibility(status);
    }

    /**
     * @brief Method to set live channel track name in view.
     * @param trackName : Channel track name.
     */
    @Override
    public void setLiveTrackNameText(String trackName) {
        mTrackName.setText(trackName);
    }

    /**
     * @brief Method to set live channel artist name in view.
     * @param artistName : Channel artist name.
     */
    @Override
    public void setLiveArtistNameText(String artistName) {
        mArtistName.setText(artistName);
    }

    /**
     * @brief Method to set live channel number to the view.
     * @param channelNumber : Live channel number.
     */
    @Override
    public void setLiveChannelNumberText(String channelNumber) {
        if (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            if (!channelNumber.equalsIgnoreCase(SiriusxmConstants.INVALID_STRING_VALUE)) {
                mChannelNumber.setVisibility(View.VISIBLE);
                if (getContext() != null) {
                    mChannelNumber.setText(String.format(MediaUtils.getStringFromResource(
                            mContext, hmi.common.resources.R.string.media_siriusxm_ch_constant),
                            channelNumber));
                }
            } else {
                mChannelNumber.setVisibility(View.GONE);
            }
        } else {
            mChannelNumber.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * @brief Method to set live channel name to the view.
     * @param channelNameText : Live channel name.
     */
    @Override
    public void setLiveChannelNameText(String channelNameText) {
        if (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            mTextViewChannelName.setText(channelNameText);
        }
    }

    /**
     * @brief Method to set sports channel live score in view.
     * @param score : Sports channel score.
     */
    @Override
    public void setSportsScoreText(String score) {
        mTextViewSportsScore.setText(unicodeWrap(score));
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
     * @brief Method to set sports channel home team feed icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    @Override
    public void setSportsHomeFeedIconVisibility(int status) {
        mImageViewSportsHomeFeed.setVisibility(status);
    }

    /**
     * @brief Method to set sports channel visitor team feed icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    @Override
    public void setSportsVisitFeedIconVisibility(int status) {
        mImageViewSportsVisitorFeed.setVisibility(status);
    }

    /**
     * @brief Method to set sports channel name to the view.
     * @param channelName : Sports channel name.
     */
    @Override
    public void setSportsChannelNameText(String channelName) {
        mTextViewSportsChannelName.setText(channelName);
    }

    /**
     * @brief Method to set sports layout visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    @Override
    public void setSportsLayoutVisibility(int status) {
        mConstraintLayoutSports.setVisibility(status);
    }

    /**
     * @brief Method to set sports visitor team favorite resource to view.
     * @param resourceId : Icon resource id.
     */
    @Override
    public void setSportsVisitFavImgResource(int resourceId) {
        mImageViewSportsVisitorFav.setImageResource(resourceId);
    }

    /**
     * @brief Method to set sports home team favorite resource to view.
     * @param resourceId : Icon resource id.
     */
    @Override
    public void setSportsHomeFavImgResource(int resourceId) {
        mImageViewSportsHomeFav.setImageResource(resourceId);
    }

    /**
     * @brief Method to set sports channel number to the view.
     * @param channelNumber : Sports channel name.
     */
    @Override
    public void setSportsChannelNumberText(String channelNumber) {
        TraceLog.log(Log.INFO, TAG, "setSportsChannelNumberText "
               + channelNumber);
        if (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            mTextViewSportsChannelNumber.setText(String.format(MediaUtils.getStringFromResource(
                    mContext, hmi.common.resources.R.string.media_siriusxm_ch_constant)
                            .concat(SiriusXmConstants.INVALID_STRING_WHITE_SPACE), channelNumber));
        } else {
            mTextViewSportsChannelNumber.setText(channelNumber);
        }
    }

    /**
     * @brief Method to set channel name and number in metadata
     * @param channelNameText : live channel name.
     * @param channelNumber   : live channel number
     */
    @Override
    public void setLiveChannelNumberNameText(String channelNameText, String channelNumber) {
        mChannelNumber.setVisibility(View.VISIBLE);
        TraceLog.log(Log.INFO, TAG, "setLiveChannelNumberNameText "
                + channelNameText + " number" + channelNumber);
        if (channelNumber != null) {
            String number = String.format((MediaUtils.getStringFromResource(
                    mContext, hmi.common.resources.R.string.media_siriusxm_ch_constant)
                    .concat(SiriusXmConstants.INVALID_STRING_WHITE_SPACE)), channelNumber);
            mChannelNumber.setText(number + SiriusXmConstants.INVALID_STRING_WHITE_SPACE);
            mChannelName.setText(MediaConstants.HYPHEN_STRING_SPACE
                    .concat(channelNameText.trim()));
        } else {
            mChannelNumber.setVisibility(View.GONE);
            mChannelName.setText(channelNameText);
        }
    }

    /**
     * @brief Method to set sports channel number to the view.
     * @param channelNumber : Sports channel number.
     * @param channelName : channelName
     */
    @Override
    public void setSportsChannelNameNumberText(String channelNumber, String channelName) {
        TraceLog.log(Log.INFO, TAG, "setSportsChannelNameNumberText "
                + channelName + " number" + channelNumber);
        if (channelNumber != null) {
            TraceLog.log(Log.INFO, TAG, "setsportsdata channelno not null");
            String number = String.format((MediaUtils.getStringFromResource(
                    mContext, hmi.common.resources.R.string.media_siriusxm_ch_constant)
                    .concat(SiriusXmConstants.INVALID_STRING_WHITE_SPACE)), channelNumber);
            mTextViewSportsChannelNumber.setText(number
                    + SiriusXmConstants.INVALID_STRING_WHITE_SPACE);
            mSportsChannelNameSevenInch.setText(MediaConstants.HYPHEN_STRING_SPACE
                    .concat(channelName.trim()));
        } else {
            TraceLog.log(Log.INFO, TAG, "setsportsdata channelno null");
            mSportsChannelNameSevenInch.setText(channelName);
        }
    }

    /**
     * @brief Method to set sports home ball position icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    @Override
    public void setSportsHomePosnVisibility(int status) {
        mImageViewSportsHomePosn.setVisibility(status);
    }

    /**
     * @brief Method to set sports visitor ball position icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    @Override
    public void setSportsVisitorPosnVisibility(int status) {
        mImageViewSportsVisitorPosn.setVisibility(status);
    }

    /**
     * @brief Method to set sports top/bottom indicator icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    @Override
    public void setSportsTopBotIconVisibility(int status) {
        mImageViewSportsTopBotIndicator.setVisibility(status);
    }

    /**
     * @brief Method to set sports top/bottom indicator icon rotation.
     * @param angle : Imageview rotation angle.
     */
    @Override
    public void setSportsTopBotIconRotation(int angle) {
        mImageViewSportsTopBotIndicator.setRotation(angle);
    }

    /**
     * @brief Method to set sports visitor team favorite icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    @Override
    public void setSportsVisitFavIconVisibility(int status) {
        mImageViewSportsVisitorFav.setVisibility(status);
    }

    /**
     * @brief Method to set sports home team favorite icon visibility.
     * @param status : Visibility- ie: GONE or VISIBLE.
     */
    @Override
    public void setSportsHomeFavIconVisibility(int status) {
        mImageViewSportsHomeFav.setVisibility(status);
    }

    /**
     * @brief Method to handle channel album art and update UI.
     * @param albumArtUri : Album art uri.
     */
    @Override
    public void updateAlbumArt(Uri albumArtUri) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_UPDATE_ALBUM_ART);
        new Handler().post(() -> {
            mAlbumArt.setVisibility(View.VISIBLE);
            if (albumArtUri != null) {
                mAlbumArt.setImageURI(null);
                mAlbumArt.setImageURI(albumArtUri);
                if (mAlbumArt.getDrawable() == null) {
                    mAlbumArt.setVisibility(View.GONE);
                }
            } else {
                mAlbumArt.setVisibility(View.GONE);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used set home and visitor team abbreviation.
     * @param homeTeamAbvn : Home team abbreviation.
     * @param awayTeamAbvn : Visitor team abbreviation.
     */
    @Override
    public void setHomeVisitorAbbrev(String homeTeamAbvn, String awayTeamAbvn) {
        if (!TextUtils.isEmpty(homeTeamAbvn) && mImageViewSportsHomeLogo.getDrawable() == null) {
            mRelativeLayoutSportsHomeText.setVisibility(View.VISIBLE);
            mTextViewSportsHomeText.setText(homeTeamAbvn.trim());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "setHomeVisitorAbbrev : hometeam abbrev is null");
        }
        if (!TextUtils.isEmpty(awayTeamAbvn) && mImageViewSportsVisitorLogo.getDrawable() == null) {
            mRelativeLayoutSportsVisitorText.setVisibility(View.VISIBLE);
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
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_SET_VISITOR_TEAM_LOGO);
        mRelativeLayoutSportsVisitorText.setVisibility(View.GONE);
        mRelativeLayoutSportsVisitorLogo.setVisibility(View.GONE);
        if (imageUriString != null) {
            mImageViewSportsVisitorLogo.setImageURI(null);
            mImageViewSportsVisitorLogo.setImageURI(imageUriString);
            mVisitorLogoUri = imageUriString;
            if (mImageViewSportsVisitorLogo.getDrawable() != null) {
                mRelativeLayoutSportsVisitorLogo.setVisibility(View.VISIBLE);
            } else {
                mRelativeLayoutSportsVisitorText.setVisibility(View.VISIBLE);
            }
        } else {
            mRelativeLayoutSportsVisitorText.setVisibility(View.VISIBLE);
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
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_SET_HOME_TEAM_LOGO);
        mRelativeLayoutSportsHomeText.setVisibility(View.GONE);
        mRelativeLayoutSportsHomeLogo.setVisibility(View.GONE);
        if (imageUriString != null) {
            mImageViewSportsHomeLogo.setImageURI(null);
            mImageViewSportsHomeLogo.setImageURI(imageUriString);
            mHomeLogoUri = imageUriString;
            if (mImageViewSportsHomeLogo.getDrawable() != null) {
                mRelativeLayoutSportsHomeLogo.setVisibility(View.VISIBLE);
            } else {
                mRelativeLayoutSportsHomeText.setVisibility(View.VISIBLE);
            }
        } else {
            mRelativeLayoutSportsHomeText.setVisibility(View.VISIBLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the now playing background image according to existence of uri.
     */
    @Override
    public void setBackgroundImage() {
        TraceLog.entryLog();
        if (getContext() != null) {
            // To load category background.
            Uri categoryImageUri = mSiriusxmMetadataPresenter.getImageUriString();
            mCategoryUri = categoryImageUri != null ? categoryImageUri : mCategoryUri;
            mBackgroundImageUri = mCategoryUri;
            mIsLinearTunerShown = ServiceInterfaceManager.getInstance().getMediaHmiData().getLinearTunerStatus();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_LINEAR_TUNER_SHOWN, mIsLinearTunerShown);
            if (SiriusxmUtils.checkUriExists(getContext(), mBackgroundImageUri)) {
                if (!mIsLinearTunerShown) {
                    // If linear tuner is shown, no need of update background image at that time.
                    Handler backgroundHandler = new Handler();
                    backgroundHandler.postDelayed(() -> {
                        // for updating sxm background only if background timer is not running.
                        TraceLog.log(Log.INFO, TAG, "setBackgroundImage: "
                                + mSiriusxmMetadataPresenter.getBackgroundTimerStatus());
                        if (!mSiriusxmMetadataPresenter.getBackgroundTimerStatus()) {
                            TraceLog.log(Log.INFO, TAG, "BackgroundTimerStatus: is false");
                            showBackgroundImage(false);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "BackgroundTimerStatus: is true");
                        }
                    }, MediaConstants.SXM_NOWPLAY_BACKGROUND_DELAY);
                }
            } else {
                mBackgroundImageUri = null;
                removeBackgroundImage(true);
                TraceLog.log(Log.INFO, TAG, "setBackgroundImage: image Uri is null");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setBackgroundImage: getContext() null");
        }
        TraceLog.exitLog();
    }

    /**
     * Method to hide the album art.
     */
    @Override
    public void hideAlbumArt() {
        mAlbumArt.setVisibility(View.GONE);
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
     * @brief This method will notify get current sports team alert details.
     * @param nowPlayingSportsTeamAlertInfo : Instance of NowPlayingSportTeamAlertInfo.
     */
    @Override
    public void onNotifyCurrentSportsTeamDetails(NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_RECEIVED_CURRENT_SPORTS_DETAILS_EVENT);
        addSetSportsNotification(nowPlayingSportsTeamAlertInfo);
    }

    /**
     * @brief Method to set the fallback handling status.
     * @param isFallback : Fallback status.
     */
    @Override
    public void setFallbackStatus(boolean isFallback) {
        TraceLog.log(Log.INFO, TAG, "Fallback status is : " + isFallback);
    }

    /**
     * @brief Method to set the channel logo.
     * @param channelLogoUri : Channel logo uri.
     * @param shortName : short name
     */
    @Override
    public void setChannelLogo(Uri channelLogoUri, String shortName) {
        TraceLog.entryLog();
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))
                && (mChannelLogo != null && mTextViewChannelName != null)) {
            mChannelLogo.setVisibility(View.GONE);
            mTextViewChannelName.setVisibility(View.GONE);
            if (shortName != null) {
                mTextViewChannelName.setText(shortName);
            }
            if (channelLogoUri != null) {
                mChannelLogo.setImageURI(null);
                mChannelLogo.setImageURI(channelLogoUri);
                mChannelLogoUri = channelLogoUri;
                if (mChannelLogo.getDrawable() == null) {
                    mTextViewChannelName.setVisibility(View.VISIBLE);
                } else {
                    mChannelLogo.setVisibility(View.VISIBLE);
                }
            } else {
                mTextViewChannelName.setVisibility(View.VISIBLE);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide subscribe button.
     */
    @Override
    public void showSubscribeButton() {
        TraceLog.entryLog();
        if (mSubscribeButton != null) {
            mSubscribeButton.setVisibility(View.VISIBLE);
        }
        disableRelated();
        TraceLog.exitLog();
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
        enableRelated();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize view components.
     * @param view : Object of view.
     */
    private void initView(View view) {
        TraceLog.entryLog();
        if (mContext != null) {
            mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        }
        mConstraintLayoutNormal = view.findViewById(R.id.constraint_layout_normal);
        mArtistName = view.findViewById(R.id.text_artistname);
        mTrackName = view.findViewById(R.id.text_siriusxmtrackname);

        mLinearNotificationIcon = view.findViewById(R.id.linear_layout_notification_layout);
        mLinearSportsNotificationIcon = view.findViewById(R.id.linear_layout_sports_notification_layout);
        mLinearNotificationIcon.setOnClickListener(this);
        mLinearSportsNotificationIcon.setOnClickListener(this);
        mImageNotificationIcon = view.findViewById(R.id.image_notification_icon);
        mImageSportsNotificationIcon = view.findViewById(R.id.image_sports_notification_icon);

        // Sports pxp view components
        mConstraintLayoutSports = view.findViewById(R.id.constraint_layout_sports);
        mTextViewSportsChannelNumber = view.findViewById(R.id.text_channel_no);
        mTextViewSportsChannelNumber.setOnClickListener(this);
        mTextViewSportsScore = view.findViewById(R.id.text_score);
        mTextViewSportsGameTime = view.findViewById(R.id.text_game_time);
        mImageViewSportsVisitorPosn = view.findViewById(R.id.image_visitor_possession);
        mImageViewSportsHomePosn = view.findViewById(R.id.image_home_possession);
        mImageViewSportsTopBotIndicator = view.findViewById(R.id.image_top_bottom);
        mImageViewSportsHomeFav = view.findViewById(R.id.image_home_favorite);
        mImageViewSportsVisitorFav = view.findViewById(R.id.image_visitor_favorite);
        mRelativeLayoutSportsHomeText = view.findViewById(R.id.relative_layout_text_home_abbrv);
        mTextViewSportsHomeText = view.findViewById(R.id.text_home_abbrv);
        mRelativeLayoutSportsHomeText.setOnClickListener(this);

        mImageViewSportsHomeFeed = view.findViewById(R.id.image_home_feed);
        mImageViewSportsVisitorFeed = view.findViewById(R.id.image_visitor_feed);
        mRelativeLayoutSportsVisitorText = view.findViewById(R.id.relative_layout_abbvr);
        mRelativeLayoutSportsVisitorText.setOnClickListener(this);
        mTextViewSportsVisitorText = view.findViewById(R.id.text_visitor_abbrv);


        mImageViewSportsVisitorLogo = view.findViewById(R.id.image_visitor_logo);
        mRelativeLayoutSportsVisitorLogo = view.findViewById(R.id.relative_layout_visitor_logo);
        mRelativeLayoutSportsVisitorLogo.setOnClickListener(this);

        mImageViewSportsHomeLogo = view.findViewById(R.id.image_home_logo);
        mRelativeLayoutSportsHomeLogo = view.findViewById(R.id.relative_layout_home_logo);
        mRelativeLayoutSportsHomeLogo.setOnClickListener(this);

        mChannelName = view.findViewById(R.id.text_channel_name_sirius);
        mChannelNumber = view.findViewById(R.id.text_channel_no_sirius);
        mChannelNumber.setOnClickListener(this);
        mImageViewRelated = view.findViewById(R.id.text_related_button);
        mImageViewRelatedSports = view.findViewById(R.id.text_sports_related_button);
        mAlbumArt = view.findViewById(R.id.image_album_art_cover);

        //8.4 screen init view
        if (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            mTextViewChannelName = view.findViewById(R.id.text_view_channel_name);
            mLeagueLogo = view.findViewById(R.id.image_sports_channel_logo);
            mSubscribeButton = view.findViewById(R.id.relative_layout_contextual_btn);
            mSubscribeButton.setOnClickListener(this);
            mChannelLogo = view.findViewById(R.id.image_channel_logo);
            mChannelNumber.setVisibility(View.INVISIBLE);
            mTextViewSportsChannelName = view.findViewById(R.id.text_channel_name);
            mSportsChannelName = view.findViewById(R.id.text_view_channel_name_sports);
        } else {
            mSportsChannelNameSevenInch = view.findViewById(R.id.text_channel_name_sports);
            mRelatedLayoutSports = view.findViewById(R.id.linear_layout_sports_related);
            mRelatedLayoutSports.setOnClickListener(this);
            mRelatedLayout = view.findViewById(R.id.linear_layout_related);
            mRelatedLayout.setOnClickListener(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set sports or live notification Icon
     */
    private void setSportsOrLiveNotificationIcon() {
        TraceLog.entryLog();
        // For adding set notification fragment.
        if (SystemClock.elapsedRealtime() - mTimeTakenLastClick
                < SiriusXmConstants.SXM_TOGGLE_SWITCH_DELAY) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_SET_SPORTS_LIV_ICON_CLICK_REJECTED);
            return;
        }
        mTimeTakenLastClick = SystemClock.elapsedRealtime();
        if (!mNotificationIconStatus || !mAntennaAvailable || (!mSignalAvailable && (mAudioManager != null))) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }

        if (mAudioAvailable && mSiriusxmMetadataPresenter.getCurrentChannelType()
                == SiriusxmConstants.ChannelType.LIVE) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADDSETARTISTNOTIFICATION_CALLED);
            addSetArtistNotification();
        } else if (mAudioAvailable && mSiriusxmMetadataPresenter.getCurrentChannelType()
                == SiriusxmConstants.ChannelType.SPORTS) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_GETSPORTSDETAILS_CALLED);
            getCurrentSportsAlertDetails();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_NO_SPORTS_ARTIST_API_CALLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add set Artist notification fragment.
     */
    private void addSetArtistNotification() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_SET_ARTIST_NOTIFICATION_ENTERED);
        mArtistSongAlertInfo = mSiriusxmMetadataPresenter
                .getCurrentArtistAndSongAlertDetails();
        if (mSignalAvailable) {
            if (mArtistSongAlertInfo != null) {
                Bundle params = new Bundle();
                params.putInt(SiriusXmConstants.BUNDLE_SXM_CHANNELTYPE,
                        mSiriusxmMetadataPresenter.getCurrentChannelType());
                params.putParcelable(SiriusXmConstants.BUNDLE_SXM_ARTISTSONG,
                        mArtistSongAlertInfo);
                FragmentManager fragmentManager = getFragmentManager();
                if (fragmentManager != null) {
                    Fragment dialogFragment = fragmentManager.findFragmentByTag(TAG);
                    if (dialogFragment == null) {
                        mSiriusxmSetArtistNotificationFragment = new SiriusxmSetArtistNotificationFragment();
                        mSiriusxmSetArtistNotificationFragment.setArguments(params);
                        mSiriusxmSetArtistNotificationFragment.setManageBtnCallBack(mManageBtnClickCallBack);
                        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                        mSiriusxmSetArtistNotificationFragment.show(fragmentTransaction, TAG);
                    } else {
                        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_DIALOGFRAGMENT_NOT_NULL);
                    }
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_FRAGMENTMANAGER_NULL);
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ALERT_INFO_NULL);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_ADD_SET_ARTIST_NOTIFICATION_SIGNAL_UNAVAILABLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current sports team alert details.
     */
    private void getCurrentSportsAlertDetails() {
        TraceLog.exitLog();
        mSiriusxmMetadataPresenter.getCurrentSportsAlertDetails();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add set Sports notification fragment.
     * @param nowPlayingSportsTeamAlertInfo : Instance of NowPlayingSportsTeamAlertInfo.
     */
    private void addSetSportsNotification(NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo) {
        TraceLog.entryLog();
        if (nowPlayingSportsTeamAlertInfo != null) {
            Bundle params = new Bundle();
            params.putInt(SiriusXmConstants.BUNDLE_SXM_CHANNELTYPE,
                    mSiriusxmMetadataPresenter.getCurrentChannelType());
            params.putParcelable(SiriusXmConstants.BUNDLE_SXM_SPORTSALERT,
                    nowPlayingSportsTeamAlertInfo);
            FragmentManager fragmentManager = getFragmentManager();
            if (fragmentManager != null) {
                Fragment dialogFragment = fragmentManager.findFragmentByTag(TAG);
                if (dialogFragment == null) {
                    mSiriusxmSetSportsNotificationFragment = new SiriusxmSetSportsNotificationFragment();
                    mSiriusxmSetSportsNotificationFragment.setArguments(params);
                    mSiriusxmSetSportsNotificationFragment.setManageBtnCallBack(mManageBtnClickCallBack);
                    FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                    mSiriusxmSetSportsNotificationFragment.show(fragmentTransaction, TAG);
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_DIALOGFRAGMENT_NULL_SPORTS);
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_FRAGMENTMANAGER_NULL_SPORTS);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_SPORTSALERT_NULL);
        }
        TraceLog.exitLog();
    }



    /**
     * @brief Method to enable or disable the related button.
     * @param status : True to enable the related button.
     */
    @Override
    public void enableRelatedButton(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "EnableRealated status : " + status);
        mIsRelatedEnable = status;
        if (status) {
            enableRelated();
        } else {
            disableRelated();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update replay button
     * @param status : True to enable the replay button.
     */
    public void updateReplayButton(boolean status) {
        if (mNotifySuppressControls != null) {
            mNotifySuppressControls.updateReplayButton(status);
        }
    }

    /**
     * @brief Method used for switch to the mange notification tab.
     * @param position : Tab position.
     * @param clickFrom : It represent the current page artist/sports.
     */
    public void navigateToManageNotification(int position, int clickFrom) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_METADATA_NAVIGATE_MANAGE);
        new Handler(Looper.getMainLooper()).post(() -> {
            TraceLog.entryLog();
            Fragment fragment =
                    getActivity().getSupportFragmentManager()
                            .findFragmentById(R.id.frame_layout_media_fragment);
            if (fragment instanceof MediaFragment) {
                mMediaFragment = (MediaFragment) fragment;
                mMediaFragment.switchTab(position);
                mMediaFragment.navigateToManageNotification(clickFrom);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "navigateToManageNotification: MediaFragment fragment NULL");
            }
            TraceLog.exitLog();
        });
    }

    /**
     * @brief Method to set the INotifySuppressControls click listener.
     * @param notifySuppressControls : Object of INotifySuppressControls.
     */
    public void setSuppressListener(SiriusxmMetadataPresenterImpl.INotifySuppressControls notifySuppressControls) {
        mNotifySuppressControls = notifySuppressControls;
    }

    /**
     * @brief Method to set artist or song alert info.
     * @param artistSongAlertInfo : Object of ArtistSongAlertInfo.
     */
    @Override
    public void setArtistSongAlertInfo(ArtistSongAlertInfo artistSongAlertInfo) {
        mArtistSongAlertInfo = artistSongAlertInfo;
    }

    /**
     * @brief Method to set notification icon based on the status received.
     * @param enableStatus : True to enable or false to disable notification icon.
     */
    @Override
    public void setNotificationIcon(boolean enableStatus) {
        if (enableStatus) {
            if (mImageNotificationIcon.getVisibility() == View.VISIBLE) {
                mImageNotificationIcon.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                mLinearNotificationIcon.setSoundEffectsEnabled(true);
            } else {
                mImageSportsNotificationIcon.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                mLinearSportsNotificationIcon.setSoundEffectsEnabled(true);
            }
            mNotificationIconStatus = true;
        } else {
            if (mImageNotificationIcon.getVisibility() == View.VISIBLE) {
                mImageNotificationIcon.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
                mLinearNotificationIcon.setSoundEffectsEnabled(false);
            } else {
                mImageSportsNotificationIcon.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
                mLinearSportsNotificationIcon.setSoundEffectsEnabled(false);
            }
            mNotificationIconStatus = false;
        }
    }

    /**
     * @brief Method to set league logo in sports now play.
     * @param leagueLogoUri : League logo uri.
     * @param channelName : Channel name.
     */
    @Override
    public void setLeagueLogo(Uri leagueLogoUri, String channelName) {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            if (mLeagueLogo != null) {
                mLeagueLogo.setVisibility(View.GONE);
                mSportsChannelName.setVisibility(View.GONE);
                if (channelName != null) {
                    mSportsChannelName.setText(channelName);
                }
                if (leagueLogoUri != null) {
                    mLeagueLogo.setImageURI(null);
                    mLeagueLogo.setImageURI(leagueLogoUri);
                    mLeagueLogoUri = leagueLogoUri;
                    if (mLeagueLogo.getDrawable() == null) {
                        mSportsChannelName.setVisibility(View.VISIBLE);
                    } else {
                        mLeagueLogo.setVisibility(View.VISIBLE);
                    }
                } else {
                    mSportsChannelName.setVisibility(View.VISIBLE);
                }
            }
        }
        TraceLog.exitLog();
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
            setLeagueLogo(mLeagueLogoUri, null);
        } else if (logoItemType == SiriusxmConstants.LogoItem.SPORTS_TEAM
                && mSiriusxmMetadataPresenter.getCurrentChannelType()
                == SiriusxmConstants.ChannelType.SPORTS) {
            setHomeTeamLogo(mHomeLogoUri);
            setVisitorTeamLogo(mVisitorLogoUri);
        } else if (logoItemType == SiriusxmConstants.LogoItem.CATEGORY) {
            TraceLog.log(Log.INFO, TAG, "onNotifyLogoUpdateEvent: smf");
            setBackgroundImage();
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onNotifyLogoUpdateEvent : Logo not updated");
        }
    }

    /**
     * @brief Method to enable and disable play controls.
     * @param status : True to enable the play controls.
     */
    public void enableOrDisablePlayControl(boolean status) {
        if (mNotifySuppressControls != null) {
            mNotifySuppressControls.enablePlayHead(status);
        }
    }

    /**
     * @brief Method to get the screen size.
     */
    @Override
    public int getScreenSize() {
        return ScreenResolution.getInstance(mContext).getScreenSize();
    }

    /**
     * @brief Interface to identify manage button click.
     */
    public interface IManageBtnClickCallBack {

        /**
         * @brief This method is called when manage button is clicked.
         * @param clickFrom : It represent the current page artist/sports.
         */
        void onManageBtnClick(int clickFrom);
    }

    /**
     * @brief Method to get unicode wrapped string.
     * @param normalString : string to format.
     * @return String: unicode wrapped string.
     */
    public static String unicodeWrap(String normalString) {
        TraceLog.entryLog();
        String unicodeString = BidiFormatter.getInstance().unicodeWrap(normalString);
        TraceLog.log(Log.INFO, TAG, "unicodeWrap string : " + unicodeString);
        TraceLog.exitLog();
        return unicodeString;
    }
}