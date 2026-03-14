/**
 * @file      FavoriteContactListAdapter.java
 * @brief     Adapter class used to show favorite contact list.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Saji S A
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.provider.ContactsContract;
import android.text.TextUtils;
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
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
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
import com.mitsubishielectric.ahu.app.phone.presentation.view.IFavoriteContactItemMoveListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IFavoriteListItemListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;


/**
 * @brief Class used to manage favorite contact list.
 *
 */
public class FavoriteContactListAdapter extends RecyclerView.Adapter<FavoriteContactListAdapter
        .ContactListViewHolder> implements IFavoriteContactItemMoveListener {

    /**
     * String constant to show the regex format for new line.
     */
    public static final String REGEX_FORMAT_FOR_NEW_LINE = "\n";

    /**
     * Integer constant for maximum favoirte limit in 8.4 screen
     */
    private static final int EIGHT_POINT_FOUR_FAVORITE_LIMIT = 14;

    /**
     * Integer constant for maximum favoirte limit in 10.1L screen
     */
    private static final int TEN_POINT_ONE_FAVORITE_LIMIT = 18;

    /**
     * Regx for validating contact name
     */
    private static final String REGX_CONTACT_NAME = ".*[a-zA-Z]+.*";

    /**
     * Presenter instance of active device
     */
    private static IDeviceDetailsPresenter sDeviceDetailsPresenter;

    /**
     * Presenter instance of active call
     */
    private static ICallDetailsPresenter sCallDetailsPresenter;

    /**
     * Instance to store the current dial status.
     */
    private boolean mIsDialAvailable = true;

    /**
     * Variable to store the number of favorite contact items
     */
    private int mTotalSize;

    /**
     * Constant to denote drag event occurs.
     */
    private boolean mDragEnableStatus = false;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the context.
     */
    private Context mContext;

    /**
     * Instance of IFavoriteClickListener.
     */
    private IFavoriteMoveListener mFavoriteMoveListener;

    /**
     * List of Favorite contacts
     */
    private List<FavoriteContactData> mFavoriteContactsList;

    /**
     * Instance of IFavoriteListItemListener.
     */
    private IFavoriteListItemListener mFavoriteListItemListener;

    /**
     * variable to store if towing assistance is enabled or not.
     */
    private boolean mIsTowingEnabled;

    /**
     *  Instance of PhoneBook presenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * variable to store if tbm is enabled or not.
     */
    private boolean mIsTbmEnabled;

    /**
     * Variable to store device address.
     */
    private String mDeviceId;

    /**
     * Variable to store knob position.
     */
    private int mKnobPosition;


    /**
     * Variable to store tuneknon enabled or onot.
     */
    private boolean mIsTuneKnobEnabled;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * Variable to store country code
     */
    private int mMarketType;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * @brief Constructor class.
     * @param context : Context of ContactListFragment class.
     * @param favoriteList : List of Favorite contacts.
     * @param favoriteMoveListener : Click listener for favorite icons.
     * @param isTowingEnabled : Boolean represent tow inable or not.
     */
    public FavoriteContactListAdapter(Context context,
                                      List<FavoriteContactData> favoriteList, IFavoriteMoveListener
                                              favoriteMoveListener, IFavoriteListItemListener
                                              iFavoriteListItemListener, boolean isTowingEnabled) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        if (context != null) {
            mContext = context;
            sDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
            sCallDetailsPresenter = CallDetailsPresenter.getInstance();
            mDeviceId = sDeviceDetailsPresenter.getActivePhone();
            mFavoriteContactsList = new ArrayList<>(favoriteList);
            mFavoriteListItemListener = iFavoriteListItemListener;
            mFavoriteMoveListener = favoriteMoveListener;
            mIsTowingEnabled = isTowingEnabled;
            mPhoneBookPresenter = PhoneBookPresenter.getInstance();
            mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
            mMarketType = mPhoneBookPresenter.getMarketArea();
            mIsTbmEnabled = mPhoneBookPresenter.getTbmConnectionStatus()
                    == PhoneHmiConstants.DEFAULT_INDEX_ONE;
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                //fix done for FRQA-2907
                mTotalSize = TEN_POINT_ONE_FAVORITE_LIMIT;
            }
            mKnobPosition = PhoneHmiConstants.INVALID_POSITION;
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .FAVORITE_CONTACTS_ADAPTER_CONTEXT_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Called when a new contact list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : View type of the new list.
     * @return ContactListViewHolder : Returns a new ContactListViewHolder.
     */
    @Override
    public ContactListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        switch (viewType) {
            case PhoneHmiConstants.ContactsList.CONTACT_TYPE_EMERGENCY:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .item_emergency_favorite_contact_list, parent, false);
                break;

            case PhoneHmiConstants.ContactsList.CONTACT_TYPE_TOWING:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .item_tow_favorite_contact_list, parent, false);
                break;

            case PhoneHmiConstants.ContactsList.CONTACT_TYPE_ADD:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .item_add_favorite_contact_list, parent, false);
                break;

            default:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .item_favorite_contact_list, parent, false);
                break;
        }
        return new FavoriteContactListAdapter.ContactListViewHolder(view);
    }

    /**
     * @brief Method to display the data in the contact list item.
     * @param holder : Instance of the ContactListViewHolder for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull ContactListViewHolder holder, int position) {
        updateEntryTypeAsContacts(holder, position);
        decideCallFeature(holder);
    }

    /**
     * @brief Set the layouts with values for a favorite group.
     * @param position : The position of the group for which the View is returned.
     * @param holder : Instance of the ContactListViewHolder for the corresponding list item.
     */
    private void updateFavouriteView(int position, @NonNull FavoriteContactListAdapter.ContactListViewHolder holder) {
        if (mFavoriteContactsList != null && !mFavoriteContactsList.isEmpty()
                && mFavoriteContactsList.size() > position) {
            FavoriteContactData favoriteContactData = mFavoriteContactsList.get(position);
            String name = getContactName(favoriteContactData);
            if (name != null && name.trim().length() == PhoneHmiConstants.START_POSITION) {
                name = mFavoriteContactsList.get(position).getContactNumber();
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, name);
            } else if (name != null && Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, name)) {
                /*To handle device specific number formatting issue regarding CACDF-61953
                 * if a number comes in the place of contactname is formatted here*/
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, name);
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_UPDATE_FAV_VIEW_NAME_NOT_FOUND, mFavoriteContactsList
                        .get(position).getContactNumber());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Name not found for " + mFavoriteContactsList
                        .get(position).getContactNumber());
                mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_CONTACT_LIST_FAV_CONTACT_NAME, name);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "updateFavouriteView "
                        + "name formatted" + name);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "name:" + name);
            }
            if (position < mFavoriteContactsList.size()) {
                int contactType = favoriteContactData.getContactType();
                setPhoneType(contactType, holder.mTextContactType);
                setContactImage(holder, favoriteContactData);
                holder.mTextViewContactName.setText(PhoneUtilities.unicodeWrap(name));
                holder.mTextViewContactName.setEllipsize(TextUtils.TruncateAt.END);
                holder.updateTuneKnobForFavoriteItems(position, mKnobPosition, mIsTuneKnobEnabled);
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_UPDATE_FAV_VIEW_LIST_SIZE);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_FAVORITE_CONTACT_LIST_NULL);
        }
    }

    /**
     * @brief Overridden function used to get the current stored dial status.
     * @return boolean : Return the stored dial status of adapter.
     *                   If available then return true, otherwise return false.
     */
    public boolean getAdapterDialStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsDialAvailable : "
                + mIsDialAvailable);
        return mIsDialAvailable;
    }

    /**
     * @brief Method used to decide whether the call feature enable or disable.
     * @param holder : Instance of the FavoriteContactListAdapter.ContactListViewHolder for the corresponding list item.
     */
    private void decideCallFeature(@NonNull FavoriteContactListAdapter.ContactListViewHolder holder) {
        mIsDialAvailable = sCallDetailsPresenter.isDialFeatureEnable();
        Float alphaValue;
        boolean activeStatus;
        if (!mIsDialAvailable) {
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.fragment_dnd_mode_disable_alpha_value);
            activeStatus = false;
        } else {
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.fragment_dnd_mode_enable_alpha_value);
            activeStatus = true;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "alphaValue : "
                + alphaValue);

        switch (holder.getItemViewType()) {
            case PhoneHmiConstants.ContactsList.CONTACT_TYPE_EMERGENCY:
                holder.mLinearLayoutEmergency.setClickable(activeStatus);
                holder.mRelativeLayoutBorderContainer.setAlpha(alphaValue);
                holder.mRelativeLayoutEmergencyTextHolder.setAlpha(alphaValue);
                break;

            case PhoneHmiConstants.ContactsList.CONTACT_TYPE_TOWING:
                holder.mLinearLayoutTow.setClickable(activeStatus);
                holder.mRelativeLayoutBorderContainer.setAlpha(alphaValue);
                holder.mRelativeLayoutTowTextHolder.setAlpha(alphaValue);
                break;

            case PhoneHmiConstants.ContactsList.CONTACT_TYPE_ADD:
                break;

            default:
                holder.mLinearLayoutContactParent.setClickable(activeStatus);
                holder.mRelativeLayoutBorderContainer.setAlpha(alphaValue);
                holder.mRelativeLayoutContactNameHolder.setAlpha(alphaValue);
                break;
        }
    }

    /**
     * @brief Method used for seperating contact names into two lines .
     * @param favoriteContactData : Represents the details of specific contact
     */
    private String getContactName(FavoriteContactData favoriteContactData) {
        String contactName = CommonControlConstants.EMPTY_STRING;
        if (favoriteContactData != null) {
            String firstName = favoriteContactData.getFirstName();
            String lastName = favoriteContactData.getLastName();
            if (firstName != null && firstName.trim().length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                contactName = firstName;
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "firstName is null");
            }
            if (lastName != null && lastName.trim().length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                if (contactName.length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                    if (mMarketType == PhoneHmiConstants.MARKET_TYPE_APAC) {
                        //For APAC market, LastName FirstName is displayed in favorites tab.
                        contactName = lastName + REGEX_FORMAT_FOR_NEW_LINE + contactName;
                    } else {
                        contactName = contactName + REGEX_FORMAT_FOR_NEW_LINE + lastName;
                    }
                } else {
                    contactName = lastName;
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "lastName is null");
            }
            if (contactName == null || contactName.trim().length() == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                contactName = favoriteContactData.getContactNumber();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "contactName is null");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "favoriteContactData is null");
        }
        if (Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, contactName)) {
            //If name is a phone number apply hyphen rule
            contactName = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, contactName);
        }
        return contactName;
    }

    /**
     * @brief Method used for updating list when entry type as contacts.
     * @param holder : Represents the holder.
     * @param position : Represents the position.
     */
    private void updateEntryTypeAsContacts(FavoriteContactListAdapter.ContactListViewHolder holder, int position) {
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_CONTACT_LIST_ADAPTER_UPDATE_ENTRY_TYPE, new Integer[]{position,
                mFavoriteContactsList.size()});
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mFavoriteContactsList: "
                + mFavoriteContactsList.isEmpty() + "_mFavoriteContactsList_size_"
                + mFavoriteContactsList.size());
        int type = getViewTypeForContacts(position);
        switch (type) {
            case PhoneHmiConstants.ContactsList.CONTACT_TYPE_ADD:
                updateAddContactView(holder, position);
                break;
            case PhoneHmiConstants.ContactsList.CONTACT_TYPE_EMERGENCY:
                updateEmergencyContactView(holder, position);
                break;
            case PhoneHmiConstants.ContactsList.CONTACT_TYPE_TOWING:
                updateTowingAssistanceView(holder, position);
                break;
            default:
                updateFavouriteView(position, holder);
                break;
        }
    }

    /**
     * @brief Set Tow contact view .
     * @param holder : Instance of the ContactListViewHolder for the corresponding list item.
     * @param position : The position of the group for which the View is returned.
     */

    private void updateTowingAssistanceView(ContactListViewHolder holder, int position) {
        TraceLog.entryLog();
        holder.mLinearLayoutTow.setForeground(PhoneUtilities
                .getDrawableResource(mContext, PhoneDrawableConstants.COMMON_LIST_TRANSPARENT_SELECTOR));
        holder.updateTuneKnobForFavoriteItems(position, mKnobPosition, mIsTuneKnobEnabled);
        TraceLog.exitLog();
    }


    /**
     * @brief Method used for update the emergency contatc view
     * @param holder : Represents the holder.
     * @param position  : Represents the contact id.
     */

    private void updateEmergencyContactView(ContactListViewHolder holder, int position) {
        TraceLog.entryLog();
        holder.mLinearLayoutEmergency.setForeground(PhoneUtilities
                .getDrawableResource(mContext, PhoneDrawableConstants.COMMON_LIST_TRANSPARENT_SELECTOR));
        holder.updateTuneKnobForFavoriteItems(position, mKnobPosition, mIsTuneKnobEnabled);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for update the add contact view
     * @param holder : Represents the holder.
     * @param position : Represents the contact id.
     */
    private void updateAddContactView(ContactListViewHolder holder, int position) {
        TraceLog.entryLog();
        float alphaValue;
        boolean addFavoriteStatus;
        String activeDeviceId = getActiveDeviceId();
        boolean connectionStatus = checkActivePhoneConnectionStatus(activeDeviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connection status: " + connectionStatus);
        if (!connectionStatus) {
            alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.fragment_dnd_mode_disable_alpha_value);
            addFavoriteStatus = false;
        } else {
            int contactsCount = mPhoneBookPresenter.getContactsListCount(activeDeviceId);
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_ADD_CONTACT_VIEW_CONTACTS_COUNT, contactsCount);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FCLA contactsCount" + contactsCount);
            //add favorite button will be enabled if any contacts are present.
            if (contactsCount > PhoneHmiConstants.NO_CONTACTS_COUNT) {
                alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.fragment_dnd_mode_enable_alpha_value);
                addFavoriteStatus = true;
            } else {
                alphaValue = PhoneUtilities.getFloatFromId(mContext, R.dimen.fragment_dnd_mode_disable_alpha_value);
                addFavoriteStatus = false;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "alphaValue : "
                + alphaValue);
        holder.mRelativeLayoutAddFavorite.setClickable(true);
        holder.mRelativeLayoutAddFavorite.setAlpha(alphaValue);
        holder.mRelativeLayoutAddFavorite.setSoundEffectsEnabled(addFavoriteStatus);
        holder.mRelativeLayoutAddFavorite.setForeground(PhoneUtilities
                .getDrawableResource(mContext, PhoneDrawableConstants.COMMON_LIST_TRANSPARENT_SELECTOR));
        holder.updateTuneKnobForAddFavorite(position, mKnobPosition, mIsTuneKnobEnabled);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for setting contact image.
     * @param holder : Represents the holder.
     * @param favoriteContactData :Represents the contact details of specific contact
     */
    private void setContactImage(@NonNull ContactListViewHolder holder, FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        if (favoriteContactData != null) {
            int contactId = favoriteContactData.getContactId();
            Bitmap bitmap;
            bitmap = PhoneUtilities.getContactImage(mContext, contactId);
            String firstName;
            firstName = favoriteContactData.getFirstName();
            String lastName;
            lastName = favoriteContactData.getLastName();
            String initialName;
            initialName = PhoneUtilities.getContactInitialName(firstName, lastName, mMarketType);
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_SELECT_CONTACT_IMAGE, contactId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContactId: " + contactId);
            holder.mImgContactImage.getLayoutParams().width = RelativeLayout.LayoutParams.MATCH_PARENT;
            holder.mImgContactImage.getLayoutParams().height = RelativeLayout.LayoutParams.MATCH_PARENT;
            if (bitmap != null) {
                holder.mImgContactImage.setVisibility(View.VISIBLE);
                holder.mTextViewContactInitial.setVisibility(View.INVISIBLE);
                holder.mImgContactImage.setImageBitmap(bitmap);
                holder.mConstraintLayoutContactImageHolder.setBackgroundColor(PhoneUtilities
                        .getResourceColor(mContext, hmi.common
                                .resources.R.color.color_master_background_contact_avatar));
            } else if (initialName != null && initialName.trim().length() != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                holder.mImgContactImage.setVisibility(View.INVISIBLE);
                holder.mTextViewContactInitial.setVisibility(View.VISIBLE);
                holder.mTextViewContactInitial.setText(initialName);
                holder.mConstraintLayoutContactImageHolder.setBackgroundColor(PhoneUtilities
                        .getResourceColor(mContext,  hmi.common
                                .resources.R.color.color_master_background_favorite_contact_avatar));
            } else {
                holder.mImgContactImage.setVisibility(View.VISIBLE);
                holder.mTextViewContactInitial.setVisibility(View.INVISIBLE);
                holder.mConstraintLayoutContactImageHolder.setBackgroundColor(PhoneUtilities
                        .getResourceColor(mContext, hmi.common
                                .resources.R.color.color_master_background_contact_avatar));
                holder.mImgContactImage.getLayoutParams().width = RelativeLayout.LayoutParams.WRAP_CONTENT;
                holder.mImgContactImage.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
                holder.mImgContactImage.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Popup.IC_PROFILE_80));
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "favoriteContactData is null");
        }
        TraceLog.exitLog();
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
     * @brief This method is used to set contact type as other.
     * @param textView : Represents the TextView.
     */
    private void setTypeOther(TextView textView) {
        TraceLog.entryLog();
        textView.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_TYPE_OTHER));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set contact type as work.
     * @param textView : Represents the TextView.
     */
    private void setTypeWork(TextView textView) {
        TraceLog.entryLog();
        textView.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_TYPE_WORK));
        TraceLog.exitLog();
    }

    /**
     *@brief  This method is used to set contact type as default.
     * @param textView : Represents the TextView.
     */
    private void setTypeDefault(TextView textView) {
        TraceLog.entryLog();
        textView.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_TYPE_OTHER));
        TraceLog.exitLog();
    }

    /**
     @brief  This method is used to set ImageViewcontact type as home.
      * @param textView : Represents the TextView.
     */
    private void setTypeHome(TextView textView) {
        TraceLog.entryLog();
        textView.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_TYPE_HOME));
        TraceLog.exitLog();
    }

    /**This method is used to set contact type as mobile.
     * @param textView : Represents the TextView.
     */
    private void setTypeMobile(TextView textView) {
        TraceLog.entryLog();
        textView.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_TYPE_MOBILE));
        TraceLog.exitLog();
    }

    /**
     * @brief Function for get contact list type
     * @param position : Position of list item
     * @return int : Returns view type.
     */
    @Override
    public int getItemViewType(int position) {
        return getViewTypeForContacts(position);
    }

    private int getViewTypeForContacts(int position) {
        int favListSize;
        int viewType;
        favListSize = mFavoriteContactsList.size();
        if (position < favListSize) {
            viewType = PhoneHmiConstants.ContactsList.CONTACT_TYPE_FAVOURITES;
        } else if (position == favListSize) {
            if (position == mTotalSize) {
                viewType = PhoneHmiConstants.ContactsList.CONTACT_TYPE_EMERGENCY;
            } else {
                viewType = PhoneHmiConstants.ContactsList.CONTACT_TYPE_ADD;
            }
        } else if (position == favListSize + PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            if (position == mTotalSize + PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                viewType = PhoneHmiConstants.ContactsList.CONTACT_TYPE_TOWING;
            } else {
                viewType = PhoneHmiConstants.ContactsList.CONTACT_TYPE_EMERGENCY;
            }
        } else {
            viewType = PhoneHmiConstants.ContactsList.CONTACT_TYPE_TOWING;
        }
        return viewType;
    }

    /**
     * @brief Method used to get the total count of contacts.
     * @return int : Total contact list count.
     */
    @Override
    public int getItemCount() {
        int itemCount;
        int favListSize = mFavoriteContactsList.size();
        if (favListSize == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            //there is no fav items .so show views as the following order add contact view ,
            // emergency contatc view ,tow contact view(if enabled)
            if (mIsTowingEnabled) {
                itemCount = PhoneHmiConstants.DEFAULT_INDEX_THREE;
            } else {
                itemCount = PhoneHmiConstants.DEFAULT_INDEX_TWO;
            }
            //if tbm is enabled, we hide emergency and tow.Hence only Add fav need to be shown
            if (mIsTbmEnabled) {
                itemCount = PhoneHmiConstants.DEFAULT_INDEX_ONE;
            }

        } else if (favListSize < mTotalSize) {
            //there is fav items  but not in maximum limit so need to show the views in following
            // order fav items ,add contact emergency contact ,tow contact(if enabled)
            if (mIsTowingEnabled) {
                itemCount = favListSize + PhoneHmiConstants.DEFAULT_INDEX_THREE;
            } else {
                itemCount = favListSize + PhoneHmiConstants.DEFAULT_INDEX_TWO;
            }
            //if tbm is enabled, we hide emergency and tow.Hence only Add fav need to be shown
            if (mIsTbmEnabled) {
                itemCount = favListSize + PhoneHmiConstants.DEFAULT_INDEX_ONE;
            }
        } else {
            if (mIsTowingEnabled) {
                itemCount = favListSize + PhoneHmiConstants.DEFAULT_INDEX_TWO;
            } else {
                itemCount = favListSize + PhoneHmiConstants.DEFAULT_INDEX_ONE;
            }
            //if tbm is enabled, we hide emergency and tow.Hence only Fav needs to be shown
            if (mIsTbmEnabled) {
                itemCount = favListSize;
            }
        }
        return itemCount;
    }

    /**
     * @breif Method used to update the favorite list when drop takes places
     * @param fromPosition : Position where drag is started.
     * @param toPosition : Position where drop is taken place.
     * @param viewHolder : View holder which is dragged.
     * @param favoriteContactData :FavoriteContactData of drag object.
     */
    @Override
    public void onFavoriteItemMoved(int fromPosition, int toPosition,
                                    ContactListViewHolder viewHolder,
                                    FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        if (favoriteContactData != null) {
            if (fromPosition != toPosition) {
                mFavoriteMoveListener.changeFavoriteContactListPosition(toPosition, favoriteContactData);
            } else {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_DRAG_DROP_IN_SAME_POSITION);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "drag and drop in the same position");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_FAV_LIST_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " favorite list is null");
        }
        mDragEnableStatus = false;
        TraceLog.exitLog();
    }

    @Override
    public void onViewHolderMoved(int fromPosition, int toPosition) {
        TraceLog.entryLog();
        notifyItemMoved(fromPosition, toPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set new market type notified from service.
     * @param newMarketType : market type.
     */
    public void setChangedMarketArea(int newMarketType) {
        TraceLog.entryLog();
        mMarketType = newMarketType;
        if (getItemCount() > PhoneHmiConstants.CONSTANT_ZERO && mHandler != null) {
            mHandler.post(() -> notifyDataSetChanged());
        } else {
            //Do nothing
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyMarketTypeStatusChanged : " + mMarketType);
        mLogUtility.info(PhoneHmiLogIds.FCLAP_MARKET_UPDATED, mMarketType);
        TraceLog.exitLog();
    }

    /**
     * @brief This is the view holder class for favorite contacts list.
     */
    public class ContactListViewHolder extends CommonRecyclerViewHolder implements
            View.OnClickListener, View.OnTouchListener {

        /**
         * Ui components
         */
        TextView mTextViewContactName;
        ImageView mImgContactImage;
        TextView mTextContactType;
        LinearLayout mLinearLayoutContactParent;
        RelativeLayout mRelativeLayoutAddFavorite;
        RelativeLayout mRelativeLayoutBorderContainer;
        RelativeLayout mRelativeLayoutEmergencyTextHolder;
        RelativeLayout mRelativeLayoutTowTextHolder;
        RelativeLayout mRelativeLayoutContactNameHolder;
        TextView mTextViewContactInitial;
        LinearLayout mLinearLayoutEmergency;
        LinearLayout mLinearLayoutTow;
        LinearLayout mLinearLayoutEmergencySettings;
        LinearLayout mLinearLayoutTowSettings;
        LinearLayout mLinearLayoutOptionMenuContainer;
        ConstraintLayout mConstraintLayoutContactImageHolder;

        /**
         * @brief Constructor class of ContactListViewHolder.
         * @param itemView : instance of View.
         */
        public ContactListViewHolder(View itemView) {
            super(itemView);
            mTextViewContactName = itemView.findViewById(R.id.text_view_favorite_contact_name);
            mTextViewContactInitial = itemView.findViewById(R.id.text_view_contact_initial);
            mImgContactImage = itemView.findViewById(R.id.image_contact_image);
            mTextContactType = itemView.findViewById(R.id.text_view_favorite_contact_type);

            mLinearLayoutTow = itemView.findViewById(R.id.linear_layout_tow_item_parent);
            mLinearLayoutEmergency = itemView.findViewById(R.id.linear_layout_emergency_item_parent);

            mLinearLayoutEmergencySettings = itemView.findViewById(R.id.linear_layout_emergency_settings_container);
            mLinearLayoutTowSettings = itemView.findViewById(R.id.linear_layout_tow_settings_container);

            mRelativeLayoutBorderContainer = itemView.findViewById(R.id.relative_layout_border_conatiner);
            mRelativeLayoutEmergencyTextHolder = itemView.findViewById(R.id.relative_layout_emergency_text_holder);
            mRelativeLayoutTowTextHolder = itemView.findViewById(R.id.relative_layout_tow_text_holder);
            mRelativeLayoutContactNameHolder = itemView.findViewById(R.id.relative_layout_contact_name_holder);

            mLinearLayoutContactParent = itemView.findViewById(R.id.linear_layout_favorite_contact_list_item_parent);
            mLinearLayoutOptionMenuContainer = itemView.findViewById(R.id.linear_layout_option_menu_container);

            mRelativeLayoutAddFavorite = itemView.findViewById(R.id
                    .relative_layout_add_favorite_contact_list_item_parent);
            mConstraintLayoutContactImageHolder = itemView.findViewById(R.id.constraint_layout_contact_image_holder);
            // code smell fix to make the use of "this" doesn't expose partially-constructed instances.
            setClickListeners();
        }

        /**
         * @brief Method to set click listeners
         */
        private void setClickListeners() {
            if (mRelativeLayoutAddFavorite != null) {
                mRelativeLayoutAddFavorite.setOnClickListener(this);
            }
            if (mLinearLayoutContactParent != null) {
                mLinearLayoutContactParent.setOnClickListener(this);
            }
            if (mLinearLayoutEmergency != null) {
                mLinearLayoutEmergency.setOnClickListener(this);
            }
            if (mLinearLayoutTow != null) {
                mLinearLayoutTow.setOnClickListener(this);
            }
            if (mLinearLayoutTowSettings != null) {
                mLinearLayoutTowSettings.setOnClickListener(this);
            }
            if (mLinearLayoutEmergencySettings != null) {
                mLinearLayoutEmergencySettings.setOnClickListener(this);
            }
            if (mLinearLayoutOptionMenuContainer != null) {
                mLinearLayoutOptionMenuContainer.setOnClickListener(this);
            }
        }

        /**
         * @brief Overridden method to handle view click.
         * @param view : Instance of View object.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            onContactItemClick(view, getAdapterPosition());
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
            //Do nothing
            TraceLog.exitLog();
            return false;
        }
    }


    /**
     * @brief Overridden method to handleonTouch.
     * @param view     : Instance of View object.
     * @param position : position of clicked item.
     */
    public void onContactItemClick(View view, int position) {
        TraceLog.entryLog();
        boolean connectionStatus = false;
        if (position != PhoneHmiConstants.INVALID_POSITION && mFavoriteListItemListener != null) {
            if (view.getId() == R.id.linear_layout_favorite_contact_list_item_parent) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onFavoriteContactListItemClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contact list item clicked");
                FavoriteContactData favoriteContactData = mFavoriteContactsList.get(position);
                mFavoriteListItemListener
                        .onFavoriteContactItemClick(favoriteContactData.getContactNumber(), position);
            } else if (view.getId() == R.id.relative_layout_add_favorite_contact_list_item_parent) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onAddContactClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "add contact clicked");
                String activeDeviceId = getActiveDeviceId();
                connectionStatus = checkActivePhoneConnectionStatus(activeDeviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connection status: " + connectionStatus);
                mLogUtility.info(PhoneHmiLogIds
                        .FAVORITE_CONTACT_CONN_STATUS, "connection status" + connectionStatus);
                //Add buttton enabled only when download is completed and pbap & hfp is connected
                if (!connectionStatus) {
                    if (sDeviceDetailsPresenter != null) {
                        sDeviceDetailsPresenter.playRejectionTone();
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds
                                        .PCLA_ON_ADD_CONTACT_CLICKED_DEVICE_DETAILS_PRESENTER_NULL,
                                "onAddContactClicked sDeviceDetailsPresenter is null");
                    }
                } else {
                    int contactsCount = mPhoneBookPresenter.getContactsListCount(activeDeviceId);
                    mLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_CONTACTS_COUNT, contactsCount);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FCLA onClick contactsCount"
                            + contactsCount);
                    //click is enabled for add favorite button if any contacts are present.
                    if (contactsCount <= PhoneHmiConstants.NO_CONTACTS_COUNT) {
                        if (sDeviceDetailsPresenter != null) {
                            sDeviceDetailsPresenter.playRejectionTone();
                        } else {
                            mLogUtility.warn(PhoneHmiLogIds
                                            .PCLA_ON_ADD_CONTACT_CLICKED_DEVICE_DETAILS_PRESENTER_NULL,
                                    "onAddContactClicked sDeviceDetailsPresenter is null");
                        }
                    } else {
                        mFavoriteListItemListener.onAddFavoriteButtonClick();
                    }
                }
            } else if (view.getId() == R.id.linear_layout_emergency_item_parent) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onEmergencyNumberClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency number clicked");
                onEmergencyItemClicked();
            } else if (view.getId() == R.id.linear_layout_emergency_settings_container) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onEmergencySettingsClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency settings clicked");
                onEmergencySettingsClicked();
            } else if (view.getId() == R.id.linear_layout_tow_item_parent) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onTowNumberClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "tow number clicked");
                onTowItemClicked();
            } else if (view.getId() == R.id.linear_layout_tow_settings_container) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onTowSettingsClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "tow settings clicked");
                onTowSettingsClicked();
            } else if (view.getId() == R.id.linear_layout_option_menu_container) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onDropdownButtonClicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "tow settings clicked");
                mFavoriteListItemListener.onDropDownButtonClick(position);
            } else {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "unHandledViewClicked");
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Unhandled View click");
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief  Method for favorite contact list color change
     * @param  itemView :indicates the favorite contacts item view.
     */
    private void removefavoriteContactListSelector(View itemView) {
        TraceLog.entryLog();
        if (itemView != null && itemView instanceof ViewGroup) {
            ((ViewGroup) itemView).setAddStatesFromChildren(true);
            itemView.setForeground(PhoneUtilities
                    .getDrawableResource(mContext, PhoneDrawableConstants.COMMON_LIST_TRANSPARENT_SELECTOR));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for favorite contact list color change
     * @param  itemView :indicates the favorite contacts item view.
     */
    private void setforegroundSelector(View itemView) {
        TraceLog.entryLog();
        //Below color is not available in resource project.
        //Clarification is needed in foreground color.
        ColorDrawable colorDrawable = new ColorDrawable(mContext.getColor(R.color.color_favorite_overlay));
        itemView.setForeground(colorDrawable);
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
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .FAVORITE_CONTACT_ADPATER_SET_FAVORITE_CONTACT_LIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This Interface class is used for the communication between
     *        ContactExpandableListAdapter and ContactListFragment class.
     */
    public interface IFavoriteMoveListener {
        /**
         * @breif Method used to update DB  when favorite list is changed.
         * @param newPosition : New position of favorite item.
         * @param favoriteContactData : FavoriteContactData of corresponding favorite list.
         */
        void changeFavoriteContactListPosition(int  newPosition, FavoriteContactData favoriteContactData);
    }

    /**
     * @brief This method invoked when emergency item is clicked.
     */
    private void onEmergencyItemClicked() {
        TraceLog.entryLog();
        if (mFavoriteListItemListener != null) {
            mFavoriteListItemListener.onEmergencyClicked();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.FCLA_OEIC_CONTACT_LIST_ITEM_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when emergency settings is clicked.
     */
    private void onEmergencySettingsClicked() {
        TraceLog.entryLog();
        if (mFavoriteListItemListener != null) {
            mFavoriteListItemListener.onEmergencySettingsClicked();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.FCLA_OESC_CONTACT_LIST_ITEM_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when tow item is clicked.
     */
    private void onTowItemClicked() {
        TraceLog.entryLog();
        if (mFavoriteListItemListener != null) {
            mFavoriteListItemListener.onTowClicked();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.FCLA_OTIC_CONTACT_LIST_ITEM_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when tow settings is clicked.
     */
    private void onTowSettingsClicked() {
        TraceLog.entryLog();
        if (mFavoriteListItemListener != null) {
            mFavoriteListItemListener.onTowSettingsClicked();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.FCLA_OTSC_CONTACT_LIST_ITEM_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method used to update the view when user selects the view.
     * @param viewHolder : view where user is clicked.
     */
    @Override
    public void onViewHolderSelected(ContactListViewHolder viewHolder) {
        TraceLog.entryLog();
        mDragEnableStatus = true;
        if (mContext != null && viewHolder != null) {
            setforegroundSelector(viewHolder.itemView
                    .findViewById(R.id.linear_layout_favorite_contact_list_item_parent));
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method used to update the view selector.
     * @param viewHolder : view where user is clicked.
     */
    @Override
    public void onViewHolderUnSelected(ContactListViewHolder viewHolder) {
        TraceLog.entryLog();
        /* Fix for CACDF : 104048 */
        removefavoriteContactListSelector(viewHolder.itemView
                .findViewById(R.id.linear_layout_favorite_contact_list_item_parent));
        /* Fix for CACDF : 104048 */
        TraceLog.exitLog();
    }

    /**
     * @breif Method used to update contacts downloading status.
     * @param downloadStatus : status of the contacts download.
     */
    public void updateDownloadingStatus(boolean downloadStatus) {
        TraceLog.entryLog();
        boolean isContactsDownloaded = downloadStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateDownloadingStatus : " + isContactsDownloaded);
        mLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACT_ADAPETER_UPDATE_DOWNLOAD_STATUS, isContactsDownloaded);
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @breif Method used to update the connection status of the device.
     * @param pbapStatus : status of the contact sharing.
     */
    public void updatePbapStatus(boolean pbapStatus) {
        TraceLog.entryLog();
        boolean isContactSharingEnabled = pbapStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updatePbapStatus : " + isContactSharingEnabled);
        mLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACT_ADAPETER_UPDATE_PBAP_STATUS, isContactSharingEnabled);
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to enable tune knob status.
     */
    public void enableTuneKnob() {
        TraceLog.entryLog();
        mIsTuneKnobEnabled = true;
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_LIST_ADAPTER_ENABLE_KNOB, mIsTuneKnobEnabled);
        TraceLog.log(Log.INFO, PhoneConstants.TAG,
                "FavoriteContactListAdapter enableTuneKnob " + mIsTuneKnobEnabled);
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to disable tune knob status.
     */
    public void disableTuneKnob() {
        TraceLog.entryLog();
        mKnobPosition =  PhoneHmiConstants.INVALID_POSITION;
        mIsTuneKnobEnabled = false;
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_LIST_ADAPTER_DISABLE_KNOB, mIsTuneKnobEnabled);
        TraceLog.log(Log.INFO, PhoneConstants.TAG,
                "FavoriteContactListAdapter disableTuneKnob " + mIsTuneKnobEnabled);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update tune knob position.
     */
    public void updateTuneKnobPosition(int position) {
        TraceLog.entryLog();
        mKnobPosition = position;
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_LIST_ADAPTER_UPDATE_KNOB_POSITION, mKnobPosition);
        TraceLog.log(Log.INFO, PhoneConstants.TAG,
                "FavoriteContactListAdapter updateTuneKnobPosition " + mKnobPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get last tune knob position.
     * @return int : Return tune knob postion.
     */
    public int getLastKnobPosition() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_LIST_ADAPTER_LAST_KNOB_POSITION, mKnobPosition);
        TraceLog.log(Log.INFO, PhoneConstants.TAG,
                "FavoriteContactListAdapter getLastKnobPosition " + mKnobPosition);
        TraceLog.exitLog();
        return mKnobPosition;
    }


    /**
     * @breif Method used to update the connection status of the device.
     * @param deviceId : ID of the device
     * @return boolean : connection status type.
     */
    private boolean checkActivePhoneConnectionStatus(String deviceId) {
        boolean connectionStatus = false;
        if (sDeviceDetailsPresenter != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhone: " + deviceId);
            DeviceData activeDeviceData = sDeviceDetailsPresenter
                    .getDeviceConnectionStatus(deviceId);
            if (activeDeviceData != null && activeDeviceData.getProfileMap() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData: "
                        + activeDeviceData.toString());
                int pbapConnectionStatus = activeDeviceData.getProfileMap()
                        .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
                int hfpConnectionStatus = activeDeviceData.getProfileMap()
                        .get(PhoneHmiConstants.KEY_HFP_PROFILE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pbapConnectionStatus=>"
                        + pbapConnectionStatus + "_hfpConnectionStatus=>"
                        + hfpConnectionStatus);
                mLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACT_ADAPTER_DEVICE_DATA_CONN_STATUS,
                        new Integer[]{pbapConnectionStatus, hfpConnectionStatus});
                //To allow contact sharing when pbab and hfp is connected
                if (pbapConnectionStatus == BluetoothProfile.STATE_CONNECTED
                        && hfpConnectionStatus == BluetoothProfile.STATE_CONNECTED) {
                    connectionStatus = true;
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "ActiveDevicedata null: ");
            }
        }
        return connectionStatus;
    }

    /**
     * @breif Method to get active device id
     * @return String : DeviceId
     */
    private String getActiveDeviceId() {
        TraceLog.entryLog();
        String deviceId = PhoneHmiConstants.STRING_EMPTY;
        if (sDeviceDetailsPresenter != null) {
            deviceId = sDeviceDetailsPresenter.getActivePhone();
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhone: " + deviceId);
        mLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACT_ADAPTER_DEVICE_ID,
                deviceId, "ActivePhone: " + deviceId);
        TraceLog.exitLog();
        return deviceId;
    }
}
