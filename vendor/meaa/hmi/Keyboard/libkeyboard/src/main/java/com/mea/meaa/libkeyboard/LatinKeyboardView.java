package com.mitsubishielectric.ahu.libkeyboard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.Keyboard;
import android.inputmethodservice.Keyboard.Key;
import android.inputmethodservice.KeyboardView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.widget.PopupWindow;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 * <p>
 * A view that renders a virtual {@link Keyboard}. It handles rendering of keys and
 * detecting key presses and touch movements
 * It has functionality smart keyboard {@link SmartKeyboard}.
 *
 * @Deprecated Use standard Android keyboard instead
 */
@Deprecated
public final class LatinKeyboardView extends KeyboardView implements SmartKeyboard {
    private static final String TAG = LatinKeyboardView.class.getSimpleName();

    private char[] mAvailableKeys;
    private int[] mAvailableKeyCodes;
    private int mKeyTextDisabledColor;
    private int mKeyTextSize;
    private int mKeyTextColor;
    private int mEnterTextColor;
    private int mEnterTextSize;

    private Drawable mKeyBackground;
    private Drawable mEnterBackground;

    private Paint mPaint;
    private Rect mPadding;

    private float mShadowRadius;
    private int mShadowColor;

    private OnLatinKeyboardActionListener mOnLatinKeyboardActionListener = mInnerStubListener;

    public LatinKeyboardView(Context context) {
        this(context, null, 0);
    }

