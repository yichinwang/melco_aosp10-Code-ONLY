package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.AccountSettingsButtonsOnProfilePageTag;
import com.siriusxm.emma.generated.AddSwitchCreateListenerOnProfilePageTag;
import com.siriusxm.emma.generated.AnalyticsTag;
import com.siriusxm.emma.generated.AnalyticsTagV2;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.AuthenticationRequestTag;
import com.siriusxm.emma.generated.BackButtonTag;
import com.siriusxm.emma.generated.CategoryListButtonsWithinCategoryScreensTag;
import com.siriusxm.emma.generated.ChannelTilesOnLinearTunerAndDirectTuneScreensTag;
import com.siriusxm.emma.generated.ChannelsListContentTileTag;
import com.siriusxm.emma.generated.ChannelsTabSelectionButtonTag;
import com.siriusxm.emma.generated.ChooseAvatarOnChooseAvatarPageTag;
import com.siriusxm.emma.generated.ContactSiriusXMButtonsOnProfilePageTag;
import com.siriusxm.emma.generated.ContentTilesOnEpisodeListingScreenTag;
import com.siriusxm.emma.generated.DirectTuneGoButtonTag;
import com.siriusxm.emma.generated.IAnalyticsService;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IClientInformation;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ListenerOptionsButtonsOnProfilePageTag;
import com.siriusxm.emma.generated.NextButtonOnAddListenerPageProfilePageTag;
import com.siriusxm.emma.generated.NextChannelIndicatorButtonTag;
import com.siriusxm.emma.generated.NowPlayingScreenOpeningTag;
import com.siriusxm.emma.generated.OnDemandListShowEpisodesTileTag;
import com.siriusxm.emma.generated.OnDemandTabSelectionButtonTag;
import com.siriusxm.emma.generated.PageCloseButtonTag;
import com.siriusxm.emma.generated.PreviousChannelIndicatorButtonTag;
import com.siriusxm.emma.generated.SatIpIndicator;
import com.siriusxm.emma.generated.SatIpIndicatorType;
import com.siriusxm.emma.generated.ScreenOtherThanNowPlayingOpeningTag;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.SuperCategoryMenuButtonsTag;
import com.siriusxm.emma.generated.SystemSettingsButtonsOnProfilePageTag;
import com.siriusxm.emma.generated.TuneButtonTag;
import com.siriusxm.emma.generated.UserProfile;
import com.siriusxm.emma.platform.clientinfo.ClientInfo;
import com.siriusxm.emmademo.analytics.emma.AnalyticsV3;


import java.lang.ref.WeakReference;
import java.util.ArrayList;

public class AnalyticsUtil {
    private static final String TAG = AnalyticsUtil.class.getSimpleName();

    // Demo app automatically sends this one (unlike sendTags)
    public static void onUserAccountChallengeEvent(boolean challengeValidationRequired, ServiceManager serviceManager, ClientInfo clientInfo) {

        // Send all analytics tags that need to be sent on this event.
        // Currently we only have one: AuthenticationRequestCallTag.

        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        SatIpIndicatorType indicator = new SatIpIndicatorType();
        if (audioPlayerService.audioMode(indicator).isSuccessful()) {
            if (indicator.get() == SatIpIndicator.SAT) {
                sendAuthenticationRequestTag(challengeValidationRequired, serviceManager, clientInfo, "SAT");
            } else {
                sendAuthenticationRequestTag(challengeValidationRequired, serviceManager, clientInfo, "IP");
            }
        } else {
            // This is "IP" because I copied the behavior from the demo_app.  I don't know whether this makes sense.
            sendAuthenticationRequestTag(challengeValidationRequired, serviceManager, clientInfo, "IP");
        }
    }

    // Demo app automatically sends this one (unlike sendTags)
    public static void onSatIpIndicatorChange(boolean challengeValidationRequired, ServiceManager serviceManager, ClientInfo clientInfo, SatIpIndicatorType type) {
        // Send all analytics tags that need to be sent on this event.
        // Currently we only have one: AuthenticationRequestCallTag.

        String contentSource;
        if (type.get() == SatIpIndicator.SAT) {
            contentSource = "SAT";
        } else {
            contentSource = "IP";
        }
        sendAuthenticationRequestTag(challengeValidationRequired, serviceManager, clientInfo, contentSource);
    }

