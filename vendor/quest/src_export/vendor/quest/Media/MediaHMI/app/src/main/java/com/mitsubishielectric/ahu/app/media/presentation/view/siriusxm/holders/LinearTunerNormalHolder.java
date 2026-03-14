/**
 * @file         LinearTunerNormalHolder.java.
 * @brief        It contains LinearTunerNormalHolder implementation.
 * @copyright    COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *               ALL RIGHTS RESERVED.
 * @author       Abhijith.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.holders;

/**
 * @brief  Implementation of LinearTunerNormalHolder class.
 *         It extends LinearTunerBaseHolder}
 */

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmLinearTunerPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmLinearTunerRowView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class LinearTunerNormalHolder extends RecyclerView.ViewHolder
        implements ISiriusxmLinearTunerRowView {

    /**
     * Variable to store TAG.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * Variable to store ImageView instance - Channel Logo.
     */
    private ImageView mImageViewChannelLogo;

    /**
     * Variable to store TextView instance - Channel name.
     */
    private TextView mTextViewChannelName;

    /**
     * Variable to store TextView instance - Channel shortDesc.
     */
    private TextView mTextViewChannelDesc;

    /**
     * Variable to store TextView instance - Channel number.
     */
    private TextView mTextViewChannelNum;

    /**
     * Variable to store TextView instance - Contexual banner.
     */
    private TextView mTextViewContextBanner;

    /**
     * RelativeLayout for channel tile.
     */
    private RelativeLayout mChannelTile;

    /**
     * Variable to store Context object.
     */
    private Context mContext;

    /**
     * Variable to store object of ISiriusxmLinearTunerPresenter.
     */
    private final ISiriusxmLinearTunerPresenter mSiriusxmLinearTunerPresenter;


    /**
     * @brief LinearTunerNormalHolder Constructor.
     * @param itemView : Inflated view of this View Holder class.
     */
    public LinearTunerNormalHolder(View itemView, ISiriusxmLinearTunerPresenter siriusxmLinearTunerPresenter,
                                   Context context) {
        super(itemView);
        TraceLog.entryLog();
        this.mSiriusxmLinearTunerPresenter = siriusxmLinearTunerPresenter;
        mContext = context;
        initViews(itemView);
        mChannelTile.setOnClickListener(v -> {
            if (mSiriusxmLinearTunerPresenter != null) {
                mSiriusxmLinearTunerPresenter.onItemClick(getAdapterPosition());
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set channel logo visibility.
     * @param status : View status - ie,VISIBLE or INVISIBLE.
     */
    @Override
    public void setChannelLogoVisibility(int status) {
        mImageViewChannelLogo.setVisibility(status);
    }

    /**
     * @brief Method to update channel name view.
     * @param channelName : Channel name string.
     */
    @Override
    public void setChannelName(String channelName) {
        mTextViewChannelName.setText(channelName);
    }

    /**
     * @brief Method to update channel name text  visibility.
     * @param status :View status - ie,VISIBLE or INVISIBLE.
     */
    @Override
    public void setChannelNameVisibility(int status) {
        mTextViewChannelName.setVisibility(status);
    }

    /**
     * @brief Method to update channel description view.
     * @param description : Channel description string.
     */
    @Override
    public void setDescription(String description) {
        mTextViewChannelDesc.setText(description);
    }

    /**
     * @brief Method to update channel number view.
     * @param channelNumber : Channel number string.
     */
    @Override
    public void setChannelNumber(String channelNumber) {
        mTextViewChannelNum.setText(channelNumber);
    }

    /**
     * @brief Method for view channel logo based on availability of channels.
     * @param imageUri : Image Uri.
     * @param channelName : Channel Display name.
     */
    @Override
    public void setChannelLogo(Uri imageUri, String channelName, String shortname) {
        String channelInfoDetails =  "channel name: " + channelName + "channel name length "
                + channelName.length() + "short name :" + shortname + "shortName length "
                + shortname.length();
        TraceLog.log(Log.INFO, TAG, "channel details"
                + channelInfoDetails);
        mImageViewChannelLogo.setVisibility(View.GONE);
        mTextViewChannelName.setVisibility(View.GONE);
        if (imageUri != null) {
            mImageViewChannelLogo.setImageURI(imageUri);
            if (mImageViewChannelLogo.getDrawable() == null) {
                mTextViewChannelName.setVisibility(View.VISIBLE);
                setChannelShortName(channelName, shortname);
            } else {
                mImageViewChannelLogo.setVisibility(View.VISIBLE);
            }
        } else {
            mTextViewChannelName.setVisibility(View.VISIBLE);
            setChannelShortName(channelName, shortname);
        }
    }

    /**
     * @brief Method for updating the contextual banner view.
     * @param banner : Contextual banner text.
     * @param isSubscribed : Boolean value for is subscribe.
     * @param isFreeToAir : Boolean value for is Free to air.
     * @param isUpSell : Boolean value for is Upgrade to Listen..
     */
    @Override
    public void updateBannerView(String banner, Boolean isSubscribed,
                                 Boolean isFreeToAir, Boolean isUpSell) {
        SiriusxmUtils.updateCustomBanner(mTextViewContextBanner, mChannelTile,
                banner, isSubscribed, isFreeToAir, mContext, true);
    }

    /**
     * @brief Method for updating the signal state.
     * @param status : Visibility status - ie:Visible or not.
     * @param text : Banner text.
     * @param isEnabled : View alpha value.
     * @param color : Background color.
     */
    @Override
    public void updateSignalState(int status, String text, boolean isEnabled, int color) {
        mTextViewContextBanner.setVisibility(status);
        mTextViewContextBanner.setText(SiriusxmUtils.textWrapper(text,
                SiriusXmConstants.SIRIUSXM_CONTEXTUAL_CHAR_LIMIT));
        mTextViewContextBanner.setBackgroundResource(color);
    }

    /**
     * @brief Method to initiate views.
     * @param view : Views to be initiated.
     */
    private void initViews(View view) {
        TraceLog.entryLog();
        mImageViewChannelLogo = view.findViewById(R.id.image_ch_logo_item_linear_tuner_normal);
        mTextViewChannelName = view.findViewById(R.id.text_ch_name_item_linear_tuner_normal);
        mTextViewChannelDesc = view.findViewById(R.id.text_ch_desc_item_linear_tuner_normal);
        mTextViewChannelNum = view.findViewById(R.id.text_ch_number_item_linear_tuner_normal);
        mTextViewContextBanner = view.findViewById(R.id.text_context_ban_item_linear_tuner_normal);
        mChannelTile = view.findViewById(R.id.relative_child_layout_item_linear_tuner_normal);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set channel name or short  name.
     * @param channelName : channel name.
     * @param shortname : channel short name.
     */
    private void setChannelShortName(String channelName, String shortname) {
        // Channel name length limited to twelve character for 8.4 and 101L.
        if (MediaUtils.isEightPointFour(mContext) && MediaUtils.isTenPointOneL(mContext)) {
            if (channelName.length() > MediaConstants.CONST_TWELVE) {
                TraceLog.log(Log.INFO, TAG, "short name displayed");
                mTextViewChannelName.setText(shortname);
            } else {
                TraceLog.log(Log.INFO, TAG, "channel name displayed ");
                mTextViewChannelName.setText(channelName);
            }
        } else {
            if (channelName.length() > MediaConstants.CONST_TEN) {
                TraceLog.log(Log.INFO, TAG, "short name displayed");
                mTextViewChannelName.setText(shortname);
            } else {
                TraceLog.log(Log.INFO, TAG, "channel name displayed ");
                mTextViewChannelName.setText(channelName);
            }
        }
    }
}
