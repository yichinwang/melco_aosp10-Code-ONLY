/**
 * @file      DefaultWidgetFragment.java
 * @brief     Default widget Fragment extending PhoneWidgetFragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.PhoneFavoriteWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.PhoneRecentWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.R;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * Default widget Screen class shown when no phone is connected
 */
public class DefaultWidgetFragment extends MeaaFragment implements View.OnClickListener,
        IDriverDistractionView, IDeviceDetailsView, IRootUpdater {

    /**
     * Permission to send Broadcast
     */
    public static final String BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE
            = "com.mitsubishielectric.ahu.appservice.phone.ACCESS_PHONE_BROADCAST";

    /**
     * Ui components
     */
    private Button mButtonAddDevice;
    private Button mButtonDevices;
    private TextView mTextViewMessage;
    private TextView mTextViewTitle;

    /**
     * Integer Instance to store judgementState
     */
    private int mDdJudgementState;

    /**
     * Used for display enabled text.
     */
    private Float mEnableText;

    /**
     * Used for display disabled text.
     */
    private Float mDisableText;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Variable for store "ADD Device" button state.
     */
    private boolean mAddDeviceEnableStatus = true;

    /**
     * Variable for store TBM call status.
     */
    private int mECallIsInProgress = DeviceConstants.EPhoneCallStatus.TERMINATED;

    /**
     * Variable for store active status of fragment
     */
    private boolean mFragmentActive = false;

    /**
     * Variable to represent text size
     */
    private float mTextSize50;

    /**
     * Variable to represent text size
     */
    private float mTextSize60;

    /**
     * Instance of integer to store parent width
     */
    private int mParentWidth;

    /**
     * Instance of integer to store parent height
     */
    private int mParentHeight;

    /**
     * Variable to store old layout height of view.
     */
    private int mOldLayoutHeight = PhoneConstants.DEFAULT_INITIALIZE_VALUE;

    /**
     * Instance of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener;

    /**
     * @brief Constructor used to set DeleteDeviceFragment values.
     */
    public DefaultWidgetFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, DefaultWidgetFragment.class.getSimpleName());
    }

    /**
     * @brief Method invoked when fragment view is created.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();

        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        if (mFragmentLog != null) {
            mFragmentLog.logOnCreateView();
        }
        View view = inflater.inflate(R.layout.fragment_default_widget, container,
                false);
        mDeviceDetailsPresenter.addView(this);
        mButtonAddDevice = view.findViewById(R.id.button_widget_add_device);
        mButtonDevices = view.findViewById(R.id.button_phone_widget_devices);
        mTextViewMessage = view.findViewById(R.id.text_view_default_message);
        mTextViewTitle = view.findViewById(R.id.text_view_default_title);
        setTextData();
        refreshViews();
        mButtonDevices.setOnClickListener(this);
        mButtonAddDevice.setOnClickListener(this);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        mDdJudgementState = mDriverDistractionPresenter.getDdState();
        mDisableText = PhoneUtilities.getFloatFromId(
                getContext(),
                R.dimen.device_setting_text_disable_alpha_value);
        mEnableText = PhoneUtilities.getFloatFromId(
                getContext(),
                R.dimen.device_setting_text_enable_alpha_value);

        if (mDeviceDetailsPresenter != null) {
            mECallIsInProgress = mDeviceDetailsPresenter.getECallStatus();
            mAddDeviceEnableStatus = mDeviceDetailsPresenter.getAddDeviceButtonState();
            // Update add device button state
            buttonChangeOnStateChange(mDdJudgementState, mAddDeviceEnableStatus, mECallIsInProgress);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceDetailsPresenter== "
                    + mDeviceDetailsPresenter);
            mLogUtility.warn(PhoneHmiLogIds.DWF_OCV_DVC_DTLS_PRSNTR_NULL);
        }
        handleDeviceManagerButton(mECallIsInProgress);
        //For getting the width and height of parent view.
        mGlobalLayoutListener = () -> {
            if (getContext() !=  null && PhoneUtilities.isTenPointOneLVariant(getContext())) {
                int height = view.getHeight();
                int width = view.getWidth();
                if (Math.abs(mOldLayoutHeight - height) > PhoneHmiConstants.WIDGET_ONE_FOURTH_DIFFERENCE_VALUE) {
                    mOldLayoutHeight = height;
                    if (height > PhoneConstants.DEFAULT_INITIALIZE_VALUE
                            && width > PhoneConstants.DEFAULT_INITIALIZE_VALUE) {
                        mParentWidth = width;
                        mParentHeight = height;
                        refreshViews();
                    }
                }
            }
        };
        view.getViewTreeObserver().addOnGlobalLayoutListener(mGlobalLayoutListener);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method to set textSize for No Phone Connected text
     */
    private void setTextSizeTenPointOneL() {
        TraceLog.entryLog();
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof PhoneRecentWidgetFragment) {
            mParentHeight = ((PhoneRecentWidgetFragment) parentFragment).getParentHeight();
            mParentWidth = ((PhoneRecentWidgetFragment) parentFragment).getParentWidth();
        } else if (parentFragment instanceof PhoneFavoriteWidgetFragment) {
            mParentHeight = ((PhoneFavoriteWidgetFragment) parentFragment).getParentHeight();
            mParentWidth = ((PhoneFavoriteWidgetFragment) parentFragment).getParentWidth();
        } else {
            // Do nothing
        }
        if (mParentHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                && mParentHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH) {
            mTextSize50 = PhoneUtilities.getResourceDimen(getContext(),
                    PhoneHmiConstants.DimenConst.TEXT_SIZE_50_PX);
            mTextViewTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize50);
        } else {
            mTextSize60 = PhoneUtilities.getResourceDimen(getContext(),
                    PhoneHmiConstants.DimenConst.TEXT_SIZE_60_PX);
            mTextViewTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set string value from buttons
     */
    private void setTextData() {
        TraceLog.entryLog();
        if (mTextViewMessage != null && mTextViewTitle != null
                && mButtonAddDevice != null && mButtonDevices != null) {
            if (PhoneUtilities.isTenPointOneLVariant(getContext())) {
                setTextSizeTenPointOneL();
                mTextViewTitle.invalidate();
                mTextViewTitle.requestLayout();
            }
            mTextViewTitle.setText(PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.PhoneWidgetStringRefs.WIDGET_NO_PHONE_CONNECTED_MESSAGE));
            mTextViewMessage.setText(PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.PhoneWidgetStringRefs.NO_DEVICES_MESSAGE));
            mButtonAddDevice.setText(PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.PhoneWidgetStringRefs.ADD_DEVICE));
            mButtonDevices.setText(PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.PhoneWidget.WIDGET_NO_PHONE_CONNECTED_DEVICE));
        }
        TraceLog.exitLog();
    }

    /**
     * @param context : Instance of Context
     * @brief Fragment life cycle method
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mFragmentActive = true;
        // Fix for CACDF-100165
        // add listener to get configuration update.
        if (context instanceof BaseActivity) {
            mLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_FRAGMENT_VALID_CONTEXT);
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            mLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_FRAGMENT_INVALID_CONTEXT);
        }
    }

    /**
     * @brief Fragment life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mDriverDistractionPresenter.removeDdStateChangeListener(this);
        mDeviceDetailsPresenter.removeView(this);
        if (mButtonDevices != null) {
            mButtonDevices.setOnClickListener(null);
        }
        if (mButtonAddDevice != null) {
            mButtonAddDevice.setOnClickListener(null);
        }
        if (getView() != null && mGlobalLayoutListener != null) {
            getView().getViewTreeObserver().removeOnGlobalLayoutListener(mGlobalLayoutListener);
            mGlobalLayoutListener = null;
        }

        mDeviceDetailsPresenter = null;
        mDriverDistractionPresenter = null;
        mFragmentLog = null;

        mFragmentActive = false;
        // Releasing UI instances
        mButtonAddDevice = null;
        mButtonDevices = null;

        TraceLog.exitLog();
    }

    /**
     * @brief Method to refresh the views when layout changes
     */
    public void refreshViews() {
        TraceLog.entryLog();
        if (mTextViewTitle != null) {
            if (PhoneUtilities.isTenPointOneLVariant(getContext())) {
                setTextSizeTenPointOneL();
            }
            mTextViewTitle.setText(PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.PhoneWidgetStringRefs.WIDGET_NO_PHONE_CONNECTED_MESSAGE));
            mTextViewTitle.invalidate();
            mTextViewTitle.requestLayout();
        }
        if (mTextViewMessage != null) {
            mTextViewMessage.setText(PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.PhoneWidgetStringRefs.NO_DEVICES_MESSAGE));
            mTextViewMessage.invalidate();
            mTextViewMessage.requestLayout();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the button state on the  basis of driver distraction status .
     * @param state : State of Driver Distraction
     * @param enableStatus : Enable Status of Add Device Button
     * @param eCallIsInProgress : represents E Call Status
     */
    private void buttonChangeOnStateChange(int state, boolean enableStatus, int eCallIsInProgress) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEFAULT_WIDGET_FRAGMENT_BUTTON_CHANGE_ON_DD_STATE, state);
        //Need to clarify the use case of TBM And Driver distraction in same scenario.
        // As of Now, DD has higher priority than TBM call.
        if (mButtonAddDevice != null) {
            if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED) {
                mButtonAddDevice.setEnabled(true);
                if (enableStatus && (eCallIsInProgress != DeviceConstants.EPhoneCallStatus.STARTED)) {
                    mButtonAddDevice.setAlpha(mEnableText);
                    mButtonAddDevice.setSoundEffectsEnabled(true);
                } else {
                    mButtonAddDevice.setAlpha(mDisableText);
                    mButtonAddDevice.setSoundEffectsEnabled(false);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "state: " + state);
            } else if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
                mButtonAddDevice.setAlpha(mDisableText);
                mButtonAddDevice.setEnabled(true);
                mButtonAddDevice.setSoundEffectsEnabled(false);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "state: " + state);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid State");
                mLogUtility.warn(PhoneHmiLogIds.DEFAULT_WIDGET_FRAGMENT_BUTTON_CHANGE_ON_DD_INVALID_STATE);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Add device Button is null");
            mLogUtility.warn(PhoneHmiLogIds.DEFAULT_WIDGET_FRAGMENT_ADD_DEVICE_BUTTON_NULL);
        }
        TraceLog.exitLog();
    }



    /**
     * @brief Overridden method of view click listener.
     * @param view : Instance of view
     */
    @Override
    public void onClick(View view) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEFAULT_WIDGET_FRAGMENT_ON_CLICK_HANDLED,
                mDdJudgementState + " : " + mECallIsInProgress + " : " + mAddDeviceEnableStatus);
        mDdJudgementState = mDriverDistractionPresenter.getDdState();
        int screenId;
        if (view.getId() == R.id.button_widget_add_device) {
            if (mDdJudgementState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
                showDdlLockoutPopup();
                playRejectionTone();
            } else if (mDdJudgementState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED) {
                if (mECallIsInProgress == DeviceConstants.EPhoneCallStatus.STARTED) {
                    showFunctionNotAvailablePopup();
                    playRejectionTone();
                } else {
                    if (mAddDeviceEnableStatus) {
                        screenId = PhoneHmiConstants.SCREEN_ID_DISCOVERY_PAGE;
                        invokePhone(screenId);
                    } else {
                        playRejectionTone();
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DD state:" + mDdJudgementState);
            }
        } else if (view.getId() == R.id.button_phone_widget_devices) {
            if (mECallIsInProgress == DeviceConstants.EPhoneCallStatus.STARTED) {
                showFunctionNotAvailablePopup();
                playRejectionTone();
            } else {
                screenId = PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE;
                invokePhone(screenId);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid button click");
        }
    }

    /**
     * @brief Method to play Rejection tone
     */
    private void playRejectionTone() {
        if (mDriverDistractionPresenter != null) {
            mDriverDistractionPresenter.playRejectionTone();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "mDriverDistractionPresenter null");
            mLogUtility.warn(PhoneHmiLogIds.DWF_REJECTION_TONE_DSTRCTN_PRSNTR_NULL);
        }
    }

    /**
     * @brief Method to trigger Function not available popup
     */
    private void showFunctionNotAvailablePopup() {
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.showFunctionNotAvailablePopup(DeviceConstants.ModuleType.PHONE_WIDGET);
        }
    }

    /**
     * @brief Method to launch Phone module.
     * @param screenId : screen to display
     */
    private void invokePhone(int screenId) {
        TraceLog.entryLog();
        //CACDF-118692 : First need to set menubar highlight for launcher and then launch activity
        if (mDeviceDetailsPresenter != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SFH_Invoked");
            mDeviceDetailsPresenter.launchDeviceManager(PhoneHmiConstants.LAUNCHER_PACKAGE);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "DWF_mDeviceDetailsPresenter NULL");
        }
        Bundle deviceBundle = new Bundle();
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEFAULT_WIDGET_FRAGMENT_INVOKE_PHONE);
        deviceBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                PhoneHmiConstants.TAB_ID_DEVICE);
        deviceBundle.putInt(PhoneHmiConstants.KEY_SCREEN_ID,
                screenId);
        launchActivity(getApplicationContext(), PhoneHmiConstants.EXTRA_WIDGET, deviceBundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Phone MainActivity.
     * @param extra : Flag to identify source of intent
     * @param bundle : bundle instance
     */
    public void launchActivity(Context context, String extra, Bundle bundle) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEFAULT_WIDGET_FRAGMENT_PHONE_LAUNCHED);
        //create intent to send broadcast
        Intent intent = new Intent();
        intent.setAction(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
        intent.putExtra(extra, bundle);
        createExplicitFromImplicitIntent(context, intent, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create explicit intent for the given implicit intent.
     * @param context : Context instance
     * @param implicitIntent : implicit intent to be converted
     * @param bundle : Instance of bundle
     */
    public void createExplicitFromImplicitIntent(Context context, Intent implicitIntent, Bundle bundle) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent, 0);

        if (resolveInfoList == null || resolveInfoList.size() != 1) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No Receivers found");
            mLogUtility.info(PhoneHmiLogIds.DEFAULT_WIDGET_FRAGMENT_CREATE_EXPLICIT_FROM_IMPLICIT_INTENENT);
        } else {
            mLogUtility.info(PhoneHmiLogIds.DEFAULT_WIDGET_FRAGMENT_RECEIPT_RECEIVERS_FOUND);
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtra(PhoneHmiConstants.EXTRA_WIDGET, bundle);
                context.sendBroadcast(explicitIntent);
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onPause() {
        super.onPause();
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEFAULT_WIDGET_FRAGMENT_DD_STATE, state);
        mDdJudgementState = state;
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            mAddDeviceEnableStatus = false;
        } else {
            mAddDeviceEnableStatus = true;
        }
        buttonChangeOnStateChange(mDdJudgementState, mAddDeviceEnableStatus, mECallIsInProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show warning popup when user clicks on add device button .
     */
    public void showDdlLockoutPopup() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DriverDistractionLockPopupHandler showPopup");
        mLogUtility.info(PhoneHmiLogIds.DEFAULT_WIDGET_FRAGMENT_DD_POPUP_SHOW);
        Bundle bundle = new Bundle();
        bundle.putInt((DeviceConstants.BUNDLE_POPUP_TYPE),
                DeviceConstants.PopupType.DD_POPUP);
        Intent intent = new Intent();
        intent.setAction(PhoneConstants.INTENT_ACTION);
        intent.putExtras(bundle);
        if (getActivity() != null) {
            getActivity().sendBroadcast(intent, BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        }


    }

    /**
     * @brief Method to notify the screen change status.
     * @param screenId : id of the screen.
     */
    @Override
    public void onChangeScreen(int screenId) {
        //Do Nothing
    }

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        //Do Nothing
    }

    /**
     * @brief Method to notify device is found.
     * @param deviceDataList : found device data list
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> deviceDataList) {
        //Do Nothing
    }

    /**
     * @brief Method invoked when device data status is changed.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do Nothing
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     *@param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //Do Nothing
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the favorite device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //Do Nothing
    }

    /**
     * @brief This method is used to handle the connected device details events
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        //Do Nothing
    }

    /**
     * @brief This method is used to handle the multi phone support status
     * @param status : Multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //Do Nothing
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        //Do Nothing
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //Do Nothing
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        TraceLog.entryLog();
        mAddDeviceEnableStatus = enableStatus;
        buttonChangeOnStateChange(mDdJudgementState, enableStatus, mECallIsInProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //Do Nothing
    }

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) {
        mLogUtility.info(PhoneHmiLogIds.DEFAULT_WIDGET_FRAGMENT_E_CALL_STATUS, eCallStatus);
        mECallIsInProgress = eCallStatus;
        buttonChangeOnStateChange(mDdJudgementState, mAddDeviceEnableStatus, mECallIsInProgress);
        handleDeviceManagerButton(mECallIsInProgress);
    }

    /**
     * @brief Method to handle disable and enable Device Manager button
     * @param eCallStatus : represents the E call status
     */
    private void handleDeviceManagerButton(int eCallStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEFAULT_WIDGET_FRAGMENT_DM_BUTTON, eCallStatus);
        if (mButtonDevices != null) {
            if (eCallStatus == DeviceConstants.EPhoneCallStatus.STARTED) {
                mButtonDevices.setAlpha(mDisableText);
                mButtonDevices.setSoundEffectsEnabled(false);
            } else {
                mButtonDevices.setAlpha(mEnableText);
                mButtonDevices.setSoundEffectsEnabled(true);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mButtonDevices is null");
            mLogUtility.warn(PhoneHmiLogIds.DEFAULT_WIDGET_FRAGMENT_MBUTTONDEVICES_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the details on configuration change
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DWF_IS_FRGMNT_ACTIVE, mFragmentActive);
        if (mFragmentActive) {
            setTextData();
        }
        TraceLog.exitLog();
    }
}