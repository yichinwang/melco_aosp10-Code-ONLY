/**
 * @file        WiFiDetailsFragment.java
 * @brief       Class used to handle WiFi.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.CAMPAIGN_STATUS_CODE;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_AP_ENABLED;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_STA_DISABLED;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_STA_ENABLED;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WIFI_DISABLED_INTENT;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WIFI_ENABLED_INTENT;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteException;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.wificlientsettings.R;
import com.mitsubishielectric.ahu.app.wificlientsettings.WifiClientSettingsActivity;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientData;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWifiClientPopupPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WifiClientPopupPresenter;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.commoncomponents.view.QView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.Objects;

/**
 * @brief Class used to handle WiFi related functionality and screen changes.
 */
public class WiFiDetailsFragment extends Fragment implements CompoundButton.OnCheckedChangeListener,
        IWiFiDetailsView, View.OnClickListener, ICloseListener, IExternalInputKeyView {

    /**
     * Instance of IWifiClientPopupPresenter.
     */
    protected IWifiClientPopupPresenter mPopupServicePresenter;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Ui components
     */
    private CheckBox mCheckSoftwareDownload;
    private Button mBtnScanOption;
    private TextView mTxtScanStatusMessage;
    private Button mBtnStopScan;
    private ImageView mImgClose;
    private LinearLayout mImageViewScanningClose;
    private LinearLayout mScanningLayout;
    private TextView mScanningPopupTitle;
    private TextView mTextViewTitle;
    private TextView mTextViewEnableWifi;
    private FrameLayout mFrame;
    private RelativeLayout mCheckboxLayout;
    private RelativeLayout mImgCloseLayout;
    private LinearLayout mMainLayout;
    private QView mQview;

    /**
     * stores the close button click status.
     */
    private boolean mCloseButtonClickStatus = false;

    /**
     * Stores the context
     */
    private Context mContext;

    /**
     * Instance of IWiFiDetailsPresenter
     */
    private IWiFiDetailsPresenter mWiFiDetailsPresenter;

    /**
     * Instance of ICloseListener
     */
    private ICloseListener mCloseListener;

    /**
     * Instance of device screen size
     */
    private boolean mScreenSize;

    /**
     * Instance of 10.1P device screen size
     */
    private boolean mIsTenpointOneP;

    /**
     * Variable to denote whether user pressed Stop scan button from scanning screen.
     */
    private boolean mIsStopBtnPressed = false;

    /**
     * Instance of Checkbox checked status.
     */
    private boolean mIsChecked;

    /**
     *  Instance of WifiClientSettingsDriverDistractionPopup
     */
    private WifiClientSettingsDriverDistractionPopup mWifiClientSettingsDriverDistractionPopup;

    /**
     * Member variable for listening call backs from WifiMode Call.
     */
    private IWifiModeCallback mWifiModeCallback = new IWifiModeCallback.Stub() {

        @Override
        public void onApStateChanged(int status) throws RemoteException {
            mLogUtility.info(WifiClientSettingsLogIds.WC_WIFIDETAILFRAGMENT_ONAPSTATECHANGED,
                    "onApStateChanged",
                    WifiClientSettingsHmiConstants.TAG + "onApStateChanged:" + status);
            switch (status) {
                case WC_STA_DISABLED:
                    mLogUtility.info(WifiClientSettingsLogIds.WC_WIFIDETAILFRAGMENT_ONAPSTATECHANGED,
                            "onApStateChanged",
                            WifiClientSettingsHmiConstants.TAG
                                    + "WiFiDetailsFragment onApStateChanged WIFI AP DISABLED");
                    break;
                case WC_AP_ENABLED:
                    mLogUtility.info(WifiClientSettingsLogIds.WC_WIFIDETAILFRAGMENT_MODETOHOST_SUCCESSFULL);
                    break;
                default:
                    break;

            }
        }

        @Override
        public void onStaStateChanged(int status) throws RemoteException {
            mLogUtility.info(WifiClientSettingsLogIds.WC_WIFIDETAILFRAGMENT_ONSTASTATECHANGED,
                    "onStaStateChanged",
                    WifiClientSettingsHmiConstants.TAG + "onStaStateChanged:" + status);
            switch (status) {
                case WC_STA_ENABLED:
                    mLogUtility.info(WifiClientSettingsLogIds.WC_WIFIDTLFRAG_MODTOCLNT_SCSSFULL_STA_ENBLD);
                    break;
                case WC_STA_DISABLED:
                    mLogUtility.info(WifiClientSettingsLogIds.WC_WIFIDTLFRAG_MODTOCLNT_SCSSFULL_STA_DISBLD,
                            WifiClientSettingsHmiConstants.TAG
                                    + "WiFiDetailsFragment onStaStateChanged WIFI DISABLED ");
                    break;
                default:
                    break;

            }
        }
    };


    /**
     *  Default Constructor
     */
    public WiFiDetailsFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *     view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View: Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mContext = this.getContext();
        mWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        mWiFiDetailsPresenter.initialize(mContext);
        mPopupServicePresenter = WifiClientPopupPresenter.getInstance();
        mPopupServicePresenter.initialize(mContext);
        mWiFiDetailsPresenter.addView(this);
        mIsTenpointOneP = WifiClientSettingsUtilities.isTenPointOneP(mContext);
        mScreenSize = WifiClientSettingsUtilities.isEightPointFourOrTenPointOneVariant(mContext);
        View view = inflater.inflate(R.layout.fragment_wifi_details, container, false);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This Overridden function is called when the view is created.
     *     view.
     * @param view : View for the fragment's UI
     * @param bundle : saved state of the view
     */
    @Override
    public void onViewCreated(@NonNull View view, Bundle bundle) {
        TraceLog.entryLog();
        mCheckSoftwareDownload = view.findViewById(R.id.check_box_wifi_switch);
        Drawable drawable = WifiClientSettingsUtilities.getResourceImageDrawable(getContext(),
                hmi.common.resources.R.drawable.ic_checkbox_off_64);
        mCheckSoftwareDownload.setButtonDrawable(drawable);

        mBtnScanOption = view.findViewById(R.id.button_refresh);
        mLogUtility.info(WifiClientSettingsLogIds.WC_SCREENSIZE);
        mLogUtility.info(WifiClientSettingsLogIds.WC_SCREENSIZE,
                "WC_Screensize" + mScreenSize,
                "WC_Screensize" + mScreenSize);
        mTxtScanStatusMessage = view.findViewById(R.id.text_view_scan_status);
        if (mScreenSize) {
            if (mIsTenpointOneP) {
                // Do Nothing
            } else {
                mBtnStopScan = view.findViewById(R.id.button_scanning_refresh);
                mImageViewScanningClose = view.findViewById(R.id.linear_layout_image_close1);
                mImageViewScanningClose.setOnClickListener(this);
                mBtnStopScan.setOnClickListener(this);
                mBtnStopScan.setText(WifiClientSettingsUtilities
                        .getResourceString(mContext, WifiClientSettingsStringConstants
                                .STOP_SCAN_BTN));
            }
        } else {
            //Do Nothing
        }

        mMainLayout = view.findViewById(R.id.mainLayout);
        mImgCloseLayout = view.findViewById(R.id.layout_image_close);
        mScanningLayout = view.findViewById(R.id.scanningLayout);
        mFrame = view.findViewById(R.id.frame_layout_wifi_child_fragment);
        mCheckboxLayout = view.findViewById(R.id.checkbox_layout);

        mBtnScanOption = view.findViewById(R.id.button_refresh);
        mTextViewTitle = view.findViewById(R.id.text_view_title_wifi_client_settings);
        mTextViewEnableWifi = view.findViewById(R.id.text_view_enable_wifi);
        mQview = view.findViewById(R.id.qview_mask);

        if (mScreenSize) {
            mScanningPopupTitle = view.findViewById(R.id.text_view_scanning_popup_title);
        } else {
            //Do Nothing
        }

        mCheckSoftwareDownload.setOnCheckedChangeListener(this);
        mMainLayout.setOnClickListener(this);
        mImgCloseLayout.setOnClickListener(this);
        mBtnScanOption.setOnClickListener(this);
        mQview.setOnClickListener(this);
        setUiComponents();
        loadFragment(WifiClientSettingsHmiConstants.ScreenId.SCREEN_ID_WIFI_MESSAGE);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to fetch changed wifi list.
     * @param wiFiList : list of available wifi networks.
     */
    @Override
    public void availableWiFiListChanged(List<WiFiData> wiFiList) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_SCANNINGLAYOUT_GONE_ONAVAILABLEWIFILISTCHANGED,
                WifiClientSettingsHmiConstants.TAG
                        + "Detail frag: availableWiFiListChanged");
        if (mWiFiDetailsPresenter.isSoftwareDownloadsOverWifiEnabled()) {
            Drawable drawable = WifiClientSettingsUtilities.getResourceImageDrawable(getContext(),
                    hmi.common.resources.R.drawable.ic_checkbox_on_64);
            mCheckSoftwareDownload.setButtonDrawable(drawable);
            mBtnScanOption.setText(WifiClientSettingsUtilities
                    .getResourceString(mContext, WifiClientSettingsStringConstants
                            .REFRESH_BTN));
            mScanningLayout.setVisibility(View.GONE);
            mLogUtility.info(WifiClientSettingsLogIds.WC_SCANNINGLAYOUT_GONE_ONAVAILABLEWIFILISTCHANGED);
            mFrame.setVisibility(View.VISIBLE);
            mBtnScanOption.setEnabled(true);
        } else {
            Drawable drawable = WifiClientSettingsUtilities.getResourceImageDrawable(getContext(),
                    hmi.common.resources.R.drawable.ic_checkbox_off_64);
            mCheckSoftwareDownload.setButtonDrawable(drawable);
            mBtnScanOption.setEnabled(false);
            mLogUtility.info(WifiClientSettingsLogIds.WC_DISABLE,
                    "Software downloads over wifi is disabled",
                    WifiClientSettingsHmiConstants.TAG + " Software downloads over wifi is disabled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to show the connection delay popup
     */
    @Override
    public void showConnectionDelayPopUp() {
        TraceLog.entryLog();
        if (!mPopupServicePresenter.isShowing(WifiClientSettingsHmiConstants.POPUP_WC_DELAY_POPUP)) {
            ConnectionDelayPopUp connectionDelayPopUp = new ConnectionDelayPopUp(mContext);
            connectionDelayPopUp.show(new WifiClientData());
            mLogUtility.info(WifiClientSettingsLogIds.WC_SHOWING_CONNECTION_DELAY_POPUP);
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_CONNECTION_DELAY_POPUP_ALREADY_SHOWING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The method to getting changed wifi status.
     * @param wifiEnableStatus : wifi enable status.
     */
    @Override
    public void onWiFiEnableStatusChanged(boolean wifiEnableStatus) {
        TraceLog.entryLog();
        if (!wifiEnableStatus && mCloseButtonClickStatus && mCloseListener != null) {
            mCloseListener.onClose();
            mWiFiDetailsPresenter.onExitApplication();
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILFRAGMENT_ONWIFISTATUSCHANGED,
                    "mWifiEnablestatus " + wifiEnableStatus + "  mCloseButtonClickStatus " + mCloseButtonClickStatus,
                    WifiClientSettingsHmiConstants.TAG + " mWifiEnablestatus "
                            + wifiEnableStatus + "  mCloseButtonClickStatus " + mCloseButtonClickStatus);
            if (wifiEnableStatus && !mIsStopBtnPressed) {
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILFRAGMENT_ONWIFISTATUSCHANGED_CNDTN_MET,
                        WifiClientSettingsHmiConstants.TAG + "onWiFiEnableStatusChanged conditions met"
                                + mIsStopBtnPressed);
                mWiFiDetailsPresenter.startWiFiScan();
            } else {
                mLogUtility.info(WifiClientSettingsLogIds
                                .WCMANAGER_WIFIDETAILFRAGMENT_ONWIFISTATUSCHANGED_CNDTN_NOT_MET,
                        WifiClientSettingsHmiConstants.TAG
                                + "onWiFiEnableStatusChanged conditions not met "
                                + mIsStopBtnPressed);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify wifi start scanning.
     */
    @Override
    public void wiFiScanStarted() {
        TraceLog.entryLog();
        if (mIsChecked && !mIsStopBtnPressed) {
            mLogUtility.info(WifiClientSettingsLogIds.WC_SCANNINGLAYOUT_SHOWING_ONWIFISCANSTARTED,
                    WifiClientSettingsHmiConstants.TAG + "Detail frag: Scanning started by WifiManager "
                            + mIsStopBtnPressed);
            mTxtScanStatusMessage.setText(WifiClientSettingsUtilities
                    .getResourceString(mContext, WifiClientSettingsStringConstants
                            .WIFI_SCANNING_MESSAGE));
            mScanningLayout.setVisibility(View.VISIBLE);
            mFrame.setVisibility(View.GONE);
            mLogUtility.info(WifiClientSettingsLogIds.WC_SCANNINGLAYOUT_SHOWING_ONWIFISCANSTARTED);
            mBtnScanOption.setText(WifiClientSettingsUtilities
                    .getResourceString(mContext, WifiClientSettingsStringConstants
                            .STOP_SCAN_BTN));
            mBtnScanOption.setEnabled(true);
            loadFragment(WifiClientSettingsHmiConstants.ScreenId.SCREEN_ID_WIFI_LIST);
            mLogUtility.info(WifiClientSettingsLogIds.WC_WIFI_SCAN_STARTED);
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_NOT_SCANNING_CHECKBOX_IS_DISABLED_ONWIFISCANSTARTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_WIFIDETAILFRAGMENT_VEHICLEMOTIONSTATECHANGED,
                " DD status:" + state,
                WifiClientSettingsHmiConstants.TAG + " DD status:" + state);
        if (state == ERestrictionState.RESTRICTED) {
            hideKeyboard();
            if (!mPopupServicePresenter.isShowing(WifiClientSettingsHmiConstants.POPUP_WC_DRIVER_DISTRACTION)) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_DDPOPUP_NOT_SHOWING);

                // Show Driver Distraction Popup
                if (mWifiClientSettingsDriverDistractionPopup == null) {
                    mLogUtility.info(WifiClientSettingsLogIds
                            .WC_VEHICLEMOTIONSTATECHANGED_RESTRICTED_DDPOPUP_NULL);
                    mWifiClientSettingsDriverDistractionPopup = new WifiClientSettingsDriverDistractionPopup(mContext);
                    mWifiClientSettingsDriverDistractionPopup.show(new WifiClientData());
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds
                            .WC_VEHICLEMOTIONSTATECHANGED_RESTRICTED_DDPOPUP_NOTNULL);
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_DDPOPUP_ALREADY_SHOWING);
            }
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_WDF_VEHICLEMOTIONSTATECHANGED_NON_REST,
                    " DD status:" + state,
                    WifiClientSettingsHmiConstants.TAG
                            + "onVehicleMotionStateChanged WifiDetailFragment:NON restricted");
            if (mPopupServicePresenter.isShowing(WifiClientSettingsHmiConstants.POPUP_WC_DRIVER_DISTRACTION)) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_DDPOPUP_SHOWING_ON_NOT_RESTRICTED);

                //Dismiss Driver Distraction Popup
                if (mWifiClientSettingsDriverDistractionPopup != null) {
                    mLogUtility.info(WifiClientSettingsLogIds
                            .WC_VEHICLEMOTIONSTATECHANGED_NOTRESTRICTED_DDPOPUP_NOTNULL);
                    mWifiClientSettingsDriverDistractionPopup.dismissPopup();
                    mWifiClientSettingsDriverDistractionPopup = null;
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds
                            .WC_VEHICLEMOTIONSTATECHANGED_NOTRESTRICTED_DDPOPUP_NULL);
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_DDPOPUP_NOT_SHOWING_ON_NOT_RESTRICTED);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The method used to check whether its from details view.
     */
    @Override
    public boolean isFromDetailsView() {
        return true;
    }

    @Override
    public void onStop() {
        super.onStop();
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_DETAILS_FRAG_ONSTOP);
        hideKeyboard();
        mWiFiDetailsPresenter.unbindService(mContext);
        WifiClientPopupPresenter.getInstance().removeAllPopup();
        mWiFiDetailsPresenter.removeDelayPopupHandler();
        mWiFiDetailsPresenter.removeUnauthorizednetwork();
        TraceLog.exitLog();
    }

    /**
     * @brief: This override function is called when the Fragment is visible to the user.
     */
    @Override
    public void onStart() {
        super.onStart();
        mLogUtility.info(WifiClientSettingsLogIds.WC_DETAILS_FRAG_ON_START);
        if (mWiFiDetailsPresenter != null) {
            mWiFiDetailsPresenter.initializeDdService(mContext);
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_DETAILS_PRESENTER_NULL_IN_FRAG_ON_START);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mWiFiDetailsPresenter.addEikView(this);
        mWiFiDetailsPresenter.subscribeHkBackBtn();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC DetailsFrag onResume()->subscribeHkBackBtn",
                WifiClientSettingsHmiConstants.TAG + "WC DetailsFrag onResume()->subscribeHkBackBtn");
        TraceLog.exitLog();
    }

    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        mWiFiDetailsPresenter.unSubscribeHkBackBtn();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC DetailsFrag onPause->unSubscribeHkBackBtn",
                WifiClientSettingsHmiConstants.TAG + "WC DetailsFrag onPause->unSubscribeHkBackBtn");
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *     the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        mWiFiDetailsPresenter.removeView(this);
        super.onDestroyView();
        mLogUtility.info(WifiClientSettingsLogIds.WC_DETAILS_FRAG_ON_DESTROY_VIEW);
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS, " WC WIFI Detail onDestroyView",
                WifiClientSettingsHmiConstants.TAG + "WC WIFI Detail onDestroyView");
        mWiFiDetailsPresenter.onExitApplication();
        mPopupServicePresenter.unbindPopupService(mContext);
        mWiFiDetailsPresenter.unbindIsmConnection(mContext);
        mPopupServicePresenter.clearPopupInstance();
        TraceLog.exitLog();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_DETAILS_FRAG_ONDESTROY,
                WifiClientSettingsHmiConstants.TAG + "Wifi Details Fragment onDestroy");
        TraceLog.exitLog();
    }

    /**
     * @brief The method to dismiss Connection Delay Popup
     */
    @Override
    public void dismissConnectionDelayPopup() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_DISMISSING_CONNECTION_DELAY_POPUP);
        WifiClientPopupPresenter.getInstance()
                .dismissPopup(WifiClientSettingsHmiConstants.POPUP_WC_DELAY_POPUP);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for notifying connection failure on incorrect
     *     password entry.
     */
    @Override
    public void onConnectionFailure() {
        TraceLog.entryLog();
        WifiClientPopupPresenter mWifiClientPopupPresenter = (WifiClientPopupPresenter) WifiClientPopupPresenter
                .getInstance();
        mLogUtility.info(WifiClientSettingsLogIds.WDF_SHOW_POPUP_ON_CONNECTION_FAILURE);
        if (!mWifiClientPopupPresenter.isShowing(WifiClientSettingsHmiConstants.POPUP_WC_INCORRECT_PASSWORD)) {
            IncorrectPasswordPopup incorrectPasswordPopup = new IncorrectPasswordPopup(mContext);
            incorrectPasswordPopup.show(new WifiClientData());
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WDF_INCORRECT_POPUP_ALREADY_SHOWING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to check whether wifi authenticating ongoing or not
     * @param status : Status of wifi authenticating
     */
    @Override
    public void isAuthenticatingOngoing(boolean status) {
        TraceLog.entryLog();
        // Do Nothing.
        TraceLog.exitLog();
    }

    @Override
    public void onIsmSystemStateChangedtoTimed() {
        TraceLog.entryLog();
        mWiFiDetailsPresenter.startTimerToUserInteraction();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used to set click listeners for Ui components.
     * @param buttonView : Instance of CompoundButton
     * @param isChecked : Checked status
     */
    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        TraceLog.entryLog();
        mIsChecked = isChecked;
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_DETAILS_FRAG_ONCHECKED_CHANGED,
                WifiClientSettingsHmiConstants.TAG + " onCheckedChanged isChecked: "
                        + isChecked);
        if (buttonView.getId() == R.id.check_box_wifi_switch) {
            mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_DETAILS_FRAG_ONCHECKED_CHANGED_RSHDLD,
                    WifiClientSettingsHmiConstants.TAG
                            + "UserInteraction_WiFiDetailsFragment onCheckedChanged reschedule");
            mWiFiDetailsPresenter.setSoftwareDownloadsOverWifiStatus(isChecked);
            Intent newIntent = new Intent();
            if (isChecked) {
                newIntent.setAction(WIFI_ENABLED_INTENT);
                newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                if (getContext() != null) {
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_DETAILS_FRAG_ONCHECKED_CHANGED_NOT_NULL,
                            WifiClientSettingsHmiConstants.TAG
                                    + "onCheckedChanged getContext() not null");
                    getContext().sendBroadcast(newIntent);
                } else {
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_DETAILS_FRAG_ONCHECKED_CHANGED_NULL,
                            WifiClientSettingsHmiConstants.TAG
                                    + "onCheckedChanged getContext() null");
                }
                mLogUtility.info(WifiClientSettingsLogIds.WC_ENABLE,
                        "WifiClient Enable ",
                        WifiClientSettingsHmiConstants.TAG + " WifiClient Enable ");
                Drawable drawable = WifiClientSettingsUtilities.getResourceImageDrawable(getContext(),
                        hmi.common.resources.R.drawable.ic_checkbox_on_64);
                mCheckSoftwareDownload.setButtonDrawable(drawable);
                if (mWiFiDetailsPresenter != null) {
                    if (mWiFiDetailsPresenter.isWiFiEnabled()) {
                        mLogUtility.warn(WifiClientSettingsLogIds
                                        .WCMANAGER_DETAILS_FRAG_ONCHECKED_WIFI_ENBLD_ALRDY_ENBLD,
                                WifiClientSettingsHmiConstants.TAG
                                        + "Not switching To Client Mode onCheckedChanged"
                                        + " when WiFiEnabled is already enabled");
                    } else {
                        if (getActivity() != null && ((WifiClientSettingsActivity) getActivity()).getBindStatus()) {
                            mLogUtility.info(WifiClientSettingsLogIds.WC_SWITCH_TO_CLIENT_MODE,
                                    "To Client Mode from Detail fragment",
                                    WifiClientSettingsHmiConstants.TAG
                                            + " To Client Mode from Detail fragment ");
                            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_DETAILS_FRAG_ONCHECKED_WIFI_OFF,
                                    WifiClientSettingsHmiConstants.TAG
                                            + "To client Mode,WIFI = OFF");
                            WifiModeInfo enableClientPermission = new WifiModeInfo(
                                    WifiModeInfo.FLAG_WIFI_AP | WifiModeInfo.FLAG_WIFI_STA,
                                    WifiModeInfo.FLAG_WIFI_STA,
                                    WifiModeInfo.FLAG_WIFI_AP | WifiModeInfo.FLAG_WIFI_STA,
                                    WifiModeInfo.FLAG_WIFI_STA);
                            mWiFiDetailsPresenter.requestSwitchWifiAdapters(enableClientPermission, mWifiModeCallback);
                        } else {
                            mLogUtility.info(WifiClientSettingsLogIds.WC_DETAIL_FRAGMENT_BIND_STATUS_FALSE);
                        }
                    }
                    if (!mIsStopBtnPressed) {
                        mScanningLayout.setVisibility(View.VISIBLE);
                        mIsStopBtnPressed = false;
                        mLogUtility.info(WifiClientSettingsLogIds.WC_SCANNINGLAYOUT_SHOWING_ONCHECKEDCHANGED,
                                "mIsStopBtnPressed: " + mIsStopBtnPressed);
                        mFrame.setVisibility(View.GONE);
                    }
                }
                mCheckboxLayout.setSelected(true);
            } else {
                newIntent.setAction(WIFI_DISABLED_INTENT);
                newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                getContext().sendBroadcast(newIntent);
                mLogUtility.info(WifiClientSettingsLogIds.WC_DISABLE,
                        "WifiClient Disable ",
                        WifiClientSettingsHmiConstants.TAG + " WifiClient Disable ");
                mWiFiDetailsPresenter.stopWiFiScan();
                switchToHostMode();
                Drawable drawable = WifiClientSettingsUtilities.getResourceImageDrawable(getContext(),
                        hmi.common.resources.R.drawable.ic_checkbox_off_64);
                mCheckSoftwareDownload.setButtonDrawable(drawable);
                mCheckboxLayout.setSelected(false);
                mScanningLayout.setVisibility(View.GONE);
                mLogUtility.info(WifiClientSettingsLogIds.WC_SCANNINGLAYOUT_GONE_ONCHECKEDCHANGED);
                mFrame.setVisibility(View.VISIBLE);
            }
            mCheckSoftwareDownload.setClickable(false);
        }
        loadFragment(WifiClientSettingsHmiConstants.ScreenId.SCREEN_ID_WIFI_MESSAGE);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is invoked when the close button is pressed
     */
    @Override
    public void onClose() {
        TraceLog.entryLog();
        if (mCloseListener != null) {
            mCloseListener.onClose();
        } else {
            // Do Nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle WiFi list clicks.
     * @param view : variable to hold view
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        switch (view.getId()) {
            case R.id.mainLayout:
                mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_DETAILS_FRAG_MAIN_LAYOUT,
                        "UserInteraction_WiFiDetailsFragment mainLayout reschedule");
                break;
            case R.id.button_refresh:
                if (checkItIsValidTouch()) {
                    mIsStopBtnPressed = false;
                    mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                    mLogUtility.warn(WifiClientSettingsLogIds.WC_TOUCH_VALIDATE_IN_ON_CLICK_OF_REFRESH_BUTTON,
                            "UserInteraction_WiFiDetailsFragment button_refresh reschedule");
                    setScanningStatus();
                } else {
                    mLogUtility.warn(WifiClientSettingsLogIds.WC_TOUCH_VALIDATE_IN_ON_CLICK_OF_REFRESH_BUTTON,
                            " isValidTouch: " + false);
                }
                break;
            case R.id.layout_image_close:
                mWiFiDetailsPresenter.cancelTimerToUserInteraction();
                mLogUtility.warn(WifiClientSettingsLogIds.WC_TOUCH_VALIDATE_IN_ON_CLICK_OF_REFRESH_BUTTON,
                        "UserInteraction_WiFiDetailsFragment layout_image_close cancel timer");
                onCloseBtnClickAction();
                break;
            case R.id.button_scanning_refresh:
                stopButtonPressed();
                break;
            case R.id.linear_layout_image_close1:
                stopButtonPressed();
                break;
            case R.id.qview_mask:
                checkMultiTouch();
                break;
            default:
                // Do Nothing
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is invoked to validate whether it is multi touch or not.
     */
    private boolean checkItIsValidTouch() {
        TraceLog.entryLog();
        boolean isValidTouch = mWiFiDetailsPresenter.isUserTouchedOnViewIsValid(SystemClock.elapsedRealtime());
        mLogUtility.info(WifiClientSettingsLogIds.WC_IS_TOUCH_VALID_IN_DETAILS_FRAGMENT,
                " isValidTouch: " + isValidTouch);
        TraceLog.exitLog();
        return isValidTouch;
    }

    /**
     * @brief This function prevents multi touch.
     */
    private void checkMultiTouch() {
        TraceLog.entryLog();
        if (checkItIsValidTouch()) {
            mCheckSoftwareDownload.setClickable(true);
            mLogUtility.info(WifiClientSettingsLogIds.WC_CHANGE_CB_STATE_IN_ONCLICK_OF_VIEW,
                    " mIsChecked: " + mIsChecked);
            if (mIsChecked) {
                mCheckSoftwareDownload.setChecked(false);
            } else {
                mCheckSoftwareDownload.setChecked(true);
            }
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_MULTITOUCH_IN_ONCLICK_OF_VIEW,
                    " mIsChecked: " + mIsChecked);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This function is invoked when the stop button is pressed
     */
    private void stopButtonPressed() {
        TraceLog.entryLog();
        mIsStopBtnPressed = true;
        mWiFiDetailsPresenter.stopWiFiScan();
        mScanningLayout.setVisibility(View.GONE);
        mFrame.setVisibility(View.VISIBLE);
        mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
        mBtnScanOption.setText(WifiClientSettingsUtilities
                .getResourceString(mContext, WifiClientSettingsStringConstants
                        .REFRESH_BTN));
        mLogUtility.info(WifiClientSettingsLogIds.WC_STOPSCAN_BUTTON_PRESSED);
        TraceLog.exitLog();
    }


    /**
     * @brief This function is invoked when the close button is pressed
     */
    private void onCloseBtnClickAction() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC DetailsFrag closeBtn Action",
                WifiClientSettingsHmiConstants.TAG + " WC DetailsFrag closeBtn Action");
        mCloseButtonClickStatus = true;
        loadFragment(WifiClientSettingsHmiConstants.ScreenId.SCREEN_ID_WIFI_MESSAGE);
        if (mCloseListener != null) {
            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
            boolean campaign = preferences.getBoolean(CAMPAIGN_STATUS_CODE, false);
            mLogUtility.info(WifiClientSettingsLogIds.WC_SET_CAMPAIGN_STATUS,
                    "Campaign" + campaign,
                    WifiClientSettingsHmiConstants.TAG + "Campaign" + campaign);
            if (campaign) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGN_STATUS_RECEIVED_TRUE,
                        "Campaign Status in onCloseBtnClickAction is true",
                        "Campaign Status in onCloseBtnClickAction is true");
            } else {
                SharedPreferences.Editor editor = preferences.edit();
                editor.putBoolean(CAMPAIGN_STATUS_CODE, false);
                editor.apply();
                switchToHostMode();
                mLogUtility.info(WifiClientSettingsLogIds.WC_SWITCH_TO_HOST_MODE_ON_CLOSE,
                        "To_HostMode_on_close",
                        WifiClientSettingsHmiConstants.TAG + " To_HostMode_on_close");
            }

            Intent cancelIntent = new Intent();
            cancelIntent.setAction("wificlientsettings_wifi_canceled");
            cancelIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
            getContext().sendBroadcast(cancelIntent);
            mLogUtility.info(WifiClientSettingsLogIds.WC_CANCELED,
                    "WifiClient Cancel ",
                    WifiClientSettingsHmiConstants.TAG + " WifiClient Cancel ");
            mCloseListener.onClose();
        }
        mWiFiDetailsPresenter.unSubscribeHkBackBtn();
        mWiFiDetailsPresenter.removeEikView(this);
        mWiFiDetailsPresenter.onExitApplication();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to switch to host mode and update the service.
     */
    private void switchToHostMode() {
        if (mWiFiDetailsPresenter != null) {
            if (getActivity() != null && ((WifiClientSettingsActivity) getActivity()).getBindStatus()) {
                WifiModeInfo enableHostPermission = new WifiModeInfo(
                        WifiModeInfo.FLAG_WIFI_AP | WifiModeInfo.FLAG_WIFI_STA,
                        WifiModeInfo.FLAG_WIFI_AP,
                        WifiModeInfo.FLAG_WIFI_AP | WifiModeInfo.FLAG_WIFI_STA,
                        WifiModeInfo.FLAG_WIFI_AP);
                mWiFiDetailsPresenter.requestSwitchWifiAdapters(enableHostPermission, mWifiModeCallback);
                mLogUtility.info(WifiClientSettingsLogIds.WC_SWITCH_TO_HOST_MODE,
                        "To Host Mode from Detail fragment",
                        WifiClientSettingsHmiConstants.TAG + " To Host Mode from Detail fragment ");
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_DETAIL_FRAGMENT_SWITCH_TO_HOST_MODE_BIND_STATUS_FALSE);
            }
        }
    }

    /**
     * @brief Function used to display child screen based on the screen id.
     * @param screenId : Integer value represents various screen id.
     */
    public void loadFragment(int screenId) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILFRAGMENT_SCREENID,
                "screenId " + screenId,
                WifiClientSettingsHmiConstants.TAG + " screenId " + screenId);
        if (isAdded()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            switch (screenId) {
                case WifiClientSettingsHmiConstants.ScreenId.SCREEN_ID_WIFI_MESSAGE:
                    mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                    mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILFRAGMENT_LNDNG_MSG,
                            WifiClientSettingsHmiConstants.TAG + "Detail frag: Loading messge fragment");
                    loadMessageFragment(fragmentTransaction);
                    if (mWiFiDetailsPresenter.isSoftwareDownloadsOverWifiEnabled()) {
                        mTxtScanStatusMessage.setText(WifiClientSettingsUtilities
                                .getResourceString(mContext, WifiClientSettingsStringConstants
                                        .WIFI_SCANNING_MESSAGE));
                        if (mCloseButtonClickStatus) {
                            // Do Nothing
                            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILFRAGMENT_INSDE_CLSEBTN_STAT,
                                    WifiClientSettingsHmiConstants.TAG + "Inside mCloseButtonClickStatus");
                        } else {
                            if (!mIsStopBtnPressed) {
                                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WDF_LNDNG_MSG_STOP_BTN_NOT_PRSD,
                                        WifiClientSettingsHmiConstants.TAG + "Detail frag: Loading messge fragment");
                                mScanningLayout.setVisibility(View.VISIBLE);
                                mFrame.setVisibility(View.GONE);
                            }
                        }
                        mBtnScanOption.setEnabled(true);
                    } else {
                        mScanningLayout.setVisibility(View.GONE);
                        mFrame.setVisibility(View.VISIBLE);
                        mBtnScanOption.setEnabled(false);
                    }
                    break;
                case WifiClientSettingsHmiConstants.ScreenId.SCREEN_ID_WIFI_LIST:
                    mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIDETAILFRAGMENT_LNDNG_WIFI_LST_FRAG,
                            WifiClientSettingsHmiConstants.TAG + "Detail frag: Loading wifi list fragment");
                    WiFiListFragment wiFiListFragment = WiFiListFragment.newInstance();
                    fragmentTransaction.replace(R.id.frame_layout_wifi_child_fragment,
                            wiFiListFragment).commitAllowingStateLoss();
                    mBtnScanOption.setEnabled(true);
                    break;
                default:
                    // Do Nothing
                    break;
            }
        } else {
            // Do Nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for closing the activity.
     * @param listener : listener for click event.
     */
    public void setOnCloseListener(ICloseListener listener) {
        TraceLog.entryLog();
        mCloseListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief method which used set Ui Components.
     */
    private void setUiComponents() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_DETAIL_SETUI);
        mBtnScanOption.setText(WifiClientSettingsUtilities
                .getResourceString(mContext, WifiClientSettingsStringConstants
                        .REFRESH_BTN));
        mTextViewTitle.setText(WifiClientSettingsUtilities
                .getResourceString(mContext, WifiClientSettingsStringConstants
                        .STRING_TITLE_WIFI_CLIENT_SETTINGS));
        if (mScreenSize) {
            mScanningPopupTitle.setText(WifiClientSettingsUtilities
                    .getResourceString(mContext, WifiClientSettingsStringConstants
                            .STRING_TITLE_WIFI_CLIENT_SETTINGS));
        } else {
            //Do Nothing
        }
        mTextViewEnableWifi.setText(WifiClientSettingsUtilities
                .getResourceString(mContext, WifiClientSettingsStringConstants
                        .STRING_ENABLE_WIFI));
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mWiFiDetailsPresenter != null) {
                    mCheckSoftwareDownload.setChecked(
                            mWiFiDetailsPresenter.isSoftwareDownloadsOverWifiEnabled());
                    if (mWiFiDetailsPresenter.isSoftwareDownloadsOverWifiEnabled()) {
                        mBtnScanOption.setEnabled(true);
                    } else {
                        mBtnScanOption.setEnabled(false);
                    }
                    mLogUtility.info(WifiClientSettingsLogIds.WC_CHECKBOX_STATUS,
                            "WC Checkbox" + mWiFiDetailsPresenter.isSoftwareDownloadsOverWifiEnabled(),
                            WifiClientSettingsHmiConstants.TAG + "WC Checkbox"
                                    + mWiFiDetailsPresenter.isSoftwareDownloadsOverWifiEnabled());
                    mLogUtility.info(WifiClientSettingsLogIds.WC_CHECKBOX_STATUS,
                            "Detail frag: setup checkbox status",
                            WifiClientSettingsHmiConstants.TAG + "WifiQuest");
                }
            }
        }, 1000);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide keyboard
     */
    public void hideKeyboard() {
        TraceLog.entryLog();
        if (getActivity() != null) {
            InputMethodManager imm = (InputMethodManager) Objects.requireNonNull(getActivity())
                    .getSystemService(Activity.INPUT_METHOD_SERVICE);
            View focusedView = getActivity().getCurrentFocus();
            if (focusedView != null) {
                if (imm != null) {
                    imm.hideSoftInputFromWindow(focusedView.getWindowToken(), 0);
                    mLogUtility.info(WifiClientSettingsLogIds.WC_DETAIL_HIDEKEYBOARD);
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_DETAILFRAG_HIDEKEYBOARD_IMM_NULL);
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_DETAILFRAG_HIDEKEYBOARD_FOCUSEDVIEW_NULL);
            }
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_DETAILFRAG_HIDEKEYBOARD_GETACTIVITY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method which used set scanning status.
     */
    private void setScanningStatus() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_DETAIL_SETSCANNINGSTATUS);
        if (mBtnScanOption.getText() == WifiClientSettingsUtilities
                .getResourceString(
                        mContext, WifiClientSettingsStringConstants.STOP_SCAN_BTN)) {
            mBtnScanOption.setText(WifiClientSettingsUtilities
                    .getResourceString(mContext, WifiClientSettingsStringConstants
                            .REFRESH_BTN));
            mIsStopBtnPressed = true;
            mScanningLayout.setVisibility(View.GONE);
            mFrame.setVisibility(View.VISIBLE);
            mWiFiDetailsPresenter.stopWiFiScan();
            mLogUtility.info(WifiClientSettingsLogIds.WC_DETAIL_SETSCANNINGSTATUS_STOP_WIFI_SCAN,
                    WifiClientSettingsHmiConstants.TAG
                            + "Detail frag: Stop Wifi Scanning on Stop scan button");
        } else if (mBtnScanOption.getText() == WifiClientSettingsUtilities
                .getResourceString(
                        mContext, WifiClientSettingsStringConstants.REFRESH_BTN)) {
            mBtnScanOption.setText(WifiClientSettingsUtilities
                    .getResourceString(mContext, WifiClientSettingsStringConstants
                            .STOP_SCAN_BTN));
            mIsStopBtnPressed = false;
            mTxtScanStatusMessage.setText(WifiClientSettingsUtilities
                    .getResourceString(mContext, WifiClientSettingsStringConstants
                            .WIFI_SCANNING_MESSAGE));
            if (!mIsStopBtnPressed) {
                mScanningLayout.setVisibility(View.VISIBLE);
                mFrame.setVisibility(View.GONE);
            }
            mWiFiDetailsPresenter.startWiFiScan();
            mLogUtility.info(WifiClientSettingsLogIds.WC_REFRESH_BUTTON_PRESSED);
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.WC_DETAIL_SETSCANNINGSTATUS_NO_CNDTN_SATISFIED,
                    WifiClientSettingsHmiConstants.TAG
                            + "setScanningStatus no conditions satisfied");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method which used load message fragment.
     */
    private void loadMessageFragment(FragmentTransaction fragmentTransaction) {
        mLogUtility.info(WifiClientSettingsLogIds.WC_DETAIL_LOADMSGFRAGMENT);
        TraceLog.entryLog();
        mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
        WiFiMessageFragment wiFiMessageFragment = new WiFiMessageFragment();
        wiFiMessageFragment.setExitStatus(mCloseButtonClickStatus);
        fragmentTransaction.replace(R.id.frame_layout_wifi_child_fragment,
                wiFiMessageFragment).commitAllowingStateLoss();
        mBtnScanOption.setEnabled(false);
        mTxtScanStatusMessage.setText(WifiClientSettingsHmiConstants.EMPTY_STRING);
        mBtnScanOption.setText(WifiClientSettingsUtilities
                .getResourceString(mContext, WifiClientSettingsStringConstants
                        .REFRESH_BTN));
        TraceLog.exitLog();
    }

    @Override
    public void onHkBackBtnPressed() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC DetailsFrag onHkBackBtnPressed",
                WifiClientSettingsHmiConstants.TAG + " WC DetailsFrag onHkBackBtnPressed");
        mLogUtility.info(WifiClientSettingsLogIds.WC_DETAIL_ONBACKBUTTONPRESSED);
        if (mScanningLayout.getVisibility() == View.GONE) {
            onCloseBtnClickAction();
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                    " WC DetailsFrag mScanningLayout visible",
                    WifiClientSettingsHmiConstants.TAG + "WC DetailsFrag mScanningLayout visible");
        }
        TraceLog.exitLog();
    }

    @Override
    public void onNotifyViewChange(int status) {
        if (status == WifiClientSettingsHmiConstants.HkSubscribeStatus.SUBSCRIBE) {
            mWiFiDetailsPresenter.subscribeHkBackBtn();
            mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                    " WC DetailsFrag onNotifyViewChange SUB",
                    WifiClientSettingsHmiConstants.TAG + " WC pswdEntry onNotifyViewChange SUB");
        } else if (status == WifiClientSettingsHmiConstants.HkSubscribeStatus.UNSUBSCRIBE) {
            mWiFiDetailsPresenter.unSubscribeHkBackBtn();
            mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                    " WC DetailsFrag onNotifyViewChange UNSUBSCRIBE",
                    WifiClientSettingsHmiConstants.TAG + " WC pswdEntry onNotifyViewChange UNSUBSCRIBE");
        }

    }
}
