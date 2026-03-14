/**
 * @file       VehicleTripListAdapter.java
 * @brief      VehicleTripListAdapter is the adapter class for the Trip List Recycler View.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IExternalKeyEvent;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleTripListAdapter is the adapter class for the Trip List Recycler View.
 */
public class VehicleTripListAdapter extends
        RecyclerView.Adapter<VehicleTripListAdapter.VehicleTripListViewHolder> {

    /**
     * Variable to hold the instance of the context
     */
    private static Context sContext;

    /**
     * Instance of VehicleTripListAdapter;
     */
    private static VehicleTripListAdapter sVehicleTripListAdapter;

    /**
     * Instance of Current selected position by Tune Knob.
     */
    private static int sSelectedItemPosition = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Instance of RecyclearView.
     */
    private static RecyclerView sRecyclerView;

    /**
     * Store a member variable for the Trip list
     */
    private List<Integer> mVehicleTripList = new ArrayList<>();

    /**
     * Instance of ItemClickListener Class.
     */
    private ItemClickListener mListener;

    /**
     * Variable to hold the instance of Util class.
     */
    private Util mUtil;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;

    private Data mData = Data.getInstance();


    /**
     * @brief Constructor class
     * @param vehicleTripList : Pass the Trip list array into the constructor.
     * @param listener : Listener for Recycler View.
     */
    public VehicleTripListAdapter(Context context, List<Integer> vehicleTripList, ItemClickListener
            listener) {
        entryLog();

        sVehicleTripListAdapter = this;
        sContext = context;
        mListener = listener;
        if (vehicleTripList != null) {
            mVehicleTripList = new ArrayList<>(vehicleTripList);
        } else {
            mVehicleTripList.clear();
        }
        mUtil = new Util();
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);


        exitLog();
    }

    /**
     * @brief Called when a new Trip list item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return VehicleTripListViewHolder : Returns a new VehicleTripListViewHolder.
     */
    @Override
    public VehicleTripListViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        entryLog();

        View view = null;
        VehicleTripListViewHolder vehicleTripListViewHolder = null;
        if (parent != null) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                    .vehicle_trip_list_item, parent, false);
            vehicleTripListViewHolder = new VehicleTripListViewHolder(
                    view, mListener, mScreenSize);
            VehicleTripListFragment.assignViewHolderReference(vehicleTripListViewHolder);
        }

        exitLog();
        return vehicleTripListViewHolder;
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.sRecyclerView = recyclerView;
    }

    /**
     * @brief Method to display the data in the Trip list item.
     * @param holder : Instance of the VehicleTripListViewHolder for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(VehicleTripListViewHolder holder, int position) {
        entryLog();

        if (holder != null && mVehicleTripList.size() > position) {
            holder.mTextViewTripListName.setText(mUtil.getTripName(
                    sContext, mVehicleTripList.get(position)));
            holder.mImageViewTripListImage.setImageDrawable(mUtil.getTripIcon(sContext,
                    mVehicleTripList.get(position)));
            holder.updateTuneKnob(position, sSelectedItemPosition);

            switch (mScreenSize.getData()) {
                case CommonControlConstants.ScreenSize.SEVEN_INCH:
                    holder.mRelativeLayout.setVisibility(View.GONE);
                    break;
                case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
                    TraceLog.log("onBindViewHoldersRowIndex", String.valueOf(holder.sRowIndex));
                    holder.mRelativeLayout.setVisibility(View.GONE);
                    switch (mVehicleTripList.get(position)) {
                        case VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID:
                            holder.mTripListMainLayout.setBackground(sContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.app_grp_vtl_arr_start_bt_bg, null));
                            break;

                        case VsmServiceInterfaceConstants.TripId.TRIP_A_ID:
                            holder.mTripListMainLayout.setBackground(sContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.app_grp_vtl_arr_bt_bg, null));
                            break;

                        case VsmServiceInterfaceConstants.TripId.TRIP_B_ID:
                            holder.mTripListMainLayout.setBackground(sContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.app_grp_vtl_arr_end_bt_bg, null));
                            break;

                        default:
                            holder.mTripListMainLayout.setBackground(sContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.app_grp_vtl_arr_bt_bg, null));
                            break;
                    }
                    if (holder.sRowIndex == position) {
                        mListener.onListClick(null, holder.sRowIndex);
                        holder.mTripListMainLayout.setSelected(true);
                    } else {
                        holder.mTripListMainLayout.setSelected(false);
                    }

                    break;

                case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                    holder.mRelativeLayout.setVisibility(View.GONE);
                    holder.mImageViewTripListImage.setVisibility(View.GONE);
                    switch (mVehicleTripList.get(position)) {
                        case VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID:
                            holder.mTripListMainLayout.setBackground(sContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.app_grp_vtl_arr_start_bt_bg, null));
                            break;
                        case VsmServiceInterfaceConstants.TripId.FUEL_ID:
                            holder.mTripListMainLayout.setBackground(sContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.app_grp_vtl_arr_start_bt_bg, null));
                            break;

                        case VsmServiceInterfaceConstants.TripId.TRIP_A_ID:
                            holder.mTripListMainLayout.setBackground(sContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.app_grp_vtl_arr_bt_bg, null));
                            break;

                        case VsmServiceInterfaceConstants.TripId.TRIP_B_ID:
                            holder.mTripListMainLayout.setBackground(sContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.app_grp_vtl_arr_end_bt_bg, null));
                            break;

                        default:
                            holder.mTripListMainLayout.setBackground(sContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.app_grp_vtl_arr_bt_bg, null));
                            break;

                    }
                    if (holder.sRowIndex == position) {
                        mListener.onListClick(null, holder.sRowIndex);
                        holder.mTripListMainLayout.setSelected(true);
                    } else {
                        holder.mTripListMainLayout.setSelected(false);
                    }
                    break;
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE_P:
                    if (holder.sRowIndex == position) {
                        mListener.onListClick(null, holder.sRowIndex);
                        holder.mTripListMainLayout.setBackground(sContext.getResources().getDrawable(
                                hmi.common.resources.R.drawable.app_grp_bt_1_bg, null));
                        holder.mTripListMainLayout.setSelected(true);
                    } else {
                        holder.mTripListMainLayout.setBackground(sContext.getResources().getDrawable(
                                hmi.common.resources.R.drawable.app_grp_bt_1_bg, null));
                        holder.mTripListMainLayout.setSelected(false);
                    }
                    break;
                default :
                    break;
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
     * @brief This is the view holder class for Trip list.
     */
    public static class VehicleTripListViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener, View.OnTouchListener, IExternalKeyEvent {

        /**
         * Variable to mIndex of selected item.
         */
        private static int sRowIndex;

        /**
         * TextView for storing the Trip name
         */
        private final TextView mTextViewTripListName;

        /**
         * ImageView for the display of Trip type.
         */
        private final ImageView mImageViewTripListImage;
        /**
         * Listener for Item Click.
         */
        private ItemClickListener mListener;

        /**
         * Reference to trip list.
         */
        private View mTripListMainLayout;

        /**
         * Layout for indicating selected item
         */
        private RelativeLayout mRelativeLayout;

        /**
         * Instance of VehicleTripPropertyPool.
         */
        private VehicleTripProperty mScreenSize;

        /**
         * @brief Constructor for VehicleTripListViewHolder
         * @param view : Represents the view.
         * @param screenSize : VehicleTripProperty type
         */
        public VehicleTripListViewHolder(
                View view, ItemClickListener listener, VehicleTripProperty screenSize) {
            super(view);
            entryLog();
            TraceLog.log("VTVHlastupdatedtab", String.valueOf(Data.getInstance().getmLastUpdatedtabABoolean()));
            if (Data.getInstance().getmLastUpdatedtabABoolean() == -1) {
                sRowIndex = VehicleHmiConstants.ZERO_INDEX;
                Data.getInstance().setmLastUpdatedtabABoolean(VehicleHmiConstants.ZERO_INDEX);
            } else {
                sRowIndex = Data.getInstance().getmLastUpdatedtabABoolean();
            }
            TraceLog.log("VTVHlastupdatedtab", String.valueOf(Data.getInstance().getmLastUpdatedtabABoolean()));
            mScreenSize = screenSize;
            mListener = listener;
            mTextViewTripListName = view.findViewById(R.id.text_view_trip_name);
            mImageViewTripListImage = view.findViewById(R.id.image_view_trip_icon);
            mTripListMainLayout = view.findViewById(R.id.relative_layout_trip_list_item);
            mRelativeLayout = view.findViewById(R.id.highlight_layout);
            setListener();
            setRootView(mTripListMainLayout);
            exitLog();
        }

        /**
         * @brief Method to set Listeners.
         */
        private void setListener() {
            entryLog();
            mTripListMainLayout.setOnClickListener(this);
            mTripListMainLayout.setOnTouchListener(this);
            exitLog();
        }

        /**
         * @brief Method for handling click event.
         * @param v : view.
         */
        @Override
        public void onClick(View v) {
            entryLog();

            switch (mScreenSize.getData()) {
                case CommonControlConstants.ScreenSize.SEVEN_INCH:
                    mListener.onListClick(v, getAdapterPosition());
                    break;
                case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
                case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE_P:
                    Data.getInstance().setmLastUpdatedtabABoolean(getAdapterPosition());
                    sRowIndex =  Data.getInstance().getmLastUpdatedtabABoolean();
                    TraceLog.log("onClicksRowIndex", String.valueOf(sRowIndex));
                    sVehicleTripListAdapter.notifyDataSetChanged();
                    break;
                default :
                    break;
            }

            exitLog();
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            handleClickHighlight();
            mListener.onListClick(null, sSelectedItemPosition);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("VehicleTripListViewHolder: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("VehicleTripListViewHolder: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                    .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleTripListViewHolder) {
                VehicleTripListViewHolder holder =
                        (VehicleTripListViewHolder) tempViewHolder;
                holder.selectRootView();
                Handler handler = new Handler();
                handler.postDelayed(holder::setCommonSelector, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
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
            return false;
        }
    }

    /**
     * @brief Interface to listen onClick event.
     */
    public interface ItemClickListener {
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