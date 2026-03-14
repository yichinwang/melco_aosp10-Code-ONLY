/**
 * @file       DabEpgListAdapter.java
 * @brief      This file implement for binding the EPG data in list
 * @copyright  COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarath
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabUtilities;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;



/**
 * @brief Implementation for DabEpgListAdapter class.
 *        DabEpgListAdapter binds the EPG data to recycler view.
 */
public class DabEpgListAdapter extends RecyclerView.Adapter<DabEpgListAdapter.DabEpgViewHolder> {


    /**
     * Variable to store 12 hour time format.
     */
    public static final String TWELVE_HR_TIME_FORMAT = "hh:mm";


    /**
     * Variable to store 24 hour time format.
     */
    public static final String TWENTY_FOUR_HR_TIME_FORMAT = "HH:mm";

    /**
     * Instance of context.
     */
    private Context mContext;

    /**
     * Variable to store the list of EPGs.
     */
    private List<EpgInfo> mEpgList;

    /**
     * Variable to store time format.
     */
    private int mTimeFormat = MediaConstants.TimeFormat.TIME_FORMAT_12;

    /**
     *LogUtility Instance.
     */
    private LogUtility mLogUtility;



    /**
     * @brief Constructor of DabEpgListAdapter.
     * @param context  : Application context.
     * @param epgList : List of EPGs.
     */
    public DabEpgListAdapter(Context context, List<EpgInfo> epgList, int timeFormat) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mEpgList = new ArrayList<>(epgList);
        mTimeFormat = timeFormat;
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to create view holder for list.
     * @param  parent : which is contain items.
     * @param  viewType : indicate which type of view holder need show.
     * @return DabEpgViewHolder : the view holder class object.
     */
    @NonNull
    @Override
    public DabEpgListAdapter.DabEpgViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dab_epg_list, parent, false);
        TraceLog.exitLog();
        return new DabEpgViewHolder(itemView);
    }

    /**
     * @brief Method to bind the data to recycler view.
     * @param holder : object of DabEpgViewHolder.
     * @param position : item position.
     */
    @Override
    public void onBindViewHolder(@NonNull DabEpgViewHolder holder, int position) {
        TraceLog.entryLog();
        if (mEpgList != null) {
            EpgInfo epgInfo = mEpgList.get(position);
            Calendar startTimeCal = DabUtilities.getCalendarInstance(epgInfo.getStartTime());
            SimpleDateFormat simpleDateFormat;
            if (mTimeFormat == MediaConstants.TimeFormat.TIME_FORMAT_12) {
                simpleDateFormat = new SimpleDateFormat(TWELVE_HR_TIME_FORMAT,
                        Locale.ENGLISH);
            } else {
                simpleDateFormat = new SimpleDateFormat(TWENTY_FOUR_HR_TIME_FORMAT,
                        Locale.ENGLISH);
            }
            String startTime = simpleDateFormat.format(startTimeCal.getTime());
            holder.mTextStartTime.setText(startTime);
            holder.mTextPgmName.setText(epgInfo.getProgramName());
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "mEpgList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to return the list item total count.
     * @return int : array size.
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (mEpgList != null) ? mEpgList.size() : MediaConstants.INDEX_ZERO;
    }

    /**
     * @brief  Method to return the list.
     * @return List : epg list.
     */
    public List<EpgInfo> getEpgList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new ArrayList<>(mEpgList);
    }

    /**
     * @brief  Method to set the list.
     * @param epgList : epg list.
     */
    public void setEpgList(List<EpgInfo> epgList) {
        TraceLog.entryLog();
        mEpgList = new ArrayList<>(epgList);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to return the time format.
     * @return List : epg list.
     */
    public int getTimeFormat() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mTimeFormat;
    }

    /**
     * @brief Method to set the time format.
     * @param timeFormat : time format.
     */
    public void setTimeFormat(int timeFormat) {
        TraceLog.entryLog();
        mTimeFormat = timeFormat;
        TraceLog.log(Log.INFO, MediaConstants.TAG, "mTimeFormat: " + mTimeFormat);
        TraceLog.exitLog();
    }

    /**
     * @brief Implementation of DabEpgViewHolder.
     *        ViewHolder inner class of DabEpgListAdapter
     */
    public static class DabEpgViewHolder extends RecyclerView.ViewHolder {

        /**
         * Variable store object of TextView to holds program name.
         */
        private TextView mTextPgmName;

        /**
         * Variable to store object of TextView to holds start time of program.
         */
        private TextView mTextStartTime;

        /**
         * @brief constructor of DabEpgViewHolder.
         * @param itemView : object of View.
         */
        public DabEpgViewHolder(View itemView) {
            super(itemView);
            TraceLog.entryLog();
            mTextStartTime = itemView.findViewById(R.id.text_view_epg_time);
            mTextPgmName = itemView.findViewById(R.id.text_view_epg_program_name);
            TraceLog.exitLog();
        }
    }
}
