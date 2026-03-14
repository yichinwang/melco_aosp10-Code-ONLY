package com.siriusxm.emmademo;

import android.content.Context;
import android.util.Log;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Episode;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.MediaController;
import com.siriusxm.emma.generated.NowPlayingArtistRadioInformation;
import com.siriusxm.emma.generated.NowPlayingBaseInformation;
import com.siriusxm.emma.generated.NowPlayingEpisodeInformation;
import com.siriusxm.emma.generated.NowPlayingInformationType;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.Recommendations;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Show;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.VectorEpisode;
import com.siriusxm.emma.generated.VectorShow;

import java.lang.ref.WeakReference;


public class RelatedUtil {

    private static final String TAG = RelatedUtil.class.getSimpleName();
    // Singleton
    private static RelatedUtil sInstance;

    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;
    private Context mContext;

    public static RelatedUtil getInstance(ServiceManager serviceManager, Context context, MainViewCallback cb) {
        if (sInstance == null) {
            sInstance = new RelatedUtil(serviceManager, context, cb);
        } else {
            sInstance.updateInstance(serviceManager, context, cb);
        }
        return sInstance;
    }

    private RelatedUtil(ServiceManager serviceManager, Context context, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
        mContext = context;
    }

    private void updateInstance(ServiceManager serviceManager, Context context, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
        mContext = context;
    }

    public void getRelatedContents() {
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }

        Log.d(TAG, "getRelatedContents");

