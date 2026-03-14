/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.mitsubishielectric.ahu.hmi.common.appsdisabler.TBMAppsStatusHelper;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.view.IconDrawable;

import static android.content.pm.PackageManager.NameNotFoundException;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 * Updated by artur.menchenko@globallogic.com on 18/08/20.
 */

public final class R1LApplication implements Parcelable {
    private static final String LOG_TAG = R1LApplication.class.getSimpleName();

    private String mUniqueAppName;
    private String mLabel;
    private String mImageRes = "";
    private String mTemporaryImageRes = "";
    private Bitmap mImageData;
    private Bitmap mTemporaryImageData;
    private String mPackageName;
    private boolean mIsFavorite = false;
    private boolean mIsEnabled = true;
    private boolean mIsDisabledByAppManager = false;
    private int mAppManagerErrorCode = 0;
    private int mTBMEnableCode = 0;
    private int mFeatureId = -1;
    private boolean mIsAvailable = true;
    private boolean mIsDisabledByOta = false;
    private List<String> mCategories;
    private String mShortLabel;
    private boolean mIsSecondPartyApp = false;
    private boolean mIsDisabledByAntiTheft = false;
    private boolean mIsDisabledByCarInMotion = false;
    private boolean mIsShortcutEnabled = false;
    private String mImageNotificationRes = "";


    public R1LApplication(String name, String packageName) {
        mUniqueAppName = name;
        mPackageName = packageName;
    }

    public static R1LApplication copy(R1LApplication application) {
        R1LApplication copy = new R1LApplication(
                application.getUniqueName(), application.getPackageName());
        copy.mLabel = application.getLabel();
        copy.mImageRes = application.getImageRes();
        copy.mTemporaryImageRes = application.getTemporaryImageRes();
        copy.mImageData = application.getImageData();
        copy.mTemporaryImageData = application.getTemporaryImageData();
        copy.mIsFavorite = application.isFavorite();
        copy.mIsEnabled = application.isEnabled();
        copy.mIsDisabledByAppManager = application.isDisabledByAppManager();
        copy.mAppManagerErrorCode = application.getAppManagerErrorCode();
        copy.mTBMEnableCode = application.getTBMEnableCode();
        copy.mFeatureId = application.getFeatureId();
        copy.mIsAvailable = application.isAvailable();
        copy.mIsDisabledByOta = application.isDisabledByOta();
        copy.mCategories = application.getCategories();
        copy.mShortLabel = application.getShortLabel();
        copy.mIsSecondPartyApp = application.isSecondPartyApp();
        copy.mIsDisabledByAntiTheft = application.isDisabledByAntiTheft();
        copy.mIsDisabledByCarInMotion = application.isDisabledByCarInMotion();
        copy.mImageNotificationRes = application.getImageNotificationRes();
        return copy;
    }

