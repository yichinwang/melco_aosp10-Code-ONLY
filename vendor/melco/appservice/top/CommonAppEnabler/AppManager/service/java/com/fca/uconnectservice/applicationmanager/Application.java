/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.applicationmanager;

import android.annotation.NonNull;

import com.fca.uconnectservice.installconditions.InstallConditions;
import com.fca.uconnectservice.AppManagerConstants;

/**
 * Application is a class which is used as an abstraction of an application.
 * <p>
 *
 * @author Oleksandr Nikitin
 */

public class Application {

    private final Boolean mTbmPresent;
    private final Boolean mECaller;
    private final boolean mErrorCaller;
    private int mErrorStatus = 0;

    public Application(@NonNull String packageName) {
        mTbmPresent = InstallConditions.isTbmPresenceRequired(packageName);
        if (packageName.equals(AppManagerConstants.ASSIST_APK)) {
            mECaller = true;
        } else {
            mECaller = false;
        }
        if (packageName.equals(AppManagerConstants.SOS_APK)) {
            mErrorCaller = true;
        } else {
            mErrorCaller = false;
        }
    }

    public Boolean getmTbmPresent() {
        return mTbmPresent;
    }

    public int getmErrorStatus() {
        return mErrorStatus;
    }

    public void setmErrorStatus(int errorStatus) {
        mErrorStatus = errorStatus;
    }

    public Boolean getmECaller() {
        return mECaller;
    }

    public boolean getmErrorCaller() {
        return mErrorCaller;
    }
}