        NowPlayingInformationType nowPlayingInformationType = new NowPlayingInformationType();
        if (audioPlayerService.nowPlayingInformationType(nowPlayingInformationType).isSuccessful()) {
            if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.LiveChannel) {
                NowPlayingLiveChannelInformation nowPlayingLiveChannelInformation = new NowPlayingLiveChannelInformation();
                if (audioPlayerService.getNowPlayingLiveChannelInformation(nowPlayingLiveChannelInformation).isSuccessful()) {
                    Log.d(TAG, "Get Related contents for current channel: Please check ip connection is avail or not");
                    getRelated(nowPlayingLiveChannelInformation);
                } else {
                    mMainViewCallback.displayError(TAG, "Failed to get nowPlayingLiveChannelInformation");
                }
            } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.AudioEpisode) {
                NowPlayingEpisodeInformation nowPlayingEpisodeInformation = new NowPlayingEpisodeInformation();
                if (audioPlayerService.getNowPlayingEpisodeInformation(nowPlayingEpisodeInformation).isSuccessful()) {
                    Log.d(TAG, "Get Related contents for current On Demand Episodes: Please check ip connection is avail or not");
                    getRelated(nowPlayingEpisodeInformation);
                } else {
                    mMainViewCallback.displayError(TAG, "Failed to get nowPlayingEpisodeInformation");
                }
            } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.SportsChannel) {
                NowPlayingSportsChannelInformation nowPlayingSportsChannelInformation = new NowPlayingSportsChannelInformation();
                if (audioPlayerService.getNowPlayingSportsChannelInformation(nowPlayingSportsChannelInformation).isSuccessful()) {
                    Log.d(TAG, "Get Related contents for current sports channel: Please check ip connection is avail or not");
                    getRelated(nowPlayingSportsChannelInformation);
                } else {
                    mMainViewCallback.displayError(TAG, "Failed to get NowPlayingSportsChannelInformation");
                }
            } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.ArtistRadioChannel) {
                NowPlayingArtistRadioInformation nowPlayingArtistRadioInformation = new NowPlayingArtistRadioInformation();
                if (audioPlayerService.getNowPlayingArtistRadioInformation(nowPlayingArtistRadioInformation).isSuccessful()) {
                    Log.d(TAG, "Get Related contents for Artist Radio: Please check ip connection is avail or not");
                    getRelated(nowPlayingArtistRadioInformation);
                } else {
                    mMainViewCallback.displayError(TAG, "Failed to get nowPlayingArtistRadioInformation");
                }
            } else {
                mMainViewCallback.displayError(TAG, "nowPlayingInformationType did not match anything we expected! nowPlayingInformationType.get()=" + nowPlayingInformationType.get().toString());
            }
        } else {
            mMainViewCallback.displayError(TAG, "Failed to get nowPlayingInformationType");
        }
    }

    public void getAvailableShows() {
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }

        Log.d(TAG, "getAvailableShows");

        NowPlayingInformationType nowPlayingInformationType = new NowPlayingInformationType();
        if (audioPlayerService.nowPlayingInformationType(nowPlayingInformationType).isSuccessful()) {
            NowPlayingLiveChannelInformation nowPlayingLiveChannelInformation = new NowPlayingLiveChannelInformation();
            if (audioPlayerService.getNowPlayingLiveChannelInformation(nowPlayingLiveChannelInformation).isSuccessful()) {
                LiveChannel liveChannel = new LiveChannel();
                if (nowPlayingLiveChannelInformation.getChannel(liveChannel) == Status.OK) {
                    VectorShow shows = new VectorShow() {
                        @Override
                        public void onResult() {
                            this.swigTakeOwnership();
                            super.onResult();
                            Log.d(TAG, "onResult with status: " + this.status() + "and count is " + this.size());
                            if (this.status() != AsyncStatus.OK) {
                                mMainViewCallback.displayError(TAG, "Could not retrieve on demand shows for channel");
                                return;
                            }
//                            mMainViewCallback.updateShowsData(mShows);
                            if ((!this.isNull()) && (!this.empty())) {
                                for (int i = 0; i < this.size(); i++) {
                                    Show show = this.at(i);
                                    Log.d(TAG, "Recommended Show : { mediumTitle: " + show.mediumTitle() + "showGUID: " + show.showGUID() + "}");
                                }
                            } else {
                                Log.e(TAG,"No shows available for current channel");
                            }
                        }
                    };
                    shows.swigReleaseOwnership();
                    liveChannel.getOnDemandShowsAsync(shows);
                } else {
                    Log.e(TAG,"Get NowPlayingLiveChannelInformation error");
                }
            } else {
                Log.e(TAG,"Need to listen to a live channel");
            }
        }
    }

    public void getOtherEpisodes() {
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }

        Log.d(TAG, "getOtherEpisodes");

        NowPlayingInformationType nowPlayingInformationType = new NowPlayingInformationType();
        if (audioPlayerService.nowPlayingInformationType(nowPlayingInformationType).isSuccessful()) {
            NowPlayingEpisodeInformation nowPlayingEpisodeInformation = new NowPlayingEpisodeInformation();
            if (audioPlayerService.getNowPlayingEpisodeInformation(nowPlayingEpisodeInformation).isSuccessful()) {
                Show show = new Show();
                if (nowPlayingEpisodeInformation.getShow(show) == Status.OK) {
                    VectorEpisode episodes = new VectorEpisode() {
                        @Override
                        public void onResult() {
                            this.swigTakeOwnership();
                            super.onResult();
                            if (this.status() != AsyncStatus.OK) {
                                mMainViewCallback.displayError(TAG, "Could not retrieve episodes for channel");
                            }
                            if ((!this.isNull()) && (!this.empty())) {
                                Log.d(TAG, "onResult with status: " + this.status() + "and count is " + this.size());
//                            mMainViewCallback.updateShowsData(mShows);
                                for (int i = 0; i < this.size(); i++) {
                                    Episode episode = this.at(i);
                                    Log.d(TAG, "Recommended Episode : { mediumTitle: " + episode.mediumTitle() + "showGUID: " + episode.episodeGuid() + "ShortDescription: " + episode.shortDescription() + "}");
                                }
                            } else {
                                Log.e(TAG, "No Episodes available for this channel");
                            }
                        }
                    };
                    episodes.swigReleaseOwnership();
                    show.getEpisodesAsync(episodes);
                } else {
                    Log.e(TAG, "Get Show from nowPlayingEpisodeInfo Error");
                }
            } else {
                Log.e(TAG, "Get NowPlayingEpisodeInformation Error");
            }
        } else {
            Log.e(TAG,"Need to listen to an Episode");
        }
    }

    public void getRelated(NowPlayingBaseInformation nowPlayingBaseInformation) {
        Log.d(TAG, "getRelated");
        mMainViewCallback.displayGeneralInfo("Getting related recommendations...");
        Recommendations recommendations = new Recommendations() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG, "GetRecommendations for you with Status: " + this.status());
                if (this.status() == AsyncStatus.OK) {
                    if ((!this.isNull())) {
                        RecommendationsUtil.getInstance(mServiceManager, mContext, mMainViewCallback).extractRecommendations(this);
                    } else {
                        Log.e(TAG, "Empty Related Recommendations.");
                        mMainViewCallback.displayGeneralInfo("Empty Related Recommendations");
                    }
                } else {
                    Log.e(TAG, "Get Related Recommendation items Error");
                    mMainViewCallback.displayError(TAG, "Get Related Recommendation items Error");
                }
            }
        };
        recommendations.swigReleaseOwnership();
        nowPlayingBaseInformation.getRelatedRecommendationAsync(recommendations);
    }
}
