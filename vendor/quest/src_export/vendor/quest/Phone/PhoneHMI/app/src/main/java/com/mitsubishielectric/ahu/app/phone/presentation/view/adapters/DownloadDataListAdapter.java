/**
 * @file        DownloadDataListAdapter.java
 * @brief       Adapter class used to show download data list item.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.adapters;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDownloadDataClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;
import java.util.Map;

/**
 * @brief Class used to manage device setting list.
 */
public class DownloadDataListAdapter extends RecyclerView
        .Adapter<DownloadDataListAdapter.DownloadDataListViewHolder> {

    /**
     * Variable used for handling the device settings list item clicks.
     */
    private IDownloadDataClickListener mDownloadDataClickListener;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Integer constants for item position.
     */
    @IntDef({ ContactsList.CONTACT_DOWNLOAD_DATA,
            ContactsList.CONTACT_FAVORITE_HEADER,
             ContactsList.CONTACT_TYPE_EMERGENCY,
             ContactsList.CONTACT_TYPE_TOWING,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ContactsList {
        int CONTACT_DOWNLOAD_DATA = 0;
        int CONTACT_FAVORITE_HEADER = 1;
        int CONTACT_TYPE_EMERGENCY = 2;
        int CONTACT_TYPE_TOWING = 3;
    }

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * List to store corresponding emergency assistance.
     */
    private List<String> mEmergencyNumbers;

    /**
     *  variable to know the entry point(PhoneBook/Recent)
     */
    private String mEntryType;

    /**
     * variable to store if tbm is enabled or not.
     */
    private boolean mIsTbmEnabled;


    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * @brief Constructor class to initialise field variables.
     * @param context : Instance of Context.
     * @param entryType : represents entry point(PhoneBook / Recents).
     * @param listener : Instance of IDownloadDataClickListener.
     */
    public DownloadDataListAdapter(Context context, String entryType, IDownloadDataClickListener
            listener) {
        TraceLog.entryLog();
        mContext = context;
        mDownloadDataClickListener = listener;
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mIsTbmEnabled = mPhoneBookPresenter.getTbmConnectionStatus()
                == PhoneHmiConstants.DEFAULT_INDEX_ONE;
        mEntryType  = entryType;
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new device setting list item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return DownloadDataListViewHolder : Returns a new DownloadDataListViewHolder.
     */
    @Override
    public DownloadDataListViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = null;
        if (parent != null) {
            mLogUtility.info(PhoneHmiLogIds.DOWNLOAD_DATA_LIST_ADAPTER_VIEW_TYPE, viewType);
            switch (viewType) {
                case ContactsList.CONTACT_DOWNLOAD_DATA:
                    view = LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.download_data_list_item, parent, false);
                    break;
                case ContactsList.CONTACT_FAVORITE_HEADER:
                    view = LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.contact_list_section_header, parent, false);
                    break;
                case ContactsList.CONTACT_TYPE_EMERGENCY:
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                            .emergency_contact_number, parent, false);
                    break;

                case ContactsList.CONTACT_TYPE_TOWING:
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                            .tow_contact_number, parent, false);
                    break;
                default:
                    break;
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "parent is null!!");
        }
        return new DownloadDataListViewHolder(view);
    }

    /**
     * @brief Function for get contact list type
     * @param position : position of list item
     * @return int : Returns view type.
     */
    @Override
    public int getItemViewType(int position) {
        mLogUtility.info(PhoneHmiLogIds.DOWNLOAD_DATA_LIST_ADAPTER_POSITION, "getItemViewType "
                + "position :" + position);
        int type = PhoneHmiConstants.INVALID_TYPE;
        switch (position) {
            case PhoneHmiConstants.DEFAULT_INDEX_ZERO:
                type = ContactsList.CONTACT_DOWNLOAD_DATA;
                break;
            case PhoneHmiConstants.DEFAULT_INDEX_ONE:
                if (PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                    type = ContactsList.CONTACT_FAVORITE_HEADER;
                } else {
                    type = ContactsList.CONTACT_TYPE_EMERGENCY;
                }
                break;
            case PhoneHmiConstants.DEFAULT_INDEX_TWO:
                if (PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                    type = ContactsList.CONTACT_TYPE_EMERGENCY;
                } else {
                    type = ContactsList.CONTACT_TYPE_TOWING;
                }
                break;
            case PhoneHmiConstants.DEFAULT_INDEX_THREE:
                if (PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                    type = ContactsList.CONTACT_TYPE_TOWING;
                }
                break;
            default:
                break;
        }
        mLogUtility.info(PhoneHmiLogIds.DOWNLOAD_DATA_LIST_ADAPTER_TYPE, "getItemViewType type :"
                + type);
        return type;
    }

    /**
     * @brief Method to display the data in the device setting list item.
     * @param holder : Instance of the SettingsListViewHolder for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull DownloadDataListViewHolder holder,
                                 int position) {
        mLogUtility.info(PhoneHmiLogIds.DOWNLOAD_DATA_LIST_ADAPTER_VIEW_HOLDER_POSITION, position);
        if (PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
            updateViewHolderForPortraitVariant(holder, position);
        } else {
            updateViewHolderForNormaLVariant(holder, position);
        }
    }

    /**
     * @brief Method used to display the data in the download data list item.
     * @param holder : Instance of the DownloadDataListViewHolder for the corresponding list item.
     * @param position : Position of the current list item.
     */
    private void updateViewHolderForNormaLVariant(DownloadDataListViewHolder holder, int position) {
        if (position == PhoneHmiConstants.START_POSITION) {
            holder.mDownloadDataTextView.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants
                            .DownloadData.DOWNLOAD_DATA_HEADER_TEXT));
            updateDownloadDataItem(holder);

        } else  if (position == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            holder.mTextViewEmergencyContact.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS_EMERGENCY_NUMBER));
            if (!mIsTbmEnabled) {
                holder.mEmergencyParent.setVisibility(View.VISIBLE);
            } else {
                holder.mEmergencyParent.setVisibility(View.GONE);
            }
        } else if (position == PhoneHmiConstants.DEFAULT_INDEX_TWO) {
            holder.mTextViewTowAssistance.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS_TOWING_ASSISTANCE));
            // CACDF-108084 : Making Towing assistance visible only when towing assistance number is available
            // and TBM status is disabled.
            if ((mEmergencyNumbers != null
                    && (mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX) != null
                    && !mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX).isEmpty())) && !mIsTbmEnabled) {
                holder.mTowParent.setVisibility(View.VISIBLE);
            } else {
                holder.mTowParent.setVisibility(View.GONE);
            }
        } else  {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "List size is not correct");
            mLogUtility.info(PhoneHmiLogIds.DOWNLOAD_DATA_LIST_ADAPTER_LIST_SIZE_NOT_CORRECTED);
        }
    }

    /**
     * @brief Method used to display the data in the download data list item for ten point one variant.
     * @param holder : Instance of the DownloadDataListViewHolder for the corresponding list item.
     * @param position : Position of the current list item.
     */
    private void updateViewHolderForPortraitVariant(DownloadDataListViewHolder holder, int position) {
        if (position == PhoneHmiConstants.START_POSITION) {
            holder.mDownloadDataTextView.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants
                            .DownloadData.DOWNLOAD_DATA_HEADER_TEXT));
            updateDownloadDataItem(holder);
        } else if (position == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            holder.mTextHeaderViewName.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS_FAVORITES_HEADER));
        } else  if (position == PhoneHmiConstants.DEFAULT_INDEX_TWO) {
            holder.mTextViewEmergencyContact.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS_EMERGENCY_NUMBER));
        } else if (position == PhoneHmiConstants.DEFAULT_INDEX_THREE) {
            holder.mTextViewTowAssistance.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.CONTACTS_TOWING_ASSISTANCE));
            if ((mEmergencyNumbers != null && !mEmergencyNumbers.get(PhoneConstants
                    .TOWING_NUMBER_INDEX).isEmpty())) {
                holder.mTowParent.setVisibility(View.VISIBLE);
            } else {
                holder.mTowParent.setVisibility(View.GONE);
            }
        } else  {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "List size is not correct");
            mLogUtility.info(PhoneHmiLogIds.DOWNLOAD_DATA_LIST_ADAPTER_LIST_SIZE_NOT_CORRECTED);
        }
    }

    /**
     * @brief Method which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
        int size = PhoneHmiConstants.DEFAULT_LIST_COUNT_ONE;
        if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY.equals(mEntryType)) {
            if (PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                if (mEmergencyNumbers != null) {
                    size += mEmergencyNumbers.size() + PhoneHmiConstants.DEFAULT_LIST_COUNT_ONE;
                }
            } else {
                if (mIsTbmEnabled) {
                    //Do nothing
                } else if (mEmergencyNumbers != null) {
                    size += mEmergencyNumbers.size();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Size:" + size);
                }
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "list size is " + size);
        mLogUtility.info(PhoneHmiLogIds.DOWNLOAD_DATA_LIST_ADAPTER_GET_ITEM_SIZE,
                "getItemViewType position :" + size);
        return size;
    }

    /**
     * @brief Method used for updating download data list item.
     */
    private void updateDownloadDataItem(@NonNull DownloadDataListViewHolder holder) {
        TraceLog.entryLog();
        DeviceData activeDeviceData = getDeviceData();
        if ((activeDeviceData != null)) {
            boolean isPbapSupported = mDeviceDetailsPresenter.getProfileSupportingStatus(
                    activeDeviceData, PhoneHmiConstants.KEY_PBAP_PROFILE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isPbapSupported : " + isPbapSupported);
            mLogUtility.info(PhoneHmiLogIds
                            .DOWNLOAD_DATA_LIST_ADAPTER_PBAP_SUPPORTED, isPbapSupported);
            if (isPbapSupported && activeDeviceData.getProfileMap() != null) {
                int hfPConnectionStatus = activeDeviceData.getProfileMap().get(PhoneHmiConstants
                        .KEY_HFP_PROFILE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "HFP connection Status"
                        + hfPConnectionStatus);
                mLogUtility.info(PhoneHmiLogIds
                        .DOWNLOAD_DATA_LIST_ADAPTER_HFP_STATUS, hfPConnectionStatus);
                if (hfPConnectionStatus == BluetoothProfile.STATE_CONNECTED) {
                    Float enableAlpha = PhoneUtilities.getFloatFromId(mContext,
                            R.dimen.fragment_single_call_alpha_full_value);
                    holder.mImageViewDownload.setAlpha(enableAlpha);
                    holder.mDownloadDataTextView.setAlpha(enableAlpha);
                    holder.mConstraintLayoutDownloadData.setClickable(true);

                } else if (hfPConnectionStatus == BluetoothProfile.STATE_DISCONNECTED) {
                    disableDownloadData(holder);
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Default case handled");
                    mLogUtility.info(PhoneHmiLogIds
                            .DOWNLOAD_DATA_LIST_ADAPTER_UPDATE_DOWNLOAD_DATA_ITEM_DEFAULT_CASE);

                } else {
                    //do nothing
                }
            } else {
                //Disable download data item in list while PBAP profile is not supported.
                disableDownloadData(holder);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Device does not support PBAP");
                mLogUtility.info(PhoneHmiLogIds
                        .DOWNLOAD_DATA_LIST_ADAPTER_UPDATE_DOWNLOAD_DATA_ITEM_NOT_HAVE_PBAP_SUPPORT);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Parameter is null");
            mLogUtility.info(PhoneHmiLogIds
                    .DOWNLOAD_DATA_LIST_ADAPTER_UPDATE_DOWNLOAD_DATA_ITEM_PARAMETER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to disable download data.
     * @param holder : list item value
     */
    private void disableDownloadData(@NonNull DownloadDataListViewHolder holder) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " disableDownloadData");
        mLogUtility.info(PhoneHmiLogIds
                .DOWNLOAD_DATA_LIST_ADAPTER_DISABLE_BUTTON, " disableDownloadData");
        Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_value);
        holder.mImageViewDownload.setAlpha(disableAlpha);
        holder.mDownloadDataTextView.setAlpha(disableAlpha);
        holder.mConstraintLayoutDownloadData.setClickable(false);
        TraceLog.exitLog();
    }


    /**
     * @brief Function to get device data of active phone
     */
    private DeviceData getDeviceData() {
        String activeDeviceId = mDeviceDetailsPresenter.getActivePhone();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " activeDeviceId"
                + activeDeviceId);
        mLogUtility.info(PhoneHmiLogIds
                .DOWNLOAD_DATA_LIST_ADAPTER_ACTIVE_DEVICE, activeDeviceId,
                "Active Device Id: " + activeDeviceId);
        Map<String, DeviceData> deviceListMap =
                mDeviceDetailsPresenter.getPairedDevicesListMap();
        DeviceData activeDeviceData = null;

        if (deviceListMap != null && activeDeviceId != null) {
            activeDeviceData = deviceListMap.get(activeDeviceId);
        }
        return activeDeviceData;
    }

    /**
     * @brief This is the view holder class for device setting list.
     */
    public class DownloadDataListViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener {

        /**
         *  Represents Ui components.
         */
        TextView mDownloadDataTextView;
        TextView mTextViewEmergencyContact;
        TextView mTextViewTowAssistance;
        ConstraintLayout mConstraintLayoutDownloadData;
        ConstraintLayout mEmergencySettingsContainer;
        ConstraintLayout mTowSettingsContainer;
        ConstraintLayout mTowParent;
        ConstraintLayout mEmergencyParent;
        ImageView mImageViewDownload;
        TextView mTextHeaderViewName;

        /**
         * @brief Constructor for DownloadDataListViewHolder
         * @param itemView : Represents the view.
         */
        public DownloadDataListViewHolder(View itemView) {
            super(itemView);
            TraceLog.entryLog();
            if (itemView != null) {
                mConstraintLayoutDownloadData = itemView.findViewById(R.id
                        .constraint_layout_download_data_list_item);
                mImageViewDownload = itemView.findViewById(R.id.image_view_download);
                mDownloadDataTextView = itemView.findViewById(R.id.text_view_download_data);
                mEmergencySettingsContainer =
                        itemView.findViewById(R.id.container_emergency_settings);
                mTowSettingsContainer = itemView.findViewById(R.id.container_tow_settings);
                mTextViewEmergencyContact =
                        itemView.findViewById(R.id.text_view_emergency_contact);
                mTextViewTowAssistance =
                        itemView.findViewById(R.id.text_view_tow_assistance_contact);
                mTowParent = itemView.findViewById(R.id.constraint_layout_tow_parent);
                mEmergencyParent =
                        itemView.findViewById(R.id.constraint_layout_emergency_contact_parent);
                mTextHeaderViewName = itemView.findViewById(R.id.text_contact_list_section_header);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "view is null");
            }
            // code smell fix to make the use of "this" doesn't expose partially-constructed instances.
            setClickListeners();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to set click listeners
         */
        private void setClickListeners() {
            TraceLog.entryLog();
            if (mConstraintLayoutDownloadData != null) {
                mConstraintLayoutDownloadData.setOnClickListener(this);
            }
            if (mTextViewEmergencyContact != null) {
                mTextViewEmergencyContact.setOnClickListener(this);
            }
            if (mEmergencySettingsContainer != null) {
                mEmergencySettingsContainer.setOnClickListener(this);
            }
            if (mTextViewTowAssistance != null) {
                mTextViewTowAssistance.setOnClickListener(this);
            }
            if (mTowSettingsContainer != null) {
                mTowSettingsContainer.setOnClickListener(this);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle device setting list item taps.
         * @param view : variable to hold view
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            int index = view.getId();
            if (index == R.id.constraint_layout_download_data_list_item) {
                mDownloadDataClickListener.onDownloadDataItemClick();
            } else if (index == R.id.text_view_emergency_contact) {
                mDownloadDataClickListener.onEmergencyItemClicked();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency number clicked");
            } else if (index == R.id.container_emergency_settings) {
                mDownloadDataClickListener.onEmergencySettingsClicked();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency settings clicked");
            } else if (index == R.id.text_view_tow_assistance_contact) {
                mDownloadDataClickListener.onTowingItemClicked();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "tow number clicked");
            } else if (index == R.id.container_tow_settings) {
                mDownloadDataClickListener.onTowingSettingsClicked();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "tow settings clicked");
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Unhandled View click");
            }
            TraceLog.exitLog();
        }
    }
}


