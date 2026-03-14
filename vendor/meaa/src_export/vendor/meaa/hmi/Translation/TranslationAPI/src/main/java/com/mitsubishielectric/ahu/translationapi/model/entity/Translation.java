/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.entity;

import java.util.Objects;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public class Translation implements Persistent {

    public interface Keys {
        String ID = "id";
        String PRODUCT_VARIANT_ID = "product_variant_id";
        String STRING_ID = "string_id";
        String ISO_CODE_ID = "iso_code_id";
        String TEXT_VALUE = "text_value";
    }

    private final int mId;
    private final int mProductVariantId;
    private final int mStringId;
    private final int mISOCodeId;
    private String mTextValue;

    public Translation(int id, int variantId, int stringId, int isoCodeId, String text) {
        mId = id;
        mProductVariantId = variantId;
        mStringId = stringId;
        mISOCodeId = isoCodeId;
        mTextValue = text;
    }

    public Translation(int variantId, int stringId, int isoCodeId, String text) {
        this(0, variantId, stringId, isoCodeId, text);
    }

    @Override
    public int getId() {
        return mId;
    }

    public int getProductVariantId() {
        return mProductVariantId;
    }

    public int getStringId() {
        return mStringId;
    }

    public int getISOCodeId() {
        return mISOCodeId;
    }

    public String getTextValue() {
        return mTextValue;
    }

    public void setTextValue(String textValue) {
        mTextValue = textValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Translation that = (Translation) o;
        return mId == that.mId &&
                mProductVariantId == that.mProductVariantId &&
                mStringId == that.mStringId &&
                mISOCodeId == that.mISOCodeId &&
                Objects.equals(mTextValue, that.mTextValue);
    }

    @Override
    public int hashCode() {

        return Objects.hash(mId, mProductVariantId, mStringId, mISOCodeId, mTextValue);
    }

    @Override
    public String toString() {
        return "Translation{" +
                "mId=" + mId +
                ", mProductVariantId=" + mProductVariantId +
                ", mStringId=" + mStringId +
                ", mISOCodeId=" + mISOCodeId +
                ", mTextValue='" + mTextValue + '\'' +
                '}';
    }
}
