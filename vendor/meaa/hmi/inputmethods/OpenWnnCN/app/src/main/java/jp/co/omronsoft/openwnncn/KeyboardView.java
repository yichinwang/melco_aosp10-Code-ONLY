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

package jp.co.omronsoft.openwnncn;

import android.content.Context;
import android.content.Intent;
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
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.preference.PreferenceManager;
import androidx.core.app.ActivityOptionsCompat;
import android.util.AttributeSet;
import android.util.Log;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.RadioButton;

import java.util.Arrays;
import java.util.List;

import jp.co.omronsoft.openwnncn.Keyboard.Key;
import jp.co.omronsoft.openwnncn.ZHCN.DefaultSoftKeyboardZHCN;
import jp.co.omronsoft.openwnncn.settings.Settings;
import jp.co.omronsoft.openwnncn.settings.SettingsKeyboardActivity;
import jp.co.omronsoft.openwnncn.theme.Theme;

import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYBOARD_TYPE_HANDWRITING;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYBOARD_TYPE_QWERTY;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYCODE_GLOBE;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYCODE_QWERTY_ENTER;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYCODE_SWITCH_CN;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYCODE_SWITCH_EN;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYCODE_SWITCH_HANDWRITING;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.LANG_CN;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.LANG_EN;
import static jp.co.omronsoft.openwnncn.Keyboard.ICON_DISABLED_ALPHA;
import static jp.co.omronsoft.openwnncn.Keyboard.ICON_ENABLED_ALPHA;

/**
 * A view that renders a virtual {@link Keyboard}. It handles rendering of keys and
 * detecting key presses and touch movements.
 */
public class KeyboardView extends View implements View.OnClickListener {

    private static final String TAG = KeyboardView.class.getSimpleName();
    private static final double LANGUAGE_POPUP_WINDOW_OFFSET_COEF = 1.04;

    /**
     * Listener for virtual keyboard events.
     */
    public interface OnKeyboardActionListener {

        /**
         * Called when the user presses a key. This is sent before the {@link #onKey} is called.
         * For keys that repeat, this is only called once.
         * @param primaryCode the unicode of the key being pressed. If the touch is not on a valid
         * key, the value will be zero.
         */
        void onPress(int primaryCode);

        /**
         * Called when the user releases a key. This is sent after the {@link #onKey} is called.
         * For keys that repeat, this is only called once.
         * @param primaryCode the code of the key that was released
         */
        void onRelease(int primaryCode);

        /**
         * Send a key press to the listener.
         * @param primaryCode this is the key that was pressed
         * @param keyCodes the codes for all the possible alternative keys
         * with the primary code being the first. If the primary key code is
         * a single character such as an alphabet or number or symbol, the alternatives
         * will include other characters that may be on the same key or adjacent keys.
         * These codes are useful to correct for accidental presses of a key adjacent to
         * the intended key.
         */
        void onKey(int primaryCode, int[] keyCodes);

        /**
         * Send a key flick to the listener for ten keyboard.
         * @param primaryCode this is the key that was pressed
         * @param index the index is subscript of table .
         */
        void onKey(int primaryCode, int index);

        /**
         * Send a key long-press to the listener.
         * @param primaryCode this is the key that was pressed
         * @param keyCodes the codes for all the possible alternative keys
         * with the primary code being the first. If the primary key code is
         * a single character such as an alphabet or number or symbol, the alternatives
         * will include other characters that may be on the same key or adjacent keys.
         * These codes are useful to correct for accidental presses of a key adjacent to
         * the intended key.
         */
        void onKeyLongPress(int primaryCode, int[] keyCodes);

        /**
         * Sends a sequence of characters to the listener.
         * @param text the sequence of characters to be displayed.
         */
        void onText(CharSequence text);
    }

    private static final int NOT_A_KEY = -1;
    private static final int[] KEY_DELETE = { Keyboard.KEYCODE_DELETE };

    private Keyboard mKeyboard;
    private int mCurrentKeyIndex = NOT_A_KEY;
    private float mShadowRadius;
    private int mShadowColor;

    private Key[] mKeys;

    /** Listener for {@link OnKeyboardActionListener}. */
    private OnKeyboardActionListener mKeyboardActionListener;

