package com.siriusxm.emma.generated;

public class UserData extends Object{
        private transient long swigCPtr;

        public UserData(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(UserData obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public UserData() {
        }

        public Status setNetworkStatus(NetworkStatusType statusType) {
            return null;
        }

        public Status setPrivacyMode(PrivacyModeType mode) {
            return null;
        }

        public PrivacyModeType privacyMode() {
            return null;
        }

        public Status getArtistAndSongAlerts(ArtistAndSongAlerts favoriteSongArtist) {
            return null;
        }

        public Status loginAccount(UserCredentials credentials) {
            return null;
        }

        public Status logoutAccount() {
            return null;
        }

        public AsyncStatus linkAccount(StringType accountType, StringType redirectUri, AuthenticationLink authLink) {
            return null;
        }

        public LoginType userAccountLoginType() {
            return null;
        }

        public boolean isOpenAccessSession() {
            return false;
        }

        public Status startAlternateAuth() {
            return null;
        }

        public Status stopAlternateAuth() {
            return null;
        }

        public Status getUserAccountCredentialsAutomatic(UserCredentials userCredentials) {
            return null;
        }

        public Status getUserAccountCredentialsDevice(UserCredentialsDevice userCredentialsDevice) {
            return null;
        }

        public Status getUserAccountCredentialsToken(UserCredentialsToken userCredentialsToken) {
            return null;
        }

        public Status getUserAccountCredentialsUsername(UserCredentialsUsername userCredentialsUsername) {
            return null;
        }

        public Status getUserAccountCredentialsOpenAccess(UserCredentialsOpenAccess userCredentialsOpenAccess) {
            return null;
        }

        public AsyncStatus getListenerProfilesAsync(VectorListenerProfile listenerProfiles) {
            return null;
        }

        public Status getActiveListenerProfile(ListenerProfile listenerProfile) {
            return null;
        }

        public Status getSubscriptionPackages(VectorSubscriptionPackage subscriptionPackages) {
            return null;
        }

        public Status getLastChannel(PlayableItemInfo playableItemInfo) {
            return null;
        }

        public Status getSuperCategories(VectorSuperCategory superCategories) {
            return null;
        }

        public Status getSuperCategories(VectorSuperCategory superCategories, LiveChannelFilter channelListFilter) {
            return null;
        }

        public Status getChannels(VectorLiveChannel channelList, LiveChannelFilter channelListFilter) {
            return null;
        }

        public Status getChannels(VectorLiveChannel channelList) {
            return null;
        }

        public Status getChannels(VectorLiveChannel channelList, Int channelTableVersion, LineupSourceType channelLineupSource, LiveChannelFilter channelListFilter) {
            return null;
        }

        public Status getChannels(VectorLiveChannel channelList, Int channelTableVersion, LineupSourceType channelLineupSource) {
            return null;
        }

        public Status getChannelByChannelId(LiveChannel liveChannel, StringType channelId) {
            return null;
        }

        public AsyncStatus getOnDemandShowAsync(Show show, StringType channelId, StringType showGuid, Bool excludeEpisodes) {
            return null;
        }

        public AsyncStatus getOnDemandShowAsync(Show show, StringType channelId, StringType showGuid) {
            return null;
        }

        public AsyncStatus getOnDemandEpisodeAsync(Episode episode, StringType channelId, StringType episodeGuid) {
            return null;
        }

        public Status getChannelByChannelSid(LiveChannel liveChannel, UInt channelSid) {
            return null;
        }

        public Status getChannelByChannelNumber(LiveChannel liveChannel, UInt channelNumber) {
            return null;
        }

        public Status getChannelByChannelId(LiveChannel liveChannel, StringType channelId, LiveChannelFilter liveChannelFilter) {
            return null;
        }

        public Status getChannelByChannelSid(LiveChannel liveChannel, UInt channelSid, LiveChannelFilter liveChannelFilter) {
            return null;
        }

        public Status getChannelByChannelNumber(LiveChannel liveChannel, UInt channelNumber, LiveChannelFilter liveChannelFilter) {
            return null;
        }

        public AsyncStatus getFavoritesAsync(Favorites favorites) {
            return null;
        }

        public AsyncStatus addFavoriteItemAsync(FavoriteItem favItem, Favorites updatedFavorites) {
            return null;
        }

        public AsyncStatus removeFavoriteItemAsync(FavoriteItem favItem, Favorites updatedFavorites) {
            return null;
        }

        public AsyncStatus getFavoriteItemByIdAsync(FavoriteType itemType, StringType itemId, FavoriteItem favItem) {
            return null;
        }

        public AsyncStatus moveFavoriteAsync(StringType favoriteId, StringType otherFavoriteId, Favorites updatedFavorites) {
            return null;
        }

        public AsyncStatus swapFavoriteAsync(StringType favoriteId, StringType otherFavoriteId, Favorites updatedFavorites) {
            return null;
        }

        public AsyncStatus moveFavoriteAsync(long favoriteIndex, long newFavoriteIndex, Favorites updatedFavorites) {
            return null;
        }

        public AsyncStatus swapFavoriteAsync(long favoriteIndex, long newFavoriteIndex, Favorites updatedFavorites) {
            return null;
        }

        public AsyncStatus clearFavoritesAsync(Favorites updatedFavorites) {
            return null;
        }

        public AsyncStatus isFavoriteAsync(FavoriteItem favItem, Bool isFavoriteItem) {
            return null;
        }

        public AsyncStatus isFavoriteAsync(FavoriteItem favItem, FavoriteItem favItemOut) {
            return null;
        }

        public AsyncStatus addFavoritesFromListAsync(VectorFavoriteItem arg0, Favorites updatedFavorites) {
            return null;
        }

        public AsyncStatus updateFavoritesListAsync(VectorFavoriteItem oldList, VectorFavoriteItem newList, Favorites updatedFavorites) {
            return null;
        }

        public AsyncStatus getSportsFavoritesAsync(SportsAlerts sportsAlerts) {
            return null;
        }

        public AsyncStatus getSportsAlertsAsync(SportsAlerts sportsAlerts) {
            return null;
        }

        public AsyncStatus addSportsFavoriteItemAsync(SportsAlertItem alertItem, SportsAlerts updatedAlerts) {
            return null;
        }

        public AsyncStatus addSportsAlertItemAsync(SportsAlertItem alertItem, SportsAlerts updatedAlerts) {
            return null;
        }

        public AsyncStatus updateSportsFavoriteItemAsync(SportsAlertItem alertItem, SportsAlerts updatedAlerts) {
            return null;
        }

        public AsyncStatus updateSportsAlertItemAsync(SportsAlertItem alertItem, SportsAlerts updatedAlerts) {
            return null;
        }

        public AsyncStatus removeSportsFavoriteItemAsync(SportsAlertItem alertItem, SportsAlerts updatedAlerts) {
            return null;
        }

        public AsyncStatus removeSportsAlertItemAsync(SportsAlertItem alertItem, SportsAlerts updatedAlerts) {
            return null;
        }

        public Status getPresets(Presets presets) {
            return null;
        }

        public Status addPreset(StringType key, LiveChannel liveChannel) {
            return null;
        }

        public Status addPreset(StringType key, Show show) {
            return null;
        }

        public Status addPreset(StringType key, SportsTeam sportsTeam) {
            return null;
        }

        public Status addPreset(StringType key, Episode episode) {
            return null;
        }

        public Status addPreset(StringType key, ArtistRadioChannel episode) {
            return null;
        }

        public Status setPreset(StringType key, LiveChannel liveChannel) {
            return null;
        }

        public Status setPreset(StringType key, Show show) {
            return null;
        }

        public Status setPreset(StringType key, SportsTeam sportsTeam) {
            return null;
        }

        public Status setPreset(StringType key, Episode episode) {
            return null;
        }

        public Status setPreset(StringType key, ArtistRadioChannel artistRadioChannel) {
            return null;
        }

        public Status removePreset(StringType key) {
            return null;
        }

        public Status clearPresets() {
            return null;
        }

        public AsyncStatus getRecommendationsForYouAsync(Recommendations recommendationsForYou) {
            return null;
        }

        public AsyncStatus getRecommendationsForYouAsync(Recommendations recommendationsForYou, LiveChannelFilter channelFilter) {
            return null;
        }

        public AsyncStatus getRecentChannelsAndEpisodesAsync(RecentChannelsAndEpisodes recentChannelsAndEpisodes, UInt count) {
            return null;
        }

        public AsyncStatus getRecentChannelsAndEpisodesAsync(RecentChannelsAndEpisodes recentChannelsAndEpisodes) {
            return null;
        }

        public AsyncStatus removeRecentLiveChannelAsync(LiveChannel liveChannel, RecentChannelsAndEpisodes updatedRecentChannelsAndEpisodes) {
            return null;
        }

        public AsyncStatus removeRecentEpisodeAsync(Episode episode, RecentChannelsAndEpisodes updatedRecentChannelsAndEpisodes) {
            return null;
        }

        public AsyncStatus removeRecentArtistRadioChannelAsync(ArtistRadioChannel artistChannel, RecentChannelsAndEpisodes updatedRecentChannelsAndEpisodes) {
            return null;
        }

        public AsyncStatus clearRecentChannelsAndEpisodesAsync(RecentChannelsAndEpisodes recentChannelsAndEpisodes) {
            return null;
        }

        public AsyncStatus clearRecentlyPlayedAsync(VectorRecentlyPlayedItem toRemove, RecentChannelsAndEpisodes recentChannelsAndEpisodes) {
            return null;
        }

        public AsyncStatus resetRecentChannelsAndEpisodesAsync(RecentChannelsAndEpisodes recentChannelsAndEpisodes) {
            return null;
        }

        public Alerts alerts() {
            return null;
        }

        public AsyncStatus getAlertsAsync(Alerts alerts) {
            return null;
        }

        public AsyncStatus setShowAlertAsync(Alert alert, Alerts updatedAlerts) {
            return null;
        }

        public AsyncStatus removeShowAlertsAsync(VectorAlert toRemove, Alerts updatedAlerts) {
            return null;
        }

        public AsyncStatus clearAlertsAsync(Alerts updatedAlerts) {
            return null;
        }

        public boolean getFreeToAirPeriodState() {
            return false;
        }

        public boolean getStreamingAccess() {
            return false;
        }

        public boolean getDataPlan() {
            return false;
        }

        public String getChannelLineupId() {
            return "";
        }

        public Seconds silenceDetectTime() {
            return null;
        }

        public Seconds maximumListeningTime() {
            return null;
        }

        public Seconds delayAutoplayNextEpisode() {
            return null;
        }

        public int getTrialDaysRemaining() {
            return 0;
        }

        public AsyncStatus getContextualLoginContentAsync(ContextualLoginContent out) {
            return null;
        }

        public String getAuthRegion() {
            return "";
        }

        public Status SAT_getDeviceId(StringType deviceId) {
            return null;
        }

        public Status SAT_getChallenge(StringType challenge) {
            return null;
        }

        public Status SAT_setChallenge(StringType challenge) {
            return null;
        }

        public Status SAT_getChallengeResponse(StringType challengeResponse) {
            return null;
        }

        public Status SAT_getDeviceState(StringType deviceState) {
            return null;
        }

        public String SAT_getRadioID() {
            return "";
        }

        public String SAT_getOriginalRadioID() {
            return "";
        }

        public String SAT_getSXeDLVersion() {
            return "";
        }

        public String SAT_getModuleFirmwareVersion() {
            return "";
        }

        public DateTime SAT_getSXeTime() {
            return null;
        }

        public Status SAT_getTunemixQualifiedSidList(VectorInt sidList) {
            return null;
        }

        public Status SAT_setTunemixChannel(SATTunemixChannelNumberType channelNumber, VectorInt sidList, VectorInt errSids) {
            return null;
        }

        public Status SAT_deleteTunemixChannel(SATTunemixChannelNumberType channelNumber) {
            return null;
        }

        public Status SAT_getTunemixChannels(VectorTuneMix channelList) {
            return null;
        }

        public Status getSmartFavorites(SWIGTYPE_p_sxm__emma__VectorT_long_long_t sids) {
            return null;
        }

        public Status updateClientInformation() {
            return null;
        }

        public Status getKeypadValidKeys(StringType keyedNumber, VectorUInt validKeys) {
            return null;
        }

        public AsyncStatus getVideoEpisodeAsync(StringType videoEpisodeGUID, StringType showGUID, VodEpisode out) {
            return null;
        }

        public Status getBypass(Bypass bypass) {
            return null;
        }

        public Status getBanner(Banner banner, LiveChannel channel) {
            return null;
        }

        public Status getBanner(Banner banner, Episode episode) {
            return null;
        }

        public Status getBanner(Banner banner, Show show) {
            return null;
        }

        public Status getBanner(Banner banner, SportsEvent sportEvent) {
            return null;
        }

        public Status getBanner(Banner banner, SportsTeam sportTeam) {
            return null;
        }

        public Status getBanner(Banner banner, ArtistRadioChannel channel) {
            return null;
        }

        public Status getBanner(Banner banner, ArtistRadioCreationInfo artistRadioCreationInfo) {
            return null;
        }

        public boolean isAccountConsolidated() {
            return false;
        }

        public AsyncStatus getShowInfoAsync(StringType channelId, StringType guid, ShowAdditionalInfo show) {
            return null;
        }

        public AsyncStatus getShowAsync(StringType showGuid, Show show) {
            return null;
        }

        public AsyncStatus requestAccountConsolidation(Bool phoneConnectedBT) {
            return null;
        }

        public Long getPercentConsumed(StringType episodeGuid) {
            return null;
        }

        public int getChannelTableVersion() {
            return 0;
        }

        public LineupSourceType getChannelLineupSource() {
            return null;
        }

        public VehicleTypeType getVehicleType() {
            return null;
        }

        public AsyncStatus createListenerProfileAsync(ProfileCredentials profileCredentials, ListenerProfile createdProfile) {
            return null;
        }

        public AsyncStatus switchListenerProfileAsync(ListenerProfile profileToSwitch, ListenerProfile switchedProfile) {
            return null;
        }

        public AsyncStatus loginListenerProfileAsync(ProfileCredentials creds, ListenerProfile newProfile) {
            return null;
        }

        public AsyncStatus updateListenerProfileAsync(StringType newProfileName, StringType newAvatarId, ListenerProfile profileToUpdate) {
            return null;
        }

        public AsyncStatus logoutListenerProfileAsync(ListenerProfile profileToLogout) {
            return null;
        }

        public AsyncStatus logoutAllListenerProfilesAsync(StringType oemId, StringType type) {
            return null;
        }

        public AsyncStatus vehicleProfileFactoryReset(StringType oemId, StringType type) {
            return null;
        }

        public AsyncStatus getAccountSignupURLAsync(StringType accountSignupURL) {
            return null;
        }

        public boolean isNull() {
            return false;
        }

        public static final class NetworkStatus {

            public final int swigValue() {
                return 0;
            }

            public String toString() {
                return "";
            }

            public static UserData.NetworkStatus swigToEnum(int swigValue) {
                return null;
            }


            static {
            }
        }

}
