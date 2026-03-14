package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.ArtistRadioChannel;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Episode;
import com.siriusxm.emma.generated.FavoriteItem;
import com.siriusxm.emma.generated.Favorites;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.MediaController;
import com.siriusxm.emma.generated.NowPlayingArtistRadioInformation;
import com.siriusxm.emma.generated.NowPlayingMixChannelInformation;
import com.siriusxm.emma.generated.NowPlayingEpisodeInformation;
import com.siriusxm.emma.generated.NowPlayingInformationType;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Show;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.VectorEpisode;
import com.siriusxm.emma.generated.VectorFavoriteItem;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emmademo.util.EmmaBiConsumer;

import java.lang.ref.WeakReference;

public class FavoritesUtil {

    private static final String TAG = FavoritesUtil.class.getSimpleName();
    // Singleton
    private static FavoritesUtil sInstance;

    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;
    private final Object mLock = new Object();
    private Favorites mFavoriteChannels = new Favorites();

    public enum FavoriteAction {
        PRINT_FAVORITES("print"),
        ADD_FAVORITES("add"),
        REMOVE_FAVORITES("remove"),
        CLEAR_FAVORITES("clear"),
        TUNE_FAVORITES("tune"),
        IS_FAVORITE("is favorite");

        private String action;

        FavoriteAction(String favAction) {
            this.action = favAction;
        }

        public String getAction() {
            return action;
        }
    }

    public static FavoritesUtil getInstance(ServiceManager serviceManager, MainViewCallback cb) {
        if(sInstance == null) {
            sInstance = new FavoritesUtil(serviceManager, cb);
        } else {
            sInstance.updateInstance(serviceManager, cb);
        }
        return sInstance;
    }

    public static void deInitialize() {
        sInstance = null;
    }

    private FavoritesUtil(ServiceManager serviceManager, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
    }

    private void updateInstance(ServiceManager serviceManager, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
    }

    public void updateFavorites(Favorites favorites) {
        synchronized (mLock) {
            mFavoriteChannels = favorites;
        }
    }

    static class Results {
        public String[] msgs;
        // Has null where a valid FavoriteItem could not get provided.
        public FavoriteItem[] assetOrNulls;
        // Only valid where assetOrNulls[i] is non-null.
        public Favorites.Favorite[] types;
    }

    public static FavoritesUtil.Results processFavoriteResults(final VectorFavoriteItem favoriteResults) {
        FavoritesUtil.Results ret = new FavoritesUtil.Results();
        ret.msgs = new String[(int)favoriteResults.size()];
        ret.assetOrNulls = new FavoriteItem[(int)favoriteResults.size()];
        ret.types = new Favorites.Favorite[(int)favoriteResults.size()];
        for (int i = 0; i < favoriteResults.size(); i++) {
            FavoriteItem result = new FavoriteItem(favoriteResults.at(i));
            ret.assetOrNulls[i] = result;  // Possibly overwritten with null.

            if (result.getType().get() == Favorites.Favorite.LiveChannel) {
                LiveChannel liveChannel = new LiveChannel();
                if (result.getLiveChannel(liveChannel) == Status.OK) {
                    String channelName = liveChannel.name();
                    if (channelName != null && channelName.isEmpty()) {
                        channelName = "ChannelName was empty";
                    }

                    String channelDescription = liveChannel.shortDescription();
                    if (channelDescription != null && channelName.isEmpty()) {
                        channelDescription = "Channel Description was empty";
                    }

                    ret.msgs[i] = "Channel: " + liveChannel.channelNumber() + " Name: " + channelName + "Short name: " + liveChannel.shortName() + " Description: " + channelDescription + "\n";
                    ret.types[i] = Favorites.Favorite.LiveChannel;
                } else {
                    ret.msgs[i] = "result.getLiveChannel returned Error!\n";
                    ret.assetOrNulls[i] = null;
                    ret.types[i] = null;
                }
            } else if (result.getType().get() == Favorites.Favorite.Show) {
                Show show = new Show();
                if (result.getShow(show) == Status.OK) {
                    String showTitle = show.longTitle();
                    if (showTitle != null && showTitle.isEmpty()) {
                        showTitle = "Show Title was empty";
                    }

                    String showDescription = show.shortDescription();
                    if (showDescription != null && showDescription.isEmpty()) {
                        showDescription = "Show Description was empty";
                    }

                    ret.msgs[i] = "Show: " + showTitle + " Description: " + showDescription + "\n";
                    ret.types[i] = Favorites.Favorite.Show;
                } else {
                    ret.msgs[i] = "result.getShow returned Error!\n";
                    ret.assetOrNulls[i] = null;
                    ret.types[i] = null;
                }
            } else if (result.getType().get() == Favorites.Favorite.SportsTeam) {
                SportsTeam sportsTeam = new SportsTeam();
                if (result.getSportsTeam(sportsTeam) == Status.OK) {
                    ret.msgs[i] = "SportsTeam: " + sportsTeam.name() + "\n";
                    ret.types[i] = Favorites.Favorite.SportsTeam;
                } else {
                    ret.msgs[i] = "result.getSportsTeam returned Error!" + "\n";
                    ret.assetOrNulls[i] = null;
                    ret.types[i] = null;
                }
            } else if (result.getType().get() == Favorites.Favorite.ArtistRadio) {
                ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel();
                if (result.getArtistRadioChannel(artistRadioChannel) == Status.OK) {
                    ret.msgs[i] = "Artist Radio Channel: " + artistRadioChannel.getName() + "\n";
                    ret.types[i] = Favorites.Favorite.ArtistRadio;
                } else {
                    ret.msgs[i] = "result.getArtistRadioChannel returned Error!" + "\n";
                    ret.assetOrNulls[i] = null;
                    ret.types[i] = null;
                }
            } else if (result.getType().get() == Favorites.Favorite.Unknown) {
                ret.msgs[i] = "Unknown Entry!\n";
                ret.assetOrNulls[i] = null;
                ret.types[i] = null;
            } else {
                ret.msgs[i] = "Error! Invalid type\n";
                ret.assetOrNulls[i] = null;
                ret.types[i] = null;
            }
        }
        return ret;
    }

