/**
 * @file        EditPersonalAccountListAdapter.java
 * @brief       Adapter class used to show edit profile list
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Al Ameen M.
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter;

import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_NAME;
import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_SECOND_NAME;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_EDIT_NAME;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_MEMORY_SEAT;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuItem;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;



/**
 * Class used to manage edit profile list.
 */
public class EditPersonalAccountListAdapter extends RecyclerView.Adapter<CommonRecyclerViewHolder> {

    /**
     * Variable to store listener for handle click of list item..
     */
    private static OnItemClickListener sOnItemClickListener;
    /**
     * Store a member variable for the edit profile list
     */
    private List<EditMenuItem> mEditProfileList = new ArrayList<>();
    /**
     * Application context instance.
     */
    private Context mContext;
    /**
     * Store the distraction status.
     */
    private boolean mDistractionStatus = false;
    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition;
    /**
     * variable for disabling initial highlight.
     */
    private boolean mEnableHighLight = false;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);
    /**
     * Instance of ScreenResolution class.
     */
    private ScreenResolution mScreenResolution;
    /**
     * variable to hold account name
     */
    private String mAccountName;

    /**
     * variable to hold current active profile pop up size.
     */
    private int mProfilePopupSize;
    /**
     * variable to hold current active profile memory seat.
     */
    private int mProfileMemorySeat;

    /**
     * variable to enable None option
     */
    private boolean mProfileMemorySeatNoneEnable;

    /**
     * @brief Instantiates a new Edit personal account list adapter.
     * @param context : the context
     * @param editProfileList :  Pass the edit profile list array into the constructor
     * @param poUpSize : the pop up size
     * @param memorySeat : the memory seat
     * @param accountName : the account name
     * @param isEnableMemorySeatNone : Memory seat none enable
     * @param onItemClickListener : listener for item click events.
     */
    public EditPersonalAccountListAdapter(Context context, List<EditMenuItem> editProfileList,
                                          int poUpSize, int memorySeat, String accountName,
                                          boolean isEnableMemorySeatNone,
                                          OnItemClickListener onItemClickListener) {
        sOnItemClickListener = onItemClickListener;
        mLogUtility.info(LogUtilityConstants.EDIT_PA_ADAPTER_CONSTRUCTOR);
        mContext = context;
        mEditProfileList.addAll(editProfileList);
        mScreenResolution = ScreenResolution.getInstance(mContext);
        mProfilePopupSize = poUpSize;
        mProfileMemorySeat = memorySeat;
        mAccountName = accountName;
        mProfileMemorySeatNoneEnable = isEnableMemorySeatNone;
    }

    /**
     * Sets profile popup size.
     *
     * @param mProfilePopupSize the m profile popup size
     */
    public void setProfilePopupSize(int mProfilePopupSize) {
        this.mProfilePopupSize = mProfilePopupSize;
    }

    /**
     * Sets profile memory seat.
     *
     * @param mProfileMemorySeat the m profile memory seat
     */
    public void setProfileMemorySeat(int mProfileMemorySeat) {
        this.mProfileMemorySeat = mProfileMemorySeat;
    }

    /**
     * Method to set account name
     * @param accountName The current account name.
     */
    public void setAccountName(String accountName) {
        this.mAccountName = accountName;
    }

    /**
     * Method to set profile memory seat none to be shown or not
     * @param mProfileMemorySeatNoneEnable Enable memory seat none
     */
    public void setProfileMemorySeatNoneEnable(boolean mProfileMemorySeatNoneEnable) {
        this.mProfileMemorySeatNoneEnable = mProfileMemorySeatNoneEnable;
    }

    /**
     * Called when a new edit profile list item need to be created
     *
     * @param parent   : Parent view group
     * @param viewType : view type of the new list
     * @return EditProfileListViewHolder: Returns a new EditProfileListViewHolder
     */
    @NonNull
    @Override
    public CommonRecyclerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        mLogUtility.info(LogUtilityConstants.EDIT_PA_ADAPTER_ON_CREATE_VIEW_HOLDER_VIEW_TYPE, viewType);
        CommonRecyclerViewHolder holder;
        View view;
        if (viewType == EditMenuItem.TYPE_RADIO) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                    .edit_profile_list_item_2, parent, false);
            holder = new EditProfileRadioViewHolder(view);
        } else if (viewType == EditMenuItem.TYPE_CLOUD) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                    .edit_profile_list_item_3, parent, false);
            holder = new EditProfileCloudListViewHolder(view);
        } else {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                    .edit_profile_list_item_1, parent, false);
            holder = new EditProfileListViewHolder(view);
        }
        return holder;
    }


    @Override
    public int getItemViewType(int position) {
        EditMenuItem editMenuItem = mEditProfileList.get(position);
        return editMenuItem.getListItemType();
    }

    /**
     * Method to display the data in the edit profile list item
     *
     * @param holder   : Instance of the EditProfileListViewHolder for the corresponding list item
     * @param position : Position of the current list item
     */
    @Override
    public void onBindViewHolder(@NonNull CommonRecyclerViewHolder holder, int position) {
        mLogUtility.info(LogUtilityConstants.EDIT_PA_ADAPTER_ON_BIND_VIEW_HOLDER_POSITION, position);

        EditMenuItem editMenuItem = mEditProfileList.get(position);
        if (editMenuItem.getListItemType() == EditMenuItem.TYPE_RADIO) {
            EditProfileRadioViewHolder radioViewHolder = (EditProfileRadioViewHolder) holder;
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) radioViewHolder
                    .mEditList.getLayoutParams();
            params.setMargins(UiConstants.SCROLL_INDEX_ZERO,
                    UiConstants.SCROLL_INDEX_ZERO, UiConstants.SCROLL_INDEX_ZERO,
                    (int) mContext.getResources().getDimension(R.dimen.edit_profile_item_list_marginTop));
            setupRadioItem(radioViewHolder, editMenuItem);

        } else if (editMenuItem.getListItemType() == EditMenuItem.TYPE_CLOUD) {
            EditProfileCloudListViewHolder cloudViewHolder = (EditProfileCloudListViewHolder) holder;
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) cloudViewHolder
                    .mEditList.getLayoutParams();
            params.setMargins(UiConstants.SCROLL_INDEX_ZERO,
                    UiConstants.SCROLL_INDEX_ZERO, UiConstants.SCROLL_INDEX_ZERO,
                    (int) mContext.getResources().getDimension(R.dimen.edit_profile_item_list_marginTop));
            setUpCloudItem(cloudViewHolder, editMenuItem);
        } else {

            EditProfileListViewHolder viewHolder = (EditProfileListViewHolder) holder;
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) viewHolder
                    .mEditList.getLayoutParams();
            params.setMargins(UiConstants.SCROLL_INDEX_ZERO,
                    UiConstants.SCROLL_INDEX_ZERO, UiConstants.SCROLL_INDEX_ZERO,
                    (int) mContext.getResources().getDimension(R.dimen.edit_profile_item_list_marginTop));
            setupListItem(viewHolder, editMenuItem);
        }
        // Checking selected item for highlighting
        holder.updateTuneKnob(position, mSelectedItemPosition, mEnableHighLight);
    }

    /**
     * @brief Method to set cloud view type
     * @param cloudViewHolder cloud view hold
     * @param editMenuItem item to be filled
     */
    private void setUpCloudItem(EditProfileCloudListViewHolder cloudViewHolder, EditMenuItem editMenuItem) {
        String content = mContext.getString(editMenuItem.getMenuName());
        String editListValue = "";
        int vehicleModel = PersonalAccountServiceInterfaceManager.getInstance().getVehicleModel();
        if (vehicleModel == PersonalAccountConstants.VehicleModel.DT25) {
            editListValue = String.format(content, UiConstants.BRAND_NAME);
        } else {
            editListValue = String.format(content, UiConstants.BRAND_NAME_FCA);
        }
        boolean isAffected = editMenuItem.isAffectedByDd();
        boolean isEnabled = true;
        if (isAffected && mDistractionStatus) {
            isEnabled = false;
        }
        cloudViewHolder.mTextViewProfileDetails.setText(editListValue);
        cloudViewHolder.mTextViewProfileDetails.setEnabled(isEnabled);

        Drawable cloudImage = mContext.getDrawable(isEnabled
                ? hmi.common.resources.R.drawable.ic_cloud_active
                : hmi.common.resources.R.drawable.ic_cloud_disabled);
        cloudViewHolder.mCloudImage.setImageDrawable(cloudImage);

        Drawable infoDrawable = mContext.getDrawable(isEnabled
                ? hmi.common.resources.R.drawable.ic_info_40
                : hmi.common.resources.R.drawable.ic_info_disabled_40);
        cloudViewHolder.mCloudInfoImage.setImageDrawable(infoDrawable);
        cloudViewHolder.mCloudInfoImage.setSoundEffectsEnabled(isEnabled);

        Drawable drawable  = mContext.getDrawable(editMenuItem.getNavDrawable());
        if (!isEnabled) {
            drawable =  mContext.getDrawable(hmi.common.resources.R.drawable.ic_arrow_right_disabled_40);
        }
        drawable.setAutoMirrored(true);
        cloudViewHolder.mImageListArrow.setImageDrawable(drawable);
    }


    /**
     * Sets list item.
     *
     * @param holder   the holder
     * @param menuItem the menu item
     */
    private void setupListItem(EditProfileListViewHolder holder, EditMenuItem menuItem) {
        String editListValue = null;
        int vehicleModel = PersonalAccountServiceInterfaceManager.getInstance().getVehicleModel();
        if (menuItem.getMenuName() == hmi.common.resources.R.string.pa_button_text_fca_account) {
            String content = mContext.getString(menuItem.getMenuName());
            if (vehicleModel == PersonalAccountConstants.VehicleModel.DT25) {
                editListValue = String.format(content, UiConstants.BRAND_NAME);
            } else {
                editListValue = String.format(content, UiConstants.BRAND_NAME_FCA);
            }
        } else {
            editListValue = mContext.getString(menuItem.getMenuName());
        }

        int screenSize = mScreenResolution.getScreenSize();
        boolean isAffected = menuItem.isAffectedByDd();
        boolean isEnabled = true;
        if (isAffected && mDistractionStatus) {
            isEnabled = false;
        }

        if (menuItem.getMenuHint().equals(TEXT_EDIT_PROFILE_LIST_ITEM_EDIT_NAME)) {
            if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                if (mAccountName != null) {
                    if (mAccountName.equalsIgnoreCase(DEFAULT_NAME)) {
                        mAccountName =  mContext.getString(
                                hmi.common.resources.R.string.pa_default_account_name);
                    } else if (mAccountName.equalsIgnoreCase(DEFAULT_SECOND_NAME)) {
                        mAccountName =  mContext.getString(
                                hmi.common.resources.R.string.pa_default_second_account_name);
                    } else {
                        mLogUtility.info(LogUtilityConstants.EDIT_PA_LIST_ADAPTER_SETUP_LIST_ITEM_NOT_DEFAULT);
                    }
                    editListValue = String.format("%s : %s",
                            editListValue, PersonalAccountUtilities.unicodeWrap(mAccountName));
                }
            }
        }
        holder.mTextViewProfileDetails.setText(editListValue);
        holder.mTextViewProfileDetails.setEnabled(isEnabled);

        Drawable drawable  = mContext.getDrawable(menuItem.getNavDrawable());
        if (menuItem.getNavDrawable() == hmi.common.resources.R.drawable.ic_arrow_right_40) {
            drawable.setAutoMirrored(true);
            if (!isEnabled) {
                drawable = mContext.getDrawable(hmi.common.resources.R.drawable.ic_arrow_right_disabled_40);
            }
        } else {
            //menuItem.getNavDrawable() == hmi.common.resources.R.drawable.ic_info_56
            if (!isEnabled) {
                drawable = mContext.getDrawable(hmi.common.resources.R.drawable.ic_info_disabled_40);
            } else {
                drawable = mContext.getDrawable(hmi.common.resources.R.drawable.ic_info_40);
            }
        }
        holder.mImageListArrow.setImageDrawable(drawable);
    }

    /**
     * Sets radio item.
     *
     * @param holder   the holder
     * @param menuItem the menu item
     */
    private void setupRadioItem(EditProfileRadioViewHolder holder, EditMenuItem menuItem) {

        boolean isAffected = menuItem.isAffectedByDd();
        boolean isEnabled = true;
        holder.mRejectToneLayout1.setVisibility(View.GONE);

        if (isAffected && mDistractionStatus) {
            isEnabled = false;
        }

        boolean b1Selected = false;
        boolean b2Selected = false;
        boolean b3Selected = false;

        if (menuItem.getMenuHint().equals(TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE)) {
            switch (mProfilePopupSize) {
                case UiConstants.POPUP_SIZE_OFF:
                    b1Selected = true;
                    break;
                case UiConstants.POPUP_SIZE_SMALL:
                    b2Selected = true;
                    break;
                case UiConstants.POPUP_SIZE_LARGE:
                    b3Selected = true;
                    break;
                default:
                    break;
            }
            holder.mRadioButtonOne.setClickable(true);
            holder.mRadioButtonOne.setEnabled(true);
            holder.mRadioButtonOne.setSoundEffectsEnabled(isEnabled);
            holder.mRadioButtonTwo.setSoundEffectsEnabled(isEnabled);
            holder.mRadioButtonThree.setSoundEffectsEnabled(isEnabled);
        } else if (menuItem.getMenuHint().equals(TEXT_EDIT_PROFILE_LIST_ITEM_MEMORY_SEAT)) {
            switch (mProfileMemorySeat) {
                case UiConstants.MEMORY_SEAT_SETTING_NONE:
                    b1Selected = true;
                    break;
                case UiConstants.MEMORY_SEAT_SETTING_1:
                    b2Selected = true;
                    break;
                case UiConstants.MEMORY_SEAT_SETTING_2:
                    b3Selected = true;
                    break;
                default:
                    break;
            }
            holder.mRadioButtonTwo.setSoundEffectsEnabled(isEnabled);
            holder.mRadioButtonThree.setSoundEffectsEnabled(isEnabled);
            if (!mProfileMemorySeatNoneEnable) {
                holder.mRadioButtonOne.setEnabled(false);
                holder.mRadioButtonOne.setSoundEffectsEnabled(false);
            } else {
                holder.mRadioButtonOne.setEnabled(true);
                holder.mRadioButtonOne.setSoundEffectsEnabled(true);
            }

            mLogUtility.info(LogUtilityConstants.EDIT_PA_ADAPTER_ISENABLE, isEnabled);
            mLogUtility.info(LogUtilityConstants.EDIT_PA_ADAPTER_MEMORYSEATNONENABLE, mProfileMemorySeatNoneEnable);
            holder.mRadioButtonOne.setEnabled(mProfileMemorySeatNoneEnable && isEnabled);
            holder.mRadioButtonOne.setSoundEffectsEnabled(isEnabled);
            holder.mRejectToneLayout1.setVisibility(
                    mProfileMemorySeatNoneEnable && isEnabled ? View.GONE : View.VISIBLE);

            holder.mRejectToneLayout2.setVisibility(!isEnabled ? View.VISIBLE : View.GONE);
            holder.mRejectToneLayout3.setVisibility(!isEnabled ? View.VISIBLE : View.GONE);

            holder.mRadioButtonTwo.setEnabled(isEnabled);
            holder.mRadioButtonThree.setEnabled(isEnabled);
            holder.mImageViewMemSeat1.setEnabled(isEnabled);

            menuItem.setRadio2Drawable(isEnabled
                    ? hmi.common.resources.R.drawable.ic_memory_seat_large_1_64
                    : hmi.common.resources.R.drawable.ic_memory_seat_large_1_disabled_64);

            menuItem.setRadio3Drawable(isEnabled
                    ? hmi.common.resources.R.drawable.ic_memory_seat_large_2_64
                    : hmi.common.resources.R.drawable.ic_memory_seat_large_2_disabled_64);

        } else {
            mLogUtility.info(LogUtilityConstants.EDIT_PA_LIST_ADAPTER_SETUP_RADIO_ITEM_ITEM_NOT_SET);
        }
        int screenSize = mScreenResolution.getScreenSize();
        if (holder.mGuideline != null
                && screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            holder.mGuideline.setLayoutParams(getGuideLinePercentage(menuItem.getMenuHint(), holder.mGuideline));
        }
        applyRadioButtonProperties(
                menuItem.getRadio1Type(), menuItem.getRadio1Name(),
                menuItem.getRadio1Drawable(), holder.mRadioButtonOne,
                holder.mImageViewMemSeat1, b1Selected
        );
        applyRadioButtonProperties(
                menuItem.getRadio2Type(), menuItem.getRadio2Name(),
                menuItem.getRadio2Drawable(), holder.mRadioButtonTwo,
                holder.mImageViewMemSeat2, b2Selected
        );
        applyRadioButtonProperties(
                menuItem.getRadio3Type(), menuItem.getRadio3Name(),
                menuItem.getRadio3Drawable(), holder.mRadioButtonThree,
                holder.mImageViewMemSeat3, b3Selected
        );

        String editListValue = mContext.getString(menuItem.getMenuName());
        holder.mTextViewProfileDetails.setText(editListValue);
        holder.mTextViewProfileDetails.setEnabled(isEnabled);
    }

    /**
     * Apply radio button properties.
     *
     * @param radioType  the type of Radio button style used
     * @param resource   the resource name
     * @param button     the radio button
     * @param imageView  the image view
     * @param drawable   the drawable
     * @param isSelected the selection adapter
     */
    private void applyRadioButtonProperties(int radioType, String resource, int drawable,
                                            RadioButton button, ImageView imageView, boolean isSelected) {

        button.setChecked(false);

        if (radioType == EditMenuItem.RADIO_TYPE_TEXT) {
            button.setText(resource);
            imageView.setVisibility(View.GONE);
            button.setSelected(isSelected);
        } else if (radioType == EditMenuItem.RADIO_TYPE_IMAGE) {
            Drawable d = mContext.getDrawable(drawable);
            imageView.setImageDrawable(d);
            imageView.setVisibility(View.VISIBLE);
            Drawable bg = mContext.getDrawable(hmi.common.resources.R.drawable.list_item_bt_1_bg);
            button.setBackground(bg);
            button.setText("");
            button.setSelected(isSelected);
        } else if (radioType == EditMenuItem.RADIO_TYPE_TEXT_WITH_RADIO) {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT);
            lp.setMargins(0, 0, 10, 0);
            button.setLayoutParams(lp);
            imageView.setVisibility(View.GONE);
            button.setText(resource);
            Drawable bg = mContext.getDrawable(hmi.common.resources.R.drawable.ic_radiobox_selector);
            button.setChecked(isSelected);
            button.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, bg, null);
        } else if (radioType == EditMenuItem.RADIO_TYPE_IMAGE_WITH_RADIO) {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT);
            lp.setMargins(0, 0, 10, 0);
            button.setLayoutParams(lp);
            button.setText("");
            imageView.setVisibility(View.VISIBLE);
            Drawable bg = mContext.getDrawable(drawable);
            Drawable radioButton = mContext.getDrawable(hmi.common.resources.R.drawable.ic_radiobox_selector);
            button.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, radioButton, null);
            imageView.setImageDrawable(bg);
            //    button.setCompoundDrawablesRelativeWithIntrinsicBounds(bg, null, null, null);
            button.setChecked(isSelected);
        } else {
            mLogUtility.info(LogUtilityConstants.EDIT_PA_LIST_ADAPTER_APPLY_RADIO_BUTTON_PROPERTIES_NOT_APPLIED);
        }
    }

    /**
     * Function which returns the total list item count.
     *
     * @return int: Returns the total list count.
     */
    @Override
    public int getItemCount() {
        int editProfileListSize = mEditProfileList.size();
        mLogUtility.info(LogUtilityConstants.EDIT_PA_ADAPTER_GET_ITEM_COUNT, editProfileListSize);
        return editProfileListSize;
    }

    /**
     * Method to set distraction status.
     *
     * @param status : Status of distraction.
     */
    public void setDistractionStatus(boolean status) {
        mLogUtility.info(LogUtilityConstants.EDIT_PA_ADAPTER_SET_DD_STATUS, status);
        mDistractionStatus = status;
    }

    /**
     * @brief Method to reload contents in the adapter.
     * @param editProfileList : List of edit list items.
     */
    public void reloadContents(List<EditMenuItem> editProfileList) {
        mEditProfileList.clear();
        mEditProfileList.addAll(editProfileList);
        notifyDataSetChanged();
    }

    /**
     * Update selected list item.
     *
     * @param position : selected list position.
     * @param status   the status
     */
    public void updateSelectedListItem(int position, boolean status) {
        mLogUtility.info(LogUtilityConstants.EDIT_PA_ADAPTER_UPDATE_SELECTED_LIST_POSITION, position);
        mLogUtility.info(LogUtilityConstants.EDIT_PA_ADAPTER_UPDATE_SELECTED_LIST_STATUS, status);
        mSelectedItemPosition = position;
        mEnableHighLight = status;
        notifyDataSetChanged();
    }

    /**
     * Clear HighLight selection
     */
    public void onClearHighLightSelection() {
        mSelectedItemPosition = UiConstants.INVALID_POSITION;
        mEnableHighLight = false;
        notifyDataSetChanged();
    }

    public EditMenuItem getEditProfileListItem(int position) {
        return mEditProfileList.get(position);
    }

    public void onSelectRadioButton(int selectedPosition,String item) {
        if (item.equals(TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE)) {
            int nextItem = mProfilePopupSize;
            switch (mProfilePopupSize) {
                case UiConstants.POPUP_SIZE_OFF:
                    nextItem = EditMenuItem.SETTING_2;
                    break;
                case UiConstants.POPUP_SIZE_SMALL:
                    nextItem = EditMenuItem.SETTING_3;
                    break;
                case UiConstants.POPUP_SIZE_LARGE:
                    nextItem = EditMenuItem.SETTING_1;
                    break;
                default:
                    break;
            }
            sOnItemClickListener.onRadioItemClick(selectedPosition, nextItem);
        } else if (item.equals(TEXT_EDIT_PROFILE_LIST_ITEM_MEMORY_SEAT)) {
            int nextItem = mProfileMemorySeat;
            switch (mProfileMemorySeat) {
                case UiConstants.MEMORY_SEAT_SETTING_NONE:
                    nextItem = UiConstants.MEMORY_SEAT_SETTING_1;
                    break;
                case UiConstants.MEMORY_SEAT_SETTING_1:
                    nextItem = UiConstants.MEMORY_SEAT_SETTING_2;
                    break;
                case UiConstants.MEMORY_SEAT_SETTING_2:
                    if (mProfileMemorySeatNoneEnable) {
                        nextItem = UiConstants.MEMORY_SEAT_SETTING_NONE;
                    } else {
                        nextItem = UiConstants.MEMORY_SEAT_SETTING_1;
                    }
                    break;
                default:
                    break;
            }
            sOnItemClickListener.onRadioItemClick(selectedPosition, nextItem);
        }

    }


    /**
     * The interface On item click listener.
     */
    public interface OnItemClickListener {

        /**
         * On item click.
         *
         * @param position the position
         */
        void onItemClick(int position);

        /**
         * On radio item click.
         *
         * @param position the position
         * @param value    the value
         */
        void onRadioItemClick(int position, int value);

        /**
         * @brief On cloud info image click.
         * @param position the position
         */
        void onCloudInfoClick(int position);

        /**
         * @brief On disabled none button click.
         */
        void onClickRejectTone();
    }

    /**
     * The type Edit profile radio view holder.
     */
    public static class EditProfileRadioViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener {

        /**
         * Profile details text.
         */
        private TextView mTextViewProfileDetails;
        /**
         * Instance of RadioButton to manage memory seat one selection
         */
        private RadioButton mRadioButtonOne;
        /**
         * Instance of RadioButton to manage memory seat none selection
         */
        private RadioButton mRadioButtonThree;
        /**
         * Instance of RadioButton to manage memory seat two selection
         */
        private RadioButton mRadioButtonTwo;
        /**
         * Instance of RelativeLayout to manage edit list items
         */
        private RelativeLayout mEditList;
        /**
         * The image view mem seat 1.
         */
        private ImageView mImageViewMemSeat1;
        /**
         * The image view mem seat 2.
         */
        private ImageView mImageViewMemSeat2;
        /**
         * The image view mem seat 2.
         */
        private ImageView mImageViewMemSeat3;

        /**
         * The view when disabled click.
         */
        private LinearLayout mRejectToneLayout1;

        /**
         * The view when disabled click.
         */
        private LinearLayout mRejectToneLayout2;

        /**
         * The view when disabled click.
         */
        private LinearLayout mRejectToneLayout3;


        /**
         * The Guideline object.
         */
        private Guideline mGuideline;

        /**
         * Instantiates a new Edit profile radio view holder.
         *
         * @param itemView : root view of the view holder.
         */
        EditProfileRadioViewHolder(View itemView) {
            super(itemView);
            mTextViewProfileDetails = itemView.findViewById(R.id.text_profile_details);
            mRadioButtonOne = itemView.findViewById(R.id.edit_profile_list_item_radio_btn_one);
            mRadioButtonTwo = itemView.findViewById(R.id.edit_profile_list_item_radio_btn_two);
            mRadioButtonThree = itemView.findViewById(R.id.edit_profile_list_item_radio_btn_three);
            mRadioButtonOne.setOnClickListener(EditProfileRadioViewHolder.this);
            mRadioButtonTwo.setOnClickListener(EditProfileRadioViewHolder.this);
            mRadioButtonThree.setOnClickListener(EditProfileRadioViewHolder.this);
            mEditList = itemView.findViewById(R.id.relative_layout_edit_list_item);
            mImageViewMemSeat1 = itemView.findViewById(R.id.edit_profile_list_item_iv_mem_seat_1);
            mImageViewMemSeat2 = itemView.findViewById(R.id.edit_profile_list_item_iv_mem_seat_2);
            mImageViewMemSeat3 = itemView.findViewById(R.id.edit_profile_list_item_iv_mem_seat_3);

            mRejectToneLayout1 = itemView.findViewById(R.id.reject_tone_radio1);
            mRejectToneLayout2 = itemView.findViewById(R.id.reject_tone_radio2);
            mRejectToneLayout3 = itemView.findViewById(R.id.reject_tone_radio3);

            mGuideline = itemView.findViewById(R.id.radiogroup_margin_start_guideline);

            mRejectToneLayout1.setOnClickListener(EditProfileRadioViewHolder.this);
            mRejectToneLayout1.setSoundEffectsEnabled(false);
            mRejectToneLayout2.setOnClickListener(EditProfileRadioViewHolder.this);
            mRejectToneLayout2.setSoundEffectsEnabled(false);
            mRejectToneLayout3.setOnClickListener(EditProfileRadioViewHolder.this);
            mRejectToneLayout3.setSoundEffectsEnabled(false);

            mEditList.setOnClickListener(EditProfileRadioViewHolder.this);
            setRootView(mEditList);
            itemView.setSoundEffectsEnabled(false);
            mRadioButtonOne.setSoundEffectsEnabled(false);
            mRadioButtonTwo.setSoundEffectsEnabled(false);
            mRadioButtonThree.setSoundEffectsEnabled(false);
            mImageViewMemSeat1.setSoundEffectsEnabled(false);
            mImageViewMemSeat2.setSoundEffectsEnabled(false);
            mImageViewMemSeat3.setSoundEffectsEnabled(false);
        }

        @Override
        public void onClick(View v) {
            int position = getAdapterPosition();
            PersonalAccountUtilities.setTuneKnobSelection(false);
            switch (v.getId()) {
                case R.id.edit_profile_list_item_radio_btn_one:
                    sOnItemClickListener.onRadioItemClick(position, EditMenuItem.SETTING_1);
                    break;
                case R.id.edit_profile_list_item_radio_btn_two:
                    sOnItemClickListener.onRadioItemClick(position, EditMenuItem.SETTING_2);
                    break;
                case R.id.edit_profile_list_item_radio_btn_three:
                    sOnItemClickListener.onRadioItemClick(position, EditMenuItem.SETTING_3);
                    break;
                case R.id.reject_tone_radio1:
                case R.id.reject_tone_radio2:
                case R.id.reject_tone_radio3:
                    sOnItemClickListener.onClickRejectTone();
                    break;
                default:
                    sOnItemClickListener.onItemClick(position);
                    break;
            }
        }
    }

    /**
     * The type Edit profile list view holder.
     */
    public static class EditProfileListViewHolder extends CommonRecyclerViewHolder implements View.OnClickListener {

        /**
         * Profile details text.
         */
        private final TextView mTextViewProfileDetails;

        /**
         * Variable to hold for ImageView Next button
         */
        private ImageView mImageListArrow;

        /**
         * Instance of RelativeLayout to manage edit list items
         */
        private RelativeLayout mEditList;

        /**
         * Instantiates a new Edit profile list view holder.
         *
         * @param view : Current View.
         */
        EditProfileListViewHolder(View view) {
            super(view);
            mTextViewProfileDetails = view.findViewById(R.id.text_profile_details);
            mImageListArrow = view.findViewById(R.id.image_next_page);
            mEditList = view.findViewById(R.id.relative_layout_edit_list_item);
            mEditList.setOnClickListener(EditProfileListViewHolder.this);
            setRootView(mEditList);
            view.setSoundEffectsEnabled(false);
        }

        /**
         * Method to handle click of list item.
         *
         * @param view : View clicked.
         */
        @Override
        public void onClick(View view) {
            int position = getAdapterPosition();
            if (sOnItemClickListener != null && position >= 0) {
                sOnItemClickListener.onItemClick(position);
            }
        }
    }

    /**
     * The type Edit profile list view holder.
     */
    public static class EditProfileCloudListViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener {

        /**
         * Profile details text.
         */
        private final TextView mTextViewProfileDetails;

        /**
         * Variable to hold for ImageView Next button
         */
        private ImageView mImageListArrow;

        /**
         * Variable to hold for cloud image
         */
        private ImageView mCloudImage;

        /**
         * Variable to hold for info iamge
         */
        private ImageView mCloudInfoImage;

        /**
         * Instance of RelativeLayout to manage edit list items
         */
        private RelativeLayout mEditList;

        /**
         * Instantiates a new Edit profile list view holder.
         * @param view : Current View.
         */
        EditProfileCloudListViewHolder(View view) {
            super(view);
            mTextViewProfileDetails = view.findViewById(R.id.text_profile_details);
            mCloudImage = view.findViewById(R.id.cloud_image_view);
            mCloudInfoImage = view.findViewById(R.id.cloud_info_icon);
            mImageListArrow = view.findViewById(R.id.image_next_page);
            mEditList = view.findViewById(R.id.relative_layout_edit_list_item);
            mCloudInfoImage.setOnClickListener(EditProfileCloudListViewHolder.this);
            mEditList.setOnClickListener(EditProfileCloudListViewHolder.this);
            setRootView(mEditList);
            view.setSoundEffectsEnabled(false);
        }

        /**
         * @brief Method to handle click of list item.
         * @param view : View clicked.
         */
        @Override
        public void onClick(View view) {
            int position = getAdapterPosition();
            if (view.getId() == R.id.cloud_info_icon) {
                if (sOnItemClickListener != null && position >= 0) {
                    sOnItemClickListener.onCloudInfoClick(position);
                }
            } else {
                if (sOnItemClickListener != null && position >= 0) {
                    sOnItemClickListener.onItemClick(position);
                }
            }
        }
    }

    /**
     * method to set guide percent programmatically.
     * @param item view item
     * @param guideline Object of Guideline
     * @return
     */
    private ConstraintLayout.LayoutParams getGuideLinePercentage(String item, Guideline guideline) {
        float percentageValue = 0.341f;
        if (item.contains(TEXT_EDIT_PROFILE_LIST_ITEM_MEMORY_SEAT)) {
            percentageValue = 0.384f;
        }
        ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) guideline.getLayoutParams();
        params.guidePercent = percentageValue;
        return params;
    }

    /**
     * @brief method to clear instance
     */
    public void nullifyCalBackInstance() {
        sOnItemClickListener = null;
    }
}