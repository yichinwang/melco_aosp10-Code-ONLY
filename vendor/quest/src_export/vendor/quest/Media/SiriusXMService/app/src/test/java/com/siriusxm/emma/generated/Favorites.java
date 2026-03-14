package com.siriusxm.emma.generated;

public class Favorites {
    private transient long swigCPtr;

    public Favorites(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(Favorites obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public Favorites() {
    }

    public Favorites(Favorites others) {
    }

    public long count() {
        return 0L;
    }

    public String contextualBanner() {
        return "";
    }

    public Status getFavoriteNames(VectorStringType names) {
        return null;
    }

    public Status getLiveChannelByChannelId(StringType channelId, LiveChannel liveChannel) {
        return null;
    }

    public Status getShowByName(StringType name, Show show) {
        return null;
    }

    public Status getEpisodeByName(StringType name, Episode episode) {
        return null;
    }

    public Status getVodEpisodeByName(StringType name, VodEpisode vodEpisode) {
        return null;
    }

    public Status getSportsTeamByName(StringType name, SportsTeam sportsTeam) {
        return null;
    }

    public Status getArtistRadioChannelByName(StringType name, ArtistRadioChannel artistRadioChannel) {
        return null;
    }

    public Status getAllFavorites(VectorFavoriteItem favoriteItems) {
        return null;
    }

    public boolean isNull() {
        return false;
    }

    public static final class ContentType {

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static Favorites.ContentType swigToEnum(int swigValue) {
            return null;
        }
    }

    public static final class AssetType {

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static Favorites.AssetType swigToEnum(int swigValue) {
            return null;
        }
    }

    public static final class Favorite {

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static Favorites.Favorite swigToEnum(int swigValue) {
            return null;
        }
    }
}
