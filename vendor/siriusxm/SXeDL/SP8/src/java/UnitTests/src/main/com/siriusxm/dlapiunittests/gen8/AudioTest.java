package com.siriusxm.dlapiunittests.gen8;

import com.sxm.sxedl.Audio;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class AudioTest extends DlTestCase {

    int[] int_valid = {1,2,3};
    int[] int_invalid = {5,6,7};
    int[] int_invalid_size = {1};
    
    private EventStream getEventStream() {
        return getEventStream(Audio.SERVICE_NAME, Audio.EVENTS);
    }

    private static void checkPadMeta(Audio.PadMeta p) {
        assertEquals("Wrong content", "content", p.content);
        assertEquals("Wrong songid", 2, p.songid.intValue());
        assertEquals("Wrong artistid", 3, p.artistid.intValue());
        assertEquals("Wrong albumname", "albumname", p.albumname);
        assertEquals("Wrong leaguebroadcastid", 4, p.leaguebroadcastid.intValue());
        assertNotNull("Null array", p.teambroadcastid);
        assertTrue("Wrong error teambroadcastid", checkArray(p.teambroadcastid, 2));
        assertEquals("Wrong leaguebroadcastid", 5, p.teambroadcastbias.intValue());
        assertEquals("Wrong traffic", 6, p.traffic.intValue());
        assertEquals("Wrong showid", 8, p.showid.intValue());
    }

    private static void checkRecordRestriction(Audio.RecordRestriction rr) {
        assertTrue("Wrong error channelRestricted", rr.channelRestricted);
        assertTrue("Wrong error contentRestricted", rr.contentRestricted);
    }

    private static void checkPad(Audio.Pad p) {
        assertEquals("Wrong pid", 1, p.pid);
        assertNotNull("Null RecordRestriction", p.rr);
        checkRecordRestriction(p.rr);
        assertEquals("Wrong artistb", "artistb", p.artistb);
        assertEquals("Wrong songb", "songb", p.songb);
        assertEquals("Wrong artiste", "artiste", p.artiste);
        assertEquals("Wrong songe", "songe", p.songe);
        assertNotNull("Null PadMeta", p.padmeta);
        checkPadMeta(p.padmeta);
    }

    private static void checkTrackIdStatus(Audio.TrackIdStatus status) {
        assertEquals("Wrong id", 1, status.id);
        assertEquals("Wrong status", 2, status.status);
    }

    private void checkIrStoredTrackInfo(Audio.IrStoredTrackInfo trackInfo) {
        assertNotNull("Null chNum", trackInfo.chNum);
        assertEquals("Wrong 'chNum' field", 1, trackInfo.chNum);
        assertNotNull("Null sid", trackInfo.sid);
        assertEquals("Wrong 'sid' field", 2, trackInfo.sid);
        assertNotNull("Null rp", trackInfo.rp);
        checkPad(trackInfo.rp);
        assertNotNull("Null ris", trackInfo.ris);
        checkTrackIdStatus(trackInfo.ris);
        assertNotNull("Null TrackDur", trackInfo.rd);
        assertEquals("Wrong 'duration' field", 1, trackInfo.rd.duration);
        assertNotNull("Null wbmdCutInfo", trackInfo.wbmdCutInfo);
        checkCut(trackInfo.wbmdCutInfo);
        assertNotNull("Null wbmdProgInfo", trackInfo.wbmdProgInfo);
        checkPg(trackInfo.wbmdProgInfo);
        assertNotNull("Null wbmdSegInfo", trackInfo.wbmdSegInfo);
        checkSeg(trackInfo.wbmdSegInfo);
    }

    private static void checkTunerStatus(Audio.TunerStatus obj) {
        assertNotNull("Null TunerStatus object", obj);

        assertNotNull(obj.pllLock);
        assertEquals(true, obj.pllLock.booleanValue());
        assertNotNull(obj.antDetect);
        assertEquals(false, obj.antDetect.booleanValue());
        assertNotNull(obj.antUnder);
        assertEquals(true, obj.antUnder.booleanValue());
        assertNotNull(obj.antOver);
        assertEquals(false, obj.antOver.booleanValue());
        assertNotNull(obj.rfAgc);
        assertEquals(true, obj.rfAgc.booleanValue());
        assertNotNull(obj.ifAgc);
        assertEquals(false, obj.ifAgc.booleanValue());
        assertNotNull(obj.pulseBlocker);
        assertEquals(true, obj.pulseBlocker.booleanValue());
        assertNotNull(obj.rawValue);
        assertEquals(1, obj.rawValue.intValue());
    }

    private static void checkLockStatus(Audio.LockStatus obj) {
        assertNotNull("Null LockStatus object", obj);

        assertNotNull(obj.terrMcm);
        assertEquals(true, obj.terrMcm.booleanValue());
        assertNotNull(obj.terrTdm);
        assertEquals(false, obj.terrTdm.booleanValue());
        assertNotNull(obj.s2Qpsk);
        assertEquals(true, obj.s2Qpsk.booleanValue());
        assertNotNull(obj.s2Tdm);
        assertEquals(false, obj.s2Tdm.booleanValue());
        assertNotNull(obj.s1Qpsk);
        assertEquals(true, obj.s1Qpsk.booleanValue());
        assertNotNull(obj.s1Tdm);
        assertEquals(false, obj.s1Tdm.booleanValue());
        assertNotNull(obj.rawValue);
        assertEquals(1, obj.rawValue.intValue());
    }

    private static void checkHighBandSignalQuality(Audio.HighBandSignalQuality obj) {
        assertNotNull("Null HighBandSignalQuality object", obj);

        Integer i = 0;

        assertNotNull(obj.mfc);
        assertEquals(++i, obj.mfc);
        assertNotNull(obj.signalStrength);
        assertEquals(Audio.SignalStrengthStatus.SXI_SIG_STRENGTH_GOOD, obj.signalStrength);

        checkTunerStatus(obj.tunerStatus);

        assertNotNull(obj.rFAGCBackoff);
        assertEquals(++i, obj.rFAGCBackoff);
        assertNotNull(obj.iFAGCBackoff);
        assertEquals(++i, obj.iFAGCBackoff);

        checkLockStatus(obj.lockStatusA);
        checkLockStatus(obj.lockStatusB);
        checkHBOverlayLockStatus(obj.oLockStatus);

        assertNotNull(obj.berSat1A);
        assertEquals(++i, obj.berSat1A);
        assertNotNull(obj.berSat2A);
        assertEquals(++i, obj.berSat2A);
        assertNotNull(obj.berTerrA);
        assertEquals(++i, obj.berTerrA);

        assertNotNull(obj.berSat1B);
        assertEquals(++i, obj.berSat1B);
        assertNotNull(obj.berSat2B);
        assertEquals(++i, obj.berSat2B);
        assertNotNull(obj.berTerrB);
        assertEquals(++i, obj.berTerrB);

        assertNotNull(obj.oberSat1A);
        assertEquals(++i, obj.oberSat1A);
        assertNotNull(obj.oberSat2A);
        assertEquals(++i, obj.oberSat2A);
        assertNotNull(obj.oberTerrA);
        assertEquals(++i, obj.oberTerrA);

        assertNotNull(obj.oberSat1B);
        assertEquals(++i, obj.oberSat1B);
        assertNotNull(obj.oberSat2B);
        assertEquals(++i, obj.oberSat2B);
        assertNotNull(obj.oberTerrB);
        assertEquals(++i, obj.oberTerrB);

        assertNotNull(obj.cnSat1A);
        assertEquals(++i, obj.cnSat1A);
        assertNotNull(obj.cnSat2A);
        assertEquals(++i, obj.cnSat2A);
        assertNotNull(obj.cnTerrA);
        assertEquals(++i, obj.cnTerrA);

        assertNotNull(obj.cnSat1B);
        assertEquals(++i, obj.cnSat1B);
        assertNotNull(obj.cnSat2B);
        assertEquals(++i, obj.cnSat2B);
        assertNotNull(obj.cnTerrB);
        assertEquals(++i, obj.cnTerrB);

        assertNotNull(obj.rSWordErrorRate);
        assertEquals(++i, obj.rSWordErrorRate);

        assertNotNull(obj.rSWordErrorRateA);
        assertEquals(++i, obj.rSWordErrorRateA);
        assertNotNull(obj.rSWordErrorRateSatA);
        assertEquals(++i, obj.rSWordErrorRateSatA);
        assertNotNull(obj.rSWordErrorRateTerrA);
        assertEquals(++i, obj.rSWordErrorRateTerrA);
        assertNotNull(obj.rSCorrWordRateSatA);
        assertEquals(++i, obj.rSCorrWordRateSatA);
        assertNotNull(obj.rSCorrWordRateTerrA);
        assertEquals(++i, obj.rSCorrWordRateTerrA);

        assertNotNull(obj.rSWordErrorRateB);
        assertEquals(++i, obj.rSWordErrorRateB);
        assertNotNull(obj.rSWordErrorRateSatB);
        assertEquals(++i, obj.rSWordErrorRateSatB);
        assertNotNull(obj.rSWordErrorRateTerrB);
        assertEquals(++i, obj.rSWordErrorRateTerrB);
        assertNotNull(obj.rSCorrWordRateSatB);
        assertEquals(++i, obj.rSCorrWordRateSatB);
        assertNotNull(obj.rSCorrWordRateTerrB);
        assertEquals(++i, obj.rSCorrWordRateTerrB);

        assertNotNull(obj.turboWordErrorRatePipe0A);
        assertEquals(++i, obj.turboWordErrorRatePipe0A);
        assertNotNull(obj.turboWordErrorRatePipe1A);
        assertEquals(++i, obj.turboWordErrorRatePipe1A);
        assertNotNull(obj.turboWordErrorRatePipe2A);
        assertEquals(++i, obj.turboWordErrorRatePipe2A);
        assertNotNull(obj.turboWordErrorRatePipe3A);
        assertEquals(++i, obj.turboWordErrorRatePipe3A);

        assertNotNull(obj.turboWordErrorRatePipe0B);
        assertEquals(++i, obj.turboWordErrorRatePipe0B);
        assertNotNull(obj.turboWordErrorRatePipe1B);
        assertEquals(++i, obj.turboWordErrorRatePipe1B);
        assertNotNull(obj.turboWordErrorRatePipe2B);
        assertEquals(++i, obj.turboWordErrorRatePipe2B);
        assertNotNull(obj.turboWordErrorRatePipe3B);
        assertEquals(++i, obj.turboWordErrorRatePipe3B);

        assertNotNull(obj.referenceFreqOffset);
        assertEquals(++i, obj.referenceFreqOffset);
        assertNotNull(obj.rssi);
        assertEquals(++i, obj.rssi);

        assertNotNull(obj.demodFreqSat1A);
        assertEquals(++i, obj.demodFreqSat1A);
        assertNotNull(obj.demodFreqSat2A);
        assertEquals(++i, obj.demodFreqSat2A);
        assertNotNull(obj.demodFreqTerrA);
        assertEquals(++i, obj.demodFreqTerrA);

        assertNotNull(obj.demodFreqSat1B);
        assertEquals(++i, obj.demodFreqSat1B);
        assertNotNull(obj.demodFreqSat2B);
        assertEquals(++i, obj.demodFreqSat2B);
        assertNotNull(obj.demodFreqTerrB);
        assertEquals(++i, obj.demodFreqTerrB);

        assertNotNull(obj.activeDemod);
        assertEquals(Audio.ActiveDemodulator.HIGH_BAND_SATELLITE_2A, obj.activeDemod);
    }

    private static void checkLowBandSignalQuality(Audio.LowBandSignalQuality obj) {
        assertNotNull("Null LowBandSignalQuality object", obj);

        Integer i = 0;

        assertNotNull(obj.mfc);
        assertEquals(++i, obj.mfc);
        assertNotNull(obj.signalStrength);
        assertEquals(Audio.SignalStrengthStatus.SXI_SIG_STRENGTH_GOOD, obj.signalStrength);

        checkTunerStatus(obj.tunerStatus);

        assertNotNull(obj.rFAGCBackoff);
        assertEquals(++i, obj.rFAGCBackoff);
        assertNotNull(obj.iFAGCBackoff);
        assertEquals(++i, obj.iFAGCBackoff);

        checkLockStatus(obj.lockStatus);
        checkLBOverlayLockStatus(obj.oLockStatus);

        assertNotNull(obj.berSat1);
        assertEquals(++i, obj.berSat1);
        assertNotNull(obj.berSat2);
        assertEquals(++i, obj.berSat2);
        assertNotNull(obj.berTerr);
        assertEquals(++i, obj.berTerr);

        assertTrue(checkArray(obj.oberPipe, 3));

        assertNotNull(obj.cnSat1);
        assertEquals(++i, obj.cnSat1);
        assertNotNull(obj.cnSat2);
        assertEquals(++i, obj.cnSat2);
        assertNotNull(obj.cnTerr);
        assertEquals(++i, obj.cnTerr);

        assertNotNull(obj.rSWordErrorRate);
        assertEquals(++i, obj.rSWordErrorRate);
        assertNotNull(obj.rsCorrWordRate);
        assertEquals(++i, obj.rsCorrWordRate);

        assertNotNull(obj.turboWordErrorRatePipe0);
        assertEquals(++i, obj.turboWordErrorRatePipe0);
        assertNotNull(obj.turboWordErrorRatePipe1);
        assertEquals(++i, obj.turboWordErrorRatePipe1);
        assertNotNull(obj.turboWordErrorRatePipe2);
        assertEquals(++i, obj.turboWordErrorRatePipe2);
        assertNotNull(obj.turboWordErrorRatePipe3);
        assertEquals(++i, obj.turboWordErrorRatePipe3);

        assertNotNull(obj.referenceFreqOffset);
        assertEquals(++i, obj.referenceFreqOffset);
        assertNotNull(obj.rssi);
        assertEquals(++i, obj.rssi);

        assertNotNull(obj.demodFreqSat1);
        assertEquals(++i, obj.demodFreqSat1);
        assertNotNull(obj.demodFreqSat2);
        assertEquals(++i, obj.demodFreqSat2);
        assertNotNull(obj.demodFreqTerr);
        assertEquals(++i, obj.demodFreqTerr);

        assertNotNull(obj.activeDemod);
        assertEquals(Audio.ActiveDemodulator.HIGH_BAND_SATELLITE_2A, obj.activeDemod);
    }

    private static void checkLBOverlayLockStatus(Audio.LowBandOverlayLockStatus obj) {
        assertNotNull("Null OverlayLockStatus object", obj);

        assertNotNull(obj.ttdm);
        assertEquals(true, obj.ttdm.booleanValue());
        assertNotNull(obj.s2tdm);
        assertEquals(false, obj.s2tdm.booleanValue());
        assertNotNull(obj.s1tdm);
        assertEquals(true, obj.s1tdm.booleanValue());
        assertNotNull(obj.pipe);
        assertNotNull(obj.rawValue);
        assertEquals(1, obj.rawValue.intValue());
    }

    private static void checkHBOverlayLockStatus(Audio.HighBandOverlayLockStatus obj) {
        assertNotNull("Null OverlayLockStatus object", obj);

        assertNotNull(obj.tBtdm);
        assertEquals(true, obj.tBtdm.booleanValue());
        assertNotNull(obj.s2Btdm);
        assertEquals(false, obj.s2Btdm.booleanValue());
        assertNotNull(obj.s1Btdm);
        assertEquals(true, obj.s1Btdm.booleanValue());
        assertNotNull(obj.pipeB);
        assertEquals(false, obj.pipeB.booleanValue());
        assertNotNull(obj.tAtdm);
        assertEquals(true, obj.tAtdm.booleanValue());
        assertNotNull(obj.s2Atdm);
        assertEquals(false, obj.s2Atdm.booleanValue());
        assertNotNull(obj.s1Atdm);
        assertEquals(true, obj.s1Atdm.booleanValue());
        assertNotNull(obj.pipeA);
        assertEquals(false, obj.pipeA.booleanValue());
        assertNotNull(obj.rawValue);
        assertEquals(1, obj.rawValue.intValue());
    }

    private static void checkChannelAttr(Audio.ChannelAttr ca) {
        assertTrue("Wrong locked", ca.freetoair);
        assertTrue("Wrong skipped", ca.skipped);
        assertTrue("Wrong locked", ca.locked);
        assertTrue("Wrong mature", ca.mature);
        assertTrue("Wrong unsubscribed", ca.unsubscribed);
        assertTrue("Wrong unavailable", ca.unavailable);
    }

    private static void checkChannel(Audio.Channel c) {
        assertEquals("Wrong id", 1, c.id);
        assertEquals("Wrong sid", 2, c.sid);
        assertEquals("Wrong catid", 3, c.catid);
        assertEquals("Wrong refcat", 4, c.refcat);
        assertNotNull("Null ChannelAttr", c.attr);
        checkChannelAttr(c.attr);

        assertNotNull("Null record restriction", c.rr);
        checkRecordRestriction(c.rr);
        assertEquals("Wrong pos", 5, c.pos.intValue());
        assertEquals("Wrong cct", Audio.ChannelContentType.CH_CONTENT_TYPE_MUSIC_BY_ARTIST_TITLE, c.cct);
        assertEquals("Wrong names", "names", c.names);
        assertEquals("Wrong namem", "namem", c.namem);
        assertEquals("Wrong namel", "namel", c.namel);
        assertEquals("Wrong cats", "cats", c.cats);
        assertEquals("Wrong catm", "catm", c.catm);
        assertEquals("Wrong catl", "catl", c.catl);
        assertEquals("Wrong descs", "descs", c.descs);
        assertEquals("Wrong descl", "descl", c.descl);
        assertNotNull("Null array", c.ymal);
        assertTrue("Wrong ymal", checkArray(c.ymal, 8));
        assertEquals("Wrong clo", 6, c.clo.intValue());
        assertEquals("Wrong irnc", 7, c.irnc.intValue());
        assertEquals("Wrong src", 8, c.src.intValue());
    }

    private static void checkLaPad(Audio.LaPad p) {
        assertEquals("Wrong pid", 1, p.pid);
        assertNotNull("Null PadMeta", p.padmeta);
        checkPadMeta(p.padmeta);
    }

    private static void checkPixImage(Audio.PixImage img) {
        assertEquals("Wrong pix image class", img.imageClass, Audio.PixImageClass.SXM_IMAGE_PIX_DEFAULT);
        assertEquals("wrong id", img.id, 1);
        assertEquals("wrong action", img.action, 2);
        assertEquals("wrong pid", img.pid, 3);
        assertEquals("wrong duration", img.duration, 4);
        assertEquals("wrong caption", img.caption, "caption");

        final Audio.Image limg = img.img;
        assertEquals("Wrong image format", limg.format, Audio.ImageFormat.SXM_IMAGE_JPEG);
        assertEquals("wrong image size", limg.size.intValue(), 10);

        final Audio.ImageDesc limgdescr = limg.desc;
        assertEquals("wrong image type", limgdescr.type, "type");
        assertEquals("wrong image module", limgdescr.module, "module");
        assertEquals("wrong image file", limgdescr.file, "file.file");
    }

    private static void checkAudioContent(Audio.AudioContentObject c) {
        assertNotNull("Null channel", c.channel);
        assertNotNull("Null Audio channel obj", c.channel.channel);
        checkChannel(c.channel.channel);
        assertNotNull("Null img", c.channel.logo);
        checkCcLogoImage(c.channel.logo);
        assertNotNull("Null background", c.channel.background);
        checkBcatImage(c.channel.background);

        assertNotNull("Null pad", c.pad);
        checkPad(c.pad);
        assertNotNull("Null lapad", c.lapad);
        checkLaPad(c.lapad);
        assertNotNull("Null pix", c.pix);
        checkPixImage(c.pix);
    }

    private static void checkSignalQuality(Audio.SignalQuality obj) {
        assertNotNull("Null SignalQuality object", obj);

        int i = 0;
        double d = 0;

        assertEquals(++i, obj.signal_strengths);
        assertEquals(++i, obj.tuner_status);
        assertEquals(++i, obj.ensa_lock_status);
        assertEquals(++i, obj.ensb_lock_status);
        assertEquals(++d, obj.ber_s1);
        assertEquals(++d, obj.ber_s2);
        assertEquals(++d, obj.ber_t);
        assertEquals(++d, obj.cn1a);
        assertEquals(++d, obj.cn1b);
        assertEquals(++d, obj.cn2a);
        assertEquals(++d, obj.cn2b);
        assertEquals(++d, obj.rsw);
        assertEquals(++d, obj.rss);
        assertEquals(++d, obj.rst);
        assertEquals(++i, obj.tf);
        assertEquals(++i, obj.rssi);
    }

    private static void checkOverlayQuality(Audio.OverlayQuality obj) {
        assertNotNull("Null OverlayQuality object", obj);

        double d = 0;

        assertEquals(1, obj.receiver_state);
        assertEquals(++d, obj.oberS1A);
        assertEquals(++d, obj.oberS2A);
        assertEquals(++d, obj.oberTA);
        assertEquals(++d, obj.oberS1B);
        assertEquals(++d, obj.oberS2B);
        assertEquals(++d, obj.oberTB);
        assertEquals(++d, obj.turboWordErrorRate0A);
        assertEquals(++d, obj.turboWordErrorRate1A);
        assertEquals(++d, obj.turboWordErrorRate2A);
        assertEquals(++d, obj.turboWordErrorRate0B);
        assertEquals(++d, obj.turboWordErrorRate1B);
        assertEquals(++d, obj.turboWordErrorRate2B);
    }

    private static void checkSignal(Audio.Signal obj) {
        assertNotNull("Null Signal object", obj);

        Integer i = 0;
        assertNotNull("Null signal bars", obj.bars);
        assertEquals(++i, obj.bars);
        assertNotNull("Null signal antenna", obj.antenna);
        assertEquals(++i, obj.antenna);
        assertNotNull("Null signal HbAim1", obj.HbAim1);
        assertEquals(++i, obj.HbAim1);
        assertNotNull("Null signal LbAim1", obj.LbAim1);
        assertEquals(++i, obj.LbAim1);
        assertNotNull("Null signal bitrate", obj.bitrate);
        assertEquals(++i, obj.bitrate);
        assertNotNull("Null signal audio_presence", obj.audio_presence);
        assertEquals(true, obj.audio_presence.booleanValue());

        checkSignalQuality(obj.quality);
        checkOverlayQuality(obj.overlay_quality);


        assertNotNull("Null signal decoderType", obj.decoderType);
        assertEquals("Wrong length", 1, obj.decoderType.length);
        assertEquals(Audio.DecoderType.DECODER_AAC, obj.decoderType[0]);

        assertNotNull("Null signal decoderMonoStereo", obj.decoderMonoStereo);
        assertEquals("Wrong length", 1, obj.decoderMonoStereo.length);
        assertEquals(Audio.AudioDecoderOutputType.STEREO, obj.decoderMonoStereo[0]);

        assertTrue(checkArray(obj.decoderConfigBitRate, 3));
        assertTrue(checkArray(obj.decoderError, 3));

        checkHighBandSignalQuality(obj.highband_quality);
        checkLowBandSignalQuality(obj.lowband_quality);
    }

    private static void checkRadio(Audio.Radio r) {
        assertNotNull("Null radio", r);
        assertEquals("Wrong 'radioId' field", "radioId", r.radioIdString);
        assertTrue(checkArray(r.ivsmId, 5));
        assertEquals("Wrong 'moduleId' field", Audio.ModuleId.GEN8_CE_TEST_PRODUCT, r.moduleId);
        assertEquals("Wrong 'tunerId' field", Audio.TunerId.NXP_MODEL_TBD, r.tunerId);
        assertEquals("Wrong 'moduleHwVersion' field", 3, r.moduleHwVersion);
        assertEquals("Wrong 'tunerHwVersion' field", 4, r.tunerHwVersion);
        assertEquals("Wrong 'copfwVersionA' field", 5, r.copfwVersionA);
        assertEquals("Wrong 'copfwVersionB' field", 6, r.copfwVersionB);
        assertEquals("Wrong 'copfwVersionC' field", 7, r.copfwVersionC);
        assertEquals("Wrong 'capfwVersion' field", 8, r.capfwVersion);
        assertEquals("Wrong 'sxi8VersionA' field", 11, r.sxi8VersionA);
        assertEquals("Wrong 'sxi8VersionB' field", 12, r.sxi8VersionB);
        assertEquals("Wrong 'capabilities' field", 13, r.capabilities);
        assertEquals("Wrong 'max_smf' field", 17, r.max_smf);
        assertEquals("Wrong 'max_tmix' field", 1, r.max_tmix);
        assertEquals("Wrong 'max_sptfl' field", 5, r.max_sptfl);
        assertEquals("Wrong 'blen' field", 3600, r.blen);
        assertEquals("Wrong 'tunerFWVersionA' field", 14, r.tunerFWVersionA);
        assertEquals("Wrong 'tunerFWVersionB' field", 15, r.tunerFWVersionB);
        assertEquals("Wrong 'tunerFWVersionC' field", 16, r.tunerFWVersionC);
    }

    private static void checkImage(Audio.Image img) {
        assertEquals("Wrong image format", img.format, Audio.ImageFormat.SXM_IMAGE_JPEG);
        assertEquals("wrong image size", img.size.intValue(), 10);

        final Audio.ImageDesc limgdescr = img.desc;
        assertEquals("wrong image type", limgdescr.type, "type");
        assertEquals("wrong image module", limgdescr.module, "module");
        assertEquals("wrong image file", limgdescr.file, "file.file");
    }


    private static void checkCcLogoImage(Audio.CcLogoImage img) {
        assertEquals("wrong id", img.id, 1);
        assertEquals("wrong type", img.type, Audio.CclogoTypes.SXM_CCLOGO_SUPER_CATEGORY_TABLE);

        checkImage(img.img);
    }

    private static void checkBcatImage(Audio.BcatImage img) {
        assertEquals("wrong iType", img.iType, Audio.BCatImageType.LANDSCAPE);
        assertEquals("wrong iId", img.iId, 1);
        assertEquals("wrong iVer", img.iVer, 2);

        checkImage(img.img);
    }

    private static void checkTrackInfo(Audio.TrackInfo info) {
        assertEquals("Wrong state", Audio.PlaybackState.SXI_STREAM_PAUSED, info.state);
        assertEquals("Wrong duration", 1, info.duration);
        assertEquals("Wrong reserved", 2, info.reserved);
        assertEquals("Wrong reserved1", 3, info.reserved1);
        assertEquals("Wrong times", 4, info.times);
        assertEquals("Wrong tracks", 5, info.tracks);
        assertEquals("Wrong timer", 6, info.timer);
        assertEquals("Wrong timeb", 7, info.timeb);
    }

    private static void checkChannelAttrOverrides(Audio.Overrides o) {
        assertTrue("Wrong skipped", o.skipped);
        assertTrue("Wrong locked", o.locked);
        assertTrue("Wrong mature", o.mature);
        assertTrue("Wrong unsubscribed", o.unsubscribed);
        assertTrue("Wrong unrestricted", o.unrestricted);
    }

    private static void checkPg(Audio.WbmdProgram p) {
        assertEquals("Wrong 'mRef' field", 1, p.mRef.intValue());
        assertEquals("Wrong 'ipFlag' field", 3, p.ipFlag.intValue());
        assertEquals("Wrong 'nav' field", 4, p.nav.intValue());
        assertEquals("Wrong 'progTitle' field", "title", p.progTitle);
        assertEquals("Wrong 'progDesc' field", "description", p.progDesc);
        assertEquals("Wrong 'start' field", 5, p.start.intValue());
        assertEquals("Wrong 'duration' field", 6, p.duration.intValue());
        assertEquals("Wrong 'lang' field", "language", p.lang);
        assertEquals("Wrong 'league' field", 7, p.league.intValue());
        assertEquals("Wrong 'hTeam' field", 8, p.hTeam.intValue());
        assertEquals("Wrong 'vTeam' field", 9, p.vTeam.intValue());
        assertEquals("Wrong 'bias' field", 12, p.bias.intValue());
        assertEquals("Wrong 'promo' field", 10, p.promo.intValue());
        assertEquals("Wrong 'first' field", 11, p.first.intValue());
        assertEquals("Wrong 'keyword' array size", 3, p.keyword.length);
        assertEquals("Wrong 'keyword[0]'", "kw1", p.keyword[0]);
        assertEquals("Wrong 'keyword[1]'", "kw2", p.keyword[1]);
        assertEquals("Wrong 'keyword[2]'", "kw3", p.keyword[2]);
    }

    private void checkCut(Audio.WbmdCut c) {
        assertEquals(1, c.mRef.intValue());
        assertEquals(2, c.ipFlag.intValue());
        assertEquals(3, c.nav.intValue());
        assertEquals(4, c.pid.intValue());
        assertEquals("Song", c.song);
        assertEquals("Artist", c.artist);
        assertEquals(5, c.artistID.intValue());
        assertEquals("Album", c.album);
        assertEquals("Info", c.info);
        assertEquals("Score", c.score);
        assertEquals(7, c.promoKey.intValue());
    }

    private void checkSeg(Audio.WbmdSegment s) {
        assertEquals("Wrong 'mRef' field", 1, s.mRef.intValue());
        assertEquals("Wrong 'ipFlag' field", 3, s.ipFlag.intValue());
        assertEquals("Wrong 'nav' field", 4, s.nav.intValue());
        assertEquals("Wrong 'segTitle' field", "title", s.segTitle);
        assertEquals("Wrong 'segDesc' field", "description", s.segDesc);
        assertEquals("Wrong 'segArtistId' field", 5, s.segArtistId.intValue());
        assertEquals("Wrong 'keyword' array size", 3, s.keyword.length);
        assertEquals("Wrong 'keyword[0]'", "kw1", s.keyword[0]);
        assertEquals("Wrong 'keyword[1]'", "kw2", s.keyword[1]);
        assertEquals("Wrong 'keyword[2]'", "kw3", s.keyword[2]);
    }

    private static void checkGameInfoArray(Audio.GameInfo[] array, int expectedSize) {
        assertEquals("Wrong length", expectedSize, array.length);

        for(int i = 0; i < expectedSize; i++) {
            // Object with GameInfo
            Audio.GameInfo obj = array[i];
            checkPg(obj.gameInfo);
        }
    }

    private static void fillValidOverrides(Audio.Overrides o) {
        o.skipped = true;
        o.locked = true;
        o.mature = true;
        o.unsubscribed = true;
        o.unrestricted = true;
    }

    private static void fillInvalidOverrides(Audio.Overrides o) {
        o.skipped = true;
        o.locked = false;
        o.mature = true;
        o.unsubscribed = false;
        o.unrestricted = true;
    }

    public interface tuneSidUpDnTestRunner {
        public Audio.AtuReqStatus run(Audio s, Audio.TuneSidChanIn in)
                throws DlException;
    }

    public void generalTestTuneSidUpDn(tuneSidUpDnTestRunner runner) throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.TuneSidChanIn in = new Audio.TuneSidChanIn();
        //check for valid params
        in.id = 1;
        in.overrides = new Audio.Overrides();
        fillValidOverrides(in.overrides);
        Audio.AtuReqStatus err = runner.run(a, in);
        assertEquals("Wrong error code", Audio.AtuReqStatus.ATU_REQ_SUCCESS, err);
        //check for invalid id
        in.id = 8888;
        err = runner.run(a, in);
        assertEquals("Wrong error code", Audio.AtuReqStatus.ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);
        //check for invalid overrides
        in.id = 1;
        fillInvalidOverrides(in.overrides);
        err = runner.run(a, in);
        assertEquals("Wrong error code", Audio.AtuReqStatus.ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);
    }

    public void testTuneSidUp() throws DlException {
        generalTestTuneSidUpDn(new tuneSidUpDnTestRunner() {
            public Audio.AtuReqStatus run(Audio s, Audio.TuneSidChanIn in) throws DlException {
                return s.tuneSidUp(in);
            }
        });
    }

    public void testTuneSidUpBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TuneSidChanIn in = new Audio.TuneSidChanIn();
            Audio.AtuReqStatus err = a.tuneSidUp(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    public void testTuneSidDown() throws DlException {
        generalTestTuneSidUpDn(new tuneSidUpDnTestRunner() {
            public Audio.AtuReqStatus run(Audio s, Audio.TuneSidChanIn in) throws DlException {
                return s.tuneSidDown(in);
            }
        });
    }

    public void testTuneSidDownBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TuneSidChanIn in = new Audio.TuneSidChanIn();
            Audio.AtuReqStatus err = a.tuneSidDown(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests that Audio.extractRadioAll works fine.
     */
    public void testExtractRadioAll1() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.AudioRadioAllObject out = new Audio.AudioRadioAllObject();
        Audio.SXMError err = a.extractRadioAll(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        // display
        assertEquals(1, out.display.id.intValue());
        assertEquals("nameshort", out.display.names);
        assertEquals("namemedium", out.display.namem);
        assertEquals("namelong", out.display.namel);
        assertEquals(1, out.display.id.intValue());

        // radio
        checkRadio(out.radio);

        // signal
        checkSignal(out.signal);

        // subscription
        assertEquals(Audio.IndicationCode.IC_NOMINAL, out.subscription.code);
        assertEquals("id", out.subscription.idString);
        assertEquals(1, out.subscription.status);
        checkArray(out.subscription.ivsm_id, 5);
        assertEquals(7, out.subscription.extended_status);

        // Time
        assertEquals(1, out.time.year);
        assertEquals(2, out.time.mon);
        assertEquals(3, out.time.day);
        assertEquals(4, out.time.hour);
        assertEquals(5, out.time.min);

        // Event
        assertEquals(Audio.ModuleEventType.MODULE_EVENT_TYPE_OVERTEMP, out.event.eventType);
        assertEquals(2, out.event.eventTime);
        assertEquals("Wrong eventText", "eventText", out.event.eventText);

        // Module temperature
        assertTrue(out.modTempStatus.tempReadingChanged);
        assertEquals(Audio.ModTemperature.MOD_TEMP_ABOVE_WARNING_TRESHOLD, out.modTempStatus.tempStatus);
    }

    /**
     * Tests that attempt to call method of unreachable host throws DlException.
     */
    public void testExtractRadio() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Radio out = new Audio.Radio();
            Audio.SXMError err = a.extractRadio(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests that Audio.extractRadio works fine.
     */
    public void testExtractRadio1() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.Radio out = new Audio.Radio();
        Audio.SXMError err = a.extractRadio(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        // radio
        checkRadio(out);
    }

    public void testCsTrackMetaInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.CsCurTrackMetaInfo out = new Audio.CsCurTrackMetaInfo();
        Audio.SXMError err = a.csExtractCurTrackMetaInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null background", out.background);
        checkBcatImage(out.background);
        assertNotNull("Null logo", out.logo);
        checkCcLogoImage(out.logo);
        assertNotNull("Null pix", out.pix);
        checkPixImage(out.pix);

        assertNotNull("Null channelBas", out.c);
        assertEquals("Wrong error sid", 1, out.c.sid);
        assertEquals("Wrong error id", 2, out.c.id);
        assertEquals("Wrong error refcat", 3, out.c.refcat);
        assertNotNull("Null channelattr", out.c.attr);
        checkChannelAttr(out.c.attr);

        assertNotNull("Null record rrestriction", out.c.rr);
        checkRecordRestriction(out.c.rr);

        assertEquals("Wrong error names", "names", out.c.names);
        assertEquals("Wrong error namen", "namen", out.c.namem);
        assertEquals("Wrong error namel", "namel", out.c.namel);
        assertEquals("Wrong error cats", "cats", out.c.cats);
        assertEquals("Wrong error catm", "catm", out.c.catm);
        assertEquals("Wrong error catl", "catl", out.c.catl);

        assertNotNull("Null pad", out.p);
        checkPad(out.p);
    }

    public void testCsTrackMetaInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.CsCurTrackMetaInfo out = new Audio.CsCurTrackMetaInfo();
            Audio.SXMError err = a.csExtractCurTrackMetaInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    public void testCsGetOverrides() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Overrides out = new Audio.Overrides();
        Audio.CsReqStatusCode err = a.csGetOverrides(out);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_SUCCESS, err);

        assertTrue("Wrong error skipped", out.skipped);
        assertTrue("Wrong error locked", out.locked);
        assertTrue("Wrong error mature", out.mature);
        assertTrue("Wrong error unsubscribed", out.unsubscribed);
    }

    public void testCsGetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Overrides out = new Audio.Overrides();
            Audio.CsReqStatusCode err = a.csGetOverrides(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    public void testCsSetOverrides() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.Overrides overrides = new Audio.Overrides();

        fillInvalidOverrides(overrides);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, a.csSetOverrides(overrides));

        //Check for valid params
        fillValidOverrides(overrides);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_SUCCESS, a.csSetOverrides(overrides));
    }

    public void testCsSetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Overrides in = new Audio.Overrides();
            Audio.CsReqStatusCode err = a.csSetOverrides(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractContent
     */
    public void testExtractContent() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.ExtractContentIn in = new Audio.ExtractContentIn();
        Audio.AudioContentObject out = new Audio.AudioContentObject();

        // Check for invalid params
        in.sid = 1;
        in.pixNeeded = true;
        in.channelLogoNeeded = false;
        in.channelBackgroundNeeded = true;
        Audio.SXMError err = a.extractContent(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.sid = 5;
        in.pixNeeded = false;
        in.channelLogoNeeded = true;
        in.channelBackgroundNeeded = false;
        err = a.extractContent(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkAudioContent(out);
    }

    /**
     * Tests broken extractContent
     */
    public void testExtractContentBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.ExtractContentIn in = new Audio.ExtractContentIn();
            Audio.AudioContentObject out = new Audio.AudioContentObject();
            in.sid = 5;
            Audio.SXMError err = a.extractContent(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractChannelBrowse
     */
    public void testExtractChannelBrowse() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.ExtractChannelBrowseIn in = new Audio.ExtractChannelBrowseIn();
        Audio.AudioContentObject out = new Audio.AudioContentObject();

        //check for invalid browseType param
        in.browseType = Audio.ChanBrowseType.BROWSE_FIRST_CHAN_IN_PREV_CAT;
        in.chidOrSid = 2;
        in.catId = 3;
        in.overrides = new Audio.Overrides();
        fillValidOverrides(in.overrides);
        in.pixNeeded = false;
        in.channelLogoNeeded = true;
        in.channelBackgroundNeeded = false;
        Audio.SXMError err = a.extractChannelBrowse(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid chidOrSid param
        in.browseType = Audio.ChanBrowseType.BROWSE_BY_CHANID;
        in.chidOrSid = 20;
        in.catId = 3;
        fillValidOverrides(in.overrides);
        in.pixNeeded = false;
        in.channelLogoNeeded = true;
        in.channelBackgroundNeeded = false;
        err = a.extractChannelBrowse(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid catId param
        in.browseType = Audio.ChanBrowseType.BROWSE_BY_CHANID;
        in.chidOrSid = 2;
        in.catId = 30;
        fillValidOverrides(in.overrides);
        in.pixNeeded = false;
        in.channelLogoNeeded = true;
        in.channelBackgroundNeeded = false;
        err = a.extractChannelBrowse(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid overrides param
        in.browseType = Audio.ChanBrowseType.BROWSE_BY_CHANID;
        in.chidOrSid = 2;
        in.catId = 3;
        fillInvalidOverrides(in.overrides);
        in.pixNeeded = false;
        in.channelLogoNeeded = true;
        in.channelBackgroundNeeded = false;
        err = a.extractChannelBrowse(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid ...Needed params
        in.browseType = Audio.ChanBrowseType.BROWSE_BY_CHANID;
        in.chidOrSid = 2;
        in.catId = 3;
        fillValidOverrides(in.overrides);
        in.pixNeeded = true;
        in.channelLogoNeeded = false;
        in.channelBackgroundNeeded = true;
        err = a.extractChannelBrowse(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid out param
        in.browseType = Audio.ChanBrowseType.BROWSE_BY_CHANID;
        in.chidOrSid = 2;
        in.catId = 3;
        fillValidOverrides(in.overrides);
        in.pixNeeded = false;
        in.channelLogoNeeded = true;
        in.channelBackgroundNeeded = false;
        err = a.extractChannelBrowse(in, null);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.browseType = Audio.ChanBrowseType.BROWSE_BY_CHANID;
        in.chidOrSid = 2;
        in.catId = 3;
        fillValidOverrides(in.overrides);
        in.pixNeeded = false;
        in.channelLogoNeeded = true;
        in.channelBackgroundNeeded = false;
        err = a.extractChannelBrowse(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkAudioContent(out);
    }

    /**
     * Tests broken extractChannelBrowse
     */
    public void testExtractChannelBrowseBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.ExtractChannelBrowseIn in = new Audio.ExtractChannelBrowseIn();
            Audio.AudioContentObject out = new Audio.AudioContentObject();
            in.browseType = Audio.ChanBrowseType.BROWSE_BY_CHANID;
            Audio.SXMError err = a.extractChannelBrowse(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractChannel
     */
    public void testExtractChannel() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.ExtractContentIn in = new Audio.ExtractContentIn();
        Audio.AudioChannelObject out = new Audio.AudioChannelObject();

        // Check for invalid sid
        in.sid = 1;
        Audio.SXMError err = a.extractChannel(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for valid sid
        in.sid = 5;
        err = a.extractChannel(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkChannel(out.channel);
        checkCcLogoImage(out.logo);
        checkBcatImage(out.background);

    }

    /**
     * Tests broken extractChannel
     */
    public void testExtractChannelBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.ExtractContentIn in = new Audio.ExtractContentIn();
            Audio.AudioChannelObject out = new Audio.AudioChannelObject();
            in.sid = 5;
            Audio.SXMError err = a.extractChannel(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractCurPlaybackMetaInfo
     */
    public void testExtractCurPlaybackMetaInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.CurPlaybackMetaInfo out = new Audio.CurPlaybackMetaInfo();

        Audio.SXMError err = a.extractCurPlaybackMetaInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkTrackIdStatus(out.is);
        checkPad(out.p);
        checkChannel(out.c);
        checkPixImage(out.pix);
        checkBcatImage(out.background);
        checkCcLogoImage(out.logo);
    }

    /**
     * Tests broken extractCurPlaybackMetaInfo
     */
    public void testExtractCurPlaybackMetaInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.CurPlaybackMetaInfo out = new Audio.CurPlaybackMetaInfo();

            Audio.SXMError err = a.extractCurPlaybackMetaInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractCurPlaybackMetaInfo
     */
    public void testExtractCurPlaybackProgressInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.CurPlaybackProgressInfo out = new Audio.CurPlaybackProgressInfo();

        Audio.SXMError err = a.extractCurPlaybackProgressInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkTrackInfo(out.r);
    }

    /**
     * Tests broken ExtractCurPlaybackProgressInfo
     */
    public void testExtractCurPlaybackProgressInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.CurPlaybackProgressInfo out = new Audio.CurPlaybackProgressInfo();

            Audio.SXMError err = a.extractCurPlaybackProgressInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests irExtractIrList
     */
    public void testExtractIrList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.IrExtractListOut out = new Audio.IrExtractListOut();
        Audio.SXMError err = a.irExtractIrList(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong track number", 1, out.tracks.length);
        checkIrStoredTrackInfo(out.tracks[0]);
    }

    /**
     * Tests broken irExtractIrList
     */
    public void testExtractIrListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.IrExtractListOut out = new Audio.IrExtractListOut();
            Audio.SXMError err = a.irExtractIrList(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests ExtractIrChannel
     */
    public void testExtractIrChannel() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Channel out = new Audio.Channel();
        Audio.SXMError err = a.irExtractChannel(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        checkChannel(out);
    }

    /**
     * Tests broken irExtractList
     */
    public void testExtractIrChannelBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Channel out = new Audio.Channel();
            Audio.SXMError err = a.irExtractChannel(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests tmChannelUndefine
     */
    public void testTmChannelUndefine() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.TmReqStatusCode err = a.tmChannelUndefine();
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_SUCCESS, err);
    }

    /**
     * Tests broken tmChannelUndefine
     */
    public void testTmChannelUndefineBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TmReqStatusCode err = a.tmChannelUndefine();
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests tmChannelTune
     */
    public void testTmChannelTune() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.TmReqStatusCode err = a.tmChannelTune();
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_SUCCESS, err);
    }

    /**
     * Tests broken tmChannelTune
     */
    public void testTmChannelTuneBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
             Audio.TmReqStatusCode err = a.tmChannelTune();
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests tmExtractCurPlaybackMetaInfo
     */
    public void testTmExtractCurPlaybackMetaInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TmCurPlaybackMetaInfo out = new Audio.TmCurPlaybackMetaInfo();
        Audio.SXMError err = a.tmExtractCurPlaybackMetaInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkTrackIdStatus(out.is);
        checkPad(out.p);
        checkChannel(out.c);
        checkPixImage(out.pix);
        checkBcatImage(out.background);
        checkCcLogoImage(out.logo);

        checkCut(out.wbmdCutInfo);
        checkPg(out.wbmdProgInfo);
        checkSeg(out.wbmdSegInfo);
    }

    /**
     * Tests broken tmExtractCurPlaybackMetaInfo
     */
    public void testTmExtractCurPlaybackMetaInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TmCurPlaybackMetaInfo out = new Audio.TmCurPlaybackMetaInfo();
            Audio.SXMError err = a.tmExtractCurPlaybackMetaInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests tmExtractCurPlaybackProgressInfo
     */
    public void testTmExtractCurPlaybackProgressInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TmCurPlaybackProgressInfo out = new Audio.TmCurPlaybackProgressInfo();
        Audio.SXMError err = a.tmExtractCurPlaybackProgressInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkTrackInfo(out.r);
    }

    /**
     * Tests broken tmExtractCurPlaybackProgressInfo
     */
    public void testTmExtractCurPlaybackProgressInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TmCurPlaybackProgressInfo out = new Audio.TmCurPlaybackProgressInfo();
            Audio.SXMError err = a.tmExtractCurPlaybackProgressInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests tmGetOverrides
     */
    public void testTmGetOverrides() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Overrides out = new Audio.Overrides();

        Audio.TmReqStatusCode err = a.tmGetOverrides(out);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_SUCCESS, err);
        checkChannelAttrOverrides(out);
    }

    /**
     * Tests broken tmGetOverrides
     */
    public void testTmGetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Overrides out = new Audio.Overrides();
            Audio.TmReqStatusCode err = a.tmGetOverrides(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests tmSetOverrides
     */
    public void testTmSetOverrides() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);


        //Check for missed overrides
        Audio.Overrides in = null;
        Audio.TmReqStatusCode err = a.tmSetOverrides(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        in = new Audio.Overrides();
        fillValidOverrides(in);
        err = a.tmSetOverrides(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_SUCCESS, err);

        //Check for invalid overrides
        fillInvalidOverrides(in);
        err = a.tmSetOverrides(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);
    }

    /**
     * Tests broken tmSetOverrides
     */
    public void testTmSetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Overrides in = new Audio.Overrides();

            Audio.TmReqStatusCode err = a.tmSetOverrides(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests sfExtractEventList
     */
    public void testSfExtractEventList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SfExtractEventListIn in = new Audio.SfExtractEventListIn();
        Audio.SfExtractEventListOut out = new Audio.SfExtractEventListOut();


        //Check invalid eventType
        in.eventType = Audio.SfEventExtractQualifier.FLASH_EVENT_NEW;

        Audio.SXMError err = a.sfExtractEventList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check valid eventType
        in.eventType = Audio.SfEventExtractQualifier.FLASH_EVENT_PLAYED;

        err = a.sfExtractEventList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null eventList", out.eventList);
        assertEquals("Wrong length", 1, out.eventList.length);

        assertEquals("Wrong status", Audio.FlashEventStatus.SPORTS_FLASH_EVENT_EXPIRED, out.eventList[0].status);
        assertEquals("Wrong sid", 2, out.eventList[0].sid);
        assertEquals("Wrong cutMref", 10, out.eventList[0].cutMref);
        assertEquals("Wrong eventid", 7, out.eventList[0].eventid);
        assertEquals("Wrong eventdata", 8, out.eventList[0].eventdata);
    }

    /**
     * Tests broken sfExtractEventList
     */
    public void testSfExtractEventListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SfExtractEventListIn in = new Audio.SfExtractEventListIn();
            Audio.SfExtractEventListOut out = new Audio.SfExtractEventListOut();
            Audio.SXMError err = a.sfExtractEventList(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests sfExtractCurPlaybackMetaInfo
     */
    public void testSfExtractCurPlaybackMetaInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SfCurPlaybackMetaInfo out = new Audio.SfCurPlaybackMetaInfo();

        Audio.SXMError err = a.sfExtractCurPlaybackMetaInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        checkTrackIdStatus(out.is);
        checkPad(out.p);
        checkChannel(out.c);
        checkPixImage(out.pix);
        checkBcatImage(out.background);
        checkCcLogoImage(out.logo);
    }

    /**
     * Tests broken sfExtractCurPlaybackMetaInfo
     */
    public void testSfExtractCurPlaybackMetaInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SfCurPlaybackMetaInfo out = new Audio.SfCurPlaybackMetaInfo();
            Audio.SXMError err = a.sfExtractCurPlaybackMetaInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests sfExtractCurPlaybackProgressInfo
     */
    public void testSfExtractCurPlaybackProgressInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SfCurPlaybackProgressInfo out = new Audio.SfCurPlaybackProgressInfo();

        Audio.SXMError err = a.sfExtractCurPlaybackProgressInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        checkTrackInfo(out.r);
    }

    /**
     * Tests broken sfExtractCurPlaybackProgressInfo
     */
    public void testSfExtractCurPlaybackProgressInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SfCurPlaybackProgressInfo out = new Audio.SfCurPlaybackProgressInfo();
            Audio.SXMError err = a.sfExtractCurPlaybackProgressInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests amtGetPrevActiveMode
     */
    public void testAmtGetPrevActiveMode() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.AMTGetActiveModeOut out = new Audio.AMTGetActiveModeOut();
        Audio.SXMError err = a.amtGetPrevActiveMode(out);

        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null mode", out.mode);
        assertEquals("Wrong mode", Audio.CurrentAudioMode.AUDIO_MODE_INDETERMINATE, out.mode);
    }

    /**
     * Tests broken amtGetPrevActiveMode
     */
    public void testAmtGetPrevActiveModeBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.AMTGetActiveModeOut out = new Audio.AMTGetActiveModeOut();
        try {
            Audio.SXMError err = a.amtGetPrevActiveMode(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractSubscription
     */
    public void testExtractSubscription() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Subscription out = new Audio.Subscription();
        Audio.SXMError err = a.extractSubscription(out);

        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong code", Audio.IndicationCode.IC_ADD_UPDATE, out.code);
        assertEquals("Wrong idString", "id", out.idString);
        assertEquals("Wrong status", 2, out.status);
        checkArray(out.ivsm_id, 5);
        assertEquals("Wrong extended_status", 7, out.extended_status);
    }

    /**
     * Tests broken extractSubscription
     */
    public void testExtractSubscriptionBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.Subscription out = new Audio.Subscription();
        try {
            Audio.SXMError err = a.extractSubscription(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractSignal
     */
    public void testExtractSignal() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.Signal out = new Audio.Signal();

        Audio.SXMError err = a.extractSignal(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkSignal(out);
    }

    /**
     * Tests broken extractSignal
     */
    public void testExtractSignalBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.Signal out = new Audio.Signal();
        try {
            Audio.SXMError err = a.extractSignal(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractEvent
     */
    public void testExtractEvent() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.Event out = new Audio.Event();

        Audio.SXMError err = a.extractEvent(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertEquals(Audio.ModuleEventType.MODULE_EVENT_TYPE_OVERTEMP, out.eventType);
        assertEquals(2, out.eventTime);
        assertEquals("Wrong eventText", "eventText", out.eventText);
    }

    /**
     * Tests broken extractEvent
     */
    public void testExtractEventBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.Event out = new Audio.Event();
        try {
            Audio.SXMError err = a.extractEvent(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests tmExtractIrList
     */
    public void testTmExtractIrList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.IrExtractListOut out = new Audio.IrExtractListOut();
        Audio.SXMError err = a.tmExtractIrList(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong track number", 1, out.tracks.length);
        checkIrStoredTrackInfo(out.tracks[0]);
    }

    /**
     * Tests broken tmExtractIrList
     */
    public void testTmExtractIrListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.IrExtractListOut out = new Audio.IrExtractListOut();
            Audio.SXMError err = a.tmExtractIrList(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Check audio start with non-default params
     */
    public void testAudioStartParams() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.AudioStopParams stopParams = new Audio.AudioStopParams();
        stopParams.pdMode = Audio.PowerDownMode.POWER_MODE_DOWN;
        Audio.SXMError err = a.stop(stopParams);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        Audio.AudioStartParams startParams = new Audio.AudioStartParams();
        startParams.dbgLvl = -10;
        err = a.start(startParams);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);//expected ERR_PARAM for non-default params
    }

    /**
     * Tests seekDefine
     */
    public void testSeekDefine() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SeekMonDefParam in = new Audio.SeekMonDefParam();
        //check for invalid monid
        in.monId = 2;
        in.monTmi = Audio.SeekMonTmiEnum.SEEK_MON_TMI_ARTIST_ID;
        in.monValuesList = int_valid;
        Audio.SXMError err = a.seekDefine(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid monTmi
        in.monTmi = Audio.SeekMonTmiEnum.SEEK_MON_TMI_LEAGUE_BCAST_ID;
        in.monId = 1;
        err = a.seekDefine(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid size monValueList
        in.monTmi = Audio.SeekMonTmiEnum.SEEK_MON_TMI_ARTIST_ID;
        in.monValuesList = int_invalid_size;
        err = a.seekDefine(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid monValueList
        in.monValuesList = int_invalid;
        err = a.seekDefine(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for valid param
        in.monValuesList = int_valid;
        err = a.seekDefine(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken seekDefine
     */
    public void testSeekDefineBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SeekMonDefParam in = new Audio.SeekMonDefParam();
            Audio.SXMError err = a.seekDefine(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests setCategory
     */
    public void testSetCategory() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.AudioUserCategory in = new Audio.AudioUserCategory();
        in.catId = 1;
        in.catl = "category";

        //Check for missed sids
        Audio.SXMError err = a.setCategory(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid sids size
        in.sids = int_invalid_size;
        err = a.setCategory(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid sids
        in.sids = int_invalid;
        err = a.setCategory(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid catl
        in.catl = "test";
        in.sids = int_valid;
        err = a.setCategory(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid catId
        in.catId = 5;
        in.catl = "category";
        err = a.setCategory(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for valid param
        in.catId = 1;
        in.catl = "category";
        in.sids = int_valid;
        err = a.setCategory(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken setCategory
     */
    public void testSetCategoryBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.AudioUserCategory in = new Audio.AudioUserCategory();
            Audio.SXMError err = a.setCategory(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests getCategory
     */
    public void testGetCategory() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.AudioGetUserCategoryParam in = new Audio.AudioGetUserCategoryParam();
        in.catId = 1;
        Audio.AudioUserCategory out = new Audio.AudioUserCategory();

        //Check for output NULL
        Audio.SXMError err = a.getCategory(in, null);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid catId
        in.catId = 5;
        err = a.getCategory(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for valid param
        in.catId = 1;
        err = a.getCategory(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertEquals("Wrong catId", 1, out.catId);
        assertNotNull("Null catl", out.catl);
        assertEquals("Wrong catl", "category", out.catl);
        assertNotNull("Null sids", out.sids);
        assertTrue(checkArray(out.sids, 3));
    }

    /**
     * Tests broken getCategory
     */
    public void testGetCategoryBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.AudioGetUserCategoryParam in = new Audio.AudioGetUserCategoryParam();
            in.catId = 1;
            Audio.AudioUserCategory out = new Audio.AudioUserCategory();
            Audio.SXMError err = a.getCategory(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests that GetOverrides works fine
     */
    public void testGetOverrides() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.Overrides out = new Audio.Overrides();
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, a.getOverrides(out));
        checkChannelAttrOverrides(out);
    }

    /**
     * Tests GetOverrides with broken server
     */
    public void testGetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        Audio.Overrides out = new Audio.Overrides();
        assertNotNull("Null Audio", a);
        try {
            Audio.SXMError err = a.getOverrides(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests that SetOverrides works fine
     */
    public void testSetOverrides() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.Overrides overrides = new Audio.Overrides();

        fillInvalidOverrides(overrides);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, a.setOverrides(overrides));

        //Check for valid params
        fillValidOverrides(overrides);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, a.setOverrides(overrides));
    }

    /**
     * Tests setOverrides with broken server
     */
    public void testSetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        Audio.Overrides in = new Audio.Overrides();
        assertNotNull("Null Audio", a);
        try {
            Audio.SXMError err = a.setOverrides(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests that getValidSids works fine
     */
    public void testGetValidSids() throws DlException {
        Audio a = getAudio();
        Audio.ChannelList in = new Audio.ChannelList();
        Audio.ChannelList out = new Audio.ChannelList();

        //Check for empty output param
        in.sids = int_valid;
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, a.getValidSids(in, null));

        //Check for invalid sids
        in.sids = int_invalid;
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, a.getValidSids(in, out));

        //Check for invalid sids size
        in.sids = int_invalid_size;
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, a.getValidSids(in, out));

        //Check for valid sids
        in.sids = int_valid;
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, a.getValidSids(in, out));
        assertTrue("Wrong error data", checkArray(out.sids, 3));
    }

    /**
     * Tests getValidSids with broken server
     */
    public void testGetValidSidsBroken() throws DlException {
        Audio a = getBrokenAudio();
        Audio.ChannelList in = new Audio.ChannelList();
        Audio.ChannelList out = new Audio.ChannelList();
        assertNotNull("Null Audio", a);
        try {
            Audio.SXMError err = a.getValidSids(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests that checkOverrides works fine
     */
    public void testCheckOverrides() throws DlException {
        Audio a = getAudio();
        Audio.ChannelAttr in_valid = new Audio.ChannelAttr();
        Audio.ChannelAttr in_invalid = new Audio.ChannelAttr();
        Audio.ChannelAttr out = new Audio.ChannelAttr();

        //Check for empty output param
        in_valid.freetoair = true;
        in_valid.skipped = true;
        in_valid.locked = true;
        in_valid.mature = true;
        in_valid.unsubscribed = true;
        in_valid.unavailable = true;
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, a.checkOverrides(in_valid, null));

        //Check for invalid attr
        in_invalid.freetoair = false;
        in_invalid.skipped = false;
        in_invalid.locked = false;
        in_invalid.mature = false;
        in_invalid.unsubscribed = false;
        in_invalid.unavailable = false;
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, a.checkOverrides(in_invalid, out));

        //Check for valid attr
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, a.checkOverrides(in_valid, out));
        checkChannelAttr(out);
    }

    /**
     * Tests checkOverrides with broken server
     */
    public void testCheckOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        Audio.ChannelAttr in = new Audio.ChannelAttr();
        Audio.ChannelAttr out = new Audio.ChannelAttr();
        assertNotNull("Null Audio", a);
        try {
            Audio.SXMError err = a.checkOverrides(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Check there is EvtAudioStatus event in "audio" event stream.
     */
    public void testEvtAudioStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioStatus.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioStatus);

        Audio.EvtAudioStatus event = (Audio.EvtAudioStatus)e;

        assertEquals(Audio.StatusCode.SXE_STARTED, event.getData().code);
        assertNotNull("Null audioErrno", event.getData().audioErrno);
        assertNotNull("Null audioStart", event.getData().audioErrno.audioStart);
        assertEquals(Audio.SXMError.SXM_ERR_OTHER, event.getData().audioErrno.audioStart.code);
        assertEquals(Audio.AudioStartComponent.SXM_AUDIO_STC_CCLOGO, event.getData().audioErrno.audioStart.component);
        assertEquals(Audio.SXMError.SXM_ERR_NO_STATES, event.getData().err);
    }

    /**
     * Check there is EvtAudioCritical event in "audio" event stream.
     */
    public void testEvtAudioCritical0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioCritical.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioCritical.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioCritical);

        Audio.EvtAudioCritical event = (Audio.EvtAudioCritical)e;

        assertEquals(Audio.SXMError.SXM_ERR_MOD_RECONFIGURATION, event.getData().err);
        assertNotNull("Null evt", event.getData().evt);
        assertEquals(Audio.ModuleEventType.MODULE_EVENT_TYPE_OVERTEMP, event.getData().evt.eventType);
        assertEquals(99, event.getData().evt.eventTime);
        assertEquals("Wrong eventText", "eventText", event.getData().evt.eventText);
    }

    /**
     * Check there is EvtAudioTm event in "audio" event stream.
     */
    public void testEvtAudioTm0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioTm.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioTm.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioTm);

        Audio.EvtAudioTm event = (Audio.EvtAudioTm)e;

        assertEquals(Audio.TMEventType.TM_PLAYBACK_INFO, event.getData().type);
        assertEquals(Audio.TmCallbackDetail.TM_LIVE_SUCCESS, event.getData().detail);
        assertEquals(2, event.getData().curNumOfEntries.intValue());
    }

    public void testTuneSid() throws DlException {
        generalTestTuneSidUpDn(new tuneSidUpDnTestRunner() {
            public Audio.AtuReqStatus run(Audio s, Audio.TuneSidChanIn in) throws DlException {
                return s.tuneSid(in);
            }
        });
    }

    public void testTuneSidBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TuneSidChanIn in = new Audio.TuneSidChanIn();
            Audio.AtuReqStatus err = a.tuneSid(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    public void testTuneChan() throws DlException {
        generalTestTuneSidUpDn(new tuneSidUpDnTestRunner() {
            public Audio.AtuReqStatus run(Audio s, Audio.TuneSidChanIn in) throws DlException {
                return s.tuneChan(in);
            }
        });
    }

    public void testTuneChanBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TuneSidChanIn in = new Audio.TuneSidChanIn();
            Audio.AtuReqStatus err = a.tuneChan(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    public void testTuneChanUp() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.TuneChanUpDnIn in = new Audio.TuneChanUpDnIn();
        //check for valid params
        in.id = 1;
        in.catID = 2;
        in.overrides = new Audio.Overrides();
        fillValidOverrides(in.overrides);
        Audio.AtuReqStatus err = a.tuneChanUp(in);
        assertEquals("Wrong error code", Audio.AtuReqStatus.ATU_REQ_SUCCESS, err);
        //check for invalid id
        in.id = 8888;
        in.catID = 2;
        err = a.tuneChanUp(in);
        assertEquals("Wrong error code", Audio.AtuReqStatus.ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);
        //check for invalid CatId
        in.id = 1;
        in.catID = 1;
        err = a.tuneChanUp(in);
        assertEquals("Wrong error code", Audio.AtuReqStatus.ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);
        //check for invalid overrides
        in.id = 1;
        in.catID = 2;
        fillInvalidOverrides(in.overrides);
        err = a.tuneChanUp(in);
        assertEquals("Wrong error code", Audio.AtuReqStatus.ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);
    }

    public void testTuneChanUpBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TuneChanUpDnIn in = new Audio.TuneChanUpDnIn();
            Audio.AtuReqStatus err = a.tuneChanUp(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    public void testTuneChanDn() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.TuneChanUpDnIn in = new Audio.TuneChanUpDnIn();
        //check for valid params
        in.id = 1;
        in.catID = 2;
        in.overrides = new Audio.Overrides();
        fillValidOverrides(in.overrides);
        Audio.AtuReqStatus err = a.tuneChanDn(in);
        assertEquals("Wrong error code", Audio.AtuReqStatus.ATU_REQ_SUCCESS, err);
        //check for invalid id
        in.id = 8888;
        in.catID = 2;
        err = a.tuneChanDn(in);
        assertEquals("Wrong error code", Audio.AtuReqStatus.ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);
        //check for invalid CatId
        in.id = 1;
        in.catID = 1;
        err = a.tuneChanDn(in);
        assertEquals("Wrong error code", Audio.AtuReqStatus.ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);
        //check for invalid overrides
        in.id = 1;
        in.catID = 2;
        fillInvalidOverrides(in.overrides);
        err = a.tuneChanDn(in);
        assertEquals("Wrong error code", Audio.AtuReqStatus.ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);
    }

    public void testTuneChanDnBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TuneChanUpDnIn in = new Audio.TuneChanUpDnIn();
            Audio.AtuReqStatus err = a.tuneChanDn(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }
    
    /**
     * Tests tmChannelDefine
     */
    public void testTmChannelDefine() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TmChannelDefine in = new Audio.TmChannelDefine();
        Audio.TmChannelDefineOut out = new Audio.TmChannelDefineOut();

        //Check for null sidList
        in.sidList = null;
        Audio.TmReqStatusCode err = a.tmChannelDefine(in, out);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid params
        in.sidList = int_valid;

        err = a.tmChannelDefine(in, out);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_SUCCESS, err);
        assertNotNull("Null array", out.remSidList);
        assertTrue("Wrong remSidList", checkArray(out.remSidList, 3));
    }

    /**
     * Tests broken tmChannelDefine
     */
    public void testTmChannelDefineBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TmChannelDefine in = new Audio.TmChannelDefine();
            Audio.TmChannelDefineOut out = new Audio.TmChannelDefineOut();

            Audio.TmReqStatusCode err = a.tmChannelDefine(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

}
