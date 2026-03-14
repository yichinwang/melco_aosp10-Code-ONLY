/**
 * @file        WidgetSourceListAdapter.java
 * @brief       This file contains the implementation of the source selection list adapter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rajan Peter
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media.widgets;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISourceSelectionPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for WidgetSourceListAdapter class.
 */
public class WidgetSourceListAdapter extends RecyclerView.Adapter<WidgetSourceListAdapter.SourceListViewHolder> {


    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Context
     */
    private Context mContext;

    /**
     * Integer value to store current source
     */
    private int mCurrentSource;

    /**
     * Integer value to store device type for USB1/IPOD1
     */
    private int mDeviceTypeOne;

    /**
     * Integer value to store device type for USB2/IPOD2
     */
    private int mDeviceTypeTwo;

    /**
     * Interface of IWidgetSourceSwitch.
     */
    private IWidgetSourceSwitch mWidgetSourceSwitch;

    /**
     * Variable to store object of IPlayingPresenter
     */
    private ISourceSelectionPresenter mSourceSelectionPresenter;

    /**
     * Integer value to store widget width.
     */
    private int mWidth;

    /**
     * Integer value to store widget height.
     */
    private int mHeight;

    /**
     * Variable to store list of source with it's information.
     */
    private final ArrayList<SourceItems> mSourceItems = new ArrayList<>();

    /**
     * Variable to store highlight color
     */
    private int mHighlightColor;

    /**
     * Variable to store enabled text color.
     */
    private int mEnabledTextColor;

    /**
     * Variable to store disabled text color.
     */
    private int mDisabledTextColor;

    /**
     * Variable to store the emergency call status.
     */
    private int mEmergencyCallStatus;

    /**
     * Variable to store screen resolution for 7 screen.
     */
    private boolean mScreenDensitySeven = false;

    /**
     * Variable to store screen resolution for 10.25 screen.
     */
    private boolean mScreenDensityTptf = false;

    /**
     * Variable to store screen resolution for 8.4 screen.
     */
    private boolean mScreenDensityEpf = false;

    /**
     * Variable to store screen resolution for 10.1 screen.
     */
    private boolean mScreenDensityTpo = false;

    /**
     * Variable to store screen resolution for 10.1 P screen.
     */
    private boolean mScreenDensityTpop = false;


    static class SourceListViewHolder extends RecyclerView.ViewHolder {

        /**
         * Text view
         */
        private TextView mSourceName;
        /**
         * Variable to store the divider view
         */
        private View mDivider;

        /**
         * Variable to store the widget background.
         */
        private View mWidgetBackground;

        /**
         * @brief Constructor for SourceListViewHolder.
         * @param view : ViewHolder view.
         */
        SourceListViewHolder(View view) {
            super(view);
            mSourceName = view.findViewById(R.id.tv_source_name);
            mDivider = view.findViewById(R.id.divider);
            mWidgetBackground = view.findViewById(R.id.widget_item_selection_container);
            if (mWidgetBackground == null) {
                mWidgetBackground = view;
            }
        }
    }

