package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.Audio;
import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;
import com.sxm.sxedl.remote.Executor;

import java.io.IOException;

public class AudioTest extends DlTestCase {

    int[] int_valid = {1,2,3};
    int[] int_invalid = {5,6,7};
    int[] int_invalid_size = {1};

    private EventStream getEventStream() {
        return getEventStream(Audio.SERVICE_NAME, Audio.EVENTS);
    }

    /**
     * Tests that attempt to call method of unreachable host throws DlException.
     */
    public void testExtractRadioAll0() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.AudioRadioAllObject out = new Audio.AudioRadioAllObject();
            Audio.SXMError err = a.extractRadioAll(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    private static void checkRecordRestriction(Audio.RecordRestriction rr) {
        assertTrue("Wrong error channelRestricted", rr.channelRestricted);
        assertTrue("Wrong error contentRestricted", rr.contentRestricted);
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

    private static void checkChannelAttr(Audio.ChannelAttr ca) {
        assertTrue("Wrong freetoair", ca.freetoair);
        assertTrue("Wrong skipped", ca.skipped);
        assertTrue("Wrong locked", ca.locked);
        assertTrue("Wrong mature", ca.mature);
        assertTrue("Wrong unsubscribed", ca.unsubscribed);
        assertTrue("Wrong unavailable", ca.unavailable);
    }

    private static void checkChannelId(Audio.ChannelId c) {
        assertEquals("Wrong id", 1, c.id.intValue());
        assertEquals("Wrong sid", 2, c.sid.intValue());
        assertEquals("Wrong catid", 3, c.catid.intValue());
        assertNotNull("Null ChannelAttr", c.attr);
        checkChannelAttr(c.attr);
        assertNull("Not Null namel", c.namel);
    }

    private static void checkChannelIdName(Audio.ChannelId c) {
        assertEquals("Wrong id", 1, c.id.intValue());
        assertEquals("Wrong sid", 2, c.sid.intValue());
        assertEquals("Wrong catid", 3, c.catid.intValue());
        assertNotNull("Null ChannelAttr", c.attr);
        checkChannelAttr(c.attr);
        assertEquals("Wrong namel", "namel", c.namel);
    }


    private static void checkTeam(Audio.Team t) {
        assertEquals("Wrong id", 1, t.id);
        assertEquals("Wrong sn", "sn", t.sn);
        assertEquals("Wrong mn", "mn", t.mn);
        assertEquals("Wrong ln", "ln", t.ln);
        assertNotNull("Null array", t.sports);
        assertNotNull("Null array", t.tiers);
        assertTrue("Wrong sports", checkArray(t.sports, 5));
        assertTrue("Wrong tiers", checkArray(t.tiers, 5));
    }

    private static void checkLeagueInfoArray(Audio.LeagueInfo[] array, int expectedSize) {
        assertEquals("Wrong length", expectedSize, array.length);

        for(int i = 0; i < expectedSize; i++) {
            // Object with LeagueInfo
            Audio.LeagueInfo obj = array[i];
            assertEquals("Wrong symbol", 1, obj.activeGameCount);
            // Object with League
            Audio.League l = obj.league;
            assertEquals("Wrong id", 1, l.id);
            assertEquals("Wrong sn", "sn", l.sn);
            assertEquals("Wrong ln", "ln", l.ln);
            assertEquals("Wrong lt", "lt", l.lt);
            assertEquals("Wrong sfe", 2, l.sfe);
            assertEquals("Wrong sft", 3, l.sft);
        }
    }

    private static void checkLeagueArray(Audio.League[] array, int expectedSize) {
        assertEquals("Wrong length", expectedSize, array.length);

        for(int i = 0; i < expectedSize; i++) {
            Audio.League l = array[i];
            assertEquals("Wrong id", 1, l.id);
            assertEquals("Wrong sn", "sn", l.sn);
            assertEquals("Wrong ln", "ln", l.ln);
            assertEquals("Wrong lt", "lt", l.lt);
            assertEquals("Wrong sfe", 2, l.sfe);
            assertEquals("Wrong sft", 3, l.sft);
        }
    }

    private static void checkMatch(Audio.SeekMonMatch m) {
        assertEquals("Wrong id", 1, m.id.intValue());
        assertNotNull("Null seek", m.seek);
        checkPadMeta(m.seek.m);
        assertEquals("Wrong channel", 1, m.seek.channel.intValue());
        assertEquals("Wrong sid", 2, m.seek.sid.intValue());
        assertNotNull("Null seek attr", m.seek.attr);
        checkChannelAttr(m.seek.attr);
        assertEquals("Wrong seek pid", 4, m.seek.pid.intValue());
        assertEquals("Wrong seek id", 5, m.seek.id.intValue());
        assertEquals("Wrong seek tmi", 6, m.seek.tmi.intValue());
        assertEquals("Wrong seek matched", 7, m.seek.matched.intValue());
        assertTrue("Wrong seek is_end", m.seek.is_end);
    }

    public void testLeagueVersion0() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.LeagueVersion out = new Audio.LeagueVersion();
            Audio.SXMError err = a.leagueVersion(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    public void testLeagueVersion1() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.LeagueVersion out = new Audio.LeagueVersion();
        Audio.SXMError err = a.leagueVersion(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals(628, out.version);
    }

    public void testTeamVersion0() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TeamVersion out = new Audio.TeamVersion();
            Audio.SXMError err = a.teamVersion(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    public void testTeamVersion1() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TeamVersion out = new Audio.TeamVersion();
        Audio.SXMError err = a.teamVersion(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals(402, out.version);
    }

    public void testCsStartAllChanScan() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.CsStartAll in = new Audio.CsStartAll();

        /* Test csStartAllChanScan with invalid playSeconds */
        in.playSeconds = 0;
        Audio.CsReqStatusCode err = a.csStartAllChanScan(in);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        /* Test normal csStartAllChanScan with valid playSeconds */
        in.playSeconds = 3;
        err = a.csStartAllChanScan(in);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_SUCCESS, err);
    }

    public void testCsStartAllChanScanBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.CsStartAll in = new Audio.CsStartAll();
            Audio.CsReqStatusCode err = a.csStartAllChanScan(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    public void testCsStartCategoryScan() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.CsStartCategory in = new Audio.CsStartCategory();

        /* Test testCsStartCategoryScan with invalid playSeconds */
        in.playSeconds = 0;
        in.catID = 3;
        Audio.CsReqStatusCode err = a.csStartCategoryScan(in);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        /* Test testCsStartCategoryScan with invalid catID */
        in.playSeconds = 3;
        in.catID = 0;
        err = a.csStartCategoryScan(in);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        /* Test normal testCsStartCategoryScan with valid params */
        in.playSeconds = 3;
        in.catID = 3;
        err = a.csStartCategoryScan(in);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_SUCCESS, err);
    }

    public void testCsStartCategoryScanBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.CsStartCategory in = new Audio.CsStartCategory();
            Audio.CsReqStatusCode err = a.csStartCategoryScan(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    public void testCsStartChannelListScan() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.CsStartChannelList in = new Audio.CsStartChannelList();
        int[] slist = {3,5,7};

        /* Test testCsStartChannelListScan with missed sidList */
        in.playSeconds = 3;
        in.sidCount = 3;
        in.sidList = null;
        Audio.CsReqStatusCode err = a.csStartChannelListScan(in);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        /* Test testCsStartChannelListScan with invalid playSeconds */
        in.playSeconds = 0;
        in.sidCount = 3;
        in.sidList = slist;
        err = a.csStartChannelListScan(in);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        /* Test testCsStartChannelListScan with invalid sidCount */
        in.playSeconds = 3;
        in.sidCount = 0;
        in.sidList = slist;
        err = a.csStartChannelListScan(in);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        /* Test normal testCsStartChannelListScan with valid params */
        in.playSeconds = 3;
        in.sidCount = 3;
        in.sidList = slist;
        err = a.csStartChannelListScan(in);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_SUCCESS, err);
    }

