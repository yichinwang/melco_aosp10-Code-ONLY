/**
 * @file        ChangeAvatarAdapter.java
 * @brief       Adapter class used to show avatar list.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountAvatarDataSelected;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;



/**
 * @brief Class used to manage change avatar list.
 */
public class ChangeAvatarAdapter extends RecyclerView.Adapter
        <ChangeAvatarAdapter.ChangeAvatarViewHolder> {
    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * List of Avatars.
     */
    private final List<PersonalAvatarData> mAvatarList;

    /**
     * Application context.
     */
    private final Context mContext;

    /**
     * Variable to hold account name
     */
    private String mAccountName;

    /**
     * Variable to hold account name
     */
    private int mPageNumber;

    /**
     * Variable to hold Selected Avatar data.
     */
    private PersonalAvatarData mSelectedAvatarData;

    private IPersonalAccountAvatarDataSelected mPersonalAccountAvatarDataSelectedListener;

    /**
     * variable to hold avatar shape
     */
    private boolean mIsAvatarSquare;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of ChangeAvatarAdapter.
     * @param context : Application Context.
     * @param avatarView : Avatar list.
     * @param selectedImage : Selected avatar.
     * @param selectedName : Selected name.
     */
    public ChangeAvatarAdapter(Context context, List<PersonalAvatarData> avatarView,
                               int selectedImage, String selectedName, int pageNumber,
                               IPersonalAccountAvatarDataSelected mPersonalAccountAvatarDataSelected) {
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_CONSTRUCTOR);
        mAvatarList = new ArrayList<>(avatarView);
        mPageNumber = pageNumber;
        mPersonalAccountAvatarDataSelectedListener = mPersonalAccountAvatarDataSelected;
        mAccountName = selectedName;
        mScreenResolution = ScreenResolution.getInstance(context);
        mContext = context;
        mIsAvatarSquare = PersonalAccountServiceInterfaceManager
                .getInstance().isAvatarShapeSquare();
    }

    /**
     * @brief Called when a new avatar item need to be created
     * @param parent : Parent mView group
     * @param viewType : mView type of the new list
     * @return ChangeAvatarViewHolder: Returns a new ChangeAvatarViewHolder
     *
     */
    @NonNull
    @Override
    public ChangeAvatarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_ON_CREATE_VIEW_HOLDER_VIEW_TYPE, viewType);
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_profile_change_avatar, parent, false);
        return new ChangeAvatarViewHolder(view, this);
    }

    /**
     * @brief Called to display the data in the change avatar list item
     * @param holder : Instance of the ChangeAvatarViewHolder for the corresponding list item
     * @param position : Position of the current list item
     */
    @Override
    public void onBindViewHolder(@NonNull ChangeAvatarViewHolder holder, int position) {
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_POSITION, position);
        // Display image from external apk
        int avatarType = mAvatarList.get(position).getAvatarType();
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_AVATAR_TYPE, avatarType);

        if (mAvatarList.get(position).getAvatarSelected() == UiConstants.DATA_VALUE_ONE) {
            mSelectedAvatarData = mAvatarList.get(position);
            mPersonalAccountAvatarDataSelectedListener.updateSelectedAvatarData(mSelectedAvatarData);
            mPersonalAccountAvatarDataSelectedListener
                    .updateSelectedAvatarDataOnImageView(mSelectedAvatarData, mAccountName);
        }

        switch (avatarType) {
            case UiConstants.AVATAR_TYPE_IMAGE:
                String imageResourceId = mAvatarList.get(position).getFirstResourceId();
                holder.mImage.setImageDrawable(PersonalAccountUtilities.getDrawableResource(mContext,
                        imageResourceId));

                break;

            case UiConstants.AVATAR_TYPE_COLOR:
                if (mAccountName != null) {
                    if (mAccountName.equalsIgnoreCase(UiConstants.DEFAULT_NAME)) {
                        mAccountName = mContext.getString(
                                hmi.common.resources.R.string.pa_default_account_name);
                    } else if (mAccountName.equalsIgnoreCase(UiConstants.DEFAULT_SECOND_NAME)) {
                        mAccountName = mContext.getString(
                                hmi.common.resources.R.string.pa_default_second_account_name);
                    } else {
                        mLogUtility.info(LogUtilityConstants
                                .CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_NULL_DEFAULTNAME);
                    }

                    String text = mAccountName.substring(UiConstants.ACCOUNT_NAME_BEGIN_INDEX,
                            UiConstants.ACCOUNT_NAME_FIRST_INDEX);
                    String textColor = mAvatarList.get(position).getFirstResourceId();
                    String textBackgroundColor = mAvatarList.get(position).getSecondResourceId();
                    mLogUtility.info(LogUtilityConstants
                            .CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_TEXT_COLOR, textColor);
                    mLogUtility.info(LogUtilityConstants
                            .CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_TEXT_BG_COLOR, textBackgroundColor);
                    Bitmap colorBitmap = PersonalAccountUtilities
                            .getColorBasedBitmap(text, textColor, textBackgroundColor);
                    if (!mIsAvatarSquare) {
                        holder.mImage.setImageDrawable(PersonalAccountUtilities.createRoundedBitmapDrawable(
                                mContext.getResources(), colorBitmap));
                    } else {
                        holder.mImage.setImageBitmap(colorBitmap);
                    }
                } else {
                    mLogUtility.info(LogUtilityConstants
                            .CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_NULL_ACCOUNT_NAME);
                }
                break;

            default:
                mLogUtility.info(LogUtilityConstants
                        .CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_INVALID_AVATAR_TYPE);
                break;
        }

        boolean visible = (mAvatarList.get(position).getAvatarSelected() == UiConstants.DATA_VALUE_ONE);

        if (visible) {
            holder.mRelativeLayoutAvatar.setSelected(true);
            holder.mImage.setSelected(false);
        } else {
            holder.mRelativeLayoutAvatar.setSelected(false);
            holder.mImage.setSelected(false);
        }

    }

    /**
     * @brief Method to get item count.
     * @return int: avatar count.
     */
    @Override
    public int getItemCount() {
        int itemCount = 0;
        if (mAvatarList != null) {
            itemCount = mAvatarList.size();
        }
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_ITEM_COUNT, itemCount);
        return itemCount;
    }

    /**
     * @brief Method to get selected avatar.
     * @return int: Selected avatar id.
     */
    public PersonalAvatarData getSelectedAvatar() {
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_SELECTED_AVATAR);
        return mSelectedAvatarData;
    }

    /**
     * @brief Method to select avatar
     * @param position : position of avatar
     */
    private void select(int position) {
        mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_SELECT_POSITION, position);
        mSelectedAvatarData = mAvatarList.get(position);

        for (int i = 0; i < mAvatarList.size(); i++) {
            mAvatarList.get(i).setAvatarSelected(UiConstants.DATA_VALUE_ZERO);
        }
        mAvatarList.get(position).setAvatarSelected(UiConstants.DATA_VALUE_ONE);
        mSelectedAvatarData.setAvatarSelected(UiConstants.DATA_VALUE_ONE);
        PersonalAccountUtilities.setAvatarIdPosition(position);
        mPersonalAccountAvatarDataSelectedListener.updateSelectedAvatarData(mSelectedAvatarData);
        mPersonalAccountAvatarDataSelectedListener
                .updateSelectedAvatarDataOnImageView(mSelectedAvatarData, mAccountName);
        notifyDataSetChanged();
    }

    /**
     * @brief This is the mView holder class for change avatar list
     *
     */
    public static class ChangeAvatarViewHolder extends CommonRecyclerViewHolder implements View
            .OnClickListener {

        /**
         * Instance of ChangeAvatarAdapter.
         */
        private final ChangeAvatarAdapter mAdapter;

        /**
         * Instance of ImageView.
         */
        private final ImageView mImage;

        /**
         * Instance of ImageView.
         */
        private final RelativeLayout mRelativeLayoutAvatar;

        /**
         * Instance of LogUtility
         */
        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


        /**
         * @brief Constructor of ChangeAvatarViewHolder.
         * @param view : Current view.
         * @param adapter : Current adapter.
         */
        private ChangeAvatarViewHolder(View view, ChangeAvatarAdapter adapter) {
            super(view);
            mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_VIEW_HOLDER);
            mAdapter = adapter;
            mImage = view.findViewById(R.id.item_profile_change_avatar);
            mRelativeLayoutAvatar = view.findViewById(R.id.layout_item_avatar);
            view.setOnClickListener(ChangeAvatarViewHolder.this);
        }

        /**
         * @brief Method when mView clicked.
         * @param view : Clicked mView.
         *
         */
        @Override
        public void onClick(View view) {
            int position = getAdapterPosition();
            if (position >= 0) {
                mLogUtility.info(LogUtilityConstants.CHANGE_AVATAR_ADAPTER_VIEW_HOLDER_ON_CLICK);
                mAdapter.select(getAdapterPosition());
            }
        }
    }
}