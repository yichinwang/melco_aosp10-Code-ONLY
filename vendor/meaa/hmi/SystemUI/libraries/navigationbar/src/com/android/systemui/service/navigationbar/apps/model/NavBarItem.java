/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.apps.model;

import android.graphics.drawable.Icon;
import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import android.text.TextUtils;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;

/**
 * Created by Artur Menchenko (amenchenko@globallogic.com) on 07.06.18.
 */
public final class NavBarItem implements AppItem {

    public static final int NO_FEATURE = -1;
    public static final int UNDEFINED_COLOR = -1;
    public static final String DYNAMIC_VIEW_TAG = "_dynamic_view_";

    private @StringRes int mAppNameId;
    private String mPackageName;
    @DrawableRes
    private int mImageResId;
    private String mId;
    private Icon mDynamicIcon;
    private String mDynamicLabel;
    private int mDynamicLabelColor = UNDEFINED_COLOR;
    private String mDynamicIconResName;
    private boolean mVisible;
    private boolean mIsDisabledByOta;
    private boolean mIsActive = true;
    private boolean mIsApplicationAvailable = false;
    private String mDynamicPackageName;
    private final int mFeatureId;
    private final String mIntentAction;
    private final Extra mIntentExtra;
    @AppState
    private int mState = NORMAL;
    @CaretState
    private int mCaretState = MenuBarSupport.CARET_NONE;
    private RemoteViews mDynamicRemoteView;

    public NavBarItem(int appNameId, @DrawableRes int imageResId, String packageName) {
        this(null, appNameId, imageResId, packageName);
    }

    public NavBarItem(@Nullable String id, int appNameId, @DrawableRes int imageResId, String packageName) {
        this(id, appNameId, imageResId, packageName, true, NO_FEATURE, null, null);
    }

    public NavBarItem(@Nullable String id, int appNameId, @DrawableRes int imageResId, String packageName,
                      boolean visible, int featureId, String intentAction,  Extra intentExtra) {
        mId = id;
        mAppNameId = appNameId;
        mImageResId = imageResId;
        mPackageName = packageName;
        mVisible = visible;
        mFeatureId = featureId;
        mIntentAction = intentAction;
        mIntentExtra = intentExtra;
    }

    public @StringRes int getAppNameId() {
        return mAppNameId;
    }

    @DrawableRes
    public int getImageResId() {
        return mImageResId;
    }

    public void setImageResId(@DrawableRes int imageResId) {
        mImageResId = imageResId;
    }

    public int getFeatureId() {
        return mFeatureId;
    }

    /**
     * Returns priority package for current item. If dynamic package name is set, returns it,
     * otherwise returns default package name.
     */
    public String getPriorityPackageName() {
        return hasDynamicPackage() ? mDynamicPackageName : mPackageName;
    }

    public final boolean hasDynamicPackage() {
        boolean result = true;
        if (!TextUtils.isEmpty(mDynamicPackageName)) {
            if (mDynamicPackageName.equals("null")) {
                result = false;
            }
        } else {
            result = false;
        }
        return result;
    }

    public final boolean hasDynamicLabel() {
        boolean result = true;
        if (!TextUtils.isEmpty(mDynamicLabel)) {
            if (mDynamicLabel.equals("null")) {
                result = false;
            }
        } else {
            result = false;
        }
        return result;
    }

    public boolean isDisabledByOta() {
        return mIsDisabledByOta;
    }

    public void setIsDisabledByOta(boolean isDisabledByOta) {
        mIsDisabledByOta = isDisabledByOta;
    }

    @Nullable
    public String getDynamicPackageName() {
        return mDynamicPackageName;
    }

    @Nullable
    public String getDefaultPackageName() {
        return mPackageName;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof NavBarItem
                && getPriorityPackageName() != null
                && getPriorityPackageName().equals(((NavBarItem) obj).getPriorityPackageName())
                && mFeatureId == ((NavBarItem) obj).mFeatureId;
    }

    @Override
    public int hashCode() {
        int result = mId.hashCode();
        result = 31 * result + mPackageName.hashCode();
        return result;
    }

    @Nullable
    public String getId() {
        return mId;
    }

    public final void setDynamicIcon(@Nullable Icon icon) {
        mDynamicIcon = icon;
    }

    @Nullable
    public final Icon getDynamicIcon() {
        return mDynamicIcon;
    }

    @Nullable
    public final String getDynamicIconResName() {
        return mDynamicIconResName;
    }

    public final void setDynamicIconResName(String resName) {
        mDynamicIconResName = resName;
    }

    public void setDynamicPackageName(String dynamicPackageName) {
        mDynamicPackageName = dynamicPackageName;
    }

    @Nullable
    public RemoteViews getDynamicRemoteView() {
        return mDynamicRemoteView;
    }

    public void setDynamicRemoteView(RemoteViews dynamicRemoteView) {
        mDynamicRemoteView = dynamicRemoteView;
    }

    @Nullable
    public String getDynamicLabel() {
        return mDynamicLabel;
    }

    public void setDynamicLabel(String dynamicLabel) {
        mDynamicLabel = dynamicLabel;
    }

    public int getDynamicLabelColor() {
        return mDynamicLabelColor;
    }

    /**
     * Allows to change the MenuBarItem label color from outside via calling an appropriate API method.
     * @param dynamicLabelColor the color value. Whenever it is set and its value differs from -1
     *                          this value will be used as the preferred value for the text color
     *                          (the textColor value set from xml will be ignored).
     *                          In case this value = -1 the default textColor specified for a
     *                          current theme will be used.
     */
    public void setDynamicLabelColor(int dynamicLabelColor) {
        mDynamicLabelColor = dynamicLabelColor;
    }

    public boolean isVisible() {
        return mVisible;
    }

    public void setVisible(boolean visible) {
        mVisible = visible;
    }

    public boolean isActive() {
        return mIsActive;
    }

    public void setActive(boolean active) {
        mIsActive = active;
    }

    public boolean isApplicationAvailable() {
        return mIsApplicationAvailable;
    }

    public void setApplicationAvailable(boolean isApplicationAvailable) {
        mIsApplicationAvailable = isApplicationAvailable;
    }

    @Override
    public void setState(int state) {
        mState = state;
    }

    @AppState
    @Override
    public int getState() {
        return mState;
    }

    @CaretState
    @Override
    public int getCaretState() {
        return mCaretState;
    }

    @Override
    public void setCaretState(@CaretState int caretState) {
        mCaretState = caretState;
    }

    public String getIntentAction() {
        return mIntentAction;
    }

    public Extra getIntentExtra() {
        return mIntentExtra;
    }

    @Override
    public String toString() {
        return "NavBarItem{" +
                "mAppName='" + mAppNameId + '\'' +
                ", mPackageName='" + mPackageName + '\'' +
                ", mDynamicPackageName='" + mDynamicPackageName + '\'' +
                ", mFeatureId='" + mFeatureId + '\'' +
                ", mIntentAction='" + mIntentAction + '\'' +
                ", mIntentExtra='" + mIntentExtra + '\'' +
                ", mCaretState='" + mCaretState + '\'' +
                ", mDynamicIconResName='" + mDynamicIconResName + '\'' +
                '}';
    }

    public static final class Extra {
        private String mKey;
        private String mValue;


        public Extra(String key, String value) {
            mKey = key;
            mValue = value;
        }

        public String getKey() {
            return mKey;
        }

        public String getValue() {
            return mValue;
        }

        @Override
        public String toString() {
            return "Extra{" +
                    "mKey='" + mKey + '\'' +
                    ", mValue='" + mValue + '\'' +
                    '}';
        }
    }
}
