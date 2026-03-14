/**
 * @file        MoreCamPopupRecyclerViewAdapter.java
 * @brief       This file contains the More cams adapter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen J
 */

package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.normalrvc.R;
import com.mitsubishielectric.ahu.app.normalrvc.presentation.view.CameraRvcFragment;

import java.util.ArrayList;

/**
 * @brief Implementation for MoreCamPopupRecyclerViewAdapter class.
 *     MoreCamPopupRecyclerViewAdapter contains the implementations required for MoreCamPopupRecyclerViewAdapter class
 *     such as dynamically rearranging the grid items
 */
public class MoreCamPopupRecyclerViewAdapter extends RecyclerView.Adapter<MoreCamPopupRecyclerViewAdapter.ViewHolder> {

    /**
     * variable to store object of list.
     */
    private ArrayList<CameraButton> mCameraButtons;
    /**
     * variable to store inflator
     */
    private LayoutInflater mInflater;
    /**
     * variable to store click listener
     */
    private ItemClickListener mClickListener;

    /**
     * Variable for storing selected items position
     */
    private int mSelectedPosition = -1;


    /**
     * Variable for storing selected items context
     */
    private Context mContext;

    /**
     * @brief adapter Constructor.
     */
    public MoreCamPopupRecyclerViewAdapter(Context context, ArrayList<CameraButton> cameraButtons) {
        this.mInflater = LayoutInflater.from(context);
        this.mCameraButtons = cameraButtons;
        mContext = context;
    }

    /**
     * @brief life cycle method onCreateViewHolder
     * @param parent :           object of parent
     * @param viewType :          object of viewtype
     * @return View : current view instance.
     */
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.recyclerview_row, parent, false);
        return new ViewHolder(view);
    }

    /**
     * @brief life cycle method onBindViewHolder
     * @param holder :           object of holder
     * @param position :          object of position
     */
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        if (mCameraButtons != null  && position < mCameraButtons.size()) {
            CameraButton cameras = mCameraButtons.get(position);
            if (cameras.getId() != -1) {
                holder.mYTextView1.setText(cameras.getCameraName());
                holder.mButtonImage.setImageDrawable(cameras.getDrawable());
                holder.mFavouriteIcon.setImageDrawable(cameras.getFavouriteDrawable());
                if (cameras.isTextcolourActive()) {
                    holder.mYTextView1.setTextColor(mContext.getResources()
                            .getColor(hmi.common.resources.R.color.color_top_bar_fg_text_color_1));
                    holder.itemView.setSoundEffectsEnabled(true);

                } else {
                    holder.mYTextView1.setTextColor(mContext.getResources()
                            .getColor(hmi.common.resources.R.color.color_app_bt_2_disabled_fg_text_color_1));
                    holder.itemView.setSoundEffectsEnabled(false);
                }
                if (position == mSelectedPosition) {
                    if (holder.mItemLayout != null) {
                        holder.mItemLayout.setBackground(CameraUtils.getResourceImage(mContext,
                                hmi.common.resources.R.drawable.app_grp_bt_1_bg_pressed));
                    }
                } else {
                    if (holder.mItemLayout != null) {
                        holder.mItemLayout.setBackground(CameraUtils.getResourceImage(mContext,
                                hmi.common.resources.R.drawable.app_grp_bt_1_bg));
                    }
                }
            } else {
                holder.mItemLayout.setAlpha(0);
                holder.itemView.setSoundEffectsEnabled(false);
            }
            if (holder.mYTextView1.getText() == "" || holder.mYTextView1.getText() == null) {
                holder.itemView.setVisibility(View.INVISIBLE);
            } else {
                holder.itemView.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * @brief life cycle method onBindViewHolder
     * @return  mData : size of data
     */
    @Override
    public int getItemCount() {
        int msize = 0;
        if (mCameraButtons != null) {
            msize = mCameraButtons.size();
        }
        return msize;
    }



    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView mYTextView1;
        ImageView mButtonImage;
        ImageView mFavouriteIcon;
        LinearLayout mItemLayout;

        ViewHolder(View itemView) {
            super(itemView);
            mYTextView1 = itemView.findViewById(R.id.morecam_icon_text);
            mButtonImage = itemView.findViewById(R.id.morecam_icon_image);
            mFavouriteIcon = itemView.findViewById(R.id.more_cam_icon_favourite);
            mItemLayout = itemView.findViewById(R.id.row_item_button);
            itemView.setOnClickListener(ViewHolder.this);
        }

        /**
         * @brief method for onclick
         * @param   view : view
         */
        @Override
        public void onClick(View view) {
            if (mClickListener != null) {
                mSelectedPosition = getAdapterPosition();
                mClickListener.onItemClick(view, getAdapterPosition());
            }
        }
    }

    /**
     * @brief method for getItem
     * @param   id : id
     */
    CameraButton getItem(int id) {
        return mCameraButtons.get(id);
    }



    /**
     * @brief method for setClickListener
     * @param   itemClickListener : clickListener
     */
    public void setClickListener(CameraRvcFragment itemClickListener) {
        mClickListener = itemClickListener;
    }

    /**
     * @brief method for ItemClickListener
     */
    public interface ItemClickListener {
        void onItemClick(View view, int position);
    }
}