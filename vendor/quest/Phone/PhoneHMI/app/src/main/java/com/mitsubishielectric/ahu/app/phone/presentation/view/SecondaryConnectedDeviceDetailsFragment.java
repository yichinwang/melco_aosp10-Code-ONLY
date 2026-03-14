
/**
 * @file      SecondaryConnectedDeviceDetailsFragment.java
 * @brief     This fragment class which hold all connected device details controls.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Class is used to show the second connected device details if multiple devices is
 *        connected.
 */
public class SecondaryConnectedDeviceDetailsFragment extends Fragment implements IDeviceSettingsView {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IDeviceSettingsPresenter.
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * instance of TextView to show operator name.
     */
    private TextView mTextViewOperatorName;

    /**
     * instance of TextView to show device name.
     */
    private TextView mTextViewDeviceName;

    /**
     * instance of ImageView to show battery level.
     */
    private ImageView mImgBatteryLevel;

    /**
     * instance of ImageView to show signal strength.
     */
    private ImageView mImgSignalStrength;

    /**
     * instance of LinearLayout to show connected device details.
     */
    private LinearLayout mSecondaryLayout;

    /**
     * instance of ImageView to show roaming status.
     */
    private ImageView mImgRoamingStatus;

    /**
     * instance of LinearLayout device details parent.
     */
    private LinearLayout mDeviceDetailsLayoutParent;

    /**
     * instance of DeviceData
     */
    private DeviceData mDeviceData;

    /**
     * instance of DeviceData
     */
    private String  mActiveDeviceId;

    /**
     * boolean instance of active state
     */
    private boolean mIsActive = false;

    /**
     * represents the missed call count
     */
    private int mMissedCallCount;

    /**
     * represents the dnd status.
     */
    private boolean mActiveDndStatus;

    /**
     * represents the global dnd status.
     */
    private boolean mGlobalDndStatus;

    /**
     * instance of TextView to show missed call count.
     */
    private TextView  mTextViewMissedCallCount;

    /**
     * instance of ImageView to show signal strength.
     */
    private ImageView mImgDndStatus;

    /**
     * Status of tab selection
     */
    private boolean mTabActiveStatus;

