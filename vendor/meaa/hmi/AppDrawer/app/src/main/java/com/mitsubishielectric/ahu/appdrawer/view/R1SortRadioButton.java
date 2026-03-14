/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.view;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.Gravity;

import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;
import com.mitsubishielectric.ahu.textviewsupportlib.R1RadioButton;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 * <p>
 * The custom RadioButton with programmatic setting CompoundDrawable for RTL support
 */
public final class R1SortRadioButton extends R1RadioButton {
    public R1SortRadioButton(Context context) {
        super(context);
        initCompoundDrawable();
    }

    public R1SortRadioButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        initCompoundDrawable();
    }

    public R1SortRadioButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initCompoundDrawable();
    }

    private void initCompoundDrawable() {
        //this setup programmatically way due to unsupported RTL though xml.
        if (Utils.isLocaleRtL()) {
            setCompoundDrawablesWithIntrinsicBounds(
                    hmi.common.resources.R.drawable.radio_btn_selector, 0, 0, 0);
        } else {
            setCompoundDrawablesWithIntrinsicBounds(
                    0, 0, hmi.common.resources.R.drawable.radio_btn_selector, 0);
        }
        Typeface typeface = getResources().getFont(hmi.common.resources.R.font.base_bk);
        setTypeface(typeface);
    }

    @Override
    public void setChecked(boolean checked) {
        super.setChecked(checked);
        initCompoundDrawable();
    }
}
