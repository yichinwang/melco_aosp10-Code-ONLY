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
import android.widget.RemoteViews;
import android.widget.TextClock;

import java.util.Locale;
import java.util.Map;

import com.mitsubishielectric.ahu.viewsupportlib.R1ThemeEntity;


/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
@RemoteViews.RemoteView
public class R1TextClock extends TextClock implements R1TextViewSupport, R1ThemeEntity {

    private TextReporter mTextReporter;
    private static final String ARABIC_LANGUAGE = "ar";

    public R1TextClock(Context context) {
        super(context);
        init(context);
    }

    public R1TextClock(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
        parseAttributes(attrs);
    }

    public R1TextClock(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
        parseAttributes(attrs);
    }

    public R1TextClock(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
        parseAttributes(attrs);
    }

    private void init(Context context) {
        mTextReporter = new TextReporter(context, this);
    }

    @Override
    public void setText(CharSequence text, BufferType type) {
        Locale locale = getResources().getConfiguration().getLocales().get(0);
        if (locale.getLanguage().equals(ARABIC_LANGUAGE)) {
            text = replaceArabicNumbers(text);
        }
        super.setText(text, type);
    }

    private String replaceArabicNumbers(CharSequence original) {
        if (original != null) {
            return original.toString()
                    .replaceAll("١", "1")
                    .replaceAll("٢", "2")
                    .replaceAll("٣", "3")
                    .replaceAll("٤", "4")
                    .replaceAll("٥", "5")
                    .replaceAll("٦", "6")
                    .replaceAll("٧", "7")
                    .replaceAll("٨", "8")
                    .replaceAll("٩", "9")
                    .replaceAll("٠", "0");
        }
        return null;
    }

    @Override
    public void updateResources() {
        R1ThemeEntity.super.updateResources();
        mTextReporter.updateResources();
    }

    @Override
    public void parseAttributes(AttributeSet attrs) {
        R1ThemeEntity.super.parseAttributes(attrs);
        mTextReporter.parseAttributes(attrs);
    }

    @NonNull
    @Override
    public View view() {
        return this;
    }

    @NonNull
    @Override
    public Map<String, String> values() {
        return mTextReporter.getValues();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        onPreDraw(canvas);
        super.onDraw(canvas);
        mTextReporter.onDraw(canvas);
        onPostDraw(canvas);
    }

    @Override
    public void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        onSizeChangedSupport(w, h, oldw, oldh);
        mTextReporter.onSizeChanged(w, h, oldw, oldh);
    }

    @Override
    public void setStringId(String value) {
        mTextReporter.setStringId(value);
    }
}
