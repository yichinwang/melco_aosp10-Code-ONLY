/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.entity;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */


import com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Serves to generate reports about string truncations from kind of pivot table from:
 * string_info
 * text_view_info
 * translation
 * iso_code
 * Represent a single line of report.
 */
public final class StringReport {
    private static final int NUMBER_OF_SUPPORTED_LANGUAGES = 22;

    private String mStringId;
    private String mProductVariant;
    private String mReferenceText;
    private String mLocalizationId;
    private String mApp;
    private String mContextComments;
    private String mState;
    private String mStateDetail;
    private float mWidth;
    private float mHeight;
    private int mFontSize;
    private int mLineCount;
    private String mFontFace;
    private String mFontStyle;
    private String mTextFieldId;
    private float mTruncationOverflow;
    private String mTranslatorComments;
    private final Map<String, String> mTranslations = new LinkedHashMap<>(NUMBER_OF_SUPPORTED_LANGUAGES);

    public String getStringId() {
        return mStringId;
    }

    public void setStringId(String stringId) {
        mStringId = stringId;
    }

    public String getProductVariant() {
        return mProductVariant;
    }

    public void setProductVariant(String productVariant) {
        mProductVariant = productVariant;
    }

    public String getReferenceText() {
        return mReferenceText;
    }

    public void setReferenceText(String referenceText) {
        mReferenceText = referenceText;
    }

    public String getLocalizationId() {
        return mLocalizationId;
    }

    public void setLocalizationId(String localizationId) {
        mLocalizationId = localizationId;
    }

    public String getApp() {
        return mApp;
    }

    public void setApp(String app) {
        mApp = app;
    }

    public String getContextComments() {
        return mContextComments;
    }

    public void setContextComments(String contextComments) {
        mContextComments = contextComments;
    }

    public String getState() {
        return mState;
    }

    public void setState(String state) {
        mState = state;
    }

    public String getStateDetail() {
        return mStateDetail;
    }

    public void setStateDetail(String stateDetail) {
        mStateDetail = stateDetail;
    }

    public float getWidth() {
        return mWidth;
    }

    public void setWidth(float width) {
        mWidth = width;
    }

    public float getHeight() {
        return mHeight;
    }

    public void setHeight(float height) {
        mHeight = height;
    }

    public int getFontSize() {
        return mFontSize;
    }

    public void setFontSize(int fontSize) {
        mFontSize = fontSize;
    }

    public int getLineCount() {
        return mLineCount;
    }

    public void setLineCount(int lineCount) {
        mLineCount = lineCount;
    }

    public String getFontFace() {
        return mFontFace;
    }

    public void setFontFace(String fontFace) {
        mFontFace = fontFace;
    }

    public String getFontStyle() {
        return mFontStyle;
    }

    public void setFontStyle(String fontStyle) {
        mFontStyle = fontStyle;
    }

    public String getTextFieldId() {
        return mTextFieldId;
    }

    public void setTextFieldId(String textFieldId) {
        mTextFieldId = textFieldId;
    }

    public float getTruncationOverflow() {
        return mTruncationOverflow;
    }

    public void setTruncationOverflow(float truncationOverflow) {
        mTruncationOverflow = truncationOverflow;
    }

    public String getTranslatorComments() {
        return mTranslatorComments;
    }

    public void setTranslatorComments(String translatorComments) {
        mTranslatorComments = translatorComments;
    }

    public String getTranslationForLocale(@ISOCodeName String locale) {
        return mTranslations.get(locale);
    }

    public Map<String, String> getTranslations() {
        return mTranslations;
    }

    public void addTranslationForLocale(@ISOCodeName String locale, String value) {
        mTranslations.put(locale, value);
    }

    public void addTranslations(Map<String, String> translations) {
        mTranslations.putAll(translations);
    }
}
