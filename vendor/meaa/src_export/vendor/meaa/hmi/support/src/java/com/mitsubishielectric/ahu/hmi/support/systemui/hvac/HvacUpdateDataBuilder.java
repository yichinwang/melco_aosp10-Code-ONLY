/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui.hvac;

import java.util.HashMap;

/**
 * Created by tymofii.ostafiev@globallogic.com on 22.01.21.
 */
public final class HvacUpdateDataBuilder {
    private int mWidth = -1;
    private int mHeight = -1;
    private int mPositionX = -1;
    private int mPositionY = -1;
    private boolean mIsTimeoutUpdate;
    private HashMap<Integer, String> mTextMap;
    private HashMap<Integer, Integer> mBackgroundMap;
    private HashMap<Integer, Integer> mProgressMap;
    private HashMap<Integer, Integer> mImageMap;
    private HashMap<Integer, Integer> mTextColorMap;
    private HashMap<Integer, Integer> mVisibilityMap;
    private HashMap<Integer, Boolean> mEnabledMap;

    /**
     * Set width of popup in px.
     *
     * @param width Popup width.
     */
    public HvacUpdateDataBuilder setWidth(int width) {
        mWidth = width;
        return this;
    }

    /**
     * Set height of popup in px.
     *
     * @param height Popup height.
     */
    public HvacUpdateDataBuilder setHeight(int height) {
        mHeight = height;
        return this;
    }

    /**
     * Set position X of popup in px.
     *
     * @param positionX Popup X position.
     */
    public HvacUpdateDataBuilder setPositionX(int positionX) {
        mPositionX = positionX;
        return this;
    }

    /**
     * Set position Y of popup in px.
     *
     * @param positionY Popup Y position.
     */
    public HvacUpdateDataBuilder setPositionY(int positionY) {
        mPositionY = positionY;
        return this;
    }

    /**
     * Indicate whether to update the popup timeout.
     *
     * @param isTimeoutUpdate True if timeout needs to be updated, false - otherwise.
     */
    public HvacUpdateDataBuilder setIsTimeoutUpdate(boolean isTimeoutUpdate) {
        mIsTimeoutUpdate = isTimeoutUpdate;
        return this;
    }

    /**
     * Update text in view. View must be instance of {@link android.widget.TextView} or extend it.
     *
     * @param textMap HashMap where:
     *                key - the identifier of the view.
     *                value - text.
     */
    public HvacUpdateDataBuilder setTextMap(HashMap<Integer, String> textMap) {
        mTextMap = textMap;
        return this;
    }

    /**
     * Update background of view. View must be instance of {@link android.view.View} or extend it.
     *
     * @param backgroundMap HashMap where:
     *                key - the identifier of the view.
     *                value - the identifier of background resource.
     */
    public HvacUpdateDataBuilder setBackgroundMap(HashMap<Integer, Integer> backgroundMap) {
        mBackgroundMap = backgroundMap;
        return this;
    }

    /**
     * Update progress in view. View must be instance of {@link android.widget.ProgressBar} or extend it.
     *
     * @param progressMap HashMap where:
     *                key - the identifier of the view.
     *                value - progress value.
     */
    public HvacUpdateDataBuilder setProgressMap(HashMap<Integer, Integer> progressMap) {
        mProgressMap = progressMap;
        return this;
    }

    /**
     * Update image in view. View must be instance of {@link android.widget.ImageView} or extend it.
     *
     * @param imageMap HashMap where:
     *                key - the identifier of the view.
     *                value - the identifier of image resource.
     */
    public HvacUpdateDataBuilder setImageMap(HashMap<Integer, Integer> imageMap) {
        mImageMap = imageMap;
        return this;
    }

    /**
     * Update text color in view. View must be instance of {@link android.widget.TextView} or extend it.
     *
     * @param textColorMap HashMap where:
     *                key - the identifier of the view.
     *                value - color.
     */
    public HvacUpdateDataBuilder setTextColorMap(HashMap<Integer, Integer> textColorMap) {
        mTextColorMap = textColorMap;
        return this;
    }

    /**
     * Update visibility of view. View must be instance of {@link android.view.View} or extend it.
     *
     * @param visibilityMap HashMap where:
     *                key - the identifier of the view.
     *                value - view visibility ({@link android.view.View#VISIBLE},
     *                      {@link android.view.View#INVISIBLE}, {@link android.view.View#GONE}).
     */
    public HvacUpdateDataBuilder setVisibilityMap(HashMap<Integer, Integer> visibilityMap) {
        mVisibilityMap = visibilityMap;
        return this;
    }

    /**
     * Update the enabled state of view. View must be instance of {@link android.view.View} or extend it.
     *
     * @param enabledMap HashMap where:
     *                key - the identifier of the view.
     *                value - true if this view is enabled, false otherwise.
     */
    public HvacUpdateDataBuilder setEnabledMap(HashMap<Integer, Boolean> enabledMap) {
        mEnabledMap = enabledMap;
        return this;
    }

    /**
     * Create new instance of HvacUpdateData;
     *
     * @return  instance of HvacUpdateData.
     */
    public HvacUpdateData createHvacUpdateData() {
        return new HvacUpdateData(mWidth, mHeight, mPositionX, mPositionY, mIsTimeoutUpdate, mTextMap,
                mBackgroundMap, mProgressMap, mImageMap, mTextColorMap, mVisibilityMap, mEnabledMap);
    }
}
