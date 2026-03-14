package com.siriusxm.emma.generated;

public class Banner extends Object{
    private transient long swigCPtr;

    public Banner(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(Banner obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public Banner() {
    }

    public Banner(Banner other) {
    }

    public boolean isNull() {
        return true;
    }

    public CategoryType category() {
        return null;
    }

    public LocalizableString text() {
        return null;
    }

    public static final class Category {
        public static final Banner.Category Unknown = new Banner.Category();
        public static final Banner.Category Connectivity = new Banner.Category();
        public static final Banner.Category Lifecycle = new Banner.Category();
        public static final Banner.Category Programming = new Banner.Category();
        public static final Banner.Category GameState = new Banner.Category();
        public static final Banner.Category ExplicitContent = new Banner.Category();
        public static final Banner.Category Lineup = new Banner.Category();
        public static final Banner.Category PrivacyMode = new Banner.Category();
        private static Banner.Category[] swigValues;
        private static int swigNext;

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static Banner.Category swigToEnum(int swigValue) {
            return  null;
        }

        static {
            swigValues = new Banner.Category[]{Unknown, Connectivity, Lifecycle, Programming, GameState, ExplicitContent, Lineup, PrivacyMode};
            swigNext = 0;
        }
    }

    public static class ResourceId {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public ResourceId(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(Banner.ResourceId obj) {
            return 0L;
        }


        public synchronized void delete() {
        }

        public static String getUnknown() {
            return "";
        }

        public static String getUnavailable() {
            return "";
        }

        public static String getSubscribeToListen() {
            return "";
        }

        public static String getUpgradeToListen() {
            return "";
        }

        public static String getNoDataPlan() {
            return "";
        }

        public static String getTryMe() {
            return "";
        }

        public static String getPrivacyMode() {
            return "";
        }

        public ResourceId() {
        }
    }
}