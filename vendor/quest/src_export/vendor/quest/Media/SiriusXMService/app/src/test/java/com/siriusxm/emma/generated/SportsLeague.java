package com.siriusxm.emma.generated;

public class SportsLeague extends Object {
    private transient long swigCPtr;

    public SportsLeague(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(SportsLeague obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public SportsLeague() {
    }

    public SportsLeague(SportsLeague arg0) {
    }

    public String longName() {
        return "";
    }

    public String shortName() {
        return "";
    }

    public SportType sport() {
        return null;
    }

    public ScalarSportsEventType eventType() {
        return null;
    }

    public ScalarSportsEventDivision eventDivisionType() {
        return null;
    }

    public long numberOfEventDivisions() {
        return 0L;
    }

    public Seconds eventDivisionDuration() {
        return null;
    }

    public Status getImageSet(ImageSet imageSet) {
        return null;
    }

    public Status teams(VectorSportsTeam sportsTeams) {
        return null;
    }

    public int leagueId() {
        return 0;
    }

    public Status getPhonetics(Phonetic phonetic) {
        return null;
    }

    public boolean isNull() {
        return false;
    }

    public static final class Sport {

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static SportsLeague.Sport swigToEnum(int swigValue) {
            return null;
        }

        private Sport(String swigName) {
        }

        private Sport(String swigName, int swigValue) {
        }

        private Sport(String swigName, SportsLeague.Sport swigEnum) {
        }

        static {
        }
    }
}
