/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import android.graphics.Point;
import android.os.Bundle;
import android.os.Parcel;
import android.widget.RemoteViews;

import java.util.Collection;

/**
 * The base class holds various setting information of the extended popup.
 */
public class BaseExtPopupReqInfo<P extends BaseExtPopupReqInfo<P>> {

    /**
     * Tag information for log output.
     */
    static final String TAG = "BaseExtPopupReqInfo";
    /**
     * Remote views for popup.
     */
    protected RemoteViews mContentView;
    /**
     * Priority of showing.
     */
    protected int mShowPriority = PopupConstants.SHOW_PRIORITY_MIN;
    /**
     * Popup removal type.
     */
    protected int mRemovalType = PopupConstants.REMOVAL_TYPE_DISPOSE;
    /**
     * Display time in milliseconds.
     */
    protected int mDisplayTime = PopupConstants.DISPLAY_TIME_MIN;
    /**
     * Display strings bundle.
     */
    protected Bundle mDisplayStrings;
    /**
     * Display images bundle.
     */
    protected Bundle mDisplayImages;
    /**
     * Display background images bundle.
     */
    protected Bundle mDisplayBackgroundImages;
    /**
     * Operational information..
     */
    protected boolean mOperationEnabled;
    /**
     * Operational information for multiple parts.
     */
    protected int[] mOperationEnabledParts;
    /**
     * Operation Enabled is Set.
     */
    protected boolean mSetOperationEnabled;
    /**
     * Text Colors bundle.
     */
    protected Bundle mTextColors;
    /**
     * Visibility information bundle.
     */
    protected Bundle mVisibilityInfos;
    /**
     * List view information bundle.
     */
    protected Bundle mListInfo;
    /**
     * User operable information.
     */
    protected boolean mUserOperation;
    /**
     * Popup display position.
     */
    protected Point mDisplayPosition;
    /**
     * In-screen coordinate flag.
     */
    protected boolean mOnScreenPosition;
    /**
     * Seekbar resource IDs
     */
    protected int[] mSeekBarResourceIds;
    /**
     * Popup minimum display time.
     */
    protected int mMinimumDisplayTime = PopupConstants.NOT_SET_VALUE;
    /**
     * Bundle for changing the value of the progess bars.
     */
    protected Bundle mProgresses;
    /**
     * Flag to hide by outside touch of popup.
     */
    protected boolean mCanceledOnTouchOutside;
    /**
     * Flag to place background for remote popup view.
     */
    protected boolean mConsumeOutsideTouches = false;
    /**
     * Flag to shade or transparent the background.
     */
    protected boolean mShade = true;

    /**
     * Processes for manager/service communication.
     *
     * @param out -
     * @param b   -
     */
    protected void writeBoolean(Parcel out, boolean b) {
        byte code;
        if (b) {
            code = 1;
        } else {
            code = 0;
        }
        out.writeByte(code);
    }

    /**
     * Processes for manager/service communication.
     *
     * @param in -
     * @return -
     */
    protected static boolean readBoolean(Parcel in) {
        switch (in.readByte()) {
            case 1:
                return true;
            case 0:
            default:
                return false;
        }
    }

    /**
     * Checks size of argument bundle.
     *
     * @param b the size check target
     * @return {@code -1} if {@code b} is null, otherwise, the size of {@code b} bundle.
     */
    public static int size(Bundle b) {
        if (b != null) {
            return b.size();
        }
        return -1;
    }

    /**
     * Checks size of argument collection.
     *
     * @param c size check target
     * @return {@code -1} if {@code c} is null, otherwise, the size of {@code c}.
     */
    public static int size(Collection<?> c) {
        if (c != null) {
            return c.size();
        }
        return -1;
    }

    /**
     * Gets the length of the array of arguments.
     *
     * @param a the array whose length is to be measured
     * @return {@code -1} if {@code c} is null, otherwise, the size of {@code a}.
     */
    public static int length(int[] a) {
        if (a != null) {
            return a.length;
        }
        return -1;
    }

    /**
     * Gets the remoteviews.
     *
     * @return remoteviews held by this class.
     */
    public RemoteViews getContent() {
        return mContentView;
    }

    /**
     * Sets the remoteviews.
     *
     * @param views remoteviews to set.
     * @return this
     */
    protected P setContent(RemoteViews views) {
        mContentView = views;
        return (P)this;
    }

    /**
     * Gets the popup show priority.
     *
     * @return the popup show priority.
     */
    public int getShowPriority() {
        return mShowPriority;
    }

    /**
     * Sets the popup show priority.
     *
     * @param priority the popup show priority
     * @return this
     */
    protected P setShowPriority(int priority) {
        mShowPriority = priority;
        return (P)this;
    }

    /**
     * Gets the popup removal type.
     *
     * @return the popup removal type
     */
    public int getRemovalType() {
        return mRemovalType;
    }

    /**
     * Sets the popup removal type.
     *
     * @param removalType the popup removal type
     * @return this
     */
    protected P setRemovalType(int removalType) {
        mRemovalType = removalType;
        return (P)this;
    }

