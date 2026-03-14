/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.viewsupportlib;

import android.graphics.Typeface;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class R1Attrs {

    private R1Attrs(){}

    /**
     * Sets the background to a given Color, or remove the background.
     *
     * @attr backgroundColorId
     *
     * {@link android.view.View#setBackground}
     */
    public static final String ATTR_BG_COLOR_ID = "backgroundColorId";
    /**
     * Sets the background to a given Drawable, or remove the background.
     *
     * @attr backgroundDrawableId
     *
     * {@link android.view.View#setBackground}
     */
    public static final String ATTR_BG_DRAWABLE_ID = "backgroundDrawableId";

    /**
     *  Sets a drawable as the content of this ImageView.
     *
     * @attr srcDrawableId
     *
     * {@link android.widget.ImageView#setBackground}
     */
    public static final String ATTR_SRC_DRAWABLE_ID = "srcDrawableId";

    /**
     * Sets a text through {@link android.widget.TextView#setText(CharSequence)}
     * that provided from CSV file
     *
     * @attr stringId
     * {@link android.widget.TextView#setText(CharSequence)}
     */
    public static final String ATTR_STRING_ID = "stringId";

    /**
     * Sets the text color for all the states (normal, selected,
     * focused) to be this color.
     *
     * @attr textColorId
     *
     * {@link android.widget.TextView#setTextColor(int)}
     */
    public static final String ATTR_TEXT_COLOR = "textColorId";

    /**
     * Sets the default text size to a given value.
     *
     * @attr textSizeId
     *
     * {@link android.widget.TextView#setTextSize(float)}
     */
    public static final String ATTR_TEXT_SIZE = "textSizeId";

    /**
     * Sets the typeface in which the text should be displayed.
     *
     * @attr fontId
     *
     * {@link android.widget.TextView#setTypeface(Typeface)}
     */
    public static final String ATTR_FONT_ID = "fontId";
}