    public void tuneToFavorites(final ServiceManager sm, FavoriteItem asset, Favorites.Favorite type) {
        if (type == Favorites.Favorite.LiveChannel) {
            LiveChannel channel = new LiveChannel();
            if (asset.getLiveChannel(channel) == Status.OK) {
                reportTuneStatus(mMainViewCallback, ControlsUtil.tune(sm, channel));
            } else {
                mMainViewCallback.displayError(TAG, "Could not getChannel on favorite result!");
            }
        } else if (type == Favorites.Favorite.Show) {
            // If the show has AOD episodes, then tune to the first episode.  Otherwise, if the
            // show is currently live on a channel, then tune to that channel.  Otherwise, tune
            // to the channel that the show normally airs on.
            Show show = new Show();
            if (asset.getShow(show) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Could not getShow on favorite result!");
                return;
            }

            if (show.audioOnDemandEpisodeCount() > 0) {
                VectorEpisode episodes = new VectorEpisode() {
                    @Override
                    public void onResult() {
                        swigTakeOwnership();
                        if (this.status() != AsyncStatus.OK) {
                            mMainViewCallback.displayError(TAG, "Failed to get episodes async!");
                            return;
                        }

                        reportTuneStatus(mMainViewCallback, ControlsUtil.tune(sm, this.at(0)));
                        this.status();  // Prevent VectorEpisode from getting finalized before here.
                    }
                };
                episodes.swigReleaseOwnership();
                show.getEpisodesAsync(episodes);
                return;

                // Else, fall through next case.
            }
            VectorLiveChannel onAirChannels = new VectorLiveChannel();
            if (show.getOnAirChannels(onAirChannels) == Status.OK && onAirChannels.size() > 0) {
                reportTuneStatus(mMainViewCallback, ControlsUtil.tune(sm, onAirChannels.at(0)));
                onAirChannels.status();  // Prevent finalization of onAirChannels before this point.
                return;
            }
            LiveChannel showChannel = new LiveChannel();
            if (show.getChannel(showChannel) == Status.OK) {
                reportTuneStatus(mMainViewCallback, ControlsUtil.tune(sm, showChannel));
                return;
            }

            mMainViewCallback.displayError(TAG, "No practical way to tune to Show-based result.");
            return;
        } else if (type == Favorites.Favorite.SportsTeam) {
            SportsTeam team = new SportsTeam();
            if (asset.getSportsTeam(team) == Status.OK) {
                reportTuneStatus(mMainViewCallback, ControlsUtil.tune(sm, team));
            } else {
                mMainViewCallback.displayError(TAG, "getSportsTeam failed!");
            }
        } else if (type == Favorites.Favorite.ArtistRadio) {
            ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel();
            if (asset.getArtistRadioChannel(artistRadioChannel) == Status.OK) {
                reportTuneStatus(mMainViewCallback, ControlsUtil.tune(sm, artistRadioChannel));
            } else {
                mMainViewCallback.displayError(TAG, "getArtistRadioChannel failed!");
            }
        } else {
            mMainViewCallback.displayError(TAG, "favorite result is not of a type we can tune to: " + type.toString());
        }
    }

