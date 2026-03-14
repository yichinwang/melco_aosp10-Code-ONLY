package com.mitsubishielectric.ahu.libkeyboard;


import android.content.Context;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.Keyboard;
import android.text.TextUtils;
import android.view.inputmethod.EditorInfo;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 *
 * @Deprecated Use standard Android keyboard instead
 */
@Deprecated
public class LatinKeyboard extends Keyboard {
    static final int KEYCODE_EMPTY_SPACE = -7;
    static final int KEYCODE_OPTIONS = -100;
    public static final int KEYCODE_NUMBER_KEYBOARD = -8;
    public static final int KEYCODE_SPACE = 32;
    public static final int KEYCODE_ENTER = 10;

    private Key mEnterKey;
    private Key mShiftKey;
    private Drawable mShiftPressedIcon;
    private Drawable mShiftNormalIcon;


    public LatinKeyboard(Context context, int xmlLayoutResId) {
        super(context, xmlLayoutResId);
        initShiftDrawables(context);
    }

    public LatinKeyboard(Context context, int layoutTemplateResId,
                         CharSequence characters, int columns, int horizontalPadding) {
        super(context, layoutTemplateResId, characters, columns, horizontalPadding);
        initShiftDrawables(context);
    }

    private void initShiftDrawables(Context context) {
        mShiftPressedIcon = context.getDrawable(R.drawable.ic_shift);
        mShiftNormalIcon = mShiftPressedIcon;
    }


    @Override
    protected Key createKeyFromXml(Resources res, Row parent, int x, int y,
                                   XmlResourceParser parser) {
        Key key = new LatinKey(res, parent, x, y, parser);
        if (key.codes[0] == 10) {
            mEnterKey = key;
        } else if (key.codes[0] == Keyboard.KEYCODE_SHIFT) {
            mShiftKey = key;
        }
        return key;
    }

    /**
     * This looks at the ime options given by the current editor, to set the
     * appropriate label on the keyboard's enter key (if it has one).
     */
    public void setImeOptions(Resources res, final EditorInfo editorInfo) {
        if (mEnterKey == null) {
            return;
        }

        final CharSequence actionLabel = editorInfo.actionLabel;

        switch (editorInfo.imeOptions & (EditorInfo.IME_MASK_ACTION | EditorInfo.IME_FLAG_NO_ENTER_ACTION)) {
            case EditorInfo.IME_ACTION_GO:
                mEnterKey.iconPreview = null;
                mEnterKey.icon = null;
                mEnterKey.label = TextUtils.isEmpty(actionLabel) ? res.getText(R.string.label_go_key) : actionLabel;
                break;
            case EditorInfo.IME_ACTION_NEXT:
                mEnterKey.iconPreview = null;
                mEnterKey.icon = null;
                mEnterKey.label = TextUtils.isEmpty(actionLabel) ? res.getText(R.string.label_next_key) : actionLabel;
                break;
            case EditorInfo.IME_ACTION_SEARCH:
                mEnterKey.icon = res.getDrawable(R.drawable.ic_search_pressed);
                Drawable searchPreviewIcon = res.getDrawable(R.drawable.ic_search_pressed);
                setDrawableBounds(searchPreviewIcon);
                mEnterKey.iconPreview = searchPreviewIcon;
                mEnterKey.label = null;
                break;
            case EditorInfo.IME_ACTION_SEND:
                mEnterKey.iconPreview = null;
                mEnterKey.icon = null;
                mEnterKey.label = TextUtils.isEmpty(actionLabel) ? res.getText(R.string.label_send_key) : actionLabel;
                break;
            case EditorInfo.IME_ACTION_DONE:
                mEnterKey.iconPreview = null;
                mEnterKey.icon = null;
                mEnterKey.label = TextUtils.isEmpty(actionLabel) ? res.getText(R.string.label_ok_key) : actionLabel;
                break;
            case EditorInfo.IME_ACTION_NONE:
            default:
                mEnterKey.icon = res.getDrawable(R.drawable.ic_enter, null);
                Drawable previewIcon = mEnterKey.icon;
                setDrawableBounds(previewIcon);
                mEnterKey.iconPreview = previewIcon;
                mEnterKey.label = null;
                break;

        }
    }

    /**
     * Because of KeyboardView doesn't set drawable bounds of icon preview if we don't declare it
     * in xml, we do it manually.
     */
    private void setDrawableBounds(Drawable drawable) {
        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
    }

    @Override
    public boolean setShifted(boolean shiftState) {
        mShiftKey.icon = shiftState ? mShiftPressedIcon : mShiftNormalIcon;
        return super.setShifted(shiftState);
    }

    static class LatinKey extends Keyboard.Key {

        public LatinKey(Resources res, Keyboard.Row parent, int x, int y,
                        XmlResourceParser parser) {
            super(res, parent, x, y, parser);
        }

        /**
         * Overriding this method so that we can reduce the target area for the key that
         * closes the keyboard.
         */
        @Override
        public boolean isInside(int x, int y) {
            return super.isInside(x, codes[0] == KEYCODE_CANCEL ? y - 10 : y);
        }
    }
}