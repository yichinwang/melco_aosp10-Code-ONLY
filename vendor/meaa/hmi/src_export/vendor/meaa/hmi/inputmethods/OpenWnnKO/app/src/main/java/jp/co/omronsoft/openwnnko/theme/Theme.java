/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package jp.co.omronsoft.openwnnko.theme;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import androidx.core.content.ContextCompat;
import android.util.Log;

import jp.co.omronsoft.openwnnko.R;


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
    private Drawable mKeyEnterIcon;
    private ColorStateList mKeyEnterTextColor;


    //sticky key
    private Drawable mKeyStickyBackground;
    //typeface
    private Typeface mTypeface;
    private int mKeyIconSize;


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
            Log.d(TAG, "Theme is used before initialization");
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
        Log.d(TAG, "updateResources");

        mKeyboardBackground = mContext.getResources().getDrawable(hmi.common.resources.R.drawable.keyboard_bg, mContext.getTheme());
        //regular key
        mKeyTextColor = mContext.getResources().getColorStateList(hmi.common.resources.R.color.color_keyboard_bt_fg_text_color_1, mContext.getTheme());
        mKeyBackground = mContext.getResources().getDrawable(hmi.common.resources.R.drawable.keyboard_bt_bg, mContext.getTheme());
        //enter key
        mKeyEnterBackground = mContext.getResources().getDrawable(hmi.common.resources.R.drawable.keyboard_confirm_bt_bg, mContext.getTheme());
        mKeyEnterIcon = mContext.getResources().getDrawable(hmi.common.resources.R.drawable.keyboard_confirm_bt_selector, mContext.getTheme());
        mKeyEnterTextColor = mContext.getResources().getColorStateList(hmi.common.resources.R.color.color_keyboard_confirm_bt_fg_text_color_1, mContext.getTheme());
        //sticky key
        final int highlightKeyBackgroundColor = ContextCompat.getColor(mContext,
                hmi.common.resources.R.color.keyboard_highlight_color);
        mKeyStickyBackground = new ColorDrawable(highlightKeyBackgroundColor);
        //typeface
        mTypeface = mContext.getResources().getFont(hmi.common.resources.R.font.SeolSans_Lt_ForFCA);
        mKeyIconSize = mContext.getResources().getDimensionPixelSize(R.dimen.key_icon_size);

        Log.d(TAG, "updateResources: " + this.toString());
    }

    public Drawable getKeyboardBackground() {
        return mKeyboardBackground;
    }

    public Drawable getKeyBackgroundDrawable() {
        return mKeyBackground;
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

    public Drawable getStickyKeyBackgroundDrawable() {
        return mKeyStickyBackground;
    }

    public int getKeyIconSize() {
        return mKeyIconSize;
    }

    @Override
    public String toString() {
        return "Theme{" +
                "mContext=" + mContext +
                ", mKeyboardBackground=" + mKeyboardBackground +
                ", mKeyTextColor=" + mKeyTextColor +
                ", mKeyBackground=" + mKeyBackground +
                ", mKeyEnterTextColor=" + mKeyEnterTextColor +
                ", mKeyEnterIcon=" + mKeyEnterIcon +
                ", mKeyEnterBackground=" + mKeyEnterBackground +
                ", mKeyStickyBackground=" + mKeyStickyBackground +
                ", mTypeface=" + mTypeface +
                ", mKeyIconSize=" + mKeyIconSize +
                '}';
    }
}