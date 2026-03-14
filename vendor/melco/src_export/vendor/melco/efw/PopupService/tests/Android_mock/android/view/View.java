/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.view;

import android.graphics.drawable.Drawable;
import android.view.accessibility.AccessibilityEventSource;
import android.view.ViewTreeObserver;
import android.content.Context;

import java.lang.RuntimeException;

public class View implements Drawable.Callback, KeyEvent.Callback,
        AccessibilityEventSource {

    public static View TEST_findViewById_ret = null;    
    public static View TEST_inflate_ret = null;
    public static ViewTreeObserver TEST_getViewTreeObserver_ret = null;
    public static int TEST_getLayoutParams_ret = 0;

    public int getId() {
        return 0;
    }

    public boolean isEnabled() {
        return false;
    }

    public void setEnabled(boolean enabled) {

    }

    public interface OnTouchListener {
        boolean onTouch(View v, MotionEvent event);
    }

    public void setOnTouchListener(OnTouchListener l) {
        l.onTouch(this, new MotionEvent());
    }

    public void getLocationOnScreen(int[] outLocation) {

    }

    public final int getWidth() {
        return 0;
    }

    public final int getHeight() {
        return 0;
    }

    public ViewTreeObserver getViewTreeObserver() {
        return TEST_getViewTreeObserver_ret;
    }

    public final <T extends View> T findViewById(int id) {
        return (T)TEST_findViewById_ret;
    }

    public void setBackground(Drawable background) {

    }

    public void setVisibility(int visibility) {

    }

    public Object getTag() {
        return null;
    }

    public void setTag(final Object tag) {

    }

    public void setClickable(boolean clickable) {

    }

    public static View inflate(Context context, int resource, ViewGroup root) {
       return TEST_inflate_ret;
    }

    public void setBackgroundColor(int color) {

    }

    public int getPaddingBottom() {
        return 0;
    }

    public int getPaddingRight() {
        return 0;
    }

    public int getPaddingTop() {
        return 0;
    }

    public int getPaddingLeft() {
        return 0;
    }

    public ViewGroup.LayoutParams getLayoutParams() {
        if (TEST_getLayoutParams_ret == 0) {
            return null;
        } else if (TEST_getLayoutParams_ret == 1) {
            return new ViewGroup.MarginLayoutParams();
        } else {
            throw new RuntimeException();
        }
    }

}
