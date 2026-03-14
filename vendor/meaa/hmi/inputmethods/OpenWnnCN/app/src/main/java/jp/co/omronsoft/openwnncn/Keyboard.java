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
/*
 * This file is porting from Android framework.
 *   frameworks/base/core/java/android/inputmethodservice/Keyboard.java
 *
 * package android.inputmethodservice;
 */
package jp.co.omronsoft.openwnncn;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.util.Xml;

import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;

import jp.co.omronsoft.openwnncn.theme.Theme;

import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYCODE_QWERTY_ENTER;

/**
 * Loads an XML description of a keyboard and stores the attributes of the keys. A keyboard
 * consists of rows of keys.
 * <p>The layout file for a keyboard contains XML that looks like the following snippet:</p>
 * <pre>
 * &lt;Keyboard
 *         android:keyWidth="%10p"
 *         android:keyHeight="50px"
 *         android:horizontalGap="2px"
 *         android:verticalGap="2px" &gt;
 *     &lt;Row android:keyWidth="32px" &gt;
 *         &lt;Key android:keyLabel="A" /&gt;
 *         ...
 *     &lt;/Row&gt;
 *     ...
 * &lt;/Keyboard&gt;
 * </pre>
 */
public class Keyboard {

    static final String TAG = "Keyboard";

    private static final String TAG_KEYBOARD = "Keyboard";
    private static final String TAG_ROW = "Row";
    private static final String TAG_KEY = "Key";

    public static final int ICON_DISABLED_ALPHA = 100;
    public static final int ICON_ENABLED_ALPHA = 255;

    /** Keycode of SHIFT */
    public static final int KEYCODE_SHIFT = -1;

    /** Keycode of DELETE */
    public static final int KEYCODE_DELETE = -5;

    /** Keycode of ALT */
    public static final int KEYCODE_ALT = -6;

    /** Horizontal gap default for all rows */
    private int mDefaultKeyHorizontalGap;

    /** Start margin for the whole keyboard */
    private int mRowPaddingStart;

    private int mKeyTextSize;

    private int mBaselineMain;

    private int mBaseline1;

    private int mBaseline2;

    /** Start margin for the whole keyboard */
    private boolean mCenterHorizontal;

    /** Default key width */
    private int mDefaultKeyWidth;

    /** Default key height */
    private int mDefaultKeyHeight;

    /** Default gap between rows */
    private int mDefaultKeyVerticalGap;
 
    /** Total height of the keyboard, including the padding and keys */
    private final int mTotalHeight;

    /** Width of the screen available to fit the keyboard */
    private final int mTotalWidth;

    private final int mMarginStart;
    private final int mMarginEnd;

    /** List of keys in this keyboard */
    private final List<Key> mKeys;

    /** List of modifier keys such as Shift & Alt, if any */
    private final List<Key> mModifierKeys;

    /** Keyboard mode, or zero, if none.  */
    private final int mKeyboardMode;

    private static final int GRID_WIDTH = 10;
    private static final int GRID_HEIGHT = 5;
    private static final int GRID_SIZE = GRID_WIDTH * GRID_HEIGHT;
    private int mCellWidth;
    private int mCellHeight;
    private int[][] mGridNeighbors;
    private int mProximityThreshold;
    /** Number of key widths from current touch point to search for nearest keys. */
    private static final float SEARCH_DISTANCE = 1.8f;

    /**
     * Container for keys in the keyboard. All keys in a row are at the same Y-coordinate.
     * Some of the key size defaults can be overridden per row from what the {@link Keyboard}
     * defines.
     */
    public static class Row {
        /** Start margin for the row */
        private int mRowPaddingStart;

        private int mKeyTextSize;

        private int mBaselineMain;

        private int mBaseline1;

        private int mBaseline2;

        /** CenterHorizontal flag for the row */
        private boolean mCenterHorizontal;
        /** Default width of a key in this row. */
        public int defaultWidth;
        /** Default height of a key in this row. */
        public int defaultHeight;
        /** Default horizontal gap between keys in this row. */
        public int horizontalGap;
        /** Vertical gap following this row. */
        public int verticalGap;
        /**

        /** The keyboard mode for this row */
        public int mode;
 
