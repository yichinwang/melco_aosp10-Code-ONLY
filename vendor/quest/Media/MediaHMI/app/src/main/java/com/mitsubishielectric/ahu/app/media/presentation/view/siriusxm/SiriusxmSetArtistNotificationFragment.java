/**
 * @file      SiriusxmSetArtistNotificationFragment.java
 * @brief     This file contains the implementation of SiriusXm set notification modal.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhijith
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmSetNotificationPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmSetNotificationPresenterImpl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for SiriusxmSetArtistNotificationFragment class.
 *        This class contains the siriusxm set Artist notification implementations.
 */
public class SiriusxmSetArtistNotificationFragment extends DialogFragment implements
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
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * TextView to set notification main title.
     */
    private TextView mTextTitle;

    /**
     * TextView to set notification description.
     */
    private TextView mTextDetail;

    /**
     * ConstraintLayout to set artist and song tiles.
     */
    private ConstraintLayout mTileLayoutContainer;

    /**
     * ConstraintLayout to set artist or song left tile.
     */
    private ConstraintLayout mLeftTileContainer;

    /**
     * ConstraintLayout to set artist or song right tiles.
     */
    private ConstraintLayout mRightTileContainer;

    /**
     * ImageView to set left tile artist or song logo.
     */
    private ImageView mLeftArtistSongLogo;

    /**
     * TextView to set left tile artist or song name.
     */
    private TextView mLeftTileText;

    /**
     * ImageView to set left tile artist or song alert icon.
     */
    private ImageView mLeftTileAlertView;

    /**
     * ImageView to set right tile artist or song logo.
     */
    private ImageView mRightArtistSongLogo;

    /**
     * TextView to set right tile artist or song name.
     */
    private TextView mRightTileText;

    /**
     * ImageView to set right tile artist or song alert icon.
     */
    private ImageView mRightTileAlertView;

    /**
     * ImageView to set notification icon.
     */
    private ImageView mNotificationIcon;

    /**
     * Linear layout  instance for tile gap
     */
    private LinearLayout mTileGapLayout;

    /**
     * Interface for metadata presenter implementation.
     */
    private ISiriusxmSetNotificationPresenter mSiriusxmSetNotificationPresenter;

    /**
     * Variable for keeping ArtistSongAlertInfo instance.
     */
    private ArtistSongAlertInfo mArtistSongAlertInfo;

    /**
     * Variable for keeping current artist available status.
     */
    private boolean mCurrentArtistEnableStatus;

    /**
     * Variable for keeping current song available status.
     */
    private boolean mCurrentSongEnableStatus;

    /**
     * Variable for keeping current song tile is clicked or not.
     */
    private boolean mIsSongTileClicked = false;

    /**
     * Variable for keeping current artist tile is clicked or not.
     */
    private boolean mIsArtistTileClicked = false;

    /**
     * Constant to store current Alert Set Count of song and artist.
     */
    private int mCurrentAlertSetCount;

    /**
     * Member variable to hold the instance on IManageBtnClickCallBack.
     */
    private SiriusxmMetadataFragment.IManageBtnClickCallBack mIManageBtnClickCallBack = null;

    /**
     * @brief SiriusxmSetArtistNotificationFragment constructor.
     */
    public SiriusxmSetArtistNotificationFragment() {
        TraceLog.log(Log.INFO, TAG, "SiriusxmSetArtistNotificationFragment constructor");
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
        mCurrentAlertSetCount = mSiriusxmSetNotificationPresenter.getCurrentArtistSongAlertCount();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_CURRENT_SETALERT_COUNT,
                mCurrentAlertSetCount);
        TraceLog.log(Log.INFO, TAG, "onCreateView " + mCurrentAlertSetCount);
        updateNotificationView(mCurrentAlertSetCount);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Called immediately after onCreateView.
     * @param view               : Object of LayoutInflater.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams
                    .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SiriusxmSetArtistNotificationFragment : getDialog() is null");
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
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_ONCREATEDIALOG);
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
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_ONSTART);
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
            onSongTileClicked();
        } else if (viewId == R.id.right_logo_container) {
            onArtistTileClicked();
        } else if (viewId == R.id.button_left_notification) {
            onDoneButtonClick();
        } else if (viewId == R.id.button_right_notification && getDialog() != null) {
            mIManageBtnClickCallBack.onManageBtnClick(MediaConstants.ManageBtnClick.ARTIST);
            new Handler().postDelayed(() -> getDialog().dismiss(),
                    SiriusXmConstants.SXM_NOTIFICATION_FRAGMENT_DELAY);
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
        mTileGapLayout = view.findViewById(R.id.space_icon_notification_info);
        mLeftArtistSongLogo = view.findViewById(R.id.left_artist_song_logo);
        mLeftTileText = view.findViewById(R.id.left_artist_sports_name);
        mLeftTileAlertView = view.findViewById(R.id.left_image_notification_icon);
        mRightTileContainer = view.findViewById(R.id.right_logo_container);
        mRightArtistSongLogo = view.findViewById(R.id.right_artist_song_logo);
        mRightTileText = view.findViewById(R.id.right_artist_sports_name);
        mRightTileAlertView = view.findViewById(R.id.right_image_notification_icon);
        mNotificationIcon = view.findViewById(R.id.icon_notification_info);
        mLeftTileContainer.setOnClickListener(this);
        mRightTileContainer.setOnClickListener(this);

        Button leftButton = view.findViewById(R.id.button_left_notification);
        leftButton.setOnClickListener(this);

        Button rightButton = view.findViewById(R.id.button_right_notification);
        rightButton.setOnClickListener(this);

        mTextTitle = view.findViewById(R.id.text_title);
        mTextDetail = view.findViewById(R.id.text_detail);
        if (mContext != null) {
            leftButton.setText(MediaUtils.getStringFromResource(
                    mContext, hmi.common.resources.R.string.media_siriusxm_text_done));
            rightButton.setText(MediaUtils.getStringFromResource(
                    mContext, hmi.common.resources.R.string.media_siriusxm_text_manage));
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SiriusxmSetArtistNotificationFragment : mContext is null");
        }
    }

    /**
     * @brief Method to close the direct tune screen.
     */
    private void onCloseButtonClick() {
        TraceLog.entryLog();
        if (getDialog() != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_ONCLOSE_BUTTONCLICK);
            dismiss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to implement done button click.
     */
    private void onDoneButtonClick() {
        TraceLog.entryLog();
        addOrRemoveArtistAlert();
        addOrRemoveSongAlert();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_FRAGMENT_DISMISS_DIALOG_ON_DONE_BUTTON_CLICK);
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_FRAGMENT_DISMISS_DIALOG);
        TraceLog.exitLog();
        super.dismissAllowingStateLoss();
    }

    /**
     * @brief Method to add Or Remove Song Alert.
     */
    private void addOrRemoveSongAlert() {
        TraceLog.entryLog();
        if (mIsSongTileClicked) {
            if (mCurrentSongEnableStatus) {
                if (!mArtistSongAlertInfo.getSong().isAlertEnabled()) {
                    mSiriusxmSetNotificationPresenter
                            .addSongAlert(SiriusxmConstants.AddRemoveAlert.ADD);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_ADDSONGALERT_API_CALL);
                }
            } else {
                if (mArtistSongAlertInfo.getSong().isAlertEnabled()) {
                    mSiriusxmSetNotificationPresenter
                            .addSongAlert(SiriusxmConstants.AddRemoveAlert.REMOVE);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_REMOVESONGALERT_API_CALL);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add Or Remove Artist Alert.
     */
    private void addOrRemoveArtistAlert() {
        TraceLog.entryLog();
        if (mIsArtistTileClicked) {
            if (mCurrentArtistEnableStatus) {
                if (!mArtistSongAlertInfo.getArtist().isAlertEnabled()) {
                    mSiriusxmSetNotificationPresenter
                            .addArtistAlert(SiriusxmConstants.AddRemoveAlert.ADD);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_ADDARTISTALERT_API_CALL);
                }
            } else {
                if (mArtistSongAlertInfo.getArtist().isAlertEnabled()) {
                    mSiriusxmSetNotificationPresenter
                            .addArtistAlert(SiriusxmConstants.AddRemoveAlert.REMOVE);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_REMOVEARTISTALERT_API_CALL);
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
        if (channelType == SiriusxmConstants.ChannelType.LIVE) {
            if (getArguments() != null) {
                mArtistSongAlertInfo = getArguments()
                        .getParcelable(SiriusXmConstants.BUNDLE_SXM_ARTISTSONG);
            }
            if (mArtistSongAlertInfo != null) {
                updateMusicLayout(mArtistSongAlertInfo);
                TraceLog.log(Log.INFO, TAG, "alertinfo" + mArtistSongAlertInfo);

            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Not song/artist notification");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_NOT_ARTIST_SONG_NOTIFICATION);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to perform the artist tile clicked action.
     */
    private void onArtistTileClicked() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_ARTIST_TILE_CLICK);
        mIsArtistTileClicked = true;
        if (mRightTileAlertView.getVisibility() == View.VISIBLE) {
            mCurrentArtistEnableStatus = false;
            mRightTileAlertView.setVisibility(View.GONE);
        } else {
            mCurrentArtistEnableStatus = true;
            mRightTileAlertView.setVisibility(View.VISIBLE);
        }
        if (mCurrentAlertSetCount >= (SiriusXmConstants.SXM_MAXIMUM_ALERT_SET_COUNT - MediaConstants.DIGIT_ONE)
                && !mArtistSongAlertInfo.getArtist().isAlertEnabled()
                && !mArtistSongAlertInfo.getSong().isAlertEnabled()) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_ARTIST_TILE_CLICK_MAXCOUNT);
            mCurrentSongEnableStatus = false;
            if (mLeftTileAlertView.getVisibility() == View.VISIBLE || mCurrentArtistEnableStatus) {
                mLeftTileAlertView.setVisibility(View.GONE);
                mLeftArtistSongLogo.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
                mLeftTileText.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
                mRightArtistSongLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                mRightTileText.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            } else {
                mLeftTileContainer.setBackground(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.app_grp_bt_1_bg));
                mLeftArtistSongLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                mLeftTileText.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
                mRightArtistSongLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                mRightTileText.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            }
            mIsSongTileClicked = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to perform the song tile clicked action.
     */
    private void onSongTileClicked() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_SONG_TILE_CLICK);
        mIsSongTileClicked = true;
        if (mLeftTileAlertView.getVisibility() == View.VISIBLE) {
            mCurrentSongEnableStatus = false;
            mLeftTileAlertView.setVisibility(View.GONE);
        } else {
            mCurrentSongEnableStatus = true;
            mLeftTileAlertView.setVisibility(View.VISIBLE);
        }
        if (mCurrentAlertSetCount >= (SiriusXmConstants.SXM_MAXIMUM_ALERT_SET_COUNT - MediaConstants.DIGIT_ONE)
                && !mArtistSongAlertInfo.getArtist().isAlertEnabled()
                && !mArtistSongAlertInfo.getSong().isAlertEnabled()) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_SONG_TILE_CLICK_MAXCOUNT);
            mCurrentArtistEnableStatus = false;
            if (mRightTileAlertView.getVisibility() == View.VISIBLE || mCurrentSongEnableStatus) {
                mRightTileAlertView.setVisibility(View.GONE);
                mRightArtistSongLogo.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
                mRightTileText.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
                mLeftArtistSongLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                mLeftTileText.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            } else {
                mRightTileContainer.setBackground(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.app_grp_bt_1_bg));
                mLeftArtistSongLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                mLeftTileText.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
                mRightArtistSongLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                mRightTileText.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            }
            mIsArtistTileClicked = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to update tiles for music category set notification.
     * @param artistSongAlertInfo : Instance of ArtistAndSongAlertInfo.
     */
    private void updateMusicLayout(ArtistSongAlertInfo artistSongAlertInfo) {
        TraceLog.entryLog();

        if (artistSongAlertInfo != null) {
            String songName = artistSongAlertInfo.getSong().getSongName();
            String artistName = artistSongAlertInfo.getArtist().getArtistName();
            boolean isSongAlertAvailable = artistSongAlertInfo.getSong().isAlertAvailable();
            boolean isArtistAlertAvailable = artistSongAlertInfo.getArtist().isAlertAvailable();
            mNotificationIcon.setVisibility(View.GONE);
            mTileLayoutContainer.setVisibility(View.VISIBLE);
            if ((isSongAlertAvailable) && (isArtistAlertAvailable)
                    && (songName != null && !songName.isEmpty()) && (artistName != null && !artistName.isEmpty())) {
                TraceLog.log(Log.INFO, TAG, "musicLayoutCreator artist and song are available");
                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_MUSICLAYOUTCREATOR_ARTIST_SONG_AVAILABLE);

                mTileGapLayout.setVisibility(View.VISIBLE);
                setSongTile(artistSongAlertInfo, songName); // Sonarqube Bugfix
                setArtistTile(artistSongAlertInfo, artistName); // Sonarqube Bugfix

                mRightTileText.setText(artistName);
                mRightTileAlertView.setVisibility(
                        artistSongAlertInfo.getArtist().isAlertEnabled() ? View.VISIBLE : View.GONE);

                mTextTitle.setText(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources.R.string.media_siriusxm_set_artist_song_notification_title));
                mTextDetail.setText(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources
                                .R.string.media_siriusxm_set_artist_song_notification_description));
            } else if (isSongAlertAvailable && (songName != null && !songName.isEmpty())) {
                TraceLog.log(Log.INFO, TAG, "musicLayoutCreator song  available");
                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_MUSICLAYOUTCREATOR_SONG_AVAILABLE);
                mTileGapLayout.setVisibility(View.GONE);
                mRightTileContainer.setVisibility(View.GONE);
                setSongTile(artistSongAlertInfo, songName); // Sonarqube Bugfix

                if (mContext != null) {
                    mTextTitle.setText(MediaUtils.getStringFromResource(
                            mContext,
                            hmi.common.resources.R.string.media_siriusxm_set_song_notification));
                    mTextDetail.setText(MediaUtils.getStringFromResource(
                            mContext, hmi.common.resources.R.string.media_siriusxm_set_song_description_text));
                }
            } else if (isArtistAlertAvailable && (artistName != null && !artistName.isEmpty())) {
                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_MUSICLAYOUTCREATOR_ARTIST_AVAILABLE);
                TraceLog.log(Log.INFO, TAG, "musicLayoutCreator artist  available");

                mLeftTileContainer.setVisibility(View.GONE);
                mTileGapLayout.setVisibility(View.GONE);
                setArtistTile(artistSongAlertInfo, artistName); // Sonarqube Bugfix

                mTextTitle.setText(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources.R.string.media_siriusxm_set_artist_notification));
                mTextDetail.setText(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources.R.string.media_siriusxm_set_artist_notification_msg));
            } else {
                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_MUSICLAYOUTCREATOR_UNAVAILABLE);
                TraceLog.log(Log.INFO, TAG, "musicLayoutCreator not  available");

                mNotificationIcon.setVisibility(View.VISIBLE);
                mTileLayoutContainer.setVisibility(View.GONE);

                mTextTitle.setText(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources.R.string.media_siriusxm_cannot_set_notifications));
                mTextDetail.setText(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources.R.string.media_siriusxm_cannot_set_notifications_msg));
            }
        } else {
            mLogUtility.info(
                    SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_MUSICLAYOUT_CREATOR_ARTISTSONGALERTINFO_NULL);
            TraceLog.log(Log.INFO, TAG, "musicLayoutCreator artistSongAlertInfo null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set song tile.
     * @param artistSongAlertInfo : Instance of ArtistSongAlertInfo.
     * @param songName : Song name.
     */
    private void setSongTile(ArtistSongAlertInfo artistSongAlertInfo, String songName) {
        mLeftTileContainer.setVisibility(View.VISIBLE);
        if (!MediaUtils.isSeven(getContext())) {
            mLeftArtistSongLogo.setImageDrawable(
                    MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_music_sxm_56));
        } else {
            mLeftArtistSongLogo.setImageDrawable(
                    MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_music_sxm_80));
        }
        mLeftTileText.setText(songName);
        mLeftTileAlertView.setVisibility(
                artistSongAlertInfo.getSong().isAlertEnabled() ? View.VISIBLE : View.GONE);
    }

    /**
     * @brief Method to set artist tile.
     * @param artistSongAlertInfo : Instance of ArtistSongAlertInfo.
     * @param artistName : Artist name.
     */
    private void setArtistTile(ArtistSongAlertInfo artistSongAlertInfo, String artistName) {
        mRightTileContainer.setVisibility(View.VISIBLE);
        if (!MediaUtils.isSeven(getContext())) {
            mRightArtistSongLogo.setImageDrawable(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_artist_notification_56));
        } else {
            mRightArtistSongLogo.setImageDrawable(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_artist_notification_80));
        }
        mRightTileText.setText(artistName);
        mRightTileAlertView.setVisibility(
                artistSongAlertInfo.getArtist().isAlertEnabled() ? View.VISIBLE : View.GONE);
    }

    /**
     * @brief Method to load channel information.
     * @param channelInfo : Object of channel info.
     */
    @Override
    public void onNotifyChannelChange(ChannelInfo channelInfo) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_ON_NOTIFY_CHANELCHANGE);
        onCloseButtonClick();
    }

    /**
     * @brief Method to check the max notification alert
     * @param currentAlertSetCount : current artist and song alert set count.
     */
    private void updateNotificationView(int currentAlertSetCount) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_CURRENT_COUNT, currentAlertSetCount);
        if (currentAlertSetCount >= SiriusXmConstants.SXM_MAXIMUM_ALERT_SET_COUNT) {
            TraceLog.log(Log.INFO, TAG, "updateNotificationView called max notification screen "
                    + mCurrentAlertSetCount);
            mNotificationIcon.setVisibility(View.VISIBLE);
            mTileLayoutContainer.setVisibility(View.GONE);
            mTextTitle.setText(MediaUtils.getStringFromResource(
                    mContext,
                    hmi.common.resources.R.string.media_siriusxm_maximum_notification_reached));
            mTextDetail.setText(MediaUtils.getStringFromResource(
                    mContext,
                    hmi.common.resources.R.string.media_siriusxm_maximum_notification_reached_artist_song_msg));
        }  else {
            if (getArguments() != null) {
                TraceLog.log(Log.INFO, TAG, "updateView called");
                updateView(getArguments().getInt(SiriusXmConstants.BUNDLE_SXM_CHANNELTYPE));
            }
        }
    }
}