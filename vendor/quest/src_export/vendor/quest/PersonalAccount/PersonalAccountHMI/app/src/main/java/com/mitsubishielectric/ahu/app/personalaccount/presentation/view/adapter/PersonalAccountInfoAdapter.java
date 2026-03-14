/**
 * @file PersonalAccountListAdapter.java
 * @brief Adapter class for loading profile grid item.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 * ALL RIGHTS RESERVED.
 * @author Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.infomenu.InfoModel;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;



/**
 * @brief PersonalAccountListAdapter loads the profile grid item.
 */
public class PersonalAccountInfoAdapter extends RecyclerView.Adapter<PersonalAccountInfoAdapter.SourceViewHolder> {

    /**
     * Application context instance.
     */
    private Context mContext;

    /**
     * List of profiles.
     */
    private List<InfoModel> mProfileInfoList;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Variable to store grid item height
     */
    private int mGridHeight = UiConstants.DATA_VALUE_ZERO;

    /**
     * Instance of infoListener
     */
    private InfoListener mInfoListener;
    /**
     * Instance of infoListener
     */
    private Boolean mIsLayoutSet = false;


    /**
     * @brief Parameterized constructor to load profile data.
     * @param context : Application context.
     * @param items : List of Profile info.
     */
    public PersonalAccountInfoAdapter(Context context, List<InfoModel> items, InfoListener infoListener) {
        mScreenResolution = ScreenResolution.getInstance(mContext);
        mContext = context;
        mProfileInfoList = (List<InfoModel>) items;
        this.mInfoListener = infoListener;
        mIsLayoutSet = false;
    }

    /**
     * @brief Method to set max height for grid item
     * @param height : grid height
     */
    public void setGridHeightParam(int height) {
        mGridHeight = height;
        mIsLayoutSet = true;
        notifyDataSetChanged();
    }

    /**
     * @brief Method for listen recycler computation listener
     */
    public void onLayoutReady() {
        if (!mIsLayoutSet) {
            mInfoListener.infoListSetHeight(mGridHeight);

        }
    }

