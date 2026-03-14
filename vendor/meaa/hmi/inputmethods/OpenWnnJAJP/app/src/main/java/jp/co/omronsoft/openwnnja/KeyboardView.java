/*
 * Copyright (C) 2008-2012  OMRON SOFTWARE Co., Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
/* This file is porting from Android framework.
 *   frameworks/base/core/java/android/inputmethodservice/KeyboardView.java
 *
 *package android.inputmethodservice;
 */

package jp.co.omronsoft.openwnnja;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Paint.Align;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.util.Log;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup.LayoutParams;
import android.widget.PopupWindow;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jp.co.omronsoft.openwnnja.JAJP.DefaultSoftKeyboardJAJP;
import jp.co.omronsoft.openwnnja.Keyboard.Key;
import jp.co.omronsoft.openwnnja.theme.Theme;

import static jp.co.omronsoft.openwnnja.DefaultSoftKeyboard.KEYCODE_QWERTY_ENTER;
import static jp.co.omronsoft.openwnnja.Keyboard.ICON_DISABLED_ALPHA;
import static jp.co.omronsoft.openwnnja.Keyboard.ICON_ENABLED_ALPHA;

/**
 * A view that renders a virtual {@link Keyboard}. It handles rendering of keys and
 * detecting key presses and touch movements.
 */
public class KeyboardView extends View implements View.OnClickListener {

    private static final String TAG = KeyboardView.class.getSimpleName();

    /**
     * Listener for virtual keyboard events.
     */
    public interface OnKeyboardActionListener {

        /**
         * Called when the user presses a key. This is sent before the {@link #onKey} is called.
         * For keys that repeat, this is only called once.
         * @param primaryCode the unicode of the key being pressed. If the touch is not on a valid
         *                    key, the value will be zero.
         */
        void onPress(int primaryCode);

        /**
         * Called when the user releases a key. This is sent after the {@link #onKey} is called.
         * For keys that repeat, this is only called once.
         *
         * @param primaryCode the code of the key that was released
         */
        void onRelease(int primaryCode);

        /**
         * Send a key press to the listener.
         *
         * @param primaryCode this is the key that was pressed
         * @param keyCodes    the codes for all the possible alternative keys
         *                    with the primary code being the first. If the primary key code is
         *                    a single character such as an alphabet or number or symbol, the alternatives
         *                    will include other characters that may be on the same key or adjacent keys.
         *                    These codes are useful to correct for accidental presses of a key adjacent to
         *                    the intended key.
         */
        void onKey(int primaryCode, int[] keyCodes);

        /**
         * Send a key flick to the listener for ten keyboard.
         *
         * @param primaryCode this is the key that was pressed
         * @param index       the index is subscript of table .
         */
        void onKey(int primaryCode, int index);

        /**
         * Sends a sequence of characters to the listener.
         *
         * @param text the sequence of characters to be displayed.
         */
        void onText(CharSequence text);

        /**
         * Called when the user quickly moves the finger from right to left.
         */
        void swipeLeft();

        /**
         * Called when the user quickly moves the finger from left to right.
         */
        void swipeRight();

        /**
         * Called when the user quickly moves the finger from up to down.
         */
        void swipeDown();

        /**
         * Called when the user quickly moves the finger from down to up.
         */
        void swipeUp();

        /**
         * Called when the user long presses a key.
         *
         * @param popupKey the key that was long pressed
         * @return true if the long press is handled, false otherwise.
         */
        boolean onLongPress(Keyboard.Key key);
    }

    private static final int NOT_A_KEY = -1;
    private static final int[] KEY_DELETE = { Keyboard.KEYCODE_DELETE };
    private static final int[] LONG_PRESSABLE_STATE_SET = {
        android.R.attr.state_long_pressable
    };

    private Keyboard mKeyboard;
    private int mCurrentKeyIndex = NOT_A_KEY;
    private int mCurrentTenKeyIndex = NOT_A_KEY;
    private double mShadowRadius;
    private int mShadowColor;

    /* It is views for tenkeyboard's preview */
    private View mTenKeyPreviewText;
    private TextView mTenKeyCenterPreviewText;
    private TextView mTenKeyLeftPreviewText;
    private TextView mTenKeyRightPreviewText;
    private TextView mTenKeyTopPreviewText;
    private TextView mTenKeyBottomPreviewText;
    private PopupWindow mTenKeyPreviewPopup;
    private int mPreviewOffset;
    private int[] mOffsetInWindow;

    private View mPopupParent;
    private Key[] mKeys;

    /** Listener for {@link OnKeyboardActionListener}. */
    private OnKeyboardActionListener mKeyboardActionListener;

    private static final int MSG_REPEAT = 3;
    private static final int MSG_LONGPRESS = 4;

    /** Show tenkey preview when sending message to handler */
    private static final int MSG_SHOW_TENKEY_PREVIEW = 11;
    /** Dismiss tenkey preview when sending message to handler */
    private static final int MSG_REMOVE_TENKEY_PREVIEW = 12;

    private static final int DELAY_BEFORE_PREVIEW = 0;
    private static final int DELAY_AFTER_PREVIEW = 70;
    private static final int DEBOUNCE_TIME = 70;

    private int mVerticalCorrection;
    private int mProximityThreshold;

    private boolean mPreviewCentered = false;
    /* Whether the showTenkeyPreview is showning */
    private boolean mShowTenKeyPreview = true;
    private int mPopupPreviewX;
    private int mPopupPreviewY;
    private int mWindowY;

    private int mLastX;
    private int mLastY;
    private int mStartX;
    private int mStartY;

    private Paint mPaint;
    private Rect mPadding;

    private long mDownTime;
    private long mLastMoveTime;
    private int mLastKey;
    private int mLastCodeX;
    private int mLastCodeY;
    private int mCurrentKey = NOT_A_KEY;
    private int mDownKey = NOT_A_KEY;
    private long mLastKeyTime;
    private long mCurrentKeyTime;
    private int[] mKeyIndices = new int[12];
    private GestureDetector mGestureDetector;
    private int mRepeatKeyIndex = NOT_A_KEY;
    private int mPopupLayout;
    private boolean mAbortKey;
    private Key mInvalidatedKey;
    private Rect mClipRegion = new Rect(0, 0, 0, 0);
    private boolean mPossiblePoly;
    private SwipeTracker mSwipeTracker = new SwipeTracker();

