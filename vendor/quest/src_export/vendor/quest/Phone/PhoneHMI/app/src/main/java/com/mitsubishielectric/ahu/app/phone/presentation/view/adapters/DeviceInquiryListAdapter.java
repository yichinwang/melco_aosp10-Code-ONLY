/**
 * @file        DeviceInquiryListAdapter.java
 * @brief       Adapter class used to show list of device found nearby.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceEnquiryListItemListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Adapter class used to show list of device found nearby.
 */
public class DeviceInquiryListAdapter extends RecyclerView
        .Adapter<DeviceInquiryListAdapter.DeviceListViewHolder> {

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * List to store all numbers of a specific contact.
     */
    private List<DeviceData> mFoundDeviceList;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Instance of IDeviceEnquiryListItemListener.
     */
    private IDeviceEnquiryListItemListener mDeviceEnquiryListItemListener;

    /**
     * Instance to show list item selector.
     */
    private boolean mListItemselector;

    /**
     * @brief Constructor called when new Object of adapter is created.
     * @param context : current application context
     * @param foundDeviceList : list of found devices
     * @param listener : listener to ContactInfoFragment.
     */
    public DeviceInquiryListAdapter(Context context, List<DeviceData> foundDeviceList, boolean listItemSelector,
                                    IDeviceEnquiryListItemListener listener) {
        TraceLog.entryLog();
        mContext = context;
        mFoundDeviceList = new ArrayList<>(foundDeviceList);
        mListItemselector = listItemSelector;
        mDeviceEnquiryListItemListener = listener;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden method called to bind data to view holder.
     * @param holder : represents each view holder object.
     * @param position : index of each position of view holder.
     */
    @Override
    public void onBindViewHolder(@NonNull DeviceListViewHolder holder, int position) {
        TraceLog.entryLog();
        if (mFoundDeviceList != null) {
            if (mFoundDeviceList.get(position).getDeviceName() != null
                    && !mFoundDeviceList.get(position).getDeviceName().isEmpty()) {
                holder.mTextViewFoundDeviceName.setText(mFoundDeviceList.get(position).getDeviceName());
            } else {
                holder.mTextViewFoundDeviceName.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DeviceList.DEFAULT_BLUETOOTH_DEVICE_NAME));
            }
            holder.mLayoutParent.setOnClickListener(v ->
                    mDeviceEnquiryListItemListener.onFoundDeviceItemClick(mFoundDeviceList
                            .get(position).getDeviceId()));
            holder.mTextViewFoundDeviceName.setOnClickListener(v ->
                    mDeviceEnquiryListItemListener.onFoundDeviceItemClick(mFoundDeviceList
                            .get(position).getDeviceId()));
        } else {
            TraceLog.log(PhoneHmiConstants.TAG, "mFoundDeviceList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new contact list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : View type of the new list.
     * @return ContactNumberViewHolder: Returns a new ContactNumberViewHolder.
     */
    @NonNull
    @Override
    public DeviceListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.device_inquiry_single_item, parent, false);
        TraceLog.exitLog();
        return new DeviceListViewHolder(view);
    }

    /**
     * @brief This Overridden method is called retrieve size of list
     * @return int : returns list count.
     */
    @Override
    public int getItemCount() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Found device list count = " + mFoundDeviceList);
        return mFoundDeviceList.size();
    }

    /**
     * @brief This is the view holder class for found device list
     */
    public class DeviceListViewHolder extends CommonRecyclerViewHolder {
        /**
         * Variable index object of TextView to display found device.
         */
        TextView mTextViewFoundDeviceName;

        /**
         * Instance of LinearLayout
         */
        LinearLayout mLayoutParent;

        /**
         * @brief constructor of ContactNumberViewHolder .
         * @param view : Object of View.
         */
        public DeviceListViewHolder(View view) {
            super(view);
            TraceLog.entryLog();
            mTextViewFoundDeviceName = itemView.findViewById(R.id.text_view_found_device_name);
            mLayoutParent = itemView.findViewById(R.id.linear_layout_found_item_parent);
            mLayoutParent.setAddStatesFromChildren(true);
            setRootView(mLayoutParent);
            if (mListItemselector) {
                setCommonSelector();
            }
            TraceLog.exitLog();
        }


    }

}


