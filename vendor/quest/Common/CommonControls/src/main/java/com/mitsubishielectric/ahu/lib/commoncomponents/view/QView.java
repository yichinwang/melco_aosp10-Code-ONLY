/**
 * @file        QSpace.java
 * @brief       Custom view to support remote view access
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      shanooj p p
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RemoteViews;

import androidx.annotation.Nullable;



@RemoteViews.RemoteView
public class QView extends View {

    public QView(Context context) {
        super(context);
    }

    public QView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public QView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public QView(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }
}
