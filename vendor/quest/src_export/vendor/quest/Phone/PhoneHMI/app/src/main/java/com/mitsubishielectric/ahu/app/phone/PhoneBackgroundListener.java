/**
 * @file      PhoneBackgroundShortcutListener.java
 * @brief     Background class to listen the events from home when PhoneHmi is not active
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Ajithkumar A.V
 */

package com.mitsubishielectric.ahu.app.phone;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.hmi.support.homeapp.HomeSupport;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Background class to listen the events from home when PhoneHmi is not active.
 */
public class PhoneBackgroundListener implements HomeSupport.OnShortcutRemovedListenter {

    /**
     * Context instance
     */
    private static Context sContext;

    /**
     * Static singleton instance
     */
    private static PhoneBackgroundListener sObserverInstance;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of HomeSupport
     */
    private HomeSupport mHomeSupport;

    /**
     * @brief Private Constructor for PhoneBackgroundListener.
     */
    private PhoneBackgroundListener() {
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "background listener initialize");
        sLogUtility.info(PhoneHmiLogIds.PHONE_BACKGROUND_LISTENER_INITIALIZE);
        mPhoneFragmentPresenter.initialize(sContext);
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        initHomeSupport(sContext);
    }


    /**
     * @brief Method to get singleton instance.
     * @param context : context instance
     */
    public static PhoneBackgroundListener getInstance(Context context) {
        if (context != null) {
            sContext = context;
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Null context is passed");
            sLogUtility.info(PhoneHmiLogIds.PHONE_BACKGROUND_LISTENER_GET_INSTANCE,
                    "Null context is passed");
        }
        if (sObserverInstance == null) {
            sObserverInstance = new PhoneBackgroundListener();
        }
        return sObserverInstance;
    }


    /**
     * @brief Method to initiate background listeners.
     */
    public void initiateListeners() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Initiated listeners");
        sLogUtility.info(PhoneHmiLogIds.PHONE_BACKGROUND_LISTENER_INITIATED,
                "Initiated listeners");
        mHomeSupport.subscribeOnShortcutRemoved(this);
    }


    /**
     * @brief Overridden method triggered from home when a shortcut is removed.
     * @param shortcutId : Removed shortcut string id.
     */
    @Override
    public void onRemoved(String shortcutId) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Shortcut id " + shortcutId);
        if (mPhoneBookPresenter != null) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_BACKGROUND_LISTENER_SHORTCUT_ID,
                    "Shortcut id " + shortcutId,
                    "Shortcut id " + shortcutId);
            FavoriteContactData favoriteContactData = mPhoneBookPresenter.getShortcut(shortcutId);
            mPhoneBookPresenter.removeShortcut(shortcutId);
            if (favoriteContactData != null) {
                String deviceId = favoriteContactData.getDeviceId();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "  device id " + deviceId);
                sLogUtility.info(PhoneHmiLogIds.PHONE_BACKGROUND_LISTENER_DEVICE_ID,
                        "device id " + deviceId,
                        "device id " + deviceId);
                mPhoneBookPresenter.updateShortcutFlag(favoriteContactData, deviceId,
                                                       false);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBL_SHORTCUT_ID_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBL_PHONEBOOK_PRSNTR_NULL);
        }


    }

    /**
     * @brief Method used to initialize home support
     * @param context : Instance of Context
     */
    private void initHomeSupport(Context context) {
        TraceLog.entryLog();
        if (context != null) {
            HomeSupport.init(context);
            HomeSupport.getInstance(new HomeSupport.OnInitializedListener() {
                @Override
                public void onReady(HomeSupport homeSupport) {
                    mHomeSupport = homeSupport;
                    sLogUtility.info(PhoneHmiLogIds.HOME_SUPPORT_STATUS,
                            "HomeSupport is initialized for PhoneBackgroundListener");
                }
            });
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "context is null");
        }
        TraceLog.exitLog();
    }
}



