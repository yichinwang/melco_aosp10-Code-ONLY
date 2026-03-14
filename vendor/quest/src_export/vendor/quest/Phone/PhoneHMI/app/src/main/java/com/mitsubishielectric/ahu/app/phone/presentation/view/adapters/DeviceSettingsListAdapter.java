/**
 * @file        DeviceSettingsListAdapter.java
 * @brief       Adapter class used to show device setting list
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.bluetooth.BluetoothProfile;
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
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.DeviceSettingsIndices;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceSettingsListItemClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief Class used to manage device setting list.
 */
public class DeviceSettingsListAdapter extends RecyclerView
        .Adapter<DeviceSettingsListAdapter.SettingsListViewHolder> {

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Store a member variable for device setting list
     */
    private List<ListData> mSettingsList = new ArrayList<>();

    /**
     * Singleton instance of IProjectionDetailsPresenter.
     */
    private IProjectionDetailsPresenter mProjectionDetailsPresenter;

    /**
     * Singleton instance of IProjectionDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Variable used for handling the device settings list item clicks.
     */
    private IDeviceSettingsListItemClickListener mDeviceSettingsListener;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of DeviceData
     */
    private DeviceData mDeviceData;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Instance of ListData
     */
    private ListData mSelectedListData = null;

    /**
     * Used for storing list item text.
     */
    private String mListItemText;

    /**
     * Variable to identify the browse enter.
     */
    private boolean mIsBrowseEnter = false;

    /**
     * Used for favorite index value.
     */
    private int mFavoriteIndex;

    /**
     * Used for display disabled text alpha value.
     */
    private Float mDisableTextAlphaValue;

    /**
     * Used for Used for display enabled text alpha value.
     */
    private Float mEnableTextAlphaValue;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Constant to denote driver distraction state.
     */
    private int mJudgementState;

    /**
     * Variable to denote scroll event occurs.
     */
    private boolean mScrollStatus = false;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;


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
            DeviceSettingsListAdapter.this.notifyDataSetChanged();
        }
    }

    /**
     * Instance of Handler.
     */
    private Handler mItemChangedHandler = new Handler();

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
            DeviceSettingsListAdapter.this.notifyItemChanged(mPosition);
        }
    }

    /**
     * @brief Constructor class
     * @param settingsDataList : Pass the Device Setting list array into the constructor.
     * @param listener : Instance of IDeviceSettingsListItemClickListener
     * @param context : Context of using class.
     * @param selectedDeviceListData : Instance of ListData
     * */
    public DeviceSettingsListAdapter(List<ListData> settingsDataList,
                                     IDeviceSettingsListItemClickListener listener,
                                     Context context, @NonNull ListData selectedDeviceListData) {
        TraceLog.entryLog();
        if (settingsDataList != null) {
            mSettingsList = new ArrayList<>(settingsDataList);
            mDeviceSettingsListener = listener;
            mContext = context;
            mScreenSize = PhoneUtilities.getScreenSize(mContext);
            mSelectedListData = selectedDeviceListData;
            mDeviceData = selectedDeviceListData.getDeviceData();
            mFavoriteIndex = selectedDeviceListData.getDeviceFavorite();
            mProjectionDetailsPresenter = ProjectionDetailsPresenter.getInstance();
            mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
            mPhoneBookPresenter = PhoneBookPresenter.getInstance();
            mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        } else {
            mSettingsList.clear();
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mSettingsList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Used for background processing for notify Phonebook download state change.
     */
    public void notifyDownLoadStateChanged() {
        notifyDataSetChanged();
    }

    /**
     * @brief Called when a new device setting list item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return ContactListViewHolder : Returns a new ContactListViewHolder.
     */
    @NonNull
    @Override
    public DeviceSettingsListAdapter.SettingsListViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View view;
        if (mContext == null) {
            mLogUtility.info(PhoneHmiLogIds.DSLA_CONTEXT_NULL);
        }
        mDisableTextAlphaValue = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.device_setting_text_disable_alpha_value);
        mEnableTextAlphaValue = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.device_setting_text_enable_alpha_value);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MyRecyclerViewAdapter  size "
                + mSettingsList.size());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MyRecyclerViewAdapter  iListType "
                + viewType);

        switch (viewType) {
            case PhoneHmiConstants.DEVICE_TYPE_ONE_TOGGLE:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .settings_list_item_with_one_button, parent, false);
                break;

            case PhoneHmiConstants.DEVICE_TYPE_TWO_TOGGLE:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .settings_list_item_with_two_button, parent, false);
                break;

            case PhoneHmiConstants.DEVICE_TYPE_ARROW:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .settings_list_item_with_arrow_button, parent, false);
                break;

            default:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .settings_list_item, parent, false);
                break;
        }
        TraceLog.exitLog();
        return new SettingsListViewHolder(view);
    }

    /**
     * @brief Function for get device setting type
     * @param position : position of list item
     * @return type : Returns type.
     */
    @Override
    public int getItemViewType(int position) {
        int type = PhoneHmiConstants.DEVICE_CONST_ZERO;
        if (mSettingsList.get(position)
                .getListItemType() != PhoneHmiConstants.DEVICE_CONST_MINUS_ONE) {
            type = mSettingsList.get(position).getListItemType();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "");
        }
        return type;
    }

    /**
     * @brief Method to display the data in the device setting list item.
     * @param holder : Instance of the SettingsListViewHolder for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull DeviceSettingsListAdapter.SettingsListViewHolder holder,
                                 int position) {
        if (position > PhoneHmiConstants.INVALID_POSITION
                && mSettingsList.size() > position) {
            ListData settingsData = mSettingsList.get(position);
            if (settingsData != null) {
                String settingsName = settingsData.getListItemName();
                holder.mTxtListText.setText(settingsName);

                // Checking selected item for highlighting
                holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);

                int listItemId = settingsData.getListItemIndex();
                mLogUtility.info(PhoneHmiLogIds.PH_DSLA_BINDVIEWHOLDER_ITEMID, settingsData.toString());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onBindViewHolder ListItemId =>"
                        + settingsData.toString());
                switch (listItemId) {
                    case DeviceSettingsIndices.DEVICE_INDEX_CONNECT_DEVICE:
                        updateConnectDisconnectDeviceSettingItem(holder,
                                mDeviceData, settingsData);
                        break;

                    case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PHONE:
                        updateEnablePhoneStatus(holder, listItemId, settingsData);
                        break;

                    case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_BLUETOOTH_AUDIO:
                        updateEnableBluetoothAudioStatus(holder, listItemId, settingsData);
                        break;

                    case DeviceSettingsIndices.DEVICE_INDEX_CHARGE_ONLY_MODE:
                        updateChargeOnlyModeStatus(holder, listItemId, settingsData);
                        break;

                    case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PROJECTION:
                        updateEnableProjectionProperty(holder, settingsData);
                        updateEnableProjectionStatus(holder, settingsData);
                        break;

                    case DeviceSettingsIndices.DEVICE_INDEX_AUTO_CONNECT:
                        holder.mSwitchListCheckOne.setAlpha(mDisableTextAlphaValue);
                        holder.mSwitchListCheckOne.setClickable(false);
                        holder.mRelativeLayoutListItem.setClickable(true);
                        holder.mTxtListText.setAlpha(mDisableTextAlphaValue);
                        holder.mSwitchListCheckOne.setChecked(false);
                        settingsData.setItemEnabled(false);
                        break;

                    case DeviceSettingsIndices.DEVICE_INDEX_MAKE_FAVORITE:
                        setFavoriteItemProperty(holder, settingsData);
                        break;

                    case DeviceSettingsIndices.DEVICE_INDEX_DOWNLOAD_DATA:
                        updateDownloadDataListItem(mDeviceData, settingsData, holder);
                        break;

                    case DeviceSettingsIndices.DEVICE_INDEX_DELETE_DEVICE:
                        holder.mTxtListText.setEnabled(true);
                        holder.mTxtListText.setAlpha(mEnableTextAlphaValue);
                        holder.mRelativeLayoutListItem.setClickable(true);
                        settingsData.setItemEnabled(true);
                        break;

                    case DeviceSettingsIndices.DEVICE_INDEX_DO_NOT_DISTURB:
                        updateDndStatus(holder, settingsData);
                        break;

                    default:
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid List item!");
                        break;
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "settingsData is null!");
            }
        }
    }

    /**
     * @brief Method which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        return mSettingsList.size();
    }

    /**
     * @brief Method used for updating device settings screen based on service status.
     * @param deviceData : Instance of DeviceData
     */
    public void refreshDeviceSettingsScreen(DeviceData deviceData) {
        TraceLog.entryLog();
        mDeviceData = deviceData;
        if (mDeviceData != null) {
            mLogUtility.info(PhoneHmiLogIds.PH_DSLA_REFRESH_DEVICE_SETTING_SCREEN_DEVICE_DATA,
                    mDeviceData.toString());
            mLogUtility.info(
                    PhoneHmiLogIds.PH_DSLA_REFRESH_DEVICE_SETTING_SCREEN_DEVICE_ENABLE_STATUS,
                    mDeviceData.getProfileEnableStatus().toString());
            // Fix for Matrix #55113 - start
            // notifyDatachanges();
            notifyDataSetChanged();
            // Fix for Matrix #55113 - end
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceData is null!");
            mLogUtility.warn(PhoneHmiLogIds.DSLA_RDSS_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the current selected favorite index details.
     * @return int : This method return the favorite index
     *              -1 for Invalid index
     *              1 for Favorite index one
     *              2 for Favorite index two
     */
    public int getFavoriteIndex() {
        TraceLog.entryLog();
        mFavoriteIndex = mSelectedListData.getTempFavoriteIndex();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mFavoriteIndex : " + mFavoriteIndex);
        TraceLog.exitLog();
        return mFavoriteIndex;
    }

    /**
     * @brief Method used to clear the list item cursor ring.
     */
    public void invalidateItemView() {
        mScrollStatus = false;
        mLogUtility.info(PhoneHmiLogIds.INVALIDATE_DEVICE_SETTINGS_LIST_INDEX,
                mSelectedItemPosition);
        notifyItemChanged(mSelectedItemPosition);
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
    }

    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        NotifyDataSetRunnable updateListThread = new NotifyDataSetRunnable();
        mHandler.post(updateListThread);
    }

    /**
     * @brief Method to handle updated enable status.
     * @param holder : list item value
     * @param listItemId : list item id
     */
    private void updateEnablePhoneStatus(@NonNull SettingsListViewHolder holder, int listItemId,
                                         @NonNull ListData listData) {
        TraceLog.entryLog();
        boolean isEnabledPhoneStatus;
        boolean isCheckedPhoneStatus = false;
        if (mDeviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceData : " + mDeviceData);
            Float alphaPhoneValue;
            boolean isHfpSupported = mDeviceDetailsPresenter.getProfileSupportingStatus(
                    mDeviceData, PhoneHmiConstants.KEY_HFP_PROFILE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isHfpSupported : " + isHfpSupported);
            mLogUtility.info(PhoneHmiLogIds.PH_DSLA_UPDATE_PHONE_ENABLE_STATUS_IS_HFP_SUPPORT,
                    isHfpSupported);
            if (mDeviceData.getChargeOnlyMode() || !isHfpSupported) {
                isCheckedPhoneStatus = false;
                isEnabledPhoneStatus = false;
                holder.mTxtListText.setAlpha(mDisableTextAlphaValue);
                alphaPhoneValue = mDisableTextAlphaValue;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "onBindViewHolder position :"
                                + listItemId + "KEY_HFP_PROFILE : " + mDeviceData
                                .getProfileEnableStatus().get(PhoneHmiConstants.KEY_HFP_PROFILE));
            } else {
                isCheckedPhoneStatus = mDeviceData.getProfileEnableStatus()
                        .get(PhoneHmiConstants.KEY_HFP_PROFILE);
                mLogUtility.info(
                        PhoneHmiLogIds.PH_DSLA_UPDATE_PHONE_ENABLE_STATUS_IS_HFP_ENABLE_STATUS,
                        isCheckedPhoneStatus);
                isEnabledPhoneStatus = true;
                holder.mTxtListText.setAlpha(mEnableTextAlphaValue);
                alphaPhoneValue = mEnableTextAlphaValue;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "onBindViewHolder position :"
                                + listItemId + "KEY_HFP_PROFILE : " + mDeviceData
                                .getProfileEnableStatus().get(PhoneHmiConstants.KEY_HFP_PROFILE));
            }
            mLogUtility.info(PhoneHmiLogIds.PH_DSLA_UPDATE_PHONE_ENABLE_STATUS_IS_CHECKED,
                    isCheckedPhoneStatus);
            listData.setItemEnabled(isEnabledPhoneStatus);
            holder.mRelativeLayoutListItem.setSoundEffectsEnabled(isEnabledPhoneStatus);
            holder.mSwitchListCheckOne.setSoundEffectsEnabled(isEnabledPhoneStatus);
            holder.mSwitchListCheckOne.setChecked(isCheckedPhoneStatus);
            holder.mSwitchListCheckOne.setEnabled(true);
            holder.mSwitchListCheckOne.setAlpha(alphaPhoneValue);
            holder.mSwitchListCheckOne.setClickable(isEnabledPhoneStatus);
            holder.mSwitchListCheckOne.setFocusable(isEnabledPhoneStatus);
            if (!isEnabledPhoneStatus) {
                holder.mRelativeLayoutListItem.setSelected(false);
                holder.mRelativeLayoutListItem.setEnabled(true);
                holder.mRelativeLayoutListItem.setPressed(false);
                holder.mRelativeLayoutListItem.setClickable(false);
                holder.mRelativeLayoutListItem.setSoundEffectsEnabled(true);
            } else  {
                holder.mRelativeLayoutListItem.setClickable(true);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle updated bluetooth audio status.
     * @param holder : list item value
     * @param listItemId : list item id
     */
    private void updateEnableBluetoothAudioStatus(@NonNull SettingsListViewHolder holder,
                                                  int listItemId, @NonNull ListData listData) {
        TraceLog.entryLog();
        boolean isEnabledBtaStatus;
        boolean isCheckedBtaStatus = false;
        if (mDeviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "BTA onBindViewHolder position :"
                    + listItemId);
            Float alphaBtaValue;
            boolean isBtaSupported = mDeviceDetailsPresenter.getProfileSupportingStatus(
                    mDeviceData, PhoneHmiConstants.KEY_A2DP_PROFILE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isBtaSupported : " + isBtaSupported);
            mLogUtility.info(PhoneHmiLogIds.PH_DSLA_UPDATE_MEDIA_ENABLE_STATUS_IS_BTA_SUPPORT,
                    isBtaSupported);
            if (mDeviceData.getChargeOnlyMode() || !isBtaSupported) {
                isCheckedBtaStatus = false;
                isEnabledBtaStatus = false;
                holder.mTxtListText.setAlpha(mDisableTextAlphaValue);
                alphaBtaValue = mDisableTextAlphaValue;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " deviceData BTA status "
                        + mDeviceData.getProfileEnableStatus().get(PhoneHmiConstants.KEY_A2DP_PROFILE));
            } else {
                isCheckedBtaStatus = mDeviceData.getProfileEnableStatus()
                        .get(PhoneHmiConstants.KEY_A2DP_PROFILE);
                mLogUtility.info(PhoneHmiLogIds.PH_DSLA_UPDATE_MEDIA_ENABLE_STATUS_IS_MEDIA_ENABLE,
                        isCheckedBtaStatus);
                isEnabledBtaStatus = true;
                holder.mTxtListText.setAlpha(mEnableTextAlphaValue);
                alphaBtaValue = mEnableTextAlphaValue;
            }
            mLogUtility.info(PhoneHmiLogIds.PH_DSLA_UPDATE_MEDIA_ENABLE_STATUS_IS_CHECKED,
                    isCheckedBtaStatus);
            listData.setItemEnabled(isEnabledBtaStatus);
            holder.mRelativeLayoutListItem.setSoundEffectsEnabled(isEnabledBtaStatus);
            holder.mSwitchListCheckOne.setSoundEffectsEnabled(isEnabledBtaStatus);
            holder.mSwitchListCheckOne.setChecked(isCheckedBtaStatus);
            holder.mSwitchListCheckOne.setEnabled(true);
            holder.mSwitchListCheckOne.setFocusable(isEnabledBtaStatus);
            holder.mSwitchListCheckOne.setAlpha(alphaBtaValue);
            holder.mSwitchListCheckOne.setClickable(isEnabledBtaStatus);
            if (!isEnabledBtaStatus) {
                holder.mRelativeLayoutListItem.setSelected(false);
                holder.mRelativeLayoutListItem.setEnabled(true);
                holder.mRelativeLayoutListItem.setPressed(false);
                holder.mRelativeLayoutListItem.setClickable(false);
                holder.mRelativeLayoutListItem.setSoundEffectsEnabled(true);
            } else  {
                holder.mRelativeLayoutListItem.setClickable(true);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle update projection list item property.
     * @param holder : Instance of the SettingsListViewHolder for the corresponding list item
     * @param listData : Instance of ListData.
     */
    private void updateEnableProjectionProperty(@NonNull SettingsListViewHolder holder,
                                                @NonNull ListData listData) {
        TraceLog.entryLog();
        String settingsName = listData.getListItemName();
        List<Integer> supportingProjectionList =
                mProjectionDetailsPresenter.getSupportingProjection(mDeviceData);
        if (supportingProjectionList.contains(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE)) {
            listData.setProjectionProfileType(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
            settingsName = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeviceSettingsScreen.DEVICE_ENABLE_ANDROID_AUTO);
        } else if (supportingProjectionList.contains(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE)) {
            listData.setProjectionProfileType(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
            settingsName = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeviceSettingsScreen.DEVICE_ENABLE_APPLE_CARPLAY);
        } else {
            listData.setProjectionProfileType(PhoneHmiConstants.KEY_PROJECTION_INVALID);
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "The carPlay and android auto "
                    + "projection not available");
        }
        listData.setListItemName(settingsName);
        holder.mTxtListText.setText(settingsName);
        mLogUtility.info(PhoneHmiLogIds.PH_DSLA_UPDATE_ENABLE_PROJECTION_PROPERTY,
                settingsName);
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "updateEnableProjectionProperty "
                + settingsName);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle update projection(Android Auto or Apple CarPlay) enable status.
     * @param holder : Instance of the SettingsListViewHolder for the corresponding list item
     * @param listData : Instance of ListData.
     */
    private void updateEnableProjectionStatus(@NonNull SettingsListViewHolder holder,
                                              @NonNull ListData listData) {
        TraceLog.entryLog();
        if (mDeviceData != null) {
            boolean isProfileSupport =
                    mDeviceDetailsPresenter.getProfileSupportingStatus(mDeviceData,
                            listData.getProjectionProfileType());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isProfileSupport : "
                    + isProfileSupport);
            mLogUtility.info(
                    PhoneHmiLogIds.PH_DSLA_UPDATE_PROJECTION_ENABLE_STATUS_IS_PROJECTION_SUPPORT,
                    isProfileSupport);
            boolean isEnabledProjectionStatus;
            boolean isCheckedProjectionStatus;
            Float alphaBtaValue;
            if (mDeviceData.getChargeOnlyMode() || !isProfileSupport) {
                isCheckedProjectionStatus = false;
                isEnabledProjectionStatus = false;
                alphaBtaValue = mDisableTextAlphaValue;
            } else {
                isCheckedProjectionStatus = mDeviceData.getProfileEnableStatus().get(
                        listData.getProjectionProfileType());
                mLogUtility.info(
                        PhoneHmiLogIds.PH_DSLA_UPDATE_PROJECTION_ENABLE_STATUS_IS_PRJ_ENABLE,
                        isCheckedProjectionStatus);
                isEnabledProjectionStatus = true;
                alphaBtaValue = mEnableTextAlphaValue;
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCheckedProjectionStatus : "
                    + isCheckedProjectionStatus + " isEnabledProjectionStatus : "
                    + isEnabledProjectionStatus);
            mLogUtility.info(PhoneHmiLogIds.PH_DSLA_UPDATE_PROJECTION_ENABLE_STATUS_IS_CHECKED,
                    isCheckedProjectionStatus);
            listData.setItemEnabled(isEnabledProjectionStatus);
            holder.mRelativeLayoutListItem.setSoundEffectsEnabled(isEnabledProjectionStatus);
            holder.mSwitchListCheckOne.setSoundEffectsEnabled(isEnabledProjectionStatus);
            holder.mSwitchListCheckOne.setChecked(isCheckedProjectionStatus);
            holder.mSwitchListCheckOne.setEnabled(true);
            holder.mSwitchListCheckOne.setAlpha(alphaBtaValue);
            holder.mTxtListText.setAlpha(alphaBtaValue);
            holder.mSwitchListCheckOne.setFocusable(isEnabledProjectionStatus);
            holder.mSwitchListCheckOne.setClickable(isEnabledProjectionStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle updated Charge only mode status.
     * @param holder : list item value
     * @param listItemId : list item id
     */
    private void updateChargeOnlyModeStatus(@NonNull SettingsListViewHolder holder,
                                            int listItemId, @NonNull ListData listData) {
        TraceLog.entryLog();
        if (mDeviceData != null) {
            boolean isCheckedChargeOnlyMode = mDeviceData.getChargeOnlyMode();
            mLogUtility.info(PhoneHmiLogIds.PH_DSLA_UPDATE_COM_STATUS, isCheckedChargeOnlyMode);
            holder.mSwitchListCheckOne.setChecked(isCheckedChargeOnlyMode);
            holder.mSwitchListCheckOne.setEnabled(true);
            listData.setItemEnabled(true);
            holder.mSwitchListCheckOne.setClickable(true);
            holder.mSwitchListCheckOne.setAlpha(mEnableTextAlphaValue);
            holder.mRelativeLayoutListItem.setClickable(true);
            holder.mTxtListText.setAlpha(mEnableTextAlphaValue);
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onBindViewHolder position :"
                    + listItemId + " mDeviceData.getChargeOnlyMode() " + mDeviceData
                    .getChargeOnlyMode());
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the favorite list item properties.
     * @param holder : list item value
     */
    private void setFavoriteItemProperty(@NonNull final SettingsListViewHolder holder, @NonNull
        final ListData listData) {
        TraceLog.entryLog();
        if (mSelectedListData != null) {
            listData.setItemEnabled(true);
            boolean isFavoriteOne = false;
            boolean isFavoriteTwo = false;
            boolean isFavoriteTwoEnable;
            Float alphaValue;
            int favoriteIndex = mSelectedListData.getTempFavoriteIndex();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favoriteIndex : " + favoriteIndex);

            switch (favoriteIndex) {
                case PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_ONE:
                    isFavoriteOne = true;
                    break;

                case PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_TWO:
                    isFavoriteTwo = true;
                    break;

                default:
                    break;
            }

            isFavoriteTwoEnable = mSelectedListData.getFavoriteTwoEnableStatus();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isFavoriteTwoEnable : "
                    + isFavoriteTwoEnable);
            if (isFavoriteTwoEnable) {
                alphaValue = mEnableTextAlphaValue;
                holder.mSwitchListFavTwo.setOnTouchListener(new
                        FavoriteTwoButtonTouchListener(isFavoriteTwoEnable, holder));

            } else {
                alphaValue = mDisableTextAlphaValue;
                holder.mSwitchListFavTwo.setOnTouchListener(new
                        FavoriteTwoButtonTouchListener(isFavoriteTwoEnable, holder));
            }
            holder.mSwitchListFavOne.setChecked(isFavoriteOne);
            holder.mSwitchListFavTwo.setChecked(isFavoriteTwo);
            holder.mSwitchListFavTwo.setClickable(isFavoriteTwoEnable);
            holder.mSwitchListFavTwo.setEnabled(true);
            holder.mSwitchListFavTwo.setSoundEffectsEnabled(isFavoriteTwoEnable);
            holder.mSwitchListFavTwo.setFocusable(true);
            holder.mSwitchListFavTwo.setAlpha(alphaValue);
            holder.mTxtFavoriteTwoText.setAlpha(alphaValue);
            holder.mSwitchListCheckTwoConstarintLayout.setClickable(isFavoriteTwoEnable);
            //CACDF-158735 : Fix for touch sound not played while tap on ‘Favorite 2’
            holder.mRelativeLayoutToggleTwo.setSoundEffectsEnabled(isFavoriteTwoEnable);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mSelectedListData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class used to handle favoriteTwoButton touch events.
     */
    class FavoriteTwoButtonTouchListener implements View.OnTouchListener {

        /**
         * Variable to denote button enable status.
         */
        private boolean mButtonEnableStatus = false;

        /**
         * Variable to denote SettingsListViewHolder object.
         */
        private SettingsListViewHolder mHolder;

        /**
         * @brief Constructor for FavoriteTwoButtonTouchListener.
         * @param buttonEnableStatus : button two enable status.
         */
        private FavoriteTwoButtonTouchListener(boolean buttonEnableStatus,
                                              @NonNull SettingsListViewHolder holder) {
            mButtonEnableStatus = buttonEnableStatus;
            mHolder = holder;
        }

        /**
         * @brief  Touch event listener for recycler adapter.
         * @param  view : which is indicate the click item view.
         * @param  event : it will tell the motion of touch.
         * @return boolean : status of receiving rest of the events.
         */
        @Override
        public boolean onTouch(View view, MotionEvent event) {

            if (mButtonEnableStatus) {
                mHolder.setCommonSelector();
                if (mHolder.mRelativeLayoutToggleTwo != null) {
                    mHolder.mRelativeLayoutListItem.setSelected(false);
                    mHolder.mRelativeLayoutListItem.setEnabled(true);
                    mHolder.mRelativeLayoutListItem.setPressed(false);
                    mHolder.mRelativeLayoutListItem.setClickable(false);
                }
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    mHolder.invalidateListScrollHighlight();
                }
            } else {
                if (mDeviceDetailsPresenter != null) {
                    mDeviceDetailsPresenter.playRejectionTone();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is "
                            + "null");
                    mLogUtility.warn(PhoneHmiLogIds.DSLA_FTBTL_OT_MDVC_DTLS_PRSNTR_NULL);
                }
            }
            return false;
        }
    }

    /**
     * @brief Method to enable or disable Dnd item in device setting screen based on HFP support.
     * @param holder : Instance of the SettingsListViewHolder for the corresponding list item
     */
    private void updateDndStatus(@NonNull SettingsListViewHolder holder, @NonNull ListData listData) {
        TraceLog.entryLog();
        if (mDeviceData != null) {
            listData.setItemEnabled(true);
            List<Integer> supportingProfilesList = mDeviceData.getSupportingProfiles();
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "supportingProfilesList "
                    + supportingProfilesList);
            boolean status = false;
            if (supportingProfilesList != null && !supportingProfilesList.isEmpty()) {
                if (supportingProfilesList.contains(PhoneHmiConstants.KEY_HFP_PROFILE)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Support HFP");
                    status = true;
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "supportingProfilesList is null");
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status :" + status);
            //if status is true,ie HFP support,then enable dnd item otherwise disable dnd in list
            holder.mRelativeLayoutListItem.setClickable(true);
            holder.mImageBtnArrow.setClickable(true);
            holder.mRelativeLayoutListItem.setSoundEffectsEnabled(true);
            holder.mImageBtnArrow.setSoundEffectsEnabled(true);
            if (status) {
                holder.mTxtListText.setAlpha(mEnableTextAlphaValue);
                holder.mImageBtnArrow.setAlpha(mEnableTextAlphaValue);
            } else {
                holder.mRelativeLayoutListItem.setSoundEffectsEnabled(false);
                holder.mImageBtnArrow.setSoundEffectsEnabled(false);
                holder.mTxtListText.setAlpha(mDisableTextAlphaValue);
                holder.mImageBtnArrow.setAlpha(mDisableTextAlphaValue);
                listData.setItemEnabled(false);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating connect/disconnect device item.
     * @param deviceData : Instance of DeviceData.
     * @param listData : Instance of ListData.
     */
    private void updateConnectDisconnectDeviceSettingItem(@NonNull SettingsListViewHolder holder,
                                                          @NonNull DeviceData deviceData,
                                                          @NonNull ListData listData) {
        TraceLog.entryLog();
        IDeviceSettingsPresenter deviceSettingsPresenter = DeviceSettingsPresenter.getInstance(mContext);
        if (deviceSettingsPresenter.checkDeviceProfileConnectionStatus(deviceData)) {
            // device is connected state, so show "Disconnect Device"
            mListItemText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                    .DeviceSettingsScreen.DEVICE_DISCONNECT_DEVICE);
            listData.setListItemName(mListItemText);
            updateSettingsListViewHolder(holder, true, mListItemText, listData);
            listData.setConnectionStatus(true);
        } else {
            // device is disconnected state, so show "Connect Device"
            if (deviceSettingsPresenter.checkDeviceProfileEnableStatus(deviceData)) {
                // Then shows "Connect Device" with enabled state
                mListItemText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .DeviceSettingsScreen.DEVICE_CONNECT_DEVICE);
                listData.setListItemName(mListItemText);
                updateSettingsListViewHolder(holder, true, mListItemText, listData);
            } else {
                // Then shows "Connect Device with disabled state
                mListItemText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .DeviceSettingsScreen.DEVICE_CONNECT_DEVICE);
                listData.setListItemName(mListItemText);
                updateSettingsListViewHolder(holder, false, mListItemText, listData);
            }
            listData.setConnectionStatus(false);
        }
        mLogUtility.info(PhoneHmiLogIds.PH_DSLA_ITEM_TEXT, mListItemText);
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "listItemText ->" + mListItemText);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update settings list view holder.
     * @param holder : Instance of settings list view holder.
     * @param isEnabled : Variable to check list view is enabled or not.
     * @param listItemText : Text of list item.
     */
    private void updateSettingsListViewHolder(@NonNull SettingsListViewHolder holder,
                                              boolean isEnabled, String listItemText,
                                              @NonNull ListData listData) {
        TraceLog.entryLog();
        holder.mTxtListText.setText(listItemText);
        holder.mRelativeLayoutListItem.setClickable(true);
        listData.setItemEnabled(isEnabled);
        holder.mRelativeLayoutListItem.setSoundEffectsEnabled(true);
        if (isEnabled) {
            holder.mTxtListText.setAlpha(mEnableTextAlphaValue);
        } else {
            holder.mTxtListText.setAlpha(mDisableTextAlphaValue);
            holder.mRelativeLayoutListItem.setSelected(false);
            holder.mRelativeLayoutListItem.setEnabled(true);
            holder.mRelativeLayoutListItem.setClickable(false);
            holder.mRelativeLayoutListItem.setPressed(false);
        }
        mLogUtility.info(PhoneHmiLogIds.PH_DSLA_UPDATE_SETTINGS_LIST_VIEW_HOLDER, isEnabled);
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "updateSettingsListViewHolder " + isEnabled);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating download data list item.
     * @param deviceData : Instance of DeviceData.
     * @param listData : Instance of ListData.
     * @param holder : List item value
     */
    private void updateDownloadDataListItem(DeviceData deviceData, ListData listData,
                                            @NonNull SettingsListViewHolder holder) {
        TraceLog.entryLog();
        if ((deviceData != null) && (listData != null)) {
            boolean isPbapSupported = mDeviceDetailsPresenter.getProfileSupportingStatus(
                    mDeviceData, PhoneHmiConstants.KEY_PBAP_PROFILE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isPbapSupported : " + isPbapSupported);
            holder.mRelativeLayoutListItem.setClickable(true);
            if (isPbapSupported && deviceData.getProfileMap() != null) {
                int hfPConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants
                        .KEY_HFP_PROFILE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "HFP connection Status"
                        + hfPConnectionStatus);
                HashMap<String, Integer> downloadStateMap = mPhoneBookPresenter.getDownloadStateMap();
                if (hfPConnectionStatus == BluetoothProfile.STATE_CONNECTED) {
                    mListItemText = getDownloadDataText(deviceData);
                    listData.setListItemName(mListItemText);
                    //CACDF-39065 - Disable download data item in list while PBAP is downloading.
                    if (deviceData.getDeviceId() != null
                            && downloadStateMap.containsKey(deviceData.getDeviceId())
                            && downloadStateMap.get(deviceData.getDeviceId()) == DeviceConstants
                            .PbapDownloadState.PH_BOOK_DOWNLOAD_START) {
                        disableDownloadData(listData, holder);
                    } else {
                        holder.mTxtListText.setText(mListItemText);
                        holder.mTxtListText.setAlpha(mEnableTextAlphaValue);
                        listData.setItemEnabled(true);
                        holder.mRelativeLayoutListItem.setSoundEffectsEnabled(true);
                    }
                } else {
                    disableDownloadData(listData, holder);
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Default case handled");

                }
            } else {
                //Disable download data item in list while PBAP profile is not supported.
                disableDownloadData(listData, holder);
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Device does not support PBAP");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Parameter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to disable download data.
     * @param listData : instance of ListData
     * @param holder : list item value
     */
    private void disableDownloadData(@NonNull ListData listData,
                                     @NonNull SettingsListViewHolder holder) {
        TraceLog.entryLog();
        mListItemText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .DeviceSettingsScreen.DEVICE_DOWNLOAD_DATA);
        listData.setListItemName(mListItemText);
        holder.mTxtListText.setText(mListItemText);
        holder.mTxtListText.setAlpha(mDisableTextAlphaValue);
        listData.setItemEnabled(false);
        holder.mRelativeLayoutListItem.setSoundEffectsEnabled(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for checking the PBAP connection status.
     * @return String : Returns the list item text based on pbap connection status.
     */
    private String getDownloadDataText(DeviceData deviceData) {
        if (deviceData != null) {
            int pbapConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants
                    .KEY_PBAP_PROFILE);
            switch (pbapConnectionStatus) {
                case BluetoothProfile.STATE_CONNECTED:
                    mListItemText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                            .DeviceSettingsScreen.DEVICE_DELETE_PHONE_DATA);
                    break;

                case BluetoothProfile.STATE_DISCONNECTED:
                default:
                    mListItemText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                            .DeviceSettingsScreen.DEVICE_DOWNLOAD_DATA);
                    break;

            }
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "listItemText ->" + mListItemText);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
        }
        return mListItemText;
    }

    /**
     * @brief Method for updating the selected list item.
     * @param  position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        TraceLog.entryLog();
        mScrollStatus = true;
        mSelectedItemPosition = position;
        notifyDataSetChanged();
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating the highlight of list item.
     * @param view : selected item view.
     */
    public void onDeviceSettingClick(View view, int position) {
        TraceLog.entryLog();
        if (view != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "UIComponent : " + view.getId());
            mIsBrowseEnter = true;
            CheckBox buttonView = view.findViewById(R.id.custom_switch_toggle_one);
            if (position != PhoneHmiConstants.INVALID_POSITION) {
                ListData listData = mSettingsList.get(position);
                if (listData != null) {
                    int index = listData.getListItemIndex();
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onDeviceSettingClick : " + index);
                    switch (index) {
                        case DeviceSettingsIndices.DEVICE_INDEX_CONNECT_DEVICE:
                        case DeviceSettingsIndices.DEVICE_INDEX_DELETE_DEVICE:
                        case DeviceSettingsIndices.DEVICE_INDEX_DOWNLOAD_DATA:
                            mDeviceSettingsListener.onDeviceSettingsItemClick(listData);
                            break;

                        case DeviceSettingsIndices.DEVICE_INDEX_DO_NOT_DISTURB:
                            handleDndClick(listData);
                            break;

                        case PhoneHmiConstants.DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PHONE:
                            buttonView.setChecked(!buttonView.isChecked());
                            break;

                        case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_BLUETOOTH_AUDIO:
                            buttonView.setChecked(!buttonView.isChecked());
                            break;

                        case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PROJECTION:
                            buttonView.setChecked(!buttonView.isChecked());
                            break;

                        case PhoneHmiConstants.DeviceSettingsIndices.DEVICE_INDEX_CHARGE_ONLY_MODE:
                            buttonView.setChecked(!buttonView.isChecked());
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                    "unhandled button click");
                            break;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "listData is null");
                    mLogUtility.warn(PhoneHmiLogIds.DSLA_ODSC_LIST_DATA_NULL);
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "view is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the click of DND item.
     * @param listData : Contains the DND list item instance
     */
    private void handleDndClick(ListData listData) {
        TraceLog.entryLog();
        if (listData != null && listData.isItemEnabled()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listData : " + listData.toString());
            mDeviceSettingsListener.onDeviceSettingsItemClick(listData);
        } else {
            mDeviceDetailsPresenter.playRejectionTone();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the Driver Distraction state.
     * @param judgementState : Driver distraction State
     */
    public void setJudgementState(int judgementState) {
        mJudgementState = judgementState;
    }

    /**
     * @brief This method is used to update DND settings for particular device on connection change.
     * @param state : Data of a particular device.
     */
    public void updateSettingsDataOnDdStateChange(int state) {
        TraceLog.entryLog();
        mJudgementState = state;
        TraceLog.exitLog();
    }

    /**
     * @brief This is the view holder class for device setting list.
     */
    public class SettingsListViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener, SwitchCompat.OnCheckedChangeListener, View.OnTouchListener {

        /**
         * Text view to set favorite one text name.
         */
        private TextView mTextViewFavoriteOne;

        /**
         * Text view for storing the device setting name.
         */
        private TextView mTxtListText;

        /**
         * Text view for storing the favorite two text name.
         */
        private TextView mTxtFavoriteTwoText;

        /**
         * Represents the checkbox in list item.
         */
        private CheckBox mSwitchListCheckOne;

        /**
         * Represents the checkbox in list item.
         */
        private CheckBox mSwitchListFavOne;

        /**
         * Represents the check button in list item.
         */
        private CheckBox mSwitchListFavTwo;

        /**
         * Represents the list item.
         */
        private RelativeLayout mRelativeLayoutListItem;

        /**
         * Represents the list item favorite one layout.
         */
        private RelativeLayout mRelativeLayoutToggleOne;

        /**
         * Represents the list item favorite two layout.
         */
        private ConstraintLayout mSwitchListCheckTwoConstarintLayout;

        /**
         * Represents the list item favorite two layout.
         */
        private RelativeLayout mRelativeLayoutToggleTwo;

        /**
         * Represents the list item checkbox layout.
         */
        private LinearLayout mSwitchListCheckOneLayout;

        /**
         * Represents the image button in list item.
         */
        private ImageView mImageBtnArrow;

        /**
         * @brief Constructor for SettingsListViewHolder
         * @param view : Represents the view.
         */
        public SettingsListViewHolder(final View view) {
            super(view);
            TraceLog.entryLog();
            if (view != null) {
                mTextViewFavoriteOne = view.findViewById(R.id.text_view_device_option_name_one);
                mTxtFavoriteTwoText = view.findViewById(R.id.text_view_device_option_name_two);
                if (mTextViewFavoriteOne != null && mTxtFavoriteTwoText != null) {
                    if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                        mTextViewFavoriteOne.setText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants
                                        .FavoriteScreen.BLUETOOTH_MAKE_FAVORITE_ONE));
                        mTxtFavoriteTwoText.setText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants
                                        .FavoriteScreen.BLUETOOTH_MAKE_FAVORITE_TWO));
                    } else {
                        mTextViewFavoriteOne.setText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants
                                        .DeviceSettingsScreen.SETTING_MAKE_FAVORITE_ONE));
                        mTxtFavoriteTwoText.setText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants
                                        .DeviceSettingsScreen.SETTING_MAKE_FAVORITE_TWO));
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "two button layout not loaded");
                }
                mSwitchListCheckOne = view.findViewById(R.id.custom_switch_toggle_one);
                mSwitchListCheckOneLayout = view.findViewById(R.id.layout_toggle_one);
                mSwitchListCheckTwoConstarintLayout = view.findViewById(R.id.constraint_layout_switch_toogle_two);
                mSwitchListFavOne = view.findViewById(R.id.custom_switch_fav_toggle_one);
                mRelativeLayoutToggleOne = view.findViewById(R.id.relative_layout_toggle_one);
                mRelativeLayoutToggleTwo = view.findViewById(R.id.relative_layout_toggle_two);
                mTxtListText = view.findViewById(R.id.text_view_device_setting_name);
                mSwitchListFavTwo = view.findViewById(R.id.custom_switch_toggle_two);
                mRelativeLayoutListItem = view.findViewById(R.id
                        .relative_layout_device_settings_list);
                mImageBtnArrow = view.findViewById(R.id.image_view_right_arrow);
                if (mImageBtnArrow != null) {
                    mImageBtnArrow.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.NavigationKey.IC_RIGHT_WHITE));
                }
                //code smell fix
                setListener();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "view is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to add listener .
         */
        private void setListener() {
            TraceLog.entryLog();
            if (mSwitchListCheckOne != null) {
                mSwitchListCheckOne.setOnCheckedChangeListener(this);
                mSwitchListCheckOne.setOnTouchListener(this);
                mSwitchListCheckOne.setButtonDrawable(PhoneUtilities
                        .getDrawableResource(mContext, PhoneDrawableConstants
                                .Selector.SELECTOR_CHECKBOX));
            }
            // This is handle click event of the relative layout of radiobutton for favorite 1
            if (mSwitchListFavOne != null && mRelativeLayoutToggleOne != null) {
                mRelativeLayoutToggleOne.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (mSwitchListFavOne != null) {
                            handleFavoriteOnChange(mSwitchListFavOne, !(mSwitchListFavOne.isChecked()));
                        }
                    }
                });
                mSwitchListFavOne.setButtonDrawable(PhoneUtilities
                        .getDrawableResource(mContext, PhoneDrawableConstants
                                .Selector.SELECTOR_FAV_CHECKBOX));
            }
            // This is handle click event of the relative layout of radiobutton for favorite 2
            if (mSwitchListFavTwo != null && mRelativeLayoutToggleTwo != null) {
                mRelativeLayoutToggleTwo.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (mSwitchListFavTwo != null) {
                            handleFavoriteOnChange(mSwitchListFavTwo, !(mSwitchListFavTwo.isChecked()));
                        }
                    }
                });
                mSwitchListFavTwo.setButtonDrawable(PhoneUtilities
                        .getDrawableResource(mContext, PhoneDrawableConstants
                                .Selector.SELECTOR_FAV_CHECKBOX));
            }

            if (mRelativeLayoutListItem != null) {
                mRelativeLayoutListItem.setOnClickListener(this);
                mRelativeLayoutListItem.setOnTouchListener(this);
                setRootView(mRelativeLayoutListItem);
                setCommonSelector();
                if (mRelativeLayoutToggleTwo != null) {
                    mRelativeLayoutListItem.setSelected(false);
                    mRelativeLayoutListItem.setEnabled(true);
                    mRelativeLayoutListItem.setClickable(false);
                    mRelativeLayoutListItem.setPressed(false);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setOnClickListener listitem!!!");
            }

            if (mImageBtnArrow != null) {
                mImageBtnArrow.setOnClickListener(this);
                mImageBtnArrow.setOnTouchListener(this);
            }
            // This is handle click event of the container layout of checkbox
            if (mSwitchListCheckOneLayout != null) {
                mSwitchListCheckOneLayout.setOnTouchListener((view1, motionEvent) -> {
                    if (mSwitchListCheckOne != null) {
                        mSwitchListCheckOne.dispatchTouchEvent(motionEvent);
                    }
                    return true;
                });
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle device setting list item taps.
         * @param view : variable to hold view
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            if (view != null) {
                int viewId = view.getId();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "UIComponent : " + viewId);
                mLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_LIST_CLICK_VIEW_ID, viewId);
                int position = getAdapterPosition();
                if (position != PhoneHmiConstants.INVALID_POSITION) {
                    ListData listData = mSettingsList.get(position);
                    if (viewId == R.id.custom_layout_switch_toogle_two) {
                        mDeviceDetailsPresenter.playRejectionTone();
                    }
                    if (listData != null) {
                        int index = listData.getListItemIndex();
                        switch (index) {
                            case DeviceSettingsIndices.DEVICE_INDEX_CONNECT_DEVICE:
                            case DeviceSettingsIndices.DEVICE_INDEX_DELETE_DEVICE:
                            case DeviceSettingsIndices.DEVICE_INDEX_DOWNLOAD_DATA:
                                if (listData.isItemEnabled()) {
                                    mDeviceSettingsListener.onDeviceSettingsItemClick(listData);
                                } else {
                                    mDeviceDetailsPresenter.playRejectionTone();
                                }
                                break;

                            case DeviceSettingsIndices.DEVICE_INDEX_DO_NOT_DISTURB:
                                handleDndClick(listData);
                                break;

                            case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PHONE:
                            case DeviceSettingsIndices.DEVICE_INDEX_AUTO_CONNECT:
                            case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_BLUETOOTH_AUDIO:
                            case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PROJECTION:
                            case DeviceSettingsIndices.DEVICE_INDEX_CHARGE_ONLY_MODE:
                                checkEnableStatus(viewId, listData);
                                break;

                            default:
                                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                        "unhandled button click");
                                mLogUtility.warn(PhoneHmiLogIds
                                        .PHONE_HMI_DEVICE_SETTING_ADAPTER_UNHANDLED_CLICK,
                                        "unhandled button click");
                                break;
                        }
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "listData is null");
                    }
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "view is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to check the enable status of the list item.
         * @param viewId : corresponding view id of the clicked view.
         * @param listData : Contains the List data of list item instance
         */
        private void checkEnableStatus(int viewId, ListData listData) {
            TraceLog.entryLog();
            if (listData != null && !listData.isItemEnabled() && viewId == R.id
                    .relative_layout_device_settings_list) {
                mDeviceDetailsPresenter.playRejectionTone();
            } else {
                if (listData != null && viewId == R.id.relative_layout_device_settings_list
                        && mJudgementState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED) {
                    int index = listData.getListItemIndex();
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "checkEnableStatus " + index);
                    switch (index) {
                        case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PHONE:
                            handleEnablePhoneWhenDdStateChanged();
                            break;

                        case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_BLUETOOTH_AUDIO:
                            handleEnableBtWhenDdStateChanged();
                            break;

                        case DeviceSettingsIndices.DEVICE_INDEX_CHARGE_ONLY_MODE:
                            handleChargeOnlyModeWhenDdStateChanged();
                            break;

                        case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PROJECTION:
                            if (mSwitchListCheckOne != null) {
                                handleEnableProjectionOnChange(!mSwitchListCheckOne.isChecked(), listData);
                            }
                            break;
                        default:
                            mLogUtility.warn(PhoneHmiLogIds.DEFAULT_CASE_HANDLED,
                                    "checkEnableStatus default case");
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "default case");
                            break;
                    }

                }
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "list item is enabled");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle charge only mode when DD state changes.
         */
        private void handleChargeOnlyModeWhenDdStateChanged() {
            TraceLog.entryLog();
            if (mSwitchListCheckOne != null) {
                mDeviceSettingsListener.onDeviceSettingsItemStatusChange(DeviceSettingsIndices
                        .DEVICE_INDEX_CHARGE_ONLY_MODE, !mSwitchListCheckOne.isChecked());
                mSwitchListCheckOne.setChecked(!mSwitchListCheckOne.isChecked());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mSwitchListCheckOne is null");
                mLogUtility.warn(PhoneHmiLogIds.DSLA_HCOMWDSC_MSWITCH_LIST_CHECK_ONE_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle enable bt when DD state changes.
         */
        private void handleEnableBtWhenDdStateChanged() {
            TraceLog.entryLog();
            if (mSwitchListCheckOne != null) {
                handleEnableBtaOnChange(!mSwitchListCheckOne.isChecked());
                mSwitchListCheckOne.setChecked(!mSwitchListCheckOne.isChecked());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mSwitchListCheckOne is null");
                mLogUtility.warn(PhoneHmiLogIds.DSLA_HEBWDSC_MSWITCH_LIST_CHECK_ONE_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle enable phone when DD state changes.
         */
        private void handleEnablePhoneWhenDdStateChanged() {
            TraceLog.entryLog();
            if (mSwitchListCheckOne != null) {
                handleEnablePhoneOnChange(!mSwitchListCheckOne.isChecked());
                mSwitchListCheckOne.setChecked(!mSwitchListCheckOne.isChecked());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mSwitchListCheckOne is null");
                mLogUtility.warn(PhoneHmiLogIds.DSLA_HEPWDSC_MSWITCH_LIST_CHECK_ONE_NULL);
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
            TraceLog.entryLog();
            int position = getAdapterPosition();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position : " + position);
            mLogUtility.info(PhoneHmiLogIds.PHONE_DSLA_ADAPTER_POSITION, position);
            if (position != PhoneHmiConstants.INVALID_POSITION) {
                ListData listData = mSettingsList.get(position);
                mLogUtility.info(PhoneHmiLogIds.PHONE_DSLA_ADAPTER_ISPRESSED_ISBROWSEENTER,
                        buttonView.isPressed() + "," + mIsBrowseEnter);
                if (listData != null && (buttonView.isPressed() || mIsBrowseEnter)) {
                    int index = listData.getListItemIndex();
                    mLogUtility.info(PhoneHmiLogIds.PHONE_DSLA_ADAPTER_LAST_ITEM_INDEX, index);
                    switch (index) {
                        case PhoneHmiConstants.DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PHONE:
                            handleEnablePhoneOnChange(isChecked);
                            break;

                        case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_BLUETOOTH_AUDIO:
                            handleEnableBtaOnChange(isChecked);
                            break;

                        case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PROJECTION:
                            handleEnableProjectionOnChange(isChecked, listData);
                            break;

                        case PhoneHmiConstants.DeviceSettingsIndices.DEVICE_INDEX_CHARGE_ONLY_MODE:
                            mDeviceSettingsListener.onDeviceSettingsItemStatusChange(
                                    PhoneHmiConstants.DeviceSettingsIndices.DEVICE_INDEX_CHARGE_ONLY_MODE,
                                    isChecked);
                            break;

                        case DeviceSettingsIndices.DEVICE_INDEX_MAKE_FAVORITE:
                            handleFavoriteOnChange(buttonView, isChecked);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                    "unhandled button click");
                            break;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "listData is null");
                    mLogUtility.warn(PhoneHmiLogIds.DSLA_OCC_LIST_DATA_NULL);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "position : -1");
            }
            mIsBrowseEnter = false;
            TraceLog.exitLog();
        }


        /**
         * @brief Method to handle the status change of enable phone item.
         * @param isChecked : Contains the status of enable phone item
         */
        private void handleEnablePhoneOnChange(boolean isChecked) {
            TraceLog.entryLog();
            if (mDeviceData != null) {
                if (!(mDeviceData.getChargeOnlyMode())
                        && mDeviceData.getProfileEnableStatus()
                        .get(PhoneHmiConstants.KEY_HFP_PROFILE) != isChecked) {
                    mDeviceSettingsListener.onProfileItemStatusChange(
                            PhoneHmiConstants.DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PHONE,
                            PhoneHmiConstants.KEY_HFP_PROFILE, isChecked);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle the status change of enable BTA item.
         * @param isChecked : Contains the status of enable phone item
         */
        private void handleEnableBtaOnChange(boolean isChecked) {
            TraceLog.entryLog();
            if (mDeviceData != null) {
                if (!(mDeviceData.getChargeOnlyMode()) && mDeviceData.getProfileEnableStatus()
                        .get(PhoneHmiConstants.KEY_A2DP_PROFILE) != isChecked) {
                    mDeviceSettingsListener.onProfileItemStatusChange(
                            PhoneHmiConstants.DeviceSettingsIndices.DEVICE_INDEX_ENABLE_BLUETOOTH_AUDIO,
                            PhoneHmiConstants.KEY_A2DP_PROFILE, isChecked);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle the status change of enable projection(AA or CP) item.
         * @param isChecked : Contains the status of enable projection(AA or CP) item
         * @param listData : Represents the ListData.
         */
        private void handleEnableProjectionOnChange(boolean isChecked, @NonNull ListData listData) {
            TraceLog.entryLog();
            if (mDeviceData != null) {
                if (!(mDeviceData.getChargeOnlyMode())
                        && mDeviceData.getProfileEnableStatus().get(
                        listData.getProjectionProfileType()) != isChecked) {
                    mDeviceSettingsListener.onProfileItemStatusChange(
                            listData.getListItemIndex(), listData.getProjectionProfileType(),
                            isChecked);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle the status change of favorite one and two items.
         * @param isChecked : Contains the status of favorite one or two
         */
        private void handleFavoriteOnChange(CompoundButton buttonView, boolean isChecked) {
            TraceLog.entryLog();
            if (buttonView != null) {
                int id = buttonView.getId();
                if (id == R.id.custom_switch_fav_toggle_one) {
                    if (isChecked && mSwitchListFavTwo.isClickable()) {
                        mSwitchListFavTwo.setChecked(false);
                    }
                    mSwitchListFavOne.setChecked(isChecked);
                } else if (id == R.id.custom_switch_toggle_two) {
                    mLogUtility.info(PhoneHmiLogIds.PHONE_DSLA_HFOC_FAVORITE_TWO_ENABLE_STATUS,
                            mSelectedListData.getFavoriteTwoEnableStatus());
                    if (mSelectedListData.getFavoriteTwoEnableStatus()) {
                        if (isChecked) {
                            mSwitchListFavOne.setChecked(false);
                        }
                        mSwitchListFavTwo.setChecked(isChecked);
                    } else if (!mSelectedListData.getFavoriteTwoEnableStatus() && mDeviceDetailsPresenter != null) {
                        mDeviceDetailsPresenter.playRejectionTone();
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled click for switch fav two");
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled button click");

                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "buttonView is null");
                mLogUtility.warn(PhoneHmiLogIds.DSLA_HFOC_BUTTON_VIEW_NULL);
            }

            if (mSwitchListFavOne.isChecked()) {
                mFavoriteIndex = PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_ONE;
            } else if (mSwitchListFavTwo.isChecked()) {
                mFavoriteIndex = PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_TWO;
            } else {
                mFavoriteIndex = PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_INVALID;
            }
            mLogUtility.info(PhoneHmiLogIds.PHONE_DSLA_ADAPTER_FAVORITE_INDEX, mFavoriteIndex);
            mSelectedListData.setTempFavoriteIndex(mFavoriteIndex);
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
            TraceLog.entryLog();
            if (mRelativeLayoutListItem != null
                    && mRelativeLayoutListItem.isSoundEffectsEnabled()) {
                setCommonSelector();
                if (mRelativeLayoutToggleTwo != null) {
                    mRelativeLayoutListItem.setSelected(false);
                    mRelativeLayoutListItem.setEnabled(true);
                    mRelativeLayoutListItem.setClickable(false);
                    mRelativeLayoutListItem.setPressed(false);
                }
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (mSettingsList != null && !(mSettingsList.isEmpty())
                            && getAdapterPosition() > PhoneHmiConstants.INVALID_POSITION) {
                        ListData listData = mSettingsList.get(getAdapterPosition());
                        if (listData != null && !listData.isItemEnabled()
                                && mDeviceDetailsPresenter != null
                                && getAdapterPosition() != PhoneHmiConstants.DEFAULT_ZERO) {
                            mDeviceDetailsPresenter.playRejectionTone();
                        }
                    }
                    invalidateListScrollHighlight();
                }
                mScrollStatus = false;

            } else {
                mLogUtility.warn(PhoneHmiLogIds.DSLA_OT_IS_SOUND_EFFECTS_ENBLD_NOT_ENABLED);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "isSoundEffectsEnabled not enabled");
            }
            TraceLog.exitLog();
            return false;
        }

        /**
         * @brief Method used to invalidate the list scroll highlight.
         */
        private void invalidateListScrollHighlight() {
            TraceLog.entryLog();
            NotifyRunnable invalidateListScrollHighlightThread
                    = new NotifyRunnable(mSelectedItemPosition);
            mItemChangedHandler.post(invalidateListScrollHighlightThread);
            if (mDeviceSettingsListener != null) {
                mDeviceSettingsListener.onTouch(PhoneHmiConstants.INVALID_POSITION);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.DSLA_ILSH_MDVC_SETTINGS_LSTNR_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsListener is null");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to get the device settings list.
     * @return List : returns the device settings list.
     */
    public List<ListData> getmSettingsList() {
        List<ListData> settingsList;
        if (mSettingsList == null) {
            settingsList = new ArrayList<>();
        } else {
            settingsList = new ArrayList<>(mSettingsList);
        }
        return settingsList;
    }

    /**
     * @brief Method to get the Phonebook download state.
     */
    public interface DownloadStateChangeListener {
        void notifyDownLoadStateChanged(String deviceId, int downloadData);
    }

}




