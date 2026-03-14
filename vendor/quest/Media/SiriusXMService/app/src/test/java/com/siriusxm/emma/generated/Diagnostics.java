package com.siriusxm.emma.generated;

public class Diagnostics extends Object{
    private transient long swigCPtr;

    public Diagnostics(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(Diagnostics obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public Diagnostics() {
    }

    public Diagnostics(Diagnostics other) {
    }

    public Status getSatDiagnostics(SatDiagnostics diagnostics) {
        return null;
    }

    public Status getIpDiagnostics(IpDiagnostics diagnostics) {
        return null;
    }

    public String cclVersion() {
        return "";
    }

    public Diagnostics.LineupDiagnostics lineupDiagnostics() {
        return null;
    }

    public Status dismissFault() {
        return null;
    }

    public Status dismissQueuedFaults() {
        return null;
    }

    public Status enableFactoryDefaultShutdown() {
        return null;
    }

    public Status enableWatchdog() {
        return null;
    }

    public Status sendLogs() {
        return null;
    }

    public boolean isNull() {
        return false;
    }

    public static final class ThreadCondition {

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static Diagnostics.ThreadCondition swigToEnum(int swigValue) {
            return null;
        }

        static {
        }
    }

    public static class ThreadDiagnostics {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public ThreadDiagnostics(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(Diagnostics.ThreadDiagnostics obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setLabel(String value) {
        }

        public String getLabel() {
            return "";
        }

        public void setCondition(Diagnostics.ThreadCondition value) {
        }

        public Diagnostics.ThreadCondition getCondition() {
            return null;
        }

        public void setElapsedSinceLastPing(long value) {
        }

        public long getElapsedSinceLastPing() {
            return 0L;
        }

        public ThreadDiagnostics() {
        }
    }

    public static class LineupDiagnostics {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public LineupDiagnostics(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(Diagnostics.LineupDiagnostics obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {

        }

        public void setSatChannelVersion(long value) {
        }

        public long getSatChannelVersion() {
            return 0L;
        }

        public void setSatCategoryVersion(long value) {
        }

        public long getSatCategoryVersion() {
            return 0L;
        }

        public void setSatCategoryMemberVersion(long value) {
        }

        public long getSatCategoryMemberVersion() {
            return 0L;
        }

        public void setIpChannelTableVersion(long value) {

        }

        public long getIpChannelTableVersion() {
            return 0L;
        }

        public void setIpCategoryTableVersion(long value) {

        }

        public long getIpCategoryTableVersion() {
            return 0L;
        }

        public void setIpCategoryMemberTableVersion(long value) {
        }

        public long getIpCategoryMemberTableVersion() {
            return 0L;
        }

        public void setLineupSource(String value) {

        }

        public String getLineupSource() {
            return "";
        }

        public LineupDiagnostics() {

        }
    }
}
