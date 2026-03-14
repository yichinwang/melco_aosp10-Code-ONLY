package com.siriusxm.emmademo;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import androidx.annotation.Nullable;
import android.util.Log;

import com.siriusxm.emma.generated.Album;
import com.siriusxm.emma.generated.AntennaState;
import com.siriusxm.emma.generated.AntennaStateChangeEvent;
import com.siriusxm.emma.generated.ArtistAndSongAlertType;
import com.siriusxm.emma.generated.ArtistRadioChannel;
import com.siriusxm.emma.generated.ArtistRadioTrack;
import com.siriusxm.emma.generated.ArtistSongAlertEvent;
import com.siriusxm.emma.generated.AsyncBool;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.AudioAvailability;
import com.siriusxm.emma.generated.AudioAvailabilityStateEvent;
import com.siriusxm.emma.generated.AudioLossThresholdChange;
import com.siriusxm.emma.generated.AudioResourceType;
import com.siriusxm.emma.generated.Banner;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.ChannelListPDTChangeEvent;
import com.siriusxm.emma.generated.ContentType;
import com.siriusxm.emma.generated.Cut;
import com.siriusxm.emma.generated.DateTime;
import com.siriusxm.emma.generated.Episode;
import com.siriusxm.emma.generated.EpisodeSegment;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IServiceConfiguration;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ImageSelector;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.MediaController;
import com.siriusxm.emma.generated.NavigationType;
import com.siriusxm.emma.generated.NowPlayingArtistRadioInformation;
import com.siriusxm.emma.generated.NowPlayingMixChannelInformation;
import com.siriusxm.emma.generated.NowPlayingBaseInformation;
import com.siriusxm.emma.generated.NowPlayingEpisodeInformation;
import com.siriusxm.emma.generated.NowPlayingInformationType;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.NowPlayingUpdate;
import com.siriusxm.emma.generated.PlayStartType;
import com.siriusxm.emma.generated.PlayStateChangeEvent;
import com.siriusxm.emma.generated.PlayStateType;
import com.siriusxm.emma.generated.PlayableItemInfo;
import com.siriusxm.emma.generated.PlaybackRestrictions;
import com.siriusxm.emma.generated.SATSubscriptionStatus;
import com.siriusxm.emma.generated.SatIpIndicator;
import com.siriusxm.emma.generated.SatIpIndicatorChange;
import com.siriusxm.emma.generated.SatIpIndicatorType;
import com.siriusxm.emma.generated.Seconds;
import com.siriusxm.emma.generated.SeekItem;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.Show;
import com.siriusxm.emma.generated.SignalState;
import com.siriusxm.emma.generated.SignalStateChangeEvent;
import com.siriusxm.emma.generated.SoundStateChangeEvent;
import com.siriusxm.emma.generated.SoundStateScalar;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsChannel;
import com.siriusxm.emma.generated.StartOverAvailabilityChange;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.TuneRequestEvent;
import com.siriusxm.emma.generated.TuneRequestStartedEvent;
import com.siriusxm.emma.generated.VectorArtist;
import com.siriusxm.emma.generated.VectorEpisodeSegment;
import com.siriusxm.emma.generated.VectorUnsignedChar;
import com.siriusxm.emma.platform.clientinfo.ClientInfo;

import java.util.concurrent.atomic.AtomicLong;

public class AudioPlayerServiceListener extends IServiceListener {

    public static final String TAG = AudioPlayerServiceListener.class.getSimpleName();

    private ServiceManager mServiceManager;
    // TODO: This is gross, and the reason this isn't a MainViewCallback is to call useChallengeValidation.
    private MainActivity mMainViewCallback;

    private IServiceListenerWeakPtr mWeakPtr;

    private AtomicLong mNowPlayingUpdateFencingToken = new AtomicLong(0);
    private AtomicLong mTuneRequestFencingToken = new AtomicLong(0);

    private static final int COLOR_CHANNEL_LOGO_WIDTH = 180;
    private static final int COLOR_CHANNEL_LOGO_HEIGHT = 144;

    private static final int CATEGORY_BACKGROUND_LANDSCAPE_WIDTH = 1300;
    private static final int CATEGORY_BACKGROUND_LANDSCAPE_HEIGHT = 800;

    public AudioPlayerServiceListener(ServiceManager serviceManager, MainActivity mainViewCallback) {
        mServiceManager = serviceManager;
        mMainViewCallback = mainViewCallback;
    }

    @Override
    public void onServiceStateUpdate(ServiceState state) {
        Log.d(TAG, "onServiceStateUpdate: " + state.toString());
        if (state == ServiceState.READY_BOTH || state == ServiceState.READY_SAT || state == ServiceState.READY_IP) {
            mMainViewCallback.onReadyAudio();
        }
        mMainViewCallback.appendInfo("AudioPlayerServiceListener onServiceStateUpdate: " + state.toString());
    }

    @Override
    public void onServiceConfigurationChange(IServiceConfiguration configuration) {
        Log.d(TAG, "onServiceConfigurationChange: " + configuration.toString());
    }

    long getAndUpdateTuneRequestFencingToken(long lastToken) {
        //sets only if the value is unchanged
        if (mTuneRequestFencingToken.compareAndSet(lastToken, lastToken + 1)) {
            //return without getting mTuneRequestFencingToken because it might have changed
            return lastToken + 1;
        }
        //if returned false, return -1 to discard
        return -1;
    }

