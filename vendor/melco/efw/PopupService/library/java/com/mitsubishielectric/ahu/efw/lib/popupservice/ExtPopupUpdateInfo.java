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

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

/**
 * This class holds the various settings at the time of extended popup update request.
 */
public class ExtPopupUpdateInfo extends BaseExtPopupReqInfo<ExtPopupUpdateInfo> implements Parcelable {

    /**
     * The tag for the log output.
     */
    static final String TAG = "ExtPopupUpdateInfo";

    /**
     * Whether the display position of popup is set.
     */
    private boolean mIsSetDisplayPosition;

    /**
     * Whetehr the restart timer is set.
     */
    private boolean mRestartTimer;

    /**
     * Normal constructor.
     */
    public ExtPopupUpdateInfo() {
    }

    /**
     * Private constructor for percel.
     *
     * @param in the parcel information
     */
    private ExtPopupUpdateInfo(Parcel in) {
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
        out.writeBundle(mDisplayStrings);
        out.writeBundle(mDisplayImages);
        out.writeBundle(mDisplayBackgroundImages);
        writeBoolean(out, mOperationEnabled);
        writeBoolean(out, mSetOperationEnabled);
        out.writeIntArray(mOperationEnabledParts);
        writeBoolean(out, mIsSetDisplayPosition);
        writeBoolean(out, mOnScreenPosition);
        if (mDisplayPosition != null) {
            out.writeInt(1);
            mDisplayPosition.writeToParcel(out, 0);
        } else {
            out.writeInt(0);
        }
        out.writeBundle(mVisibilityInfos);
        out.writeBundle(mTextColors);
        out.writeBundle(mProgresses);
        writeBoolean(out, mRestartTimer);
    }

    /**
     * Extract the object from a parcel.
     *
     * @param in parcel to retrieve
     * @return -
     */
    public void readFromParcel(Parcel in) {
        mDisplayStrings = in.readBundle();
        mDisplayImages = in.readBundle();
        mDisplayBackgroundImages = in.readBundle();
        mOperationEnabled = readBoolean(in);
        mSetOperationEnabled = readBoolean(in);
        mOperationEnabledParts = in.createIntArray();
        mIsSetDisplayPosition = readBoolean(in);
        mOnScreenPosition = readBoolean(in);
        if (in.readInt() != 0) {
            mDisplayPosition = Point.CREATOR.createFromParcel(in);
        }
        mVisibilityInfos = in.readBundle();
        mTextColors = in.readBundle();
        mProgresses = in.readBundle();
        mRestartTimer = readBoolean(in);
    }

    /**
     * Required methods for implementing the parcelable.
     */
    public static final Parcelable.Creator<ExtPopupUpdateInfo> CREATOR = new Parcelable.Creator<ExtPopupUpdateInfo>() {
        @Override
        public ExtPopupUpdateInfo createFromParcel(Parcel in) {
            return new ExtPopupUpdateInfo(in);
        }

        @Override
        public ExtPopupUpdateInfo[] newArray(int size) {
            return new ExtPopupUpdateInfo[size];
        }
    };

    /**
     * Sets the display strings of popup. The bundle will only contain
     * the views which needs to change its display string. The bundle
     * should not include same view multiple times.
     *
     * This interface can update the display strings on the popup.
     * PopupService performs only setText() on parts.
     *
     * @param displayStrings the display strings bundle
     *                       Key: the view resource ID
     *                       Value: display string
     * @return this
     */
    @Override
    public ExtPopupUpdateInfo setDisplayStrings(Bundle displayStrings) {
        return super.setDisplayStrings(displayStrings);
    }

    /**
     * Sets the display images of popup.
     * This interface can update the images on the popup.
     * Setting the list of images shown in the parts for image display in the popup.
     *
     * PopupService does the following for parts only:
     *    ・android.widget.ImageView and part that be extended from
     *        android.widget.ImageView：setImageBitmap().
     *    ・android.view.ViewGroup and part that be extended from
     *        android.view.ViewGroup：setBackground().
     *
     * The bundle will only contain the views which needs to change its display image.
     * The bundle should not include same view multiple times.
     *
     * @param displayImages the display images bundle
     *                      Key: the view resource ID
     *                      Value: the bitmap data (Bitmap format)
     * @return this
     */
    @Override
    public ExtPopupUpdateInfo setDisplayImages(Bundle displayImages) {
        return super.setDisplayImages(displayImages);
    }

    /**
     * Sets the display background images of popup.
     * This method sets the image file list of parts on popup.
     *
     * PopupService calls android.view.View#setBackground for the parts when
     * the parts specified by Resource ID are extended from android.view.View.
     *
     * The bundle will only contain the views which needs to change its
     * background image. The bundle should not include same view multiple times.
     *
     * PopupService calls android.view.View#setBackground of the specified resource ID.
     *
     * @param displayBackgroundImages the display images bundle
     *                                Key: the view resource ID
     *                                Value: the bitmap data (Bitmap format)
     * @return this
     */
    @Override
    public ExtPopupUpdateInfo setDisplayBackgroundImages(Bundle displayBackgroundImages) {
        return super.setDisplayBackgroundImages(displayBackgroundImages);
    }

