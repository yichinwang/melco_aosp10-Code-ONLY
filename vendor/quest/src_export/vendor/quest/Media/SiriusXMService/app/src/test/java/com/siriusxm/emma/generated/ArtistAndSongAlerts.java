package com.siriusxm.emma.generated;

import android.icu.text.ScientificNumberFormatter;

public class ArtistAndSongAlerts extends Object {

    private transient long swigCPtr;

    public ArtistAndSongAlerts(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(ArtistAndSongAlerts obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public ArtistAndSongAlerts() {
    }

    public Status getAlerts(VectorArtistAndSongAlert alerts) {
        return null;
    }

    public Status addAlert(ArtistAndSongAlert alert) {
        return null;
    }

    public Status disableAlert(ArtistAndSongAlert alert) {
        return null;
    }

    public Status enableAlert(ArtistAndSongAlert alert) {
        return null;
    }

    public Status removeAlert(ArtistAndSongAlert alert) {
        return null;
    }

    public Status removeAllAlerts() {
        return null;
    }

    public Status enableAlerts() {
        return null;
    }

    public Status disableAlerts() {
        return null;
    }

    public boolean areAlertsEnabled() {
        return false;
    }

    public boolean isAlert(Cut song) {
        return false;
    }

    public boolean isAlert(Artist artist) {
        return false;
    }

    public static final class Alert {

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static ArtistAndSongAlerts.Alert swigToEnum(int swigValue) {
            return null;
        }

        static {
        }
    }
}