    /**
     * @brief Widget nowplay fragment constructor.
     * @param context : Context
     * @param sourceList : Source list
     * @param widgetSourceSwitch : Widget source switch
     * @param sourceSelectionPresenter : Instance of Source Selection Presenter.
     */
    public WidgetSourceListAdapter(Context context, List<Integer> sourceList, int emergencyCallStatus,
                                   IWidgetSourceSwitch widgetSourceSwitch,
                                   ISourceSelectionPresenter sourceSelectionPresenter,
                                   int widgetWidth, int widgetHeight) {
        convertSourceListToSourceItems(sourceList);
        mContext = context;
        mWidgetSourceSwitch = widgetSourceSwitch;
        mSourceSelectionPresenter = sourceSelectionPresenter;
        mEmergencyCallStatus = emergencyCallStatus;
        mScreenDensitySeven = MediaUtils.isSeven(mContext);
        mScreenDensityTptf = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpo = MediaUtils.isTenPointOneL(mContext);
        mScreenDensityTpop = MediaUtils.isTenPointOneP(mContext);
        mEnabledTextColor = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_widget_bt_fg_text_color_1);
        mDisabledTextColor = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_widget_bt_disabled_fg_text_color_1);
        mHighlightColor = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_widget_bt_selected_fg_text_color_1);
        mWidth = widgetWidth;
        mHeight = widgetHeight;
    }

    /**
     * @brief Called when a new source list item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return SourceListViewHolder : Returns a new SourceListViewHolder.
     */
    @Override
    public SourceListViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View itemView;
        if (mScreenDensityTptf && (mWidth > MediaConstants.WIDGET_ONE_THIRD_WIDTH_MIN
                && mWidth < MediaConstants.WIDGET_ONE_THIRD_WIDTH_MAX)) {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.custom_source_list_row_one_third, parent, false);
        } else if (mScreenDensityTpop && mWidth == MediaConstants.WIDGET_HALF) {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.custom_source_list_row_half, parent, false);
        } else if (mScreenDensityTpo && mHeight < MediaConstants.WIDGET_SMALL) {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.custom_source_list_row_small, parent, false);
        } else {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.custom_source_list_row, parent, false);
        }
        return new SourceListViewHolder(itemView);
    }

    /**
     * @brief Called to display the data in the source list item.
     * @param holder : Instance of the source for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(SourceListViewHolder holder, int position) {
        int sourceType = mSourceItems.get(position).getSourceType();
        holder.mSourceName.setText(getSourceName(sourceType, false));
        boolean shouldEnableDefaultSound;
        int sourceTypeinView = mSourceItems.get(position).getSourceType();
        if (mCurrentSource == sourceTypeinView) {
            holder.mSourceName.setTextColor(mHighlightColor);
            holder.mWidgetBackground.setSelected(true);
            if (mSourceItems.get(position).isIsEnabled()) {
                shouldEnableDefaultSound = MediaConstants.CONST_TRUE;
            } else {
                shouldEnableDefaultSound = MediaConstants.CONST_FALSE;
            }
        } else {
            if (mSourceItems.get(position).isIsEnabled()) {
                holder.mSourceName.setTextColor(mEnabledTextColor);
                if (mScreenDensityEpf || mScreenDensityTpo) {
                    holder.mWidgetBackground.setSelected(false);
                }
                holder.mWidgetBackground.setEnabled(true);
                shouldEnableDefaultSound = MediaConstants.CONST_TRUE;
            } else {
                holder.mSourceName.setTextColor(mDisabledTextColor);
                if (mScreenDensityEpf || mScreenDensityTpo) {
                    holder.mWidgetBackground.setSelected(false);
                    holder.mWidgetBackground.setEnabled(false);
                } else {
                    holder.mWidgetBackground.setEnabled(true);
                }
                shouldEnableDefaultSound = MediaConstants.CONST_FALSE;
            }
        }
        if (mEmergencyCallStatus == Constants.EPhoneCallStatus.STARTED
                && sourceTypeinView == Constants.SourceType.BTA) {
            holder.mSourceName.setTextColor(mDisabledTextColor);
            if (mScreenDensityEpf || mScreenDensityTpo) {
                holder.mWidgetBackground.setSelected(false);
                holder.mWidgetBackground.setEnabled(false);
            }
        }

        configureBtnTone(holder, position, shouldEnableDefaultSound);
        holder.mSourceName.setOnClickListener(view -> {
            int selectedButtonId = view.getId();
            int selectedSource = Constants.SourceType.NONE;
            switch (selectedButtonId) {
                case Constants.SourceType.RADIO_FM:
                    selectedSource = Constants.SourceType.RADIO_FM;
                    break;
                case Constants.SourceType.RADIO_AM:
                    selectedSource = Constants.SourceType.RADIO_AM;
                    break;
                case Constants.SourceType.USB1:
                    selectedSource = Constants.SourceType.USB1;
                    break;
                case Constants.SourceType.USB2:
                    selectedSource = Constants.SourceType.USB2;
                    break;
                case Constants.SourceType.BTA:
                    selectedSource = Constants.SourceType.BTA;
                    break;
                case Constants.SourceType.AUX:
                    selectedSource = Constants.SourceType.AUX;
                    break;
                case Constants.SourceType.SIRIUS_XM:
                    selectedSource = Constants.SourceType.SIRIUS_XM;
                    break;
                case Constants.SourceType.CP_PROJECTION:
                    selectedSource = Constants.SourceType.CP_PROJECTION;
                    break;
                case Constants.SourceType.AA_PROJECTION:
                    selectedSource = Constants.SourceType.AA_PROJECTION;
                    break;
                case Constants.SourceType.CL_PROJECTION:
                    selectedSource = Constants.SourceType.CL_PROJECTION;
                    break;
                case Constants.SourceType.ALEXA:
                    selectedSource = Constants.SourceType.ALEXA;
                    break;
                default:
                    TraceLog.log(Log.ERROR, TAG, "Click not handled");
                    break;
            }
            int connStatus = mSourceSelectionPresenter.getConnectionStatus(selectedSource);
            if ((view.getTag() != null && view.getTag().toString().equalsIgnoreCase(Constants.A2DP_ERROR_TAG))
                    || connStatus == Constants.ConnectionStatus.DISCONNECTED
                    || (selectedSource == Constants.SourceType.ALEXA
                    && !mSourceSelectionPresenter.isAlexaLinked())) {
                mSourceSelectionPresenter.playConfirmationTone(Constants
                        .ConfirmationToneTypes.CONFIRMATION_TONE_2);
            }
            mWidgetSourceSwitch.onWidgetSourceChange(sourceType);
        });
        if (holder.mDivider != null && mScreenDensityTpo && mHeight < MediaConstants.WIDGET_SMALL) {
            if (getItemCount() != MediaConstants.CONST_ONE) {
                holder.mDivider.setVisibility(View.VISIBLE);
            } else {
                holder.mDivider.setVisibility(View.INVISIBLE);
            }
        }
    }

    /**
     * @brief Method to set Current Source.
     * @param currentSource : current source
     */
    public void setCurrentSource(int currentSource) {
        mCurrentSource = currentSource;
    }

    /**
     * @brief Method to set device type USB1/IPOD1.
     * @param deviceType : device type
     */
    public void setDeviceTypeOne(int deviceType) {
        mDeviceTypeOne = deviceType;
    }

    /**
     * @brief Method to set emergency call status.
     * @param emergencyCallStatus : emergency call status
     */
    public void setEmergencyCallStatus(int emergencyCallStatus) {
        mEmergencyCallStatus = emergencyCallStatus;

    }

    /**
     * @brief Method to set device type USB2/IPOD2.
     * @param deviceType : device type
     */
    public void setDeviceTypeTwo(int deviceType) {
        mDeviceTypeTwo = deviceType;
    }

    /**
     * @brief Method to set source items
     * @param sourceItems : Array holding source types.
     */
    public void setSourceItems(List<Integer> sourceItems) {
        convertSourceListToSourceItems(sourceItems);
    }

    /**
     * @brief Function which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        return mSourceItems.size();
    }

    /**
     * @brief Method to get source name.
     * @param sourceType : source type.
     * @param isShortName : Flag to check whether short name needs to be returned.
     * @return String : source name.
     */
    private String getSourceName(int sourceType, boolean isShortName) {
        TraceLog.entryLog();
        String sourceName = MediaConstants.EMPTY_STRING;
        switch (sourceType) {
            case Constants.SourceType.USB1:
                if (MediaUtils.getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                    if (mDeviceTypeOne == Constants.DeviceType.IPOD) {
                        sourceName = getResourceString(
                                hmi.common.resources.R.string.media_ipod_textview_metadata_source_name);
                    } else {
                        sourceName = getResourceString(
                                hmi.common.resources.R.string.media_usb_textview_metadata_source_name);
                    }
                } else {
                    if (mDeviceTypeOne == Constants.DeviceType.IPOD) {
                        sourceName = getResourceString(
                                hmi.common.resources.R.string.media_ipod_textview_metadata_source_name_one);
                    } else {
                        sourceName = getResourceString(
                                hmi.common.resources.R.string.media_usb_textview_metadata_source_name_one);
                    }
                }
                break;
            case Constants.SourceType.USB2:
                if (mDeviceTypeTwo == Constants.DeviceType.IPOD) {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.media_ipod_textview_metadata_source_name_two);
                } else {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.media_usb_textview_metadata_source_name_two);
                }
                break;
            case Constants.SourceType.BTA:
                if (!isShortName) {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.media_bt_textview_src_one);
                } else {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.media_bt_textview_src_one_short_name);
                }
                break;
            case Constants.SourceType.AUX:
                if (!isShortName) {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.media_aux_textview_src);
                } else {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.media_aux_textview_src_short_name);
                }
                break;
            case Constants.SourceType.RADIO_AM:
                if (!isShortName) {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.radio_amfm_textview_src_am);
                } else {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.radio_amfm_textview_src_am_short_name);
                }
                break;
            case Constants.SourceType.RADIO_FM:
                if (!isShortName) {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.radio_amfm_textview_src_fm);
                } else {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.radio_amfm_textview_src_fm_short_name);
                }
                break;
            case Constants.SourceType.SIRIUS_XM:
                if (!isShortName) {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.media_src_siriusxm_textview);
                } else {
                    sourceName = getResourceString(
                            hmi.common.resources.R.string.radio_sxm_textview_src_short_name);
                }
                break;
            case Constants.SourceType.DAB:
                if (!isShortName) {
                    sourceName = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.radio_dab_textview_src);
                } else {
                    sourceName = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.radio_dab_textview_src_short_name);
                }
                break;
            case Constants.SourceType.CP_PROJECTION:
                sourceName = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_projection_button_carplay);
                break;
            case Constants.SourceType.AA_PROJECTION:
                sourceName = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_projection_button_androidauto);
                break;
            case Constants.SourceType.CL_PROJECTION:
                sourceName = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_projection_button_carlife);
                break;
            case Constants.SourceType.ALEXA:
                sourceName = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.app_drawer_content_alexa_short_name);
                break;
            default:
                TraceLog.log(Log.WARN, TAG, "source not handled");
                break;
        }
        TraceLog.log(Log.INFO, TAG, "sourceName : " + sourceName);
        TraceLog.exitLog();
        return sourceName;
    }

    /**
     * @brief Method to get the value from ResourceManager.
     * @param  resourceId : resource id.
     * @return String : resource name.
     */
    @NonNull
    private String getResourceString(int resourceId) {
        TraceLog.entryLog();
        String text = "";
        try {
            text = MediaUtils.getStringResource(mContext, resourceId);
        } catch (NoSuchFieldError suchFieldError) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, suchFieldError);
        }
        TraceLog.exitLog();
        return text;
    }

    /**
     * @brief Method to set CONF 2 tone based on button state.
     * @param holder : Instance of the source for the corresponding list item.
     * @param position : Position of the current item in the list.
     * @param shouldEnableDefaultSound : Enabled true if device is available else false.
     */
    private void configureBtnTone(SourceListViewHolder holder, int position, boolean shouldEnableDefaultSound) {
        if (!mSourceItems.isEmpty() && Constants.SourceType.BTA == mSourceItems.get(position).getSourceType()) {
            if (mSourceSelectionPresenter != null) {
                if (mSourceSelectionPresenter.getA2dpConnectionStatus(Constants.SourceType.USB1)
                        == Constants.ConnectionStatus.CONNECTED
                        || (mSourceSelectionPresenter.getA2dpConnectionStatus(Constants.SourceType.USB2)
                        == Constants.ConnectionStatus.CONNECTED)
                        || mSourceSelectionPresenter.getEmergencyCallStatus()
                        == Constants.EPhoneCallStatus.STARTED) {
                    holder.mSourceName.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                    holder.mSourceName.setTag(Constants.A2DP_ERROR_TAG);
                } else {
                    holder.mSourceName.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
                    holder.mSourceName.setTag(null);
                }
            }
        } else {
            holder.mSourceName.setSoundEffectsEnabled(shouldEnableDefaultSound);
        }
    }

    /**
     * @brief Method to update source is enabled or not on the adapter.
     * @param sourceType : sourceType selected source.
     * @param enabled : enabled true if device is available else false.
     */
    public void enableSource(int sourceType, boolean enabled) {
        TraceLog.entryLog();
        WidgetSourceListAdapter.SourceItems sourceItem = mSourceItems.stream()
                .filter(sourceItems -> sourceType == sourceItems.getSourceType())
                .findFirst()
                .orElse(null);
        if (sourceItem != null)  {
            if (sourceType == Constants.SourceType.BTA
                || sourceType == Constants.SourceType.AA_PROJECTION
                || sourceType == Constants.SourceType.CP_PROJECTION
                || sourceType == Constants.SourceType.CL_PROJECTION) {
                enabled = Boolean.TRUE;
            } else if (mSourceSelectionPresenter.getProjectionType(sourceType)
                    != Constants.ProjectionType.NONE
                    && (sourceType == Constants.SourceType.USB1
                    || sourceType == Constants.SourceType.USB2)) {
                enabled = MediaConstants.CONST_FALSE;
            } else {
                TraceLog.log(Log.INFO, TAG, "enableSource invalid source");
            }
            sourceItem.setIsEnabled(enabled);
        }
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert source list array into source items array.
     * @param sourceList : List of source types.
     */
    private void convertSourceListToSourceItems(List<Integer> sourceList) {

        if (!mSourceItems.isEmpty()) {
            mSourceItems.clear();
        }

        for (Integer source : sourceList) {
            SourceItems sourceItem = new SourceItems(source);
            mSourceItems.add(sourceItem);
        }
    }

    /**
     * @brief Class to store source state information.
     */
    private static class SourceItems {

        /**
         * Variable to store source type.
         */
        private final int mSourceType;

        /**
         * Variable to store source status enabled or disabled.
         */
        private boolean mIsEnabled = Boolean.TRUE;

        /**
         * Constructor to init sourceItem class.
         * @param sourceType : source type.
         */
        SourceItems(@Constants.SourceType int sourceType) {
            TraceLog.entryLog();
            mSourceType = sourceType;
            if (mSourceType == Constants.SourceType.BTA) {
                mIsEnabled = Boolean.TRUE;
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to get the source type.
         * @return int : source type.
         */
        int getSourceType() {
            return mSourceType;
        }

        /**
         * @brief Method to get status of source if its enabled or disabled.
         * @return boolean : true if source is active else false.
         */
        boolean isIsEnabled() {
            return mIsEnabled;
        }

        /**
         * @brief Method to change status of source to enabled or disabled.
         * @param mIsEnabled : true if source is enabled.
         */
        void setIsEnabled(boolean mIsEnabled) {
            this.mIsEnabled = mIsEnabled;
        }

        /**
         * @brief Method to return source item parameters as string.
         * @return String : source item parameters.
         */
        @Override
        public String toString() {
            return "SourceItems{"
                    + "mSourceType=" + mSourceType
                    + ", mIsEnabled=" + mIsEnabled
                    + '}';
        }
    }
}
