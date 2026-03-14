/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerdrm;

/**
 * Wrapper for AsyncTask result
 */
final class Answer {
    public Answer(int _result, int _errorCode) {
        setResult(_result);
        setErrorCode(_errorCode);
    }

    public String getData() {
        return mData;
    }

    public void setData(String data) {
        mData = data;
    }

    public int getErrorCode() {
        return mErrorCode;
    }

    public void setErrorCode(int errorCode) {
        mErrorCode = errorCode;
    }

    public int getResult() {
        return mResult;
    }

    public void setResult(int result) {
        mResult = result;
    }

    public Answer(int _result, int _errorCode, String _data) {
        setResult(_result);
        setErrorCode(_errorCode);
        setData(_data);
    }

    private int mResult;
    private int mErrorCode;
    private String mData;
}
