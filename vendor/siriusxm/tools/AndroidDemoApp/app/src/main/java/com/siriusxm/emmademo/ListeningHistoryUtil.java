package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.ArtistRadioChannel;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Episode;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.RecentChannelsAndEpisodes;
import com.siriusxm.emma.generated.RecentlyPlayedItem;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.VectorRecentlyPlayedItem;

public class ListeningHistoryUtil {

    private static final String TAG = ListeningHistoryUtil.class.getSimpleName();
    // Singleton
    private static ListeningHistoryUtil sInstance;

    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;

    public static ListeningHistoryUtil getInstance(ServiceManager serviceManager, MainViewCallback cb) {
        if(sInstance == null) {
            sInstance = new ListeningHistoryUtil(serviceManager, cb);
        } else {
            sInstance.updateInstance(serviceManager, cb);
        }
        return sInstance;
    }

    public static void deInitialize() {
        sInstance = null;
    }

    private ListeningHistoryUtil(ServiceManager serviceManager, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
    }

    private void updateInstance(ServiceManager serviceManager, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
    }

    public void printListeningHistory() {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            mMainViewCallback.displayError(TAG, "printListeningHistory -- userDataService is null");
            return;
        }

        RecentChannelsAndEpisodes recentChannelsAndEpisodes = new RecentChannelsAndEpisodes() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG,"RecentChannelsEpisodes onResult with status: " + this.status());
                if (this.status() == AsyncStatus.OK) {
                    processRecentChannelsAndEpisodes(this);
                } else {
                    Log.e(TAG,"Failed to get the RecentChannelsAndEpisodes");
                    mMainViewCallback.displayError(TAG, "Failed to get the RecentChannelsAndEpisodes");
                }
            }
        };

        recentChannelsAndEpisodes.swigReleaseOwnership();
        userDataService.getRecentChannelsAndEpisodesAsync(recentChannelsAndEpisodes);
    }

    public void clearListeningHistory() {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            mMainViewCallback.displayError(TAG, "clearListeningHistory -- userDataService is null");
            return;
        }

        RecentChannelsAndEpisodes recentChannelsAndEpisodes = new RecentChannelsAndEpisodes() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG,"RecentChannelsEpisodes onResult with status: " + this.status());
                StringBuilder msg = new StringBuilder("Clearing Listening History... \n");
                if (this.status() == AsyncStatus.OK) {
                    msg.append("Successfully cleared Recent Channels And Episodes");
                    mMainViewCallback.displaySuccess(msg.toString());
                } else {
                    msg.append("Failed to clear the Recent Channels And Episodes");
                    Log.d(TAG, msg.toString());
                    mMainViewCallback.displayError(TAG, msg.toString());
                }
            }
        };

        recentChannelsAndEpisodes.swigReleaseOwnership();
        userDataService.clearRecentChannelsAndEpisodesAsync(recentChannelsAndEpisodes);
    }

    private void processRecentChannelsAndEpisodes(final RecentChannelsAndEpisodes recentChannelsAndEpisodes) {
        Log.d(TAG, "processRecentChannelsAndEpisodes: " + recentChannelsAndEpisodes.count());
        if (!recentChannelsAndEpisodes.isNull()) {
            StringBuilder msg = new StringBuilder();
            mMainViewCallback.displayGeneralInfo("Listening History:");

            VectorRecentlyPlayedItem recentlyPlayedItems = new VectorRecentlyPlayedItem();

            //not async method
            Status status = recentChannelsAndEpisodes.getAllRecentlyPlayeds(recentlyPlayedItems);
            Log.d(TAG, "RecentlyPlayedItems with status: " + status);

            if (status == Status.OK) {
                processRecentlyPlayedItems(recentChannelsAndEpisodes, recentlyPlayedItems, msg);
            } else {
                msg.append("Failed to get the RecentlyPlayedItems");
                mMainViewCallback.appendError(TAG, msg.toString());
            }
        }
    }

    private void processRecentlyPlayedItems(RecentChannelsAndEpisodes recentChannelsAndEpisodes, VectorRecentlyPlayedItem recentlyPlayedItems, final StringBuilder msg) {
        Log.d(TAG, "processRecentlyPlayedItems: " + recentlyPlayedItems.size());

        int episodeCount = 0;
        if (recentlyPlayedItems.isNull()) {
            msg.append("recentlyPlayedItem was null");
            mMainViewCallback.appendError(TAG, msg.toString());
            return;
        }

        for(int i =0; i<recentlyPlayedItems.size(); i++) {
            RecentlyPlayedItem item = recentlyPlayedItems.at(i);

            RecentChannelsAndEpisodes.RecentPlay recentPlayType = item.getType().get();
            if (recentPlayType == RecentChannelsAndEpisodes.RecentPlay.ArtistRadioChannel) {
                ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel();
                if (recentChannelsAndEpisodes.getArtistRadioChannel(i, artistRadioChannel) != Status.OK) {
                    Log.e(TAG, "getArtistRadioChannel Failed");
                    msg.append("Error: getArtistRadioChannel Failed\n");
                    continue;
                }
                if (artistRadioChannel.isNull()) {
                    Log.d(TAG, "artistRadioChannel is NULL");
                    msg.append("artistRadioChannel is NULL\n");
                    continue;
                }
                Log.d(TAG, "Artist Radio Channel: " + ArtistRadioUtil.getData(artistRadioChannel));
                msg.append("Artist Radio Channel: { ")
                        .append(artistRadioChannel.getName())
                        .append("}\n");
            } else if (recentPlayType == RecentChannelsAndEpisodes.RecentPlay.LiveChannel){
                LiveChannel liveChannel = new LiveChannel();
                if (recentChannelsAndEpisodes.getLiveChannel(i, liveChannel) != Status.OK) {
                    Log.e(TAG, "getLiveChannel Failed");
                    msg.append("Error: getLiveChannel Failed\n");
                    continue;
                }
                if (!liveChannel.isNull()) {
                    Log.d(TAG, "Channel: { channel number: " + liveChannel.channelNumber() + "}");
                    msg.append("Channel: { channel number: ")
                            .append(liveChannel.channelNumber())
                            .append("}\n");
                } else {
                    Log.d(TAG, "Live Channel is NULL");
                    msg.append("Live Channel is NULL\n");
                }
            } else if (recentPlayType == RecentChannelsAndEpisodes.RecentPlay.Episode){
                episodeCount++;
                final Episode episode = new Episode() {
                    @Override
                    public void onResult() {
                        this.swigTakeOwnership();
                        super.onResult();
                        Log.d(TAG, "EpisodeAsync with status: " + this.status());
                        if (status() == AsyncStatus.OK) {
                            String result = "Episode: { mediumTitle: " + this.mediumTitle() + ", \n\tshowGuid: " + this.episodeGuid() + "}";
                            mMainViewCallback.appendInfo(result);
                        } else {
                            mMainViewCallback.appendError(TAG, "Failed to get an episode");
                        }
                    }
                };

                episode.swigReleaseOwnership();
                recentChannelsAndEpisodes.getEpisodeAsync(i, episode);
            }
            recentlyPlayedItems.status();
        }

        msg.append("Episode Count: ")
                .append(episodeCount)
                .append("\n");
        mMainViewCallback.appendInfo(msg.toString());
        Log.d(TAG, msg.toString());
    }
}