    public void testCsStartChannelListScanBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.CsStartChannelList in = new Audio.CsStartChannelList();
            Audio.CsReqStatusCode err = a.csStartChannelListScan(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    public void testCs() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.CsOpReq in = new Audio.CsOpReq();
        in.reqType = Audio.CsReqType.CS_SKIP_BACK;
        Audio.CsReqStatusCode err = a.cs(in);
        assertEquals("Wrong error code", Audio.CsReqStatusCode.CS_REQ_SUCCESS, err);
    }

    public void testCsBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.CsOpReq in = new Audio.CsOpReq();
            Audio.CsReqStatusCode err = a.cs(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractChannelList
     */
    public void testExtractChannelList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.ExtractChannelListIn in = new Audio.ExtractChannelListIn();
        Audio.ChannelList out = new Audio.ChannelList();

        // Check for invalid category
        in.category = 1;
        in.subscribedOnly = true;
        Audio.SXMError err = a.extractChannelList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid subscribedOnly
        in.category = 5;
        in.subscribedOnly = false;
        err = a.extractChannelList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.category = 5;
        in.subscribedOnly = true;
        err = a.extractChannelList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null sids", out.sids);
        assertTrue("Wrong sids", checkArray(out.sids, 3));
    }

    /**
     * Tests broken extractChannelMap
     */
    public void testExtractChannelMapBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.ExtractChannelListIn in = new Audio.ExtractChannelListIn();
            Audio.ChannelList out = new Audio.ChannelList();
            in.category = 5;
            Audio.SXMError err = a.extractChannelList(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractChannelIdList
     */
    public void testExtractChannelIdList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.ExtractChannelListIn in = new Audio.ExtractChannelListIn();
        in.subscribedOnly = true;
        in.category = 255;
        Audio.ChannelIdList out = new Audio.ChannelIdList();

        // null out
        Audio.SXMError err = a.extractChannelIdList(in, null);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_FAULT, err);

