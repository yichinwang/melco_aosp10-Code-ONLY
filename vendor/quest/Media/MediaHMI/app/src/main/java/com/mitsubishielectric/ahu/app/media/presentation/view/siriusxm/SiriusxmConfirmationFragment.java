/**
 * @file        SiriusxmConfirmationFragment.java
 * @brief       This file contains the implementation of  siriusxm confirmation fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.TAG;
import static com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager.FragmentId.SIRIUSXM_CONFIRMATION_FRAGMENT;

import android.app.Dialog;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Parcelable;
import android.text.TextUtils;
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
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Optional;

/**
 * @brief This class contains the implementation for the confirmation screen
 *        when the user tries to delete an item from notifications.
 */
public class SiriusxmConfirmationFragment extends DialogFragment implements View.OnClickListener,
        IMediaBaseView {

    /**
     * Variable to store object of application context.
     */
    private Context mContext;

    /**
     * Variable to store ItemRemoveClickListener.
     */
    private ItemRemoveClickListener mItemRemoveClickListener;

    /**
     * Variable to store the position of selected item.
     */
    private int mPosition;

    /**
     * Variable to store the position of selected item.
     */
    private int mLeagueId;

    /**
     * Variable to store id of the alert.
     */
    private int mAlertInfoId;

    /**
     * Variable to store type of the alert.
     */
    private int mAlertType;

    /**
     * Variable to store the position of selected item.
     */
    private String mLogo;

    /**
     * Variable to store object of Alert name;
     */
    private String mAlertName;

    /**
     * Variable to store object of Alert sports nick name;
     */
    private String mAlertNickName;

    /**
     * Variable to store artist/song delete text.
     */
    private TextView mArtistSongDelete;

    /**
     * Variable to store artist/song delete description.
     */
    private TextView mArtistSongDeleteDesc;

    /**
     * Variable to store delete button.
     */
    private Button mDelete;

    /**
     * Variable to store cancel button.
     */
    private Button mCancel;

    /**
     * Variable to store artist or song name.
     */
    private TextView mArtistSongName;

    /**
     * Variable to store team name.
     */
    private TextView mTeamName;

    /**
     * Variable to store image of artist or song.
     */
    private ImageView mArtistSongImage;

    /**
     * Variable to store team name.
     */
    private ImageView mSportsImage;

    /**
     * Variable to store team abbreviation text view.
     */
    private TextView mTextTeamAbbr;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store team abbreviation.
     */
    private String mTeamAbbr;

    /**
     * Variable to store the status fragment closed
     */
    private boolean mIsCloseClicked = false;

    /**
     * @brief Constructor for SiriusxmConfirmationFragment class.
     */
    public SiriusxmConfirmationFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
        setCancelable(false);
    }

    /**
     * @brief  This method is used to show the confirmation dialog for SportsTeamAlertInfo.
     * @param  sportsTeamAlertInfo : Current item of SportsTeamAlertInfo.
     * @param  position : Position of the item.
     * @param  fragmentManager : Fragment Manager.
     * @param  itemRemoveClickListener : {@link ItemRemoveClickListener } instance.
     * @return SiriusxmConfirmationFragment : Instance of SiriusxmConfirmationFragment.
     */
    public static SiriusxmConfirmationFragment initSiriusxmConfirmationFragment(
            SportsTeamAlertInfo sportsTeamAlertInfo, int position,
            FragmentManager fragmentManager, ItemRemoveClickListener itemRemoveClickListener) {

        SiriusxmConfirmationFragment siriusxmConfirmationFragment =
                (SiriusxmConfirmationFragment) fragmentManager
                        .findFragmentByTag(SiriusXmConstants.SIRIUSXM_CONFIRMATION_TAG);
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);

        if (siriusxmConfirmationFragment == null) {
            String teamAbbr = Optional.ofNullable(sportsTeamAlertInfo.getAbbreviation())
                    .orElse(MediaConstants.EMPTY_STRING);
            Bundle bundle = new Bundle();
            bundle.putParcelable(MediaConstants.ITEM_REMOVE_CLICK_LISTENER, itemRemoveClickListener);
            bundle.putString(SiriusXmConstants.TEAM_LOGO_URI, sportsTeamAlertInfo.getLogoUriString());
            bundle.putInt(MediaConstants.POSITION, position);
            bundle.putString(MediaConstants.ALERT_NAME, sportsTeamAlertInfo.getName());
            bundle.putString(MediaConstants.ALERT_NICK_NAME, sportsTeamAlertInfo.getNickName());
            bundle.putInt(SiriusXmConstants.LEAGUE_ID, sportsTeamAlertInfo.getLeagueId());
            bundle.putInt(MediaConstants.BUNDLE_ALERT_INFO_ID, sportsTeamAlertInfo.getTeamId());
            bundle.putInt(MediaConstants.BUNDLE_ALERT_TYPE, MediaConstants.DIGIT_THREE);
            bundle.putString(MediaConstants.BUNDLE_TEAM_ABBR, teamAbbr);
            siriusxmConfirmationFragment = new SiriusxmConfirmationFragment();
            siriusxmConfirmationFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            siriusxmConfirmationFragment.show(fragmentTransaction, SiriusXmConstants.SIRIUSXM_CONFIRMATION_TAG);
            PopupLifeCycleManager.getInstance().setCurrentFragment(
                    SIRIUSXM_CONFIRMATION_FRAGMENT);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CONFIRMATION_FRAGMENT_INIT_FAILED_TO_INITIALIZE);
        }
        return siriusxmConfirmationFragment;
    }

    /**
     * @brief  This method is used to show the confirmation dialog for ArtistSongAlertIfo.
     * @param  name : Artist/song/team name.
     * @param  position : Position of the item.
     * @param  fragmentManager : Fragment Manager.
     * @param  itemRemoveClickListener : {@link ItemRemoveClickListener } instance.
     * @param  artistSongAlertInfo  : Current item of ArtistSongAlertInfo.
     * @return SiriusxmConfirmationFragment : Instance of SiriusxmConfirmationFragment.
     */
    public static SiriusxmConfirmationFragment initSiriusxmConfirmationFragment(
            String name, int position, FragmentManager fragmentManager, ItemRemoveClickListener
            itemRemoveClickListener, ArtistSongAlertInfo artistSongAlertInfo) {

        SiriusxmConfirmationFragment siriusxmConfirmationFragment =
                (SiriusxmConfirmationFragment) fragmentManager
                        .findFragmentByTag(SiriusXmConstants.SIRIUSXM_CONFIRMATION_TAG);
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);

        if (siriusxmConfirmationFragment == null) {
            Bundle bundle = new Bundle();
            bundle.putParcelable(MediaConstants.ITEM_REMOVE_CLICK_LISTENER, itemRemoveClickListener);
            bundle.putString(SiriusXmConstants.TEAM_LOGO_URI, null);
            bundle.putInt(MediaConstants.POSITION, position);
            bundle.putString(MediaConstants.ALERT_NAME, name);
            bundle.putString(MediaConstants.ALERT_NICK_NAME, SiriusXmConstants.INVALID_STRING_VALUE);
            bundle.putInt(SiriusXmConstants.LEAGUE_ID, MediaConstants.DIGIT_ZERO);
            bundle.putInt(MediaConstants.BUNDLE_ALERT_INFO_ID, artistSongAlertInfo.getId());
            bundle.putInt(MediaConstants.BUNDLE_ALERT_TYPE, artistSongAlertInfo.getSongArtistType());
            bundle.putString(MediaConstants.BUNDLE_TEAM_ABBR, null);
            siriusxmConfirmationFragment = new SiriusxmConfirmationFragment();
            siriusxmConfirmationFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            siriusxmConfirmationFragment.show(fragmentTransaction, SiriusXmConstants.SIRIUSXM_CONFIRMATION_TAG);
            //Method to set current fragment in Lifecycle manager.
            PopupLifeCycleManager.getInstance().setCurrentFragment(
                    SIRIUSXM_CONFIRMATION_FRAGMENT);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CONFIRMATION_FRAGMENT_INIT_FAILED_TO_INITIALIZE);
        }
        return siriusxmConfirmationFragment;
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : Corresponding view object.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup
                .LayoutParams.MATCH_PARENT);
        View view = inflater.inflate(R.layout.fragment_sxm_confirmation_model, container, false);
        mContext = view.getContext();
        if (getArguments() != null && getArguments().containsKey(MediaConstants.ITEM_REMOVE_CLICK_LISTENER)) {
            mItemRemoveClickListener = getArguments().getParcelable(MediaConstants.ITEM_REMOVE_CLICK_LISTENER);
            mLogo = getArguments().getString(SiriusXmConstants.TEAM_LOGO_URI);
            mPosition = getArguments().getInt(MediaConstants.POSITION);
            mAlertName = getArguments().getString(MediaConstants.ALERT_NAME, SiriusXmConstants.INVALID_STRING_VALUE);
            mAlertNickName = getArguments().getString(MediaConstants.ALERT_NICK_NAME,
                    SiriusXmConstants.INVALID_STRING_VALUE);
            mLeagueId = getArguments().getInt(SiriusXmConstants.LEAGUE_ID);
            mAlertInfoId = getArguments().getInt(MediaConstants.BUNDLE_ALERT_INFO_ID);
            mAlertType = getArguments().getInt(MediaConstants.BUNDLE_ALERT_TYPE);
            mTeamAbbr = getArguments().getString(MediaConstants.BUNDLE_TEAM_ABBR);
        }
        initView(view);
        return view;
    }

    /**
     * @brief Method to initialise the components
     * @param view : Object of view.
     */
    private void initView(View view) {
        mArtistSongName = view.findViewById(R.id.alert_name);
        mTeamName = view.findViewById(R.id.team_name);
        mCancel = view.findViewById(R.id.button_cancel);
        mDelete = view.findViewById(R.id.button_delete);
        mArtistSongDeleteDesc = view.findViewById(R.id.text_artist_song_delete_desc);
        mArtistSongDelete = view.findViewById(R.id.text_artist_song_delete);
        mArtistSongImage = view.findViewById(R.id.image_artist_song);
        mSportsImage = view.findViewById(R.id.image_sports_logo);
        mTextTeamAbbr = view.findViewById(R.id.text_team_abbr);
        mCancel.setOnClickListener(this);
        ImageButton imageClosebtn = view.findViewById(R.id.image_siriusxm_confirmation_close);
        imageClosebtn.setOnClickListener(this);
        mDelete.setOnClickListener(this);
    }

    /**
     * @brief Called immediately after onCreateView.
     * @param view : Object of LayoutInflater.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (isFullScreen()) {
            ImageView image;
            if (getDialog() != null && getDialog().getWindow() != null) {
                getDialog().getWindow().setLayout(ViewGroup.LayoutParams
                        .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_CONFIRMATION_FRAGMENT_INIT_FAILED_TO_INITIALIZE,
                        "getDialog().getWindow() is null");
            }
            if (mAlertType == SiriusxmConstants.SongArtistType.ARTIST || mAlertType
                    == SiriusxmConstants.SongArtistType.SONG) {
                setConfirmationViewArtistSong();
            } else if (mAlertType == MediaConstants.CONST_THREE) {
                if (MediaUtils.isSeven(mContext)) {
                    image = mSportsImage;
                    mTeamName.setText(String.format("%s%s%s",
                            mAlertName, SiriusXmConstants.INVALID_STRING_WHITE_SPACE, mAlertNickName));
                } else {
                    image = mArtistSongImage;
                    mArtistSongName.setText(String.format("%s%s%s",
                            mAlertName, SiriusXmConstants.INVALID_STRING_WHITE_SPACE, mAlertNickName));
                }
                if (mLogo != null) {
                    image.setVisibility(View.VISIBLE);
                    mTextTeamAbbr.setVisibility(View.GONE);
                    image.setImageURI(Uri.parse(mLogo));
                    if (image.getDrawable() == null) {
                        image.setVisibility(View.GONE);
                        mTextTeamAbbr.setText(mTeamAbbr);
                        mTextTeamAbbr.setVisibility(View.VISIBLE);
                    } else {
                        image.setVisibility(View.VISIBLE);
                        mTextTeamAbbr.setVisibility(View.GONE);
                    }
                } else if (!TextUtils.isEmpty(mTeamAbbr)) {
                    image.setVisibility(View.GONE);
                    mTextTeamAbbr.setVisibility(View.VISIBLE);
                    mTextTeamAbbr.setText(mTeamAbbr);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Team logo and abbreviation is empty");
                }
                mArtistSongDelete.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_siriusxm_delete_team_notification_title));
                mArtistSongDeleteDesc.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_siriusxm_delete_team_notification_dec));
            } else {
                TraceLog.log(Log.INFO, TAG, "case not handled");
            }
            mCancel.setText(getContext().getResources()
                    .getText(hmi.common.resources.R.string.media_siriusxm_popup_cancel));
            mDelete.setText(getContext().getResources()
                    .getText(hmi.common.resources.R.string.media_siriusxm_popup_delete));
        }
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CONFIRMATION_FRAGMENT_ON_START);
        super.onStart();
        if (isFullScreen()) {
            Dialog dialog = getDialog();
            if (dialog != null && dialog.getWindow() != null) {
                int width = ViewGroup.LayoutParams.MATCH_PARENT;
                int height = ViewGroup.LayoutParams.MATCH_PARENT;
                dialog.getWindow().setLayout(width, height);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Over-ride method to create dialog container.
     * @param  savedInstanceState : Contains the data that most recently supplied in
     *                              onSaveInstanceState(Bundle).
     * @return Dialog             : Returns dialog instance.
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CONFIRMATION_FRAGMENT_ON_CREATE_DIALOG);
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setCancelable(true);
        setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        TraceLog.exitLog();
        return dialog;
    }

    /**
     * Android lifecycle onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        TraceLog.exitLog();
    }

    /**
     * Android lifecycle onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        if (!mIsCloseClicked && getDialog() != null) {
            Handler handler = new Handler();
            handler.postDelayed(() -> {
                if (getDialog() != null) {
                    getDialog().dismiss();
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "SiriusxmSetArtistNotificationFragment : getDialog() is null");
                }
            }, MediaConstants.HANDLER_DELAY);
        }
        TraceLog.exitLog();
    }

    /**
     * Android lifecycle onDestroy.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CONFIRMATION_FRAGMENT_DISMISS);
        TraceLog.exitLog();
        super.dismissAllowingStateLoss();
    }

    /**
     * @brief  This method is used to check whether keyboard should display in full screen or not.
     * @return boolean : Returns true if fullscreen is required or else false.
     */
    protected boolean isFullScreen() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CONFIRMATION_FRAGMENT_IS_FULL_SCREEN);
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief Method to handle the click inside view.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.button_delete && getDialog() != null) {
            mItemRemoveClickListener.itemRemove(mPosition, mAlertInfoId, mLeagueId);
            getDialog().dismiss();
            mIsCloseClicked = true;
        } else if (((view.getId() == R.id.button_cancel)
                || (view.getId() == R.id.image_siriusxm_confirmation_close))
                && (getDialog() != null)) {
            mItemRemoveClickListener.itemRemoveSelection(mPosition);
            getDialog().dismiss();
            mIsCloseClicked = true;
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "Button click other than delete, cancel and image close");
        }
    }

    /**
     * @brief Method to set confirmation view for artist and song
     */
    private void setConfirmationViewArtistSong() {
        mArtistSongImage.setVisibility(View.VISIBLE);
        if (MediaUtils.isSeven(mContext)) {
            mTeamName.setVisibility(View.GONE);
            mSportsImage.setVisibility(View.GONE);
        }
        mTextTeamAbbr.setVisibility(View.GONE);
        if (mAlertType == SiriusxmConstants.SongArtistType.SONG) {
            if (MediaUtils.isSeven(mContext)) {
                mArtistSongImage.setImageDrawable(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.ic_music_sxm_80));
            } else {
                mArtistSongImage.setImageDrawable(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.ic_music_sxm_56));
            }
        } else if (mAlertType == SiriusxmConstants.SongArtistType.ARTIST) {
            if (MediaUtils.isSeven(mContext)) {
                mArtistSongImage.setImageDrawable(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.ic_artist_notification_80));
            } else {
                mArtistSongImage.setImageDrawable(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.ic_artist_notification_56));
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "Alert type other than Song and Artist");
        }
        mArtistSongDelete.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_delete_artist_notification_title));
        mArtistSongName.setText(mAlertName);
        mArtistSongDeleteDesc.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_delete_artist_notification_description));
    }

    /**
     * This interface is for notifying the removal of item.
     */
    public interface ItemRemoveClickListener extends Parcelable {

        /**
         * @brief Method to remove an item from the adapter.
         * @param position : Position of the selected item.
         * @param alertInfoId : Id of the corresponding alert.
         */
        void itemRemove(int position, int alertInfoId, int leagueId);

        /**
         * @brief Method to remove the selection from the adapter.
         * @param position : Position of the selected item.
         */
        void itemRemoveSelection(int position);
    }

    /**
     * @brief Method to notify back btn click.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        int currentFragment = PopupLifeCycleManager.getInstance().getCurrentFragment();
        if (SIRIUSXM_CONFIRMATION_FRAGMENT != currentFragment) {
            manageBackBtnClick();
        } else {
            TraceLog.log(Log.INFO, TAG, "current fragment is not SiriusXm Confirmation Fragment.");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle back btn action.
     */
    private void manageBackBtnClick() {
        TraceLog.entryLog();
        dismiss();
        mIsCloseClicked = true;
        TraceLog.exitLog();
    }
}