    /**
     * Sets progress values. Sets the progress bars exist information bundle.
     * Set the list of progress values of ProgressBar / PopupSeekBar of popup.
     *
     * PopupService does the following for parts only:
     *     ・ProgressBar:setProgress().
     *     ・PopupSeekBar:setProgress().
     *
     * The bundle should only contain the progressbars which needs to change
     * its progress. The bundle should not include same progressbar multiple times.
     *
     * @param progresses the progress bars exist information bundle
     * @return this
     */
    @Override
    public ExtPopupUpdateInfo setProgress(@NonNull Bundle progresses) {
        return super.setProgress(progresses);
    }

    /**
     * Sets whether the button operation is accepted or not.
     * This function is designed for use in the operation restriction while running.
     *
     * In case that Apps call this function and don't call setOperationEnabledParts(),
     * all the resources of Popup are targeted.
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
    public ExtPopupUpdateInfo setOperationEnabled(boolean operationEnabled) {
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
     * In case that Apps call setOperationEnabled() and call this function, only
     * the resources which Apps specify by setOperationEnabledParts() are targeted.
     *
     * In case that Apps call setOperationEnabled() with false and call this
     * function, the resources which Apps specified by setOperationEnabledParts() are set false.
     *
     * In case that Apps call setOperationEnabled() with true and call this function,
     * the resources which Apps specified by setOperationEnabledParts() are set true.
     *
     * @param resourceIds the resource IDs to set user operaton availability
     * @return the operation enabled views information
     */
    @Override
    public ExtPopupUpdateInfo setOperationEnabledParts(int[] resourceId) {
        return super.setOperationEnabledParts(resourceId);
    }

    /**
     * Sets the display position of the popup.
     *
     * @param position the display position of the popup
     * @return this
     */
    @Override
    public ExtPopupUpdateInfo setDisplayPosition(@NonNull Point position) {
        mIsSetDisplayPosition = true;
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
     * the center display with the upper left of the application area as the origin.
     *
     * When position is called with null and onScreen is called with true, it is
     * displayed in the center with the origin at the upper left of the screen.
     *
     * @param position the display position of the popup
     * @param onScreen the coordinates in screen
     * @return this
     */
    @Override
    public ExtPopupUpdateInfo setDisplayPosition(@Nullable Point position, boolean onScreen) {
        mIsSetDisplayPosition = true;
        return super.setDisplayPosition(position, onScreen);
    }

    /**
     * Gets whether popup display position is set.
     * This method is not disclosed.
     *
     * @return whether the popup display postion is set
     */
    public boolean isSetDisplayPosition() {
        return mIsSetDisplayPosition;
    }

    /**
     * This method sets the visibility of the view.
     *
     * PopupService calls android.view.View#setVisibility for the parts when
     * the parts specified by resource ID are extended from android.view.View.
     *
     * Calling this function is not mandatory (when the visibility need not be changed).
     *
     * The bundle should only contain the views which needs to change its visibility.
     * The bundle should not include same view multiple times.
     *
     * @param visibilityInfos the view visibility information bundle.
     *                        Key: View resource ID
     *                        Value: Any of the following
     *                            View.VISIBLE, View.INVISIBLE, View.GONE
     * @return this
     */
    @Override
    public ExtPopupUpdateInfo setVisibility(Bundle visibilityInfos) {
        return super.setVisibility(visibilityInfos);
    }

    /**
     * Sets the views text color infomation. This method sets
     * the text color list of parts on popup.
     *
     * PopupService calls android.widget.TextView#setTextColor for the parts when
     * the parts specifed by Resource ID are extended from  android.widget.TextView.
     *
     * Calling this function is not mandatory (when the text color is not changed,
     * or there is no text view or a view that extends it).
     *
     * The bundle will only contain the views which needs to change its text color.
     * The bundle should not include same view multiple times.
     *
     * @param textColors the text color informations bundle.
     *                   Key: Resource ID
     *                   Value: Color value in 0xAARRGGBB format
     *                   Ex: Red 0xffff0000, Blue 0xff0000ff
     * @return this
     */
    @Override
    public ExtPopupUpdateInfo setTextColor(Bundle textColors) {
        return super.setTextColor(textColors);
    }

    /**
     * Gets whether the restart timer is set.
     * This method is not disclosed.
     *
     * @return whether restart timer is set
     */
    public boolean getRestartTimer() {
        return mRestartTimer;
    }

    /**
     * Sets the restart timer. Restart the display timer of Popup from
     * the display time of Popup again.
     *
     * This method call restarts the popup display timer with the popup display time.
     *
     * PopupService can receive the request for remaining Popups in the stack
     * and it restarts the display timer of requested Popups.
     *
     * When displaying the remaining Popup again from stack, the display time will be used.
     *
     * @return this
     */
    public ExtPopupUpdateInfo setRestartTimer() {
        mRestartTimer = true;
        return this;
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

        return data
            .put(getRestartTimer())

            .put(size(getDisplayStrings()))
            .put(size(getDisplayImages()))

            .put(x).put(y).put(getOnScreenPosition())

            .put(getOperationEnabled()).put(isSetOperationEnabled())
            .put(length(getOperationEnabledParts()))

            .put(size(getProgress()))
            .put(size(getDisplayBackgroundImages()))
            .put(size(getTextColor()))
            .put(size(getVisibility()))
            .put(getConsumeOutsideTouches())
            .put(getShade())
            ;
    }
}
