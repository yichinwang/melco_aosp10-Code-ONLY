/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.entity;

import java.util.Objects;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public final class ISOCode implements Persistent {

    public interface Keys {
        String ID = "id";
        String NAME = "name";
        String LANGUAGE = "language";
        String COUNTRY = "country";
    }

    private final int mId;
    private final String mCode;
    private String mLanguage;
    private String mCountry;

    public ISOCode(int id, String code) {
        mId = id;
        mCode = code;
    }

    public ISOCode (String code) {
        this(0, code);
    }

    @Override
    public int getId() {
        return mId;
    }

    public String getCode() {
        return mCode;
    }

    public String getLanguage() {
        return mLanguage;
    }

    public String getCountry() {
        return mCountry;
    }

    public void setLanguage(String language) {
        mLanguage = language;
    }

    public void setCountry(String country) {
        mCountry = country;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final ISOCode isoCode = (ISOCode) o;
        return mId == isoCode.mId &&
                Objects.equals(mCode, isoCode.mCode) &&
                Objects.equals(mLanguage, isoCode.mLanguage) &&
                Objects.equals(mCountry, isoCode.mCountry);
    }

    @Override
    public int hashCode() {

        return Objects.hash(mId, mCode, mLanguage, mCountry);
    }

    @Override
    public String toString() {
        return "ISOCodeName{" +
                "mId=" + mId +
                ", mCode='" + mCode + '\'' +
                ", mLanguage='" + mLanguage + '\'' +
                ", mCountry='" + mCountry + '\'' +
                '}';
    }
}
