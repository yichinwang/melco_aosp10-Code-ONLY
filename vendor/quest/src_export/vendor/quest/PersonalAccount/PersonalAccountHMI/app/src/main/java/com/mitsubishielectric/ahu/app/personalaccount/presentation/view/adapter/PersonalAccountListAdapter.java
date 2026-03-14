/**
 * @file        PersonalAccountListAdapter.java
 * @brief       Adapter class for loading personal account grid item.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter;

import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_NAME;
import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_SECOND_NAME;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief PersonalAccountListAdapter loads the personal account list grid item.
 */
public class PersonalAccountListAdapter extends BaseAdapter {

    /**
     * Application context instance.
     */
    private final Context mContext;

    /**
     * List of accounts.
     */
    private ArrayList<PersonalAccountData> mAccountList;

    /**
     * Count of accounts.
     */
    private int mAccountCount;

    /**
     * Memory seat availability
     */
    private boolean mMemorySeatFeatureAvailability;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * variable to hold avatar shape
     */
    private boolean mIsAvatarSquare;

    /**
     * @brief Parameterized constructor to load account data.
     * @param context : Application context.
     * @param items : List of Account data.
     */
    /**
     * @brief Parameterized constructor to load account data.
     * @param context : Application context.
     * @param items : List of Account data.
     * @param isMemorySeatFeatureAvailable : Memory Seat Availability.
     */
    public PersonalAccountListAdapter(Context context, List<PersonalAccountData> items,
                                      boolean isMemorySeatFeatureAvailable) {
        mContext = context;
        mAccountList = new ArrayList<>();
        mAccountList.addAll(items);
        mAccountCount = items.size();
        mScreenResolution = ScreenResolution.getInstance(context);
        mMemorySeatFeatureAvailability = isMemorySeatFeatureAvailable;
        mIsAvatarSquare = PersonalAccountServiceInterfaceManager.getInstance()
                .isAvatarShapeSquare();
    }