    private int mOldPointerCount = 1;
    private double mOldPointerX;
    private double mOldPointerY;

    private static final int REPEAT_INTERVAL = 200;
    private static final int REPEAT_START_DELAY = 200;
    private static final int LONGPRESS_TIMEOUT = ViewConfiguration.getLongPressTimeout();

    private static int MAX_NEARBY_KEYS = 12;
    private int[] mDistances = new int[MAX_NEARBY_KEYS];

    private int mLastSentIndex;
    private int mTapCount;
    private long mLastTapTime;
    private boolean mInMultiTap;
    private static final int MULTITAP_INTERVAL = 800;

    /** Flick direction is defined.
     * 0 indicates the center,
     * 1 indicates the left,
     * 2 indicates the top,
     * 3 indicates the right,
     * and 4 indicates the bottom.*/
    private static final int FLICK_CENTER_NUMBER = 0;
    private static final int FLICK_LEFT_NUMBER = 1;
    private static final int FLICK_TOP_NUMBER = 2;
    private static final int FLICK_RIGHT_NUMBER = 3;
    private static final int FLICK_BOTTOM_NUMBER = 4;

    /** Whether the keyboard bitmap needs to be redrawn before it's blitted. **/
    private boolean mDrawPending;
    /** The dirty region in the keyboard bitmap */
    private Rect mDirtyRect = new Rect();
    /** The keyboard bitmap for faster updates */
    private Bitmap mBuffer;
    /** Notes if the keyboard just changed, so that we could possibly reallocate the mBuffer. */
    private boolean mKeyboardChanged;
    /** The canvas for the above mutable keyboard bitmap */
    private Canvas mCanvas;

    private int mPaddingLeft = 0;
    private int mPaddingRight = 0;
    private int mPaddingTop = 0;
    private int mPaddingBottom = 0;

