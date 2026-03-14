/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.textviewsupportlib;

import android.content.Context;
import android.graphics.Canvas;
import androidx.annotation.NonNull;
import android.util.AttributeSet;
import android.view.View;
import android.widget.CheckBox;
import android.widget.RemoteViews;

import java.util.Map;

import com.mitsubishielectric.ahu.viewsupportlib.R1ThemeEntity;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 *
 * The checkbox is used to log and store some info when truncation
 * of text is occurred.
 */
@RemoteViews.RemoteView
public class R1CheckBox extends CheckBox implements R1TextViewSupport, R1ThemeEntity {

    private TextReporter mTextReporter;

    public R1CheckBox(Context context) {
        super(context);
        init(context);
    }

    public R1CheckBox(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
        parseAttributes(attrs);
    }

    public R1CheckBox(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
        parseAttributes(attrs);
    }

    @Override
    public void parseAttributes(AttributeSet attrs) {
        R1ThemeEntity.super.parseAttributes(attrs);
        mTextReporter.parseAttributes(attrs);
    }


    private void init(Context context) {
        mTextReporter = new TextReporter(context, this);
    }

    @Override
    protected final void onDraw(Canvas canvas) {
        onPreDraw(canvas);
        super.onDraw(canvas);
        mTextReporter.onDraw(canvas);
        onPostDraw(canvas);
    }

    @Override
    protected final void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        onSizeChangedSupport(w, h, oldw, oldh);
        mTextReporter.onSizeChanged(w, h, oldw, oldh);
    }

    @Override
    @android.view.RemotableViewMethod
    public void setChecked(boolean checked) {
        super.setChecked(checked);
    }

    @Override
    @android.view.RemotableViewMethod
    public void setButtonDrawable(int resId) {
        super.setButtonDrawable(resId);
    }

    @android.view.RemotableViewMethod
    public void setCheckedEx(int checked) {
        boolean ischecked = (checked==0) ? false : true;
        super.setChecked(ischecked);
    }

    @Override
    public void setStringId(@NonNull String value) {
        mTextReporter.setStringId(value);
    }

    @Override
    public void updateResources() {
        R1ThemeEntity.super.updateResources();
        mTextReporter.updateResources();
    }

    @NonNull
    @Override
    public final View view() {
        return this;
    }

    @NonNull
    @Override
    public final Map<String, String> values() {
        return mTextReporter.getValues();
    }
}
