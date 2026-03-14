/**
 * @file PrimaryConnectedDeviceDetailsFragment.java
 * @brief This fragment class which hold all connected device details controls.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sandhya V K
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
import android.widget.RelativeLayout;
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
 * @brief Class used to show the currently connected and active device details
 */

public class PrimaryConnectedDeviceDetailsFragment extends Fragment implements IDeviceSettingsView {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * instance of LinearLayout to show connected device details.
     */
    private LinearLayout mPrimaryLayout;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * instance of TextView to show operator name.
     */
    private TextView mTextViewOperatorName;

    /**
     * instance of TextView to show missed call count.
     */
    private TextView mTextViewMissedCallCount;

    /**
     * instance of ImageView to show signal strength.
     */
    private ImageView mImgDndStatus;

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
     * instance of ImageView to show roaming status.
     */
    private ImageView mImgRoamingStatus;

    /**
     * instance of LinearLayout device details parent.
     */
    private LinearLayout mDeviceDetailsLayoutParent;

    /**
     * instance of ImageView to show roaming status.
     */
    private RelativeLayout mLayoutMaxdeviceDetails;

    /**
     * instance of DeviceData
     */
    private DeviceData mDeviceData;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Variable used to keep the MultiPhone support status.
     */
    private boolean mIsMultiphoneSupportEnabled = false;

    /**
     * boolean variable used to store status of multi phone connected.
     */
    private boolean mIsMultiPhoneConnected = false;

    /**
     * instance of DeviceData
     */
    private String mActiveDeviceId;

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
     * Status of tab selection
     */
    private boolean mTabActiveStatus;

