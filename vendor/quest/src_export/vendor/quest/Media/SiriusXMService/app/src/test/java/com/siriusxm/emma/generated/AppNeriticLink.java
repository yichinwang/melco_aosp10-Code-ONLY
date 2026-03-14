package com.siriusxm.emma.generated;

public class AppNeriticLink extends  Object{
    private transient long swigCPtr;

    public AppNeriticLink(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(AppNeriticLink obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public AppNeriticLink() {
    }

    public AppNeriticLink(StringType screen, StringType param, StringType guid) {
    }

    public AppNeriticLink(StringType screen, StringType param) {
    }

    public AppNeriticLink(AppNeriticLink arg0) {

    }

    public String getScreen() {
        return "";
    }

    public String getParam() {
        return "";
    }

    public String getContextGuid() {
        return "";
    }

    public MapStringType getScreenParams() {
        return null;
    }

    public Status getChannel(LiveChannel liveChannel) {
        return null;
    }

    public Status getCategory(Category category) {
        return null;
    }

    public Status getSuperCategory(SuperCategory out) {
        return null;
    }

    public AsyncStatus getMoreLikeThis(Recommendations out) {
        return null;
    }

    public boolean isNull() {
        return sxmapiJNI.AppNeriticLink_isNull(this.swigCPtr, this);
    }
}