    private static void sendAuthenticationRequestTag(
            final boolean challengeValidationRequired,
            final ServiceManager serviceManager,
            final ClientInfo clientInfo,
            final String contentSource) {
        final IUserDataService userDataService = ServiceUtil.getUserDataService();

        if(userDataService == null) {
            return;
        }

        // TODO: Should we be using the ProfilesUtil (and reassigning temp gup id?)
        UserProfile activeProfile = new UserProfile() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() != AsyncStatus.OK) {
                    Log.e(TAG, "Could not get active profile");
                    return;
                }

                sendAuthenticationRequestTag2(challengeValidationRequired, serviceManager, userDataService, clientInfo, this.gupId(), contentSource);
            }
        };
        activeProfile.swigReleaseOwnership();
        userDataService.getUserProfileActiveAsync(activeProfile);
    }

    private static void sendAuthenticationRequestTag2(
            boolean challengeValidationRequired,
            ServiceManager serviceManager,
            IUserDataService userDataService,
            ClientInfo clientInfo,
            String gupId,
            String contentSource) {
        Log.d(TAG, "sendAuthenticationRequestTag2 start");
        String deviceId;

        if (!challengeValidationRequired) {
            deviceId = clientInfo.deviceId();
        } else {
            StringType id = new StringType();
            if (!userDataService.SAT_getDeviceId(id).isSuccessful()) {
                deviceId = new String();
            } else {
                deviceId = id.get();
            }
        }

        String appCountry = clientInfo.appRegion();
        String application = "360L";
        String platform = IClientInformation.Platform.swigToEnum(clientInfo.platform()).toString();
        // We can't determine the userStatus in client code, so leave it empty.
        String userStatus = "";
        String uiVersion = "0.1";
        String orientation = new String("Landscape");
        String language;
        if (clientInfo.language() == 2) {
            language = "French";
        } else {
            language = "English";
        }

            AuthenticationRequestTag tag = new AuthenticationRequestTag(
                new StringType(deviceId),
                new StringType(contentSource),
                new StringType(appCountry),
                new StringType(application),
                new StringType(platform),
                new StringType(userStatus),
                new StringType(uiVersion),
                new StringType(orientation),
                new StringType(language)
        );
        Log.d(TAG, "sendAuthenticationRequestTag2 done creating AuthenticationRequestTag");

        IAnalyticsService as = ServiceUtil.getAnalyticsService();
        if(as == null) {
            return;
        }

        Log.d(TAG, "sendAuthenticationRequestTag2 getAnalyticsService");
        ArrayList<String> errors = new ArrayList<String>();
        sendTag(as, tag, errors);
        for (String error : errors) {
            Log.e(TAG, error);
        }
    }

    static String join(String sep, Iterable<String> items) {
        StringBuilder builder = new StringBuilder();
        boolean first = true;
        for (String item : items) {
            if (!first) {
                builder.append(sep);
            }
            first = false;
            builder.append(item);
        }
        return builder.toString();
    }

    // The following are additional tags available to be sent and the developer needs to figure out
    // the right place to send them from.
    public static void sendAllTags(MainViewCallback cb, ServiceManager serviceManager) {
        IAnalyticsService as = ServiceUtil.getAnalyticsService();
        if(as == null) {
            return;
        }

        ArrayList<String> errors = new ArrayList<String>();
        sendNowPlayingScreenOpeningTag(as, errors);
        sendScreenOtherThanNowPlayingOpeningTag(as, errors);
        sendSuperCategoryMenuButtonsTag(as, errors);
        sendCategoryListButtonsWithinCategoryScreensTag(as, errors);
        sendPreviousChannelIndicatorButtonTag(as, errors);
        sendNextChannelIndicatorButtonTag(as, errors);
        sendBackButtonTag(as, errors);
        sendOnDemandTabSelectionButtonTag(as, errors);
        sendChannelsTabSelectionButtonTag(as, errors);
        sendChannelsListContentTileTag(as, errors);
        sendOnDemandListShowEpisodesTileTag(as, errors);
        sendPageCloseButtonTag(as, errors);
        sendTuneButtonTag(as, errors);
        sendContentTilesOnEpisodeListingScreenTag(as, errors);
        sendChannelTilesOnLinearTunerAndDirectTuneScreensTag(as, errors);
        sendDirectTuneGoButtonTag(as, errors);
        sendAddSwitchCreateListenerOnProfilePageTag(as, errors);
        sendListenerOptionsButtonsOnProfilePageTag(as, errors);
        sendAccountSettingsButtonsOnProfilePageTag(as, errors);
        sendSystemSettingsButtonsOnProfilePageTag(as, errors);
        sendContactSiriusXMButtonsOnProfilePageTag(as, errors);
        sendNextButtonOnAddListenerPageProfilePageTag(as, errors);
        sendChooseAvatarOnChooseAvatarPageTag(as, errors);

		// V3 analytics
        AnalyticsV3 analyticsV3 = new AnalyticsV3();
        analyticsV3.sendAll(as, errors);

        if (!errors.isEmpty()) {
            cb.displayError(TAG, "sendAllTags errors:\n  " + join("\n  ", errors));
        } else {
            cb.displaySuccess("Sent all tags");
        }
    }

    private static void sendTag(IAnalyticsService as, AnalyticsTagV2 tag, ArrayList<String> errors) {
        if (!as.reportTag(tag).isSuccessful()) {
            errors.add(tag.getClass().getSimpleName());
        }
    }

    private static void sendNowPlayingScreenOpeningTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new NowPlayingScreenOpeningTag(
                AnalyticsTagV2.Action.Open, 
                new StringType(""), 
                AnalyticsTagV2.ContentType.LiveAudio);
        sendTag(as, tag, errors);
    }

    private static void sendScreenOtherThanNowPlayingOpeningTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new ScreenOtherThanNowPlayingOpeningTag(
                AnalyticsTagV2.Screen.Rock,
                AnalyticsTagV2.Action.Open);
        sendTag(as, tag, errors);
    }
    private static void sendSuperCategoryMenuButtonsTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new SuperCategoryMenuButtonsTag(
                AnalyticsTagV2.Screen.Rock, new StringType(""), new StringType(""), new StringType(""),
                AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendCategoryListButtonsWithinCategoryScreensTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new CategoryListButtonsWithinCategoryScreensTag(
                AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), new StringType(""),
                AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendPreviousChannelIndicatorButtonTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new PreviousChannelIndicatorButtonTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress, AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendNextChannelIndicatorButtonTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new NextChannelIndicatorButtonTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress, AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendBackButtonTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new BackButtonTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress, AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendOnDemandTabSelectionButtonTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new OnDemandTabSelectionButtonTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress, AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendChannelsTabSelectionButtonTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new ChannelsTabSelectionButtonTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress, AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendChannelsListContentTileTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new ChannelsListContentTileTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), new StringType(""), AnalyticsTagV2.BannerInd.New, AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendOnDemandListShowEpisodesTileTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new OnDemandListShowEpisodesTileTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), new StringType(""), AnalyticsTagV2.BannerInd.New, AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendPageCloseButtonTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new PageCloseButtonTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress, AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendTuneButtonTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new TuneButtonTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress, AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendContentTilesOnEpisodeListingScreenTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new ContentTilesOnEpisodeListingScreenTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), new StringType(""), AnalyticsTagV2.BannerInd.New, AnalyticsTagV2.ConsumedInd.FullyGreenCircle,
                AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendChannelTilesOnLinearTunerAndDirectTuneScreensTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new ChannelTilesOnLinearTunerAndDirectTuneScreensTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), new StringType(""), AnalyticsTagV2.BannerInd.New,
                AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendDirectTuneGoButtonTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new DirectTuneGoButtonTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendAddSwitchCreateListenerOnProfilePageTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new AddSwitchCreateListenerOnProfilePageTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendListenerOptionsButtonsOnProfilePageTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new ListenerOptionsButtonsOnProfilePageTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendAccountSettingsButtonsOnProfilePageTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new AccountSettingsButtonsOnProfilePageTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendSystemSettingsButtonsOnProfilePageTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new SystemSettingsButtonsOnProfilePageTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendContactSiriusXMButtonsOnProfilePageTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new ContactSiriusXMButtonsOnProfilePageTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendNextButtonOnAddListenerPageProfilePageTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new NextButtonOnAddListenerPageProfilePageTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }
    private static void sendChooseAvatarOnChooseAvatarPageTag(IAnalyticsService as, ArrayList<String> errors) {
        AnalyticsTagV2 tag = new ChooseAvatarOnChooseAvatarPageTag(AnalyticsTagV2.Screen.Rock,
                new StringType(""), new StringType(""), AnalyticsTagV2.Action.LongPress,
                AnalyticsTagV2.InputType.Touch);
        sendTag(as, tag, errors);
    }

}
