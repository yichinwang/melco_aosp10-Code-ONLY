/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package jp.co.omronsoft.openwnncn.theme;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.Log;

import jp.co.omronsoft.openwnncn.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class Theme {
    private static final String TAG = Theme.class.getSimpleName();

    private static final Theme sInstance = new Theme();

    private Drawable mKeyboardBackground;
    //regular key
    private ColorStateList mKeyTextColor;
    private Drawable mKeyBackground;
    //enter key
    private Drawable mKeyEnterBackground;
    private Drawable mKeyEnterIcon;
    private ColorStateList mKeyEnterTextColor;

    //typeface
    private Typeface mTypeface;
    private int mKeyTextSizeRegular;
    private int mBaselineMain;
    private int mBaseline1;
    private int mBaseline2;

    // keyboard/key sizes
    private int mKeyboardHeight;


    public static Theme getInstance() {
        return sInstance;
    }

    public void updateResources(Context context) {
        GLog.d(TAG, "updateResources");

        Resources resources = context.getResources();
        mKeyboardBackground = resources.getDrawable(hmi.common.resources.R.drawable.keyboard_bg, context.getTheme());
        //regular key
        mKeyTextColor = resources.getColorStateList(hmi.common.resources.R.color.color_keyboard_bt_fg_text_color_1, context.getTheme());
        mKeyBackground = resources.getDrawable(hmi.common.resources.R.drawable.keyboard_bt_bg, context.getTheme());
        //enter key
        mKeyEnterBackground = resources.getDrawable(hmi.common.resources.R.drawable.keyboard_confirm_bt_bg, context.getTheme());
        mKeyEnterIcon = resources.getDrawable(hmi.common.resources.R.drawable.keyboard_confirm_bt_selector, context.getTheme());
        mKeyEnterTextColor = resources.getColorStateList(hmi.common.resources.R.color.color_keyboard_confirm_bt_fg_text_color_1, context.getTheme());
        //typeface
        mTypeface = resources.getFont(hmi.common.resources.R.font.MYingHei_18030_Lt_ForFCA);
        mKeyTextSizeRegular = resources.getDimensionPixelSize(R.dimen.key_text_size_regular);
        mBaselineMain = resources.getDimensionPixelSize(R.dimen.key_baseline_main);
        mBaseline1 = resources.getDimensionPixelSize(R.dimen.key_baseline_1);
        mBaseline2 = resources.getDimensionPixelSize(R.dimen.key_baseline_2);

        // keyboard/key sizes
        mKeyboardHeight = resources.getDimensionPixelSize(R.dimen.keyboard_height);

        GLog.d(TAG, "updateResources: " + this.toString());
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

    public int getKeyTextSizeRegular() {
        return mKeyTextSizeRegular;
    }

    public int getBaselineMain() {
        return mBaselineMain;
    }

    public int getBaseline1() {
        return mBaseline1;
    }

    public int getBaseline2() {
        return mBaseline2;
    }

    public int getKeyboardHeight() {
        return mKeyboardHeight;
    }

    public int getCandidateTextColor(final Context context) {
        Resources resources = context.getResources();
        return resources.getColor(hmi.common.resources.R.color.color_keyboard_candidate_bt_fg_text_color_1, context.getTheme());
    }

    @Override
    public String toString() {
        return "Theme{" +
                "mKeyboardBackground=" + mKeyboardBackground +
                ", mKeyTextColor=" + mKeyTextColor +
                ", mKeyBackground=" + mKeyBackground +
                ", mKeyEnterBackground=" + mKeyEnterBackground +
                ", mKeyEnterIcon=" + mKeyEnterIcon +
                ", mKeyEnterTextColor=" + mKeyEnterTextColor +
                ", mTypeface=" + mTypeface +
                ", mKeyTextSizeRegular=" + mKeyTextSizeRegular +
                ", mBaselineMain=" + mBaselineMain +
                ", mBaseline1=" + mBaseline1 +
                ", mBaseline2=" + mBaseline2 +
                ", mKeyboardHeight=" + mKeyboardHeight +
                '}';
    }
}