    private static final int MSG_REPEAT = 3;
    private static final int MSG_LONGPRESS = 4;

    private static final int DEBOUNCE_TIME = 70;

    private int mVerticalCorrection;
    private int mProximityThreshold;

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
    private boolean mAbortKey;
    private Key mInvalidatedKey;
    private Rect mClipRegion = new Rect(0, 0, 0, 0);
    private boolean mPossiblePoly;
    private SwipeTracker mSwipeTracker = new SwipeTracker();

    private int mOldPointerCount = 1;
    private float mOldPointerX;
    private float mOldPointerY;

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

    private LanguagePopupView mLanguagePopupView;
    /** Popup language selector */
    private PopupWindow mLanguagePopupWindow;

    private Settings mSettings;

    Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_REPEAT:
                    Log.d(TAG, "handleMessage() MSG_REPEAT");
                    if (repeatKey()) {
                        Message repeat = Message.obtain(this, MSG_REPEAT);
                        removeMessages(MSG_REPEAT);
                        sendMessageDelayed(repeat, REPEAT_INTERVAL);
                    }
                    break;
                case MSG_LONGPRESS:
                    Log.d(TAG, "handleMessage() MSG_LONGPRESS");
                    Key key = (Key) msg.obj;
                    mKeyboardActionListener.onKeyLongPress(key.codes[0], key.codes);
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

        /* Numeric keypad layout id */
        int keyTextSize = 0;

        int n = a.getIndexCount();

        for (int i = 0; i < n; i++) {
            int attr = a.getIndex(i);

            if (attr == StyleableLoader.KeyboardView_verticalCorrection) {
                mVerticalCorrection = a.getDimensionPixelOffset(attr, 0);
            } else if (attr == StyleableLoader.KeyboardView_shadowColor) {
                mShadowColor = a.getColor(attr, 0);
            } else if (attr == StyleableLoader.KeyboardView_shadowRadius) {
                mShadowRadius = a.getFloat(attr, 0f);
            }
        }

        a.recycle();
        a = context.obtainStyledAttributes(StyleableLoader.Theme);

        mPaint = new Paint();
        mPaint.setAntiAlias(true);
        mPaint.setTextSize(keyTextSize);
        mPaint.setTextAlign(Align.CENTER);
        mPaint.setAlpha(255);

        mPadding = new Rect(0, 0, 0, 0);

        resetMultiTap();
        initGestureDetector();
        a.recycle();

