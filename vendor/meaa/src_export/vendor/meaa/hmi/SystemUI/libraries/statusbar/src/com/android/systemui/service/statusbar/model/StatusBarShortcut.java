/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.model;

import android.content.Context;
import android.graphics.drawable.Icon;
import android.os.Parcel;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;

public class StatusBarShortcut implements Parcelable {

    public static final int NO_FEATURE_ID = -1;

    private static final String LOG_TAG = StatusBarShortcut.class.getSimpleName();
    private static final String TITLE = "title";
    private static final String TITLE_RES = "title_res";
    private static final String ICON_RES = "icon";
    private static final String ICON_RES_PACKAGE = "icon_package";
    private static final String FAVORITE_ICON_RES = "favorite_icon";
    private static final String PACKAGE = "package";
    private static final String ID = "id";
    private static final String ENABLED = "enabled";
    private static final String CLICKABLE = "clickable";
    private static final String SECOND_PARTY = "second_party";
    private static final String FEATURE_ID = "feature_id";
    private static final String EXTRA_KEY = "extra_key";
    private static final String EXTRA_VALUE = "extra_value";
    private static final String PROXI_CONFIG = "proxi_config";
    private static final String APP_MANAGER_CODE = "app_manager_code";
    private static final String IS_DISABLED_BY_APP_MANAGER = "is_disabled_by_app_manager";

    private String mShortcutName;
    private String mShortcutResName;
    private String mIconResName;
    private String mIconPackage;
    private Icon mIcon;
    private String mFavoriteIconResName;
    private Icon mFavoriteIcon;
    private String mPackageName;
    private String mUniqueId;
    private boolean mIsEnabled;
    private boolean mIsClickable;
    private boolean mIsSecondPartyAppShortcut;
    private final int mFeatureId;
    private Extra mExtra;
    private String mProxiConfiguration;
    private int mAppManagerErrorCode;
    private boolean mIsDisabledByAppManager;

    public StatusBarShortcut(String uuid, String shortcutName, String shortcutResName, String packageName,
                             String iconPackage, String iconResName, String favoriteIconResName,
                             boolean isSecondParty, int featureId) {
        mUniqueId = uuid;
        mShortcutName = shortcutName;
        mShortcutResName = shortcutResName;
        mIconResName = iconResName;
        mIconPackage = iconPackage;
        mFavoriteIconResName = favoriteIconResName;
        mPackageName = packageName;
        mIsEnabled = true;
        mIsClickable = true;
        mIsSecondPartyAppShortcut = isSecondParty;
        mFeatureId = featureId;
    }

    public StatusBarShortcut(StatusBarShortcut statusBarShortcut) {
        mUniqueId = statusBarShortcut.mUniqueId;
        mShortcutName = statusBarShortcut.mShortcutName;
        mShortcutResName = statusBarShortcut.mShortcutResName;
        mIconResName = statusBarShortcut.mIconResName;
        mIconPackage = statusBarShortcut.mIconPackage;
        mIcon = statusBarShortcut.mIcon;
        mFavoriteIconResName = statusBarShortcut.mFavoriteIconResName;
        mFavoriteIcon = statusBarShortcut.mFavoriteIcon;
        mPackageName = statusBarShortcut.mPackageName;
        mIsEnabled = statusBarShortcut.mIsEnabled;
        mIsClickable = statusBarShortcut.mIsClickable;
        mIsSecondPartyAppShortcut = statusBarShortcut.mIsSecondPartyAppShortcut;
        mFeatureId = statusBarShortcut.mFeatureId;
    }

