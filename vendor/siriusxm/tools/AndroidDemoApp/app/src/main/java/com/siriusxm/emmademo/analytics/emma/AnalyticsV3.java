//
// AnalyticsV3.java
// CCL
//
//  Created by Andrey Deltsov using generation tool on 02/27/20.
//  Do not modify the contents of this file. Your modifications will be overwritten.
//
//  Copyright © 2020 SiriusXM. All rights reserved.
//

package com.siriusxm.emmademo.analytics.emma;
import com.siriusxm.emma.generated.*;
import java.util.ArrayList;

public class AnalyticsV3 {
    private static void sendTag(IAnalyticsService as, AnalyticsTag tag, ArrayList<String> errors) {
        if (!as.reportTag(tag).isSuccessful()) {
            errors.add(tag.getClass().getSimpleName());
        }
    }

    public static void sendAll(IAnalyticsService as, ArrayList<String> errors) {

        // send V3 tags
        sendAddCurrFavTag(as, errors);
        sendArtRdioTileTag(as, errors);
        sendAuthCallTag(as, errors);
        sendBrdBckTag(as, errors);
        sendCatChanTag(as, errors);
        sendCatOnDemandTag(as, errors);
        sendCategoryListTag(as, errors);
        sendCloseTag(as, errors);
        sendCnbCatTag(as, errors);
        sendCnbForYouTag(as, errors);
        sendCnbSearchTag(as, errors);
        sendCnbSettingsTag(as, errors);
        sendContentTileTag(as, errors);
        sendDtButtonTag(as, errors);
        sendDtChanTileTag(as, errors);
        sendDtKeypadTag(as, errors);
        sendFavTileTag(as, errors);
        sendLPAddRemFavTag(as, errors);
        sendLstnHstryTag(as, errors);
        sendMngAcctEdtTag(as, errors);
        sendMngAcctLgnTag(as, errors);
        sendMngAcctSaveTag(as, errors);
        sendMsgErrorTag(as, errors);
        sendMsgMarketTag(as, errors);
        sendMsgPerfTag(as, errors);
        sendNowPlayingTag(as, errors);
        sendNpAddRemFavTag(as, errors);
        sendNpAddRemRemindTag(as, errors);
        sendNpArtsRdioRtngTag(as, errors);
        sendNpBackSkipTag(as, errors);
        sendNpDirTnTag(as, errors);
        sendNpFwdSkipTag(as, errors);
        sendNpNxtChanTag(as, errors);
        sendNpPlayPauseTag(as, errors);
        sendNpPrevChanTag(as, errors);
        sendNpRelatedTag(as, errors);
        sendNpSportsPxPTag(as, errors);
        sendOvlyButtonTag(as, errors);
        sendOvlyCloseTag(as, errors);
        sendPresetPresentTileTag(as, errors);
        sendRltdCntBttnTag(as, errors);
        sendRltdODBttnTag(as, errors);
        sendSearchGetStartedTag(as, errors);
        sendSearchInputTag(as, errors);
        sendSearchInputDevTag(as, errors);
        sendSearchInputNoRsltTag(as, errors);
        sendSearchInputNotRecTag(as, errors);
        sendSearchRsltPgTag(as, errors);
        sendSearchSuggestTag(as, errors);
        sendSetAddSwtchTag(as, errors);
        sendSetArtRdioTileTag(as, errors);
        sendSetContactSXMTag(as, errors);
        sendSetListenerOptionsTag(as, errors);
        sendSetMngAcctTag(as, errors);
        sendSetMngSysTag(as, errors);
        sendSetTeamFavTag(as, errors);
        sendShowEpsTileTag(as, errors);
        sendSportsPxPTileTag(as, errors);
        sendSrchLaunchTag(as, errors);
        sendSrchReturnResultsTag(as, errors);
        sendSubscribeTag(as, errors);
        sendSuperCatMenuTag(as, errors);
        sendSvcConEmlPswdPlcyTag(as, errors);
        sendSvcConFlwTag(as, errors);
        sendSvcConPckgTag(as, errors);
        sendVoiceCmdOpenTag(as, errors);
        sendVoiceCmdPlayTag(as, errors);
        sendWlcmLstNwTag(as, errors);
    }

