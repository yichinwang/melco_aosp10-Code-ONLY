/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui.hvac;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;

import java.util.HashMap;

/**
 * Created by tymofii.ostafiev@globallogic.com on 22.01.21.
 */
public final class HvacUpdateData implements Parcelable {
    private static final String KEY_IS_TIMEOUT_UPDATE = "mIsTimeoutUpdate";
    private static final String KEY_TEXT_MAP = "mTextMap";
    private static final String KEY_BACKGROUND_MAP = "mBackgroundMap";
    private static final String KEY_PROGRESS_MAP = "mProgressMap";
    private static final String KEY_IMAGE_MAP = "mImageMap";
    private static final String KEY_TEXT_COLOR_MAP = "mTextColorMap";
    private static final String KEY_VISIBILITY_MAP = "mVisibilityMap";
    private static final String KEY_ENABLED_MAP = "mEnabledMap";

    private final int mWidth;
    private final int mHeight;
    private final int mPositionX;
    private final int mPositionY;
    private final boolean mIsTimeoutUpdate;
    private final HashMap<Integer, String> mTextMap;
    private final HashMap<Integer, Integer> mBackgroundMap;
    private final HashMap<Integer, Integer> mProgressMap;
    private final HashMap<Integer, Integer> mImageMap;
    private final HashMap<Integer, Integer> mTextColorMap;
    private final HashMap<Integer, Integer> mVisibilityMap;
    private final HashMap<Integer, Boolean> mEnabledMap;

    HvacUpdateData(int width, int height, int positionX, int positionY, boolean isTimeoutUpdate,
                   HashMap<Integer, String> textMap, HashMap<Integer, Integer> backgroundMap,
                   HashMap<Integer, Integer> progressMap, HashMap<Integer, Integer> imageMap,
                   HashMap<Integer, Integer> textColorMap, HashMap<Integer, Integer> visibilityMap,
                   HashMap<Integer, Boolean> enabledMap) {
        mWidth = width;
        mHeight = height;
        mPositionX = positionX;
        mPositionY = positionY;
        mIsTimeoutUpdate = isTimeoutUpdate;
        mTextMap = textMap;
        mBackgroundMap = backgroundMap;
        mProgressMap = progressMap;
        mImageMap = imageMap;
        mTextColorMap = textColorMap;
        mVisibilityMap = visibilityMap;
        mEnabledMap = enabledMap;
    }

    public int getWidth() {
        return mWidth;
    }

    public int getHeight() {
        return mHeight;
    }

    public int getPositionX() {
        return mPositionX;
    }

    public int getPositionY() {
        return mPositionY;
    }

    public boolean isTimeoutUpdate() {
        return mIsTimeoutUpdate;
    }

    public HashMap<Integer, String> getTextMap() {
        return mTextMap;
    }

    public HashMap<Integer, Integer> getBackgroundMap() {
        return mBackgroundMap;
    }

    public HashMap<Integer, Integer> getProgressMap() {
        return mProgressMap;
    }

    public HashMap<Integer, Integer> getImageMap() {
        return mImageMap;
    }

    public HashMap<Integer, Integer> getTextColorMap() {
        return mTextColorMap;
    }

    public HashMap<Integer, Integer> getVisibilityMap() {
        return mVisibilityMap;
    }

    public HashMap<Integer, Boolean> getEnabledMap() {
        return mEnabledMap;
    }


    protected HvacUpdateData(Parcel in) {
        mWidth = in.readInt();
        mHeight = in.readInt();
        mPositionX = in.readInt();
        mPositionY = in.readInt();
        Bundle bundle = in.readBundle(getClass().getClassLoader());
        mIsTimeoutUpdate = bundle.getBoolean(KEY_IS_TIMEOUT_UPDATE);
        mTextMap = (HashMap<Integer, String>) bundle.getSerializable(KEY_TEXT_MAP);
        mBackgroundMap = (HashMap<Integer, Integer>) bundle.getSerializable(KEY_BACKGROUND_MAP);
        mProgressMap = (HashMap<Integer, Integer>) bundle.getSerializable(KEY_PROGRESS_MAP);
        mImageMap = (HashMap<Integer, Integer>) bundle.getSerializable(KEY_IMAGE_MAP);
        mTextColorMap = (HashMap<Integer, Integer>) bundle.getSerializable(KEY_TEXT_COLOR_MAP);
        mVisibilityMap = (HashMap<Integer, Integer>) bundle.getSerializable(KEY_VISIBILITY_MAP);
        mEnabledMap = (HashMap<Integer, Boolean>) bundle.getSerializable(KEY_ENABLED_MAP);
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeInt(mWidth);
        out.writeInt(mHeight);
        out.writeInt(mPositionX);
        out.writeInt(mPositionY);
        Bundle bundle = new Bundle();
        bundle.putBoolean(KEY_IS_TIMEOUT_UPDATE, mIsTimeoutUpdate);
        bundle.putSerializable(KEY_TEXT_MAP, mTextMap);
        bundle.putSerializable(KEY_BACKGROUND_MAP, mBackgroundMap);
        bundle.putSerializable(KEY_PROGRESS_MAP, mProgressMap);
        bundle.putSerializable(KEY_IMAGE_MAP, mImageMap);
        bundle.putSerializable(KEY_TEXT_COLOR_MAP, mTextColorMap);
        bundle.putSerializable(KEY_VISIBILITY_MAP, mVisibilityMap);
        bundle.putSerializable(KEY_ENABLED_MAP, mEnabledMap);
        out.writeBundle(bundle);
    }

    public static final Creator<HvacUpdateData> CREATOR = new Creator<HvacUpdateData>() {
        @Override
        public HvacUpdateData createFromParcel(Parcel in) {
            return new HvacUpdateData(in);
        }

        @Override
        public HvacUpdateData[] newArray(int size) {
            return new HvacUpdateData[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }
}