        private final Keyboard parent;

        /** Constructor */
        public Row(Keyboard parent) {
            this.parent = parent;
        }
 
        /** Constructor */
        public Row(Resources res, Keyboard parent, XmlResourceParser parser) {
            this.parent = parent;
            TypedArray a;

            a = res.obtainAttributes(Xml.asAttributeSet(parser), R.styleable.WnnKeyboard_Row);
            mRowPaddingStart = Math.round(a.getFraction(
                    R.styleable.WnnKeyboard_Row_rowPaddingStart,
                    parent.mTotalWidth,
                    parent.mTotalWidth,
                    parent.mRowPaddingStart));
            mCenterHorizontal = a.getBoolean(R.styleable.WnnKeyboard_Keyboard_centerHorizontal, parent.mCenterHorizontal);
            mKeyTextSize = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Row_keyTextSize, parent.mKeyTextSize);
            mBaselineMain = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Row_baselineMain, parent.mBaselineMain);
            mBaseline1 = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Row_baseline1, parent.mBaseline1);
            mBaseline2 = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Row_baseline2, parent.mBaseline2);
            a.recycle();

            a = res.obtainAttributes(Xml.asAttributeSet(parser),
                    StyleableLoader.Keyboard);
            defaultWidth = getDimensionOrFraction(a,
                    StyleableLoader.Keyboard_keyWidth,
                    parent.mTotalWidth, parent.mDefaultKeyWidth);
            defaultHeight = getDimensionOrFraction(a,
                    StyleableLoader.Keyboard_keyHeight,
                    parent.mTotalHeight, parent.mDefaultKeyHeight);
            horizontalGap = getDimensionOrFraction(a,
                    StyleableLoader.Keyboard_horizontalGap,
                    parent.mTotalWidth, parent.mDefaultKeyHorizontalGap);
            verticalGap = getDimensionOrFraction(a,
                    StyleableLoader.Keyboard_verticalGap,
                    parent.mTotalHeight, parent.mDefaultKeyVerticalGap);
            a.recycle();
            a = res.obtainAttributes(Xml.asAttributeSet(parser),
                    StyleableLoader.Keyboard_Row);
            mode = a.getResourceId(StyleableLoader.Keyboard_Row_keyboardMode,
                    0);
            a.recycle();
        }
    }

    /**
     * Class for describing the position and characteristics of a single key in the keyboard.
     */
    public static class Key {
        /**
         * All the key codes (unicode or custom code) that this key could generate, zero'th
         * being the most important.
         */
        public int[] codes;
 
        /** Label to display */
        public CharSequence label;

        public int textSize;

        public int baselineMain;

        public int baseline1;

        public int baseline2;

        /** Icon to display instead of a label. Icon takes precedence over a label */
        public Drawable icon;
        /** Preview version of the icon, for the preview popup */
        public Drawable iconPreview;
        /** Start margin for the key */
        private int rowPaddingStart;
        /** Width of the key, not including the gap */
        public int width;
        /** Height of the key, not including the gap */
        public int height;
        /** The horizontal gap before this key */
        public int gap;
        /** Whether this key is sticky, i.e., a toggle key */
        public boolean sticky;
        /** X coordinate of the key in the keyboard layout */
        public int x;
        /** Y coordinate of the key in the keyboard layout */
        public int y;
        /** The current pressed state of this key */
        public boolean pressed;
        /** If this is a sticky key, is it on? */
        public boolean isStickyOn;
        /** Text to output when pressed. This can be multiple characters, like ".com" */
        public CharSequence text;
        /** Popup characters */
        public CharSequence popupCharacters;

        /** Whether this is a modifier key, such as Shift or Alt */
        public boolean modifier;
        /** The keyboard that this key belongs to */
        private final Keyboard keyboard;
        /**
         * If this key pops up a mini keyboard, this is the resource id for the XML layout for that
         * keyboard.
         */
        public int popupResId;
        /** Whether this key repeats itself when held down */
        public boolean repeatable;
        /** Whether this key is enabled key */
        public boolean isEnabled;

        private final static int[] KEY_STATE_NORMAL_ON = {
            android.R.attr.state_checkable,
            android.R.attr.state_checked
        };
        
        private final static int[] KEY_STATE_PRESSED_ON = {
            android.R.attr.state_pressed,
            android.R.attr.state_checkable,
            android.R.attr.state_checked
        };
 
        private final static int[] KEY_STATE_NORMAL_OFF = { 
            android.R.attr.state_checkable 
        };

        private final static int[] KEY_STATE_PRESSED_OFF = { 
            android.R.attr.state_pressed, 
            android.R.attr.state_checkable 
        };
 
        private final static int[] KEY_STATE_NORMAL = {
        };
 
        private final static int[] KEY_STATE_PRESSED = {
            android.R.attr.state_pressed
        };

        /** Create an empty key with no attributes. */
        public Key(Row parent) {
            keyboard = parent.parent;
            height = parent.defaultHeight;
            width = parent.defaultWidth;
            gap = parent.horizontalGap;
            isEnabled = true;
        }
 
        /** Create a key with the given top-left coordinate and extract its attributes from
         * the XML parser.
         * @param res resources associated with the caller's context
         * @param parent the row that this key belongs to. The row must already be attached to
         * a {@link Keyboard}.
         * @param x the x coordinate of the top-left
         * @param y the y coordinate of the top-left
         * @param parser the XML parser containing the attributes for this key
         */
        public Key(Resources res, Row parent, int x, int y, XmlResourceParser parser) {
            this(parent);

            this.x = x;
            this.y = y;
 
            TypedArray a;
            a = res.obtainAttributes(Xml.asAttributeSet(parser), R.styleable.WnnKeyboard_Key);
            rowPaddingStart = Math.round(a.getFraction(
                    R.styleable.WnnKeyboard_Key_rowPaddingStart,
                    keyboard.mTotalWidth,
                    keyboard.mTotalWidth,
                    parent.mRowPaddingStart));
            textSize = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Key_keyTextSize, parent.mKeyTextSize);
            baselineMain = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Key_baselineMain, parent.mBaselineMain);
            baseline1 = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Key_baseline1, parent.mBaseline1);
            baseline2 = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Key_baseline2, parent.mBaseline2);
            a.recycle();

            a = res.obtainAttributes(Xml.asAttributeSet(parser),
                    StyleableLoader.Keyboard);

            width = getDimensionOrFraction(a,
                    StyleableLoader.Keyboard_keyWidth,
                    keyboard.mTotalWidth, parent.defaultWidth);
            height = getDimensionOrFraction(a,
                    StyleableLoader.Keyboard_keyHeight,
                    keyboard.mTotalHeight, parent.defaultHeight);
            gap = getDimensionOrFraction(a,
                    StyleableLoader.Keyboard_horizontalGap,
                    keyboard.mTotalWidth, parent.horizontalGap);
            a.recycle();
            a = res.obtainAttributes(Xml.asAttributeSet(parser),
                    StyleableLoader.Keyboard_Key);
            this.x += rowPaddingStart;

            TypedValue codesValue = new TypedValue();
            a.getValue(StyleableLoader.Keyboard_Key_codes,
                    codesValue);
            if (codesValue.type == TypedValue.TYPE_INT_DEC
                    || codesValue.type == TypedValue.TYPE_INT_HEX) {
                codes = new int[] { codesValue.data };
            } else if (codesValue.type == TypedValue.TYPE_STRING) {
                codes = parseCSV(codesValue.string.toString());
            }
 
            iconPreview = a.getDrawable(StyleableLoader.Keyboard_Key_iconPreview);
            if (iconPreview != null) {
                iconPreview.setBounds(0, 0, iconPreview.getIntrinsicWidth(),
                        iconPreview.getIntrinsicHeight());
            }
            popupCharacters = a.getText(
                    StyleableLoader.Keyboard_Key_popupCharacters);
            popupResId = a.getResourceId(
                    StyleableLoader.Keyboard_Key_popupKeyboard, 0);
            repeatable = a.getBoolean(
                    StyleableLoader.Keyboard_Key_isRepeatable, false);
            modifier = a.getBoolean(
                    StyleableLoader.Keyboard_Key_isModifier, false);
            sticky = a.getBoolean(
                    StyleableLoader.Keyboard_Key_isSticky, false);

            if (codes[0] == KEYCODE_QWERTY_ENTER) {
                icon = Theme.getInstance().getKeyEnterIcon();
            } else {
                icon = a.getDrawable(StyleableLoader.Keyboard_Key_keyIcon);
            }

            if (icon != null) {
                icon.setBounds(0, 0, icon.getIntrinsicWidth(), icon.getIntrinsicHeight());
            }
            label = a.getText(StyleableLoader.Keyboard_Key_keyLabel);
            text = a.getText(StyleableLoader.Keyboard_Key_keyOutputText);
 
            if (codes == null && !TextUtils.isEmpty(label)) {
                codes = new int[] { label.charAt(0) };
            }
            a.recycle();
            a = res.obtainAttributes(Xml.asAttributeSet(parser), R.styleable.WnnKeyboard_Key);
            isEnabled = a.getBoolean(R.styleable.WnnKeyboard_Key_isKeyEnabled, true);
            isStickyOn = a.getBoolean(R.styleable.WnnKeyboard_Key_isStickyOn, false);

            a.recycle();
        }
 
        /**
         * Informs the key that it has been pressed, in case it needs to change its appearance or
         * state.
         * @see #onReleased(boolean)
         */
        public void onPressed() {
            pressed = !pressed;
        }
 
        /**
         * Changes the pressed state of the key. If it is a sticky key, it will also change the
         * toggled state of the key if the finger was release inside.
         * @param inside whether the finger was released inside the key
         * @see #onPressed()
         */
        public void onReleased(boolean inside) {
            pressed = !pressed;
        }

        int[] parseCSV(String value) {
            int count = 0;
            int lastIndex = 0;
            if (value.length() > 0) {
                count++;
                while ((lastIndex = value.indexOf(",", lastIndex + 1)) > 0) {
                    count++;
                }
            }
            int[] values = new int[count];
            count = 0;
            StringTokenizer st = new StringTokenizer(value, ",");
            while (st.hasMoreTokens()) {
                try {
                    values[count++] = Integer.parseInt(st.nextToken());
                } catch (NumberFormatException nfe) {
                    Log.e(TAG, "Error parsing keycodes " + value);
                }
            }
            return values;
        }

        /**
         * Detects if a point falls inside this key.
         * @param x the x-coordinate of the point
         * @param y the y-coordinate of the point
         * @return whether or not the point falls inside the key.
         */
        public boolean isInside(int x, int y) {
            return x >= this.x && x < this.x + this.width
                    && y >= this.y && y < this.y + this.height;
        }

        /**
         * Detects if a area falls inside this key.
         * @param x the x-coordinate of the area
         * @param y the y-coordinate of the area
         * @param w the width of the area
         * @param h the height of the area
         * @return whether or not the area falls inside the key.
         */
        public boolean isInside(int x, int y, int w, int h) {
            if ((this.x <= (x + w)) && (x <= (this.x + this.width))
                    && (this.y <= (y + h)) && (y <= (this.y + this.height))) {
                return true;
            } else {
                return false;
            }
        }

        /**
         * Returns the square of the distance between the center of the key and the given point.
         * @param x the x-coordinate of the point
         * @param y the y-coordinate of the point
         * @return the square of the distance of the point from the center of the key
         */
        public int squaredDistanceFrom(int x, int y) {
            int xDist = this.x + width / 2 - x;
            int yDist = this.y + height / 2 - y;
            return xDist * xDist + yDist * yDist;
        }

        /**
         * Returns the drawable state for the key, based on the current state and type of the key.
         * @return the drawable state of the key.
         * @see android.graphics.drawable.StateListDrawable#setState(int[])
         */
        public int[] getCurrentStateArray() {
            int[] states = KEY_STATE_NORMAL;

            if (isStickyOn) {
                if (pressed) {
                    states = KEY_STATE_PRESSED_ON;
                } else {
                    states = KEY_STATE_NORMAL_ON;
                }
            } else {
                if (sticky) {
                    if (pressed) {
                        states = KEY_STATE_PRESSED_OFF;
                    } else {
                        states = KEY_STATE_NORMAL_OFF;
                    }
                } else {
                    if (pressed) {
                        states = KEY_STATE_PRESSED;
                    }
                }
            }

            int[] result = Arrays.copyOf(states, states.length + 1);
            if (isEnabled) {
                result[result.length - 1] = android.R.attr.state_enabled;
            } else {
                result[result.length - 1] = -android.R.attr.state_enabled;
            }

            return result;
        }

        @Override
        public String toString() {
            return "Key{" +
                    "codes=" + Arrays.toString(codes) +
                    ", label=" + label +
                    ", icon=" + icon +
                    ", iconPreview=" + iconPreview +
                    ", width=" + width +
                    ", height=" + height +
                    ", gap=" + gap +
                    ", sticky=" + sticky +
                    ", x=" + x +
                    ", y=" + y +
                    ", pressed=" + pressed +
                    ", stickyOn=" + isStickyOn +
                    ", text=" + text +
                    ", popupCharacters=" + popupCharacters +
                    ", modifier=" + modifier +
                    ", keyboard=" + keyboard +
                    ", popupResId=" + popupResId +
                    ", repeatable=" + repeatable +
                    ", isEnabled=" + isEnabled +
                    '}';
        }
    }

    /**
     * Creates a keyboard from the given xml key layout file.
     * @param context the application or service context
     * @param xmlLayoutResId the resource file that contains the keyboard layout and keys.
     */
    public Keyboard(Context context, int xmlLayoutResId, int orientation) {
        this(context, xmlLayoutResId, orientation, 0);
    }

    /**
     * Creates a keyboard from the given xml key layout file. Weeds out rows
     * that have a keyboard mode defined but don't match the specified mode.
     * @param context the application or service context
     * @param xmlLayoutResId the resource file that contains the keyboard layout and keys.
     * @param modeId keyboard mode identifier
     */
    public Keyboard(Context context, int xmlLayoutResId, int orientation, int modeId) {
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        mTotalWidth = dm.widthPixels;
        mMarginStart = context.getResources().getDimensionPixelSize(R.dimen.keyboard_margin_start);
        mMarginEnd = context.getResources().getDimensionPixelSize(R.dimen.keyboard_margin_end);

        Theme theme = Theme.getInstance();
        mTotalHeight = theme.getKeyboardHeight();

        mDefaultKeyHeight = mDefaultKeyWidth = mTotalWidth / 10;
        mDefaultKeyHorizontalGap = 0;
        mDefaultKeyVerticalGap = 0;

        mKeys = new ArrayList<>();
        mModifierKeys = new ArrayList<>();
        mKeyboardMode = modeId;
        loadKeyboard(context, context.getResources().getXml(xmlLayoutResId));
    }

    /**
     * Get the list of keys in this keyboard.
     *
     * @return The list of keys.
     */
    public List<Key> getKeys() {
        return mKeys;
    }

    /**
     * Returns the total height of the keyboard
     * @return the total height of the keyboard
     */
    public int getHeight() {
        return mTotalHeight;
    }
    
    /**
     * @return the total width of the keyboard
     */
    public int getTotalWidth() {
        return mTotalWidth;
    }

    private void computeNearestNeighbors() {
        mCellWidth = (getTotalWidth() + GRID_WIDTH - 1) / GRID_WIDTH;
        mCellHeight = (getHeight() + GRID_HEIGHT - 1) / GRID_HEIGHT;
        mGridNeighbors = new int[GRID_SIZE][];
        int[] indices = new int[mKeys.size()];
        final int gridWidth = GRID_WIDTH * mCellWidth;
        final int gridHeight = GRID_HEIGHT * mCellHeight;
        for (int x = 0; x < gridWidth; x += mCellWidth) {
            for (int y = 0; y < gridHeight; y += mCellHeight) {
                int count = 0;
                for (int i = 0; i < mKeys.size(); i++) {
                    final Key key = mKeys.get(i);
                    if (key.squaredDistanceFrom(x, y) < mProximityThreshold ||
                            key.squaredDistanceFrom(x + mCellWidth - 1, y) < mProximityThreshold ||
                            key.squaredDistanceFrom(x + mCellWidth - 1, y + mCellHeight - 1) 
                                < mProximityThreshold ||
                            key.squaredDistanceFrom(x, y + mCellHeight - 1) < mProximityThreshold ||
                            key.isInside(x, y, mCellWidth, mCellHeight)) {
                        indices[count++] = i;
                    }
                }
                int [] cell = new int[count];
                System.arraycopy(indices, 0, cell, 0, count);
                mGridNeighbors[(y / mCellHeight) * GRID_WIDTH + (x / mCellWidth)] = cell;
            }
        }
    }
 
    /**
     * Returns the indices of the keys that are closest to the given point.
     * @param x the x-coordinate of the point
     * @param y the y-coordinate of the point
     * @return the array of integer indices for the nearest keys to the given point. If the given
     * point is out of range, then an array of size zero is returned.
     */
    public int[] getNearestKeys(int x, int y) {
        if (mGridNeighbors == null) computeNearestNeighbors();
        if (x >= 0 && x < getTotalWidth() && y >= 0 && y < getHeight()) {
            int index = (y / mCellHeight) * GRID_WIDTH + (x / mCellWidth);
            if (index < GRID_SIZE) {
                return mGridNeighbors[index];
            }
        }
        return new int[0];
    }

    protected Row createRowFromXml(Resources res, XmlResourceParser parser) {
        return new Row(res, this, parser);
    }
 
    protected Key createKeyFromXml(Resources res, Row parent, int x, int y,
            XmlResourceParser parser) {
        return new Key(res, parent, x, y, parser);
    }

    private void loadKeyboard(Context context, XmlResourceParser parser) {
        boolean inKey = false;
        boolean inRow = false;
        boolean leftMostKey = false;

        int x = 0;
        int y = 0;
        Key key = null;
        Row currentRow = null;
        Resources res = context.getResources();
        boolean skipRow = false;
 
        try {
            int event;
            int rowKeysCount = 0;
            while ((event = parser.next()) != XmlResourceParser.END_DOCUMENT) {
                if (event == XmlResourceParser.START_TAG) {
                    String tag = parser.getName();
                    if (TAG_ROW.equals(tag)) {
                        rowKeysCount = 0;
                        inRow = true;
                        x = 0;
                        currentRow = createRowFromXml(res, parser);
                        y += currentRow.verticalGap;
                        skipRow = currentRow.mode != 0 && currentRow.mode != mKeyboardMode;
                        if (skipRow) {
                            skipToEndOfRow(parser);
                            inRow = false;
                        }
                   } else if (TAG_KEY.equals(tag)) {
                        if (currentRow.mCenterHorizontal) {
                            rowKeysCount++;
                        }
                        inKey = true;
                        key = createKeyFromXml(res, currentRow, x, y, parser);
                        mKeys.add(key);
                        if (key.codes[0] == KEYCODE_SHIFT) {
                            mModifierKeys.add(key);
                        } else if (key.codes[0] == KEYCODE_ALT) {
                            mModifierKeys.add(key);
                        }
                    } else if (TAG_KEYBOARD.equals(tag)) {
                        parseKeyboardAttributes(res, parser);
                    }
                } else if (event == XmlResourceParser.END_TAG) {
                    String tag = parser.getName();
                    if (TAG_ROW.equals(tag) && currentRow != null && currentRow.mCenterHorizontal) {
                        centerKeysForCurrentRow(rowKeysCount);
                    }

                    if (inKey) {
                        inKey = false;
                        x += key.gap + key.width;
                    } else if (inRow) {
                        inRow = false;
                        y += currentRow.defaultHeight;
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Parse error:" + e);
        }
    }

    private void centerKeysForCurrentRow(final int rowKeysCount) {
        int keyboardWidth = mTotalWidth - mMarginStart - mMarginEnd;
        int rowKeysWidth = 0;
        for (int i = mKeys.size() - 1; i >= mKeys.size() - rowKeysCount && i >= 0; i--) {
            Key aKey = mKeys.get(i);
            if (i == mKeys.size() - rowKeysCount) {
                rowKeysWidth -= aKey.gap;
            }
            rowKeysWidth += aKey.width + aKey.gap;
        }
        int paddingStart = (keyboardWidth - rowKeysWidth) / 2;

        for (int i = mKeys.size() - 1; i >= mKeys.size() - rowKeysCount && i >= 0; i--) {
            Key aKey = mKeys.get(i);
            aKey.rowPaddingStart = paddingStart;
            aKey.x += aKey.rowPaddingStart;
        }
    }

    private void skipToEndOfRow(XmlResourceParser parser)
            throws XmlPullParserException, IOException {
        int event;
        while ((event = parser.next()) != XmlResourceParser.END_DOCUMENT) {
            if (event == XmlResourceParser.END_TAG
                    && parser.getName().equals(TAG_ROW)) {
                break;
            }
        }
    }
 
    private void parseKeyboardAttributes(Resources res, XmlResourceParser parser) {
        TypedArray a;

        Theme theme = Theme.getInstance();
        a = res.obtainAttributes(Xml.asAttributeSet(parser), R.styleable.WnnKeyboard_Keyboard);
        mRowPaddingStart = Math.round(a.getFraction(
                R.styleable.WnnKeyboard_Keyboard_rowPaddingStart,
                mTotalWidth,
                mTotalWidth,
                0f));
        mCenterHorizontal = a.getBoolean(R.styleable.WnnKeyboard_Keyboard_centerHorizontal, false);
        mKeyTextSize = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Keyboard_keyTextSize,
                theme.getKeyTextSizeRegular());
        mBaselineMain = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Keyboard_baselineMain,
                theme.getBaselineMain());
        mBaseline1 = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Keyboard_baseline1,
                theme.getBaseline1());
        mBaseline2 = a.getDimensionPixelSize(R.styleable.WnnKeyboard_Keyboard_baseline2,
                theme.getBaseline2());
        a.recycle();

        a = res.obtainAttributes(Xml.asAttributeSet(parser), StyleableLoader.Keyboard);
        mDefaultKeyWidth = getDimensionOrFraction(a,
                StyleableLoader.Keyboard_keyWidth,
                mTotalWidth, mDefaultKeyWidth);
        mDefaultKeyHeight = getDimensionOrFraction(a,
                StyleableLoader.Keyboard_keyHeight,
                mTotalHeight, mDefaultKeyHeight);
        mDefaultKeyHorizontalGap = getDimensionOrFraction(a,
                StyleableLoader.Keyboard_horizontalGap,
                mTotalWidth, mDefaultKeyHorizontalGap);
        mDefaultKeyVerticalGap = getDimensionOrFraction(a,
                StyleableLoader.Keyboard_verticalGap,
                mTotalHeight, mDefaultKeyVerticalGap);
        mProximityThreshold = (int) (mDefaultKeyWidth * SEARCH_DISTANCE);
        mProximityThreshold = mProximityThreshold * mProximityThreshold;
        a.recycle();
    }

    static int getDimensionOrFraction(TypedArray a, int index, int base, int defValue) {
        TypedValue value = a.peekValue(index);
        if (value == null) return defValue;
        if (value.type == TypedValue.TYPE_DIMENSION) {
            return a.getDimensionPixelOffset(index, defValue);
        } else if (value.type == TypedValue.TYPE_FRACTION) {
            return Math.round(a.getFraction(index, base, base, defValue));
        }
        return defValue;
    }
}
