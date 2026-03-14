/**
 * @file      PhoneDbHandler.java
 * @brief     Used to get device details from db
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is used to get the datas from the database.
 */
public class PhoneDbHandler {

    /**
     * @brief This function is called to get the paired device name.
     *
     * @param context Context of the using class
     * @return Device name
     */
    public String getPairedDeviceName(Context context) {
        TraceLog.entryLog();
        String deviceName = "";
        String uri = "content://" + PhoneConstants.DB_AUTHORITY + "/" + PhoneConstants.DB_PATH;
        Cursor cursor = context.getContentResolver().query(Uri.parse(uri), null,
                null, null, null);
        if (cursor != null) {
            cursor.moveToLast();
            deviceName = cursor.getString(cursor.getColumnIndex(PhoneConstants.COLUMN_DEVICE_NAME));
            cursor.close();
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceName:" + deviceName);
        TraceLog.exitLog();
        return deviceName;
    }
}
