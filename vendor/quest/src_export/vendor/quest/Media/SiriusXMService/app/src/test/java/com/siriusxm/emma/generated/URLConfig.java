package com.siriusxm.emma.generated;

public class URLConfig {
    private transient long swigCPtr;

    public URLConfig(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(URLConfig obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public URLConfig() {
    }

    public URLConfig(URLConfig other) {
    }

    public String metricsConfigurationUrl() {
        return "";
    }

    public String resourceBundleUrl() {
        return "";
    }

    public String fordSyncFAQUrl() {
        return "";
    }

    public String FAQUrl() {
        return sxmapiJNI.URLConfig_FAQUrl(this.swigCPtr, this);
    }

    public String agreementsURL() {
        return "";
    }

    public String OACUrl() {
        return "";
    }

    public String getStarted() {
        return "";
    }

    public boolean OACUrlStatus() {
        return false;
    }

    public String subscriptionRegion() {
        return "";
    }

    public String partnerAuthRegistrationURL() {
        return "";
    }

    public String accountSignupURL() {
        return "";
    }

    public String feedbackUrl() {
        return "";
    }

    public boolean isNull() {
        return false;
    }
}
