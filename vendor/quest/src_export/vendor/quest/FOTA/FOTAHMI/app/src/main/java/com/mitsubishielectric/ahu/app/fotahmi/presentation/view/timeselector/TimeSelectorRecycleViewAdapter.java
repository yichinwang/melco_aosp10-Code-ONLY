/**
 * @file TimeSelectorRecycleViewAdapter.java
 * @brief TRecycle view adapter for Time selector
 * @copyright : COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *      ALL RIGHTS RESERVED
 * @author shanooj p p
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view.timeselector;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.fotahmi.R;

import java.util.ArrayList;


public class TimeSelectorRecycleViewAdapter extends RecyclerView.Adapter
        <TimeSelectorRecycleViewAdapter.PickerViewHolder> {

    /**
     * Instance to hold the Context
     */
    private Context mContext;

    /**
     * Array list to hold the values
     */
    private ArrayList<String> mStrings;

    /**
     * @brief : Constructor
     * @param context  : Context
     * @param strings : Time values
     */
    public TimeSelectorRecycleViewAdapter(Context context, ArrayList<String> strings) {
        this.mContext = context;
        if (strings != null && !strings.isEmpty()) {
            this.mStrings = (ArrayList) strings.clone();
        }
    }

    @Override
    public PickerViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.list_item_time_picker, parent, false);
        return new PickerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(PickerViewHolder holder, int position) {
        holder.mTvData.setText(mStrings.get(position));
    }

    @Override
    public int getItemCount() {
        return mStrings.size();
    }

    class PickerViewHolder extends RecyclerView.ViewHolder {

        /**
         * Text view to show the value
         */
        private TextView mTvData;

        /**
         * @brief : view holder
         * @param itemView : single item view
         */
        PickerViewHolder(View itemView) {
            super(itemView);
            mTvData = itemView.findViewById(R.id.tv_data);
        }
    }
}
