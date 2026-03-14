/**
 * @file      ShortcutActionActivity.java
 * @brief     Activity to handle phone shortcut actions.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import android.util.Log;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ShortcutPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.hmi.support.homeapp.HomeSupport;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Activity to handle phone shortcut actions.
 */
public class ShortcutActionActivity extends FragmentActivity {

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Instance of HomeSupport
     */
    private HomeSupport mHomeSupport;

    /**
     * @brief Default constructor
     */
    public ShortcutActionActivity() {
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Overridden method to handle activity create event
     * @param savedInstanceState : Bundle instance
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        Intent intent = getIntent();
        if (intent != null && intent.getAction() != null) {
            String intentAction = intent.getAction();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent action"
                    + intentAction);
            mLogUtility.info(PhoneHmiLogIds.SHORTCUT_ACTION_ACTIVITY_ON_CREATE_INTENT_ACTION, intentAction);
            initHomeSupport(this);
            if (PhoneHmiConstants.ACTION_ON_CLICK_CALL_SHORTCUT.equals(intentAction)) {
                String shortcutId = mHomeSupport.getShortcutData(intent);
                mLogUtility.info(PhoneHmiLogIds.SHORTCUT_ACTION_ACTIVITY_ON_CREATE_SHORTCUT_ID, shortcutId);
                FavoriteContactData shortCutData = mPhoneBookPresenter.getShortcut(shortcutId);
                if (shortCutData != null) {
                    String activeDeviceId = mDeviceDetailsPresenter.getActivePhone();
                    String mDeviceId = shortCutData.getDeviceId();
                    if (mDeviceId != null && activeDeviceId != null && mDeviceId.equals(activeDeviceId)) {
                        mLogUtility.info(PhoneHmiLogIds
                                .PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_ACTIVIE_DEVICE_ID, mDeviceId);
                        //make a call
                        mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, true);
                        mCallDetailsPresenter.dial(shortCutData.getContactNumber(), mDeviceId);
                    } else {
                        //if there is an active call, we process the call and show call end popup
                        List<CallData> callDetails = mCallDetailsPresenter.getCurrentCalls();
                        if (callDetails != null && !callDetails.isEmpty()) {
                            mCallDetailsPresenter.processDial(this, mDeviceId,
                                    (shortCutData.getContactNumber()));
                        } else {
                            //show popup
                            Bundle bundle = new Bundle();
                            bundle.putString(PhoneHmiConstants.KEY_SHORTCUT_ID, shortcutId);
                            ShortcutPopupHandler mShortcutPopupHandler
                                    = new ShortcutPopupHandler(getApplicationContext());
                            mShortcutPopupHandler.showPopup(bundle);
                        }
                    }
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.SAA_OC_SHORTCUT_INTENT_DATA_NULL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No shortcut data found");

            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.SAA_OC_SHORTCUT_INTENT_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Null intent or Action" + intent);
        }
        finish();
        TraceLog.exitLog();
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
                    mLogUtility.info(PhoneHmiLogIds.HOME_SUPPORT_STATUS,
                            "HomeSupport is initialized for ShortcutActionActivity");
                }
            });
        } else {
            mLogUtility.warn(PhoneHmiLogIds.SC_ACTION_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

}
