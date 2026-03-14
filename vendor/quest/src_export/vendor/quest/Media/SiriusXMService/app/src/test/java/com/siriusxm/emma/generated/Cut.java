package com.siriusxm.emma.generated;

public class Cut {
    private transient long swigCPtr;

    public Cut(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(Cut obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public Cut() {
    }

    public Cut(Cut arg0) {
    }

    public String title() {
        return "";
    }

    public String contentInfo() {
        return "";
    }

    public Status getArtists(VectorArtist artists) {
        return null;
    }

    public Status getAlbum(Album album) {
        return null;
    }

    public Status getExternalIds(VectorExternalId extIds) {
        return null;
    }

    public boolean isCurrentlyPlaying() {
        return false;
    }

    public boolean songAlertAvailable() {
        return false;
    }

    public Status getSong(Song song) {
        return null;
    }

    public CutMarkerType markerType() {
        return null;
    }

    public PlayableItemType getItemType() {
        return null;
    }

    public boolean isNull() {
        return false;
    }

    public static final class Type {

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static Cut.Type swigToEnum(int swigValue) {
            return  null;
        }

        private Type(String swigName) {
        }

        private Type(String swigName, int swigValue) {
        }

        private Type(String swigName, Cut.Type swigEnum) {
        }

        static {
        }
    }
}
