package com.siriusxm.emmademo;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import androidx.appcompat.app.AlertDialog;
import android.util.Log;
import android.widget.ListView;

import com.siriusxm.emma.generated.ArtistRadioChannel;
import com.siriusxm.emma.generated.ArtistRadioCreationInfo;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Banner;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.Episode;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ImageSelector;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.Recommendations;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Show;
import com.siriusxm.emma.generated.ShowAdditionalInfo;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.VectorArtistRadioChannel;
import com.siriusxm.emma.generated.VectorArtistRadioCreationInfo;
import com.siriusxm.emma.generated.VectorCategory;
import com.siriusxm.emma.generated.VectorEpisode;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorShow;
import com.siriusxm.emma.generated.VectorSportsEvent;
import com.siriusxm.emma.generated.VectorUnsignedChar;

import java.util.ArrayList;

public class RecommendationsUtil {

    private static final String TAG = RecommendationsUtil.class.getSimpleName();
    // Singleton
    private static RecommendationsUtil sInstance;

    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;
    private Context mContext;

    private static final int LIVECHANNEL_LOGO_WIDTH = 160;
    private static final int LIVECHANNEL_LOGO_HEIGHT = 160;
    private static final int BACKGROUND_WIDTH = 250;
    private static final int BACKGROUND_HEIGHT = 200;
    private static final int LOGO_WIDTH = 110;
    private static final int LOGO_HEIGHT = 110;


    public static RecommendationsUtil getInstance(ServiceManager serviceManager, Context context, MainViewCallback cb) {
        if(sInstance == null) {
            sInstance = new RecommendationsUtil(serviceManager, context, cb);
        } else {
            sInstance.updateInstance(serviceManager, context, cb);
        }
        return sInstance;
    }

    private RecommendationsUtil(ServiceManager serviceManager, Context context, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
        mContext = context;
    }

    private void updateInstance(ServiceManager serviceManager, Context context, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
        mContext = context;
    }

    public void getRecommendationsForYou() {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            mMainViewCallback.displayError(TAG, "getRecommendationsForYouAsync -- userDataService is null");
            return;
        }

