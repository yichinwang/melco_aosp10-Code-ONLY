/**
 * @file      PhoneWidgetFragment.java
 * @brief     Parent widget Fragment extending MeaaFragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone;

import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceDataStatusObserver;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceProfileDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.CallBackgroundActiveListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DefaultWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.FavoriteWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ICallDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneWidgetHeaderItemClickListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.MultiCallWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.RecentWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.SingleCallWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.WidgetHeaderFragment;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;



/**
 * @brief Parent widget Fragment class extending MeaaFragment
 */

public class PhoneWidgetFragment extends MeaaFragment implements IDeviceDetailsView,
        IDeviceProfileDetailsModel, IPhoneWidgetHeaderItemClickListener,
        IPhoneModel.IInitializeFinished, ICallDetailsView, IPhoneModel.ISwitchPhoneTab, IPhoneModel.IConnectionChange,
        IPhoneModel.IVoiceRecognitionChange, IDeviceDataStatusObserver,
        CallBackgroundActiveListener {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = PhoneHmiConstants.ON_RESUME;

    /**
     * Tags for child fragments.
     */
    private static final String TAG_DEFAULT_FRAGMENT = "TAG_DEFAULT_FRAGMENT";
    private static final String TAG_FAVORITE_FRAGMENT = "TAG_FAVORITE_FRAGMENT";
    private static final String TAG_RECENT_FRAGMENT = "TAG_RECENT_FRAGMENT";
    private static final String TAG_HEADER_FRAGMENT = "TAG_HEADER_FRAGMENT";
    private static final String TAG_SINGLE_CALL_FRAGMENT = "TAG_SINGLE_CALL_FRAGMENT";
    private static final String TAG_MULTI_CALL_FRAGMENT = "TAG_MULTI_CALL_FRAGMENT";

    /**
     * Repeating text in trace log.
     */
    private static final String LOG_MSG_PHONE_VIEW_IS_NULL = "IPhoneView is null";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnResumeHandler mOnResumeHandler;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of WidgetHeaderFragment.
     */
    private WidgetHeaderFragment mWidgetHeaderFragment;

    /**
     * SingleCallFragment instance to show single call details
     */
    private SingleCallWidgetFragment mSingleCallFragment;

    /**
     * MultiCallWidgetFragment instance to show multi call details
     */
    private MultiCallWidgetFragment mMultiCallWidgetFragment;

    /**
     * Integer variable to denote the default tab to be loaded in Phone Widget.
     */
    private int mDefaultTab;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * variable to store object of DeviceServiceInterface
     */
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     *  Instance of PhoneCallbackManagerModel
     */
    private  PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Model instance of Phone
     */
    private IPhoneModel mPhoneModel;

    /**
     * List of IPhoneView.
     */
    private List<IPhoneView> mPhoneViewList;

    /**
     * Caller image background for widget.
     */
    private ImageView mWidgetSingleCallerImage;
    private ImageView mWidgetMultiActiveCallBackground;
    private ImageView mWidgetMultiHoldCallBackground;
    private LinearLayout mWidgetMultiCallBackground;


    /**
     * Header of Phone widget
     */
    private FrameLayout mHeader;

    /**
     *  Default constructor
     */
    public PhoneWidgetFragment() {
        // Required empty public constructor
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mPhoneModel = PhoneBaseModel.getInstance();
        // code smell fix to make the use of "this" doesn't expose partially-constructed instances.
        setListeners();
        mPhoneViewList = new ArrayList<>();
        mOnResumeHandler = new OnResumeHandler(this);

    }

    /**
     * @brief Method to set listeners
     */
    private void setListeners() {
        TraceLog.entryLog();
        mPhoneModel.setInitializeFinishedListener(this);
        mPhoneModel.setDeviceDataStatusChangeListener(this);
        mPhoneModel.setPhonePresenter(this);
        mPhoneModel.setVrStatusChangeListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle fragment create event
     * @param savedInstance : Bundle instance
     */
    @Override
    public void onCreate(Bundle savedInstance) {
        TraceLog.entryLog();
        super.onCreate(savedInstance);
        mPhoneServiceInterface.bindService(getContext());
        mCallDetailsPresenter.addView(this);
        mDeviceServiceInterface.bindService(getContext());
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS,
                this);
        mSingleCallFragment = new SingleCallWidgetFragment();
        mSingleCallFragment.setmCallBackgroundActiveListener(this);
        mMultiCallWidgetFragment = new MultiCallWidgetFragment();
        mMultiCallWidgetFragment.setmCallBackgroundActiveListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle fragment destroy event
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS,
                this);
        mCallDetailsPresenter.removeView(this);
        mDeviceDetailsPresenter.removeView(this);
        mPhoneServiceInterface.unbindService();
        mDeviceServiceInterface.unbindService();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle fragment resume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mOnResumeHandler.sendMessage(mOnResumeHandler.obtainMessage(ON_RESUME));
        TraceLog.exitLog();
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

        mDeviceDetailsPresenter.addView(this);
        Bundle bundle = getArguments();
        mDefaultTab = PhoneHmiConstants.WIDGET_TAB_ID_RECENTS;
        if (bundle != null && bundle.containsKey(PhoneHmiConstants.KEY_PHONE_WIDGET_DEFAULT_SCREEN)) {
            mDefaultTab = bundle.getInt(PhoneHmiConstants.KEY_PHONE_WIDGET_DEFAULT_SCREEN);
        }
        mWidgetHeaderFragment = new WidgetHeaderFragment();
        addHeaderFragment(mWidgetHeaderFragment);
        TraceLog.exitLog();
        View view = inflater.inflate(R.layout.fragment_phone_widget, container, false);
        mWidgetSingleCallerImage = view.findViewById(R.id.image_view_background_call_single_widget);
        mWidgetMultiActiveCallBackground = view.findViewById(R.id.image_view_background_widget_call_active);
        mWidgetMultiHoldCallBackground = view.findViewById(R.id.image_view_background_widget_call_hold);
        mWidgetMultiCallBackground = view.findViewById(R.id.linear_layout_bg_widget_multi_call);
        mHeader = view.findViewById(R.id.frame_layout_widget_header_parent);
        return view;
    }


    /**
     *@brief Method to add the Header fragment to the Phone Widget.
     */
    private void addHeaderFragment(WidgetHeaderFragment headerFragment) {
        TraceLog.entryLog();
        if (headerFragment != null) {
            headerFragment.setWidgetHeaderItemClickListener(this);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_widget_header_parent, headerFragment,
                    TAG_HEADER_FRAGMENT)
                    .commitAllowingStateLoss();
            fragmentTransaction.addToBackStack(TAG_HEADER_FRAGMENT);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PWF_AHF_HEADER_FRGMNT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the default phone widget view and details.
     * @param defaultTab : Value selected by user.
     */
    private void setDefaultDetails(int defaultTab) {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            List<DeviceData> pairedList = mDeviceDetailsPresenter.getPairedDeviceList();
            if (pairedList != null && !pairedList.isEmpty()) {
                sLogUtility.info(PhoneHmiLogIds.PH_PWF_PAIRED_LIST, pairedList.size());
                //One or more paired devices available
                List<DeviceData> connectedDevices = mDeviceDetailsPresenter
                        .getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
                // CACDF-54308 - Latest connected device list is invoked from Service
                // if local data is null or empty for HFP.
                if (connectedDevices == null || connectedDevices.isEmpty()) {
                    connectedDevices = mDeviceDetailsPresenter
                            .getConnectedDevicesFromService(PhoneHmiConstants.KEY_HFP_PROFILE);
                    sLogUtility.info(PhoneHmiLogIds.PH_PHONE_WIDGET_HFP_DEVICE_LIST_SERVICE);
                }
                if (connectedDevices != null && !connectedDevices.isEmpty()) {
                    //One or more connected devices
                    launchDefaultTab(defaultTab);
                } else {
                    //No connected devices
                    addDefaultWidgetFragment(true);
                    removeBackgroundImage();
                }
            } else {
                //No paired devices available, Greyout devices button
                addDefaultWidgetFragment(false);
                removeBackgroundImage();
                sLogUtility.warn(PhoneHmiLogIds.PWF_SDD_PAIRED_LIST_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PWF_SDD_MDVC_DETAILS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch the default tab depending on the user selected value.
     * @param value : Value selected by user.
     */
    private void launchDefaultTab(int value) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PWF_DEFAULT_TAB_VALUE, value);
        if (mCallDetailsPresenter != null) {
            List<CallData> currentCallsList = mCallDetailsPresenter.getCurrentCalls();
            if (currentCallsList != null && currentCallsList.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                loadScreen(currentCallsList);
            } else {
                removeBackgroundImage();
                if (value == PhoneHmiConstants.WIDGET_TAB_ID_RECENTS) {
                    addRecentWidgetFragment();
                } else if (value == PhoneHmiConstants.WIDGET_TAB_ID_FAVORITES) {
                    addFavoriteWidgetFragment();
                } else {
                    sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_UNIDENTIFIED_TAB);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unidentified tab position");
                }
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to add DefaultWidgetFragment if there is no Paired devices.
     * @param isDevicesActive : Flag to indicate whether the devices button should be active or not
     */
    private void addDefaultWidgetFragment(boolean isDevicesActive) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PWF_ADD_DEFAULT_WIDGET_FRAGMNENT, isDevicesActive);
        mWidgetHeaderFragment = (WidgetHeaderFragment) getChildFragmentManager()
                .findFragmentByTag(TAG_HEADER_FRAGMENT);
        if (mWidgetHeaderFragment != null) {
            mWidgetHeaderFragment.setTitle((PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.PhoneWidget.WIDGET_DUMMY_VALUE)));
            addHeaderFragment(mWidgetHeaderFragment);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PWF_ADWF_MWDGT_HEADER_FRGMNT_NULL);
        }
        DefaultWidgetFragment defaultWidgetFragment = new DefaultWidgetFragment();
        Bundle infoBundle = new Bundle();
        infoBundle.putBoolean(PhoneHmiConstants.KEY_WIDGET_DEVICE_ACTIVE, isDevicesActive);
        defaultWidgetFragment.setArguments(infoBundle);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, defaultWidgetFragment,
                TAG_DEFAULT_FRAGMENT)
                .commitAllowingStateLoss();
        fragmentTransaction.addToBackStack(TAG_DEFAULT_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add RecentWidgetFragment after successful completion of pairing.
     */
    private void addRecentWidgetFragment() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PWF_ADD_RECENT_WIDGET_FRAGMNENT);
        mDefaultTab = PhoneHmiConstants.WIDGET_TAB_ID_RECENTS;
        mWidgetHeaderFragment = (WidgetHeaderFragment) getChildFragmentManager()
                .findFragmentByTag(TAG_HEADER_FRAGMENT);
        if (mWidgetHeaderFragment != null) {
            mWidgetHeaderFragment.setTitle((PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.PhoneWidget.HEADER_RECENTS)));
            addHeaderFragment(mWidgetHeaderFragment);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PWF_ARWF_MWDGT_HEADER_FRGMNT_NULL);
        }
        RecentWidgetFragment recentWidgetFragment = new RecentWidgetFragment();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, recentWidgetFragment,
                TAG_RECENT_FRAGMENT)
               .commitAllowingStateLoss();
        fragmentTransaction.addToBackStack(TAG_RECENT_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add FavoriteWidgetFragment after successful completion of pairing.
     */
    private void addFavoriteWidgetFragment() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PWF_ADD_FAVORITE_WIDGET_FRAGMNENT);
        mDefaultTab = PhoneHmiConstants.WIDGET_TAB_ID_FAVORITES;
        mWidgetHeaderFragment = (WidgetHeaderFragment) getChildFragmentManager()
                .findFragmentByTag(TAG_HEADER_FRAGMENT);
        if (mWidgetHeaderFragment != null) {
            mWidgetHeaderFragment.setTitle((PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.PhoneWidget.HEADER_FAVORITES)));
            addHeaderFragment(mWidgetHeaderFragment);

        } else {
            sLogUtility.warn(PhoneHmiLogIds.PWF_AFWF_MWDGT_HEADER_FRGMNT_NULL);
        }
        FavoriteWidgetFragment favoriteWidgetFragment = new FavoriteWidgetFragment();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, favoriteWidgetFragment,
                TAG_FAVORITE_FRAGMENT)
                .commitAllowingStateLoss();
        fragmentTransaction.addToBackStack(TAG_FAVORITE_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when screen is changed.
     * @param screenId : Screen id.
     */
    @Override
    public void onChangeScreen(int screenId) {
        //Do nothing
    }

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Method to notify device is found.
     * @param deviceDataList : found device data list
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Method invoked when device data status is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do nothing

    }

    /**
     * @brief Method used to notify the call status changes to phone fragment presenter
     */
    @Override
    public void rebindSuccessDeviceManager() {
        //Do nothing
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        TraceLog.entryLog();
        if (deviceDataList != null) {
            sLogUtility.info(PhoneHmiLogIds.PH_PWF_PAIRED_DEVICE_LIST, deviceDataList.size());
            setDefaultDetails(mDefaultTab);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PWF_OPDLC_DVC_DATA_LIST_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the favorite device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //Do nothing
    }

    /**
     * @brief This method is used to handle the connected device details events
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        //Do nothing
    }

    /**
     * @brief This method is used to handle the multi phone support status
     * @param status : Multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //Do nothing
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        // do nothing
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
        //do nothing.
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //do nothing
    }

    /**
     * @brief The function is used to get the Hfp connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Hfp status.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PWF_HFP_STATUS_CHANGED_DEVICE, deviceId);
        sLogUtility.info(PhoneHmiLogIds.PH_PWF_HFP_STATUS_CHANGED_STATUS, status);
        setDefaultDetails(mDefaultTab);
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the A2dp connection status changed.
     * @param deviceId : Paired device details.
     * @param status : A2dp status.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief The function is used to get the AVRCP connection status changed.
     * @param deviceId : Paired device details.
     * @param status : AVRCP status.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief The function is used to get the Projection connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Projection status.
     * @param projectionType : type of projection used.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        //Do nothing
    }

    /**
     * @brief Method invoked when the next arrow button from the header is clicked.
     */
    @Override
    public void onNextArrowClicked() {
        TraceLog.entryLog();
        //switch screens
        switchFragments();
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when the title from the header is clicked.
     */
    @Override
    public void onTitleClicked() {
        TraceLog.entryLog();
        String tag = getChildFragmentManager().getBackStackEntryAt(getChildFragmentManager()
                .getBackStackEntryCount() - PhoneHmiConstants.DEFAULT_INDEX_ONE).getName();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, tag + "Title clicked");
        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_ON_TITLE_CLICKED, tag);
        switch (tag) {
            case TAG_DEFAULT_FRAGMENT:
                //Do nothing
                break;

            case TAG_RECENT_FRAGMENT:
                Bundle recentBundle = new Bundle();
                recentBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                        PhoneHmiConstants.TAB_ID_RECENTS);
                launchActivity(getApplicationContext(), PhoneHmiConstants.EXTRA_WIDGET, recentBundle);
                break;

            case TAG_FAVORITE_FRAGMENT:
                Bundle favBundle = new Bundle();
                favBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                        PhoneHmiConstants.TAB_ID_PHONE_BOOK);
                launchActivity(getApplicationContext(), PhoneHmiConstants.EXTRA_WIDGET, favBundle);
                break;

            default:
                sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_TITLE_CLICK_UNIDENTIFIED_FRAGMENT);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unidentified Fragment");
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch the layout in the phone widget.
     */
    private void switchFragments() {
        TraceLog.entryLog();
        String tag = getChildFragmentManager().getBackStackEntryAt(getChildFragmentManager()
                .getBackStackEntryCount() - PhoneHmiConstants.DEFAULT_INDEX_ONE).getName();
        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_SWITCH_FRAGMENT, tag);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, tag + "Fragment switched");
        switch (tag) {
            case TAG_DEFAULT_FRAGMENT : {
                //Do nothing
                break;
            }
            case TAG_RECENT_FRAGMENT : {
                removeBackgroundImage();
                addFavoriteWidgetFragment();
                break;
            }
            case TAG_FAVORITE_FRAGMENT : {
                //Check active Call status
                removeBackgroundImage();
                addRecentWidgetFragment();
                break;
            }
            default: {
                sLogUtility.info(PhoneHmiLogIds
                        .PHONE_HMI_PHONE_WIDGET_UNIDENTIFIED_SWITCH_FRAGMENT);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unidentified Fragment");
                break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Phone MainActivity.
     * @param extra : Flag to identify source of intent
     * @param bundle : bundle instance
     */
    public void launchActivity(Context context, String extra, Bundle bundle) {
        TraceLog.entryLog();

        //create intent to send broadcast
        Intent intent = new Intent();
        intent.setAction(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
        intent.putExtra(extra, bundle);
        createExplicitFromImplicitIntent(context, intent, bundle);

        //Invoke activity
        Intent activityIntent =  context.getPackageManager()
                .getLaunchIntentForPackage(
                        PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
        context.startActivity(activityIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initiate call to the selected number.
     * @param number : Contact number.
     */
    public void dialNumber(String number) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PWF_DIAL_NUMBER, number);
        String deviceId = mDeviceDetailsPresenter.getActivePhone();
        List<DeviceData> mDeviceList = mDeviceDetailsPresenter
                .getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
        if (mDeviceList != null && !mDeviceList.isEmpty()) {
            sLogUtility.info(PhoneHmiLogIds.PH_PWF_DIAL_NUMBER_DEVICE_LIST, mDeviceList.size());
            DeviceData currentDevice = mDeviceDetailsPresenter.getDeviceConnectionStatus(deviceId);
            int hfPConnectionStatus = currentDevice.getProfileMap().get(PhoneHmiConstants
                    .KEY_HFP_PROFILE);
            if (hfPConnectionStatus == BluetoothProfile.STATE_CONNECTED) {
                mDeviceDetailsPresenter.userConnectedDevices(deviceId, true);
                mCallDetailsPresenter.dial(number, deviceId);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .PHONE_HMI_PHONE_WIDGET_EMPTY_DEVICE_LIST);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " mDeviceList is empty");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to invoked when services are successfully bonded.
     */
    @Override
    public void onBindSuccess() {
        TraceLog.entryLog();
        setDefaultDetails(mDefaultTab);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set service reference.
     */
    @Override
    public void onRebindSuccess() {
        TraceLog.entryLog();
        // DO Nothing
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
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                PhoneHmiConstants.DEFAULT_INDEX_ZERO);

        if (resolveInfoList == null || resolveInfoList.size() != PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            sLogUtility.info(PhoneHmiLogIds
                    .PHONE_HMI_PHONE_WIDGET_NO_RECEIVERS);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No Receivers found");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtra(PhoneHmiConstants.EXTRA_WIDGET, bundle);
                explicitIntent.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                context.sendBroadcast(explicitIntent);
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Overridden function used to get the call details of current call.
     * @param callDataList : Current call data list.
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        loadScreen(callDataList);
        TraceLog.exitLog();

    }

    /**
     * @brief Overridden function used to notify the call duration changes
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        TraceLog.entryLog();

        sLogUtility.info(PhoneHmiLogIds.PH_PWF_UPDATE_CALL_DURATION,
                PhoneHmiConstants.EMPTY_SPACE + duration);

        sLogUtility.info(PhoneHmiLogIds.PH_PWF_UPDATE_CALL_DURATION_CALLID, callId);

        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            mSingleCallFragment.updateCallDuration(callId, duration);
        } else if (mMultiCallWidgetFragment != null && mMultiCallWidgetFragment.getActiveStatus()) {
            mMultiCallWidgetFragment.updateCallDuration(callId, duration);
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .PHONE_HMI_PHONE_WIDGET_CALL_DURATION_SCREEN_NOT_ACTIVE);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "Both single and multi call screens have no call duration changes");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PWF_UPDATE_CALL_AUDIO_TRANSFER_CHANGE,
                state);
        sLogUtility.info(PhoneHmiLogIds.PH_PWF_UPDATE_CALL_AUDIO_TRANSFER_CHANGE_DEVICE,
                deviceId);
        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            mSingleCallFragment.callAudioTransferStatusChanged(deviceId, state);
        } else if (mMultiCallWidgetFragment != null && mMultiCallWidgetFragment.getActiveStatus()) {
            mMultiCallWidgetFragment.callAudioTransferStatusChanged(deviceId, state);
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .PHONE_HMI_PHONE_WIDGET_AUDIO_TRANSFER_SCREEN_NOT_ACTIVE);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "Both single and multi call screens have no audio transfer changes");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        TraceLog.entryLog();
        if (mSingleCallFragment != null && mSingleCallFragment.getActiveStatus()) {
            mSingleCallFragment.callMuteStatusChanged(micMuteStatus);
        } else if (mMultiCallWidgetFragment != null && mMultiCallWidgetFragment.getActiveStatus()) {
            mMultiCallWidgetFragment.callMuteStatusChanged(micMuteStatus);
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .PHONE_HMI_PHONE_WIDGET_CALL_MUTE_SCREEN_NOT_ACTIVE);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "Both single and multi call screens have no mute status changes");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief The function is to remove the view.
     * @param callDataList : View class object to be removed
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        TraceLog.entryLog();
        loadScreen(callDataList);
        TraceLog.exitLog();

    }

    /**
     * @brief Overridden function used for close PU0047 popup.
     */
    @Override
    public void closePU0047Popup() {
        //Do nothing
    }

    /**
     * @brief Overridden function used to end call and dial Popup
     */
    @Override
    public void closeEndCallAndDialPopup() {
        //Do nothing
    }

    /**
     * @brief Function used to notify to close end call and dial popup.
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        //Do Nothing
    }

    /**
     * @brief Method used to switch to call tab.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void switchToCallTab(List<CallData> callDataList) {
        TraceLog.entryLog();
        loadScreen(callDataList);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to enable shortcut calls.
     * @param deviceId : Contains device id
     */
    @Override
    public void isShortcutEnable(String deviceId) {
        //Do nothing
    }

    /**
     * @brief Overridden function used to reset the phone tab.
     */
    @Override
    public void resetPhoneTab() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " resetPhoneTab() called in phonewidgetfragment");
        setDefaultDetails(mDefaultTab);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to send incoming call status to the view.
     * @param callData : Contains the Incoming call details
     * @param incomingStatus : Contains the call status used to check whether it is an Incoming call
     */
    @Override
    public void incomingCallStatusChanged(CallData callData, boolean incomingStatus) {
        TraceLog.entryLog();
        if (callData != null && callData.toString() != null) {
            sLogUtility.info(PhoneHmiLogIds.PH_PWF_INCOMING_CALL_STATUS_CHANGE_CALLDATA,
                    callData.toString());
        }
        sLogUtility.info(PhoneHmiLogIds.PH_PWF_INCOMING_CALL_STATUS_CHANGE_STATUS,
                incomingStatus);
        Iterator<IPhoneView> iterator = mPhoneViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneView phoneView = iterator.next();
            if (phoneView != null) {
                phoneView.incomingCallStatusChanged(callData, incomingStatus);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PWF_ICSC_PHONE_VIEW_NULL);
            }
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Function used to handle device disconnection.
     * @param deviceId : Id of a particular device.
     */
    @Override
    public void onDisconnected(String deviceId) {
        //Do Nothing
    }

    /**
     * @brief Function used to handle device connection.
     */
    @Override
    public void onConnected() {
        //Do Nothing

    }

    /**
     * @brief Function used to handle tab enable and disable states
     */
    @Override
    public void changeTabEnableStatus() {
        //Do Nothing
    }

    /**
     * @brief Overridden method to notify voice recognition status
     * @param vrStatus : Voice recognition status.1 if voice recognition starts else 0.
     */
    @Override
    public void voiceRecognitionStatusChanged(int vrStatus) {
        //Do Nothing

    }

    /**
     * @brief Function used to display the screen based on the call data list.
     * @param callDataList : Contains the call detail list
     */
    private void loadScreen(List<CallData> callDataList) {
        TraceLog.entryLog();
        mWidgetHeaderFragment = (WidgetHeaderFragment) getChildFragmentManager()
                .findFragmentByTag(TAG_HEADER_FRAGMENT);
        if (mWidgetHeaderFragment != null) {
            mWidgetHeaderFragment.setTitle((PhoneUtilities.getResourceString(getContext(),
                    PhoneStringConstants.PhoneWidget.HEADER_CALL)));
            addHeaderFragment(mWidgetHeaderFragment);

        }
        //CACDF-80812 crash issue resolved
        if (isAdded()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            if (callDataList != null && !callDataList.isEmpty()) {
                int callCount = PhoneUtilities.getCallCount(callDataList);
                sLogUtility.info(PhoneHmiLogIds
                        .PHONE_HMI_PHONE_WIDGET_LOAD_SCREEN_CALL_COUNT, callCount);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount " + callCount);
                if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE) {
                    if (!mSingleCallFragment.getActiveStatus()) {
                        fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, mSingleCallFragment,
                                TAG_SINGLE_CALL_FRAGMENT)
                                .commitAllowingStateLoss();
                        fragmentTransaction.addToBackStack(TAG_SINGLE_CALL_FRAGMENT);
                        mSingleCallFragment.setCallData(callDataList);
                    } else {
                        mSingleCallFragment.setCallData(callDataList);
                        mSingleCallFragment.refreshScreen();
                        sLogUtility.info(PhoneHmiLogIds
                                .PHONE_HMI_PHONE_WIDGET_SINGLE_CALL_FRAGMENT_ADDED);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "SingleCallFragment is already added in stage");
                    }
                } else if (callCount > PhoneHmiConstants.CALL_COUNT_SINGLE) {
                    if (!mMultiCallWidgetFragment.getActiveStatus()) {
                        mSingleCallFragment.setActiveStatus(false);
                        fragmentTransaction.replace(R.id.frame_layout_widget_content_parent, mMultiCallWidgetFragment,
                                TAG_MULTI_CALL_FRAGMENT)
                                .commitAllowingStateLoss();
                        fragmentTransaction.addToBackStack(TAG_MULTI_CALL_FRAGMENT);
                        mMultiCallWidgetFragment.setCallData(callDataList);

                    } else {
                        mMultiCallWidgetFragment.setCallData(callDataList);
                        mMultiCallWidgetFragment.refreshScreen();
                        sLogUtility.info(PhoneHmiLogIds
                                .PHONE_HMI_PHONE_WIDGET_MULTI_CALL_FRAGMENT_ADDED);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "MultiCallFragment is already added in stage");
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call count is less than one");
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PWF_LS_CALL_DATA_LIST_VALUE_NULL_OR_EMPTY);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList value is null or empty");
                setDefaultDetails(mDefaultTab);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "Widget is not added");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_WIDGET_FRAGMENT_IS_NOT_ADDED);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method is used for handling the supported profile list change event
     *        from service.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onSupportedProfileListChanged(@NonNull DeviceData deviceData) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(@NonNull String deviceId, @NonNull int hfpStatus) {
        if (deviceId != null && deviceId.equals(mDeviceDetailsPresenter.getActivePhone())) {
            if (PhoneHmiConstants.FUNCTION_STATE_DISCONNECT == hfpStatus
                    || PhoneHmiConstants.FUNCTION_STATE_CONNECT == hfpStatus) {
                setDefaultDetails(mDefaultTab);
            }
        }
    }

    /**
     * @brief This method will be invoked when PBAP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param pbapStatus : PBAP status.
     */
    @Override
    public void onPbapConnectionStatusChanged(@NonNull String deviceId, @NonNull int pbapStatus) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when A2dp connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param a2dpStatus : A2dp status.
     */
    @Override
    public void onA2dpConnectionStatusChanged(String deviceId, int a2dpStatus) {
        // Do nothing.

    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param avrcpStatus : AVRCP status.
     */
    @Override
    public void onAvrcpConnectionStatusChanged(String deviceId, int avrcpStatus) {
        // Do nothing.

    }

    /**
     * @brief This method will be invoked when Projection connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param projectionStatus : Projection status.
     * @param profileType : Type of Projection used.
     */
    @Override
    public void onProjectionConnectionStatusChanged(String deviceId, int projectionStatus, int
            profileType) {
        // Do nothing.
    }

    /**
     * @brief Method to notify Bluetooth device capabilities changed.
     * @param deviceId : Device MAC address.
     */
    @Override
    public void onBtDeviceCapabilitiesChanged(String deviceId) {
        // Do nothing
    }

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) {
        //do nothing.
    }

    /**
     * @brief Method to notify any change in vehicle power state
     * @param powerState : represents the newly changed power state
     */
    @Override
    public void onPowerStatusChanged(int powerState) {
        //Do nothing
    }

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : Deleted Device Data .
     */
    @Override
    public void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        //Do nothing.
    }

    /**
     * @brief Function to set image background of widget for single call
     * @param backgroundImage : Background image to be set for single call in widget
     */
    @Override
    public void displayBackgroundImageSingleCall(@Nullable Bitmap backgroundImage) {
        sLogUtility.info(PhoneHmiLogIds
                .PHONE_HMI_PHONE_WIDGET_ADDING_BG_FOR_SINGLE_CALL);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "adding widget background for single call");
        mWidgetSingleCallerImage.setVisibility(View.VISIBLE);
        mWidgetSingleCallerImage.setImageBitmap(backgroundImage);
        mHeader.setBackgroundColor(Color.TRANSPARENT);
        mWidgetMultiCallBackground.setVisibility(View.GONE);
    }

    /**
     * @brief Function to set image background of widget for single call
     * @param bgImageActive : Background image to be set for active area of widget in multi call
     * @param bgImageHold   : Background image to be set for hold area of widget in multi call
     */
    @Override
    public void displayBackgroundImageMultiCall(@Nullable Bitmap bgImageActive, @Nullable Bitmap bgImageHold) {
        sLogUtility.info(PhoneHmiLogIds
                .PHONE_HMI_PHONE_WIDGET_ADDING_BG_FOR_MULTI_CALL);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "adding widget background for multi call");
        mWidgetSingleCallerImage.setVisibility(View.GONE);
        mHeader.setBackgroundColor(Color.TRANSPARENT);
        mWidgetMultiCallBackground.setVisibility(View.VISIBLE);
        mWidgetMultiActiveCallBackground.setImageBitmap(bgImageActive);
        if (bgImageHold != null) {
            mWidgetMultiHoldCallBackground.setImageBitmap(bgImageHold);
        } else {
            mWidgetMultiHoldCallBackground.setImageDrawable(null);
            mWidgetMultiHoldCallBackground.setBackground(PhoneUtilities.getDrawableResource(getContext(),
                    PhoneDrawableConstants.BACKGROUND_SECONDARY_SELECTOR));
        }
    }

    /**
     * @brief Function to remove image background
     */
    @Override
    public void removeBackgroundImage() {
        sLogUtility.info(PhoneHmiLogIds
                .PHONE_HMI_PHONE_WIDGET_REMOVE_BG);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "removing widget background");
        mWidgetSingleCallerImage.setVisibility(View.GONE);
        mHeader.setBackground(PhoneUtilities.getDrawableResource(getContext(),
                PhoneDrawableConstants.BACKGROUND_SECONDARY_SELECTOR));
        mWidgetMultiCallBackground.setVisibility(View.GONE);
        mWidgetSingleCallerImage.setImageDrawable(null);
        mWidgetMultiActiveCallBackground.setImageDrawable(null);
        mWidgetMultiHoldCallBackground.setImageDrawable(null);

    }

    /**
     * @brief Function used to handle onResume
     */
    private void handleOnResume() {
        TraceLog.entryLog();
        setDefaultDetails(mDefaultTab);
        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for PhoneWidgetFragment instance
         */
        private final WeakReference<PhoneWidgetFragment> mPhoneWidgetFragment;

        /**
         * @brief Constructor
         * @param phoneWidgetFragment : PhoneWidgetFragment instance
         */
        public OnResumeHandler(PhoneWidgetFragment phoneWidgetFragment) {
            mPhoneWidgetFragment = new WeakReference<>(phoneWidgetFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            PhoneWidgetFragment phoneWidgetFragmentInstance = mPhoneWidgetFragment.get();
            if (phoneWidgetFragmentInstance == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneWidgetFragment instance is null");
                sLogUtility.warn(PhoneHmiLogIds.PWF_HM_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            sLogUtility.info(PhoneHmiLogIds.PH_PWF_ORH_HANDLE_MESSAGE_TYPE, type);
            if (type == ON_RESUME) {
                phoneWidgetFragmentInstance.handleOnResume();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Unhandled type");
                sLogUtility.warn(PhoneHmiLogIds.PWF_HM_UNHANDLED_TYPE);
            }
            TraceLog.exitLog();
        }
    }
}



