package com.siriusxm.dlapiunittests.gen7;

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
        assertNotNull("Null signal aim1", obj.aim1);
        assertEquals(++i, obj.aim1);
        assertNotNull("Null signal aim2", obj.aim2);
        assertEquals(++i, obj.aim2);
        assertNotNull("Null signal bitrate", obj.bitrate);
        assertEquals(++i, obj.bitrate);
        assertNotNull("Null signal audio_presence", obj.audio_presence);
        assertEquals(true, obj.audio_presence.booleanValue());

        checkSignalQuality(obj.quality);
        checkOverlayQuality(obj.overlay_quality);

    }
	
	private static void checkRadio(Audio.Radio r) {
        assertNotNull("Null radio", r);
        
        assertTrue(checkArray(r.type, 3));
        assertTrue(checkArray(r.hw_rev, 3));
        assertTrue(checkArray(r.sw_rev, 3));
        assertTrue(checkArray(r.bb_rev, 3));
        assertTrue(checkArray(r.hdec_rev, 3));
        assertTrue(checkArray(r.rf_rev, 3));
        assertTrue(checkArray(r.spl_rev, 3));
        assertTrue(r.cap.slave);
        assertTrue(r.cap.extended);
        assertTrue(r.cap.recording);
        assertTrue(r.cap.ir);
        assertTrue(r.cap.advIR);
        assertTrue(r.cap.expSmartFavs);
        assertTrue(r.cap.ipAuth);
        assertEquals(0x7f, r.cap.rawValue);
        assertEquals(5, r.max_twnow);
        assertEquals("Wrong 'max_smf' field", 17, r.max_smf);
        assertEquals("Wrong 'max_tmix' field", 10, r.max_tmix);
        assertEquals("Wrong 'max_sptfl' field", 5, r.max_sptfl);
        assertEquals("Wrong 'blen' field", 3600, r.blen);

    }
	
	private static void checkIgsImage(Audio.IgsImage img) {
        assertEquals("Wrong igs image class", img.imageClass, Audio.IgsImageClass.SXM_IMAGE_CATEGORY);
        final Audio.IgsImageId imgid = img.imageID;
        assertEquals("wrong reference id", imgid.ref_id, 1);
        assertEquals("wrong sequence number", imgid.seq_num.intValue(), 2);
        assertEquals("wrong revision number", imgid.rev_num.intValue(), 3);
        assertEquals("wrong sxmClass", imgid.sxmClass, Audio.IgsImageClass.SXM_IMAGE_CHANNEL);
        assertEquals("wrong image type", imgid.type, Audio.ImageType.SXM_IGS_SECONDARY);
        
        final Audio.Image limg = img.img;
        assertEquals("Wrong igs image format", limg.format, Audio.ImageFormat.SXM_IMAGE_JPEG);
        assertEquals("wrong igs image size", limg.size.intValue(), 10);
        
        final Audio.ImageDesc limgdescr = limg.desc;
        assertEquals("wrong igs image type", limgdescr.type, "type");
        assertEquals("wrong igs image module", limgdescr.module, "module");
        assertEquals("wrong igs image file", limgdescr.file, "file.file");
    }

	    private static void checkEpgProgramm(Audio.EPGProgram epg) {
        assertEquals("Wrong sid", 1, epg.sid);
        assertNotNull("Null time", epg.start_time);
        Audio.Time t = epg.start_time;
        assertEquals("Wrong day", 15, t.day);
        assertEquals("Wrong hour", 10, t.hour);
        assertEquals("Wrong min", 11, t.min);
        assertEquals("Wrong mon", 1, t.mon);
        assertEquals("Wrong year", 2018, t.year);
        assertEquals("Wrong duration", 3, epg.duration);
        assertEquals("Wrong series_id", 4, epg.series_id);
        assertEquals("Wrong program_id", 5, epg.program_id);
        assertNotNull("Null flags", epg.flags);
        assertEquals("Wrong featured", new Boolean(true), epg.flags.featured);
        assertEquals("Wrong highlighted", new Boolean(false), epg.flags.highlighted);
        assertEquals("Wrong live", new Boolean(true), epg.flags.live);
        assertEquals("Wrong new_this", new Boolean(false), epg.flags.new_this);
        assertEquals("Wrong eRecordingOption", Audio.EpgRecordingOption.EPG_PROGRAM_RECORD_RESTRICTED, epg.eRecordingOption);
        assertEquals("Wrong spname", "spname", epg.spname);
        assertEquals("Wrong lpname", "lpname", epg.lpname);
        assertEquals("Wrong sdesc", "sdesc", epg.sdesc);
        assertEquals("Wrong pdesc", "pdesc", epg.pdesc);
        assertEquals("Wrong original_air_date", 6, epg.original_air_date);
        assertNotNull("Null array", epg.topic);
        assertTrue("Wrong error topic", checkArray(epg.topic, 2));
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
	
    private static void checkReplay(Audio.Replay r) {
        assertEquals("Wrong state", 1, r.state);
        assertEquals("Wrong position", 2, r.position);
        assertEquals("Wrong id", 3, r.id);
        assertEquals("Wrong duration", 4, r.duration);
        assertEquals("Wrong times", 5, r.times);
        assertEquals("Wrong tracks", 6, r.tracks);
        assertEquals("Wrong timer", 7, r.timer);
        assertEquals("Wrong timeb", 8, r.timeb);
    }
	
	    private static void checkOverrides(Audio.Overrides o) {
        assertTrue("Wrong freetoair", o.freetoair);
        assertTrue("Wrong skipped", o.skipped);
        assertTrue("Wrong locked", o.locked);
        assertTrue("Wrong mature", o.mature);
        assertTrue("Wrong unsubscribed", o.unsubscribed);
        assertTrue("Wrong unrestricted", o.unrestricted);
    }
	
	    private static void checkGameInfoArray(Audio.GameInfo[] array, int expectedSize) {
        assertEquals("Wrong length", expectedSize, array.length);

        for(int i = 0; i < expectedSize; i++) {
            // Object with GameInfo
            Audio.GameInfo obj = array[i];

            assertEquals("Wrong sid", 1, obj.sid.intValue());
            assertEquals("Wrong chanID", 2, obj.chanID.intValue());
            assertEquals("Wrong sportsTeamBroadcastBias", Audio.SportsBias.SPORTS_BIAS_HOME, obj.sportsTeamBroadcastBias);
            assertNotNull("Null", obj.sportsTeamBroadcastIds);
            assertTrue("Wrong sportsTeamBroadcastIds", checkArray(obj.sportsTeamBroadcastIds, 3));
        }
    }
	    
	    private static void checkTrackIdStatus(Audio.TrackIdStatus status) {
	        assertEquals("Wrong id", 1, status.id);
	        assertEquals("Wrong status", 2, status.status);
	    }
	
	    private static void fillValidOverrides(Audio.Overrides o) {
        o.freetoair = true;
        o.skipped = true;
        o.locked = true;
        o.mature = true;
        o.unsubscribed = true;
        o.unrestricted = true;
    }
	
	private static void fillInvalidOverrides(Audio.Overrides o) {
        o.freetoair = false;
        o.skipped = true;
        o.locked = false;
        o.mature = true;
        o.unsubscribed = false;
        o.unrestricted = true;
    }
	
    private static void checkChannelAttr(Audio.ChannelAttr ca) {
        assertTrue("Wrong freetoair", ca.freetoair);
        assertTrue("Wrong skipped", ca.skipped);
        assertTrue("Wrong locked", ca.locked);
        assertTrue("Wrong mature", ca.mature);
        assertTrue("Wrong unsubscribed", ca.unsubscribed);
        assertTrue("Wrong unavailable", ca.unavailable);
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

    private static void checkLaPad(Audio.LaPad p) {
        assertEquals("Wrong pid", 1, p.pid);
        assertNotNull("Null PadMeta", p.padmeta);
        checkPadMeta(p.padmeta);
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
	
	private static void checkAudioContent(Audio.AudioContentObject c) {
        assertNotNull("Null channel", c.channel);
        assertNotNull("Null Audio channel obj", c.channel.channel);
        checkChannel(c.channel.channel);
        assertNotNull("Null img", c.channel.logo);
        checkIgsImage(c.channel.logo);
        assertNotNull("Null background", c.channel.background);
        checkIgsImage(c.channel.background);

        assertNotNull("Null pad", c.pad);
        checkPad(c.pad);
        assertNotNull("Null lapad", c.lapad);
        checkLaPad(c.lapad);
        assertNotNull("Null pix", c.pix);
        checkPixImage(c.pix);
        assertNotNull("Null program", c.program);
        checkEpgProgramm(c.program);
    }

    /**
     * Tests ExtractCurIrBufferInfo
     */
    public void testExtractCurIrBufferInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.ReplayInfo out = new Audio.ReplayInfo();
        Audio.SXMError err = a.irExtractCurIrBufferInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", 1, out.state);
        assertEquals("Wrong data", 2, out.buffer);
    }

    /**
     * Tests broken ExtractCurIrBufferInfo
     */
    public void testExtractCurIrBufferInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.ReplayInfo out = new Audio.ReplayInfo();
            Audio.SXMError err = a.irExtractCurIrBufferInfo(out);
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
        assertEquals(1, out.subscription.status);
        assertEquals("id", out.subscription.id);
        assertEquals(2, out.subscription.reason);
        assertEquals(3, out.subscription.day);
        assertEquals(4, out.subscription.month);
        assertEquals(5, out.subscription.year);
        assertEquals("text", out.subscription.text);
        assertEquals("phone", out.subscription.phone);
        assertEquals(6, out.subscription.ivsm_id);
        assertEquals(7, out.subscription.extended_status);

        // Time
        assertEquals(1, out.time.year);
        assertEquals(2, out.time.mon);
        assertEquals(3, out.time.day);
        assertEquals(4, out.time.hour);
        assertEquals(5, out.time.min);

        // Event
        assertEquals(1, out.event.code);
        assertTrue(checkArray(out.event.data, 10));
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
        checkIgsImage(out.background);
        assertNotNull("Null logo", out.logo);
        checkIgsImage(out.logo);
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

        assertNotNull("Null program", out.program);
        checkEpgProgramm(out.program);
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

        assertTrue("Wrong error freetoair", out.freetoair);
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

        Audio.Overrides in = new Audio.Overrides();
        in.freetoair = true;
        in.skipped = true;
        in.locked = true;
        in.mature = true;
        in.unsubscribed = true;
        in.unrestricted = true;
        Audio.CsReqStatusCode err = a.csSetOverrides(in);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_SUCCESS, err);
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
        in.programNeeded = false;
        in.pixNeeded = true;
        in.channelLogoNeeded = false;
        in.channelBackgroundNeeded = true;
        Audio.SXMError err = a.extractContent(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.sid = 5;
        in.programNeeded = true;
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
        in.programNeeded = true;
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
        in.programNeeded = true;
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
        in.programNeeded = true;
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
        in.programNeeded = true;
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
        in.programNeeded = false;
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
        in.programNeeded = true;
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
        in.programNeeded = true;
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
        checkIgsImage(out.logo);
        checkIgsImage(out.background);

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
        checkIgsImage(out.background);
        checkIgsImage(out.logo);
        checkEpgProgramm(out.program);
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

        checkReplay(out.r);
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

        Audio.IrExtractListIn in = new Audio.IrExtractListIn();
        in.startEntry = Audio.IrListEntrySpecifierLocation.NEWEST;
        in.getDirection = Audio.IrListSpecifierDirection.TOWARD_NEWEST_FROM_PLAYBACK_ID;
        Audio.IrExtractListOut out = new Audio.IrExtractListOut();
        Audio.SXMError err = a.irExtractIrList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong track number", 1, out.tracks.length);
    }

    /**
     * Tests broken irExtractIrList
     */
    public void testExtractIrListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.IrExtractListIn in = new Audio.IrExtractListIn();
            in.startEntry = Audio.IrListEntrySpecifierLocation.NEWEST;
            in.getDirection = Audio.IrListSpecifierDirection.TOWARD_NEWEST_FROM_PLAYBACK_ID;
            Audio.IrExtractListOut out = new Audio.IrExtractListOut();
            Audio.SXMError err = a.irExtractIrList(in, out);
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

        Audio.IrCurChannelInfo out = new Audio.IrCurChannelInfo();
        Audio.SXMError err = a.irExtractChannel(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", 1, out.irChannelObj.channel.id);
    }

    /**
     * Tests broken irExtractList
     */
    public void testExtractIrChannelBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.IrCurChannelInfo out = new Audio.IrCurChannelInfo();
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

        Audio.TmChannelUndefine in = new Audio.TmChannelUndefine();

        //Check for invalid tmChNumber
        in.tmChNumber = 0;

        Audio.TmReqStatusCode err = a.tmChannelUndefine(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid patams
        in.tmChNumber = 5;

        err = a.tmChannelUndefine(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_SUCCESS, err);
    }

    /**
     * Tests broken tmChannelUndefine
     */
    public void testTmChannelUndefineBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TmChannelUndefine in = new Audio.TmChannelUndefine();

            Audio.TmReqStatusCode err = a.tmChannelUndefine(in);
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

        Audio.TmChannelTune in = new Audio.TmChannelTune();

        //Check for invalid tmChNumber
        in.tmChNumber = 0;

        Audio.TmReqStatusCode err = a.tmChannelTune(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid patams
        in.tmChNumber = 5;

        err = a.tmChannelTune(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_SUCCESS, err);
    }

    /**
     * Tests broken tmChannelTune
     */
    public void testTmChannelTuneBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TmChannelTune in = new Audio.TmChannelTune();

            Audio.TmReqStatusCode err = a.tmChannelTune(in);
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
        checkIgsImage(out.background);
        checkIgsImage(out.logo);
        checkEpgProgramm(out.program);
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

        checkReplay(out.r);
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

        Audio.OverridesIn in = new Audio.OverridesIn();
        Audio.OverrideObject out = new Audio.OverrideObject();

        //Check for invalid chnum
        in.chnum = 0;
        Audio.TmReqStatusCode err = a.tmGetOverrides(in, out);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid chnum
        in.chnum = 3;
        err = a.tmGetOverrides(in, out);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_SUCCESS, err);

        assertEquals("Wrong chnum", 4, out.chnum);
        checkOverrides(out.overrides);
    }

    /**
     * Tests broken tmGetOverrides
     */
    public void testTmGetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.OverridesIn in = new Audio.OverridesIn();
            Audio.OverrideObject out = new Audio.OverrideObject();

            Audio.TmReqStatusCode err = a.tmGetOverrides(in, out);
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

        Audio.Overrides valid_overrides = new Audio.Overrides();
        valid_overrides.freetoair = true;
        valid_overrides.skipped = true;
        valid_overrides.locked = true;
        valid_overrides.mature = true;
        valid_overrides.unsubscribed = true;
        valid_overrides.unrestricted = true;

        Audio.Overrides invalid_overrides = new Audio.Overrides();
        invalid_overrides.freetoair = false;
        invalid_overrides.skipped = false;
        invalid_overrides.locked = false;
        invalid_overrides.mature = false;
        invalid_overrides.unsubscribed = false;
        invalid_overrides.unrestricted = false;

        Audio.OverrideObject in = new Audio.OverrideObject();

        //Check for missed overrides
        in.chnum = 3;
        in.overrides = null;
        Audio.TmReqStatusCode err = a.tmSetOverrides(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid chnum
        in.chnum = 0;
        in.overrides = valid_overrides;
        err = a.tmSetOverrides(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid overrides
        in.chnum = 3;
        in.overrides = invalid_overrides;
        err = a.tmSetOverrides(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid params
        in.chnum = 3;
        in.overrides = valid_overrides;
        err = a.tmSetOverrides(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_SUCCESS, err);
    }

    /**
     * Tests broken tmSetOverrides
     */
    public void testTmSetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.OverrideObject in = new Audio.OverrideObject();

            Audio.TmReqStatusCode err = a.tmSetOverrides(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }
	
	    /**
     * Tests tsConfigure
     */
    public void testTsConfigure() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TsConfigureIn in = new Audio.TsConfigureIn();

        //Check for missed sidlist
        in.playSeconds = 1;
        in.sidList = null;

        Audio.TsReqStatusCode err = a.tsConfigure(in);
        assertEquals("Wrong error code", Audio.TsReqStatusCode.TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid sidList
        in.playSeconds = 1;
        in.sidList = int_invalid;

        err = a.tsConfigure(in);
        assertEquals("Wrong error code", Audio.TsReqStatusCode.TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid sidList size
        in.playSeconds = 1;
        in.sidList = int_invalid_size;

        err = a.tsConfigure(in);
        assertEquals("Wrong error code", Audio.TsReqStatusCode.TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid playSeconds
        in.playSeconds = 0;
        in.sidList = int_valid;

        err = a.tsConfigure(in);
        assertEquals("Wrong error code", Audio.TsReqStatusCode.TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid params
        in.playSeconds = 1;
        in.sidList = int_valid;

        err = a.tsConfigure(in);
        assertEquals("Wrong error code", Audio.TsReqStatusCode.TS_REQ_SUCCESS, err);
    }

    /**
     * Tests broken tsConfigure
     */
    public void testTsConfigureBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TsConfigureIn in = new Audio.TsConfigureIn();
            Audio.TsReqStatusCode err = a.tsConfigure(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests tsExtractCurTrackMetaInfo
     */
    public void testTsExtractCurTrackMetaInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TsCurTrackMetaInfo out = new Audio.TsCurTrackMetaInfo();

        Audio.SXMError err = a.tsExtractCurTrackMetaInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkTrackIdStatus(out.is);
        checkPad(out.p);
        checkChannel(out.c);
        checkPixImage(out.pix);
        checkIgsImage(out.background);
        checkIgsImage(out.logo);
        checkEpgProgramm(out.program);
    }

    /**
     * Tests broken tsExtractCurTrackMetaInfo
     */
    public void testTsExtractCurTrackMetaInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TsCurTrackMetaInfo out = new Audio.TsCurTrackMetaInfo();
            Audio.SXMError err = a.tsExtractCurTrackMetaInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests ts
     */
    public void testTs() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TsOpReq in = new Audio.TsOpReq();

        //Check for invalid reqType
        in.reqType = Audio.TsReqType.TS_ABORT_SCAN;

        Audio.TsReqStatusCode err = a.ts(in);
        assertEquals("Wrong error code", Audio.TsReqStatusCode.TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid reqType
        in.reqType = Audio.TsReqType.TS_STOP_SCAN;

        err = a.ts(in);
        assertEquals("Wrong error code", Audio.TsReqStatusCode.TS_REQ_SUCCESS, err);
    }

    /**
     * Tests broken ts
     */
    public void testTsBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TsOpReq in = new Audio.TsOpReq();

            Audio.TsReqStatusCode err = a.ts(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests tsGetOverrides
     */
    public void testTsGetOverrides() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Overrides out = new Audio.Overrides();

        //check for invalid out param
        Audio.TsReqStatusCode err = a.tsGetOverrides(null);
        assertEquals("Wrong error code", Audio.TsReqStatusCode.TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //check for valid params
        err = a.tsGetOverrides(out);
        assertEquals("Wrong error code", Audio.TsReqStatusCode.TS_REQ_SUCCESS, err);

        checkOverrides(out);
    }

    /**
     * Tests broken tsGetOverrides
     */
    public void testTsGetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Overrides out = new Audio.Overrides();

            Audio.TsReqStatusCode err = a.tsGetOverrides(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests tsSetOverrides
     */
    public void testTsSetOverrides() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Overrides in = new Audio.Overrides();

        //check for invalid params
        fillInvalidOverrides(in);
        Audio.TsReqStatusCode err = a.tsSetOverrides(in);
        assertEquals("Wrong error code", Audio.TsReqStatusCode.TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //check for valid params
        fillValidOverrides(in);
        err = a.tsSetOverrides(in);
        assertEquals("Wrong error code", Audio.TsReqStatusCode.TS_REQ_SUCCESS, err);
    }

    /**
     * Tests broken tsSetOverrides
     */
    public void testTsSetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Overrides in = new Audio.Overrides();

            Audio.TsReqStatusCode err = a.tsSetOverrides(in);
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

        assertEquals("Wrong channel", 1, out.eventList[0].channel);
        assertEquals("Wrong sid", 2, out.eventList[0].sid);
        assertEquals("Wrong pid", 3, out.eventList[0].pid);
        assertEquals("Wrong chattr", 4, out.eventList[0].chattr);
        assertEquals("Wrong type", 5, out.eventList[0].type);
        assertEquals("Wrong status", Audio.FlashEventStatus.SXI_FLASH_EVENT_PLAYED, out.eventList[0].status);
        assertEquals("Wrong eventid", 7, out.eventList[0].eventid);
        assertEquals("Wrong eventdata", 8, out.eventList[0].eventdata);
        assertEquals("Wrong names", "names", out.eventList[0].names);
        assertEquals("Wrong namem", "namem", out.eventList[0].namem);
        assertEquals("Wrong namel", "namel", out.eventList[0].namel);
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
        checkIgsImage(out.background);
        checkIgsImage(out.logo);
        checkEpgProgramm(out.program);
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
        checkReplay(out.r);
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
     * Tests twnConfigure
     */
    public void testTwnConfigure() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TwnConfigureIn in = new Audio.TwnConfigureIn();

        //Check for invalid marketBroadcastId
        in.marketBroadcastId = 0;

        Audio.TwnReqStatusCode err = a.twnConfigure(in);
        assertEquals("Wrong error code", Audio.TwnReqStatusCode.TWN_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid marketBroadcastId
        in.marketBroadcastId = 5;

        err = a.twnConfigure(in);
        assertEquals("Wrong error code", Audio.TwnReqStatusCode.TWN_REQ_SUCCESS, err);
    }

    /**
     * Tests broken twnConfigure
     */
    public void testTwnConfigureBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TwnConfigureIn in = new Audio.TwnConfigureIn();
        try {
            Audio.TwnReqStatusCode err = a.twnConfigure(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests twnExtractCurPlaybackMetaInfo
     */
    public void testTwnExtractCurPlaybackMetaInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TwnCurPlaybackMetaInfo out = new Audio.TwnCurPlaybackMetaInfo();

        Audio.SXMError err = a.twnExtractCurPlaybackMetaInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkTrackIdStatus(out.is);
        checkPad(out.p);
        checkChannel(out.c);
        checkPixImage(out.pix);
        checkIgsImage(out.background);
        checkIgsImage(out.logo);
        checkEpgProgramm(out.program);
    }

    /**
     * Tests broken twnExtractCurPlaybackMetaInfo
     */
    public void testTwnExtractCurPlaybackMetaInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TwnCurPlaybackMetaInfo out = new Audio.TwnCurPlaybackMetaInfo();
        try {
            Audio.SXMError err = a.twnExtractCurPlaybackMetaInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests twnExtractCurPlaybackProgressInfo
     */
    public void testTwnExtractCurPlaybackProgressInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TwnCurPlaybackProgressInfo out = new Audio.TwnCurPlaybackProgressInfo();

        Audio.SXMError err = a.twnExtractCurPlaybackProgressInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkReplay(out.r);
    }

    /**
     * Tests broken twnExtractCurPlaybackProgressInfo
     */
    public void testTwnExtractCurPlaybackProgressInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TwnCurPlaybackProgressInfo out = new Audio.TwnCurPlaybackProgressInfo();
        try {
            Audio.SXMError err = a.twnExtractCurPlaybackProgressInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests twn
     */
    public void testTwn() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TwnOpReq in = new Audio.TwnOpReq();

        //Check for invalid timeOffset
        in.timeOffset = 0;
        in.reqType = Audio.TwnReqType.TWN_JUMP_TO_START;

        Audio.TwnReqStatusCode err = a.twn(in);
        assertEquals("Wrong error code", Audio.TwnReqStatusCode.TWN_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid reqType
        in.timeOffset = 5;
        in.reqType = Audio.TwnReqType.TWN_BULLETIN_PLAYBACK_ABORT;

        err = a.twn(in);
        assertEquals("Wrong error code", Audio.TwnReqStatusCode.TWN_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid params
        in.timeOffset = 5;
        in.reqType = Audio.TwnReqType.TWN_JUMP_TO_START;

        err = a.twn(in);
        assertEquals("Wrong error code", Audio.TwnReqStatusCode.TWN_REQ_SUCCESS, err);
    }

    /**
     * Tests broken twn
     */
    public void testTwnBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TwnOpReq in = new Audio.TwnOpReq();
        try {
            Audio.TwnReqStatusCode err = a.twn(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests twnExtractBulletinStatus
     */
    public void testTwnExtractBulletinStatus() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TwnExtractBulletinStatus out = new Audio.TwnExtractBulletinStatus();

        Audio.SXMError err = a.twnExtractBulletinStatus(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong status", Audio.TwnBulletinStatusCode.NEW_BULLETN_AVAILABLE, out.status);
    }

    /**
     * Tests broken twnExtractBulletinStatus
     */
    public void testTwnExtractBulletinStatusBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TwnExtractBulletinStatus out = new Audio.TwnExtractBulletinStatus();
        try {
            Audio.SXMError err = a.twnExtractBulletinStatus(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests twnTrafficMarkets
     */
    public void testTwnTrafficMarkets() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TrafficMarkets out = new Audio.TrafficMarkets();

        Audio.SXMError err = a.twnTrafficMarkets(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null markets", out.markets);
        assertEquals("Wrong length", 1, out.markets.length);
        assertEquals("Wrong abbr", "abbr", out.markets[0].abbr);
        assertEquals("Wrong full", "full", out.markets[0].full);
        assertEquals("Wrong id", 1, out.markets[0].id);
    }

    /**
     * Tests broken twnTrafficMarkets
     */
    public void testTwnTrafficMarketsBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TrafficMarkets out = new Audio.TrafficMarkets();
        try {
            Audio.SXMError err = a.twnTrafficMarkets(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests twnGetOverrides
     */
    public void testTwnGetOverrides() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Overrides out = new Audio.Overrides();

        //check for invalid out param
        Audio.TwnReqStatusCode err = a.twnGetOverrides(null);
        assertEquals("Wrong error code", Audio.TwnReqStatusCode.TWN_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);
        
        //check for valid params
        err = a.twnGetOverrides(out);
        assertEquals("Wrong error code", Audio.TwnReqStatusCode.TWN_REQ_SUCCESS, err);

        checkOverrides(out);
    }

    /**
     * Tests broken twnGetOverrides
     */
    public void testTwnGetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Overrides out = new Audio.Overrides();

            Audio.TwnReqStatusCode err = a.twnGetOverrides(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests twnSetOverrides
     */
    public void testTwnSetOverrides() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Overrides in = new Audio.Overrides();

        //check for invalid params
        fillInvalidOverrides(in);
        Audio.TwnReqStatusCode err = a.twnSetOverrides(in);
        assertEquals("Wrong error code", Audio.TwnReqStatusCode.TWN_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //check for valid params
        fillValidOverrides(in);
        err = a.twnSetOverrides(in);
        assertEquals("Wrong error code", Audio.TwnReqStatusCode.TWN_REQ_SUCCESS, err);
    }

    /**
     * Tests broken twnSetOverrides
     */
    public void testTwnSetOverridesBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Overrides in = new Audio.Overrides();

            Audio.TwnReqStatusCode err = a.twnSetOverrides(in);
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
        assertEquals("Wrong id", "id", out.id);
        assertEquals("Wrong status", 2, out.status);
        assertEquals("Wrong reason", 3, out.reason);
        assertEquals("Wrong day", 4, out.day);
        assertEquals("Wrong month", 5, out.month);
        assertEquals("Wrong year", 2015, out.year);
        assertEquals("Wrong text", "text", out.text);
        assertEquals("Wrong phone", "phone", out.phone);
        assertEquals("Wrong ivsm_id", 6, out.ivsm_id);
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
     * Tests subNotificationCalc
     */
    public void testSubNotificationCalc() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SubNotificationCalcOut out = new Audio.SubNotificationCalcOut();
        Audio.SubNotificationCalcIn in = new Audio.SubNotificationCalcIn();

        //Check for invalid sn_state
        in.sn_state = 0;
        Audio.SXMError err = a.subNotificationCalc(in,out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid sn_state
        in.sn_state = 5;
        err = a.subNotificationCalc(in,out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null sn", out.sn);
        assertEquals("Wrong shortmessage", "shortmessage", out.sn.shortmessage);
        assertEquals("Wrong shortphone", "shortphone", out.sn.shortphone);
        assertEquals("Wrong longmessage", "longmessage", out.sn.longmessage);
        assertEquals("Wrong longphone", "longphone", out.sn.longphone);
        assertEquals("Wrong sn_state", 1, out.sn_state);
    }

    /**
     * Tests broken subNotificationCalc
     */
    public void testSubNotificationCalcBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.SubNotificationCalcOut out = new Audio.SubNotificationCalcOut();
        Audio.SubNotificationCalcIn in = new Audio.SubNotificationCalcIn();
        try {
            Audio.SXMError err = a.subNotificationCalc(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

	    /**
     * Tests extractPackage
     */
    public void testExtractPackage() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.Package out = new Audio.Package();

        Audio.SXMError err = a.extractPackage(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertEquals("Wrong buffer", 0, out.buffer[0]);
        assertEquals("Wrong buffer", out.buffer.length - 1, out.buffer[out.buffer.length - 1]);
    }

    /**
     * Tests broken extractPackage
     */
    public void testExtractPackageBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.Package out = new Audio.Package();
        try {
            Audio.SXMError err = a.extractPackage(out);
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
        
        /*
        assertEquals("Wrong bars", 1, out.bars.intValue());
        assertEquals("Wrong antenna", 2, out.antenna.intValue());
        assertEquals("Wrong aim1", 3, out.aim1.intValue());
        assertEquals("Wrong aim2", 4, out.aim2.intValue());
        assertEquals("Wrong bitrate", 5, out.bitrate.intValue());
        assertEquals("Wrong audio_presence", true, out.audio_presence.booleanValue());
        assertNotNull("Null signal quality", out.quality);


        assertEquals("Wrong signal_strengths", 1, out.quality.signal_strengths);
        assertEquals("Wrong tuner_status", 2, out.quality.tuner_status);
        assertEquals("Wrong ensa_lock_status", 3, out.quality.ensa_lock_status);
        assertEquals("Wrong ensb_lock_status", 4, out.quality.ensb_lock_status);
        assertEquals("Wrong ber_s1", 5.0, out.quality.ber_s1);
        assertEquals("Wrong ber_s2", 6.0, out.quality.ber_s2);
        assertEquals("Wrong ber_t", 7.0, out.quality.ber_t);
        assertEquals("Wrong cn1a", 8.0, out.quality.cn1a);
        assertEquals("Wrong cn1b", 9.0, out.quality.cn1b);
        assertEquals("Wrong cn2a", 10.0, out.quality.cn2a);
        assertEquals("Wrong cn2b", 11.0, out.quality.cn2b);
        assertEquals("Wrong rsw", 12.0, out.quality.rsw);
        assertEquals("Wrong rss", 13.0, out.quality.rss);
        assertEquals("Wrong rst", 14.0, out.quality.rst);
        assertEquals("Wrong tf", 15, out.quality.tf);
        assertEquals("Wrong rssi", 16, out.quality.rssi);

        assertNotNull("Null signal overlay_quality", out.overlay_quality);

        assertEquals("Wrong receiver_state", 1, out.overlay_quality.receiver_state);
        assertEquals("Wrong oberS1A", 2.0, out.overlay_quality.oberS1A);
        assertEquals("Wrong oberS2A", 3.0, out.overlay_quality.oberS2A);
        assertEquals("Wrong oberTA", 4.0, out.overlay_quality.oberTA);
        assertEquals("Wrong oberS1B", 5.0, out.overlay_quality.oberS1B);
        assertEquals("Wrong oberS2B", 6.0, out.overlay_quality.oberS2B);
        assertEquals("Wrong oberTB", 7.0, out.overlay_quality.oberTB);
        assertEquals("Wrong turboWordErrorRate0A", 8.0, out.overlay_quality.turboWordErrorRate0A);
        assertEquals("Wrong turboWordErrorRate1A", 9.0, out.overlay_quality.turboWordErrorRate1A);
        assertEquals("Wrong turboWordErrorRate2A", 10.0, out.overlay_quality.turboWordErrorRate2A);
        assertEquals("Wrong turboWordErrorRate0B", 11.0, out.overlay_quality.turboWordErrorRate0B);
        assertEquals("Wrong turboWordErrorRate1B", 12.0, out.overlay_quality.turboWordErrorRate1B);
        assertEquals("Wrong turboWordErrorRate2B", 13.0, out.overlay_quality.turboWordErrorRate2B);
        */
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

        assertEquals("Wrong code", 1, out.code);

        assertTrue("Wrong error data", checkArray(out.data, 10));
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
     * Tests extractLink
     */
    public void testExtractLink() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.Link out = new Audio.Link();

        Audio.SXMError err = a.extractLink(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertEquals("Wrong code", 1, out.ctimeout);
        assertEquals("Wrong code", 2, out.data_drop);
        assertEquals("Wrong code", 3, out.data_sent);
        assertEquals("Wrong code", 4, out.audio_drop);
        assertEquals("Wrong code", 5, out.audio_sent);
        
        Audio.LinkExtendedStats extStats = out.ext_status;
        assertEquals("Wrong code", 6, extStats.audio_count);
        assertEquals("Wrong code", 7, extStats.chksum_error);
        assertEquals("Wrong code", 8, extStats.data_count);
        assertEquals("Wrong code", 9, extStats.data_error);
        assertEquals("Wrong code", 10, extStats.drop_bytes);
        assertEquals("Wrong code", 11, extStats.keep_alive_count);
        assertEquals("Wrong code", 12, extStats.len_error);
        assertEquals("Wrong code", 13, extStats.link_count);
        assertEquals("Wrong code", 14, extStats.seq_error);
        assertEquals("Wrong code", 15, extStats.sxi_count);
        assertEquals("Wrong code", 16, extStats.sxi_error);
        assertEquals("Wrong code", 17, extStats.type_error);
        assertEquals("Wrong code", 18, extStats.link_error);
    }

    /**
     * Tests broken extractLink
     */
    public void testExtractLinkBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.Link out = new Audio.Link();

        try {
            Audio.SXMError err = a.extractLink(out);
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

        Audio.IrExtractListIn in = new Audio.IrExtractListIn();
        in.startEntry = Audio.IrListEntrySpecifierLocation.NEWEST;
        Audio.IrExtractListOut out = new Audio.IrExtractListOut();
        Audio.SXMError err = a.tmExtractIrList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong track number", 1, out.tracks.length);
    }

    /**
     * Tests broken tmExtractIrList
     */
    public void testTmExtractIrListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.IrExtractListIn in = new Audio.IrExtractListIn();
            in.startEntry = Audio.IrListEntrySpecifierLocation.NEWEST;
            Audio.IrExtractListOut out = new Audio.IrExtractListOut();
            Audio.SXMError err = a.tmExtractIrList(in, out);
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
        startParams.igs = false;
        startParams.pix = false;
        err = a.start(startParams);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);//expected ERR_PARAM for non-default params

        //audio start with default params
        Audio.AudioStartParams defaultParam = new Audio.AudioStartParams();
        err = a.start(defaultParam);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }
	
	    /**
     * Tests that twnExtractMarketIdList works fine
     */
    public void testTwnExtractMarketIdList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.TwnMarketsIdList out = new Audio.TwnMarketsIdList();

        Audio.SXMError err = a.twnExtractMarketIdList(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertTrue("Wrong error data", checkArray(out.markets, 3));
    }

    /**
     * Tests twnExtractMarketIdList with broken server
     */
    public void testTwnExtractMarketIdListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TwnMarketsIdList out = new Audio.TwnMarketsIdList();
            Audio.SXMError err = a.twnExtractMarketIdList(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests that twnExtractMarketName works fine
     */
    public void testTwnExtractMarketName() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TwnMarketNameExtractParam in = new Audio.TwnMarketNameExtractParam();
        Audio.TwnMarketName out = new Audio.TwnMarketName();

        //check for incorrect marketid
        in.marketId = 1;
        Audio.SXMError err = a.twnExtractMarketName(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for valid param
        in.marketId = 5;
        err = a.twnExtractMarketName(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong name", "name", out.name);
    }

    /**
     * Tests twnExtractMarketName with broken server
     */
    public void testTwnExtractMarketNameBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TwnMarketName out = new Audio.TwnMarketName();
            Audio.TwnMarketNameExtractParam in = new Audio.TwnMarketNameExtractParam();
            Audio.SXMError err = a.twnExtractMarketName(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }
	
	    /**
     * Tests seekDefine
     */
    public void testSeekDefine() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SeekMonDefParam in = new Audio.SeekMonDefParam();
        //check for invalid songid
        in.repTmiFlags = new Audio.SeekMonRepTmis();
        in.repTmiFlags.isSongId = false;
        in.repTmiFlags.isArtistId = true;
        in.repTmiFlags.isAlbumName = true;
        in.repTmiFlags.isContentInfo = true;
        in.repTmiFlags.isShowId = true;
        in.repTmiFlags.isLeagueBcastId = true;
        in.repTmiFlags.isTeamBcastIds = true;
        in.repTmiFlags.isSportsBcastBias = true;
        in.repTmiFlags.isMarketBcastId = true;
        in.monId = 1;
        in.monTmi = Audio.SeekMonTmiEnum.SEEK_MON_TMI_ARTIST_ID;
        in.monValuesList = int_valid;
        Audio.SXMError err = a.seekDefine(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid monid
        in.repTmiFlags.isSongId = true;
        in.monId = 2;
        err = a.seekDefine(in);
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

        Audio.AudioSetCategoryParam in = new Audio.AudioSetCategoryParam();
        //check for invalid id
        in.id = 5;
        in.set = new Audio.AudioSetCategoryObject();
        in.set.catl = "category";
        in.set.sids = int_valid;
        Audio.SXMError err = a.setCategory(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid catl
        in.id = 1;
        in.set.catl = "test";
        err = a.setCategory(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid sids
        in.set.catl = "category";
        in.set.sids = int_invalid;
        err = a.setCategory(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for valid param
        in.set.sids = int_valid;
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
            Audio.AudioSetCategoryParam in = new Audio.AudioSetCategoryParam();
            Audio.SXMError err = a.setCategory(in);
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
    }
	
	    /**
     * Check there is EvtAudioIgs event in "audio" event stream.
     */
    public void testEvtAudioIgs0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioIgs.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioIgs.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioIgs);

        Audio.EvtAudioIgs event = (Audio.EvtAudioIgs)e;

        assertEquals(2, event.getData().type.intValue());
        assertEquals(1, event.getData().param.intValue());
    }

    /**
     * Check there is EvtAudioIgsRequest event in "audio" event stream.
     */
    public void testEvtAudioIgsRequest0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioIgsRequest.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioIgsRequest.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioIgsRequest);

        Audio.EvtAudioIgsRequest event = (Audio.EvtAudioIgsRequest)e;

        assertEquals(Audio.IgsImageClass.SXM_IMAGE_CHANNEL, event.getData().sxmClass);
        assertEquals(Audio.ImageType.SXM_IGS_SECONDARY, event.getData().type);
        assertEquals(1, event.getData().id);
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
        assertEquals(1, event.getData().secondaryId.intValue());
        assertEquals(2, event.getData().curNumOfEntries.intValue());
    }
	
	    /**
     * Check there is EvtAudioTs event in "audio" event stream.
     */
    public void testEvtAudioTs0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioTs.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioTs.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioTs);

        Audio.EvtAudioTs event = (Audio.EvtAudioTs)e;

        assertEquals(Audio.TsEventType.TS_OPERATION_REQ_SUCCESS, event.getData().type);
        assertEquals(Audio.TsCallbackDetail.TS_STOP_SUCCESS, event.getData().detail);
        assertEquals(1, event.getData().sid.intValue());
        assertEquals(2, event.getData().tracks.intValue());
    }
	
	    /**
     * Check there is EvtAudioTwn event in "audio" event stream.
     */
    public void testEvtAudioTwn0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioTwn.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioTwn.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioTwn);

        Audio.EvtAudioTwn event = (Audio.EvtAudioTwn)e;

        assertEquals(Audio.TwnEventType.TWN_BULLETIN_STATUS_UPDATE, event.getData().type);
        assertEquals(Audio.TwnCallbackDetail.TWN_JUMP_TO_START_SUCCESS, event.getData().detail);
    }

    /**
     * Check there is EvtAudioSmon event in "audio" event stream.
     */
    public void testEvtAudioSmon0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioSmon.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioSmon.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioSmon);

        Audio.EvtAudioSmon event = (Audio.EvtAudioSmon)e;

        assertEquals(Audio.StatusMonitorItem.SXI_MONITOR_GPS_DATA, event.getData().statusMonitorItem);
    }
	
	    /**
     * Tests extractGameList
     */
    public void testExtractGameList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.GameListIn in = new Audio.GameListIn();
        Audio.GameListOut out = new Audio.GameListOut();

        //Check for invalid leagueId
        in.leagueId = 0;
        Audio.SXMError err = a.extractGameList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid leagueId
        in.leagueId = 5;
        err = a.extractGameList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        checkGameInfoArray(out.games, 1);
    }

    /**
     * Tests broken extractGameList
     */
    public void testExtractGameListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.GameListIn in = new Audio.GameListIn();
        Audio.GameListOut out = new Audio.GameListOut();
        try {
            Audio.SXMError err = a.extractGameList(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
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
        in.tmChNumber = 5;
        Audio.TmReqStatusCode err = a.tmChannelDefine(in, out);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid params
        in.sidList = int_valid;
        in.tmChNumber = 5;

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
