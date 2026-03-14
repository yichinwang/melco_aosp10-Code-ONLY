package com.mitsubishielectric.ahu.efw.cms;

public enum Error {

    NO_ERROR(0, ""),
    PARSING_REQUEST_ERROR(1, "An error while parsing the request JSON."),
    WRAPPING_RESPONSE_ERROR(2, "An error while wrapping the response JSON."),
    WRONG_METHOD_ERROR(3, "An error due to wrong method in request JSON."),
    CMS_RESPONSE_TIMEOUT_ERROR(4, "CMS method was called, but response timed out."),
    REQUEST_JSON_IS_NULL_ERROR(5, "Request JSON is null."),
    REQUEST_JSON_IS_EMPTY_ERROR(6, "Request JSON is empty."),
    CMS_REMOTE_EXCEPTION_ERROR(7, "CMS method was called, but threw RemoteException."),
    UNEXPECTED_VALUE_IN_REQUEST_ERROR(8, "An error due to unexpected value in the "
            + "JSON request. ");

    private final int mCode;
    private String mMessage;

    Error(int code, String message) {
        mCode = code;
        mMessage = message;
    }

    public Error setMessage(String message) {
        mMessage = mMessage.concat(" ");
        mMessage = mMessage.concat(message);

        return this;
    }

    public String getMessage() {
        return mMessage;
    }

    public int getCode() {
        return mCode;
    }
}