    public LatinKeyboardView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public LatinKeyboardView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(context);
    }

    @Override
    protected boolean onLongPress(Key key) {
        if (key.codes[0] == Keyboard.KEYCODE_CANCEL) {
            getOnKeyboardActionListener().onKey(LatinKeyboard.KEYCODE_OPTIONS, null);
            return true;
        } else {
            return super.onLongPress(key);
        }
    }

    private void init(Context context) {
        mKeyTextDisabledColor = context.getColor(R.color.ime_disabled);
        mKeyTextSize = context.getResources().getDimensionPixelSize(R.dimen.text_size_26sp);
        mKeyBackground = context.getDrawable(R.drawable.ic_key_background);
        mEnterBackground = context.getDrawable(R.drawable.ic_enter_background);
        mKeyTextColor = context.getResources().getColor(R.color.keyboard_symbols_color, null);
        mEnterTextColor = context.getResources().getColor(R.color.enter_text_color, null);
        mEnterTextSize = context.getResources().getDimensionPixelSize(R.dimen.text_enter_size);

        mPadding = new Rect(0, 0, 0, 0);
        mKeyBackground.getPadding(mPadding);

        mShadowColor = 0;
        mShadowRadius = 0f;


        mPaint = new Paint();
        mPaint.setAntiAlias(true);
        mPaint.setTextSize(mKeyTextSize);
        mPaint.setTextAlign(Paint.Align.CENTER);
        mPaint.setAlpha(255);
        Typeface typeface = context.getResources().getFont(R.font.futuraptforfca_bk);
        mPaint.setTypeface(typeface);
    }


    /**
     * Allows the key preview popup window to extend beyond the bounds of the keyboard view. By default the
     * window is clipped to the keyboard view boundaries. Setting this to false will allow windows to be
     * accurately positioned.
     *
     * @param enabled false if the key preview popup window should be allowed to extend outside of the keyboard view
     */
    public void setKeyPreviewClippingEnabled(boolean enabled) {
        try {
            Field previewPopUp = KeyboardView.class.getDeclaredField("mPreviewPopup");
            previewPopUp.setAccessible(true);

            PopupWindow popUpView = (PopupWindow) previewPopUp.get(this);
            if (popUpView != null) {
                popUpView.setClippingEnabled(enabled);
            }
        } catch (IllegalAccessException e) {
            Log.e(TAG, "IllegalAccessException", e);
        } catch (NoSuchFieldException e) {
            Log.e(TAG, "NoSuchFieldException", e);
        }
    }

    @Override
    public void onDraw(Canvas canvas) {
        final List<Key> keyList = getKeyboard().getKeys();

        final Paint paint = mPaint;
        Drawable keyBackground = mKeyBackground;
        final Rect padding = mPadding;

        final int kbdPaddingLeft = getPaddingLeft();
        final int kbdPaddingTop = getPaddingTop();

        final int keyCount = keyList.size();
        for (int i = 0; i < keyCount; i++) {
            final Key key = keyList.get(i);
            int[] drawableState;
            if (isSingleChar(key.label) && mAvailableKeys != null && getArrayIndex(mAvailableKeys, key.label.charAt(0), key.codes) < 0) {
                paint.setColor(mKeyTextDisabledColor);
                drawableState = new int[]{};
                keyBackground.setState(drawableState);
            } else {
                paint.setColor(mKeyTextColor);
                drawableState = key.getCurrentDrawableState();
            }
            if (key.codes != null && key.codes[0] == LatinKeyboard.KEYCODE_ENTER) {
                paint.setColor(mEnterTextColor);
                paint.setTextSize(mEnterTextSize);
                keyBackground = mEnterBackground;
            } else {
                paint.setTextSize(mKeyTextSize);
            }
            keyBackground.setState(drawableState);

            // Switch the character to uppercase if shift is pressed
            String label = key.label == null ? null : adjustCase(key.label).toString();

            final Rect bounds = keyBackground.getBounds();
            if (key.width != bounds.right ||
                    key.height != bounds.bottom) {
                keyBackground.setBounds(0, 0, key.width, key.height);
            }
            canvas.translate(key.x + kbdPaddingLeft, key.y + kbdPaddingTop);
            keyBackground.draw(canvas);

            if (label != null) {
                // Draw a drop shadow for the text
                paint.setShadowLayer(mShadowRadius, 0, 0, mShadowColor);
                // Draw the text
                canvas.drawText(label,
                        (key.width - padding.left - padding.right) / 2
                                + padding.left,
                        (key.height - padding.top - padding.bottom) / 2
                                + (paint.getTextSize() - paint.descent()) / 2 + padding.top,
                        paint);
                // Turn off drop shadow
                paint.setShadowLayer(0, 0, 0, 0);
            } else if (key.icon != null) {
                final int drawableX = (key.width - padding.left - padding.right
                        - key.icon.getIntrinsicWidth()) / 2 + padding.left;
                final int drawableY = (key.height - padding.top - padding.bottom
                        - key.icon.getIntrinsicHeight()) / 2 + padding.top;
                canvas.translate(drawableX, drawableY);
                key.icon.setBounds(0, 0,
                        key.icon.getIntrinsicWidth(), key.icon.getIntrinsicHeight());
                key.icon.draw(canvas);
                canvas.translate(-drawableX, -drawableY);
            }
            canvas.translate(-key.x - kbdPaddingLeft, -key.y - kbdPaddingTop);
        }
    }

    private boolean isSingleChar(CharSequence label) {
        return (!TextUtils.isEmpty(label) && label.length() == 1);
    }

    private CharSequence adjustCase(CharSequence label) {
        if (getKeyboard().isShifted() && label != null && label.length() < 3
                && Character.isLowerCase(label.charAt(0))) {
            label = label.toString().toUpperCase();
        }
        return label;
    }

    final boolean isAvailableChar(char value, int[] codes) {
        return mAvailableKeys == null ? true : getArrayIndex(mAvailableKeys, value, codes) >= 0;
    }

    private static int getArrayIndex(char[] arr, char value, int[] codes) {
        int k = -1;
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == value) {
                k = i;
                break;
            }
        }
        return k;
    }

    @Override
    public void setAvailableKeys(char... keys) {
        mAvailableKeys = keys;
        mAvailableKeyCodes = new int[keys.length];
        int i = 0;
        for (char ch : keys) {
            Log.d("label", " setAvailableKeys ch=" + ch + " numeric= " + Character.getNumericValue(ch));
            mAvailableKeyCodes[i] = Character.getNumericValue(ch);
        }


        invalidateAllKeys();
    }

    @Override
    public char[] getAvailableKeys() {
        return mAvailableKeys;
    }

    public void setOnLatinKeyboardActionListener(@Nullable OnLatinKeyboardActionListener onLatinKeyboardActionListener) {
        mOnLatinKeyboardActionListener = onLatinKeyboardActionListener == null ? mInnerStubListener : onLatinKeyboardActionListener;
    }


    @NonNull
    OnLatinKeyboardActionListener getOnLatinKeyboardActionListener() {
        return mOnLatinKeyboardActionListener;
    }

    private final static OnLatinKeyboardActionListener mInnerStubListener = new OnLatinKeyboardActionListener() {
    };

    /**
     * Listener for virtual keyboard events.
     */
    public interface OnLatinKeyboardActionListener extends KeyboardView.OnKeyboardActionListener {

        default void onPress(int primaryCode) {
        }

        default void onRelease(int primaryCode) {
        }

        default void onKey(int primaryCode, int[] keyCodes) {
        }

        default void onText(CharSequence text) {
        }

        default void swipeLeft() {
        }

        default void swipeRight() {
        }

        default void swipeDown() {
        }

        default void swipeUp() {
        }
    }
}