/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.entity;

import java.util.Objects;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public class StringInfo implements Persistent {

    public interface Keys {
        String ID = "id";
        String NAME = "name";
        String REFERENCE_TEXT = "reference_text";
        String LOCALIZATION_ID = "localization_id";
        String APP = "app";
        String CONTEXT_COMMENTS = "context_comments";
        String STATE_ID = "state_id";
        String STATE_DETAIL = "state_detail";
        String TRANSLATOR_COMMENTS = "translator_comments";
        String TRUNCATION_COUNT = "truncation_count";
    }

    private final int mId;
    private final String mName;
    private String mReferenceText;
    private String mLocalizationId;
    private String mApp;
    private String mContextComments;
    private int mStateId;
    private String mStateDetail;
    private String mTranslatorComments;
    private int mTruncationCount;

    public StringInfo(int id, String name) {
        mId = id;
        mName = name;
    }

    public StringInfo(String name) {
        this(0, name);
    }

    @Override
    public int getId() {
        return mId;
    }

    public String getName() {
        return mName;
    }

    public String getReferenceText() {
        return mReferenceText;
    }

    public String getLocalizationId() {
        return mLocalizationId;
    }

    public String getApp() {
        return mApp;
    }

    public String getContextComments() {
        return mContextComments;
    }

    public int getStateId() {
        return mStateId;
    }

    public String getStateDetail() {
        return mStateDetail;
    }

    public String getTranslatorComments() {
        return mTranslatorComments;
    }

    public int getTruncationCount() {
        return mTruncationCount;
    }

    public void setReferenceText(String referenceText) {
        mReferenceText = referenceText;
    }

    public void setLocalizationId(String localizationId) {
        mLocalizationId = localizationId;
    }

    public void setApp(String app) {
        mApp = app;
    }

    public void setContextComments(String contextComments) {
        mContextComments = contextComments;
    }

    public void setStateId(int stateId) {
        mStateId = stateId;
    }

    public void setStateDetail(String stateDetail) {
        mStateDetail = stateDetail;
    }

    public void setTranslatorComments(String translatorComments) {
        mTranslatorComments = translatorComments;
    }

    public void setTruncationCount(int truncationCount) {
        mTruncationCount = truncationCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StringInfo that = (StringInfo) o;
        return mId == that.mId &&
                mTruncationCount == that.mTruncationCount &&
                Objects.equals(mName, that.mName) &&
                Objects.equals(mReferenceText, that.mReferenceText);
    }

    @Override
    public int hashCode() {

        return Objects.hash(mId, mName, mReferenceText, mTruncationCount);
    }

    @Override
    public String toString() {
        return "StringInfo{" +
                "mId=" + mId +
                ", mName='" + mName + '\'' +
                ", mReferenceText='" + mReferenceText + '\'' +
                ", mLocalizationId='" + mLocalizationId + '\'' +
                ", mApp='" + mApp + '\'' +
                ", mContextComments='" + mContextComments + '\'' +
                ", mStateId=" + mStateId +
                ", mStateDetail='" + mStateDetail + '\'' +
                ", mTranslatorComments='" + mTranslatorComments + '\'' +
                ", mTruncationCount='" + mTruncationCount + '\'' +
                '}';
    }
}
