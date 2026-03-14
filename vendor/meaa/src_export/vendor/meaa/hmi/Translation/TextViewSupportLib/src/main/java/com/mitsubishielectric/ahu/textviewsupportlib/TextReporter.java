/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.textviewsupportlib;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Build;
import androidx.annotation.NonNull;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.widget.TextView;

import com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo;
import com.mitsubishielectric.ahu.translationapi.providers.TranslationManagement;
import com.mitsubishielectric.ahu.translationapi.providers.TranslationManagementImpl;
//import com.mitsubishielectric.fw.hmi.resources.ColorArrays;
//import com.mitsubishielectric.fw.hmi.resources.DimenArrays;
//import com.mitsubishielectric.fw.hmi.resources.FontArrays;
//import com.mitsubishielectric.fw.hmi.resources.ResourceManager;
//import com.mitsubishielectric.fw.hmi.resources.StringConst;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.mitsubishielectric.ahu.viewsupportlib.R1Attrs;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 * <p>
 * Internal component. Must be used only inside this library
 * <p/>
 * This TextReporter is used to log and store some info from ui components:
 * {@link com.mitsubishielectric.ahu.textviewsupportlib.R1TextView},
 * {@link com.mitsubishielectric.ahu.textviewsupportlib.R1Button},
 * {@link com.mitsubishielectric.ahu.textviewsupportlib.R1CheckBox},
 * {@link com.mitsubishielectric.ahu.textviewsupportlib.R1RadioButton},
 * {@link com.mitsubishielectric.ahu.textviewsupportlib.R1TextClock}
 * when truncation of text is occurred.
 */
final class TextReporter {

    private static final boolean ENABLE_SAVE_VIEW_INFO = false;

    private TranslationManagement mTranslationManagement;

    private final Rect mTextBounds = new Rect();
    private final Rect mSelfBounds = new Rect();
    private final Map<String, String> mValues = new HashMap<>();
    private Context mContext;
    private TextView mTextView;
    private boolean LOGGING_ALLOWED;

    public TextReporter(Context context, TextView textView) {
        mContext = context;
        mTextView = textView;
        mTranslationManagement = new TranslationManagementImpl(context);
        LOGGING_ALLOWED = checkBuildType();
    }

    private boolean checkBuildType() {
        boolean result;
        switch (Build.TYPE) {
            case "userdebug":
            case "eng":
                result = true;
                break;
            case "user":
            default:
                result = false;

        }
        return result;
    }

    /**
     * Set stringId to bind common string resource with R1 view
     *
     * @param stringId
     */
    final void setStringId(@NonNull String stringId) {
        if (stringId != null) {
            mValues.put(R1Attrs.ATTR_STRING_ID, stringId);
//            mTextView.setText(ResourceManager.getString(mContext, stringId));
        }
    }

    final Map<String, String> getValues() {
        return mValues;
    }

    final void updateResources() {

        String stringId = mValues.get(R1Attrs.ATTR_STRING_ID);
        String colorId = mValues.get(R1Attrs.ATTR_TEXT_COLOR);
        String textSizeId = mValues.get(R1Attrs.ATTR_TEXT_SIZE);
        String fontId = mValues.get(R1Attrs.ATTR_FONT_ID);

//        if (!TextUtils.isEmpty(stringId)) {
//            mTextView.setText(ResourceManager.getString(mContext, stringId));
//        }
//        if (!TextUtils.isEmpty(colorId)) {
//            mTextView.setTextColor(ResourceManager.getColor(mContext, colorId));
//        }
//        if (!TextUtils.isEmpty(textSizeId)) {
//            mTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, ResourceManager.getDimension(mContext, textSizeId));
//        }
//        if (!TextUtils.isEmpty(fontId)) {
//            mTextView.setTypeface(ResourceManager.getFont(mContext, fontId));
//        }
    }

