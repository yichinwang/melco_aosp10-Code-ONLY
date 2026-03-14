/**
 * @file       VehicleTripDetailAdapter.java
 * @brief      VehicleTripDetailAdapter is the adapter class for the Trip Detail List Recycler View
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.TripItem;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief VehicleTripDetailAdapter is the adapter class for the Trip Detail List Recycler View.
 */
public class VehicleTripDetailAdapter extends
        RecyclerView.Adapter<VehicleTripDetailAdapter.VehicleTripDetailListViewHolder> {

    /**
     * Instance of Current selected position by Tune Knob.
     */
    private static int sSelectedItemPosition = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Instance of list to store TripDetailListItem.
     */
    private List<TripItem> mVehicleTripList = new ArrayList<>();

    /**
     * Instance of ItemClickListener Class.
     */
    private ItemClickListener mListener;

    /**
     * Instance of the context of application
     */
    private Context mContext;

    /**
     * Instance of Util class
     */
    private Util mUtil;

    /**
     * Screen size
     */
    private final VehicleTripProperty mScreenSize;

    /**
     * @brief Constructor class
     * @param vehicleTripDetailList : Pass the Trip Detail list array into the constructor.
     * @param listener : Listener for Recycler View.
     */
    public VehicleTripDetailAdapter(Context context, List<TripItem> vehicleTripDetailList,
                                    ItemClickListener listener) {
        entryLog();
        mContext = context;
        mListener = listener;
        if (vehicleTripDetailList != null) {
            mVehicleTripList = new ArrayList<>(vehicleTripDetailList);
        } else {
            mVehicleTripList.clear();
        }
        mUtil = new Util();
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        exitLog();
    }

    /**
     * @breif Method to set trip details list.
     * @param vehicleTripDetailList : list of trip detail data.
     */
    public void setTripDetailList(List<TripItem> vehicleTripDetailList) {
        entryLog();
        if (vehicleTripDetailList != null) {
            mVehicleTripList = new ArrayList<>(vehicleTripDetailList);
        } else {
            mVehicleTripList.clear();
        }
        exitLog();
    }

    /**
     * @brief Called when a new Trip Detail list item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return VehicleTripDetailListViewHolder : Returns a new VehicleTripDetailListViewHolder.
     */
    @Override
    public VehicleTripDetailListViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        entryLog();
        View view = null;
        if (parent != null) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                    .vehicle_trip_details_item, parent, false);
        }
        exitLog();
        return new VehicleTripDetailListViewHolder(view, mListener, mScreenSize);
    }

    /**
     * @brief Method to display the data in the Trip Detail list item.
     * @param holder : Instance of the VehicleTripDetailListViewHolder for the corresponding
     *                list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(VehicleTripDetailListViewHolder holder, int position) {
        entryLog();
        if (holder != null && mVehicleTripList.size() > position) {
            TripItem tripDetailsData = mVehicleTripList.get(position);
            if (tripDetailsData != null) {
                String tripPropertyName = mUtil.getTripDetailName(mContext,
                        tripDetailsData.getTripDetailId());
                String tripPropertyValue = tripDetailsData.getPropertyValue() + " "
                        + mUtil.getTripUnitName(mContext, tripDetailsData.getPropertyUnitId());

                holder.mTextViewTripPropertyName.setText(tripPropertyName);
                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    holder.mTextViewTripPropertyValue.setText(Util.unicodeWrap(tripDetailsData.getPropertyValue()));
                    holder.mTextViewTripPropertyUnit.setText(Util.unicodeWrap(mUtil.getTripUnitName(mContext,
                            tripDetailsData.getPropertyUnitId())));
                } else {
                    holder.mTextViewTripPropertyValue.setText(Util.unicodeWrap(tripPropertyValue));
                }
                holder.updateTuneKnob(position, sSelectedItemPosition);
            }
        }
        exitLog();
    }

    /**
     * @brief Method which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        entryLog();
        int recentListSize = mVehicleTripList.size();
        exitLog();
        return recentListSize;
    }

    /**
     * @brief This is the view holder class for Trip Detail list.
     */
    public static class VehicleTripDetailListViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener, View.OnTouchListener  {

        /**
         * TextView for storing the Property name
         */
        private final TextView mTextViewTripPropertyName;

        /**
         * TextView for storing the Property Value
         */
        private final TextView mTextViewTripPropertyValue;

        /**
         * TextView for storing the Property unit
         */
        private  TextView mTextViewTripPropertyUnit;

        /**
         * Listener for Item Click.
         */
        private ItemClickListener mListener;

        /**
         * Reference to trip list.
         */
        private View mTripListMainLayout;

        /**
         * Reference to trip list main layout.
         */
        private View mTripListRelativeMainLayout;


        /**
         * @brief Constructor for VehicleTripDetailListViewHolder
         * @param view : Represents the view.
         */
        public VehicleTripDetailListViewHolder(View view, ItemClickListener listener,
                                               final VehicleTripProperty screenSize) {
            super(view);
            entryLog();
            mListener = listener;
            mTextViewTripPropertyName = view.findViewById(R.id.text_view_property_name);
            mTextViewTripPropertyValue = view.findViewById(R.id.text_view_property_value);

            int displaySize = screenSize.getData();
            if (displaySize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || displaySize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mTripListRelativeMainLayout = view.findViewById(R.id.relative_layout_trip_detail_item);
                mTextViewTripPropertyUnit = view.findViewById(R.id.text_view_property_unit);
                setRootView(mTripListRelativeMainLayout);
            } else {
                mTripListMainLayout = view.findViewById(R.id.relative_layout_trip_detail_item);
                setRootView(mTripListMainLayout);
            }
            setListener(displaySize, view);

            view.setClickable(false);
            exitLog();
        }

        /**
         * @brief Method for handling click event.
         * @param v : view.
         */
        @Override
        public void onClick(View v) {
            entryLog();
            mListener.onListClick(v, getAdapterPosition());
            exitLog();
        }

        /**
         * @brief Method to handle settings list function item touch.
         *        it will be informed changed the item highlight on touch.
         * @param view : variable to hold view.
         * @param event : object of MotionEvent.
         */
        @Override
        public boolean onTouch(View view, MotionEvent event) {
            entryLog();
            mListener.onTouchView();
            exitLog();
            return true;
        }

        /**
         * @brief Method to set Listener.
         * @param displaySize : Represents the display size.
         * @param view : Represents the view.
         */
        private void setListener(int displaySize, View view) {
            entryLog();
            if (displaySize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || displaySize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mTripListRelativeMainLayout.setOnTouchListener(this);
            } else {
                mTripListMainLayout.setOnTouchListener(this);
            }
            view.setOnClickListener(this);
            exitLog();
        }
    }

    /**
     * @brief Interface to listen onClick event.
     */
    public interface ItemClickListener {
        /**
         * @brief Interface for onClick recyclerView;
         * @param view : Represents view.
         * @param position : Position of Item clicked.
         */
        void onListClick(View view, int position);

        /**
         * @brief Interface for Touch view.
         */
        void onTouchView();
    }

    /**
     * @brief Method to update the selected position by Tune knob scroll.
     * @param position : selected item position.
     * @param handleNotifySetChanged : boolean to check notify.
     */
    public void updateSelectedListItem(int position, boolean handleNotifySetChanged) {
        TraceLog.entryLog();
        sSelectedItemPosition = position;
        if (handleNotifySetChanged) {
            notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }
}
