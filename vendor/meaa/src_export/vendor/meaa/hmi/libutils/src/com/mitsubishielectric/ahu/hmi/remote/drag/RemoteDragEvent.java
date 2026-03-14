package com.mitsubishielectric.ahu.hmi.remote.drag;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;

/**
 * Created by Oleksandr Strelchuk on 29.03.16.
 */

/**
 * Represents Drag and Drop entity that passes into another process.
 * Encapsulates all information regarding a Drag and Drop operation.
 * <p/>
 * The {@link RemoteDragEvent#getAction getAction} method returns the type of drag
 * event. Drag events are sent to all listeners when a drag event
 * is started or ended.
 * <p/>
 * Otherwise events are only sent to relevant listeners.
 * Events are sent selectively when:
 * A drag operation moves inside a view.
 * A drag operation leaves the bounds of a view.
 * A drop operation occurs inside the bounds of a view.
 * Movement occurs inside the bounds of a view.
 */
public final class RemoteDragEvent implements Parcelable {
    /**
     * Drag operation has started
     */
    public static final int ACTION_DRAG_STARTED = 1;
    /**
     * Drag location has moved
     */
    public static final int ACTION_DRAG_LOCATION = 2;
    /**
     * The object has been dropped on this listener
     */
    public static final int ACTION_DROP = 3;
    /**
     * The drag operation has ended and not been dropped on the associated view
     */
    public static final int ACTION_DRAG_ENDED = 4;
    /**
     * The the Drag operation has entered the bounds of the associated view
     */
    public static final int ACTION_DRAG_ENTERED = 5;
    /**
     * The the Drag operation has exited the bounds of the associated view
     */
    public static final int ACTION_DRAG_EXITED = 6;

    private int mAction;
    private int mRawX;
    private int mRawY;

    private Bundle mData;
    private int mCategoryId = -1;

    /**
     * Create a RemoteDragEvent.
     *
     * @param action The type of drag event.
     * @param rawX The raw x coordinate of the drag event.
     * @param rawY The raw y coordinate of the drag event.
     */
    public RemoteDragEvent(int action, int rawX, int rawY) {
        mAction = action;
        mRawX = rawX;
        mRawY = rawY;
    }

    /**
     * @param action The type of drag event.
     * @param rawX The raw x coordinate of the drag event.
     * @param rawY The raw y coordinate of the drag event.
     * @param data The information to pass in the drag event.
     */
    public RemoteDragEvent(int action, int rawX, int rawY, Bundle data) {
        mAction = action;
        mRawX = rawX;
        mRawY = rawY;
        mData = data;
    }

    public void setCategoryId(int appId) {
        mCategoryId = appId;
    }

    /**
     * Obtain category id
     * @return category id or -1 if id has not
     * been set
     */
    public int getCategoryId() {
        return mCategoryId;
    }

    /**
     * Get the information associated with this drag and drop operation.
     * Can be null
     */
    public Bundle getBundle() {
        return mData;
    }

    /**
     * Get the type of drag event.
     * <p/>
     * One of:
     * {@link RemoteDragEvent#ACTION_DRAG_STARTED}
     * {@link RemoteDragEvent#ACTION_DRAG_LOCATION}
     * {@link RemoteDragEvent#ACTION_DROP}
     * {@link RemoteDragEvent#ACTION_DRAG_ENDED}
     * {@link RemoteDragEvent#ACTION_DRAG_ENTERED}
     * {@link RemoteDragEvent#ACTION_DRAG_EXITED}
     */
    public int getAction() {
        return mAction;
    }

    public int getRawX() {
        return mRawX;
    }

    public int getRawY() {
        return mRawY;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mAction);
        dest.writeInt(mRawX);
        dest.writeInt(mRawY);
        dest.writeInt(mCategoryId);
        dest.writeBundle(mData);
    }

    public static final Creator<RemoteDragEvent> CREATOR = new Creator<RemoteDragEvent>() {
        public RemoteDragEvent createFromParcel(Parcel in) {

            final int action = in.readInt();
            final int rawX = in.readInt();
            final int rawY = in.readInt();
            final int categoryId = in.readInt();
            final Bundle bundle = in.readBundle();

            final  RemoteDragEvent result = new RemoteDragEvent(action, rawX, rawY, bundle);
            result.setCategoryId(categoryId);
            return result;
        }

        public RemoteDragEvent[] newArray(int size) {
            return new RemoteDragEvent[size];
        }
    };
}