    /**
     * @brief Method to get the account count.
     * @return int : count of account
     */
    @Override
    public int getCount() {
        mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_GET_COUNT, mAccountCount);
        return mAccountCount;
    }

    /**
     * @brief Method to get the Account data.
     * @param position : Position of account.
     * @return Object: Account data.
     */
    @Override
    public Object getItem(int position) {
        mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_GET_ITEM_POSITION, position);
        return mAccountList.get(position);
    }

    /**
     * @brief Method to get the item id.
     * @param position : Position of account.
     * @return id: Item id.
     */
    @Override
    public long getItemId(int position) {
        mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_GET_ITEM_ID, position);
        return position;
    }

    /**
     * Get a View that displays the data at the specified position in the data set.
     * @param position : The position of the item within the adapter's data set.
     * @param convertView : The old view to reuse, if possible.
     * @param parent : The parent that this view will eventually be attached to.
     * @return View: A View corresponding to the data at the specified position.
     */
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_GET_VIEW_POSITION, position);
        SourceViewHolder holder;
        View viewProfileView = convertView;
        if (viewProfileView == null) {
            // Load the adapter view.
            viewProfileView = LayoutInflater.from(parent.getContext()).inflate(
                    R.layout.item_profile_grid, parent, false);
            holder = new SourceViewHolder(viewProfileView);
            viewProfileView.setTag(holder);
        } else {
            holder = (SourceViewHolder) viewProfileView.getTag();
        }
        PersonalAccountData personalAccountData = (PersonalAccountData) getItem(position);
        holder.build(personalAccountData);
        if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (((PersonalAccountData) getItem(position)).isSelected() == UiConstants.ACTIVE_ACCOUNT) {
                holder.mImageAccountAvatar.getLayoutParams().width = mContext.getResources().getInteger(
                        R.integer.avatar_image_layout_width_highlighted);
                holder.mImageAccountAvatar.getLayoutParams().height = mContext.getResources().getInteger(
                        R.integer.avatar_image_layout_height_highlighted);
                holder.mImageAccountAvatar.requestLayout();
                if (PersonalAccountServiceInterfaceManager.getInstance().getCloudConnectionStatus()
                        && personalAccountData.getCpaConnect() == PersonalAccountConstants.CONNECTED_ACCOUNT) {
                    holder.mImageCloud.setVisibility(View.VISIBLE);
                } else {
                    holder.mImageCloud.setVisibility(View.GONE);
                }
                int memorySeat = personalAccountData.getMemorySeat();
                mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_MEMORY_SEAT_SLELECTED, memorySeat);
                // Dummy drawable to allocate space at the bottom to have alignment with driver name
                Drawable defaultDrawable = holder.mImageMemorySeat.getContext().getDrawable(
                        hmi.common.resources.R.drawable.ic_memory_seat_large_1_64);
                if (memorySeat > UiConstants.ACCOUNT_MEMORY_SEAT_MIN_COUNT && memorySeat
                        <= UiConstants.ACCOUNT_MEMORY_SEAT_MAX_COUNT && mMemorySeatFeatureAvailability) {
                    Drawable drawable =
                            holder.mImageMemorySeat.getContext().getDrawable(
                                    (memorySeat == UiConstants.MEMORY_SEAT_SETTING_1
                                            ? hmi.common.resources.R.drawable.ic_memory_seat_large_1_selected_64 :
                                            hmi.common.resources.R.drawable.ic_memory_seat_large_2_selected_64));
                    holder.mImageMemorySeat.setImageDrawable(drawable);
                    holder.mImageMemorySeat.setVisibility(View.VISIBLE);
                } else if (mMemorySeatFeatureAvailability
                        && memorySeat <= UiConstants.ACCOUNT_MEMORY_SEAT_MIN_COUNT) {
                    // This block of code is to handle Driver Name and Memory seat alignment
                    holder.mImageMemorySeat.setImageDrawable(defaultDrawable);
                    holder.mImageMemorySeat.setVisibility(View.INVISIBLE);
                } else {
                    holder.mImageMemorySeat.setImageDrawable(defaultDrawable);
                    holder.mImageMemorySeat.setVisibility(View.INVISIBLE);
                }
                holder.mTextAccountName.setSelected(true);
            } else {
                holder.mImageAccountAvatar.getLayoutParams().width = mContext.getResources().getInteger(
                        R.integer.avatar_image_layout_width_normal);
                holder.mImageAccountAvatar.getLayoutParams().height = mContext.getResources().getInteger(
                        R.integer.avatar_image_layout_height_normal);
                holder.mImageAccountAvatar.requestLayout();
                if (PersonalAccountServiceInterfaceManager.getInstance().getCloudConnectionStatus()
                        && personalAccountData.getCpaConnect() == PersonalAccountConstants.CONNECTED_ACCOUNT) {
                    holder.mImageCloud.setVisibility(View.VISIBLE);
                } else {
                    holder.mImageCloud.setVisibility(View.GONE);
                }
                int memorySeat = personalAccountData.getMemorySeat();
                mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_MEMORY_SEAT_UNSLELECTED, memorySeat);
                // Dummy drawable to allocate space at the bottom to have alignment with driver name
                Drawable defaultDrawable = holder.mImageMemorySeat.getContext().getDrawable(
                        hmi.common.resources.R.drawable.ic_memory_seat_small_1_64);
                if (memorySeat > UiConstants.ACCOUNT_MEMORY_SEAT_MIN_COUNT && memorySeat
                        <= UiConstants.ACCOUNT_MEMORY_SEAT_MAX_COUNT && mMemorySeatFeatureAvailability) {
                    Drawable drawable = holder.mImageMemorySeat.getContext().getDrawable(
                            (memorySeat == UiConstants.MEMORY_SEAT_SETTING_1
                                    ? hmi.common.resources.R.drawable.ic_memory_seat_small_1_64 :
                                    hmi.common.resources.R.drawable.ic_memory_seat_small_2_64));
                    holder.mImageMemorySeat.setImageDrawable(drawable);
                    holder.mImageMemorySeat.setVisibility(View.VISIBLE);
                } else if (mMemorySeatFeatureAvailability
                        && memorySeat <= UiConstants.ACCOUNT_MEMORY_SEAT_MIN_COUNT) {
                    // This block of code is to handle Driver Name and Memory seat alignment
                    holder.mImageMemorySeat.setImageDrawable(defaultDrawable);
                    holder.mImageMemorySeat.setVisibility(View.INVISIBLE);
                } else {
                    holder.mImageMemorySeat.setImageDrawable(defaultDrawable);
                    holder.mImageMemorySeat.setVisibility(View.INVISIBLE);
                }
            }
        } else {
            int memorySeat = personalAccountData.getMemorySeat();
            if (((PersonalAccountData) getItem(position)).isSelected() == UiConstants.ACTIVE_ACCOUNT) {
                mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_MEMORY_SEAT_SLELECTED, memorySeat);
                if (memorySeat > UiConstants.ACCOUNT_MEMORY_SEAT_MIN_COUNT && memorySeat
                        <= UiConstants.ACCOUNT_MEMORY_SEAT_MAX_COUNT && mMemorySeatFeatureAvailability) {
                    Drawable drawable =
                            holder.mImageMemorySeat.getContext().getDrawable(
                                    (memorySeat == UiConstants.MEMORY_SEAT_SETTING_1
                                            ? hmi.common.resources.R.drawable.ic_memory_seat_small_1_selector :
                                            hmi.common.resources.R.drawable.ic_memory_seat_small_2_selector));
                    holder.mImageMemorySeat.setImageDrawable(drawable);
                    holder.mImageMemorySeat.setVisibility(View.VISIBLE);
                    holder.mImageMemorySeat.setSelected(true);
                } else {
                    holder.mImageMemorySeat.setImageDrawable(null);
                    holder.mImageMemorySeat.setVisibility(View.GONE);
                    holder.mImageMemorySeat.setSelected(false);
                }

                holder.mBgLayout.setSelected(true);
                holder.mTextAccountName.setSelected(true);
                holder.mImageAccountAvatar.setSelected(false);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_MEMORY_SEAT_SLELECTED, memorySeat);
                if (memorySeat > UiConstants.ACCOUNT_MEMORY_SEAT_MIN_COUNT && memorySeat
                        <= UiConstants.ACCOUNT_MEMORY_SEAT_MAX_COUNT && mMemorySeatFeatureAvailability) {
                    Drawable drawable =
                            holder.mImageMemorySeat.getContext().getDrawable(
                                    (memorySeat == UiConstants.MEMORY_SEAT_SETTING_1
                                            ? hmi.common.resources.R.drawable.ic_memory_seat_small_1_selector :
                                            hmi.common.resources.R.drawable.ic_memory_seat_small_2_selector));
                    holder.mImageMemorySeat.setImageDrawable(drawable);
                    holder.mImageMemorySeat.setVisibility(View.VISIBLE);
                } else {
                    holder.mImageMemorySeat.setImageDrawable(null);
                    holder.mImageMemorySeat.setVisibility(View.GONE);
                }
                holder.mImageMemorySeat.setSelected(false);
                holder.mImageAccountAvatar.setSelected(false);
                holder.mBgLayout.setSelected(false);
                holder.mTextAccountName.setSelected(false);

            }
            if (PersonalAccountServiceInterfaceManager.getInstance().getCloudConnectionStatus()
                    && personalAccountData.getCpaConnect() == PersonalAccountConstants.CONNECTED_ACCOUNT) {
                holder.mImageCloud.setVisibility(View.VISIBLE);
            } else {
                holder.mImageCloud.setVisibility(View.GONE);
            }
        }
        return viewProfileView;
    }

    /**
     * @brief Method to reload contents in the adapter.
     * @param items : List of AccountData which contain account details.
     */
    public void reloadContents(List<PersonalAccountData> items) {
        mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_RELOAD_SIZE, items.size() + "SIZE");
        mAccountList = new ArrayList<>();
        mAccountList.addAll(items);
        mAccountCount = items.size();
        this.notifyDataSetChanged();
    }

    /**
     * @brief Method to get the items
     * @return mAccountList: PersonalAccountData
     */
    public List<PersonalAccountData> getItems() {
        return new ArrayList<>(mAccountList);
    }

    /**
     * @brief SourceViewHolder class for loading the components.
     */
    public class SourceViewHolder {

        /**
         * Object for account item.
         */
        private PersonalAccountData mAccountItem;

        /**
         * Image view for account avatar image.
         */
        private ImageView mImageAccountAvatar;

        /**
         * Image view for account cloud image.
         */
        private ImageView mImageCloud;

        /**
         * Text view for account name.
         */
        private TextView mTextAccountName;

        /**
         * Linearlayout for avatar image
         */
        private LinearLayout mAvatarImageLinearLayout;

        /**
         * Text view for memory seat number.
         */
        private ImageView mImageMemorySeat;

        /*
         *  Linearlayout which holds profilename
         */
        private LinearLayout mProfileLinearLayout;

        private ConstraintLayout mBgLayout;

        /**
         * Instance of LogUtility
         */
        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        /**
         * @brief Parameterized constructor for loading view.
         * @param view : Current view.
         */
        private SourceViewHolder(View view) {
            // Load account image and name.
            mImageAccountAvatar = view.findViewById(R.id.img_profile_avatar);
            mImageCloud =  view.findViewById(R.id.img_cloud);
            mTextAccountName = view.findViewById(R.id.text_profile_name);
            // Load memory seat number.
            mImageMemorySeat = view.findViewById(R.id.img_profile_memory_seat_number);
            mImageMemorySeat.setVisibility(View.INVISIBLE);
            mAvatarImageLinearLayout = view.findViewById(R.id.linear_layout_img_profile_avatar);
            mProfileLinearLayout = view.findViewById(R.id.linear_layout_profile_name);
            mBgLayout = view.findViewById(R.id.relative_layout_profile_grid_item);
        }

        /**
         * @brief Method to get the view data.
         * @return PersonalAccountData : Instance of PersonalAccountData
         */
        public PersonalAccountData getProfileItem() {
            return mAccountItem;
        }

        /**
         * @brief Method to build and load the view.
         * @param accountData : Account data need to load.
         */
        private void build(PersonalAccountData accountData) {
            if (accountData != null) {
                mAccountItem = accountData;
                buildAvatar();
                // Get account name.
                String accountName = accountData.getName();
                if (accountName != null) {
                    if (accountName.equalsIgnoreCase(DEFAULT_NAME)) {
                        accountName = mContext.getString(hmi.common.resources.R.string.pa_default_account_name);
                    } else if (accountName.equalsIgnoreCase(DEFAULT_SECOND_NAME)) {
                        accountName = mContext.getString(hmi.common.resources.R.string.pa_default_second_account_name);

                    } else {
                        mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_NOT_A_DEFAULT_PROFILE);
                    }
                    mTextAccountName.setText(PersonalAccountUtilities.unicodeWrap(accountName));
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_ACC_NAME_NULL);
                }
                // Get active account details.
                int isActiveProfile = accountData.isSelected();
                mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_ACTIVE_ACCOUNT, isActiveProfile);
                // Get memory seat details.
                int memorySeat = accountData.getMemorySeat();
                mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_MEMORY_SEAT_COUNT, memorySeat);
                // Dummy drawable to allocate space at the bottom to have alignment with driver name
                Drawable defaultDrawable = mImageMemorySeat.getContext().getDrawable(
                        hmi.common.resources.R.drawable.ic_memory_seat_small_1_64);
                if (memorySeat > UiConstants.ACCOUNT_MEMORY_SEAT_MIN_COUNT && memorySeat
                        <= UiConstants.ACCOUNT_MEMORY_SEAT_MAX_COUNT && mMemorySeatFeatureAvailability) {
                    Drawable drawable = mImageMemorySeat.getContext().getDrawable(
                            (memorySeat == UiConstants.MEMORY_SEAT_SETTING_1
                                    ? hmi.common.resources.R.drawable.ic_memory_seat_small_1_64 :
                                    hmi.common.resources.R.drawable.ic_memory_seat_small_2_64));

                    mImageMemorySeat.setImageDrawable(drawable);
                    mImageMemorySeat.setVisibility(View.VISIBLE);
                } else if (mMemorySeatFeatureAvailability
                        && memorySeat <= UiConstants.ACCOUNT_MEMORY_SEAT_MIN_COUNT) {
                    // This block of code is to handle Driver Name and Memory seat alignment
                    mImageMemorySeat.setImageDrawable(defaultDrawable);
                    mImageMemorySeat.setVisibility(View.INVISIBLE);
                } else {
                    mImageMemorySeat.setImageDrawable(defaultDrawable);
                    mImageMemorySeat.setVisibility(View.INVISIBLE);
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_ACC_DATA_NULL);
            }
        }

        /**
         * @brief Method to build avatar
         */
        private void buildAvatar() {
            PersonalAvatarData personalAvatarData = mAccountItem.getAvatarData();
            if (personalAvatarData != null) {
                int avatarType = personalAvatarData.getAvatarType();
                mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_AVATAR_TYPE, avatarType);
                switch (avatarType) {
                    case UiConstants.AVATAR_TYPE_IMAGE:
                        String imageResourceId = personalAvatarData.getFirstResourceId();
                        loadAvatarImage(imageResourceId);
                        break;

                    case UiConstants.AVATAR_TYPE_COLOR:
                        String activeAccountName = mAccountItem.getName();
                        String textColor = personalAvatarData.getFirstResourceId();
                        String textBackgroundColor = personalAvatarData.getSecondResourceId();
                        loadAvatarColor(activeAccountName, textColor, textBackgroundColor);
                        break;

                    default:
                        mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_AVATAR_INVALID_TYPE);
                        break;
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_BUILD_AVATAR_NULL_AVATAR_DATA_INSTANCE);
            }
        }

        /**
         * @brief Method to load avatar image
         * @param imageResourceId : id of image resource
         */
        private void loadAvatarImage(String imageResourceId) {
            Drawable drawable;
            mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_LOAD_AVATAR_ID, imageResourceId);
            if (imageResourceId != null) {
                drawable = PersonalAccountUtilities.getDrawableResource(mContext, imageResourceId);
                if (drawable != null) {
                    mImageAccountAvatar.setImageDrawable(drawable);
                } else {

                    mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_LOAD_AVATAR_IMAGE_ACCDATA_DRAWABLE_NULL);
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_LOAD_AVATAR_IMAGE_ACCDATA_RESOURCE_ID_NULL);
            }
        }

        /**
         * @brief Method to load avatar color
         * @param activeAccountName : name of active account
         * @param textColor : color of text
         * @param textBackgroundColor : background color of text
         */
        private void loadAvatarColor(String activeAccountName, String textColor, String textBackgroundColor) {
            mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_LOAD_COLOR_TEXT_COLOR, textColor);
            mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_LOAD_COLOR_TEXT_BG_COLOR, textBackgroundColor);
            if (activeAccountName != null && textColor != null && textBackgroundColor != null) {

                if (activeAccountName.equalsIgnoreCase(DEFAULT_NAME)) {
                    activeAccountName =  mContext.getString(
                            hmi.common.resources.R.string.pa_default_account_name);
                } else if (activeAccountName.equalsIgnoreCase(DEFAULT_SECOND_NAME)) {
                    activeAccountName =  mContext.getString(
                            hmi.common.resources.R.string.pa_default_second_account_name);
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_LOAD_AVATAR_COLOR_NOT_A_DEFAULT_COLOR);
                }
                String text = activeAccountName.substring(UiConstants.ACCOUNT_NAME_BEGIN_INDEX,
                        UiConstants.ACCOUNT_NAME_FIRST_INDEX);
                Bitmap colorBitmap = PersonalAccountUtilities
                        .getColorBasedBitmap(text, textColor, textBackgroundColor);
                if (!mIsAvatarSquare) {
                    mImageAccountAvatar.setImageDrawable(PersonalAccountUtilities.createRoundedBitmapDrawable(
                            mContext.getResources(), colorBitmap));
                } else {
                    mImageAccountAvatar.setImageBitmap(colorBitmap);
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_LIST_ADAPTER_LOAD_AVATAR_COLOR_NULL);
            }
        }
    }
}