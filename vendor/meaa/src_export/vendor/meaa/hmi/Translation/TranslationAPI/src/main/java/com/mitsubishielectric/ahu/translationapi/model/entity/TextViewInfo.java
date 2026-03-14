/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.entity;

import java.math.BigDecimal;
import java.util.Objects;

import static java.math.RoundingMode.HALF_UP;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public final class TextViewInfo implements Persistent {

    public interface Keys {
        String ID = "id";
        String STRING_ID = "string_id";
        String ISO_CODE_ID = "iso_code_id";
        String ACTUAL_TEXT = "actual_text";
        String WIDTH = "width";
        String HEIGHT = "height";
        String FONT_SIZE = "font_size";
        String LINE_COUNT = "line_count";
        String FONT_FACE = "font_face";
        String FONT_STYLE = "font_style";
        String TEXT_FIELD_ID = "text_field_id";
        String TRUNCATION_OVERFLOW = "truncation_overflow";
    }

    private final int mId;
    private int mStringId = 1;
    private String mActualText;
    private float mWidth;
    private float mHeight;
    private int mFontSize;
    private int mLineCount;
    private String mFontFace;
    private String mFontStyle;
    private String mTextFieldId;
    private float mTruncationOverflow;
    private int mISOCodeId = 1;

    public TextViewInfo(int id) {
        mId = id;
    }

    public TextViewInfo() {
        this(-1);
    }

    public int getId() {
        return mId;
    }

    public int getStringId() {
        return mStringId;
    }

    public float getWidth() {
        return mWidth;
    }

    public float getHeight() {
        return mHeight;
    }

    public int getFontSize() {
        return mFontSize;
    }

    public int getLineCount() {
        return mLineCount;
    }

    public String getFontFace() {
        return mFontFace;
    }

    public String getFontStyle() {
        return mFontStyle;
    }

    public String getTextFieldId() {
        return mTextFieldId;
    }

    public float getTruncationOverflow() {
        return mTruncationOverflow;
    }

    public String getActualText() {
        return mActualText;
    }

    public int getISOCodeId() {
        return mISOCodeId;
    }

    public void setStringId(int stringId) {
        mStringId = stringId;
    }

    public void setWidth(float width) {
        mWidth = getFormattedValue(width);
    }

    public void setHeight(float height) {
        mHeight = getFormattedValue(height);
    }

    public void setFontSize(int fontSize) {
        mFontSize = fontSize;
    }

    public void setLineCount(int lineCount) {
        mLineCount = lineCount;
    }

    public void setFontFace(String fontFace) {
        mFontFace = fontFace;
    }

    public void setFontStyle(String fontStyle) {
        mFontStyle = fontStyle;
    }

    public void setTextFieldId(String textFieldId) {
        mTextFieldId = textFieldId;
    }

    public void setTruncationOverflow(float truncationOverflow) {
        mTruncationOverflow = getFormattedValue(truncationOverflow);
    }

    public void setActualText(String actualText) {
        mActualText = actualText;
    }

    public void setISOCodeId(int ISOCodeId) {
        mISOCodeId = ISOCodeId;
    }

    private float getFormattedValue(float input) {
        BigDecimal bigDecimal = new BigDecimal(input).setScale(2, HALF_UP);
        return bigDecimal.floatValue();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TextViewInfo that = (TextViewInfo) o;
        return mId == that.mId &&
                mStringId == that.mStringId &&
                Float.compare(that.mWidth, mWidth) == 0 &&
                Float.compare(that.mHeight, mHeight) == 0 &&
                mFontSize == that.mFontSize &&
                mLineCount == that.mLineCount &&
                Float.compare(that.mTruncationOverflow, mTruncationOverflow) == 0 &&
                mISOCodeId == that.mISOCodeId &&
                Objects.equals(mActualText, that.mActualText) &&
                Objects.equals(mTextFieldId, that.mTextFieldId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mId, mStringId, mActualText, mWidth, mHeight, mFontSize, mLineCount, mTextFieldId, mTruncationOverflow, mISOCodeId);
    }
}
