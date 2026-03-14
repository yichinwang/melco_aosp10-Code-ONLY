/**
 * @file      RecentsListAdapter.java
 * @brief     Fragment class used to show recent list ,SID:Recents_Contact_8.4.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.content.Context;
import android.os.Handler;
import android.provider.CallLog;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IRecentListItemListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Class used to manage recent list.
 */
public class RecentsListAdapter extends RecyclerView.Adapter<RecentsListAdapter
        .RecentListViewHolder> {

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Presenter instance of active call
     */
    private static ICallDetailsPresenter sCallDetailsPresenter;

    /**
     * Presenter instance of active device
     */
    private static IDeviceDetailsPresenter sDeviceDetailsPresenter;

    /**
     * Variable to hold the Context instance.
     */
    private Context mContext;

    /**
     * Instance of IRecentListItemListener.
     */
    private IRecentListItemListener mRecentListItemListener;

    /**
     * Instance of Recents presenter.
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * Variable used for storing recents list count.
     */
    private int mRecentsListCount;

    /**
     * Instance to store the current dial status.
     */
    private boolean mIsDialAvailable = true;

    /**
     * Variable to store device address.
     */
    private String mDeviceId;

    /**
     * Variable to store Market Type.
     */
    private int mMarketType;

    /**
     * Variable to store call Type.
     */
    private int mCallType;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * List to store emergency numbers
     */
    private List<String> mEmergencyNumbers;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to denote scroll event occurs.
     */
    private boolean mScrollStatus = false;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Variable to store country code
     */
    private int mCountryCode;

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
            RecentsListAdapter.this.notifyItemChanged(mPosition);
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
            RecentsListAdapter.this.notifyDataSetChanged();
        }
    }


    /**
     * @brief Constructor class of RecentsListAdapter.
     * @param context : Context of RecentsListFragment class.
     * @param listItemListener : Pass the RecentsData object array into the constructor.
     * @param size : Represents the recents list size.
     */
    public RecentsListAdapter(Context context, IRecentListItemListener listItemListener,
                              int size) {
        TraceLog.entryLog();
        sCallDetailsPresenter = CallDetailsPresenter.getInstance();
        sDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mRecentsPresenter = RecentsPresenter.getInstance(context);
        mRecentsListCount = size;
        mDeviceId = sDeviceDetailsPresenter.getActivePhone();
        mMarketType = mRecentsPresenter.getMarketArea();
        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mRecentList " + mRecentsListCount);
        if (context != null) {
            mContext = context;
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
        }
        mEmergencyNumbers = mRecentsPresenter.getEmergencyNumbers();
        if (listItemListener != null) {
            mRecentListItemListener = listItemListener;
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "RecentsListAdapter:mRecentListItemListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new recent list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : view type of the new list.
     * @return RecentListViewHolder : Returns a new RecentListViewHolder.
     */
    @NonNull
    @Override
    public RecentListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_list,
                parent, false);
        return new RecentListViewHolder(view);
    }


    /**
     * @brief Method to display the data in the recent list item.
     * @param holder : Instance of the RecentListViewHolder for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull RecentsListAdapter.RecentListViewHolder holder,
                                 int position) {

        if (position > PhoneHmiConstants.INVALID_POSITION && mRecentListItemListener != null) {
            RecentData recentData;
            List<ContactNumber> recentContactNum = null;
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants
                        .TAG, "varient  is 8.4");
                if (mCallType == CallLog.Calls.INCOMING_TYPE) {
                    recentData = mRecentListItemListener.getRecentsInComingCallData(
                            position,
                            mDeviceId);
                    TraceLog.log(Log.INFO, PhoneHmiConstants
                            .TAG, "Type " + mCallType);
                    if (recentData != null) {
                        recentContactNum = recentData.getContactNumbers();
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants
                                .TAG, "recentData null");
                    }
                } else if (mCallType == CallLog.Calls.OUTGOING_TYPE) {
                    recentData = mRecentListItemListener.getRecentsOutGoingCallData(position, mDeviceId);
                    TraceLog.log(Log.INFO, PhoneHmiConstants
                            .TAG, "Type " + mCallType);
                    if (recentData != null) {
                        recentContactNum = recentData.getContactNumbers();
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants
                                .TAG, "recentData null");
                    }
                } else if (mCallType == CallLog.Calls.MISSED_TYPE) {
                    recentData = mRecentListItemListener.getRecentsMissedCallData(position, mDeviceId);
                    TraceLog.log(Log.INFO, PhoneHmiConstants
                            .TAG, "Type " + mCallType);
                    if (recentData != null) {
                        recentContactNum = recentData.getContactNumbers();
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants
                                .TAG, "recentData null");
                    }
                } else {
                    recentData = mRecentListItemListener.getRecentsData(position, mDeviceId);
                    TraceLog.log(Log.INFO, PhoneHmiConstants
                            .TAG, "Type " + mCallType);
                    if (recentData != null) {
                        recentContactNum = recentData.getContactNumbers();
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants
                                .TAG, "recentData null");
                    }
                }
            } else {
                recentData = mRecentListItemListener.getRecentsData(position, mDeviceId);
                recentContactNum =
                        mRecentListItemListener.getRecentsData(position,
                                mDeviceId).getContactNumbers();
            }

            if (recentData != null) {
                String contactName = recentData.getRecentContactName();
                String recentContactName;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactName: "
                        + contactName);
                if (recentData.getRecentContactNumber() == null
                        || recentData.getRecentContactNumber().isEmpty()) {
                    recentContactName = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.RecentListScreen.PRIVATE_NUMBER);
                } else if (recentData.getRecentContactNumber()
                        .equals(mEmergencyNumbers.get(PhoneConstants.EMERGENCY_NUMBER_INDEX))) {
                    //CACDF-128203: To show the emergency call correctly in recent call list
                    recentContactName = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.RecentListScreen.EMERGENCY_NUMBER);
                } else if (recentData.getRecentContactNumber()
                        .equals(mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX))) {
                    recentContactName = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.RecentListScreen.TOWING_NUMBER);
                } else if (contactName != null && !contactName.equals(PhoneHmiConstants.STRING_EMPTY)) {
                    recentContactName = PhoneUtilities.getContactNameFromRegion(
                            mMarketType, contactName);
                } else {
                    recentContactName = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                            recentData.getRecentContactNumber());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "recentContactNumber: "
                            + recentContactName);
                }
                String recentContactId = recentData.getRecentContactId();
                String callDate = recentData.getRecentCallDate();
                String callDateTime = recentData.getRecentCallDateTime();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "recentContactId: "
                        + recentContactId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "recentContactName: "
                        + recentContactName);

                int phoneType = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
                if (recentContactNum != null && recentContactNum.size()
                        > PhoneHmiConstants.NO_CONTACTS_COUNT) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants
                            .TAG, "recentContactNum.size() " + recentContactNum.size());
                    String recentContactNumber = recentData.getRecentContactNumber();
                    for (int index = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
                         index < recentContactNum.size(); index++) {
                        if (recentContactNumber.equals(recentContactNum.get(index).getNumber())) {
                            phoneType = recentContactNum.get(index).getType();
                            break;
                        } else {
                            //do nothing
                        }
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid recentContactNum details!");
                    mLogUtility.warn(PhoneHmiLogIds.RECNT_LIST_ADPTR_INVALD_RCNT_CNTCT_NUM_DETAILS);
                }

                String recentCallType = recentData.getRecentCallType();
                String recentContactCount = recentData.getRecentCallLogCount();
                String categoryType = PhoneUtilities.getNumberCategoryType(mContext, phoneType);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "recentCallType: "
                        + recentCallType);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "recentContactCount: "
                        + recentContactCount);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "categoryType: "
                        + categoryType);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " ContactId"
                        + recentData.getContactId());
                if (recentData.getContactId() > PhoneHmiConstants.START_POSITION) {
                    if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                        //As per the Jeep theme 10.1L and 8.4 screens hold seperate icons
                        if (PhoneUtilities.isTenPointOneLVariant(mContext)) {
                            holder.mViewToggleIndicator.setImageDrawable(PhoneUtilities
                                    .getDrawableResource(mContext,
                                            PhoneDrawableConstants.NavigationKey.ICON_DOWN_WHITE_CARET_40));
                        } else {
                            holder.mViewToggleIndicator.setImageDrawable(PhoneUtilities
                                    .getDrawableResource(mContext,
                                            PhoneDrawableConstants.NavigationKey.ICON_ARROW_DOWN_24));
                        }
                    } else {
                        holder.mViewToggleIndicator.setImageDrawable(PhoneUtilities
                                .getDrawableResource(mContext,
                                        PhoneDrawableConstants.NavigationKey.IC_RIGHT_WHITE));
                    }
                    holder.mViewToggleIndicatorLayout.setVisibility(View.VISIBLE);
                } else {
                    holder.mViewToggleIndicatorLayout.setVisibility(View.GONE);
                }
                String formattedCallTime;
                if (recentContactCount != null && !recentContactCount.isEmpty()) {
                    int count = Integer.parseInt(recentContactCount);
                    String groupContactName;
                    String recentCount;
                    if (count > PhoneHmiConstants.DEVICE_INDEX_ONE) {
                        //Change regarding CACAQ-5885.
                        //Change regarding CACDF-138830 ,
                        // Recent contact name and count is separated from single textview.
                        groupContactName = recentContactName;
                        recentCount = PhoneHmiConstants.SINGLE_SPACE
                                + PhoneHmiConstants.OPEN_BRACES
                                + recentContactCount
                                + PhoneHmiConstants.CLOSE_BRACES;
                    } else {
                        groupContactName = recentContactName;
                        recentCount = PhoneHmiConstants.STRING_EMPTY;
                    }
                    holder.mTextViewRecentContactName.setText(PhoneUtilities.unicodeWrap(groupContactName));
                    holder.mTextViewRecentContactName.setSingleLine(true);
                    holder.mTextViewRecentContactName.setEllipsize(TextUtils.TruncateAt.END);
                    holder.mTextViewRecentCount.setText(recentCount);

                    int callType = Integer.parseInt(recentCallType);
                    setRecentCallType(callType, holder.mImageViewCallType);
                    formattedCallTime = PhoneUtilities.getFormattedCallTime(mContext,
                            callDateTime, callDate);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "formattedCallTime: "
                            + formattedCallTime);

                    String recentSecondLineDetails;
                    if (callType == CallLog.Calls.MISSED_TYPE) {
                        if (categoryType != null) {
                            //If call type is missed, the text Missed call should display with category
                            // type and time.
                            recentSecondLineDetails = String.format(PhoneUtilities.getResourceString(mContext,
                                    PhoneStringConstants.RecentScreen.RECENT_CALL_TYPE_MISSED),
                                    String.valueOf(categoryType), formattedCallTime);
                        } else {
                            recentSecondLineDetails = String.format(PhoneUtilities.getResourceString(mContext,
                                    PhoneStringConstants.RecentScreen.RECENT_CALL_TYPE_MISSED_ELSE),
                                    formattedCallTime);
                        }
                        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            holder.mTextViewRecentDetails.setTextColor(PhoneUtilities.getResourceColor(mContext,
                                    hmi.common.resources.R.color.color_master_important_red));
                        } else {
                            holder.mTextViewRecentDetails.setTextColor(PhoneUtilities.getResourceColor(mContext,
                                    hmi.common.resources.R.color.color_master_important_red));
                        }
                    } else {
                        if (categoryType != null) {
                            recentSecondLineDetails = categoryType + PhoneHmiConstants.COMMA
                                    + PhoneHmiConstants.SINGLE_SPACE + formattedCallTime;
                        } else {
                            recentSecondLineDetails = formattedCallTime;
                        }
                        holder.mTextViewRecentDetails.setTextColor(PhoneUtilities.getResourceColor(mContext,
                                hmi.common.resources.R.color.color_list_item_fg_text_color_1));
                    }
                    holder.mTextViewRecentDetails.setText(recentSecondLineDetails);

                    decideCallFeature(holder, recentData);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "recentData is null! ");
            }

            // Checking selected item for highlighting
            holder.updateTuneKnob(position, mSelectedItemPosition, mScrollStatus);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mRecentListItemListener is null! ");
        }
    }

    /**
     * @brief Get the id for the recent contact at the given position.
     * @param position : The position of the recent contact.
     * @return long : Current id of recent contact.
     */
    @Override
    public long getItemId(int position) {
        return position;
    }


    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        NotifyDataSetRunnable updateListThread = new NotifyDataSetRunnable();
        mDataHandler.post(updateListThread);
    }


    /**
     * @brief Method used to get the total count of recents.
     * @return int : Total recent list count.
     */
    @Override
    public int getItemCount() {
        return mRecentsListCount;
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
     * @param holder : Instance of the ContactNumberViewHolder for the corresponding list item.
     */
    private void decideCallFeature(@NonNull RecentsListAdapter.RecentListViewHolder holder, RecentData recentData) {
        TraceLog.entryLog();
        mIsDialAvailable = sCallDetailsPresenter.isDialFeatureEnable();
        Float alphaValue;
        boolean activeStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsDialAvailable : "
                + mIsDialAvailable);

        if (!mIsDialAvailable) {
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_dnd_mode_disable_alpha_value);
            activeStatus = false;
            if (recentData != null) {
                recentData.setItemEnabled(recentData.getContactId() > PhoneHmiConstants.DEFAULT_INDEX_ZERO);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.RLA_DCF_RCNT_DATA_NULL);
            }
        } else {
            alphaValue = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_dnd_mode_enable_alpha_value);
            activeStatus = true;
            recentData.setItemEnabled(true);
        }

        holder.mTextViewRecentContactName.setAlpha(alphaValue);
        holder.mRelativeLayout.setClickable(activeStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Set call type image based on call type of particular recent item
     * @param callType :  Type of the call such as incoming..etc
     * @param imageView : Image view where call Type will be set
     */
    private void setRecentCallType(int callType, ImageView imageView) {
        TraceLog.entryLog();
        switch (callType) {
            case CallLog.Calls.INCOMING_TYPE:
                imageView.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_CALL_RECEIVED_GREEN));
                break;

            case CallLog.Calls.OUTGOING_TYPE:
                imageView.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_CALL_OUTGOING_YELLOW));
                break;

            case CallLog.Calls.MISSED_TYPE:
                imageView.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_CALL_MISSED_RED));
                break;

            default:
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid call type!");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for setting the recents count.
     * @param recentsListCount : Represents the recents count.
     * @param deviceId : Represents the device id.
     */
    public void setRecentsCount(int recentsListCount, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "count: " + recentsListCount);
        mRecentsListCount = recentsListCount;
        mDeviceId = deviceId;
        TraceLog.exitLog();
    }

    /**
     * @brief Event handler for tab / click on recent contact name or number in the list.
     * @param position : The position of the current contact.
     */
    public void onContactNameClick(int position) {
        TraceLog.entryLog();
        if (sCallDetailsPresenter != null && sDeviceDetailsPresenter != null
                && mRecentsListCount != PhoneHmiConstants.NO_CONTACTS_COUNT
                && mRecentListItemListener != null) {

            mDeviceId = sDeviceDetailsPresenter.getActivePhone();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceId = " + mDeviceId);
            mLogUtility.info(PhoneHmiLogIds.PHONE_RLA_ON_CONTACT_CLICK_DEVICE_ID, mDeviceId);
            List<DeviceData> deviceList = sDeviceDetailsPresenter.getConnectedDevices(
                    PhoneHmiConstants.KEY_HFP_PROFILE);
            RecentData recentData;
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                if (mCallType == CallLog.Calls.INCOMING_TYPE) {
                    recentData = mRecentListItemListener.getRecentsInComingCallData(position, mDeviceId);
                } else if (mCallType == CallLog.Calls.OUTGOING_TYPE) {
                    recentData = mRecentListItemListener.getRecentsOutGoingCallData(position, mDeviceId);
                } else if (mCallType == CallLog.Calls.MISSED_TYPE) {
                    recentData = mRecentListItemListener.getRecentsMissedCallData(position, mDeviceId);
                } else {
                    recentData = mRecentListItemListener.getRecentsData(position, mDeviceId);
                }
            } else {
                recentData = mRecentListItemListener.getRecentsData(position, mDeviceId);
            }
            if (recentData != null) {
                if (recentData.getRecentContactNumber() != null
                        && !(recentData.getRecentContactNumber().isEmpty())) {
                    String dialNumber = recentData.getRecentContactNumber();
                    dialNumber = dialNumber.replaceAll(PhoneHmiConstants.SINGLE_HYPHEN,
                            PhoneHmiConstants.EMPTY_CONTACT_NAME);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "RecentContactName click: Number to dial" + dialNumber);
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_RLA_ON_CONTACT_CLICK_NUMBER_TO_DIAL,
                            dialNumber, Log.INFO);
                    if (!deviceList.isEmpty()
                            && deviceList.size() != PhoneHmiConstants.NO_DEVICES) {
                        processDial(dialNumber);

                    }
                }
            }
        }
        TraceLog.exitLog();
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
                .PHONE_RECENT_LIST_ADAPTER_UPDATE_SELECTED_LIST_ITEM_POSITION, mSelectedItemPosition);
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
        TraceLog.exitLog();
    }

    /*Method commented because its never used*/
    /**
     * @brief Method for updating the highlight of list item.
     * @param view : selected item view.
     */
    /*public void updateHighlight(View view) {
        TraceLog.entryLog();
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
        if (view != null) {
            view.setBackgroundColor(ResourceManager.getColor(mContext,
                    ColorConst.COLOR_BACKGROUND_PRIMARY));
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Item view is null");
        }
        TraceLog.exitLog();
    }*/

    /**
     * @brief  Method invoked on item clicked.
     * @param  position : selected list position.
     */
    public void onRecentContactClicked(int position) {
        RecentData recentData = mRecentListItemListener.getRecentsData(position,
                mDeviceId);
        if (recentData.getContactId() > PhoneHmiConstants.START_POSITION) {
            mRecentListItemListener.onRecentItemClicked(position, mDeviceId);
        } else {
            onContactNameClick(position);
        }
    }

    /**
     * @breif This method is to update emergency numbers when list is changed.
     * @param emergencyNumbers : represents changed emergency numbers.
     */
    public void updateEmergencyNumbers(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (emergencyNumbers != null) {
            mEmergencyNumbers = new ArrayList<>(emergencyNumbers);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to process dial.
     * @param dialNumber : dial number.
     */
    private void processDial(String dialNumber) {
        TraceLog.entryLog();
        if (sCallDetailsPresenter != null) {
            sCallDetailsPresenter.processDial(mContext, mDeviceId, dialNumber);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "sCallDetailsPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear the list item cursor ring.
     */
    public void invalidateItemView() {
        mScrollStatus = false;
        mLogUtility.info(PhoneHmiLogIds.INVALIDATE_RECENTS_LIST_INDEX, mSelectedItemPosition);
        notifyItemChanged(mSelectedItemPosition);
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
    }

    /**
     * @brief This is the view holder class for recent list.
     */
    public class RecentListViewHolder extends CommonRecyclerViewHolder implements
            View.OnClickListener, View.OnTouchListener {

        /**
         * Ui components
         */
        TextView mTextViewRecentContactName;
        TextView mTextViewRecentCount;
        ImageView mImageViewCallType;
        ImageView mViewToggleIndicator;
        RelativeLayout mViewToggleIndicatorLayout;


        /**
         * TextView for displaying recent second line display.
         */
        TextView mTextViewRecentDetails;

        /**
         * Relative layout for recent list item display.
         */
        RelativeLayout mRelativeLayout;

        /**
         * Relative layout for recent list items.
         */
        RelativeLayout mRecentListItemsLayout;

        /**
         * @brief Constructor class of RecentListViewHolder.
         * @param itemView : instance of View.
         */
        public RecentListViewHolder(View itemView) {
            super(itemView);
            if (itemView != null) {
                mTextViewRecentContactName = itemView
                        .findViewById(R.id.text_view_recent_data);
                mTextViewRecentCount = itemView
                        .findViewById(R.id.text_view_recent_data_count);
                mImageViewCallType = itemView.findViewById(R.id.image_view_callType);
                mImageViewCallType.setContentDescription(PhoneHmiConstants.RecentScreen.CALL_TYPE_DESCRIPTION);
                mViewToggleIndicator
                        = itemView.findViewById(R.id.image_view_drop_down_arrow);
                mViewToggleIndicatorLayout
                        = itemView.findViewById(R.id.image_view_drop_down_arrow_layout);
                mViewToggleIndicator.setContentDescription(PhoneHmiConstants.RecentScreen.ARROW_MARK_DESCRIPTION);
                mTextViewRecentDetails = itemView.findViewById(R.id.text_view_recent_details);
                mRelativeLayout = itemView.findViewById(R.id.relative_layout_recent_data);
                mRecentListItemsLayout = itemView.findViewById(R.id.relative_layout_item_recent_list);
                // code smell fix to make the use of "this" doesn't expose partially-constructed instances.
                setClickListeners();
            }
        }

        /**
         * @brief Method to set click listeners
         */
        private void setClickListeners() {
            TraceLog.entryLog();
            if (mRelativeLayout != null) {
                mRelativeLayout.setOnTouchListener(this);
                mRelativeLayout.setOnClickListener(this);
                setRootView(mRelativeLayout);
                setCommonSelector();
            }
            mViewToggleIndicatorLayout.setOnClickListener(this);
            mViewToggleIndicatorLayout.setOnTouchListener(this);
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
            int id = view.getId();
            if (id == R.id.relative_layout_recent_data) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Contact name : groupPosition" + position);
                mLogUtility.info(PhoneHmiLogIds.PHONE_RLA_ON_CLICK_GROUP_POSITION, position);
                onContactNameClick(position);

            } else if (id == R.id.image_view_drop_down_arrow_layout) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Arrow click: groupPosition"
                        + position);
                mRecentListItemListener.onRecentItemClicked(position, mDeviceId);
                TraceLog.log("method clicked" + mRecentListItemListener.getRecentsData(position,
                        mDeviceId).getRecentContactName());

            } else {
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
            if (mIsDialAvailable) {
                setCommonSelector();
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    invalidateListScrollHighlight();
                }
                mScrollStatus = false;
                TraceLog.entryLog();
            } else {
                removeSelector();
                mLogUtility.warn(PhoneHmiLogIds.RLA_OT_MIS_DIAL_AVLBL_FALSE);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mIsDialAvailable false");
            }
            return false;
        }

        /**
         * @brief Method used to invalidate the list scroll highlight.
         */
        private void invalidateListScrollHighlight() {
            TraceLog.entryLog();
            NotifyRunnable invalidateListScrollHighlightThread
                    = new NotifyRunnable(mSelectedItemPosition);
            mHandler.post(invalidateListScrollHighlightThread);
            if (mRecentListItemListener != null) {
                mRecentListItemListener.onTouch(PhoneHmiConstants.INVALID_POSITION);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.RLA_ILSH_MRCNT_LIST_ITEM_LSTNR_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mRecentListItemListener is null");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Set the id for the recent contact  of all type.
     * @param type : The type of the recent contact.
     */
    public void setCallType(int type) {
        TraceLog.entryLog();
        mCallType = type;
        notifyDatachanges();
        TraceLog.exitLog();
    }
}
