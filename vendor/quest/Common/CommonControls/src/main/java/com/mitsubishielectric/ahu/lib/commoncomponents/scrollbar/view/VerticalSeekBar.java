/**
 * @file        VerticalSeekBar.java
 * @brief       This class creates a VerticalSeekBar implementation using AppCompatSeekBar
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Akhil Mukund
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.SeekBar;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlLoggerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief This class creates a VerticalSeekBar implementation using AppCompatSeekBar.
 */
public class VerticalSeekBar extends SeekBar {

    /**
     * Rotation angle for rotating horizontal scrollbar to vertical orientation.
     */
    public static final int SEEKBAR_ROTATE_ANGLE_NINTY = 90;

    /**
     * Variable to keep whether a touch action is active in scrollbar
     */
    private boolean mTouchStatus = false;

    /**
     * Instance of Drawable value to set the scrollbar thumb
     */
    private Drawable mThumb;

    /**
     * Instance of boolean to identify the touch move goes beyond seek bar
     */
    private boolean mIsDragMoveOutsideBounds;

    /**
     * @brief Constructor for VericalSeekBar Class
     * @param context : The Context the view is running in, through which it can
     *        access the current theme, resources, etc.
     * @param attrs : The attributes of the XML tag that is inflating the view.
     */
    public VerticalSeekBar(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * @brief This method find x and y points of a view
     * @param view : view.
     * @return point : points of view.
     */
    public Point getCoordinateOfView(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        int x = location[0];
        int y = location[1];
        return new Point(x, y);
    }

    /**
     * @brief This method handles touch events of scrollbar to handle visibility
     * @param event : The motion event.
     * @return boolean : True if the event was handled, false otherwise.
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        Point mSeekStartPoint = getCoordinateOfView(this);
        boolean touchEventReturn = false;
        if (isEnabled()) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    mTouchStatus = true;
                    mIsDragMoveOutsideBounds = false;
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (mSeekStartPoint.x  < event.getRawX() - this.getThumb().getIntrinsicHeight()
                            || mSeekStartPoint.x > event.getRawX() + this.getThumb().getIntrinsicHeight()) {
                        mIsDragMoveOutsideBounds = true;
                    } else {
                        if (!mIsDragMoveOutsideBounds) {
                            int progress = (int) (getMax() * event.getY() / getHeight());
                            setProgress(progress);
                            onSizeChanged(getWidth(), getHeight(), 0, 0);
                        }
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    mIsDragMoveOutsideBounds = false;
                    mTouchStatus = false;
                    break;
                case MotionEvent.ACTION_CANCEL:
                    mIsDragMoveOutsideBounds = false;
                    break;
                default:
                    LogUtility.getLogInstance().warn(CommonControlLoggerConstants
                            .SCROLL_FRAGMENT_INVALID_TOUCH_EVENT_FOR_SCROLL_HANDLE);
                    break;
            }
            touchEventReturn = true;
        }
        return touchEventReturn;
    }

    /**
     * @brief Function for getting Touch status for scrollbar
     * @return boolean : true if touch is active,false if otherwise.
     */
    public boolean getTouchStatus() {
        return mTouchStatus;
    }

    /**
     * @brief Function for updating thumb location
     * @param displacement : thumb location change in number of pixels
     */
    public void progressUpdate(int displacement) {
        setProgress(displacement);
        if (getHeight() > 0) {
            onSizeChanged(getWidth(), getHeight(), 0, 0);
        }
    }

    /**
     * @brief Overridden method executed when scrollbar size is changed
     * @param width : new width of scrollbar
     * @param height : new height of scrollbar
     * @param prevWidth : previous width of scrollbar
     * @param prevHeight : previous height of scrollbar
     */
    @Override
    protected void onSizeChanged(int width, int height, int prevWidth, int prevHeight) {
        super.onSizeChanged(height, width, prevHeight, prevWidth);
    }

    /**
     * @brief This method is overridden to support vertical scrollbar.
     * @param widthMeasureSpec : horizontal space required
     * @param heightMeasureSpec : vertical space required
     */
    @Override
    protected synchronized void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(heightMeasureSpec, widthMeasureSpec);
        setMeasuredDimension(getMeasuredHeight(), getMeasuredWidth());
    }

    /**
     * @brief This method is overridden to turn scrollbar vertical.
     * @param canvas : the canvas on which the background will be drawn
     */
    @Override
    protected void onDraw(Canvas canvas) {
        canvas.rotate(SEEKBAR_ROTATE_ANGLE_NINTY);
        canvas.translate(0, -getWidth());
        super.onDraw(canvas);
    }

    @Override
    public void setThumb(Drawable thumb) {
        super.setThumb(thumb);
        mThumb = thumb;
    }

    public Drawable getSeekBarThumb() {
        return mThumb;
    }

}
