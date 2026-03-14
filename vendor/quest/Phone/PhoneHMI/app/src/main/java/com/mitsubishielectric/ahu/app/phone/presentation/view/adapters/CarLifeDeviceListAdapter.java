/**
 * @file CarLifeDeviceListAdapter.java
 * @brief Adapter class used to show carlife supported device list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Christin philip chacko
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

public class CarLifeDeviceListAdapter extends RecyclerView
        .Adapter<CarLifeDeviceListAdapter.CarlifeDeviceListViewHolder> {

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = PhoneHmiConstants.INVALID_POSITION;
    /**
     * Constant to denote scroll event occurs.
     */
    private boolean mScrollStatus = false;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * Stores the device list
     */
    private List<DeviceData> mDeviceList;

    /**
     * Variable to represent item click
     */
    private CarLifeDeviceItemClick mItemClick;

    /**
     * @brief : Constructor
     * @param deviceList : List data
     * @param itemClick : Device item click
     */
    public CarLifeDeviceListAdapter(List<DeviceData> deviceList, CarLifeDeviceItemClick itemClick) {
        TraceLog.entryLog();
        this.mDeviceList = new ArrayList<>(deviceList);
        this.mItemClick = itemClick;
        TraceLog.exitLog();
    }

    /**
     * @brief  Called when a new carlife device list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : view type of the new list.
     * @return CarlifeDeviceListViewHolder : Returns a new CarlifeDeviceListViewHolder.
     */
    @Override
    public CarlifeDeviceListViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View listItem = layoutInflater.inflate(R.layout.device_select_list_item, parent, false);
        CarlifeDeviceListViewHolder viewHolder = new CarlifeDeviceListViewHolder(listItem);
        TraceLog.exitLog();
        return viewHolder;
    }

    /**
     * @brief Called to display the data in the carlife device list item
     * @param holder : Instance of the CarlifeDeviceListHolder for the corresponding list item
     * @param position : position of the current list item
     */
    @Override
    public void onBindViewHolder(CarlifeDeviceListViewHolder holder, int position) {
        TraceLog.entryLog();
        if (mDeviceList != null && !mDeviceList.isEmpty()) {
            holder.mDeviceName.setText(mDeviceList.get(position).getDeviceName());
            if (position > PhoneHmiConstants.INVALID_POSITION && mDeviceList.size() > position) {
                updateScreenFromDeviceData(holder, position);
            }
            holder.mConstraintLayoutDevicelist.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    mItemClick.onItemClick(position);
                }
            });
        }
        TraceLog.exitLog();
    }


    /**
     * @brief : Method to get item count
     * @return : size
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        int deviceListSize;
        if (mDeviceList.size() > PhoneHmiConstants.LIST_SIZE_SIX) {
            deviceListSize = PhoneHmiConstants.LIST_SIZE_SIX;
        } else {
            deviceListSize = mDeviceList.size();
        }
        sLogUtility.info(PhoneHmiLogIds.PH_CARLIFE_DEVICE_LIST_SIZE,
                deviceListSize);
        TraceLog.log(Log.INFO, PhoneHmiConstants
                .TAG, "deviceListSize" + deviceListSize + "DeviceList.size()" + mDeviceList.size());
        TraceLog.exitLog();
        return deviceListSize;
    }

    /**
     * @brief : Method to update carlife list
     * @param listData :listData
     */
    public void updateCarLifeList(List<DeviceData> listData) {
        TraceLog.entryLog();
        mDeviceList.clear();
        mDeviceList.addAll(listData);
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief : ViewHolder
     */
    public static class CarlifeDeviceListViewHolder extends CommonRecyclerViewHolder {

        private TextView mDeviceName;
        private TextView mDeviceConnect;
        /**
         * Layout to set device list.
         */
        private final ConstraintLayout mConstraintLayoutDevicelist;

        /**
         * @param itemView : itemView
         * @brief : Holder
         */
        public CarlifeDeviceListViewHolder(View itemView) {
            super(itemView);
            this.mDeviceName = itemView.findViewById(R.id.tv_device_name);
            this.mDeviceConnect = itemView.findViewById(R.id.tv_device_connect);
            this.mConstraintLayoutDevicelist = itemView.findViewById(R
                    .id.constraint_layout_device_list_item);
        }
    }

    /**
     * @brief  Method for updating the selected list item.
     * @param  position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        TraceLog.entryLog();
        mScrollStatus = true;
        mSelectedItemPosition = position;
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the list item based on the listData properties.
     * @param holder : Instance of the DeviceListHolder for the corresponding list item
     */
    private void updateScreenFromDeviceData(@NonNull CarlifeDeviceListViewHolder holder, int position) {
        TraceLog.entryLog();
        // Checking selected item for highlighting
        if (holder.mConstraintLayoutDevicelist != null) {
            holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Both mRelativeLayoutDevicelist is null");
        }

        /*if (mDeviceList != null) {
            switch (listData.getListItemIndex()) {
                case PhoneHmiConstants.DeviceListIndices.DEVICE_LIST_INDEX_PAIRED_DEVICE:
                    setPairedDeviceProperty(listData, holder, position);
                    break;
                default:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled index");
                    break;
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceList is null!");
        }*/
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for updating the selected list item.
     * @param view : Clicked view object
     * @param  position : selected list position.
     */
    public void onDeviceListClick(View view, int position) {
        TraceLog.entryLog();
        if (view != null) {
            if (mDeviceList != null && position > PhoneHmiConstants.INVALID_POSITION
                    && mDeviceList.size() > position) {
                DeviceData listData = mDeviceList.get(position);
                if (listData != null) {
                    mItemClick.onItemClick(position);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "listData/sItemListener is null");
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid position");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "view is null");
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief : Method to handle item click
     */
    public interface CarLifeDeviceItemClick {
        void onItemClick(int position);

    }
}
