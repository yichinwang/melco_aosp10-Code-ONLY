/**
 * @file WifiListAdapter.java
 * @brief Adapter class for WiFiListFragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Nimitha
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.wificlientsettings.R;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.IWifiListItemClickListener;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Adapter class for WiFiListFragment. Handles the list item display.
 */
public class WifiListAdapter extends RecyclerView.Adapter<WifiListAdapter.WifiListViewHolder> {

    /**
     * Stores the list item click listener object.
     */
    private static IWifiListItemClickListener sItemClickListener;
    /**
     * Stores the context
     */
    private final Context mContext;
    /**
     * stores the list item click status
     */
    private boolean mListItemClicked = false;
    /**
     * Stores the wifi list
     */
    private List<WiFiData> mWifiList;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Stores the wifi list clickable status.
     */
    private boolean mIsClickable = true;
    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;
    /**
     * Instance of IWiFiDetailsPresenter.
     */
    private IWiFiDetailsPresenter mWiFiDetailsPresenter;


    /**
     * @brief Parameterized constructor of WifiListAdapter to initialize WiFi list and click
     *     listener.
     * @param wifiList : List of available WiFi networks.
     * @param listener : List Item click listener to notify fragment.
     */
    public WifiListAdapter(Context context, List<WiFiData> wifiList, IWifiListItemClickListener
            listener) {
        TraceLog.entryLog();
        mWifiList = new ArrayList<>(wifiList);
        sItemClickListener = listener;
        mScreenSize = WifiClientSettingsUtilities.getScreenSize(context);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        mWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        mContext = context;
        TraceLog.exitLog();
    }

