/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model;

import android.os.Bundle;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Objects;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class Shortcut implements Cloneable {
    private static final String TAG = Shortcut.class.getSimpleName();
    private final int mId;
    private final int mShortcutType;
    private int mPosition;
    private String mAndroidShortcutId;
    private String mAndroidShortcutPackage;
    private Bundle mBundle;
    private boolean mIsNeedToUpdateBundle;

    public Shortcut(int shortcutId, int position, Bundle bundle) {
        mId = shortcutId;
        mPosition = position;
        mBundle = bundle;
        mShortcutType = ShortcutType.CUSTOM_SHORTCUT.mType;
    }

    public Shortcut(String shortcutId, String androidShortcutPackage, int position) {
        //TODO rethink this
        mId = shortcutId.concat(androidShortcutPackage).hashCode();

        mAndroidShortcutId = shortcutId;
        mAndroidShortcutPackage = androidShortcutPackage;
        mPosition = position;
        mShortcutType = ShortcutType.ANDROID_SHORTCUT.mType;
    }

    public int getPosition() {
        return mPosition;
    }

    public void setPosition(int position) {
        mPosition = position;
    }

    public int getId() {
        return mId;
    }

    public String getAndroidShortcutId() {
        return mAndroidShortcutId;
    }

    public String getAndroidShortcutPackage() {
        return mAndroidShortcutPackage;
    }

    public int getShortcutType() {
        return mShortcutType;
    }

    public Bundle getBundle() {
        return mBundle;
    }

    public void setBundle(Bundle bundle) {
        GLog.w(TAG, "setBundle() mId: " + mId + "; bundle: " + bundle.toString());
        mBundle = bundle;
    }

    public boolean isNeedToUpdateBundle() {
        return mIsNeedToUpdateBundle;
    }

    public void setNeedToUpdateBundle(boolean isNeedToUpdateBundle) {
        GLog.w(TAG, "setNeedToUpdateBundle() mId: " + mId +
                "; isNeedToUpdateBundle: " + isNeedToUpdateBundle);
        mIsNeedToUpdateBundle = isNeedToUpdateBundle;
    }

    @Override
    public Shortcut clone() {
        Shortcut shortcutClone = null;
        try {
            shortcutClone = (Shortcut) super.clone();
        } catch (CloneNotSupportedException e) {
            GLog.w(TAG, "Error while cloning shortcut.");
        }
        return shortcutClone;
    }

    @Override
    public String toString() {
        return "Shortcut{" +
                "mId=" + mId +
                ", mPosition=" + mPosition +
                ", mShortcutType=" + mShortcutType +
                ", mAndroidShortcutId=" + mAndroidShortcutId +
                ", mAndroidShortcutPackage=" + mAndroidShortcutPackage +
                ", mBundle=" + (mBundle != null ? mBundle.toString() : null) +
                ", mIsNeedToUpdateBundle=" + mIsNeedToUpdateBundle +
                '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final Shortcut shortcut = (Shortcut) o;
        return mId == shortcut.mId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(mId);
    }
}
