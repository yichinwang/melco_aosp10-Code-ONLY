package com.siriusxm.emma.generated;

import static org.mockito.Mockito.mock;

public class Presets extends Object {
    private transient long swigCPtr;

    public Presets(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(Presets obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {

    }

    public Presets() {

    }

    public Presets(Presets other) {

    }

    public long count() {
        return 0L;
    }

    public VectorStringType getKeys() {
        return mock(VectorStringType.class);
    }

    public PresetType getType(StringType key) {
        return null;
    }

    public Status getLiveChannel(StringType key, LiveChannel liveChannel) {
        return null;
    }

    public Status getShow(StringType key, Show show) {
        return null;
    }

    public Status getSportsTeam(StringType key, SportsTeam sportsTeam) {
        return null;
    }

    public Status getEpisode(StringType key, Episode episode) {
        return null;
    }

    public Status generateKey(StringType key) {
        return null;
    }

    public Status getArtistRadioChannel(StringType key, ArtistRadioChannel out) {
        return null;
    }

    public boolean isNull() {
        return false;
    }

    public static final class Preset {
        public static final Presets.Preset Unknown = new Presets.Preset("Unknown", 0);
        public static final Presets.Preset LiveChannel = new Presets.Preset("LiveChannel", 1);
        public static final Presets.Preset Show = new Presets.Preset("Show", 2);
        public static final Presets.Preset SportsTeam = new Presets.Preset("SportsTeam", 3);
        public static final Presets.Preset Episode = new Presets.Preset("Episode", 4);
        public static final Presets.Preset ArtistRadioChannel = new Presets.Preset("ArtistRadioChannel", 5);

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static Presets.Preset swigToEnum(int swigValue) {
            return null;
        }

        private Preset(String swigName) {
        }

        private Preset(String swigName, int swigValue) {
        }

        private Preset(String swigName, Presets.Preset swigEnum) {
        }

        static {
        }
    }
}

