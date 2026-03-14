/**
 * @file        SiriusxmVehicleFavoriteModalFragment.java
 * @brief       This file contains the implementation of  siriusxm vehicle favorite modal fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rahul H
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.TAG;

import android.app.Dialog;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class contains the implementation for the vehicle favorite model screen
 *        when the user tries to save the preset of the sports category.
 */
public class SiriusxmVehicleFavoriteModalFragment extends DialogFragment implements View.OnClickListener {

    /**
     * Variable to store channel logo.
     */
    private ImageView mChannelLogo;

    /**
     * Variable to store application Context.
     */
    private Context mContext;
    /**
     * Variable to store team one logo.
     */
    private ImageView mAwayTeamLogo;

    /**
     * Variable to store team two logo.
     */
    private ImageView mHomeTeamLogo;

    /**
     * Variable to store channel number.
     */
    private TextView mChannelNumber;

    /**
     * Variable to store channel name.
     */
    private TextView mChannelName;

    /**
     * Variable to store away team name abbreviation.
     */
    private TextView mAwayTeamAbv;

    /**
     * Variable to store home team name abbreviation.
     */
    private TextView mHomeTeamAbv;

    /**
     * Variable to store team one name.
     */
    private TextView mAwayTeamName;

    /**
     * Variable to store team two name.
     */
    private TextView mHomeTeamName;

    /**
     * Variable to store channel content.
     */
    private SiriusxmChannelContent mChannelContent;

    /**
     * Variable to store the vehicle favorite preset.
     */
    private ItemSelectionClickListener mItemSelectionClickListener;

