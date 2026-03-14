/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.theme;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

import com.android.inputmethod.latin.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;


/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class Theme {
    private static final String TAG = Theme.class.getSimpleName();

    private static final Theme sInstance = new Theme();
    private Context mContext;

    private Drawable mKeyboardBackground;
    //regular key
    private ColorStateList mKeyTextColor;
    private Drawable mKeyBackground;
    //enter key
    private Drawable mKeyEnterBackground;
    private ColorStateList mKeyEnterTextColor;
    private Drawable mKeyEnterIcon;
    //typeface
    private Typeface mTypeface;
    //dimens
    private int mKeyboardHeight;
    private int mKeyboardHorizontalPadding;
    private int mKeyboardVerticalPadding;
    private int mKeyGap;
    private int mKeyTextSize;
    private int mKeyGlobeIconSize;
    private ColorStateList mKeyPopupTextColor;
    private Drawable mKeyPopupBackground;


    public static Theme getInstance() {
        sInstance.checkInitialized();
        return sInstance;
    }

    public static void init(final Context context) {
        sInstance.initInternal(context);
    }

    private boolean isInitialized() {
        return mContext != null;
    }

    private void checkInitialized() {
        if (!isInitialized()) {
            throw new RuntimeException(TAG + " is used before initialization");
        }
    }

    private void initInternal(final Context context) {
        if (isInitialized()) {
            return;
        }
        mContext = context;
        updateResources();
    }

    public void updateResources() {
        GLog.d(TAG, "updateResources");

        final Resources resources = mContext.getResources();
        final Resources.Theme theme = mContext.getTheme();

        mKeyboardBackground = resources.getDrawable(hmi.common.resources.R.drawable.keyboard_bg, theme);
        //regular key
        mKeyTextColor = resources.getColorStateList(hmi.common.resources.R.color.color_keyboard_bt_fg_text_color_1, theme);
        mKeyPopupTextColor = resources.getColorStateList(hmi.common.resources.R.color.color_keyboard_flick_popup_bt_fg_text_color_1, theme);

        mKeyBackground = resources.getDrawable(hmi.common.resources.R.drawable.keyboard_bt_bg, theme);
        mKeyPopupBackground = resources.getDrawable(hmi.common.resources.R.drawable.keyboard_flick_popup_bt_bg, theme);
        //enter key
        mKeyEnterBackground = resources.getDrawable(hmi.common.resources.R.drawable.keyboard_confirm_bt_bg, theme);
        mKeyEnterTextColor = resources.getColorStateList(hmi.common.resources.R.color.color_keyboard_confirm_bt_fg_text_color_1, theme);
        mKeyEnterIcon = resources.getDrawable(hmi.common.resources.R.drawable.keyboard_confirm_bt_selector, theme);
        //typeface
        mTypeface = resources.getFont(hmi.common.resources.R.font.base);
        //dimens
        mKeyboardHeight = resources.getDimensionPixelSize(R.dimen.keyboard_height);
        mKeyboardHorizontalPadding = resources.getDimensionPixelSize(R.dimen.keyboard_horizontal_padding);
        mKeyboardVerticalPadding = resources.getDimensionPixelSize(R.dimen.keyboard_vertical_padding);
        mKeyGap = resources.getDimensionPixelSize(R.dimen.key_gap);
        mKeyTextSize = resources.getDimensionPixelSize(R.dimen.key_text_size);
        mKeyGlobeIconSize = resources.getDimensionPixelSize(R.dimen.key_globe_icon_size);

        GLog.d(TAG, "updateResources. Theme: " + this.toString());
    }

    public Drawable getKeyboardBackground() {
        return mKeyboardBackground;
    }

    public Drawable getKeyBackgroundDrawable() {
        return mKeyBackground;
    }

    public Drawable getKeySpaceBackgroundDrawable() {
        return getKeyBackgroundDrawable();
    }

    public Drawable getKeyFunctionalBackgroundDrawable() {
        return getKeyBackgroundDrawable();
    }

    public ColorStateList getKeyTextColor() {
        return mKeyTextColor;
    }

    public Drawable getKeyEnterBackgroundDrawable() {
        return mKeyEnterBackground;
    }

    public ColorStateList getKeyEnterTextColor() {
        return mKeyEnterTextColor;
    }

    public Drawable getKeyEnterIcon() {
        return mKeyEnterIcon;
    }

    public Typeface getTypeface() {
        return mTypeface;
    }

    public int getKeyboardHeight() {
        return mKeyboardHeight;
    }

    public int getKeyboardHorizontalPadding() {
        return mKeyboardHorizontalPadding;
    }

    public int getKeyboardVerticalPadding() {
        return mKeyboardVerticalPadding;
    }

    public int getKeyGap() {
        return mKeyGap;
    }

    public int getKeyTextSize() {
        return mKeyTextSize;
    }

    public int getKeyGlobeIconSize() {
        return mKeyGlobeIconSize;
    }

    public ColorStateList getKeyPopupTextColor() {
        return mKeyPopupTextColor;
    }


    public Drawable getKeyPopupBackground() {
        return mKeyPopupBackground;
    }


    @Override
    public String toString() {
        return "Theme{" +
                "mContext=" + mContext +
                ", mKeyboardBackground=" + mKeyboardBackground +
                ", mKeyTextColor=" + mKeyTextColor +
                ", mKeyBackground=" + mKeyBackground +
                ", mKeyEnterBackground=" + mKeyEnterBackground +
                ", mKeyEnterTextColor=" + mKeyEnterTextColor +
                ", mKeyEnterIcon=" + mKeyEnterIcon +
                ", mTypeface=" + mTypeface +
                ", mKeyboardHeight=" + mKeyboardHeight +
                ", mKeyboardHorizontalPadding=" + mKeyboardHorizontalPadding +
                ", mKeyboardVerticalPadding=" + mKeyboardVerticalPadding +
                ", mKeyGap=" + mKeyGap +
                ", mKeyTextSize=" + mKeyTextSize +
                ", mKeyGlobeIconSize=" + mKeyGlobeIconSize +
                '}';
    }
}