    private StatusBarShortcut(Parcel in) {
        mUniqueId = in.readString();
        mShortcutName = in.readString();
        mShortcutResName = in.readString();
        mPackageName = in.readString();
        mIsEnabled = in.readInt() == 1;
        mIsClickable = in.readInt() == 1;
        mIconResName = in.readString();
        mIconPackage = in.readString();
        mIsSecondPartyAppShortcut = in.readInt() == 1;
        mIcon = in.readParcelable(Icon.class.getClassLoader());
        mFavoriteIconResName = in.readString();
        mFavoriteIcon = in.readParcelable(Icon.class.getClassLoader());
        mFeatureId = in.readInt();
        mProxiConfiguration = in.readString();
        mExtra = in.readParcelable(Extra.class.getClassLoader());
        mAppManagerErrorCode = in.readInt();
        mIsDisabledByAppManager = in.readInt() == 1;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StatusBarShortcut that = (StatusBarShortcut) o;
        return mFeatureId == that.mFeatureId &&
                Objects.equals(mUniqueId, that.mUniqueId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mUniqueId, mFeatureId);
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mUniqueId);
        dest.writeString(mShortcutName);
        dest.writeString(mShortcutResName);
        dest.writeString(mPackageName);
        dest.writeInt(mIsEnabled ? 1 : 0);
        dest.writeInt(mIsClickable ? 1 : 0);
        dest.writeString(mIconResName);
        dest.writeString(mIconPackage);
        dest.writeInt(mIsSecondPartyAppShortcut ? 1 : 0);
        dest.writeParcelable(mIcon, 0);
        dest.writeString(mFavoriteIconResName);
        dest.writeParcelable(mFavoriteIcon, 0);
        dest.writeInt(mFeatureId);
        dest.writeString(mProxiConfiguration);
        dest.writeParcelable(mExtra, 0);
        dest.writeInt(mAppManagerErrorCode);
        dest.writeInt(mIsDisabledByAppManager ? 1 : 0);
    }

    public static JSONObject serialize(StatusBarShortcut s) {
        JSONObject o = new JSONObject();
        try {
            o.put(TITLE, s.mShortcutName);
            o.put(TITLE_RES, s.mShortcutResName);
            o.put(ICON_RES, s.mIconResName);
            o.put(ICON_RES_PACKAGE, s.mIconPackage);
            o.put(FAVORITE_ICON_RES, s.mFavoriteIconResName);
            o.put(PACKAGE, s.mPackageName);
            o.put(ID, s.mUniqueId);
            o.put(SECOND_PARTY, s.mIsSecondPartyAppShortcut);
            o.put(FEATURE_ID, s.mFeatureId);
            o.put(PROXI_CONFIG, s.mProxiConfiguration);
            if (s.mExtra != null) {
                o.put(EXTRA_KEY, s.mExtra.getKey());
                o.put(EXTRA_VALUE, s.mExtra.getIntValue());
            }
            o.put(APP_MANAGER_CODE, s.mAppManagerErrorCode);
            o.put(IS_DISABLED_BY_APP_MANAGER, s.isDisabledByAppManager());
        } catch (JSONException e) {
            GLog.w(LOG_TAG, "Failed to serialize shortcut " + s.toString());
        }
        return o;
    }

    public static StatusBarShortcut deserialize(JSONObject o) {
        StatusBarShortcut shortcut = null;
        try {

            final String id = o.getString(ID);
            final String title = o.getString(TITLE);
            final String titleRes = o.has(TITLE_RES) ? o.getString(TITLE_RES) : null;
            final String packageApp = o.getString(PACKAGE);
            final String iconResPackage = o.has(ICON_RES_PACKAGE) ? o.getString(ICON_RES_PACKAGE) : null;
            final String iconRes = o.has(ICON_RES) ? o.getString(ICON_RES) : null;
            final String favoriteIconRes = o.has(FAVORITE_ICON_RES) ? o.getString(FAVORITE_ICON_RES) : null;

            final boolean secondParty = o.has(SECOND_PARTY) ? o.getBoolean(SECOND_PARTY) : false;
            final int featureID = o.has(FEATURE_ID) ? o.getInt(FEATURE_ID) : -1;

            final int appManagerErrorCode = o.has(APP_MANAGER_CODE) ? o.getInt(APP_MANAGER_CODE) : 0;
            final boolean isDisabledByAppManager = o.has(IS_DISABLED_BY_APP_MANAGER)
                    && o.getBoolean(IS_DISABLED_BY_APP_MANAGER);

            final String proxiValue = o.has(PROXI_CONFIG) ? o.getString(PROXI_CONFIG) : null;

            shortcut = new StatusBarShortcut(
                    id,
                    title,
                    titleRes,
                    packageApp,
                    iconResPackage,
                    iconRes,
                    favoriteIconRes,
                    secondParty,
                    featureID);
            shortcut.setProxiConfiguration(proxiValue);
            shortcut.setAppManagerDisabledCode(appManagerErrorCode);
            shortcut.setIsDisabledByAppManager(isDisabledByAppManager);

            GLog.d(LOG_TAG, "deserialize(): shortcut - " + shortcut);

            if( o.has(EXTRA_KEY)) {
                final String extraKey = o.getString(EXTRA_KEY);
                final int extraValue = o.has(EXTRA_VALUE) ? o.getInt(EXTRA_VALUE) : -1;
                if (extraKey != null) {
                    shortcut.setExtra(new Extra(extraKey, extraValue));
                }
            }
        } catch (JSONException e) {
            GLog.w(LOG_TAG, "Failed to deserialize shortcut " + o.toString());
        }
        return shortcut;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<StatusBarShortcut> CREATOR = new Creator<StatusBarShortcut>() {
        @Override
        public StatusBarShortcut createFromParcel(Parcel in) {
            return new StatusBarShortcut(in);
        }

        @Override
        public StatusBarShortcut[] newArray(int size) {
            return new StatusBarShortcut[size];
        }
    };

    public String getUniqueId() {
        return mUniqueId;
    }

    public String getName() {
        return mShortcutName;
    }

    public String getShortcutResourceName() {
        return mShortcutResName;
    }

    public Icon getIcon() {
        return mIcon;
    }

    public void setTitle(String title) {
        mShortcutName = title;
    }

    public void setIcon(Icon icon) {
        mIcon = icon;
    }

    public Icon getFavoriteIcon() {
        if (mFavoriteIcon == null) {
            return mIcon;
        }
        return mFavoriteIcon;
    }

    public void setFavoriteIcon(Icon icon) {
        mFavoriteIcon = icon;
    }

    public void setDefaultIcons(Context c) {
        mIcon = DefaultIconProvider.getInstance().getDefaultIcon(
                c, mUniqueId, mIconPackage, mIconResName, false);

        if (mFavoriteIconResName != null) {
            mFavoriteIcon = DefaultIconProvider.getInstance().getDefaultIcon(
                    c, mUniqueId, mIconPackage, mFavoriteIconResName, true);
        }
    }

    public int getFeatureId() {
        return mFeatureId;
    }

    public String getPackageName() {
        return mPackageName;
    }

    public void setPackageName(String packageName) {
        mPackageName = packageName;
    }

    public boolean isEnabled() {
        return mIsEnabled;
    }

    public void setEnabled(boolean enabled) {
        mIsEnabled = enabled;
    }

    public boolean isClickable() {
        return mIsClickable;
    }

    public void setClickable(boolean clickable) {
        mIsClickable = clickable;
    }

    public boolean isSecondPartyApp() {
        return mIsSecondPartyAppShortcut;
    }

    public void setExtra(Extra extra) {
        mExtra = extra;
    }

    public Extra getExtra() {
        return mExtra;
    }

    public String getProxiConfiguration() {
        return mProxiConfiguration;
    }

    public void setProxiConfiguration(String proxiConfiguration) {
        mProxiConfiguration = proxiConfiguration;
    }

    public int getAppManagerErrorCode() {
        return mAppManagerErrorCode;
    }
    public void setAppManagerDisabledCode(int appManagerErrorCode) {
        mAppManagerErrorCode = appManagerErrorCode;
    }
    public boolean isDisabledByAppManager() {
        return mIsDisabledByAppManager;
    }
    public void setIsDisabledByAppManager(boolean isDisabledByAppManager) {
        mIsDisabledByAppManager = isDisabledByAppManager;
    }

    @Override
    public String toString() {
        return "StatusBarShortcut{" +
                "mShortcutName='" + mShortcutName + '\'' +
                ", mShortcutResName='" + mShortcutResName + '\'' +
                ", mIconResName='" + mIconResName + '\'' +
                ", mIconPackage='" + mIconPackage + '\'' +
                ", mIcon=" + mIcon +
                ", mFavoriteIconResName='" + mFavoriteIconResName + '\'' +
                ", mFavoriteIcon=" + mFavoriteIcon +
                ", mPackageName='" + mPackageName + '\'' +
                ", mUniqueId='" + mUniqueId + '\'' +
                ", mIsEnabled=" + mIsEnabled +
                ", mIsClickable=" + mIsClickable +
                ", mIsSecondPartyAppShortcut=" + mIsSecondPartyAppShortcut +
                ", mFeatureId=" + mFeatureId +
                ", mExtra=" + mExtra +
                ", mProxiConfiguration='" + mProxiConfiguration + '\'' +
                ", mAppManagerErrorCode=" + mAppManagerErrorCode +
                ", mIsDisabledByAppManager=" + mIsDisabledByAppManager +
                '}';
    }

    public String toShortString() {
        return "StatusBarShortcut{" +
                "PackageName='" + mPackageName +
                ", IsEnabled=" + mIsEnabled +
                ", IsClickable=" + mIsClickable +
                ", AppManagerErrorCode=" + mAppManagerErrorCode +
                ", IsDisabledByAppManager=" + mIsDisabledByAppManager +
                '}';
    }
}