    private static void reportTuneStatus(TaskCallback cb, StatusCode status) {
        if (!status.isSuccessful()) {
            cb.displayError(TAG, "Attempted tuning to favorites result.  tune() reported error.");
        } else {
            cb.displaySuccess("Tuned to favorites.  tune() reported success.");
        }
    }

    public void getFavorites(final EmmaBiConsumer<Boolean, Results> cb) {
        Favorites favoriteChannels = new Favorites() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG, "Favorites Object OnResult with status: " + this.status());

                boolean status = (this.status() == AsyncStatus.OK) ? true : false;
                StringBuilder strResult = new StringBuilder();
                if (status) {
                    long count = this.count();
                    updateFavorites(this);
                    VectorFavoriteItem favoriteItems = new VectorFavoriteItem();
                    this.getAllFavorites(favoriteItems);
                    FavoritesUtil.Results results = processFavoriteResults(favoriteItems);
                    cb.accept(status, results);
                    mMainViewCallback.displaySuccess(strResult.toString());
                    return;
                } else {
                    strResult.append("Failed to get the favoriteItems");
                    mMainViewCallback.displayError(TAG, strResult.toString());
                }

            }
        };
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }
        favoriteChannels.swigReleaseOwnership();
        userDataService.getFavoritesAsync(favoriteChannels);
    }

    public void printFavorites() {
        StringBuilder strResult = new StringBuilder();
        VectorFavoriteItem favoriteItems = new VectorFavoriteItem();

        boolean isInvalid;
        Status stat = null;
        long count = 0;
        synchronized (mLock) {
            isInvalid = mFavoriteChannels.isNull();
            if(!isInvalid) {
                Log.d(TAG, "isInvalid is false");
                stat = mFavoriteChannels.getAllFavorites(favoriteItems);
                count = mFavoriteChannels.count();
            }
        }

        if (isInvalid) {
            Log.d(TAG, "isInvalid is true");
            printFavoritesAsync();
            return;
        }

        if (stat != null && stat == Status.OK) {
            Log.d(TAG, "Favorite Channel Counts: " + count);
            if (count == 0) {
                strResult.append("Empty Favorite List");
            } else {
                strResult = getFavoriteResultString(favoriteItems);
            }
            mMainViewCallback.displaySuccess(strResult.toString());
            return;
        } else {
            strResult.append("Failed to get the favoriteItems");
            mMainViewCallback.displayError(TAG, strResult.toString());
        }
    }

    private void printFavoritesAsync() {
        Favorites favoriteChannels = new Favorites() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG, "Favorites Object OnResult with status: " + this.status());

                boolean status = (this.status() == AsyncStatus.OK) ? true : false;
                StringBuilder strResult = new StringBuilder();
                VectorFavoriteItem favoriteItems = new VectorFavoriteItem();
                if (status) {
                    long count = this.count();
                    updateFavorites(this);
                    if (count == 0) {
                        strResult.append("Empty Favorite List");
                    } else {
                        this.getAllFavorites(favoriteItems);
                        strResult = getFavoriteResultString(favoriteItems);
                    }
                    mMainViewCallback.displaySuccess(strResult.toString());
                    return;
                } else {
                    strResult.append("Failed to get the favoriteItems");
                    mMainViewCallback.displayError(TAG, strResult.toString());
                }

            }
        };
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }
        favoriteChannels.swigReleaseOwnership();
        userDataService.getFavoritesAsync(favoriteChannels);
    }

    void addToFavorites() {
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }

        addCurrentPlayingItem(audioPlayerService);
    }

    void removeFromFavorites(FavoriteItem favItem) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        StringBuilder msg = new StringBuilder();
        Favorites favoriteChannels = initFavoriteChannelsObject(FavoriteAction.REMOVE_FAVORITES, msg);
        favoriteChannels.swigReleaseOwnership();
        userDataService.removeFavoriteItemAsync(favItem, favoriteChannels);
    }

    void favoriteSportsTeam(SportsTeam sportsTeam) {
        Log.d(TAG,"Hometeam Details" + sportsTeam.name());
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        if (sportsTeam.isFavorite()) {
            Log.d(TAG, "Given SportsTeam is already favorited");
            mMainViewCallback.displaySuccess("Given SportsTeam is already favorited");
            return;
        }
        FavoriteItem favItem = new FavoriteItem(sportsTeam);
        Log.d(TAG,"Calling addFavoriteItemAsync");
        StringBuilder msg = new StringBuilder();
        Favorites favoriteChannels = initFavoriteChannelsObject(FavoriteAction.ADD_FAVORITES, msg);
        favoriteChannels.swigReleaseOwnership();
        userDataService.addFavoriteItemAsync(favItem, favoriteChannels);
    }

    void clearFavorites() {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        StringBuilder msg = new StringBuilder();
        Favorites favoriteChannels = initFavoriteChannelsObject(FavoriteAction.CLEAR_FAVORITES, msg);
        favoriteChannels.swigReleaseOwnership();
        userDataService.clearFavoritesAsync(favoriteChannels);
    }

    private void sendResult(boolean status, FavoriteAction action, StringBuilder strResult) {
        if (status) {
            if (action == FavoriteAction.ADD_FAVORITES) {
                strResult.append("Successfully added to the Favorites");
            } else if (action == FavoriteAction.REMOVE_FAVORITES) {
                strResult.append("Successfully removed from the favorites");
            } else if (action == FavoriteAction.CLEAR_FAVORITES) {
                strResult.append("Successfully cleared the favorites");
            }
            mMainViewCallback.displaySuccess(strResult.toString());
        } else {
            String text;
            if (action == FavoriteAction.ADD_FAVORITES) {
                text = "Failed to add the Favorites";
            } else if (action == FavoriteAction.REMOVE_FAVORITES) {
                text = "Failed to remove the favorites";
            } else if (action == FavoriteAction.CLEAR_FAVORITES) {
                text = "Failed to clear the favorites";
            } else {
                text = "Invalid FavoriteAction in sendResult";
            }
            mMainViewCallback.displayError(TAG, text);
        }
    }

    private StringBuilder getFavoriteResultString(VectorFavoriteItem favoriteItems) {
        StringBuilder strResult = new StringBuilder();

        Log.d(TAG,"Favorites Size: " + favoriteItems.size());
        for (int i = 0; i < favoriteItems.size(); i++) {
            FavoriteItem favItem = favoriteItems.at(i);
            //Log.d(TAG, "Favorite Details: " + favItem);
            Log.d(TAG, "Favorite Type: " + favItem.getType().get());

            String favorite = "Unknown Favorite Type";

            if (favItem.getType().get() == Favorites.Favorite.Episode) {
                Episode favEpisode = new Episode();
                favItem.getEpisode(favEpisode);
                favorite = "FavoriteType: Episode. Title: " + favEpisode.mediumTitle() + ". Guid: " + favEpisode.episodeGuid();
                Log.d(TAG, "This Favorite item is Episode and Episode Title is " + favEpisode.mediumTitle()
                        + " and Guid is " + favEpisode.episodeGuid());
            } else if (favItem.getType().get() == Favorites.Favorite.LiveChannel) {
                LiveChannel favLiveChannel = new LiveChannel();
                favItem.getLiveChannel(favLiveChannel);
                favorite = "FavoriteType: LiveChannel. ChannelNumber: " + favLiveChannel.channelNumber() + ",isCurrentlyPlaying: " + favLiveChannel.isCurrentlyPlaying();
                Log.d(TAG,"This Favorite Item is LiveChannel and Channel Number is " + favLiveChannel.channelNumber());
            } else if(favItem.getType().get() == Favorites.Favorite.Show) {
                Show favShow = new Show();
                favItem.getShow(favShow);
                favorite = "FavoriteType: Show. Title: " + favShow.mediumTitle() + ". Guid: " + favShow.showGUID();
                Log.d(TAG, "This Favorite item is Show and Show Title is " + favShow.mediumTitle()
                        + " and Guid is " + favShow.showGUID());
            } else if (favItem.getType().get() == Favorites.Favorite.SportsTeam) {
                SportsTeam favSportsTeam = new SportsTeam();
                favItem.getSportsTeam(favSportsTeam);
                Log.d(TAG, "This Favorite item is SportsTeam");
                Log.d(TAG,"SportsTeam Name: " + favSportsTeam.name());
                Log.d(TAG,"SportsTeam NickName: " + favSportsTeam.nickname());
                Log.d(TAG,"SportsTeam Abbrevation: " + favSportsTeam.abbreviation());
                Log.d(TAG,"SportsTeam Guid: " + favSportsTeam.teamGuid());
                Log.d(TAG, "SportsTeam TeamId: " + favSportsTeam.teamId());
                Log.d(TAG,"SportsTeam LeagueId: " + favSportsTeam.leagueId());
                LiveChannel channel = new LiveChannel();
                favSportsTeam.getChannel(channel);
                Log.d(TAG,"SportsTeam Channel Number: " + channel.channelNumber());
                favorite = "FavoriteType: SportsTeam. Name: " + favSportsTeam.name() + ".NickName: " + favSportsTeam.nickname()
                        + ". Abbreviation: " + favSportsTeam.abbreviation() + ".Guid: " + favSportsTeam.teamGuid() +
                        ". TeamId: " + favSportsTeam.teamId() + ". LeagueId: " + favSportsTeam.leagueId() + ".isTunable: " + favSportsTeam.isTunable();
            } else if (favItem.getType().get() == Favorites.Favorite.ArtistRadio) {
                ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel();
                favItem.getArtistRadioChannel(artistRadioChannel);
                favorite = "FavoriteType: artistRadioChannel: " + artistRadioChannel.getName();
                Log.d(TAG,"This Favorite Item is artistRadioChannel: " + artistRadioChannel.getName());
            } else if (favItem.getType().get() == Favorites.Favorite.AdditionalChannel) {
                LiveChannel favLiveChannel = new LiveChannel();
                favItem.getLiveChannel(favLiveChannel);
                favorite = "FavoriteType: Xtra Channel. ChannelNumber: " + favLiveChannel.channelNumber();
                Log.d(TAG,"This Favorite Item is Xtra Channel and Channel Number is " + favLiveChannel.channelNumber());
            }
            else {
                Log.e(TAG,"Unknown Favorite Type");
            }
            strResult.append(favorite).append("\n");
        }
        return strResult;
    }

    private void addCurrentPlayingItem(IAudioPlayerService audioPlayerService) {
        NowPlayingInformationType nowPlayingInformationType = new NowPlayingInformationType();
        audioPlayerService.nowPlayingInformationType(nowPlayingInformationType);

        Log.d(TAG,"NowPlaying Information Type: " + nowPlayingInformationType.get());
        if(nowPlayingInformationType.get() == MediaController.NowPlayingInformation.LiveChannel) {
            NowPlayingLiveChannelInformation nowPlayingLiveChannelInformation = new NowPlayingLiveChannelInformation();
            audioPlayerService.getNowPlayingLiveChannelInformation(nowPlayingLiveChannelInformation);
            LiveChannel liveChannel = new LiveChannel();
            nowPlayingLiveChannelInformation.getChannel(liveChannel);
            if (!liveChannel.isNull()) {
                Log.d(TAG, "Now Playing Channel is not null");
                if (liveChannel.isFavorite()) {
                    Log.d(TAG, "Currently Playing item is already favorited");
                    mMainViewCallback.displaySuccess("Currently playing channel/program is already favorited");
                    return;
                }
                FavoriteItem favItem = new FavoriteItem(liveChannel);
		addFavoriteItem(favItem);
            } else {
                Log.e(TAG, "Now Playing Channel is null");
            }
        } else if(nowPlayingInformationType.get() == MediaController.NowPlayingInformation.MixChannel) {
            NowPlayingMixChannelInformation nowPlayingMixChannelInformation = new NowPlayingMixChannelInformation();
            audioPlayerService.getNowPlayingMixChannelInformation(nowPlayingMixChannelInformation);
            LiveChannel liveChannel = new LiveChannel();
            nowPlayingMixChannelInformation.getChannel(liveChannel);
            if (!liveChannel.isNull()) {
                Log.d(TAG, "Now Playing Xtra Channel is not null");
                if (liveChannel.isFavorite()) {
                    Log.d(TAG, "Currently Playing item is already favorited");
                    mMainViewCallback.displaySuccess("Currently playing channel/program is already favorited");
                    return;
                }
                FavoriteItem favItem = new FavoriteItem(liveChannel);
                addFavoriteItem(favItem);
            } else {
                Log.e(TAG, "Now Playing Xtra Channel is null");
            }
        } else if(nowPlayingInformationType.get() == MediaController.NowPlayingInformation.AudioEpisode) {
            NowPlayingEpisodeInformation nowPlayingEpisodeInformation = new NowPlayingEpisodeInformation();
            audioPlayerService.getNowPlayingEpisodeInformation(nowPlayingEpisodeInformation);
            Episode nowPlayingEpisode = new Episode();
            nowPlayingEpisodeInformation.getEpisode(nowPlayingEpisode);
            if (!nowPlayingEpisode.isNull()) {
                Log.d(TAG, "Now Playing Episode is not null");
                Show nowPlayingShow = new Show();
                nowPlayingEpisode.getShow(nowPlayingShow);
                if (!nowPlayingShow.isNull()) {
                    Log.d(TAG, "Now Playing Show is not null");
                    if (nowPlayingShow.isFavorite()) {
                        Log.d(TAG, "Currently Playing item is already favorited");
                        mMainViewCallback.displaySuccess("Currently playing channel/program is already favorited");
                        return;
                    }
                    FavoriteItem favItem = new FavoriteItem(nowPlayingShow);
                    addFavoriteItem(favItem);
                } else {
                    Log.e(TAG, "Now Playing Show is null");
                }
            } else {
                Log.e(TAG, "Now Playing Episode is null");
            }
        } else if(nowPlayingInformationType.get() == MediaController.NowPlayingInformation.SportsChannel) {
            Log.e(TAG,"Not supported");
        } else if(nowPlayingInformationType.get() == MediaController.NowPlayingInformation.ArtistRadioChannel) {
            NowPlayingArtistRadioInformation nowPlayingArtistRadioInformation = new NowPlayingArtistRadioInformation();
            audioPlayerService.getNowPlayingArtistRadioInformation(nowPlayingArtistRadioInformation);
            ArtistRadioChannel favoriteArtistRadioChannel = new ArtistRadioChannel();
            nowPlayingArtistRadioInformation.getArtistRadioChannel(favoriteArtistRadioChannel);
            if (!favoriteArtistRadioChannel.isNull()) {
                Log.d(TAG, "Now Playing ArtistRadioChannel is not null");

                // This original item is used to pass through to addFavoriteItem when we have determined that we are not already favorited
                // IMPORTANT: This was the quicker workaround since Scalar<> types don't support onResult pattern very well right now
                FavoriteItem favItem = new FavoriteItem(favoriteArtistRadioChannel);
                FavoriteItem favItemOut = new FavoriteItem() {
                    @Override
                    public void onResult() {
                        this.swigTakeOwnership();
                        Log.d(TAG, "isFavoriteAsync OnResult with status: " + this.status());

                        boolean status = this.status() == AsyncStatus.OK;
                        if (status) {
                            // Expectation is that isNull == true for not favorited, false for favorited
                            if (!this.isNull()) {
                                Log.d(TAG, "Currently Playing item is already favorited");
                                mMainViewCallback.displaySuccess("Currently playing channel/program is already favorited");
                                return;
                            }
                            // Add the original item, not this onResult copy (this is the android workaround for now)
                            addFavoriteItem(favItem);
                        }
                    }
                };
                favItemOut.swigReleaseOwnership();
                IUserDataService userDataService = ServiceUtil.getUserDataService();
                if(userDataService == null) {
                    return;
                }
                userDataService.isFavoriteAsync(favItem, favItemOut);
            } else {
                Log.e(TAG, "Now Playing ArtistRadioChannel failed");
            }
        }
    }

    private void addFavoriteItem(FavoriteItem favItem) {
	if (favItem == null) {
            Log.d(TAG, "getCurrentPlayingItem favItem was null");
            mMainViewCallback.displayError(TAG,"Failed to create FavoriteItem for currently playing program");
            return;
        }

        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        StringBuilder msg = new StringBuilder();

        Log.d(TAG,"Calling addFavoriteItemAsync");
        Favorites favoriteChannels = initFavoriteChannelsObject(FavoriteAction.ADD_FAVORITES, msg);
        favoriteChannels.swigReleaseOwnership();
        userDataService.addFavoriteItemAsync(favItem, favoriteChannels);
    }

    private Favorites initFavoriteChannelsObject(final FavoriteAction action, final StringBuilder msg) {
        Favorites favoriteChannels = new Favorites() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG, "Favorites Object OnResult with status: " + this.status());

                boolean status = (this.status() == AsyncStatus.OK) ? true : false;
                if (status) {
                    updateFavorites(this);
                }
                sendResult(status, action, msg);
            }
        };

        return favoriteChannels;
    }

}
