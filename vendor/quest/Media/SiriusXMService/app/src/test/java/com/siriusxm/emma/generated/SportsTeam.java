package com.siriusxm.emma.generated;

public class SportsTeam extends PlayableItem {

    private transient long swigCPtr;

    public SportsTeam(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(SportsTeam obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public SportsTeam() {
    }

    public SportsTeam(SportsTeam arg0) {
    }

    public PlayableItemType getItemType() {
        return null;
    }

    public String name() {
        return "";
    }

    public String nickname() {
        return "";
    }

    public String abbreviation() {
        return "";
    }

    public String teamGuid() {
        return "";
    }

    public AsyncStatus getSportsLeagueAsync(SportsLeague league) {
        return null;
    }

    public AsyncStatus getCurrentSportsEventAsync(SportsEvent event) {
        return null;
    }

    public Status getChannel(LiveChannel channel) {
        return null;
    }

    public Status getImageSet(ImageSet imageSet) {
        return null;
    }

    public int teamId() {
        return sxmapiJNI.SportsTeam_teamId(this.swigCPtr, this);
    }

    public int leagueId() {
        return sxmapiJNI.SportsTeam_leagueId(this.swigCPtr, this);
    }

    public String teamKey() {
        return "";
    }

    public AsyncStatus isAvailableAsync(Bool available) {
        return AsyncStatus.swigToEnum(sxmapiJNI.SportsTeam_isAvailableAsync(this.swigCPtr, this, Bool.getCPtr(available), available));
    }

    public boolean isFavorite() {
        return false;
    }

    public boolean isInPresets() {
        return false;
    }

    public Status getPhonetics(Phonetic phonetic) {
        return null;
    }

    public boolean isNull() {
        return false;
    }
}