    /**
     * @brief Constructor used to set SecondaryConnectedDeviceDetailsFragment values.
     */
    public SecondaryConnectedDeviceDetailsFragment() {
        TraceLog.entryLog();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                SecondaryConnectedDeviceDetailsFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief The system calls this when creating the fragment.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        Bundle bundle = getArguments();
        if (bundle != null) {
            DeviceData deviceData = bundle.getParcelable(PhoneHmiConstants.KEY_BUNDLE_DEVICE_DATA);
            mDeviceData = mDeviceDetailsPresenter.getConnectedDeviceDetails(deviceData.getDeviceId());
            if (mDeviceData == null) {
                mDeviceData = deviceData;
            }
            mActiveDeviceId = bundle.getString(PhoneHmiConstants.KEY_BUNDLE_ACTIVE_DATA);
            mMissedCallCount = bundle.getInt(PhoneHmiConstants.KEY_MISSED_COUNT);
        }
        TraceLog.log(String.valueOf(Log.INFO), "OnCreate MAX mDeviceData" + mDeviceData);
        mLogUtility.info(PhoneHmiLogIds.SECONDARY_DEVICE_FRAGMENT_DATA, true,
                "OnCreate MAX mDeviceData" + mDeviceData);
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_min_device_details, container, false);
        mContext = view.getContext();
        if (mContext != null) {
            mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(mContext);
            mDeviceSettingsPresenter.addView(this);
            mGlobalDndStatus = mDeviceSettingsPresenter.getGlobalDndStatus();
            mActiveDndStatus = mDeviceDetailsPresenter.getDndStatus(mActiveDeviceId);
        }
        mSecondaryLayout = view.findViewById(R.id.linear_layout_secondary_device);
        mTextViewOperatorName = view.findViewById(R.id.text_view_operator_status);
        mTextViewDeviceName = view.findViewById(R.id.text_view_deviceName);
        mImgBatteryLevel = view.findViewById(R.id.image_view_batteryLevel);
        mImgSignalStrength = view.findViewById(R.id.image_view_signalStrength);
        mImgRoamingStatus = view.findViewById(R.id.image_view_roaming_status);
        mImgDndStatus = view.findViewById(R.id.image_view_dnd_status);
        mTextViewMissedCallCount = view.findViewById(R.id.text_view_missed_call_count);
        mDeviceDetailsLayoutParent = view.findViewById(R.id.linear_layout_min_device_parent);
        /*mBluetoothIcon = view.findViewById(R.id.image_view_bluetooth);*/
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mActiveDeviceId " + mActiveDeviceId);
        mLogUtility.info(PhoneHmiLogIds.SECONDARY_DEVICE_FRAGMENT_DEVICE_ID, mActiveDeviceId,
                "mActiveDeviceId " + mActiveDeviceId);
        /*CACAQ-13575:carrier info should shown only to LATAM market only(10.25 is not in LATAM Market)*/
        setOperatorNameTextVisibility();
        mIsActive = true;
        if (mDeviceData != null) {
            String deviceName = mDeviceData.getDeviceName();
            if (deviceName != null) {
                if (!deviceName.equals(PhoneUtilities.getResourceString(
                        mContext,
                        PhoneStringConstants.AddDeviceScreen.ADD_DEVICE_BTN_TEXT))) {
                    if (mActiveDeviceId != null && mActiveDeviceId.equals(mDeviceData.getDeviceId())) {
                        mTextViewDeviceName.setText(deviceName);
                        displayDetails(mDeviceData, true);
                        setDeviceDetailsVisiblity(true);
                    } else {
                        if ((mActiveDndStatus || mGlobalDndStatus)
                                && (mMissedCallCount > PhoneHmiConstants.CONSTANT_ZERO)) {
                            updateMissedCallCountDeviceName(mMissedCallCount, mDeviceData.getDeviceId());
                        } else {
                            mTextViewDeviceName.setText(deviceName);
                        }
                        setDeviceDetailsVisiblity(false);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceData.getDeviceName() "
                            + mDeviceData.getDeviceName());
                    mLogUtility.info(PhoneHmiLogIds.SECONDARY_DEVICE_FRAGMENT_DEVICE_NAME,
                            mDeviceData.getDeviceName(),
                            "mDeviceData.getDeviceName() " + deviceName);
                    mTextViewDeviceName.setText(deviceName);
                }
            } else {
                mLogUtility.warn(
                        PhoneHmiLogIds.SECONDARY_DEVICE_FRAGMENT_DEVICE_NAME_NULL,
                        "Device name is  null ");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.SCDDF_OCV_MDVC_DATA_NULL);
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        if (mDeviceSettingsPresenter != null) {
            mDeviceSettingsPresenter.removeView(this);
        }
        mIsActive = false;
    }

