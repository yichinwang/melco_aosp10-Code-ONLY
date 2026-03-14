/**
 * @file        ContactsObserver.java
 * @brief       Class used for observing both contacts and provider status change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.provider.ContactsContract;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used for observing both contacts status and provider status change in
 *        android ContactsContract provider.
 */
public class ContactsObserver extends ContentObserver {

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of ContactsHandler class.
     */
    private final ContactsHandler mHandler;

    /**
     * @brief Constructor used to set ContactsHandler class object.
     * @param handler : Pass the change in ContactsContract provider to ContactsHandler class.
     */
    public ContactsObserver(Handler handler) {
        super(handler);
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mHandler = (ContactsHandler) handler;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle the change in ContactsContract provider on given uri and handles
     *        the same in ContactsHandler class.
     * @param selfChange : Handles the change.
     * @param uri : Handles the uri in which the change is happened.
     */
    @Override
    public void onChange(boolean selfChange, Uri uri) {
        TraceLog.entryLog();
        super.onChange(selfChange, uri);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Uri:" + uri);

        if (uri != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_OBSERVER_ONCHANGE_URI,
                    uri.toString(),
                    "PhoneService ContactsObserver onChange uri " + uri.toString());
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CO_OC_URI_NULL);
        }

        if (mHandler != null) {
            mHandler.sendMessage(mHandler.obtainMessage(PhoneServiceConstants.CONTACTS_CHANGED, uri));
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Handler is null");
            mLoggerInstance.warn(PhoneServiceLogIds.CO_OC_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for registering the observer.
     * @param context : Context of the using class
     */
    public void registerObserver(Context context) {
        TraceLog.entryLog();
        if (context != null) {
            context.getContentResolver().registerContentObserver(ContactsContract.RawContacts
                    .CONTENT_URI, false, this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Context is null");
            mLoggerInstance.warn(PhoneServiceLogIds.CO_RO_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for removing the observer.
     * @param context : Context of the using class
     */
    public void unregisterObserver(Context context) {
        TraceLog.entryLog();
        if (context != null) {
            context.getContentResolver().unregisterContentObserver(this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Context is null");
            mLoggerInstance.warn(PhoneServiceLogIds.CO_URO_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }
}