        // Check for invalid category
        in.category = 1;
        err = a.extractChannelIdList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for valid category
        in.category = 255;
        err = a.extractChannelIdList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null ChannelIdList", out.chn);
        assertEquals("Wrong length", 1, out.chn.length);
        checkChannelId(out.chn[0]);
    }

    /**
     * Tests broken extractChannelIdList
     */
    public void testExtractChannelIdListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.ExtractChannelListIn in = new Audio.ExtractChannelListIn();
            Audio.ChannelIdList out = new Audio.ChannelIdList();
            in.category = 5;
            Audio.SXMError err = a.extractChannelIdList(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractChannelIdNameList
     */
    public void testExtractChannelIdNameList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.ExtractChannelListIn in = new Audio.ExtractChannelListIn();
        in.subscribedOnly = true;
        in.category = 255;
        Audio.ChannelIdList out = new Audio.ChannelIdList();

        // null out
        Audio.SXMError err = a.extractChannelIdNameList(in, null);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_FAULT, err);

        // Check for invalid category
        in.category = 1;
        err = a.extractChannelIdNameList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for valid category
        in.category = 255;
        err = a.extractChannelIdNameList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null ChannelIdList", out.chn);
        assertEquals("Wrong length", 1, out.chn.length);
        checkChannelIdName(out.chn[0]);
    }

    /**
     * Tests broken extractChannelIdNameList
     */
    public void testExtractChannelIdNameListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.ExtractChannelListIn in = new Audio.ExtractChannelListIn();
            Audio.ChannelIdList out = new Audio.ChannelIdList();
            in.category = 5;
            Audio.SXMError err = a.extractChannelIdNameList(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests getSound
     */
    public void testGetSound() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.AudioSoundObject out = new Audio.AudioSoundObject();

        // Check normal getSound
        Audio.SXMError err = a.getSound(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertEquals("Wrong error volume", 5, out.volume.intValue());
        assertTrue("Wrong error mute", out.mute);
        assertNotNull("Null out tone", out.tone);
        assertTrue("Wrong error tone", checkArray(out.tone, 2));
        assertNotNull("Null equ", out.equ);
        assertTrue("Wrong error equ", checkArray(out.equ, 10));
    }

    /**
     * Tests broken getSound
     */
    public void testGetSoundBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.AudioSoundObject out = new Audio.AudioSoundObject();

            Audio.SXMError err = a.getSound(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests setSound
     */
    public void testSetSound() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        int[] tone_valid = {
                1, 2
        };
        int[] equ_valid = {
                1, 2, 3, 4, 5, 6, 7, 8, 9, 10
        };

        Audio.AudioSoundObject in = new Audio.AudioSoundObject();

        // Check for null tone, equ and gain
        in.volume = 5;
        in.mute = true;
        in.tone = null;
        in.equ = null;
        Audio.SXMError err = a.setSound(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for null tone and equ
        in.volume = 5;
        in.mute = true;
        in.tone = null;
        in.equ = null;
        err = a.setSound(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for null tone
        in.volume = 5;
        in.mute = true;
        in.tone = null;
        in.equ = equ_valid;
        err = a.setSound(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid volume
        in.volume = 0;
        in.mute = true;
        in.tone = tone_valid;
        in.equ = equ_valid;
        err = a.setSound(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid mute
        in.volume = 5;
        in.mute = false;
        in.tone = tone_valid;
        in.equ = equ_valid;
        err = a.setSound(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.volume = 5;
        in.mute = true;
        in.tone = tone_valid;
        in.equ = equ_valid;
        err = a.setSound(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken setSound
     */
    public void testSetSoundBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.AudioSoundObject in = new Audio.AudioSoundObject();

            Audio.SXMError err = a.getSound(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractDisplay
     */
    public void testExtractDisplay() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Display out = new Audio.Display();

        // Check normal extractDisplay
        Audio.SXMError err = a.extractDisplay(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertEquals("Wrong  code", Audio.IndicationCode.IC_CHECK_ANTENNA, out.code);
        assertEquals("Wrong  id", 1, out.id.intValue());
        assertEquals("Wrong  names", "Short Name", out.names);
        assertEquals("Wrong  namem", "Medium Name", out.namem);
        assertEquals("Wrong  namel", "Long Name", out.namel);
    }

    /**
     * Tests broken extractDisplay
     */
    public void testExtractDisplayBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Display out = new Audio.Display();

            Audio.SXMError err = a.extractDisplay(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests sdkVersion
     */
    public void testSdkVersion() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SxeVerNum out = new Audio.SxeVerNum();

        // Check normal sdkVersion
        Audio.SXMError err = a.sdkVersion(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertEquals("Wrong  major_ver", 1, out.major_ver);
        assertEquals("Wrong  minor_ver", 2, out.minor_ver);
        assertEquals("Wrong  inc_ver", 3, out.inc_ver);
        assertEquals("Wrong  month", 5, out.month);
        assertEquals("Wrong  day", 9, out.day);
        assertEquals("Wrong  year", 1945, out.year);
    }

    /**
     * Tests broken sdkVersion
     */
    public void testSdkVersionBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SxeVerNum out = new Audio.SxeVerNum();

            Audio.SXMError err = a.sdkVersion(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractCategory
     */
    public void testExtractCategory() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.ExtractCategoryIn in = new Audio.ExtractCategoryIn();
        Audio.AudioCategoryObject out = new Audio.AudioCategoryObject();

        //Check for invalid id
        in.id = 0;
        in.subscribedOnly = true;
        Audio.SXMError err = a.extractCategory(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for invalid subscribedOnly
        in.id = 5;
        in.subscribedOnly = false;
        err = a.extractCategory(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid param
        in.id = 5;
        in.subscribedOnly = true;
        err = a.extractCategory(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null Category", out.cat);
        assertEquals("Wrong id", 5, out.cat.id);
        assertEquals("Wrong cats", "ShortN", out.cat.cats);
        assertEquals("Wrong catm", "MediumName", out.cat.catm);
        assertEquals("Wrong month", "Long cat. Name", out.cat.catl);

        assertNotNull("Null idsids", out.idsids);
        assertEquals("Wrong length", 1, out.idsids.length);
        assertNotNull("Wrong IdSid", out.idsids[0]);
        assertEquals("Wrong id", 1, out.idsids[0].id);
        assertEquals("Wrong sid", 2, out.idsids[0].sid);
    }

    /**
     * Tests broken extractCategory
     */
    public void testExtractCategoryBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.ExtractCategoryIn in = new Audio.ExtractCategoryIn();
            Audio.AudioCategoryObject out = new Audio.AudioCategoryObject();
            in.id = 5;
            Audio.SXMError err = a.extractCategory(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests ir
     */
    public void testIr() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.IrOpReq in = new Audio.IrOpReq();

        //Check for invalid reqType
        in.reqType = Audio.IrReqType.IR_LIVE;
        in.timeOffset = 5;
        in.playbackId = 7;
        Audio.IrOpOutCode err = a.ir(in);
        assertEquals("Wrong error code", Audio.IrOpOutCode.IR_REQ_FAIL_CUR_CH_INVALID_FOR_REQ, err);

        //Check for invalid timeOffset
        in.reqType = Audio.IrReqType.IR_PLAY;
        in.timeOffset = 0;
        in.playbackId = 7;
        err = a.ir(in);
        assertEquals("Wrong error code", Audio.IrOpOutCode.IR_REQ_FAIL_CUR_CH_INVALID_FOR_REQ, err);

        //Check for invalid playbackId
        in.reqType = Audio.IrReqType.IR_PLAY;
        in.timeOffset = 5;
        in.playbackId = 0;
        err = a.ir(in);
        assertEquals("Wrong error code", Audio.IrOpOutCode.IR_REQ_FAIL_CUR_CH_INVALID_FOR_REQ, err);

        //Check for valid params
        in.reqType = Audio.IrReqType.IR_PLAY;
        in.timeOffset = 5;
        in.playbackId = 7;
        err = a.ir(in);
        assertEquals("Wrong error code", Audio.IrOpOutCode.IR_REQ_SUCCESS, err);
    }

    /**
     * Tests broken ir
     */
    public void testIrBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.IrOpReq in = new Audio.IrOpReq();

            in.reqType = Audio.IrReqType.IR_PLAY;
            in.timeOffset = 5;
            in.playbackId = 7;
            Audio.IrOpOutCode err = a.ir(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractCategoryList
     */
    public void testExtractCategoryList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.CategoryList out = new Audio.CategoryList();
        Audio.ExtractCategoryListIn in = new Audio.ExtractCategoryListIn();

        //check for invalid subscribedOnly
        in.subscribedOnly = false;
        Audio.SXMError err = a.extractCategoryList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for NULL out
        in.subscribedOnly = true;
        err = a.extractCategoryList(in, null);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for valid params
        in.subscribedOnly = true;
        err = a.extractCategoryList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null CategoryList", out.cat);
        assertEquals("Wrong error length", 1, out.cat.length);

        assertNotNull("Null Category", out.cat[0]);
        assertEquals("Wrong error id", 1, out.cat[0].id);
        assertEquals("Wrong error cats", "cats", out.cat[0].cats);
        assertEquals("Wrong error catm", "catm", out.cat[0].catm);
        assertEquals("Wrong error catl", "catl", out.cat[0].catl);
    }

    /**
     * Tests broken extractCategoryList
     */
    public void testExtractCategoryListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.CategoryList out = new Audio.CategoryList();
            Audio.ExtractCategoryListIn in = new Audio.ExtractCategoryListIn();

            Audio.SXMError err = a.extractCategoryList(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests tm
     */
    public void testTm() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TmOpReq in = new Audio.TmOpReq();

        //Check for invalid reqType
        in.reqType = Audio.TmReqType.TM_PAUSE;
        in.timeOffset = 3;
        in.playbackId = 5;

        Audio.TmReqStatusCode err = a.tm(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid timeOffset
        in.reqType = Audio.TmReqType.TM_PLAY;
        in.timeOffset = 0;
        in.playbackId = 5;

        err = a.tm(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid playbackId
        in.reqType = Audio.TmReqType.TM_PLAY;
        in.timeOffset = 3;
        in.playbackId = 0;

        err = a.tm(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid params
        in.reqType = Audio.TmReqType.TM_PLAY;
        in.timeOffset = 3;
        in.playbackId = 5;

        err = a.tm(in);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_SUCCESS, err);
    }

    /**
     * Tests broken tm
     */
    public void testTmBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TmOpReq in = new Audio.TmOpReq();
            Audio.TmReqStatusCode err = a.tm(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }


    /**
     * Tests tmGetQualMusicChList
     */
    public void testTmGetQualMusicChList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TmQualifiedMusicChanInfoStruct out = new Audio.TmQualifiedMusicChanInfoStruct();

        Audio.TmReqStatusCode err = a.tmGetQualMusicChList(out);
        assertEquals("Wrong error code", Audio.TmReqStatusCode.TM_REQ_SUCCESS, err);

        assertNotNull("Null sidList", out.sidList);
        assertTrue("Wrong error sidList", checkArray(out.sidList, 5));
    }

    /**
     * Tests broken tmGetQualMusicChList
     */
    public void testTmGetQualMusicChListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TmQualifiedMusicChanInfoStruct out = new Audio.TmQualifiedMusicChanInfoStruct();

            Audio.TmReqStatusCode err = a.tmGetQualMusicChList(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }


    /**
     * Tests tmExtractCurChannel
     */
    public void testExtractTmChannel() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TmCurChannelInfo out = new Audio.TmCurChannelInfo();
        Audio.SXMError err = a.tmExtractCurChannel(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", 1, out.tmChannelObj.channel.id);
    }

    /**
     * Tests broken tmExtractChannel
     */
    public void testExtractTmChannelBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TmCurChannelInfo out = new Audio.TmCurChannelInfo();
            Audio.SXMError err = a.tmExtractCurChannel(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests setSmartFavorite
     */
    public void testSetSmartFavorite() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SetSmartFavoriteIn in = new Audio.SetSmartFavoriteIn();

        //Check for missed sids
        in.sids = null;

        Audio.SXMError err = a.setSmartFavorite(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid sids
        in.sids = int_invalid;

        err = a.setSmartFavorite(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid sids size
        in.sids = int_invalid_size;

        err = a.setSmartFavorite(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid sids
        in.sids = int_valid;

        err = a.setSmartFavorite(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken setSmartFavorite
     */
    public void testSetSmartFavoriteBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SetSmartFavoriteIn in = new Audio.SetSmartFavoriteIn();
            Audio.SXMError err = a.setSmartFavorite(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests sfConfigure
     */
    public void testSfConfigure() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SfConfigureIn in = new Audio.SfConfigureIn();

        //Check for missed sids
        in.sidList = null;

        Audio.SfReqStatusCode err = a.sfConfigure(in);
        assertEquals("Wrong error code", Audio.SfReqStatusCode.SF_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid sids
        in.sidList = int_invalid;

        err = a.sfConfigure(in);
        assertEquals("Wrong error code", Audio.SfReqStatusCode.SF_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid sids size
        in.sidList = int_invalid_size;

        err = a.sfConfigure(in);
        assertEquals("Wrong error code", Audio.SfReqStatusCode.SF_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid sids
        in.sidList = int_valid;

        err = a.sfConfigure(in);
        assertEquals("Wrong error code", Audio.SfReqStatusCode.SF_REQ_SUCCESS, err);
    }

    /**
     * Tests broken sfConfigure
     */
    public void testSfConfigureBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SfConfigureIn in = new Audio.SfConfigureIn();
            Audio.SfReqStatusCode err = a.sfConfigure(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }




    /**
     * Tests sf
     */
    public void testSf() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SfOpReq in = new Audio.SfOpReq();

        //Check for invalid reqType
        in.reqType = Audio.SfReqType.SF_NEXT;
        in.flashEventId = 1;
        in.timeOffset = 2;

        Audio.SfReqStatusCode err = a.sf(in);
        assertEquals("Wrong error code", Audio.SfReqStatusCode.SF_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid flashEventId
        in.reqType = Audio.SfReqType.SF_LIVE;
        in.flashEventId = 0;
        in.timeOffset = 2;

        err = a.sf(in);
        assertEquals("Wrong error code", Audio.SfReqStatusCode.SF_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for invalid timeOffset
        in.reqType = Audio.SfReqType.SF_LIVE;
        in.flashEventId = 1;
        in.timeOffset = 0;

        err = a.sf(in);
        assertEquals("Wrong error code", Audio.SfReqStatusCode.SF_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM, err);

        //Check for valid params
        in.reqType = Audio.SfReqType.SF_LIVE;
        in.flashEventId = 1;
        in.timeOffset = 2;

        err = a.sf(in);
        assertEquals("Wrong error code", Audio.SfReqStatusCode.SF_REQ_SUCCESS, err);
    }

    /**
     * Tests broken sf
     */
    public void testSfBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SfOpReq in = new Audio.SfOpReq();
            Audio.SfReqStatusCode err = a.sf(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests sfExtractSportsTeamInfo
     */
    public void testSfExtractSportsTeamInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TeamInfoListIn in = new Audio.TeamInfoListIn();
        Audio.TeamInfoListOut out = new Audio.TeamInfoListOut();

        //Check for invalid leagueId
        in.leagueId = 0;

        Audio.SXMError err = a.sfExtractSportsTeamInfo(in,out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid leagueId
        in.leagueId = 5;

        err = a.sfExtractSportsTeamInfo(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null Team", out.teams);
        assertEquals("Wrong length", 1, out.teams.length);
        checkTeam(out.teams[0]);
    }

    /**
     * Tests broken sfExtractSportsTeamInfo
     */
    public void testSfExtractSportsTeamInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.TeamInfoListIn in = new Audio.TeamInfoListIn();
            Audio.TeamInfoListOut out = new Audio.TeamInfoListOut();
            Audio.SXMError err = a.sfExtractSportsTeamInfo(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests sfExtractTeamInfo
     */
    public void testSfExtractTeamInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TeamInfoIn in = new Audio.TeamInfoIn();
        Audio.Team out = new Audio.Team();

        //Check for invalid sportsTeamBroadcastId
        in.sportsTeamBroadcastId = 0;

        Audio.SXMError err = a.sfExtractTeamInfo(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid sportsTeamBroadcastId
        in.sportsTeamBroadcastId = 5;

        err = a.sfExtractTeamInfo(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        checkTeam(out);
    }

    /**
     * Tests broken sfExtractTeamInfo
     */
    public void testSfExtractTeamInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TeamInfoIn in = new Audio.TeamInfoIn();
        Audio.Team out = new Audio.Team();
        try {
            Audio.SXMError err = a.sfExtractTeamInfo(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests sfExtractLeagueList
     */
    public void testSfExtractLeagueList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.LeagueListOut out = new Audio.LeagueListOut();

        Audio.SXMError err = a.sfExtractLeagueList(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkLeagueInfoArray(out.leagues, 1);
    }

    /**
     * Tests broken sfExtractLeagueList
     */
    public void testSfExtractLeagueListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.LeagueListOut out = new Audio.LeagueListOut();
        try {
            Audio.SXMError err = a.sfExtractLeagueList(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests trafficVersion
     */
    public void testTrafficVersion() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TrafficVersion out = new Audio.TrafficVersion();
        Audio.SXMError err = a.trafficVersion(out);

        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version", 1, out.version);
    }

    /**
     * Tests broken trafficVersion
     */
    public void testTrafficVersionBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TrafficVersion out = new Audio.TrafficVersion();
        try {
            Audio.SXMError err = a.trafficVersion(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests presets
     */
    public void testPresets() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Presets out = new Audio.Presets();
        Audio.SXMError err = a.presets(out);

        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null presets", out.presets);
        assertEquals("Wrong length", 1, out.presets.length);
        assertEquals("Wrong id", 1, out.presets[0].id);
        assertEquals("Wrong order", 2, out.presets[0].order);
        assertEquals("Wrong seq", 3, out.presets[0].seq);
        assertEquals("Wrong bc1", 4, out.presets[0].bc1);
        assertEquals("Wrong bc2", 5, out.presets[0].bc2);
        assertEquals("Wrong bc3", 6, out.presets[0].bc3);
        assertEquals("Wrong bc4", 7, out.presets[0].bc4);

        assertTrue("Wrong purpose_convenience", out.presets[0].purpose_convenience);
        assertFalse("Wrong purpose_scanning", out.presets[0].purpose_scanning);
        assertEquals("Wrong sn", "sn", out.presets[0].sn);
        assertEquals("Wrong mn", "mn", out.presets[0].mn);
        assertEquals("Wrong ln", "ln", out.presets[0].ln);
        assertEquals("Wrong en", "en", out.presets[0].en);

        assertNotNull("Null bank1", out.presets[0].bank1);
        assertTrue("Wrong error bank1", checkArray(out.presets[0].bank1, 3));
        assertNotNull("Null bank2", out.presets[0].bank2);
        assertTrue("Wrong error bank2", checkArray(out.presets[0].bank2, 3));
        assertNotNull("Null bank3", out.presets[0].bank3);
        assertTrue("Wrong error bank3", checkArray(out.presets[0].bank3, 3));
    }

    /**
     * Tests broken presets
     */
    public void testPresetsBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.Presets out = new Audio.Presets();
        try {
            Audio.SXMError err = a.presets(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests presetVersion
     */
    public void testPresetVersion() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.PresetVersion out = new Audio.PresetVersion();
        Audio.SXMError err = a.presetVersion(out);

        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version", 777, out.version);
    }

    /**
     * Tests broken presetVersion
     */
    public void testPresetVersionBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.PresetVersion out = new Audio.PresetVersion();
        try {
            Audio.SXMError err = a.presetVersion(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests teamVersion
     */
    public void testTeamVersion() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.TeamVersion out = new Audio.TeamVersion();
        Audio.SXMError err = a.teamVersion(out);

        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version", 402, out.version);
    }

    /**
     * Tests broken teamVersion
     */
    public void testTeamVersionBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TeamVersion out = new Audio.TeamVersion();
        try {
            Audio.SXMError err = a.teamVersion(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests leagueVersion
     */
    public void testLeagueVersion() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.LeagueVersion out = new Audio.LeagueVersion();
        Audio.SXMError err = a.leagueVersion(out);

        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version", 628, out.version);
    }

    /**
     * Tests broken leagueVersion
     */
    public void testLeagueVersionBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.LeagueVersion out = new Audio.LeagueVersion();
        try {
            Audio.SXMError err = a.leagueVersion(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests amtGetActiveMode
     */
    public void testAmtGetActiveMode() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.AMTGetActiveModeOut out = new Audio.AMTGetActiveModeOut();
        Audio.SXMError err = a.amtGetActiveMode(out);

        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null mode", out.mode);
        assertEquals("Wrong mode", Audio.CurrentAudioMode.AUDIO_MODE_INDETERMINATE, out.mode);
    }

    /**
     * Tests broken amtGetActiveMode
     */
    public void testAmtGetActiveModeBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.AMTGetActiveModeOut out = new Audio.AMTGetActiveModeOut();
        try {
            Audio.SXMError err = a.amtGetActiveMode(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }


    /**
     * Tests extractTime
     */
    public void testExtractTime() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Time out = new Audio.Time();
        Audio.SXMError err = a.extractTime(out);

        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong sec", 0, out.sec);
        assertEquals("Wrong min", 1, out.min);
        assertEquals("Wrong hour", 3, out.hour);
        assertEquals("Wrong day", 4, out.day);
        assertEquals("Wrong mon", 5, out.mon);
        assertEquals("Wrong year", 2015, out.year);
    }

    /**
     * Tests broken extractTime
     */
    public void testExtractTimeBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.Time out = new Audio.Time();
        try {
            Audio.SXMError err = a.extractTime(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractLeagueList
     */
    public void testExtractLeagueList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.LeagueListOut out = new Audio.LeagueListOut();

        Audio.SXMError err = a.extractLeagueList(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkLeagueInfoArray(out.leagues, 1);
    }

    /**
     * Tests broken extractLeagueList
     */
    public void testExtractLeagueListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.LeagueListOut out = new Audio.LeagueListOut();
        try {
            Audio.SXMError err = a.extractLeagueList(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractTeamInfo
     */
    public void testExtractTeamInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.TeamInfoIn in = new Audio.TeamInfoIn();
        Audio.Team out = new Audio.Team();

        //Check for invalid sportsTeamBroadcastId
        in.sportsTeamBroadcastId = 0;
        Audio.SXMError err = a.extractTeamInfo(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid sportsTeamBroadcastId
        in.sportsTeamBroadcastId = 5;
        err = a.extractTeamInfo(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkTeam(out);
    }

    /**
     * Tests broken extractTeamInfo
     */
    public void testExtractTeamInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TeamInfoIn in = new Audio.TeamInfoIn();
        Audio.Team out = new Audio.Team();
        try {
            Audio.SXMError err = a.extractTeamInfo(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests extractTeamList
     */
    public void testExtractTeamList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.TeamInfoListIn in = new Audio.TeamInfoListIn();
        Audio.TeamInfoListOut out = new Audio.TeamInfoListOut();

        //Check for invalid leagueId
        in.leagueId = 0;
        Audio.SXMError err = a.extractTeamList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid leagueId
        in.leagueId = 5;
        err = a.extractTeamList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null teams", out.teams);
        assertEquals("Wrong length", 1, out.teams.length);
        checkTeam(out.teams[0]);
    }

    /**
     * Tests broken extractTeamList
     */
    public void testExtractTeamListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TeamInfoListIn in = new Audio.TeamInfoListIn();
        Audio.TeamInfoListOut out = new Audio.TeamInfoListOut();
        try {
            Audio.SXMError err = a.extractTeamList(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests timeSetEpochBias.
     */
    public void testTimeSetEpochBias() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.TimeEpochBias p = new Audio.TimeEpochBias();
        p.epochBias = 2;

        Audio.SXMError err = a.timeSetEpochBias(p);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken timeSetEpochBias.
     */
    public void testTimeSetEpochBiasBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.TimeEpochBias p = new Audio.TimeEpochBias();
        p.epochBias = 2;

        try {
            Audio.SXMError err = a.timeSetEpochBias(p);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests setUtcOffset.
     */
    public void testSetUtcOffset() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.UtcOffset p = new Audio.UtcOffset();

        //without param
        Audio.SXMError err = a.setUtcOffset(p);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //with invalid mins
        p.mins = 1;

        err = a.setUtcOffset(p);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //with valid param
        p.mins = -3;

        err = a.setUtcOffset(p);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken setUtcOffset.
     */
    public void testSetUtcOffsetBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.UtcOffset p = new Audio.UtcOffset();
        p.mins = -3;

        try {
            Audio.SXMError err = a.setUtcOffset(p);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }


    /**
     * Tests setLock
     */
    public void testSetLock() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.AudioLockObject in = new Audio.AudioLockObject();

        //Check for null locked&skipped param
        in.locked = null;
        in.skipped = null;
        Audio.SXMError err = a.setLock(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid locked size
        in.locked = int_invalid_size;
        in.skipped = int_valid;
        err = a.setLock(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid skipped size
        in.skipped = int_invalid_size;
        in.locked = int_valid;
        err = a.setLock(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid skipped
        in.skipped = int_invalid;
        in.locked = int_valid;
        err = a.setLock(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid locked
        in.locked = int_invalid;
        in.skipped = int_valid;
        err = a.setLock(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid param
        in.locked = int_valid;
        in.skipped = int_valid;
        err = a.setLock(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken setLock
     */
    public void testSetLockBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.AudioLockObject in = new Audio.AudioLockObject();
            Audio.SXMError err = a.setLock(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests getLock
     */
    public void testGetLock() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.AudioLockObject out = new Audio.AudioLockObject();

        //Check for null param
        Audio.SXMError err = a.getLock(null);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid param
        err = a.getLock(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertTrue("Wrong error topic", checkArray(out.locked, 3));
        assertTrue("Wrong error topic", checkArray(out.skipped, 3));
    }

    /**
     * Tests broken getLock
     */
    public void testGetLockBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.AudioLockObject out = new Audio.AudioLockObject();
            Audio.SXMError err = a.getLock(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Audio.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Audio.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /**
     * Tests that sfCleanUpEventList works fine
     */
    public void testSfCleanUpEventList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SfCleanUpEventListIn in = new Audio.SfCleanUpEventListIn();
        Audio.SfNumOfEvents out = new Audio.SfNumOfEvents();

        //Check invalid eventId
        in.eventId = 1;
        Audio.SXMError err = a.sfCleanUpEventList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check valid param
        in.eventId = 5;
        err = a.sfCleanUpEventList(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong numOfEvents", 7, out.numOfEvents.intValue());
    }

    /**
     * Tests sfCleanUpEventList with broken server
     */
    public void testSfCleanUpEventListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SfCleanUpEventListIn in = new Audio.SfCleanUpEventListIn();
            Audio.SfNumOfEvents out = new Audio.SfNumOfEvents();
            Audio.SXMError err = a.sfCleanUpEventList(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests that sfTeamsConfigure works fine
     */
    public void testSfTeamsConfigure() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.ConfigureParam in = new Audio.ConfigureParam();

        //Check for missed team list
        Audio.SXMError err = a.sfTeamsConfigure(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid team list size
        in.teamsList = int_invalid_size;
        err = a.sfTeamsConfigure(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid team list
        in.teamsList = int_invalid;
        err = a.sfTeamsConfigure(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid params
        in.teamsList = int_valid;
        err = a.sfTeamsConfigure(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests sfTeamsConfigure with broken server
     */
    public void testSfTeamsConfigureBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.ConfigureParam in = new Audio.ConfigureParam();
            Audio.SXMError err = a.sfTeamsConfigure(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests that GZ extractLeagueInfoList works fine
     */
    public void testExtractLeagueInfoList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.LeagueInfoList out = new Audio.LeagueInfoList();
        Audio.SXMError err = a.extractLeagueInfoList(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        checkLeagueArray(out.leagues, 1);
    }

    /**
     * Tests extractLeagueInfoList with broken server
     */
    public void testExtractLeagueInfoListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.LeagueInfoList out = new Audio.LeagueInfoList();
            Audio.SXMError err = a.extractLeagueInfoList(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests that sfExtractSportsLeagueInfo works fine
     */
    public void testSfExtractSportsLeagueInfo() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.LeagueInfoList out = new Audio.LeagueInfoList();

        Audio.SXMError err = a.sfExtractSportsLeagueInfo(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        checkLeagueArray(out.leagues, 1);
    }

    /**
     * Tests sfExtractSportsLeagueInfo with broken server
     */
    public void testSfExtractSportsLeagueInfoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.LeagueInfoList out = new Audio.LeagueInfoList();
            Audio.SXMError err = a.sfExtractSportsLeagueInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests that gzConfigure works fine
     */
    public void testGzConfigure() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.ConfigureParam in = new Audio.ConfigureParam();

        //Check for missed team list
        Audio.SXMError err = a.gzConfigure(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid team list size
        in.teamsList = int_invalid_size;
        err = a.gzConfigure(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid team list
        in.teamsList = int_invalid;
        err = a.gzConfigure(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid params
        in.teamsList = int_valid;
        err = a.gzConfigure(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests gzConfigure with broken server
     */
    public void testGzConfigureBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.ConfigureParam in = new Audio.ConfigureParam();
            Audio.SXMError err = a.gzConfigure(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }


    /**
     * Tests seekUnDefine
     */
    public void testSeekUnDefine() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SeekMonUnDefParam in = new Audio.SeekMonUnDefParam();
        //check for invalid monid
        in.monId = 2;
        Audio.SXMError err = a.seekUndefine(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for valid param
        in.monId = 1;
        err = a.seekUndefine(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken seekUnDefine
     */
    public void testSeekUnDefineBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SeekMonUnDefParam in = new Audio.SeekMonUnDefParam();
            Audio.SXMError err = a.seekUndefine(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests seekAppCallbackEnable
     */
    public void testSeekAppCallbackEnable() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SeekMonCbParam in = new Audio.SeekMonCbParam();
        //check for invalid enable
        in.enable = false;
        Audio.SXMError err = a.seekAppCallbackEnable(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for valid param
        in.enable = true;
        err = a.seekAppCallbackEnable(in);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken seekAppCallbackEnable
     */
    public void testSeekAppCallbackEnableBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SeekMonCbParam in = new Audio.SeekMonCbParam();
            Audio.SXMError err = a.seekAppCallbackEnable(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests seekUndefineAll
     */
    public void testSeekUndefineAll() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SXMError err = a.seekUndefineAll();
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken seekUndefineAll
     */
    public void testSeekUndefineAllBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SXMError err = a.seekUndefineAll();
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests seekExtractMatch
     */
    public void testSeekExtractMatch() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.ParamId in = new Audio.ParamId();
        Audio.SeekMonMatch out = new Audio.SeekMonMatch();

        //check for invalid id
        in.id = 2;
        Audio.SXMError err = a.seekExtractMatch(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for valid param
        in.id = 1;
        err = a.seekExtractMatch(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        checkMatch(out);
    }

    /**
     * Tests broken seekExtractMatch
     */
    public void testSeekExtractMatchBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.ParamId in = new Audio.ParamId();
            Audio.SeekMonMatch out = new Audio.SeekMonMatch();
            Audio.SXMError err = a.seekExtractMatch(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests seekExtractMatchList
     */
    public void testSeekExtractMatchList() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SeekMonMatchList out = new Audio.SeekMonMatchList();

        //check for valid param
        Audio.SXMError err = a.seekExtractMatchList(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        checkMatch(out.matches[0]);
    }

    /**
     * Tests broken seekExtractMatchList
     */
    public void testSeekExtractMatchListBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SeekMonMatchList out = new Audio.SeekMonMatchList();
            Audio.SXMError err = a.seekExtractMatchList(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }


    /**
     * Tests extractSid
     */
    public void testExtractSid() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);
        Audio.AudioSidExtractResult out = new Audio.AudioSidExtractResult();

        //check for invalid out param
        Audio.SXMError err = a.extractSid(null);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check for valid params
        err = a.extractSid(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertEquals("Wrong error code", 1, out.id.intValue());
    }

    /**
     * Tests broken extractSid
     */
    public void testExtractSidBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.AudioSidExtractResult out = new Audio.AudioSidExtractResult();

        try {
            Audio.SXMError err = a.extractSid(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests enableDiagSignalStatus
     */
    public void testEnableDiagSignalStatus() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SXMError err = a.enableDiagSignalStatus();
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken enableDiagSignalStatus
     */
    public void testEnableDiagSignalStatusBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SXMError err = a.enableDiagSignalStatus();
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests disableDiagSignalStatus
     */
    public void testDisableDiagSignalStatus() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SXMError err = a.disableDiagSignalStatus();
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken disableDiagSignalStatus
     */
    public void testDisableDiagSignalStatusBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.SXMError err = a.disableDiagSignalStatus();
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Check there is EvtAudioCurrent event in "audio" event stream.
     */
    public void testEvtAudioCurrent0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioCurrent.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioCurrent.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioCurrent);

        Audio.EvtAudioCurrent event = (Audio.EvtAudioCurrent)e;

        assertEquals(1, event.getData().sid);
    }

    /**
     * Check there is EvtAudioPix event in "audio" event stream.
     */
    public void testEvtAudioPix0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioPix.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioPix.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioPix);

        Audio.EvtAudioPix event = (Audio.EvtAudioPix)e;

        assertEquals(3, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /**
     * Check there is EvtAudioPixRequest event in "audio" event stream.
     */
    public void testEvtAudioPixRequest0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioPixRequest.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioPixRequest.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioPixRequest);

        Audio.EvtAudioPixRequest event = (Audio.EvtAudioPixRequest)e;

        assertEquals(1, event.getData().sid);
        assertEquals(333, event.getData().pid);
    }

    /**
     * Check there is EvtAudioAtu event in "audio" event stream.
     */
    public void testEvtAudioAtu() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioAtu.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioAtu.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioAtu);

        Audio.EvtAudioAtu event = (Audio.EvtAudioAtu)e;

        assertEquals(Audio.AtuCallbackType.ATU_OPERATION_SUCCESS, event.getData().type);
        assertEquals(Audio.AtuCallbackDetail.ATU_CHANNEL_SELECT_SUCCESS, event.getData().detail);
        assertEquals(1, event.getData().sidCh.intValue());
        assertEquals(Audio.IndicationCode.IC_ADD_UPDATE, event.getData().reasonCode);
    }

    /**
     * Check there is EvtAudioAmt event in "audio" event stream.
     */
    public void testEvtAudioAmt0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioAmt.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioAmt.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioAmt);

        Audio.EvtAudioAmt event = (Audio.EvtAudioAmt)e;

        assertEquals(Audio.AMTCallbackType.AMT_TM_MODE_ENTERED, event.getData().type);
        assertEquals(Audio.AMTCallbackDetail.AMT_DETAIL_NONE, event.getData().detail);
    }

    /**
     * Check there is EvtAudioOther event in "audio" event stream.
     */
    public void testEvtAudioOther0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioOther.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioOther.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioOther);

        Audio.EvtAudioOther event = (Audio.EvtAudioOther)e;

        assertEquals(1, event.getData().sid);
    }

    /**
     * Check there is EvtAudioRadio event in "audio" event stream.
     */
    public void testEvtAudioRadio0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioRadio.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioRadio.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioRadio);

        Audio.EvtAudioRadio event = (Audio.EvtAudioRadio)e;

        assertEquals(Audio.EvtRadioCode.SXM_AUDIO_RADIO_DISPLAY, event.getData().code);
    }

    /**
     * Check there is EvtAudioNav event in "audio" event stream.
     */
    public void testEvtAudioNav0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioNav.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioNav.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioNav);

        Audio.EvtAudioNav event = (Audio.EvtAudioNav)e;

        assertEquals(Audio.NavigationEventType.SXM_AUDIO_CALLBACK_CURRENT, event.getData().type);
        assertEquals(1, event.getData().detail);
    }

    /**
     * Check there is EvtAudioIr event in "audio" event stream.
     */
    public void testEvtAudioIr0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioIr.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioIr.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioIr);

        Audio.EvtAudioIr event = (Audio.EvtAudioIr)e;

        assertEquals(Audio.IREventType.IR_PLAYBACK_METADATA, event.getData().type);
        assertEquals(Audio.IREventDetail.IR_PLAY_SUCCESS, event.getData().detail);
        assertEquals(1, event.getData().curNumOfEntries.intValue());
    }


    /**
     * Check there is EvtAudioSf event in "audio" event stream.
     */
    public void testEvtAudioSf0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioSf.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioSf.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioSf);

        Audio.EvtAudioSf event = (Audio.EvtAudioSf)e;

        assertEquals(Audio.SfEventType.SF_OPERATION_REQ_SUCCESS, event.getData().type);
        assertEquals(Audio.SfCallbackDetail.SF_PAUSE_SUCCESS, event.getData().detail);
        assertEquals(1, event.getData().sid.intValue());
        assertEquals(2, event.getData().eventid.intValue());
        assertEquals(3, event.getData().leaguebroadcastid.intValue());
    }

    /**
     * Check there is EvtAudioLookahead event in "audio" event stream.
     */
    public void testEvtAudioLookahead0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioLookahead.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioLookahead.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioLookahead);

        Audio.EvtAudioLookahead event = (Audio.EvtAudioLookahead)e;

        assertEquals(1, event.getData().sid);
    }

    /**
     * Check there is EvtAudioGz event in "audio" event stream.
     */
    public void testEvtAudioGz0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioGz.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioGz.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioGz);

        Audio.EvtAudioGz event = (Audio.EvtAudioGz)e;

        assertEquals(Audio.GzEventType.GZ_SPORTS_TEAM_INFO_UPDATE_OTA, event.getData().type);
        assertEquals(1, event.getData().leagueID.intValue());
    }

    /**
     * Check there is EvtAudioCs event in "audio" event stream.
     */
    public void testEvtAudioCs0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioCs.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioCs.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioCs);

        Audio.EvtAudioCs event = (Audio.EvtAudioCs)e;

        assertEquals(Audio.CSEventType.CS_TRACK_METADATA_AVAILABLE, event.getData().type);
        assertEquals(Audio.CsCallbackDetail.CS_START_SUCCESS, event.getData().detail);
        assertEquals(1, event.getData().sidinfo.intValue());
    }

    /**
     * Check there is AudioSeek event in "audio" event stream.
     */
    public void testEvtAudioSeek() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioSeek.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Audio.EvtAudioSeek.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioSeek);

        Audio.EvtAudioSeek event = (Audio.EvtAudioSeek)e;

        assertEquals(Audio.SeekEventType.SEEK_MATCHES_GROUP_REMOVED, event.getData().type);
        assertEquals(Audio.SeekEventDetail.SEEK_DETAIL_GROUP_MONITOR_ID, event.getData().detail);
        assertEquals(1, event.getData().monitorId.intValue());
    }

    /**
     * Tests extractErrno
     */
    public void testExtractErrno() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.SXMError err;
        Audio.AudioErrno out = new Audio.AudioErrno();

        // null out
        err = a.extractErrno(null);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        err = a.extractErrno(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null audioStart", out.audioStart);
        assertEquals("Wrong component", Audio.AudioStartComponent.SXM_AUDIO_STC_START, out.audioStart.component);
        assertEquals("Wrong code", Audio.SXMError.SXM_ERR_BAD_DB, out.audioStart.code);
    }

    /**
     * Tests broken extractErrno
     */
    public void testExtractErrnoBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.AudioErrno out = new Audio.AudioErrno();
            Audio.SXMError err = a.extractErrno(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests enableTuneStart
     */
    public void testEnableTuneStart() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.EnableTuneStartIn in = new Audio.EnableTuneStartIn();
        Audio.SXMError err = a.enableTuneStart(in);

        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests Enable tune start broken audio
     */
    public void testEnableTuneStartBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.EnableTuneStartIn in = new Audio.EnableTuneStartIn();
        try {
            Audio.SXMError err = a.enableTuneStart(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests disableTuneStart
     */
    public void testDisableTuneStart() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.DisableTuneStartIn in = new Audio.DisableTuneStartIn();
        Audio.SXMError err = a.disableTuneStart(in);

        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken disableTuneStart
     */
    public void testDisableTuneStartBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        Audio.DisableTuneStartIn in = new Audio.DisableTuneStartIn();
        try {
            Audio.SXMError err = a.disableTuneStart(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }
}
