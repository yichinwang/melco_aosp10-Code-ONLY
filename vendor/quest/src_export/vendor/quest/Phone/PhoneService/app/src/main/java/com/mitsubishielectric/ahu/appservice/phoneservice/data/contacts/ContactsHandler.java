/**
 * @file        ContactsHandler.java
 * @brief       Class used for handling contacts status and provider status changes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used for handling both contacts status and provider status changes.
 */
public class ContactsHandler extends Handler {

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of ContactsManager class.
     */
    private final ContactsManager mContacts;

    /**
     * @brief Constructor for ContactsHandler.
     * @param contactsManager : Pass contacts change status to ContactsManager class.
     */
    public ContactsHandler(ContactsManager contactsManager) {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mContacts = contactsManager;
    }

    /**
     * @brief The handleMessage() method is invoked when a change is observed in
     *        ContactsObserver.java class.
     * @param msg : Handles the message type which is received from ContactsObserver.java class.
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contacts has been changed");
        mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACTS_HANDLER_HANDLE_MESSAGE_CONTACTS_CHANGED,
                "ContactsHandler handleMessage contacts has been changed",
                "ContactsHandler handleMessage contacts has been changed");
        if (mContacts != null) {
            mContacts.onContactsStatusChanged();
        }
        TraceLog.exitLog();
    }
}