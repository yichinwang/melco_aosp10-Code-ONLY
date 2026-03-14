/**
 * @file      SiriusxmSetSportsNotificationFragment.java
 * @brief     This file contains the implementation of SiriusXm set sports notification modal.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.app.Dialog;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmSetNotificationPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmSetNotificationPresenterImpl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for SiriusxmSetSportsNotificationFragment class.
 *        This class contains the siriusxm set sports notification implementations.
 */
public class SiriusxmSetSportsNotificationFragment extends DialogFragment implements
        ISiriusxmSetNotificationView, View.OnClickListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * TextView to set notification main title.
     */
    private TextView mTextTitle;

    /**
     * TextView to set notification description.
     */
    private TextView mTextDetail;

    /**
     * ConstraintLayout to set sports tiles.
     */
    private ConstraintLayout mTileLayoutContainer;

    /**
     * ConstraintLayout to set sports left tile.
     */
    private ConstraintLayout mLeftTileContainer;

    /**
     * ConstraintLayout to set sports right tiles.
     */
    private ConstraintLayout mRightTileContainer;

    /**
     * ImageView to set left tile sports logo.
     */
    private ImageView mLeftSportsLogo;

    /**
     * TextView to set left tile sports name.
     */
    private TextView mLeftTileText;

    /**
     * TextView to set left tile sports Abbreviation.
     */
    private TextView mLeftAbbreviationText;

    /**
     * ImageView to set left tile sports alert icon.
     */
    private ImageView mLeftTileAlertView;

    /**
     * ImageView to set right tile sports logo.
     */
    private ImageView mRightSportsLogo;

    /**
     * TextView to set right sports name.
     */
    private TextView mRightSportsName;

    /**
     * TextView to set left sports name.
     */
    private TextView mLeftSportsName;

    /**
     * TextView to set right tile sports name.
     */
    private TextView mRightTileText;

    /**
     * TextView to set right tile sports Abbreviation.
     */
    private TextView mRightAbbreviationText;

    /**
     * ImageView to set right tile sports icon.
     */
    private ImageView mRightTileAlertView;

    /**
     * ImageView to set notification icon.
     */
    private ImageView mNotificationIcon;

    /**
     * Member variable to hold the instance on IManageBtnClickCallBack.
     */
    private SiriusxmMetadataFragment.IManageBtnClickCallBack mIManageBtnClickCallBack = null;

    /**
     * Interface for metadata presenter implementation.
     */
    private ISiriusxmSetNotificationPresenter mSiriusxmSetNotificationPresenter;

    /**
     * Variable for keeping SportsTeamAlertInfo instance.
     */
    private NowPlayingSportsTeamAlertInfo mSportsTeamAlertInfo;

    /**
     * Variable for keeping current home team available status.
     */
    private boolean mCurrentHomeTeamEnableStatus;

    /**
     * Variable for keeping current away team available status.
     */
    private boolean mCurrentAwayTeamEnableStatus;

    /**
     * Variable for keeping current home tile is clicked or not.
     */
    private boolean mIsHomeTileClicked = false;

    /**
     * Variable for keeping current away tile is clicked or not.
     */
    private boolean mIsAwayTileClicked = false;

    /**
     * Constant to store current Alert Set Count.
     */
    private long mCurrentAlertSetCount;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief SiriusxmSetSportsNotificationFragment constructor.
     */
    public SiriusxmSetSportsNotificationFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmSetNotificationPresenter = new SiriusxmSetNotificationPresenterImpl(this);
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
        setCancelable(false);
    }

    /**
     * @brief Method to set manageBtnCallBack .
     * @param manageBtnCallBack : Manage button call back.
     */
    public void setManageBtnCallBack(SiriusxmMetadataFragment.IManageBtnClickCallBack manageBtnCallBack) {
        mIManageBtnClickCallBack = manageBtnCallBack;
    }

    /**
     * @brief Fragment Lifecycle method onCreateView.
     * @param inflater : Object of LayoutInflater.
     * @param container : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return View : Object of View.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle
            savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_set_notification_siriusxm, container,
                false);
        mContext = view.getContext();
        initView(view);
        updateNotificationView();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Called immediately after onCreateView.
     * @param view : Object of LayoutInflater.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams
                    .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Over-ride method to create dialog container.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return Dialog : Returns dialog instance.
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        TraceLog.entryLog();
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setCancelable(true);
        setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        TraceLog.exitLog();
        return dialog;
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setLayout(width, height);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for onClick event.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        if (viewId == R.id.button_noti_image_close) {
            onCloseButtonClick();
        } else if (viewId == R.id.left_logo_container) {
            onAwayTileClicked();
        } else if (viewId == R.id.right_logo_container) {
            onHomeTileClicked();
        } else if (viewId == R.id.button_left_notification) {
            onDoneButtonClick();
        } else if (viewId == R.id.button_right_notification) {
            mIManageBtnClickCallBack.onManageBtnClick(MediaConstants.ManageBtnClick.SPORTS);
            new Handler().postDelayed(() -> {
                Dialog dialog = getDialog();
                if (dialog != null) {
                    dialog.dismiss();
                }
            }, SiriusXmConstants.SXM_NOTIFICATION_FRAGMENT_DELAY);
        } else {
            TraceLog.log(Log.INFO, TAG, "Click not handled");
        }
    }

    /**
     * @brief Initialize view components.
     * @param view : Object of view.
     */
    private void initView(View view) {
        ImageButton imageViewButtonClose = view.findViewById(R.id.button_noti_image_close);
        imageViewButtonClose.setOnClickListener(this);
        mTileLayoutContainer = view.findViewById(R.id.artist_song_and_sports_container_layout);
        mLeftTileContainer = view.findViewById(R.id.left_logo_container);
        mLeftSportsLogo = view.findViewById(R.id.left_sports_logo);
        mLeftTileText = view.findViewById(R.id.left_artist_sports_name);
        mLeftAbbreviationText = view.findViewById(R.id.left_abbreviation_text);
        mLeftTileAlertView = view.findViewById(R.id.left_image_notification_icon);
        mRightTileContainer = view.findViewById(R.id.right_logo_container);
        mRightSportsLogo = view.findViewById(R.id.right_sports_logo);
        mRightTileText = view.findViewById(R.id.right_artist_sports_name);
        mRightAbbreviationText = view.findViewById(R.id.right_abbreviation_text);
        mRightTileAlertView = view.findViewById(R.id.right_image_notification_icon);
        mNotificationIcon = view.findViewById(R.id.icon_notification_info);
        mLeftTileContainer.setOnClickListener(this);
        mRightTileContainer.setOnClickListener(this);
        ImageView leftArtistSongLogo = view.findViewById(R.id.left_artist_song_logo);
        ImageView rightArtistSongLogo = view.findViewById(R.id.right_artist_song_logo);
        leftArtistSongLogo.setVisibility(View.GONE);
        mLeftSportsLogo.setVisibility(View.VISIBLE);
        rightArtistSongLogo.setVisibility(View.GONE);
        mRightSportsLogo.setVisibility(View.VISIBLE);
        Button leftButton = view.findViewById(R.id.button_left_notification);
        leftButton.setOnClickListener(this);
        Button rightButton = view.findViewById(R.id.button_right_notification);
        rightButton.setOnClickListener(this);
        leftButton.setText(
                MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources.R.string.media_siriusxm_text_done));
        rightButton.setText(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources.R.string.media_siriusxm_text_manage));

        mTextTitle = view.findViewById(R.id.text_title);
        mTextDetail = view.findViewById(R.id.text_detail);

        if (MediaUtils.isSeven(getContext())) {
            mRightSportsName = view.findViewById(R.id.right_sports_name);
            mLeftSportsName = view.findViewById(R.id.left_sports_name);
            mLeftSportsName.setVisibility(View.VISIBLE);
            mRightSportsName.setVisibility(View.VISIBLE);
            mLeftTileText.setVisibility(View.GONE);
            mRightTileText.setVisibility(View.GONE);
        }

    }

    /**
     * @brief Method to close the direct tune screen.
     */
    private void onCloseButtonClick() {
        TraceLog.entryLog();
        if (getDialog() != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_DISMISS_DIALOG);
            getDialog().dismiss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to implement done button click.
     */
    private void onDoneButtonClick() {
        TraceLog.entryLog();
        addOrRemoveSportsAlertAwayTeam();
        addOrRemoveSportsAlertHomeTeam();
        if (getDialog() != null) {
            getDialog().dismiss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add Or Remove sports away team Alert.
     */
    private void addOrRemoveSportsAlertAwayTeam() {
        TraceLog.entryLog();
        int teamId = mSportsTeamAlertInfo.getAwayTeam().getTeamId();
        int leagueId = mSportsTeamAlertInfo.getAwayTeam().getLeagueId();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_ADD_REMOVE_API_TEAMID_AWAY,
                teamId);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_ADD_REMOVE_API_LEAGUEID_AWAY,
                leagueId);
        if (mIsAwayTileClicked) {
            if (mCurrentAwayTeamEnableStatus) {
                if (!mSportsTeamAlertInfo.getAwayTeam().isFlashEnabled()) {
                    mSiriusxmSetNotificationPresenter
                            .addSportsTeamAlert(teamId, leagueId);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_ADD_API_CALLED_AWAY);
                }
            } else {
                if (mSportsTeamAlertInfo.getAwayTeam().isFlashEnabled()) {
                    mSiriusxmSetNotificationPresenter
                            .removeSportsTeamAlert(teamId, leagueId);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_REMOVE_API_CALLED_AWAY);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add Or Remove sports home team Alert.
     */
    private void addOrRemoveSportsAlertHomeTeam() {
        TraceLog.entryLog();
        int teamId = mSportsTeamAlertInfo.getHomeTeam().getTeamId();
        int leagueId = mSportsTeamAlertInfo.getHomeTeam().getLeagueId();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_ADD_REMOVE_API_TEAMID_HOME,
                teamId);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_ADD_REMOVE_API_LEAGUEID_HOME,
                leagueId);
        if (mIsHomeTileClicked) {
            if (mCurrentHomeTeamEnableStatus) {
                if (!mSportsTeamAlertInfo.getHomeTeam().isFlashEnabled()) {
                    mSiriusxmSetNotificationPresenter
                            .addSportsTeamAlert(teamId, leagueId);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_ADD_API_CALLED_HOME);
                }
            } else {
                if (mSportsTeamAlertInfo.getHomeTeam().isFlashEnabled()) {
                    mSiriusxmSetNotificationPresenter
                            .removeSportsTeamAlert(teamId, leagueId);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_REMOVE_API_CALLED_HOME);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to handle UI according to the channel type.
     * @param channelType : Variable to store channel type.
     */
    private void updateView(int channelType) {
        TraceLog.entryLog();
        if (channelType == SiriusxmConstants.ChannelType.SPORTS) {
            if (getArguments() != null) {
                mSportsTeamAlertInfo = getArguments()
                        .getParcelable(SiriusXmConstants.BUNDLE_SXM_SPORTSALERT);
            }
            if (mSportsTeamAlertInfo != null) {
                updateSetSportsAlertLayout(mSportsTeamAlertInfo);
                TraceLog.log(Log.INFO, TAG, "alertinfo" + mSportsTeamAlertInfo.toString());
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_UPDATEVIEW_ALERTINFO,
                        mSportsTeamAlertInfo.toString());
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_UPDATEVIEW_NO_SPORTSCHANNEL_TYPE);
            TraceLog.log(Log.INFO, TAG, "Not sports notification");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to perform the home tile clicked action.
     */
    private void onHomeTileClicked() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_NOTIFICATION_HOME_TILE_CLICK);
        mIsHomeTileClicked = true;
        if (mRightTileAlertView.getVisibility() == View.VISIBLE) {
            mCurrentHomeTeamEnableStatus = false;
            mRightTileAlertView.setVisibility(View.GONE);
        } else {
            mCurrentHomeTeamEnableStatus = true;
            mRightTileAlertView.setVisibility(View.VISIBLE);
        }
        if (mCurrentAlertSetCount >= (SiriusXmConstants.SXM_MAXIMUM_ALERT_SET_COUNT - MediaConstants.DIGIT_ONE)
                && !mSportsTeamAlertInfo.getHomeTeam().isFlashEnabled()
                && !mSportsTeamAlertInfo.getAwayTeam().isFlashEnabled()) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_NOTIFICATION_HOME_TILE_CLICK_MAXCOUNT);
            mCurrentAwayTeamEnableStatus = false;
            if (mLeftTileAlertView.getVisibility() == View.VISIBLE || mCurrentHomeTeamEnableStatus) {
                onHomeTileClickAlertState();
            } else {
                onHomeTileClickNoAlertState();
            }
            mIsAwayTileClicked = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method  called when home team clicked on alert state
     */
    private void onHomeTileClickAlertState() {
        mLeftTileAlertView.setVisibility(View.GONE);
        mLeftSportsLogo.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
        if (!MediaUtils.isSeven(getContext())) {
            mLeftTileText.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
            mRightTileText.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
        } else {
            mLeftSportsName.setVisibility(View.VISIBLE);
            mRightSportsName.setVisibility(View.VISIBLE);
            mRightSportsName.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            mLeftSportsName.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
        }
        mRightSportsLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
    }

    /**
     * @brief Method  called when home tile clicked on non alert state
     */
    private void onHomeTileClickNoAlertState() {
        mLeftTileContainer.setBackground(ContextCompat.getDrawable(mContext,
                hmi.common.resources.R.drawable.app_grp_bt_1_bg));
        mLeftSportsLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
        mRightSportsLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
        if (!MediaUtils.isSeven(getContext())) {
            mLeftTileText.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            mRightTileText.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
        } else {
            mLeftSportsName.setVisibility(View.VISIBLE);
            mRightSportsName.setVisibility(View.VISIBLE);
            mLeftSportsName.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            mRightSportsName.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
        }
    }

    /**
     * @brief Method is used to perform the away tile clicked action.
     */
    private void onAwayTileClicked() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_NOTIFICATION_AWAY_TILE_CLICK);
        mIsAwayTileClicked = true;
        if (mLeftTileAlertView.getVisibility() == View.VISIBLE) {
            mCurrentAwayTeamEnableStatus = false;
            mLeftTileAlertView.setVisibility(View.GONE);
        } else {
            mCurrentAwayTeamEnableStatus = true;
            mLeftTileAlertView.setVisibility(View.VISIBLE);
        }
        if (mCurrentAlertSetCount >= (SiriusXmConstants.SXM_MAXIMUM_ALERT_SET_COUNT - MediaConstants.DIGIT_ONE)
                && !mSportsTeamAlertInfo.getHomeTeam().isFlashEnabled()
                && !mSportsTeamAlertInfo.getAwayTeam().isFlashEnabled()) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_NOTIFICATION_AWAY_TILE_CLICK_MAXCOUNT);
            mCurrentHomeTeamEnableStatus = false;
            if (mRightTileAlertView.getVisibility() == View.VISIBLE || mCurrentAwayTeamEnableStatus) {
                onAwayTileClickAlertState();
            } else {
                onAwayTileClickNoAlertState();
            }
            mIsHomeTileClicked = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method  called when away tile clicked on alert state
     */
    private void onAwayTileClickAlertState() {
        mRightTileAlertView.setVisibility(View.GONE);
        mRightSportsLogo.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
        mLeftSportsLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
        if (!MediaUtils.isSeven(getContext())) {
            mLeftTileText.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            mRightTileText.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
        } else {
            mLeftSportsName.setVisibility(View.VISIBLE);
            mRightSportsName.setVisibility(View.VISIBLE);
            mLeftSportsName.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            mRightSportsName.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
        }
    }

    /**
     * @brief Method  called when away tile clicked on non alert state
     */
    private void onAwayTileClickNoAlertState() {
        mRightTileContainer.setBackground(ContextCompat.getDrawable(mContext,
                hmi.common.resources.R.drawable.app_grp_bt_1_bg));
        mLeftSportsLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
        mRightSportsLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
        if (!MediaUtils.isSeven(getContext())) {
            mLeftTileText.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            mRightTileText.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
        } else {
            mLeftSportsName.setVisibility(View.VISIBLE);
            mRightSportsName.setVisibility(View.VISIBLE);
            mLeftSportsName.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            mRightSportsName.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
        }
    }

    /**
     * @brief Method is used to create tile for sports category set notification.
     * @param nowPlayingSportsTeamAlertInfo : Instance of NowPlayingSportsTeamAlertInfo.
     */
    private void updateSetSportsAlertLayout(NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo) {
        TraceLog.entryLog();
        if (nowPlayingSportsTeamAlertInfo != null) {
            mCurrentAlertSetCount = nowPlayingSportsTeamAlertInfo.getAlertCount();
            TraceLog.log(Log.INFO, TAG, "mCurrentAlertSetCount" + mCurrentAlertSetCount);
            if (mCurrentAlertSetCount >= SiriusXmConstants.SXM_MAXIMUM_ALERT_SET_COUNT) {
                mTileLayoutContainer.setVisibility(View.GONE);
                mNotificationIcon.setVisibility(View.VISIBLE);
                mTextTitle.setText(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources
                                .R.string.media_siriusxm_maximum_notification_reached));
                mTextDetail.setText(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources
                                .R.string.media_siriusxm_maximum_notification_reached_team_msg));
            } else {
                String homeLogoUriString = nowPlayingSportsTeamAlertInfo.getHomeTeam().getLogoUriString();
                String awayLogoUriString = nowPlayingSportsTeamAlertInfo.getAwayTeam().getLogoUriString();
                String awayTeamName = nowPlayingSportsTeamAlertInfo.getAwayTeam().getName();
                String homeTeamName = nowPlayingSportsTeamAlertInfo.getHomeTeam().getName();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_LAYOUTCREATOR_AWAYTEAMNAME, awayTeamName);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_LAYOUTCREATOR_HOMETEAMNAME, homeTeamName);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_LAYOUTCREATOR_HOMELOGOURI, homeLogoUriString);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_LAYOUTCREATOR_AWAYLOGOURI, awayLogoUriString);
                mTileLayoutContainer.setVisibility(View.VISIBLE);
                mNotificationIcon.setVisibility(View.GONE);
                String awayTeamNickName = nowPlayingSportsTeamAlertInfo.getAwayTeam().getNickName();
                String homeTeamNickName = nowPlayingSportsTeamAlertInfo.getHomeTeam().getNickName();
                setAwayTeamTile(awayLogoUriString, nowPlayingSportsTeamAlertInfo, awayTeamName, awayTeamNickName);
                setHomeTeamTile(homeLogoUriString, nowPlayingSportsTeamAlertInfo, homeTeamName, homeTeamNickName);

                mTextTitle.setText(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources.R.string.media_siriusxm_set_team_notification));
                mTextDetail.setText(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources.R.string.media_siriusxm_set_team_notification_msg));

            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set home team tile.
     * @param homeLogoUriString : Home logo uri .
     * @param nowPlayingSportsTeamAlertInfo : Instance of NowPlayingSportsTeamAlertInfo.
     * @param homeTeamName : Home team name.
     * @param homeTeamNickName : Home team nick name.
     */
    private void setHomeTeamTile(String homeLogoUriString, NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo,
                                 String homeTeamName, String homeTeamNickName) {
        String homeLogoAbbreviation = nowPlayingSportsTeamAlertInfo.getHomeTeam().getAbbreviation();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_LAYOUTCREATOR_HOMELOGOABVSN,
                homeLogoAbbreviation);
        TraceLog.log(Log.INFO, TAG, "home team logo " + homeLogoUriString
                + "abbreviation" + homeLogoAbbreviation.trim());
        if (homeLogoUriString == null) {
            mRightTileText.setText(SiriusxmUtils.textWrapper(homeTeamName + SiriusXmConstants
                    .INVALID_STRING_WHITE_SPACE + homeTeamNickName, SiriusXmConstants.MAX_CHARACTER_LIMIT));
            mRightSportsLogo.setVisibility(View.GONE);
            mRightAbbreviationText.setVisibility(View.VISIBLE);
            mRightAbbreviationText.setText(homeLogoAbbreviation.trim());
            mRightTileAlertView.setVisibility(
                    nowPlayingSportsTeamAlertInfo.getHomeTeam().isFlashEnabled() ? View.VISIBLE : View.GONE);

        } else {
            if (!MediaUtils.isSeven(getContext())) {
                mRightTileText.setText(SiriusxmUtils.textWrapper(homeTeamName + SiriusXmConstants
                        .INVALID_STRING_WHITE_SPACE + homeTeamNickName, SiriusXmConstants.MAX_CHARACTER_LIMIT));
            } else {
                mRightSportsName.setText(SiriusxmUtils.textWrapper(homeTeamName + SiriusXmConstants
                        .INVALID_STRING_WHITE_SPACE + homeTeamNickName, SiriusXmConstants.MAX_CHARACTER_LIMIT));
            }
            mRightSportsLogo.setVisibility(View.VISIBLE);
            mRightAbbreviationText.setVisibility(View.GONE);
            mRightAbbreviationText.setText(homeLogoAbbreviation.trim());
            Uri logoUri = Uri.parse(homeLogoUriString);
            mRightSportsLogo.setImageURI(logoUri);
            if (mRightSportsLogo.getDrawable() == null) {
                mRightSportsLogo.setVisibility(View.GONE);
                mRightAbbreviationText.setVisibility(View.VISIBLE);
            } else {
                mRightSportsLogo.setVisibility(View.VISIBLE);
                mRightAbbreviationText.setVisibility(View.GONE);
            }
            mRightTileAlertView.setVisibility(
                    nowPlayingSportsTeamAlertInfo.getHomeTeam().isFlashEnabled() ? View.VISIBLE : View.GONE);
            TraceLog.log(Log.INFO, TAG, "home team logo is null");
        }
    }

    /**
     * @brief Method to set away team tile.
     * @param awayLogoUriString : Away logo uri.
     * @param nowPlayingSportsTeamAlertInfo : : Instance of NowPlayingSportsTeamAlertInfo.
     * @param awayTeamName : Away team name.
     * @param awayTeamNickName : Away team nick name.
     */
    private void setAwayTeamTile(String awayLogoUriString, NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo,
                                 String awayTeamName, String awayTeamNickName) {
        String awayLogoAbbreviation = nowPlayingSportsTeamAlertInfo.getAwayTeam().getAbbreviation();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_LAYOUTCREATOR_AWAYLOGOABVSN,
                awayLogoAbbreviation);
        TraceLog.log(Log.INFO, TAG, "home team logo " + awayLogoUriString
                + "abbreviation" + awayLogoAbbreviation.trim());
        if (awayLogoUriString == null) {
            if (!MediaUtils.isSeven(getContext())) {
                mLeftTileText.setText(SiriusxmUtils.textWrapper(awayTeamName + SiriusXmConstants
                        .INVALID_STRING_WHITE_SPACE + awayTeamNickName, SiriusXmConstants.MAX_CHARACTER_LIMIT));
            } else {
                mLeftSportsName.setText(SiriusxmUtils.textWrapper(awayTeamName + SiriusXmConstants
                        .INVALID_STRING_WHITE_SPACE + awayTeamNickName, SiriusXmConstants.MAX_CHARACTER_LIMIT));
            }
            mLeftSportsLogo.setVisibility(View.GONE);
            mLeftAbbreviationText.setVisibility(View.VISIBLE);
            mLeftAbbreviationText.setText(awayLogoAbbreviation.trim());
            mLeftTileAlertView.setVisibility(
                    nowPlayingSportsTeamAlertInfo.getAwayTeam().isFlashEnabled() ? View.VISIBLE : View.GONE);

        } else {
            TraceLog.log(Log.INFO, TAG, "away team logo is null");

            if (!MediaUtils.isSeven(getContext())) {
                mLeftTileText.setText(SiriusxmUtils.textWrapper(awayTeamName + SiriusXmConstants
                        .INVALID_STRING_WHITE_SPACE + awayTeamNickName, SiriusXmConstants.MAX_CHARACTER_LIMIT));
            } else {
                mLeftSportsName.setText(SiriusxmUtils.textWrapper(awayTeamName + SiriusXmConstants
                        .INVALID_STRING_WHITE_SPACE + awayTeamNickName, SiriusXmConstants.MAX_CHARACTER_LIMIT));
            }
            mLeftSportsLogo.setVisibility(View.VISIBLE);
            mLeftAbbreviationText.setVisibility(View.GONE);
            mLeftAbbreviationText.setText(awayLogoAbbreviation.trim());
            Uri logoUri = Uri.parse(awayLogoUriString);
            mLeftSportsLogo.setImageURI(logoUri);
            if (mLeftSportsLogo.getDrawable() == null) {
                mLeftSportsLogo.setVisibility(View.GONE);
                mLeftAbbreviationText.setVisibility(View.VISIBLE);
            } else {
                mLeftSportsLogo.setVisibility(View.VISIBLE);
                mLeftAbbreviationText.setVisibility(View.GONE);
            }
            mLeftTileAlertView.setVisibility(
                    nowPlayingSportsTeamAlertInfo.getAwayTeam().isFlashEnabled() ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * @brief Method to load channel information.
     * @param channelInfo : Object of channel info.
     */
    @Override
    public void onNotifyChannelChange(ChannelInfo channelInfo) {
        onCloseButtonClick();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_SPORTS_NOTIFICATION_ON_NOTIFY_CHANELCHANGE);
    }

    /**
     * @brief Method to check the max notification alert
     */
    private void updateNotificationView() {
        if (getArguments() != null) {
            updateView(getArguments().getInt(SiriusXmConstants.BUNDLE_SXM_CHANNELTYPE));
        }
    }

}