    /**
     * Used for parsing attributes from ui component
     *
     * @param attrs
     */
    void parseAttributes(AttributeSet attrs) {
//
//        if (attrs != null) {
//            for (int i = 0; i < attrs.getAttributeCount(); i++) {
//                String attrName = attrs.getAttributeName(i);
//                switch (attrName) {
//                    case R1Attrs.ATTR_STRING_ID:
//                        int attrStringIdValue = attrs.getAttributeIntValue(i, -1);
//                        String[] stringIds = StringConst.STRING_ID_ARRAY;
//                        if (attrStringIdValue != -1 && stringIds != null) {
//                            String resourceName = stringIds[attrStringIdValue];
//                            mValues.put(R1Attrs.ATTR_STRING_ID, resourceName);
//                            mTextView.setText(ResourceManager.getString(mContext, resourceName));
//                        }
//                        break;
//                    case R1Attrs.ATTR_TEXT_COLOR:
//                        int attrColorTextValue = attrs.getAttributeIntValue(i, -1);
//                        String[] textColorIds = ColorArrays.TEXTCOLORID_ARRAY;
//                        if (attrColorTextValue != -1 && textColorIds != null) {
//                            String resourceName = textColorIds[attrColorTextValue];
//                            mValues.put(R1Attrs.ATTR_TEXT_COLOR, resourceName);
//                            mTextView.setTextColor(ResourceManager.getColor(mContext, resourceName));
//                        }
//                        break;
//                    case R1Attrs.ATTR_TEXT_SIZE:
//                        int attrSizeTextValue = attrs.getAttributeIntValue(i, -1);
//                        String[] textSizeIds = DimenArrays.TEXTSIZEID_ARRAY;
//                        if (attrSizeTextValue != -1 && textSizeIds != null) {
//                            String resourceName = textSizeIds[attrSizeTextValue];
//                            mValues.put(R1Attrs.ATTR_TEXT_SIZE, resourceName);
//                            mTextView.setTextSize(TypedValue.COMPLEX_UNIT_PX,
//                                    ResourceManager.getDimensionPixelSize(mContext, resourceName));
//                        }
//                        break;
//                    case R1Attrs.ATTR_FONT_ID:
//                        int attrFontIdValue = attrs.getAttributeIntValue(i, -1);
//                        String[] fontIds = FontArrays.FONTID_ARRAY;
//                        if (attrFontIdValue != -1 && fontIds != null) {
//                            String resourceName = fontIds[attrFontIdValue];
//                            mValues.put(R1Attrs.ATTR_FONT_ID, resourceName);
//                            mTextView.setTypeface(ResourceManager.getFont(mContext, resourceName));
//                        }
//                        break;
//                }
//            }
//        }
    }

    /**
     * Must be called from ui component
     *
     * @param canvas the canvas used for TextView
     */
    void onDraw(Canvas canvas) {
        if (ENABLE_SAVE_VIEW_INFO) {
            final TextPaint paint = mTextView.getPaint();
            final String text = mTextView.getText().toString();
            paint.getTextBounds(text, 0, text.length(), mTextBounds);

            final TruncationTextInfo truncationTextInfo = getTruncationTextInfo();
            final TranslationLogger.TextLogInfo textLogInfo = retrieveTextInfo();
            textLogInfo.setTruncationOverflow(truncationTextInfo.truncationOverflow);
            storeInfo(textLogInfo);

            final boolean isTruncated = truncationTextInfo.isTruncated;

            if (isTruncated && LOGGING_ALLOWED) {
                TranslationLogger.logTextInfo(textLogInfo);
            }
        }
    }

    /**
     * Must be called from ui component
     * This is called during layout when the size of this view has changed.
     *
     * @param w    Current width of this view.
     * @param h    Current height of this view.
     * @param oldw Old width of this view.
     * @param oldh Old height of this view.
     */
    void onSizeChanged(int w, int h, int oldw, int oldh) {
        mSelfBounds.right = w;
        mSelfBounds.bottom = h;
    }

