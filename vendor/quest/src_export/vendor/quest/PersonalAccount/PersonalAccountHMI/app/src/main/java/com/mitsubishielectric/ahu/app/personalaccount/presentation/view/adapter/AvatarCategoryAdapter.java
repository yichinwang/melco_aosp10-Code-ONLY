/**
 * @file        AvatarCategoryAdapter.java
 * @brief       Adapter class used to show avatar list.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Fayaz Nizar
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter;

import android.content.Context;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;



/**
 * @brief Class used to manage change avatar list.
 */
public class AvatarCategoryAdapter extends RecyclerView.Adapter
        <AvatarCategoryAdapter.ChangeAvatarViewHolder> {

    private static OnItemSelectListener sOnItemSelectListener;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * List of Avatars.
     */
    private final List<PersonalAvatarData> mAvatarCategoryList;

    /**
     * Application context.
     */
    private final Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


    /**
     * @param context    : Application Context.
     * @param avatarView : Avatar list.
     * @brief Constructor of ChangeAvatarAdapter.
     */
    public AvatarCategoryAdapter(Context context, List<PersonalAvatarData> avatarView,
                                 OnItemSelectListener onItemSelectListener) {
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_CONSTRUCTOR);
        mAvatarCategoryList = new ArrayList<>(avatarView);
        mScreenResolution = ScreenResolution.getInstance(context);
        mContext = context;
        sOnItemSelectListener = onItemSelectListener;
    }

    /**
     * @param parent   : Parent mView group
     * @param viewType : mView type of the new list
     * @return ChangeAvatarViewHolder: Returns a new ChangeAvatarViewHolder
     * @brief Called when a new avatar item need to be created
     */
    @NonNull
    @Override
    public ChangeAvatarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_ON_CREATE_VIEW_HOLDER_VIEW_TYPE, viewType);
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_profile_avatar_category, parent, false);
        return new ChangeAvatarViewHolder(view, this);
    }

    /**
     * @param holder   : Instance of the ChangeAvatarViewHolder for the corresponding list item
     * @param position : Position of the current list item
     * @brief Called to display the data in the change avatar list item
     */
    @Override
    public void onBindViewHolder(@NonNull ChangeAvatarViewHolder holder, int position) {
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_POSITION, position);
        // Display image from external apk
        String categoryName = mAvatarCategoryList.get(position).getCategoryName();
        String categoriesName = PersonalAccountUtilities.getResourceString(mContext,  categoryName);
        holder.mCategoryName.setText(categoriesName);

        boolean visible = (PersonalAccountUtilities.getSelectedCategory()
                .equals(mAvatarCategoryList.get(position).getCategoryName()));

        holder.mRelativeLayout.setSelected(visible);
    }

    /**
     * @return int: avatar count.
     * @brief Method to get item count.
     */
    @Override
    public int getItemCount() {
        int itemCount = mAvatarCategoryList.size();
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_ITEM_COUNT, itemCount);
        return itemCount;
    }


    /**
     * @param position : position of avatar
     * @brief Method to select avatar
     */
    private void select(int position) {
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_SELECT_POSITION, position);
        sOnItemSelectListener.onItemSelect(position);
    }

    /**
     * @brief method to clear instance
     */
    public void nullifyCalBackInstance() {
        sOnItemSelectListener = null;
    }

    /**
     * @brief This is the mView holder class for change avatar list
     */
    public static class ChangeAvatarViewHolder extends CommonRecyclerViewHolder implements View
            .OnClickListener {

        /**
         * Instance of ChangeAvatarAdapter.
         */
        private final AvatarCategoryAdapter mAdapter;

        /**
         * Instance of ImageView.
         */
        private TextView mCategoryName;

        /**
         * Instance of ImageView.
         */
        private final RelativeLayout mRelativeLayout;

        /**
         * Instance of LogUtility
         */
        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        /**
         * Variable to track event time
         */
        private long mLastClickTime = 0;

        /**
         * @param view    : Current view.
         * @param adapter : Current adapter.
         * @brief Constructor of ChangeAvatarViewHolder.
         */
        private ChangeAvatarViewHolder(View view, AvatarCategoryAdapter adapter) {
            super(view);
            mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_VIEW_HOLDER);
            mAdapter = adapter;
            mCategoryName = view.findViewById(R.id.category_name);
            mRelativeLayout = view.findViewById(R.id.relative_layout_edit_list_item);
            view.setOnClickListener(ChangeAvatarViewHolder.this);
        }

        /**
         * @param view : Clicked mView.
         * @brief Method when mView clicked.
         */
        @Override
        public void onClick(View view) {
            int position = getAdapterPosition();
            if (SystemClock.elapsedRealtime() - mLastClickTime < UiConstants.ONE_SECOND) {
                return;
            }
            if (position >= 0) {
                mLastClickTime = SystemClock.elapsedRealtime();
                mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_VIEW_HOLDER_ON_CLICK);
                mAdapter.select(getAdapterPosition());
            }
        }
    }

    /**
     * The interface On item click listener.
     */
    public interface OnItemSelectListener {

        /**
         * On item click.
         *
         * @param position the position
         */
        void onItemSelect(int position);

    }

}