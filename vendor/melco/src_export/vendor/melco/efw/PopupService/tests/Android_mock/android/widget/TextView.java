/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.widget;

import android.view.View;
import android.view.ViewTreeObserver;

public class TextView extends View implements ViewTreeObserver.OnPreDrawListener {

    @Override
    public boolean onPreDraw() {
        return false;
    }

    public final void setText(CharSequence text) {

    }

    public void setTextColor(int color) {

    }
}