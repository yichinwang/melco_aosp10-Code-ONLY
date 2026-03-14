package com.siriusxm.emma.generated;

import static org.powermock.api.mockito.PowerMockito.mock;

public class NeriticLink extends Object{

    private transient long swigCPtr;

    public NeriticLink(long cPtr, boolean cMemoryOwn) {

    }

    public static long getCPtr(NeriticLink obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public NeriticLink() {

    }

    public NeriticLink(StringType key) {

    }

    public NeriticLink(NeriticLink arg0) {

    }

    public NeriticLinkType getType() {
        return mock(NeriticLinkType.class);
    }

    public Status getApiNeriticLink(ApiNeriticLink apiLinkOut) {
        return null;
    }

    public Status getAppNeriticLink(AppNeriticLink appLinkOut) {
        return null;
    }

    public String rawLink() {
        return null;
    }

    public boolean isNull() {
        return false;
    }

    public static final class LinkType {
        private static NeriticLink.LinkType[] swigValues;
        private static int swigNext;

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static NeriticLink.LinkType swigToEnum(int swigValue) {
            return null;
        }

        static {

        }
    }
}
