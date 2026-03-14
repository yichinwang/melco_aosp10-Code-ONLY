/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
final class MeaaNotificationFilter {

    private final int mId;
    private final @App String mPackageName;
    private @Status
    int mStatus;

    MeaaNotificationFilter(int id, @App String packageName) {
        mId = id;
        mPackageName = packageName;
    }

    int getStatus() {
        return mStatus;
    }

    void setStatus(@Status int status) {
        mStatus = status;
    }

    int getId() {
        return mId;
    }

    String getPackageName() {
        return mPackageName;
    }

    @IntDef({Status.OFF, Status.ON})
    @Retention(RetentionPolicy.SOURCE)
    @interface Status {
        int OFF = 0;
        int ON = 1;
    }

    @StringDef({App.APPDRAWER, App.PHONE})
    @Retention(RetentionPolicy.SOURCE)
    @interface App {
        String APPDRAWER = "com.mitsubishielectric.ahu.appdrawer";
        String PHONE = "com.mitsubishielectric.ahu.app.phone";
    }

    final boolean isBlocked(String packageName, int kind) {
        if (mPackageName.equals(packageName) && mId == kind) {
            return mStatus == Status.OFF;
        }
        return false;
    }

    @Override
    public String toString() {
        return "MeaaNotificationFilter{" +
                "mId=" + mId +
                ", mPackageName='" + mPackageName + '\'' +
                ", mStatus=" + mStatus +
                '}';
    }
}