    @Override
    public void onUpdate(ServiceEvent event) {
        Log.d(TAG, "onUpdate: " + event.getName());

        if (0 == ChannelListPDTChangeEvent.compare(event)) {
            Log.d(TAG,"ChannelCutChange Event");
        } else if (0 == TuneRequestEvent.compare(event)) {
            Log.d(TAG,"TuneRequestEvent");
            final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
            if(audioPlayerService == null) {
                return;
            }
            PlayableItemInfo itemInfo = new PlayableItemInfo();
            if (audioPlayerService.getTuneRequest(itemInfo).isSuccessful()) {
                if (itemInfo.getPlayableItemType() == PlayableItemInfo.PlayableItemType.Episode) {
                    Episode episode = new Episode();
                    if (itemInfo.getEpisode(episode) == Status.OK) {
                        Log.d(TAG,"Tune requested for " + episode.shortDescription());
                    }
                }
            }

            SatIpIndicatorType indicator = new SatIpIndicatorType();
            if (audioPlayerService.audioMode(indicator).isSuccessful()) {
                if (indicator.get() == SatIpIndicator.SAT) {
                    Log.d(TAG,"Sat Indicator");
                } else if (indicator.get() == SatIpIndicator.IP) {
                    Log.d(TAG,"IP Indicator");
                } else {
                    Log.d(TAG,"Unknown Indicator");
                }
            }
            Log.d(TAG,"Tune request event received");
        } else if (0 == TuneRequestStartedEvent.compare(event)) {
            TuneRequestStartedEvent tuneRequestStartedEvent = TuneRequestStartedEvent.typeCast(event);
            long fencingToken = mNowPlayingUpdateFencingToken.addAndGet(1);
            handleEvent(tuneRequestStartedEvent, fencingToken);
        } else if (0 == SatIpIndicatorChange.compare(event)) {
            SatIpIndicatorChange satIpIndicatorChange = SatIpIndicatorChange.typeCast(event);
            SatIpIndicatorType satIp = satIpIndicatorChange.getData();
            AnalyticsUtil.onSatIpIndicatorChange(mMainViewCallback.useChallengeValidation(), mServiceManager, ClientInfo.INSTANCE, satIp);
            Log.d(TAG,"Audio Mode Change Received");
        } else if (0 == PlayStateChangeEvent.compare(event)) {
            Log.d(TAG,"PlayState Change received");
            PlayStateChangeEvent playStateChangeEvent = PlayStateChangeEvent.typeCast(event);
            MediaController.PlayState playState = playStateChangeEvent.getData();

            Log.d(TAG,"PlayState: " + playState.toString());
        } else if (0 == NowPlayingUpdate.compare(event)) {
            long fencingToken = mNowPlayingUpdateFencingToken.addAndGet(1);
            updateNowPlaying(fencingToken);
        } else if (0 == SignalStateChangeEvent.compare(event)) {
            SignalStateChangeEvent signalStateChangeEvent = SignalStateChangeEvent.typeCast(event);
            handleEvent(signalStateChangeEvent);
        } else if (0 == AntennaStateChangeEvent.compare(event)) {
            AntennaStateChangeEvent antennaStateChangeEvent = AntennaStateChangeEvent.typeCast(event);
            handleEvent(antennaStateChangeEvent);
        } else if (0 == AudioAvailabilityStateEvent.compare(event)) {
            AudioAvailabilityStateEvent audioAvailabilityStateEvent = AudioAvailabilityStateEvent.typeCast(event);
            handleEvent(audioAvailabilityStateEvent);
            Log.d(TAG, "Audio Availability state received");
        }
        else if (0 == ArtistSongAlertEvent.compare(event)){
            ArtistSongAlertEvent artistSongAlertEvent = ArtistSongAlertEvent.typeCast(event);
            handleEvent(artistSongAlertEvent);
        }
        else if (0 == StartOverAvailabilityChange.compare(event)) {
            StartOverAvailabilityChange startOverAvailabilityChange = StartOverAvailabilityChange.typeCast(event);
            handleEvent(startOverAvailabilityChange);
        }
        else if (0 == SoundStateChangeEvent.compare(event)) {
            SoundStateChangeEvent soundStateChangeEvent = SoundStateChangeEvent.typeCast(event);
            handleEvent(soundStateChangeEvent);
        } else if (0 == AudioLossThresholdChange.compare(event)) {
            AudioLossThresholdChange audioLossThresholdChange = AudioLossThresholdChange.typeCast(event);
            handleEvent(audioLossThresholdChange);
        }
        else {
            Log.d(TAG,"Audio Player Event(Not Handled " + event.getName() + ": " + event.getDescription());
        }
    }

