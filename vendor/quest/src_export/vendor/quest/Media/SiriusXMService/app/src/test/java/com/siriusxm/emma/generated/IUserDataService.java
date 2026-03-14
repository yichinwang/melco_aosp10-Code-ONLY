package com.siriusxm.emma.generated;

public class IUserDataService extends IService {

    protected IUserDataService(long cPtr, boolean cMemoryOwn) {
    }

    protected static long getCPtr(IUserDataService obj) {
        return 0L;
    }

    protected void swigSetCMemOwn(boolean own) {

    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    protected void swigDirectorDisconnect() {

    }

    public void swigReleaseOwnership() {
    }

    public void swigTakeOwnership() {
    }

    public StatusCode loginAccount(UserCredentials credentials) {
        return null;
    }

    public StatusCode logoutAccount() {
        return null;
    }

    public StatusCode userAccountLoginType(LoginType loginType) {
        return null;
    }

    public StatusCode getUserAccountCredentialsAutomatic(UserCredentials userCredentials) {
        return null;
    }

    public StatusCode getUserAccountCredentialsDevice(UserCredentialsDevice userCredentialsDevice) {
        return null;
    }

    public StatusCode getUserAccountCredentialsToken(UserCredentialsToken userCredentialsToken) {
        return null;
    }

    public StatusCode getUserAccountCredentialsUsername(UserCredentialsUsername userCredentialsUsername) {
        return null;
    }

    public StatusCode getListenerProfilesAsync(VectorListenerProfile userProfiles) {
        return null;
    }

    public StatusCode getActiveListenerProfile(ListenerProfile userProfile) {
        return null;
    }

    public StatusCode loginListenerProfileAsync(ProfileCredentials creds, ListenerProfile newProfile) {
        return null;
    }

    public StatusCode createListenerProfileAsync(ProfileCredentials profileCredentials, ListenerProfile createdProfile) {
        return null ;
    }

    public StatusCode switchListenerProfileAsync(ListenerProfile profileToSwitch, ListenerProfile switchedProfile) {
        return null;
    }

    public StatusCode logoutListenerProfileAsync(ListenerProfile profileToLogout) {
        return null;
    }

    public StatusCode updateListenerProfileAsync(String profileName, String avatarId, ListenerProfile updatedProfile) {
        return null;
    }

    public StatusCode logoutVehicleProfileAsync(StringType oemId, StringType type) {
        return null;
    }

    public StatusCode vehicleProfileFactoryReset(StringType oemId, StringType type) {
        return null;
    }

    public StatusCode getSubscriptionPackages(VectorSubscriptionPackage subscriptionPackages) {
        return null;
    }

    public StatusCode getSuperCategories(VectorSuperCategory superCategories) {
        return null;
    }

    public StatusCode getSuperCategories(VectorSuperCategory superCategories, LiveChannelFilter liveChannelFilter) {
        return null;
    }

    public StatusCode getChannels(VectorLiveChannel channelList) {
        return null;
    }

    public StatusCode getChannels(VectorLiveChannel channelList, LiveChannelFilter liveChannelFilter) {
        return null;
    }

    public StatusCode getChannels(VectorLiveChannel channelList, Int channelTableVersion, LineupSourceType channelLineupSource, LiveChannelFilter channelListFilter) {
        return null;
    }

    public StatusCode getChannels(VectorLiveChannel channelList, Int channelTableVersion, LineupSourceType channelLineupSource) {
        return null;
    }

    public StatusCode getChannelByChannelId(StringType channelId, LiveChannel liveChannel) {
        return null;
    }

    public StatusCode getChannelByChannelNumber(UInt channelNumber, LiveChannel liveChannel) {
        return null;
    }

    public StatusCode getChannelByChannelSid(StringType channelSid, LiveChannel liveChannel) {
        return null;
    }

    public StatusCode getChannelByChannelSid(UInt channelSid, LiveChannel liveChannel) {
        return null;
    }

    public StatusCode getLastChannel(PlayableItemInfo playableItemInfo) {
        return null;
    }

    public StatusCode getFavoritesAsync(Favorites favoriteChannels) {
        return null;
    }

    public StatusCode addFavoriteItemAsync(FavoriteItem favItem, Favorites updatedFavorites) {
        return null;
    }

    public StatusCode removeFavoriteItemAsync(FavoriteItem favItem, Favorites updatedPresets) {
        return null;
    }

    public StatusCode isFavoriteAsync(FavoriteItem favItem, Bool isFavorite) {
        return null;
    }

    public StatusCode isFavoriteAsync(FavoriteItem favItem, FavoriteItem favItemOut) {
        return null;
    }

    public StatusCode moveFavoriteAsync(long favoriteIndex, long newFavoriteIndex, Favorites updatedFavoriteChannels) {
        return null;
    }

    public StatusCode swapFavoriteAsync(long favoriteIndex, long newFavoriteIndex, Favorites updatedFavoriteChannels) {
        return null;
    }

    public StatusCode clearFavoritesAsync(Favorites updatedFavoriteChannels) {
        return null;    }

    public StatusCode addFavoritesFromListAsync(VectorFavoriteItem favoriteItems, Favorites updatedFavorites) {
        return null;
    }

    public StatusCode getPresets(Presets presets) {
    return  null;
    }

    public StatusCode addPreset(StringType key, LiveChannel liveChannel) {
        return null;
    }

    public StatusCode addPreset(StringType key, Show show) {
        return null;
    }

    public StatusCode addPreset(StringType key, SportsTeam sportsTeam) {
        return null;
    }

    public StatusCode addPreset(StringType key, ArtistRadioChannel artistRadioChannel) {
        return null;
    }

    public StatusCode setPreset(StringType key, LiveChannel liveChannel) {
        return null;
    }

    public StatusCode setPreset(StringType key, Show show) {
        return null;
    }

    public StatusCode setPreset(StringType key, SportsTeam sportsTeam) {
        return null;
    }

    public StatusCode setPreset(StringType key, ArtistRadioChannel artistRadioChannel) {
        return null;
    }

    public StatusCode removePreset(StringType key) {
        return null;
    }

    public StatusCode clearPresets() {
        return null;
    }

    public StatusCode getRecommendationsForYouAsync(Recommendations recommendations) {
        return null;
    }

    public StatusCode getRecommendationsForYouAsync(Recommendations recommendations, LiveChannelFilter liveChannelFilter) {
        return null;
    }

    public StatusCode getRecentChannelsAndEpisodesAsync(RecentChannelsAndEpisodes recentChannelsAndEpisodes, long count) {
       return  null;
    }

    public StatusCode getRecentChannelsAndEpisodesAsync(RecentChannelsAndEpisodes recentChannelsAndEpisodes) {
        return  null;
    }

    public StatusCode clearRecentChannelsAndEpisodesAsync(RecentChannelsAndEpisodes recentChannelsAndEpisodes) {
        return null;
    }

    public StatusCode getAlertsAsync(Alerts alerts) {
        return null;
    }

    public StatusCode setShowAlertAsync(Alert alert, Alerts updatedAlerts) {
        return null;
    }

    public StatusCode removeShowAlertsAsync(VectorAlert toRemove, Alerts updatedAlerts) {
        return null;
    }

    public StatusCode clearAlertsAsync(Alerts updatedAlerts) {
        return null;
    }

    public StatusCode getFreeToAirPeriodState(Bool freeToAirPeriodState) {
        return null;
    }

    public StatusCode SAT_getDeviceId(StringType deviceId) {
        return  null;
    }

    public StatusCode SAT_getChallenge(StringType challenge) {
        return  null;
    }

    public StatusCode SAT_setChallenge(StringType challenge) {
        return null;
    }

    public StatusCode SAT_getChallengeResponse(StringType challengeResponse) {
        return null;
    }

    public StatusCode SAT_getDeviceState(StringType deviceState) {
        return null;
    }

    public StatusCode SAT_getRadioID(StringType radioID) {
        return null;
    }

    public StatusCode SAT_getSXeDLVersion(StringType version) {
        return null;
    }

    public StatusCode SAT_getModuleFirmwareVersion(StringType firmwareVersion) {
        return null;
    }

    public StatusCode getKeypadValidKeys(StringType keyedNumber, VectorUInt enabledKeys) {
        return null;
    }

    public StatusCode alerts(Alerts alerts) {
        return null;
    }

    public StatusCode getArtistAndSongAlerts(ArtistAndSongAlerts favoriteSongArtist) {
        return null;
    }

    public StatusCode getSportsFavoritesAsync(SportsAlerts sportsAlerts) {
        return null;
    }

    public StatusCode getSportsAlertsAsync(SportsAlerts sportsAlerts) {
        return null;
    }

    public StatusCode addSportsFavoriteItemAsync(SportsAlertItem alertItem, SportsAlerts updatedAlerts) {
        return null;
    }

    public StatusCode updateSportsFavoriteItemAsync(SportsAlertItem alertItem, SportsAlerts SportsAlerts) {
        return null;
    }

    public StatusCode removeSportsFavoriteItemAsync(SportsAlertItem alertItem, SportsAlerts SportsAlerts) {
        return null;
    }

    public StatusCode getTrialDaysRemaining(Int trialDays) {
        return null;
    }

    public static String getServiceTypeName() {
        return "";
    }

    public StatusCode getSupportConfigAsync(SupportConfig supportConfig) {
        return null;
    }

    public StatusCode getFirstMessage(UserNotification notification) {
        return null;
    }

    public StatusCode getAllMessages(VectorUserNotificationType notification) {
        return null;
    }

    public StatusCode getInboxMsgs(VectorUserNotificationType notification) {
        return null;
    }

    public StatusCode removeFromInboxMsgs(UserNotification notification) {
        return null;
    }

    public StatusCode getAuthRegion(StringType appRegion) {
        return null;
    }

    public StatusCode getBypass(Bypass bypass) {
        return null;
    }

    public StatusCode setListenNowButtonPressed() {
        return null;
    }

    public StatusCode isListenNowButtonPressed(Bool isButtonClicked) {
        return null;
    }

    public StatusCode reset() {
        return null;
    }

    public StatusCode getBanner(LiveChannel liveChannel, Banner banner) {
        return null;
    }

    public StatusCode getBanner(ArtistRadioChannel channel, Banner banner) {
        return null;
    }

    public StatusCode getBanner(Episode episode, Banner banner) {
        return null;
    }

    public StatusCode getBanner(Show show, Banner banner) {
        return null;
    }

    public StatusCode getBanner(SportsEvent sportEvent, Banner banner) {
        return null;
    }

    public StatusCode getBanner(ArtistRadioCreationInfo artistRadioCreationInfo, Banner banner) {
        return null;
    }

    public StatusCode getBanner(SportsTeam sportTeam, Banner banner) {
        return null;
    }

    public StatusCode getShowInfoAsync(StringType channelId, StringType guid, ShowAdditionalInfo show) {
        return null;
    }

    public StatusCode getShowAsync(StringType showGuid, Show show) {
        return null;
    }

    public StatusCode updateClientInformation() {
        return null;
    }

    public StatusCode getOnDemandEpisodeAsync(Episode episode, StringType channelId, StringType episodeGuid) {
        return null;
    }

    public StatusCode getOnDemandShowAsync(Show show, StringType channelId, StringType showGuid, Bool excludeEpisodes) {
        return null;
    }

    public StatusCode getOnDemandShowAsync(Show show, StringType channelId, StringType showGuid) {
        return null;
    }

    public StatusCode welcomeSetListenNowButtonPressed() {
        return null;
    }

    public StatusCode welcomeIsListenNowButtonPressed() {
        return null;
    }

    public StatusCode welcomeIsListenNowButtonPressed(Bool isButtonClicked) {
        return null;
    }

    public StatusCode welcomeReset() {
        return null;
    }

    public boolean isAccountConsolidated() {
        return false;
    }

    public StatusCode requestAccountConsolidation(Bool phoneConnectedBT) {
        return null;
    }

    public StatusCode getArtistRadioChannelListAsync(ArtistRadioContent out) {
        return null;
    }

    public StatusCode createArtistRadioChannel(ArtistRadioCreationInfo in, ArtistRadioChannel out) {
        return null;
    }

    public StatusCode createArtistRadioChannelAsync(ArtistRadioCreationInfo in, ArtistRadioChannel out) {
        return null;
    }

    public StatusCode removeArtistRadioChannelAsync(ArtistRadioChannel in, ArtistRadioContent out) {
        return null;
    }

    public StatusCode setTrackAffinity(ArtistRadioTrack trackIn, AffinityTypeType affinityIn) {
        return null;
    }

    public StatusCode getArtistRadioChannelWithGuid(StringType guid, ArtistRadioChannel out) {
        return null;
    }

    public StatusCode getStreamingAccess(Bool streamingAccess) {
        return null;
    }

    public StatusCode getDataPlan(Bool dataPlan) {
        return null;
    }

    public StatusCode getChannelLineupId(StringType channelLineupId) {
        return null;
    }

    public StatusCode getChannelTableVersion(Int version) {
        return null;
    }

    public StatusCode getChannelLineupSource(LineupSourceType lineupSource) {
        return null;
    }

    public StatusCode SAT_getSXeTime(DateTime sxeTime) {
        return null;
    }

    public StatusCode getFavoriteItemByIdAsync(FavoriteType itemType, StringType itemId, FavoriteItem favItem) {
        return null;
    }

    public StatusCode getVehicleType(VehicleTypeType vehicleType) {
        return null;
    }

    public UserSettings userSettings() {
        return null;
    }

    public StatusCode resetUserSettingsToDefaults() {
        return null;
    }

    public StatusCode setTurnOffCrossDeviceResume(Bool turnOffCrossDeviceResume) {
        return null;
    }

    public StatusCode setTuneStart(Bool tuneStart) {
        return null;
    }

    public StatusCode setLocationSharingService(Bool locationSharingService) {
        return null;
    }

    public StatusCode setSportsNotifications(Bool isEnabled) {
        return null;
    }

    public StatusCode setAllNotifications(Bool isEnabled) {
        return null;
    }

    public StatusCode enableAllNotifications(Bool enableNotification) {
        return null;
    }

    public StatusCode setFamilySafe(Bool isEnabled) {
        return null;
    }

    public StatusCode setArtistSongNotifications(Bool isEnabled) {
        return null;
    }

    public StatusCode setArtistSongAlertNotification(Bool isEnabled) {
        return null;
    }

    public StatusCode getUserSettingsAsync(V1UserSettings userSettings) {
        return null;
    }

    public StatusCode setTurnOffCrossDeviceResumeAsync(Bool turnOffCrossDeviceResume, V1UserSettings updatedUserSettings) {
        return null;
    }

    public StatusCode setTuneStartAsync(Bool tuneStart, V1UserSettings updatedUserSettings) {
        return null;
    }

    public StatusCode setLocationSharingServiceAsync(Bool locationSharingService, V1UserSettings updatedUserSettings) {
        return null;
    }

    public StatusCode setSportsNotificationsAsync(Bool isEnabled, V1UserSettings updatedUserSettings) {
        return null;
    }

    public StatusCode setAllNotificationsAsync(Bool isEnabled, V1UserSettings updatedUserSettings) {
        return null;
    }

    public StatusCode setFamilySafeAsync(Bool isEnabled, V1UserSettings updatedUserSettings) {
        return null;
    }

    public StatusCode setArtistSongNotificationsAsync(Bool isEnabled, V1UserSettings updatedUserSettings) {
        return null;
    }

    public StatusCode setArtistSongAlertNotificationAsync(Bool isEnabled, V1UserSettings updatedUserSettings) {
        return null;
    }

    public StatusCode setPrivacyMode(PrivacyModeType mode) {
        return null;
    }

    public StatusCode getPrivacyMode(PrivacyModeType mode) {
        return null;
    }

    public StatusCode getAccountSignupURLAsync(StringType accountSignupURL) {
        return null;
    }

    public ServiceStatus addServiceListener(IServiceListenerWeakPtr listener) {
        return null;
    }

    public ServiceStatus removeServiceListener(IServiceListenerWeakPtr listener) {
        return null;
    }

    public ServiceStatus startService() {
        return null;
    }

    public ServiceStatus stopService() {
        return null;
    }

    public ServiceStatus getServiceConfiguration(SWIGTYPE_p_std__shared_ptrT_sxm__emma__IServiceConfiguration_t config) {
        return null;
    }

    public ServiceStatus setServiceConfiguration(SWIGTYPE_p_std__shared_ptrT_sxm__emma__IServiceConfiguration_t config) {
        return null;
    }

    public ServiceStatus getServiceState(ServiceStateScalar state) {
        return null;
    }

    public String getServiceName() {
        return "" ;
    }

    public StdStringList getServiceInterfaces() {
        return null;
    }

    public ServiceVersion getServiceVersion() {
        return null;
    }

    public ServiceInfo getServiceInfo() {
        return null;
    }

    public ServiceId getServiceId() {
        return null;
    }

    public ServiceStatus forceUpdate() {
        return null;
    }

    public IUserDataService() {
    }
    public static final class UserDataEvent {
        final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static IUserDataService.UserDataEvent swigToEnum(int swigValue) {
            return null;
        }

        static {
        }
    }
}