        Log.d(TAG,"getRecommendationsForYou");
        mMainViewCallback.displayGeneralInfo("Getting recommendations for you...");
        Recommendations recommendations = new Recommendations() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG,"GetRecommendations for you with Status: " + this.status());
                if (this.status() == AsyncStatus.OK) {
                    extractRecommendations(this);
                } else {
                    Log.e(TAG,"Get Recommendations for you Error");
                    mMainViewCallback.displayError(TAG, "getRecommendationsForYouAsync returned with error status");
                }
            }
        };

        recommendations.swigReleaseOwnership();
        userDataService.getRecommendationsForYouAsync(recommendations);
    }

    void extractRecommendations(Recommendations recommendations) {
        final IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        ArrayList<String> tuningChoice = new ArrayList<>();

        // Live Channel as Recommendations
        VectorLiveChannel liveChannelList = new VectorLiveChannel();
        StringBuilder msg = new StringBuilder();
        if (recommendations.getChannels(liveChannelList) == Status.OK) {
            msg.append("***Recommended Channels***\n");
            for (int i = 0; i < liveChannelList.size(); i++) {
                LiveChannel liveChannel = liveChannelList.at(i);
                extractRecommendedLiveChannel(liveChannel, msg, userDataService);
            }

            if (liveChannelList.size() > 0) {
                tuningChoice.add("Live Channels");
            }
        }

        // Episode as Recommendations
        VectorEpisode episodeList = new VectorEpisode();
        if (recommendations.getEpisodes(episodeList) == Status.OK) {
            msg.append("\n***Recommended Episodes***\n");
            for (int i = 0; i < episodeList.size(); i++) {
                Episode episode = episodeList.at(i);
                extractRecommendedEpisode(episode, msg, userDataService);
            }

            if (episodeList.size() > 0) {
                tuningChoice.add("Episodes");
            }
        }

        // Shows as Recommendations
        VectorShow shows = new VectorShow();
        if (recommendations.getShows(shows) == Status.OK) {
            msg.append("\n***Recommended Shows***\n");
            for (int i = 0; i < shows.size(); i++) {
                Show show = shows.at(i);
                extractRecommendedShow(show, msg, userDataService);
            }

            if (shows.size() > 0) {
                tuningChoice.add("Shows");
            }
        }

        // SportsEvent as Recommendations
        VectorSportsEvent sportsEventList = new VectorSportsEvent();
        if (recommendations.getSports(sportsEventList) == Status.OK) {
            msg.append("\n***Recommended Sports Events***\n");
            for (int i = 0; i < sportsEventList.size(); i++) {
                SportsEvent sportsEvent = sportsEventList.at(i);
                extractRecommendedSportsEvent(sportsEvent, msg, userDataService);
            }

            if (sportsEventList.size() > 0) {
                tuningChoice.add("Sports");
            }
        }

        // Artist Radio Channels as Recommendations
        VectorArtistRadioChannel artistRadioList = new VectorArtistRadioChannel();
        if (recommendations.getArtistRadioChannels(artistRadioList) == Status.OK) {
            msg.append("\n***Recommended Artist Radio Channels***\n");
            for (int i = 0; i < artistRadioList.size(); i++) {
                ArtistRadioChannel artistRadioChannel = artistRadioList.at(i);
                extractRecommendedArtistRadioChannel(artistRadioChannel, msg, userDataService);
            }

            if (artistRadioList.size() > 0) {
                tuningChoice.add("Artist Radio Channels");
            }
        }

        // Artist Radio Creation Info as Recommendations
        VectorArtistRadioCreationInfo artistRadioCreationInfoList = new VectorArtistRadioCreationInfo();
        if (recommendations.getArtistRadioCreationInfos(artistRadioCreationInfoList) == Status.OK) {
            msg.append("\n***Recommended Artist Radio Creation Info***\n");
            for (int i = 0; i < artistRadioCreationInfoList.size(); i++) {
                ArtistRadioCreationInfo artistRadioCreationInfo = artistRadioCreationInfoList.at(i);
                extractRecommendedArtistRadioCreationInfo(artistRadioCreationInfo, msg, userDataService);
            }

            if (artistRadioCreationInfoList.size() > 0) {
                tuningChoice.add("Artist Radio Creation Infos");
            }
        }

        //display prompt to tune to channel type, then second one to tune to specific item
        displayRecommendationsChoices(tuningChoice, liveChannelList, episodeList, shows, sportsEventList, artistRadioList, artistRadioCreationInfoList);

        mMainViewCallback.displaySuccess(msg.toString());
    }

    private void extractRecommendedLiveChannel(LiveChannel liveChannel, StringBuilder msg, IUserDataService userDataService) {
        Log.d(TAG, "Recommended Channel : {channel Number: "+ liveChannel.channelNumber() + "}" );

        Banner banner = BannerUtil.getBanner(userDataService, liveChannel);
        String bannerText = "";
        String bannerType = "";
        if (banner != null && !banner.isNull()) {
            bannerText = banner.text().fallbackText();
            bannerType = banner.text().resourceId();
        }

        boolean isValidItem = liveChannel.isSubscribedOrFreeToAir();

        msg.append("Recommended Channel : {channel Number: ")
                .append(liveChannel.channelNumber())
                .append(", Banner: ")
                .append(bannerText)
                .append(", Banner Type: ")
                .append(bannerType)
                .append(", Channel Status: ")
                .append(isValidItem ? "Active" : "[inactive] Subscribe to Listen")
                .append("}\n");

        int sortOrder = liveChannel.getRecommendationSortOrder();
        ImageSet channelImageSet = new ImageSet();
        VectorUnsignedChar logo = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() == AsyncStatus.OK) {
                    Log.d(TAG, "Filled Log image");
                }
            }
        };

        VectorUnsignedChar background = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() == AsyncStatus.OK) {
                    Log.d(TAG, "Filled Log image");
                }
            }
        };

        if (liveChannel.getImageSet(channelImageSet) == Status.OK) {
            // Get Logo image from ImageSelector
            ImageSelector selector = new ImageSelector(ImageSelector.Image.ChannelColorChannelLogoOnDark,
                    RecommendationsUtil.LIVECHANNEL_LOGO_WIDTH, RecommendationsUtil.LIVECHANNEL_LOGO_HEIGHT);

            logo.swigReleaseOwnership();
            AsyncStatus retVal = channelImageSet.getImageDataForSelectorAsync(selector, logo);
            if (retVal == AsyncStatus.RequestInProgress) {
                Log.d(TAG, "Updating logo");
            }
        }

        VectorCategory categories = new VectorCategory();

        if (liveChannel.getCategories(categories) == Status.OK) {
            if (!categories.empty()) {
                Category category = categories.front();
                // There is no channel bg, so get category bg
                if (category.getImageSet(channelImageSet) == Status.OK) {
                    ImageSelector selector2 = new ImageSelector(ImageSelector.Image.CategoryBackground,
                            RecommendationsUtil.BACKGROUND_WIDTH, RecommendationsUtil.BACKGROUND_HEIGHT);
                    background.swigReleaseOwnership();
                    AsyncStatus retVal = channelImageSet.getImageDataForSelectorAsync(selector2, background);

                    if (retVal == AsyncStatus.RequestInProgress) {
                        Log.d(TAG, "Updating Category Background");
                    }
                }
            }
        }
        Log.d(TAG, "Recommended Channel sortOrder: " + sortOrder +
                "Channel: {channel Number: "+ liveChannel.channelNumber() + "}" +
                /*"  \n size of channel logo image data: " + logo.size() +
                "  \n size of channel background image data: " + background.size() +*/ "\n");
    }

    private void extractRecommendedEpisode(Episode episode, StringBuilder msg, IUserDataService userDataService) {
        Log.d(TAG, "Recommended Episode: { mediumTitle: " + episode.mediumTitle() + ", EpisodeGuid: " + episode.episodeGuid() + "}" );

        Banner banner = BannerUtil.getBanner(userDataService, episode);
        String bannerText = "";
        String bannerType = "";
        if (banner != null && !banner.isNull()) {
            bannerText = banner.text().fallbackText();
            bannerType = banner.text().resourceId();
        }

        LiveChannel channel = new LiveChannel();
        boolean isValidItem = false;
        if (episode.getChannel(channel) == Status.OK) {
            isValidItem = channel.isSubscribedOrFreeToAir();
        }

        msg.append("Recommended Episode : { mediumTitle: ")
                .append(episode.mediumTitle())
                .append(", EpisodeGuid: ")
                .append(episode.episodeGuid())
                .append(", Banner: ")
                .append(bannerText)
                .append(", Banner Type: ")
                .append(bannerType)
                .append(", Channel Status: ")
                .append(isValidItem ? "Active" : "[inactive] Subscribe to Listen")
                .append("}\n");

        int sortOrder = episode.getRecommendationSortOrder();
        VectorUnsignedChar logo = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() == AsyncStatus.OK) {
                    Log.d(TAG, "Filled Log image");
                }
            }
        };

        VectorUnsignedChar background = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() == AsyncStatus.OK) {
                    Log.d(TAG, "LiveChannel Background logo status:");
                }
            }
        };

        Show show = new Show();
        if (episode.getShow(show) == Status.OK) {
            Log.d(TAG, "extractRecommendedEpisode getShow was Status.OK");
            ImageSet showImageSet = new ImageSet();
            if (show.getImageSet(showImageSet) == Status.OK) {
                ImageSelector selector = new ImageSelector(ImageSelector.Image.ShowLogoOnDark,
                        RecommendationsUtil.LOGO_WIDTH, RecommendationsUtil.LOGO_HEIGHT);
                logo.swigReleaseOwnership();
                AsyncStatus retVal = showImageSet.getImageDataForSelectorAsync(selector, logo);

                if (retVal == AsyncStatus.RequestInProgress) {
                    Log.d(TAG, "Updating the Show Logo Image");
                }
            }

            LiveChannel liveChannel = new LiveChannel();
            ImageSet channelImageSet = new ImageSet();

            if (show.getChannel(liveChannel) == Status.OK) {
                Log.d(TAG, "extractRecommendedEpisode getChannel was Status.OK");
                // There is no channel bg, fallback to category bg
                VectorCategory categories = new VectorCategory();
                if (liveChannel.getCategories(categories) == Status.OK) {
                    if (categories.front().getImageSet(channelImageSet) == Status.OK) {
                        ImageSelector selector2 = new ImageSelector(ImageSelector.Image.CategoryBackground,
                                RecommendationsUtil.BACKGROUND_WIDTH, RecommendationsUtil.BACKGROUND_HEIGHT);
                        background.swigReleaseOwnership();
                        AsyncStatus retVal = channelImageSet.getImageDataForSelectorAsync(selector2, background);
                        if (retVal == AsyncStatus.RequestInProgress) {
                            Log.d(TAG,"Updating the Channel Background Logo");
                        }
                    }
                }
                Log.d(TAG, "extractRecommendedEpisode banner=" + bannerText);
            } else {
                Log.d(TAG, "extractRecommendedEpisode getChannel was not Status.OK");
            }
        } else {
            Log.d(TAG, "extractRecommendedEpisode getShow was not Status.OK");
        }

        Log.d(TAG, "Recommended Episode sortOrder: " + sortOrder + "\n" +
                "Episode: { mediumTitle: " + episode.mediumTitle() + ",ShowGuid: " + episode.episodeGuid() + "}"
                /*+ "\n  size of episode logo image data: " + logo.size() +
                "\n  size of episode background image data: " + background.size()*/);
    }

    private void extractRecommendedShow(Show show, StringBuilder msg, IUserDataService userDataService) {
        Log.d(TAG, "Recommended Show : { mediumTitle: " + show.mediumTitle() + "showGUID: " + show.showGUID() + "}");

        Banner banner = BannerUtil.getBanner(userDataService, show);
        String bannerText = "";
        String bannerType = "";
        if (banner != null && !banner.isNull()) {
            bannerText = banner.text().fallbackText();
            bannerType = banner.text().resourceId();
        }

        LiveChannel channel = new LiveChannel();
        boolean isValidItem = false;
        if (show.getChannel(channel) == Status.OK) {
            isValidItem = channel.isSubscribedOrFreeToAir();
        }

        msg.append("Recommended Show : { mediumTitle: ")
                .append(show.mediumTitle())
                .append(",ShowGuid: ")
                .append(show.showGUID())
                .append(", Banner: ")
                .append(bannerText)
                .append(", Banner Type: ")
                .append(bannerType)
                .append(", Channel Status: ")
                .append(isValidItem ? "Active" : "[inactive] Subscribe to Listen")
                .append("}\n");

        int sortOrder = show.getRecommendationSortOrder();
        VectorUnsignedChar logo = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() == AsyncStatus.OK) {
                    Log.d(TAG, "Filled Log image");
                }
            }
        };
        VectorUnsignedChar background = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() == AsyncStatus.OK) {
                    Log.d(TAG, "LiveChannel Background logo status:");
                }
            }
        };

        ImageSet showImageSet = new ImageSet();
        if (show.getImageSet(showImageSet) == Status.OK) {
            ImageSelector selector = new ImageSelector(ImageSelector.Image.ShowLogoOnDark,
                    RecommendationsUtil.LOGO_WIDTH, RecommendationsUtil.LOGO_HEIGHT);
            logo.swigReleaseOwnership();
            AsyncStatus retVal = showImageSet.getImageDataForSelectorAsync(selector, logo);
            if (retVal == AsyncStatus.RequestInProgress) {
            }
        }

        VectorLiveChannel liveChannels = new VectorLiveChannel();
        ImageSet channelImageSet = new ImageSet();
        if (show.getChannels(liveChannels) == Status.OK) {
            if (!liveChannels.empty()) {
                LiveChannel liveChannel = liveChannels.front();
                VectorCategory categories = new VectorCategory();
                if (liveChannel.getCategories(categories) == Status.OK) {
                    if (!categories.empty() && categories.front().getImageSet(channelImageSet) == Status.OK) {
                        ImageSelector selector2 = new ImageSelector(ImageSelector.Image.CategoryBackground,
                                RecommendationsUtil.BACKGROUND_WIDTH, RecommendationsUtil.BACKGROUND_HEIGHT);
                        background.swigReleaseOwnership();
                        AsyncStatus retVal = channelImageSet.getImageDataForSelectorAsync(selector2, background);
                        if (retVal == AsyncStatus.RequestInProgress) {
                        }
                    }
                }
            }
        }

        Log.d(TAG, "Recommended Show sortOrder: " + sortOrder + "\n"
                +  "Show: { mediumTitle: " + show.mediumTitle() + "showGUID: " + show.showGUID() + "}"
                /*+ "\n  size of show logo image data: " + logo.size() + "\n"
                + "\n  size of show background image data: " + background.size()*/ + "\n");

    }

    private void extractRecommendedSportsEvent(SportsEvent sportsEvent, StringBuilder msg, IUserDataService userDataService) {
        Log.d(TAG, "Recommended Sports Event sortOrder: " + sportsEvent.getRecommendationSortOrder() + "\n"
                +  "");

        Banner banner = new Banner();
        String bannerText = "";
        if (userDataService.getBanner(sportsEvent, banner).isSuccessful() && !banner.isNull()) {
            bannerText = banner.text().fallbackText();
        }
        msg.append("Recommended Sports Events : { title: ")
                .append(sportsEvent.title())
                .append(", Banner: ")
                .append(bannerText)
                .append("}\n");
    }

    private void extractRecommendedArtistRadioChannel(ArtistRadioChannel artistRadioChannel, StringBuilder msg, IUserDataService userDataService) {
        Log.d(TAG, "Recommended Artist Radio Channel sortOrder: " + artistRadioChannel.getRecommendationSortOrder() + "\n"
                +  "");
        //TODO Need to do this when there's a way to get banners for artist radio
//        Banner banner = new Banner();
//        String bannerText = "";
//        if (userDataService.getBanner(artistRadioChannel, banner).isSuccessful() && !banner.isNull()) {
//            bannerText = banner.text().fallbackText();
//        }

        msg.append("Recommended Artist Radio Channels: ")
                .append(ArtistRadioUtil.getData(artistRadioChannel))
                .append("\n");
    }

    private void extractRecommendedArtistRadioCreationInfo(ArtistRadioCreationInfo artistRadioCreationInfo, StringBuilder msg, IUserDataService userDataService) {
        Log.d(TAG, "Recommended Artist Radio Creation Info sortOrder: " + artistRadioCreationInfo.getRecommendationSortOrder() + "\n"
                +  "");
        //TODO Need to do this when there's a way to get banners for artist radio
//        Banner banner = new Banner();
//        String bannerText = "";
//        if (userDataService.getBanner(artistRadioChannel, banner).isSuccessful() && !banner.isNull()) {
//            bannerText = banner.text().fallbackText();
//        }

        msg.append("Recommended Artist Radio Creation Info: ")
                .append(ArtistRadioUtil.getData(artistRadioCreationInfo))
                .append("\n");
    }

    private static class VectorTunableLists{
        public VectorLiveChannel liveChannelList = null;
        public VectorEpisode episodeList = null;
        public VectorShow showList = null;
        public VectorSportsEvent sportsList = null;
        public VectorArtistRadioChannel artistRadioChannelList = null;
        public VectorArtistRadioCreationInfo artistRadioCreationInfoList = null;
    }

    private void displayRecommendationsChoices(ArrayList<String> list,
                                               final VectorLiveChannel liveChannelList,
                                               final VectorEpisode episodeList,
                                               final VectorShow showList,
                                               final VectorSportsEvent sportsList,
                                               final VectorArtistRadioChannel artistRadioChannelList,
                                               final VectorArtistRadioCreationInfo artistRadioCreationInfoList) {

        final IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        String [] items = list.toArray(new String[list.size()]);
        final VectorTunableLists vectorTunableLists = new VectorTunableLists();

        final AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Choose type to tune to")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        ListView itemList = ((AlertDialog)dialog).getListView();
                        ArrayList<String> chosenItemList = new ArrayList<>();
                        String recommendedType = itemList.getItemAtPosition(item).toString();
                        switch(recommendedType) {
                            case "Live Channels":
                                for (int i = 0; i < liveChannelList.size(); i++ ) {
                                    StringBuilder choiceItem = new StringBuilder();
                                    LiveChannel liveChannel = liveChannelList.at(i);
                                    extractRecommendedLiveChannel(liveChannel, choiceItem, userDataService);
                                    chosenItemList.add(choiceItem.toString());
                                }
                                vectorTunableLists.liveChannelList = liveChannelList;
                                break;
                            case "Episodes":
                                for (int i = 0; i < episodeList.size(); i++ ) {
                                    StringBuilder choiceItem = new StringBuilder();
                                    Episode episode = episodeList.at(i);
                                    extractRecommendedEpisode(episode, choiceItem, userDataService);
                                    chosenItemList.add(choiceItem.toString());
                                }
                                vectorTunableLists.episodeList = episodeList;
                                break;
                            case "Shows":
                                for (int i = 0; i < showList.size(); i++ ) {
                                    StringBuilder choiceItem = new StringBuilder();
                                    Show show = showList.at(i);
                                    extractRecommendedShow(show, choiceItem, userDataService);
                                    chosenItemList.add(choiceItem.toString());
                                }
                                vectorTunableLists.showList = showList;
                                break;
                            case "Sports":
                                for (int i = 0; i < sportsList.size(); i++ ) {
                                    StringBuilder choiceItem = new StringBuilder();
                                    SportsEvent sportsEvent = sportsList.at(i);
                                    extractRecommendedSportsEvent(sportsEvent, choiceItem, userDataService);
                                    chosenItemList.add(choiceItem.toString());
                                }
                                vectorTunableLists.sportsList = sportsList;
                                break;
                            case "Artist Radio Channels":
                                for (int i = 0; i < artistRadioChannelList.size(); i++ ) {
                                    StringBuilder choiceItem = new StringBuilder();
                                    ArtistRadioChannel artistRadioChannel = artistRadioChannelList.at(i);
                                    extractRecommendedArtistRadioChannel(artistRadioChannel, choiceItem, userDataService);
                                    chosenItemList.add(choiceItem.toString());
                                }
                                vectorTunableLists.artistRadioChannelList = artistRadioChannelList;
                                break;
                            case "Artist Radio Creation Infos":
                                for (int i = 0; i < artistRadioCreationInfoList.size(); i++ ) {
                                    StringBuilder choiceItem = new StringBuilder();
                                    ArtistRadioCreationInfo artistRadioCreationInfo = artistRadioCreationInfoList.at(i);
                                    extractRecommendedArtistRadioCreationInfo(artistRadioCreationInfo, choiceItem, userDataService);
                                    chosenItemList.add(choiceItem.toString());
                                }
                                vectorTunableLists.artistRadioCreationInfoList = artistRadioCreationInfoList;
                                break;
                            default:
                                //error
                                return;
                        }
                        displayTuningDialog(chosenItemList, vectorTunableLists);
                    }
                });

        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                builder.show();
            }
        });
    }

    private void displayTuningDialog(ArrayList<String> tuningChoice,
                                     final VectorTunableLists vectorTunableLists) {
        String [] items = tuningChoice.toArray(new String[tuningChoice.size()]);

        final AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Choose Item to Tune to")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        if (vectorTunableLists.liveChannelList != null) {
                            ControlsUtil.tune(mServiceManager, vectorTunableLists.liveChannelList.at(item));
                        } else if (vectorTunableLists.episodeList != null) {
                            ControlsUtil.tune(mServiceManager, vectorTunableLists.episodeList.at(item));
                        } else if (vectorTunableLists.showList != null) {
                            tuneToRecommendedShow(vectorTunableLists.showList.at(item));
                        } else if (vectorTunableLists.sportsList != null) {
                            ControlsUtil.tune(mServiceManager, vectorTunableLists.sportsList.at(item));
                        } else if (vectorTunableLists.artistRadioChannelList != null) {
                            ControlsUtil.tune(mServiceManager, vectorTunableLists.artistRadioChannelList.at(item));
                        } else if (vectorTunableLists.artistRadioCreationInfoList != null) {
                            ArtistRadioUtil.getInstance(mServiceManager, mMainViewCallback)
                                    .createArtistRadioStation(vectorTunableLists.artistRadioCreationInfoList.at(item));
                        }
                    }
                });

        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                builder.show();
            }
        });
    }

    private void tuneToRecommendedShow(final Show recommendedShow) {
        mMainViewCallback.displayGeneralInfo("Preparing tune to recommended show...");
        ShowAdditionalInfo additionalInfo = new ShowAdditionalInfo() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG,"tuneToRecommendedShow getAdditionalInfoAsync returned with Status: " + this.status());
                if (this.status() != AsyncStatus.OK) {
                    //do failure
                    mMainViewCallback.displayError(TAG, "Failed to get additional info from show for tuning purposes");
                    //try tuning to channel instead
                    LiveChannel channel = new LiveChannel();
                    if (recommendedShow.getChannel(channel) == Status.OK && !channel.isNull()) {
                        ControlsUtil.tune(mServiceManager, channel);
                    } else {
                        mMainViewCallback.appendError(TAG, "Failed to tune to recommendedshow channel as well!");
                    }
                    return;
                }

                VectorEpisode vectorEpisode = new VectorEpisode();

                if (this.getOnDemandEpisodes(vectorEpisode) != Status.OK) {
                    //do failure
                    mMainViewCallback.displayError(TAG, "Failed to get getOnDemandEpisodes from ShowAdditionalInfo for tuning purposes");
                    return;
                }

                if (vectorEpisode.isNull()) {
                    //do failure
                    mMainViewCallback.displayError(TAG, "VectorEpisodes returned null! Can't tune to episode");
                    return;
                }

                if (vectorEpisode.size() == 0) {
                    //do failure
                    mMainViewCallback.displayGeneralInfo("Episode list was empty for Show");
                    return;
                }

                for (int i = 0; i < vectorEpisode.size(); i++) {
                    Episode episode = new Episode(vectorEpisode.at(i));
                    if (!episode.isNull()) {
                        //try with next episode
                        ControlsUtil.tuneToEpisode(mServiceManager, episode);
                        return;
                    }
                    //try with next episode
                }
                mMainViewCallback.displayError(TAG, "Could not tune to any episodes; all episodes were null");
            }
        };
        additionalInfo.swigReleaseOwnership();
        recommendedShow.getAdditionalInfoAsync(additionalInfo);
    }
}
