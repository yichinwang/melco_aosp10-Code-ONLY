/**
 * @file       RadioPopupPresetPlayingHolder.java.
 * @brief      A Generic View Holder class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.holders;

import android.content.Context;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Handler;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.mitsubishielectric.ahu.app.media.R;

import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPopupPresetPlayingFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.listener.RadioPopupPresetClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation of RadioPopupPresetPlayingHolder class.
 */
public class RadioPopupPresetPlayingHolder extends CommonRecyclerViewHolder implements
        View.OnClickListener {

    /**
     * Tag for class name.
     */
    private static final String TAG = RadioPopupPresetPlayingHolder.class.getSimpleName();



    /**
     * Variable to store Sirius Preset image.
     */
    private ImageView mImageSxmIcon;

    /**
     * Object of preset container RelativeLayout.
     */
    private RelativeLayout mRelativePresetContainer;

    /**
     * Variable to store item position.
     */
    private int mItemPosition;

    /**
     * Variable to store tune knob selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store RadioPopupPreset Click Listener.
     */
    private RadioPopupPresetClickListener mClickListener;

    /**
     * Object of parent RelativeLayout.
     */
    private RelativeLayout mRelativeParent;

    /**
     * Variable to store Preset Index as well as Band.
     */
    private TextView mTextIndexSource;

    /**
     * Variable to store Preset position.
     */
    private TextView mPresetPosition;

    /**
     * Variable to store empty Preset text.
     */
    private TextView mEmptyPresetText;

    /**
     * Variable to store Preset Frequency.
     */
    private TextView mBodyText;
    /**
     * Variable to store Screen Size.
     */
    private int mCurrentScreenSize;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;


    /**
     * Instance of handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Implementation of runnable to save preset after 2 second.
     */
    private Runnable mStorePresetRunnable = new Runnable() {
        @Override
        public void run() {
            if (mClickListener != null) {
                mClickListener.onItemLongPress(mItemPosition);
            }
        }
    };

    /**
     * @brief RadioPopupPresetPlayingHolder Constructor.
     * @param itemView : Inflated view of this View Holder class.
     */
    public RadioPopupPresetPlayingHolder(View itemView, int mCurrentScreenSize) {
        super(itemView);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        this.mCurrentScreenSize = mCurrentScreenSize;
        initViews(itemView);
    }



    /**
     * @brief Method to get Resources object.
     * @return Resources object.
     */
    public Resources getResources() {
        return itemView.getResources();
    }

    /**
     * @brief click event.
     * @param view : which is indicate the click item view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.log(Log.INFO, TAG, "onClickItem () : Default row Adapter ");
        mClickListener.onItemClick(mItemPosition);
    }

    /**
     * @brief Method to get the instance of parent relative layout.
     * @return Object of relative layout.
     */
    public RelativeLayout getRelativeParent() {
        return mRelativeParent;
    }

    /**
     * @brief Method to get the instance of preset index text view.
     * @return Object of TextView.
     */
    public TextView getTextIndexSource() {
        return mTextIndexSource;
    }

    /**
     * @brief Method to get the instance of preset frequency text view.
     * @return Object of TextView.
     */
    public TextView getBodyText() {
        return mBodyText;
    }

    /**
     * @brief  Touch event listener for recycler adapter.
     * @param  view        : Indicate the click item view.
     * @param  motionEvent : Motion of touch.
     */
    private void onPresetItemTouch(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "All preset touch action "
                + motionEvent.getAction() + "view " + view.getId());
        switch (motionEvent.getAction()) {
            case MotionEvent.ACTION_DOWN:
                mHandler.postDelayed(mStorePresetRunnable, MediaConstants.PRESET_HOLD_TO_SAVE_HANDLER_DELAY);
                mClickListener.onTouch(mSelectedItemPosition);
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                mHandler.removeCallbacks(mStorePresetRunnable);
                mHandler.removeCallbacksAndMessages(null);
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Mixed preset onTouch default");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  OnClick method for listening clicking events and delegation of those events to
     *         {@link  RadioPopupPresetPlayingFragment}.
     * @param  pos : Click item position,
     * @param  radioPopupPresetClickListener : RadioPopupPresetClickListener Instance.
     */
    public void onClickConfigure(final int pos, final RadioPopupPresetClickListener
            radioPopupPresetClickListener) {
        mClickListener = radioPopupPresetClickListener;
        mItemPosition = pos;
        mRelativePresetContainer.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                onPresetItemTouch(view, event);
            }
        });
        mRelativePresetContainer.setOnClickListener(RadioPopupPresetPlayingHolder.this);
    }

    /**
     * @brief Method to bind presetInfo to widgets.
     * @param context : Context instance.
     * @param presetInfo : PresetInfo Instance.
     * @param isHighlightedIndex : boolean status whether to highlight or not.
     * @param isTuneKnobItemSelected : boolean status whether turn knob selected or not.
     * @param selectedItemPosition : tune knob selected item position.
     */
    public void bindData(Context context, PresetInfo presetInfo,
                         boolean isHighlightedIndex, boolean isTuneKnobItemSelected,
                         int selectedItemPosition, int region) {
        TraceLog.entryLog();
        mImageSxmIcon.setVisibility(View.GONE);
        mTextIndexSource.setVisibility(View.GONE);
        mBodyText.setVisibility(View.GONE);
        mBodyText.setTextColor(MediaUtils.getColorResource(context,
                hmi.common.resources.R.color.color_media_preset_bt_fg_text_color_1));
        if (presetInfo != null) {
            TraceLog.log(Log.INFO, TAG, "bindData presetInfo " + presetInfo.toString());
            mRelativePresetContainer.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
            String sourceText = "";
            String bodyText = "";
            Uri imageUri;
            int index = presetInfo.getPresetIndex();
            mRelativePresetContainer.setBackground(MediaUtils.getImageResource(context,
                    hmi.common.resources.R.drawable.media_preset_bt_bg));
            if (presetInfo.getSourceType() == SiriusxmConstants.PRESET_SOURCE_RADIO) {
                mImageSxmIcon.setVisibility(View.GONE);
                mTextIndexSource.setVisibility(View.VISIBLE);
                mBodyText.setVisibility(View.VISIBLE);
                if (presetInfo.getBand() == Constants.SourceType.RADIO_FM) {
                    if ((region == RadioConstants.Region.REGION_VENDOR_EUROPE
                            || region == RadioConstants.Region.REGION_VENDOR_AUSTRALIA)
                            && presetInfo.getStationName() != null
                            && !presetInfo.getStationName().isEmpty()) {
                        bodyText = presetInfo.getStationName();
                    } else {
                        bodyText = String.valueOf(RadioUtils.getFreqForPresetInfo(presetInfo));
                    }
                    sourceText = MediaUtils.getStringResource(context, hmi.common.resources.R.string
                            .radio_amfm_textview_src_fm_short_name);
                } else if (presetInfo.getBand() == Constants.SourceType.RADIO_AM) {
                    bodyText = String.valueOf(presetInfo.getFrequency());
                    sourceText = MediaUtils.getStringResource(context, hmi.common.resources.R.string
                            .radio_amfm_textview_src_am_short_name);
                } else if (presetInfo.getBand() == Constants.SourceType.DAB) {
                    if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())
                            && !MediaUtils.isTenPointTwoFive(context)) {
                        bodyText = String.valueOf(RadioUtils.getFreqForPresetInfo(presetInfo));
                    } else {
                        if (presetInfo.getStationShortName() != null) {
                            bodyText = presetInfo.getStationShortName();
                        }
                    }
                    sourceText = MediaUtils.getStringResource(context, hmi.common.resources.R.string
                            .app_drawer_content_dab_short_name);
                } else if (presetInfo.getBand() == MediaConstants.ITEM_INVALID) {
                    if (mCurrentScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || mCurrentScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        bodyText = MediaUtils.getStringResource(context,
                                hmi.common.resources.R.string.radio_empty_mixed_preset_text);
                        mBodyText.setTextColor(MediaUtils.getColorResource(context,
                                hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));
                    } else {
                        mPresetPosition.setText(String.valueOf(presetInfo.getPresetIndex())
                                .concat(MediaConstants.CHAR_DOT + MediaConstants.EMPTY_SPACE_STRING));
                        mTextIndexSource.setText(MediaUtils.getStringResource(context,
                                hmi.common.resources.R.string.radio_empty_mixed_preset_text));
                        mBodyText.setText(MediaConstants.EMPTY_STRING);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid presetInfo");
                }
                if (mCurrentScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mCurrentScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mTextIndexSource.setText(String.valueOf(presetInfo.getPresetIndex())
                            .concat(MediaConstants.HYPHEN_STRING).concat(sourceText));
                } else if (mCurrentScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || mCurrentScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                        || mCurrentScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    mPresetPosition.setText(String.valueOf(presetInfo.getPresetIndex())
                            .concat(MediaConstants.CHAR_DOT + MediaConstants.EMPTY_SPACE_STRING));
                    mTextIndexSource.setText(sourceText);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid Screen size");
                }
                mBodyText.setText(bodyText);

            } else if (presetInfo.getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                mRelativePresetContainer.setSoundEffectsEnabled(false);
                mTextIndexSource.setVisibility(View.VISIBLE);
                if (mCurrentScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mCurrentScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mTextIndexSource.setText(String.valueOf(presetInfo.getPresetIndex()));
                } else if (mCurrentScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || mCurrentScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    mPresetPosition.setText(String.valueOf(presetInfo.getPresetIndex())
                            .concat(MediaConstants.CHAR_DOT + MediaConstants.EMPTY_SPACE_STRING));
                    mTextIndexSource.setText(MediaConstants.EMPTY_STRING);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Screen size not valid");
                }
                ChannelContent channelContent = presetInfo.getChannelContent();
                if (channelContent != null) {
                    if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE || channelContent
                            .getContentType() == SiriusxmConstants.ChannelType.SPORTS) {
                        mImageSxmIcon.setVisibility(View.GONE);
                        mBodyText.setVisibility(View.GONE);

                        if (channelContent.getChannelLogo() != null) {
                            imageUri = Uri.parse(channelContent.getChannelLogo());
                            if (imageUri != null) {
                                mImageSxmIcon.setImageURI(imageUri);
                                if (mImageSxmIcon.getDrawable() == null) {
                                    mImageSxmIcon.setVisibility(View.GONE);
                                    mBodyText.setVisibility(View.VISIBLE);
                                    mBodyText.setText(channelContent.getChannelName());
                                } else {
                                    mImageSxmIcon.setVisibility(View.VISIBLE);
                                }
                            } else {
                                mBodyText.setVisibility(View.VISIBLE);
                                mBodyText.setText(channelContent.getChannelName());
                            }
                        } else {
                            mBodyText.setVisibility(View.VISIBLE);
                            mBodyText.setText(channelContent.getChannelName());
                        }
                        if (!channelContent.isMature() && SiriusxmUtils.handleTeamAndChannelAvailability(presetInfo)) {
                            mRelativePresetContainer.setBackground(ContextCompat.getDrawable(context,
                                    hmi.common.resources.R.drawable.media_preset_bt_bg));
                            mImageSxmIcon.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                            mBodyText.setTextColor(MediaUtils.getColorResource(context,
                                    hmi.common.resources.R.color.color_media_preset_bt_fg_text_color_1));
                            mTextIndexSource.setTextColor(MediaUtils.getColorResource(context,
                                    hmi.common.resources.R.color.color_media_preset_bt_fg_text_color_2));

                        } else {
                            mRelativePresetContainer.setBackground(ContextCompat.getDrawable(context,
                                    hmi.common.resources.R.drawable.media_preset_bt_bg_disabled));
                            mImageSxmIcon.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
                            mBodyText.setTextColor(MediaUtils.getColorResource(context,
                                    hmi.common.resources.R.color.color_media_preset_bt_disabled_fg_text_color_1));
                            mTextIndexSource.setTextColor(MediaUtils.getColorResource(context,
                                    hmi.common.resources.R.color.color_media_preset_bt_fg_text_color_2));
                        }
                    }
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Channel content OBJECT_REFERENCE_IS_NULL"
                            + channelContent);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "NO SOURCE");
                mTextIndexSource.setVisibility(View.VISIBLE);
                mBodyText.setVisibility(View.VISIBLE);
                if (mCurrentScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mCurrentScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mTextIndexSource.setText(String.valueOf(index));
                    mBodyText.setText(MediaUtils.getStringResource(context,
                            hmi.common.resources.R.string.radio_empty_mixed_preset_text));
                    mBodyText.setTextColor(MediaUtils.getColorResource(context,
                            hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));
                } else {
                    mPresetPosition.setText(String.valueOf(presetInfo.getPresetIndex())
                            .concat(MediaConstants.CHAR_DOT + MediaConstants.EMPTY_SPACE_STRING));
                    mTextIndexSource.setText(
                            MediaUtils.getStringResource(
                                    context, hmi.common.resources.R.string.radio_empty_mixed_preset_text));
                    mBodyText.setText(MediaConstants.EMPTY_STRING);
                }
            }

            // highlight operation
            if (isHighlightedIndex) {
                mRelativePresetContainer.setSelected(true);
            } else {
                mRelativePresetContainer.setSelected(false);
            }

            // Checking selected item for highlighting
            if (isTuneKnobItemSelected && !isHighlightedIndex) {
                mRelativePresetContainer.setBackground(MediaUtils.getImageResource(context,
                        hmi.common.resources.R.drawable.media_preset_bt_bg_focused));
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initiate views.
     * @param itemView : Views to be initiated.
     */
    private void initViews(View itemView) {
        View containerView = itemView;
        mTextIndexSource = containerView.findViewById(R.id.text_view_index_band_item_popup_preset);
        mPresetPosition = containerView.findViewById(R.id.text_view_preset_position);
        mBodyText = containerView.findViewById(R.id.text_view_frequency_item_popup_preset);
        mRelativeParent = containerView.findViewById(R.id.relative_layout_root_item_popup_preset_playing);
        mImageSxmIcon = containerView.findViewById(R.id.image_view_all_preset_sxm_icon);
        mRelativePresetContainer = containerView.findViewById(
                R.id.relative_layout_container_item_popup_preset);
        mRelativePresetContainer.setSoundEffectsEnabled(false);
        setRootView(mRelativePresetContainer);
    }
}