    /**
     * @brief Called to set the view holder.
     * @param parent : Parent view group
     * @param viewType : view type of the new list
     * @return WifiListViewHolder: Initialize the WifiListViewHolder
     */
    @NonNull
    @Override
    public WifiListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.wifi_list_item,
                parent, false);
        TraceLog.exitLog();
        return new WifiListViewHolder(view);
    }

    /**
     * @brief Called by RecyclerView to display the data at the specified position.
     *     This method should update the contents of the itemView to reflect the item at
     *     the given position.
     * @param holder : Instance of the view holder
     * @param position : position of the current list item
     */
    @Override
    public void onBindViewHolder(@NonNull WifiListAdapter.WifiListViewHolder holder, int position) {
        TraceLog.entryLog();
        if (position > WifiClientSettingsHmiConstants.ScrollBarPosition.INVALID_POSITION
                && mWifiList.size() > position) {
            WiFiData wifiData = mWifiList.get(position);
            if (wifiData != null) {
                int networkStrength = wifiData.getNetWorkLevel();
                setNetworkStrengthDrawable(networkStrength, holder);
                String networkName = wifiData.getNetworkName();
                boolean connectionStatus = wifiData.getNetWorkConnectionStatus();
                boolean savedStatus = wifiData.getNetworkSavedStatus();
                setLogEvents(networkStrength, connectionStatus, savedStatus);
                RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder
                        .mLinearLayoutListItem.getLayoutParams();
                if (mContext != null) {
                    if (position == WifiClientSettingsHmiConstants.DEFAULT_LIST_START_POSITION) {
                        params.setMargins(WifiClientSettingsHmiConstants.DEFAULT_MARGIN,
                                WifiClientSettingsHmiConstants.DEFAULT_MARGIN,
                                WifiClientSettingsHmiConstants.DEFAULT_MARGIN,
                                WifiClientSettingsHmiConstants.DEFAULT_MARGIN);
                    } else {
                        params.setMargins(WifiClientSettingsHmiConstants.DEFAULT_MARGIN,
                                (int) mContext.getResources().getDimension(R.dimen.wifi_list_item_margin_top),
                                WifiClientSettingsHmiConstants.DEFAULT_MARGIN,
                                WifiClientSettingsHmiConstants.DEFAULT_MARGIN);
                    }
                } else {
                    // Do Nothing
                }
                holder.mTextViewNetworkName.setText(networkName);
                if (connectionStatus) {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_LIST_CONNECTIONSTATUS_TRUE);
                    holder.mNetworkConnectionStatus
                            .setText(WifiClientSettingsUtilities
                                    .getResourceString(mContext,
                                            WifiClientSettingsStringConstants.WIFI_CONNECTED));
                    if (mContext != null) {
                        Intent newIntent = new Intent();
                        newIntent.setAction(Const.ACTION_OTA_UPDATE_WIFI_CONNECTION_ESTABLISHED);
                        newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                        mContext.sendBroadcast(newIntent);
                        mLogUtility.info(WifiClientSettingsLogIds
                                        .WCMANAGER_WIFILISTADAPTER_ONBIND_SEND_CONNECTION_COUNTER,
                                "connection counter send",
                                WifiClientSettingsHmiConstants.TAG + "connection counter send");
                    } else {
                        // Do Nothing
                    }
                } else {
                    holder.mNetworkConnectionStatus.setText(
                            WifiClientSettingsHmiConstants.EMPTY_STRING);
                    mLogUtility.info(WifiClientSettingsLogIds.WC_LIST_CONNECTIONSTATUS_FALSE);
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFILISTADAPTER_ONBIND_VIEWHOLDER_WIFIDATA_NULL,
                        "wifiData is null",
                        WifiClientSettingsHmiConstants.TAG + "wifiData null");
            }
        }
        TraceLog.exitLog();
    }

    private void setLogEvents(int networkStrength, boolean connectionStatus, boolean savedStatus) {
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFILISTADAPTER_ONBIND_VIEWHOLDER_NETWORKSTRENGTH,
                "networkStrength : " + networkStrength,
                WifiClientSettingsHmiConstants.TAG + "networkStrength : " + networkStrength);
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFILISTADAPTER_ONBIND_VIEWHOLDER_CONNECTIONSTATUS,
                "connectionStatus : " + connectionStatus,
                WifiClientSettingsHmiConstants.TAG + "connectionStatus : " + connectionStatus);
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFILISTADAPTER_ONBIND_VIEWHOLDER_SAVEDSTATUS,
                "savedStatus : " + savedStatus,
                WifiClientSettingsHmiConstants.TAG + "savedStatus : " + savedStatus);
    }

    private void setNetworkStrengthDrawable(int networkStrength, WifiListViewHolder holder) {
        Drawable drawable;
        if (mContext != null) {
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                switch (networkStrength) {
                    case 0:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_locked_0_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    case 1:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_locked_1_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    case 2:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_locked_2_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    case 3:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_locked_3_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    case 4:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_locked_3_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    case 5:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_locked_3_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    default:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_locked_0_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                }
            } else {
                switch (networkStrength) {
                    case 0:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_disabled_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    case 1:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_1_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    case 2:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_2_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    case 3:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    case 4:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    case 5:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                    default:
                        drawable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_wifi_disabled_40);
                        holder.mImageViewNetworkStrength.setImageDrawable(drawable);
                        break;
                }
            }
        }
    }

    /**
     * @brief This method returns the count of list items.
     * @retun int: Number of list items
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_LIST_ITEM_COUNT,
                "List Item Count : " + mWifiList.size(),
                WifiClientSettingsHmiConstants.TAG + "List Item Count : " + mWifiList.size());
        TraceLog.exitLog();
        return mWifiList.size();
    }

    /**
     * @brief This method returns the count of list items.
     * @param wifiList : List of available WiFi networks.
     */
    public void updateWiFiList(List<WiFiData> wifiList) {
        TraceLog.entryLog();
        this.mWifiList = wifiList;
        this.notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief This method for updating the connection status on the screen
     * @param networkName : Name of corresponding wifi network.
     * @param status : Connection status of corresponding wifi network.
     */
    public void updateConnectionStatus(String networkName, boolean status) {
        TraceLog.entryLog();
        if (networkName != null) {
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTADAPTER_UPDATECONNECTION_WIFIDATA_NULL,
                    "wifiData is null",
                    WifiClientSettingsHmiConstants.TAG + "wifiData is null");
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTADAPTER_UPDATECONNECTION_STATUS,
                    "status : " + status,
                    WifiClientSettingsHmiConstants.TAG + "status : " + status);
            int position = getListPosition(networkName);
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTADAPTER_UPDATECONNECTION_ITEM_POSITION,
                    "Item position : " + position,
                    WifiClientSettingsHmiConstants.TAG + "Item position : " + position);
            if (position > WifiClientSettingsHmiConstants.ScrollBarPosition.INVALID_POSITION
                    && mWifiList.size() > position) {
                WiFiData wiFiData = mWifiList.get(position);
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFILISTADAPTER_UPDATECONNECTION_CONNECTION_STATUS,
                        "setNetWorkConnectionStatus" + status,
                        WifiClientSettingsHmiConstants.TAG + "setNetWorkConnectionStatus" + status);
                wiFiData.setNetWorkConnectionStatus(status);
                mWifiList.set(position, wiFiData);
                this.notifyItemChanged(position);
            }
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFILISTADAPTER_UPDATECONNECTION_NETWORK_NULL,
                    "networkName is null",
                    WifiClientSettingsHmiConstants.TAG + "networkName is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method which finds the list position of a particular network
     * @param networkName : Name of corresponding wifi network.
     * @return int: List position of the network
     */
    private int getListPosition(String networkName) {
        TraceLog.entryLog();
        int position = WifiClientSettingsHmiConstants.ScrollBarPosition.INVALID_POSITION;
        if (mWifiList != null) {
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFILISTADAPTER_GETLISTPOSITION_WIFILIST_SIZE,
                    "Wifi List size: " + mWifiList.size(),
                    WifiClientSettingsHmiConstants.TAG + "Wifi List size: " + mWifiList.size());
            for (int index = WifiClientSettingsHmiConstants.ScrollBarPosition.START_POSITION;
                 index < mWifiList.size(); index++) {
                WiFiData wiFiData = mWifiList.get(index);
                if (wiFiData != null) {
                    String wifiNetworkName = wiFiData.getNetworkName();
                    if (wifiNetworkName != null
                            && wifiNetworkName.equals(networkName)) {
                        position = index;
                        mLogUtility.info(WifiClientSettingsLogIds
                                        .WCMANAGER_WIFILISTADAPTER_UPDATECONNECTION_NETWORK_NULL,
                                "position : " + position,
                                WifiClientSettingsHmiConstants.TAG + "position : " + position);
                        break;
                    } else {
                        // Do Nothing
                    }
                } else {
                    mLogUtility.warn(WifiClientSettingsLogIds
                                    .WCMANAGER_WIFILISTADAPTER_GETLISTPOSITION_WIFIDATA_NULL,
                            "wiFiData is null",
                            WifiClientSettingsHmiConstants.TAG + "wiFiData is null");
                }
            }
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds
                            .WCMANAGER_WIFILISTADAPTER_GETLISTPOSITION_WIFILIST_NULL,
                    "WifiList is null",
                    WifiClientSettingsHmiConstants.TAG + "WifiList is null");
        }
        TraceLog.exitLog();
        return position;
    }

    /**
     * @brief Method used to set click event status when network authenticating.
     * @param status : Status of click event
     */
    public void setClickEventStatus(boolean status) {
        mIsClickable = status;
    }

    /**
     * @brief View holder class for WifiListAdapter. Handles the layout.
     */
    public class WifiListViewHolder extends RecyclerView.ViewHolder implements
            View.OnClickListener {

        /**
         * Text view for storing WiFi network name
         */
        private final TextView mTextViewNetworkName;
        /**
         * Component for storing WiFi settings image button
         */
        private final LinearLayout mLinearLayoutWiFiSettings;

        /**
         * Component for storing WiFi settings image button
         */
        private final ImageView mImageViewNetworkStrength;

        /**
         * Text view for storing WiFi connection status
         */
        private final TextView mNetworkConnectionStatus;

        /**
         * The base layout of Wifi list item.
         */
        private final LinearLayout mLinearLayoutListItem;

        /**
         * Instance of IWiFiDetailsPresenter
         */
        private IWiFiDetailsPresenter mWiFiDetailsPresenter;

        /**
         * @brief Method to handle WiFi list item click.
         * @param itemView : variable to hold view
         */
        public WifiListViewHolder(View itemView) {
            super(itemView);
            TraceLog.entryLog();
            mTextViewNetworkName = itemView.findViewById(R.id.text_view_network_name);
            mLinearLayoutListItem = itemView.findViewById(R.id.linear_layout_wifi_list_item);
            mLinearLayoutWiFiSettings = itemView.findViewById(R.id.layout_image_button_settings);
            mImageViewNetworkStrength = itemView.findViewById(R.id.image_button_network_strength);
            mNetworkConnectionStatus = itemView.findViewById(R.id.text_view_connection_status);
            mWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
            mLinearLayoutWiFiSettings.setOnClickListener(this);
            mLinearLayoutListItem.setOnClickListener(this);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle WiFi list clicks.
         * @param view : variable to hold view
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();

            boolean isValidTouch = mWiFiDetailsPresenter.isUserTouchedOnViewIsValid(SystemClock.elapsedRealtime());
            mLogUtility.info(WifiClientSettingsLogIds.WC_IS_TOUCH_VALID_IN_WIFI_LIST_ADAPTER,
                    " isValidTouch: " + isValidTouch);
            if (!isValidTouch) {
                return;
            }
            if (mIsClickable) {
                int position = getAdapterPosition();
                mLogUtility.warn(WifiClientSettingsLogIds.WLA_UI_ONCLICK_RESHDLED,
                        WifiClientSettingsHmiConstants.TAG,
                        "UserInteraction_WifiListAdapter onClick reschedule");
                if (mWifiList != null && position > WifiClientSettingsHmiConstants
                        .ScrollBarPosition.INVALID_POSITION
                        && mWifiList.size() > position) {
                    WiFiData wiFiData = mWifiList.get(position);
                    if (view.getId() == R.id.layout_image_button_settings) {
                        if (!mListItemClicked) {
                            mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                            mLogUtility.warn(WifiClientSettingsLogIds.WLA_UI_ONCLICK_WIFIOPT_RESHDLED,
                                    WifiClientSettingsHmiConstants.TAG,
                                    "UserInteraction_WifiListAdapter onClickWiFiOption reschedule");
                            sItemClickListener.onClickWiFiOption(wiFiData);
                            mListItemClicked = true;
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    mListItemClicked = false;
                                    mLogUtility.warn(WifiClientSettingsLogIds.WLA_LIST_ITEM_CLCKED_STATUS,
                                            WifiClientSettingsHmiConstants.TAG,
                                            "ListItem_Clicked_status_to " + mListItemClicked);
                                }
                            }, 1000);
                            mLogUtility.warn(WifiClientSettingsLogIds.WLA_LAYOUT_IMG_BTN_STNGS_CLCKD,
                                    WifiClientSettingsHmiConstants.TAG,
                                    "layout_image_button_settings_mClicked " + mListItemClicked);
                        } else {
                            mLogUtility.warn(WifiClientSettingsLogIds.WLA_LAYOUT_IMG_BTN_STNGS_NOT_CLCKD,
                                    WifiClientSettingsHmiConstants.TAG,
                                    "layout_image_button_settings_not_mClicked ");
                        }
                    } else {
                        if (!mListItemClicked) {
                            mLogUtility.warn(WifiClientSettingsLogIds.WLA_UI_ONCLICK_WIFILST_RESHDLED,
                                    WifiClientSettingsHmiConstants.TAG,
                                    "UserInteraction_WifiListAdapter onClickWiFiList reschedule");
                            mLogUtility.warn(WifiClientSettingsLogIds.WLA_ONCLICK_WIFILST_CLCKD,
                                    WifiClientSettingsHmiConstants.TAG,
                                    "onClickWiFiList_mClicked " + mListItemClicked);
                            sItemClickListener.onClickWiFiList(wiFiData);
                            mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                            mListItemClicked = true;
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    mListItemClicked = false;
                                    mLogUtility.warn(WifiClientSettingsLogIds.WLA_LST_ITEM_CLCKD_STATUS,
                                            WifiClientSettingsHmiConstants.TAG,
                                            "ListItem_Clicked_status_to " + mListItemClicked);
                                }
                            }, 1000);
                        } else {
                            mLogUtility.warn(WifiClientSettingsLogIds.WLA_LST_ITEM_NOT_CLCKD,
                                    WifiClientSettingsHmiConstants.TAG,
                                    "onClickWiFiList_not_mClicked ");
                        }
                    }
                } else {
                    mLogUtility.warn(WifiClientSettingsLogIds
                                    .WCMANAGER_WIFILISTADAPTER_GETLISTPOSITION_WIFILIST_INVALID_POSITION,
                            "Invalid position",
                            WifiClientSettingsHmiConstants.TAG + "Invalid position");
                }
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds
                                .WCMANAGER_WIFILISTADAPTER_GETLISTPOSITION_WIFILIST_ISCLICKABLE,
                        "isClickable : false",
                        WifiClientSettingsHmiConstants.TAG + "isClickable : false");
            }
            TraceLog.exitLog();
        }
    }
}
