/**
 * @file        PhoneMenuBarSupport.java
 * @brief       class for handling menu bar icon switching.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.app.phone;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ProjectionSecondaryPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IConnectionStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProfileDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IRecentsView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.homeapp.HomeSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;

/**
 *  @brief class for handling menu bar icon state switching.
 */
public class PhoneMenuBarSupport implements IConnectionStatusListener, IDeviceDetailsView,
        IRecentsView, IProfileDetailsView {

    /**
     * Variable to denote phone feature id.
     */
    public static final int PHONE_FEATURE_ID = 327681;

    /**
     * Variable to denote DEVICE MANAGER feature id.
     */
    public static final int DM_FEATURE_ID = 327683;

    /**
     * Integer constant minus one.
     */
    public static final int DEFAULT_VALUE = -1;

    /**
     * String constant for drawable.
     */
    public static final String DEFAULT_DRAWABLE = "drawable";

    /**
     * Variable to denote package name of phone.
     */
    private static final String PHN_PKG_NAME = "com.mitsubishielectric.ahu.app.phone";

    /**
     * Variable to denote package name of phone.
     */
    private static final String ECALL_PHN_PKG_NAME = "com.mitsubishielectric.ahu.app.ecalls";

    /**
     * Variable to denote package name of hmi common resources.
     */
    private static final String RES_MGR_LATEST_PKG_NAME = "hmi.common.resources";

    /**
     * Constant value for Tracelog message.
     */
    private static final String DEFAULT_DISPLAY_SIGNAL_STRENGTH = "displaySignalStrength : default";

    /**
     * Instance of PhoneMenuBarSupport
     */
    private static PhoneMenuBarSupport sInstance;

    /**
     * String constants for repeating logs
     */
    private static final String LOG_NULL_APP_SUPPORT = "mApplicationSupport is null";
    private static final String LOG_PACKAGE_NAME = " packageName=";
    private static final String LOG_IS_ENABLED = " isEnabled=";
    private static final String LOG_IS_SHORTCUT_ENABLED = " isShortcutEnabled=";
    private static final String LOG_LAST_PACKAGE_NAME = " lastPackageName=";
    private static final String LOG_LAST_IS_ENABLED = " lastIsEnabled=";
    private static final String LOG_LAST_IS_SHORTCUT_ENABLED = " lastIsShortcutEnabled=";
    private static final String LOG_REDUNDANT_API = "redundant API call avoided";

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of MenuBarSupport
     */
    private MenuBarSupport mMenuBarSupport;

    /**
     * variable to  keep global dnd status.
     */
    private boolean mIsGlobalDndOn = false;

    /**
     * variable to keep projection active status.
     */
    private boolean mIsProjectionEnabled = false;

    /**
     * Boolean value to identify tbm call started or not
     */
    private boolean mIsTbmCallLive = false;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * variable to store the connected device dnd status map.
     */
    private HashMap<String, Boolean> mConnectedDeviceDndStatusMap = new HashMap<>();

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IDeviceSettingsPresenter
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * Instance of IRecentsPresenter
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * Instance of ApplicationSupport
     */
    private ApplicationSupport mApplicationSupport;

    /**
     * Instance of HomeSupport
     */
    private HomeSupport mHomeSupport = null;

    /**
     * String to store the phone MenuBar icon signal strength.
     */
    private String mPhoneSignalStrength = PhoneHmiConstants.DEFAULT_SIGNAL_STRENGTH;

    /**
     * Integer to store the phone AppDrawer icon signal strength.
     */
    private int mPhoneResourceId = PhoneHmiConstants.INVALID_TYPE;

    /**
     * Variable used to denote previous caret state.
     */
    private int mPreviousCaretState = MenuBarSupport.CARET_NONE;

    /**
     * Variable used to remember package name in last invoked mApplicationSupport.setApplicationEnabled() API.
     */
    private String mLastAppPackageName = PhoneHmiConstants.STRING_EMPTY;

    /**
     * Variable used to remember enable status in last invoked mApplicationSupport.setApplicationEnabled() API.
     */
    private boolean mLastAppEnableStatus;

    /**
     * Variable used to store shortcut state in last invoked mApplicationSupport.setProjectionShortcutEnabled() API.
     */
    private int mLastShortcutEnableStatus = PhoneHmiConstants.AaShortcutState.STATE_DEFAULT;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * @brief Constructor performs initialisation.
     * @param context : Instance of context.
     */
    private PhoneMenuBarSupport(Context context) {
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mRecentsPresenter = RecentsPresenter.getInstance(mContext);
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(mContext);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        MenuBarSupport.init(mContext);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "menubarsupport listener is called");
        mLogUtility.info(PhoneHmiLogIds.MENUBARSUPPORT_ONINITIALIZED_LISTENER_CALLED);
        MenuBarSupport.getInstance(new MenuBarSupport.OnInitializedListener() {
            @Override
            public void onReady(MenuBarSupport menuBarSupport) {
                TraceLog.entryLog();
                mMenuBarSupport = menuBarSupport;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MenuBarSupport : " + mMenuBarSupport);
                mLogUtility.info(PhoneHmiLogIds.MENU_BAR_SUPPORT_STATUS);
                TraceLog.exitLog();
            }
        });
        ApplicationSupport.init(mContext);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Applicationsupport listener is called");
        mLogUtility.info(PhoneHmiLogIds.APPLICATIONSUPPORT_ONINITIALIZED_LISTENER_CALLED);
        // ApplicationSupport API is called to update phone icon in AppDrawer
        ApplicationSupport.getInstance(new ApplicationSupport.OnInitializedListener() {
            @Override
            public void onReady(ApplicationSupport applicationSupport) {
                TraceLog.entryLog();
                mApplicationSupport = applicationSupport;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ApplicationSupport : " + mApplicationSupport);
                mLogUtility.info(PhoneHmiLogIds.APPLICATION_BAR_SUPPORT_STATUS);
                TraceLog.exitLog();
            }
        });
        initialize();
        initHomeSupport(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to initialize home support
     * @param context : Instance of Context
     */
    private void initHomeSupport(Context context) {
        TraceLog.entryLog();
        if (context != null) {
            if (mHomeSupport == null) {
                HomeSupport.init(context);
                HomeSupport.getInstance(new HomeSupport.OnInitializedListener() {
                    @Override
                    public void onReady(HomeSupport homeSupport) {
                        mHomeSupport = homeSupport;
                        mLogUtility.info(PhoneHmiLogIds.HOME_SUPPORT_STATUS,
                                "HomeSupport is initialized for PhoneMenuBarSupport");
                    }
                });
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.HOME_SUPPORT_CONTEXT_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "PhoneMenuBarSupport > initHomeSupport context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to add Listener and view.
     */
    private void initialize() {
        TraceLog.entryLog();
        mDeviceDetailsPresenter.addConnectionListener(this);
        mDeviceDetailsPresenter.addView(this);
        mDeviceDetailsPresenter.addProfileDeviceView(this);
        mRecentsPresenter.addView(this);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the instance of PhoneMenuBarSupport.
     * @param context : Context object.
     * @return sInstance : PhoneMenuBarSupport instance.
     */
    public static synchronized PhoneMenuBarSupport getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new PhoneMenuBarSupport(context);
        }
        return sInstance;
    }

    /**
     * @brief Method to process broadcast bundle
     * @param bundle : represents the data bundle.
     */
    public void processBroadcastIntent(Bundle bundle) {
        TraceLog.entryLog();
        if (bundle != null) {
            setGlobalDndStatus(bundle.getBoolean(DeviceConstants.MenuBarSupport
                    .KEY_GLOBAL_DND_STATUS));
            setProjectionEnabledStatus(bundle.getBoolean(DeviceConstants.MenuBarSupport.KEY_IS_PROJECTION_ENABLED));
            handleMenuBarIconChange();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PMBS_PBI_BUNDLE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method that calls HomeSupport API that forces LastMode to skip next top package change
     */
    public void setLastModeSkippedPackage() {
        TraceLog.entryLog();
        if (mHomeSupport != null) {
            mHomeSupport.setLastModeSkippedPackage(PhoneHmiConstants.PHONE_PACKAGE);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PMBS_HOME_SUPPORT_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "PhoneMenuBarSupport > setLastModeSkippedPackage mHomeSupport is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize menubar support
     */
    public void initMenubarSupport(boolean reloadNecessary) {
        TraceLog.entryLog();
        if (mMenuBarSupport == null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "IMS_mMenubarSupport null!");
            mLogUtility.info(PhoneHmiLogIds.PHONE_MENUBAR_SUPPORT_IMS_MENUBAR_SUPPORT_INIT);
            MenuBarSupport.init(mContext);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "IMS_menubarsupport listener is called");
            MenuBarSupport.getInstance(new MenuBarSupport.OnInitializedListener() {
                @Override
                public void onReady(MenuBarSupport menuBarSupport) {
                    TraceLog.entryLog();
                    mMenuBarSupport = menuBarSupport;
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MenuBarSupport : " + mMenuBarSupport);
                    mLogUtility.info(PhoneHmiLogIds.IMS_MENUBAR_RELOAD_NECESSARY, reloadNecessary);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "reloadNecessary_menubar : " + reloadNecessary);
                    if (reloadNecessary) {
                        handleMenuBarIconChange();
                    }
                    TraceLog.exitLog();
                }
            });
        }
        if (mApplicationSupport == null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "IMS_mApplicationSupport null!");
            mLogUtility.info(PhoneHmiLogIds.PHONE_MENUBAR_IMS_APPLICATION_SUPPORT_INIT);
            ApplicationSupport.init(mContext);
            ApplicationSupport.getInstance(new ApplicationSupport.OnInitializedListener() {
                @Override
                public void onReady(ApplicationSupport applicationSupport) {
                    TraceLog.entryLog();
                    mApplicationSupport = applicationSupport;
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ApplicationSupport : " + mApplicationSupport);
                    mLogUtility.info(PhoneHmiLogIds.IMS_APPLICATION_RELOAD_NECESSARY, reloadNecessary);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "reloadNecessary_appdrawer : " + reloadNecessary);
                    if (reloadNecessary) {
                        handleMenuBarIconChange();
                    }
                    TraceLog.exitLog();
                }
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set global dnd status.
     * @param status : represents the dnd status.
     */
    private void setGlobalDndStatus(boolean status) {
        this.mIsGlobalDndOn = status;
    }

    /**
     * @brief Method to set projection enabled status.
     * @param status : represents the projection status.
     */
    private void setProjectionEnabledStatus(boolean status) {
        this.mIsProjectionEnabled =  status;
    }

    /**
     * @brief Method to handle phone menu bar icon change when global dnd / projection enabled
     *        status is changed.
     */
    private void handleMenuBarIconChange() {
        TraceLog.entryLog();
        if (mMenuBarSupport == null || mApplicationSupport == null) {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "HMBIC_mMenubarSupport null!");
            mLogUtility.info(PhoneHmiLogIds.MENUBAR_SUPPORT_NULL_VALUE);
            initMenubarSupport(true);
        }
        //CACDF-28610 - Phone icon is displayed in carplay session.
        if (mMenuBarSupport != null && mDeviceDetailsPresenter != null) {
            int resId = getResourceId(mContext, PhoneDrawableConstants.IC_MEAA_PHONE);
            int notificationResId = getResourceId(mContext, PhoneDrawableConstants.IC_POPUP_NOTIFICATION_PHONE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleMenubarIconChange_Entry");
            int connectedDeviceListSize =
                    mDeviceDetailsPresenter.getConnectedDeviceCount(PhoneHmiConstants.KEY_HFP_PROFILE);
            //icon updation only when atleast one device is HFP connected
            if (connectedDeviceListSize > PhoneHmiConstants.DEFAULT_ZERO) {
                String activeDeviceId = mDeviceDetailsPresenter.getActivePhone();
                if (activeDeviceId != null) {
                    //CACAQ-9194 - Display phone icon with signal strength in menubar of Active Phone
                    DeviceData signalStrengthDeviceData =
                            mDeviceDetailsPresenter.getConnectedDeviceDetails(activeDeviceId);
                    if (signalStrengthDeviceData != null) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "signalStrengthDeviceData : "
                                        + signalStrengthDeviceData.toString());
                        mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_SIGNAL_DEVICE_DATA,
                                signalStrengthDeviceData.toString());
                        int signalStatus = signalStrengthDeviceData.getSignalStatus();
                        if (signalStatus != PhoneHmiConstants.DEFAULT_ZERO) {
                            int signalStrengthLevel = signalStrengthDeviceData.getSignalStrength();
                            //phone icon with DND and Signal strength combined
                            // together when all connected phones DND is on.
                            if (getAllConnectedDeviceDndStatus()) {
                                setDndSignalStrength(signalStrengthLevel);
                            } else {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "dnd_off_cases");
                                setSignalStrength(signalStrengthLevel);
                            }
                        } else {
                            //signalStatus is zero
                            if (getAllConnectedDeviceDndStatus()) {
                                int resourceId;
                                int notificationResourceId;
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "Signal status is zero. DND ON-case");
                                updateMenuBarPhoneIcon(PhoneDrawableConstants
                                        .IC_PHONE_DND_MENUBAR_ICON_SELECTOR);
                                resourceId = getResourceId(mContext,
                                        PhoneDrawableConstants.IC_DO_NOT_DISTURB_SELECTOR);
                                notificationResourceId = getResourceId(mContext,
                                        PhoneDrawableConstants.IC_POPUP_NOTIFICATION_PHONE_DND);
                                updateAppDrawerIcon(PHONE_FEATURE_ID, resourceId, notificationResourceId);
                                mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_GLOBAL_DND_ICON_CHANGED,
                                        "signalStatus is zero. Dnd icon changed");
                            } else {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Signal status is zero");
                                mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_DEFAULT_PHONE_ICON,
                                        "signalStatus is zero");
                                updateMenuBarPhoneIcon(null);
                                updateAppDrawerIcon(PHONE_FEATURE_ID, resId, notificationResId);
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SignalStrengthDeviceData is null");
                        mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_DEFAULT_PHONE_ICON,
                                "SignalStrengthDeviceData is null");
                        updateMenuBarPhoneIcon(null);
                        updateAppDrawerIcon(PHONE_FEATURE_ID, resId, notificationResId);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "activeDeviceId is null");
                    mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_DEFAULT_PHONE_ICON, "activeDeviceId is null");
                    updateMenuBarPhoneIcon(null);
                    updateAppDrawerIcon(PHONE_FEATURE_ID, resId, notificationResId);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No connected devices");
                mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_DEFAULT_PHONE_ICON, "No connected devices");
                // Phone app should call API with Null value as parameter during DND) ON -> OFF
                //This will make the DND icon related changes in Menu bar icon to be cleared out.
                //Fix for CACDF-14685
                updateMenuBarPhoneIcon(null);
                updateAppDrawerIcon(PHONE_FEATURE_ID, resId, notificationResId);
            }
            mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_PHONE_ICON_CHANGED);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mMenubarSupport is null");
            mLogUtility.info(PhoneHmiLogIds.MENUBAR_SUPPORT_NULL_VALUE);
        }
        updateAppDrawerAaIcon();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set phone icon with signal strength of active phone
     * @param signalStrengthValue : represents the signal strength level
     */
    private void setSignalStrength(int signalStrengthValue) {
        TraceLog.entryLog();
        int resourceId;
        int notificationResourceId;
        int appCount;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "setSignalStrength()_signalStrengthLevel : " + signalStrengthValue);
        mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_PHONE_ICON_CHANGED_WITH_SIGNAL_STRENGTH, signalStrengthValue);
        switch (signalStrengthValue) {
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_ONE:
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_1);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_1_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_1);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_TWO:
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_2);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_2_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_2);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_THREE:
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_3);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_3_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_3);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FOUR:
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_4);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_4_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_4);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FIVE:
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_5);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_5_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_5);
                break;
            default:
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, DEFAULT_DISPLAY_SIGNAL_STRENGTH);
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_0);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_0_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_0);
                break;
        }
        updateAppDrawerIcon(PHONE_FEATURE_ID, resourceId, notificationResourceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set phone icon with DND and signal strength of active phone
     * @param signalStrengthValue : represents the signal strength level
     */
    private void setDndSignalStrength(int signalStrengthValue) {
        TraceLog.entryLog();
        int resourceId;
        int notificationResourceId;
        int appCount;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "setDndSignalStrength()_signalStrengthLevel : " + signalStrengthValue);
        mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_PHONE_ICON_CHANGED_WITH_SIG_STR_AND_DND, signalStrengthValue);
        switch (signalStrengthValue) {
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_ONE:
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_1_DND);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_DND_1_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_1);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_TWO:
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_2_DND);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_DND_2_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_2);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_THREE:
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_3_DND);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_DND_3_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_3);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FOUR:
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_4_DND);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_DND_4_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_4);
                break;
            case PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FIVE:
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_5_DND);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_DND_5_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_5);
                break;
            default:
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, DEFAULT_DISPLAY_SIGNAL_STRENGTH);
                updateMenuBarPhoneIcon(PhoneDrawableConstants
                        .Selector.SELECTOR_PHONE_SIGNAL_STRENGTH_0_DND);
                resourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_PHONE_SIGNAL_BAR_DND_0_SELECTED);
                notificationResourceId = getResourceId(mContext,
                        PhoneDrawableConstants.SignalStrength.IC_POPUP_NOTIFICATION_PHONE_SIGNAL_BAR_DND_0);
                break;
        }
        updateAppDrawerIcon(PHONE_FEATURE_ID, resourceId, notificationResourceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method which used to get the resource id using HMICommonResources.
     * @param context : Instance of Context.
     * @param resourceName : Drawable value to be obtain through the HMICommonResources.
     * @return int : resource id if not null.
     */
    private int getResourceId(final Context context, final String resourceName) {
        TraceLog.entryLog();
        int resourceId = DEFAULT_VALUE;
        if (resourceName != null && context != null) {
            resourceId = context.getResources().getIdentifier(resourceName, DEFAULT_DRAWABLE,
                    RES_MGR_LATEST_PKG_NAME);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "resource name is null");
            mLogUtility.warn(PhoneHmiLogIds.RESOURCE_NAME_IS_NULL);
        }
        TraceLog.exitLog();
        return resourceId;
    }

    /**
     * @brief Method to update phone MenuBar icon with signal strength of active phone
     * @param signalStrengthValue : represents the signal strength level
     */
    private void updateMenuBarPhoneIcon(String signalStrengthValue) {
        TraceLog.entryLog();
        int tbmCallStatus = mDeviceDetailsPresenter.getTbmCallStatus();
        int tbmCallType =  mDeviceDetailsPresenter.getTbmCallType();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "tbmCallStatus : " + tbmCallStatus + "tbmCallType" + tbmCallType);
        mLogUtility.info(PhoneHmiLogIds.PMS_UPDATE_MENU_ICON_TBM_STATUS, tbmCallStatus,
                "tbmCallType : " + tbmCallType);
        boolean isAnyProjectionActiveForMenuBarIcon = mDeviceSettingsPresenter
                .isAnyProjectionActiveForMenuBarIconStatus();
        mLogUtility.info(PhoneHmiLogIds.PMBS_IS_ANY_PROJ_ONGOING_OR_ACTIVE,
                isAnyProjectionActiveForMenuBarIcon);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PMBS_IsAnyProjOngoingOrActive: "
                + isAnyProjectionActiveForMenuBarIcon);
        if (tbmCallStatus == DeviceConstants.EPhoneCallStatus.STARTED) {
            switch (tbmCallType) {
                case DeviceConstants.EPhoneCallType.E_CALL:
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Menubar updation not required for ecall");
                    mLogUtility.info(PhoneHmiLogIds.MENUBAR_UPDATION_NOT_REQD_FOR_ECALL);
                    break;
                case DeviceConstants.EPhoneCallType.ASSIST_CALL:
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Menubar updation not required for ASSIST CALL");
                    mLogUtility.info(PhoneHmiLogIds.MENUBAR_UPDATION_NOT_REQD_FOR_ASSIST_CALL);
                    break;
                default:
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "default call type");
                    break;
            }
        } else if (!isAnyProjectionActiveForMenuBarIcon) {
            if (signalStrengthValue != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SignalStrengthValue : " + signalStrengthValue);
                mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_SIGNAL_STRENGTH, signalStrengthValue);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "SignalStrengthValue is null");
                mLogUtility.warn(PhoneHmiLogIds.PHONE_MENU_BAR_SIGNAL_STRENGTH_IS_NULL);
            }
            if (mPhoneSignalStrength != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneSignalStrength : " + mPhoneSignalStrength);
                mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_PHONE_SIGNAL_STRENGTH, mPhoneSignalStrength);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneSignalStrength is null");
                mLogUtility.warn(PhoneHmiLogIds.PHONE_MENU_BAR_PHONE_SIGNAL_STRENGTH_IS_NULL);
            }
            //CACDF-63320 - To avoid flickering of phone menu bar icon.
            //Repeated call of updateItemIcon avoided if signalStrengthValue is same.
            if ((signalStrengthValue == null) && (mPhoneSignalStrength != null)) {
                mPhoneSignalStrength = null;
                mLogUtility.warn(PhoneHmiLogIds.PHONE_MENU_BAR_UPDATE_AS_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "updateMenuBarPhoneIcon as null");
                mMenuBarSupport.updateItemIcon(MenuBarSupport.ITEM_PHONE, null);
            } else if ((signalStrengthValue != null) && (!signalStrengthValue.equals(mPhoneSignalStrength))) {
                mPhoneSignalStrength = signalStrengthValue;
                mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_UPDATE_SIGNAL_STRENGTH, mPhoneSignalStrength);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "updateMenuBarPhoneIcon with signal Strength : " + mPhoneSignalStrength);
                mMenuBarSupport.updateItemIcon(MenuBarSupport.ITEM_PHONE,
                        mPhoneSignalStrength, RES_MGR_LATEST_PKG_NAME, PHN_PKG_NAME);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "updateMenuBarPhoneIcon PhoneSignalStrength values are same");
            }
        } else {
            //Do Nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update phone MenuBar icon with signal strength of active phone
     * @param featureId : represents the feature id of phone
     * @param resId : represents the resource Id
     * @param notificationResId : represents the resource Id of notification popup
     */
    private void updateAppDrawerIcon(int featureId, int resId, int notificationResId) {
        TraceLog.entryLog();
        if (mApplicationSupport != null) {
            int appCount;
            int tbmCallStatus = mDeviceDetailsPresenter.getTbmCallStatus();
            int tbmCallType = mDeviceDetailsPresenter.getTbmCallType();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "tbmCallStatus : " + tbmCallStatus);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "tbmCallType : " + tbmCallType + "tbmCallStatus" + tbmCallStatus);
            mLogUtility.info(PhoneHmiLogIds.PMS_UPDATE_APP_ICON_TBM_STATUS, new Integer[]{tbmCallType, tbmCallStatus});
            if (tbmCallStatus == DeviceConstants.EPhoneCallStatus.STARTED) {
                mIsTbmCallLive = true;
                switch (tbmCallType) {
                    case DeviceConstants.EPhoneCallType.E_CALL:
                    case DeviceConstants.EPhoneCallType.ASSIST_CALL:
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "disable api call");
                        //no need to call the api as updation of icons handled by TBM
                        /*mApplicationSupport.disableApplicationByName(
                        ApplicationSupport.APPLICATION_NAME_PHONE);
                        mApplicationSupport.updateApplicationPackageByFeatureId(
                            PHONE_FEATURE_ID, ECALL_PHN_PKG_NAME,togglePhoneResultListener);
                        mApplicationSupport.disableApplicationByName(
                        ApplicationSupport.APPLICATION_NAME_DEVICE_MANAGER);
                        mApplicationSupport.updateApplicationPackageByFeatureId(
                            DM_FEATURE_ID, ECALL_PHN_PKG_NAME,togglePhoneResultListener);*/
                        break;
                    default:
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "default call type");
                        break;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "resource id : " + resId
                        + "mPhoneResourceId :" + mPhoneResourceId);
                mLogUtility.info(PhoneHmiLogIds.PMS_APPDRAWER_SIG_STRENGTH_RESOURCE_ID,
                        new Integer[]{resId, mPhoneResourceId});
                if (resId != PhoneHmiConstants.INVALID_TYPE) {
                    //we don't have invalid type case scenario to handle.
                    //As per the implementation when there is no signal strength, default phone icon is shown.
                    //Still we used this condition check to avoid sending this value in the GL API.
                    if (resId != mPhoneResourceId) {
                        mPhoneResourceId = resId;
                        appCount = mApplicationSupport
                                .updateApplicationIconByFeatureId(featureId, mPhoneResourceId, notificationResId);
                        mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_APP_COUNT, appCount);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "set_Dnd_SS_Apps_no :" + appCount);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "updateAppDrawerPhoneIcon PhoneSignalStrength values are same");
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mPhoneResourceId is invalid");
                }

                //no need to call the api as updation of icons handled by TBM
                /*if (mIsTbmCallLive) {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "enable api call");
                mApplicationSupport.enableApplicationsByName(ApplicationSupport.APPLICATION_NAME_PHONE);
                mApplicationSupport.updateApplicationPackageByFeatureId(
                        PHONE_FEATURE_ID, PHN_PKG_NAME,togglePhoneResultListener);
                mApplicationSupport.enableApplicationsByName(ApplicationSupport.APPLICATION_NAME_DEVICE_MANAGER);
                mApplicationSupport.updateApplicationPackageByFeatureId(
                        DM_FEATURE_ID, PHN_PKG_NAME,togglePhoneResultListener);
                appCount = mApplicationSupport.updateApplicationIconByFeatureId(featureId, resId);
                mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_APP_COUNT, appCount);
                mIsTbmCallLive = false;
                } else {
                appCount = mApplicationSupport.updateApplicationIconByFeatureId(featureId, resId);
                mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_APP_COUNT, appCount);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "set_Dnd_SS_Apps_no :" + appCount);
                }*/
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "TBM status: " + mIsTbmCallLive);

        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mApplicationSupport null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert the drawable to  bitmap object.
     * @param drawable : represents the drawable variable.
     * @return Bitmap : instance of Bitmap is returned.
     */
    @Nullable
    private Bitmap drawableToBitmap(Drawable drawable) {
        TraceLog.entryLog();
        Bitmap bitmap = null;
        if (drawable != null) {
            boolean isBitmapDrawable = false;
            if (drawable instanceof BitmapDrawable) {
                BitmapDrawable bitmapDrawable = (BitmapDrawable) drawable;
                if (bitmapDrawable.getBitmap() != null) {
                    isBitmapDrawable = true;
                    bitmap = bitmapDrawable.getBitmap();
                }
            }
            if (!isBitmapDrawable) {
                int baseIntrinsicBound = PhoneHmiConstants.CONST_NUMBER_ZERO;
                if (drawable.getIntrinsicWidth() <= baseIntrinsicBound
                        || drawable.getIntrinsicHeight() <= baseIntrinsicBound) {
                    int baseBitmapBound = PhoneHmiConstants.CONST_NUMBER_ONE;
                    bitmap = Bitmap.createBitmap(baseBitmapBound, baseBitmapBound,
                            Bitmap.Config.ARGB_8888);
                    // Single color bitmap will be created of 1x1 pixel
                } else {
                    bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                            drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
                }

                Canvas canvas = new Canvas(bitmap);
                int canvasLowerBound = PhoneHmiConstants.CONST_NUMBER_ZERO;
                drawable.setBounds(canvasLowerBound, canvasLowerBound, canvas.getWidth(),
                        canvas.getHeight());
                drawable.draw(canvas);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PMBS_DTB_DRAWABLE_NULL);
        }
        TraceLog.exitLog();
        return bitmap;
    }

    /**
     * @brief This method is used to get the dnd status of all connected devices.
     * @return boolean : true if all the connected phones are in dnd mode.
     */
    private boolean getAllConnectedDeviceDndStatus() {
        boolean isConnectedInDnd = false;
        if (mConnectedDeviceDndStatusMap != null && !mConnectedDeviceDndStatusMap.isEmpty()) {
            for (Boolean dndStatus : mConnectedDeviceDndStatusMap.values()) {
                if (!dndStatus) {
                    isConnectedInDnd = false;
                    break;
                }
                isConnectedInDnd = true;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isConnectedInDnd" + isConnectedInDnd);
        mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_ALL_CONNECTED_DEVICE_DND_STATUS, isConnectedInDnd);
        if (mConnectedDeviceDndStatusMap != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mConnectedDeviceDndStatusMap"
                    + mConnectedDeviceDndStatusMap.values());
            mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_ALL_CONNECTED_DEVICE_DND_STATUS_MAP_VALUES,
                    mConnectedDeviceDndStatusMap.toString());
        }

        return isConnectedInDnd;
    }

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyMenubarIconChange");
        handleMenuBarIconChange();
    }

    /**
     * @brief Overridden function used when new screen to displayed.
     * @param screenId : Screen id of new screen
     */
    @Override
    public void onChangeScreen(int screenId) {
        //do nothing
    }

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        //do nothing
    }

    /**
     * @brief Method to notify device is found.
     * @param deviceDataList : found device data list
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> deviceDataList) {
        //do nothing
    }

    /**
     * @brief This method will be invoked when a device data status change is received
     *        from Phone service.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null && mConnectedDeviceDndStatusMap.containsKey(deviceData.getDeviceId())) {
            String deviceId = deviceData.getDeviceId();
            Boolean dndStatus = deviceData.getDndStatus();
            if (mConnectedDeviceDndStatusMap.get(deviceId) != dndStatus) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData.getDndStatus()"
                        + dndStatus);
                mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_ON_DEVICE_DATA_STATUS_CHANGED_GET_DND_STATUS,
                        dndStatus, "DeviceId : " + deviceId);
                mConnectedDeviceDndStatusMap.put(deviceId, dndStatus);
                handleMenuBarIconChange();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //do nothing
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //do nothing
    }

    /**
     * @brief This method is used to handle the connected device details events
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        String activePhoneDeviceId = mDeviceDetailsPresenter.getActivePhone();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhoneDeviceId : " + activePhoneDeviceId);
        if (activePhoneDeviceId != null && deviceData != null && deviceData.getDeviceId() != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData.getDeviceId()"
                    + deviceData.getDeviceId());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onAudioGatewayStateChanged_activePhoneDeviceId : "
                    + activePhoneDeviceId);
            if (deviceData.getDeviceId().equals(activePhoneDeviceId)) {
                //set phone icon with signal strength of the active phone
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceid of Active phone : "
                        + activePhoneDeviceId);
                mLogUtility.info(PhoneHmiLogIds.PHONE_MENUBAR_OAGSC_ACTIVE_PHONE_DEVICE_ID, activePhoneDeviceId);
                handleMenuBarIconChange();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId of Inactive phone"
                        + deviceData.getDeviceId());
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds.PMS_OAGSC_DEVICEDATA_IS_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "onAudioGatewayStateChanged devicedata is null");
            //do nothing
        }
    }

    /**
     * @brief This method is used to handle the multi phone support status
     * @param status : Multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //do nothing
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        //do nothing
    }

    /**
     * @brief Overridden method used for updating phonebook based on connection status.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        //do nothing

    }

    /**
     * Method used for notifying recents status changes.
     * @param deviceId : Represents the device id.
     * @param recentListSize : Represents the recents list size.
     */
    @Override
    public void notifyRecentsListChanged(String deviceId, int recentListSize) {
        //do nothing
    }

    /**
     * @brief This method is used for loading fragment based on download data item click.
     */
    @Override
    public void onDownloadDataItemClick() {
        //do nothing
    }

    /**
     * @brief This method will be invoked when active phone change is received from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "OnActivePhoneChanged()_deviceId : " + deviceId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_MENUBAR_OAPC_DEVICE_ID, deviceId);
        handleMenuBarIconChange();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //do nothing
    }

    /**
     * @brief Method used for returning to Recents Screen.
     * @param position : index position.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void replaceContactInfoScreen(int position, String deviceId) {
        //do nothing
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //do nothing
    }

    /**
     * @param deviceId : Represents the device id.
     * @brief This callback is notified when recent list count is zero.
     */
    @Override
    public void notifyZeroRecentList(String deviceId) {
        //do nothing
    }

    /**
     * @brief Method to notify dnd status change.
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //do nothing
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //do nothing
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        //do nothing
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //do nothing
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId  : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(String deviceId, int hfpStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onHfpConnectionStatusChanged" + hfpStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_MENU_BAR_ON_HFP_CONNECTION_STATUS_CHANGED_HFP_STATUS,
                hfpStatus, "DeviceId : " + deviceId);
        if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
            DeviceData deviceData = mDeviceDetailsPresenter.getDeviceDataFromDeviceId(deviceId);
            if (deviceData != null) {
                mConnectedDeviceDndStatusMap.put(deviceId, deviceData.getDndStatus());
            } else {
                mLogUtility.warn(
                        PhoneHmiLogIds.PHONE_MENU_BAR_SUPPORT_HFP_CONNECTION_STATUS_CHANGED_DEVICE_DATA_NULL);
            }
        } else if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT) {
            mConnectedDeviceDndStatusMap.remove(deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hfpStatus is not connected or disconnected");
        }
        handleMenuBarIconChange();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update menu bar icon based on the active phone.
     */
    public void onActivePhoneChangedForCaretIcon() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PMBS_ACTIVE_PHONE_CHANGE);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PMBS onActivePhoneChanged triggered");
        mLogUtility.info(PhoneHmiLogIds.PMBS_CARET_PREV_STATE, mPreviousCaretState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PMBS onActivePhoneChanged Prev caret state:: "
                        + mPreviousCaretState);
        PhoneMainActivity phoneMainActivity = PhoneMainActivity.getInstance();
        //CACDF-74913 : Fix for wrong caret symbol update during projection.
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                && mMenuBarSupport != null && mDeviceDetailsPresenter != null
                && phoneMainActivity != null
                && (!mDeviceDetailsPresenter.isAnyAaCpActiveOrConnecting())) {
            //CACDF-74913 : No need to update caret symbol if projection active.
            boolean isPhoneScreenShowing = phoneMainActivity.isPhoneScreenShowing();
            mLogUtility.info(PhoneHmiLogIds.PMBS_IS_PHONE_SHOWING, isPhoneScreenShowing);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PMBS onActivePhoneChanged isPhoneScreenShowing :: "
                            + isPhoneScreenShowing);
            //Need to show caret symbol if user is in phone screen and the connected device have
            // projection capabilities.
            if (isPhoneScreenShowing) {
                String activePhone = mDeviceDetailsPresenter.getActivePhoneData();
                mLogUtility.info(PhoneHmiLogIds.PMBS_ACTIVE_PHONE, "activePhone" + activePhone);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PMBS onActivePhoneChanged active phone :: " + activePhone);
                DeviceData activeDeviceData = mDeviceDetailsPresenter
                        .getDeviceDataFromDeviceId(activePhone);
                if (activeDeviceData != null) {
                    mLogUtility.info(PhoneHmiLogIds.PMBS_ACTIVE_PHONE_DEVICE_DATA,
                            activeDeviceData.toString());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "PMBS onActivePhoneChanged deviceData:: "
                                    + activeDeviceData.toString());
                    // CACDF-108453: If activeDevice is currently requested for disconnection, caret should be removed
                    String activeDeviceId = activeDeviceData.getDeviceId();
                    if ((activeDeviceData.getSupportingProfiles().contains(DeviceConstants.PROFILE_ANDROID_AUTO)
                            || activeDeviceData.getSupportingProfiles().contains(DeviceConstants.PROFILE_CAR_PLAY))
                            && !activeDeviceId.equals(mDeviceDetailsPresenter.getIdRequestedForDisconnect())) {
                        HashMap<Integer, ProjectionSecondaryPopupHandler> secondaryPopupMap
                                = ProjectionSecondaryPopupHandler.getReceiptInstanceMap();
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "PMBS onActivePhoneChanged popup size::"
                                        + secondaryPopupMap.size());
                        mLogUtility.info(PhoneHmiLogIds.PMBS_IS_POPUP_SHOWING, secondaryPopupMap.size());
                        if (secondaryPopupMap.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                                && ProjectionSecondaryPopupHandler.getPopupDisplayStatus()
                                != PopupConstants.DISPLAY_STATUS_REMAIN) {
                            //Need to show caret down symbol if secondary popup is currently showing
                            //otherwise show caret up symbol.
                            setCaretState(MenuBarSupport.CARET_DOWN);
                            mLogUtility.info(PhoneHmiLogIds.PMBS_CARET_DOWN);
                        } else {
                            setCaretState(MenuBarSupport.CARET_UP);
                            mLogUtility.info(PhoneHmiLogIds.PMBS_CARET_UP);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "onActivePhoneChanged :: Does not support projection!!!");
                        mLogUtility.info(PhoneHmiLogIds.PMBS_NO_PROJECTION_SUPPORT);
                        setCaretState(MenuBarSupport.CARET_NONE);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "onActivePhoneChanged :: DeviceData or MainActivity null!!!");
                    mLogUtility.info(PhoneHmiLogIds.PMBS_DEVICE_DATA_NULL);
                    setCaretState(MenuBarSupport.CARET_NONE);
                }
            } else {
                mLogUtility.info(PhoneHmiLogIds.PMBS_PHONE_SCREEN_NOT_SHOWING);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "onActivePhoneChanged :: Not in phone screen!!!");
                setCaretState(MenuBarSupport.CARET_NONE);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "onActivePhoneChange: Not supported variant or menubar or DDP null "
                            + "or projection screen showing!!!");
            mLogUtility.info(PhoneHmiLogIds.PMBS_CARET_NOT_SET);
        }
        mLogUtility.info(PhoneHmiLogIds.PMBS_CARET_CURRENT_STATE, mPreviousCaretState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PMBS onActivePhoneChanged Current caret state:: "
                        + mPreviousCaretState);
        TraceLog.exitLog();
    }

    /**
     * @brief Update AppDrawer Android Auto icon based on AndroidAuto availability in active phone
     */
    private void updateAppDrawerAaIcon() {
        mLogUtility.info(PhoneHmiLogIds.PMBS_UPDATE_APP_DRAWER_AA_ICON);
        if (mDeviceDetailsPresenter != null) {
            boolean isIconEnabled = false;
            int shortcutState = PhoneHmiConstants.AaShortcutState.STATE_DISCONNECTED;
            if (mDeviceDetailsPresenter.isAnyDeviceActiveForProfile(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                // If AndroidAuto is active in a device, icon should be highlighted regardless of active phone
                mLogUtility.info(PhoneHmiLogIds.PMBS_UPDATE_APP_DRAWER_AA_ICON, "isAndroidAutoActive=true");
                isIconEnabled = true;
                shortcutState = PhoneHmiConstants.AaShortcutState.STATE_CONNECTED;
            } else {
                // If no AndroidAuto is not active, if only one HFP device connected and device has AA available
                String activePhone = mDeviceDetailsPresenter.getActivePhoneData();
                if (activePhone != null && !activePhone.isEmpty()) {
                    DeviceData deviceData = mDeviceDetailsPresenter.getDeviceDataFromDeviceId(activePhone);
                    int profileAndroidAuto = DeviceConstants.PROFILE_ANDROID_AUTO;
                    if (deviceData != null) {
                        List<DeviceData> hfpConnectedDevices
                                = mDeviceDetailsPresenter.getConnectedDevices(DeviceConstants.PROFILE_HFP);
                        if (hfpConnectedDevices.size() == PhoneHmiConstants.DEFAULT_INDEX_ONE
                                && deviceData.getSupportingProfiles().contains(profileAndroidAuto)) {
                            mLogUtility.info(PhoneHmiLogIds.PMBS_UPDATE_APP_DRAWER_AA_ICON);
                            isIconEnabled = true;
                        }
                    }
                } else {
                    // If there is no active AA and no active phone, then isIconEnabled should be false
                    mLogUtility.info(PhoneHmiLogIds.PMBS_UPDATE_APP_DRAWER_AA_ICON, "active phone is null or empty");
                }
            }
            String packageAndroidAuto = ApplicationSupport.PACKAGE_ANDROID_AUTO;
            setProjectionShortcutEnabledApiWrapper(packageAndroidAuto, shortcutState);
            setApplicationEnabledApiWrapper(packageAndroidAuto, isIconEnabled);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PMBS_UPDATE_APP_DRAWER_AA_ICON, "mDeviceDetailsPresenter is null");
        }
    }

    /**
     * @brief Wrapper method to invoke ApplicationSupport.setApplicationEnabled()
     * @param packageName : Package name of application
     * @param isEnabled : enable status of icon
     */
    private void setApplicationEnabledApiWrapper(String packageName, boolean isEnabled) {
        String params = LOG_PACKAGE_NAME + packageName + LOG_IS_ENABLED + isEnabled;
        String lastParams = LOG_LAST_PACKAGE_NAME  + mLastAppPackageName + LOG_LAST_IS_ENABLED + mLastAppEnableStatus;
        mLogUtility.info(PhoneHmiLogIds.PMBS_SET_APPLICATION_ENABLED_WRAPPER, params + lastParams);
        if (mApplicationSupport != null) {
            if (!mLastAppPackageName.equals(packageName) || mLastAppEnableStatus != isEnabled) {
                mLastAppPackageName = packageName;
                mLastAppEnableStatus = isEnabled;
                mLogUtility.info(PhoneHmiLogIds.PMBS_SET_APPLICATION_ENABLED_WRAPPER_API, params);
                mApplicationSupport.setApplicationEnabled(packageName, isEnabled);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PMBS_SET_APPLICATION_ENABLED_WRAPPER_INVALID, LOG_REDUNDANT_API);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PMBS_SET_APPLICATION_ENABLED_WRAPPER_INVALID, LOG_NULL_APP_SUPPORT);
        }
    }

    /**
     * @brief Wrapper method to invoke ApplicationSupport.setProjectionShortcutEnabled()
     * @param packageName : Package name of application
     * @param newState : new state of icon
     */
    private void setProjectionShortcutEnabledApiWrapper(String packageName, int newState) {
        String params = LOG_PACKAGE_NAME + packageName + LOG_IS_SHORTCUT_ENABLED + String.valueOf(newState);
        String lastParams = LOG_LAST_IS_SHORTCUT_ENABLED + String.valueOf(mLastShortcutEnableStatus);
        mLogUtility.info(PhoneHmiLogIds.PMBS_SET_PROJ_SHORTCUT_ENABLED_WRAPPER, params + lastParams);
        if (mApplicationSupport != null) {
            if (mLastShortcutEnableStatus != newState) {
                mLastShortcutEnableStatus = newState;
                mLogUtility.info(PhoneHmiLogIds.PMBS_SET_PROJ_SHORTCUT_ENABLED_WRAPPER_API, params);
                mApplicationSupport.setProjectionShortcutEnabled(packageName,
                        (newState == PhoneHmiConstants.AaShortcutState.STATE_CONNECTED));
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PMBS_SET_PROJ_SHORTCUT_ENABLED_WRAPPER, LOG_REDUNDANT_API);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PMBS_SET_PROJ_SHORTCUT_ENABLED_WRAPPER, LOG_NULL_APP_SUPPORT);
        }
    }

    /**
     * @brief Wrapper method to invoke setCaretState API to SystemHMI
     * @param caretState : State of caret icon
     */
    private void setCaretState(int caretState) {
        String params = "mPreviousCaretState=" + mPreviousCaretState + ", caretState=" + caretState;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PMBS setCaretState " + params);
        mLogUtility.info(PhoneHmiLogIds.PMBS_SET_CARET_STATE, params);
        if (mPreviousCaretState != caretState && mMenuBarSupport != null) {
            String itemPhone = MenuBarSupport.ITEM_PHONE;
            params = "item=" + itemPhone + "; caretState=" + caretState;
            mLogUtility.info(PhoneHmiLogIds.PMBS_SET_CARET_STATE_API, params);

            mMenuBarSupport.setCaretState(itemPhone, caretState);

            // Store invoked caret state for avoiding redundant API calls
            mPreviousCaretState = caretState;
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PMBS_SET_CARET_STATE_NULL_API_OR_REDUNDANT_CALL);
        }
    }

    /**
     * @brief This method will be invoked when Hfp connection status change is received.
     * @param status   : Hfp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        //do nothing
    }

    /**
     * @brief This method will be invoked when A2DP connection status change is received.
     * @param status   : A2dp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        //do nothing
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received.
     * @param status   : Avrcp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //do nothing
    }

    /**
     * @brief The function is used to get the Projection connection status changed.
     * @param deviceId       : Paired device details.
     * @param status         : Projection status.
     * @param projectionType : type of projection used.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceId : " + deviceId
                + " Projection Status :" + status + " Projection Type" + projectionType);
        mLogUtility.info(PhoneHmiLogIds.PHONE_MENUBAR_OPSC_DEVICE_ID, "D.Id :" + deviceId
                + " D.St:" + status + " D.Ty" + projectionType);
        if (status == PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT) {
            //fix for issue CACDF-68379- Menu bar icon is not updating
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneSignalStrength : "
                    + mPhoneSignalStrength);
            mLogUtility.info(PhoneHmiLogIds.PHONE_MENUBAR_OPSC_SIGNAL_STRENGTH,
                    mPhoneSignalStrength);
            mPhoneSignalStrength = PhoneHmiConstants.DEFAULT_SIGNAL_STRENGTH;
            handleMenuBarIconChange();
            // CACDF-161196 : Fix to update Caret state if projection failed
            onActivePhoneChangedForCaretIcon();
        } else if (status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT
                && mPreviousCaretState != PhoneHmiConstants.INVALID_VALUE) {
            mLogUtility.info(PhoneHmiLogIds.PMBS_PREVIOUS_CARET_STATE_CLEARED);
            // Clear previous caret state when projection becomes active
            mPreviousCaretState = PhoneHmiConstants.INVALID_VALUE;
            //FRCR-1073:Highlight APP menu if projection active , Fake highlight not already set and DM is in focus
            if (PhoneHmiConstants.PHONE_PACKAGE.equals(mDeviceDetailsPresenter.getTopActivity())
                    && !mPhoneFragmentPresenter.isFakeHighlightSet()
                    && mPhoneFragmentPresenter.getDmScreenActiveStatus()) {
                mPhoneFragmentPresenter.highlightAppMenuBarIcon(mContext);
                mPhoneFragmentPresenter.storeLastModuleDetails(PhoneHmiConstants.APPS_PACKAGE);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Projection status: "
                    + status);
        }
        // When projection status change, app drawer icon should be updated
        updateAppDrawerAaIcon();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to initialize MenuBarSupport and set or remove MenuBar highlight.
     * @param packageName : package name of app whose highlight needs to set or remove
     * @param setHighlight : true if MenuBar highlight need to set, false if MenuBar highlight needs to be removed
     */
    public void setOrRemoveMenuBarHighlight(String packageName, boolean setHighlight) {
        TraceLog.entryLog();
        if (mMenuBarSupport == null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_MENUBAR_NULL);
            if (mContext != null) {
                MenuBarSupport.init(mContext);
                MenuBarSupport.getInstance(new MenuBarSupport.OnInitializedListener() {
                    @Override
                    public void onReady(MenuBarSupport menuBarSupport) {
                        TraceLog.entryLog();
                        mMenuBarSupport = menuBarSupport;
                        mLogUtility.info(PhoneHmiLogIds.PMS_MENUBAR_READY,
                                "package: " + packageName + "setHighlight: " + setHighlight);
                        setOrRemoveMenuBarIconHighlight(packageName, setHighlight);
                        TraceLog.exitLog();
                    }
                });
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_MENUBAR_CONTEXT_NULL);
            }
        } else {
            setOrRemoveMenuBarIconHighlight(packageName, setHighlight);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set or remove MenuBar highlight if MenuBarSupport instance not null.
     * @param packageName : package name of app whose highlight needs to set or remove
     * @param status : true if MenuBar highlight need to set, false if MenuBar highlight needs to be removed
     */
    private void setOrRemoveMenuBarIconHighlight(String packageName, boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setOrRemoveMenuBarHighlightPackage: "
                + packageName + "Status: " + status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_MENUBAR_HIGHLIGHT_PACKAGE_STATUS,
                "packageName: " + packageName + " Status: " + status);
        if (mMenuBarSupport != null) {
            if (status) {
                mMenuBarSupport.highlightMenuBarItem(packageName);
            } else {
                mMenuBarSupport.removeMenuBarItemHighlighting(packageName);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setMenuBarHighlight: "
                    + "mMenuBarSupport null");
            mLogUtility.info(PhoneHmiLogIds.PHONE_MENUBAR_HIGHLIGHT_MENUBAR_NULL);
        }
        TraceLog.exitLog();
    }
}