    /**
     * Gets the popup display time in seconds.
     *
     * @return the popup display time in seconds
     */
    public int getDisplayTime() {
        return mDisplayTime / 1000;
    }

    /**
     * Gets the popup display time in milliseconds.
     *
     * @return the popup display time in milliseconds
     */
    public int getDisplayTimeMsec() {
        return mDisplayTime;
    }

    /**
     * Sets the popup display time in seconds.
     *
     * If Popup needs to show infinite time, then set display time
     * as zero and don't set minimum display time
     *
     * @param displayTime the popup display time in seconds
     * @return this
     */
    protected P setDisplayTime(int displayTime) {
        mDisplayTime = displayTime * 1000;
        return (P)this;
    }

    /**
     * Sets the popup display time in milliseconds.
     *
     * If Popup needs to show infinite time, then set display time
     * as zero and don't set minimum display time
     *
     * @param displayTime the popup display time in milliseconds
     * @return this
     */
    protected P setDisplayTimeMsec(int displayTimeMsec) {
        mDisplayTime = displayTimeMsec;
        return (P)this;
    }

    /**
     * Gets the display strings.
     *
     * @return the display strings.
     */
    public Bundle getDisplayStrings() {
        return mDisplayStrings;
    }

    /**
     * Sets the display strings.
     *
     * @param displayStrings the string bundle
     * @return this
     */
    public P setDisplayStrings(Bundle displayStrings) {
        mDisplayStrings = displayStrings;
        return (P)this;
    }

    /**
     * Gets the display images.
     *
     * @return the image bundle
     */
    public Bundle getDisplayImages() {
        return mDisplayImages;
    }

    /**
     * Sets the display images.
     *
     * @param displayImages the display bundle
     * @return this
     */
    public P setDisplayImages(Bundle displayImages) {
        mDisplayImages = displayImages;
        return (P)this;
    }

    /**
     * Gets display background images bundle.
     *
     * @return display background images bundle
     */
    public Bundle getDisplayBackgroundImages() {
        return mDisplayBackgroundImages;
    }

    /**
     * Sets the display background images bundle.
     *
     * @param displayBackgroundImages display background images bundle
     * @return this
     */
    public P setDisplayBackgroundImages(Bundle displayBackgroundImages) {
        mDisplayBackgroundImages = displayBackgroundImages;
        return (P)this;
    }

    /**
     * Gets the popup operation enabled information.
     *
     * @return the popup operation enabled information.
     */
    public boolean getOperationEnabled() {
        return mOperationEnabled;
    }

    /**
     * Sets the operation enabled information.
     *
     * @param operationEnabled the popup opration enabled information
     * @return this
     */
    public P setOperationEnabled(boolean operationEnabled) {
        mOperationEnabled = operationEnabled;
        mSetOperationEnabled = true;
        return (P)this;
    }

    /**
     * Gets information on whether the operable information has been set.
     *
     * @return whether operable information has been set
     */
    public boolean isSetOperationEnabled() {
        return mSetOperationEnabled;
    }

    /**
     * Gets operation enabled views information.
     *
     * @return the operation enabled views information
     */
    public int[] getOperationEnabledParts() {
        return mOperationEnabledParts;
    }

    /**
     * Sets operation enabled views information.
     *
     * @param resourceIds the resource IDs to set user operaton availability
     * @return the operation enabled views information
     */
    public P setOperationEnabledParts(int[] resourceIds) {
        mOperationEnabledParts = resourceIds;
        return (P)this;
    }

    /**
     * Gets the text color information bundle.
     *
     * @return the text color bundle
     */
    public Bundle getTextColor() {
        return mTextColors;
    }

    /**
     * Sets the text color information bundle.
     *
     * @param textColors the text color bundle
     * @return this
     */
    public P setTextColor(Bundle textColors) {
        mTextColors = textColors;
        return (P)this;
    }

    /**
     * Get the views visibility bundle.
     *
     * @return the views visibility Bundle
     */
    public Bundle getVisibility() {
        return mVisibilityInfos;
    }

    /**
     * Sets the views visibility bundle.
     *
     * @param visibleInfos views visibility information bundle.
     * @return this
     */
    public P setVisibility(Bundle visibleInfos) {
        mVisibilityInfos = visibleInfos;
        return (P)this;
    }

    /**
     * Gets the listviews information bundle.
     *
     * @return the listviews information bundle
     */
    public Bundle getListInfo() {
        return mListInfo;
    }

    /**
     * Sets the listviews information bundle.
     *
     * @param listInfo the listviews information bundle
     * @return this
     */
    protected P setListInfo(Bundle listInfo) {
        mListInfo = listInfo;
        return (P)this;
    }

    /**
     * Gets the progress bars information bundle.
     *
     * @return the progess bars information bundle
     */
    public Bundle getProgress() {
        return mProgresses;
    }

    /**
     * Sets the progress bars exist information bundle.
     *
     * @param progresses the progess bars exist information bundle
     * @return this
     */
    public P setProgress(Bundle progresses) {
        mProgresses = progresses;
        return (P)this;
    }

    /**
     * Gets the seekbar resource IDs.
     *
     * @return the seekbar resource IDs.
     */
    public int[] getSeekBarInfo() {
        return mSeekBarResourceIds;
    }

