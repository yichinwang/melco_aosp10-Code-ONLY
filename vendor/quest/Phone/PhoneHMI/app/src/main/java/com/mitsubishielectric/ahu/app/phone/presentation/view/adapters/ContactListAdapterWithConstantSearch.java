/**
 * @file      ContactListAdapter.java
 * @brief     Fragment class used to show contact list.
 *            SID : Phonebook_Data_8.4
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.Handler;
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
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;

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
import com.mitsubishielectric.ahu.app.phone.presentation.view.imageloader.ImageThreadLoader;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.StringFormatter;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.regex.Pattern;

/**
 * @brief Class used to manage contact list.
 *
 */
public class ContactListAdapterWithConstantSearch extends RecyclerView.Adapter<ContactListAdapterWithConstantSearch
        .ContactListViewHolder> implements FastScrollRecyclerView.SectionedAdapter {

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
     *  Instance of PhoneBook presenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Variable for storing the contacts list count.
     */
    private int mContactsListCount;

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
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * Variable to store font of contacts.
     */
    private Typeface mContactsFont;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogUtility;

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
            ContactListAdapterWithConstantSearch.this.notifyItemChanged(mPosition);
        }
    }


    /**
     * @brief Constructor class.
     * @param context : Context of ContactListFragment class.
     * @param listItemListener : Pass the ContactData object array into the constructor.
     * @param contactsListCount : Represents the contactsListCount.
     * @param entryType : Represents the screen entry type.
     * @param screenId : Represents the screen id.
     */
    public ContactListAdapterWithConstantSearch(Context context, IContactListItemListener listItemListener,
                                                int contactsListCount,
                                                String entryType, int screenId) {
        TraceLog.entryLog();
        if (context != null && listItemListener != null) {
            mContactListItemListener = listItemListener;
            mContext = context;
            mContactsListCount = contactsListCount;
            sDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
            sCallDetailsPresenter = CallDetailsPresenter.getInstance();
            mPhoneBookPresenter = PhoneBookPresenter.getInstance();
            mDeviceId = sDeviceDetailsPresenter.getActivePhone();
            mMarketType = mPhoneBookPresenter.getMarketArea();
            mEntryType = entryType;
            mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
            mSearchResultCount = mPhoneBookPresenter.getSearchResultCount();
            mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
            mScreenId = screenId;
            mImageThreadLoader = ImageThreadLoader.getInstance();
            mImageThreadLoader.setContext(context.getApplicationContext());
            mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        }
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
            case ContactsList.CONTACT_TYPE_HEADER:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .contact_list_section_header, parent, false);
                break;
            case ContactsList.CONTACT_TYPE_CLEAR_SEARCH_RESULT:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .button_list_item_constant_search, parent, false);
                break;

            case ContactsList.CONTACT_TYPE_NO_CONTACTS:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .contact_list_no_fav_header, parent, false);
                break;


            default:
                view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.contact_list_item_constant_search, parent, false);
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
        if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY
                .equals(mEntryType))) {
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                updateEntryTypeAsSearch(holder, position);
            } else {
                updateNormalView(position, holder);
            }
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
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType))) {
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                type = getViewTypeForSearchResult(position);
            } else {
                //do nothing.
            }
        } else {
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                type = getViewTypeForSearchResult(position);
            } else {
                //do nothing.
            }
        }
        return type;
    }

    /**
     * @brief Get the id for the contact at the given position.
     * @param position : The position of the current contact.
     * @return long : Current id of recent contact.
     */
    @Override
    public long getItemId(int position) {
        // CACDF-49000 - fix for ANR.
        // TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position:" + position);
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
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType))) {
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                itemCount = mSearchResultCount;
                if (itemCount == PhoneHmiConstants.LIST_SIZE_ZERO) {
                    itemCount = PhoneHmiConstants.DEFAULT_INDEX_TWO;
                } else {
                    itemCount++;
                }
            } else {
                itemCount = mContactsListCount;
            }
        } else {
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
                itemCount = mContactsListCount;
            } else if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                itemCount = mSearchResultCount;
                if (itemCount == PhoneHmiConstants.LIST_SIZE_ZERO) {
                    itemCount = PhoneHmiConstants.DEFAULT_INDEX_TWO;
                } else {
                    itemCount++;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenId" + mScreenId);
            }
        }
        // CACDF-44440 - Removed trace logs for resolving ANR
        return itemCount;
    }

    /**
     * @brief This method is invoked to return the current section name for the given position.
     * @param position : position on the list.
     * @return String : returns the string which represents section name at given position.
     */
    @NonNull
    @Override
    public String getSectionName(int position) {
        String sectionName = PhoneHmiConstants.EMPTY_CONTACT_NAME;
        if (mEntryType != null && ((PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType))
                || (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))
                || (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType))
                || (mScreenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST))) {
            sectionName = getSectionDisplayText(position);
        } else if (mEntryType != null && ((PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType))
                || ((PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))
                && (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT)))) {
            sectionName = getSectionDisplayText(position
                    - PhoneHmiConstants.DEFAULT_INDEX_ONE);
        } else if ((mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT)
                && (position > PhoneHmiConstants.DEFAULT_INDEX_ZERO)) {
            //if the screen id is search result then we need to avoid header element count.
            sectionName = getSectionDisplayText(position
                    - PhoneHmiConstants.DEFAULT_INDEX_ONE);
        } else {
            //do nothing
        }
        return sectionName;
    }

    /**
     * @brief This is used to retrieve the the first character from the display title text.
     * @param position : represents the list position.
     * @return String : represents the first character of display title text.
     */
    private String getSectionDisplayText(int position) {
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
                /*Display name formatted accrording to market area*/
                String name = PhoneUtilities.getDisplayNameFromRegion(
                        mMarketType, contactEntry.getContactName().getGivenName(),
                        contactEntry.getContactName().getFamilyName());
                if (name != null && name.trim().length() == PhoneHmiConstants.START_POSITION
                        && !contactEntry.getContactNumbers().isEmpty()
                        && contactEntry.getContactNumbers()
                        .get(PhoneHmiConstants.START_POSITION) != null) {
                    name = contactEntry.getContactNumbers()
                            .get(PhoneHmiConstants.START_POSITION).getNumber();
                }
                if (name != null) {
                    displayName = StringFormatter.filterPopUpText(name, true);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CLAWS_GSDT_MCNTCT_LIST_ITEM_LSTNR_NULL);
        }
        return PhoneUtilities.normaliseText(displayName);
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenId: " + screenId);
        mSearchResultCount = searchListCount;
        mScreenId = screenId;
        TraceLog.exitLog();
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
                .PHONE_CONTACT_LIST_ADAPTER_WCS_SET_NEW_MARKET_TYPE, mMarketType);
        if (getItemCount() > PhoneHmiConstants.CONSTANT_ZERO && mHandler != null) {
            mHandler.post(() -> notifyDatachanges());
        } else {
            //Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating list when entry type as contacts.
     * @param holder : Represents the holder.
     * @param position : Represents the position.
     */
    private void updateEntryTypeAsContacts(ContactListViewHolder holder, int position) {
        if (mContactsListCount == PhoneHmiConstants.LIST_SIZE_ZERO) {
            updateMessageView(holder, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.NO_CONTACTS_AVAILABLE));
        } else {
            updateNormalView(position, holder);
        }
    }

    /**
     * @brief Set the layouts with values for a normal group.
     * @param position : The position of the group for which the View is returned.
     * @param holder : Instance of the ContactListViewHolder for the corresponding list item.
     */
    private void updateNormalView(int position, @NonNull ContactListViewHolder holder) {
        int contactPosition = position;
        ContactEntry contactEntry = mContactListItemListener.getContactEntry(contactPosition,
                mDeviceId);
        if (contactEntry != null) {
            String name = PhoneUtilities.getDisplayNameFromRegion(
                    mMarketType, contactEntry.getContactName().getGivenName(),
                    contactEntry.getContactName().getFamilyName());
            if (name != null && name.trim().length() == PhoneHmiConstants.START_POSITION
                    && !contactEntry.getContactNumbers().isEmpty() && contactEntry.getContactNumbers()
                    .get(PhoneHmiConstants.START_POSITION) != null) {
                name = contactEntry.getContactNumbers().get(PhoneHmiConstants.START_POSITION).getNumber();
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, name);
            } else if (name != null && Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, name)) {
                /*To handle device specific number formatting issue regarding CACDF-61953
                 if a number comes in the place of contactname is formatted here*/
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, name);
                PhoneUtilities.logPrivateData(
                        PhoneHmiLogIds.PHONE_HMI_CONTACT_LIST_CONT_SEARCH_UPDATE_FAV_VIEW_CONTACT_NAME,
                        " name : " + name, Log.INFO);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "updateNormalView "
                        + "name formatted" + name);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "name in updateNormalView " + name);
            }
            setContactImage(position, holder, contactEntry);
            holder.mTextViewContactName.setText(PhoneUtilities.unicodeWrap(name));
            holder.mTextViewContactName.setTypeface(mContactsFont);
            holder.mTextViewContactName.setSingleLine(true);
            holder.mTextViewContactName.setEllipsize(TextUtils.TruncateAt.END);
            if (mScrollStatus && (position == mSelectedItemPosition)) {
                mHighLightedPosition = mSelectedItemPosition;
            }
            if (!mScrollStatus) {
                mHighLightedPosition = PhoneHmiConstants.INVALID_POSITION;
            }
            // Checking selected item for highlighting
            holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);
        }
    }

    /**
     *  @brief This method is used to check whether towing assistance is enabled or not.
     */
    private void checkTowingAssistEnabled() {
        TraceLog.entryLog();
        boolean isTowingEnabled;
        if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()) {
            String towingNumber = mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX);
            if (towingNumber.isEmpty()) {
                isTowingEnabled = false;
            } else {
                isTowingEnabled = true;
            }
            mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_ADAPTER_TOWING_ASSIST_ENABLED, isTowingEnabled,
                    "towing assistance enabled " + isTowingEnabled);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "towing assistance enabled "
                    + isTowingEnabled);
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
        holder.mLayoutParent.setClickable(activeStatus);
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
     * @param contactEntry : Represents the contact details.
     */
    private void setContactImage(int position, @NonNull ContactListViewHolder holder, ContactEntry contactEntry) {
        if (contactEntry != null) {
            // CACDF-111900 : Image flickering issue fix
            Bitmap imageBitmap = mImageThreadLoader.getBitmap(contactEntry.getContactId());
            if (imageBitmap != null) {
                holder.mTextViewContactInitial.setText(CommonControlConstants.EMPTY_STRING);
                holder.mImgContactImage.setVisibility(View.VISIBLE);
                holder.mImgContactImage.setImageBitmap(imageBitmap);
            } else {
                String initialName = CommonControlConstants.EMPTY_STRING;
                ContactName contactName = contactEntry.getContactName();
                if (contactName != null) {
                    initialName = PhoneUtilities.getContactInitialName(contactName
                            .getGivenName(), contactName.getFamilyName(), mMarketType);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "CLAWCS contactName is null");
                }
                if (initialName != null && initialName.trim().length() != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                    holder.mImgContactImage.setVisibility(View.INVISIBLE);
                    holder.mTextViewContactInitial.setText(initialName);
                } else {
                    holder.mImgContactImage.setVisibility(View.VISIBLE);
                    holder.mImgContactImage.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.CONTACT_IMAGE));
                }
                mImageThreadLoader.loadImage(contactEntry.getContactId(), position,
                        (contactId, contactPosition, loadingStatus, contactBitmap) -> {
                        if (contactBitmap != null) {
                            holder.mTextViewContactInitial.setText(CommonControlConstants.EMPTY_STRING);
                            holder.mImgContactImage.setVisibility(View.VISIBLE);
                            holder.mImgContactImage.setImageBitmap(contactBitmap);
                        }
                    });
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "contactEntry is null");
        }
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
        //CACDF-49000 - fix for ANR.
        return mContactsListCount;
    }

    /**
     * @brief Method used for updating search result view.
     * @param position : Represents the position.
     * @param holder : Represents the holder.
     */
    private void updateSearchResultView(int position, ContactListViewHolder holder) {
        ContactEntry searchData;
        if (position == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            if (holder != null && holder.mSearchText != null) {
                String searchText = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PhoneBookScreen.SEARCH_COLON);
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
                setContactImage(position, holder, searchData);
                if (mScrollStatus && (position == mSelectedItemPosition)) {
                    mHighLightedPosition = mSelectedItemPosition;
                }
                if (!mScrollStatus) {
                    mHighLightedPosition = PhoneHmiConstants.INVALID_POSITION;
                }
                // Checking selected item for highlighting
                holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLAWS_USRV_CNTCT_DATA_NULL);
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_UPDATE_SEARCH_INVALID_POSITION, position);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid position: " + position);
        }
    }

    /**
     * @brief Method used for getting the view type for contacts list.
     * @param position : Represents the position.
     * @return int : Returns the view type.
     */
    private int getViewTypeForSearchResult(int position) {
        int viewType = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        if (mSearchResultCount == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            if (position == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                viewType = ContactsList.CONTACT_TYPE_CLEAR_SEARCH_RESULT;
            } else  if (position == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                viewType = ContactsList.CONTACT_TYPE_NO_CONTACTS;
            } else {
                // do nothing.
            }
        } else if (position == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            viewType =  ContactsList.CONTACT_TYPE_CLEAR_SEARCH_RESULT;
        } else {
            // do nothing.
        }
        return viewType;
    }

    /**
     * @brief Method used for updating list when entry type as search.
     * @param holder : Represents the holder.
     * @param position : Represents the position.
     */
    private void updateEntryTypeAsSearch(ContactListViewHolder holder, int position) {
        if (mSearchResultCount == PhoneHmiConstants.LIST_SIZE_ZERO) {
            if (position == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                if (holder != null && holder.mSearchText != null) {
                    String searchText = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.PhoneBookScreen.SEARCH_COLON);
                    holder.mSearchTextTitle.setText(searchText);
                    holder.mSearchText.setText(mPhoneBookPresenter.getSearchText());
                }
            } else if (position == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                updateMessageView(holder, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PhoneBookScreen.CONTACTS_NO_SEARCH_RESULT));
            } else {
                //Do nothing.
            }
        } else {
            updateSearchResultView(position, holder);
        }
    }


    /**
     * @brief This is the view holder class for contacts list.
     */
    public class ContactListViewHolder extends CommonRecyclerViewHolder implements
            View.OnClickListener, View.OnTouchListener {

        /**
         * Ui components
         */
        RelativeLayout mContactListItemsLayout;
        RelativeLayout mContactListLayout;
        RelativeLayout mContactListDropdownLayout;
        TextView mTextViewContactName;
        TextView mSearchText;
        TextView mSearchTextTitle;
        TextView mTextViewContactInitial;
        //Since R1TextView does not support span,textView is used here.
        ImageView mViewToggleIndicator;
        TextView mFavTextViewContactName;
        ImageView mImgContactImage;
        LinearLayout mLayoutParent;
        TextView mTextHeaderViewName;
        TextView mTextNoFavHeader;
        TextView mTextContactType;
        ImageButton mImageButtonBack;
        ImageButton mImageButtonCancel;
        RelativeLayout mClearButton;
        RelativeLayout mTowContainer;
        RelativeLayout mEmergencyContainer;
        ImageView mImageViewTowingSettings;
        ImageView mImageViewEmergencySettings;
        RelativeLayout mLayoutButtonBack;
        RelativeLayout mLayoutButtonCancel;


        /**
         * @brief Constructor class of ContactListViewHolder.
         * @param itemView : instance of View.
         */
        private ContactListViewHolder(View itemView) {
            super(itemView);
            mTextViewContactName = itemView.findViewById(R.id.text_view_contact_name);
            mTextViewContactInitial = itemView.findViewById(R.id.text_view_contact_initial_name);
            mViewToggleIndicator = itemView.findViewById(R.id.contacts_image_view_drop_down_arrow);
            mLayoutParent = itemView.findViewById(R.id.linear_layout_favorite_contact_list_item);
            mImgContactImage = itemView.findViewById(R.id.image_view_contact_image);
            mTextHeaderViewName = itemView.findViewById(R.id.text_contact_list_section_header);
            mTextNoFavHeader = itemView.findViewById(R.id.text_contact_list_no_fav_header);
            mContactListLayout = itemView.findViewById(R.id.relative_layout_list_container);
            mContactListDropdownLayout = itemView.findViewById(R.id.relative_layout_contacts_drop_down_arrow);
            mTextContactType = itemView.findViewById(R.id.text_view_favorite_contact_type);
            //mImageButtonBack = itemView.findViewById(R.id.image_button_widget_back);
            //mImageButtonCancel = itemView.findViewById(R.id.image_button_widget_cancel);
            mContactListItemsLayout = itemView.findViewById(R.id.relative_layout_item_contact_list);
            mImageViewEmergencySettings =
                    itemView.findViewById(R.id.image_view_emergency_contact_settings);
            mImageViewTowingSettings = itemView.findViewById(R.id.image_view_tow_settings);
            mLayoutButtonBack = itemView.findViewById(R.id.relative_layout_back);
            mLayoutButtonCancel = itemView.findViewById(R.id.relative_layout_close);
            mClearButton = itemView.findViewById(R.id.clear_button_layout);
            mSearchText = itemView.findViewById(R.id.text_view_search_text);
            mSearchTextTitle = itemView.findViewById(R.id.text_view_title_text);
            //code smell fix
            setListener();
        }

        /**
         * @brief Method used to add listener.
         */
        private void setListener() {
            TraceLog.entryLog();
            if (mLayoutParent != null) {
                mLayoutParent.setOnClickListener(this);
                //mLayoutParent.setOnTouchListener(this);
                setRootView(mLayoutParent);
                setfavoriteContactListSelector(mLayoutParent);
            }
            if (mClearButton != null) {
                mClearButton.setOnClickListener(this);
            }
            if (mContactListLayout != null) {
                mContactListLayout.setOnClickListener(this);
                mContactListLayout.setOnTouchListener(this);
                mContactListDropdownLayout.setOnClickListener(this);
                mContactListDropdownLayout.setOnTouchListener(this);
                setRootView(mContactListItemsLayout);
                setCommonTransparentSelector();
            }

            if (mImageButtonCancel != null && mImageButtonBack != null) {
                mImageButtonBack.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.NavigationKey.IC_BACK));
                mImageButtonCancel.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.NavigationKey.ICON_CLOSE));
                mImageButtonCancel.setOnClickListener(this);
                mImageButtonBack.setOnClickListener(this);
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
            mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ADAPTER_POSITION, position,
                    "onClick position" + position);
            int index = view.getId();
            if (mContactListItemListener != null) {
                if (index == R.id.relative_layout_list_container
                        || index == R.id.relative_layout_contacts_drop_down_arrow) {
                    if (mEntryType != null
                            && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                            || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                            || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType))) {
                        if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                            processSearchClick(position);
                        } else {
                            ContactEntry contactEntry = mContactListItemListener.getContactEntry(position, mDeviceId);
                            if (contactEntry != null) {
                                PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM_NAME, contactEntry
                                        .getContactName().getGivenName() + " " + contactEntry
                                        .getContactName().getFamilyName(), Log.INFO);
                                PhoneUtilities.logPrivateData(
                                        PhoneHmiLogIds.PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM_NUMBER,
                                        " contact_number : "
                                                + contactEntry.getContactNumbers().toString(), Log.INFO);
                                mContactListItemListener.onItemClicked(position, mDeviceId);
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Widget method clicked"
                                        + contactEntry.getContactName().getGivenName()
                                        + " " + contactEntry.getContactName().getFamilyName() + " num: "
                                        + contactEntry.getContactNumbers().toString());
                            } else {
                                mLogUtility.warn(PhoneHmiLogIds.CLAWS_OC_CNTCT_DATA_NULL);
                            }
                        }
                    } else {

                        if (mScreenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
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
                                mLogUtility.warn(PhoneHmiLogIds.CLAWS_OC_CONTACT_DATA_NULL);
                            }
                        } else if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                            processSearchClick(position);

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
                } else {
                    mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "unHandledViewClicked");
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Unhandled View click");
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief  Method to process search click.
         * @param  position : list position.
         */
        private void processSearchClick(int position) {
            TraceLog.entryLog();
            ContactEntry searchData = mContactListItemListener
                    .getSearchData(position - PhoneHmiConstants.DEFAULT_INDEX_ONE);
            if (searchData != null) {
                int listPosition = searchData.getListPosition();
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_LIST_POSITION, listPosition);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listPosition_" + listPosition);

                mContactListItemListener.onSearchResultItemClicked(listPosition, PhoneHmiConstants.INVALID_POSITION);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLAWS_OC_CONTCT_DATA_NULL);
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
            if (mLayoutParent != null) {
                handleParentLayoutTouch();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLAWS_OT_MLAYOUT_PARENT_NULL);
            }
            if (mContactListLayout != null) {
                handleContactListTouch(event);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLAWS_OT_MLAYOUT_PRNT_NULL);
            }
            if (mEmergencyContainer != null) {
                handleFavoriteTouch(event);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLAWS_OT_MEMRGNCY_CONTAINER_NULL);
            }
            if (mTowContainer != null) {
                handleTowTouchEvent(event);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLAWS_OT_MTOW_CONTAINER_NULL);
            }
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
                mLogUtility.warn(PhoneHmiLogIds.CLAWS_HTTE_RCNTS_LIST_ADPTR_MIS_DIAL_AVLBL_FALSE);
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
                mLogUtility.warn(PhoneHmiLogIds.CLAWS_HFT_RCNTS_LIST_ADPTR_MIS_DIAL_AVLBL_FALSE);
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
                mLogUtility.warn(PhoneHmiLogIds.CLAWS_HPLT_CNTCT_LIST_ADPTR_MIS_DIAL_AVLBL_FALSE);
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
                mLogUtility.warn(PhoneHmiLogIds.CLAWS_ILSH_CNTCT_LIST_ADPTR_MCNTCT_LIST_ITEM_LSTNR_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief  Method for favorite contact list color change
     * @param  itemView :indicates the favorite contacts item view.
     */

    private void setfavoriteContactListSelector(View itemView) {
        if (itemView instanceof ViewGroup) {
            ((ViewGroup) itemView).setAddStatesFromChildren(true);
            itemView.setBackground(PhoneUtilities.getDrawableResource(
                    itemView.getContext(), PhoneDrawableConstants.FAVORITE_CONTACT_BACKGROUND_SELECTOR));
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position : " + mSelectedItemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear the list item cursor ring.
     */
    public void invalidateItemView() {
        TraceLog.entryLog();
        mScrollStatus = false;
        mLogUtility.info(PhoneHmiLogIds.INVALIDATE_CONTACT_LIST_WITH_CONSTANT_SEARCH_INDEX,
                mSelectedItemPosition);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "invalidateItemView current position"
                + mSelectedItemPosition);
        notifyItemChanged(mSelectedItemPosition);
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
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
     * @brief  Method invoked on search list item clicked.
     * @param  view : indicates the contacts click item view.
     * @param  position : selected list position.
     */
    public void onContactSearchItemClick(View view, int position) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " onContactItemClick position " + position);
        mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_SEARCH_ITEM_CLICK_POSITION, position);
        if (view != null) {
            int index = view.getId();
            if (index == R.id.relative_layout_item_contact_list) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_SEARCH_ITEM_CLICK_UPDATED_POSITION, position);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onContactItemClick current position" + position);
                if (mContactListItemListener != null) {
                    ContactEntry searchData = mContactListItemListener
                            .getSearchData(position - PhoneHmiConstants.DEFAULT_INDEX_ONE);
                    if (searchData != null) {
                        int listPosition = searchData.getListPosition();
                        mLogUtility.info(PhoneHmiLogIds
                                .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_LIST_POSITION, listPosition);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listPosition_" + listPosition);

                        mContactListItemListener.onSearchResultItemClicked(listPosition,
                                PhoneHmiConstants.INVALID_POSITION);
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds.CLAWS_OCSIC_CNTCT_DATA_MCNTCT_LIST_ITEM_LSTNR_NULL);
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CLAWS_OCSIC_CNTACT_DATA_MCNTCT_LIST_ITEM_LSTNR_NULL);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CLAWS_OCSIC_VIEW_NULL);
        }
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
        if (view != null) {
            int index = view.getId();
            if (index == R.id.relative_layout_item_contact_list) {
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
                        mLogUtility.warn(PhoneHmiLogIds.CLAWS_OCIC_CNTCT_DATA_MCNTCT_LIST_ITEM_LSTNR_NULL);
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " ContactData is null");
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CLAWS_OCIC_CNTACT_DATA_MCNTCT_LIST_ITEM_LSTNR_NULL);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CLAWS_OCIC_VIEW_NULL);
        }
    }

    /**
     * @brief Method used for getting last highlighted lit item.
     * @return int : Returns the last highlighted position.
     */
    public int getLastHighlightedPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mLogUtility.info(PhoneHmiLogIds.CLAWCS_LHP, mHighLightedPosition);
        return mHighLightedPosition;
    }

}