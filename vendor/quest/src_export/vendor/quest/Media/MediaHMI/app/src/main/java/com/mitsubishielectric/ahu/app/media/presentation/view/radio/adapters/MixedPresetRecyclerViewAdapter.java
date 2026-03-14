/**
 * @file        PresetRecyclerViewAdapter.java
 * @brief       This file contains the implementation of preset recycler view adapter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.adapters;

import android.content.Context;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Handler;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IMixedPresetPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.MixedPresetFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for PresetRecyclerViewAdapter class.
 * @brief Implementation for PresetRecyclerViewAdapter class.
 *        PresetRecyclerViewAdapter binds the list data to recycler view.
 */
public class MixedPresetRecyclerViewAdapter extends RecyclerView
        .Adapter<MixedPresetRecyclerViewAdapter
        .PresetListViewHolder> {

    /**
     * Constant for keeping the Screen size not available
     */
    private static final String LOG_CONSTANT_SCREEN_NOT_VALID = "Screen size other than available ones";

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
     * Constant for keeping the SXM.
     */
    private static final String SXM = "SXM";

    /**
     * Constant for keeping Invalid Radio band.
     */
    private static final int INVALID_RADIO_BAND = -1;

    /**
     * Variable is object of IRecyclerViewClickListener.
     */
    private IRecyclerViewClickListener mRecyclerViewClickListener;


    /**
     * Interface of MixedPresetFragment.
     */
    private MixedPresetFragment mMixedPresetFragment;

    /**
     * Variable for representing preset List array.
     */
    private List<PresetInfo> mPresetList;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store selected index.
     */
    private int mSelectedIndex = -1;

    /**
     * Variable to store object of application context.
     */
    private Context mContext;

    /**
     * Variable to store IMixedPresetPresenter
     */
    private IMixedPresetPresenter mMixedPresetPresenter;

    /**
     * Variable to store market area.
     */
    private int mMarketArea;

    /**
     * Variable to store region.
     */
    private int mRegion;

    /**
     * Handler for touch event.
     */
    private Handler mHandlerInstance = new Handler();

    /**
     * Variable to store integer text colour one.
     */
    private int mColorAppGrpHtlArrBtFgTextColorOne;

    /**
     * Variable to store integer text colour two.
     */
    private int mColorAppGrpHtlArrBtFgTextColorTwo;

    /**
     * Variable to store string preset band.
     */
    private String mRadioAmfmMixedPresetBandTextHold;

    /**
     * Variable to store string preset frequency.
     */
    private String mRadioAmfmMixedpresetFrequencyTextToSave;

    /**
     * Variable to store disabled text color one.
     */
    private int mColorAppGrpHtlArrBtDisabledFgTextColorOne;

    /**
     * Variable to store disabled text color two.
     */
    private int mColorAppGrpHtlArrBtDisabledFgTextColorTwo;

    /**
     * Variable to store the bank size.
     */
    private int mBankSize;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * @brief Constructor.
     * @param mixedPresetFragment : MixedPresetFragment.
     * @param presetList : Preset List.
     * @param mixedPresetPresenter : Object of IMixedPresetPresenter
     */
    public MixedPresetRecyclerViewAdapter(Context context, MixedPresetFragment mixedPresetFragment,
                                          ArrayList<PresetInfo> presetList,
                                          IRecyclerViewClickListener clickListener,
                                          IMixedPresetPresenter mixedPresetPresenter, int bankSize) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mPresetList = (List<PresetInfo>) presetList.clone();
        mRecyclerViewClickListener = clickListener;
        mMixedPresetFragment = mixedPresetFragment;
        mMixedPresetPresenter = mixedPresetPresenter;
        mContext = context;
        mMarketArea = mMixedPresetFragment.getMarketArea();
        mRegion = ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getRegion();
        mBankSize = bankSize;
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        initResource();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize resources
     */
    private void initResource() {
        TraceLog.entryLog();
        try {
            mColorAppGrpHtlArrBtFgTextColorOne = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_htl_arr_bt_fg_text_color_1);
            mColorAppGrpHtlArrBtFgTextColorTwo = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_htl_arr_bt_fg_text_color_2);
            mRadioAmfmMixedPresetBandTextHold = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.radio_amfm_mixedpreset_band_text_hold);
            mRadioAmfmMixedpresetFrequencyTextToSave = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.radio_amfm_mixedpreset_frequency_text_tosave);
            mColorAppGrpHtlArrBtDisabledFgTextColorOne = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_htl_arr_bt_disabled_fg_text_color_1);
            mColorAppGrpHtlArrBtDisabledFgTextColorTwo = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_htl_arr_bt_disabled_fg_text_color_2);
        } catch (NoSuchFieldError suchFieldError) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION,
                    suchFieldError);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Called when a new preset list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : View type of the new list.
     * @return PresetListViewHolder : Returns a new PresetListViewHolder.
     */
    @NonNull
    @Override
    public PresetListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View itemView;
        if (mMarketArea == RadioConstants.MarketType.MARKET_TYPE_LATAM && MediaUtils.isSeven(mContext)) {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.radio_mixed_preset_list_item_latam, parent, false);

        } else {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.radio_mixed_preset_list_item_non_latam, parent, false);
        }
        TraceLog.exitLog();
        return new PresetListViewHolder(itemView, mRecyclerViewClickListener);
    }

    /**
     * @brief Method to update preset list data.
     * @param presetList : List of PresetInfo class.
     */
    public void updatePresetList(ArrayList<PresetInfo> presetList) {
        if (presetList != null) {
            if (mPresetList == null) {
                mPresetList = new ArrayList<>();
            }
            mPresetList = (List<PresetInfo>) presetList.clone();
        }
    }

    /**
     * @brief This is the view holder class for PresetListViewHolder.
     */
    public class PresetListViewHolder extends CommonRecyclerViewHolder implements
             View.OnClickListener {

        /**
         * Variable index object of TextView.
         */
        TextView mIndex;

        /**
         * Variable band object of TextView.
         */
        TextView mBand;

        /**
         * Variable to store empty preset text.
         */
        TextView mEmptyPresetText;

        /**
         * Variable to store the logo.
         */
        ImageView mLogo;

        /**
         * Variable frequency object of TextView.
         */
        TextView mFrequency;

        /**
         * Variable to store object of relative layout container.
         */
        RelativeLayout mRelativeLayout;

        /**
         * Variable to hold empty position.
         */
        TextView mEmptyPosition;



        /**
         * Variable store object of IRecyclerViewClickListener.
         */
        private IRecyclerViewClickListener mClickListener;

        /**
         * @brief constructor of PresetListViewHolder.
         * @param view : Object of View.
         */
        public PresetListViewHolder(View view, IRecyclerViewClickListener rRecyclerViewClickListener) {
            super(view);
            TraceLog.entryLog();
            this.mClickListener = rRecyclerViewClickListener;
            mIndex = view.findViewById(R.id.radio_saved_position);
            mEmptyPosition = view.findViewById(R.id.empty_preset_position);
            mBand = view.findViewById(R.id.radio_saved_name);
            mEmptyPresetText = view.findViewById(R.id.text_view_empty_preset);
            mFrequency = view.findViewById(R.id.radio_saved_number);
            mRelativeLayout = view.findViewById(R.id.relative_layout_radio_mixed_preset_item);
            mLogo = view.findViewById(R.id.image_logo_mixed_preset);
            mRelativeLayout.setOnClickListener(PresetListViewHolder.this);
            mRelativeLayout.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    onPresetItemTouch(view, event);
                }
            });
            setRootView(mRelativeLayout);
            mRelativeLayout.setBackground(MediaUtils.getImageResource(
                    mContext, hmi.common.resources.R.drawable.app_grp_htl_arr_bt_bg));
            TraceLog.exitLog();
        }

        @Override
        public void onClick(View view) {
            if (mPresetList.size() == RadioConstants.ZERO_VALUE) {
                return;
            }
            int position = getAdapterPosition() % mPresetList.size();
            final int itemPos = position;
            if (itemPos >= MediaConstants.CONST_ZERO) {
                if (mPresetList.get(itemPos).getBand() == INVALID_RADIO_BAND) {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "Invalid Radio Band");
                    if (mAudioManager != null) {
                        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                    }
                } else {
                    mSelectedIndex = itemPos;
                    mClickListener.onItemClick(view, itemPos);
                }
            }
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "item position on "
                    + "mSelectedIndex: " + mSelectedIndex);
        }

        /**
         * @brief  Method to handle the touch event of preset item.
         * @param  view  : Object of View.
         * @param  event : Object of MotionEvent.
         */
        private void onPresetItemTouch(View view, MotionEvent event) {
            TraceLog.entryLog();
            final Runnable mAction = () -> {
                mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_ADAPTER_LONG_PRESS);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Mixed preset item long press");
                if (mPresetList.size() > RadioConstants.ZERO_VALUE
                        && getAdapterPosition() >= RadioConstants.ZERO_VALUE) {
                    int position = getAdapterPosition() % mPresetList.size();
                    int index = mPresetList.get(position).getPresetIndex();
                    TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "item position on hold: " + position);
                    mClickListener.onItemLongClick(view, index);
                }
            };
            mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_ADAPTER_TOUCH_ACTION, event.getAction());
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Mixed preset onTouch action "
                    + event.getAction());
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    mHandlerInstance.postDelayed(mAction, MediaConstants.PRESET_HOLD_TO_SAVE_HANDLER_DELAY);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    mHandlerInstance.removeCallbacksAndMessages(null);
                    break;
                default:
                    TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "Mixed preset onTouch default");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Called to display the data in the mixed preset list item.
     * @param holder : Instance of the PresetRecyclerViewAdapter for the corresponding list item.
     * @param pos : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(PresetListViewHolder holder, int pos) {
        TraceLog.entryLog();
        holder.mRelativeLayout.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
        holder.mLogo.setVisibility(View.GONE);
        holder.mBand.setVisibility(View.GONE);
        holder.mEmptyPresetText.setVisibility(View.GONE);
        holder.mRelativeLayout.setBackground(ContextCompat.getDrawable(mContext,
                hmi.common.resources.R.drawable.app_grp_htl_arr_bt_bg));
        holder.mLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
        holder.mFrequency.setTextColor(mColorAppGrpHtlArrBtFgTextColorOne);
        holder.mIndex.setTextColor(mColorAppGrpHtlArrBtFgTextColorTwo);
        holder.mBand.setTextColor(mColorAppGrpHtlArrBtFgTextColorTwo);
        if (mPresetList != null && !mPresetList.isEmpty()) {
            int position = pos % mPresetList.size();
            int index = mPresetList.get(position).getPresetIndex();
            PresetInfo presetInfo = mPresetList.get(position);
            if (presetInfo.getSourceType() == SiriusxmConstants.PRESET_SOURCE_RADIO) {
                holder.mRelativeLayout.setSoundEffectsEnabled(false);
                holder.mEmptyPosition.setVisibility(View.GONE);
                holder.mLogo.setVisibility(View.GONE);
                String presetFrequency = "";
                if (presetInfo.getBand() == Constants.SourceType.RADIO_FM) {
                    if ((mRegion == RadioConstants.Region.REGION_VENDOR_EUROPE
                            || mRegion == RadioConstants.Region.REGION_VENDOR_AUSTRALIA)
                            && presetInfo.getStationName() != null
                            && !presetInfo.getStationName().isEmpty()) {
                        presetFrequency = String.valueOf(presetInfo.getStationName());
                    } else {
                        presetFrequency = String.valueOf(RadioUtils.getFreqForPresetInfo(
                                presetInfo));
                    }
                } else if (presetInfo.getBand() == Constants.SourceType.RADIO_AM) {
                    presetFrequency = String.valueOf(presetInfo.getFrequency());
                } else {
                    mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT, "Band not valid");
                }
                int band = presetInfo.getBand();
                String bandName = "";
                if (band == Constants.SourceType.RADIO_AM) {
                    bandName = BAND_AM;
                } else if (band == Constants.SourceType.RADIO_FM) {
                    bandName = BAND_FM;
                } else if (band == Constants.SourceType.DAB) {
                    bandName = DAB;
                    if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())) {
                        presetFrequency = String.valueOf(RadioUtils.getFreqForPresetInfo(presetInfo));
                    } else if (presetInfo.getStationShortName() != null && !mPresetList.get(position)
                            .getStationShortName().isEmpty()) {
                        presetFrequency = presetInfo.getStationShortName();
                    } else {
                        TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "Short label not available");
                    }
                    TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "Short label : " + presetFrequency);
                    mLogUtility.info(DabHmiLogIds.DAB_STATION_NAME_SHORT_LABEL, presetFrequency);
                } else if (band == INVALID_RADIO_BAND) {
                    bandName = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.radio_empty_mixed_preset_text);
                    presetFrequency = MediaConstants.EMPTY_STRING;
                } else {
                    mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                            "In else case, band not valid");
                }
                TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG,
                        String.valueOf("Preset frequency : " + presetFrequency));
                mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_ADAPTER_PRESET_FREQ, presetFrequency);
                holder.mIndex.setVisibility(View.GONE);
                holder.mBand.setVisibility(View.VISIBLE);
                if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                        || MediaUtils.isTenPointOneP(mContext)) {
                    holder.mFrequency.setText(presetFrequency);
                    if (bandName != null && !bandName.isEmpty()) {
                        holder.mBand.setText(String.valueOf(index) + MediaConstants.CHAR_DOT
                                + MediaConstants.EMPTY_SPACE_STRING + bandName);
                    }
                } else if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    holder.mFrequency.setText(presetFrequency);
                    holder.mFrequency.setGravity(Gravity.CENTER);
                    holder.mBand.setText(String.valueOf(index) + MediaConstants.HYPHEN_STRING + bandName);
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, LOG_CONSTANT_SCREEN_NOT_VALID);
                }
            } else if (presetInfo.getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                // inflate siriusxm contents
                holder.mRelativeLayout.setSoundEffectsEnabled(false);
                holder.mEmptyPosition.setVisibility(View.GONE);
                holder.mIndex.setText(String.valueOf(index));
                holder.mIndex.setVisibility(View.VISIBLE);
                holder.mBand.setText(MediaConstants.EMPTY_STRING);
                holder.mBand.setVisibility(View.VISIBLE);
                holder.mFrequency.setText(MediaConstants.EMPTY_STRING);
                holder.mRelativeLayout.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                ChannelContent channelContent = presetInfo.getChannelContent();
                if (channelContent != null) {
                    if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE || channelContent
                            .getContentType() == SiriusxmConstants.ChannelType.SPORTS) {
                        Uri imageUri = null;
                        mLogUtility.info(SiriusxmHmiLogIds.SXM_MIXED_PRESET_CHANNEL_NAME,
                                channelContent.getChannelName());
                        if (channelContent.getChannelLogo() != null) {
                            imageUri = Uri.parse(channelContent.getChannelLogo());
                        }
                        holder.mLogo.setVisibility(View.GONE);
                        if (imageUri != null) {
                            holder.mLogo.setImageURI(null);
                            holder.mLogo.setImageURI(imageUri);
                            if (holder.mLogo.getDrawable() == null) {
                                holder.mBand.setVisibility(View.VISIBLE);
                                holder.mFrequency.setText(channelContent.getChannelName());
                            } else {
                                holder.mLogo.setVisibility(View.VISIBLE);
                            }
                        } else {
                            holder.mFrequency.setVisibility(View.VISIBLE);
                            holder.mFrequency.setText(channelContent.getChannelName());
                        }
                    }
                    if (MediaUtils.isEightPointFour(mContext)
                            ||  MediaUtils.isTenPointOneL(mContext)) {
                        holder.mFrequency.setGravity(Gravity.CENTER);
                    } else {
                        TraceLog.log(Log.INFO, MediaConstants.TAG, LOG_CONSTANT_SCREEN_NOT_VALID);
                    }
                    if (channelContent.isMature() || !SiriusxmUtils.handleTeamAndChannelAvailability(presetInfo)) {
                        holder.mRelativeLayout.setBackground(ContextCompat.getDrawable(mContext,
                                hmi.common.resources.R.drawable.app_grp_htl_arr_bt_bg_disabled));
                        holder.mLogo.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
                        holder.mFrequency.setTextColor(mColorAppGrpHtlArrBtDisabledFgTextColorOne);
                        holder.mIndex.setTextColor(mColorAppGrpHtlArrBtDisabledFgTextColorTwo);
                        holder.mBand.setTextColor(mColorAppGrpHtlArrBtDisabledFgTextColorTwo);
                        if (mSelectedIndex == position) {
                            // For removing highlight if preset item is disabled
                            mMixedPresetFragment.setHighlightedIndex(MediaConstants.INVALID_POSITION);
                        }
                    } else {
                        holder.mRelativeLayout.setSelected(false);
                        holder.mRelativeLayout.setBackground(ContextCompat.getDrawable(mContext,
                                hmi.common.resources.R.drawable.app_grp_htl_arr_bt_bg));
                        holder.mLogo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                        holder.mFrequency.setTextColor(mColorAppGrpHtlArrBtFgTextColorOne);
                        holder.mIndex.setTextColor(mColorAppGrpHtlArrBtFgTextColorTwo);
                        holder.mBand.setTextColor(mColorAppGrpHtlArrBtFgTextColorTwo);
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "channelContent");
                }
            } else {
                holder.mRelativeLayout.setSoundEffectsEnabled(false);
                holder.mRelativeLayout.setSelected(false);
                holder.mIndex.setVisibility(View.VISIBLE);
                holder.mEmptyPresetText.setVisibility(View.VISIBLE);
                holder.mFrequency.setText(MediaConstants.EMPTY_STRING);
                holder.mEmptyPresetText.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.radio_empty_mixed_preset_text));
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    holder.mFrequency.setGravity(Gravity.START);
                    holder.mEmptyPresetText.setGravity(Gravity.CENTER);
                    holder.mIndex.setText(String.valueOf(index));
                } else {
                    holder.mIndex.setVisibility(View.GONE);
                    holder.mEmptyPosition.setVisibility(View.VISIBLE);
                    holder.mIndex.setText(RadioConstants.EMPTY_STRING);
                    holder.mBand.setText(RadioConstants.EMPTY_STRING);
                    holder.mEmptyPosition.setText(String.valueOf(index) + MediaConstants.CHAR_DOT
                            + MediaConstants.EMPTY_SPACE_STRING);
                }
            }

            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "highlight position : " + mSelectedIndex);
            // Highlight the selected active frequency
            mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESESET_HIGHLIGHT_INDEX_ADAPTER, mSelectedIndex);
            if (mSelectedIndex == position && ((mPresetList.get(mSelectedIndex)
                    .getBand() != MediaConstants.ITEM_INVALID) || mPresetList.get(mSelectedIndex).getSourceType()
                    == RadioConstants.PRESET_SOURCE_SIRIUS) && checkPresetAvailability(presetInfo)) {
                mMixedPresetFragment.setPreviousHighlightPosition(mSelectedIndex);
                holder.mRelativeLayout.setSelected(true);
                holder.mFrequency.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_htl_arr_bt_selected_fg_text_color_1));
                holder.mIndex.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_htl_arr_bt_selected_fg_text_color_2));
                holder.mBand.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_htl_arr_bt_selected_fg_text_color_2));
            } else if (presetInfo.getSourceType() != RadioConstants.PRESET_SOURCE_SIRIUS) {
                holder.mRelativeLayout.setSelected(false);
                holder.mFrequency.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_htl_arr_bt_fg_text_color_1));
                holder.mIndex.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_htl_arr_bt_fg_text_color_2));
                holder.mBand.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_htl_arr_bt_fg_text_color_2));
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Source is invalid");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check the availability of preset.
     * @param  presetInfo : Object of PresetInfo
     * @return boolean : True if available.
     */
    private boolean checkPresetAvailability(PresetInfo presetInfo) {
        boolean availability = true;
        if (presetInfo.getSourceType() == RadioConstants.PRESET_SOURCE_SIRIUS) {
            ChannelContent channelContent = presetInfo.getChannelContent();
            if (channelContent != null && (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE
                    || channelContent.getContentType() == SiriusxmConstants.ChannelType.SPORTS)) {
                if (channelContent.isMature() || !SiriusxmUtils.handleTeamAndChannelAvailability(presetInfo)) {
                    availability = false;
                } else {
                    availability = true;
                }
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Preset source not siriusxm");
        }
        return availability;
    }

    /**
     * @brief  Method to return total count of list.
     * @return int : Count of preset list.
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        int itemCount;
        itemCount = mPresetList == null ? MediaConstants.CONST_ZERO : mPresetList.size();
        TraceLog.exitLog();
        return itemCount;
    }

    /**
     * @brief Method to set the index of highlighted item.
     * @param index : Current highlighted index.
     */
    public void setHighlightedIndex(int index) {
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_ADAPTER_HIGHLIGHTED_INDEX, index);
        mSelectedIndex = index;
    }

    /**
     * @brief Method to get the highlighted index from Mixed preset.
     * @return int : Index of highlighted preset.
     */
    public int getHighLightedIndex() {
        return mSelectedIndex;
    }



    public interface IRecyclerViewClickListener {
        /**
         * @brief Onclick listener
         * @param view : object of View
         * @param position : of Item
         */
        void onItemClick(View view, int position);

        /**
         * @brief onLong listener
         * @param view : object of View
         * @param position : of Item
         */
        void onItemLongClick(View view, int position);
    }
}