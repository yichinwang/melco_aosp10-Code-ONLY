package com.siriusxm.emma.generated;

public class SportsEvent extends PlayableItem{
    private transient long swigCPtr;

    public SportsEvent(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(SportsEvent obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public SportsEvent() {

    }

    public SportsEvent(SportsEvent arg0) {
    }

    public PlayableItemType getItemType() {
        return null;
    }

    public String title() {
        return "";
    }

    public Seconds divisionDuration() {
        return null;
    }

    public ScalarSportsEventState state() {
        return  null;
    }

    public Status getStartTime(DateTime time) {
        return null;
    }

    public Status getAirings(VectorSportsAiring airings) {
        return null;
    }

    public AsyncStatus getUpdatedLiveEventAsync(SportsEvent event) {
        return  null;
    }

    public AsyncStatus getSportsLeagueAsync(SportsLeague league) {
        return  null;
    }

    public AsyncStatus getHomeTeamAsync(SportsTeam homeTeam) {
        return null;
    }

    public AsyncStatus getAwayTeamAsync(SportsTeam awayTeam) {
        return null;
    }

    public long homeTeamScore() {
        return  0L;
    }

    public long awayTeamScore() {
        return  0L;
    }

    public String currentDivision() {
        return "";
    }

    public String getCurrentDivisionDisplayString() {
        return "";
    }

    public Seconds currentDivisionProgress() {
        return null;
    }

    public ScalarSportsEventPossession possesion() {
        return  null;
    }

    public String contextualBanner() {
        return null;
    }

    public int leagueId() {
        return 0;
    }

    public Status getEventInfo(StringType eventInfo) {
        return null;
    }

    public Status getOtherAirings(VectorSportsAiring airings) {
        return null;
    }

    public String getStartTimeZoneAbbrev() {
        return "";
    }

    public Status getChannels(VectorLiveChannel channels) {
        return null;
    }

    public Status getChannelTune(LiveChannel channels) {
        return null;
    }

    public Status getChannel(LiveChannel channel) {
        return Status.swigToEnum(sxmapiJNI.SportsEvent_getChannel(this.swigCPtr, this, LiveChannel.getCPtr(channel), channel));
    }

    public boolean isNull() {
        return false;
    }

    public static final class SportsEventChangeType {
    }
}
