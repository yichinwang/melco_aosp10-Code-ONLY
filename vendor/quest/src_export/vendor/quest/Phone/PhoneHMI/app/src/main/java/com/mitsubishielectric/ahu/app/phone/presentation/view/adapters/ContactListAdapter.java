/**
 * @file      ContactListAdapter.java
 * @brief     Fragment class used to show contact list, SID:Add_favorite_contact
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.provider.ContactsContract;
import android.text.Spannable;
import android.text.TextUtils;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.ContactsDefaultItemCount;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.ContactsList;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IContactListItemListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IFavoriteItemMoveListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.imageloader.ImageThreadLoader;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.StringFormatter;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * @brief Class used to manage contact list.
 *
 */
public class ContactListAdapter extends RecyclerView.Adapter<ContactListAdapter
        .ContactListViewHolder> implements IFavoriteItemMoveListener, FastScrollRecyclerView.SectionedAdapter {

    /**
     * Represents the list item ids for phonebook.
     */
    @IntDef({PhoneBookList.CONTACT_SEARCH,
            PhoneBookList.FAVORITE_HEADER_POSITION,
            PhoneBookList.NO_FAVORITE_CONTACT_HEADER,
            PhoneBookList.EGY_CONTACT_BTN_POSITION,
            PhoneBookList.TOW_CONTACT_BTN_POSITION,
            PhoneBookList.CONTACT_HEADER_POSITION
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneBookList {
        int CONTACT_SEARCH = 0;
        int FAVORITE_HEADER_POSITION  = 1;
        int NO_FAVORITE_CONTACT_HEADER = 2;
        int EGY_CONTACT_BTN_POSITION = 3;
        int TOW_CONTACT_BTN_POSITION = 4;
        int CONTACT_HEADER_POSITION = 5;
    }

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Presenter instance of active call
     */
    private static ICallDetailsPresenter sCallDetailsPresenter;

    /**
     * Variable to store the default index  in a list.
     */
    private static final int DEFAULT_INDEX = 1;

    /**
     * Presenter instance of active device
     */
    private static IDeviceDetailsPresenter sDeviceDetailsPresenter;

    /**
     * Variable to store last highlighted position.
     */
    private int mHighLightedPosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * Instance of IContactListItemListener.
     */
    private IContactListItemListener mContactListItemListener;

    /**
     * Instance to store the current dial status.
     */
    private boolean mIsDialAvailable = true;

    /**
     * Variable to store the context.
     */
    private Context mContext;

    /**
     * Instance of IFavoriteClickListener.
     */
    private IFavoriteClickListener mFavoriteClickListener;

    /**
     *  Instance of PhoneBook presenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;


    /**
     * Variable for storing the contacts list count.
     */
    private int mContactsListCount;

    /**
     * List of Favorite contacts
     */
    private List<FavoriteContactData> mFavoriteContactsList;

    /**
     * Variable to store device address.
     */
    private String mDeviceId;

    /**
     * Variable to store Market Type.
     */
    private int mMarketType;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * Variable to store entry type.
     */
    private String mEntryType;

    /**
     * Stores screen Id to identify the entry type.
     */
    private int mScreenId;

    /**
     * Represents the search result count.
     */
    private int mSearchResultCount;

    /**
     * List to store emergency numbers
     */
    private List<String> mEmergencyNumbers;

    /**
     * variable to store if towing assistance is enabled or not.
     */
    private boolean mIsTowingEnabled;

    /**
     * variable to store if tbm is enabled or not.
     */
    private boolean mIsTbmEnabled;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Variable for Driver Distraction State
     */
    private int mDdState;

    /**
     * Variable to denote scroll event occurs.
     */
    private boolean mScrollStatus = false;

    /**
     * Constant to denote drag event occurs.
     */
    private boolean mDragEnableStatus = false;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Instance of ImageThreadLoader
     */
    private ImageThreadLoader mImageThreadLoader;

    /**
     * @brief Used for background processing for notifyItemChanged.
     */
    public class NotifyRunnable implements Runnable {

        /**
         * Variable to hold list position.
         */
        private int mPosition;

        /**
         * @brief Constructor for the NotifyRunnable.
         * @param position : Selected position.
         */
        public NotifyRunnable(int position) {
            this.mPosition = position;
        }

        /**
         * @brief Used for refreshing the data set.
         */
        @Override
        public void run() {
            ContactListAdapter.this.notifyItemChanged(mPosition);
        }
    }

    /**
     * Instance of Handler.
     */
    private Handler mDataHandler = new Handler();


    /**
     * @brief Used for background processing for notifyItemChanged.
     */
    public class NotifyDataSetRunnable implements Runnable {

        public NotifyDataSetRunnable() {
        }

        /**
         * @brief Used for refreshing the data set.
         */
        @Override
        public void run() {
            ContactListAdapter.this.notifyDataSetChanged();
        }
    }


    /**
     * @brief Constructor class.
     * @param context : Context of ContactListFragment class.
     * @param listItemListener : Pass the ContactData object array into the constructor.
     * @param contactsListCount : Represents the contactsListCount.
     * @param favoriteList : List of Favorite contacts.
     * @param favoriteClickListener : Click listener for favorite icons.
     * @param screenId : Represents the screen id.
     */
    public ContactListAdapter(Context context, IContactListItemListener listItemListener,
                              int contactsListCount,
                              List<FavoriteContactData> favoriteList,
                              IFavoriteClickListener
                                      favoriteClickListener, String entryType, int screenId) {
        TraceLog.entryLog();
        if (context != null && listItemListener != null) {
            mContactListItemListener = listItemListener;
            mContext = context;
            mContactsListCount = contactsListCount;
            sDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
            sCallDetailsPresenter = CallDetailsPresenter.getInstance();
            mPhoneBookPresenter = PhoneBookPresenter.getInstance();
            mDeviceId = sDeviceDetailsPresenter.getActivePhone();
            mFavoriteClickListener = favoriteClickListener;
            mFavoriteContactsList = new ArrayList<>(favoriteList);
            mMarketType = mPhoneBookPresenter.getMarketArea();
            mEntryType = entryType;
            mSearchResultCount = mPhoneBookPresenter.getSearchResultCount();
            mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
            mScreenId = screenId;
            mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
            mIsTbmEnabled = mPhoneBookPresenter.getTbmConnectionStatus() == DEFAULT_INDEX;
            mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
            mImageThreadLoader = ImageThreadLoader.getInstance();
            mImageThreadLoader.setContext(context.getApplicationContext());
            checkTowingAssistEnabled();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief function to update emergency numbers.
     * @param emergencyNumbers :emergency numbers list.
     */
    public void updateEmergencyTowNumbers(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        mEmergencyNumbers = new ArrayList<>(emergencyNumbers);
        mScrollStatus = true;
        checkTowingAssistEnabled();
        notifyDatachanges();
        TraceLog.exitLog();
    }


    /**
     * @brief  Called when a new contact list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : view type of the new list.
     * @return ContactListViewHolder : Returns a new ContactListViewHolder.
     */
    @NonNull
    @Override
    public ContactListViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                    int viewType) {
        View view;
        switch (viewType) {
            case ContactsList.CONTACT_TYPE_FAVOURITES:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .favorite_contact_list_item, parent, false);
                break;

            case ContactsList.CONTACT_TYPE_NO_FAV:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .contact_list_no_fav_header, parent, false);
                break;

            case ContactsList.CONTACT_TYPE_EMERGENCY:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .emergency_contact_number, parent, false);
                break;

            case ContactsList.CONTACT_TYPE_TOWING:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .tow_contact_number, parent, false);
                break;

            case ContactsList.CONTACT_TYPE_HEADER:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .contact_list_section_header, parent, false);
                break;

            case ContactsList.CONTACT_TYPE_SEARCH:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .contact_search_list_item, parent, false);
                break;

            case ContactsList.CONTACT_TYPE_CLEAR_SEARCH_RESULT:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .button_list_item, parent, false);
                break;

            default:
                view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.contact_list_item, parent, false);
                break;
        }

        return new ContactListViewHolder(view);
    }

    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        this.notifyDataSetChanged();
    }



    /**
     * @brief Method to display the data in the contact list item.
     * @param holder : Instance of the ContactListViewHolder for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull ContactListViewHolder holder,
                                 int position) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position: " + position);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mFavoriteContactsList: "
                + mFavoriteContactsList.isEmpty());
        if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
            updateNormalView(position, holder);
        } else {
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
                updateEntryTypeAsContacts(holder, position);
            } else if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                updateEntryTypeAsSearch(holder, position);
            } else {
                //Do nothing.
            }
        }
    }

    /**
     * @brief Function for get contact list type
     * @param position : position of list item
     * @return int : Returns view type.
     */
    @Override
    public int getItemViewType(int position) {
        int type = ContactsList.CONTACT_CONST_ZERO;

        if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
            //do nothing.
        } else {
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
                type = getViewTypeForContacts(position);
            } else if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                type = getViewTypeForSearchResult(position);
            } else {
                //do nothing.
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " list type:" + type);
        return type;
    }

    /**
     * @brief Get the id for the contact at the given position.
     * @param position : The position of the current contact.
     * @return long : Current id of recent contact.
     */
    @Override
    public long getItemId(int position) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "current position:" + position);
        return position;
    }

    /**
     * @brief Method used to get the total count of contacts.
     * @return int : Total contact list count.
     */
    @Override
    public int getItemCount() {
        int itemCount = PhoneHmiConstants.LIST_SIZE_ZERO;
        if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
            itemCount = mContactsListCount;
        } else {
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
                itemCount = getContactsItemCount();
            } else if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                itemCount = mSearchResultCount;
                if (itemCount == PhoneHmiConstants.LIST_SIZE_ZERO) {
                    itemCount = PhoneHmiConstants.DEFAULT_INDEX_TWO;
                } else {
                    itemCount++;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "screenId:" + mScreenId);
            }
        }
        return itemCount;
    }

    /**
     * @breif Method used to update the favorite list when drop takes places
     * @param fromPosition : position where drag is started.
     * @param toPosition : position where drop is taken place.
     * @param viewHolder : view holder which is dragged.
     * @param favoriteContactData :FavoriteContactData of drag object.
     */
    @Override
    public void onFavoriteItemMoved(int fromPosition, int toPosition,
                                    ContactListViewHolder viewHolder, FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        if (viewHolder != null) {
            setfavoriteContactListSelector(viewHolder.itemView
                    .findViewById(R.id.constraint_layout_favorite_contact_list_item));
            viewHolder.itemView.findViewById(R.id.relative_layout_favorite_icon_container)
                    .setBackground(PhoneUtilities
                            .getDrawableResource(mContext, PhoneDrawableConstants.LIST_ITEM_BT_BACKGROUND));
        }
        if (favoriteContactData != null) {
            if (fromPosition != toPosition) {
                mFavoriteClickListener.changeFavoriteContactListPosition(toPosition
                        - PhoneHmiConstants.DEFAULT_INDEX_TWO, favoriteContactData);

            } else {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_DRAG_DROP_IN_SAME_POSITION);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "drag and drop in the same position");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_FAV_LIST_NULL);
        }
        mDragEnableStatus = false;
        TraceLog.exitLog();
    }

    /**SearchFragment
     * @breif Method used to update the positions when adjacent items are moved.
     * @param fromPosition : previous drag position of the view.
     * @param toPosition : current drag position of the view.
     */
    @Override
    public void onViewHolderMoved(int fromPosition, int toPosition) {
        Collections.swap(mFavoriteContactsList, fromPosition - PhoneHmiConstants.DEFAULT_INDEX_TWO,
                toPosition - PhoneHmiConstants.DEFAULT_INDEX_TWO);
        notifyItemMoved(fromPosition, toPosition);
    }

    /**
     * @breif Method used to update the view when user clicks on it.
     * @param viewHolder : view where user is clicked.
     */
    @Override
    public void onViewHolderSelected(ContactListViewHolder viewHolder) {
        mDragEnableStatus = true;
        if (mContext != null && viewHolder != null) {
            viewHolder.selectRootView();
            viewHolder.mConstraintLayoutIconContainer
                    .getViewById(R.id.relative_layout_favorite_icon_container).setBackground(null);
        }
    }

    /**
     * @brief This method is invoked to return the current section name for the given position.
     * @param position : position on the list.
     * @return String : returns the string which represents section name at given position.
     */
    @NonNull
    @Override
    public String getSectionName(int position) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Recycler position " + position);
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_LIST_ADAPTER_LETTER_POPUP_LIST_POSITION, position);
        String sectionName = PhoneHmiConstants.EMPTY_CONTACT_NAME;
        if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
            sectionName = getSectionDisplayText(position);
        } else if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
            //if the screen id is search result then we need to avoid header element count.
            if (position > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                sectionName = getSectionDisplayText(position
                        - PhoneHmiConstants.DEFAULT_INDEX_ONE);
            }
        } else {
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
                int countDeviation = ContactsDefaultItemCount.ITEM_COUNT_FIVE;
                int favListSize = ContactsDefaultItemCount.ITEM_COUNT_ONE;
                if (mFavoriteContactsList != null && !mFavoriteContactsList.isEmpty()) {
                    favListSize = mFavoriteContactsList.size();
                    if (favListSize >= PhoneHmiConstants.MAX_FAV_CONTACTS) {
                        favListSize += PhoneHmiConstants.DEFAULT_LIST_COUNT_ONE;
                    }
                }

                //if tbm is enabled, we hide tow and emergency numbers. Hence count is decreased by two
                if (mIsTbmEnabled) {
                    countDeviation -= ContactsDefaultItemCount.ITEM_COUNT_TWO;
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsTbmEnabled is false");
                    mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_ADAPTER_MISTBMENABLED_IS_FALSE);
                }
                countDeviation += favListSize;
                if (mContactsListCount > PhoneHmiConstants.LIST_SIZE_ZERO && position >= countDeviation) {
                    position -= countDeviation;
                    sectionName = getSectionDisplayText(position);
                }

            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Entry type invalid");
            }
        }
        PhoneUtilities.logPrivateData(PhoneHmiLogIds
                .PHONE_CONTACT_LIST_LETTER_POPUP_SECTION_NAME_VALUE, sectionName, Log.INFO);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Section name " + sectionName);
        return sectionName;
    }

    /**
     * @brief This is used to retrieve the the first character from the display title text.
     * @param position : represents the list position.
     * @return String : represents the first character of display title text.
     */
    private String getSectionDisplayText(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "list position " + position);
        String displayName = PhoneHmiConstants.EMPTY_CONTACT_NAME;
        if (mContactListItemListener != null) {
            ContactEntry contactEntry;
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                //if the screen id is search result then we need to fetch
                //contact info from search result entries.
                contactEntry = mContactListItemListener.getSearchData(position);
            } else {
                contactEntry = mContactListItemListener.getContactEntry(position,
                        mDeviceId);
            }
            if (contactEntry != null) {
                String contactName = contactEntry.getContactName().getGivenName() + " "
                        + contactEntry.getContactName().getFamilyName();
                String name = PhoneUtilities.getContactNameFromRegion(
                        mMarketType, contactName);
                if (name != null && name.trim().length() == PhoneHmiConstants.START_POSITION
                        && !contactEntry.getContactNumbers().isEmpty()
                        && contactEntry.getContactNumbers()
                        .get(PhoneHmiConstants.START_POSITION) != null) {
                    name = contactEntry.getContactNumbers()
                            .get(PhoneHmiConstants.START_POSITION).getNumber();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Name not found for " + name);
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_ADAPTER_UPDATE_NORMAL_VIEW_NAME, name, Log.INFO);
                }
                if (name != null) {
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_LETTER_POPUP_SECTION_NAME, name, Log.INFO);
                    displayName = StringFormatter.filterPopUpText(name, true);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CLA_GSDT_MCNTCT_LIST_ITEM_LSTNR_NULL);
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Display Name " + displayName);

        return displayName;
    }

    /**
     * @brief Method used to set the screen entry type.
     * @param entryType : Entry type
     */
    public void setEntryType(String entryType) {
        this.mEntryType = entryType;
    }

    /**
     * @brief Method used for setting the contacts count.
     * @param contactsCount : Represents the contacts count.
     * @param deviceId : Represents the device id.
     * @param screenId : Represents the screen id.
     */
    public void setContactCount(int contactsCount, String deviceId, int screenId) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_LIST_ADAPTER_CONTACTS_COUNT, contactsCount);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactsCount: " + contactsCount);
        mContactsListCount = contactsCount;
        mDeviceId = deviceId;
        mScreenId = screenId;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for setting the search result count.
     * @param searchListCount : Represents the search list count.
     * @param screenId : Represents the screen id.
     */
    public void setSearchResultCount(int searchListCount, int screenId) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_LIST_ADAPTER_SEARCH_LIST_COUNT, searchListCount);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "searchListCount: " + searchListCount);
        mSearchResultCount = searchListCount;
        mScreenId = screenId;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for setting the Favorite contacts.
     * @param favoriteContactsList : List of favorite contacts.
     */
    public void setFavoriteContactsList(List<FavoriteContactData> favoriteContactsList) {
        TraceLog.entryLog();
        if (favoriteContactsList != null) {
            this.mFavoriteContactsList = new ArrayList<>(favoriteContactsList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get the current stored dial status.
     * @return boolean : Return the stored dial status of adapter.
     *                   If available then return true, otherwise return false.
     */
    public boolean getAdapterDialStatus() {
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_LIST_ADAPTER_DIAL_STATUS, mIsDialAvailable);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsDialAvailable : "
                + mIsDialAvailable);
        return mIsDialAvailable;
    }

    /**
     * @brief Method used for updating list when entry type as contacts.
     * @param holder : Represents the holder.
     * @param position : Represents the position.
     */
    private void updateEntryTypeAsContacts(ContactListViewHolder holder, int position) {
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_LIST_ADAPTER_UPDATE_ENTRY_TYPE, new Integer[]{position,
                mFavoriteContactsList.size()});
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mFavoriteContactsList: "
                + mFavoriteContactsList.isEmpty() + "_mFavoriteContactsList_size_"
                + mFavoriteContactsList.size());
        int favListSize = ContactsDefaultItemCount.ITEM_COUNT_ZERO;
        if (!mFavoriteContactsList.isEmpty()) {
            favListSize = mFavoriteContactsList.size();
        }
        int countDeviation = ContactsDefaultItemCount.ITEM_COUNT_ZERO;
        boolean noFavHeaderAvailable = false;
        if (favListSize == ContactsDefaultItemCount.ITEM_COUNT_ZERO
                || favListSize >= PhoneHmiConstants.MAX_FAV_CONTACTS) {
            noFavHeaderAvailable = true;
        }
        if (!noFavHeaderAvailable) {
            countDeviation = ContactsDefaultItemCount.ITEM_COUNT_ONE;
        }

        //if tbm is enabled, we hide tow and emergency numbers. Hence position count is increased by two
        if (mIsTbmEnabled) {
            countDeviation = countDeviation + ContactsDefaultItemCount.ITEM_COUNT_TWO;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Favorite List Size: " + favListSize);
        if (position == PhoneBookList.CONTACT_SEARCH) {
            Float alphaValue;
            if (mContactsListCount == PhoneHmiConstants.LIST_SIZE_ZERO
                    || mDdState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
                alphaValue = PhoneUtilities.getFloatFromId(mContext,
                        R.dimen.device_setting_text_disable_alpha_value);
            } else {
                alphaValue = PhoneUtilities.getFloatFromId(mContext,
                        R.dimen.device_setting_text_enable_alpha_value);
            }
            holder.mSearchListLayout.setAlpha(alphaValue);
        } else if (position == PhoneBookList.FAVORITE_HEADER_POSITION) {
            updateHeaderGroupView(holder, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS_FAVORITES_HEADER));
        } else if (position < favListSize + ContactsDefaultItemCount.ITEM_COUNT_TWO) {
            updateFavouriteView(position - ContactsDefaultItemCount.ITEM_COUNT_TWO, holder);
        } else if (noFavHeaderAvailable && (position == favListSize
                + PhoneBookList.NO_FAVORITE_CONTACT_HEADER)) {
            if (mFavoriteContactsList.isEmpty()) {
                updateMessageView(holder, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PhoneBookScreen.CONTACTS_NO_FAV));
            } else if (mFavoriteContactsList.size() >= PhoneHmiConstants.MAX_FAV_CONTACTS) {
                updateMessageView(holder, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PhoneBookScreen.CONTACTS_FAVORITE_ADD_BUTTON_MAX_VALUE));
            } else {
                //Do Nothing
            }
        } else if (noFavHeaderAvailable && mIsTbmEnabled && (position == favListSize
                + PhoneBookList.NO_FAVORITE_CONTACT_HEADER + PhoneHmiConstants.CONST_NUMBER_ONE)) {
            // CACDF-84834 : if Max favourite message is shown, we have to show "Contacts" header just below it.
            // That's why count + 1 is used
            updateHeaderGroupView(holder, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS));
        } else if (!mIsTbmEnabled && position == favListSize
                + PhoneBookList.EGY_CONTACT_BTN_POSITION - countDeviation) {
            //if only tbm is disabled , we show the emergency contact
            updateEmergencyContactView(holder, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS_EMERGENCY_NUMBER), position);
        } else if (!mIsTbmEnabled && mIsTowingEnabled && (position == favListSize + PhoneBookList
                .TOW_CONTACT_BTN_POSITION - countDeviation)) {
            //if only tbm is disabled , we show the towing assistance

            updateTowingAssistanceView(holder, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS_TOWING_ASSISTANCE), position);
        } else if (mIsTbmEnabled && noFavHeaderAvailable && position == PhoneBookList.CONTACT_HEADER_POSITION
                - (countDeviation)) {
            //if only tbm is enabled, header position is calculated after removing emergency and tow
            updateHeaderGroupView(holder, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS));
        }  else if (mIsTbmEnabled && !noFavHeaderAvailable && position == favListSize
                + PhoneBookList.CONTACT_HEADER_POSITION
                - (countDeviation)) {
            //if only tbm is enabled, header position is calculated after removing emergency and tow
            updateHeaderGroupView(holder, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS));
        } else if ((!mIsTbmEnabled && mIsTowingEnabled && position == favListSize + PhoneBookList
                .CONTACT_HEADER_POSITION - (countDeviation))
                || (!mIsTbmEnabled && !mIsTowingEnabled
                && position == favListSize + PhoneBookList.CONTACT_HEADER_POSITION
                - (countDeviation + PhoneHmiConstants.TOWING_ITEM_DEVIATION))) {
            updateHeaderGroupView(holder, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS));
        } else {
            if (mContactsListCount == PhoneHmiConstants.LIST_SIZE_ZERO) {
                updateMessageView(holder, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PhoneBookScreen.NO_CONTACTS_AVAILABLE));
            } else {
                updateNormalView(position, holder);
            }
        }
    }

    /**
     * @brief Set the layouts with values for a normal group.
     * @param position : The position of the group for which the View is returned.
     * @param holder : Instance of the ContactListViewHolder for the corresponding list item.
     */
    private void updateNormalView(int position, @NonNull ContactListViewHolder holder) {
        TraceLog.entryLog();
        int contactPosition = position;
        mLogUtility.info(PhoneHmiLogIds.UPDATE_NORMAL_VIEW, "mEntryType : " + mEntryType);
        if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
            //do nothing.
        } else {
            int favListSize = ContactsDefaultItemCount.ITEM_COUNT_ZERO;
            if (mFavoriteContactsList != null) {
                favListSize = mFavoriteContactsList.size();
            }

            boolean noFavHeaderAvailable = false;
            if (favListSize == ContactsDefaultItemCount.ITEM_COUNT_ZERO
                    || favListSize >= PhoneHmiConstants.MAX_FAV_CONTACTS) {
                noFavHeaderAvailable = true;
            }
            contactPosition -= favListSize + PhoneHmiConstants.DEFAULT_LIST_ITEM_COUNT;

            if (!noFavHeaderAvailable) {
                contactPosition++;
            }

            //if only tbm is enabled, we hide emergency and tow. Hence contact position is increased by two
            if (mIsTbmEnabled) {
                contactPosition = contactPosition + ContactsDefaultItemCount.ITEM_COUNT_ONE;
            } else {
                if (mIsTowingEnabled) {
                    contactPosition--;
                }
            }
        }
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_LIST_ADAPTER_UPDATE_NORMAL_VIEW_CONTACT_POSITION, contactPosition);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactPosition : " + contactPosition);
        ContactEntry contactEntry = mContactListItemListener.getContactEntry(contactPosition,
                mDeviceId);
        if (contactEntry != null) {
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_UPDATE_NORMAL_VIEW_MARKET_TYPE, mMarketType);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateNormalView marketType: "
                    + mMarketType);
            String name = PhoneUtilities.getDisplayNameFromRegion(
                    mMarketType, contactEntry.getContactName().getGivenName(),
                    contactEntry.getContactName().getFamilyName());
            if (name != null && name.trim().length() == PhoneHmiConstants.START_POSITION
                    && !contactEntry.getContactNumbers().isEmpty() && contactEntry.getContactNumbers()
                    .get(PhoneHmiConstants.START_POSITION) != null) {
                name = contactEntry.getContactNumbers().get(PhoneHmiConstants.START_POSITION).getNumber();
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, name);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Name not found for " + name);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_UPDATE_NORMAL_VIEW_NAME, name, Log.INFO);
            } else if (name != null && Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, name)) {
                /*To handle device specific number formatting issue regarding CACDF-61953
                 * if a number comes in the place of contactname is formatted here*/
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, name);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_HMI_CONTACT_LIST_UPDATE_NORMAL_VIEW_CONTACT_NAME,
                        name, Log.INFO);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "updateNormalView "
                        + "name formatted" + name);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "NAME:" + name);
            }
            int contactId = contactEntry.getContactId();
            setContactImage(contactPosition, holder, contactId);
            holder.mTextViewContactName.setText(name);
            holder.mTextViewContactName.setSingleLine(true);
            holder.mTextViewContactName.setEllipsize(TextUtils.TruncateAt.END);
            if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Widget contact list");
                holder.mContactListArrowHolder.setVisibility(View.GONE);
            } else {
                holder.mContactListArrowHolder.setVisibility(View.VISIBLE);
            }
            if (mScrollStatus && (position == mSelectedItemPosition)) {
                mHighLightedPosition = mSelectedItemPosition;
            }
            if (!mScrollStatus) {
                mHighLightedPosition = PhoneHmiConstants.INVALID_POSITION;
            }
            // Checking selected item for highlighting
            holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_UPDATE_NORMAL_VIEW_CONTACT_DATA_NULL);
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "ContactData is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Set the layouts with values for a favorite group.
     * @param position : The position of the group for which the View is returned.
     * @param holder : Instance of the ContactListViewHolder for the corresponding list item.
     */
    private void updateFavouriteView(int position, @NonNull ContactListViewHolder holder) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_CNTCT_LIST_ADAPTER_UPDT_FAV_VIEW, position);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "current favorite position:" + position);
        if (mFavoriteContactsList != null && !mFavoriteContactsList.isEmpty()
                && mFavoriteContactsList.size() > position) {
            String name = mFavoriteContactsList.get(position).getDisplayName();
            if (name != null && name.trim().length() == PhoneHmiConstants.START_POSITION) {
                PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                .PHONE_CONTACT_LIST_ADAPTER_UPDATE_FAV_VIEW_NAME_NOT_FOUND,
                        mFavoriteContactsList.get(position).getContactNumber(), Log.INFO);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Name not found for " + mFavoriteContactsList
                        .get(position).getContactNumber());
                name = mFavoriteContactsList.get(position).getContactNumber();
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, name);
            } else if (name != null && Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, name)) {
                /*To handle device specific number formatting issue regarding CACDF-61953
                 * if a number comes in contactname field of ContactEntry is formatted here*/
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, name);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_HMI_CONTACT_LIST_UPDATE_FAV_VIEW_CONTACT_NAME,
                        name, Log.INFO);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "updateFavouriteView "
                        + "name formatted" + name);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "name::" + name);
            }
            if (position < mFavoriteContactsList.size()) {
                FavoriteContactData favoriteContactData = mFavoriteContactsList.get(position);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_CONTACT_LIST_ADAPTER_UPDATE_FAV_VIEW_NAME,
                        name, Log.INFO);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contact name: " + name);
                int contactType = favoriteContactData.getContactType();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contact name: " + name);
                holder.mFavTextViewContactName.setText(name);
                setPhoneType(contactType, holder.mTextContactType);
                holder.mFavTextViewContactName.setSingleLine(true);
                holder.mFavTextViewContactName.setEllipsize(TextUtils.TruncateAt.END);
                int contactId = favoriteContactData.getContactId();
                setContactImage(position, holder, contactId);
                holder.mConstraintLayoutIconContainer.setTag(position);
                holder.mLayoutParent.setTag(position);
                holder.mFavoriteLayoutParent.setTag(position);
                if (mScrollStatus && ((position + ContactsDefaultItemCount.ITEM_COUNT_TWO) == mSelectedItemPosition)) {
                    mHighLightedPosition = mSelectedItemPosition;
                }
                if (!mScrollStatus) {
                    mHighLightedPosition = PhoneHmiConstants.INVALID_POSITION;
                }
                // Checking selected item for highlighting
                holder.updateTuneKnob(position + ContactsDefaultItemCount.ITEM_COUNT_TWO,
                        mSelectedItemPosition, mScrollStatus);
                decideCallFeature(holder);
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_UPDATE_FAV_VIEW_LIST_SIZE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief This method is used to check whether towing assistance is enabled or not.
     */
    private void checkTowingAssistEnabled() {
        TraceLog.entryLog();
        if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()) {
            String towingNumber = mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX);
            if (towingNumber.isEmpty()) {
                mIsTowingEnabled = false;
            } else {
                mIsTowingEnabled = true;
            }
            mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_ADAPTER_TOWING_ASSIST_ENABLED, mIsTowingEnabled,
                    "towing assistance enabled " + mIsTowingEnabled);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "towing assistance enabled "
                    + mIsTowingEnabled);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to decide whether the call feature enable or disable.
     * @param holder : Instance of the ContactListAdapter for the corresponding list item.
     */
    private void decideCallFeature(@NonNull ContactListViewHolder holder) {
        TraceLog.entryLog();
        mIsDialAvailable = sCallDetailsPresenter.isDialFeatureEnable();
        Float alphaValue;
        boolean activeStatus;
        mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_CALL_FEATURE_DIAL_AVAILABLE, mIsDialAvailable,
                "mIsDialAvailable : " + mIsDialAvailable);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsDialAvailable : "
                + mIsDialAvailable);

        if (!mIsDialAvailable) {
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_dnd_mode_disable_alpha_value);
            activeStatus = false;
        } else {
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_dnd_mode_enable_alpha_value);
            activeStatus = true;
        }

        holder.mFavTextViewContactName.setAlpha(alphaValue);
        holder.mTextContactType.setAlpha(alphaValue);
        holder.mImgContactImage.setAlpha(alphaValue);
        if (isCallOnActivePhone()) {
            holder.mLayoutParent.setClickable(activeStatus);
        } else {
            holder.mLayoutParent.setClickable(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to find call initiated from active device
     * @return boolean : return true if call is available from active phone otherwise false
     */
    private boolean isCallOnActivePhone() {
        TraceLog.entryLog();
        boolean isCallAvailable = false;

        if (sCallDetailsPresenter != null && sDeviceDetailsPresenter != null) {
            CallData visibleCallData = sCallDetailsPresenter.getVisibleCallData();
            String activePhone = sDeviceDetailsPresenter.getActivePhone();
            if (visibleCallData != null && visibleCallData.getDeviceId() != null
                    && activePhone != null && visibleCallData.getDeviceId().equals(activePhone)) {
                isCallAvailable = true;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mCallDetailsPresenter is null:" + (sCallDetailsPresenter == null)
                            + ", mDeviceDetailsPresenter:" + (sDeviceDetailsPresenter == null));
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_CONTACT_NUMBER_LIST_ADAPTER_IS_CALL_AVAILABLE_DEV_DET_PRESENTER_NULL);
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_CONTACT_NUMBER_LIST_ADAPTER_IS_CALL_AVAILABLE_STATUS, isCallAvailable);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCallAvailable : " + isCallAvailable);
        TraceLog.exitLog();
        return isCallAvailable;
    }


    /**
     * @brief Set the phone type images to the image view.
     * @param phoneType : Type of the contact.
     * @param textView : TextView to be set with phone type.
     */
    private void setPhoneType(int phoneType, TextView textView) {
        TraceLog.entryLog();
        switch (phoneType) {
            case ContactsContract.CommonDataKinds.Phone.TYPE_HOME:
                setTypeHome(textView);
                break;
            case ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE:
                setTypeMobile(textView);
                break;
            case ContactsContract.CommonDataKinds.Phone.TYPE_WORK:
                setTypeWork(textView);
                break;
            case ContactsContract.CommonDataKinds.Phone.TYPE_OTHER:
                setTypeOther(textView);
                break;
            default:
                setTypeDefault(textView);
                break;
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Set section header for favorites list and contacts.
     * @param holder : Instance of the ContactListViewHolder for the corresponding list item.
     * @param text : Header text.
     */
    private void updateHeaderGroupView(@NonNull ContactListViewHolder holder, String text) {
        TraceLog.entryLog();
        if (holder.mTextHeaderViewName != null) {
            holder.mTextHeaderViewName.setText(text);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Set Emergency contact view below Add favorite button.
     * @param holder : Instance of the ContactListViewHolder for the corresponding list item.
     * @param text : Header text.
     * @param position : The position of the group for which the View is returned.
     */
    private void updateEmergencyContactView(@NonNull ContactListViewHolder holder, String text, int position) {
        TraceLog.entryLog();
        holder.mTextViewEmergencyContact.setText(text);
        mIsDialAvailable = sCallDetailsPresenter.isDialFeatureEnable();
        Float alphaValue;
        boolean activeStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsDialAvailable : "
                + mIsDialAvailable);

        if (!mIsDialAvailable) {
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_dnd_mode_disable_alpha_value);
            activeStatus = false;
        } else {
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_dnd_mode_enable_alpha_value);
            activeStatus = true;
        }
        holder.mTextViewEmergencyContact.setClickable(activeStatus);
        holder.mTextViewEmergencyContact.setAlpha(alphaValue);
        if (mScrollStatus && (position == mSelectedItemPosition)) {
            mHighLightedPosition = mSelectedItemPosition;
        }
        if (!mScrollStatus) {
            mHighLightedPosition = PhoneHmiConstants.INVALID_POSITION;
        }
        // Checking selected item for highlighting
        holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Set Tow contact view below Emergency contact button.
     * @param holder : Instance of the ContactListViewHolder for the corresponding list item.
     * @param text : Header text.
     * @param position : The position of the group for which the View is returned.
     */
    private void updateTowingAssistanceView(@NonNull ContactListViewHolder holder, String text, int position) {
        TraceLog.entryLog();
        holder.mTextViewTowAssistance.setText(text);
        mIsDialAvailable = sCallDetailsPresenter.isDialFeatureEnable();
        Float alphaValue;
        boolean activeStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsDialAvailable : "
                + mIsDialAvailable);

        if (!mIsDialAvailable) {
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_dnd_mode_disable_alpha_value);
            activeStatus = false;
        } else {
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_dnd_mode_enable_alpha_value);
            activeStatus = true;
        }
        holder.mTextViewTowAssistance.setClickable(activeStatus);
        holder.mTextViewTowAssistance.setAlpha(alphaValue);
        if (mScrollStatus && (position == mSelectedItemPosition)) {
            mHighLightedPosition = mSelectedItemPosition;
        }
        if (!mScrollStatus) {
            mHighLightedPosition = PhoneHmiConstants.INVALID_POSITION;
        }
        // Checking selected item for highlighting
        holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for setting message text.
     * @param holder : Instance of the ContactListViewHolder for the corresponding list item.
     * @param text : Represents the message.
     */
    private void updateMessageView(@NonNull ContactListViewHolder holder, String text) {
        if (holder.mTextNoFavHeader != null) {
            holder.mTextNoFavHeader.setText(text);
        }
    }

    /**
     * @brief Method used for setting contact image.
     * @param position : Represents the position.
     * @param holder : Represents the holder.
     * @param contactId : Represents the contact id.
     */
    private void setContactImage(int position, @NonNull ContactListViewHolder holder, int contactId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContactId: " + contactId);
        // CACDF-111900 : Image flickering issue fix
        Bitmap imageBitmap = mImageThreadLoader.getBitmap(contactId);
        if (imageBitmap != null) {
            holder.mImgContactImage.setImageBitmap(imageBitmap);
        } else {
            holder.mImgContactImage.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                    PhoneDrawableConstants.CONTACT_IMAGE));
            mImageThreadLoader.loadImage(contactId, position,
                (returnContactId, contactPosition, loadingStatus, contactImage) -> {
                    if (contactImage != null) {
                        holder.mImgContactImage.setImageBitmap(contactImage);
                    } else {
                        // Do nothing
                    }
                });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set contact type as other.
     * @param textView : Represents the TextView.
     */
    private void setTypeOther(TextView textView) {
        TraceLog.entryLog();
        textView.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.CategoryType.TYPE_OTHER));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set contact type as work.
     * @param textView : Represents the TextView.
     */
    private void setTypeWork(TextView textView) {
        TraceLog.entryLog();
        textView.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.CategoryType.TYPE_WORK));
        TraceLog.exitLog();
    }

    /**
     *@brief  This method is used to set contact type as default.
     * @param textView : Represents the TextView.
     */
    private void setTypeDefault(TextView textView) {
        TraceLog.entryLog();
        textView.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.CategoryType.TYPE_OTHER));
        TraceLog.exitLog();
    }

    /**
     @brief  This method is used to set ImageViewcontact type as home.
      * @param textView : Represents the TextView.
     */
    private void setTypeHome(TextView textView) {
        TraceLog.entryLog();
        textView.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.CategoryType.TYPE_HOME));
        TraceLog.exitLog();
    }

    /**This method is used to set contact type as mobile.
     * @param textView : Represents the TextView.
     */
    private void setTypeMobile(TextView textView) {
        TraceLog.entryLog();
        textView.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.CategoryType.TYPE_MOBILE));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting contacts item count.
     * @return int : Returns the contacts item count.
     */
    private int getContactsItemCount() {
        int contactListCount = mContactsListCount;
        int favListSize = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        if (mFavoriteContactsList != null) {
            favListSize = mFavoriteContactsList.size();
        }
        contactListCount += favListSize + PhoneHmiConstants
                .DEFAULT_LIST_ITEM_COUNT + PhoneHmiConstants.DEFAULT_INDEX_ONE;

        if (favListSize > PhoneHmiConstants.DEFAULT_INDEX_ZERO && favListSize < PhoneHmiConstants.MAX_FAV_CONTACTS) {
            contactListCount--;
        }

        if (mIsTbmEnabled) {
            contactListCount = contactListCount - ContactsDefaultItemCount.ITEM_COUNT_TWO;
        } else {
            if (!mIsTowingEnabled) {
                contactListCount--;
            }
        }
        if (mContactsListCount == PhoneHmiConstants.LIST_SIZE_ZERO) {
            contactListCount++;
        }
        return contactListCount;
    }

    /**
     * @brief Method used for updating search result view.
     * @param position : Represents the position.
     * @param holder : Represents the holder.
     */
    private void updateSearchResultView(int position, ContactListViewHolder holder) {
        TraceLog.entryLog();
        ContactEntry searchData;
        if (position == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            if (holder != null && holder.mSearchText != null) {
                //After gen 2 translation merges take it from resources (also in button_list_item.xml)
                String searchText = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PhonebookDownload.SEARCH_TEXT)
                        + PhoneHmiConstants.COLON;
                holder.mSearchTextTitle.setText(searchText);
                holder.mSearchText.setText(mPhoneBookPresenter.getSearchText());
            }
        } else if (position <= mSearchResultCount && mContactListItemListener != null) {
            searchData = mContactListItemListener.getSearchData(position - PhoneHmiConstants.DEFAULT_INDEX_ONE);
            if (searchData != null) {
                String contactGivenName = searchData.getContactName().getGivenName();
                String contactFamilyName = searchData.getContactName().getFamilyName();
                String contactName = PhoneUtilities.getDisplayNameFromRegion(mMarketType,
                        contactGivenName, contactFamilyName);
                String name = PhoneUtilities.getContactNameFromRegion(mMarketType, contactName);
                int startOccurrenceIndex = searchData.getStartOccurrenceIndex();
                int endOccurrenceIndex = searchData.getEndOccurrenceIndex();
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_UPDATE_SEARCH_RESULT, new
                        Integer[]{startOccurrenceIndex, endOccurrenceIndex});
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contact name: " + name + "_endOccurrenceIndex_"
                        + startOccurrenceIndex + "_endOccurrenceIndex_" + endOccurrenceIndex);
                // As per CACAQ-2956, If the search text is not displayed in the list item due to format rules
                // then no underline will be shown.
                if (startOccurrenceIndex == PhoneHmiConstants.SEARCH_TEXT_INVALID_OCCURRENCE) {
                    // if startOccurrenceIndex is -1, then search text is not found in the formatted contact name
                    holder.mTextViewContactName.setText(name);
                } else {
                    // underline the search text in the formatted contact name
                    Spannable content = Spannable.Factory.getInstance().newSpannable(name);
                    content.setSpan(new UnderlineSpan(), startOccurrenceIndex, endOccurrenceIndex,
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    holder.mTextViewContactName.setText(content);
                }
                holder.mTextViewContactName.setSingleLine(true);
                holder.mTextViewContactName.setEllipsize(TextUtils.TruncateAt.END);
                holder.mContactListArrowHolder.setVisibility(View.GONE);
                int contactId = searchData.getContactId();
                setContactImage(position, holder, contactId);
                if (mScrollStatus && (position == mSelectedItemPosition)) {
                    mHighLightedPosition = mSelectedItemPosition;
                }
                if (!mScrollStatus) {
                    mHighLightedPosition = PhoneHmiConstants.INVALID_POSITION;
                }
                // Checking selected item for highlighting
                holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLA_USRV_CONTACT_DATA_NULL);
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_UPDATE_SEARCH_INVALID_POSITION, position);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid position: " + position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting the view type for contacts list.
     * @param position : Represents the position.
     * @return int : Returns the view type.
     */
    private int getViewTypeForContacts(int position) {
        TraceLog.entryLog();
        int type = ContactsList.CONTACT_CONST_ZERO;
        int favListSize = ContactsDefaultItemCount.ITEM_COUNT_ZERO;
        if (mFavoriteContactsList != null && !mFavoriteContactsList.isEmpty()) {
            favListSize = mFavoriteContactsList.size();
        }
        int countDeviation = ContactsDefaultItemCount.ITEM_COUNT_ZERO;
        boolean noFavHeaderAvailable = false;
        if (favListSize == ContactsDefaultItemCount.ITEM_COUNT_ZERO
                || favListSize >= PhoneHmiConstants.MAX_FAV_CONTACTS) {
            noFavHeaderAvailable = true;
        }
        if (!noFavHeaderAvailable) {
            countDeviation = ContactsDefaultItemCount.ITEM_COUNT_ONE;
        }

        if (mIsTbmEnabled) {
            countDeviation = ContactsDefaultItemCount.ITEM_COUNT_TWO;
        }

        if (position == PhoneBookList.CONTACT_SEARCH) {
            type = ContactsList.CONTACT_TYPE_SEARCH;
        } else if (position == PhoneBookList.FAVORITE_HEADER_POSITION) {
            type = ContactsList.CONTACT_TYPE_HEADER;
        } else if (position < favListSize + PhoneHmiConstants.DEFAULT_INDEX_TWO) {
            type = ContactsList.CONTACT_TYPE_FAVOURITES;
        } else if (noFavHeaderAvailable && position == favListSize + PhoneBookList.NO_FAVORITE_CONTACT_HEADER) {
            type = ContactsList.CONTACT_TYPE_NO_FAV;
        } else if (noFavHeaderAvailable && mIsTbmEnabled && position == favListSize
                + PhoneBookList.NO_FAVORITE_CONTACT_HEADER + PhoneHmiConstants.CONST_NUMBER_ONE) {
            // CACDF-84834 : if Max favourite message is shown, we have to show "Contacts" header just below it.
            // That's why count + 1 is used
            type = ContactsList.CONTACT_TYPE_HEADER;
        } else if (!mIsTbmEnabled && position == favListSize + PhoneBookList.EGY_CONTACT_BTN_POSITION
                - countDeviation) {
            type = ContactsList.CONTACT_TYPE_EMERGENCY;
        } else if (!mIsTbmEnabled && mIsTowingEnabled && position == favListSize + PhoneBookList
                .TOW_CONTACT_BTN_POSITION - countDeviation) {
            type = ContactsList.CONTACT_TYPE_TOWING;
        } else if ((!mIsTbmEnabled && mIsTowingEnabled && position == favListSize
                + PhoneBookList.CONTACT_HEADER_POSITION - countDeviation)
                || (!mIsTowingEnabled && position == favListSize
                + PhoneBookList.CONTACT_HEADER_POSITION - (countDeviation
                + PhoneHmiConstants.TOWING_ITEM_DEVIATION))) {
            // To show "Contacts" section header
            type = ContactsList.CONTACT_TYPE_HEADER;
        } else if (mIsTbmEnabled) {
            //if tbm is enabled, contact position is calculated after removing emergency and tow
            if (mFavoriteContactsList != null && mFavoriteContactsList.isEmpty()) {
                if (position == PhoneBookList.CONTACT_HEADER_POSITION
                        - (countDeviation)) {
                    type = ContactsList.CONTACT_TYPE_HEADER;
                    mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_ADAPTER_VIEW_TYPE_ENTER_HEADER);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Enter header part");
                } else if (mContactsListCount == PhoneHmiConstants.LIST_SIZE_ZERO) {
                    type = ContactsList.CONTACT_TYPE_NO_FAV;
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Tbm is enabled");
                }
            } else {
                if (position == favListSize + PhoneBookList.CONTACT_HEADER_POSITION
                        - (countDeviation + ContactsDefaultItemCount.ITEM_COUNT_ONE)) {
                    type = ContactsList.CONTACT_TYPE_HEADER;
                    mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_ADAPTER_VIEW_TYPE_ENTER_HEADER);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Enter header part");
                }
            }
        } else {
            if (mContactsListCount == PhoneHmiConstants.LIST_SIZE_ZERO) {
                type = ContactsList.CONTACT_TYPE_NO_FAV;
            }
            // do nothing.
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_VIEW_TYPE_NO_CASE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "No match case");
        }


        TraceLog.exitLog();
        return type;
    }

    /**
     * @brief Method used for getting the view type for contacts list.
     * @param position : Represents the position.
     * @return int : Returns the view type.
     */
    private int getViewTypeForSearchResult(int position) {
        TraceLog.entryLog();
        int viewType = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        if (mSearchResultCount == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            if (position == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                viewType = ContactsList.CONTACT_TYPE_NO_FAV;
            } else  if (position == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                viewType = ContactsList.CONTACT_TYPE_CLEAR_SEARCH_RESULT;
            } else {
                // do nothing.
            }
        } else if (position == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            viewType =  ContactsList.CONTACT_TYPE_CLEAR_SEARCH_RESULT;
        } else {
            // do nothing.
        }
        TraceLog.exitLog();
        return viewType;
    }

    /**
     * @brief Method used for updating list when entry type as search.
     * @param holder : Represents the holder.
     * @param position : Represents the position.
     */
    private void updateEntryTypeAsSearch(ContactListViewHolder holder, int position) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_CLA_SEARCH_POSITION, position);
        if (mSearchResultCount == PhoneHmiConstants.LIST_SIZE_ZERO) {
            if (position == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                updateMessageView(holder, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PhoneBookScreen.CONTACTS_NO_SEARCH_RESULT));
            } else if (position == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                if (holder != null && holder.mSearchText != null) {
                    //After gen 2 translation merges take it from resources (also in button_list_item.xml)
                    String searchText = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.PhonebookDownload.SEARCH_TEXT)
                            + PhoneHmiConstants.COLON;
                    holder.mSearchTextTitle.setText(searchText);
                    holder.mSearchText.setText(mPhoneBookPresenter.getSearchText());
                }
            } else {
                //Do nothing.
            }
        } else {
            updateSearchResultView(position, holder);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear the list item cursor ring.
     */
    public void invalidateItemView() {
        mScrollStatus = false;
        mLogUtility.info(PhoneHmiLogIds.INVALIDATE_CONTACT_LIST_INDEX, mSelectedItemPosition);
        notifyItemChanged(mSelectedItemPosition);
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
    }

    /**
     * @brief Method used to set new market type notified from service.
     * @param newMarketType : market type.
     */
    public void setChangedMarketArea(int newMarketType) {
        TraceLog.entryLog();
        mMarketType = newMarketType;
        if (getItemCount() > PhoneHmiConstants.CONSTANT_ZERO && mHandler != null) {
            mHandler.post(() -> notifyDatachanges());
        } else {
            //Do nothing
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setChangedMarketType : " + mMarketType);
        mLogUtility.info(PhoneHmiLogIds.CLA_MARKET_UPDATED, mMarketType);
        TraceLog.exitLog();
    }

    /**
     * @brief This Interface class is used for the communication between
     *        ContactExpandableListAdapter and ContactListFragment class.
     */
    public interface IFavoriteClickListener {
        /**
         * @breif Method invoked when user presses on favourite icon.
         * @param favoriteContactData : favoriteContactData of contact.
         * @param view : view in where user is clicked.
         */
        void onFavoriteIconClicked(FavoriteContactData favoriteContactData, View view);

        /**
         * @breif Method invoked when user presses browse enter for favorite contacts.
         * @param favoriteContactData : favoriteContactData of contact.
         * @param view : view in where user is clicked.
         */
        void onFavoriteBrowseEnterClick(FavoriteContactData favoriteContactData, View view);

        /**
         * @breif Method used to update DB  when favorite list is changed.
         * @param newPosition : new position of favorite item.
         * @param favoriteContactData : FavoriteContactData of corresponding favorite list.
         */
        void changeFavoriteContactListPosition(int newPosition, FavoriteContactData favoriteContactData);
    }

    /**
     * @brief This is the view holder class for contacts list.
     */
    public class ContactListViewHolder extends CommonRecyclerViewHolder implements
            View.OnClickListener, View.OnTouchListener {

        /**
         * Ui components
         */
        ConstraintLayout mContactListItemsLayout;
        ConstraintLayout mContactListLayout;
        //Since R1TextView does not support span,textView is used here.
        TextView mTextViewContactName;
        ImageView mViewToggleIndicator;
        TextView mFavTextViewContactName;
        ImageView mImgContactImage;
        ConstraintLayout mLayoutParent;
        ConstraintLayout mConstraintLayoutIconContainer;
        ConstraintLayout mFavoriteLayoutParent;
        TextView mTextViewEmergencyContact;
        TextView mTextViewTowAssistance;
        TextView mTextHeaderViewName;
        TextView mTextNoFavHeader;
        TextView mTextContactType;
        ImageButton mImageButtonBack;
        ImageButton mImageButtonCancel;
        RelativeLayout mSearchListLayout;
        RelativeLayout mClearButton;
        TextView mSearchText;
        TextView mSearchTextTitle;
        ConstraintLayout mEmergencySettingsContainer;
        ConstraintLayout mTowSettingsContainer;
        ConstraintLayout mTowParent;
        ConstraintLayout mEmergencyParent;
        ConstraintLayout mContactListArrowHolder;
        ImageView mImageViewEmergencySettings;

        /**
         * @brief Constructor class of ContactListViewHolder.
         * @param itemView : instance of View.
         */
        private ContactListViewHolder(View itemView) {
            super(itemView);
            TraceLog.entryLog();
            mTextViewContactName = itemView.findViewById(R.id.text_view_contact_name);
            mViewToggleIndicator = itemView.findViewById(R.id.contacts_image_view_drop_down_arrow);
            mLayoutParent = itemView.findViewById(R.id.constraint_layout_favorite_contact_list_item);
            mFavoriteLayoutParent = itemView.findViewById(R.id.constraint_layout_favorite_contact_list_item_parent);
            mConstraintLayoutIconContainer = itemView.findViewById(R.id.constraint_layout_favorite_container);
            mFavTextViewContactName = itemView.findViewById(R.id.text_view_favorite_contact_name);
            mImgContactImage = itemView.findViewById(R.id.image_view_contact_image);
            mTextViewEmergencyContact = itemView.findViewById(R.id.text_view_emergency_contact);
            mTextViewTowAssistance = itemView.findViewById(R.id.text_view_tow_assistance_contact);
            mTextHeaderViewName = itemView.findViewById(R.id.text_contact_list_section_header);
            mTextNoFavHeader = itemView.findViewById(R.id.text_contact_list_no_fav_header);
            mContactListLayout = itemView.findViewById(R.id.constraint_layout_item_contact_list);
            mTextContactType = itemView.findViewById(R.id.text_view_favorite_contact_type);
            //mImageButtonBack = itemView.findViewById(R.id.image_button_widget_back);
            //mImageButtonCancel = itemView.findViewById(R.id.image_button_widget_cancel);
            mContactListArrowHolder = itemView.findViewById(R.id.constraint_layout_arrow_container);
            mSearchListLayout = itemView.findViewById(R.id.relative_layout_search_list_item);
            mClearButton = itemView.findViewById(R.id.clear_button_layout);
            mSearchText = itemView.findViewById(R.id.text_view_search_text);
            mSearchTextTitle = itemView.findViewById(R.id.text_view_title_text);
            mContactListItemsLayout = itemView.findViewById(R.id.constraint_layout_item_contact_list);
            mEmergencySettingsContainer = itemView.findViewById(R.id.container_emergency_settings);
            mTowSettingsContainer = itemView.findViewById(R.id.container_tow_settings);
            mTowParent = itemView.findViewById(R.id.constraint_layout_tow_parent);
            mEmergencyParent = itemView.findViewById(R.id.constraint_layout_emergency_contact_parent);
            mImageViewEmergencySettings =
                    itemView.findViewById(R.id.image_view_emergency_contact_settings);
            setTouchListener();
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to set listener.
         */
        private void setTouchListener() {
            TraceLog.entryLog();
            if (mConstraintLayoutIconContainer != null) {
                mConstraintLayoutIconContainer.setOnClickListener(this);
                mConstraintLayoutIconContainer.setOnTouchListener(this);
            }
            if (mLayoutParent != null) {
                mLayoutParent.setOnClickListener(this);
                mLayoutParent.setOnTouchListener(this);
                setRootView(mLayoutParent);
                setfavoriteContactListSelector(mLayoutParent);
            }
            if (mContactListLayout != null) {
                mContactListLayout.setOnClickListener(this);
                mContactListLayout.setOnTouchListener(this);
                setRootView(mContactListLayout);
                setCommonSelector();
            }
            if (mImageButtonCancel != null && mImageButtonBack != null) {
                mImageButtonBack.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.NavigationKey.IC_BACK));
                mImageButtonCancel.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.NavigationKey.ICON_CLOSE));
                mImageButtonCancel.setOnClickListener(this);
                mImageButtonBack.setOnClickListener(this);
            }
            if (mSearchListLayout != null) {
                mSearchListLayout.setOnClickListener(this);
                mContactListItemListener.setSearchItemView(mSearchListLayout, mContactsListCount);
                mSearchListLayout.setOnTouchListener(this);
            }
            if (mClearButton != null) {
                mClearButton.setOnClickListener(this);
            }
            if (mTextViewEmergencyContact != null) {
                mTextViewEmergencyContact.setOnClickListener(this);
                mTextViewEmergencyContact.setOnTouchListener(this);
            }
            if (mEmergencySettingsContainer != null) {
                mEmergencySettingsContainer.setOnClickListener(this);
                mEmergencySettingsContainer.setOnTouchListener(this);
            }
            if (mTextViewTowAssistance != null) {
                mTextViewTowAssistance.setOnClickListener(this);
                mTextViewTowAssistance.setOnTouchListener(this);
            }
            if (mTowSettingsContainer != null) {
                mTowSettingsContainer.setOnTouchListener(this);
                mTowSettingsContainer.setOnClickListener(this);
            }
            if (mEmergencyParent != null) {
                mEmergencyParent.setOnTouchListener(this);
                setRootView(mEmergencyParent);
                setCommonSelector();
            }
            if (mTowParent != null) {
                mTowParent.setOnClickListener(this);
                mTowParent.setOnTouchListener(this);
                setRootView(mTowParent);
                setCommonSelector();
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Overridden method to handle view click.
         * @param view : Instance of View object.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            int position = getAdapterPosition();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onClick position" + position);
            mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ADAPTER_POSITION, position,
                    "onClick position" + position);
            int index = view.getId();
            if (index == R.id.image_view_favorite_list_favorite_icon
                    || index == R.id.constraint_layout_favorite_contact_list_item
                    || index == R.id.constraint_layout_favorite_container) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_FAV_LIST_COUNT, mFavoriteContactsList.size());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "_mFavoriteContactsList_"
                        + mFavoriteContactsList.size());
                int tagIndex = (Integer) view.getTag();
                if (mFavoriteContactsList.size() > tagIndex) {
                    FavoriteContactData favoriteContactData = mFavoriteContactsList
                            .get(tagIndex);
                    mFavoriteClickListener.onFavoriteIconClicked(favoriteContactData, view);
                }
            } else if (index == R.id.constraint_layout_item_contact_list) {
                if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
                    ContactEntry contactEntry = mContactListItemListener.getContactEntry(position, mDeviceId);
                    if (contactEntry != null) {
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM_NAME, contactEntry
                                .getContactName().getGivenName() + " "
                                + contactEntry.getContactName().getFamilyName(), Log.INFO);
                        mContactListItemListener.onItemClicked(position, mDeviceId);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "method clicked"
                                + contactEntry.getContactName().getGivenName()
                                + " " + contactEntry.getContactName().getFamilyName());
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds.CLA_OC_CONTACT_DATA_NULL);
                    }
                } else {
                    int favListSize = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
                    if (mFavoriteContactsList != null && !mFavoriteContactsList.isEmpty()) {
                        favListSize = mFavoriteContactsList.size();
                    }

                    boolean noFavHeaderAvailable = false;
                    if (favListSize == ContactsDefaultItemCount.ITEM_COUNT_ZERO
                            || favListSize >= PhoneHmiConstants.MAX_FAV_CONTACTS) {
                        noFavHeaderAvailable = true;
                    }
                    if (mScreenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
                        position -= favListSize + PhoneHmiConstants.DEFAULT_LIST_ITEM_COUNT
                                + PhoneHmiConstants.DEFAULT_INDEX_ONE;
                        if (!noFavHeaderAvailable) {
                            position++;
                        }


                        //if tbm is enabled, we hide emergency and tow. Hence contact position is increased by two
                        if (mIsTbmEnabled) {
                            position += ContactsDefaultItemCount.ITEM_COUNT_TWO;
                        } else {
                            if (!mIsTowingEnabled) {
                                position++;
                            }
                        }
                        ContactEntry contactEntry = mContactListItemListener.getContactEntry(position, mDeviceId);
                        if (contactEntry != null) {
                            mContactListItemListener.onItemClicked(position, mDeviceId);
                            PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                    .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM_NAME, contactEntry
                                    .getContactName().getGivenName() + " "
                                    + contactEntry.getContactName().getFamilyName(), Log.INFO);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "method clicked"
                                    + contactEntry.getContactName().getGivenName() + " "
                                    + contactEntry.getContactName().getFamilyName());
                        } else {
                            mLogUtility.warn(PhoneHmiLogIds.CLA_OC_CNTCT_DATA_NULL);
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "ContactData is null");
                        }
                    } else if (mContactListItemListener != null
                            && mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                        ContactEntry searchData = mContactListItemListener
                                .getSearchData(position - PhoneHmiConstants.DEFAULT_INDEX_ONE);
                        if (searchData != null) {
                            int listPosition = searchData.getListPosition();
                            mLogUtility.info(PhoneHmiLogIds
                                    .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_LIST_POSITION, listPosition);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listPosition_" + listPosition);
                            if (noFavHeaderAvailable) {
                                listPosition++;
                            }
                            //if tbm is enabled, we hide emergency and tow. Hence list position is decreased by two
                            if (mIsTbmEnabled) {
                                listPosition -= ContactsDefaultItemCount.ITEM_COUNT_ONE;
                            } else {
                                if (mIsTowingEnabled) {
                                    listPosition++;
                                }
                            }
                            int contactPosition = listPosition;
                            mContactListItemListener.onSearchResultItemClicked(listPosition
                                    + favListSize, contactPosition);
                        } else {
                            mLogUtility.warn(PhoneHmiLogIds.CLA_OC_CONTCT_DATA_NULL);
                        }

                    } else {
                        //do nothing.
                    }
                }
            } else if (index == R.id.relative_layout_search_list_item) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onSearchItemClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onSearchItemClicked clicked");
                if (mContactsListCount == PhoneHmiConstants.NO_CONTACTS_COUNT) {
                    sDeviceDetailsPresenter.playRejectionTone();
                } else {
                    mContactListItemListener.onSearchItemClicked(view);
                }
            } else if (index == R.id.clear_button_layout) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onClearResultsButtonClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onClearResultsButtonClicked clicked");
                mContactListItemListener.onClearResultsButtonClicked();
            } else if (index == R.id.text_view_emergency_contact) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onEmergencyNumberClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency number clicked");
                onEmergencyItemClicked();
            } else if (index == R.id.container_emergency_settings) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onEmergencySettingsClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency settings clicked");
                onEmergencySettingsClicked();
            } else if (index == R.id.text_view_tow_assistance_contact) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onTowNumberClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "tow number clicked");
                onTowItemClicked();
            }  else if (index == R.id.container_tow_settings) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onTowSettingsClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "tow settings clicked");
                onTowSettingsClicked();
            } else {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "unHandledViewClicked");
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Unhandled View click");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief  Touch event listener for recycler adapter.
         * @param  view : which is indicate the click item view.
         * @param  event : it will tell the motion of touch.
         * @return boolean : status of receiving rest of the events.
         */
        @Override
        public boolean onTouch(View view, MotionEvent event) {
            TraceLog.entryLog();
            if (mLayoutParent != null) {
                if (mIsDialAvailable) {
                    handleParentLayoutTouch();
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLA_OT_MLAYOUT_PARENT_NULL);
            }
            if (mContactListLayout != null) {
                handleContactListTouch(event);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLA_OT_MLYT_PARENT_NULL);
            }
            if (mEmergencyParent != null) {
                if (mIsDialAvailable) {
                    handleFavoriteTouch(event);
                } else {
                    //do nothing
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLA_OT_MEMERGENCY_PARENT_NULL);
            }
            if (mTowParent != null) {
                if (mIsDialAvailable) {
                    handleTowTouchEvent(event);
                } else {
                    //do nothing
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLA_OT_MTOW_PARENT_NULL);
            }
            TraceLog.exitLog();
            return false;
        }

        /**
         * @brief Method used to handle tow list touch events.
         * @param event : Instance of MotionEvent.
         */
        private void handleTowTouchEvent(MotionEvent event) {
            TraceLog.entryLog();
            if (mIsDialAvailable) {
                setCommonSelector();
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    invalidateListScrollHighlight();
                }
                mScrollStatus = false;
            } else {
                removeSelector();
                mLogUtility.warn(PhoneHmiLogIds.CLA_HTTE_MIS_DIAL_AVLBL_FALSE);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle favorite list touch events.
         * @param event : Instance of MotionEvent.
         */
        private void handleFavoriteTouch(MotionEvent event) {
            TraceLog.entryLog();
            if (mIsDialAvailable) {
                setfavoriteContactListSelector(mLayoutParent);
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    invalidateListScrollHighlight();
                }
                mScrollStatus = false;
            } else {
                removeSelector();
                mLogUtility.warn(PhoneHmiLogIds.CLA_HFT_MIS_DIAL_AVLBL_FALSE);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle contact list touch events.
         * @param event : Instance of MotionEvent.
         */
        private void handleContactListTouch(MotionEvent event) {
            TraceLog.entryLog();
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                invalidateListScrollHighlight();
            }
            mScrollStatus = false;
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle parent list touch events.
         */
        private void handleParentLayoutTouch() {
            TraceLog.entryLog();
            if (mIsDialAvailable) {
                if (mDragEnableStatus) {
                    selectRootView();
                } else {
                    setfavoriteContactListSelector(mLayoutParent);
                }
                invalidateListScrollHighlight();
                mScrollStatus = false;
            } else {
                removeSelector();
                mLogUtility.warn(PhoneHmiLogIds.CLA_HPLT_MIS_DIAL_AVLBL_FALSE);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to invalidate the list scroll highlight.
         */
        private void invalidateListScrollHighlight() {
            TraceLog.entryLog();
            NotifyRunnable invalidateListScrollHighlightThread
                    = new NotifyRunnable(mSelectedItemPosition);
            mHandler.post(invalidateListScrollHighlightThread);
            if (mContactListItemListener != null) {
                mContactListItemListener.onTouch(PhoneHmiConstants.INVALID_POSITION);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLA_ILSH_MCNTCT_LIST_ITEM_LSTNR_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @param itemView :indicates the favorite contacts item view.
     * @brief Method for favorite contact list color change
     */
    private void setfavoriteContactListSelector(View itemView) {
        if (itemView instanceof ViewGroup) {
            itemView.setBackground(PhoneUtilities
                    .getDrawableResource(mContext, PhoneDrawableConstants.COMMON_LIST_ITEM_BACKGROUND));
        }
    }

    /**
     * @brief  Method for updating the selected list item.
     * @param  position : selected list position.
     */
    public void updateSelectedListItemPosition(int position) {
        TraceLog.entryLog();
        mScrollStatus = true;
        mSelectedItemPosition = position;
        notifyDataSetChanged();
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_LIST_ADAPTER_UPDATE_SELECTED_LIST_ITEM_POSITION, mSelectedItemPosition);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for updating the selected list item.
     * @param  position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        TraceLog.entryLog();
        mScrollStatus = true;
        mSelectedItemPosition = position;
        notifyDatachanges();
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_LIST_ADAPTER_UPDATE_SELECTED_LIST_ITEM, mSelectedItemPosition);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method invoked on item clicked.
     * @param  view : indicates the contacts click item view.
     * @param  position : selected list position.
     */
    public void onContactItemClick(View view, int position) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " onContactItemClick position " + position);
        mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_ITEM_CLICK_POSITION, position,
                "onContactItemClick position" + position);
        int favListSize = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        if (view != null) {
            int index = view.getId();
            if (index == R.id.constraint_layout_favorite_contact_list_item_parent) {
                if (mFavoriteClickListener != null) {
                    int tagIndex = (Integer) view.getTag();
                    if (mFavoriteContactsList != null && mFavoriteContactsList.size() > tagIndex) {
                        FavoriteContactData favoriteContactData = mFavoriteContactsList
                                .get(tagIndex);
                        mFavoriteClickListener.onFavoriteBrowseEnterClick(favoriteContactData, view);
                    }
                }
            } else if (index == R.id.constraint_layout_item_contact_list) {
                if (mScreenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
                    if ((PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                            || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "via widget or shortcut" + position);
                        mLogUtility.info(PhoneHmiLogIds
                                .PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_ITEM_CLICK_POSITION_WIDGET, position);
                    } else {
                        if (mFavoriteContactsList != null && !mFavoriteContactsList.isEmpty()) {
                            favListSize = mFavoriteContactsList.size();
                        }
                        boolean noFavHeaderAvailable = false;
                        if (favListSize == ContactsDefaultItemCount.ITEM_COUNT_ZERO
                                || favListSize >= PhoneHmiConstants.MAX_FAV_CONTACTS) {
                            noFavHeaderAvailable = true;
                        }
                        if (!noFavHeaderAvailable) {
                            position++;
                        }

                        //if tbm is enabled, we hide emergency and tow. Hence contact position is increased by two
                        if (mIsTbmEnabled) {
                            position = position + ContactsDefaultItemCount.ITEM_COUNT_TWO;
                        } else {
                            if (!mIsTowingEnabled) {
                                position++;
                            }
                        }
                        //position decreased with combined value of favorite list size, default titles and items
                        position -= favListSize + PhoneHmiConstants.DEFAULT_LIST_ITEM_COUNT
                                + PhoneHmiConstants.DEFAULT_INDEX_ONE;
                    }

                }
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_ITEM_CLICK_UPDATED_POSITION, position);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onContactItemClick current position" + position);
                if (mContactListItemListener != null) {
                    ContactEntry contactEntry = mContactListItemListener.getContactEntry(position, mDeviceId);
                    if (contactEntry != null) {
                        mContactListItemListener.onItemClicked(position, mDeviceId);
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM_NAME, contactEntry
                                .getContactName().getGivenName() + " "
                                + contactEntry.getContactName().getFamilyName(), Log.INFO);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "method clicked"
                                + contactEntry.getContactName().getGivenName() + " "
                                + contactEntry.getContactName().getFamilyName());
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds.CLA_OCIC_CONTCT_DATA_OR_MCNTCT_LIST_ITEM_LSTNR_NULL);
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CLA_OCIC_CNTCT_DATA_OR_MCNTCT_LIST_ITEM_LSTNR_NULL);
                }

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid click");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CLA_OCIC_VIEW_NULL);
        }
    }

    /**
     * @brief This method invoked when emergency item is clicked.
     */
    private void onEmergencyItemClicked() {
        TraceLog.entryLog();
        if (mContactListItemListener != null) {
            mContactListItemListener.onEmergencyClicked();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CLA_OEIC_CNTCT_LIST_ITEM_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when emergency settings is clicked.
     */
    private void onEmergencySettingsClicked() {
        TraceLog.entryLog();
        if (mContactListItemListener != null) {
            mContactListItemListener.onEmergencySettingsClicked();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CLA_OESC_CNTCT_LIST_ITEM_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when tow item is clicked.
     */
    private void onTowItemClicked() {
        TraceLog.entryLog();
        if (mContactListItemListener != null) {
            mContactListItemListener.onTowClicked();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CLA_OTIC_CNTCT_LIST_ITEM_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when tow settings is clicked.
     */
    private void onTowSettingsClicked() {
        TraceLog.entryLog();
        if (mContactListItemListener != null) {
            mContactListItemListener.onTowSettingsClicked();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating driver distraction state.
     * @param state : Represents the driver distraction state.
     */
    public void setDdState(int state) {
        TraceLog.entryLog();
        mDdState = state;
        notifyDataSetChanged();
        mLogUtility.info(PhoneHmiLogIds.PHONE_CONTACT_LIST_ADAPTER_SET_DD_STATE, state);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Driver Distraction state passed to Contact List Adapter is : " + state);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting last highlighted lit item.
     * @return int : Returns the last highlighted position.
     */
    public int getLastHighlightedPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mLogUtility.info(PhoneHmiLogIds.CLA_LHP, mHighLightedPosition);
        return mHighLightedPosition;
    }
}