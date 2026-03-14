/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar;

import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Bundle;
import android.os.UserHandle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;


/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 *
 * @hide
 */
public final class Starter {

    private int mSecondaryUser = UserHandle.USER_NULL;

    private static class InstanceHolder {
        static final Starter sInstance = new Starter();
    }

    private Starter() {
    }

    public static Starter getInstance() {
        return InstanceHolder.sInstance;
    }

    /**
     * @hide
     * @param userId
     */
    void onUserChanged(int userId) {
        mSecondaryUser = userId;
    }

    /**
     * @hide
     * @param userId
     */
    void onUserUnlocked(int userId) {
        mSecondaryUser = userId;
    }

    /**
     *
     * @param context
     * @param intent
     * @hide
     */
    public final void startActivity(Context context, Intent intent) {
        checkUser();
        context.startActivityAsUser(intent, new UserHandle(mSecondaryUser));
    }


    /**
     *
     * @param context
     * @param intent
     * @hide
     */
    public final void startActivity(Context context, Intent intent, @Nullable Bundle options) {
        checkUser();
        context.startActivityAsUser(intent, options, new UserHandle(mSecondaryUser));
    }

    /**
     *
     * @param context
     * @param intent
     * @hide
     */
    public final void sendBroadCast(Context context, Intent intent) {
        checkUser();
        context.sendBroadcastAsUser(intent, new UserHandle(mSecondaryUser));
    }

    public final void registerContentObserver(Context context, @NonNull Uri uri, boolean notifyForDescendants,
                                              @NonNull ContentObserver observer) {
        GLog.i("users", "registerCategoryObserver  user= " + mSecondaryUser);
        checkUser();
        context.getContentResolver().registerContentObserver(uri, notifyForDescendants, observer, mSecondaryUser);
    }

    private void checkUser() {
        if(mSecondaryUser == UserHandle.USER_NULL) {
            GLog.i("users", "user = USER_NULL  ");
            mSecondaryUser = UserHandle.USER_OWNER;
        }
    }
}