    private static void handleChannelInformation(final long fencingToken, LiveChannel liveChannel, final MainViewCallback cb) {
        Log.i(TAG, "handleChannelInformation");
        if (liveChannel.isNull()) {
            return;
        }

        if (!liveChannel.isNull()) {
            cb.updateChannelNumber(liveChannel.channelNumber());
        }

        boolean retrievedChannelLogo = true;
        ImageSet imageSet = new ImageSet();
        if (liveChannel.getImageSet(imageSet) != Status.OK) {
            cb.updateChannelLogo(fencingToken, false, null);
            retrievedChannelLogo = false;
        }

        boolean retrievedBackground = true;
        Category category = new Category();
        if (liveChannel.getPrimaryCategory(category) != Status.OK) {
            cb.updateBackgroundImage(fencingToken, false, null);
            retrievedBackground = false;
        }

        //get channel logo
        if (retrievedChannelLogo) {
            VectorUnsignedChar channelLogo = new VectorUnsignedChar() {
                @Override
                public void onResult() {
                    this.swigTakeOwnership();
                    super.onResult();
                    Log.d(TAG, "channelLogo: onResult with status: " + this.status());
                    if (this.status() != AsyncStatus.OK) {
                        return;
                    }

                    Bitmap imageBitmap = convertToBitmap(this);
                    cb.updateChannelLogo(fencingToken, true, imageBitmap);
                }
            };

            ImageSelector selector = new ImageSelector(ImageSelector.Image.ChannelColorChannelLogoOnDark,
                    COLOR_CHANNEL_LOGO_WIDTH, COLOR_CHANNEL_LOGO_HEIGHT);

            channelLogo.swigReleaseOwnership();
            imageSet.getImageDataForSelectorAsync(selector, channelLogo);
        }

        // Get category background.
        // Channel backgrounds have been descoped from 360L due to the need for better resource
        // consumption results.
        if (retrievedBackground) {
            ImageSet categoryImageSet = new ImageSet();
            if (category.getImageSet(categoryImageSet) != Status.OK) {
                cb.updateBackgroundImage(fencingToken, false, null);
                //couldn't get category background image, so end method
                return;
            }
            VectorUnsignedChar categoryBackground = new VectorUnsignedChar() {
                @Override
                public void onResult() {
                    this.swigTakeOwnership();
                    super.onResult();
                    Log.d(TAG, "categoryBackground: onResult with status: " + this.status());
                    if (this.status() != AsyncStatus.OK) {
                        cb.updateBackgroundImage(fencingToken, false, null);
                        return;
                    }

                    Bitmap categoryBackgroundBitmap = convertToBitmap(this);
                    cb.updateBackgroundImage(fencingToken, true, categoryBackgroundBitmap);
                }
            };

            ImageSelector selector = new ImageSelector(ImageSelector.Image.CategoryBackground,
                    CATEGORY_BACKGROUND_LANDSCAPE_WIDTH, CATEGORY_BACKGROUND_LANDSCAPE_HEIGHT);

            categoryBackground.swigReleaseOwnership();
            categoryImageSet.getImageDataForSelectorAsync(selector, categoryBackground);
        }
    }

    private void handleNowPlayingMetadata(long fencingToken,
                                          NowPlayingLiveChannelInformation info,
                                          StringBuilder builder) {
        Show show = new Show();
        builder.append("Show name: ")
                .append(info.getShow(show) == Status.OK && !show.isNull()
                        ? show.mediumTitle() : "[none]")
                .append('\n');
        Cut cut = new Cut();
        builder.append("Song name: ");
        if (info.getCut(cut) != Status.OK) {
            builder.append("[could not get cut]\n");
        } else {
            builder.append(cut.title()).append('\n');
            handleAlbumInfo(fencingToken, cut, builder, mMainViewCallback);
        }
    }

