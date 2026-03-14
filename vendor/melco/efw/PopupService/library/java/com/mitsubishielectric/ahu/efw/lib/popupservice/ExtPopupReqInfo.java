/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

/**
 * This class holds the various settings at the time of extended popup show request.
 */
public class ExtPopupReqInfo extends BaseExtPopupReqInfo<ExtPopupReqInfo> implements Parcelable {

    /**
     * The tag for the log output.
     */
    static final String TAG = "ExtPopupReqInfo";
    /**
     * User operation set flag.
     */
    private boolean mIsSetUserOperation;

    /**
     * Normal constructor.
     */
    public ExtPopupReqInfo() {
    }

    /**
     * Private constructor for percel.
     *
     * @param in the percel information
     */
    private ExtPopupReqInfo(Parcel in) {
        readFromParcel(in);
    }

    /**
     * Required methods for implementing the parcelable.
     *
     * @return 0
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Flatten this object in to a Parcel.
     *
     * @param out   The Parcel in which the object should be written.
     * @param flags Additional flags about how the object should be written.
     *              May be 0 or PARCELABLE_WRITE_RETURN_VALUE.
     */
    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeInt(mShowPriority);
        out.writeInt(mRemovalType);
        out.writeInt(mDisplayTime);
        mContentView.writeToParcel(out, 0);
        out.writeBundle(mVisibilityInfos);
        out.writeBundle(mTextColors);
        writeBoolean(out, mOperationEnabled);
        writeBoolean(out, mSetOperationEnabled);
        out.writeIntArray(mOperationEnabledParts);
        writeBoolean(out, mUserOperation);
        out.writeBundle(mListInfo);
        writeBoolean(out, mOnScreenPosition);
        if (mDisplayPosition != null) {
            out.writeInt(1);
            mDisplayPosition.writeToParcel(out, 0);
        } else {
            out.writeInt(0);
        }
        out.writeIntArray(mSeekBarResourceIds);
        out.writeInt(mMinimumDisplayTime);
        writeBoolean(out, mCanceledOnTouchOutside);
        writeBoolean(out, mConsumeOutsideTouches);
        writeBoolean(out, mShade);
    }

    /**
     * Extract the object from a parcel.
     *
     * @param in parcel to retrieve
     * @return -
     */
    public void readFromParcel(Parcel in) {
        mShowPriority = in.readInt();
        mRemovalType = in.readInt();
        mDisplayTime = in.readInt();
        mContentView = RemoteViews.CREATOR.createFromParcel(in);
        mVisibilityInfos = in.readBundle();
        mTextColors = in.readBundle();
        mOperationEnabled = readBoolean(in);
        mSetOperationEnabled = readBoolean(in);
        mOperationEnabledParts = in.createIntArray();
        mUserOperation = readBoolean(in);
        mListInfo = in.readBundle();
        mOnScreenPosition = readBoolean(in);
        if (in.readInt() != 0) {
            mDisplayPosition = Point.CREATOR.createFromParcel(in);
        }
        mSeekBarResourceIds = in.createIntArray();
        mMinimumDisplayTime = in.readInt();
        mCanceledOnTouchOutside = readBoolean(in);
        mConsumeOutsideTouches = readBoolean(in);
        mShade = readBoolean(in);
    }

    /**
     * Required methods for implementing the parcelable.
     */
    public static final Parcelable.Creator<ExtPopupReqInfo> CREATOR =
        new Parcelable.Creator<ExtPopupReqInfo>() {
            @Override
            public ExtPopupReqInfo createFromParcel(Parcel in) {
                return new ExtPopupReqInfo(in);
            }

            @Override
            public ExtPopupReqInfo[] newArray(int size) {
                return new ExtPopupReqInfo[size];
            }
        };

    /**
     * Sets the display priority of Popup.
     * Default priority value is 1 if this function is not called.
     * Value 1 is the lowest priority, while 40 is the highest.
     * Used for the priority comparison with the other popups.
     *
     * @param priority the popup show priority.
     *                 Setting Range:1-40
     * @return this
     */
    @Override
    public ExtPopupReqInfo setShowPriority(int priority) {
        return super.setShowPriority(priority);
    }

    /**
     * Sets the removal type of Popup.
     * Default removal type value is REMOVAL_TYPE_DISPOSE if this function is not called.
     * Actions took when the popup is judged as lower in priority comparison with the other popup.
     *
     * @param removalType a popup removal type
     *                    must set REMOVAL_TYPE_REMAIN or REMOVAL_TYPE_DISPOSE
     *                    REMOVAL_TYPE_REMAIN: display will be suspended.
     *                    REMOVAL_TYPE_DISPOSE: the popup will be deleted.
     * @return this
     */
    @Override
    public ExtPopupReqInfo setRemovalType(int removalType) {
        return super.setRemovalType(removalType);
    }

    /**
     * Set View (RemoteViews) to be displayed on Popup.
     *
     * @param views RemoteViews sets view information of Popup.
     * @return this
     */
    @Override
    public ExtPopupReqInfo setContent(@NonNull RemoteViews views) {
        return super.setContent(views);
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
    @Override
    public ExtPopupReqInfo setDisplayTime(int displayTime) {
        return super.setDisplayTime(displayTime);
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
   @Override
   public ExtPopupReqInfo setDisplayTimeMsec(int displayTimeMsec) {
       return super.setDisplayTimeMsec(displayTimeMsec);
   }

    /**
     * This method sets the visibility of the view.
     * PopupService calls android.view.View#setVisibility for the parts when
     * the parts specified by resource ID are extended from android.view.View.
     *
     * Calling this function is not mandatory. (When the visibility need not be changed)
     *
     * The bundle should only contain the views which needs to change its visibility.
     * The bundle should not include same view multiple times.
     *
     * @param visibilityInfos the view visibility information bundle
     *                        Key: View resource ID
     *                        Value: Any of the following
     *                        View.VISIBLE, View.INVISIBLE, View.GONE
     * @return this
     */
    @Override
    public ExtPopupReqInfo setVisibility(Bundle visibilityInfos) {
        return super.setVisibility(visibilityInfos);
    }

    /**
     * Sets the views text color information. This method sets the text
     * color list of parts on popup.
     *
     * PopupService calls android.widget.TextView#setTextColor for
     * the parts when the parts specified by Resource ID are extended from
     * android.widget.TextView.
     *
     * Calling this function is not mandatory. (When the text color is
     * not changed, or there is no text view or a view that extends it).
     *
     * The bundle will only contain the views which needs to change its
     * text color. The bundle should not include same view multiple times.
     *
     * @param textColors the text color informations
     *                   Key: Resource ID
     *                   Value: Color value in 0xAARRGGBB format
     *                   Ex; Red 0xffff0000, Blue 0xff0000ff
     * @return this
     */
    @Override
    public ExtPopupReqInfo setTextColor(Bundle textColors) {
        return super.setTextColor(textColors);
    }

    /**
     * Sets Whether the user operation is accepted or not.
     * This function is designed for use in the operation restriction while running.
     *
     * In case that Apps call this function and don't call
     * setOperationEnabledParts(), all the resources of Popup are targeted.
     *
     * In case that Apps call this function and call setOperationEnabledParts(),
     * Only the resources which Apps specify by setOperationEnabledParts(), are targeted.
     *
     * @param operationEnabled the popup operation enabled information
     *                         true: user operation is enabled
     *                         false: user operation is not enabled
     * @return this
     */
    @Override
    public ExtPopupReqInfo setOperationEnabled(boolean operationEnabled) {
        return super.setOperationEnabled(operationEnabled);
    }

    /**
     * Sets operation enabled / disabled for parts. Sets operation enabled views information.
     * When Apps call this function, apps must call ExtPopupReqInfo#setOperationEnabled() too.
     *
     * If Apps call only this function without calling setOperationEnabled(),
     * this function is not work.
     *
     * In case that Apps call setOperationEnabled() and don't call this function,
     * all the resources of Popup are targeted.
     *
     * In case that Apps call setOperationEnabled() and call this function,
     * only the resources which Apps specify by setOperationEnabledParts() are targeted
     *
     * In case that Apps call setOperationEnabled() with false and call this function,
     * the resources which Apps specified by setOperationEnabledParts() are set false.
     *
     * In case that Apps call setOperationEnabled() with true and call this function,
     * the resources which Apps specified by setOperationEnabledParts() are set true.
     *
     * @param resourceIds the resource IDs to set user operaton availability
     * @return the operation enabled views information
     */
    @Override
    public ExtPopupReqInfo setOperationEnabledParts(int[] resourceIds) {
        return super.setOperationEnabledParts(resourceIds);
    }

    /**
     * Sets ListView information. Set the list information to be displayed on Popup.
     * If there is no list view, this function does not need to call.
     *
     * @param listInfo the list views information
     *                 Key: ListView resource ID. Sets with charactor string.
     *                 Value: number of list items
     * @return this
     */
    @Override
    public ExtPopupReqInfo setListInfo(@NonNull Bundle listInfo) {
        return super.setListInfo(listInfo);
    }

    /**
     * Sets SeekBar informaton. Set the ResourceID list of SeekBar parts
     * to be displayed on Popup.
     *
     * You do not need to call this function unless necessary.
     *
     * @param resourceIds the resource ID lists of SeekBar
     * @return this
     */
    @Override
    public ExtPopupReqInfo setSeekBarInfo(int[] resourceIds) {
        return super.setSeekBarInfo(resourceIds);
    }

    /**
     * Sets user operation possible / impossible. Sets the information on
     * whether the popup is operated or displayed only.
     *
     * This function is not related to
     * setOperationEnabled / setOperationEnabledParts functions.
     *
     * The argument of this function should be set only by
     * the operation attribute of the part.
     *
     * Even if setOperationEnabled is false, this argument of this function
     * should be set to true if there are operational parts.
     *
     * @param userOperation the information on whether the popup is operated or not
     *    Set the result judged in the following conditions. If the number of
     *    user operable parts in the popup >= 1, set true. If the number of user
     *    operable parts in the popup == 0, set false.
     * @return this
     */
    @Override
    public ExtPopupReqInfo setUserOperation(boolean userOperation) {
        mIsSetUserOperation = true;
        return super.setUserOperation(userOperation);
    }

    /**
     * Sets the display position of the popup.
     *
     * @param position the display position of the popup
     * @return this
     */
    @Override
    public ExtPopupReqInfo setDisplayPosition(@NonNull Point position) {
        return super.setDisplayPosition(position);
    }

    /**
     * Sets the display position of the popup and whether it is in the screen.
     *
     * When the argument onScreen is false, the popup position is the coordinate
     * with the origin of the upper left of the application area.
     *
     * When the argument onScreen is true, the position is the coordinate with
     * the origin of the upper left of the screen.
     *
     * This function is not mandatory for calling. When not calling, it is
     * the center display with the upper left of the application area as the origin
     *
     * When position is called with null and onScreen is called with true, it is
     * displayed in the center with the origin at the upper left of the screen.
     *
     * @param position the display position of the popup
     * @param onScreen the coordinates in screen
     * @return this
     */
    @Override
    public ExtPopupReqInfo setDisplayPosition(@Nullable Point position, boolean onScreen) {
        return super.setDisplayPosition(position, onScreen);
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
    @Override
    public ExtPopupReqInfo setMinimumDisplayTime(int minimumDisplayTime) {
        return super.setMinimumDisplayTime(minimumDisplayTime);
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
     * minimum display time of the popup as 0 milliseconds.
     *
     * @param minimumDisplayTimeMsec the popup minimum display time in milliseconds
     * @return this
     */
    @Override
    public ExtPopupReqInfo setMinimumDisplayTimeMsec(int minimumDisplayTimeMsec) {
        return super.setMinimumDisplayTimeMsec(minimumDisplayTimeMsec);
    }

    /**
     * Sets the information on whether to cancel by touch outside popup area.
     *
     * If Popup needs to be cancelled when user touches outside the popup area,
     * call this function with cancel value true.
     *
     * The call of function is not mandatory.
     *
     * @param cancel setting to cancel when touch outside the area of popup
     *    true: PopupService cancel the showing popup if a user touch outside
     *        of the showing popup.
     *    false: PopupService doesn't cancel the showing popup if a user touch
     *        outside of the showing popup. (Default behavior)
     * @return this
     */
    @Override
    public ExtPopupReqInfo setCanceledOnTouchOutside(boolean cancel) {
        return super.setCanceledOnTouchOutside(cancel);
    }

    /**
     * Sets the information on whether to show a background for remote popup view.
     *
     * Regardless of this setting value, Touch events outside the popup area are notified to the touched view.
     *
     * The call of function is not mandatory.
     *
     * @param consumeOutsideTouches setting to show a background for remote popup view.
     *               true: PopupService will show some background under the popup.
     *               false: PopupService will not show background under the popup. (Default behavior)
     * @return this
     */
    @Override
    public ExtPopupReqInfo setConsumeOutsideTouches(boolean consumeOutsideTouches) {
        return super.setConsumeOutsideTouches(consumeOutsideTouches);
    }

    /**
     * Sets the information on whether to shade a background for remote popup view.
     *
     * If Popup needs to have a shade for the background, call this function with shade value true.
     * For setting the shade for the background, setConsumeOutsideTouches() should be set to true.
     *
     * The call of function is not mandatory.
     *
     * @param shade setting to shade a background for remote popup view.
     *               true: PopupService will shade the background under the popup. (Default behavior)
     *               false: PopupService will transparent the background under the popup.
     * @return this
     */
    @Override
    public ExtPopupReqInfo setShade(boolean shade) {
        return super.setShade(shade);
    }

    /**
     * Checks the value of the public interfaces.
     * This method is not disclosed.
     *
     * @return the various check results
     * Empty charactor mean good, others mean no good.
     */
    String checkValid() {
        if ((mShowPriority < PopupConstants.SHOW_PRIORITY_MIN)
            || (mShowPriority > PopupConstants.SHOW_PRIORITY_MAX)) {
            return "Show priority out of range (value:" + mShowPriority + ")";
        }
        if ((mRemovalType != PopupConstants.REMOVAL_TYPE_REMAIN)
            && (mRemovalType != PopupConstants.REMOVAL_TYPE_DISPOSE)) {
            return "Removal type out of range (value:" + mRemovalType + ")";
        }
        if ((mDisplayTime < PopupConstants.DISPLAY_TIME_MIN)
            || (mDisplayTime > PopupConstants.DISPLAY_TIME_MAX)) {
            return "Display time out of range (value:" + mDisplayTime + ")";
        }
        if (mContentView == null) {
            return "Content is null";
        }
        if (!mIsSetUserOperation) {
            return "User operation unset";
        }
        if (mMinimumDisplayTime > mDisplayTime) {
            return "Minimum display time exceeds display time (minimum time:"
                + mMinimumDisplayTime + " > display time:" + mDisplayTime + ")";
        }
        return "";
    }

    /**
     * Outputs the logdog log.
     * This method is not disclosed.
     *
     * @param data the logdog cyclic data
     * @return the logdog cyclic data
     */
    public LogdogCyclicData log(LogdogCyclicData data) {
        int x = -1;
        int y = -1;
        Point position = getDisplayPosition();
        if (position != null) {
            x = position.x;
            y = position.y;
        }
        int layoutId = 0;
        if (getContent() != null) {
            layoutId = getContent().getLayoutId();
        }

        return data
            .put(getShowPriority())
            .put(getRemovalType())
            .put(getDisplayTimeMsec())
            .put(x).put(y).put(getOnScreenPosition())
            .put(getMinimumDisplayTimeMsec())
            .put(getCanceledOnTouchOutside())

            .put(layoutId)
            .put(getUserOperation())

            .put(getOperationEnabled()).put(isSetOperationEnabled())
            .put(length(getOperationEnabledParts()))

            .put(size(getListInfo()))
            .put(length(getSeekBarInfo()))
            .put(size(getTextColor()))
            .put(size(getVisibility()))
            .put(getConsumeOutsideTouches())
            .put(getShade())
            ;
    }
}
