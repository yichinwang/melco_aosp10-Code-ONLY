/**
 * @file        PersonalAccountCloudInfoAdapter.java
 * @brief       Adapter class used to show cloud info list
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Ashil.
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.cloudinfomenu.CloudInfoModel;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;



public class PersonalAccountCloudInfoAdapter extends RecyclerView.Adapter<CommonRecyclerViewHolder> {

    /**
     *  list item
     */
    private List<CloudInfoModel> mInfoModelList;

    /**
     * instance of Context
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Parameterized constructor to load  data.
     * @param context instance of Context
     * @param list data
     */
    public PersonalAccountCloudInfoAdapter(Context context, List<CloudInfoModel> list) {
        mLogUtility.info(LogUtilityConstants.PA_CLOUD_INFO_ADAPTER_CONSTRUCTOR);
        mContext = context;
        mInfoModelList = list;
    }

    /**
     * @brief to get view type.
     * @param position position
     * @return view type in that position
     */
    @Override
    public int getItemViewType(int position) {
        return mInfoModelList.get(position).getViewType();
    }

    @NonNull
    @Override
    public CommonRecyclerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        CommonRecyclerViewHolder viewHolder;
        if (viewType == CloudInfoModel.VIEW_TYPE_HEADING) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                    .cloud_info_list_item_1, parent, false);
            viewHolder = new CloudHeadingViewHolder(view);
        } else if (viewType == CloudInfoModel.VIEW_TYPE_CONTENT_WITH_IMAGE) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                    .cloud_info_list_item_2, parent, false);
            viewHolder = new CloudContentImageViewHolder(view);
        } else {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                    .cloud_info_list_item_3, parent, false);
            viewHolder = new CloudHeadingContentViewHolder(view);
        }
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull CommonRecyclerViewHolder holder, int position) {
        CloudInfoModel cloudInfoModel = mInfoModelList.get(position);
        if (holder.getItemViewType() == CloudInfoModel.VIEW_TYPE_HEADING) {
            CloudHeadingViewHolder viewHolder = (CloudHeadingViewHolder) holder;
            initCloudHeadingLayout(viewHolder, cloudInfoModel);
        } else if (holder.getItemViewType() == CloudInfoModel.VIEW_TYPE_CONTENT_WITH_IMAGE) {
            CloudContentImageViewHolder viewHolder = (CloudContentImageViewHolder) holder;
            initHeadingWithImageLayout(viewHolder, cloudInfoModel);
        } else {
            CloudHeadingContentViewHolder viewHolder = (CloudHeadingContentViewHolder) holder;
            initHeadingWithContentLayout(viewHolder, cloudInfoModel, position);
        }
    }

    /**
     * @brief Method to fill heading view type
     * @param holder view holder
     * @param cloudInfoModel model
     */
    private void initCloudHeadingLayout(CloudHeadingViewHolder holder, CloudInfoModel cloudInfoModel) {
        holder.mHeading.setText(cloudInfoModel.getHeading());
        holder.mCloudImage.setVisibility(cloudInfoModel.isShowCloudIcon()
                ? View.VISIBLE : View.GONE);
    }

    /**
     * @brief Method to fill content with image view type
     * @param holder view holder
     * @param cloudInfoModel model
     */
    private void initHeadingWithImageLayout(CloudContentImageViewHolder holder,
                                            CloudInfoModel cloudInfoModel) {
        holder.mContent.setText(cloudInfoModel.getContent());
        boolean isShowCloudIcon = cloudInfoModel.isShowCloudIcon();
        holder.mCloudImage.setVisibility(isShowCloudIcon ? View.VISIBLE : View.GONE);
        holder.mCarImage.setVisibility(isShowCloudIcon ? View.VISIBLE : View.GONE);
    }

    /**
     * @brief Method to fill content with heading view type
     * @param holder view holder
     * @param cloudInfoModel model
     */
    private void initHeadingWithContentLayout(CloudHeadingContentViewHolder holder,
                                              CloudInfoModel cloudInfoModel, int position) {
        holder.mHeading.setText(cloudInfoModel.getHeading());
        holder.mContent.setText(cloudInfoModel.getContent());
        holder.mHeading.setEnabled(cloudInfoModel.isViewEnabled());
        holder.mContent.setEnabled(cloudInfoModel.isViewEnabled());
        if (position == getItemCount() - 1 || position == getItemCount() - 2) {
            holder.mBottomDivider.getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
        }
    }


    @Override
    public int getItemCount() {
        return mInfoModelList.size();
    }

    /**
     * view holder of view type heading.
     */
    private class CloudHeadingViewHolder extends CommonRecyclerViewHolder {

        /**
         * Variable to hold for cloud image
         */
        private ImageView mCloudImage;

        /**
         * Variable to hold heading
         */
        private TextView mHeading;

        public CloudHeadingViewHolder(View view) {
            super(view);
            mCloudImage = view.findViewById(R.id.cloud_image);
            mHeading = view.findViewById(R.id.cloud_info_heading);
        }
    }

    /**
     * view holder of view type content with image.
     */
    private class CloudContentImageViewHolder extends CommonRecyclerViewHolder {

        /**
         * Variable to hold for content
         */
        private TextView mContent;

        /**
         * Variable to hold for cloud image
         */
        private ImageView mCloudImage;

        /**
         * Variable to hold for car image
         */
        private ImageView mCarImage;

        public CloudContentImageViewHolder(View view) {
            super(view);
            mContent = view.findViewById(R.id.cloud_info_content_text);
            mCloudImage = view.findViewById(R.id.imageView2);
            mCarImage = view.findViewById(R.id.imageView3);
        }
    }

    /**
     * view holder of view type content with heading.
     */
    private class CloudHeadingContentViewHolder extends CommonRecyclerViewHolder {

        /**
         * Variable to hold for divider line
         */
        private View mBottomDivider;

        /**
         * Variable to hold for heading
         */
        private TextView mHeading;

        /**
         * Variable to hold for content
         */
        private TextView mContent;

        public CloudHeadingContentViewHolder(View view) {
            super(view);
            mHeading = view.findViewById(R.id.cloud_info_heading);
            mContent = view.findViewById(R.id.cloud_info_content_text);
            mBottomDivider = view.findViewById(R.id.view_bottom);
        }
    }
}