    /**
     * @brief Constructor for SiriusxmVehiclePresetFragment class.
     */
    public SiriusxmVehicleFavoriteModalFragment() {
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
        setCancelable(false);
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
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle savedInstanceState) {
        if (getDialog() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup
                    .LayoutParams.MATCH_PARENT);
        }
        View view = inflater.inflate(R.layout.fragment_sxm_vehicle_favorite_modal, container, false);
        mContext = view.getContext();
        mChannelContent = new SiriusxmChannelContent();
        if (getArguments() != null && getArguments().containsKey(MediaConstants.CHANNEL_CONTENT)) {
            SiriusxmHmiChannelData siriusxmHmiChannelData = getArguments()
                    .getParcelable(MediaConstants.CHANNEL_CONTENT);
            if (siriusxmHmiChannelData != null) {
                TraceLog.log(Log.INFO, TAG, "Channel content is" + siriusxmHmiChannelData);
                mChannelContent.setChannelNum(siriusxmHmiChannelData.getChannelNum());
                mChannelContent.setChannelName(siriusxmHmiChannelData.getChannelName());
                mChannelContent.setAwayTeamName(siriusxmHmiChannelData.getAwayTeamName());
                mChannelContent.setAwayTeamNickName(siriusxmHmiChannelData.getAwayTeamNickName());
                mChannelContent.setHomeTeamAbvn(siriusxmHmiChannelData.getHomeTeamAbvn());
                mChannelContent.setHomeTeamName(siriusxmHmiChannelData.getHomeTeamName());
                mChannelContent.setHomeTeamNickName(siriusxmHmiChannelData.getHomeTeamNickName());
                mChannelContent.setAwayTeamAbvn(siriusxmHmiChannelData.getAwayTeamAbvn());
                mChannelContent.setContentType(siriusxmHmiChannelData.getContentType());
                mChannelContent.setArtist(siriusxmHmiChannelData.getArtist());
                mChannelContent.setAwayTeamLogo(siriusxmHmiChannelData.getAwayTeamLogo());
                mChannelContent.setChannelDescription(siriusxmHmiChannelData.getChannelDescription());
                mChannelContent.setChannelLogo(siriusxmHmiChannelData.getChannelLogo());
                mChannelContent.setHomeTeamLogo(siriusxmHmiChannelData.getHomeTeamLogo());
                mChannelContent.setScore(siriusxmHmiChannelData.getScore());
                mChannelContent.setSelectedCategory(siriusxmHmiChannelData.getSelectedCategory());
                mChannelContent.setWSID(siriusxmHmiChannelData.getWsId());
                mChannelContent.setAwayTeamId(siriusxmHmiChannelData.getAwayTeamId());
                mChannelContent.setHomeTeamId(siriusxmHmiChannelData.getHomeTeamId());
                mChannelContent.setAwayTeamLeague(siriusxmHmiChannelData.getAwayTeamLeague());
                mChannelContent.setHomeTeamLeague(siriusxmHmiChannelData.getHomeTeamLeague());
                mChannelContent.setHomeTeamKey(siriusxmHmiChannelData.getHomeTeamKey());
                mChannelContent.setAwayTeamKey(siriusxmHmiChannelData.getAwayTeamKey());
                mChannelContent.setIsMature(siriusxmHmiChannelData.getMature());
                TraceLog.log(Log.INFO, TAG, "Channel info is " + mChannelContent.toString());
                if (siriusxmHmiChannelData.getChannelAvailability() == MediaConstants.CONST_ZERO) {
                    mChannelContent.setChannelAvailability(true);
                }
            }
        }
        initView(view);
        return view;
    }

    /**
     * @brief Method to initialise the components
     * @param view : Object of view.
     */
    private void initView(View view) {
        mHomeTeamName = view.findViewById(R.id.text_home_team_name);
        mAwayTeamName = view.findViewById(R.id.text_away_team_name);
        mChannelNumber = view.findViewById(R.id.text_ch_desc_item_vehicle_preset);
        mChannelName = view.findViewById(R.id.text_channel_name);
        mAwayTeamAbv = view.findViewById(R.id.text_away_team_abv);
        mHomeTeamAbv = view.findViewById(R.id.text_home_team_abv);
        mHomeTeamLogo = view.findViewById(R.id.image_home_team_logo);
        mAwayTeamLogo = view.findViewById(R.id.image_away_team_logo);
        mChannelLogo = view.findViewById(R.id.image_ch_logo_item_vehicle_preset);
        TextView titleText = view.findViewById(R.id.title_text);
        titleText.setText(getContext().getResources()
                .getText(hmi.common.resources.R.string.media_siriusxm_sports_preset_screen_title));

        RelativeLayout channelTile = view.findViewById(R.id.relative_layout_channel_tile);
        RelativeLayout awayTeamTile = view.findViewById(R.id.relative_layout_away_team_tile);
        RelativeLayout homeTeamTile = view.findViewById(R.id.relative_layout_home_team_tile);
        channelTile.setOnClickListener(this);
        awayTeamTile.setOnClickListener(this);
        homeTeamTile.setOnClickListener(this);
        Button cancel = view.findViewById(R.id.button_vehicle_preset_cancel);
        cancel.setText(getContext().getResources()
                .getText(hmi.common.resources.R.string.media_siriusxm_sports_preset_screen_cancel));
        ImageButton closeButton = view.findViewById(R.id.btn_siriusxm_confirmation_close);
        closeButton.setOnClickListener(this);
        cancel.setOnClickListener(this);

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
            if (getDialog() != null && getDialog().getWindow() != null) {
                getDialog().getWindow().setLayout(ViewGroup.LayoutParams
                        .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
            if (mChannelContent != null) {
                mChannelLogo.setVisibility(View.INVISIBLE);
                mChannelName.setVisibility(View.INVISIBLE);
                mAwayTeamLogo.setVisibility(View.INVISIBLE);
                mAwayTeamName.setVisibility(View.INVISIBLE);
                mHomeTeamLogo.setVisibility(View.INVISIBLE);
                mHomeTeamName.setVisibility(View.INVISIBLE);

                setChannelLogoUri();
                setAwayTeamLogoUri();
                setHomeTeamLogoUri();
                mChannelNumber.setText(String.format(MediaUtils.getStringFromResource(
                        mContext, hmi.common.resources.R.string.media_siriusxm_ch_constant),
                        String.valueOf(mChannelContent.getChannelNum())));
                if (!TextUtils.isEmpty(mChannelContent.getAwayTeamName())) {
                    mAwayTeamName.setText(String.format("%s%s%s", mChannelContent.getAwayTeamName(),
                            SiriusXmConstants.INVALID_STRING_WHITE_SPACE, mChannelContent.getAwayTeamNickName()));
                    mAwayTeamName.setVisibility(View.VISIBLE);
                }
                if (!TextUtils.isEmpty(mChannelContent.getHomeTeamName())) {
                    mHomeTeamName.setText(String.format("%s%s%s", mChannelContent.getHomeTeamName(),
                            SiriusXmConstants.INVALID_STRING_WHITE_SPACE, mChannelContent.getHomeTeamNickName()));
                    mHomeTeamName.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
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
     * @brief  Override method to create dialog container.
     * @param  savedInstanceState : Contains the data that most recently supplied in
     *                              onSaveInstanceState(Bundle).
     * @return Dialog             : Returns dialog instance.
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
     * @brief This method will be invoked when the dialog is dismissed.
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        super.dismissAllowingStateLoss();
    }

    /**
     * @brief Method to handle the click inside view.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view.getId() == R.id.relative_layout_channel_tile) {
            if (mItemSelectionClickListener != null) {
                mItemSelectionClickListener.onItemSelected(SiriusxmConstants.VehicleFavType.CHANNEL, mChannelContent);
            }
        } else if (view.getId() == R.id.relative_layout_away_team_tile) {
            if (mItemSelectionClickListener != null) {
                mItemSelectionClickListener.onItemSelected(SiriusxmConstants.VehicleFavType.AWAY_TEAM, mChannelContent);
            }
        } else if (view.getId() == R.id.relative_layout_home_team_tile
                && mItemSelectionClickListener != null) {
            mItemSelectionClickListener.onItemSelected(SiriusxmConstants.VehicleFavType.HOME_TEAM, mChannelContent);
        } else {
            TraceLog.log(Log.INFO, TAG, "Click not handled");
        }
        if (mItemSelectionClickListener != null && getDialog() != null) {
            mItemSelectionClickListener.onClose(getDialog());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to check whether keyboard should display in full screen or not.
     */
    public void setVehicleFavItemClick(ItemSelectionClickListener selectionClickListener) {
        mItemSelectionClickListener = selectionClickListener;
    }

    /**
     * @brief Method to get & set channel  logo
     */
    private void setChannelLogoUri() {
        Uri channelUri = null;
        if (mChannelContent.getChannelLogo() != null) {
            channelUri = Uri.parse(mChannelContent.getChannelLogo());
        }
        if (channelUri != null) {
            mChannelLogo.setImageURI(channelUri);
            if (mChannelLogo.getDrawable() == null) {
                mChannelName.setVisibility(View.VISIBLE);
                mChannelLogo.setVisibility(View.GONE);
                mChannelName.setText(mChannelContent.getChannelName());
            } else {
                mChannelName.setVisibility(View.GONE);
                mChannelLogo.setVisibility(View.VISIBLE);
            }
        } else {
            mChannelName.setVisibility(View.VISIBLE);
            mChannelName.setText(mChannelContent.getChannelName());
            mChannelLogo.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to get & set away team  logo
     */
    private void setAwayTeamLogoUri() {
        Uri awayTeamUri = null;
        if (mChannelContent.getAwayTeamLogo() != null) {
            awayTeamUri = Uri.parse(mChannelContent.getAwayTeamLogo());
        }
        if (awayTeamUri != null) {
            mAwayTeamLogo.setImageURI(awayTeamUri);
            if (mAwayTeamLogo.getDrawable() == null) {
                mAwayTeamAbv.setVisibility(View.VISIBLE);
                mAwayTeamLogo.setVisibility(View.GONE);
                mAwayTeamAbv.setText(mChannelContent.getAwayTeamAbvn());
            } else {
                mAwayTeamLogo.setVisibility(View.VISIBLE);
                mAwayTeamAbv.setVisibility(View.GONE);
            }
        } else {
            mAwayTeamAbv.setVisibility(View.VISIBLE);
            mAwayTeamLogo.setVisibility(View.GONE);
            mAwayTeamAbv.setText(mChannelContent.getAwayTeamAbvn());
        }
    }

    /**
     * @brief Method to get & set home team  logo
     */
    private void setHomeTeamLogoUri() {
        Uri homeTeamUri = null;
        if (mChannelContent.getHomeTeamLogo() != null) {
            homeTeamUri = Uri.parse(mChannelContent.getHomeTeamLogo());
        }

        if (homeTeamUri != null) {
            mHomeTeamLogo.setImageURI(homeTeamUri);
            if (mHomeTeamLogo.getDrawable() == null) {
                mHomeTeamAbv.setVisibility(View.VISIBLE);
                mHomeTeamLogo.setVisibility(View.GONE);
                mHomeTeamAbv.setText(mChannelContent.getHomeTeamAbvn());
            } else {
                mHomeTeamLogo.setVisibility(View.VISIBLE);
                mHomeTeamAbv.setVisibility(View.GONE);
            }
        } else {
            mHomeTeamAbv.setVisibility(View.VISIBLE);
            mHomeTeamLogo.setVisibility(View.GONE);
            mHomeTeamAbv.setText(mChannelContent.getHomeTeamAbvn());
        }
    }

    /**
     * @brief  This method is used to check whether keyboard should display in full screen or not.
     * @return boolean : Returns true if fullscreen is required or else false.
     */
    protected boolean isFullScreen() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return true;
    }

    /**
     * This interface is for notifying the the selected item among the options in the vehicle favorites.
     */
    public interface ItemSelectionClickListener {

        /**
         * @brief Method to get the selected item.
         * @param item : selected item among the options.
         */
        void onItemSelected(int item, SiriusxmChannelContent channelContent);

        /**
         * @brief Method to notify close event to parent activity.
         * @param dialog  : Object of Dialog
         */
        void onClose(Dialog dialog);
    }

}
