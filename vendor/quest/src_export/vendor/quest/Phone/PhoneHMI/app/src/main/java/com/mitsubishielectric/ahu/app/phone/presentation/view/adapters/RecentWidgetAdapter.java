/**
 * @file      RecentWidgetAdapter.java
 * @brief     Adapter class for Recent List in phone widget
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.content.Context;
import android.provider.CallLog;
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IRecentListItemListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;


/**
 * Adapter class for Recent List in phone widget.
 */
public class RecentWidgetAdapter extends RecyclerView.Adapter<RecentWidgetAdapter
        .RecentWidgetViewHolder> {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Presenter instance of active call
     */
    private static ICallDetailsPresenter sCallDetailsPresenter;

    /**
     * Presenter instance of active device
     */
    private static IDeviceDetailsPresenter sDeviceDetailsPresenter;

    /**
     * variable to store trace log message
     */
    private static final String LOG_MSG_EXCEPTION = "Exception occurred!!";

    /**
     * Instance of IRecentListItemListener.
     */
    private IRecentListItemListener mRecentListItemListener;

    /**
     * Variable to store device address.
     */
    private String mDeviceId;

    /**
     * Variable to hold the Context instance.
     */
    private Context mContext;

    /**
     * Variable used for storing recent list count.
     */
    private int mRecentsListCount;

    /**
     * Variable to store Market Type.
     */
    private int mMarketType;

    /**
     * Instance of Recents presenter.
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * Instance of RecentWidgetAdapterItemClickListener.
     */
    private RecentWidgetAdapterItemClickListener mItemClickListener;

    /**
     * Instance to store the current dial status.
     */
    private boolean mIsDialAvailable = true;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote layout resource id.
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
     * Variable to store recent contact number
     */
    private String mRecentContactName = PhoneHmiConstants.EMPTY_CONTACT_NAME;

    /**
     * List to store emergency numbers
     */
    private List<String> mEmergencyNumbers;

    /**
     * @brief Constructor for the adapter .
     * @param recentListItemListener : Recent item listener object.
     * @param context : Context instance
     * @param recentListCount : recent list count
     */

    public RecentWidgetAdapter(Context context, IRecentListItemListener recentListItemListener,
                               int recentListCount, RecentWidgetAdapterItemClickListener itemClickListener,
                               int resourceId) {
        TraceLog.entryLog();
        mRecentsPresenter = RecentsPresenter.getInstance(mContext);
        mRecentListItemListener = recentListItemListener;
        sCallDetailsPresenter = CallDetailsPresenter.getInstance();
        sDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mContext = context;
        mRecentsListCount = recentListCount;
        mDeviceId = DeviceDetailsPresenter.getInstance().getActivePhone();
        mItemClickListener = itemClickListener;
        mMarketType = mRecentsPresenter.getMarketArea();
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        mLayoutResourceId = resourceId;
        mEmergencyNumbers = mRecentsPresenter.getEmergencyNumbers();
        TraceLog.exitLog();
    }

    /**
     * Method to reset Recent list item action listenere
     */
    public void resetRecentListItemListener() {
        mRecentListItemListener = null;
    }

    /**
     *  Method to reset Item click listener
     */
    public void resetItemClickListener() {
        mItemClickListener = null;
    }

    /**
     * @brief Method to set layout height
     * @param height layout id
     */
    public void setHeight(int height) {
        TraceLog.entryLog();
        mLayoutHeight = height;
    }

    /**
     * @brief Method to create the view holder for the list.
     * @param parent : View group instance of list.
     * @param viewType : View type to create
     * @return  RecentWidgetViewHolder : View holder object.
     */
    @NonNull
    @Override
    public RecentWidgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View recentWidgetView = LayoutInflater.from(parent.getContext())
                .inflate(mLayoutResourceId, null);
        return new RecentWidgetViewHolder(recentWidgetView);
    }

    /**
     * @brief Method to bind the views with values.
     * @param holder : View holder instance.
     * @param position : list position.
     */
    @Override
    public void onBindViewHolder(@NonNull RecentWidgetViewHolder holder, int position) {

        if (position > PhoneHmiConstants.INVALID_POSITION && mRecentListItemListener != null) {
            RecentData recentData = mRecentListItemListener.getRecentsData(position,
                    mDeviceId);
            if (recentData != null) {

                String contactName = recentData.getRecentContactName();
                if (recentData.getRecentContactNumber() == null
                        || recentData.getRecentContactNumber().isEmpty()) {
                    mRecentContactName = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.PRIVATE_NUMBER);
                } else if (recentData.getRecentContactNumber()
                        .equals(mEmergencyNumbers.get(PhoneConstants.EMERGENCY_NUMBER_INDEX))) {
                    mRecentContactName = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.RecentListScreen.EMERGENCY_NUMBER);
                } else if (recentData.getRecentContactNumber()
                        .equals(mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX))) {
                    mRecentContactName = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.RecentListScreen.TOWING_NUMBER);
                } else if (contactName != null && !contactName.equals(PhoneHmiConstants.STRING_EMPTY)) {
                    if (Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, contactName)) {
                        runNumberFormattingOnThread(contactName);
                    } else {
                        mRecentContactName = PhoneUtilities.getContactNameFromRegion(mMarketType, contactName);
                    }
                } else {
                    //Running in seperate thread to handle strictmode exception as part of CACDF-61953
                    runNumberFormattingOnThread(recentData.getRecentContactNumber());
                }
                String callDate = recentData.getRecentCallDate();
                String callDateTime = recentData.getRecentCallDateTime();
                List<ContactNumber> recentContactNum = recentData.getContactNumbers();

                int phoneType = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
                if (recentContactNum != null && recentContactNum.size() > PhoneHmiConstants.NO_CONTACTS_COUNT) {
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
                    sLogUtility.warn(PhoneHmiLogIds.RECENT_WIDGET_ADAPTER_INVALID_RECENT_CONTACT_NUM_DETAILS);
                }

                String recentCallType = recentData.getRecentCallType();
                String recentContactCount = recentData.getRecentCallLogCount();
                String categoryType = PhoneUtilities.getNumberCategoryType(mContext, phoneType);
                String formattedCallTime;
                if (recentContactCount != null && !recentContactCount.isEmpty()) {
                    int count = Integer.parseInt(recentContactCount);
                    String groupContactName;
                    if (count > PhoneHmiConstants.DEVICE_INDEX_ONE) {
                        groupContactName = String.format(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.RecentScreen.RECENT_GROUP_CONTACT_NAME),
                                recentContactCount, mRecentContactName);
                    } else {
                        groupContactName = mRecentContactName;
                    }
                    holder.mTextViewRecentName.setText(PhoneUtilities.unicodeWrap(groupContactName));
                    holder.mTextViewRecentName.setSingleLine(true);
                    holder.mTextViewRecentName.setEllipsize(TextUtils.TruncateAt.END);
                    int callType = PhoneHmiConstants.DEFAULT_INDEX_ONE;
                    if (recentCallType != null) {
                        callType = Integer.parseInt(recentCallType);
                    }
                    setRecentCallType(callType, holder.mImageViewRecentType);
                    formattedCallTime = PhoneUtilities.getFormattedCallTime(mContext,
                            callDateTime, callDate);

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
                    } else {
                        if (categoryType != null) {
                            recentSecondLineDetails = String.format(PhoneUtilities.getResourceString(mContext,
                                    PhoneStringConstants.RecentScreen.RECENT_CALL_SECOND_LINE_DETAILS),
                                    String.valueOf(categoryType), formattedCallTime);
                        } else {
                            recentSecondLineDetails = formattedCallTime;
                        }
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "recentSecondLineDetails " + recentSecondLineDetails);

                    holder.mTextViewRecentDetails.setText(recentSecondLineDetails);
                    //CACDF-91353 - disable list item if multicall or confcall presetns
                    decideCallFeature(holder);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "recentData is null! ");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mRecentListItemListener is null! ");
        }
    }

    /**
     * @brief Method used to decide whether the call feature enable or disable.
     * @param holder : Instance of the ContactNumberViewHolder for the corresponding list item
     */
    private void decideCallFeature(@NonNull RecentWidgetViewHolder holder) {
        TraceLog.entryLog();
        mIsDialAvailable = sCallDetailsPresenter.isDialFeatureEnable();
        Float alphaValue;
        boolean activeStatus;
        sLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ADAPTER_DIAL_AVAILABLE, mIsDialAvailable);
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeStatus : "
                + activeStatus);
        holder.mTextViewRecentName.setAlpha(alphaValue);
        holder.mTextViewRecentDetails.setAlpha(alphaValue);
        holder.mImageViewRecentType.setAlpha(alphaValue);
        sLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_IS_CALL_ON_ACTIVE_PHONE, isCallOnActivePhone());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCallOnActivePhone : "
                + isCallOnActivePhone());
        if (isCallOnActivePhone()) {
            holder.mRelativeLayoutParent.setClickable(activeStatus);
        } else if (sCallDetailsPresenter.isIncomingCallAvailableOnAnyPhone()) {
            holder.mRelativeLayoutParent.setClickable(false);
        } else {
            holder.mRelativeLayoutParent.setClickable(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used get dial feature status .
     * @return boolean : returns true if dial feature is enabled
     */
    public boolean getAdapterDialStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " getAdapterDialStatus mIsDialAvailable : "
                + mIsDialAvailable);
        sLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ADAPTER_DIAL_STATUS, mIsDialAvailable);
        TraceLog.exitLog();
        return mIsDialAvailable;
    }

    /**
     * @brief Method used get dial status .
     * @return boolean : returns dial status
     */
    public boolean getDialStatus() {
        TraceLog.entryLog();
        //The isDialFeatureEnable() returns the current dial enable status at a particular moment.
        boolean isDialFeatureEnable = sCallDetailsPresenter.isDialFeatureEnable();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getDialStatus isDialFeatureEnable : "
                + isDialFeatureEnable);
        sLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ADAPTER_IS_DIAL_FEATURE_ENABLE_STATUS,
                isDialFeatureEnable);
        TraceLog.exitLog();
        return isDialFeatureEnable;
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
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mCallDetailsPresenter is null:" + (sCallDetailsPresenter == null)
                            + ", mDeviceDetailsPresenter:" + (sDeviceDetailsPresenter == null));
            sLogUtility.warn(PhoneHmiLogIds
                    .PHONE_RECENT_WIDGET_ADAPTER_IS_CALL_AVAILABLE_DEV_DET_PRESENTER_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_ADAPTER_IS_CALL_AVAILABLE_STATUS, isCallAvailable);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCallAvailable : " + isCallAvailable);
        TraceLog.exitLog();
        return isCallAvailable;
    }

    /**
     * @brief Method to get the item count.
     * @return  int : Item count.
     */
    @Override
    public int getItemCount() {
        return mRecentsListCount;
    }

    /**
     * @brief Run AsYouType formatting in background thread.
     * @param recentNumber : Favourite contact number.
     */
    private void runNumberFormattingOnThread(String recentNumber) {
        TraceLog.entryLog();
        Thread numberFormatThread =  new Thread(() -> {
            mRecentContactName = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                    recentNumber);
        });
        numberFormatThread.start();
        try {
            numberFormatThread.join();
        } catch (InterruptedException exception) {
            sLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_ADAPTER_EXCEPTION,
                    "RecentWidgetAdapter onBindViewHolder Exception " + exception);
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            Thread.currentThread().interrupt();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set recent list count
     * @param recentsListCount : Recent list count
     */
    public void setRecentsListCount(int recentsListCount) {
        TraceLog.entryLog();
        mDeviceId = DeviceDetailsPresenter.getInstance().getActivePhone();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is :"
                + mScreenSize);
        sLogUtility.info(PhoneHmiLogIds.PHONE_SCREENSIZE_RECENT_WIDGET, mScreenSize);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (PhoneUtilities.isTenPointOneLVariant(mContext)
                    && (mLayoutHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                    && mLayoutHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {

                mRecentsListCount = recentsListCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                        ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                        : recentsListCount;
            } else {
                mRecentsListCount = recentsListCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_WL
                        ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_WL
                        : recentsListCount;
            }
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mRecentsListCount = recentsListCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_BEV
                    ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_BEV
                    : recentsListCount;
        } else {
            mRecentsListCount = recentsListCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                    ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                    : recentsListCount;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RecentListCount:" + mRecentsListCount);
        sLogUtility.info(PhoneHmiLogIds.PHONE_RECENT_WIDGET_LIST_ADAPTER_SET_RECENT_LIST_COUNT, mRecentsListCount);
        TraceLog.exitLog();
    }

    /**
     * @brief Set call type image based on call type of particular recent item
     * @param callType : Type of the call such as incoming..etc
     * @param imageView : Image view where call Type will be set
     */
    private void setRecentCallType(int callType, ImageView imageView) {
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
    }

    /**
     * View holder class for Recent list in the phone widget.
     */
    public class RecentWidgetViewHolder extends CommonRecyclerViewHolder implements View.OnClickListener {

        /**
         * Ui components
         */
        private TextView mTextViewRecentName;
        private TextView mTextViewRecentDetails;
        private ImageView mImageViewRecentType;
        private RelativeLayout mRelativeLayoutParent;

        /**
         * Constructor for the view holder
         * @param itemView : view element of list.
         */
        public RecentWidgetViewHolder(View itemView) {
            super(itemView);
            TraceLog.entryLog();
            mRelativeLayoutParent = itemView
                    .findViewById(R.id.relative_layout_widget_favorite_contact_list_item_parent);
            mTextViewRecentDetails = itemView.findViewById(R.id.text_view_widget_recent_call_details);
            mTextViewRecentName = itemView.findViewById(R.id.text_view_widget_recent_contact_name);
            mImageViewRecentType  = itemView.findViewById(R.id.image_view_widget_callType);
            // code smell fix to make the use of "this" doesn't expose partially-constructed instances.
            setClickListeners();
            TraceLog.exitLog();

        }

        /**
         * @brief Method to set click listeners
         */
        private void setClickListeners() {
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
            if (view.getId() == R.id.relative_layout_widget_favorite_contact_list_item_parent
                    && mItemClickListener != null) {
                mItemClickListener.onRecentWidgetItemClicked(getAdapterPosition());
            }
            TraceLog.entryLog();
        }
    }


    /**
     * Listener interface for item click.
     */
    public interface RecentWidgetAdapterItemClickListener {

        /**
         * @brief Method invoked when an item is clicked.
         * @param position : Item position in list
         */
        void onRecentWidgetItemClicked(int position);
    }

    /**
     * @breif This method is to set emergency numbers when list is changed.
     * @param emergencyNumbers : represents changed emergency numbers.
     */
    public void setEmergencyNumbers(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (emergencyNumbers != null) {
            mEmergencyNumbers = new ArrayList<>(emergencyNumbers);
            sLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_ADAPTER_SET_EMERGENCY_NUMBER_CHANGED_ENTRY,
                    emergencyNumbers.toString());
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .RECENT_WIDGET_ADAPTER_EMERGENCY_NUMBER_IS_NULL);
        }
        TraceLog.exitLog();
    }
}