    /**
     * Sets the seekbar resource IDs.
     *
     * @param resourceIds the seekbar resource IDs
     * @return this
     */
    protected P setSeekBarInfo(int[] resourceIds) {
        mSeekBarResourceIds = resourceIds;
        return (P)this;
    }

    /**
     * Gets the information on whether the popup is operated or displayed only.
     *
     * @return the information on whether the popup is operated or not
     */
    public boolean getUserOperation() {
        return mUserOperation;
    }

    /**
     * Sets the information on whether the popup is operated or displayed only.
     *
     * @param userOperation the information on whether the popup is operated or not
     * @return this
     */
    public P setUserOperation(boolean userOperation) {
        mUserOperation = userOperation;
        return (P)this;
    }

    /**
     * Gets the popup display position.
     *
     * @return the popup display position
     */
    public Point getDisplayPosition() {
        return mDisplayPosition;
    }

    /**
     * Gets whether the coordinates of popup is in the screen.
     *
     * @return the coordinates of popup is in the screen
     */
    public boolean getOnScreenPosition() {
        return mOnScreenPosition;
    }

    /**
     * Specify the display position of the popup.
     *
     * @param position the display position of the popup
     * @return this
     */
    public P setDisplayPosition(Point position) {
        return setDisplayPosition(position, false);
    }

    /**
     * Specify the display position of the popup and whether it is in the screen.
     *
     * @param position the display position of the popup
     * @param onScreen the coordinates in screen
     * @return this
     */
    public P setDisplayPosition(Point position, boolean onScreen) {
        mDisplayPosition = position;
        mOnScreenPosition = onScreen;
        return (P)this;
    }

    /**
     * Sets the popup minimum display time in seconds.
     *
     * This function is not mandatory for calling. However, if you do not call
     * this IF, PopupService sets the value as same as the display time of
     * the popup to the minimum display time of the popup.
     *
     * If you do not need to prolong the display time of the popup,
     * should call ExtPopupReqInfo#setMinimumDisplayTime(0) and sets the
     * minimum display time of the popup as 0 sec.
     *
     * @param minimumDisplayTime the popup minimum display time in seconds
     * @return this
     */
    public P setMinimumDisplayTime(int minimumDisplayTime) {
        mMinimumDisplayTime = minimumDisplayTime * 1000;
        return (P)this;
    }

    /**
     * Sets the popup minimum display time in milliseconds.
     *
     * This function is not mandatory for calling. However, if you do not call
     * this IF, PopupService sets the value as same as the display time of
     * the popup to the minimum display time of the popup.
     *
     * If you do not need to prolong the display time of the popup,
     * should call ExtPopupReqInfo#setMinimumDisplayTimeMsec(0) and sets the
     * minimum display time of the popup as 0 ms.
     *
     * @param minimumDisplayTimeMsec the popup minimum display time in milliseconds
     * @return this
     */
    public P setMinimumDisplayTimeMsec(int minimumDisplayTimeMsec) {
        mMinimumDisplayTime = minimumDisplayTimeMsec;
        return (P)this;
    }

    /**
     * Gets the popup minimum display time in seconds.
     *
     * @return the popup minimum display time in seconds
     */
    public int getMinimumDisplayTime() {
        return mMinimumDisplayTime / 1000;
    }

    /**
     * Gets the popup minimum display time in milliseconds.
     *
     * @return the popup minimum display time in milliseconds
     */
    public int getMinimumDisplayTimeMsec() {
        return mMinimumDisplayTime;
    }

    /**
     * Gets the information on whether to cancel by touch outside popup area.
     *
     * @return the information on whether to cancel by touch outside popup area.
     */
    public boolean getCanceledOnTouchOutside() {
        return mCanceledOnTouchOutside;
    }

    /**
     * Sets the information on whether to cancel by touch outside popup area.
     *
     * @param cancel setting to cancel when touch outside the area of popup
     * @return this
     */
    protected P setCanceledOnTouchOutside(boolean cancel) {
        mCanceledOnTouchOutside = cancel;
        return (P)this;
    }

    /**
     * Gets the information on whether to show a background for remote popup view.
     *
     * @return the information on whether to show a background for remote popup view.
     */
    public boolean getConsumeOutsideTouches() {
        return mConsumeOutsideTouches;
    }

    /**
     * Sets the information on whether to show a background for remote popup view.
     *
     * @param ConsumeOutsideTouches setting to show a background for remote popup view.
     * @return this
     */
    public P setConsumeOutsideTouches(boolean consumeOutsideTouches) {
        this.mConsumeOutsideTouches = consumeOutsideTouches;
        return (P)this;
    }

    /**
     * Gets the information on whether to shade a background for remote popup view.
     *
     * @return the information on whether to shade a background for remote popup view.
     */
    public boolean getShade() {
        return mShade;
    }

    /**
     * Sets the information on whether to shade a background for remote popup view.
     *
     * @param consumeOutsideTouches setting to shade a background for remote popup view.
     * @return this
     */
    public P setShade(boolean shade) {
        this.mShade = shade;
        return (P)this;
    }
}
