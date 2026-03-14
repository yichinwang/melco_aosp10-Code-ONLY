/**
 * @file      CarPlayRecentWidgetAdapter.java
 * @brief     Adapter class for CarPlay Recent List in phone widget
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Christin Chacko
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;


/**
 * Adapter class for Recent List in phone widget.
 */
public class CarPlayRecentWidgetAdapter extends RecyclerView.Adapter<CarPlayRecentWidgetAdapter
        .CarPlayRecentWidgetViewHolder> {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * variable to store trace log message
     */
    private static final String LOG_MSG_THREAD_EXCEPTION = "CP Thread Exception";

    /**
     * Variable to hold the Context instance.
     */
    private Context mContext;

    /**
     * Variable used for storing recent list count.
     */
    private int mRecentsListCount;

    /**
     * List of Favorite contacts
     */
    private List<RecentData> mRecentDataList;

    /**
     * Variable to store Market Type.
     */
    private int mMarketType;

    /**
     * Instance of CarPlayRecentWidgetAdapterItemClickListener.
     */
    private CarPlayRecentWidgetAdapterItemClickListener mItemClickListener;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote layout resource id.
     */
    private int mLayoutResourceId;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * Integer value to denote layout height.
     */
    private int mLayoutHeight;

    /**
     * Variable to store recent contact number
     */
    private String mRecentContactName = PhoneHmiConstants.EMPTY_CONTACT_NAME;

    /**
     * @brief Constructor for the adapter .
     * @param recentDataList : Recent item listener object.
     * @param context : Context instance
     * @param recentListCount : recent list count
     * @param itemClickListener : Item Click listener
     * @param resourceId : Xml resource id
     */

    public CarPlayRecentWidgetAdapter(Context context, List<RecentData> recentDataList,
                                      int recentListCount,
                                      CarPlayRecentWidgetAdapterItemClickListener itemClickListener,
                                      int resourceId) {
        TraceLog.entryLog();
        this.mRecentDataList = new ArrayList<>(recentDataList);
        mContext = context;
        mRecentsListCount = recentListCount;
        mItemClickListener = itemClickListener;
        mMarketType = RecentsPresenter.getInstance(context).getMarketArea();
        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        mLayoutResourceId = resourceId;
        sLogUtility.info(PhoneHmiLogIds.CRWA_RECENT_LIST, mRecentDataList.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset Item click listener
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
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create the view holder for the list.
     * @param parent : View group instance of list.
     * @param viewType : View type to create
     * @return  RecentWidgetViewHolder : View holder object.
     */
    @NonNull
    @Override
    public CarPlayRecentWidgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View recentWidgetView = LayoutInflater.from(parent.getContext())
                .inflate(mLayoutResourceId, null);
        TraceLog.exitLog();
        return new CarPlayRecentWidgetViewHolder(recentWidgetView);
    }

    /**
     * @brief Method to bind the views with values.
     * @param holder : View holder instance.
     * @param position : list position.
     */
    @Override
    public void onBindViewHolder(@NonNull CarPlayRecentWidgetViewHolder holder, int position) {
        TraceLog.entryLog();
        if (position > PhoneHmiConstants.INVALID_POSITION && mRecentDataList != null) {
            sLogUtility.info(PhoneHmiLogIds.CRWA_VIEW_HOLDER_FAV_LIST,
                    mRecentDataList.toString());
            if (mRecentDataList.size() > position && mRecentDataList.get(position) != null) {
                RecentData recentData = mRecentDataList.get(position);
                String contactName = recentData.getRecentContactName();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactName: "
                        + contactName);
                if (recentData.getRecentContactNumber() == null
                        || recentData.getRecentContactNumber().isEmpty()) {
                    mRecentContactName = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.PRIVATE_NUMBER);
                } else if (contactName != null && !contactName.equals(PhoneHmiConstants.STRING_EMPTY)) {
                    if (Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, contactName)) {
                        runNumberFormattingOnThread(contactName);
                    } else {
                        mRecentContactName = PhoneUtilities.getContactNameFromRegion(mMarketType, contactName);
                    }
                } else {
                    //Running in seperate thread to handle strictmode exception as part of CACDF-87925
                    runNumberFormattingOnThread(recentData.getRecentContactNumber());
                }
                String date = PhoneHmiConstants.EMPTY_LIST_ITEM_NAME;
                String dateTime = PhoneHmiConstants.EMPTY_LIST_ITEM_NAME;
                String callDate = recentData.getRecentCallDate();
                if (callDate != null && !callDate.isEmpty()) {
                    String[] dateTimeSplit = callDate.split(PhoneHmiConstants.SINGLE_SPACE);
                    String timeValue = dateTimeSplit[PhoneHmiConstants.DEFAULT_INDEX_ZERO];
                    String dateValue = dateTimeSplit[PhoneHmiConstants.DEFAULT_INDEX_ONE];
                    String[] dateSplit = dateValue.split(PhoneHmiConstants.SLASH_SYMBOL);
                    date = dateSplit[PhoneHmiConstants.DEFAULT_INDEX_ZERO]
                            + PhoneHmiConstants.SINGLE_HYPHEN
                            + dateSplit[PhoneHmiConstants.DEFAULT_INDEX_ONE]
                            + PhoneHmiConstants.SINGLE_HYPHEN
                            + dateSplit[PhoneHmiConstants.DEFAULT_INDEX_TWO];
                    dateTime = date + PhoneHmiConstants.SINGLE_SPACE + timeValue;
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDate is null ");
                }
                List<ContactNumber> recentContactNum =
                        recentData.getContactNumbers();

                int phoneType = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
                if (recentContactNum != null && recentContactNum.size()
                        > PhoneHmiConstants.NO_CONTACTS_COUNT) {
                    String recentContactNumber = recentData.getRecentContactNumber();
                    for (int index = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
                         index < recentContactNum.size(); index++) {
                        if (recentContactNumber.equals(recentContactNum.get(index).getNumber())) {
                            phoneType = recentContactNum.get(index).getType();
                            break;
                        }
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid recentContactNum details!");
                    sLogUtility.warn(
                            PhoneHmiLogIds.CARPLAY_RECNT_WDGT_ADPTR_ON_BINDVIEWHLDR_INVALID_RCNT_CNTCT_NUM_DTLS);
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
                    sLogUtility.info(PhoneHmiLogIds.CRWA_VIEW_HOLDER_GROUP_NAME,
                            groupContactName);
                    holder.mTextViewRecentName.setText(PhoneUtilities.unicodeWrap(groupContactName));
                    holder.mTextViewRecentName.setSingleLine(true);
                    holder.mTextViewRecentName.setEllipsize(TextUtils.TruncateAt.END);
                    int callType = PhoneHmiConstants.DEFAULT_INDEX_ONE;
                    if (recentCallType != null) {
                        callType = Integer.parseInt(recentCallType);
                    }
                    setRecentCallType(callType, holder.mImageViewRecentType);
                    formattedCallTime = PhoneUtilities.getFormattedCallTime(mContext,
                            dateTime, date);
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
                    sLogUtility.info(PhoneHmiLogIds.CRWA_VIEW_HOLDER_SECOND_LINE_DETAILS,
                            recentSecondLineDetails);
                    holder.mTextViewRecentDetails.setText(recentSecondLineDetails);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneHmiConstants.INVALID_POSITION");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mRecentListItemListener is null! ");
        }
        TraceLog.exitLog();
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
     * @brief Method to update recent list.
     * @param recentData recent data
     */
    public void updateRecentList(List<RecentData> recentData) {
        TraceLog.entryLog();
        mRecentDataList.clear();
        mRecentDataList.addAll(recentData);
        notifyDataSetChanged();
        sLogUtility.info(PhoneHmiLogIds.CRWA_UPDATE_RECENT_LIST, mRecentDataList.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set recent list count
     * @param recentsListCount : Recent list count
     */
    public void setRecentsListCount(int recentsListCount) {
        TraceLog.entryLog();
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (PhoneUtilities.isTenPointOneLVariant(mContext)
                    && (mLayoutHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                    && mLayoutHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
                mRecentsListCount = Math.min(recentsListCount, PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT);
            } else {
                mRecentsListCount = Math.min(recentsListCount, PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_WL);
            }
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mRecentsListCount = Math.min(recentsListCount, PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_BEV);
        } else {
            mRecentsListCount = Math.min(recentsListCount, PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT);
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
     * View holder class for Recent list in the phone widget.
     */
    public class CarPlayRecentWidgetViewHolder extends CommonRecyclerViewHolder implements View.OnClickListener {

        /**
         * Ui components
         */
        private TextView mTextViewRecentName;
        private TextView mTextViewRecentDetails;
        private ImageView mImageViewRecentType;
        private RelativeLayout  mRelativeLayoutParent;

        /**
         * Constructor for the view holder
         * @param itemView : view element of list.
         */
        public CarPlayRecentWidgetViewHolder(View itemView) {
            super(itemView);
            TraceLog.entryLog();
            mRelativeLayoutParent = itemView
                    .findViewById(R.id.relative_layout_widget_favorite_contact_list_item_parent);
            mTextViewRecentDetails = itemView.findViewById(R.id.text_view_widget_recent_call_details);
            mTextViewRecentName = itemView.findViewById(R.id.text_view_widget_recent_contact_name);
            mImageViewRecentType  = itemView.findViewById(R.id.image_view_widget_callType);
            //code smell fix
            setListener();
            TraceLog.exitLog();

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
                mItemClickListener.onCarPlayRecentWidgetItemClicked(getAdapterPosition());
            }
            TraceLog.entryLog();


        }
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
            sLogUtility.error(PhoneHmiLogIds.CARPLAY_RECENT_WIDGET_ADAPTER_EXCEPTION, exception.getMessage());
            TraceLog.exceptionLog(LOG_MSG_THREAD_EXCEPTION, exception);
            Thread.currentThread().interrupt();
        }
        TraceLog.exitLog();
    }

    /**
     * Listener interface for item click.
     */
    public interface CarPlayRecentWidgetAdapterItemClickListener {

        /**
         * @brief Method invoked when an item is clicked.
         * @param position : Item position in list
         */
        default void onCarPlayRecentWidgetItemClicked(int position) {
            // Do Nothing
        }
    }
}
