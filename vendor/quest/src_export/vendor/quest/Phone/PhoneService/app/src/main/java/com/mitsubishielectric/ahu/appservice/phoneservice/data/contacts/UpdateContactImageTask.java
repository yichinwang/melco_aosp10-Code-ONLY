/**
 * @file        UpdateContactImageTask.java
 * @brief       Class used to to update contact images to DB
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praseeda T
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Objects;

/**
 * @brief Async task used to update contact images to DB
 */
public class UpdateContactImageTask extends AsyncTask<Bundle, Void, Void> {

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance to save Application context
     */
    private Context mContext;

    /**
     * Instance of ContactsDbHelper to perform Db operations
     */
    private ContactsDbHelper mContactsDbHelper;

    /**
     * @brief Constructor for UpdateContactImageTask.
     * @param context : Application context
     */
    public UpdateContactImageTask(Context context) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mContext = context;
        mContactsDbHelper = ContactsDbHelper.getDbInstance(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method for handling the contact image save operation
     * @param bundles :  Represents information required for save operation
     */
    @Override
    protected Void doInBackground(Bundle[] bundles) {
        TraceLog.entryLog();
        Bundle bundle = bundles[PhoneServiceConstants.DEFAULT_INDEX_ZERO];
        int hashCode = bundle.getInt(PhoneServiceConstants.ContactBundle.HASH_CODE);
        byte[] contactImage = bundle.getByteArray(PhoneServiceConstants.ContactBundle.IMAGE_ARRAY);
        mLoggerInstance.info(PhoneServiceLogIds.PS_UPDATE_CONTACT_IMAGE_EXECUTE_PARAMS,
                "Hashcode " + hashCode + "Image " + contactImage);
        if (mContactsDbHelper != null) {
            int contactId = mContactsDbHelper.getContactIdForHashcode(hashCode);
            mLoggerInstance.info(PhoneServiceLogIds.PS_UPDATE_CONTACT_IMAGE_CONTACT_ID,
                    "ID " + contactId);
            if (contactId != PhoneServiceConstants.INVALID_VALUE) {
                byte[] existImage = mContactsDbHelper.getContactImageForId(contactId);
                if (existImage != null) {
                    if (!Objects.deepEquals(contactImage, existImage)) {
                        mContactsDbHelper.updateContactImage(contactImage, contactId, true);
                    } else {
                        mLoggerInstance.info(PhoneServiceLogIds.PS_UPDATE_CONTACT_IMAGE_EQUAL);
                    }
                } else {
                    mContactsDbHelper.updateContactImage(contactImage, contactId, false);
                }
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_UPDATE_CONTACT_IMAGE_DB_HELPER_NULL);
        }
        TraceLog.exitLog();
        return null;
    }

}