    /** Keyboard switch popup view */
    private PopupWindow mKeybaordSwitchPopup;

    Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_REMOVE_TENKEY_PREVIEW:
                    /* When deleting the numeric keypad preview */
                    dismissPreview();
                    break;
                case MSG_SHOW_TENKEY_PREVIEW:
                    /* When displaying the numeric keypad preview */
                    dismissPreview();
                    showTenKey(msg.arg1);
                    break;
                case MSG_REPEAT:
                    if (repeatKey()) {
                        Message repeat = Message.obtain(this, MSG_REPEAT);
                        sendMessageDelayed(repeat, REPEAT_INTERVAL);
                    }
                    break;
                case MSG_LONGPRESS:
                    openPopupIfRequired((MotionEvent) msg.obj);
                    break;
            }
        }
    };

    private SoundManager mSoundManager;

    /** Constructor */
    public KeyboardView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    /** Constructor */
    public KeyboardView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);

        TypedArray a =
            context.obtainStyledAttributes(
                attrs, StyleableLoader.KeyboardView, defStyle, R.style.WnnKeyboardView);

        LayoutInflater inflate =
                (LayoutInflater) context
                        .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        /* Numeric keypad layout id */
        int tenKeyPreviewLayout = 0;
        int keyTextSize = 0;

        int n = a.getIndexCount();

        for (int i = 0; i < n; i++) {
            int attr = a.getIndex(i);

            if (attr == StyleableLoader.KeyboardView_verticalCorrection) {
                mVerticalCorrection = a.getDimensionPixelOffset(attr, 0);
            } else if (attr == StyleableLoader.KeyboardView_keyPreviewLayout) {
                /* Numeric keypad layout id is setting */
                tenKeyPreviewLayout = R.layout.keyboard_12key_preview;
            } else if (attr == StyleableLoader.KeyboardView_keyPreviewOffset) {
                mPreviewOffset = a.getDimensionPixelOffset(attr, 0);
            } else if (attr == StyleableLoader.KeyboardView_popupLayout) {
                mPopupLayout = a.getResourceId(attr, 0);
            } else if (attr == StyleableLoader.KeyboardView_shadowColor) {
                mShadowColor = a.getColor(attr, 0);
            } else if (attr == StyleableLoader.KeyboardView_shadowRadius) {
                mShadowRadius = a.getFloat(attr, 0f);
            }
        }

        a.recycle();
        a = context.obtainStyledAttributes(attrs, R.styleable.WnnKeyboardView, 0, 0);

        a.recycle();
        a = context.obtainStyledAttributes(
                StyleableLoader.Theme);

        /* Initialization  for tenkey preview */
        mTenKeyPreviewPopup = new PopupWindow(context);
        if (tenKeyPreviewLayout != 0) {
            mTenKeyPreviewText = inflate.inflate(tenKeyPreviewLayout, null);
            mTenKeyPreviewPopup.setContentView(mTenKeyPreviewText);
            mTenKeyPreviewPopup.setBackgroundDrawable(null);
            mTenKeyPreviewPopup.setClippingEnabled(false);

            mTenKeyCenterPreviewText = mTenKeyPreviewText.findViewById(R.id.previewCenterText);
            mTenKeyCenterPreviewText.setTypeface(Theme.getInstance().getTypeface());
            mTenKeyLeftPreviewText = mTenKeyPreviewText.findViewById(R.id.previewLeftText);
            mTenKeyLeftPreviewText.setTypeface(Theme.getInstance().getTypeface());
            mTenKeyRightPreviewText = mTenKeyPreviewText.findViewById(R.id.previewRightText);
            mTenKeyRightPreviewText.setTypeface(Theme.getInstance().getTypeface());
            mTenKeyTopPreviewText = mTenKeyPreviewText.findViewById(R.id.previewTopText);
            mTenKeyTopPreviewText.setTypeface(Theme.getInstance().getTypeface());
            mTenKeyBottomPreviewText = mTenKeyPreviewText.findViewById(R.id.previewBottomText);
            mTenKeyBottomPreviewText.setTypeface(Theme.getInstance().getTypeface());

        } else {
            mShowTenKeyPreview = false;
        }
        mTenKeyPreviewPopup.setTouchable(false);

        mPopupParent = this;

        mPaint = new Paint();
        mPaint.setAntiAlias(true);
        mPaint.setTextSize(keyTextSize);
        mPaint.setTextAlign(Align.CENTER);
        mPaint.setAlpha(255);

        mPadding = new Rect(0, 0, 0, 0);
        Theme.getInstance().getKeyboardBackground().getPadding(mPadding);

        /* Initialization for keyboard switch popup view */
        PopupWindow keybaordSwitchPopup = new PopupWindow(context);
        View keybaordSwitchPopupView = inflate.inflate(R.layout.keyboard_switch_popup, null);
        keybaordSwitchPopup.setContentView(keybaordSwitchPopupView);
        keybaordSwitchPopup.setBackgroundDrawable(null);
        mKeybaordSwitchPopup = keybaordSwitchPopup;

        resetMultiTap();
        initGestureDetector();
        a.recycle();

    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        mSoundManager = new SoundManager(getContext());
    }
    @Override
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        closing();
        mSoundManager.destroy();
    }

    private void initGestureDetector() {
        mGestureDetector = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
                mSwipeTracker.addMovement(distanceX, distanceY);
                return super.onScroll(e1, e2, distanceX, distanceY);
            }
        });

        mGestureDetector.setIsLongpressEnabled(false);
    }

    /**
     * Set the {@link OnKeyboardActionListener} object.
     *
     * @param listener The OnKeyboardActionListener to set.
     */
    public void setOnKeyboardActionListener(OnKeyboardActionListener listener) {
        mKeyboardActionListener = listener;
    }

    /**
     * Returns the {@link OnKeyboardActionListener} object.
     *
     * @return the listener attached to this keyboard
     */
    protected OnKeyboardActionListener getOnKeyboardActionListener() {
        return mKeyboardActionListener;
    }

    /**
     * Attaches a keyboard to this view. The keyboard can be switched at any time and the
     * view will re-layout itself to accommodate the keyboard.
     *
     * @param keyboard the keyboard to display in this view
     * @see Keyboard
     * @see #getKeyboard()
     */
    public void setKeyboard(Keyboard keyboard) {
        if (!keyboard.equals(mKeyboard)) {
            clearWindowInfo();
        }
        int oldRepeatKeyCode = NOT_A_KEY;
        if (mKeyboard != null) {
            showPreview(NOT_A_KEY, true);
            if ((mRepeatKeyIndex != NOT_A_KEY) && (mRepeatKeyIndex < mKeys.length)) {
                oldRepeatKeyCode = mKeys[mRepeatKeyIndex].codes[0];
            }
        }
        removeMessages();
        mKeyboard = keyboard;
        List<Key> keys = mKeyboard.getKeys();
        mKeys = keys.toArray(new Key[keys.size()]);
        requestLayout();
        mKeyboardChanged = true;
        invalidateAllKeys();
        computeProximityThreshold(keyboard);
        boolean abort = true;
        if (oldRepeatKeyCode != NOT_A_KEY) {
            int keyIndex = getKeyIndices(mStartX, mStartY);
            if ((keyIndex != NOT_A_KEY)
                    && (keyIndex < mKeys.length)
                    && (oldRepeatKeyCode == mKeys[keyIndex].codes[0])) {
                abort = false;
                mRepeatKeyIndex = keyIndex;
            }
        }
        if (abort) {
            mHandler.removeMessages(MSG_REPEAT);
        }
        mAbortKey = abort;

        setBackground(Theme.getInstance().getKeyboardBackground());
    }

    /**
     * Returns the current keyboard being displayed by this view.
     *
     * @return the currently attached keyboard
     * @see #setKeyboard(Keyboard)
     */
    public Keyboard getKeyboard() {
        return mKeyboard;
    }

    /**
     * Enables or disables the key feedback popup. This is a popup that shows a magnified
     * version of the depressed key. By default the preview is enabled.
     *
     * @param previewEnabled whether or not to enable the key feedback popup
     * @see #isPreviewEnabled()
     */
    public void setPreviewEnabled(boolean previewEnabled) {
        mShowTenKeyPreview = previewEnabled;
    }

    /**
     * Returns the root parent has the enabled state of the key feedback popup.
     *
     * @return whether or not the key feedback popup is enabled
     * @see #setTenKeyPreviewEnabled(boolean)
     */
    public boolean isParentTenKeyPreviewEnabled() {
        if ((mPopupParent != null) && (mPopupParent != this)
                && (mPopupParent instanceof KeyboardView)) {
            return ((KeyboardView) mPopupParent).isParentTenKeyPreviewEnabled();
        } else {
            return mShowTenKeyPreview;
        }
    }

    public void onClick(View v) {
    }

    private CharSequence adjustCase(CharSequence label) {
        return label;
    }

    @Override
    public void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (mKeyboard == null) {
            setMeasuredDimension(mPaddingLeft + mPaddingRight, mPaddingTop + mPaddingBottom);
        } else {
            int width = mKeyboard.getTotalWidth() + mPaddingLeft + mPaddingRight;
            if (MeasureSpec.getSize(widthMeasureSpec) < width + 10) {
                width = MeasureSpec.getSize(widthMeasureSpec);
            }
            setMeasuredDimension(width, mKeyboard.getHeight() + mPaddingTop + mPaddingBottom);
        }
    }

    /**
     * Compute the average distance between adjacent keys (horizontally and vertically)
     * and square it to get the proximity threshold. We use a square here and in computing
     * the touch distance from a key's center to avoid taking a square root.
     *
     * @param keyboard
     */
    private void computeProximityThreshold(Keyboard keyboard) {
        if (keyboard == null) return;
        final Key[] keys = mKeys;
        if (keys == null) return;
        int length = keys.length;
        int dimensionSum = 0;
        for (int i = 0; i < length; i++) {
            Key key = keys[i];
            dimensionSum += Math.min(key.width, key.height) + key.gap;
        }
        if (dimensionSum < 0 || length == 0) return;
        mProximityThreshold = (int) (dimensionSum * 1.4d / length);
        mProximityThreshold *= mProximityThreshold;
    }

    @Override
    public void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        mBuffer = null;
    }

    @Override
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (mDrawPending || mBuffer == null || mKeyboardChanged) {
            onBufferDraw();
        }
        canvas.drawBitmap(mBuffer, 0, 0, null);
    }

    private void onBufferDraw() {
        boolean isBufferNull = (mBuffer == null);
        if (isBufferNull || mKeyboardChanged) {
            if (isBufferNull || mKeyboardChanged &&
                    (mBuffer.getWidth() != getWidth() || mBuffer.getHeight() != getHeight())) {
                final int width = Math.max(1, getWidth());
                final int height = Math.max(1, getHeight());
                mBuffer = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                mCanvas = new Canvas(mBuffer);
            }
            invalidateAllKeys();
            mKeyboardChanged = false;
        }
        final Canvas canvas = mCanvas;
        if (mKeyboard == null) return;

        canvas.save();
        canvas.clipRect(mDirtyRect);

        final Paint paint = mPaint;
        final Rect clipRegion = mClipRegion;
        final Rect padding = mPadding;
        final int kbdPaddingLeft = mPaddingLeft;
        final int kbdPaddingTop = mPaddingTop;
        final Key[] keys = mKeys;
        final Key invalidKey = mInvalidatedKey;

        boolean drawSingleKey = false;
        if (invalidKey != null && canvas.getClipBounds(clipRegion)) {
            if (invalidKey.x + kbdPaddingLeft - 1 <= clipRegion.left &&
                    invalidKey.y + kbdPaddingTop - 1 <= clipRegion.top &&
                    invalidKey.x + invalidKey.width + kbdPaddingLeft + 1 >= clipRegion.right &&
                    invalidKey.y + invalidKey.height + kbdPaddingTop + 1 >= clipRegion.bottom) {
                drawSingleKey = true;
            }
        }
        canvas.drawColor(0x00000000, PorterDuff.Mode.CLEAR);
        final int keyCount = keys.length;
        for (int i = 0; i < keyCount; i++) {
            final Key key = keys[i];
            if (drawSingleKey && invalidKey != key) {
                continue;
            }

            Theme theme = Theme.getInstance();
            Drawable keyBackgroundDrawable = theme.getKeyBackgroundDrawable();
            Typeface typeFace = theme.getTypeface();
            ColorStateList keyTextColor = theme.getKeyTextColor();
            if (key.codes[0] == KEYCODE_QWERTY_ENTER) {
                keyBackgroundDrawable = theme.getKeyEnterBackgroundDrawable();
                keyTextColor = theme.getKeyEnterTextColor();
            }

            int[] drawableState = key.getCurrentDrawableState();
            paint.setTypeface(typeFace);
            paint.setColor(keyTextColor.getColorForState(drawableState, keyTextColor.getDefaultColor()));
            keyBackgroundDrawable.setState(drawableState);

            String label = key.label == null ? null : adjustCase(key.label).toString();

            final Rect bounds = keyBackgroundDrawable.getBounds();
            if (key.width != bounds.right ||
                    key.height != bounds.bottom) {
                keyBackgroundDrawable.setBounds(0, 0, key.width, key.height);
            }
            canvas.translate(key.x + kbdPaddingLeft, key.y + kbdPaddingTop);
            keyBackgroundDrawable.draw(canvas);

            if (label != null) {
                /* Consider the case where line feed code is included in the set label (in case of multiple lines) */
                /* If a line feed code is included in a character string, separate each line with a String type array. */
                String[] lines = label.split("\n");

                paint.setTextSize(key.textSize);
                paint.setShadowLayer((float) mShadowRadius, 0, 0, mShadowColor);

                /* Calculates the drawing position assuming one or two lines and draws */
                for (int o = 0; o < lines.length; o++) {
                    /* Coefficients prepared assuming one or two rows */
                    double coefficient1 = (o * (lines.length - 1)) - 0.5d; /* up or down */
                    double coefficient2 = (o * (lines.length - 1)) * padding.top; /* padding */

                    double x = (key.width - padding.left - padding.right) / 2 + padding.left;
                    /* Find center coordinates, shift by text size sentence, and give padding between characters */
                    double y = (key.height - padding.top - padding.bottom) / 2
                            + (paint.getTextSize() - paint.descent()) / 2 + padding.top +
                            ((lines.length - 1) * coefficient1) * key.textSize + coefficient2;

                    if (lines.length == 1) {
                        y = key.baselineMain;
                    } else if (lines.length == 2) {
                        y = (o == 0) ? key.baseline1 : key.baseline2;
                    }

                    canvas.drawText(lines[o],
                            /* X coordinate calculation is an existing calculation of OpenWnn */
                            (float) x,
                            /* Y coordinate calculation is implemented independently */
                            (float) y,
                            paint);
                }
                paint.setShadowLayer(0, 0, 0, 0);
            } else if (key.icon != null) {
                int drawableX;
                int drawableY;
                int iconSize = Theme.getInstance().getKeyIconSize();
                drawableX = (key.width - padding.left - padding.right - iconSize) / 2 + padding.left;
                drawableY = (key.height - padding.top - padding.bottom - iconSize) / 2 + padding.top;

                canvas.translate(drawableX, drawableY);
                key.icon.setBounds(0, 0, iconSize, iconSize);
                if (key.icon instanceof StateListDrawable) {
                    key.icon.setState(key.getCurrentDrawableState());
                } else {
                    key.icon.setAlpha(key.isDisablePressKey ? ICON_DISABLED_ALPHA : ICON_ENABLED_ALPHA);
                }
                key.icon.draw(canvas);
                canvas.translate(-drawableX, -drawableY);
            }
            canvas.translate(-key.x - kbdPaddingLeft, -key.y - kbdPaddingTop);
        }
        mInvalidatedKey = null;

        mDrawPending = false;
        mDirtyRect.setEmpty();
        canvas.restore();
    }

    private int getKeyIndices(int x, int y) {
        final Key[] keys = mKeys;
        int primaryIndex = NOT_A_KEY;
        java.util.Arrays.fill(mDistances, Integer.MAX_VALUE);
        int [] nearestKeyIndices = mKeyboard.getNearestKeys(x, y);
        final int keyCount = nearestKeyIndices.length;
        for (int i = 0; i < keyCount; i++) {
            final Key key = keys[nearestKeyIndices[i]];
            boolean isInside = key.isInside(x,y);
            if (isInside) {
                primaryIndex = nearestKeyIndices[i];
            }
        }
        return primaryIndex;
    }

    private void detectAndSendKey(int index, int x, int y, long eventTime) {
        if (index != NOT_A_KEY && index < mKeys.length) {
            final Key key = mKeys[index];

            if (key.isDisablePressKey) {
                return;
            }

            if (key.text != null) {
                mKeyboardActionListener.onText(key.text);
                mKeyboardActionListener.onRelease(NOT_A_KEY);
            } else {
                int code = key.codes[0];
                int[] codes = new int[MAX_NEARBY_KEYS];
                Arrays.fill(codes, NOT_A_KEY);
                getKeyIndices(x, y);
                if (mInMultiTap) {
                    if (mTapCount != -1) {
                        mKeyboardActionListener.onKey(Keyboard.KEYCODE_DELETE, KEY_DELETE);
                    } else {
                        mTapCount = 0;
                    }
                    code = key.codes[mTapCount];
                }
                if (!(code == DefaultSoftKeyboardJAJP.KEYCODE_KEYBOARD_SWITCH && !OpenWnn.getCurrentIme().isEnableTouchLanguageSwitchField())) {
                    mKeyboardActionListener.onKey(code, codes);
                    mKeyboardActionListener.onRelease(code);
                }
            }
            mLastSentIndex = index;
            mLastTapTime = eventTime;
        }
    }

    /**
     * Detects key flick actions and notifies onKey.
     * Method extended from existing method detectAndSendKey
     *
     * @param column: Consonant number
     * @param index:  Vowel number
     */
    private void detectAndSendKey(int column, int index) {
        if (column != NOT_A_KEY && column < mKeys.length) {
            final Key key = mKeys[column];
            if (key.isDisablePressKey) {
                return;
            }
            if (key.text != null) {
                mKeyboardActionListener.onText(key.text);
                mKeyboardActionListener.onRelease(NOT_A_KEY);
            } else {
                int code = key.codes[0];
                int[] codes = new int[MAX_NEARBY_KEYS];
                Arrays.fill(codes, NOT_A_KEY);
                mKeyboardActionListener.onKey(code, index);
                mKeyboardActionListener.onRelease(code);
            }
        }
    }

    /**
     * Get a character string to be displayed in the preview for numeric keys.
     * Find the key pressed and the center, right, left, top, bottom and each
     * from JP_FULL_HIRAGANA_FLICK_TABLE.
     *
     * @param key      Key pressed
     * @param location Key preview upper / lower / left / right definition values
     */
    private String getTenKeyPreviewText(Key key, int location) {
        /* Convert the key code to the table index and send the toggle event with the table index */
        String[][] cycleTable = DefaultSoftKeyboardJAJP.JP_FULL_HIRAGANA_FLICK_TABLE;
        if (cycleTable == null) {
            return "";
        } else {
            int column = DefaultSoftKeyboardJAJP.getTableIndex(key.codes[0]);
            if (location >= cycleTable[column].length) {
                return cycleTable[0][0];
            }
            return cycleTable[column][location];
        }
    }

    /**
     * Show keyboard preview
     *
     * @param keyIndex Key index of display keyboard.
     * @param isNokey  If true, delete key preview, if false, display key preview.
     */
    private void showPreview(int keyIndex, boolean isNokey) {

        if (keyIndex >= mKeys.length || keyIndex < 0 || isNokey) {
            /* Hide preview */
            showNormalPreview(NOT_A_KEY);
            showTenKeyPreview(NOT_A_KEY);
            return;
        }

        Key key = mKeys[keyIndex];
        int code = key.codes[0];

        /* tenkeyboard's each codes */
        ArrayList<Integer> tenKeyList = new ArrayList<>();
        tenKeyList.add(DefaultSoftKeyboard.KEYCODE_JP12_0);
        tenKeyList.add(DefaultSoftKeyboard.KEYCODE_JP12_1);
        tenKeyList.add(DefaultSoftKeyboard.KEYCODE_JP12_2);
        tenKeyList.add(DefaultSoftKeyboard.KEYCODE_JP12_3);
        tenKeyList.add(DefaultSoftKeyboard.KEYCODE_JP12_4);
        tenKeyList.add(DefaultSoftKeyboard.KEYCODE_JP12_5);
        tenKeyList.add(DefaultSoftKeyboard.KEYCODE_JP12_6);
        tenKeyList.add(DefaultSoftKeyboard.KEYCODE_JP12_7);
        tenKeyList.add(DefaultSoftKeyboard.KEYCODE_JP12_8);
        tenKeyList.add(DefaultSoftKeyboard.KEYCODE_JP12_9);
        tenKeyList.add(DefaultSoftKeyboard.KEYCODE_JP12_SHARP);

        if (tenKeyList.contains(code)) {
            /* tenkey mode */
            showTenKeyPreview(keyIndex);
        } else {
            /* normal mode (50 sounds or symbol) */
            showNormalPreview(keyIndex);
        }
    }

    /**
     * Dismiss keyboard preview
     */
    private void dismissPreview() {
        if (mTenKeyPreviewPopup != null) {
            mTenKeyPreviewPopup.dismiss();
        }
        return;
    }

    /**
     * Show tenkeyboard preview
     *
     * @param keyIndex
     */
    private void showTenKeyPreview(int keyIndex) {
        int oldKeyIndex = mCurrentTenKeyIndex;
        final PopupWindow previewPopup = mTenKeyPreviewPopup;

        mCurrentTenKeyIndex = keyIndex;
        final Key[] keys = mKeys;
        if (oldKeyIndex != mCurrentTenKeyIndex) {
            if (oldKeyIndex != NOT_A_KEY && keys.length > oldKeyIndex) {
                keys[oldKeyIndex].onReleased(mCurrentTenKeyIndex == NOT_A_KEY);
                invalidateKey(oldKeyIndex);
            }
            if (mCurrentTenKeyIndex != NOT_A_KEY && keys.length > mCurrentTenKeyIndex) {
                keys[mCurrentTenKeyIndex].onPressed();
                invalidateKey(mCurrentTenKeyIndex);
            }
        }

        if (oldKeyIndex == mCurrentTenKeyIndex || !mShowTenKeyPreview || !isParentTenKeyPreviewEnabled()) {
            return;
        }

        mHandler.removeMessages(MSG_SHOW_TENKEY_PREVIEW);
        if (keyIndex == NOT_A_KEY) {
            if (previewPopup.isShowing()) {
                mHandler.sendMessageDelayed(mHandler.obtainMessage(MSG_REMOVE_TENKEY_PREVIEW), DELAY_AFTER_PREVIEW);
            }
            return;
        }

        if (previewPopup.isShowing() && mTenKeyPreviewText.getVisibility() == VISIBLE) {
            showTenKey(keyIndex);
        } else {
            mHandler.sendMessageDelayed(mHandler.obtainMessage(MSG_SHOW_TENKEY_PREVIEW, keyIndex, 0), DELAY_BEFORE_PREVIEW);
        }
    }

    /**
     * Show 50 sounds keyboard or symbol keyboard preview.
     *
     * @param keyIndex Key index of display keyboard.
     */
    private void showNormalPreview(int keyIndex) {
        int oldKeyIndex = mCurrentKeyIndex;

        mCurrentKeyIndex = keyIndex;
        final Key[] keys = mKeys;
        if (oldKeyIndex != NOT_A_KEY && keys.length > oldKeyIndex) {
            keys[oldKeyIndex].onReleased(mCurrentKeyIndex == NOT_A_KEY);
            invalidateKey(oldKeyIndex);
        }
        if (mCurrentKeyIndex != NOT_A_KEY && keys.length > mCurrentKeyIndex) {
            keys[mCurrentKeyIndex].onPressed();
            invalidateKey(mCurrentKeyIndex);
        }
        return;
    }

    /**
     * Requests a redraw of the entire keyboard. Calling {@link #invalidate} is not sufficient
     * because the keyboard renders the keys to an off-screen buffer and an invalidate() only
     * draws the cached buffer.
     *
     * @see #invalidateKey(int)
     */
    private void showTenKey(final int keyIndex) {
        final PopupWindow previewPopup = mTenKeyPreviewPopup;
        final Key[] keys = mKeys;
        if (keyIndex < 0 || keyIndex >= mKeys.length) return;
        Key key = keys[keyIndex];

        /* Each Preview Text Settings */
        setTenKeyPreviewTextWidth(key.width);
        setTenKeyPreviewText(key);

        mTenKeyPreviewText.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        int popupWidth = Math.max(mTenKeyPreviewText.getMeasuredWidth(), key.width + mTenKeyPreviewText.getPaddingLeft() + mTenKeyPreviewText.getPaddingRight());
        final int popupHeight = mTenKeyPreviewText.getMeasuredHeight();

        LayoutParams lp = mTenKeyPreviewText.getLayoutParams();
        if (lp != null) {
            lp.width = popupWidth;
            lp.height = popupHeight;
        }

        /* Existing processing */
        if (!mPreviewCentered) {
            mPopupPreviewX = key.x - (Math.abs(popupWidth - key.width) / 2);
            mPopupPreviewY = key.y - popupHeight + mPreviewOffset;
        }
        mPopupPreviewY = mPopupPreviewY + 20;
        mHandler.removeMessages(MSG_REMOVE_TENKEY_PREVIEW);
        if (mOffsetInWindow == null) {
            mOffsetInWindow = new int[2];
            getLocationInWindow(mOffsetInWindow);
            int[] mWindowLocation = new int[2];
            getLocationOnScreen(mWindowLocation);
            mWindowY = mWindowLocation[1];
        }
        mPopupPreviewX += mOffsetInWindow[0];
        mPopupPreviewY += mOffsetInWindow[1];

        if (mPopupPreviewY + mWindowY < 0) {
            if (key.x + key.width <= getWidth() / 2) {
                mPopupPreviewX += (int) (key.width * 2.5);
            } else {
                mPopupPreviewX -= (int) (key.width * 2.5);
            }
            mPopupPreviewY += popupHeight;
        }

        if (previewPopup.isShowing()) {
            previewPopup.update(mPopupPreviewX, mPopupPreviewY,
                    popupWidth, popupHeight);
        } else {
            previewPopup.setWidth(popupWidth);
            previewPopup.setHeight(popupHeight);
            previewPopup.showAtLocation(mPopupParent, Gravity.NO_GRAVITY, mPopupPreviewX, mPopupPreviewY);
        }
        mTenKeyPreviewText.setVisibility(VISIBLE);
    }

    /**
     * Set the width of each TextView in the key preview.
     * The width of the TextView is 1/3 of the width of the preview or the pressed key.
     *
     * @param keyWidth width of the preview or the pressed key.
     */
    private void setTenKeyPreviewTextWidth(int keyWidth) {

        int width = keyWidth / 3;

        mTenKeyCenterPreviewText.setWidth(width);
        mTenKeyLeftPreviewText.setWidth(width);
        mTenKeyRightPreviewText.setWidth(width);
        mTenKeyTopPreviewText.setWidth(width);
        mTenKeyBottomPreviewText.setWidth(width);
        return;
    }

    /**
     * Set the character string in the key preview.
     * Determine the consonant of the character string to be displayed from the pressed key,
     * and store the character string of each vowel in the order of middle, left, top, right, bottom.
     *
     * @param key the pressed key.
     */
    private void setTenKeyPreviewText(Key key) {
        setupKeyView(key, FLICK_TOP_NUMBER, mTenKeyTopPreviewText);
        setupKeyView(key, FLICK_CENTER_NUMBER, mTenKeyCenterPreviewText);
        setupKeyView(key, FLICK_LEFT_NUMBER, mTenKeyLeftPreviewText);
        setupKeyView(key, FLICK_RIGHT_NUMBER, mTenKeyRightPreviewText);
        setupKeyView(key, FLICK_BOTTOM_NUMBER, mTenKeyBottomPreviewText);
    }

    private void setupKeyView(Key key, int location, TextView textView) {
        String text = getTenKeyPreviewText(key, location);
        textView.setText(text);
        if (TextUtils.isEmpty(text)) {
            textView.setVisibility(INVISIBLE);
        } else {
            textView.setVisibility(VISIBLE);
        }
    }

    /**
     * Requests a redraw of the entire keyboard. Calling {@link #invalidate} is not sufficient
     * because the keyboard renders the keys to an off-screen buffer and an invalidate() only
     * draws the cached buffer.
     *
     * @see #invalidateKey(int)
     */
    public void invalidateAllKeys() {
        mDirtyRect.union(0, 0, getWidth(), getHeight());
        mDrawPending = true;
        invalidate();
    }

    /**
     * Invalidates a key so that it will be redrawn on the next repaint. Use this method if only
     * one key is changing it's content. Any changes that affect the position or size of the key
     * may not be honored.
     *
     * @param keyIndex the index of the key in the attached {@link Keyboard}.
     * @see #invalidateAllKeys
     */
    public void invalidateKey(int keyIndex) {
        if (mKeys == null) return;
        if (keyIndex < 0 || keyIndex >= mKeys.length) {
            return;
        }
        final Key key = mKeys[keyIndex];
        mInvalidatedKey = key;
        mDirtyRect.union(key.x + mPaddingLeft, key.y + mPaddingTop,
                key.x + key.width + mPaddingLeft, key.y + key.height + mPaddingTop);
        onBufferDraw();
        invalidate(key.x + mPaddingLeft, key.y + mPaddingTop,
                key.x + key.width + mPaddingLeft, key.y + key.height + mPaddingTop);
    }

    private boolean openPopupIfRequired(MotionEvent me) {
        if (mPopupLayout == 0) {
            return false;
        }
        if (mCurrentKey < 0 || mCurrentKey >= mKeys.length) {
            return false;
        }

        Key popupKey = mKeys[mCurrentKey];
        boolean result = onLongPress(popupKey);
        if (result) {
            mAbortKey = true;
            showPreview(mCurrentKeyIndex, false);
        }
        return result;
    }

    /**
     * Called when a key is long pressed. By default this will open any popup keyboard associated
     * with this key through the attributes popupLayout and popupCharacters.
     *
     * @param popupKey the key that was long pressed
     * @return true if the long press is handled, false otherwise. Subclasses should call the
     * method on the base class if the subclass doesn't wish to handle the call.
     */
    protected boolean onLongPress(Key popupKey) {
        if (mKeyboardActionListener.onLongPress(popupKey)) {
            return true;
        }
        int popupKeyboardId = popupKey.popupResId;
        if (popupKeyboardId != 0) {
            return true;
        }
        return false;
    }

    /**
     * Updates a single key state. It may be enabled/disabled
     * @param keycode - the keycode of the key to be updated
     * @param enabled - true-enabled, false-disabled
     */
    public final void updateKeyState(final int keycode, final boolean enabled) {
        Log.d(TAG, "updateKeyState(try to find) : keycode = " + keycode + " enabled = " + enabled);
        for (int i = 0; i < mKeys.length; i++) {
            if (mKeys[i].codes[0] == keycode) {
                Log.d(TAG, "updateKeyState (found): keycode = " + keycode + " enabled = " + enabled);
                mKeys[i].isDisablePressKey = !enabled;
                invalidateKey(i);
                return;
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent me) {
        final int pointerCount = me.getPointerCount();
        final int action = me.getAction();
        boolean result = false;
        final long now = me.getEventTime();
        final boolean isPointerCountOne = (pointerCount == 1);

        if (pointerCount != mOldPointerCount) {
            if (isPointerCountOne) {
                MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN,
                        me.getX(), me.getY(), me.getMetaState());
                result = onModifiedTouchEvent(down, false);
                down.recycle();
                if (action == MotionEvent.ACTION_UP) {
                    result = onModifiedTouchEvent(me, true);
                }
            } else {
                MotionEvent up = MotionEvent.obtain(now, now, MotionEvent.ACTION_UP,
                        (float) mOldPointerX, (float) mOldPointerY, me.getMetaState());
                result = onModifiedTouchEvent(up, true);
                up.recycle();
            }
        } else {
            if (isPointerCountOne) {
                result = onModifiedTouchEvent(me, false);
                mOldPointerX = me.getX();
                mOldPointerY = me.getY();
            } else {
                result = true;
            }
        }
        mOldPointerCount = pointerCount;

        return result;
    }

    private boolean onModifiedTouchEvent(MotionEvent me, boolean possiblePoly) {
        int touchX = (int) me.getX() - mPaddingLeft;
        int touchY = (int) me.getY() + mVerticalCorrection - mPaddingTop;
        final int action = me.getAction();
        final long eventTime = me.getEventTime();
        int keyIndex = getKeyIndices(touchX, touchY);

        mPossiblePoly = possiblePoly;

        /* Dismiss keyboard switch popup view */
        if (mKeybaordSwitchPopup != null && mKeybaordSwitchPopup.isShowing()) {
            mKeybaordSwitchPopup.dismiss();
            return false;
        }

        if (action == MotionEvent.ACTION_DOWN) mSwipeTracker.clear();

        if (mAbortKey
                && action != MotionEvent.ACTION_DOWN && action != MotionEvent.ACTION_CANCEL) {
            return true;
        }

        mGestureDetector.onTouchEvent(me);

        switch (action) {
            case MotionEvent.ACTION_DOWN:
                removeMessages();
                mHandler.sendMessage(mHandler.obtainMessage(MSG_REMOVE_TENKEY_PREVIEW));
                if (keyIndex < 0) {
                    return false;
                }

                if (isDisablePressKey(mKeys[keyIndex])) {
                    mSoundManager.playKeyError();
                    return true;
                } else {
                    mSoundManager.playKeyDown();
                }

                mAbortKey = false;
                mStartX = touchX;
                mStartY = touchY;
                mLastCodeX = touchX;
                mLastCodeY = touchY;
                mLastKeyTime = 0;
                mCurrentKeyTime = 0;
                mLastKey = NOT_A_KEY;
                mCurrentKey = keyIndex;
                mDownKey = keyIndex;
                mDownTime = me.getEventTime();
                mLastMoveTime = mDownTime;
                checkMultiTap(eventTime, keyIndex);
                mKeyboardActionListener.onPress(keyIndex != NOT_A_KEY ?
                        mKeys[keyIndex].codes[0] : 0);
                if (mCurrentKey >= 0 && mKeys[mCurrentKey].repeatable) {
                    mRepeatKeyIndex = mCurrentKey;
                    Message msg = mHandler.obtainMessage(MSG_REPEAT);
                    mHandler.sendMessageDelayed(msg, REPEAT_START_DELAY);
                    repeatKey();
                    if (mAbortKey) {
                        mRepeatKeyIndex = NOT_A_KEY;
                        break;
                    }
                }
                if (mCurrentKey != NOT_A_KEY) {
                    Message msg = mHandler.obtainMessage(MSG_LONGPRESS, me);
                    mHandler.sendMessageDelayed(msg, LONGPRESS_TIMEOUT);
                }
                showPreview(keyIndex, false);
                break;

            case MotionEvent.ACTION_MOVE:
                break;

            case MotionEvent.ACTION_UP:
                removeMessages();
                if (mTenKeyPreviewPopup != null && mTenKeyPreviewPopup.isShowing()) {
                    if (computeSwipeDirection()) {
                        showPreview(keyIndex, true);
                        return true;
                    }
                }
                /* Dismiss keypreview */
                showPreview(keyIndex, true);
                if (keyIndex < 0) {
                    return false;
                }

                if (keyIndex == mCurrentKey || keyIndex == mCurrentTenKeyIndex) {
                    mCurrentKeyTime += eventTime - mLastMoveTime;
                } else {
                    resetMultiTap();
                    mLastKey = mCurrentKey;
                    mLastKeyTime = mCurrentKeyTime + eventTime - mLastMoveTime;
                    mCurrentKey = keyIndex;
                    mCurrentKeyTime = 0;
                }
                if (mCurrentKeyTime < mLastKeyTime && mCurrentKeyTime < DEBOUNCE_TIME
                        && mLastKey != NOT_A_KEY) {
                    mCurrentKey = mLastKey;
                    touchX = mLastCodeX;
                    touchY = mLastCodeY;
                }

                Arrays.fill(mKeyIndices, NOT_A_KEY);
                if (mRepeatKeyIndex == NOT_A_KEY && !mAbortKey && !mKeys[keyIndex].isDisablePressKey) {
                    detectAndSendKey(mCurrentKey, touchX, touchY, eventTime);
                }
                invalidateKey(keyIndex);
                mRepeatKeyIndex = NOT_A_KEY;
                break;
            case MotionEvent.ACTION_CANCEL:
                removeMessages();
                mHandler.sendMessage(mHandler.obtainMessage(MSG_REMOVE_TENKEY_PREVIEW));

                mAbortKey = true;
                /* Dismiss keypreview */
                showPreview(keyIndex, true);
                invalidateKey(mCurrentKey);
                break;
        }
        mLastX = touchX;
        mLastY = touchY;
        return true;
    }

    private boolean isDisablePressKey(Key key) {
        return key.isDisablePressKey;
    }

    private boolean repeatKey() {
        Key key = mKeys[mRepeatKeyIndex];
        detectAndSendKey(mCurrentKey, key.x, key.y, mLastTapTime);
        return true;
    }

    private boolean computeSwipeDirection() {
        boolean result = false;
        final double absX = Math.abs(mSwipeTracker.mDistX);
        final double absY = Math.abs(mSwipeTracker.mDistY);

        if (mSwipeTracker.mDistX < 0 && absY < absX) {
            swipeRight();
            result = true;
        } else if (mSwipeTracker.mDistX > 0 && absY < absX) {
            swipeLeft();
            result = true;
        } else if (mSwipeTracker.mDistY > 0 && absX < absY) {
            swipeUp();
            result = true;
        } else if (mSwipeTracker.mDistY < 0 && absX < absY) {
            swipeDown();
            result = true;
        }
        mSwipeTracker.clear();
        return result;
    }

    protected void swipeRight() {
        detectAndSendKey(mDownKey, FLICK_RIGHT_NUMBER);
        mKeyboardActionListener.swipeRight();
    }

    protected void swipeLeft() {
        detectAndSendKey(mDownKey, FLICK_LEFT_NUMBER);
        mKeyboardActionListener.swipeLeft();
    }

    protected void swipeUp() {
        detectAndSendKey(mDownKey, FLICK_TOP_NUMBER);
        mKeyboardActionListener.swipeUp();
    }

    protected void swipeDown() {
        detectAndSendKey(mDownKey, FLICK_BOTTOM_NUMBER);
        mKeyboardActionListener.swipeDown();
    }

    public void closing() {
        removeMessages();

        /* Dismiss keyboard switch popup view */
        if (mKeybaordSwitchPopup != null && mKeybaordSwitchPopup.isShowing()) {
            mKeybaordSwitchPopup.dismiss();
        }

        mBuffer = null;
        mCanvas = null;
    }

    private void removeMessages() {
        mHandler.removeMessages(MSG_REPEAT);
        mHandler.removeMessages(MSG_LONGPRESS);
        mHandler.removeMessages(MSG_SHOW_TENKEY_PREVIEW);
    }

    private void resetMultiTap() {
        mLastSentIndex = NOT_A_KEY;
        mTapCount = 0;
        mLastTapTime = -1;
        mInMultiTap = false;
    }

    private void checkMultiTap(long eventTime, int keyIndex) {
        if (keyIndex == NOT_A_KEY) return;
        Key key = mKeys[keyIndex];
        if (key.codes.length > 1) {
            mInMultiTap = true;
            if (eventTime < mLastTapTime + MULTITAP_INTERVAL
                    && keyIndex == mLastSentIndex) {
                mTapCount = (mTapCount + 1) % key.codes.length;
                return;
            } else {
                mTapCount = -1;
                return;
            }
        }
        if (eventTime > mLastTapTime + MULTITAP_INTERVAL || keyIndex != mLastSentIndex) {
            resetMultiTap();
        }
    }

    private static class SwipeTracker {
        double mDistX;
        double mDistY;

        public void clear() {
            mDistX = 0;
            mDistY = 0;
        }

        public void addMovement(double distX, double distY) {
            mDistX += distX;
            mDistY += distY;
        }
    }

    /**
     * Clear window info.
     */
    public void clearWindowInfo() {
        mOffsetInWindow = null;
    }

    /**
     * Get keyboard switch popup view.
     *
     * @return Keyboard switch popup view.
     */
    public PopupWindow getKeybaordSwitchPopup() {
        return mKeybaordSwitchPopup;
    }
}