        initPopoupLanguagePin();
        initPopupLanguage();
    }

    private void initPopoupLanguagePin() {
        ImageView imageView = new ImageView(getContext());
        imageView.setImageResource(hmi.common.resources.R.drawable.keyboard_language_bg_pin);
        FrameLayout frameLayout = new FrameLayout(getContext());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        frameLayout.addView(imageView, params);
    }

    private void initPopupLanguage() {
        LayoutInflater inflater = (LayoutInflater)
                getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mLanguagePopupView = (LanguagePopupView)
                inflater.inflate(R.layout.language_view, null);

        mLanguagePopupWindow = new PopupWindow(mLanguagePopupView,
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mLanguagePopupWindow.setOutsideTouchable(true);
    }

    public void onLanguageSwitchRequested(int currentLanguageMode, int currentKeyboardType) {
        if (dismissLanguagePopup()) {
            return;
        }

        int globeKeyIndex = searchKeyIndex(KEYCODE_GLOBE);
        if (globeKeyIndex == -1) {
            return;
        }
        Key key = mKeys[globeKeyIndex];

        updateCurrentLanguageSelector(currentLanguageMode, currentKeyboardType);
        setKeyboardChangeListener();
        showKeyboardChangePopup(key);
    }

    private void updateCurrentLanguageSelector(int currentLanguage, int currentKeyboardType) {
        LanguagePopupView languagePopupView = (LanguagePopupView) mLanguagePopupWindow.getContentView();

        RadioButton rbChinese = languagePopupView.findViewById(R.id.rbChinese);
        RadioButton rbEnglish = languagePopupView.findViewById(R.id.rbEnglish);
        RadioButton rbChineseHandwriting = languagePopupView.findViewById(R.id.rbChineseHand);

        rbChinese.setEnabled(mSettings.isChineseKeyboardEnabled());
        rbEnglish.setEnabled(mSettings.isEnglishKeyboardEnabled());
        rbChineseHandwriting.setEnabled(mSettings.isChineseHandwritingKeyboardEnabled());

        languagePopupView.updateViewLayout();
        mLanguagePopupWindow.setWidth(languagePopupView.calculateTotalWidth());
        mLanguagePopupWindow.setHeight(languagePopupView.calculateTotalHeight());

        languagePopupView.clearSelection();
        if (currentLanguage == LANG_CN && currentKeyboardType == KEYBOARD_TYPE_QWERTY) {
            rbChinese.setChecked(true);
        } else if (currentLanguage == LANG_CN && currentKeyboardType == KEYBOARD_TYPE_HANDWRITING) {
            rbChineseHandwriting.setChecked(true);
        } else if (currentLanguage == LANG_EN) {
            rbEnglish.setChecked(true);
        }
    }

    private void setKeyboardChangeListener() {
        mLanguagePopupView.setOnSelectedListener(radioBtnId -> {
            if (radioBtnId == R.id.rbChinese) {
                int[] keyCodes = {KEYCODE_SWITCH_CN};
                mKeyboardActionListener.onKey(KEYCODE_SWITCH_CN, keyCodes);
            } else if (radioBtnId == R.id.rbEnglish) {
                int[] keyCodes = {KEYCODE_SWITCH_EN};
                mKeyboardActionListener.onKey(KEYCODE_SWITCH_EN, keyCodes);
            } else if (radioBtnId == R.id.rbChineseHand) {
                int[] keyCodes = {KEYCODE_SWITCH_HANDWRITING};
                mKeyboardActionListener.onKey(KEYCODE_SWITCH_HANDWRITING, keyCodes);
            } else if (radioBtnId == R.id.rbEdit) {
                launchKeyboardLanguagesSettings();
                dismissLanguagePopup();
            }
        });
    }

    private void launchKeyboardLanguagesSettings() {
        Context context = getContext();
        Intent intent = new Intent();
        intent.setClass(context, SettingsKeyboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Bundle bundle = new Bundle();
        bundle.putInt(SettingsKeyboardActivity.KEY_START_SCREEN, SettingsKeyboardActivity.PARAM_START_LANGUAGES_ID);
        intent.putExtras(bundle);
        ActivityOptionsCompat activityOptions = ActivityOptionsCompat.makeCustomAnimation(
                context, hmi.common.resources.R.anim.fade_in,
                hmi.common.resources.R.anim.fade_out);
        context.startActivity(intent, activityOptions.toBundle());
    }

    private void showKeyboardChangePopup(final Key key) {
        WindowInsets windowInsets = getRootWindowInsets();
        int insetLeft = windowInsets.getSystemWindowInsetLeft();
        int insetBottom = windowInsets.getSystemWindowInsetBottom();

        int xOffset = key.width / 5 + insetLeft;

        int yOffset = getBottom() - (int) (LANGUAGE_POPUP_WINDOW_OFFSET_COEF * key.y) + insetBottom;

        mLanguagePopupWindow.showAtLocation(this, Gravity.START | Gravity.BOTTOM, key.x + xOffset, yOffset);
    }

    private boolean dismissLanguagePopup() {
        if (mLanguagePopupWindow.isShowing()) {
            mLanguagePopupWindow.dismiss();
            return true;
        }

        return false;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        mSoundManager = new SoundManager(getContext());
        mSettings = Settings.getInstance(PreferenceManager.getDefaultSharedPreferences(getContext().getApplicationContext()));
    }

    @Override
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        closing();
        mSoundManager.destroy();
        mSettings.releaseInstance();
    }

    private void initGestureDetector() {
        mGestureDetector = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent me1, MotionEvent me2,
                    float velocityX, float velocityY) {
                if (mPossiblePoly) return false;
                mSwipeTracker.computeCurrentVelocity(1000);
                /* The detected speeds in the X-axis direction and the Y-axis direction are compared,
                and furthermore, the +,-values are used to judge the up, down, left, and right swipes.*/
                return false;
            }
        });

        mGestureDetector.setIsLongpressEnabled(false);
    }

    /**
     * Set the {@link OnKeyboardActionListener} object.
     * @param listener  The OnKeyboardActionListener to set.
     */
    public void setOnKeyboardActionListener(OnKeyboardActionListener listener) {
        mKeyboardActionListener = listener;
    }

    /**
     * Attaches a keyboard to this view. The keyboard can be switched at any time and the
     * view will re-layout itself to accommodate the keyboard.
     * @see Keyboard
     * @see #getKeyboard()
     * @param keyboard the keyboard to display in this view
     */
    public void setKeyboard(Keyboard keyboard) {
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

        dismissLanguagePopup();
    }

    /**
     * Returns the current keyboard being displayed by this view.
     * @return the currently attached keyboard
     * @see #setKeyboard(Keyboard)
     */
    public Keyboard getKeyboard() {
        return mKeyboard;
    }

    public void onClick(View v) { }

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
        mProximityThreshold = (int) (dimensionSum * 1.4f / length);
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
        if (mKeyboard == null) return;

        final Canvas canvas = mCanvas;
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
            if(key.codes[0] == KEYCODE_QWERTY_ENTER) {
                keyBackgroundDrawable = theme.getKeyEnterBackgroundDrawable();
                keyTextColor = theme.getKeyEnterTextColor();
            }
            int[] drawableState = key.getCurrentStateArray();
            paint.setTypeface(typeFace);
            paint.setColor(keyTextColor.getColorForState(drawableState, keyTextColor.getDefaultColor()));
            keyBackgroundDrawable.setState(drawableState);

            String label = key.label == null? null : adjustCase(key.label).toString();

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
                paint.setShadowLayer(mShadowRadius, 0, 0, mShadowColor);

                /* Calculates the drawing position assuming one or two lines and draws */
                for (int o = 0; o < lines.length; o++) {
                    /* Coefficients prepared assuming one or two rows */
                    float coefficient1 = (o * (lines.length - 1)) - 0.5f; /* up or down */
                    float coefficient2 = (o * (lines.length - 1)) * padding.top; /* padding */

                    float x = (key.width - padding.left - padding.right) / 2 + padding.left;
                    /* Find center coordinates, shift by text size sentence, and give padding between characters */
                    float y = (key.height - padding.top - padding.bottom) / 2
                            + (paint.getTextSize() - paint.descent()) / 2 + padding.top +
                            ((lines.length - 1) * coefficient1) * key.textSize + coefficient2;

                    if (lines.length == 1) {
                        y = key.baselineMain;
                    } else if (lines.length == 2) {
                        y = (o == 0) ? key.baseline1 : key.baseline2;
                    }

                    canvas.drawText(lines[o],
                            /* X coordinate calculation is an existing calculation of OpenWnn */
                            x,
                            /* Y coordinate calculation is implemented independently */
                            y,
                            paint);
                }
                paint.setShadowLayer(0, 0, 0, 0);
            } else if (key.icon != null) {
                int drawableX;
                int drawableY;
                drawableX = (key.width - padding.left - padding.right
                                - key.icon.getIntrinsicWidth()) / 2 + padding.left;
                drawableY = (key.height - padding.top - padding.bottom
                        - key.icon.getIntrinsicHeight()) / 2 + padding.top;

                canvas.translate(drawableX, drawableY);
                key.icon.setBounds(0, 0,
                        key.icon.getIntrinsicWidth(), key.icon.getIntrinsicHeight());
                if (key.icon instanceof StateListDrawable) {
                    key.icon.setState(key.getCurrentStateArray());
                } else {
                    key.icon.setAlpha(key.isEnabled ? ICON_ENABLED_ALPHA : ICON_DISABLED_ALPHA);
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
                if (!(code == DefaultSoftKeyboardZHCN.KEYCODE_KEYBOARD_SWITCH && !OpenWnn.getCurrentIme().isEnableTouchLanguageSwitchField())) {
                    mKeyboardActionListener.onKey(code, codes);
                    mKeyboardActionListener.onRelease(code);
                }
            }
            mLastSentIndex = index;
            mLastTapTime = eventTime;

            if (key.codes[0] != KEYCODE_GLOBE) {
                dismissLanguagePopup();
            }
        }
    }

    /**
     * Show keyboard preview
     * @param keyIndex    Key index of display keyboard.
     * @param isNokey      If true, delete key preview, if false, display key preview.
     */
    private void showPreview(int keyIndex, boolean isNokey) {
        if (keyIndex >= mKeys.length || keyIndex <0 || isNokey) {
            /* Hide preview */
            showNormalPreview(NOT_A_KEY);
        } else {
            /* normal mode (50 sounds or symbol) */
            showNormalPreview(keyIndex);
        }
    }

    /**
     * Show 50 sounds keyboard or symbol keyboard preview.
     * @param keyIndex    Key index of display keyboard.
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

    /**
     * Updates a single key state. It may be enabled/disabled
     * @param keycode - the keycode of the key to be updated
     * @param enabled - true-enabled, false-disabled
     */
    public void updateKeyEnabledState(final int keycode, final boolean enabled) {
        if (mKeys == null) {
            return;
        }

        for (int i = 0; i < mKeys.length; i++) {
            if (mKeys[i].codes[0] == keycode) {
                mKeys[i].isEnabled = enabled;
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
                        mOldPointerX, mOldPointerY, me.getMetaState());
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
        if (keyIndex == -1) {
            return false;
        }
        mPossiblePoly = possiblePoly;

        if (action == MotionEvent.ACTION_DOWN) mSwipeTracker.clear();
        mSwipeTracker.addMovement(me);

        if (mAbortKey
                && action != MotionEvent.ACTION_DOWN && action != MotionEvent.ACTION_CANCEL) {
            return true;
        }

        Key touchKey = mKeys[keyIndex];
        Log.d(TAG, "onKeyTouched: " + touchKey.toString());

        if (mGestureDetector.onTouchEvent(me)) {
            showPreview(keyIndex, true);
            mHandler.removeMessages(MSG_REPEAT);
            mHandler.removeMessages(MSG_LONGPRESS);
            return true;
        }

        switch (action) {
        case MotionEvent.ACTION_DOWN:
            Log.d(TAG, "onModifiedTouchEvent(): ACTION_DOWN");
            if (mKeys[keyIndex].isEnabled) {
                mSoundManager.playKeyDown();
            } else {
                mSoundManager.playKeyError();
                return true;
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
            mDownTime = me.getEventTime();
            mLastMoveTime = mDownTime;
            checkMultiTap(eventTime, keyIndex);
            mKeyboardActionListener.onPress(keyIndex != NOT_A_KEY ? mKeys[keyIndex].codes[0] : 0);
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
                Message msg = mHandler.obtainMessage(MSG_LONGPRESS, touchKey);
                mHandler.sendMessageDelayed(msg, LONGPRESS_TIMEOUT);
            }
            showPreview(keyIndex, false);
            break;

        case MotionEvent.ACTION_MOVE:
            Log.d(TAG, "onModifiedTouchEven(): ACTION_MOVE");
            break;

        case MotionEvent.ACTION_UP:
            Log.d(TAG, "onModifiedTouchEvent(): ACTION_UP");
            removeMessages();

            if (!mKeys[keyIndex].isEnabled) {
                Log.d(TAG, "onModifiedTouchEvent() ACTION_UP disabled key");
                resetMultiTap();
                mRepeatKeyIndex = NOT_A_KEY;
                return true;
            }

            if (keyIndex == mCurrentKey) {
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
            /* Dismiss keypreview */
            showPreview(keyIndex, true);

            Arrays.fill(mKeyIndices, NOT_A_KEY);
            if (mRepeatKeyIndex == NOT_A_KEY && !mAbortKey) {
                detectAndSendKey(mCurrentKey, touchX, touchY, eventTime);
            }
            invalidateKey(keyIndex);
            mRepeatKeyIndex = NOT_A_KEY;
            break;
        case MotionEvent.ACTION_CANCEL:
            Log.d(TAG, "onModifiedTouchEvent(): ACTION_CANCEL");
            removeMessages();
            mAbortKey = true;
            /* Dismiss keypreview */
            showPreview(keyIndex, true);
            invalidateKey(mCurrentKey);
            break;
        }
        return true;
    }

    private boolean repeatKey() {
        Key key = mKeys[mRepeatKeyIndex];
        Log.d(TAG, "repeatKey(): " + key.toString());
        detectAndSendKey(mCurrentKey, key.x, key.y, mLastTapTime);
        return true;
    }

    public void closing() {
        removeMessages();

        mBuffer = null;
        mCanvas = null;
    }

    private void removeMessages() {
        Log.d(TAG, "removeMessages()");
        mHandler.removeMessages(MSG_REPEAT);
        mHandler.removeMessages(MSG_LONGPRESS);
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

        static final int NUM_PAST = 4;
        static final int LONGEST_PAST_TIME = 200;

        final float mPastX[] = new float[NUM_PAST];
        final float mPastY[] = new float[NUM_PAST];
        final long mPastTime[] = new long[NUM_PAST];

        float mYVelocity;
        float mXVelocity;

        public void clear() {
            mPastTime[0] = 0;
        }

        public void addMovement(MotionEvent ev) {
            long time = ev.getEventTime();
            final int N = ev.getHistorySize();
            for (int i=0; i<N; i++) {
                addPoint(ev.getHistoricalX(i), ev.getHistoricalY(i),
                        ev.getHistoricalEventTime(i));
            }
            addPoint(ev.getX(), ev.getY(), time);
        }

        private void addPoint(float x, float y, long time) {
            int drop = -1;
            int i;
            final long[] pastTime = mPastTime;
            for (i=0; i<NUM_PAST; i++) {
                if (pastTime[i] == 0) {
                    break;
                } else if (pastTime[i] < time-LONGEST_PAST_TIME) {
                    drop = i;
                }
            }
            if (i == NUM_PAST && drop < 0) {
                drop = 0;
            }
            if (drop == i) drop--;
            final float[] pastX = mPastX;
            final float[] pastY = mPastY;
            if (drop >= 0) {
                final int start = drop+1;
                final int count = NUM_PAST-drop-1;
                System.arraycopy(pastX, start, pastX, 0, count);
                System.arraycopy(pastY, start, pastY, 0, count);
                System.arraycopy(pastTime, start, pastTime, 0, count);
                i -= (drop+1);
            }
            pastX[i] = x;
            pastY[i] = y;
            pastTime[i] = time;
            i++;
            if (i < NUM_PAST) {
                pastTime[i] = 0;
            }
        }

        public void computeCurrentVelocity(int units) {
            computeCurrentVelocity(units, Float.MAX_VALUE);
        }

        public void computeCurrentVelocity(int units, float maxVelocity) {
            final float[] pastX = mPastX;
            final float[] pastY = mPastY;
            final long[] pastTime = mPastTime;

            final float oldestX = pastX[0];
            final float oldestY = pastY[0];
            final long oldestTime = pastTime[0];
            float accumX = 0;
            float accumY = 0;
            int N=0;
            while (N < NUM_PAST) {
                if (pastTime[N] == 0) {
                    break;
                }
                N++;
            }

            for (int i=1; i < N; i++) {
                final int dur = (int)(pastTime[i] - oldestTime);
                if (dur == 0) continue;
                float dist = pastX[i] - oldestX;
                float vel = (dist/dur) * units;
                if (accumX == 0) accumX = vel;
                else accumX = (accumX + vel) * .5f;

                dist = pastY[i] - oldestY;
                vel = (dist/dur) * units;
                if (accumY == 0) accumY = vel;
                else accumY = (accumY + vel) * .5f;
            }
            mXVelocity = accumX < 0.0f ? Math.max(accumX, -maxVelocity)
                    : Math.min(accumX, maxVelocity);
            mYVelocity = accumY < 0.0f ? Math.max(accumY, -maxVelocity)
                    : Math.min(accumY, maxVelocity);
        }
    }

    private int searchKeyIndex(int keyCode) {
        for (int i = 0; i < mKeys.length; i++) {
            if (mKeys[i].codes[0] == keyCode) {
                return i;
            }
        }
        return -1;
    }
}