    protected R1LApplication(Parcel in) {
        mUniqueAppName = in.readString();
        mLabel = in.readString();
        mImageRes = in.readString();
        mTemporaryImageRes = in.readString();
        mImageData = in.readParcelable(Bitmap.class.getClassLoader());
        mTemporaryImageData = in.readParcelable(Bitmap.class.getClassLoader());
        mPackageName = in.readString();
        mIsFavorite = in.readByte() != 0;
        mIsEnabled = in.readByte() != 0;
        mIsDisabledByAppManager = in.readByte() != 0;
        mAppManagerErrorCode = in.readInt();
        mTBMEnableCode = in.readInt();
        mFeatureId = in.readInt();
        mIsAvailable = in.readByte() != 0;
        mIsDisabledByOta = in.readByte() != 0;
        mCategories = in.createStringArrayList();
        mShortLabel = in.readString();
        mIsSecondPartyApp = in.readByte() != 0;
        mIsDisabledByAntiTheft = in.readByte() != 0;
        mIsShortcutEnabled = in.readByte() != 0;
        mIsDisabledByCarInMotion = in.readByte() != 0;
        mImageNotificationRes = in.readString();
     }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mUniqueAppName);
        dest.writeString(mLabel);
        dest.writeString(mImageRes);
        dest.writeString(mTemporaryImageRes);
        dest.writeParcelable(mImageData, flags);
        dest.writeParcelable(mTemporaryImageData, flags);
        dest.writeString(mPackageName);
        dest.writeByte((byte) (mIsFavorite ? 1 : 0));
        dest.writeByte((byte) (mIsEnabled ? 1 : 0));
        dest.writeByte((byte) (mIsDisabledByAppManager ? 1 : 0));
        dest.writeInt(mAppManagerErrorCode);
        dest.writeInt(mTBMEnableCode);
        dest.writeInt(mFeatureId);
        dest.writeByte((byte) (mIsAvailable ? 1 : 0));
        dest.writeByte((byte) (mIsDisabledByOta ? 1 : 0));
        dest.writeStringList(mCategories);
        dest.writeString(mShortLabel);
        dest.writeByte((byte) (mIsSecondPartyApp ? 1 : 0));
        dest.writeByte((byte) (mIsDisabledByAntiTheft ? 1 : 0));
        dest.writeByte((byte) (mIsShortcutEnabled ? 1 : 0));
        dest.writeByte((byte) (mIsDisabledByCarInMotion ? 1 : 0));
        dest.writeString(mImageNotificationRes);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<R1LApplication> CREATOR = new Creator<R1LApplication>() {
        @Override
        public R1LApplication createFromParcel(Parcel in) {
            return new R1LApplication(in);
        }

        @Override
        public R1LApplication[] newArray(int size) {
            return new R1LApplication[size];
        }
    };

    public String getUniqueName() {
        return mUniqueAppName;
    }

    public boolean isSecondPartyApp() {
        return mIsSecondPartyApp;
    }

    public void setIsSecondPartyApp(boolean isSecondPartyApp) {
        mIsSecondPartyApp = isSecondPartyApp;
    }

    public int getAppManagerErrorCode() {
        return mAppManagerErrorCode;
    }

    public void setAppManagerErrorCode(int appManagerErrorCode) {
        mAppManagerErrorCode = appManagerErrorCode;
    }

    public void setTBMEnableCode(int code) {
        mTBMEnableCode = code;
    }

    public int getTBMEnableCode() {
        return mTBMEnableCode;
    }

    public boolean isDisabledByAppManager() {
        return mIsDisabledByAppManager;
    }

    public void setIsDisabledByAppManager(boolean isDisabledByAppManager) {
        mIsDisabledByAppManager = isDisabledByAppManager;
    }

    public String getLabel() {
        return mLabel;
    }

    public String getImageRes() {
        return mImageRes;
    }

    public String getImageNotificationRes() {
        return mImageNotificationRes;
    }

    public String getTemporaryImageRes() {
        return mTemporaryImageRes;
    }

    public Bitmap getImageData() {
        return mImageData;
    }

    public Bitmap getTemporaryImageData() {
        return mTemporaryImageData;
    }

    public static Drawable getImageDrawable(Context context, String packageName) throws NameNotFoundException {
        final Drawable appDrawable = context.getPackageManager().getApplicationIcon(packageName);
        final int width = context.getResources().
                getDimensionPixelSize(hmi.common.resources.R.dimen.app_grid_item_icon_container_width);
        final int height = context.getResources().
                getDimensionPixelSize(hmi.common.resources.R.dimen.app_grid_item_icon_container_height);
        return  new IconDrawable(appDrawable, width, height);
    }

    public String getPackageName() {
        return mPackageName;
    }

    public List<String> getCategories() {
        return mCategories;//NOSONAR
    }

    public boolean isFavorite() {
        return mIsFavorite;
    }

    public boolean isEnabled() {
        return mIsEnabled;
    }

    public int getFeatureId() {
        return mFeatureId;
    }

    public boolean isAvailable() {
        return mIsAvailable;
    }

    public boolean isDisabledByOta() {
        return mIsDisabledByOta;
    }

    public boolean isShortcutEnabled() {
        return mIsShortcutEnabled;
    }

    public void setLabel(String label) {
        mLabel = label;
    }

    public void setImageRes(String imageRes) {
        mImageRes = imageRes;
    }

    public void setImageNotificationRes(String imageNotificationRes) {
        mImageNotificationRes = imageNotificationRes;
    }

    public void setTemporaryImageRes(String imageTRes) {
        mTemporaryImageRes = imageTRes;
    }

    public void setTemporaryImageData(Bitmap imageData) {
        mTemporaryImageData = imageData;
    }

    public void resetTemporaryImage() {
        mTemporaryImageData = null;
        mTemporaryImageRes = "";
    }

    public void setImageData(Bitmap imageData) {
        mImageData = imageData;
    }

    public void setPackageName(String packageName) {
        mPackageName = packageName;
    }

    public void setFavorite(boolean favorite) {
        mIsFavorite = favorite;
    }

    public void setEnabled(boolean enabled) {
        mIsEnabled = enabled;
    }

    public void setFeatureId(int featureId) {
        mFeatureId = featureId;
    }

    public void setAvailable(boolean available) {
        mIsAvailable = available;
    }

    public void setShortcutEnabled(boolean shortcutEnabled) {
        mIsShortcutEnabled = shortcutEnabled;
    }

    public void setIsDisabledByOta(boolean disabled) {
        mIsDisabledByOta = disabled;
    }

    public void setCategories(List<String> categories) {
        mCategories = categories;//NOSONAR
    }

    public boolean isDisabledByAntiTheft() {
        return mIsDisabledByAntiTheft;
    }

    public void setIsDisabledByAntiTheft(boolean isDisabledByAntiTheft) {
        mIsDisabledByAntiTheft = isDisabledByAntiTheft;
    }

    public boolean isDisabledByTBM() {
        return TBMAppsStatusHelper.isAppDisabledByTBM(mTBMEnableCode);
    }

    public boolean isDisabledByCarInMotion() {
        return mIsDisabledByCarInMotion;
    }

    public void setDisabledByCarInMotion(boolean disabledByCarInMotion) {
        mIsDisabledByCarInMotion = disabledByCarInMotion;
    }

    public boolean isAppAllowedForTabAll(String... candidateNames) {//NOSONAR
        boolean result = true;
        String uniqueAppName = getUniqueName();
        if (Arrays.stream(candidateNames).anyMatch(uniqueAppName::equals)) {
            result = false;
        }
        return result;
    }

    public boolean isAppAllowedForShortcuts(Map<Integer, String> shortcutIdToAppName,
                                                  String... candidatePkgNames) {//NOSONAR
        boolean result = true;
        String uniqueAppName = getUniqueName();
        boolean isItemEnabled = !shortcutIdToAppName.containsValue(uniqueAppName);
        if (!isItemEnabled) {
            if (Arrays.stream(candidatePkgNames).anyMatch(uniqueAppName::equals)) {
                result = false;
            }
        }
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        R1LApplication that = (R1LApplication) o;
        return Objects.equals(mPackageName, that.mPackageName)
                && Objects.equals(mUniqueAppName, that.mUniqueAppName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mUniqueAppName, mPackageName);
    }

    public String getShortLabel() {
        return mShortLabel;
    }

    public void setShortLabel(String shortLabel) {
        mShortLabel = shortLabel;
    }

    /**
     * Resolves the application names into separate field called "label" using HMI resources
     * IF the application is not a custom app (2nd party, 3rd party)
     * custom applications have a dedicated featureID as identifier.
     * custom applications have the same label as their name
     */
    public static String loadLabel(Context c, R1LApplication item, String resourceName) {
        String label = Utils.findCommonStringByName(c, resourceName);
        if (label == null) {
            label = item.getUniqueName();
            GLog.w(LOG_TAG, "setLabel: Label was not obtained; item.getFeatureId() : "
                    + item.getFeatureId()
                    + "; item.getUniqueName() : " + item.getUniqueName());
        }
        return label;
    }

    @Override
    public String toString() {
        return new StringBuilder("Application").append(hashCode())
                .append("; ")
                .append(mUniqueAppName)
                .append("; ")
                .append(mPackageName)
                .append("; ")
                .append(mLabel)
                .append("; ")
                .append(mShortLabel)
                .append("; ")
                .append(mFeatureId)
                .toString();
    }
}