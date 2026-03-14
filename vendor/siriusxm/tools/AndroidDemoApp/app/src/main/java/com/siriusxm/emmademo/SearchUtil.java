package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.ArtistRadioChannel;
import com.siriusxm.emma.generated.ArtistRadioCreationInfo;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Banner;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.Command;
import com.siriusxm.emma.generated.Episode;
import com.siriusxm.emma.generated.ISearchService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.IVoiceSearchService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.NeriticLink;
import com.siriusxm.emma.generated.SearchAsset;
import com.siriusxm.emma.generated.SearchResults;
import com.siriusxm.emma.generated.SearchSource;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Show;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.VectorEpisode;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorSearchResults;
import com.siriusxm.emma.generated.VectorSearchSuggestion;
import com.siriusxm.emma.generated.VoiceSearchResult;
import com.siriusxm.emma.generated.VoiceSearchSession;
import com.siriusxm.emmademo.util.EmmaBiConsumer;
import com.siriusxm.emmademo.util.EmmaTriConsumer;

public class SearchUtil {

    private static final String TAG = SearchUtil.class.getSimpleName();

    public static void getSearchResults(ServiceManager serviceManager, final String searchTerm, final EmmaTriConsumer<Boolean, String, VectorSearchResults> cb) {
        Log.d(TAG, "getSearchResults for " + searchTerm);
        ISearchService searchService = ServiceUtil.getSearchService();
        if (searchService == null) {
            return;
        }

        VectorSearchResults vectorSearchResults = new VectorSearchResults() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG, "onResult: Received the SearchResults Object Update");
                boolean success = this.status() == AsyncStatus.OK;
                cb.accept(success, searchTerm, this);
            }
        };

        vectorSearchResults.swigReleaseOwnership();
        searchService.getSearchResultsAsync(searchTerm, SearchSource.Text, vectorSearchResults);
    }

    public static void getSearchSuggestions(ServiceManager serviceManager, String searchTerm, final EmmaBiConsumer<Boolean, VectorSearchSuggestion> cb) {
        Log.d(TAG, "getSearchSuggestions for " + searchTerm);

        ISearchService searchService = ServiceUtil.getSearchService();
        if (searchService == null) {
            return;
        }

        VectorSearchSuggestion vectorSearchSuggestions = new VectorSearchSuggestion() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG, "onResult: Received the SearchResults Object Update");
                boolean success = this.status() == AsyncStatus.OK;
                cb.accept(Boolean.valueOf(success), this);
            }
        };

        vectorSearchSuggestions.swigReleaseOwnership();
        searchService.getSearchSuggestionsAsync(searchTerm, vectorSearchSuggestions);
    }

    static class Results {
        public String[] msgs;
        // Has null where a valid SearchAsset could not get provided.
        public SearchAsset[] assetOrNulls;
        // Only valid where assetOrNulls[i] is non-null.
        public SearchResults.SearchAssetEnum[] types;
    }

    public static Results processSearchResults(final VectorSearchResults searchResults, IUserDataService userDataService) {
        Results ret = new Results();
        ret.msgs = new String[(int) searchResults.size()];
        ret.assetOrNulls = new SearchAsset[(int) searchResults.size()];
        ret.types = new SearchResults.SearchAssetEnum[(int) searchResults.size()];
        for (int i = 0; i < searchResults.size(); i++) {
            SearchResults result = searchResults.at(i);
            SearchAsset asset = new SearchAsset();
            ret.assetOrNulls[i] = asset;  // Possibly overwritten with null.
            if (result.getAsset(asset) != Status.OK) {
                ret.msgs[i] = "Error! Status did not return OK\n";
                ret.assetOrNulls[i] = null;
                ret.msgs[i] += "No Banner Text";
                continue;
            }

            SearchResults.SearchAssetEnum searchAssetEnum = result.type().get();
            ret.types[i] = searchAssetEnum;
            if (searchAssetEnum == SearchResults.SearchAssetEnum.channel) {
                LiveChannel liveChannel = new LiveChannel();
                if (asset.getChannel(liveChannel) == Status.OK) {
                    ret.msgs[i] = "Channel: " + liveChannel.channelNumber() + " Name: " + liveChannel.name() + " Short name: " + liveChannel.shortName() + "\n";
                    Banner banner = BannerUtil.getBanner(userDataService, liveChannel);
                    if (banner != null && !banner.isNull()) {
                        ret.msgs[i] += banner.text().fallbackText();
                    } else {
                        ret.msgs[i] += "No Banner Text\n";
                    }
                } else {
                    ret.msgs[i] = "asset.getChannel returned Error!\n";
                    ret.assetOrNulls[i] = null;
                    ret.msgs[i] += "No Banner Text";
                }
            } else if (searchAssetEnum == SearchResults.SearchAssetEnum.category) {
                Category category = new Category();
                if (asset.getCategory(category) == Status.OK) {
                    ret.msgs[i] = "Category: " + category.name() + " ShortName: " + category.shortName() + "\n";
                } else {
                    ret.msgs[i] = "asset.getCategory returned Error!\n";
                    ret.assetOrNulls[i] = null;
                    ret.msgs[i] += "No Banner Text";
                }
            } else if (searchAssetEnum == SearchResults.SearchAssetEnum.episode) {
                Episode episode = new Episode();
                if (asset.getEpisode(episode) == Status.OK) {
                    ret.msgs[i] = "Episode: " + episode.longTitle() + "\n";
                    Banner banner = BannerUtil.getBanner(userDataService, episode);
                    if (banner != null && !banner.isNull()) {
                        ret.msgs[i] += banner.text().fallbackText();
                    } else {
                        ret.msgs[i] += "No Banner Text\n";
                    }
                } else {
                    ret.msgs[i] = "asset.getEpisode returned Error!\n";
                    ret.assetOrNulls[i] = null;
                    ret.msgs[i] += "No Banner Text";
                }
            } else if (searchAssetEnum == SearchResults.SearchAssetEnum.show) {
                Show show = new Show();
                if (asset.getShow(show) == Status.OK) {
                    ret.msgs[i] = "Show: " + show.longTitle() + "\n";
                    Banner banner = BannerUtil.getBanner(userDataService, show);
                    if (banner != null && !banner.isNull()) {
                        ret.msgs[i] += banner.text().fallbackText();
                    } else {
                        ret.msgs[i] += "No Banner Text\n";
                    }
                } else {
                    ret.msgs[i] = "asset.getShow returned Error!\n";
                    ret.assetOrNulls[i] = null;
                    ret.msgs[i] += "No Banner Text";
                }
            } else if (searchAssetEnum == SearchResults.SearchAssetEnum.sports) {
                SportsEvent sportsEvent = new SportsEvent();
                if (asset.getSports(sportsEvent) == Status.OK) {
                    ret.msgs[i] = "SportsEvent: " + sportsEvent.title() + "\n";
                    Banner banner = BannerUtil.getBanner(userDataService, sportsEvent);
                    if (banner != null && !banner.isNull()) {
                        ret.msgs[i] += banner.text().fallbackText();
                    } else {
                        ret.msgs[i] += "No Banner Text\n";
                    }
                } else {
                    ret.msgs[i] = "asset.getSports returned Error!" + "\n";
                    ret.assetOrNulls[i] = null;
                    ret.msgs[i] += "No Banner Text";
                }
            } else if (searchAssetEnum == SearchResults.SearchAssetEnum.artistRadioChannel) {
                ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel();
                if (asset.getArtistRadioChannel(artistRadioChannel) == Status.OK) {
                    ret.msgs[i] = "Artist Radio Channel: " + artistRadioChannel.getName() + "\n";
                    //TODO banner
                    /*Banner banner = BannerUtil.getBanner(userDataService, artistRadioChannel);
                    if (banner != null && !banner.isNull()) {
                        ret.msgs[i] += banner.text().fallbackText();
                    } else {
                        ret.msgs[i] += "No Banner Text\n";
                    }*/
                } else {
                    ret.msgs[i] = "asset.getArtistRadioChannel returned Error!" + "\n";
                    ret.assetOrNulls[i] = null;
                    ret.msgs[i] += "No Banner Text";
                }
            } else if (searchAssetEnum == SearchResults.SearchAssetEnum.artistRadioCreationInfo) {
                ArtistRadioCreationInfo artistRadioCreationInfo = new ArtistRadioCreationInfo();
                if (asset.getArtistRadioCreationInfo(artistRadioCreationInfo) == Status.OK) {
                    ret.msgs[i] = "Artist Radio Creation Info: " + artistRadioCreationInfo.getName() + "\n";
                    //TODO banner
                    /*Banner banner = BannerUtil.getBanner(userDataService, artistRadioCreationInfo);
                    if (banner != null && !banner.isNull()) {
                        ret.msgs[i] += banner.text().fallbackText();
                    } else {
                        ret.msgs[i] += "No Banner Text\n";
                    }*/
                } else {
                    ret.msgs[i] = "asset.getArtistRadioCreationInfo returned Error!" + "\n";
                    ret.assetOrNulls[i] = null;
                    ret.msgs[i] += "No Banner Text";
                }
            } else if (searchAssetEnum == SearchResults.SearchAssetEnum.unknown) {
                ret.msgs[i] = "Unknown Entry!\n";
                ret.assetOrNulls[i] = null;
                ret.msgs[i] += "No Banner Text";
            } else {
                ret.msgs[i] = "Error! Invalid type\n";
                ret.assetOrNulls[i] = null;
                ret.msgs[i] += "No Banner Text";
            }
        }
        return ret;
    }

    private static void reportTuneStatus(TaskCallback cb, StatusCode status) {
        if (!status.isSuccessful()) {
            cb.displayError(TAG, "Attempted tuning to search result.  tune() reported error.");
        } else {
            cb.displaySuccess("Tuned to search result.  tune() reported success.");
        }
    }

    public static void tuneTo(final ServiceManager sm, SearchAsset asset, SearchResults.SearchAssetEnum type, TaskCallback cb, MainViewCallback mainViewCallback) {
        if (type == SearchResults.SearchAssetEnum.channel) {
            LiveChannel channel = new LiveChannel();
            if (asset.getChannel(channel) == Status.OK) {
                reportTuneStatus(cb, ControlsUtil.tune(sm, channel));
            } else {
                cb.displayError(TAG, "Could not getChannel on search result!");
            }
        } else if (type == SearchResults.SearchAssetEnum.episode) {
            Episode episode = new Episode();
            if (asset.getEpisode(episode) == Status.OK) {
                reportTuneStatus(cb, ControlsUtil.tune(sm, episode));
            } else {
                cb.displayError(TAG, "Could not getEpisode on search result!");
            }

        } else if (type == SearchResults.SearchAssetEnum.show) {
            // If the show has AOD episodes, then tune to the first episode.  Otherwise, if the
            // show is currently live on a channel, then tune to that channel.  Otherwise, tune
            // to the channel that the show normally airs on.
            Show show = new Show();
            if (asset.getShow(show) != Status.OK) {
                cb.displayError(TAG, "Could not getShow on search result!");
                return;
            }

            if (show.audioOnDemandEpisodeCount() > 0) {
                VectorEpisode episodes = new VectorEpisode() {
                    @Override
                    public void onResult() {
                        swigTakeOwnership();

                        if (status() == AsyncStatus.OK && size() > 0) {
                            reportTuneStatus(cb, ControlsUtil.tune(sm, at(0)));
                            status();   // Prevent VectorEpisode from getting finalized before here.
                        }
                        // Else, fall through next case.
                        else {
                            VectorLiveChannel onAirChannels = new VectorLiveChannel();
                            if (show.getOnAirChannels(onAirChannels) == Status.OK && onAirChannels.size() > 0) {
                                reportTuneStatus(cb, ControlsUtil.tune(sm, onAirChannels.at(0)));
                                onAirChannels.status();  // Prevent finalization of onAirChannels before this point.
                                return;
                            }
                            LiveChannel showChannel = new LiveChannel();
                            if (show.getChannel(showChannel) == Status.OK) {
                                reportTuneStatus(cb, ControlsUtil.tune(sm, showChannel));
                                return;
                            }

                            cb.displayError(TAG, "No practical way to tune to Show-based search result.");
                        }
                    }
                };

                episodes.swigReleaseOwnership();
                show.getEpisodesAsync(episodes);
            }
        } else if (type == SearchResults.SearchAssetEnum.sports) {
            SportsEvent event = new SportsEvent();
            if (asset.getSports(event) == Status.OK) {
                reportTuneStatus(cb, ControlsUtil.tune(sm, event));
            } else {
                cb.displayError(TAG, "Could not getSports on search result!");
            }
        } else if (type == SearchResults.SearchAssetEnum.artistRadioChannel) {
            ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel();
            if (asset.getArtistRadioChannel(artistRadioChannel) == Status.OK) {
                reportTuneStatus(cb, ControlsUtil.tune(sm, artistRadioChannel));
            } else {
                cb.displayError(TAG, "Could not getArtistRadioChannel on search result!");
            }
        } else if (type == SearchResults.SearchAssetEnum.artistRadioCreationInfo) {
            ArtistRadioCreationInfo artistRadioCreationInfo = new ArtistRadioCreationInfo();
            if (asset.getArtistRadioCreationInfo(artistRadioCreationInfo) == Status.OK) {
                ArtistRadioUtil.getInstance(sm, mainViewCallback).createArtistRadioStation(artistRadioCreationInfo);
            } else {
                cb.displayError(TAG, "Could not getArtistRadioCreationInfo on search result!");
            }
        } else {
            cb.displayError(TAG, "Search result is not of a type we can tune to: " + type.toString());
        }
    }

    public static void attemptVoiceSearch(ServiceManager serviceManager, final MainViewCallback cb) {
        Log.d(TAG, "attemptVoiceSearch");
        IVoiceSearchService searchService = ServiceUtil.getVoiceSearchService();
        if(searchService == null) {
            return;
        }

        VoiceSearchSession session = new VoiceSearchSession() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();

                boolean success = this.status() == AsyncStatus.OK;
                if (!success) {
                    Log.d(TAG, "Voice search session failed");
                    cb.displayError(TAG, "Voice search session failed");
                    return;
                }

                VoiceSearchResult voiceSearchResult = new VoiceSearchResult();
                if (this.getSearchResults(voiceSearchResult) != Status.OK) {
                    cb.displayError(TAG, "Failed to get voice search results successfully");
                    return;
                }

                if (voiceSearchResult.getResultType().get() == VoiceSearchResult.Type.SearchAssets) {
                    VectorSearchResults results = new VectorSearchResults();
                    if (voiceSearchResult.getSearchResults(results) != Status.OK) {
                        cb.displayError(TAG, "Could not retrieve SearchAssets from VoiceSearchResult!");
                        return;
                    }

                    String searchTerm = voiceSearchResult.getSearchTerm();
                    cb.displayGeneralInfo("Searching for: " + searchTerm);

                    cb.requestProcessSearchResults(success, searchTerm, results);
                }
                else if (voiceSearchResult.getResultType().get() == VoiceSearchResult.Type.SearchCommand){
                    Command searchCommand = new Command();
                    if (voiceSearchResult.getSearchCommand(searchCommand) != Status.OK) {
                        cb.displayError(TAG, "Could not retrieve searchCommand from VoiceSearchResult!");
                        return;
                    }

                    NeriticLink link = new NeriticLink();
                    if (searchCommand.getNeriticLink(link) != Status.OK) {
                        cb.displayError(TAG, "Could not retrieve NeriticLink from searchCommand!");
                        return;
                    }

                    cb.displayGeneralInfo("Received voice search result for term: " + voiceSearchResult.getSearchTerm());
                    NeriticUtil.handleNeriticLink(link, serviceManager, cb);
                }
            }
        };

        session.swigReleaseOwnership();
        searchService.beginVoiceSearch(session);
    }
}
