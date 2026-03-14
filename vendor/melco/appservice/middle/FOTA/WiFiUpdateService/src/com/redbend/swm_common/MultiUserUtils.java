/*
 *******************************************************************************
 *
 * MultiUserUtils.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.swm_common;

import android.content.ComponentName;
import android.content.Context;
import android.os.UserHandle;
import android.os.UserManager;

import java.lang.reflect.Field;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class MultiUserUtils {

    private static final String LOG_TAG = "MultiUserUtils";
    public static final String MULTI_USER_BROADCAST_FCM = "com.redbend.swmc.fcm";
    public static final String MULTI_USER_BROADCAST_BAIDU = "com.redbend.swmc.baidu";
    public static final String MULTI_USER_BROADCAST_WAP = "com.redbend.swmc.wap";
    public static final String MULTI_USER_BROADCAST_LOCK = "com.redbend.swmc.lock";
    public static final String MULTI_USER_BROADCAST_UNLOCK = "com.redbend.swmc.unlock";
    public static final String MULTI_USER_BROADCAST_RING = "com.redbend.swmc.ring";
    public static final String MULTI_USER_CURRENT_USER_IS_PRIMARY = "com.redbend.swmc.current_user_is_primary_user";
    public static final String MULTI_USER_CURRENT_USER_IS_NO_PRIMARY = "com.redbend.swmc.current_user_is_not_primary_user";
    public static final String MULTI_USER_PERMISSION = "com.redbend.permission.RECEIVE_MULTIUSER_INTENT";

    public static boolean isPrimaryUser(Context context) {
        UserHandle uh = android.os.Process.myUserHandle();
        UserManager um = (UserManager) context.getSystemService(Context.USER_SERVICE);
        if (um != null) {
            long userSerialNumber = um.getSerialNumberForUser(uh);
            if (userSerialNumber != 0) {
                return false;
            }
        }
        return true;
    }

    public static UserHandle getMainUserHandle() {
        UserHandle owner = null;
        UserHandle handle = android.os.Process.myUserHandle();

        Class<?> userHandleClass;
        try {
            userHandleClass = android.os.UserHandle.class;
            Field serviceField;
            serviceField = userHandleClass
                    .getDeclaredField("OWNER");

            serviceField.setAccessible(true);
            owner = (UserHandle) serviceField.get(handle);

        } catch (Exception e) {
            Log.d(LOG_TAG, Log.getStackTraceString(e));
        }
        return owner;
    }

    public static UserHandle getCurrentUserHandle() {
        UserHandle owner = null;
        UserHandle handle = android.os.Process.myUserHandle();

        Class<?> userHandleClass;
        try {
            userHandleClass = android.os.UserHandle.class;
            Field serviceField;
            serviceField = userHandleClass
                    .getDeclaredField("CURRENT");

            serviceField.setAccessible(true);
            owner = (UserHandle) serviceField.get(handle);

        } catch (Exception e) {
            Log.d(LOG_TAG, Log.getStackTraceString(e));
        }
        return owner;
    }

    public static UserHandle getAllUserHandle() {
        UserHandle owner = null;
        UserHandle handle = android.os.Process.myUserHandle();

        Class<?> userHandleClass;
        try {
            userHandleClass = android.os.UserHandle.class;
            Field serviceField;
            serviceField = userHandleClass
                    .getDeclaredField("ALL");

            serviceField.setAccessible(true);
            owner = (UserHandle) serviceField.get(handle);

        } catch (Exception e) {
            Log.d(LOG_TAG, Log.getStackTraceString(e));
        }
        return owner;
    }
    public static ComponentName getComponentName(){
        Log.d(LOG_TAG, "MultiUserUtils#getComponentName");
        return new ComponentName("com.redbend.client", "com.redbend.client.MultiUserBroadcastReceiver");
    }
}