    @NonNull
    @Override
    public SourceViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View itemView = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.info_profile_grid, viewGroup, false);

        if (mScreenResolution != null) {
            int screenSie = mScreenResolution.getScreenSize();
            if (screenSie == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSie == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {

                itemView.setLayoutParams(new ViewGroup.LayoutParams(mContext.getResources()
                        .getInteger(R.integer.profile_info_grid_width), mContext.getResources()
                        .getInteger(R.integer.profile_info_grid_height)));

            } else if (PersonalAccountServiceInterfaceManager.getInstance().getCloudConnectionStatus()) {
                itemView.setLayoutParams(new ViewGroup.LayoutParams(mContext.getResources()
                        .getInteger(R.integer.profile_info_grid_width),
                        mGridHeight + mContext.getResources()
                                .getInteger(R.integer.profile_info_grid_cloud_height)));
            } else {
                itemView.setLayoutParams(new ViewGroup.LayoutParams(mContext.getResources()
                        .getInteger(R.integer.profile_info_grid_width),
                        mGridHeight + mContext.getResources()
                                .getInteger(R.integer.profile_info_grid_height)));
            }

        } else {
            mLogUtility.info(LogUtilityConstants.PA_ACC_INFO_ADAPTER_ONCREATE_VIEW_HOLDER_SCREEN_RESOLUTION_NULL);
        }

        return new SourceViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(SourceViewHolder viewHolder, int i) {
        InfoModel infoModel = mProfileInfoList.get(i);
        String profileInfoText = mContext.getString(infoModel.getInfoTitle());
        viewHolder.mTextContent.setText(profileInfoText);
        mLogUtility.info(LogUtilityConstants.PA_INFO_ADAPTER_BUILD_INFO_TEXT, profileInfoText);

        if (infoModel.getInfoDrawable() != InfoModel.INVALID_DATA) {
            Drawable drawable = mContext.getDrawable(infoModel.getInfoDrawable());
            viewHolder.mImageSubIcon.setImageDrawable(drawable);
        }

        viewHolder.mImageDot1.setVisibility(View.INVISIBLE);
        viewHolder.mImageDot2.setVisibility(View.INVISIBLE);
        viewHolder.mImageDot3.setVisibility(View.INVISIBLE);

        viewHolder.mTextContentSubContent1.setVisibility(View.INVISIBLE);
        viewHolder.mTextContentSubContent2.setVisibility(View.INVISIBLE);
        viewHolder.mTextContentSubContent3.setVisibility(View.INVISIBLE);

        for (int j = 0; j < infoModel.getInfoItems().size(); j++) {

            String text = mContext.getString(infoModel.getInfoItems().get(j));
            switch (j) {
                case 0:
                    viewHolder.mImageDot1.setVisibility(View.VISIBLE);
                    viewHolder.mTextContentSubContent1.setVisibility(View.VISIBLE);
                    viewHolder.mTextContentSubContent1.setText(text);
                    break;
                case 1:
                    viewHolder.mImageDot2.setVisibility(View.VISIBLE);
                    viewHolder.mTextContentSubContent2.setVisibility(View.VISIBLE);
                    viewHolder.mTextContentSubContent2.setText(text);
                    break;
                case 2:
                    viewHolder.mImageDot3.setVisibility(View.VISIBLE);
                    viewHolder.mTextContentSubContent3.setVisibility(View.VISIBLE);
                    viewHolder.mTextContentSubContent3.setText(text);
                    break;
                default:
                    mLogUtility.info(LogUtilityConstants.PA_ACC_INFO_ADAPTER_ONBIND_VIEW_HOLDER_OUTOF_LOOP);
                    break;
            }
        }
    }


    @Override
    public int getItemCount() {
        return mProfileInfoList.size();
    }

    public interface InfoListener {
        void infoListSetHeight(int height);
    }

    class SourceViewHolder extends RecyclerView.ViewHolder {
        /**
         * Variable to hold text content
         */
        private TextView mTextContent;

        /**
         * Variable to hold sub text content 1
         */
        private TextView mTextContentSubContent1;

        /**
         * Variable to hold dot 1
         */
        private ImageView mImageDot1;

        /**
         * Variable to hold sub text content 2
         */
        private TextView mTextContentSubContent2;

        /**
         * Variable to hold dot 2
         */
        private ImageView mImageDot2;

        /**
         * Variable to hold sub text content 3
         */
        private TextView mTextContentSubContent3;

        /**
         * Variable to hold dot 3
         */
        private ImageView mImageDot3;

        /**
         * Variable to hold Icon
         */
        private ImageView mImageSubIcon;

        /**
         * @param itemView : Current view.
         * @brief Parameterized constructor for loading view.
         */
        SourceViewHolder(View itemView) {
            super(itemView);
            mTextContent = itemView.findViewById(R.id.text_profile_info);
            mTextContentSubContent1 = itemView.findViewById(R.id.text_profile_info_subitem1);
            mTextContentSubContent2 = itemView.findViewById(R.id.text_profile_info_subitem2);
            mTextContentSubContent3 = itemView.findViewById(R.id.text_profile_info_subitem3);
            mImageDot1 = itemView.findViewById(R.id.img_circle_one);
            mImageDot2 = itemView.findViewById(R.id.img_circle_two);
            mImageDot3 = itemView.findViewById(R.id.img_circle_three);
            mImageSubIcon = itemView.findViewById(R.id.img_sub_icon);

            itemView.measure(
                    View.MeasureSpec.makeMeasureSpec(UiConstants.MEASURE_WIDTH_SPEC, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(UiConstants.MEASURE_HEIGHT_SPEC, View.MeasureSpec.UNSPECIFIED));

            if (mGridHeight < itemView.getMeasuredHeight()) {
                mGridHeight = itemView.getMeasuredHeight();
            }
        }
    }
}
