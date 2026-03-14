package com.siriusxm.emma.generated;

public class StatusCode {
    private transient long swigCPtr;
    protected transient boolean swigCMemOwn;
    public static final int SXM_E_OK = 0;
    public static final int SXM_E_BUS = 1;
    public static final int SXM_E_ERROR = 2;
    public static final int SXM_E_FAULT = 3;
    public static final int SXM_E_INVAL = 4;
    public static final int SXM_E_NOENT = 5;
    public static final int SXM_E_NOMEM = 6;
    public static final int SXM_E_PIPE = 7;
    public static final int SXM_E_STATE = 8;
    public static final int SXM_E_THREAD = 9;
    public static final int SXM_E_TIMEOUT = 10;
    public static final int SXM_E_CORRUPT = 11;
    public static final int SXM_E_UNSUPPORTED = 12;
    public static final int SXM_E_RESOURCE = 13;
    public static final int SXM_E_UPDATING = 14;
    public static final int SXM_E_RESET = 15;
    public static final int SXM_E_NO_DB = 16;
    public static final int SXM_E_BAD_DB = 17;
    public static final int SXM_E_NO_LOCS = 514;
    public static final int SXM_E_BAD_LOCS = 515;
    public static final int SXM_E_NO_STATES = 516;
    public static final int SXM_E_BAD_STATES = 517;
    public static final int SXM_E_NO_SUBNOTIFICATION = 518;
    public static final int SXM_E_BAD_CRC = 600;
    public static final int SXM_E_PATHFILE_ERROR = 601;
    public static final int SXM_E_LINK_ESTABLISHED = 700;
    public static final int SXM_E_LINK_PENDING = 701;
    public static final int SXM_E_LINK_LOSS = 702;

    public StatusCode(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(StatusCode obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {

    }

    public StatusCode() {
    }

    public StatusCode(long code) {
    }

    public StatusCode(AsyncStatus asyncStatus) {
    }

    public StatusCode(Status status) {
    }

    public boolean isSuccessful() {
        return true;
    }

    public void setMStatusCode(long value) {
    }

    public long getMStatusCode() {
        return 0L;
    }
}
