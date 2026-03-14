/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.inputmethod.keyboard;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;

import com.android.inputmethod.latin.R;

/**
 * A view that renders a virtual {@link MoreKeysKeyboardOnDisabledKeyView}. It handles rendering of keys and detecting
 * key presses and touch movements. Unlike {@link MoreKeysKeyboardView} is used when key is disabled but some special keys
 * are available and is triggered on short click.
 *
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 */
public class MoreKeysKeyboardOnDisabledKeyView extends MoreKeysKeyboardView {
    private static final String TAG = MoreKeysKeyboardOnDisabledKeyView.class.getSimpleName();

    public MoreKeysKeyboardOnDisabledKeyView(final Context context, final AttributeSet attrs) {
        this(context, attrs, R.attr.moreKeysKeyboardViewStyle);
    }

    public MoreKeysKeyboardOnDisabledKeyView(final Context context, final AttributeSet attrs, final int defStyle) {
        super(context, attrs, defStyle);
        KeyDetector basicKeyDetector = new KeyDetector();
        setKeyDetector(basicKeyDetector);
    }

    @Override
    public void onMoveEvent(final int x, final int y, final int pointerId, final long eventTime) {
        // Do nothing
    }

    @Override
    public void onUpEvent(final int x, final int y, final int pointerId, final long eventTime) {
        super.onUpEvent(x, y, pointerId, eventTime);
        if (!isInRange(x, y)) {
            Log.d(TAG, "onUpEvent: not in range, x=" + x + "; y=" + y);
            dismissMoreKeysPanel();
        }
    }

    @Override
    protected void onKeyInput(final Key key, final int x, final int y) {
        super.onKeyInput(key, x, y);
        dismissMoreKeysPanel();
    }
}
