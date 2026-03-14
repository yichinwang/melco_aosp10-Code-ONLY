/**
 * @file      DndSettingsListAdapter.java
 * @brief     Adapter class used to show DND settings for a particular device.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.content.Context;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DriverDistractionLockPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDndListItemClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief class used to show DND settings for a particular device.
 */
public class DndSettingsListAdapter
        extends RecyclerView.Adapter<DndSettingsListAdapter.DndSettingsListHolder> {

    /**
     * Static variable used for handling the dnd settings list item clicks.
     */
    private static IDndListItemClickListener sDndListItemClickListener;

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Store a member variable for dnd setting list
     */
    private List<ListData> mDndSettingsList = new ArrayList<>();

    /**
     * Store a member variable for selected device information
     */
    private DeviceData mDeviceData;

    /**
     * Store a member variable for Context
     */
    private Context mContext;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Store a member variable for enable alpha value
     */
    private Float mAlphaValue;

    /**
     * Store a member variable for disable alpha value
     */
    private Float mAlphaValueDisabled;

    /**
     * Store a member variable for judgementState
     */
    private int mJudgementState;

    /**
     * Singleton instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Singleton instance of IDriverDistractionPresenter.
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * Variable to denote scroll event occurs.
     */
    private boolean mScrollStatus = false;

    /**
     * Variable to denote browse enter event.
     */
    private boolean mBrowseEnter = false;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * @brief Used for background processing for notifyItemChanged.
     */
    public class NotifyRunnable implements Runnable {

        /**
         * Variable to hold list position.
         */
        private int mPosition;

        /**
         * @brief Constructor for the NotifyRunnable.
         * @param position : Selected position.
         */
        public NotifyRunnable(int position) {
            this.mPosition = position;
        }

        /**
         * @brief Used for refreshing the data set.
         */
        @Override
        public void run() {
            DndSettingsListAdapter.this.notifyItemChanged(mPosition);
        }
    }

    /**
     * Instance of Handler.
     */
    private Handler mDataHandler = new Handler();


    /**
     * @brief Used for background processing for notifyItemChanged.
     */
    public class NotifyDataSetRunnable implements Runnable {

        public NotifyDataSetRunnable() {
        }

        /**
         * @brief Used for refreshing the data set.
         */
        @Override
        public void run() {
            DndSettingsListAdapter.this.notifyDataSetChanged();
        }
    }


    /**
     * @brief Constructor of DndSettingsListAdapter class.
     * @param deviceData : Device data of a particular device.
     * @param listener : IDndListItemClickListener instance.
     * @param dndList : DND settings list item data.
     */
    public DndSettingsListAdapter(DeviceData deviceData, IDndListItemClickListener listener,
                                  List<ListData> dndList) {
        TraceLog.entryLog();
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        if (dndList != null) {
            mDndSettingsList = new ArrayList<>(dndList);
        } else {
            mDndSettingsList.clear();
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDNDSettingsList is null");
        }

        mDeviceData = deviceData;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        sDndListItemClickListener = listener;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new device list item need to be created
     * @param parent : Parent view group
     * @param viewType : view type of the new list
     * @return DndSettingsListHolder : Initialize the DndSettingsListHolder
     */
    @Override
    public DndSettingsListHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        TraceLog.entryLog();

        View view;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MyRecyclerViewAdapter size "
                + mDndSettingsList.size());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MyRecyclerViewAdapter iListType "
                + viewType);
        if (getmDndSettingsList() != null) {
            mLogUtility.info(PhoneHmiLogIds
                            .DND_SETTINGS_LIST_ADAPTER_ON_CREATE_VIEW_HOLDER_LIST_TYPE_AND_RECYCLER_VIEW_SIZE,
                    new Integer[]{getmDndSettingsList().size(), viewType});
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                            .DND_SETTINGS_LIST_ADAPTER_ON_CREATE_VIEW_HOLDER_DND_SETTING_LIST_NULL_AND_VIEW_TYPE,
                    viewType);
        }
        mContext = parent.getContext();
        switch (viewType) {
            case PhoneHmiConstants.ITEM_WITH_ONE_CHECKBOX:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .dnd_list_item_with_one_switch, parent, false);
                break;

            case PhoneHmiConstants.ITEM_WITH_TWO_CHECKBOX:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .dnd_list_item_with_two_radio_button, parent, false);
                break;

            case PhoneHmiConstants.ITEM_WITH_ARROW:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .dnd_list_item_with_arrow_button, parent, false);
                break;

            default:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .settings_dnd_list_item, parent, false);
                break;
        }

        TraceLog.exitLog();
        return new DndSettingsListHolder(view);
    }

    /**
     * @brief Function for get device setting type
     * @param position : position of list item
     * @return type : Returns type.
     */
    @Override
    public int getItemViewType(int position) {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_GET_ITEM_VIEW_TYPE_ENTRY);
        TraceLog.entryLog();
        int type = PhoneHmiConstants.DEVICE_CONST_ZERO;
        if (mDndSettingsList != null) {
            if (position > PhoneHmiConstants.INVALID_POSITION && mDndSettingsList.size() > position) {
                if (mDndSettingsList.get(position).getListItemType()
                        != PhoneHmiConstants.DEVICE_CONST_MINUS_ONE) {
                    type = mDndSettingsList.get(position).getListItemType();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDndSettingsList.get(position)"
                            + ".getListItemType() : -1");
                    mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_GET_ITEM_VIEW_TYPE_GET_POSITION);

                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position : " + position);
                mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_GET_ITEM_VIEW_TYPE_POSITION,
                        position);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDndSettingsList is null");
            mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_GET_ITEM_VIEW_TYPE_DND_SETTINGS_LIST_ISNULL,
                    "DndSettingsListAdapter getItemViewType mDndSettingsList is null");
        }
        TraceLog.exitLog();
        return type;
    }

    /**
     * @brief Called to display the data in the dnd settings list item
     * @param holder : Instance of the DndSettingsListHolder for the corresponding list item
     * @param position : position of the current list item
     */
    @Override
    public void onBindViewHolder(DndSettingsListHolder holder,
                                 int position) {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_ON_BIND_VIEW_HOLDER_ENTRY);
        TraceLog.entryLog();
        if (holder != null && position > PhoneHmiConstants.INVALID_POSITION
                && mDndSettingsList.size() > position) {
            ListData dndData = mDndSettingsList.get(position);
            if (dndData != null) {
                String settingsName = dndData.getListItemName();
                holder.mTxtDndSettingsName.setText(settingsName);
                // Checking selected item for highlighting
                holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);
                updateScreenFromDeviceData(dndData, holder);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDNDSettingsList is null!");
                mLogUtility.warn(PhoneHmiLogIds
                        .DND_SETTINGS_LIST_ADAPTER_ON_BIND_VIEW_HOLDER_DND_SETTING_LIST_IS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method which returns the total list item count
     * @return int : total list count
     */
    @Override
    public int getItemCount() {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_GET_ITEM_COUNT_ENTRY);
        return mDndSettingsList.size();
    }


    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_NOTIFY_DATA_CHANGES_ENTRY);
        NotifyDataSetRunnable updateListThread = new NotifyDataSetRunnable();
        mDataHandler.post(updateListThread);
    }

    /**
     * @brief Method used to update the list item based on the deviceData properties.
     * @param dndData : ListData of the current list item
     * @param holder : Instance of the DndSettingsListHolder for the corresponding list item
     */
    private void updateScreenFromDeviceData(@NonNull ListData dndData,
                                            DndSettingsListHolder holder) {
        TraceLog.entryLog();
        mAlphaValue = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_dnd_mode_enable_alpha_value);
        mAlphaValueDisabled = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_dnd_mode_disable_alpha_value);
        boolean profileConnectionStatus = checkProfileStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profileConnectionStatus : "
                + profileConnectionStatus);
        mLogUtility.info(PhoneHmiLogIds
                .DND_SETTINGS_LIST_ADAPTER_UPDATE_SCREEN_FROM_DEVICE_DATA_PROFILE_CONNECTION_STATUS,
                profileConnectionStatus);

        if (mDeviceData != null) {
            boolean profileSupportingStatus = getProfileSupportingStatus();
            switch (dndData.getListItemIndex()) {
                case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_DND_MODE:
                    setDndModeProperty(holder, profileConnectionStatus, dndData);
                    break;

                case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_AUTO_TEXT_REPLY:
                    setAutoTextReplyProperty(holder, profileConnectionStatus,
                            profileSupportingStatus, dndData);
                    break;

                case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_AUTO_REPLY_MESSAGE:
                    setAutoReplyMessageType(
                            mDeviceData.getAutoReplyMsgOption(), holder,
                            profileConnectionStatus, profileSupportingStatus, dndData);
                    break;

                case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_CUSTOM_AUTO_REPLY_MESSAGE:
                    setCustomAutoReplyMessageProperty(
                            mDeviceData.getAutoReplyMsgOption(), holder,
                            profileConnectionStatus, profileSupportingStatus, dndData);
                    break;

                default:
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "unhandled index");
                    mLogUtility.warn(PhoneHmiLogIds
                            .DND_SETTINGS_LIST_ADAPTER_UPDATE_SCREEN_FROM_DEVICE_DATA_UNHANDLED_INDEX);
                    break;
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null!");
            mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_UPDATE_SCREEN_FROM_DEVICE_DATA_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check the profile connection status.
     * @return boolean : returns true if profile status is connected otherwise false
     */
    private boolean checkProfileStatus() {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_CHECK_PROFILE_STATUS_ENTRY);
        TraceLog.entryLog();
        boolean enableStatus = false;
        if (mDeviceData != null) {
            HashMap<Integer, Integer> profileMap = mDeviceData.getProfileMap();
            Integer profileStatus = profileMap.get(PhoneHmiConstants.KEY_HFP_PROFILE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profileStatus : " + profileStatus);
            mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_CHECK_PROFILE_STATUS_PROFILE_STAUS,
                    profileStatus);
            if (profileStatus.equals(PhoneHmiConstants.FUNCTION_ACTIVE)) {
                enableStatus = true;
            } else {
                // Do Nothing
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null!");
            mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_CHECK_PROFILE_STATUS_M_DEVICE_DATA_IS_NULL);
        }

        TraceLog.exitLog();
        return enableStatus;
    }

    /**
     * @brief Method to get the supporting profile status of profile type MAP.
     * @return boolean : returns true if profile support MAP otherwise false
     */
    private boolean getProfileSupportingStatus() {
        TraceLog.entryLog();
        List<Integer> supportingProfilesList = mDeviceData.getSupportingProfiles();
        boolean status = false;
        if (supportingProfilesList != null && !supportingProfilesList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "List of supporting profile :"
                    + supportingProfilesList.toString());
            for (Integer state : supportingProfilesList) {
                if (state.equals(PhoneHmiConstants.KEY_MAP_PROFILE)) {
                    status = true;
                    break;
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "supportingProfilesList is null "
                    + " or empty");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status :" + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to update the DND mode list item.
     * @param holder : Instance of the DndSettingsListHolder for the corresponding list item.
     * @param profileStatus : Contains the profile connection status.
     */
    private void setDndModeProperty(DndSettingsListHolder holder, boolean profileStatus, @NonNull ListData dndData) {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_SET_DND_MODE_PROPERTY_ENTRY);
        TraceLog.entryLog();

        if (mDeviceData != null) {
            Float alphaValue = mAlphaValueDisabled;
            boolean isDndEnabled = false;
            if (profileStatus) {
                alphaValue = mAlphaValue;
                isDndEnabled = true;
            }
            holder.mChkDndSettings.setClickable(profileStatus);
            holder.mChkDndSettings.setAlpha(alphaValue);
            holder.mChkDndSettings.setSoundEffectsEnabled(profileStatus);
            holder.mChkDndSettings.setFocusable(profileStatus);
            holder.mListItem.setSoundEffectsEnabled(profileStatus);
            holder.mTxtDndSettingsName.setAlpha(alphaValue);
            dndData.setItemEnabled(isDndEnabled);
            if (alphaValue.equals(mAlphaValueDisabled)) {
                holder.mListItem.setSelected(false);
                holder.mListItem.setEnabled(true);
                holder.mListItem.setClickable(false);
                holder.mListItem.setPressed(false);
            } else if (holder.mRadioBtnAutoReplyBoth == null && holder.mRadioBtnAutoMessageCustom == null) {
                holder.mListItem.setClickable(true);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "alphaValue" + alphaValue);
            }
            boolean dndStatus = mDeviceData.getDndStatus();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "dndStatus : " + dndStatus);
            holder.mChkDndSettings.setChecked(dndStatus);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the Auto reply text reply list item.
     * @param holder : Instance of the DndSettingsListHolder for the corresponding list item
     * @param profileStatus : Contains the profile connection status.
     * @param profileSupportingStatus : Contains the supporting profile status of profile type MAP.
     */
    private void setAutoTextReplyProperty(DndSettingsListHolder holder, boolean profileStatus,
                                          boolean profileSupportingStatus, @NonNull ListData dndData) {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_SET_AUTO_TEXT_REPLY_PROPERTY_ENTRY);
        TraceLog.entryLog();
        if (mDeviceData != null) {
            boolean dndStatus = mDeviceData.getDndStatus();
            boolean autoTextReply = mDeviceData.getAutoReplyStatus();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "autoTextReply : " + autoTextReply
                            + " profileStatus : " + profileStatus + " dndStatus : " + dndStatus);
            Float alphaValue = mAlphaValueDisabled;
            boolean isAutoTextEnabled = false;
            holder.mChkDndSettings.setClickable(false);
            holder.mChkDndSettings.setEnabled(true);
            holder.mChkDndSettings.setChecked(mDeviceData.getAutoReplyStatus());
            if (profileStatus && dndStatus) {
                alphaValue = mAlphaValue;
                if (getProfileSupportingStatus()) {
                    isAutoTextEnabled = true;
                    if (!profileSupportingStatus) {
                        holder.mListItem.setClickable(true);
                    } else {
                        holder.mChkDndSettings.setClickable(true);
                    }
                } else {
                    alphaValue = mAlphaValueDisabled;
                }
            } else {
                // Do Nothing
            }
            if (alphaValue.equals(mAlphaValueDisabled)) {
                holder.mListItem.setSelected(false);
                holder.mListItem.setEnabled(true);
                boolean clickable = (profileStatus && dndStatus && !profileSupportingStatus);
                holder.mListItem.setClickable(clickable);
                holder.mListItem.setPressed(false);
            } else if (holder.mRadioBtnAutoReplyBoth == null
                    && holder.mRadioBtnAutoMessageCustom == null) {
                holder.mListItem.setClickable(true);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "alphavalue:" + alphaValue);
            }
            holder.mTxtDndSettingsName.setAlpha(alphaValue);
            holder.mChkDndSettings.setAlpha(alphaValue);
            holder.mListItem.setSoundEffectsEnabled(isAutoTextEnabled);
            holder.mChkDndSettings.setSoundEffectsEnabled(isAutoTextEnabled);
            holder.mChkDndSettings.setFocusable(isAutoTextEnabled);
            dndData.setItemEnabled(isAutoTextEnabled);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the auto reply type list item.
     * @param autoReplyOption : Contains the auto reply option status
     * @param holder : Instance of the DndSettingsListHolder for
     * @param profileStatus : Contains the profile connection status.
     * @param profileSupportingStatus : Contains the supporting profile status of profile type MAP.
     */
    private void setAutoReplyType(int autoReplyOption, DndSettingsListHolder holder,
                                  boolean profileStatus, boolean profileSupportingStatus, @NonNull ListData dndData) {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_SET_AUTO_REPLY_TYPE_ENTRY);
        TraceLog.entryLog();
        boolean dndStatus = false;
        boolean isAutoReplyType = false;
        if (mDeviceData != null) {
            dndStatus = mDeviceData.getDndStatus();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null!");
            mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_SET_AUTO_REPLY_TYPE_DEVICE_DATA_IS_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "autoReplyOption : " + autoReplyOption
                + " profileStatus : " + profileStatus + " dndStatus : " + dndStatus);
        holder.mRadioBtnAutoReplyBoth.setClickable(false);
        holder.mRadioBtnAutoReplyBoth.setSoundEffectsEnabled(false);
        holder.mRadioBtnAutoReplyBoth.setFocusable(false);
        holder.mRadioBtnAutoReplyBoth.setAlpha(mAlphaValueDisabled);
        holder.mRadioBtnAutoReplyText.setClickable(false);
        holder.mRadioBtnAutoReplyText.setSoundEffectsEnabled(false);
        holder.mRadioBtnAutoReplyText.setFocusable(false);
        holder.mRadioBtnAutoReplyText.setAlpha(mAlphaValueDisabled);
        holder.mListItem.setSoundEffectsEnabled(true);
        if (profileStatus && dndStatus && profileSupportingStatus) {
            holder.mListItem.setClickable(true);
            holder.mTxtDndSettingsName.setAlpha(mAlphaValue);
            isAutoReplyType = true;
            switch (autoReplyOption) {
                case DeviceData.AUTO_REPLY_OPTION_BOTH:
                    holder.mRadioBtnAutoReplyBoth.setChecked(true);
                    break;

                case DeviceData.AUTO_REPLY_OPTION_TEXT:
                    holder.mRadioBtnAutoReplyText.setChecked(true);
                    break;

                case DeviceData.AUTO_REPLY_OPTION_CALL:
                    holder.mRadioBtnAutoReplyCall.setChecked(true);
                    holder.mRadioBtnAutoReplyCall.setAlpha(mAlphaValue);
                    holder.mRadioBtnAutoReplyCall.setClickable(true);
                    holder.mRadioBtnAutoReplyCall.setSoundEffectsEnabled(true);
                    break;

                default:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled index");
                    break;
            }
        } else {
            holder.mRadioBtnAutoReplyCall.setChecked(true);
            holder.mRadioBtnAutoReplyCall.setClickable(false);
            holder.mRadioBtnAutoReplyCall.setSoundEffectsEnabled(false);
            holder.mRadioBtnAutoReplyCall.setFocusable(false);
            holder.mRadioBtnAutoReplyText.setFocusable(false);
            holder.mRadioBtnAutoReplyBoth.setFocusable(false);
            holder.mRadioBtnAutoReplyCall.setAlpha(mAlphaValueDisabled);
            holder.mTxtDndSettingsName.setAlpha(mAlphaValueDisabled);
            holder.mListItem.setSoundEffectsEnabled(false);
            holder.mListItem.setSelected(false);
            holder.mListItem.setClickable(false);
            holder.mListItem.setEnabled(true);
            holder.mListItem.setPressed(false);
        }
        dndData.setItemEnabled(isAutoReplyType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the auto reply message type list item.
     * @param messageType : Contains the auto reply message type
     * @param holder : Instance of the DndSettingsListHolder for the corresponding list item
     * @param profileStatus : Contains the profile connection status.
     * @param profileSupportingStatus : Contains the supporting profile status of profile type MAP.
     */
    private void setAutoReplyMessageType(int messageType, DndSettingsListHolder holder,
                                         boolean profileStatus, boolean profileSupportingStatus,
                                         @NonNull ListData dndData) {
        TraceLog.entryLog();
        boolean dndStatus = mDeviceData.getDndStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type : " + messageType
                + " profileStatus : " + profileStatus + " dndStatus : " + dndStatus);
        boolean status = profileStatus && dndStatus;

        if (profileSupportingStatus) {
            if (messageType == DeviceData.AUTO_REPLY_DEFAULT_MESSAGE) {
                holder.mRadioBtnAutoMessageDefault.setChecked(true);
            } else if (messageType == DeviceData.AUTO_REPLY_CUSTOM_MESSAGE) {
                holder.mRadioBtnAutoMessageCustom.setChecked(true);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "messageType : " + messageType);
            }
        } else {
            status = false;
            holder.mRadioBtnAutoMessageDefault.setChecked(status);
            holder.mRadioBtnAutoMessageCustom.setChecked(status);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status : " + status);
        Float alphaValue = status ? mAlphaValue : mAlphaValueDisabled;
        holder.mTxtDndSettingsName.setAlpha(alphaValue);
        holder.mRadioBtnAutoMessageDefault.setClickable(status);
        holder.mRadioBtnAutoMessageDefault.setSoundEffectsEnabled(status);
        holder.mRadioBtnAutoMessageDefault.setAlpha(alphaValue);
        holder.mRadioBtnAutoMessageDefault.setFocusable(status);
        holder.mRadioBtnAutoMessageCustom.setAlpha(alphaValue);
        holder.mRadioBtnAutoMessageCustom.setFocusable(status);
        holder.mRadioBtnAutoMessageCustom.setClickable(status);
        holder.mRadioBtnAutoMessageCustom.setSoundEffectsEnabled(status);
        holder.mListItem.setSoundEffectsEnabled(status);
        if (alphaValue.equals(mAlphaValueDisabled)) {
            holder.mListItem.setSelected(false);
            holder.mListItem.setEnabled(true);
            holder.mListItem.setClickable(false);
            holder.mListItem.setPressed(false);
        } else if (holder.mRadioBtnAutoReplyBoth == null && holder.mRadioBtnAutoMessageCustom == null) {
            holder.mListItem.setClickable(true);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "alphavalue::" + alphaValue);
        }
        dndData.setItemEnabled(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the custom auto reply message list item.
     * @param messageType : Contains the auto reply message type
     * @param holder : Instance of the DndSettingsListHolder for the corresponding list item
     * @param profileStatus : Contains the profile connection status.
     * @param profileSupportingStatus : Contains the supporting profile status of profile type MAP.
     */
    private void setCustomAutoReplyMessageProperty(
            int messageType, DndSettingsListHolder holder,
            boolean profileStatus, boolean profileSupportingStatus, @NonNull ListData dndData) {
        TraceLog.entryLog();
        boolean dndStatus = mDeviceData.getDndStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type : " + messageType
                + " profileStatus : " + profileStatus + " dndStatus : " + dndStatus);
        boolean status = false;
        Float alphaValue = mAlphaValueDisabled;
        Boolean isCustomAutoReplyMsgEnabled = false;
        if (profileStatus && dndStatus && profileSupportingStatus) {
            status = true;
            if (mJudgementState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED) {
                alphaValue = mAlphaValue;
                isCustomAutoReplyMsgEnabled = true;
            }
        } else {
            // Do nothing
        }
        holder.mImageBtnArrow.setClickable(status);
        holder.mImageBtnArrow.setSoundEffectsEnabled(status);
        holder.mListItem.setSoundEffectsEnabled(status);
        holder.mTxtDndSettingsName.setAlpha(alphaValue);
        holder.mImageBtnArrow.setAlpha(alphaValue);
        if (alphaValue.equals(mAlphaValueDisabled)) {
            holder.mListItem.setSelected(false);
            holder.mListItem.setEnabled(true);
            holder.mListItem.setClickable(false);
            holder.mListItem.setPressed(false);
        } else if (holder.mRadioBtnAutoReplyBoth == null && holder.mRadioBtnAutoMessageCustom == null) {
            holder.mListItem.setClickable(true);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "alphavalue::-" + alphaValue);
        }
        dndData.setItemEnabled(isCustomAutoReplyMsgEnabled);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear the list item cursor ring.
     */
    public void invalidateItemView() {
        mScrollStatus = false;
        mLogUtility.info(PhoneHmiLogIds.INVALIDATE_DND_SETTINGS_LIST_INDEX,
                mSelectedItemPosition);
        notifyItemChanged(mSelectedItemPosition);
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
    }

    /**
     * @brief This method is used to update DND settings for particular device on connection change.
     * @param deviceData : Data of a particular device.
     */
    public void updateDndSettingsOnConnectionChange(@Nullable DeviceData deviceData) {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_UPDATE_DND_SETTINGS_ON_CONNECTION_CHANGE_ENTRY);
        TraceLog.entryLog();
        if (deviceData != null && mDndSettingsList != null) {
            mDeviceData = deviceData;
            for (int i = PhoneHmiConstants.START_POSITION; i < mDndSettingsList.size(); i++) {
                ListData dndData = mDndSettingsList.get(i);
                if (dndData == null) {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceSettingsData is null!");
                    mLogUtility.info(PhoneHmiLogIds
                                    .DND_SETTINGS_LIST_ADAPTER_UPDATE_DND_SETTINGS_ON_CONNECTION_CHANGE_DATA_IS_NULL);
                    continue;
                }
                int dndSettingsIndex = dndData.getListItemIndex();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "dndSettingsIndex : "
                        + dndSettingsIndex);
                mLogUtility.info(PhoneHmiLogIds.PHONE_DND_SETTINGS_LIST_ADAPTER_DND_SETTINGS_INDEX,
                        dndSettingsIndex);
                if (dndSettingsIndex == PhoneHmiConstants.DndSettingsIndices.DND_INDEX_CUSTOM_AUTO_REPLY_MESSAGE) {
                    boolean dndStatus = mDeviceData.getDndStatus();
                    boolean isCustomAutoReplyMsgEnabled = false;
                    boolean profileConnectionStatus = checkProfileStatus();
                    boolean profileSupportingStatus = getProfileSupportingStatus();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profileConnectionStatus : "
                            + profileConnectionStatus + " dndStatus : " + dndStatus
                            + "profileSupportingStatus" + profileSupportingStatus);
                    mLogUtility.info(PhoneHmiLogIds.PHONE_DND_SETTINGS_LIST_ADAPTER_PROFILE_CONNECTION_STATUS,
                            profileConnectionStatus);
                    mLogUtility.info(PhoneHmiLogIds.PHONE_DND_SETTINGS_LIST_ADAPTER_PROFILE_SUPPORTING_STATUS,
                            profileSupportingStatus);
                    mLogUtility.info(PhoneHmiLogIds.PHONE_DND_SETTINGS_LIST_ADAPTER_DND_STATUS,
                            dndStatus);

                    if (profileConnectionStatus && dndStatus && profileSupportingStatus) {
                        isCustomAutoReplyMsgEnabled = true;
                    } else {
                        // Do nothing
                    }
                    dndData.setItemEnabled(isCustomAutoReplyMsgEnabled);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled index");
                }
            }
            notifyDatachanges();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDndSettingsList is null!");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method is used to update DND settings for particular device on connection change.
     * @param state : Data of a particular device.
     */
    public void updateDndSettingsOnDdStateChange(@Nullable int state) {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_UPDATE_DND_SETTINGS_ON_DD_STATE_CHANGE_ENTRY);
        TraceLog.entryLog();
        mJudgementState = state;
        if (mDndSettingsList != null) {
            for (int i = PhoneHmiConstants.START_POSITION; i < mDndSettingsList.size(); i++) {
                ListData deviceSettingsData = mDndSettingsList.get(i);
                if (deviceSettingsData == null) {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceSettingsData is null!");
                    continue;
                }
                int dndSettingsIndex = deviceSettingsData.getListItemIndex();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "dndSettingsIndex : "
                        + dndSettingsIndex);
                mLogUtility.info(PhoneHmiLogIds
                                .DND_SETTINGS_LIST_ADAPTER_UPDATE_DND_SETTINGS_ON_DD_STATE_CHANGE_INDEX,
                        dndSettingsIndex);
                if (dndSettingsIndex
                        == PhoneHmiConstants.DndSettingsIndices.DND_INDEX_CUSTOM_AUTO_REPLY_MESSAGE) {

                    NotifyRunnable updateDndSettingsThread
                            = new NotifyRunnable(i);
                    mHandler.post(updateDndSettingsThread);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled index");
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDndSettingsList is null!");
            mLogUtility.info(PhoneHmiLogIds
                    .DND_SETTINGS_LIST_ADAPTER_UPDATE_DND_SETTINGS_ON_DD_STATE_CHANGE_DND_SETTINGS_LIST_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief  Method for updating the selected list item.
     * @param  position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_UPDATE_SELECTED_LIST_ITEM_ENTRY);
        TraceLog.entryLog();
        mScrollStatus = true;
        mSelectedItemPosition = position;
        notifyDataSetChanged();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating the highlight of list item.
     */
    public void onDndSettingListClick(View view, int position, boolean browseEnter) {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_ON_DND_SETTING_LIST_CLICK_ENTRY);
        TraceLog.entryLog();
        mBrowseEnter = browseEnter;
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_ON_DND_SETTING_LIST_CLICK_BROWSE_ENTER,
                mBrowseEnter);
        if (mDndSettingsList != null) {
            if (view != null) {
                CheckBox buttonView = view.findViewById(R.id.check_box_dnd_settings);
                ListData dndData = mDndSettingsList.get(position);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position : " + position);
                if (dndData != null) {
                    switch (dndData.getListItemIndex()) {
                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_CUSTOM_AUTO_REPLY_MESSAGE:
                            onClickCustomAutoTextReplyMessage(dndData);
                            break;

                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_DND_MODE:
                            buttonView.setChecked(!buttonView.isChecked());
                            break;

                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_AUTO_TEXT_REPLY:
                            buttonView.setChecked(!buttonView.isChecked());
                            break;

                        default:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "unhandled index : "
                                    + position);
                            mLogUtility.info(PhoneHmiLogIds
                                    .DND_SETTINGS_LIST_ADAPTER_ON_DND_SETTING_LIST_CLICK_UNHANDLED_INDEX);
                            break;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "dndData is null");
                    mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_DND_SETTING_LIST_CLICK_DND_DATA_IS_NULL);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "view is null");
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDndSettingsList is null");
            mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_DND_SETTING_LIST_CLICK_DND_SETTING_LIST_IS_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the click of Custom Auto reply message item.
     * @param dndData : Contains the DND list item instance
     */
    private void onClickCustomAutoTextReplyMessage(ListData dndData) {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_ON_CLICK_CUSTOM_AUTO_TEXT_REPLY_MESSAGE_ENTRY);
        TraceLog.entryLog();
        if (dndData != null) {
            if (dndData.isItemEnabled()) {
                sDndListItemClickListener.onCustomMsgClick(dndData);
            } else {
                mDeviceDetailsPresenter.playRejectionTone();
                if (mJudgementState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
                    if (mDriverDistractionPresenter != null
                            && !mDriverDistractionPresenter.getDdPopupDisplayStatus()) {
                        DriverDistractionLockPopupHandler handler
                                = new DriverDistractionLockPopupHandler(mContext);
                        handler.showPopup(null);
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                "DriverDistraction presenter is null");
                        mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_DD_PRESENTER_NULL,
                                "DndSettingsListAdapter>>DriverDistraction presenter is null");
                    }
                } else {
                    //Do nothing.
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "dndData is null");
            mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LISTDATA_NULL,
                    "DndSettingsListAdapter>>onClickCustomAutoTextReplyMessage>>dndData is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set the Driver Distraction state.
     * @param state : Driver distraction State
     */
    public void setJudgementState(int state) {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_SET_JUDGEMENT_STATE_ENTRY);
        mJudgementState = state;
    }

    /**
     * @brief This is the view holder class for dnd setting list.
     */
    public class DndSettingsListHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener, SwitchCompat.OnCheckedChangeListener, View.OnTouchListener {

        /**
         * Text view for storing the DND setting name.
         */
        private TextView mTxtDndSettingsName;

        /**
         * Checkbox for storing the status.
         */
        private CheckBox mChkDndSettings;

        /**
         * LinearLayout for checkbox touch area.
         */
        private LinearLayout mChkDndSettingsLayout;

        /**
         * Radio button for storing the DND auto reply property.
         */
        private RadioButton mRadioBtnAutoReplyBoth;

        /**
         * Radio button for storing the DND auto reply property.
         */
        private RadioButton mRadioBtnAutoReplyText;

        /**
         * Radio button for storing the DND auto reply property.
         */
        private RadioButton mRadioBtnAutoReplyCall;

        /**
         * Radio button for storing the DND auto reply message property.
         */
        private RadioButton mRadioBtnAutoMessageCustom;

        /**
         * Radio button for storing the DND auto reply message property.
         */
        private RadioButton mRadioBtnAutoMessageDefault;

        /**
         * RelativeLayout for storing the list item.
         */
        private RelativeLayout mListItem;

        /**
         * Image button for showing the arrow.
         */
        private ImageView mImageBtnArrow;

        /**
         * @brief This is the view holder class for paired device list.
         */
        public DndSettingsListHolder(@Nullable View view) {
            super(view);
            mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_DNDSLH_ENTRY);
            TraceLog.entryLog();
            if (view != null) {
                mTxtDndSettingsName = view.findViewById(R.id.text_view_device_setting_name);
                mChkDndSettings = view.findViewById(R.id.check_box_dnd_settings);
                mChkDndSettingsLayout = view.findViewById(R.id.layout_toggle_one);
                mListItem = view.findViewById(R.id.relative_layout_dnd_list_item);
                mRadioBtnAutoReplyBoth = view.findViewById(R.id.radio_button_dnd_auto_reply_both);
                mRadioBtnAutoReplyText = view.findViewById(R.id.radio_button_dnd_auto_reply_text);
                mRadioBtnAutoReplyCall = view.findViewById(R.id.radio_button_dnd_auto_reply_call);
                mRadioBtnAutoMessageDefault = view
                        .findViewById(R.id.radio_button_dnd_message_default);
                mRadioBtnAutoMessageCustom = view
                        .findViewById(R.id.radio_button_dnd_message_custom);
                mImageBtnArrow = view
                        .findViewById(R.id.image_view_right_arrow);
                //code smell fix
                setListener();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "view is null");
                mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_SETTING_LIST_HOLDER_VIEW_IS_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to add listener .
         */
        private void setListener() {
            TraceLog.entryLog();
            if (mChkDndSettings != null) {
                mChkDndSettings.setButtonDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Selector.SELECTOR_CHECKBOX));
                mChkDndSettings.setOnCheckedChangeListener(this);
                mChkDndSettings.setOnTouchListener(this);
            }

            if (mListItem != null) {
                mListItem.setOnClickListener(this);
                mListItem.setOnTouchListener(this);
                setRootView(mListItem);
                setCommonSelector();
                if (mRadioBtnAutoReplyBoth != null || mRadioBtnAutoMessageCustom != null) {
                    mListItem.setSelected(false);
                    mListItem.setEnabled(true);
                    mListItem.setClickable(false);
                    mListItem.setPressed(false);
                }
            }
            // This is handle click event of the container layout of checkbox
            if (mChkDndSettingsLayout != null) {
                mChkDndSettingsLayout.setOnTouchListener(this);
            }


            if (mRadioBtnAutoReplyBoth != null) {
                mRadioBtnAutoReplyBoth.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DndSettingsScreen.DND_AUTO_REPLY_BOTH));
                mRadioBtnAutoReplyBoth.setCompoundDrawablesWithIntrinsicBounds(null, null, PhoneUtilities
                        .getDrawableResource(mContext, PhoneDrawableConstants.Selector.SELECTOR_FAV_CHECKBOX), null);
                mRadioBtnAutoReplyBoth.setOnClickListener(this);
                mRadioBtnAutoReplyBoth.setOnTouchListener(this);
            }


            if (mRadioBtnAutoReplyText != null) {
                mRadioBtnAutoReplyText.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DndSettingsScreen.DND_AUTO_REPLY_TEXT));
                mRadioBtnAutoReplyText.setCompoundDrawablesWithIntrinsicBounds(null, null, PhoneUtilities
                        .getDrawableResource(mContext, PhoneDrawableConstants.Selector.SELECTOR_FAV_CHECKBOX), null);
                mRadioBtnAutoReplyText.setOnClickListener(this);
                mRadioBtnAutoReplyText.setOnTouchListener(this);
            }


            if (mRadioBtnAutoReplyCall != null) {
                mRadioBtnAutoReplyCall.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DndSettingsScreen.DND_AUTO_REPLY_CALL));
                mRadioBtnAutoReplyCall.setCompoundDrawablesWithIntrinsicBounds(null, null, PhoneUtilities
                        .getDrawableResource(mContext, PhoneDrawableConstants.Selector.SELECTOR_FAV_CHECKBOX), null);
                mRadioBtnAutoReplyCall.setOnClickListener(this);
                mRadioBtnAutoReplyCall.setOnTouchListener(this);
            }


            if (mRadioBtnAutoMessageDefault != null) {
                mRadioBtnAutoMessageDefault.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DndSettingsScreen.DND_AUTO_REPLY_MESSAGE_DEFAULT));
                mRadioBtnAutoMessageDefault.setCompoundDrawablesWithIntrinsicBounds(null, null, PhoneUtilities
                        .getDrawableResource(mContext, PhoneDrawableConstants.Selector.SELECTOR_FAV_CHECKBOX), null);
                mRadioBtnAutoMessageDefault.setOnCheckedChangeListener(this);
            }


            if (mRadioBtnAutoMessageCustom != null) {
                mRadioBtnAutoMessageCustom.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DndSettingsScreen.DND_AUTO_REPLY_MESSAGE_CUSTOM));
                mRadioBtnAutoMessageCustom.setCompoundDrawablesWithIntrinsicBounds(null, null, PhoneUtilities
                        .getDrawableResource(mContext, PhoneDrawableConstants.Selector.SELECTOR_FAV_CHECKBOX), null);
                mRadioBtnAutoMessageCustom.setOnCheckedChangeListener(this);
            }


            if (mImageBtnArrow != null) {
                mImageBtnArrow.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.NavigationKey.IC_RIGHT_WHITE));
                mImageBtnArrow.setOnClickListener(this);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle DND and Auto reply option ON/OFF case.
         * @param buttonView : Variable to hold button view.
         * @param isChecked : True when option is turned ON or else false.
         */
        @Override
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
            mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CHECKED_CHANGE_ENTRY, mBrowseEnter);
            TraceLog.entryLog();
            int position = getAdapterPosition();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position : " + position);
            if (mDndSettingsList != null && position >= PhoneHmiConstants.DEFAULT_INDEX_ZERO
                    && mDndSettingsList.size() > position && buttonView != null) {
                ListData dndData = mDndSettingsList.get(position);
                if (dndData != null) {
                    switch (dndData.getListItemIndex()) {
                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_DND_MODE:
                            //CACDF-174275: to fix Browse enter key press not reflecting on screen
                            if (buttonView.isPressed() || mBrowseEnter) {
                                onClickDndMode(buttonView.getId(), dndData, isChecked);
                            } else {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DND_Checkbox_Not_Pressed");
                                mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_CHECKBOX_NOT_PRESSED);
                            }
                            break;

                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_AUTO_TEXT_REPLY:
                            if (getProfileSupportingStatus()) {
                                onClickAutoTextReply(buttonView.getId(), dndData, isChecked);
                            } else {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Profile not support MAP");
                            }
                            break;

                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_AUTO_REPLY_MESSAGE:
                            onClickAutoTextReplyMessageType(buttonView.getId(), dndData, buttonView.isPressed());
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled index : "
                                    + position);
                            break;
                    }

                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DndSettingListAdapter_onCheckedChanged DndSettingList/buttonview"
                                + " is null or invalid position " + position);
                mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_ON_CHECKED_CHANGE_INVALID_POSITION);
            }
            mBrowseEnter = false;
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle dnd settings list clicks.
         * @param view : variable to hold view
         */
        @Override
        public void onClick(View view) {
            mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_ENTRY);
            TraceLog.entryLog();
            int position = getAdapterPosition();
            if (mDndSettingsList != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position : " + position
                        + "mDndSettingsList.size() : " + mDndSettingsList.size());
                ListData dndData = null;

                //#59054-Fix : added invalid value check for position
                if (position > PhoneHmiConstants.INVALID_POSITION && mDndSettingsList.size() > position) {
                    dndData = mDndSettingsList.get(position);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid position : "
                            + position + "mDndSettingsList.size() : " + mDndSettingsList.size());
                }

                if (dndData != null) {
                    mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_ITEM_INDEX,
                            dndData.getListItemIndex());
                    switch (dndData.getListItemIndex()) {
                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_DND_MODE:
                            onClickDndListItem(view.getId(), dndData);
                            break;

                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_AUTO_TEXT_REPLY:
                            onClickCustomAutoTextReply(view.getId(), dndData);
                            break;

                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_AUTO_REPLY_MESSAGE:
                            onClickAutoTextReplyMessageType(view.getId(), dndData, view.isPressed());
                            break;

                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_CUSTOM_AUTO_REPLY_MESSAGE:
                            onClickCustomAutoTextReplyMessage(dndData);
                            break;

                        default:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "unhandled index : "
                                    + position);
                            mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_UNHANDLED_CLICK);
                            break;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "dndData is null");
                    mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_ON_CLICK_DND_DATA_IS_NULL);
                }

            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDndSettingsList is null");
                mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_ON_CLICK_DND_SETTINGS_LIST_IS_NULL);
            }

            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle the click DND mode item.
         * @param id : Contains the button view id
         * @param dndData : Contains the DND list item instance.
         */
        private void onClickDndListItem(int id, ListData dndData) {
            mLogUtility.info(PhoneHmiLogIds
                    .DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_DND_LIST_ITEM_ENTRY);
            TraceLog.entryLog();
            if (dndData != null) {
                if (!dndData.isItemEnabled() && id == R.id.relative_layout_dnd_list_item) {
                    mDeviceDetailsPresenter.playRejectionTone();
                } else {
                    int index = dndData.getListItemIndex();
                    switch (index) {
                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_DND_MODE:
                            handleDndModeWhenDdStateChanged(id, dndData);
                            break;

                        case PhoneHmiConstants.DndSettingsIndices.DND_INDEX_AUTO_TEXT_REPLY:
                            handleAutoReplayModeWhenDdStateChanged(id, dndData);
                            break;

                        default:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "default case");
                            mLogUtility.warn(PhoneHmiLogIds
                                    .DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_DND_LIST_ITEM_DEFAULT_CASE);
                            break;
                    }
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "dndData is null");
                mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LISTDATA_NULL,
                        "DndSettingsListAdapter>>onClickDndListItem>>dndData is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle auto text replay when DD state changed.
         * @param id : Resource id.
         * @param dndData : Dnd list data.
         */
        private void handleAutoReplayModeWhenDdStateChanged(int id, ListData dndData) {
            mLogUtility.info(PhoneHmiLogIds
                    .DND_SETTINGS_LIST_ADAPTER_DNDSLH_HANDLE_AR_MODE_WHEN_DD_STATE_CHANGED_ENTRY);
            TraceLog.entryLog();
            if (id == R.id.relative_layout_dnd_list_item && mChkDndSettings != null) {
                onClickAutoTextReply(id, dndData, !mChkDndSettings.isChecked());
                mChkDndSettings.setChecked(!mChkDndSettings.isChecked());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle dnd mode when DD state changed.
         * @param id : Resource id.
         * @param dndData : Dnd list data.
         */
        private void handleDndModeWhenDdStateChanged(int id, ListData dndData) {
            mLogUtility.info(PhoneHmiLogIds
                    .DND_SETTINGS_LIST_ADAPTER_DNDSLH_HANDLE_DND_MODE_WHEN_DD_STATE_CHANGED_ENTRY);
            TraceLog.entryLog();
            if (id == R.id.relative_layout_dnd_list_item && mChkDndSettings != null) {
                onClickDndMode(id, dndData, !mChkDndSettings.isChecked());
                mChkDndSettings.setChecked(!mChkDndSettings.isChecked());
            }
            TraceLog.exitLog();
        }


        /**
         * @brief Method to handle the click / drag of DND mode item.
         * @param id : Contains the button view id
         * @param dndData : Contains the DND list item instance
         * @param isChecked : Contains the true or false status based on ON / OFF condition.
         */
        private void onClickDndMode(int id, ListData dndData, boolean isChecked) {
            TraceLog.entryLog();
            if (dndData != null) {
                if (id == R.id.check_box_dnd_settings || id == R.id.relative_layout_dnd_list_item) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCustomSwitch.isChecked() : "
                            + isChecked);
                    mLogUtility.info(PhoneHmiLogIds
                            .DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_DND_MODE_IS_CHECKED, isChecked);

                    sDndListItemClickListener
                            .onDndStatusChange(mDeviceData.getDeviceId(), isChecked);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "dndData is null");
                mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LISTDATA_NULL,
                        "DndSettingsListAdapter>>onClickDndMode>>dndData is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle the click / drag of Auto text reply item.
         * @param id : Contains the button view id
         * @param dndData : Contains the DND list item instance
         * @param isChecked : Contains the true or false status based on ON / OFF condition.
         */
        private void onClickAutoTextReply(int id, ListData dndData, boolean isChecked) {
            TraceLog.entryLog();
            if (dndData != null) {
                if (id == R.id.check_box_dnd_settings) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCustomSwitch.isChecked() : "
                            + isChecked);
                    mLogUtility.info(PhoneHmiLogIds
                            .DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_AUTO_TEXT_REPLY_IS_CHECKED, isChecked);
                    sDndListItemClickListener
                            .onAutoReplyStatusChange(mDeviceData.getDeviceId(), isChecked);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "dndData is null");
                mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LISTDATA_NULL,
                        "DndSettingsListAdapter>>onClickAutoTextReply>>dndData is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle the click of Auto reply type item.
         * @param id : Contains the view id
         * @param dndData : Contains the DND list item instance
         */
        private void onClickAutoReplyType(int id, ListData dndData) {
            mLogUtility.info(PhoneHmiLogIds
                    .DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_AUTO_REPLY_TYPE_ENTRY);
            TraceLog.entryLog();
            if (dndData != null) {
                if (dndData.isItemEnabled()) {
                    if (id == R.id.radio_button_dnd_auto_reply_both
                            || id == R.id.radio_button_dnd_auto_reply_text
                            || id == R.id.radio_button_dnd_auto_reply_call) {
                        updateAutoReplyOptionChange();
                    }
                } else {
                    mDeviceDetailsPresenter.playRejectionTone();
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "dndData is null");
                mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LISTDATA_NULL,
                        "DndSettingsListAdapter>>onClickAutoReplyType>>dndData is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle the click of Auto reply message type item.
         * @param id : Contains the view id
         * @param dndData : Contains the DND list item instance
         * @param isPressed : Checks whether the button view is pressed or not
         */
        private void onClickAutoTextReplyMessageType(int id, ListData dndData, boolean isPressed) {
            TraceLog.entryLog();
            mLogUtility.info(PhoneHmiLogIds
                    .DND_LIST_ADAPTER_ON_CLICK_AUTO_REPLY_MSG_TYPE_ENTRY_IS_PRESSED, isPressed);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Auto_Text_Reply is Pressed" + isPressed);
            if (dndData != null) {
                if (dndData.isItemEnabled()) {
                    if (id == R.id.radio_button_dnd_message_default && isPressed) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Auto_Reply_Default is Pressed");
                        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_AUTO_REPLY_MSG_TYPE_PRESSED, "Default");
                        sDndListItemClickListener
                                .onAutoReplyMsgOptionChange(mDeviceData.getDeviceId(), DeviceData
                                        .AUTO_REPLY_DEFAULT_MESSAGE);
                    } else if (id == R.id.radio_button_dnd_message_custom && isPressed) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Auto_Reply_Custom is Pressed");
                        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_AUTO_REPLY_MSG_TYPE_PRESSED, "Custom");
                        sDndListItemClickListener
                                .onAutoReplyMsgOptionChange(mDeviceData.getDeviceId(), DeviceData
                                        .AUTO_REPLY_CUSTOM_MESSAGE);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Auto_Reply_Type Not Pressed");
                        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_AUTO_REPLY_MSG_TYPE_NOT_PRESSED);
                    }
                } else {
                    mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_USER_PRESSED, "status:" + isPressed);
                    if (isPressed) {
                        mDeviceDetailsPresenter.playRejectionTone();
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "user didn't press the button");
                    }
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "dndData is null");
                mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LISTDATA_NULL,
                        "DndSettingsListAdapter>>onClickAutoTextReplyMessageType>>dndData is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle the click of Custom Auto reply text item.
         * @param dndData : Contains the DND list item instance
         */
        private void onClickCustomAutoTextReply(int id, ListData  dndData) {
            mLogUtility.info(PhoneHmiLogIds
                    .DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_CUSTOM_AUTO_TEXT_REPLY_ENTRY);
            TraceLog.entryLog();
            if (dndData != null) {
                //checking whether MAP profile is supported or not.
                if (!getProfileSupportingStatus() && id == R.id.relative_layout_dnd_list_item) {
                    sDndListItemClickListener.onAutoReplyTextClick();
                } else {
                    handleAutoReplayModeWhenDdStateChanged(id, dndData);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "getProfileSupportingStatus() is true");
                }
                if (!dndData.isItemEnabled()) {
                    mDeviceDetailsPresenter.playRejectionTone();
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "dndData is null");
                mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LISTDATA_NULL,
                        "DndSettingsListAdapter>>onClickCustomAutoTextReply>>dndData is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle the click of auto reply list item.
         */
        private void updateAutoReplyOptionChange() {
            mLogUtility.info(PhoneHmiLogIds
                    .DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_CUSTOM_AUTO_REPLY_OPTN_CHANGE_ENTRY);
            TraceLog.entryLog();
            if (mRadioBtnAutoReplyBoth.isChecked()) {
                sDndListItemClickListener
                        .onAutoReplyOptionChange(mDeviceData.getDeviceId(), DeviceData
                                .AUTO_REPLY_OPTION_BOTH);
            } else if (mRadioBtnAutoReplyText.isChecked()) {
                sDndListItemClickListener
                        .onAutoReplyOptionChange(mDeviceData.getDeviceId(), DeviceData
                                .AUTO_REPLY_OPTION_TEXT);
            } else if (mRadioBtnAutoReplyCall.isChecked()) {
                sDndListItemClickListener
                        .onAutoReplyOptionChange(mDeviceData.getDeviceId(), DeviceData
                                .AUTO_REPLY_OPTION_CALL);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "autoreply not checked");
            }

            TraceLog.exitLog();
        }

        /**
         * @brief  Touch event listener for recycler adapter.
         * @param  view : which is indicate the click item view.
         * @param  event : it will tell the motion of touch.
         * @return boolean : status of receiving rest of the events.
         */
        @Override
        public boolean onTouch(View view, MotionEvent event) {
            mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_TOUCH_ENTRY);
            TraceLog.entryLog();
            if (mListItem.isSoundEffectsEnabled()) {
                setCommonSelector();
                if (mRadioBtnAutoReplyBoth != null || mRadioBtnAutoMessageCustom != null) {
                    mListItem.setSelected(false);
                    mListItem.setEnabled(true);
                    mListItem.setClickable(false);
                    mListItem.setPressed(false);
                }
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    invalidateListScrollHighlight();
                }
                // Issue fix for CACDF-62493-PU0321 issue
                int position = getAdapterPosition();
                if (mDndSettingsList != null && mListItem != null) {
                    if (position != PhoneHmiConstants.INVALID_POSITION && position < mDndSettingsList.size()) {
                        ListData dndData = mDndSettingsList.get(position);
                        if (dndData != null && !dndData.isItemEnabled()) {
                            onClick(mListItem);
                        }
                    }
                }
                mScrollStatus = false;
            } else {
                mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_ON_TOUCH_SOUND_EFFECTS_NOT_ENABLEDL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "isSoundEffectsEnabled not enabled");
            }
            TraceLog.entryLog();
            return false;
        }

        /**
         * @brief Method used to invalidate the list scroll highlight.
         */
        private void invalidateListScrollHighlight() {
            mLogUtility.info(PhoneHmiLogIds
                    .DND_SETTINGS_LIST_ADAPTER_DNDSLH_INVALIDATE_LIST_SCROLL_HIGHTLIGHT_ENTRY);
            TraceLog.entryLog();
            NotifyRunnable invalidateListThread
                    = new NotifyRunnable(mSelectedItemPosition);
            mHandler.post(invalidateListThread);
            if (sDndListItemClickListener != null) {
                sDndListItemClickListener.onTouch(PhoneHmiConstants.INVALID_POSITION);
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .DND_SETTINGS_LIST_ADAPTER_INVALIDATE_LIST_SCROLL_HILIGHT_DND_LIST_ITEM_CLICK_LISTNER_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sDndListItemClickListener is null");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to get the dnd settings list.
     * @return List : returns the dnd settings list.
     */
    public List<ListData> getmDndSettingsList() {
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_ADAPTER_GET_DND_SETTINGS_LIST_ENTRY);
        List<ListData> dndSettingsList;
        if (mDndSettingsList == null) {
            dndSettingsList = new ArrayList<>();
        } else {
            dndSettingsList = new ArrayList<>(mDndSettingsList);
        }
        return dndSettingsList;
    }
}

