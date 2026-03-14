/**
 * @file ProfileDragShadowBuilder.java
 * @brief Shadow builder used for making profile drag shadow look bigger
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Al Ameen
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.animation;

import android.graphics.Canvas;
import android.graphics.Point;
import android.view.View;

public class ProfileDragShadowBuilder extends View.DragShadowBuilder {

    /**
     * Constant to store the shadow scale factor.
     */
    private Point mScaleFactor = new Point();
    /**
     * Constant to store the shadow width.
     */
    private final int mShadowWidth = 50;
    /**
     * Constant to store the shadow height.
     */
    private final int mShadowHeight = 50;

    /**
     * @brief Initiates a new Drag Shadow.
     * @param view : view which need to be shadowed.
     */
    public ProfileDragShadowBuilder(View view) {
        super(view);
    }

    /**
     * @brief Defines a callback that sends the drag shadow dimensions and touch point back to the system.
     * @param size : The current shadow size.
     * @param touch : The current shadow touch point.
     */
    @Override
    public void onProvideShadowMetrics(Point size, Point touch) {
        // Defines local variables
        int width;
        int height;

        // Sets the width of the shadow to half the width of the original View
        width = getView().getWidth() + mShadowWidth;

        // Sets the height of the shadow to half the height of the original View
        height = getView().getHeight() + mShadowHeight;

        // Sets the size parameter's width and height values. These get back to the system
        // through the size parameter.
        size.set(width, height);
        // Sets size parameter to member that will be used for scaling shadow image.
        mScaleFactor = size;

        // Sets the touch point's position to be in the middle of the drag shadow
        touch.set(width / 2, height / 2);
    }

    /**
     * @brief Draws the canvas to as the shadow.
     * @param canvas : Canvas which view draws as shadow.
     */
    @Override
    public void onDrawShadow(Canvas canvas) {
        double xOffset = ((double) mScaleFactor.x / (float) getView().getWidth());
        double yOffset = ((double) mScaleFactor.y / (float) getView().getHeight());
        // Draws the ColorDrawable in the Canvas passed in from the system.
        canvas.scale((float) xOffset, (float) yOffset);
        getView().draw(canvas);
    }

}
