/**
 * @file        ContactNumberListAdapter.java
 * @brief       Adapter class used to show list of number of a specific contact.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IContactInfoListItemListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Adapter Class to list numbers stored in a specific contact.
 */
public class ContactNumberListAdapter extends RecyclerView
        .Adapter<ContactNumberListAdapter.ContactNumberViewHolder> {

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Instance of IContactInfoListItemListener
     */
    private IContactInfoListItemListener mIContactInfoListItemListener;

    /**
     * Presenter instance of call details
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Presenter instance of active device
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of IFavoriteClickListener.
     */
    private ContactListAdapter.IFavoriteClickListener mFavoriteClickListener;

    /**
     * instance to store the list count.
     */
    private int mListCount;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance to store the current dial status.
     */
    private boolean mIsDialAvailable = true;

    /**
     * Variable to denote scroll event occurs.
     */
    private boolean mScrollStatus = false;

    /**
     * List to store shortcut list.
     */
    private List<FavoriteContactData> mShortcutList = new ArrayList<>();

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * instance to store market Value.
     */
    private int mMarketType;

    /**
     * List to store all numbers of a specific contact.
     */
    private List<ContactNumber> mListNumber;

    /**
     *  variable to know the entry point(PhoneBook/Recent/Widget)
     */
    private String mEntryType;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor called when new Object of adapter is created.
     * @param context : current application context
     * @param numberList : list of number details.
     * @param listCount : size of numberList.
     * @param marketValue : type of market.
     * @param listener : listener to ContactInfoFragment.
     */
    public ContactNumberListAdapter(Context context, List<ContactNumber> numberList,
                                    int listCount,
                                    int marketValue,
                                    IContactInfoListItemListener listener, String entryType) {
        TraceLog.entryLog();
        mContext = context;
        mListNumber = new ArrayList<>(numberList);
        mListCount = listCount;
        mMarketType = marketValue;
        mIContactInfoListItemListener = listener;
        mEntryType = entryType;
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mShortcutList = mPhoneBookPresenter.getShortcutContacts(mDeviceDetailsPresenter.getActivePhone());
        TraceLog.exitLog();
    }

    /**
     * @brief method to remove ContactInfoListItemListener
     */
    public void removeContactInfoListItemListener() {
        mIContactInfoListItemListener = null;
    }

    /**
     * @brief This Overridden method called to bind data to view holder.
     * @param holder : represents each view holder object.
     * @param position : index of each position of view holder.
     */
    @Override
    public void onBindViewHolder(@NonNull ContactNumberViewHolder holder, int position) {
        TraceLog.entryLog();
        if (position > PhoneHmiConstants.INVALID_POSITION && mListCount > position
                && mListNumber != null) {
            ContactNumber contactNumDetails = mListNumber.get(position);
            if (contactNumDetails != null && mEntryType != null) {
                final String contactNumber = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                        contactNumDetails.getNumber());
                holder.mTextViewContactNumber.setText(PhoneUtilities.unicodeWrap(contactNumber));
                holder.mTextViewContactNumber.setSingleLine(true);
                boolean isWidgetShortcutEntry = false;
                boolean isDisabled = false;
                if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
                    holder.mImageFavoriteType.setVisibility(View.GONE);
                    if (holder.mViewSeparator != null) {
                        holder.mViewSeparator.setVisibility(View.GONE);
                    }
                    holder.mLayoutFavoriteContainer.setVisibility(View.GONE);
                    isWidgetShortcutEntry = true;
                    if (contactNumDetails.isFavorite()
                            && ((PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType))
                            || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType))) {
                        isDisabled = true;
                    }
                    if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)) {
                        isDisabled = false;
                        /*CACDF-71829 If same contact number contains in the shortcut list number
                            it will be disbled */
                        if (mShortcutList != null && !mShortcutList.isEmpty()) {
                            for (FavoriteContactData shortcutData : mShortcutList) {
                                if (shortcutData != null && shortcutData.getContactNumber() != null
                                        && contactNumDetails.getNumber() != null
                                        && shortcutData.getContactNumber().equals(contactNumDetails.getNumber())) {
                                    isDisabled = true;
                                }
                            }
                        }
                        //make final decision depends on datacorruption from platform
                        isDisabled = checkShortcutDisableStatus(contactNumDetails, isDisabled);
                    }
                    //Moved the code to disable contacts from shortcut entry to a
                    //common logic for favorites and shortcut
                    //Fix for CACDF-37856 & CACDF-43518
                    float alphaValue = PhoneUtilities.getFloatFromId(mContext,
                            isDisabled ? R.dimen.fragment_dnd_mode_disable_alpha_value
                                    : R.dimen.fragment_dnd_mode_enable_alpha_value);
                    holder.mLayoutLinearLayout.setAlpha(alphaValue);
                    holder.mLayoutParent.setClickable(!isDisabled);
                    holder.mLayoutParent.setEnabled(!isDisabled);
                } else {
                    holder.mImageFavoriteType.setImageDrawable(contactNumDetails.isFavorite()
                            ? PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.Favorite.IC_FAVORITE_SELECTED)
                            : PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.Favorite.IC_FAVORITE_OUTLINE));
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " isDisabled ::" + isDisabled);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " isWidgetShortcutEntry ::"
                        + isWidgetShortcutEntry);
                holder.mLayoutParent.setSoundEffectsEnabled(!isDisabled);
                holder.mLayoutFavoriteContainer.setSoundEffectsEnabled(!isWidgetShortcutEntry);
                holder.mLayoutLinearLayout.setSoundEffectsEnabled(!isWidgetShortcutEntry);
                //CACDF-152020: To disable the default sound effect so as to play rejection tone
                // on disabled contact item click
                holder.mLayoutContactNumberType.setSoundEffectsEnabled(!isDisabled);
                holder.mLayoutContactNumber.setSoundEffectsEnabled(!isDisabled);
                holder.mLayoutLinearLayout.setFocusable(!isWidgetShortcutEntry);
                holder.mLayoutLinearLayout.setClickable(!isWidgetShortcutEntry);
                holder.mLayoutFavoriteContainer.setFocusable(!isWidgetShortcutEntry);
                holder.mLayoutFavoriteContainer.setClickable(!isWidgetShortcutEntry);
                decideCallFeature(holder);
                // Checking selected item for highlighting
                holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);
                final int phonetype = contactNumDetails.getType();
                final String contactType = PhoneUtilities.getNumberCategoryType(mContext, phonetype);
                if (contactType != null) {
                    holder.mTextViewContactType.setText(contactType);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CNLA_OBVH_CNTCT_NUM_DTLS_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " contactNumDetails is null ");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new contact list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : View type of the new list.
     * @return ContactNumberViewHolder: Returns a new ContactNumberViewHolder.
     */
    @NonNull
    @Override
    public ContactNumberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.contact_number_list, parent, false);
        TraceLog.exitLog();
        return new ContactNumberViewHolder(view);
    }

    /**
     * @brief This Overridden method is called retrieve size of list
     * @return int : returns list count.
     */
    @Override
    public int getItemCount() {
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_NUMBER_LIST_ADAPTER_ITEM_COUNT,
                mListCount);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "List count = " + mListCount);
        return mListCount;
    }

    /**
     * @brief Overridden function used to get the current stored dial status.
     * @return boolean : Return the stored dial status of adapter.
     *                   If available then return true, otherwise return false.
     */
    public boolean getAdapterDialStatus() {
        mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_NUMBER_LIST_ADAPTER_DIAL_STATUS,
                mIsDialAvailable);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsDialAvailable : "
                + mIsDialAvailable);
        return mIsDialAvailable;
    }

    /**
     * @brief Method used to get the current entry type.
     * @return String : Return the value of entry type.
     */
    public String getEntryType() {
        mLogUtility.info(PhoneHmiLogIds.PHONE_CONTACT_NUM_LIST_ADAPTER_ENTRY_TYPE, mEntryType);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mEntryType : " + mEntryType);
        return mEntryType;
    }

    /**
     * @brief Method used to decide whether the call feature enable or disable.
     * @param holder : Instance of the ContactNumberViewHolder for the corresponding list item
     */
    private void decideCallFeature(@NonNull ContactNumberViewHolder holder) {
        TraceLog.entryLog();
        mIsDialAvailable = mCallDetailsPresenter.isDialFeatureEnable();
        float alphaValue;
        boolean activeStatus;
        mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_NUMBER_LIST_ADAPTER_DIAL_AVAILABLE,
                mIsDialAvailable);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsDialAvailable : "
                + mIsDialAvailable);

        if (!mIsDialAvailable) {
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.outgoing_call_disable_alpha_value);
            activeStatus = false;
        } else {
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.outgoing_call_enable_alpha_value);
            activeStatus = true;
        }

        holder.mTextViewContactNumber.setAlpha(alphaValue);
        holder.mTextViewContactType.setAlpha(alphaValue);
        holder.mLayoutLinearLayout.setSoundEffectsEnabled(activeStatus);

        if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)) {
            //Fix done for CACDF-52786
            holder.mTextViewContactNumber.setAlpha(PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.outgoing_call_enable_alpha_value));
            holder.mTextViewContactType.setAlpha(PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.outgoing_call_enable_alpha_value));
            holder.mLayoutLinearLayout.setSoundEffectsEnabled(true);
        } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)) {
            holder.mLayoutParent.setClickable(activeStatus);
        } else {
            if (isCallDevice()) {
                holder.mLayoutLinearLayout.setClickable(activeStatus);
                holder.mLayoutContactNumberType.setClickable(activeStatus);
                holder.mLayoutContactNumber.setClickable(activeStatus);
            } else {
                //do nothing
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function to find call initiated from active device
     * @return boolean :
     */
    private boolean isCallDevice() {
        TraceLog.entryLog();
        boolean isCallAvailable = false;

        if (mCallDetailsPresenter != null && mDeviceDetailsPresenter != null) {
            CallData visibleCallData = mCallDetailsPresenter.getVisibleCallData();
            String activePhone = mDeviceDetailsPresenter.getActivePhone();
            if (visibleCallData != null && visibleCallData.getDeviceId() != null
                    && activePhone != null && visibleCallData.getDeviceId().equals(activePhone)) {
                isCallAvailable = true;
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "mCallDetailsPresenter is null:" + (mCallDetailsPresenter == null)
                    + ", mDeviceDetailsPresenter:" + (mDeviceDetailsPresenter == null));
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_CONTACT_NUMBER_LIST_ADAPTER_IS_CALL_AVAILABLE_DEV_DET_PRESENTER_NULL);
            mLogUtility.warn(PhoneHmiLogIds
                            .PHONE_CONTACT_NUMBER_LIST_ADAPTER_IS_CALL_AVAILABLE_CALL_DET_PRESENTER_NULL);
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_CONTACT_NUMBER_LIST_ADAPTER_IS_CALL_AVAILABLE_STATUS, isCallAvailable);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCallAvailable : " + isCallAvailable);
        TraceLog.exitLog();
        return isCallAvailable;
    }

    /**
     * @brief Method used to clear the list item cursor ring.
     */
    public void invalidateItemView() {
        mScrollStatus = false;
        mLogUtility.info(PhoneHmiLogIds.INVALIDATE_CONTACT_INFO_LIST_INDEX, mSelectedItemPosition);
        notifyItemChanged(mSelectedItemPosition);
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
    }

    /**
     * @brief Method used to set new market type notified from service.
     * @param newMarketType : market type.
     */
    public void setChangedMarketType(int newMarketType) {
        TraceLog.entryLog();
        mMarketType = newMarketType;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setChangedMarketType : " + mMarketType);
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_NUMBER_LIST_ADAPTER_SET_NEW_MARKET_TYPE, mMarketType);
        TraceLog.exitLog();
    }

    /**
     * @brief This is the view holder class for contact number list.
     */
    public class ContactNumberViewHolder extends CommonRecyclerViewHolder implements
            View.OnClickListener, View.OnTouchListener {
        /**
         * Variable index object of TextView to display contact number.
         */
        TextView mTextViewContactNumber;
        /**
         * Variable index object of TextView to display contact number type.
         */
        TextView mTextViewContactType;
        /**
         * Variable index object of ImageView to display the favorite icon.
         */
        ImageView mImageFavoriteType;

        /**
         * Variable of linear layout for validating user click.
         */
        LinearLayout mLayoutLinearLayout;

        /**
         * Variable of linear layout for favorite container.
         */
        RelativeLayout mLayoutFavoriteContainer;

        /**
         * Variable object of View .
         */
        View mViewSeparator;

        /**
         * Variable of linear layout that represent a list item.
         */
        LinearLayout mLayoutParent;
        LinearLayout mLayoutContactNumberType;
        LinearLayout mLayoutContactNumber;

        /**
         * @brief constructor of ContactNumberViewHolder .
         * @param view : Object of View.
         */
        public ContactNumberViewHolder(View view) {
            super(view);
            TraceLog.entryLog();
            mTextViewContactNumber = itemView.findViewById(R.id.text_view_contact_info_number);
            mTextViewContactType = itemView.findViewById(R.id.text_view_contact_info_number_type);
            mImageFavoriteType = itemView.findViewById(R.id.image_view_contact_info_favorite_icon);
            mLayoutLinearLayout = itemView.findViewById(R.id.linear_layout_item_contact_number);
            mViewSeparator =  itemView.findViewById(R.id.view_contact_info_separator);
            mLayoutParent = itemView.findViewById(R.id.linear_layout_contact_info_list);
            mLayoutContactNumberType = itemView.findViewById(R.id.linear_layout_contact_number_type_text_holder);
            mLayoutContactNumber = itemView.findViewById(R.id.linear_layout_contact_number_text_holder);
            mLayoutFavoriteContainer = itemView.findViewById(R.id.linear_layout_accept_container_favorite);
            //code smell fix
            setListener();
            mLayoutParent.setAddStatesFromChildren(true);
            setRootView(mLayoutParent);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to add listener .
         */
        private void setListener() {
            TraceLog.entryLog();
            mLayoutLinearLayout.setOnClickListener(this);
            mLayoutContactNumberType.setOnClickListener(this);
            mLayoutContactNumber.setOnClickListener(this);
            mLayoutFavoriteContainer.setOnClickListener(this);
            mImageFavoriteType.setOnClickListener(this);
            TraceLog.exitLog();
        }

        /**
         * @breif This is an overridden method when user is clicked on the screen.
         * @param view : view where clicked
         */
        @Override
        public void onClick(View view) {
            if (view != null) {
                int position = getAdapterPosition();
                if (position != PhoneHmiConstants.INVALID_POSITION
                        && mIContactInfoListItemListener != null && mListNumber != null
                        && mEntryType != null) {
                    ContactNumber contactNumDetails = mListNumber.get(position);
                    int viewId = view.getId();
                    if (contactNumDetails != null) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "mEntryType" + mEntryType + "viewId" + viewId);
                        //ContactNumber ListItem touch area changes as part of FRQA-5751
                        if (viewId == R.id.linear_layout_item_contact_number
                                || viewId == R.id.linear_layout_contact_number_type_text_holder
                                || viewId == R.id.linear_layout_contact_number_text_holder) {
                            if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
                                handleClickOnWidgetOrShortEntry(contactNumDetails, position);
                            } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY.equals(mEntryType)
                                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
                                mIContactInfoListItemListener
                                        .onContactItemClick(contactNumDetails.getNumber(), position);
                            } else {
                                mLogUtility.warn(PhoneHmiLogIds.CLICK_NOT_REGISTERED_NULL);
                                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Clicked not registered");
                            }
                        } else if (viewId == R.id.image_view_contact_info_favorite_icon) {
                            mIContactInfoListItemListener
                                    .onFavouriteItemClick(contactNumDetails.getNumber(),
                                            contactNumDetails.getType(), position, view);
                        } else {
                            mLogUtility.info(PhoneHmiLogIds
                                    .PHONE_CONTACT_NUMBER_LIST_ADAPTER_INVALID_CLICK);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "Clicked not registered");
                        }
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds.CNLA_OC_CNTCT_NUM_DTLS_NULL);
                    }
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CNLA_OC_VIEW_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "View  is null");
            }
        }

        /**
         * @brief  Touch event listener for recycler adapter.
         * @param  view : which is indicate the click item view.
         * @param  event : it will tell the motion of touch.
         * @return boolean : status of receiving rest of the events.
         */
        @Override
        public boolean onTouch(View view, MotionEvent event) {
            if (mLayoutParent != null) {
                handleParentLayoutTouch();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CNLA_OT_MLYT_PARENT_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mLayoutParent is null");
            }
            return false;
        }

        /**
         * @brief Method used to handle parent list touch events.
         */
        private void handleParentLayoutTouch() {
            TraceLog.entryLog();
            if (mIsDialAvailable) {
                setCommonSelector();
            } else {
                removeSelector();
                mLogUtility.warn(PhoneHmiLogIds.CNLA_HPLT_CLA_OT_MIS_DIAL_AVLBL_FALSE);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mIsDialAvailable false");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief  Method for updating the selected list item.
     * @param  position : selected list position.
     */
    public void updateSelectedListItemPosition(int position) {
        TraceLog.entryLog();
        mScrollStatus = true;
        int previousPosition = mSelectedItemPosition;
        mSelectedItemPosition = position;
        if (previousPosition != DEFAULT_HIGHLIGHT_POSITION) {
            notifyItemChanged(previousPosition);
        }
        if (mSelectedItemPosition != previousPosition) {
            notifyItemChanged(mSelectedItemPosition);
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_CONTACT_LIST_ADAPTER_UPDATE_SELECTED_LIST_ITEM_POSITION,
                new Integer[] {previousPosition, mSelectedItemPosition});
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Cur pos: " + mSelectedItemPosition + " prev pos: " + previousPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method invoked on item clicked using browse enter.
     * @param  position : selected list position.
     */
    public void onContactInfoItemClicked(View view, int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "ContactInfo onContactInfoItemClicked entered");
        if (position != PhoneHmiConstants.INVALID_POSITION
                && mIContactInfoListItemListener != null && mListNumber != null
                && mEntryType != null) {
            ContactNumber contactNumDetails = mListNumber.get(position);
            if (view != null) {
                int viewId = view.getId();
                if (contactNumDetails != null) {
                    if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                            || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                            || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
                        handleClickOnWidgetOrShortEntry(contactNumDetails, position);
                    } else if (viewId == R.id.linear_layout_item_contact_list) {
                        mIContactInfoListItemListener
                                .onContactItemClick(contactNumDetails.getNumber(), position);
                    } else {
                        //do nothing.
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CONTACT_NUMBER_LIST_ADAPTER_VIEW_NULL,
                            "ContactNumberListAdapter >> onContactInfoItemClicked >> "
                                    + "view is null");
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CNLA_OCIIC_CNTCT_NUM_DTLS_NULL);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to handle click during widget / shortcut entry.
     * @param contactNumDetails : Instance of ContactNumDetails.
     * @param position : represents the list position.
     */
    private void handleClickOnWidgetOrShortEntry(ContactNumber contactNumDetails, int position) {
        TraceLog.entryLog();
        if (contactNumDetails != null) {
            boolean isItemEnabled = true;
            mLogUtility.info(PhoneHmiLogIds.CONTACT_ITEM_ENTRY_TYPE, mEntryType);
            // To check if the item is already added to shortcuts or favorites.
            if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)) {
                //CACDF-145760: To avoid duplicate shortcut entry
                if (mShortcutList != null && !mShortcutList.isEmpty()) {
                    for (FavoriteContactData shortcutData : mShortcutList) {
                        if (shortcutData != null && shortcutData.getContactNumber() != null
                                && contactNumDetails.getNumber() != null
                                && shortcutData.getContactNumber().equals(contactNumDetails.getNumber())) {
                            isItemEnabled = false;
                            break;
                        }
                    }
                }
            } else if ((PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType))
                    && contactNumDetails.isFavorite()) {
                isItemEnabled = false;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Entry type  not either Widget nor Shortcut");
            }

            mLogUtility.info(PhoneHmiLogIds.CONTACT_ITEM_ENABLED_STATUS, isItemEnabled);

            if (isItemEnabled) {
                mIContactInfoListItemListener
                        .onContactItemClick(contactNumDetails.getNumber(), position);
            } else {
                mDeviceDetailsPresenter.playRejectionTone();
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CNLA_HCOWOSE_CNTCT_NUM_DTLS_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "contactNumDetails is null!   ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check the final disabled status for conatact number.
     * @param contactNumDetails : represents the conatact number.
     * @param isDisabled : represents the current disabled status.
     * @return boolean : returns Shortcut disable status
     */
    private boolean checkShortcutDisableStatus(ContactNumber contactNumDetails, boolean isDisabled) {
        TraceLog.entryLog();
        boolean isDataCorrupted = false;
        boolean isShortcutDisabled = isDisabled;
        if (isDisabled) {
            String shortcutId;
            if (mShortcutList != null && !mShortcutList.isEmpty()) {
                mLogUtility.info(PhoneHmiLogIds.CSDS_SHORTCUT_LIST, mShortcutList.toString());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " CSDS_SHORTCUT_LIST:" + mShortcutList.toString());
                for (FavoriteContactData shortcutData : mShortcutList) {
                    if (shortcutData != null && shortcutData.getContactNumber() != null
                            && contactNumDetails.getNumber() != null
                            && shortcutData.getContactNumber().equals(contactNumDetails.getNumber())) {
                        //check corresponding shortcut data is corrupted or not.
                        //If it is corrupted remove corresponding shortcut data from DB.
                        shortcutId = shortcutData.getShortcutId();
                        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(mContext);
                        isDataCorrupted = (appWidgetManager.getAppWidgetInfo(Integer.parseInt(shortcutId)) == null);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                " CSDS_SHORTCUT_ID:" + shortcutId + " " + isDataCorrupted);
                        mLogUtility.info(PhoneHmiLogIds.CSDS_SHORTCUT_ID, shortcutId);
                        mLogUtility.info(PhoneHmiLogIds.CSDS_DATA_CORRUPTED, isDataCorrupted);
                        if (isDataCorrupted) {
                            //updating service
                            mPhoneBookPresenter.removeShortcut(shortcutId);
                            String deviceId = shortcutData.getDeviceId();
                            //updating hmi
                            mPhoneBookPresenter.updateShortcutFlag(shortcutData, deviceId, false);
                        }
                        break;
                    }
                }
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " CSDS_IS_DISABLED:" + isDisabled);
        mLogUtility.info(PhoneHmiLogIds.CSDS_IS_DISABLED, isDisabled);
        if (isDisabled && isDataCorrupted) {
            isShortcutDisabled = false;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " CSDSFD:" + isShortcutDisabled);
        mLogUtility.info(PhoneHmiLogIds.CSDSFD, isShortcutDisabled);
        TraceLog.exitLog();
        return isShortcutDisabled;
    }
}