    private void storeInfo(TranslationLogger.TextLogInfo logInfo) {
        CompletableFuture.runAsync(() -> {
            final TextViewInfo textViewInfo = new TextViewInfo();
            textViewInfo.setActualText(logInfo.getText());
            textViewInfo.setTextFieldId(logInfo.getTextFieldId());
            textViewInfo.setWidth(convertPxToDp(logInfo.getWidth()));
            textViewInfo.setHeight(convertPxToDp(logInfo.getHeight()));
            textViewInfo.setFontSize(logInfo.getFontSize());
            textViewInfo.setLineCount(logInfo.getLineCount());
            textViewInfo.setFontFace(logInfo.getFontFace());
            textViewInfo.setFontStyle(logInfo.getFontStyle());
            textViewInfo.setTruncationOverflow(convertPxToDp(logInfo.getTruncationOverflow()));
            mTranslationManagement.addTextViewInfo(textViewInfo, mValues.get(R1Attrs.ATTR_STRING_ID), logInfo.getISOCode());
        });
    }

    private TruncationTextInfo getTruncationTextInfo() {
        final TruncationTextInfo truncationTextInfo = new TruncationTextInfo();
        final int measuredTextWidth = mTextBounds.width() / mTextView.getLineCount();
        final int measuredTextHeight = mTextView.getLineHeight() * mTextView.getLineCount();

        if (measuredTextWidth > mSelfBounds.width()) {
            truncationTextInfo.isTruncated = true;
            truncationTextInfo.truncationOverflow = measuredTextWidth - mSelfBounds.width();
        } else if (measuredTextHeight > mSelfBounds.height()) {
            truncationTextInfo.isTruncated = true;
            truncationTextInfo.truncationOverflow = measuredTextHeight - mSelfBounds.height();
        }
        return truncationTextInfo;
    }

    private TranslationLogger.TextLogInfo retrieveTextInfo() {
        String textFieldId;
        try {
            textFieldId = mContext.getResources().getResourceName(mTextView.getId());
        } catch (Resources.NotFoundException e) {
            textFieldId = "";
        }
        final int width = mTextView.getWidth();
        final int height = mTextView.getHeight();
        final int fontSize = (int) mTextView.getTextSize();
        final int lineCount = mTextView.getLineCount();

        final Typeface typeface = mTextView.getTypeface();
        //TODO explore how to get font name
        final String fontFace = "";
        String fontStyle = "";
        switch (typeface.getStyle()) {
            case Typeface.BOLD:
                fontStyle = "bold";
                break;
            case Typeface.ITALIC:
                fontStyle = "italic";
                break;
            case Typeface.NORMAL:
                fontStyle = "normal";
                break;
            case Typeface.BOLD_ITALIC:
                break;
        }
        Locale systemLocale = mTextView.getResources().getConfiguration().getLocales().get(0);
        String language = systemLocale.getLanguage();
        String country = systemLocale.getCountry();
        String isoCode = language.concat("_").concat(country);
        final TranslationLogger.TextLogInfo textLogInfo = new TranslationLogger.TextLogInfo();
        textLogInfo.setTextFieldId(textFieldId);
        textLogInfo.setText(mTextView.getText().toString());
        textLogInfo.setWidth(width);
        textLogInfo.setHeight(height);
        textLogInfo.setFontSize(fontSize);
        textLogInfo.setLineCount(lineCount);
        textLogInfo.setFontFace(fontFace);
        textLogInfo.setFontStyle(fontStyle);
        textLogInfo.setISOCode(isoCode);

        return textLogInfo;
    }

    private class TruncationTextInfo {
        boolean isTruncated;
        int truncationOverflow;
    }

    private float convertPxToDp(float px) {
        return px / mContext.getResources().getDisplayMetrics().density;
    }
}