    /**
     * @brief This method used to set the visibility of carrier name
     */
    private void setOperatorNameTextVisibility() {
        TraceLog.entryLog();
        int marketType = mDeviceDetailsPresenter.getMarketArea();
        mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_OPERATOR_NAME_VISIBILITY_ENTRY, marketType);
        /*Operator name will be only visible in LATAM market(10.25 is not not under LATAM)*/
        if (PhoneUtilities.isLatamVariant(marketType, mContext)) {
            mTextViewOperatorName.setVisibility(View.VISIBLE);
            mTextViewOperatorName.setSelected(true);
        } else {
            mTextViewOperatorName.setVisibility(View.GONE);
            mTextViewOperatorName.setSelected(false);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method used to update the components values
     * @param deviceData : Instance of DeviceData.
     * @param status : Status of selected state,True selected,False not selected
     */
    public void displayDetails(DeviceData deviceData, boolean status) {
        TraceLog.entryLog();
        mTabActiveStatus = status;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.SECONDARY_DEVICE_FRAGMENT_STATUS, mIsActive,
                "mIsActive " + mIsActive);
        String missedCallText = PhoneConstants.EMPTY_STRING;
        if (deviceData != null && mIsActive) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "SCDDF_displayDetails_devData" + deviceData.toString());
            mLogUtility.info(PhoneHmiLogIds.SCDDF_DD_DEVICE_DATA, deviceData.toString());
            mActiveDndStatus = mDeviceDetailsPresenter.getDndStatus(deviceData.getDeviceId());
            // To display the connected device's operator name
            String operatorName = deviceData.getOperatorName();
            mTextViewOperatorName.setText(operatorName);
            String deviceName = PhoneUtilities.checkDeviceName(mContext, deviceData.getDeviceName());
            String deviceNameWithMissedCall = deviceName;
            if (mImgDndStatus != null) {
                //to show the dnd image icon
                if (mActiveDndStatus) {
                    mImgDndStatus.setVisibility(View.VISIBLE);
                    if (mMissedCallCount > PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO) {
                        if (mMissedCallCount == PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ONE) {
                            missedCallText = String.format(PhoneUtilities.getResourceString(mContext,
                                    PhoneStringConstants.RecentScreen.RECENT_CALL_TYPE_MISSED_CONNECTED_PHONE),
                                    String.valueOf(mMissedCallCount));
                        } else {
                            missedCallText = String.format(PhoneUtilities.getResourceString(
                                    mContext, PhoneStringConstants.NOTIFICATION_CONST_MISSED_CALLS),
                                    String.valueOf(mMissedCallCount));
                        }
                        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            deviceNameWithMissedCall = PhoneUtilities.getDeviceNameTranslationText(deviceName,
                                    mContext, true, missedCallText);
                        } else {
                            mLogUtility.info(PhoneHmiLogIds.SECONDARY_CONNECTED_DEVICE_NAME_WITH_MISSED_CALL,
                                    deviceNameWithMissedCall);
                        }
                    }
                    if (!missedCallText.isEmpty()) {
                        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            mTextViewMissedCallCount.setText(missedCallText);
                            mTextViewMissedCallCount.setVisibility(View.VISIBLE);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "deviceName : "
                                    + deviceNameWithMissedCall);
                            mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_SECONDARY_CONNECTED_DEVICE_NAME_FORMATTED_TEXT,
                                    deviceNameWithMissedCall);
                        }
                    }
                } else {
                    mImgDndStatus.setVisibility(View.INVISIBLE);
                    if (mTextViewMissedCallCount != null) {
                        mTextViewMissedCallCount.setVisibility(View.GONE);
                    }
                }
            }
            int marketType = mDeviceDetailsPresenter.getMarketArea();
            int deviceNameTextWidth = PhoneUtilities.getDeviceNameWidth(status, getActivity(),
                    true, PhoneUtilities.isLatamVariant(marketType, mContext));
            if (PhoneUtilities.isdeviceNameTruncated(mTextViewDeviceName,
                    deviceNameWithMissedCall, deviceNameTextWidth)) {
                mTextViewDeviceName.setText(deviceName);
            } else {
                /*Missed call doesnot need to show when connected tab in unselected state*/
                mTextViewDeviceName.setText(deviceNameWithMissedCall);
            }

            // To display the connected Device Name
            mLogUtility.info(PhoneHmiLogIds.SECONDARY_CONNECTED_DEVICE_NAME, deviceName);
            mLogUtility.info(PhoneHmiLogIds.SECONDARY_CONNECTED_FRAGMENT_OPERATOR_NAME, operatorName);
            mLogUtility.info(PhoneHmiLogIds.SECONDARY_CONNECTED_FRAGMENT_DISPLAY_DETAILS_DEVICE_NAME,
                    deviceNameWithMissedCall);
            // To display the connected device battery level
            PhoneUtilities.displayBatteryCharge(deviceData.getBatteryLevel(),
                    mImgBatteryLevel, mContext);
            mImgBatteryLevel.setSelected(true);
            int roamingStatus = deviceData.getRoamingStatus();
            if (roamingStatus == PhoneHmiConstants.RoamingStatus.ROAMING_NOT_AVAILABLE) {
                mImgRoamingStatus.setVisibility(View.INVISIBLE);
            } else if (roamingStatus == PhoneHmiConstants.RoamingStatus.ROAMING_AVAILABLE) {
                boolean isRoaming = PhoneUtilities.getRoamingStatus(marketType);
                if (isRoaming) {
                    mImgRoamingStatus.setVisibility(View.VISIBLE);
                } else {
                    mImgRoamingStatus.setVisibility(View.INVISIBLE);
                }
            } else {
                // Do nothing
            }
            //To display the connected device signal strength.
            int networkStatus = deviceData.getSignalStatus();
            if (networkStatus == PhoneHmiConstants.SIGNAL_STATUS) {
                // to call and update the ui with the corresponding signal strength
                PhoneUtilities.displaySignalStrength(deviceData.getSignalStrength(),
                         mImgSignalStrength, mContext);
            } else {
                //to show the no signal image in connected device tab.
                PhoneUtilities.displaySignalStrength(PhoneDrawableConstants.INVALID_SIGNAL_STRENGTH,
                         mImgSignalStrength, mContext);
            }
            mImgSignalStrength.setSelected(true);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.SCDDF_DD_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set layout visibility of device details.
     * @param status : If status is true then set Layout visibility VISIBLE otherwise set GONE.
     */
    public void setDeviceDetailsVisiblity(boolean status) {
        TraceLog.entryLog();
        mTabActiveStatus = status;
        if (mIsActive && mSecondaryLayout != null) {
            if (status) {
                setDeviceNameTextWidthActiveState();
                setTabLayoutSize(R.dimen.connected_device_details_max_layout_width);
                mSecondaryLayout.setVisibility(View.VISIBLE);
            } else {
                mSecondaryLayout.setVisibility(View.GONE);
                setTabLayoutSize(R.dimen.connected_device_details_min_layout_width);
                setDeviceNameTextWidth(R.dimen.connected_device_details_max_txt_width_unselected);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
            mLogUtility.info(PhoneHmiLogIds.SECONDARY_DEVICE_FRAGMENT_GET_STATUS, mIsActive,
                    "mIsActive " + mIsActive);
        }

        if (mDeviceDetailsLayoutParent != null) {
            if (status) {
                if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    mDeviceDetailsLayoutParent.setBackground(PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.BACKGROUND_SECONDARY_SELECTED_MULTI_CONN_DEVICE_EIGHT_POINT_FOUR));
                    mTextViewDeviceName.setSelected(true);
                } else {
                    mDeviceDetailsLayoutParent.setSelected(true);
                }
            } else {
                if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    mDeviceDetailsLayoutParent.setBackground(PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.BACKGROUND_SECONDARY_UNSELECTED_MULTI_CONN_DEVICE_EIGHT_POINT_FOUR));
                    mTextViewDeviceName.setText(mDeviceData.getDeviceName() != null ? mDeviceData.getDeviceName() :
                            PhoneUtilities.checkDeviceName(mContext, mDeviceData.getDeviceName()));
                    mTextViewDeviceName.setSelected(false);
                } else {
                    mDeviceDetailsLayoutParent.setSelected(false);
                }
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds.SECONDARY_CONNECTED_DEVICE_DEVICE_DETAILS_LAYOUT_NULL,
                    "setDeviceDetailsVisiblity", "Primary device details layout null");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,  "layout is null");
        }



        TraceLog.exitLog();
    }

    /**
     * @brief Method to decide device name width
     */
    private void setDeviceNameTextWidthActiveState() {
        TraceLog.entryLog();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            int marketType = mDeviceDetailsPresenter.getMarketArea();
            /*if not latam there will be no carrier name,so carrier name textview size is added to
            device name textview*/
            if (!PhoneUtilities.isLatamVariant(marketType, mContext)) {
                setDeviceNameTextWidth(R.dimen.connected_device_details_device_name_multi_not_latam_width);
            } else {
                setDeviceNameTextWidth(R.dimen.connected_device_details_max_txt_width);
            }
        } else {
            setDeviceNameTextWidth(R.dimen.connected_device_details_max_txt_width);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the tab layout size.
     * @param tabSize : tab layout size.
     */
    private void setTabLayoutSize(int tabSize) {
        TraceLog.entryLog();
        if (mDeviceDetailsLayoutParent != null) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) mDeviceDetailsLayoutParent.getLayoutParams();
            lp.width = getResources().getDimensionPixelSize(tabSize);
            mDeviceDetailsLayoutParent.setLayoutParams(lp);

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "layout is null");
            mLogUtility.warn(PhoneHmiLogIds.SCDDF_STLS_LAYOUT_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to set the device name width.
     * @param textWidth : tab layout size.
     */
    private void setDeviceNameTextWidth(int textWidth) {
        TraceLog.entryLog();
        if (mTextViewDeviceName != null) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) mTextViewDeviceName.getLayoutParams();
            lp.width = getResources().getDimensionPixelSize(textWidth);
            mTextViewDeviceName.setLayoutParams(lp);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "text view null");
            mLogUtility.warn(PhoneHmiLogIds.SECONDARY_CONNECTED_SET_DEVICENAME_TEXT_NULL,
                    "text view null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update dnd status change
     * @param status : represents the dnd status
     */
    public void updateDndStatus(boolean status) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SecondaryConnectedDeviceDetailsFragment "
                + "updateDndStatus mACTive Phone" + status);
        mActiveDndStatus = status;
        if (mActiveDndStatus) {
            if (mImgDndStatus != null) {
                mImgDndStatus.setVisibility(View.VISIBLE);
            }
        } else {
            if (mImgDndStatus != null) {
                mImgDndStatus.setVisibility(View.INVISIBLE);
                mTextViewMissedCallCount.setVisibility(View.GONE);
                mMissedCallCount = PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO;
            }
        }
    }

    /**
     * @brief Method to update the missed call count.
     * @param count : represents the missed call count.
     * @param deviceId : device address
     */
    public void updateMissedCallCountDeviceName(int count, String deviceId) {
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Count ::" + count);
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_SECONADRY_CONNECTED_TAB_MISSED_CALL_COUNT_CHANGED,
                count);
        if (!mTabActiveStatus) {
            if (mDeviceData != null && mDeviceData.getDeviceName() != null) {
                mTextViewDeviceName.setText(mDeviceData.getDeviceName());
            } else {
                mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_SECONDARY_CONNECTED_DEV_DATA_NULL);
            }
        } else {
            if (count > PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO && (mActiveDndStatus
                    || mGlobalDndStatus)
                    && mTextViewMissedCallCount != null) {
                mMissedCallCount = count;
                String missedCallText;
                DeviceData data = mDeviceDetailsPresenter.getDeviceDataFromDeviceId(deviceId);
                if (data != null) {
                    String deviceName = data.getDeviceName();
                    if (mMissedCallCount == PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ONE) {
                        missedCallText = String.format(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.RecentScreen.RECENT_CALL_TYPE_MISSED_CONNECTED_PHONE),
                                String.valueOf(mMissedCallCount));
                    } else {
                        missedCallText = String.format(PhoneUtilities
                                        .getResourceString(mContext,
                                                PhoneStringConstants.NOTIFICATION_CONST_MISSED_CALLS),
                                String.valueOf(mMissedCallCount));
                    }
                    mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_SECONDARY_CONNECTED_TAB_MISSED_CALL_COUNT_TEXT,
                            missedCallText);

                    if (!missedCallText.isEmpty()) {
                        //if screen is 8.4/10.1L the missed call count is shown in device name text view
                        // else is shown in separate text view below device name
                        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            mTextViewMissedCallCount.setVisibility(View.VISIBLE);
                            mTextViewMissedCallCount.setText(missedCallText);
                        } else {
                            String deviceNameWithMissedCall;
                            deviceNameWithMissedCall = PhoneUtilities.getDeviceNameTranslationText(
                                    deviceName, mContext, true, missedCallText);
                            int marketType = mDeviceDetailsPresenter.getMarketArea();
                            int deviceNameTextWidth = PhoneUtilities.getDeviceNameWidth(mTabActiveStatus,
                                    getActivity(), true,
                                    PhoneUtilities.isLatamVariant(marketType, mContext));
                            if (mTabActiveStatus) {
                                if (PhoneUtilities.isdeviceNameTruncated(mTextViewDeviceName,
                                        deviceNameWithMissedCall, deviceNameTextWidth)) {
                                    mTextViewDeviceName.setText(deviceName);
                                } else {
                                    mTextViewDeviceName.setText(deviceNameWithMissedCall);
                                }
                            } else {
                                mTextViewDeviceName.setText(deviceName);
                            }
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateMissedCallCount"
                                    + " deviceName : " + deviceNameWithMissedCall);
                        }
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.SECONDARY_MISSEDCALL_DEVICEDATA_NULL);
                }
            }

        }
    }

    /**
     * @brief Overridden function used for screen changing.
     * @param screenId : Screen id of Device List screen
     */
    @Override
    public void onChangeScreen(int screenId) {
        //do nothing.
    }

    /**
     * @brief Method used for notifying device data status changes.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //DoNothing.
    }

    /**
     * @brief Function used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    @Override
    public void onGlobalDndStatusChange(boolean status) {
        mGlobalDndStatus = status;
    }

    /**
     * @brief Function used to close dnd settings screen
     */
    @Override
    public void closeDndSettingsDialog() {
        //Do nothing
    }
}