    private static void sendAddCurrFavTag(IAnalyticsService as, ArrayList<String> errors) {
        AddCurrFavTag tag = new AddCurrFavTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendArtRdioTileTag(IAnalyticsService as, ArrayList<String> errors) {
        ArtRdioTileTag tag = new ArtRdioTileTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendAuthCallTag(IAnalyticsService as, ArrayList<String> errors) {
        AuthCallTag tag = new AuthCallTag(AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendBrdBckTag(IAnalyticsService as, ArrayList<String> errors) {
        BrdBckTag tag = new BrdBckTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setSubMenu(new StringType("subMenu"));

        sendTag(as, tag, errors);
    }

    private static void sendCatChanTag(IAnalyticsService as, ArrayList<String> errors) {
        CatChanTag tag = new CatChanTag(new Int(65535), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setSubMenu(new StringType("subMenu"));

        sendTag(as, tag, errors);
    }

    private static void sendCatOnDemandTag(IAnalyticsService as, ArrayList<String> errors) {
        CatOnDemandTag tag = new CatOnDemandTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setSubMenu(new StringType("subMenu"));

        sendTag(as, tag, errors);
    }

    private static void sendCategoryListTag(IAnalyticsService as, ArrayList<String> errors) {
        CategoryListTag tag = new CategoryListTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setSubMenu(new StringType("subMenu"));

        sendTag(as, tag, errors);
    }

    private static void sendCloseTag(IAnalyticsService as, ArrayList<String> errors) {
        CloseTag tag = new CloseTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setSubMenu(new StringType("subMenu"));

        sendTag(as, tag, errors);
    }

    private static void sendCnbCatTag(IAnalyticsService as, ArrayList<String> errors) {
        CnbCatTag tag = new CnbCatTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendCnbForYouTag(IAnalyticsService as, ArrayList<String> errors) {
        CnbForYouTag tag = new CnbForYouTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendCnbSearchTag(IAnalyticsService as, ArrayList<String> errors) {
        CnbSearchTag tag = new CnbSearchTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendCnbSettingsTag(IAnalyticsService as, ArrayList<String> errors) {
        CnbSettingsTag tag = new CnbSettingsTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendContentTileTag(IAnalyticsService as, ArrayList<String> errors) {
        ContentTileTag tag = new ContentTileTag(new Int(65535), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"), AnalyticsTag.BannerInd.Unavailable, AnalyticsTag.ConsumedInd.NewUnconsumed, AnalyticsTag.FindingMethod.Carousel);

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setLiveEventGuid(new StringType("liveEventGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setScreen(new StringType("screen"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setSubMenu(new StringType("subMenu"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendDtButtonTag(IAnalyticsService as, ArrayList<String> errors) {
        DtButtonTag tag = new DtButtonTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendDtChanTileTag(IAnalyticsService as, ArrayList<String> errors) {
        DtChanTileTag tag = new DtChanTileTag(new StringType("text"), AnalyticsTag.Action.Open, AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"), AnalyticsTag.FindingMethod.Carousel);

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setModal(new StringType("modal"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setSubMenu(new StringType("subMenu"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendDtKeypadTag(IAnalyticsService as, ArrayList<String> errors) {
        DtKeypadTag tag = new DtKeypadTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"), new StringType("directTuneEntry"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendFavTileTag(IAnalyticsService as, ArrayList<String> errors) {
        FavTileTag tag = new FavTileTag(new Int(65535), AnalyticsTag.Action.Open, AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendLPAddRemFavTag(IAnalyticsService as, ArrayList<String> errors) {
        LPAddRemFavTag tag = new LPAddRemFavTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"), AnalyticsTag.BannerInd.Unavailable, AnalyticsTag.AddToFavorites.Browse);

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setScreen(new StringType("screen"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setSubMenu(new StringType("subMenu"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendLstnHstryTag(IAnalyticsService as, ArrayList<String> errors) {
        LstnHstryTag tag = new LstnHstryTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendMngAcctEdtTag(IAnalyticsService as, ArrayList<String> errors) {
        MngAcctEdtTag tag = new MngAcctEdtTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendMngAcctLgnTag(IAnalyticsService as, ArrayList<String> errors) {
        MngAcctLgnTag tag = new MngAcctLgnTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new Int(65535));

        // Call optional properties setters
        tag.setSubMenu(new StringType("subMenu"));

        sendTag(as, tag, errors);
    }

    private static void sendMngAcctSaveTag(IAnalyticsService as, ArrayList<String> errors) {
        MngAcctSaveTag tag = new MngAcctSaveTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendMsgErrorTag(IAnalyticsService as, ArrayList<String> errors) {
        MsgErrorTag tag = new MsgErrorTag(new Int(65535), new StringType("messageType"));

        sendTag(as, tag, errors);
    }

    private static void sendMsgMarketTag(IAnalyticsService as, ArrayList<String> errors) {
        MsgMarketTag tag = new MsgMarketTag(new StringType("leadKeyId"), new StringType("messageType"), new StringType("metricEventCode"), new StringType("messageExpDate"));

        sendTag(as, tag, errors);
    }

    private static void sendMsgPerfTag(IAnalyticsService as, ArrayList<String> errors) {
        MsgPerfTag tag = new MsgPerfTag(new StringType("messageType"));

        // Call optional properties setters
        tag.setPerfVal1(new StringType("perfVal1"));
        tag.setPerfVal2(new StringType("perfVal2"));
        tag.setPerfVal3(new StringType("perfVal3"));
        tag.setPerfVal4(new StringType("perfVal4"));
        tag.setPerfVal5(new StringType("perfVal5"));
        tag.setPerfVal6(new StringType("perfVal6"));

        sendTag(as, tag, errors);
    }

    private static void sendNowPlayingTag(IAnalyticsService as, ArrayList<String> errors) {
        NowPlayingTag tag = new NowPlayingTag(AnalyticsTag.ContentSource.IP, new StringType("currentPosition"), AnalyticsTag.FindingMethod.Carousel);

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendNpAddRemFavTag(IAnalyticsService as, ArrayList<String> errors) {
        NpAddRemFavTag tag = new NpAddRemFavTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("currentPosition"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendNpAddRemRemindTag(IAnalyticsService as, ArrayList<String> errors) {
        NpAddRemRemindTag tag = new NpAddRemRemindTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("currentPosition"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendNpArtsRdioRtngTag(IAnalyticsService as, ArrayList<String> errors) {
        NpArtsRdioRtngTag tag = new NpArtsRdioRtngTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("currentPosition"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendNpBackSkipTag(IAnalyticsService as, ArrayList<String> errors) {
        NpBackSkipTag tag = new NpBackSkipTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("seekTo"), new StringType("seekFrom"), new StringType("currentPosition"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendNpDirTnTag(IAnalyticsService as, ArrayList<String> errors) {
        NpDirTnTag tag = new NpDirTnTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("seekTo"), new StringType("seekFrom"), new StringType("currentPosition"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendNpFwdSkipTag(IAnalyticsService as, ArrayList<String> errors) {
        NpFwdSkipTag tag = new NpFwdSkipTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("seekTo"), new StringType("seekFrom"), new StringType("currentPosition"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendNpNxtChanTag(IAnalyticsService as, ArrayList<String> errors) {
        NpNxtChanTag tag = new NpNxtChanTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"), new StringType("currentPosition"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setLiveEventGuid(new StringType("liveEventGuid"));
        tag.setModal(new StringType("modal"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setScreen(new StringType("screen"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setSubMenu(new StringType("subMenu"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendNpPlayPauseTag(IAnalyticsService as, ArrayList<String> errors) {
        NpPlayPauseTag tag = new NpPlayPauseTag(new StringType("buttonName"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("seekTo"), new StringType("seekFrom"), new StringType("currentPosition"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendNpPrevChanTag(IAnalyticsService as, ArrayList<String> errors) {
        NpPrevChanTag tag = new NpPrevChanTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"), new StringType("currentPosition"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setLiveEventGuid(new StringType("liveEventGuid"));
        tag.setModal(new StringType("modal"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setScreen(new StringType("screen"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setSubMenu(new StringType("subMenu"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendNpRelatedTag(IAnalyticsService as, ArrayList<String> errors) {
        NpRelatedTag tag = new NpRelatedTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("currentPosition"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendNpSportsPxPTag(IAnalyticsService as, ArrayList<String> errors) {
        NpSportsPxPTag tag = new NpSportsPxPTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"), new StringType("currentPosition"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setLiveEventGuid(new StringType("liveEventGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendOvlyButtonTag(IAnalyticsService as, ArrayList<String> errors) {
        OvlyButtonTag tag = new OvlyButtonTag(new StringType("text"), new Int(65535), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setOverlay(new StringType("overlay"));

        sendTag(as, tag, errors);
    }

    private static void sendOvlyCloseTag(IAnalyticsService as, ArrayList<String> errors) {
        OvlyCloseTag tag = new OvlyCloseTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setOverlay(new StringType("overlay"));

        sendTag(as, tag, errors);
    }

    private static void sendPresetPresentTileTag(IAnalyticsService as, ArrayList<String> errors) {
        PresetPresentTileTag tag = new PresetPresentTileTag(new StringType("text"), new Int(65535), AnalyticsTag.Action.Open, AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendRltdCntBttnTag(IAnalyticsService as, ArrayList<String> errors) {
        RltdCntBttnTag tag = new RltdCntBttnTag(new StringType("text"), new Int(65535), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendRltdODBttnTag(IAnalyticsService as, ArrayList<String> errors) {
        RltdODBttnTag tag = new RltdODBttnTag(new StringType("text"), new Int(65535), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendSearchGetStartedTag(IAnalyticsService as, ArrayList<String> errors) {
        SearchGetStartedTag tag = new SearchGetStartedTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendSearchInputTag(IAnalyticsService as, ArrayList<String> errors) {
        SearchInputTag tag = new SearchInputTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("searchTerm"), AnalyticsTag.SearchType.Keyboard, new Int(65535));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendSearchInputDevTag(IAnalyticsService as, ArrayList<String> errors) {
        SearchInputDevTag tag = new SearchInputDevTag(new StringType("buttonName"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, AnalyticsTag.SearchType.Keyboard);

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setVoiceGuid(new StringType("voiceGuid"));

        sendTag(as, tag, errors);
    }

    private static void sendSearchInputNoRsltTag(IAnalyticsService as, ArrayList<String> errors) {
        SearchInputNoRsltTag tag = new SearchInputNoRsltTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, AnalyticsTag.SearchType.Keyboard);

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setVoiceGuid(new StringType("voiceGuid"));

        sendTag(as, tag, errors);
    }

    private static void sendSearchInputNotRecTag(IAnalyticsService as, ArrayList<String> errors) {
        SearchInputNotRecTag tag = new SearchInputNotRecTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendSearchRsltPgTag(IAnalyticsService as, ArrayList<String> errors) {
        SearchRsltPgTag tag = new SearchRsltPgTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("searchTerm"), AnalyticsTag.SearchType.Keyboard, new Int(65535));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setVoiceGuid(new StringType("voiceGuid"));

        sendTag(as, tag, errors);
    }

    private static void sendSearchSuggestTag(IAnalyticsService as, ArrayList<String> errors) {
        SearchSuggestTag tag = new SearchSuggestTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("searchTerm"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));

        sendTag(as, tag, errors);
    }

    private static void sendSetAddSwtchTag(IAnalyticsService as, ArrayList<String> errors) {
        SetAddSwtchTag tag = new SetAddSwtchTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendSetArtRdioTileTag(IAnalyticsService as, ArrayList<String> errors) {
        SetArtRdioTileTag tag = new SetArtRdioTileTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"), new StringType("currentPosition"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setScreen(new StringType("screen"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setSubMenu(new StringType("subMenu"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendSetContactSXMTag(IAnalyticsService as, ArrayList<String> errors) {
        SetContactSXMTag tag = new SetContactSXMTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendSetListenerOptionsTag(IAnalyticsService as, ArrayList<String> errors) {
        SetListenerOptionsTag tag = new SetListenerOptionsTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendSetMngAcctTag(IAnalyticsService as, ArrayList<String> errors) {
        SetMngAcctTag tag = new SetMngAcctTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendSetMngSysTag(IAnalyticsService as, ArrayList<String> errors) {
        SetMngSysTag tag = new SetMngSysTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendSetTeamFavTag(IAnalyticsService as, ArrayList<String> errors) {
        SetTeamFavTag tag = new SetTeamFavTag(new StringType("text"), AnalyticsTag.Action.Open, AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendShowEpsTileTag(IAnalyticsService as, ArrayList<String> errors) {
        ShowEpsTileTag tag = new ShowEpsTileTag(new Int(65535), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setSubMenu(new StringType("subMenu"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendSportsPxPTileTag(IAnalyticsService as, ArrayList<String> errors) {
        SportsPxPTileTag tag = new SportsPxPTileTag(new StringType("text"), new Int(65535), AnalyticsTag.Action.Open, AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setLiveEventGuid(new StringType("liveEventGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setScreen(new StringType("screen"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setSubMenu(new StringType("subMenu"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendSrchLaunchTag(IAnalyticsService as, ArrayList<String> errors) {
        SrchLaunchTag tag = new SrchLaunchTag(new Int(65535), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"), new StringType("searchTerm"), AnalyticsTag.SearchType.Keyboard, new Int(65535));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setLiveEventGuid(new StringType("liveEventGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendSrchReturnResultsTag(IAnalyticsService as, ArrayList<String> errors) {
        SrchReturnResultsTag tag = new SrchReturnResultsTag(new Int(65535), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("playingStatus"), new StringType("searchTerm"), AnalyticsTag.SearchType.Keyboard, new Int(65535));

        // Call optional properties setters
        tag.setAodEpisodeGuid(new StringType("aodEpisodeGuid"));
        tag.setCategoryGuid(new StringType("categoryGuid"));
        tag.setChannelGuid(new StringType("channelGuid"));
        tag.setContentType(new StringType("contentType"));
        tag.setEpisodeGuid(new StringType("episodeGuid"));
        tag.setLeagueGuid(new StringType("leagueGuid"));
        tag.setLiveEventGuid(new StringType("liveEventGuid"));
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setShowGuid(new StringType("showGuid"));
        tag.setStreamingType(new StringType("streamingType"));
        tag.setTeamGuid(new StringType("teamGuid"));
        tag.setTileType(new StringType("tileType"));

        sendTag(as, tag, errors);
    }

    private static void sendSubscribeTag(IAnalyticsService as, ArrayList<String> errors) {
        SubscribeTag tag = new SubscribeTag(new StringType("text"), AnalyticsTag.Action.Open, AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new StringType("currentPosition"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setScreen(new StringType("screen"));
        tag.setSubMenu(new StringType("subMenu"));

        sendTag(as, tag, errors);
    }

    private static void sendSuperCatMenuTag(IAnalyticsService as, ArrayList<String> errors) {
        SuperCatMenuTag tag = new SuperCatMenuTag(new StringType("text"), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        // Call optional properties setters
        tag.setSubMenu(new StringType("subMenu"));

        sendTag(as, tag, errors);
    }

    private static void sendSvcConEmlPswdPlcyTag(IAnalyticsService as, ArrayList<String> errors) {
        SvcConEmlPswdPlcyTag tag = new SvcConEmlPswdPlcyTag(new StringType("text"), new Int(65535), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendSvcConFlwTag(IAnalyticsService as, ArrayList<String> errors) {
        SvcConFlwTag tag = new SvcConFlwTag(AnalyticsTag.ElementType.Screen, new StringType("text"), new Int(65535), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP, new Int(65535));

        // Call optional properties setters
        tag.setOverlay(new StringType("overlay"));

        sendTag(as, tag, errors);
    }

    private static void sendSvcConPckgTag(IAnalyticsService as, ArrayList<String> errors) {
        SvcConPckgTag tag = new SvcConPckgTag(new StringType("text"), new Int(65535), AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

    private static void sendVoiceCmdOpenTag(IAnalyticsService as, ArrayList<String> errors) {
        VoiceCmdOpenTag tag = new VoiceCmdOpenTag(AnalyticsTag.ContentSource.IP, new StringType("commandDestination"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setVoiceGuid(new StringType("voiceGuid"));

        sendTag(as, tag, errors);
    }

    private static void sendVoiceCmdPlayTag(IAnalyticsService as, ArrayList<String> errors) {
        VoiceCmdPlayTag tag = new VoiceCmdPlayTag(AnalyticsTag.ContentSource.IP, new StringType("commandDestination"));

        // Call optional properties setters
        tag.setNpAodEpisodeGuid(new StringType("npAodEpisodeGuid"));
        tag.setNpCategoryGuid(new StringType("npCategoryGuid"));
        tag.setNpChannelGuid(new StringType("npChannelGuid"));
        tag.setNpContentType(new StringType("npContentType"));
        tag.setNpEpisodeGuid(new StringType("npEpisodeGuid"));
        tag.setNpLeagueGuid(new StringType("npLeagueGuid"));
        tag.setNpLiveEventGuid(new StringType("npLiveEventGuid"));
        tag.setNpShowGuid(new StringType("npShowGuid"));
        tag.setNpStatus(new StringType("npStatus"));
        tag.setNpStreamingType(new StringType("npStreamingType"));
        tag.setNpTeamGuid(new StringType("npTeamGuid"));
        tag.setNpTileType(new StringType("npTileType"));
        tag.setVoiceGuid(new StringType("voiceGuid"));

        sendTag(as, tag, errors);
    }

    private static void sendWlcmLstNwTag(IAnalyticsService as, ArrayList<String> errors) {
        WlcmLstNwTag tag = new WlcmLstNwTag(AnalyticsTag.InputType.Touch, AnalyticsTag.ContentSource.IP);

        sendTag(as, tag, errors);
    }

}
