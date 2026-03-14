/**
 * @file      FavoriteWidgetAdapter.java
 * @brief     Adapter class for Favorite List in phone widget.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.graphics.Bitmap;
import android.provider.ContactsContract;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;

import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;


/**
 * Adapter class for Favorite List in phone widget.
 */
public class FavoriteWidgetAdapter extends RecyclerView.Adapter<FavoriteWidgetAdapter
        .FavoriteWidgetViewHolder> {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Presenter instance of DeviceDetailsPresenter
     */
    private static IDeviceDetailsPresenter sDeviceDetailsPresenter;

    /**
     * Variable to hold the Context instance.
     */
    private Context mContext;

    /**
     * Variable to store favorite item count.
     */
    private int mFavoriteCount;

    /**
     * Variable to store favorite contact name.
     */
    private String mFavouriteContactName = PhoneHmiConstants.EMPTY_CONTACT_NAME;

    /**
     * List of Favorite contacts
     */
    private List<FavoriteContactData> mFavoriteContactsList;

    /**
     * Variable to store Market Type.
     */
    private int mMarketType;

    /**
     *  Instance of PhoneBook presenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of FavoriteWidgetAdapterItemClickListener.
     */
    private FavoriteWidgetAdapterItemClickListener mItemClickListener;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote laout resource id.
     */
    private int mLayoutResourceId;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * Variable to store device connection status
     */
    private boolean mConnectionStatus;

    /**
     * Variable to store device address.
     */
    private String mDeviceId;

    /**
     * @brief Constructor for the adapter .
     * @param context : Context instance
     * @param favoriteContactsList : Favorite contacts list.
     * @param favoriteCount : Maximum possible favorite count
     */
    public FavoriteWidgetAdapter(Context context, List<FavoriteContactData> favoriteContactsList,
                                 int favoriteCount, FavoriteWidgetAdapterItemClickListener
                                         itemClickListener, int resourceId) {
        this.mContext = context;
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mMarketType = mPhoneBookPresenter.getMarketArea();
        this.mFavoriteContactsList = new ArrayList<>(favoriteContactsList);
        mFavoriteCount = favoriteCount;
        mItemClickListener = itemClickListener;
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        mLayoutResourceId = resourceId;
        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        sDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDeviceId = sDeviceDetailsPresenter.getActivePhone();
        setActivePhoneConnectionStatus(mDeviceId);
    }

    /**
     * @brief Method to reset item click listener
     */
    public void resetItemClickListener() {
        mItemClickListener = null;
    }

    /**
     * @brief Method to set layoutId
     * @param resourceId layout id
     */
    public void setLayoutResourceId(int resourceId) {
        TraceLog.entryLog();
        mLayoutResourceId = resourceId;
    }

    /**
     * @brief Method to set favourite contacts
     * @param favoriteContactsList : favourite contact list
     */
    public void setFavoriteContactsList(List<FavoriteContactData> favoriteContactsList) {
        this.mFavoriteContactsList = new ArrayList<>(favoriteContactsList);
    }

    /**
     * @brief Method to notify new changes to recycler view
     */
    public void notifyDataSetChanges() {
        this.notifyDataSetChanged();
    }

    /**
     * @brief Method to create the view holder for the list.
     * @param parent : View group instance of list.
     * @param viewType : View type to create
     * @return FavoriteWidgetViewHolder : View holder object.
     */
    @NonNull
    @Override
    public FavoriteWidgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View recentWidgetView = LayoutInflater.from(parent.getContext())
                .inflate(mLayoutResourceId, null);
        return new FavoriteWidgetViewHolder(recentWidgetView);
    }

    /**
     * @brief Method to bind the views with values.
     * @param holder : View holder instance.
     * @param position : list position.
     */
    @Override
    public void onBindViewHolder(@NonNull FavoriteWidgetViewHolder holder, int position) {
        if (mFavoriteContactsList != null) {
            if (mFavoriteContactsList.size() > position) {
                if (mFavoriteContactsList.get(position) != null) {
                    holder.mRelativeLayoutParent.setVisibility(View.VISIBLE);
                    holder.mButtonAddFav.setVisibility(View.GONE);
                    FavoriteContactData favoriteContactData = mFavoriteContactsList.get(position);
                    if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        setContactImage(holder, favoriteContactData);
                    }
                    if (favoriteContactData != null) {
                        mFavouriteContactName = PhoneUtilities.getContactNameFromRegion(
                                mMarketType, favoriteContactData.getDisplayName());
                        if (mFavouriteContactName != null && mFavouriteContactName.trim().length()
                                == PhoneHmiConstants.START_POSITION
                                && favoriteContactData.getContactNumber() != null) {
                            runNumberFormattingOnThread(favoriteContactData.getContactNumber());
                        } else if (mFavouriteContactName != null
                                && Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, mFavouriteContactName)) {
                            /*To handle device specific number formatting issue regarding CACDF-61953
                             * if a number comes in contactname field of ContactEntry is formatted here*/
                            runNumberFormattingOnThread(mFavouriteContactName);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mFavouriteContactName can be null");
                        }
                        holder.mTextViewDisplayName.setText(PhoneUtilities.unicodeWrap(mFavouriteContactName));
                        holder.mTextViewDisplayName.setSingleLine(true);
                        holder.mTextViewDisplayName.setEllipsize(TextUtils.TruncateAt.END);
                        setPhoneTypeText(favoriteContactData.getContactType(), holder.mTextViewFavoriteDetails);
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.FWA_ONBIND_VIEWHOLDER_FAV_CONTACT_DATA_NULL);
                    }
                }
            } else {
                holder.mRelativeLayoutParent.setVisibility(View.GONE);
                holder.mRlAddFavorite.setVisibility(View.VISIBLE);
                if (!mConnectionStatus) {
                    holder.mButtonAddFav.setEnabled(false);
                } else {
                    int contactsCount = mPhoneBookPresenter.getContactsListCount(mDeviceId);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contact Count" + contactsCount);
                    //When contact count is zero disable add favorite button
                    if (contactsCount <= PhoneHmiConstants.NO_CONTACTS_COUNT) {
                        holder.mButtonAddFav.setEnabled(false);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contact Count" + contactsCount);
                    }
                }
            }
            //CACDF-161623: To set sound effect based on favorite enable status
            // to play rejection tone on disable case.
            holder.mRlAddFavorite.setSoundEffectsEnabled(holder.mButtonAddFav.isEnabled());
        } else {
            sLogUtility.warn(PhoneHmiLogIds.FWA_OBVH_LIST_NULL);
        }
    }

    /**
     * @brief Run AsYouType formatting in background thread.
     * @param favoriteNumber : Favourite contact number.
     */
    private void runNumberFormattingOnThread(String favoriteNumber) {
        Thread numberFormatThread =  new Thread(() -> {
            mFavouriteContactName = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                    favoriteNumber);
        });
        numberFormatThread.start();
        try {
            numberFormatThread.join();
        } catch (InterruptedException exception) {
            sLogUtility.info(PhoneHmiLogIds.FAVOURITE_WIDGET_ADAPTER_EXCEPTION,
                    "FavouriteWidgetAdapter onBindViewHolder Exception " + exception);
            TraceLog.exceptionLog("Exception occurred!!", exception);
            Thread.currentThread().interrupt();
        }
    }


    /**
     * @brief Set the phone type images to the image view.
     * @param phoneType : Type of the contact.
     * @param textView : View to be set with phone type.
     */
    private void setPhoneTypeText(int phoneType, TextView textView) {
        switch (phoneType) {
            case ContactsContract.CommonDataKinds.Phone.TYPE_HOME:
                textView.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.FavoriteWidgetScreen.CONTACT_TYPE_HOME));
                break;
            case ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE:
                textView.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.FavoriteWidgetScreen.CONTACT_TYPE_MOBILE));
                break;
            case ContactsContract.CommonDataKinds.Phone.TYPE_WORK:
                textView.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.FavoriteWidgetScreen.CONTACT_TYPE_WORK));
                break;
            case ContactsContract.CommonDataKinds.Phone.TYPE_OTHER:
                textView.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.FavoriteWidgetScreen.CONTACT_TYPE_OTHER));
                break;
            default:
                textView.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.FavoriteWidgetScreen.CONTACT_TYPE_HOME));
                break;
        }
    }

    /**
     * @brief Method to get the item count.
     * @return int : Item count.
     */
    @Override
    public int getItemCount() {
        return mFavoriteCount;
    }

    /**
     * View holder class for Favorite list in the phone widget.
     */
    public class FavoriteWidgetViewHolder extends CommonRecyclerViewHolder implements View.OnClickListener {

        /**
         * TextView for displaying the favorite contact name.
         */
        private TextView mTextViewDisplayName;

        /**
         * TextView for displaying the favorite contact name.
         */
        private TextView mTextViewContactName;

        /**
         * TextView for displaying the favorite contact details.
         */
        private TextView mTextViewFavoriteDetails;

        /**
         * Relative Layout for displaying the favorite contacts in widget.
         */
        private RelativeLayout mRelativeLayoutParent;
        /**
         * Relative Layout for adding favorite contacts in widget.
         */
        private RelativeLayout mRlAddFavorite;

        /**
         * Image View used to add favorites in widget screen.
         */
        private ImageView mButtonAddFav;

        /**
         * Image View used to add contact image in widget screen.
         */
        private ImageView mImgContactImage;

        /**
         * Constructor for the view holder
         * @param itemView : view element of list.
         */
        public FavoriteWidgetViewHolder(View itemView) {
            super(itemView);
            mRelativeLayoutParent = itemView
                    .findViewById(R.id.relative_layout_widget_favorite_contact_list_item_parent);
            mImgContactImage = itemView.findViewById(R.id.linear_layout_favorite_contact_imgs);
            mTextViewDisplayName = itemView.findViewById(R.id.text_view_widget_favorite_contact_name);
            mTextViewContactName = itemView.findViewById(R.id.text_view_contact_name);
            mTextViewFavoriteDetails = itemView.findViewById(R.id.text_view_widget_favorite_contact_type);
            mButtonAddFav = itemView.findViewById(R.id.image_button_widget_add_favorite);
            mRlAddFavorite = itemView.findViewById(R.id.relative_layout_image_button_widget_add_favorite);
            // code smell fix to make the use of "this" doesn't expose partially-constructed instances.
            setClickListeners();
        }

        /**
         * @brief Method to set click listeners
         */
        private void setClickListeners() {
            TraceLog.entryLog();
            mRelativeLayoutParent.setOnClickListener(this);
            if (mRlAddFavorite != null) {
                mRlAddFavorite.setOnClickListener(this);
                mRlAddFavorite.setVisibility(View.GONE);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Overridden method of view click listener.
         * @param view : Instance of view
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            if (view.getId() == R.id.relative_layout_widget_favorite_contact_list_item_parent) {
                if (mItemClickListener != null) {
                    mItemClickListener.onFavoriteItemClicked(getAdapterPosition());
                }
            } else if (view.getId() == R.id.relative_layout_image_button_widget_add_favorite) {
                //Play rejection tone when the button is disabled
                if (!mConnectionStatus) {
                    playRejectionTone();
                } else {
                    int contactsCount = mPhoneBookPresenter.getContactsListCount(mDeviceId);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contact Count" + contactsCount);
                    if (contactsCount <= PhoneHmiConstants.NO_CONTACTS_COUNT) {
                        //Play rejection tone when the button is disabled
                        playRejectionTone();
                    } else {
                        if (mItemClickListener != null) {
                            mItemClickListener.onAddFavoriteClicked();
                        }
                    }
                }
            } else {
                sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_FAVORITE_WIDGET_LIST_UNIDENTIFIED_VIEW_CLICKED);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unidentified view clicked");
            }
            TraceLog.entryLog();
        }

        /**
         * @breif Method used to play rejection tone.
         */
        private void playRejectionTone() {
            TraceLog.entryLog();
            if (sDeviceDetailsPresenter != null) {
                sDeviceDetailsPresenter.playRejectionTone();
            } else {
                sLogUtility.info(PhoneHmiLogIds.PH_FWA_ADD_FAV_CLICKED_DEVICE_DETAILS_PRESENTER_IS_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used for setting contact image.
     * @param holder : Represents the holder.
     * @param favoriteContactData :Represents the contact details of specific contact
     */
    private void setContactImage(@NonNull FavoriteWidgetViewHolder holder, FavoriteContactData favoriteContactData) {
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
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContactId: " + contactId);
            if (bitmap != null) {
                holder.mImgContactImage.setVisibility(View.VISIBLE);
                holder.mImgContactImage.setImageBitmap(bitmap);
            } else if (initialName != null && initialName.trim().length() != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                if (holder.mImgContactImage != null) {
                    holder.mImgContactImage.setVisibility(View.INVISIBLE);
                }
                holder.mTextViewContactName.setText(initialName);
            } else {
                holder.mImgContactImage.setVisibility(View.VISIBLE);
                holder.mImgContactImage.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.CONTACT_IMAGE));
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "favoriteContactData is null");
        }
        TraceLog.exitLog();
    }


    /**
     * Listener interface for item click.
     */
    public interface FavoriteWidgetAdapterItemClickListener {

        /**
         * @brief Method invoked when an item is clicked.
         * @param position : Item position in list
         */
        void onFavoriteItemClicked(int position);

        /**
         * @brief Method invoked when an add favorite button is clicked.
         */
        void onAddFavoriteClicked();
    }

    /**
     * @breif Method used to update the connection status of the device.
     * @param  deviceId : Device Id
     */
    public void onPbapConnectionStatusChanged(String deviceId) {
        TraceLog.entryLog();
        if (sDeviceDetailsPresenter != null) {
            if (deviceId.equals(sDeviceDetailsPresenter.getActivePhone())) {
                setActivePhoneConnectionStatus(deviceId);
                sLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_ADAPTER_PBAP_STATUS, mConnectionStatus);
                notifyDataSetChanged();
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.PH_FWA_PBAP_STATUS_CHANGED_DEVICE_DETAILS_PRESENTER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get active device id
     * @param  deviceId : Device Id
     */
    public void onActiveDeviceChange(String deviceId) {
        TraceLog.entryLog();
        mDeviceId = deviceId;
        setActivePhoneConnectionStatus(deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhone: " + deviceId);
        sLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_ADAPTER_DEVICE_ID, deviceId);
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @breif Method used to update the connection status of the device.
     * @param deviceId : ID of the device
     */
    private void setActivePhoneConnectionStatus(String deviceId) {
        TraceLog.entryLog();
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
                sLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_ADAPTER_DEVICE_DATA_CONN_STATUS,
                        new Integer[]{pbapConnectionStatus, hfpConnectionStatus});
                if (pbapConnectionStatus == BluetoothProfile.STATE_CONNECTED
                        && hfpConnectionStatus == BluetoothProfile.STATE_CONNECTED) {
                    mConnectionStatus = true;
                } else {
                    mConnectionStatus = false;
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "ActiveDevicedata null: ");
            }
        }
        TraceLog.exitLog();
    }
}