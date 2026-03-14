/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.common.appsdisabler.model;

import java.util.Objects;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class DisabledAppModel {
    private int mErrorCode;
    private boolean mIsDisabledByAppManager;
    private boolean mShouldChangeAvailable;
    private final String mPackageName;

    public DisabledAppModel(int errorCode, boolean isDisabledByAppManager, String packageName) {
        mErrorCode = errorCode;
        mIsDisabledByAppManager = isDisabledByAppManager;
        mPackageName = packageName;
        mShouldChangeAvailable = false;
    }

    public int getErrorCode() {
        return mErrorCode;
    }

    public void setErrorCode(int errorCode) {
        mErrorCode = errorCode;
    }

    public String getPackageName() {
        return mPackageName;
    }

    public boolean isAvailable() {
        return !mIsDisabledByAppManager;
    }

    public boolean isDisabledByAppManager() {
        return mIsDisabledByAppManager;
    }

    public void setDisabledByAppManager(boolean disabledByAppManager) {
        mIsDisabledByAppManager = disabledByAppManager;
    }

    public boolean isShouldChangeAvailable() {
        return mShouldChangeAvailable;
    }

    public void setShouldChangeAvailable(boolean shouldChangeAvailable) {
        mShouldChangeAvailable = shouldChangeAvailable;
    }

    @Override
    public int hashCode() {
        return Objects.hash(mPackageName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DisabledAppModel that = (DisabledAppModel) o;
        return mPackageName != null && mPackageName.equals(that.mPackageName);
    }

    @Override
    public String toString() {
        return new StringBuilder(DisabledAppModel.class.getSimpleName())
                .append(hashCode())
                .append("; packageName:").append(mPackageName)
                .append("; errorCode:").append(mErrorCode)
                .append("; mIsDisabledByAppManager:").append(mIsDisabledByAppManager)
                .toString();
    }
}