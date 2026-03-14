/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.textviewsupportlib;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Oleksandr Strelchuk on 16.08.18.
 * <p>
 * This logger is used whenever translated text truncates. It records some major text info
 * such us width, height, size, id etc.
 */
public final class TranslationLogger {
    private static final String TAG = TranslationLogger.class.getSimpleName();

    public static void logTextInfo(TextLogInfo textLogInfo) {
        GLog.w(TAG, textLogInfo.toString());
    }

    static class TextLogInfo {
        private String mStringId;
        private String mText;
        private int mWidth;
        private int mHeight;
        private int mFontSize;
        private int mLineCount;
        private int mTruncationOverflow;
        private String mFontFace;
        private String mFontStyle;
        private String mTextFieldId;
        private String mISOCode;

        public String getStringId() {
            return mStringId;
        }

        public String getText() {
            return mText;
        }

        public int getWidth() {
            return mWidth;
        }

        public int getHeight() {
            return mHeight;
        }

        public int getFontSize() {
            return mFontSize;
        }

        public int getLineCount() {
            return mLineCount;
        }

        public int getTruncationOverflow() {
            return mTruncationOverflow;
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

        public String getISOCode() {
            return mISOCode;
        }

        public void setStringId(String stringId) {
            mStringId = stringId;
        }

        /**
         * The method serves more to simplify debugging.
         * Allows you to make sure that for each locale the corresponding value of the text is used.
         * @param text text value which is currently displayed.
         *             Since this value is going to be stored in the database,
         *             escaping of single quote character is required to use the text in SQL queries.
         */
        public void setText(String text) {
            if (text.contains("'")) {
                text = text.replace("'", "''");
            }
            mText = text;
        }

        public void setWidth(int width) {
            mWidth = width;
        }

        public void setHeight(int height) {
            mHeight = height;
        }

        public void setFontSize(int fontSize) {
            mFontSize = fontSize;
        }

        public void setLineCount(int lineCount) {
            mLineCount = lineCount;
        }

        public void setTruncationOverflow(int truncationOverflow) {
            mTruncationOverflow = truncationOverflow;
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

        public void setISOCode(String ISOCode) {
            mISOCode = ISOCode;
        }

        @Override
        public String toString() {
            final StringBuilder sb = new StringBuilder();
            sb.append("{TextViewInfo :");
            sb.append(", Text=").append(mText);
            sb.append(", Width=").append(mWidth);
            sb.append(", Height=").append(mHeight);
            sb.append(", FontSize=").append(mFontSize);
            sb.append(", LineCount=").append(mLineCount);
            sb.append(", FontFace=").append(mFontFace);
            sb.append(", FontStyle=").append(mFontStyle);
            sb.append(", TextFieldId=").append(mTextFieldId);
            sb.append(", SystemLocale=").append(mISOCode);
            sb.append("}");
            return sb.toString();
        }
    }

    private TranslationLogger() {
        GLog.initLogdog(Logger.MEAA_TRUNCATION_FUNCTION_ID);
    }
}