    private static void handleAlbumArt(final long fencingToken, Album album, final MainViewCallback cb) {
        ImageSet imageSet = new ImageSet();
        if (album.getImageSet(imageSet) != Status.OK) {
            Log.i(TAG, "Could not get image set for album");
            cb.updateAlbumArt(fencingToken, false, null);
            return;
        }
        ImageSelector selector = new ImageSelector(ImageSelector.Image.AlbumImage, ImageSelector.Size.Medium);
        VectorUnsignedChar imageData = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();

                if (this.status() != AsyncStatus.OK) {
                    Log.i(TAG, "Error retrieving image data for album");
                    cb.updateAlbumArt(fencingToken, false, null);
                    cb.appendInfo("getImageDataForSelectorAsync did not return AsyncStatus OK for getting album art, status=" + this.status().toString());
                    return;
                }

                Log.i(TAG, "Successfully retrieved album art.");
                Bitmap imageBitmap = convertToBitmap(this);
                cb.updateAlbumArt(fencingToken, true, imageBitmap);
            }
        };

        imageData.swigReleaseOwnership();
        imageSet.getImageDataForSelectorAsync(selector, imageData);
    }

    private static void handleAlbumInfo(long fencingToken, Cut cut, StringBuilder builder, MainViewCallback cb) {
        builder.append("Album name: ");
        Album album = new Album();
        if (cut.getAlbum(album) != Status.OK) {
            builder.append("[unavailable]\n");
            cb.updateAlbumArt(fencingToken, false, null);
        } else {
            builder.append(album.title()).append('\n');

            VectorArtist artists = new VectorArtist();
            boolean appendedArtist = false;
            builder.append("Artist name: ");
            if (cut.getArtists(artists) == Status.OK) {
                if (!artists.empty()) {
                    builder.append(artists.front().name())
                            .append('\n');
                    appendedArtist = true;
                }
            }
            if (!appendedArtist) {
                builder.append("[none]\n");
            }

            handleAlbumArt(fencingToken, album, cb);
        }
    }

    private static void handleNowPlayingArtistRadioMetadata(final long fencingToken, ArtistRadioChannel channel, ArtistRadioTrack track, final MainViewCallback cb) {
        Log.i(TAG, "handleChannelInformation");
        if (channel.isNull() || track.isNull()) {
            return;
        }

        boolean retrievedChannelLogo = true;
        ImageSet imageSet = new ImageSet();
        if (channel.getImageSet(imageSet) != Status.OK) {
            cb.updateChannelLogo(fencingToken, false, null);
            retrievedChannelLogo = false;
        }

        //get artist channel logo
        if (retrievedChannelLogo) {
            VectorUnsignedChar channelLogo = new VectorUnsignedChar() {
                @Override
                public void onResult() {
                    this.swigTakeOwnership();
                    super.onResult();
                    Log.d(TAG, "channelLogo: onResult with status: " + this.status());
                    if (this.status() != AsyncStatus.OK) {
                        return;
                    }

                    Bitmap imageBitmap = convertToBitmap(this);
                    cb.updateChannelLogo(fencingToken, true, imageBitmap);
                }
            };

            ImageSelector selector = new ImageSelector(ImageSelector.Image.ArtistChannelImage,
                    COLOR_CHANNEL_LOGO_WIDTH, COLOR_CHANNEL_LOGO_HEIGHT);

            channelLogo.swigReleaseOwnership();
            imageSet.getImageDataForSelectorAsync(selector, channelLogo);
        }

        Album album = new Album();
        if (track.getAlbum(album) != Status.OK) {
            cb.updateAlbumArt(fencingToken, false, null);
            return;
        }
        handleAlbumArt(fencingToken, album, cb);

    }

    private void handleNowPlayingEpisodeMetadata(final long fencingToken,
                                                 NowPlayingEpisodeInformation info,
                                                 LiveChannel liveChannel,
                                                 StringBuilder builder) {
        Cut cut = new Cut();
        if (info.getCut(cut) != Status.OK) {
            builder.append("Error getting Cut information\n");
        } else {
            handleAlbumInfo(fencingToken, cut, builder, mMainViewCallback);
        }
        builder.append("Is downloaded AOD: ").append(info.isDownloadedContent()).append('\n');
        Show show = new Show();
        if (info.getShow(show) != Status.OK) {
            builder.append("(Episode has no Show info.)\n");
            return;
        }
        Episode episode = new Episode();
        if (info.getEpisode(episode) != Status.OK) {
            builder.append("(Episode has no Episode object.)\n");
            return;
        }
        ImageSet imageSet = new ImageSet();
        if (show.getImageSet(imageSet) != Status.OK) {
            ImageSelector selector = new ImageSelector(
                    ImageSelector.Image.ShowLogoOnDark,
                    ImageSelector.Size.Thumbnail);
            String logoUrl = imageSet.urlForSelector(selector);
            String logoLocalUrl = imageSet.localUrlForSelector(selector);
            if (logoUrl == null || logoUrl.isEmpty()) {
                builder.append("LiveChannel Show logo url: [none]\n");
            } else {
                builder.append("LiveChannel Show logo url: ").append(logoUrl).append('\n');
            }

            if (logoLocalUrl == null || logoLocalUrl.isEmpty()) {
                builder.append("LiveChannel Show logo local url: [none]\n");
            } else {
                builder.append("LiveChannel Show logo url: ").append(logoLocalUrl).append('\n');
            }
        } else {

            //get logo from show
            {
                VectorUnsignedChar showLogo = new VectorUnsignedChar() {
                    @Override
                    public void onResult() {
                        this.swigTakeOwnership();
                        super.onResult();
                        if (this.status() != AsyncStatus.OK) {
                            return;
                        }

                        Bitmap imageBitmap = convertToBitmap(this);
                        mMainViewCallback.updateChannelLogo(fencingToken, true, imageBitmap);
                    }
                };

                ImageSelector selector = new ImageSelector(ImageSelector.Image.ShowLogoOnDark,
                        COLOR_CHANNEL_LOGO_WIDTH, COLOR_CHANNEL_LOGO_HEIGHT);
                String logoUrl = imageSet.urlForSelector(selector);
                if (logoUrl == null || logoUrl.isEmpty()) {
                    builder.append("LiveChannel Show logo url: [none]\n");
                } else {
                    builder.append("LiveChannel Show logo url: ").append(logoUrl).append('\n');
                }
                showLogo.swigReleaseOwnership();
                imageSet.getImageDataForSelectorAsync(selector, showLogo);

            }
        }
        builder.append("Episode title: ").append(episode.shortDescription()).append('\n');
        builder.append("Episode duration: ").append(episode.duration().get()).append(" secs").append('\n');
        builder.append("Show title: ").append(show.longTitle()).append('\n');
        builder.append("LiveChannel number: ").append(liveChannel.channelNumber()).append('\n');

        PlaybackRestrictions restrictions = new PlaybackRestrictions();
        if (info.getPlaybackRestrictions(restrictions) != Status.OK) {
            builder.append("(Error getting playback restrictions)\n");
        } else {
            builder.append("(Playback Restrictions) Content Type: ").append(restrictions.contentType())
                .append('\n');
        }

        VectorEpisodeSegment availableSegments = new VectorEpisodeSegment();
        if (info.getAvailableSegments(availableSegments) != Status.OK) {
            builder.append("(Error getting Available Segments.)\n");
        } else {
            builder.append("Number of Segments: ").append(availableSegments.size()).append('\n');

            long startTime = info.episodeStartTime().get();

            builder.append("Segments: ");
            for (int i = 0; i < availableSegments.size(); i++) {
                EpisodeSegment segment = availableSegments.at(i);
                String text;
                DateTime segmentTime = new DateTime();
                if (segment.getTime(segmentTime) != Status.OK) {
                    text = "(error)";
                } else {
                    text = String.valueOf(segmentTime.milliseconds().get() - startTime);
                }
                builder.append(text).append(':');
            }
            builder.append('\n');
        }
    }

    private void handleNowPlayingBaseInfo(NowPlayingBaseInformation info,
                                          StringBuilder builder, MainViewCallback mainViewCallback) {
        {
            AudioResourceType arType = info.audioResourceType();
            builder.append("Audio Resource Type: ")
                    .append(arType.isNull() ? "[none]" : arType.get())
                    .append('\n');
        }
        {
            ContentType ct = info.contentType();
            builder.append("Content Type: ").append(ct.isNull() ? "[none]" : ct.get()).append('\n');
        }
        builder.append("Available Backward Skips: ").append(info.availableBackwardSkips()).append('\n');
        builder.append("isBackwardSkipAllowed: ").append(info.isBackwardSkipAllowed()).append('\n');
        builder.append("Available Forward Skips: ").append(info.availableForwardSkips()).append('\n');
        builder.append("isForwardSkipAllowed: ").append(info.isForwardSkipAllowed()).append('\n');
        Log.d(TAG,"IsBackwardsSkipAllowed: " + info.isBackwardSkipAllowed() + "Available Backward skips: " + info.availableBackwardSkips());
        Log.d(TAG,"IsForwardSkipAllowed: " + info.isForwardSkipAllowed() + "Available Forward skips: " + info.availableForwardSkips());
        mMainViewCallback.updateSkipLimits(info.isBackwardSkipAllowed(), info.availableBackwardSkips(), info.isForwardSkipAllowed(), info.availableForwardSkips());
        DateTime nextAvailTime = new DateTime();
        if (info.getNextSkipAvailableTime(nextAvailTime) == Status.OK) {
            Seconds secs = nextAvailTime.seconds();
            long secsLong = secs.get();
            // TODO: Format the time properly with strftime("%I:%M %p", localtime(&secsLong)) equivalent
            builder.append("Next Skip available at time (secs): ").append(secsLong).append('\n');
        }
        PlaybackRestrictions restrictions = new PlaybackRestrictions();
        if (info.getPlaybackRestrictions(restrictions) != Status.OK) {
            builder.append("(Error getting playback restrictions)\n");
        } else {
            NavigationType navType = restrictions.navigationType();
            builder.append("Navigation Type: ")
                    .append(navType.isNull() ? "[none]" : navType.get())
                    .append('\n');
            PlayStartType psType = restrictions.playStartType();
            builder.append("Play Start Type: ")
                    .append(psType.isNull() ? "[none]" : psType.get())
                    .append('\n');
            ContentType ct = restrictions.contentType();
            builder.append("(Playback Restrictions) Content Type: ")
                    .append(ct.isNull() ? "[none]" : ct.get())
                    .append('\n');
        }
    }

    private static byte convertCharShortToByte(short dataItem) {
        return (byte) (dataItem & 0x00FF);
    }

    public static Bitmap convertToBitmap(VectorUnsignedChar imageData) {
        int imageSize = (int)imageData.size();
        Log.d(TAG, "image size = " + imageSize);
        byte[] buf = new byte[imageSize];
        for (int i = 0; i < imageSize; i++) {
            buf[i] = convertCharShortToByte(imageData.at(i));
        }
        return BitmapFactory.decodeByteArray(buf, 0, buf.length);
    }

    private void handleEvent(AntennaStateChangeEvent antennaStateChangeEvent) {
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        Log.d(TAG,"Antenna State Change Received");
        AntennaState antennaState = antennaStateChangeEvent.getData();
        if (antennaState == AntennaState.Unknown) {
            Log.e(TAG, "Antenna State Changed to Unknown");
        } else if (antennaState == AntennaState.AntennaOk) {
            Log.d(TAG,"Antenna State Changed to AntennaOK");
        } else if (antennaState == AntennaState.AntennaDisconnected) {
            Log.d(TAG,"Antenna State Changed to Disconnected");
            SatIpIndicatorType indicator = new SatIpIndicatorType();
            if (audioPlayerService.audioMode(indicator).isSuccessful()) {
                if (indicator.get() == SatIpIndicator.SAT) {
                    Log.d(TAG,"Set PDT line 1 to check Antenna; Set PDT line 2 to Contact Your dealership; Set Album art to antenna loss image");
                }
            }
        }
    }

    void handleEvent(SignalStateChangeEvent signalStateChangeEvent) {
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        SignalState eventSignalState = signalStateChangeEvent.getData();
        SatIpIndicator eventAudioMode = eventSignalState.indicator().get();

        MediaController.SignalState satState = eventSignalState.satSignalState().get();
        MediaController.SignalState ipState = eventSignalState.ipSignalState().get();
        Log.d(TAG, "Signal State Change received for indicatorType: " + eventAudioMode +
                ", SAT : " + satState + ", IP : " + ipState);

        String signalStateStatus = String.format("Signal state: SAT %1$s, IP %2$s",
                satState.toString(), ipState.toString());
        mMainViewCallback.updateSignalStatus(signalStateStatus);
    }

    void handleEvent(AudioAvailabilityStateEvent audioAvailabilityStateEvent) {
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        Log.d(TAG,"AudioAvailability State Change Received");

        AudioAvailability audioAvailability = audioAvailabilityStateEvent.getData();
        String source = audioAvailability.indicator().get() ==  SatIpIndicator.SAT ? "SAT" :
                audioAvailability.indicator().get() == SatIpIndicator.IP ? "IP" : "UNKNOWN";
        String availability = audioAvailability.availability() ? "Available" : "Unavailable";

        Log.d(TAG, "Audio availability state change received for " + source + " : " +availability);
    }

    void handleEvent(ArtistSongAlertEvent event) {
        Log.d(TAG,"ArtistSongAlertEvent Received");
        LiveChannel channel = event.getData().getLiveChannel();
        ArtistAndSongAlertType alertType = event.getData().getFavoriteAlertType();
        String msg = AlertsUtil.buildArtistAndSongAlertNotification(channel, alertType);
        mMainViewCallback.appendInfo(msg);
    }

    void handleEvent(StartOverAvailabilityChange event) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        Log.d(TAG,"StartOverAvailabilityChange Received");

        SeekItem startOverItem = new SeekItem(SeekItem.RelativeItem.StartOver);
        Bool canSeek = new Bool(false);

        if (!audioPlayerService.canSeek(startOverItem, canSeek).isSuccessful()){
            Log.e(TAG,"Error calling canSeek");
        }

        Log.d(TAG, "StartOverAvailabilityChange Received  for value: " + canSeek.get());
        mMainViewCallback.toggleRestartButton(canSeek.get());
    }

    void handleEvent(SoundStateChangeEvent event) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }

        SatIpIndicatorType satIpIndicator = event.getData();
        String source = satIpIndicator.get().toString();

        SoundStateScalar soundStateScalar = new SoundStateScalar();
        audioPlayerService.soundState(satIpIndicator, soundStateScalar);
        String soundState = soundStateScalar.get().toString();

        Log.d(TAG, "SoundStateChangeEvent received for " + source + " : " + soundState);
        mMainViewCallback.updateAudioStatus("Audio State: " + source + " - " + soundState);
    }

    void handleEvent(AudioLossThresholdChange event) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }

        // Check if the "Switch to Satellite" button should show.
        Bool canSwitchToSat = new Bool(false);
        if(!audioPlayerService.isSwitchToSATAvailable(canSwitchToSat).isSuccessful()) {
            Log.e(TAG, "AudioLossThresholdChange event: Error determining if Switch to SAT is available.");
        }

        // Check if the "Switch to Internet" button should show.
        Bool canSwitchToIp = new Bool(false);
        if(!audioPlayerService.isSwitchToIPAvailable(canSwitchToIp).isSuccessful()) {
            Log.e(TAG, "AudioLossThresholdChange event: Error determining if Switch to IP is available.");
        }

        if(canSwitchToSat.get()) {
            mMainViewCallback.showSwitchSource(false);
        } else if(canSwitchToIp.get()) {
            mMainViewCallback.showSwitchSource(true);
        } else {
            mMainViewCallback.hideSwitchSource();
        }

        Log.d(TAG, "AudioLossThresholdChange received. Switch to sat: " + canSwitchToSat.get() + " Switch to IP: " + canSwitchToIp.get());
    }

    private void handleEvent(TuneRequestStartedEvent event, long fencingToken) {
        Log.d(TAG,"TuneRequestStartedEvent");
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }

        final StringBuilder stringBuilder = new StringBuilder();

        PlayableItemInfo itemInfo = new PlayableItemInfo();
        if (audioPlayerService.getTuneRequest(itemInfo).isSuccessful()) {
            if (itemInfo.getPlayableItemType() == PlayableItemInfo.PlayableItemType.Episode) {
                Episode episode = new Episode();
                LiveChannel liveChannel = new LiveChannel();
                if (itemInfo.getEpisode(episode) == Status.OK) {
                    Log.d(TAG,"Tune request started for " + episode.shortDescription());
                    stringBuilder.append("Type: Episode\n");
                    if (episode.getChannel(liveChannel) == Status.OK) {
                        appendCommonChannelInfo(liveChannel, stringBuilder);
                    }
                    stringBuilder.append("Episode Banner: ")
                            .append(computeEpisodeBanner(mServiceManager, episode))
                            .append("\n");
                    stringBuilder.append("Short Description: ").append(episode.shortDescription()).append("\n");
                    stringBuilder.append("Aod Episode Guid: ").append(episode.aodEpisodeGuid()).append("\n");
                }
            }  else if (itemInfo.getPlayableItemType() == PlayableItemInfo.PlayableItemType.ArtistRadioChannel) {
                ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel();
                if (itemInfo.getArtistRadioChannel(artistRadioChannel) == Status.OK) {
                    stringBuilder.append(ArtistRadioUtil.getData(artistRadioChannel))
                            .append("\n");
                }
            } else if (itemInfo.getPlayableItemType() == PlayableItemInfo.PlayableItemType.LiveChannel) {
                LiveChannel liveChannel = new LiveChannel();
                if (itemInfo.getLiveChannel(liveChannel) == Status.OK) {
                    stringBuilder.append("Type: LiveChannel\n");
                    appendCommonChannelInfo(liveChannel, stringBuilder);
                    stringBuilder.append("Banner: ").append(computeChannelBanner(mServiceManager, liveChannel)).append('\n');
                }
            } else if (itemInfo.getPlayableItemType() == PlayableItemInfo.PlayableItemType.SportsChannel) {
                SportsChannel sportsChannel = new SportsChannel();
                if (itemInfo.getSportsChannel(sportsChannel) == Status.OK) {
                    stringBuilder.append("Type: SportsChannel\n");
                    stringBuilder.append("Name: ").append(sportsChannel.name()).append('\n');

                }
            }
        }

        mMainViewCallback.updateTuneInfo(
                fencingToken,
                stringBuilder.toString(),
                "",
                null);
        Log.d(TAG,"Tune request started event received");
    }

    @Nullable
    private static Boolean isStatusInactive(SATSubscriptionStatus status) {
        boolean ret;
        if (status.swigValue() == SATSubscriptionStatus.NotSubscribed.swigValue()) {
            ret = true;
        } else if (status.swigValue() == SATSubscriptionStatus.SubscribedDataServicesWithNoAudio.swigValue()) {
            ret = true;
        } else if (status.swigValue() == SATSubscriptionStatus.SuspendAlertDataServicesWithNoAudio.swigValue()) {
            ret = true;
        } else if (status.swigValue() == SATSubscriptionStatus.Suspended.swigValue()) {
            ret = true;
        } else if (status.swigValue() == SATSubscriptionStatus.Subscribed.swigValue()) {
            ret = false;
        } else if (status.swigValue() == SATSubscriptionStatus.SuspendAlert.swigValue()) {
            ret = false;
        } else if (status.swigValue() == SATSubscriptionStatus.Error.swigValue()) {
            return null;
        } else {
            Log.e(TAG, "isStatusInactive sees invalid enum value " + status.swigValue());
            return null;
        }
        return new Boolean(ret);
    }

    private static String computeChannelBanner(ServiceManager sm, LiveChannel liveChannel) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return "No LiveChannel Banner";
        }

        Banner banner = BannerUtil.getBanner(userDataService, liveChannel);
        if (banner == null) {
            return "No LiveChannel Banner, banner call unsuccessful";
        } else if (banner.isNull()) {
            return "No LiveChannel Banner";
        }
        String bannerText = banner.text().fallbackText();
        String bannerType = banner.text().resourceId();

        return bannerText + "\nBanner Type: " + bannerType;
    }

    private static String computeEpisodeBanner(ServiceManager sm, Episode episode) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return "No Episode Banner";
        }

        Banner banner = BannerUtil.getBanner(userDataService, episode);
        if (banner == null) {
            return "No Episode Banner, banner call unsuccessful";
        } else if (banner.isNull()) {
            return "No Episode Banner";
        }
        String bannerText = banner.text().fallbackText();
        String bannerType = banner.text().resourceId();

        return bannerText + "\nBanner Type: " + bannerType;
    }

    private static void appendCommonChannelInfo(LiveChannel liveChannel, StringBuilder stringBuilder) {
        stringBuilder.append("Name: ").append(liveChannel.name()).append('\n');
        stringBuilder.append("Short Name: ").append(liveChannel.shortName()).append('\n');
        stringBuilder.append("#: ").append(liveChannel.channelNumber()).append('\n');
        stringBuilder.append("Channel ID: ").append(liveChannel.channelId()).append('\n');
        stringBuilder.append("Channel SID: ").append(liveChannel.channelSid()).append('\n');
        stringBuilder.append("Category Name: ").append(liveChannel.getCategoryName()).append('\n');
    }

    private void updateNowPlaying(long fencingToken) {
        Log.i(TAG, "updateNowPlaying");
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        NowPlayingInformationType nowPlayingInformationType = new NowPlayingInformationType();
        if (!audioPlayerService.nowPlayingInformationType(nowPlayingInformationType).isSuccessful()) {
            Log.i(TAG, "nowPlayingInformationType not successful");
            return;
        }

        final StringBuilder stringBuilder = new StringBuilder();
        final StringBuilder extraBuilder = new StringBuilder();
        AtomicLong endTime = new AtomicLong(-1L);


        NowPlayingBaseInformation baseInformation = null;

        if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.LiveChannel) {
            NowPlayingLiveChannelInformation nowPlayingLiveChannelInformation = new NowPlayingLiveChannelInformation();
            if (!audioPlayerService.getNowPlayingLiveChannelInformation(nowPlayingLiveChannelInformation).isSuccessful()) {
                Log.i(TAG, "getNowPlayingLiveChannelInformation not successful");
                return;
            }
            baseInformation = nowPlayingLiveChannelInformation;

            LiveChannel liveChannel = new LiveChannel();
            if (nowPlayingLiveChannelInformation.getChannel(liveChannel) != Status.OK) {
                Log.i(TAG, "nowPlayingLiveChannelInformation.getChannel not successful");
                return;
            }
            stringBuilder.append("Type: LiveChannel\n");
            appendCommonChannelInfo(liveChannel, stringBuilder);
            stringBuilder.append("Banner: ").append(computeChannelBanner(mServiceManager, liveChannel)).append('\n');

            handleChannelInformation(fencingToken, liveChannel, mMainViewCallback);
            handleNowPlayingMetadata(fencingToken, nowPlayingLiveChannelInformation, extraBuilder);
            handleNowPlayingBaseInfo(nowPlayingLiveChannelInformation, extraBuilder, mMainViewCallback);
        }
        else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.AudioEpisode) {
            Log.i(TAG, "updateNowPlaying AudioEpisode");
            NowPlayingEpisodeInformation nowPlayingEpisodeInformation = new NowPlayingEpisodeInformation();
            if (!audioPlayerService.getNowPlayingEpisodeInformation(nowPlayingEpisodeInformation).isSuccessful()) {
                Log.i(TAG, "getNowPlayingEpisodeInformation not successful");
                return;
            }
            baseInformation = nowPlayingEpisodeInformation;

            Episode episode = new Episode();
            nowPlayingEpisodeInformation.getEpisode(episode);
            LiveChannel liveChannel = new LiveChannel();
            if (nowPlayingEpisodeInformation.getChannel(liveChannel) != Status.OK) {
                Log.i(TAG, "nowPlayingEpisodeInformation.getChannel not successful");
                return;
            }
            stringBuilder.append("Type: Episode\n");
            appendCommonChannelInfo(liveChannel, stringBuilder);
            stringBuilder.append("Episode Banner: ")
                    .append(computeEpisodeBanner(mServiceManager, episode))
                    .append("\n");
            stringBuilder.append("Short Description: ").append(episode.shortDescription()).append("\n");
            stringBuilder.append("Aod Episode Guid: ").append(episode.aodEpisodeGuid()).append("\n");
            handleNowPlayingEpisodeMetadata(fencingToken, nowPlayingEpisodeInformation, liveChannel, extraBuilder);
            endTime.set(nowPlayingEpisodeInformation.episodeStartTime().get() + nowPlayingEpisodeInformation.episodeDuration().get());
            handleNowPlayingBaseInfo(nowPlayingEpisodeInformation, extraBuilder, mMainViewCallback);
        } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.SportsChannel) {
            NowPlayingSportsChannelInformation info = new NowPlayingSportsChannelInformation();
            if (!audioPlayerService.getNowPlayingSportsChannelInformation(info).isSuccessful()) {
                Log.i(TAG, "getNowPlayingSportsChannelInformation not successful");
                return;
            }
            baseInformation = info;

            LiveChannel liveChannel = new LiveChannel();
            if (info.getChannel(liveChannel) == Status.OK) {
                Log.i(TAG, "nowPlayingSportsChannelInformation.getChannel successful");
                appendCommonChannelInfo(liveChannel, stringBuilder);
                stringBuilder.append("Banner: ").append(computeChannelBanner(mServiceManager, liveChannel)).append('\n');
                handleChannelInformation(fencingToken, liveChannel, mMainViewCallback);
            } else {
                Log.e(TAG, "nowPlayingSportsChannelInformation.getChannel not successful");
            }

            SportsEvent sportsEvent = new SportsEvent();
            if (info.getSportsEvent(sportsEvent) != Status.OK) {
                Log.i(TAG, "getSportsEvent failed");
            } else if (sportsEvent.isNull()) {
                stringBuilder.append("(SportsEvent is null.)\n");
            } else {
                // TODO: We could display sportsEvent information in the demo app.
            }

            stringBuilder.append("Type: SportsChannel\n");

            handleNowPlayingMetadata(fencingToken, info, extraBuilder);
            handleNowPlayingBaseInfo(info, extraBuilder, mMainViewCallback);
        } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.ArtistRadioChannel) {
            Log.i(TAG, "updateNowPlaying ArtistRadioChannel");
            NowPlayingArtistRadioInformation nowPlayingArtistRadioInformation = new NowPlayingArtistRadioInformation();
            if (!audioPlayerService.getNowPlayingArtistRadioInformation(nowPlayingArtistRadioInformation).isSuccessful()) {
                Log.i(TAG, "getNowPlayingArtistRadioInformation not successful");
                return;
            }
            baseInformation = nowPlayingArtistRadioInformation;

            ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel();
            nowPlayingArtistRadioInformation.getArtistRadioChannel(artistRadioChannel);
            stringBuilder.append(ArtistRadioUtil.getData(artistRadioChannel))
                    .append("\n");

            ArtistRadioTrack artistRadioTrack = new ArtistRadioTrack();
            nowPlayingArtistRadioInformation.getArtistRadioTrack(artistRadioTrack);
            stringBuilder.append(ArtistRadioUtil.getData(artistRadioTrack))
                    .append("\n");
            handleNowPlayingArtistRadioMetadata(fencingToken, artistRadioChannel, artistRadioTrack, mMainViewCallback);
            handleNowPlayingBaseInfo(nowPlayingArtistRadioInformation, extraBuilder, mMainViewCallback);
        } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.MixChannel) {
            NowPlayingMixChannelInformation nowPlayingMixChannelInformation = new NowPlayingMixChannelInformation();
            if (!audioPlayerService.getNowPlayingMixChannelInformation(nowPlayingMixChannelInformation).isSuccessful()) {
                Log.i(TAG, "getNowPlayingMixChannelInformation not successful");
                return;
            }
            baseInformation = nowPlayingMixChannelInformation;

            LiveChannel liveChannel = new LiveChannel();
            if (nowPlayingMixChannelInformation.getChannel(liveChannel) != Status.OK) {
                Log.i(TAG, "NowPlayingMixChannelInformation.getChannel not successful");
                return;
            }
            stringBuilder.append("Type: XtraChannel\n");
            appendCommonChannelInfo(liveChannel, stringBuilder);
            stringBuilder.append("Banner: ").append(computeChannelBanner(mServiceManager, liveChannel)).append('\n');

            handleChannelInformation(fencingToken, liveChannel, mMainViewCallback);
            handleNowPlayingBaseInfo(nowPlayingMixChannelInformation, extraBuilder, mMainViewCallback);
        }

        PlayStateType playStateType = new PlayStateType();
        audioPlayerService.playState(playStateType);
        stringBuilder.append("PlayState: ").append(playStateType.get().toString()).append("\n");

        String audioModeText;
        SatIpIndicatorType audioMode = new SatIpIndicatorType();
        if (!audioPlayerService.audioMode(audioMode).isSuccessful()) {
            audioModeText = "[unknown]";
        } else {
            audioModeText = audioMode.isNull() ? "[null]" : audioMode.get().toString();
        }
        stringBuilder.append("Indicator: ").append(audioModeText).append('\n');

        if(baseInformation != null) {
            AsyncBool isPlaceholderShow = new AsyncBool() {
                @Override
                public void onResult() {
                    swigTakeOwnership();
                    extraBuilder.append("isPlaceholderShow: ").append(Boolean.toString(get())).append("\n");

                    mMainViewCallback.updateTuneInfo(
                            fencingToken,
                            stringBuilder.toString(),
                            extraBuilder.toString(),
                            endTime.get() == -1L ? null : endTime.get());
                }
            };
            isPlaceholderShow.swigReleaseOwnership();
            baseInformation.isPlaceholderShowAsync(isPlaceholderShow);
        }
    }

    void registerListener() {
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            throw new IllegalStateException("Could not register listener to null service");
        }
        mWeakPtr = new IServiceListenerWeakPtr(this);
        if (!audioPlayerService.addServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in registerListener");
        }
    }

    void unregisterListener() {
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            throw new IllegalStateException("Could not unregister listener to null service");
        }
        mWeakPtr = new IServiceListenerWeakPtr(this);
        if (!audioPlayerService.removeServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in unregisterListener");
        }
    }
}
