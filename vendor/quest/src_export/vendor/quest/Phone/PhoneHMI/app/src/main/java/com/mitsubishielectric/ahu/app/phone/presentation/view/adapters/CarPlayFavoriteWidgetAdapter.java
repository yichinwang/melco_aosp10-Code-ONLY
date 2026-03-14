/**
 * @file      CarPlayFavoriteWidgetAdapter.java
 * @brief     Adapter class for Favorite List in phone widget.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Christin Philip Chacko
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;


/**
 * Adapter class for Favorite List in phone widget.
 */
public class CarPlayFavoriteWidgetAdapter extends RecyclerView.Adapter<CarPlayFavoriteWidgetAdapter
        .CarPlayFavoriteWidgetViewHolder> {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * variable to store trace log message
     */
    private static final String LOG_MSG_THREAD_EXCEPTION = "CPF Thread Exception";

    /**
     * Variable to hold the Context instance.
     */
    private Context mContext;

    /**
     * Variable to store favorite item count.
     */
    private int mFavoriteCount;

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
     * Instance of CarPlayFavoriteWidgetAdapterItemClickListener.
     */
    private CarPlayFavoriteWidgetAdapterItemClickListener mItemClickListener;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote laout resource id.
     */
    private int mLayoutResourceId;

    /**
     * Integer value to denote layout height.
     */
    private int mLayoutHeight;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * Variable to store favourite contact name
     */
    private String mFavContactName = PhoneHmiConstants.EMPTY_CONTACT_NAME;

    /**
     * @brief Constructor for the adapter
     * @param context : Context instance
     * @param favoriteContactsList : Favorite contacts list
     * @param favoriteCount : Maximum possible favorite count
     * @param itemClickListener : Item Click listener
     * @param resourceId : Xml resource id
     */
    public CarPlayFavoriteWidgetAdapter(Context context, List<FavoriteContactData> favoriteContactsList,
                                        int favoriteCount, CarPlayFavoriteWidgetAdapterItemClickListener
                                         itemClickListener, int resourceId) {
        TraceLog.entryLog();
        this.mContext = context;
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mMarketType = mPhoneBookPresenter.getMarketArea();
        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        this.mFavoriteContactsList = new ArrayList<>(favoriteContactsList);
        mFavoriteCount = favoriteCount;
        mItemClickListener = itemClickListener;
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        mLayoutResourceId = resourceId;
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set layout height
     * @param height layout id
     */
    public void setHeight(int height) {
        TraceLog.entryLog();
        mLayoutHeight = height;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update favorite list.
     * @param favoriteContactData favoriteContact data
     */
    public void updateFavoriteList(List<FavoriteContactData> favoriteContactData) {
        TraceLog.entryLog();
        mFavoriteContactsList.clear();
        mFavoriteContactsList.addAll(favoriteContactData);
        notifyDataSetChanged();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateFavoriteList");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set favorite list count
     * @param favoriteListCount : Favorite list count
     */
    public void setFavoriteListCount(int favoriteListCount) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mScreenSize:" + mScreenSize);
        // Six data will be shown for 8.4 and 10.1L
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (PhoneUtilities.isTenPointOneLVariant(mContext)
                    && (mLayoutHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                    && mLayoutHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
                // Three data will be shown for 10.1L small widget
                mFavoriteCount = Math.min(mFavoriteCount, PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT);
            } else {
                mFavoriteCount = Math.min(favoriteListCount, PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_WL);
            }
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mFavoriteCount = Math.min(favoriteListCount, PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_BEV);
        } else {
            // Three data will be shown
            mFavoriteCount = Math.min(favoriteListCount, PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mFavoriteCount:" + mFavoriteCount);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify new changes to recycler view
     */
    public void notifyDataSetChanges() {
        this.notifyDataSetChanged();
    }

    /**
     * @brief Method to set favourite contacts
     * @param favoriteContactsList : favourite contact list
     */
    public void setFavoriteContactsList(List<FavoriteContactData> favoriteContactsList) {
        this.mFavoriteContactsList = new ArrayList<>(favoriteContactsList);
    }

    /**
     * @brief Method to create the view holder for the list.
     * @param parent : View group instance of list.
     * @param viewType : View type to create
     * @return FavoriteWidgetViewHolder : View holder object.
     */
    @NonNull
    @Override
    public CarPlayFavoriteWidgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View recentWidgetView = LayoutInflater.from(parent.getContext())
                .inflate(mLayoutResourceId, null);
        return new CarPlayFavoriteWidgetViewHolder(recentWidgetView);
    }

    /**
     * @brief Method to bind the views with values.
     * @param holder : View holder instance.
     * @param position : list position.
     */
    @Override
    public void onBindViewHolder(@NonNull CarPlayFavoriteWidgetViewHolder holder, int position) {
        TraceLog.entryLog();
        if (mFavoriteContactsList != null) {
            sLogUtility.info(PhoneHmiLogIds.CPWA_VIEW_HOLDER_FAV_LIST,
                    mFavoriteContactsList.toString());
            if (mFavoriteContactsList.size() > position) {
                if (mFavoriteContactsList.get(position) != null) {
                    holder.mRelativeLayoutParent.setVisibility(View.VISIBLE);
                    holder.mRlAddFavorite.setVisibility(View.GONE);
                    holder.mButtonAddFav.setVisibility(View.GONE);
                    FavoriteContactData favoriteContactData = mFavoriteContactsList.get(position);
                    if (favoriteContactData != null) {
                        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                            setContactImage(holder, favoriteContactData);
                        }
                        mFavContactName = PhoneUtilities.getContactNameFromRegion(
                                mMarketType, favoriteContactData.getDisplayName());
                        if (mFavContactName != null && mFavContactName.trim().length()
                                == PhoneHmiConstants.START_POSITION
                                && favoriteContactData.getContactNumber() != null) {
                            runNumberFormattingOnThread(favoriteContactData.getContactNumber());
                        } else if (mFavContactName != null
                                && Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, mFavContactName)) {
                            /*if number comes in name field is formatted*/
                            runNumberFormattingOnThread(mFavContactName);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "contact name may be null");
                        }
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "onBindViewHolder " + "name formatted" + mFavContactName);
                        sLogUtility.info(PhoneHmiLogIds.CFWA_VIEW_HOLDER_FAV_NAME, mFavContactName);
                        holder.mTextViewDisplayName.setText(PhoneUtilities.unicodeWrap(mFavContactName));
                        holder.mTextViewDisplayName.setSingleLine(true);
                        holder.mTextViewDisplayName.setEllipsize(TextUtils.TruncateAt.END);
                        setPhoneTypeText(favoriteContactData.getContactType(),
                                holder.mTextViewFavoriteDetails);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onBindViewHolder favoriteContactData is null");
                        sLogUtility.warn(PhoneHmiLogIds.CARPLAY_FAV_WIDGET_ADAPTER_FAV_CONTACT_DATA_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PhoneHmiConstants.INVALID_POSITION");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CarPlay FavoriteWidgetAdapter list is null");
        }
        TraceLog.exitLog();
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
    public class CarPlayFavoriteWidgetViewHolder extends CommonRecyclerViewHolder implements View.OnClickListener {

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
        public CarPlayFavoriteWidgetViewHolder(View itemView) {
            super(itemView);
            mRelativeLayoutParent = itemView
                    .findViewById(R.id.relative_layout_widget_favorite_contact_list_item_parent);
            mImgContactImage = itemView.findViewById(R.id.linear_layout_favorite_contact_imgs);
            mTextViewDisplayName = itemView.findViewById(R.id.text_view_widget_favorite_contact_name);
            mTextViewContactName = itemView.findViewById(R.id.text_view_contact_name);
            mTextViewFavoriteDetails = itemView.findViewById(R.id.text_view_widget_favorite_contact_type);
            mButtonAddFav = itemView.findViewById(R.id.image_button_widget_add_favorite);
            mRlAddFavorite = itemView.findViewById(R.id.relative_layout_image_button_widget_add_favorite);
            //code smell fix
            setListener();
            if (mRlAddFavorite != null) {
                mRlAddFavorite.setVisibility(View.GONE);

            }
        }

        /**
         * @brief Method used to add listener .
         */
        private void setListener() {
            TraceLog.entryLog();
            mRelativeLayoutParent.setOnClickListener(this);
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
                mItemClickListener.onCarPlayFavoriteItemClicked(getAdapterPosition());
            } else {
                sLogUtility.info(PhoneHmiLogIds
                        .PHONE_HMI_FAVORITE_WIDGET_LIST_UNIDENTIFIED_VIEW_CLICKED,
                        "Unidentified view clicked");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unidentified view clicked");

            }
            TraceLog.entryLog();
        }
    }

    /**
     * @brief Method used for setting contact image.
     * @param holder : Represents the holder.
     * @param favoriteContactData :Represents the contact details of specific contact
     */
    private void setContactImage(@NonNull CarPlayFavoriteWidgetViewHolder holder,
                                 FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        if (favoriteContactData != null) {
            int contactId = favoriteContactData.getContactId();
            Bitmap bitmap;
            bitmap = PhoneUtilities.getContactImage(mContext, contactId);
            String firstName = favoriteContactData.getFirstName();
            String lastName = favoriteContactData.getLastName();
            String initialName = PhoneUtilities.getContactInitialName(firstName, lastName, mMarketType);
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
     * @brief Run AsYouType formatting in background thread.
     * @param favContactNumber : Favourite contact number.
     */
    private void runNumberFormattingOnThread(String favContactNumber) {
        TraceLog.entryLog();
        Thread numberFormatThread =  new Thread(() -> {
            mFavContactName = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                    favContactNumber);
        });
        numberFormatThread.start();
        try {
            numberFormatThread.join();
        } catch (InterruptedException exception) {
            sLogUtility.error(PhoneHmiLogIds.CARPLAY_FAV_WIDGET_ADAPTER_EXCEPTION, exception.getMessage());
            TraceLog.exceptionLog(LOG_MSG_THREAD_EXCEPTION, exception);
            Thread.currentThread().interrupt();
        }
        TraceLog.exitLog();
    }

    /**
     * Listener interface for item click.
     */
    public interface CarPlayFavoriteWidgetAdapterItemClickListener {

        /**
         * @brief Method invoked when an item is clicked.
         * @param position : Item position in list
         */
        default void onCarPlayFavoriteItemClicked(int position){
            //Do Nothing
        }
    }
}
