/**
 * @file      DeviceListAdapter.java
 * @brief     Adapter class used to show device list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekala K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneCustomStateConverter;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.components.MultiStateButton;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ProjectionSwitchConnectionPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceListItemClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * @brief Class used to manage paired device list.
 */
public class DeviceListAdapter
        extends RecyclerView.Adapter<DeviceListAdapter.DeviceListViewHolder> {

    /**
     * Stores the item click listener object.
     */
    private static IDeviceListItemClickListener sItemListener;

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Stores the device list
     */
    private List<ListData> mDeviceList;

    /**
     * Stores the list enable status
     */
    private boolean mListEnableStatus;

    /**
     * Instance of IDeviceSettingsPresenter
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * Store a member variable for Context
     */
    private Context mContext;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Constant to denote scroll event occurs.
     */
    private boolean mScrollStatus = false;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Instance of ProjectionSwitchConnectionPopupHandler.
     */
    private ProjectionSwitchConnectionPopupHandler mProjectionSwitchConnectionHandler;

    /**
     * Variable to store clicked item postion
     */
    private int mClickedPositionForSwitchProjection = PhoneHmiConstants.INVALID_POSITION;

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
            DeviceListAdapter.this.notifyItemChanged(mPosition);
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
            DeviceListAdapter.this.notifyDataSetChanged();
        }
    }


    /**
     * @brief Constructor class
     * @param deviceList : Pass the device list array into the constructor
     * @param listener : Item click listener object
     */
    public DeviceListAdapter(List<ListData> deviceList, IDeviceListItemClickListener listener) {
        mDeviceList = new ArrayList<>(deviceList);
        sItemListener = listener;
        mListEnableStatus = true;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Called when a new device list item need to be created
     * @param parent : Parent view group
     * @param viewType : view type of the new list
     * @return DeviceListViewHolder : Initialize the DeviceViewHolder
     */
    @Override
    public DeviceListViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = null;
        if (parent != null) {
            mContext = parent.getContext();
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_CONTACT_DEVICE_LIST_ADAPTER_VIEW_TYPE, viewType);
            mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(mContext);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MyRecyclerViewAdapter iListType "
                    + viewType);

            switch (viewType) {
                case PhoneHmiConstants.DEVICE_LIST_TYPE_PAIRED_DEVICE:
                    view = LayoutInflater.from(mContext).inflate(R.layout
                            .device_list_item, parent, false);
                    break;

                case PhoneHmiConstants.DEVICE_LIST_TYPE_FAVORITE_DEVICE:
                    view = LayoutInflater.from(mContext).inflate(R.layout
                            .device_favorite_list_item, parent, false);
                    break;

                default:
                    view = LayoutInflater.from(mContext).inflate(R.layout
                            .device_list_item, parent, false);
                    mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_DEVICE_LIST_ADAPTER_DEFAULT_VIEW_TYPE, viewType);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "default: " + viewType);
                    break;
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "parent is null!!");
        }
        return new DeviceListViewHolder(view);
    }

    /**
     * @brief Called to display the data in the device list item
     * @param holder : Instance of the DeviceListViewHolder for the corresponding list item
     * @param position : position of the current list item
     */
    @Override
    public void onBindViewHolder(DeviceListViewHolder holder, int position) {
        TraceLog.entryLog();
        if (holder == null) {
            mLogUtility.warn(PhoneHmiLogIds.DLA_OBVH_VIEW_HOLDER_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "holder null ");
            return;
        }
        if (position > PhoneHmiConstants.INVALID_POSITION && mDeviceList != null
                && mDeviceList.size() > position) {
            ListData listData = mDeviceList.get(position);
            updateScreenFromDeviceData(listData, holder, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function for get device item type
     * @param position : position of list item
     * @return type : Returns type.
     */
    @Override
    public int getItemViewType(int position) {
        int type = PhoneHmiConstants.DEVICE_CONST_ZERO;
        if (mDeviceList != null) {
            if (position > PhoneHmiConstants.INVALID_POSITION && mDeviceList.size() > position) {
                if (mDeviceList.get(position).getListItemType()
                        != PhoneHmiConstants.DEVICE_CONST_MINUS_ONE) {
                    type = mDeviceList.get(position).getListItemType();
                } else {
                    mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_DEVICE_LIST_ADAPTER_VIEW_TYPE_MINUS_ONE);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceList.get(position)"
                            + ".getListItemType() : -1");
                }
            } else {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_DEVICE_LIST_ADAPTER_ITEM_VIEW, new Integer[]{position,
                        mDeviceList.size()});
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Item position : " + position
                        + " mDeviceList.size() : " + mDeviceList.size());
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DLA_GIVT_MDVC_LIST_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceList is null");
        }
        return type;
    }

    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Notify data change trigerred");
        mLogUtility.info(PhoneHmiLogIds.DLA_NOTIFY_DATA_CHANGES_TRIGERRED);
        NotifyDataSetRunnable updateListThread = new NotifyDataSetRunnable();
        mDataHandler.post(updateListThread);
        TraceLog.exitLog();
    }

    /**
     * @brief Method which returns the total list item count
     * @return int : total list count
     */
    @Override
    public int getItemCount() {
        return mDeviceList.size();
    }

    /**
     * @brief Method used to update the list item based on the listData properties.
     * @param listData : ListData of the current list item
     * @param holder : Instance of the DeviceListHolder for the corresponding list item
     */
    private void updateScreenFromDeviceData(@NonNull ListData listData,
                                            @NonNull DeviceListViewHolder holder, int position) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_DEVICE_LIST_ADAPTER_LIST_DATA, listData.toString());
        // Checking selected item for highlighting
        if (holder.mRelativeLayoutDevicelist != null) {
            holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DLA_USFDD_SET_PAIRED_DVC_PPTY_HLDR_MRLTV_LYT_DVC_LIST_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Both mRelativeLayoutDevicelist is null");
        }
        if (mDeviceList != null) {
            if (listData.getListItemIndex() == PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_PAIRED_DEVICE) {
                setPairedDeviceProperty(listData, holder);
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CONTACT_DEVICE_LIST_ADAPTER_UPDATE_SCREEN_FROM_DEVICE_DATA_UNHANDLED_INDEX);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled index");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DLA_USFDD_MDVC_LIST_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceList is null!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the global DND list item.
     * @param holder : Instance of the DeviceListViewHolder for the corresponding list item
     */
    private void setGlobalDndProperty(@NonNull ListData listData,
                                      @NonNull DeviceListViewHolder holder) {
        TraceLog.entryLog();
        boolean globalDndStatus;
        if (mDeviceSettingsPresenter != null) {
            globalDndStatus = mDeviceSettingsPresenter.getDndGlobalStatus();
            listData.setGlobalDndStatus(globalDndStatus);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DLA_SGDP_MDVC_SETTINGS_PRSNTR_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceSettingsPresenter is null");
        }
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_DEVICE_LIST_ADAPTER_GLOBAL_DND_PROPERTY, listData
                .getGlobalDndStatus());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listData.getGlobalDndStatus() : "
                + listData.getGlobalDndStatus());

        holder.mTextViewDeviceName.setText(listData.getListItemName());
        holder.mTextViewDeviceName.setSingleLine(true);
        holder.mTextViewDeviceName.setEllipsize(TextUtils.TruncateAt.END);

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the multi phone support list item.
     * @param listData : Contains the list data details
     * @param holder : Instance of the DeviceListViewHolder for the corresponding list item
     */
    private void setMultiPhoneSupportProperty(@NonNull ListData listData,
                                              @NonNull DeviceListViewHolder holder) {
        TraceLog.entryLog();
        boolean multiPhoneSupportStatus;
        IDeviceDetailsPresenter deviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        if (deviceDetailsPresenter != null) {
            multiPhoneSupportStatus = deviceDetailsPresenter.getMultiPhoneSupport();
            listData.setMultiPhoneStatus(multiPhoneSupportStatus);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DLA_SMPSP_DVC_DTLS_PRSNTR_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceSettingsPresenter is null");
        }
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_DEVICE_LIST_ADAPTER_MULTI_PHONE_STATUS, listData
                .getMultiPhoneStatus());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listData.getMultiPhoneStatus() : "
                + listData.getMultiPhoneStatus());

        holder.mTextViewDeviceName.setText(listData.getListItemName());
        holder.mTextViewDeviceName.setSingleLine(true);
        holder.mTextViewDeviceName.setEllipsize(TextUtils.TruncateAt.END);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the paired device list item.
     * @param listData : Contains the list data details
     * @param holder : Instance of the DeviceListViewHolder for the corresponding list item
     */
    private void setPairedDeviceProperty(@NonNull ListData listData,
                                         @NonNull DeviceListViewHolder holder) {
        TraceLog.entryLog();
        DeviceData deviceData = listData.getDeviceData();
        if (deviceData != null) {
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_DEVICE_LIST_ADAPTER_SET_PAIRED_DEVICE_DATA, deviceData.toString());
            setFunctionIconVisibility(deviceData, holder);
            // CACAQ-15531: Settings should be greyed out and inaccessible for temporary devices without BT address
            //FRCR-1424:Settings should be greyed out and inaccessible for type 2 devices
            boolean settingsIconClickable = true;
            if (deviceData.getBluetoothAddress() == null
                    || deviceData.getDeviceType() == PhoneHmiConstants.DEVICE_TEMP) {
                settingsIconClickable = false;
            }
            mLogUtility.info(PhoneHmiLogIds.DLA_IS_SETTINGS_CLICKABLE, settingsIconClickable);
            holder.updateSettingsIcon(settingsIconClickable);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceData.toString());
            int connectionStatus = isAnyProfileConnected(deviceData);
            mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_LIST_ADAPTER_CONNECTION_STATUS, connectionStatus);
            boolean isConnected = connectionStatus == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT;
            //CACDF-45640 - Fix for blue text issues
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext) && isConnected) {
                // Fix for CACDF-104047
                // List item should be highlighted, applicable to 8.4" type.
                holder.mRelativeLayoutDevicelist.setSelected(true);
                holder.mTextViewDeviceName.setSelected(false);
                holder.mTextViewDeviceStatus.setSelected(true);
            } else if (isConnected) {
                holder.mTextViewDeviceName.setSelected(true);
                holder.mTextViewDeviceStatus.setSelected(false);
            } else {
                holder.mRelativeLayoutDevicelist.setSelected(false);
                holder.mTextViewDeviceName.setSelected(false);
                holder.mTextViewDeviceStatus.setSelected(false);
            }
            boolean isConnectingTextNeedToShow = isConnectingNeedToShow(deviceData);
            setDeviceStatus(holder, deviceData.getChargeOnlyMode(), connectionStatus, isConnectingTextNeedToShow);
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            if (profileMap != null) {
                setPhoneIcon(holder, deviceData, profileMap, isConnected);
                setMediaIcon(holder, deviceData, profileMap, isConnected);
                setProjectionIcon(holder, listData, deviceData, isConnected);
            }
            String deviceName = deviceData.getDeviceName();
            if (deviceName != null && !deviceName.isEmpty()) {
                holder.mTextViewDeviceName.setText(deviceName);
            } else {
                holder.mTextViewDeviceName.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DeviceList.DEFAULT_BLUETOOTH_DEVICE_NAME));
            }

            holder.mTextViewDeviceName.setSingleLine(true);
            holder.mTextViewDeviceName.setEllipsize(TextUtils.TruncateAt.END);
            holder.mLinearLayoutDeviceListItem.setClickable(mListEnableStatus);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DLA_SPDP_DVC_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "devicedata is null");
        }

        if (listData.getListItemType() == PhoneHmiConstants.DEVICE_LIST_TYPE_FAVORITE_DEVICE) {
            setFavoriteIcon(listData, holder);
        } else {
            // Do nothing
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether connecting text need to show or not
     * @param deviceData : Contains the device data details
     * @return boolean : Return connecting text show status
     *                   If connecting text need to show then return true, otherwise return false.
     */
    private boolean isConnectingNeedToShow(@NonNull DeviceData deviceData) {
        boolean connectingTextShowStatus = false;
        boolean projectionConnectingStatus = false;
        HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
        if (profileMap != null) {
            if (profileMap.get(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE)
                    == PhoneHmiConstants.FUNCTION_STATE_CONNECTING || profileMap
                    .get(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE) == PhoneHmiConstants.FUNCTION_STATE_CONNECTING) {
                projectionConnectingStatus = true;
            }
        }
        // CACAQ-19008 : If AA or CP connecting text show status is true OR projection connection status
        // is not connecting and HFP or A2DP profile connecting text show status is true
        // then connectingTextShowStatus will be true
        if (deviceData.getProfileConnectingTextShowStaus() != null
                && (deviceData.getProfileConnectingTextShowStaus().get(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE)
                || deviceData.getProfileConnectingTextShowStaus().get(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE)
                || (!projectionConnectingStatus
                && (deviceData.getProfileConnectingTextShowStaus().get(PhoneHmiConstants.KEY_HFP_PROFILE)
                || deviceData.getProfileConnectingTextShowStaus().get(PhoneHmiConstants.KEY_A2DP_PROFILE))))) {
            connectingTextShowStatus = true;
        }
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_DLA_IS_CONNECTING_NEED_TO_SHOW, " connectingTextShowStatus : " + connectingTextShowStatus);
        return connectingTextShowStatus;
    }

    /**
     * @brief Method used to set the Phone icon for list item.
     * @param holder : Instance of the DeviceListHolder for the corresponding list item
     * @param deviceData : Instance of the DeviceData
     * @param profileMap : profileMap values
     * @param isConnected : Any profile connected status
     */
    private void setPhoneIcon(@NonNull DeviceListViewHolder holder, DeviceData deviceData,
                              HashMap<Integer, Integer> profileMap, boolean isConnected) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_DEVICE_LIST_ADAPTER_SET_PHONE_ICON_ISCONNECTED, isConnected);
        int[] phoneIconState;
        if (deviceData != null) {
            if (profileMap != null) {
                int hfpStatus = PhoneHmiConstants.FUNCTION_DISABLED;
                Integer status = profileMap.get(PhoneHmiConstants.KEY_HFP_PROFILE);

                if (status != null) {
                    hfpStatus = status;
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.DLA_SPI_STATUS_NULL);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status is null");
                }
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_DEVICE_LIST_ADAPTER_DEVICE_NAME, deviceData.getDeviceName());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Name : "
                        + deviceData.getDeviceName());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneIconstatus : " + status);
                mLogUtility.info(PhoneHmiLogIds.PH_DLA_SET_FUNCTION_ICON_HFP_STATUS, hfpStatus);

                String idRequestedForDisconnect
                        = mDeviceDetailsPresenter.getIdRequestedForDisconnect();
                if (idRequestedForDisconnect != null
                        && idRequestedForDisconnect.equals(deviceData.getDeviceId())) {
                    hfpStatus = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.DLA_SPI_ID_RQSTD_FOR_DSCNCT_NULL);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "idRequestedForDisconnect : " + idRequestedForDisconnect);
                }
                Integer androidProjectionStatus = profileMap.get(
                        PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
                int hfpIconStatus = updateFunctionIconStatus(holder, hfpStatus,
                        deviceData, isConnected, androidProjectionStatus);
                phoneIconState = PhoneCustomStateConverter.fetchFunctionIconAttribute(mContext,
                        hfpIconStatus);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.DLA_SPI_PRFL_MAP_NULL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profileMap is null");
                phoneIconState = PhoneCustomStateConverter.fetchFunctionIconAttribute(mContext,
                        PhoneHmiConstants.FUNCTION_DISABLED);
            }
            if (deviceData.getChargeOnlyMode()) {
                mLogUtility.warn(PhoneHmiLogIds.DLA_SPI_DVC_DATA);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData: " + deviceData
                        .toString());
                phoneIconState = PhoneCustomStateConverter.fetchFunctionIconAttribute(mContext,
                        PhoneHmiConstants.FUNCTION_CHARGING);
            }
            holder.mPhoneStatus.setCustomAttribute(phoneIconState);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DLA_SPI_DEVICE_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set device status under device name
     * @param holder : DeviceListViewHolder instance
     * @param chargeOnlyMode : true if chargeOnlyMode is on, else false
     * @param status : true if connected, else false
     * @param isConnectingNeedToShow : true if connecting text need to show
     */
    private void setDeviceStatus(@NonNull DeviceListViewHolder holder, boolean chargeOnlyMode, int status,
                                 boolean isConnectingNeedToShow) {
        TraceLog.entryLog();
        if (holder.mTextViewDeviceStatus != null) {
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_DEVICE_LIST_ADAPTER_SET_DEVICE_STATUS, " chargeOnlyMode : " + chargeOnlyMode
                    + " Connection status : " + status + " isConnectingNeedToShow : " + isConnectingNeedToShow);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status: " + status);
            int colorTint = holder.mTextViewDeviceStatus.getCurrentTextColor();
            if (holder.mTextViewDeviceStatusDot != null) {
                holder.mTextViewDeviceStatusDot.setImageDrawable(PhoneUtilities.getDrawableResource(
                        mContext, PhoneDrawableConstants.ANIMATION));
                holder.mTextViewDeviceStatusDot.setImageTintList(ColorStateList.valueOf(colorTint));
            }
            if (status != PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING) {
                if (holder.mTextViewDeviceStatus.getTag() != null) {
                    long startTime = (long) holder.mTextViewDeviceStatus.getTag();
                    long diff = PhoneHmiConstants.INIT_TIME;
                    long currenttime = PhoneHmiConstants.INIT_TIME;
                    long remainingTime = PhoneHmiConstants.INIT_TIME;
                    // we get time in milliseconds accuretly
                    try {
                        currenttime = System.nanoTime();
                        diff = (currenttime - startTime) / PhoneHmiConstants.CONVERT_TO_MILLISECONDS;
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "diff: " + diff);
                        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_DEVICE_LIST_DEVICE_CONNCECTION_STATUS_TIME_DIFF,
                                "setDeviceStatus Time diff " + diff);
                        remainingTime = PhoneHmiConstants.TIME_DELAY_TWO_SECONDS
                                + (startTime - currenttime) / PhoneHmiConstants.CONVERT_TO_MILLISECONDS;
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "remainingTime: " + remainingTime);
                    } catch (ArithmeticException e) {
                        TraceLog.exceptionLog("ArithmeticException while connecting", e);
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "exception while getting time:"
                                + e.getMessage());
                        mLogUtility.error(PhoneHmiLogIds.PHONE_HMI_EXCEPTION_WHILE_GETTING_NANOTIME);
                    }
                    if (diff >= PhoneHmiConstants.TIME_DELAY_TWO_SECONDS) {
                        if (holder.mTextViewDeviceStatusDot != null) {
                            holder.mTextViewDeviceStatusDot.setVisibility(View.GONE);
                        }
                        holder.mTextViewDeviceStatus.setTag(null);
                    } else {
                        final Handler minDelayHandler = new Handler();
                        minDelayHandler.postDelayed(new Runnable() {
                            int mTempStatus = status;
                            @Override
                            public void run() {
                                if (holder.mTextViewDeviceStatusDot != null) {
                                    holder.mTextViewDeviceStatusDot.setVisibility(View.GONE);
                                }
                                holder.mTextViewDeviceStatus.setTag(null);
                                mLogUtility.info(PhoneHmiLogIds.SET_TEMP_DEV_STATUS, mTempStatus);
                                if (mTempStatus == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
                                    holder.mTextViewDeviceStatus.setText(PhoneUtilities.getResourceString(mContext,
                                            PhoneStringConstants.PerDeviceStatus.STATE_CONNECTED));
                                }
                            }
                        }, remainingTime);
                    }
                } else {
                    if (holder.mTextViewDeviceStatusDot != null) {
                        holder.mTextViewDeviceStatusDot.setVisibility(View.GONE);
                    }
                }
            }
            mLogUtility.info(PhoneHmiLogIds.SET_COM_STATUS,
                    chargeOnlyMode + PhoneHmiConstants.COMMA + status);
            if (chargeOnlyMode || status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT
                    || status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING) {
                holder.mLinearLayoutStatus.setVisibility(View.VISIBLE);
                holder.mTextViewDeviceStatus.setVisibility(View.VISIBLE);
                if (chargeOnlyMode) {
                    holder.mTextViewDeviceStatus.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.PerDeviceStatus.STATE_CHARGE_ONLY_MODE));
                    holder.mLinearLayoutPhone.setSelected(false);
                    holder.mLinearLayoutMedia.setSelected(false);
                    holder.mLinearLayoutProjection.setSelected(false);
                    holder.mLinearLayoutPhone.setActivated(false);
                    holder.mLinearLayoutMedia.setActivated(false);
                    holder.mLinearLayoutProjection.setActivated(false);
                } else if (status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
                    if (holder.mTextViewDeviceStatusDot != null
                            && holder.mTextViewDeviceStatusDot.getVisibility() == View.GONE) {
                        holder.mTextViewDeviceStatus.setText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.PerDeviceStatus.STATE_CONNECTED));
                    }
                } else if (status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING && isConnectingNeedToShow) {
                    //Show connecting text if device is trying to connect a profile
                    holder.mTextViewDeviceStatus.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.PerDeviceStatus.STATE_CONNECTING));
                    if (holder.mTextViewDeviceStatusDot != null) {
                        holder.mTextViewDeviceStatusDot.setVisibility(View.VISIBLE);
                        AnimationDrawable connectingAnimationDrawable
                                = (AnimationDrawable) holder.mTextViewDeviceStatusDot.getDrawable();
                        if (connectingAnimationDrawable != null) {
                            //If no drawable returned from mTextViewDeviceStatusDot.getDrawable()
                            connectingAnimationDrawable.start();
                        }
                    }
                    try {
                        holder.mTextViewDeviceStatus.setTag(System.nanoTime());
                    } catch (ArithmeticException e) {
                        TraceLog.exceptionLog("ArithmeticException in connecting state", e);
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "exception  while getting time"
                                + e.getMessage());
                        mLogUtility.error(PhoneHmiLogIds.PHONE_HMI_EXCEPTION_WHILE_GETTING_NANOTIME);
                    }
                    holder.mTextViewDeviceStatus.setVisibility(View.VISIBLE);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status: "
                            + status);
                    mLogUtility.info(PhoneHmiLogIds
                            .PHONE_DLA_SET_DEVICE_STATUS_CONDITION_FAILED);
                    holder.mTextViewDeviceStatusDot.setVisibility(View.GONE);
                    holder.mLinearLayoutStatus.setVisibility(View.GONE);
                    holder.mTextViewDeviceStatus.setVisibility(View.GONE);
                    holder.mTextViewDeviceStatus.setText(PhoneStringConstants.EMPTY_DEVICE_STATUS);
                }
            } else {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_DEVICE_LIST_ADAPTER_SET_DEVICE_STATUS_CONDITION_FAILED);
                holder.mTextViewDeviceStatusDot.setVisibility(View.GONE);
                holder.mLinearLayoutStatus.setVisibility(View.GONE);
                holder.mTextViewDeviceStatus.setVisibility(View.GONE);
                holder.mTextViewDeviceStatus.setText(PhoneStringConstants.EMPTY_DEVICE_STATUS);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the media icon for list item.
     * @param holder : Instance of the DeviceListHolder for the corresponding list item
     * @param deviceData : Instance of the DeviceData
     * @param profileMap : profileMap values
     * @param isConnected : Any profile connected status
     */
    private void setMediaIcon(@NonNull DeviceListViewHolder holder, @NonNull DeviceData deviceData,
                              HashMap<Integer, Integer> profileMap, boolean isConnected) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData: " + deviceData.toString());
        int[] mediaIconSate;
        if (profileMap != null) {
            int mediaStatus = PhoneHmiConstants.FUNCTION_DISABLED;
            Integer a2dpStatus = profileMap.get(PhoneHmiConstants.KEY_A2DP_PROFILE);
            Integer avrcpStatus = profileMap.get(PhoneHmiConstants.KEY_AVRCP_PROFILE);
            mLogUtility.info(PhoneHmiLogIds.SET_MEDIA_ICON_STATUS, new Integer[]{a2dpStatus, avrcpStatus});
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "a2dpStatus: " + a2dpStatus + " avrcpStatus:" + avrcpStatus);
            if (a2dpStatus != null && avrcpStatus != null) {
                mediaStatus = a2dpStatus;
            } else {
                mLogUtility.warn(PhoneHmiLogIds.DLA_SMI_STATUS_NULL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status is null");
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "KEY_A2DP_PROFILE mediaStatus!!" + mediaStatus);
            int mediaIconStatus = updateMediaFunctionIconStatus(holder, mediaStatus, avrcpStatus, deviceData,
                    isConnected);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mediaIconStatus!!!!" + mediaIconStatus);
            mediaIconSate = PhoneCustomStateConverter.fetchFunctionIconAttribute(mContext, mediaIconStatus);
        } else {
            mediaIconSate = PhoneCustomStateConverter.fetchFunctionIconAttribute(mContext,
                    PhoneHmiConstants.FUNCTION_DISABLED);
            mLogUtility.warn(PhoneHmiLogIds.DLA_SMI_PRFL_MAP_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profileMap is null");
        }
        if (deviceData.getChargeOnlyMode()) {
            mediaIconSate = PhoneCustomStateConverter.fetchFunctionIconAttribute(mContext,
                    PhoneHmiConstants.FUNCTION_CHARGING);
        }
        holder.mMediaStatus.setCustomAttribute(mediaIconSate);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for updating the selected list item.
     * @param  position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        TraceLog.entryLog();
        mScrollStatus = true;
        mSelectedItemPosition = position;
        refreshDataInDeviceList();
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_DEVICE_LIST_ADAPTER_UPDATE_SELECTED_ITEM, mSelectedItemPosition);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for updating the selected list item.
     * @param view : Clicked view object
     * @param  position : selected list position.
     */
    public void onDeviceListClick(View view, int position) {
        if (view != null) {
            if (mDeviceList != null && position > PhoneHmiConstants.INVALID_POSITION
                    && mDeviceList.size() > position) {
                ListData listData = mDeviceList.get(position);
                if (listData != null && sItemListener != null) {
                    sItemListener.onClickDeviceName(listData);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listData/sItemListener is null");
                    mLogUtility.warn(PhoneHmiLogIds.DLA_ODLC_LIST_DATA_OR_SITEM_LSTNR_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid position");
                mLogUtility.warn(PhoneHmiLogIds.DLA_ODLC_MDVC_LIST_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "view is null");
            mLogUtility.warn(PhoneHmiLogIds.DLA_ODLC_ON_DVC_LIST_CLICK_VIEW_NULL);
        }
    }


    /**
     * @brief Method used to set the projection icon for list item.
     * @param holder : Instance of the DeviceListHolder for the corresponding list item
     * @param listData : Instance of the ListData
     * @param deviceData : Instance of the DeviceData
     * @param isConnected : Any profile connected status
     */
    private void setProjectionIcon(@NonNull DeviceListViewHolder holder, @NonNull ListData listData,
                                   @NonNull DeviceData deviceData,
                                   boolean isConnected) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_DEVICE_LIST_ADAPTER_DEVICE_DATA, deviceData.toString());
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_DEVICE_LIST_ADAPTER_LIST_DATA_SET_PROJECTION, listData.toString());
        int[] projectionIconState;
        setDrawableForProjectionIcon(holder, listData.getProjectionProfileType(), deviceData.getSupportingProfiles());
        if (listData.getProjectionProfileType() != PhoneHmiConstants.KEY_PROJECTION_INVALID) {
            HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
            boolean isCpConnected = deviceData.getProfileMap().get(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE)
                    == PhoneHmiConstants.FUNCTION_STATE_CONNECT;
            boolean isAaConnected = deviceData.getProfileMap().get(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE)
                    == PhoneHmiConstants.FUNCTION_STATE_CONNECT;
            //deviceData.getProfileEnableStatus() is NonNull
            if (listData.getProjectionProfileType() != PhoneHmiConstants.KEY_PROJECTION_INVALID
                    && !profileEnableStatus.get(listData.getProjectionProfileType())
                    && (listData.getProjectionProfileType() == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE
                    || listData.getProjectionProfileType()
                    == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE)
                    && (isCpConnected || isAaConnected)) {
                mLogUtility.info(PhoneHmiLogIds.SET_PROJECTION_ICON_CONNECTED_WIRED);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projection_active_wired"
                        + isCpConnected + " " + isAaConnected);
                int projectionStatus = updateProjectionFunctionIconStatus(holder,
                        PhoneHmiConstants.FUNCTION_STATE_CONNECT, deviceData, isConnected);
                projectionIconState =
                        PhoneCustomStateConverter.fetchProjectionIconAttribute(mContext, projectionStatus);
            } else if (listData.getProjectionProfileType() != PhoneHmiConstants.KEY_PROJECTION_INVALID
                    && !profileEnableStatus.get(listData.getProjectionProfileType())) {
                updateProjectionFunctionIconStatus(holder, PhoneHmiConstants.FUNCTION_STATE_DISCONNECT,
                        deviceData, isConnected);
                // if any profile is connected then change the function icon as available state
                if (isConnected) {
                    projectionIconState = PhoneCustomStateConverter.fetchProjectionIconAttribute(mContext,
                            PhoneHmiConstants.FUNCTION_AVAILABLE);
                } else {
                    projectionIconState = PhoneCustomStateConverter.fetchProjectionIconAttribute(mContext,
                            PhoneHmiConstants.ProjectionStatus.STATE_DISABLED);
                }
            } else {
                mLogUtility.info(PhoneHmiLogIds.SET_PROJECTION_ICON_WIRELESS);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projection_icon_wireless ");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceDta " + deviceData.toString());
                int projectionConnectionStatus
                        = getProjectionConnectionStatus(listData.getProjectionProfileType(), deviceData);
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_DEVICE_LIST_ADAPTER_UPDATE_SET_PROJECTION, new
                        Integer[]{listData.getProjectionProfileType(), projectionConnectionStatus});
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "listData.getProjectionProfileType() : "
                                + listData.getProjectionProfileType()
                                + " projectionStatus : " + projectionConnectionStatus);
                updateProjectionFunctionIconStatus(holder, projectionConnectionStatus, deviceData, isConnected);
                if (isConnected) {
                    if (projectionConnectionStatus == PhoneHmiConstants.PROFILE_CONNECTED) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " proj_connected_active ");
                        projectionIconState = PhoneCustomStateConverter.fetchProjectionIconAttribute(mContext,
                                PhoneHmiConstants.FUNCTION_ACTIVE);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " profile_connected_available ");
                        projectionIconState = PhoneCustomStateConverter.fetchProjectionIconAttribute(mContext,
                                PhoneHmiConstants.FUNCTION_AVAILABLE);
                    }
                } else {
                    projectionIconState = PhoneCustomStateConverter.fetchProjectionIconAttribute(mContext,
                            PhoneHmiConstants.ProjectionStatus.STATE_DISABLED);
                }
            }
            if (deviceData.getChargeOnlyMode()) {
                projectionIconState = PhoneCustomStateConverter.fetchProjectionIconAttribute(mContext,
                        PhoneHmiConstants.ProjectionStatus.STATE_CHARGING);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " projectionIconState is: "
                    + Arrays.toString(projectionIconState));
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_ADAPTER_PROJECTION_ICON_STATE,
                    "Projection icon state is " + Arrays.toString(projectionIconState));

            holder.mProjectionStatus.setCustomAttribute(projectionIconState);
            holder.mProjectionStatusAndroid.setCustomAttribute(projectionIconState);
        } else {
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_CONTACT_DEVICE_LIST_ADAPTER_UPDATE_SET_PROJECTION_INVALID_PROFILE_TYPE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listData.getProjectionProfileType() "
                    + "is invalid");
            int projectionConnectionStatus = PhoneHmiConstants.PROFILE_NOT_CONNECTED;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isConnected status : " + isConnected
                    + " projectionStatus : " + projectionConnectionStatus);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceData : " + deviceData.toString());
            mLogUtility.info(PhoneHmiLogIds
                            .PHONE_DEVICE_LIST_ADAPTER_UPDATE_SET_PROJECTION,
                    "isConnected : " + isConnected
                            + ",projectionStatus : " + projectionConnectionStatus
                            + " ,DeviceData : " + deviceData.toString());
            updateProjectionFunctionIconStatus(holder, projectionConnectionStatus, deviceData, isConnected);
            if (isConnected) {
                projectionIconState = PhoneCustomStateConverter.fetchProjectionIconAttribute(mContext,
                        PhoneHmiConstants.FUNCTION_AVAILABLE);
            } else {
                projectionIconState = PhoneCustomStateConverter.fetchProjectionIconAttribute(mContext,
                        PhoneHmiConstants.ProjectionStatus.STATE_DISABLED);
            }
            if (deviceData.getChargeOnlyMode()) {
                projectionIconState = PhoneCustomStateConverter.fetchProjectionIconAttribute(mContext,
                        PhoneHmiConstants.ProjectionStatus.STATE_CHARGING);
            }
            if (projectionIconState != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projectionIconState is "
                        + projectionIconState);
                mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_LIST_ADAPTER_PROJECTION_ICON_STATE,
                        "Projection icon state is " + projectionIconState);
                holder.mProjectionStatus.setCustomAttribute(projectionIconState);
                holder.mProjectionStatusAndroid.setCustomAttribute(projectionIconState);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projectionIconState is null");
                mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_LIST_ADAPTER_PROJECTION_ICON_STATE_NULL,
                        "Projection icon state is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get projection connection active status.
     * @param type : Projection status.
     * @param deviceData : device data of the projection device.
     * @return int : projection active status.
     */
    private int getProjectionConnectionStatus(int type, DeviceData deviceData) {
        int connectionStatus = PhoneHmiConstants.PROFILE_NOT_CONNECTED;
        if (deviceData != null) {
            switch (type) {
                case PhoneHmiConstants.KEY_CAR_PLAY_PROFILE:
                    connectionStatus = getCarPlayProfile(deviceData);
                    break;

                case PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE:
                    connectionStatus = getAndroidAutoProfile(deviceData);
                    break;

                default:
                    break;
            }
        }
        return connectionStatus;

    }

    /**
     * @brief To get CarPlayProfile connection status.
     * @param deviceData : device data of the projection device.
     * @return int : projection active status.
     */
    private int getCarPlayProfile(DeviceData deviceData) {
        return deviceData.getProfileMap().get(PhoneHmiConstants
                .KEY_CAR_PLAY_PROFILE);
    }

    /**
     * @brief To get AndroidAutoProfile connection status.
     * @param deviceData : device data of the projection device.
     * @return int : projection active status.
     */
    private int getAndroidAutoProfile(DeviceData deviceData) {
        return deviceData.getProfileMap().get(PhoneHmiConstants
                .KEY_ANDROID_AUTO_PROFILE);
    }

    /**
     * @brief Method used to set the drawable image for projection icon.
     * @param holder : Instance of the DeviceListHolder for the corresponding list item
     * @param projectionProfileType : Contains the profile type of projection device
     * @param supportingProfiles : Profiles supported by the device
     */
    private void setDrawableForProjectionIcon(@NonNull DeviceListViewHolder holder,
                                              int projectionProfileType, List<Integer> supportingProfiles) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_DEVICE_LIST_ADAPTER_DRAWABLE_FOR_PROJECTION_PROFILE_TYPE, projectionProfileType);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projectionProfileType : "
                + projectionProfileType);
        switch (projectionProfileType) {
            case PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE:
                holder.mProjectionStatusAndroid.setVisibility(View.VISIBLE);
                holder.mProjectionStatus.setVisibility(View.GONE);
                break;

            case PhoneHmiConstants.KEY_CAR_PLAY_PROFILE:
                holder.mProjectionStatus.setVisibility(View.VISIBLE);
                holder.mProjectionStatusAndroid.setVisibility(View.GONE);
                break;

            default:
                mLogUtility.info(PhoneHmiLogIds
                                .PHONE_CONTACT_DEVICE_LIST_ADAPTER_DRAWABLE_FOR_DEFAULT_PROJECTION_PROFILE_TYPE,
                        projectionProfileType);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Default projectionProfileType : "
                        + projectionProfileType);
                //CACDF-69184 : [22_MP_VEH_744] 25.02.05 CHINA_Android Auto icon is shown on the
                // device manager screen after Carlife device unplugged
                boolean isCarLifeSupport = false;
                if (supportingProfiles != null && !supportingProfiles.isEmpty()) {
                    isCarLifeSupport = supportingProfiles.contains(DeviceConstants.PROFILE_CAR_LIFE);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "supportingProfiles null"
                            + " or empty");
                    mLogUtility.warn(PhoneHmiLogIds
                            .DL_ADAPTER_DRAWABLE_FOR_PROJECTION_SUPPORTING_PROFILES_NULL);
                }
                //If the device have CarLife capability Android Auto icon should not be shown.
                if (!isCarLifeSupport) {
                    holder.mProjectionStatusAndroid.setVisibility(View.VISIBLE);
                } else {
                    holder.mProjectionStatusAndroid.setVisibility(View.GONE);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCarLifeSupport : "
                        + isCarLifeSupport);
                mLogUtility.info(PhoneHmiLogIds
                                .DEVICE_LIST_ADAPTER_DRAWABLE_FOR_PROJECTION_IS_CL_SUPPORT,
                        isCarLifeSupport);
                holder.mProjectionStatus.setVisibility(View.GONE);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the media function icon status.
     * @param holder : Instance of the DeviceListHolder for the corresponding list item
     * @param mediaStatus : Contains the media Connection status like disconnected, connecting,
     *                   connected, disconnecting ,A2DP status
     * @param avrcpStatus : Contains AVRCP status
     * @param deviceData : Contains device details
     * @param isConnected : Any profile connected status
     * @return int : This method return the media status value in int
     */
    @NonNull
    private int updateMediaFunctionIconStatus(@NonNull DeviceListViewHolder holder, int mediaStatus,
                                              int avrcpStatus, DeviceData deviceData, boolean isConnected) {
        TraceLog.entryLog();
        boolean isClickable;
        Float alphaValue;
        int status = mediaStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "media Connection status : "
                + mediaStatus);
        if (mediaStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECTING) {
            if (isConnected) {
                status = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
            } else {
                status = PhoneHmiConstants.FUNCTION_DISABLED;
            }
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.bta_disable_alpha_value);
            isClickable = false;
        } else if (mediaStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECTING) {
            status = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.bta_disable_alpha_value);
            isClickable = false;
        } else {
            isClickable = true;
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.bta_enable_alpha_value);
            //Background gets changed when media and avrcp is in connected state
            if (mediaStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT && avrcpStatus
                    == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                holder.mLinearLayoutMedia.setSelected(true);
                holder.mLinearLayoutMedia.setActivated(true);
            } else {
                holder.mLinearLayoutMedia.setSelected(false);
            }
            if (mediaStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT && isConnected) {
                status = PhoneHmiConstants.FUNCTION_AVAILABLE;
                holder.mLinearLayoutMedia.setActivated(true);
            } else if (mediaStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT && !isConnected) {
                holder.mLinearLayoutMedia.setActivated(false);
                status = PhoneHmiConstants.FUNCTION_DISABLED;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "media icon status: "
                        + status);
            }

        }

        if (!mListEnableStatus) {
            isClickable = false;
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_dnd_mode_disable_alpha_value);
        } else {
            // Do nothing
        }

        if (deviceData.getChargeOnlyMode()) {
            isClickable = true;
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.bta_enable_alpha_value);
        }
        holder.mLinearLayoutMedia.setClickable(isClickable);
        holder.mMediaStatus.setAlpha(alphaValue);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Updated MediaFunctionIconStatus: "
                + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to update the projection function icon status.
     * @param holder : Instance of the DeviceListHolder for the corresponding list item
     * @param profileStatus : Contains the projection Connection status like disconnected,
     *                        connecting, connected, disconnecting
     * @param deviceData : Contains device details
     * @param isConnected : Any profile connected status
     * @return int : This method return the projection status value in int
     *               If projection status is connected, then return 1
     *               If projection status is disconnected, then return 0
     *               If projection status is connecting, then return 0
     *               If projection status is disconnecting, then return 1
     */
    private int updateProjectionFunctionIconStatus(@NonNull DeviceListViewHolder holder,
                                                   int profileStatus,
                                                   @NonNull DeviceData deviceData, boolean isConnected) {
        TraceLog.entryLog();
        boolean isClickable;
        Float alphaValue;
        int status = profileStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projection Connection status : "
                + profileStatus + " isConnected : " + isConnected);
        mLogUtility.info(PhoneHmiLogIds
                      .PHONE_DEVICE_LIST_ADAPTER_UPDATE_PROJECTION_ICON, new
                            Integer[]{profileStatus, isConnected ? PhoneHmiConstants.CONSTANT_ONE :
                               PhoneHmiConstants.CONSTANT_ZERO});
        if (profileStatus == PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING) {
            if (isConnected) {
                status = PhoneHmiConstants.ProjectionStatus.STATE_AVAILABLE;
            } else {
                status = PhoneHmiConstants.FUNCTION_DISABLED;
                //CACDF-101594 : Backgound gets changed when projection is not in connected state
                holder.mLinearLayoutProjection.setSelected(false);
            }
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.bta_disable_alpha_value);
            isClickable = false;
        } else if (profileStatus == PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECTING) {
            status = PhoneHmiConstants.ProjectionStatus.STATE_ACTIVE;
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.bta_disable_alpha_value);
            isClickable = false;
        } else {
            isClickable = true;
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.bta_enable_alpha_value);
            //Backgound gets changed when projection is connected state
            if (status == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                holder.mLinearLayoutProjection.setActivated(true);
                holder.mLinearLayoutProjection.setSelected(true);
            } else {
                holder.mLinearLayoutProjection.setSelected(false);
            }
            if (profileStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT && isConnected) {
                status = PhoneHmiConstants.FUNCTION_AVAILABLE;
                holder.mLinearLayoutProjection.setActivated(true);
            } else if (profileStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT && !isConnected) {
                holder.mLinearLayoutProjection.setActivated(false);
                status = PhoneHmiConstants.FUNCTION_DISABLED;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Projection status:" + status);
            }
        }
        if (deviceData.getChargeOnlyMode()) {
            isClickable = true;
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.bta_enable_alpha_value);
        }
        holder.mLinearLayoutProjection.setClickable(isClickable);
        holder.mProjectionStatus.setAlpha(alphaValue);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Updated Projection Status: " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to set the favorite icon for favorite device list item.
     * @param listData : Contains the list data details
     * @param holder : Instance of the DeviceListViewHolder for the corresponding list item
     */
    private void setFavoriteIcon(@NonNull ListData listData, @NonNull DeviceListViewHolder holder) {
        TraceLog.entryLog();

        Drawable favoriteIcon = PhoneUtilities.getDrawableFromResourceHandler(mContext,
                PhoneDrawableConstants.Favorite.IC_FAVORITE_ONE_SELECTED);

        int favoriteIndex = listData.getDeviceFavorite();
        boolean isConnected = isAnyProfileConnected(listData.getDeviceData())
                ==  PhoneHmiConstants.ProjectionProfile.STATE_CONNECT;
        if (favoriteIndex == PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_ONE) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext) && isConnected) {
                favoriteIcon = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Favorite.IC_FAVORITE_SELECTED_FILL);
            } else {
                favoriteIcon = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Favorite.IC_FAVORITE_ONE_UNSELECTED);
            }

        } else if (favoriteIndex == PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_TWO) {

            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext) && isConnected) {
                favoriteIcon = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Favorite.IC_FAVORITE_SELECTED_FILL);
            } else {
                favoriteIcon = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Favorite.IC_FAVORITE_ONE_UNSELECTED);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favorite index:" + favoriteIndex);
        }
        holder.mFavoriteIcon.setImageDrawable(favoriteIcon);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check any profile status is connected or not.
     * @param deviceData : Contains the device data details
     * @return int : Return connection status
     *                   If any one profile is connected then 1 otherwise 0.
     */
    private int isAnyProfileConnected(@Nullable DeviceData deviceData) {
        TraceLog.entryLog();
        int connectionStatus = PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT;
        if (deviceData != null) {
            //CACAQ-7895 - To show connecting status
            List<Integer> supportingProjectionList =
                    ProjectionDetailsPresenter.getInstance().getSupportingProjection(deviceData);
            if (supportingProjectionList != null) {
                for (int projectionType : supportingProjectionList) {
                    int projectionProfileStatus = getProfileStatusFromDeviceData(deviceData, projectionType);
                    mLogUtility.info(PhoneHmiLogIds.PROFILE_CONNECTED_PROJECTION_STATUS,
                            new Integer[]{projectionType, projectionProfileStatus});
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projectionType : "
                            + projectionType);

                    //Connected status not required for Carlife
                    if (projectionType != PhoneHmiConstants.KEY_CAR_LIFE_PROFILE) {
                        projectionProfileStatus = getProfileStatusFromDeviceData(deviceData, projectionType);
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Projection Profile : " + projectionType
                                    + " profileStatus : " + projectionProfileStatus);
                    if (projectionProfileStatus == PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING) {
                        connectionStatus = PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING;
                        break;
                    } else if (projectionProfileStatus == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
                        connectionStatus = PhoneHmiConstants.ProjectionProfile.STATE_CONNECT;
                        break;
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectionstatus : "
                                + connectionStatus);
                    }
                }
            }
            //If projection is not connected / not connecting, then check the connection status of other profiles
            if (connectionStatus == PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT) {
                int hfpProfileStatus = getProfileStatusFromDeviceData(deviceData,
                        PhoneHmiConstants.KEY_HFP_PROFILE);
                String idRequestedForDisconnect
                        = mDeviceDetailsPresenter.getIdRequestedForDisconnect();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "idRequestedForDisconnect :" + idRequestedForDisconnect);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId :" + deviceData.getDeviceId());
                //If multiphone is OFF, avoid icon highlight for 2 devices and if multiphone is ON,
                // avoid icon highlight for 3 devices
                if (idRequestedForDisconnect != null
                        && idRequestedForDisconnect.equals(deviceData.getDeviceId())) {
                    hfpProfileStatus = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.DLA_ID_REQUESTED_FOR_DISCONNECT_IS_NULL);
                }
                int a2dpProfileStatus = getProfileStatusFromDeviceData(deviceData,
                        PhoneHmiConstants.KEY_A2DP_PROFILE);
                int avrcpProfileStatus = getProfileStatusFromDeviceData(deviceData,
                        PhoneHmiConstants.KEY_AVRCP_PROFILE);
                if (hfpProfileStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                        || (a2dpProfileStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                        && avrcpProfileStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT)) {
                    connectionStatus = PhoneHmiConstants.ProjectionProfile.STATE_CONNECT;
                } else if (hfpProfileStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECTING
                        || a2dpProfileStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECTING
                        || avrcpProfileStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECTING) {
                    connectionStatus = PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING;
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connection status : "
                            + connectionStatus);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " isAnyProfileConnected HFPProfileStatus : " + hfpProfileStatus
                        + ", a2dpProfileStatus:" + a2dpProfileStatus
                        + ", avrcpProfileStatus:" + avrcpProfileStatus);
                mLogUtility.info(PhoneHmiLogIds.PROFILE_CONNECTED_AVRCP_STATUS, "list"
                        + avrcpProfileStatus);
                mLogUtility.info(PhoneHmiLogIds.DLA_PROFILE_CONNECTED_STATUS,
                        new Integer[]{hfpProfileStatus, a2dpProfileStatus});
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
            mLogUtility.info(PhoneHmiLogIds.PROFILE_CONNECTED_DEVICE_DATA_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isAnyProfileConnected connectionStatus : " + connectionStatus);
        mLogUtility.info(PhoneHmiLogIds.DLA_IS_ANY_PROFILE_CONNECTED, connectionStatus);
        TraceLog.exitLog();
        return connectionStatus;
    }


    /**
     * @brief Method used to check any profile status is connected or not for Eight point four inch
     * @param deviceData : Contains the device data details
     * @return boolean : Return connection status
     *                   If any one profile is connected then true otherwise false.
     */
    private boolean isAnyProfileConnectedEpf(@Nullable DeviceData deviceData) {
        TraceLog.entryLog();
        boolean isConnected;
        int profileStatus = getProfileStatusFromDeviceData(deviceData,
                PhoneHmiConstants.KEY_HFP_PROFILE);
        if (profileStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
            isConnected = true;
        } else {
            isConnected = false;
        }
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "HFP profileStatus : "
                + profileStatus + " isConnected : " + isConnected);
        if (!isConnected) {
            profileStatus = getProfileStatusFromDeviceData(deviceData,
                    PhoneHmiConstants.KEY_A2DP_PROFILE);
            int avrcpStatus = getProfileStatusFromDeviceData(deviceData,
                    PhoneHmiConstants.KEY_AVRCP_PROFILE);
            mLogUtility.info(PhoneHmiLogIds.PROFILE_CONNECTED_AVRCP_STATUS, "list"
                    + avrcpStatus);
            if (profileStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                isConnected = true;
            } else {
                // Do nothing
            }
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "BTSA profileStatus : "
                    + profileStatus + " isConnected : " + isConnected);
        }

        if (!isConnected) {
            List<Integer> supportingProjectionList =
                    ProjectionDetailsPresenter.getInstance().getSupportingProjection(deviceData);
            for (int projectionType : supportingProjectionList) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projectionType : "
                        + projectionType);
                profileStatus = getProfileStatusFromDeviceData(deviceData, projectionType);
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "Projection Profile : " + projectionType
                                + " profileStatus : " + profileStatus);
                if (profileStatus == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
                    isConnected = true;
                    break;
                } else {
                    // Do nothing
                }
            }
        }

        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "isConnected : " + isConnected);

        TraceLog.exitLog();
        return isConnected;
    }

    /**
     * @brief Method used to get the profile status from the deviceData details.
     * @param deviceData : Contains the device data details
     * @param profileType : Contains the profile type details
     * @return int : Return HFP profile connection details
     *               0 - The profile is in disconnected state
     *               1 - The profile is in connecting state
     *               2 - The profile is in connected state
     *               3 - The profile is in disconnecting state
     */
    private int getProfileStatusFromDeviceData(DeviceData deviceData, int profileType) {
        TraceLog.entryLog();
        Integer status = PhoneHmiConstants.INVALID_TYPE;
        if (deviceData != null) {
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            if (profileMap != null) {
                Integer androidProjectionStatus = profileMap.get(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getProfileStatusFromDeviceData "
                        + "androidProjectionStatus " + androidProjectionStatus);
                mLogUtility.info(PhoneHmiLogIds
                        .DLA_AA_PROJECTION_STATUS, androidProjectionStatus);
                if (deviceData.getProfileEnableStatus().get(profileType)) {
                    mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_DEVICE_LIST_ADAPTER_DEVICE_DATA_PROFILE_STATUS, deviceData.toString());
                    status = profileMap.get(profileType);
                } else if (profileType == PhoneHmiConstants.KEY_AVRCP_PROFILE
                        || profileType == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE
                        || profileType == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE
                        || (profileType == PhoneHmiConstants.KEY_HFP_PROFILE
                        && androidProjectionStatus != PhoneHmiConstants.FUNCTION_STATE_CONNECT)) {
                    //CACAQ-6431- Even if HFP or android is disabled, connection status should return
                    status = profileMap.get(profileType);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profile type:" + profileType);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Profile Map is null");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getProfileStatusFromDeviceData status : " + status);
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_DEVICE_LIST_ADAPTER_PROFILE_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method which updates the profile status
     * @param deviceData : Instance of DeviceData.
     */
    public void updateProfileStatus(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            mLogUtility.info(PhoneHmiLogIds.DLA_PROFILE_STATUS_DD, deviceData.getDeviceId());
            String deviceId = deviceData.getDeviceId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id=> "
                    + deviceId);
            int hfpConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants
                                                                             .KEY_HFP_PROFILE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                         "hfpConnectionStatus : " + hfpConnectionStatus);
            mLogUtility.info(PhoneHmiLogIds.DLA_PROFILE_STATUS_HFP, hfpConnectionStatus);
            int mediaConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants
                                                                               .KEY_A2DP_PROFILE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                         "mediaConnectionStatus : " + mediaConnectionStatus);
            mLogUtility.info(PhoneHmiLogIds.DLA_PROFILE_STATUS_MEDIA, mediaConnectionStatus);
            List<Integer> listPosition = getListPosition(deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                         "listPosition.size() : " + listPosition.size());
            mLogUtility.info(PhoneHmiLogIds.DLA_PROFILE_LIST_POSITION_SIZE, listPosition.size());
            if (mDeviceList != null) {
                for (int position : listPosition) {
                    if (position > PhoneHmiConstants.INVALID_POSITION && mDeviceList.size() > position) {
                        ListData listData = mDeviceList.get(position);
                        listData.setDeviceData(deviceData);
                        mDeviceList.set(position, listData);
                        this.notifyItemChanged(position);
                    }
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.UPDATE_DEVICE_LIST_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Devicedata is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is reload the device list with new device informations.
     * @param devicesList : Details of devices list.
     */
    public void refreshDeviceList(@NonNull List<ListData> devicesList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO,
                PhoneHmiConstants.TAG, "refreshDeviceList updated");
        mDeviceList = new ArrayList<>(devicesList);
        refreshDataInDeviceList();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to update the data in device list
     */
    private void refreshDataInDeviceList() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "refreshDataInDeviceList invoked");
        mLogUtility.info(PhoneHmiLogIds.PHONE_DLA_REFRESH_DATA_DEVICE_LIST);
        this.notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when global DND status changes.
     * @param devicesList : Details of devices list.
     */
    public void updatePhoneDndStatus(List<ListData> devicesList) {
        TraceLog.entryLog();
        if (devicesList != null) {
            if (mDeviceList != null && devicesList.size() == mDeviceList.size()) {
                for (int i = PhoneHmiConstants.START_POSITION; i < devicesList.size(); i++) {
                    ListData previousListData = mDeviceList.get(i);
                    ListData currentListData = devicesList.get(i);
                    boolean status = checkListDataWithNewListData(previousListData,
                            currentListData, i);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status : " + status);
                    if (status) {
                        sItemListener.updateDeviceList(devicesList);
                        break;
                    }
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceList is null or "
                        + "size not matched");
                if (mDeviceList != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceDataList.size(): "
                            + devicesList.size());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceList.size(): "
                            + mDeviceList.size());
                }
                sItemListener.updateDeviceList(devicesList);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceDataList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating MultiPhoneSupportStatus based on service status.
     * @param status : updated multiPhone support status
     */
    public void updateMultiPhoneSupportStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "multiPhone support status " + status);
        if (mDeviceList != null) {
            for (int i = PhoneHmiConstants.START_POSITION; i < mDeviceList.size(); i++) {
                ListData listdata = mDeviceList.get(i);
                if (listdata != null) {
                    if (listdata.getListItemIndex() == PhoneHmiConstants.DeviceListIndices
                            .DEVICE_LIST_INDEX_MULTI_PHONE_SUPPORT
                            && listdata.getMultiPhoneStatus() != status) {
                        NotifyRunnable updateMultiPhoneSupportThread
                                = new NotifyRunnable(listdata.getListItemIndex());
                        mHandler.post(updateMultiPhoneSupportThread);
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.DLA_UMPSS_DVC_LIST_NULL);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check the current list data with previous list data.
     * @param previousData : Previous list data
     * @param currentData : Current list data
     * @param index : Index of list item
     * @return boolean : Return loop break status
     */
    private boolean checkListDataWithNewListData(ListData previousData, ListData currentData,
                                                 int index) {
        TraceLog.entryLog();
        boolean isBreakLoop = false;
        int previousDataItemIndex = previousData.getListItemIndex();
        if (previousDataItemIndex == currentData.getListItemIndex()) {
            if (previousDataItemIndex
                    == PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_PAIRED_DEVICE) {
                DeviceData previousDeviceData = previousData.getDeviceData();
                DeviceData newDeviceData = currentData.getDeviceData();
                if (previousDeviceData != null && newDeviceData != null
                        && previousDeviceData.getDeviceId().equals(newDeviceData.getDeviceId())) {
                    mDeviceList.set(index, currentData);
                    HashMap<Integer, Integer> profileMap = newDeviceData.getProfileMap();
                    if (profileMap != null) {
                        Integer status = profileMap.get(PhoneHmiConstants.KEY_HFP_PROFILE);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status : " + status);
                        if (status.equals(PhoneHmiConstants.FUNCTION_ACTIVE)) {
                            NotifyRunnable checkListDataThread = new NotifyRunnable(index);
                            mHandler.post(checkListDataThread);
                        } else {
                            // Do Nothing
                        }
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "profileMap is null");
                    }
                } else {
                    isBreakLoop = true;
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Device Id null "
                            + "or not matched");
                }
            }
        } else {
            isBreakLoop = true;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "previousListData.getListItemIndex() != currentListData."
                            + "getListItemIndex()");
        }
        TraceLog.exitLog();
        return isBreakLoop;
    }

    /**
     * @brief Method which finds the list position of a particular device
     * @param deviceId : ID of the device
     * @return List&lt;Integer&gt; : Positions List of the device
     */
    @NonNull
    private List<Integer> getListPosition(String deviceId) {
        TraceLog.entryLog();
        List<Integer> listPositions = new ArrayList<>();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId : " + deviceId);
        if (mDeviceList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceList.size() : "
                    + mDeviceList.size());
            for (int index = PhoneHmiConstants.START_POSITION; index < mDeviceList.size(); index++) {
                ListData listData = mDeviceList.get(index);
                if (listData.getListItemIndex()
                        == PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_PAIRED_DEVICE) {
                    DeviceData deviceData = listData.getDeviceData();
                    if (deviceData != null) {
                        if (deviceData.getDeviceId() != null
                                && deviceData.getDeviceId().equals(deviceId)) {
                            listPositions.add(index);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "deviceData.getDeviceName() : "
                                            + deviceData.getDeviceName());
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "position : " + index);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "deviceId Not matching!! " + deviceData.getDeviceId());
                        }
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "listData.getListItemIndex() : " + listData.getListItemIndex());
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceList is null");
        }
        TraceLog.exitLog();
        return listPositions;
    }

    /**
     * @brief Method used to update the phone function icon status.
     * @param holder : Instance of the DeviceListHolder for the corresponding list item
     * @param hfpStatus : Contains the HFP Connection status like disconnected, connecting,
     *                   connected, disconnecting
     * @param deviceData : Contains device details
     * @param isConnected : Any profile connected status
     * @param androidProjectionStatus : Android projection status
     * @return int : Returns the phone icon status
     *               If HFP status is connected, then return 1
     *               If HFP status is disconnected, then return 0
     *               If HFP status is connecting, then return 0
     *               If HFP status is disconnecting, then return 1
     */
    private int updateFunctionIconStatus(@NonNull DeviceListViewHolder holder, int hfpStatus,
                                         DeviceData deviceData, boolean isConnected, int androidProjectionStatus) {
        TraceLog.entryLog();
        boolean isClickable;
        Float alphaValue;
        int status = hfpStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateFunctionIconStatus hfpStatus: "
                + hfpStatus + " isConnected: " + isConnected + " androidProjectionStatus: " + androidProjectionStatus);

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateFunctionIconStatus deviceData " + deviceData.toString());
        mLogUtility.info(PhoneHmiLogIds.DLA_UPDATE_FUNCTION_ICON_PROFILE_STATUS,
                new Integer[]{hfpStatus, androidProjectionStatus});
        if (deviceData.getProfileEnableStatus() != null
                && !(deviceData.getProfileEnableStatus().get(PhoneHmiConstants.KEY_HFP_PROFILE))) {
            //Background gets changed when phone is connected state
            // CACDF-156499 : Highlight HFP icon when HFP is connected
            // and AA is in disconnected or connecting state.
            if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                    && (androidProjectionStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT
                    || androidProjectionStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECTING)) {
                status = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
                holder.mLinearLayoutPhone.setSelected(true);
                holder.mLinearLayoutPhone.setActivated(true);
            } else {
                holder.mLinearLayoutPhone.setSelected(false);
                // if any profile is connected then change the function icon as available state
                if (isConnected) {
                    status = PhoneHmiConstants.FUNCTION_AVAILABLE;
                    holder.mLinearLayoutPhone.setActivated(true);
                } else {
                    holder.mLinearLayoutPhone.setActivated(false);
                    status = PhoneHmiConstants.FUNCTION_DISABLED;
                }
            }

            isClickable = true;
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_dnd_mode_enable_alpha_value);

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateFunctionIconStatus else case");
            if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECTING) {
                if (isConnected) {
                    status = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
                } else {
                    status = PhoneHmiConstants.FUNCTION_DISABLED;
                }
                alphaValue = PhoneUtilities.getFloatFromId(mContext,
                        R.dimen.fragment_dnd_mode_disable_alpha_value);
                isClickable = false;
            } else if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECTING) {
                status = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
                alphaValue = PhoneUtilities.getFloatFromId(mContext,
                        R.dimen.fragment_dnd_mode_disable_alpha_value);
                isClickable = false;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateFunctionIconStatus else case 2");
                isClickable = true;
                alphaValue = PhoneUtilities.getFloatFromId(mContext,
                        R.dimen.fragment_dnd_mode_enable_alpha_value);
                //Background gets changed when phone is connected state
                if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                        && (androidProjectionStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT
                        || androidProjectionStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECTING)) {
                    holder.mLinearLayoutPhone.setSelected(true);
                    holder.mLinearLayoutPhone.setActivated(true);
                } else {
                    holder.mLinearLayoutPhone.setSelected(false);
                    status = PhoneHmiConstants.FUNCTION_AVAILABLE;
                }
                if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT && isConnected) {
                    status = PhoneHmiConstants.FUNCTION_AVAILABLE;
                    holder.mLinearLayoutPhone.setActivated(true);
                } else if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT && !isConnected) {
                    holder.mLinearLayoutPhone.setActivated(false);
                    status = PhoneHmiConstants.FUNCTION_DISABLED;
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateFunctionIconStatus hfpStatus :" + hfpStatus);
                }
            }
        }

        if (!mListEnableStatus) {
            isClickable = false;
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.fragment_dnd_mode_disable_alpha_value);
        } else {
            // Do nothing
        }

        int profileStatusAndroidAuto = getProfileStatusFromDeviceData(deviceData,
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
        boolean dndStatus = deviceData.getDndStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "dndStatus : " + dndStatus
                        + " androidAutoProfileStatus" + profileStatusAndroidAuto);
        //CACDF-28616 - Android auto connect status is checked for dnd icon.
        if (dndStatus && profileStatusAndroidAuto != PhoneHmiConstants.FUNCTION_STATE_CONNECT
                && (hfpStatus == PhoneHmiConstants.FUNCTION_ACTIVE
                || hfpStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECTING)) {
            status = PhoneHmiConstants.FUNCTION_DND_MODE;
        }
        if (deviceData.getChargeOnlyMode()) {
            isClickable = true;
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.fragment_dnd_mode_enable_alpha_value);
        }
        mLogUtility.info(PhoneHmiLogIds.DLA_UPDATE_FUNCTION_ICON_STATUS, status);
        holder.mLinearLayoutPhone.setClickable(isClickable);
        holder.mPhoneStatus.setAlpha(alphaValue);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method which sets visibility of function icons depends on function support.
     *        If a device does not support a function then the function icon will not be displayed
     *        in the functions Panel.
     * @param deviceData : Instance of DeviceData.
     * @param holder : Instance of the DeviceListViewHolder for the corresponding list item
     */
    private void setFunctionIconVisibility(DeviceData deviceData,
                                           @NonNull DeviceListViewHolder holder) {
        TraceLog.entryLog();
        if (deviceData != null) {
            List<Integer> supportingProfilesList = deviceData.getSupportingProfiles();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "supportingProfilesList : "
                    + supportingProfilesList);
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_DEVICE_LIST_ADAPTER_SET_VISIBILITY_PROFILE_LIST, supportingProfilesList
                    .toString());
            int phoneStatusVisibility;
            phoneStatusVisibility = getProfileVisibility(supportingProfilesList,
                    PhoneHmiConstants.KEY_HFP_PROFILE);
            holder.mPhoneStatus.setVisibility(phoneStatusVisibility);
            if (phoneStatusVisibility == View.VISIBLE) {
                holder.mLinearLayoutPhone.setVisibility(View.VISIBLE);
            } else {
                holder.mLinearLayoutPhone.setVisibility(View.INVISIBLE);
            }
            int mediaStatusVisibility;
            mediaStatusVisibility = getProfileVisibility(supportingProfilesList,
                    PhoneHmiConstants.KEY_A2DP_PROFILE);
            holder.mMediaStatus.setVisibility(mediaStatusVisibility);
            if (mediaStatusVisibility == View.VISIBLE) {
                holder.mLinearLayoutMedia.setVisibility(View.VISIBLE);
            } else {
                holder.mLinearLayoutMedia.setVisibility(View.INVISIBLE);
            }
            int projectionStatusVisibility;
            projectionStatusVisibility = getProfileVisibility(
                    supportingProfilesList, PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
            holder.mProjectionStatusAndroid.setVisibility(projectionStatusVisibility);
            if (projectionStatusVisibility != View.VISIBLE) {
                projectionStatusVisibility = getProfileVisibility(
                        supportingProfilesList, PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
                holder.mProjectionStatus.setVisibility(projectionStatusVisibility);
                holder.mProjectionStatusAndroid.setVisibility(View.GONE);
            }
            if (projectionStatusVisibility != View.VISIBLE) {
                projectionStatusVisibility = getProfileVisibility(
                        supportingProfilesList, PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
                holder.mProjectionStatus.setVisibility(projectionStatusVisibility);
                holder.mProjectionStatusAndroid.setVisibility(View.GONE);
            }

            //Background gets changed when projection is connected state
            if (projectionStatusVisibility == View.VISIBLE) {
                holder.mLinearLayoutProjection.setVisibility(View.VISIBLE);
            } else {
                holder.mLinearLayoutProjection.setVisibility(View.INVISIBLE);
            }


            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projectionStatusVisible : "
                    + projectionStatusVisibility);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the visibility of profiles based on the supporting profiles list.
     * @param supportingProfilesList : Contains the supporting profiles list.
     * @param profileType : Contains the profile type.
     * @return int : Returns the visibility of profile icon.
     *              If visible, then return 0
     *              If not visible is disconnected, then return 8
     */
    private int getProfileVisibility(@Nullable List<Integer> supportingProfilesList, int profileType) {
        TraceLog.entryLog();
        int statusVisible = View.GONE;
        if (supportingProfilesList != null) {
            mLogUtility.info(PhoneHmiLogIds.DLA_GET_PROFILE_SUPPORTED_LIST, supportingProfilesList.toString());
            if (supportingProfilesList.contains(profileType)) {
                statusVisible = View.VISIBLE;
            } else {
                // Do nothing
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "supportingProfilesList is null");
        }
        mLogUtility.info(PhoneHmiLogIds.DLA_GET_PROFILE_VISIBILITY, new Integer[]{profileType, statusVisible});
        TraceLog.exitLog();
        return statusVisible;
    }

    /**
     * @brief Method for updating the highlight of list item.
     * @param view : selected item view.
     */
    public void updateHighlight(View view) {
        TraceLog.entryLog();
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
        if (view != null) {
            view.setBackground(PhoneUtilities.getDrawableResource(mContext,
                    PhoneDrawableConstants.BACKGROUND_SECONDARY_SELECTOR));
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Item view is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to check the status of current list.
     * @param enableStatus : True if device list in connected or disconnected state false if device
     *                    is in connecting or disconnecting state.
     */
    public void changeEnableStatus(boolean enableStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DLA_CHANGE_ENABLE_STATUS, enableStatus);
        if (mDeviceList != null && mDeviceDetailsPresenter != null) {
            if (mDeviceDetailsPresenter.getConnectionRequestedDevice() != null
                    && !mDeviceDetailsPresenter.getConnectionRequestedDevice().isEmpty()) {
                mListEnableStatus = enableStatus;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "List enable status " + mListEnableStatus);
                mLogUtility.info(PhoneHmiLogIds.DLA_LIST_ENABLE_STATUS, mListEnableStatus);
                if (!mListEnableStatus) {
                    mListEnableStatus = true;
                } else {
                    // Do nothing
                }
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "getConnectionRequestedDevice() is null");
            }
            refreshDataInDeviceList();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mDeviceList or mDeviceDetailsPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear the list item cursor ring.
     */
    public void invalidateItemView() {
        mScrollStatus = false;
        mLogUtility.info(PhoneHmiLogIds.INVALIDATE_DEVICE_LIST_INDEX, mSelectedItemPosition);
        notifyItemChanged(mSelectedItemPosition);
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
    }

    /**
     * @brief This is the view holder class for paired device list.
     */
    public class DeviceListViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener, SwitchCompat.OnCheckedChangeListener, View.OnTouchListener,
            ProjectionSwitchConnectionPopupHandler.ProjectionSwitchInterface {

        /**
         * Layout to set device list.
         */
        private final RelativeLayout mRelativeLayoutDevicelist;

        /**
         * Text view  to set  device name.
         */
        private final TextView mTextViewDeviceName;

        /**
         * Text view   to set  device  connection status.
         */
        private final TextView mTextViewDeviceStatus;

        /**
         * Relative layout  to navigate  device settings.
         */
        private final RelativeLayout mRelativeLayoutDeviceSettings;

        /**
         * Multi state button   to set phone status.
         */
        private final MultiStateButton mPhoneStatus;

        /**
         * Multi state button   to set projection status.
         */
        private final MultiStateButton mProjectionStatus;

        /**
         * Multi state button   to set projection status.
         */
        private final MultiStateButton mProjectionStatusAndroid;

        /**
         * Multi state button   to set media status.
         */
        private final MultiStateButton mMediaStatus;


        /**
         * Image view  to set favorites.
         */
        private final ImageView mFavoriteIcon;

        /**
         * Layout  to set device list.
         */
        private final LinearLayout mLinearLayoutDeviceListItem;

        /**
         * Layout  to set media.
         */
        private final LinearLayout mLinearLayoutMedia;

        /**
         *Layout  to set  phone.
         */
        private final LinearLayout mLinearLayoutPhone;

        /**
         * Layout  to set projection.
         */
        private final LinearLayout mLinearLayoutProjection;

        /**
         * Image view for showing connecting dots.
         */
        private final ImageView mTextViewDeviceStatusDot;

        /**
         * Image view for showing settings gear icon.
         */
        private final ImageView mImageViewSettingsIcon;

        /**
         * Layout  to set device status
         */
        private final ConstraintLayout mLinearLayoutStatus;



        /**
         * @brief This is the view holder class for paired device list.
         */
        public DeviceListViewHolder(View view) {
            super(view);
            mTextViewDeviceName = view.findViewById(R.id.text_view_device_name);
            mTextViewDeviceStatus = view.findViewById(R.id.text_view_device_status);
            mTextViewDeviceStatusDot = view.findViewById(R.id.image_dots);
            mLinearLayoutStatus = view.findViewById(R.id.linear_layout_device_status);
            mPhoneStatus = view.findViewById(R.id.multistate_button_phone_status);
            mRelativeLayoutDeviceSettings = view.findViewById(R.id.relative_layout_phone_settings);
            mMediaStatus = view.findViewById(R.id.multistate_button_bluetooth_media_status);
            mProjectionStatus = view.findViewById(R.id.multistate_button_projection_status);
            mProjectionStatusAndroid = view.findViewById(R.id.multistate_button_projection_status_android);
            mFavoriteIcon = view.findViewById(R.id.image_button_favorite);
            mRelativeLayoutDevicelist = view.findViewById(R.id.relative_layout_settings_list_item);
            mLinearLayoutDeviceListItem = view.findViewById(R.id.linear_layout_device_list_item);
            mLinearLayoutPhone = view.findViewById(R.id.linear_layout_phone);
            mLinearLayoutMedia = view.findViewById(R.id.linear_layout_media);
            mLinearLayoutProjection = view.findViewById(R.id.linear_layout_projection);
            mImageViewSettingsIcon = view.findViewById(R.id.image_button_phone_settings);
            //code smell fix
            setListener();
        }

        /**
         * @brief Method used to add listener .
         */
        private void setListener() {
            TraceLog.entryLog();
            if (mRelativeLayoutDevicelist != null) {
                mRelativeLayoutDevicelist.setAddStatesFromChildren(true);
                mRelativeLayoutDevicelist.setOnTouchListener(this);
                setRootView(mRelativeLayoutDevicelist);
                setCommonSelector();
            }

            if (mPhoneStatus != null) {
                mPhoneStatus.setClickable(false);
                if (!PhoneUtilities.isEightPointFour(mContext)) {
                    mPhoneStatus.setDrawableImage(PhoneUtilities.getDrawableLocalResource(mContext,
                            PhoneDrawableConstants.Selector.SELECTOR_BTN_PHONE_FUNCTION));
                } else {
                    mPhoneStatus.setDrawableImage(PhoneUtilities.getDrawableLocalResource(mContext,
                            PhoneDrawableConstants.Selector.SELECTOR_BTN_PHONE_FUNCTION_EPF));
                }

            }
            if (mLinearLayoutPhone != null) {
                mLinearLayoutPhone.setOnClickListener(this);
                mLinearLayoutPhone.setOnTouchListener(this);
            }

            if (mMediaStatus != null) {
                mMediaStatus.setClickable(false);
                if (!PhoneUtilities.isEightPointFour(mContext)) {
                    mMediaStatus.setDrawableImage(PhoneUtilities.getDrawableLocalResource(mContext,
                            PhoneDrawableConstants.Selector.SELECTOR_BTN_MEDIA_FUNCTION));
                } else {
                    mMediaStatus.setDrawableImage(PhoneUtilities.getDrawableLocalResource(mContext,
                            PhoneDrawableConstants.Selector.SELECTOR_BTN_MEDIA_FUNCTION_EPF));
                }
            }
            if (mLinearLayoutMedia != null) {
                mLinearLayoutMedia.setOnClickListener(this);
                mLinearLayoutMedia.setOnTouchListener(this);
            }

            if (mProjectionStatus != null && mProjectionStatusAndroid != null) {
                mProjectionStatus.setClickable(false);
                mProjectionStatusAndroid.setClickable(false);
                mProjectionStatus.setVisibility(View.GONE);
                mProjectionStatusAndroid.setVisibility(View.VISIBLE);
            }
            if (mLinearLayoutProjection != null) {
                mLinearLayoutProjection.setOnClickListener(this);
                mLinearLayoutProjection.setOnTouchListener(this);
            }

            if (mRelativeLayoutDeviceSettings != null) {
                mRelativeLayoutDeviceSettings.setOnClickListener(this);
                mRelativeLayoutDeviceSettings.setOnTouchListener(this);
            }
            if (mLinearLayoutDeviceListItem != null) {
                mLinearLayoutDeviceListItem.setOnTouchListener(this);
                mLinearLayoutDeviceListItem.setOnClickListener(this);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Grey out and disable click event for settings icon based on param
         * @param isClickable : true if settings should be accessible
         */
        public void updateSettingsIcon(boolean isClickable) {
            float alphaValue = PhoneHmiConstants.AlphaValue.ACTIVE;
            if (!isClickable) {
                alphaValue = PhoneHmiConstants.AlphaValue.GRAYED_OUT;
            }
            mImageViewSettingsIcon.setAlpha(alphaValue);
            mRelativeLayoutDeviceSettings.setClickable(isClickable);
        }

        /**
         * @brief Method to handle global DND switch on or off case.
         * @param buttonView : Variable to hold button view.
         * @param isChecked : True when global DND is ON or else false.
         */
        @Override
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "UIComponent : " + buttonView.getId());
            int position = getAdapterPosition();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position : " + position + " check_val:"
                    + isChecked);
            if (mDeviceList != null && position > PhoneHmiConstants.INVALID_POSITION
                    && mDeviceList.size() > position) {
                ListData listData = mDeviceList.get(position);
                if (listData != null) {
                    switch (listData.getListItemIndex()) {
                        case PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_DO_NOT_DISTURB:

                            break;

                        case PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_MULTI_PHONE_SUPPORT:

                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled index : "
                                    + position);
                            break;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listData is null");
                }

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid position");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle device list clicks.
         * @param view : variable to hold view
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "UIComponent : " + view.getId());
            int position = getAdapterPosition();
            mLogUtility.info(PhoneHmiLogIds.DLA_ON_CLICK, position);
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - position : " + position);
            if (mDeviceList != null && position > PhoneHmiConstants.INVALID_POSITION
                    && mDeviceList.size() > position) {
                ListData listData = mDeviceList.get(position);
                if (listData != null) {
                    mLogUtility.warn(PhoneHmiLogIds.DLA_ON_CLICK_INDEX, listData.getListItemIndex());
                    switch (listData.getListItemIndex()) {
                        case PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_DO_NOT_DISTURB:
                        case PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_MULTI_PHONE_SUPPORT:
                            //Do nothing
                            break;

                        case PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_PAIRED_DEVICE:
                            onClickPairedDeviceItem(view.getId(), listData);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled index : "
                                    + position);
                            mLogUtility.warn(PhoneHmiLogIds.DLA_ON_CLICK_UNHANDLED, position);
                            break;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listData is null");
                    mLogUtility.warn(PhoneHmiLogIds.DLA_ON_CLICK_LIST_DATA_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid position");
                mLogUtility.warn(PhoneHmiLogIds.DLA_ON_CLICK_INVALID_POSITION);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle the click of paired device list item.
         * @param id : Contains the view id
         * @param listData : Contains the Device list item instance
         */
        private void onClickPairedDeviceItem(int id, @NonNull ListData listData) {
            TraceLog.entryLog();
            mLogUtility.info(PhoneHmiLogIds.DLA_ON_CLICK_PAIRED_DEVICE_ITEM, id);
            DeviceData deviceData = listData.getDeviceData();
            if (deviceData != null) {
                boolean isTempDevice = false;
                if (PhoneUtilities.isTempDevice(deviceData)
                        || deviceData.getDeviceType() == PhoneHmiConstants.DEVICE_TEMP) {
                    isTempDevice = true;
                }
                mLogUtility.info(PhoneHmiLogIds.DLA_ON_CLICK_PAIRED_DEVICE_ITEM_DEVICE_IS_TEMP_DEVICE, isTempDevice);
                mLogUtility.info(PhoneHmiLogIds.DLA_ON_CLICK_PAIRED_DEVICE_ITEM_DEVICE, deviceData.getDeviceId());
                if (id == R.id.multistate_button_phone_status || id == R.id.linear_layout_phone) {
                    //click action of both icon and enclosing layout considered
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - Phone icon click");
                    functionIconClick(deviceData);

                } else if (id == R.id.multistate_button_bluetooth_media_status || id == R.id.linear_layout_media) {
                    //click action of both icon and enclosing layout considered
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - Audio icon click");
                    mediaFunctionIconClick(deviceData);

                } else if (id == R.id.multistate_button_projection_status
                        || id == R.id.linear_layout_projection
                        || id == R.id.multistate_button_projection_status_android) {
                    //click action of both icon and enclosing layout considered
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - Projection icon click");

                    projectionFunctionIconClick(deviceData, listData.getProjectionProfileType());

                } else if (id == R.id.relative_layout_phone_settings) {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - Device Settings click");
                    sItemListener.onClickDeviceSettings(listData);

                } else if (id == R.id.linear_layout_device_list_item && !isTempDevice) {
                    // CACDF-132353 : Pressing the temporary device name or anywhere on the
                    // line item will have no actions except for pressing the CP/AA icon
                    //FRCR-1424:Disable device name click for type 2 temporary device
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - Device Name click");
                    sItemListener.onClickDeviceName(listData);

                } else if (id == R.id.relative_layout_settings_list_item) {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - Device list item click");
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled button click");
                    mLogUtility.info(PhoneHmiLogIds.DLA_ON_CLICK_PAIRED_DEVICE_ITEM_UNHANDLED);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                mLogUtility.warn(PhoneHmiLogIds.DLA_ON_CLICK_PAIRED_DEVICE_ITEM_DEVICE_DATA_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle device list function icon clicks. On clicking the device function
         *        icon, it will be informed to the DeviceList fragment to update the screen.
         * @param deviceData : Contains device details
         */
        private void functionIconClick(@NonNull DeviceData deviceData) {
            TraceLog.entryLog();
            checkForSwitchConnPopupForHfpIconClick(deviceData);
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to get
         * @param deviceData : Instance of Device Data.
         */
        private void handleFunctionIconClick(@NonNull DeviceData deviceData) {
            TraceLog.entryLog();
            int state = getButtonState(PhoneHmiConstants.FUNCTION_PHONE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleFunctionIconClick:state" + state);
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_DEVICE_LIST_ADAPTER_FUNCTIONICONCLICK_STATE, state);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData : " + deviceData);
            if (state == PhoneHmiConstants.FUNCTION_AVAILABLE) {
                mDeviceSettingsPresenter.changeProfileEnableStatus(deviceData.getDeviceId(),
                        PhoneHmiConstants.KEY_HFP_PROFILE, true, false);
                sItemListener.onClickDeviceList(deviceData, PhoneHmiConstants.FUNCTION_PHONE,
                        PhoneHmiConstants.FUNCTION_STATE_CONNECT);
            } else if (state == PhoneHmiConstants.FUNCTION_ACTIVE
                    || state == PhoneHmiConstants.FUNCTION_DND_MODE) {
                sItemListener.onClickDeviceList(deviceData,
                        PhoneHmiConstants.FUNCTION_PHONE, PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
            } else if (state == PhoneHmiConstants.FUNCTION_CHARGING) {
                sItemListener.onClickDeviceList(deviceData,
                        PhoneHmiConstants.FUNCTION_PHONE, PhoneHmiConstants.FUNCTION_CHARGING);
            } else if (state == PhoneHmiConstants.FUNCTION_DISABLED) {
                mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_ADAPTER_PHONE_ICON_DEVICE_ID,
                        deviceData.getDeviceId(),
                        "Phone Icon deviceId: " + deviceData.getDeviceId());
                TraceLog.log(PhoneHmiConstants.TAG, "Phone Icon deviceId: " + deviceData.getDeviceId());
                mDeviceSettingsPresenter.changeProfileEnableStatus(deviceData.getDeviceId(),
                        PhoneHmiConstants.KEY_HFP_PROFILE, true, false);
                sItemListener.onClickDeviceList(deviceData, PhoneHmiConstants.FUNCTION_PHONE,
                        PhoneHmiConstants.FUNCTION_STATE_CONNECT);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid state : " + state);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to check if switch projection popup need to show if
         * @param deviceData : Instance of Device data.
         */
        private void checkForSwitchConnPopupForHfpIconClick(@NonNull DeviceData deviceData) {
            TraceLog.entryLog();
            int connectionStatusForCarplay = deviceData.getProfileMap().get(PhoneHmiConstants
                    .KEY_CAR_PLAY_PROFILE);
            int connectionStatusForAndroidAuto = deviceData.getProfileMap().get(PhoneHmiConstants
                    .KEY_ANDROID_AUTO_PROFILE);
            int activeProfile = ProjectionDetailsPresenter.getInstance().getActiveProjectionProfile();
            TraceLog.log(PhoneHmiConstants.TAG, "connectionStatusForCarplay: "
                    + connectionStatusForCarplay + "connectionStatusForAndroidAuto:"
                    + connectionStatusForAndroidAuto + "activeProfile: " + activeProfile);
            mLogUtility.info(PhoneHmiLogIds.DLA_CHECK_FOR_SWITCH_CONN_POPUP_HFP_CLICK);
            if (mDeviceDetailsPresenter.isAnyProjectionActive()
                    && activeProfile != DeviceConstants.PROFILE_CAR_LIFE
                    && (connectionStatusForAndroidAuto != PhoneHmiConstants.FUNCTION_STATE_CONNECT
                    && connectionStatusForCarplay != PhoneHmiConstants.FUNCTION_STATE_CONNECT)) {
                showSwitchConnectionPopup(PhoneHmiConstants
                        .ProjectionSwitchStatus.HFP_ICON_CLICK);
            } else {
                handleFunctionIconClick(deviceData);
            }
            TraceLog.exitLog();
        }


        /**
         * @brief Method to get active projection device id
         * @return device id of the active projection device will be returned.
         */
        private String getActiveProjectionDeviceId() {
            TraceLog.entryLog();
            String deviceId = PhoneHmiConstants.EMPTY_LIST_ITEM_NAME;
            List<DeviceData> deviceDataListCarplay = mDeviceDetailsPresenter
                    .getConnectedDevices(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
            if (deviceDataListCarplay != null && !deviceDataListCarplay.isEmpty()) {
                deviceId = deviceDataListCarplay.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceId();
            }

            if (deviceId.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)) {
                List<DeviceData> deviceDataListAndroidAuto = mDeviceDetailsPresenter
                        .getConnectedDevices(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
                if (deviceDataListAndroidAuto != null && !deviceDataListAndroidAuto.isEmpty()) {
                    deviceId = deviceDataListAndroidAuto
                            .get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceId();
                }
            }

            //Fix for switch popup not shown for carlife.
            if (deviceId.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)) {
                List<DeviceData> deviceDataListCarlife = mDeviceDetailsPresenter
                        .getConnectedDevices(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
                if (deviceDataListCarlife != null && !deviceDataListCarlife.isEmpty()) {
                    deviceId = deviceDataListCarlife
                            .get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceId();
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "getActiveProjectionDeviceId deviceId : " + deviceId);
            mLogUtility.info(PhoneHmiLogIds.ACTIVE_PROJ_DEVICE_ID, deviceId);
            TraceLog.exitLog();
            return deviceId;
        }

        /**
         * @brief Method to handle device list function icon clicks. On clicking the device function
         *        icon, it will be informed to the DeviceList fragment to update the screen.
         * @param deviceData : Contains device details
         */
        private void mediaFunctionIconClick(@NonNull DeviceData deviceData) {
            TraceLog.entryLog();
            checkForSwitchConnPopupForMediaIcon(deviceData);
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to check if Switch connection popup need to show.
         * @param deviceData : Instance of DeviceData.
         */
        private void checkForSwitchConnPopupForMediaIcon(@NonNull DeviceData deviceData) {
            TraceLog.entryLog();
            int connectionStatusForCarplay = deviceData.getProfileMap().get(PhoneHmiConstants
                    .KEY_CAR_PLAY_PROFILE);
            int connectionStatusForAndroidAuto = deviceData.getProfileMap().get(PhoneHmiConstants
                    .KEY_ANDROID_AUTO_PROFILE);
            int carlifeConnectedDevices = mDeviceDetailsPresenter.getConnectedDeviceCount(
                    PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
            TraceLog.log(PhoneHmiConstants.TAG, "connectionStatusForCarplay "
                    + connectionStatusForCarplay + "connectionStatusForAndroidAuto"
                    + connectionStatusForAndroidAuto + "Carlife connected device count"
                    + carlifeConnectedDevices);

            // Check any projection connection is active or not
            if (!mDeviceDetailsPresenter.isAnyProjectionActive()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "no projection active");
                handleMediaIconClick(deviceData);
            } else {
                mLogUtility.info(PhoneHmiLogIds.BTSA_REQUESTED_PROFILE_DEVICE_ID, deviceData
                        .getDeviceId());
                if (!getActiveProjectionDeviceId().equals(deviceData.getDeviceId())) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "projection active on different device");
                    // CACPG-9119 : When User select BTSA icon of any device other than
                    // the device having active projection,
                    // It is required to request BTSA connection for that device.
                    //CACAQ-9253 : To Support Projection and BTSA at same time
                    boolean isWirelessCpActiveAndHasWifiMode = ProjectionDetailsPresenter.getInstance()
                            .isWirelessCpWifeModeSupportedDeviceActive();
                    int btsaStatus = deviceData.getProfileMap().get(PhoneHmiConstants
                            .KEY_A2DP_PROFILE);
                    //If BTSA is in connected state, we dont need to show switch popup
                    TraceLog.log(PhoneHmiConstants.TAG, "isWirelessCpActiveAndHasWifiMode "
                            + isWirelessCpActiveAndHasWifiMode + "btsa Status: " + btsaStatus);
                    if (btsaStatus != PhoneHmiConstants.FUNCTION_STATE_CONNECT
                            && isWirelessCpActiveAndHasWifiMode) {
                        //CACAQ-9253 - Need to show switch popup if wireless CP have 2.4 Ghz
                        showSwitchConnectionPopup(PhoneHmiConstants.ProjectionSwitchStatus
                                .MEDIA_ICON_CLICK);
                    } else {
                        handleMediaIconClick(deviceData);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "projection active on requested device");
                    // CACAQ-9119: When User select BTSA icon of any device having active projection (CP/ AA),
                    // it is required to request BTSA connection for that device and stop projection profile connection
                    //Fix for carlife.
                    int btsaStatus = deviceData.getProfileMap().get(PhoneHmiConstants
                            .KEY_A2DP_PROFILE);
                    int activeProjectionProfile = ProjectionDetailsPresenter.getInstance()
                            .getActiveProjectionProfile();
                    if (btsaStatus != PhoneHmiConstants.FUNCTION_STATE_CONNECT
                            && activeProjectionProfile == DeviceConstants.PROFILE_CAR_LIFE) {
                        //CACAQ-5202 - carlife changes
                        showSwitchConnectionPopup(PhoneHmiConstants.ProjectionSwitchStatus
                                .MEDIA_ICON_CLICK);
                    } else {
                        handleMediaIconClick(deviceData);
                    }

                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle media icon click
         * @param deviceData : Instance of DeviceData.
         */
        private void handleMediaIconClick(@NonNull DeviceData deviceData) {
            int state = getButtonState(PhoneHmiConstants.FUNCTION_MEDIA);
            if (state == PhoneHmiConstants.FUNCTION_AVAILABLE) {
                mDeviceSettingsPresenter.changeProfileEnableStatus(deviceData.getDeviceId(),
                        PhoneHmiConstants.KEY_A2DP_PROFILE, true, false);
                sItemListener.onClickAudioIcon(deviceData,
                        PhoneHmiConstants.FUNCTION_MEDIA, PhoneHmiConstants.FUNCTION_STATE_CONNECT);
            } else if (state == PhoneHmiConstants.FUNCTION_ACTIVE) {
                sItemListener.onClickAudioIcon(deviceData,
                        PhoneHmiConstants.FUNCTION_MEDIA, PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
            } else if (state == PhoneHmiConstants.FUNCTION_CHARGING) {
                sItemListener.onClickAudioIcon(deviceData,
                        PhoneHmiConstants.FUNCTION_MEDIA, PhoneHmiConstants.FUNCTION_CHARGING);
            } else if (state == PhoneHmiConstants.FUNCTION_DISABLED) {

                mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_ADAPTER_MEDIA_ICON_DEVICE_ID,
                        deviceData.getDeviceId(),
                        "Media Icon deviceId: " + deviceData.getDeviceId());
                TraceLog.log(PhoneHmiConstants.TAG, "Media Icon deviceId: " + deviceData.getDeviceId());
                mDeviceSettingsPresenter.changeProfileEnableStatus(deviceData.getDeviceId(),
                        PhoneHmiConstants.KEY_A2DP_PROFILE, true, false);
                sItemListener.onClickAudioIcon(deviceData,
                        PhoneHmiConstants.FUNCTION_MEDIA, PhoneHmiConstants.FUNCTION_STATE_CONNECT);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid state : " + state);
            }
        }

        /**
         * @brief Method to handle device list projection function icon clicks.
         *        On clicking the device function icon, it will be informed to the DeviceList
         *        fragment to update the screen.
         * @param deviceData : Contains device details
         * @param projectionProfileType : Contains the projection profile type
         */
        private void projectionFunctionIconClick(@NonNull DeviceData deviceData, int projectionProfileType) {
            TraceLog.entryLog();
            checkForSwitchConnPopupForProjectionClick(deviceData, projectionProfileType);
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to check if projection switch connection popup need to show.
         * @param deviceData : Instance of DeviceData.
         * @param projectionProfileType : Projection profile type.
         */
        private void checkForSwitchConnPopupForProjectionClick(@NonNull DeviceData deviceData,
                                                               int projectionProfileType) {
            TraceLog.entryLog();
            int connectionStatusForCarplay = deviceData.getProfileMap().get(PhoneHmiConstants
                    .KEY_CAR_PLAY_PROFILE);
            int connectionStatusForAndroidAuto = deviceData.getProfileMap().get(PhoneHmiConstants
                    .KEY_ANDROID_AUTO_PROFILE);
            TraceLog.log(PhoneHmiConstants.TAG, "connectionStatusForCarplay "
                    + connectionStatusForCarplay + "connectionStatusForAndroidAuto"
                    + connectionStatusForAndroidAuto);

            if (mDeviceDetailsPresenter.isAnyProjectionActive()
                    && (connectionStatusForAndroidAuto != PhoneHmiConstants.FUNCTION_STATE_CONNECT
                    &&  connectionStatusForCarplay != PhoneHmiConstants.FUNCTION_STATE_CONNECT)) {
                showSwitchConnectionPopup(PhoneHmiConstants
                        .ProjectionSwitchStatus.PROJECTION_ICON_CLICK);
            } else {
                handleProjectionIconClick(deviceData, projectionProfileType);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle projection icon click.
         * @param deviceData : Instance of DeviceData.
         * @param projectionProfileType : Projection profile type.
         */
        private void handleProjectionIconClick(@NonNull DeviceData deviceData, int
                projectionProfileType) {
            TraceLog.entryLog();
            int state = getButtonState(PhoneHmiConstants.FUNCTION_PROJECTION);
            int connectionManagerId = deviceData.getConnectionManagerDevId();
            String deviceId = deviceData.getDeviceId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "deviceId = [" + deviceId
                    + "], connectionManagerId = [" + connectionManagerId
                    + "], projectionProfileType = [" + projectionProfileType + "]");
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_ADAPTER_PROJECTION_ICON_CLICK,
                    new Integer[]{connectionManagerId, projectionProfileType},
                    "deviceId = [" + deviceId + "]");
            if (state == PhoneHmiConstants.ProjectionStatus.STATE_AVAILABLE) {
                mDeviceSettingsPresenter.changeProfileEnableStatus(deviceData.getDeviceId(),
                        projectionProfileType, true, false);
                sItemListener.onClickProjectionIcon(deviceData, PhoneHmiConstants.FUNCTION_PROJECTION,
                        PhoneHmiConstants.ProjectionProfile.STATE_CONNECT, projectionProfileType);
            } else if (state == PhoneHmiConstants.ProjectionStatus.STATE_ACTIVE) {
                sItemListener.onClickProjectionIcon(deviceData, PhoneHmiConstants.FUNCTION_PROJECTION,
                        PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT, projectionProfileType);
            } else if (state == PhoneHmiConstants.FUNCTION_CHARGING) {
                sItemListener.onClickProjectionIcon(deviceData, PhoneHmiConstants.FUNCTION_PROJECTION,
                        PhoneHmiConstants.FUNCTION_CHARGING, projectionProfileType);
            } else if (state == PhoneHmiConstants.FUNCTION_DISABLED) {

                mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_ADAPTER_PROJECTION_ICON_DEVICE_ID,
                        deviceData.getDeviceId(),
                        "Projection Icon deviceId: " + deviceData.getDeviceId());
                TraceLog.log(PhoneHmiConstants.TAG, "Projection Icon deviceId: " + deviceData.getDeviceId());
                mDeviceSettingsPresenter.changeProfileEnableStatus(deviceData.getDeviceId(),
                        projectionProfileType, true, false);
                sItemListener.onClickProjectionIcon(deviceData, PhoneHmiConstants.FUNCTION_PROJECTION,
                        PhoneHmiConstants.ProjectionProfile.STATE_CONNECT, projectionProfileType);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid state : " + state);
                mLogUtility.info(PhoneHmiLogIds.DLA_HANDLE_PROJECTION_ICON_CLICK_INVALID_STATE, state);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method which returns the current state of a function status
         * @param functionType : The type of the function Phone/Media/Projection
         * @return int : Current state of the function
         */
        public int getButtonState(int functionType) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "functionType : " + functionType);
            int state = PhoneHmiConstants.FUNCTION_DISABLED;

            switch (functionType) {
                case PhoneHmiConstants.FUNCTION_PHONE:
                    state = PhoneCustomStateConverter.getFunctionIconState(mContext,
                            mPhoneStatus.getCustomAttribute());
                    break;

                case PhoneHmiConstants.FUNCTION_MEDIA:
                    state = PhoneCustomStateConverter.getFunctionIconState(mContext,
                            mMediaStatus.getCustomAttribute());
                    break;

                case PhoneHmiConstants.FUNCTION_PROJECTION:
                    if (mProjectionStatusAndroid != null && mProjectionStatus !=  null) {
                        if (mProjectionStatus.getVisibility() == View.VISIBLE) {
                            state = PhoneCustomStateConverter.getProjectionIconAttribute(mContext,
                                    mProjectionStatus.getCustomAttribute());
                        } else {
                            state = PhoneCustomStateConverter.getProjectionIconAttribute(mContext,
                                    mProjectionStatusAndroid.getCustomAttribute());
                        }
                    }
                    break;

                default:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid function");
                    break;
            }
            TraceLog.exitLog();
            return state;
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
            // CACDF-126755 : Removing handling of onTouch event to prevent missing of onClick events
            // if (event.getAction() == MotionEvent.ACTION_DOWN) {
            //    invalidateListScrollHighlight();
            // }

            mLogUtility.info(PhoneHmiLogIds.DLA_ON_TOUCH_TRIGGERED,
                    new Integer[]{event.getAction(), (int) event.getRawX(), (int) event.getRawY()});

            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - device list Touch : Action received - "
                    + event.getAction() + ",  X position: " + event.getRawX() + ", Y position: " + event.getRawY());

            switch (view.getId()) {
                case R.id.relative_layout_settings_list_item:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - Device list item touch");
                    break;
                case R.id.linear_layout_phone:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - Phone icon touch");
                    break;
                case R.id.linear_layout_media:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - Audio icon touch");
                    break;
                case R.id.linear_layout_projection:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - Projection icon touch");
                    break;
                case R.id.relative_layout_phone_settings:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - Settings icon touch");
                    break;
                case R.id.linear_layout_device_list_item:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - device name touch");
                    break;
                default:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClickDebug - unhandled touch");
                    break;
            }
            mScrollStatus = false;
            if (sItemListener != null) {
                sItemListener.onTouch();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.DLA_ILSH_SITEM_LSTNR_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sItemListener is null");
            }

            TraceLog.exitLog();
            return false;
        }

        /**
         * @brief Method used to invalidate the list scroll highlight.
         */
        public void invalidateListScrollHighlight() {
            TraceLog.entryLog();
            NotifyRunnable invalidateListScrollThread = new NotifyRunnable(mSelectedItemPosition);
            mHandler.post(invalidateListScrollThread);
            if (sItemListener != null) {
                sItemListener.onTouch();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.DLA_ILSH_SITEM_LSTNR_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sItemListener is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup show method is invoked to popup service
         * @param status : status where the popup event need to be handled.
         */
        @Override
        public void onProjectionPopupOkEventTriggered(int status) {
            TraceLog.entryLog();
            mLogUtility.info(PhoneHmiLogIds.DLA_ON_PROJECTION_POPUP_OK_EVENT_TRIGGERED, status);
            if (mClickedPositionForSwitchProjection > PhoneHmiConstants.INVALID_POSITION) {
                //Regarding CACDF-76982 : stop active projection if OK pressed
                ProjectionDetailsPresenter.getInstance().stopActiveProjection();
                ListData listData = mDeviceList.get(mClickedPositionForSwitchProjection);
                //Reset the clicked position variable once we get the data
                mClickedPositionForSwitchProjection = PhoneHmiConstants.INVALID_POSITION;
                DeviceData deviceData = listData.getDeviceData();
                switch (status) {
                    case PhoneHmiConstants.ProjectionSwitchStatus.HFP_ICON_CLICK:
                        handleFunctionIconClick(deviceData);
                        mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                .ProjectionSwitchStatus.DEFAULT_STATUS);

                        break;

                    case PhoneHmiConstants.ProjectionSwitchStatus.MEDIA_ICON_CLICK:
                        handleMediaIconClick(deviceData);
                        mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                .ProjectionSwitchStatus.DEFAULT_STATUS);
                        break;

                    case PhoneHmiConstants.ProjectionSwitchStatus.PROJECTION_ICON_CLICK:
                        handleProjectionIconClick(deviceData, listData.getProjectionProfileType());
                        mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                .ProjectionSwitchStatus.DEFAULT_STATUS);
                        break;

                    default:
                        break;
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Notifies rejection in popup to listeners
         * @param status : Info about next action
         */
        public void onProjectionPopupNoEventTriggered(int status) {
            //Reset the clicked position when user clicked close or cancel
            mClickedPositionForSwitchProjection = PhoneHmiConstants.INVALID_POSITION;
        }

        /**
         * @brief Show confirmation popup when click on projection icon
         * @param clickedIcon : to identified the clicked icon
         */
        public void showSwitchConnectionPopup(int clickedIcon) {
            mProjectionSwitchConnectionHandler =
                    new ProjectionSwitchConnectionPopupHandler(mContext, this);
            mProjectionSwitchConnectionHandler.setOkEventStatus(clickedIcon);
            Bundle bundle = new Bundle();
            bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants.PhonePopupIds
                    .PROJECTION_SWITCH_CONNECTION_POPUP);
            String profile = mDeviceDetailsPresenter.checkActiveProjectionProfile(mContext);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "checkActiveProjectionProfile "
                    + profile);
            mLogUtility.info(PhoneHmiLogIds.DLA_ACTIVE_PROFILE, profile);
            mLogUtility.info(PhoneHmiLogIds.DLA_SHOW_SWITCH_CONN_POPUP, clickedIcon);
            if (!profile.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME) && !mDeviceDetailsPresenter
                    .isProjectionSwitchPopupShowing()) {
                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE, profile);
                //CACDF:117815:Fix for invalid adapter position on clicking OK of switch projection popup
                mClickedPositionForSwitchProjection = getAdapterPosition();
                mProjectionSwitchConnectionHandler.showPopup(bundle);
            } else {
                mLogUtility.info(PhoneHmiLogIds.DLA_SHOW_SWITCH_CONN_POPUP_INVALID_PROFILE);
            }
        }
    }
}