    /**
     * Instance of IDeviceSettingsPresenter.
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * @brief Constructor used to set PrimaryConnectedDeviceDetailsFragment values.
     */
    public PrimaryConnectedDeviceDetailsFragment() {
        TraceLog.entryLog();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                PrimaryConnectedDeviceDetailsFragment.class.getSimpleName());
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
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "OnCreate MAX mDeviceData" + mDeviceData);
            mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_DEVICE_DATA, true,
                    "OnCreate MAX mDeviceData" + mDeviceData);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "Bundle is null");
            mLogUtility.warn(PhoneHmiLogIds.PCDDF_OC_BUNDLE_NULL);
        }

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
        mFragmentLog.logOnCreateView();
        mContext = container.getContext();
        mIsMultiphoneSupportEnabled = mDeviceDetailsPresenter.getMultiPhoneSupport();
        int deviceListSize = mDeviceDetailsPresenter.getConnectedDeviceCount(PhoneHmiConstants.KEY_HFP_PROFILE);
        mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_ON_CREATE_VIEW_DEVICES_COUNT, deviceListSize);
        mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_ON_CREATE_VIEW_MULTI_PHONE_STATUS,
                mIsMultiphoneSupportEnabled);
        View view;
        if (mIsMultiphoneSupportEnabled && deviceListSize > PhoneHmiConstants.DEFAULT_LIST_COUNT_ONE) {
            // Inflate the layout for this fragment
            view = inflater.inflate(R.layout.fragment_max_device_details, container, false);
            mIsMultiPhoneConnected = true;
        } else {
            view = inflater
                    .inflate(R.layout.fragment_single_connected_device_details, container, false);
            view.setClickable(false);
            view.setEnabled(false);
            mIsMultiPhoneConnected = false;
        }
        if (mContext != null) {
            mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(getContext());
            mDeviceSettingsPresenter.addView(this);
            mGlobalDndStatus = mDeviceSettingsPresenter.getGlobalDndStatus();
            mActiveDndStatus = mDeviceDetailsPresenter.getDndStatus(mActiveDeviceId);
        }
        mPrimaryLayout = view.findViewById(R.id.linear_layout_primary_device);
        mImgDndStatus = view.findViewById(R.id.image_view_dnd_status);
        mTextViewMissedCallCount = view.findViewById(R.id.text_view_missed_call_count);
        mTextViewOperatorName = view.findViewById(R.id.text_view_operator_status);
        mTextViewDeviceName = view.findViewById(R.id.text_view_deviceName);
        mImgBatteryLevel = view.findViewById(R.id.image_view_batteryLevel);
        mImgSignalStrength = view.findViewById(R.id.image_view_signalStrength);
        mImgRoamingStatus = view.findViewById(R.id.image_view_roaming_status);
        mImgRoamingStatus.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.IC_ROAMING_STATUS));
        mDeviceDetailsLayoutParent = view.findViewById(R.id.linear_layout_max_device_parent);
        mTextViewMissedCallCount.setVisibility(View.GONE);
        /*CACAQ-13575:carrier info should shown only to LATAM market only(10.25 is not in LATAM Market)*/
        setOperatorNameTextVisibility();
        mIsActive = true;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mActiveDeviceId " + mActiveDeviceId);
        if (mDeviceData != null && mDeviceData.getDeviceId() != null && mActiveDeviceId != null) {
            mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_DEVICE_ID, mActiveDeviceId,
                    "mActiveDeviceId " + mActiveDeviceId);
            if (mDeviceData.getDeviceId().equals(mActiveDeviceId)) {
                displayDetails(mDeviceData, true);
                setDeviceDetailsVisiblity(true);
            } else {
                if ((mActiveDndStatus || mGlobalDndStatus) && (mMissedCallCount
                        > PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO)) {
                    updateMissedCallCountDeviceName(mMissedCallCount, mDeviceData.getDeviceId());
                } else {
                    mTextViewDeviceName.setText(mDeviceData.getDeviceName());
                }
                setDeviceDetailsVisiblity(false);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.PCDDF_OCV_MDVC_DATA_NULL);
        }

        if (deviceListSize == PhoneHmiConstants.DEFAULT_LIST_COUNT_ONE) {
            RelativeLayout relativelayoutSingleDeviceParent = view.findViewById(
                    R.id.relative_layout_single_connected_device);
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                relativelayoutSingleDeviceParent.setBackground(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.BACKGROUND_SELECTED_SINGLE_DEVICE_EIGHT_POINT_FOUR));
            } else {
                //fix for CACDF-113785
                //Setting background is removed beacuse it is already handle inside phone_connected_center_bt_bg
            }
        }

        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This is an overridden function called on destroy view.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        mDeviceSettingsPresenter.removeView(this);
        mIsActive = false;
    }

    /**
     * @brief This method used to set the visibility of carrier name
     */
    private void setOperatorNameTextVisibility() {
        TraceLog.entryLog();
        int marketType = mDeviceDetailsPresenter.getMarketArea();
        /*Operator name will be only visible in LATAM market(10.25 is not not under LATAM)*/
        if (PhoneUtilities.isLatamVariant(marketType, mContext)) {
            mTextViewOperatorName.setVisibility(View.VISIBLE);
            /*CACDF-153288:carrier name color issue.
            Operator name selection is needed in 8.4" and 10.1" multiphone connected
            state,due to theme components used for primary and secondary connected devices are
            different in 8.4" and 10.1"*/
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                int deviceListSize = mDeviceDetailsPresenter
                        .getConnectedDeviceCount(PhoneHmiConstants.KEY_HFP_PROFILE);
                if (mIsMultiphoneSupportEnabled && deviceListSize > PhoneHmiConstants.DEFAULT_LIST_COUNT_ONE) {
                    mTextViewOperatorName.setSelected(true);
                } else {
                    mTextViewOperatorName.setSelected(false);
                }
            } else {
                mTextViewOperatorName.setSelected(true);
            }
        } else {
            /*If not latam there will be no carrier name ,so device name text view size increased
            up carrier name for single connected layout*/
            if (!mIsMultiPhoneConnected && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                setDeviceNameTextWidth(R.dimen.connected_device_details_device_name_single_not_latam_width);
            }
            mTextViewOperatorName.setVisibility(View.GONE);
            mTextViewOperatorName.setSelected(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to update the components values.
     * @param deviceData : Device address.
     * @param status :selection status of the device,True selected,False not selected
     */
    public void displayDetails(DeviceData deviceData, boolean status) {
        TraceLog.entryLog();
        mTabActiveStatus = status;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_ACTIVE_STATUS, mIsActive,
                "mIsActive " + mIsActive);
        String missedCallText = PhoneConstants.EMPTY_STRING;
        if (deviceData != null && mIsActive) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PCDDF_displayDetails_devData" + deviceData.toString());
            mLogUtility.info(PhoneHmiLogIds.PCDDF_DD_DEVICE_DATA, deviceData.toString());
            mActiveDndStatus = mDeviceDetailsPresenter.getDndStatus(deviceData.getDeviceId());
            // To display the connected device's operator name
            String operatorName = deviceData.getOperatorName();
            mTextViewOperatorName.setText(operatorName);
            String deviceName =  PhoneUtilities.checkDeviceName(mContext, deviceData.getDeviceName());
            String deviceNameWithMissedCall = deviceName;
            if (mImgDndStatus != null) {
                if (mActiveDndStatus) {
                    mImgDndStatus.setVisibility(View.VISIBLE);
                    if (mMissedCallCount > PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO) {
                        if (mMissedCallCount == PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ONE) {
                            missedCallText = String.format(PhoneUtilities.getResourceString(mContext,
                                    PhoneStringConstants.RecentScreen.RECENT_CALL_TYPE_MISSED_CONNECTED_PHONE),
                                    String.valueOf(mMissedCallCount));
                        } else {
                            missedCallText = String.format(PhoneUtilities.getResourceString(mContext,
                                    PhoneStringConstants.NOTIFICATION_CONST_MISSED_CALLS),
                                    String.valueOf(mMissedCallCount));
                        }
                        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            deviceNameWithMissedCall = PhoneUtilities.getDeviceNameTranslationText(deviceName,
                                    mContext, mIsMultiPhoneConnected, missedCallText);
                        } else {
                            mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_DEVICE_NAME_WITH_MISSED_CALL,
                                    deviceNameWithMissedCall);
                        }
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Text " + missedCallText);
                    }

                    //Missed call text is formatted/concatinated based on the variants
                    if (!missedCallText.isEmpty()) {
                        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            mTextViewMissedCallCount.setText(missedCallText);
                            mTextViewMissedCallCount.setVisibility(View.VISIBLE);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "deviceName : "
                                    + deviceNameWithMissedCall);
                        }
                    }
                } else {
                    mImgDndStatus.setVisibility(View.INVISIBLE);
                    if (mTextViewMissedCallCount != null) {
                        mTextViewMissedCallCount.setVisibility(View.GONE);
                    }
                }
            }
            /*if the device name - missed call text is truncated in textview ,only device name will
             be shown,else device name - missed call will be shown  */
            int marketType = mDeviceDetailsPresenter.getMarketArea();
            int deviceNameTextWidth = PhoneUtilities.getDeviceNameWidth(status, getActivity(),
                    mIsMultiPhoneConnected, PhoneUtilities.isLatamVariant(marketType, mContext));
            if (PhoneUtilities.isdeviceNameTruncated(mTextViewDeviceName, deviceNameWithMissedCall,
                    deviceNameTextWidth)) {
                mTextViewDeviceName.setText(deviceName);
            } else {
                mTextViewDeviceName.setText(deviceNameWithMissedCall);
            }
            mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_DEVICE_NAME, deviceName);
            mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_OPERATOR_NAME, operatorName);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceName : " + deviceName);
            mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_DEVICE_NAME,
                    deviceNameWithMissedCall);

            // To display the connected device battery level
            PhoneUtilities.displayBatteryCharge(deviceData.getBatteryLevel(),
                    mImgBatteryLevel, mContext);
            if (mIsMultiPhoneConnected) {
                mImgBatteryLevel.setSelected(true);
            }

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
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "roamingStatus : "
                        + roamingStatus);
            }
            //To display the connected device signal strength.
            int networkStatus = deviceData.getSignalStatus();
            mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_NETWORK_STATUS, networkStatus,
                    "networkStatus");
            if (networkStatus == PhoneHmiConstants.SIGNAL_STATUS) {
                // To call and update the ui with the corresponding signal strength
                PhoneUtilities.displaySignalStrength(deviceData.getSignalStrength(),
                        mImgSignalStrength, mContext);
                if (mIsMultiPhoneConnected) {
                    mImgSignalStrength.setSelected(true);
                }

            } else {
                //To show the no signal strength image.
                PhoneUtilities.displaySignalStrength(PhoneDrawableConstants.INVALID_SIGNAL_STRENGTH,
                         mImgSignalStrength, mContext);
                if (mIsMultiPhoneConnected) {
                    mImgSignalStrength.setSelected(true);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.PCDDF_DD_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set primary layout visibility.
     * @param status : If status is true then set Layout visibility VISIBLE otherwise set GONE.
     */
    public void setDeviceDetailsVisiblity(boolean status) {
        TraceLog.entryLog();
        mTabActiveStatus = status;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive : " + mIsActive
                + " mIsMultiphoneSupportEnabled : " + mIsMultiphoneSupportEnabled
                + " status : " + status);
        mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_DEVICE_DETAILS_STATUS, status,
                " status : " + status);
        mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_DEVICE_ACTIVE_STATUS, mIsActive,
                "mIsActive : " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_FRAGMENT_MULTI_PHONE_STATUS, mIsMultiphoneSupportEnabled,
                " mIsMultiphoneSupportEnabled : " + mIsMultiphoneSupportEnabled);
        int visibility;
        int deviceListSize = mDeviceDetailsPresenter.getConnectedDeviceCount(PhoneHmiConstants.KEY_HFP_PROFILE);
        if (mIsMultiphoneSupportEnabled && deviceListSize > PhoneHmiConstants.DEFAULT_LIST_COUNT_ONE) {
            mIsMultiPhoneConnected =  true;
            if (status) {
                setDeviceNameTextWidthActiveState();
                setTabLayoutSize(R.dimen.connected_device_details_max_layout_width);
                visibility = View.VISIBLE;
            } else {
                setTabLayoutSize(R.dimen.connected_device_details_min_layout_width);
                setDeviceNameTextWidth(R.dimen.connected_device_details_max_txt_width_unselected);
                visibility = View.GONE;
            }

            if (mPrimaryLayout != null && mIsActive && mIsMultiphoneSupportEnabled
                    && deviceListSize > PhoneHmiConstants.DEFAULT_LIST_COUNT_ONE) {
                mPrimaryLayout.setVisibility(visibility);
            } else {
                // Do nothing.
            }

            if (mDeviceDetailsLayoutParent != null) {
                if (status) {
                    if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                        /*Views of selected state of primary device details in 8.4/10.1 when multiphone connected*/
                        mDeviceDetailsLayoutParent.setBackground(PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.BACKGROUND_PRIMARY_SELECTED_MULTI_CONN_DEVICE_EIGHT_POINT_FOUR));
                        mTextViewDeviceName.setSelected(true);
                    } else {
                        mDeviceDetailsLayoutParent.setSelected(true);
                    }
                } else {
                    if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                        /*Views of unselected state of primary device details in 8.4/10.1 when multiphone connected*/
                        mDeviceDetailsLayoutParent.setBackground(PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants
                                        .BACKGROUND_PRIMARY_UNSELECTED_MULTI_CONN_DEVICE_EIGHT_POINT_FOUR));
                        mTextViewDeviceName.setText(mDeviceData.getDeviceName() != null ? mDeviceData.getDeviceName() :
                                PhoneUtilities.checkDeviceName(mContext, mDeviceData.getDeviceName()));
                        mTextViewDeviceName.setSelected(false);
                    } else {
                        mDeviceDetailsLayoutParent.setSelected(false);
                    }
                }
            } else {
                mLogUtility.info(PhoneHmiLogIds.PRIMARY_CONNECTED_DEVICE_DETAILS_LAYOUT_NULL,
                        "setDeviceDetailsVisiblity", "Primary device details layout null");
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,  "layout is null");
            }

            TraceLog.exitLog();
        } else {
            mIsMultiPhoneConnected = false;
        }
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
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams)
                    mDeviceDetailsLayoutParent.getLayoutParams();
            lp.width = getResources().getDimensionPixelSize(tabSize);
            mDeviceDetailsLayoutParent.setLayoutParams(lp);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "layout DeviceDetailsLayoutParent is null");
            mLogUtility.warn(PhoneHmiLogIds.PRIMARY_CONNECTED_SET_TABSIZE_LAYOUT_NULL,
                    "layout DeviceDetailsLayoutParent is null");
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
            mLogUtility.warn(PhoneHmiLogIds.PRIMARY_CONNECTED_SET_DEVICENAME_TEXT_NULL,
                    "text view null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update dnd status change
     * @param status : represents the dnd status
     */
    public void updateDndStatus(boolean status) {
        mActiveDndStatus = status;
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PRIMARY_CONNECTED_TAB_DND_STATUS_CHANGED, status);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PCDDF_status" + status);
        if (mActiveDndStatus) {
            if (mImgDndStatus != null) {
                mImgDndStatus.setVisibility(View.VISIBLE);
            }
        } else {
            if (mImgDndStatus != null) {
                mImgDndStatus.setVisibility(View.INVISIBLE);
                if (mTextViewMissedCallCount != null) {
                    mTextViewMissedCallCount.setVisibility(View.GONE);
                }
                mMissedCallCount = PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO;
            }
        }
    }

    /**
     * @brief Method to update the missed call count and device name.
     * @param count : represents the missed call count.
     * @param deviceId : device address
     */
    public void updateMissedCallCountDeviceName(int count, String deviceId) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PRIMARY_CONNECTED_TAB_MISSED_CALL_COUNT_CHANGED,
                count);
        /*No need to show missed call text if tab is in unselected state */
        if (!mTabActiveStatus) {
            if (mDeviceData != null && mDeviceData.getDeviceName() != null) {
                mTextViewDeviceName.setText(mDeviceData.getDeviceName());
            } else {
                mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PRIMARY_CONNECTED_DEV_DATA_NULL);
            }
        } else {
            if (count > PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO && (mActiveDndStatus
                    || mGlobalDndStatus)
                    && mTextViewMissedCallCount != null) {
                mMissedCallCount = count;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateMissedCallCount count : "
                        + count);
                String missedCallText;
                DeviceData data = mDeviceDetailsPresenter.getDeviceDataFromDeviceId(deviceId);
                if (data != null) {
                    String deviceName = data.getDeviceName();
                    String deviceNameWithMissedCall;
                    if (mMissedCallCount == PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ONE) {
                        missedCallText = String.format(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.RecentScreen.RECENT_CALL_TYPE_MISSED_CONNECTED_PHONE),
                                String.valueOf(mMissedCallCount));
                    } else {
                        missedCallText = String.format(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.NOTIFICATION_CONST_MISSED_CALLS),
                                String.valueOf(mMissedCallCount));
                    }
                    deviceNameWithMissedCall = PhoneUtilities.getDeviceNameTranslationText(
                            deviceName, mContext, mIsMultiPhoneConnected, missedCallText);
                    mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PRIMARY_CONNECTED_TAB_MISSED_CALL_COUNT_TEXT,
                            missedCallText + " : " + deviceNameWithMissedCall);

                    if (missedCallText != null && !missedCallText.isEmpty()) {
                        //if screen is 8.4/10.1L the missed call count is shown in device name text view
                        // else is shown in separate text view below device name
                        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            mTextViewMissedCallCount.setVisibility(View.VISIBLE);
                            mTextViewMissedCallCount.setText(missedCallText);
                        } else {
                            int marketType = mDeviceDetailsPresenter.getMarketArea();
                            int deviceNameTextWidth = PhoneUtilities.getDeviceNameWidth(mTabActiveStatus,
                                    getActivity(), mIsMultiPhoneConnected,
                                    PhoneUtilities.isLatamVariant(marketType, mContext));
                            /*Missed call is added device name only if tab is in selected state,
                              otherwise only device name shows*/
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
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateMissedCallCount "
                                    + "deviceName : " + deviceName);
                            mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PRIMARY_CONNECTED_DEVICE_NAME_FORMATTED_TEXT,
                                    deviceName + " " + deviceNameWithMissedCall);
                        }
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.SECONDARY_MISSEDCALL_DEVICEDATA_NULL);
                }
            }

        }
        TraceLog.entryLog();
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