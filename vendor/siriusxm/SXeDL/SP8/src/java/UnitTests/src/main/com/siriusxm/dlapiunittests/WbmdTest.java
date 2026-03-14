
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Wbmd;
import com.sxm.sxedl.Wbmd.WbmdTableState;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class WbmdTest extends DlTestCase {

    private EventStream getEventStream() {
        return getEventStream(Wbmd.SERVICE_NAME, Wbmd.EVENTS);
    }

    /* Test normal get version */
    public void testVersion() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.Version out = new Wbmd.Version();

        Wbmd.SXMError err = s.version(out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.Version out = new Wbmd.Version();

        try {
            Wbmd.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.DebugLevel out = new Wbmd.DebugLevel();

        Wbmd.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.level);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.DebugLevel out = new Wbmd.DebugLevel();

        try {
            Wbmd.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.DebugLevel in = new Wbmd.DebugLevel();

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        Wbmd.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.DebugLevel in = new Wbmd.DebugLevel();

        try {
            Wbmd.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.Status out = new Wbmd.Status();

        Wbmd.SXMError err = s.status(out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.Status out = new Wbmd.Status();

        try {
            Wbmd.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    private void checkSuperCategory(Wbmd.WbmdSuperCat c, int expectedId) {
        assertEquals("Wrong 'superCatId' field", expectedId, c.superCatId.intValue());
        assertEquals("Wrong 'superCatName' field", "super category name", c.superCatName);
        assertEquals("Wrong 'superCatDesc' field", "super category description", c.superCatDesc);
        assertEquals("Wrong 'superCatTxt1' field", "super category txt1", c.superCatTxt1);
        assertEquals("Wrong 'superCatShortName' field", "super category short name", c.superCatShortName);
        assertEquals("Wrong 'listOrder' field", 3, c.listOrder.intValue());
        assertEquals(2, c.catList.length);
        for(int i = 0; i < c.catList.length; i++) {
            assertEquals(i + 1, c.catList[i].catId.intValue());
            assertEquals("name", c.catList[i].catTxt1);
        }
    }

    /* Test extractSuperCat() */
    public void testExtractSuperCat() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdSuperCatExtractParam p = new Wbmd.WbmdSuperCatExtractParam();
        p.superCatId = 1;
        Wbmd.WbmdSuperCat c = new Wbmd.WbmdSuperCat();
        Wbmd.SXMError err = s.extractSuperCat(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkSuperCategory(c, 2);
    }

    /* Test extractSuperCat() with broken url. DlException expected  */
    public void testExtractSuperCatBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdSuperCatExtractParam p = new Wbmd.WbmdSuperCatExtractParam();
            p.superCatId = 1;
            Wbmd.WbmdSuperCat c = new Wbmd.WbmdSuperCat();
            Wbmd.SXMError err = s.extractSuperCat(p, c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractSuperCatAll() */
    public void testExtractSuperCatAll() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdAllSuperCat c = new Wbmd.WbmdAllSuperCat();
        Wbmd.SXMError err = s.extractSuperCatAll(c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        assertEquals(3, c.cat.length);
        for(int i = 0; i < c.cat.length; i++) {
            checkSuperCategory(c.cat[i], i + 1);
        }
    }

    /* Test extractSuperCatAll() with broken url. DlException expected  */
    public void testExtractSuperCatAllBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdAllSuperCat c = new Wbmd.WbmdAllSuperCat();
            Wbmd.SXMError err = s.extractSuperCatAll(c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    private void checkCat(Wbmd.WbmdCat c, int expectedId) {
        assertEquals("Wrong 'catId' field", expectedId, c.catId.intValue());
        assertEquals("Wrong 'catName' field", "category name", c.catName);
        assertEquals("Wrong 'catDesc' field", "category description", c.catDesc);
        assertEquals("Wrong 'catTxt1' field", "category txt1", c.catTxt1);
        assertEquals("Wrong 'catShortName' field", "category short name", c.catShortName);
        assertEquals("Wrong 'listOrder' field", 3, c.listOrder.intValue());
        assertEquals(2, c.sidList.length);
        for(int i = 0; i < c.sidList.length; i++) {
            assertEquals(i + 1, c.sidList[i].sid.intValue());
        }
    }

    /* Test extractCat() */
    public void testExtractCat() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdCatExtractParam p = new Wbmd.WbmdCatExtractParam();
        p.catId = 1;
        Wbmd.WbmdCat c = new Wbmd.WbmdCat();
        Wbmd.SXMError err = s.extractCat(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkCat(c, 2);
    }

    /* Test extractCat() with broken url. DlException expected  */
    public void testExtractCatBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdCatExtractParam p = new Wbmd.WbmdCatExtractParam();
            p.catId = 1;
            Wbmd.WbmdCat c = new Wbmd.WbmdCat();
            Wbmd.SXMError err = s.extractCat(p, c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractCatAll() */
    public void testExtractCatAll() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdAllCat c = new Wbmd.WbmdAllCat();
        Wbmd.SXMError err = s.extractCatAll(c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        assertEquals(3, c.cat.length);
        for(int i = 0; i < c.cat.length; i++) {
            checkCat(c.cat[i], i + 1);
        }
    }

    /* Test extractCatAll() with broken url. DlException expected  */
    public void testExtractCatAllBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdAllCat c = new Wbmd.WbmdAllCat();
            Wbmd.SXMError err = s.extractCatAll(c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractCatVersion() with broken url. DlException expected  */
    public void testExtractCatVersionBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdVerCat ver = new Wbmd.WbmdVerCat();
            Wbmd.SXMError err = s.extractCatVersion(ver);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }
   
    /* Test extractCatVersion().  */
    public void testExtractCatVersion() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdVerCat ver = new Wbmd.WbmdVerCat();
        Wbmd.SXMError err = s.extractCatVersion(ver);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        assertEquals(Wbmd.WbmdTableState.SXM_WBMD_TABLE_STATE_COLLECTING, ver.catTabState);
        assertEquals(2, ver.catTabVer);
        assertEquals(Wbmd.WbmdTableState.SXM_WBMD_TABLE_STATE_AVAIL, ver.catMemTabState);
        assertEquals(4, ver.catMemTabVer);            
    }

    private void checkChHeader(Wbmd.WbmdChannelHeader h) {
        assertEquals(2, h.maxBackSkip.intValue());
        assertEquals(3, h.maxFwdSkip.intValue());
        assertEquals(4, h.backSkipDur.intValue());
        assertEquals(5, h.fwdSkipDur.intValue());
        assertEquals(6, h.maxLovedSongsDur.intValue());
        assertEquals(7, h.maxLovedSongCount.intValue());
        for(int i = 0; i < h.recommendationValues.length; i++) {
            assertEquals(i + 1, h.recommendationValues[i]);
        }
        assertEquals(true, h.freeToAir.booleanValue());

    }

    private void checkWbmdChannelAttributes(Wbmd.WbmdChannelAttributes obj) {
        assertNotNull("Null WBMD channel attributes object", obj);
        assertNotNull("Null unsupported field", obj.unsupported);
        assertEquals(true, obj.unsupported.booleanValue());
        assertNotNull("Null disallowIRNav field", obj.disallowIRNav);
        assertEquals(false, obj.disallowIRNav.booleanValue());
    }

    private void checkChannel(Wbmd.WbmdChannelEntry c, int expectedId) {
        assertEquals(expectedId, c.sid.intValue());
        assertEquals(expectedId + 1, c.chnNum.intValue());
        assertEquals("channel name", c.chnName);
        assertEquals("ch name", c.chnShortName);
        assertEquals("channel description", c.chnDesc);
        assertEquals(3, c.xL.intValue());
        assertEquals(4, c.chnListOrder.intValue());
        assertEquals(5, c.playOnSelect.intValue());
        assertEquals(6, c.chnConType.intValue());
        assertEquals(7, c.iRNavClass.intValue());
        assertEquals(8, c.lang.intValue());
        assertEquals(9, c.primaryCat.intValue());
        assertEquals(10, c.chnPopularity.intValue());
        assertEquals("ch txt1", c.chnTxt1);
        assertEquals("ch short description", c.chnShortDesc);
        assertEquals(10, c.aff2.length);
        for(int i = 0; i < c.aff2.length; i++) {
            assertEquals(i + 1, c.aff2[i]);
        }
        checkWbmdChannelAttributes(c.aflags);
    }

    /* Test extractChAll() */
    public void testExtractChAll() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdChannel c = new Wbmd.WbmdChannel();
        Wbmd.SXMError err = s.extractChAll(c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkChHeader(c.header);

        assertEquals(3, c.chn.length);
        for(int i = 0; i < c.chn.length; i++) {
            checkChannel(c.chn[i], i + 1);
        }
    }

    /* Test extractChAll() with broken url. DlException expected  */
    public void testExtractChAllBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdChannel c = new Wbmd.WbmdChannel();
            Wbmd.SXMError err = s.extractChAll(c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractChVersion with broken url. DlException expected  */
    public void testExtractChVersionBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdVerCh ver = new Wbmd.WbmdVerCh();
            Wbmd.SXMError err = s.extractChVersion(ver);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
   
    /* Test ExtractChVersion.  */
    public void testExtractChVersion() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdVerCh ver = new Wbmd.WbmdVerCh();
            Wbmd.SXMError err = s.extractChVersion(ver);
            assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
            assertEquals(Wbmd.WbmdTableState.SXM_WBMD_TABLE_STATE_COLLECTING, ver.chTabState);
            assertEquals(2, ver.chTabVer);
            
        } catch (DlException e) {
            System.out.println(e.toString());
        }
    }
    
    /* Test extractVersion with broken url. DlException expected  */
    public void testExtractVersionBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdVer ver = new Wbmd.WbmdVer();
            Wbmd.SXMError err = s.extractVersion(ver);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
   
   
    /* Test ExtractVersion().  */
    public void testExtractVersion() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdVer ver = new Wbmd.WbmdVer();
            Wbmd.SXMError err = s.extractVersion(ver);
            assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
            assertEquals(1, ver.catVer.intValue());
            assertEquals(2, ver.catMemVer.intValue());
            assertEquals(3, ver.catPhonVer.intValue());
            assertEquals(4, ver.chVer.intValue());
            assertEquals(5, ver.chPhonVer.intValue());
            assertEquals(6, ver.cityVer.intValue());
            assertEquals(7, ver.cityPhonVer.intValue());
            assertEquals(9, ver.leaguePhonVer.intValue());
            assertEquals(10, ver.teamVer.intValue());
            assertEquals(11, ver.teamPhonVer.intValue());
            assertEquals(12, ver.logoCatVer.intValue());
            assertEquals(13, ver.logoChVer.intValue());
            assertEquals(14, ver.logoSuperCatVer.intValue());
            assertEquals(15, ver.logoHqCatVer.intValue());
            assertEquals(16, ver.logoHqChVer.intValue());
            assertEquals(17, ver.logoHqSuperCatVer.intValue());
        } catch (DlException e) {
            System.out.println(e.toString());
        }
    }
    
    /* Test extractChHeader() */
    public void testExtractChHeader() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdChannelHeader h = new Wbmd.WbmdChannelHeader();
        Wbmd.SXMError err = s.extractChHeader(h);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkChHeader(h);
    }

    /* Test extractChHeader() with broken url. DlException expected  */
    public void testExtractChHeaderBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdChannelHeader h = new Wbmd.WbmdChannelHeader();
            Wbmd.SXMError err = s.extractChHeader(h);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractChEntryCh() */
    public void testExtractChEntryCh() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdChExtractEntryChParam p = new Wbmd.WbmdChExtractEntryChParam();
        p.ch = 1;
        Wbmd.WbmdChannelEntry c = new Wbmd.WbmdChannelEntry();
        Wbmd.SXMError err = s.extractChEntryCh(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkChannel(c, 1);
    }

    /* Test extractChEntryCh() with broken url. DlException expected  */
    public void testExtractChEntryChBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdChExtractEntryChParam p = new Wbmd.WbmdChExtractEntryChParam();
            p.ch = 1;
            Wbmd.WbmdChannelEntry c = new Wbmd.WbmdChannelEntry();
            Wbmd.SXMError err = s.extractChEntryCh(p, c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractChEntrySid() */
    public void testExtractChEntrySid() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdChExtractEntrySidParam p = new Wbmd.WbmdChExtractEntrySidParam();
        p.sid = 1;
        Wbmd.WbmdChannelEntry c = new Wbmd.WbmdChannelEntry();
        Wbmd.SXMError err = s.extractChEntrySid(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkChannel(c, 1);
    }

    /* Test extractChEntrySid() with broken url. DlException expected  */
    public void testExtractChEntrySidBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdChExtractEntrySidParam p = new Wbmd.WbmdChExtractEntrySidParam();
            p.sid = 1;
            Wbmd.WbmdChannelEntry c = new Wbmd.WbmdChannelEntry();
            Wbmd.SXMError err = s.extractChEntrySid(p, c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    static void checkPid(Wbmd.Pid dpid) {
        assertNotNull(dpid);
        assertNotNull(dpid.music);
        assertEquals(11, dpid.music.songid.intValue());
        assertEquals(12, dpid.music.subtype.intValue());
        assertNotNull(dpid.sports);
        assertEquals(13, dpid.sports.away.intValue());
        assertEquals(14, dpid.sports.home.intValue());
        assertEquals(15, dpid.sports.league.intValue());
        assertNotNull(dpid.traffic);
        assertEquals(16, dpid.traffic.id.intValue());
        assertNotNull(dpid.other);
        assertEquals(17, dpid.other.id.intValue());
        assertEquals(18, dpid.other.type.intValue());
        assertEquals(19, dpid.other.subtype.intValue());
    }

    /* Test extractCut() */
    public void testExtractCut() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdCutExtractParam p = new Wbmd.WbmdCutExtractParam();
        p.mRef = 1;
        Wbmd.WbmdCut c = new Wbmd.WbmdCut();
        Wbmd.SXMError err = s.extractCut(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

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
        checkPid(c.dpid);
    }

    /* Test extractCut() with broken url. DlException expected  */
    public void testExtractCutBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdCutExtractParam p = new Wbmd.WbmdCutExtractParam();
            p.mRef = 1;
            Wbmd.WbmdCut c = new Wbmd.WbmdCut();
            Wbmd.SXMError err = s.extractCut(p, c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    /* Test ExtractCutNotification() */
    public void testExtractCutNotification() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdCutNotificationExtractParam p = new Wbmd.WbmdCutNotificationExtractParam();
        p.mRef = 0xFFFFFF;
        p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
        Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
        Wbmd.SXMError err = s.extractCutNotification(p, n);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        assertEquals(true, n.live.booleanValue());
        assertEquals(true, n.playPoint.booleanValue());
        assertEquals(true, n.ephemeral.booleanValue());
        assertEquals(true, n.clear.booleanValue());
        assertEquals(Wbmd.WbmdMrefType.SXM_SEG_MREF_TYPE, n.mrefType);
        assertEquals(5, n.sid);
        assertEquals(0xFFFFFF, n.mRef.intValue());
    }

    /* Test extractCutNotification() with broken url. DlException expected  */
    public void testExtractCutNotificationBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdCutNotificationExtractParam p = new Wbmd.WbmdCutNotificationExtractParam();
            p.mRef = 0xFFFFFF;
            p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
            Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
            Wbmd.SXMError err = s.extractCutNotification(p, n);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    /* Test ExtractCutNotificationBySid() */
    public void testExtractCutNotificationBySid() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdCutNotBySidExtractParam p = new Wbmd.WbmdCutNotBySidExtractParam();
        p.sid = 5;
        p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
        Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
        Wbmd.SXMError err = s.extractCutNotificationBySid(p, n);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        assertEquals(true, n.live.booleanValue());
        assertEquals(true, n.playPoint.booleanValue());
        assertEquals(true, n.ephemeral.booleanValue());
        assertEquals(true, n.clear.booleanValue());
        assertEquals(Wbmd.WbmdMrefType.SXM_SEG_MREF_TYPE, n.mrefType);
        assertEquals(5, n.sid);
        assertEquals(0xFFFFFF, n.mRef.intValue());
    }

    /* Test extractCutNotificationBySid() with broken url. DlException expected  */
    public void testExtractCutNotificationBySidBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdCutNotBySidExtractParam p = new Wbmd.WbmdCutNotBySidExtractParam();
            p.sid = 5;
            p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
            Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
            Wbmd.SXMError err = s.extractCutNotificationBySid(p, n);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    private void checkWbmdCut(Wbmd.WbmdCut c, int expectedRef) {
        assertEquals(expectedRef, c.mRef.intValue());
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

    /* Test extractCutList() */
    public void testExtractCutList() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);
        Wbmd.WbmdCutExtractListParam p = new Wbmd.WbmdCutExtractListParam() ;
        p.sid = 5;
        p.count = 2;
        Wbmd.WbmdCutExtractListResult r = new Wbmd.WbmdCutExtractListResult();
        Wbmd.SXMError err = s.extractCutList(p, r);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong 'retList' array size", 2, r.retList.length);
        for(int i=0; i<2; i++) {
            checkWbmdCut(r.retList[i], i+1);
        }
    }

    /* Test extractCutList() with broken server  */
    public void testExtractCutListBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdCutExtractListParam p = new Wbmd.WbmdCutExtractListParam();
            p.sid = 5;
            p.count = 2;
            Wbmd.WbmdCutExtractListResult r = new Wbmd.WbmdCutExtractListResult();
            Wbmd.SXMError err = s.extractCutList(p, r);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    private void checkEvt(Wbmd.WbmdEvt e) {
        assertEquals(1, e.evtId.intValue());
        assertEquals(2, e.evtLeagueID.intValue());
        assertEquals("group", e.evtGroup);
        assertEquals("title", e.evtTitle);
        assertEquals(3, e.mRef.length);
        assertEquals(1, e.mRef[0]);
        assertEquals(2, e.mRef[1]);
        assertEquals(3, e.mRef[2]);
    }
    
    /* Test extractEvt() */
    public void testExtractEvt() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdEvtExtractParam p = new Wbmd.WbmdEvtExtractParam();
        p.evtId = 1;
        Wbmd.WbmdEvt e = new Wbmd.WbmdEvt();
        Wbmd.SXMError err = s.extractEvt(p, e);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkEvt(e);
    }

    /* Test extractEvt() with broken url. DlException expected  */
    public void testExtractEvtBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdEvtExtractParam p = new Wbmd.WbmdEvtExtractParam();
            p.evtId = 1;
            Wbmd.WbmdEvt e = new Wbmd.WbmdEvt();
            Wbmd.SXMError err = s.extractEvt(p, e);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractEvtAll() */
    public void testExtractEvtAll() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdEvtAll e = new Wbmd.WbmdEvtAll();
        Wbmd.SXMError err = s.extractEvtAll(e);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        assertEquals(2, e.evt.length);
        for(int i = 0; i < e.evt.length; i++) {
            checkEvt(e.evt[i]);
        }
    }

    /* Test extractEvtAll() with broken url. DlException expected  */
    public void testExtractEvtAllBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdEvtAll e = new Wbmd.WbmdEvtAll();
            Wbmd.SXMError err = s.extractEvtAll(e);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    private void checkSeg(Wbmd.WbmdSegment s, int expectedRef) {
        assertEquals("Wrong 'mRef' field", expectedRef, s.mRef.intValue());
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

    /* Test extractSegForMref() */
    public void testExtractSegForMref() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdSegForMrefExtractParam param = new Wbmd.WbmdSegForMrefExtractParam();
        param.mRef = 1;
        Wbmd.WbmdSegment segment = new Wbmd.WbmdSegment();
        Wbmd.SXMError err = s.extractSegForMref(param, segment);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        checkSeg(segment, 1);
    }

    /* Test extractSegForMref() with broken url. DlException expected  */
    public void testExtractSegForMrefBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdSegForMrefExtractParam param = new Wbmd.WbmdSegForMrefExtractParam();
            param.mRef = 1;
            Wbmd.WbmdSegment segment = new Wbmd.WbmdSegment();
            Wbmd.SXMError err = s.extractSegForMref(param, segment);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    /* Test extractSegForMrefList() */
    public void testExtractSegForMrefList() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdSegExtractForMrefListParam p = new Wbmd.WbmdSegExtractForMrefListParam();
        p.mRefList = new int[2];
        p.mRefList[0] = 1;
        p.mRefList[1] = 2;
        Wbmd.WbmdSegExtractListResult r = new Wbmd.WbmdSegExtractListResult();
        Wbmd.SXMError err = s.extractSegForMrefList(p, r);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong 'retList' array size", 2, r.retList.length);
        for (int i=0; i<2; i++) {
            checkSeg(r.retList[i], i+1);
        }
    }

    /* Test extractSegForMrefList() with broken url. DlException expected  */
    public void testExtractSegForMrefListBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdSegExtractForMrefListParam p = new Wbmd.WbmdSegExtractForMrefListParam();
            p.mRefList = new int[2];
            p.mRefList[0] = 1;
            p.mRefList[1] = 2;
            Wbmd.WbmdSegExtractListResult r = new Wbmd.WbmdSegExtractListResult();
            Wbmd.SXMError err = s.extractSegForMrefList(p, r);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    
    /* Test extractSegForSid() */
    public void testExtractSegForSid() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdSegExtractForSidParam p = new Wbmd.WbmdSegExtractForSidParam();
        p.sid = 5;
        p.count = 2;
        Wbmd.WbmdSegExtractListResult r = new Wbmd.WbmdSegExtractListResult();
        Wbmd.SXMError err = s.extractSegForSid(p, r);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong 'retList' array size", 2, r.retList.length);
        for (int i=0; i<2; i++) {
            checkSeg(r.retList[i], i+1);
        }
    }

    /* Test extractSegForSid() with broken url. DlException expected  */
    public void testExtractSegForSidBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdSegExtractForSidParam p = new Wbmd.WbmdSegExtractForSidParam();
            p.sid = 5;
            p.count = 2;
            Wbmd.WbmdSegExtractListResult r = new Wbmd.WbmdSegExtractListResult();
            Wbmd.SXMError err = s.extractSegForSid(p, r);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    
    /* Test extractSegNotification() */
    public void testExtractSegNotification() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdSegNotificationExtractParam p = new Wbmd.WbmdSegNotificationExtractParam();
        p.mRef = 0xFFFFFF;
        p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
        Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
        Wbmd.SXMError err = s.extractSegNotification(p, n);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong 'live' field", true, n.live.booleanValue());
        assertEquals("Wrong 'playPoint' field", true, n.playPoint.booleanValue());
        assertEquals("Wrong 'ephemeral' field", true, n.ephemeral.booleanValue());
        assertEquals("Wrong 'clear' field", true, n.clear.booleanValue());
        assertEquals("Wrong 'sid' field", 5, n.sid);
        assertEquals("Wrong 'mrefType' field", Wbmd.WbmdMrefType.SXM_SEG_MREF_TYPE, n.mrefType);
        assertEquals(0xFFFFFF, n.mRef.intValue());
    }

    /* Test extractSegNotification() with broken url. DlException expected  */
    public void testExtractSegNotificationBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdSegNotificationExtractParam p = new Wbmd.WbmdSegNotificationExtractParam();
            p.mRef = 0xFFFFFF;
            p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
            Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
            Wbmd.SXMError err = s.extractSegNotification(p, n);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    /* Test extractSegNotificationBySid() */
    public void testExtractSegNotificationBySid() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdSegNotBySidExtractParam p = new Wbmd.WbmdSegNotBySidExtractParam();
        p.sid = 5;
        p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
        Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
        Wbmd.SXMError err = s.extractSegNotificationBySid(p, n);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong 'live' field", true, n.live.booleanValue());
        assertEquals("Wrong 'playPoint' field", true, n.playPoint.booleanValue());
        assertEquals("Wrong 'ephemeral' field", true, n.ephemeral.booleanValue());
        assertEquals("Wrong 'clear' field", true, n.clear.booleanValue());
        assertEquals("Wrong 'sid' field", 5, n.sid);
        assertEquals("Wrong 'mrefType' field", Wbmd.WbmdMrefType.SXM_SEG_MREF_TYPE, n.mrefType);
        assertEquals(0xFFFFFF, n.mRef.intValue());
    }

    /* Test extractSegNotificationBySid() with broken url. DlException expected  */
    public void testExtractSegNotificationBySidBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdSegNotBySidExtractParam p = new Wbmd.WbmdSegNotBySidExtractParam();
            p.sid = 5;
            p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
            Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
            Wbmd.SXMError err = s.extractSegNotificationBySid(p, n);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    private void checkPg(Wbmd.WbmdProgram p, int expectedRef) {
        assertEquals("Wrong 'mRef' field", expectedRef, p.mRef.intValue());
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
        assertEquals("Wrong 'score' field", "score", p.score);

    }

    /* Test extractPgForMref() */
    public void testExtractPgForMref() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdPgForMrefExtractParam param = new Wbmd.WbmdPgForMrefExtractParam();
        param.mRef = 1;
        Wbmd.WbmdProgram program = new Wbmd.WbmdProgram();
        Wbmd.SXMError err = s.extractPgForMref(param, program);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        checkPg(program, 1);
    }

    /* Test extractPgForMref() with broken url. DlException expected  */
    public void testExtractPgForMrefBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdPgForMrefExtractParam param = new Wbmd.WbmdPgForMrefExtractParam();
            param.mRef = 1;
            Wbmd.WbmdProgram program = new Wbmd.WbmdProgram();
            Wbmd.SXMError err = s.extractPgForMref(param, program);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    /* Test extractPgForMrefList() */
    public void testExtractPgForMrefList() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdPgExtractForMrefListParam p = new Wbmd.WbmdPgExtractForMrefListParam();
        p.mRefList = new int[2];
        p.mRefList[0] = 1;
        p.mRefList[1] = 2;
        Wbmd.WbmdPgExtractListResult r = new Wbmd.WbmdPgExtractListResult();
        Wbmd.SXMError err = s.extractPgForMrefList(p, r);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong 'retList' array size", 2, r.retList.length);
        for (int i=0; i<2; i++) {
            checkPg(r.retList[i], i+1);
        }
    }

    /* Test extractPgForMrefList() with broken url. DlException expected  */
    public void testExtractPgForMrefListBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdPgExtractForMrefListParam p = new Wbmd.WbmdPgExtractForMrefListParam();
            p.mRefList = new int[2];
            p.mRefList[0] = 1;
            p.mRefList[1] = 2;
            Wbmd.WbmdPgExtractListResult r = new Wbmd.WbmdPgExtractListResult();
            Wbmd.SXMError err = s.extractPgForMrefList(p, r);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    /* Test extractPgForSid() */
    public void testExtractPgForSid() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdPgExtractForSidParam p = new Wbmd.WbmdPgExtractForSidParam();
        p.sid = 5;
        p.count = 2;
        Wbmd.WbmdPgExtractListResult r = new Wbmd.WbmdPgExtractListResult();
        Wbmd.SXMError err = s.extractPgForSid(p, r);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong 'retList' array size", 2, r.retList.length);
        for (int i=0; i<2; i++) {
            checkPg(r.retList[i], i+1);
        }
    }

    /* Test extractPgForSid() with broken url. DlException expected  */
    public void testExtractPgForSidBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdPgExtractForSidParam p = new Wbmd.WbmdPgExtractForSidParam();
            p.sid = 5;
            p.count = 2;
            Wbmd.WbmdPgExtractListResult r = new Wbmd.WbmdPgExtractListResult();
            Wbmd.SXMError err = s.extractPgForSid(p, r);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    /* Test extractPgNotification() */
    public void testExtractPgNotification() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdPgNotificationExtractParam p = new Wbmd.WbmdPgNotificationExtractParam();
        p.mRef = 0xFFFFFF;
        p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
        Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
        Wbmd.SXMError err = s.extractPgNotification(p, n);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong 'live' field", true, n.live.booleanValue());
        assertEquals("Wrong 'playPoint' field", true, n.playPoint.booleanValue());
        assertEquals("Wrong 'ephemeral' field", true, n.ephemeral.booleanValue());
        assertEquals("Wrong 'clear' field", true, n.clear.booleanValue());
        assertEquals("Wrong 'sid' field", 5, n.sid);
        assertEquals("Wrong 'mrefType' field", Wbmd.WbmdMrefType.SXM_SEG_MREF_TYPE, n.mrefType);
        assertEquals(0xFFFFFF, n.mRef.intValue());
    }

    /* Test extractPgNotification() with broken url. DlException expected  */
    public void testExtractPgNotificationBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdPgNotificationExtractParam p = new Wbmd.WbmdPgNotificationExtractParam();
            p.mRef = 0xFFFFFF;
            p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
            Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
            Wbmd.SXMError err = s.extractPgNotification(p, n);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    /* Test extractPgNotificationBySid() */
    public void testExtractPgNotificationBySid() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdPgNotBySidExtractParam p = new Wbmd.WbmdPgNotBySidExtractParam();
        p.sid = 5;
        p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
        Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
        Wbmd.SXMError err = s.extractPgNotificationBySid(p, n);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong 'live' field", true, n.live.booleanValue());
        assertEquals("Wrong 'playPoint' field", true, n.playPoint.booleanValue());
        assertEquals("Wrong 'ephemeral' field", true, n.ephemeral.booleanValue());
        assertEquals("Wrong 'clear' field", true, n.clear.booleanValue());
        assertEquals("Wrong 'sid' field", 5, n.sid);
        assertEquals("Wrong 'mrefType' field", Wbmd.WbmdMrefType.SXM_SEG_MREF_TYPE, n.mrefType);
        assertEquals(0xFFFFFF, n.mRef.intValue());
    }

    /* Test extractPgNotificationBySid() with broken url. DlException expected  */
    public void testExtractPgNotificationBySidBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdPgNotBySidExtractParam p = new Wbmd.WbmdPgNotBySidExtractParam();
            p.sid = 5;
            p.type = Wbmd.WbmdCacheTypeSpecifier.SXM_ARM_CACHE;
            Wbmd.WbmdMrefNotification n = new Wbmd.WbmdMrefNotification();
            Wbmd.SXMError err = s.extractPgNotificationBySid(p, n);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Wbmd.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Wbmd.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsWbmdStatus event in "wbmd" event stream. */
    public void testEvtDsWbmdStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        SxmEvent e = fetchEvent(s, Wbmd.EvtDsWbmdStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Wbmd.EvtDsWbmdStatus.NAME, e.getName());
        assertTrue(e instanceof Wbmd.EvtDsWbmdStatus);

        Wbmd.EvtDsWbmdStatus event = (Wbmd.EvtDsWbmdStatus)e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsWbmdData event in "wbmd" event stream. */
    public void testEvtDsWbmdData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        SxmEvent e = fetchEvent(s, Wbmd.EvtDsWbmdData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Wbmd.EvtDsWbmdData.NAME, e.getName());
        assertTrue(e instanceof Wbmd.EvtDsWbmdData);

        Wbmd.EvtDsWbmdData event = (Wbmd.EvtDsWbmdData)e;

        assertEquals(Wbmd.WbmdDataEventType.SXM_WBMD_TYPE_CAT_UPDATED, event.getData().type);
        assertEquals(3, event.getData().param.intValue());
        assertNotNull(event.getData().notification);
        assertEquals(Wbmd.WbmdMrefType.SXM_PGM_MREF_TYPE, event.getData().notification.mrefType);
        assertEquals(4, event.getData().notification.sid);
        assertTrue(event.getData().notification.live);
        assertTrue(event.getData().notification.playPoint);
        assertTrue(event.getData().notification.clear);
        assertEquals(5, event.getData().notification.offset.intValue());

        assertNotNull(event.getData().extParam);
        assertNotNull(event.getData().extParam.version);
        assertEquals(1, event.getData().extParam.version.intValue());
        assertNotNull(event.getData().extParam.channelUpdateType);
        assertEquals(Wbmd.WbmdExtEvtChannelUpdateTypes.SXM_WBMD_PARAM_EXT_CHN_UPDATED_FULL,
            event.getData().extParam.channelUpdateType);
        assertNotNull(event.getData().extParam.playTime);
        assertEquals(3, event.getData().extParam.playTime.intValue());
    }

    /* Check there is EvtDsWbmdPlayNow event in "wbmd" event stream. */
    public void testEvtDsWbmdPlayNow() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Wbmd.EvtDsWbmdPlayNow.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Wbmd.EvtDsWbmdPlayNow.NAME, e.getName());
        assertTrue(e instanceof Wbmd.EvtDsWbmdPlayNow);

        Wbmd.EvtDsWbmdPlayNow event = (Wbmd.EvtDsWbmdPlayNow)e;

        assertEquals(7, event.getData().sid.intValue());
    }

    /* Check there is EvtDsWbmdTrigger event in "wbmd" event stream. */
    public void testEvtDsWbmdTrigger() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Wbmd.EvtDsWbmdTrigger.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Wbmd.EvtDsWbmdTrigger.NAME, e.getName());
        assertTrue(e instanceof Wbmd.EvtDsWbmdTrigger);

        Wbmd.EvtDsWbmdTrigger event = (Wbmd.EvtDsWbmdTrigger)e;

        assertEquals(8, event.getData().sid.intValue());
    }

    private void checkWbmdId(Wbmd.WbmdId id, int expectedId) {
        assertEquals(expectedId, id.sid.intValue());
        assertEquals(expectedId + 1, id.chnNum.intValue());
        assertEquals(id.catId.intValue(), 1);
        assertEquals(id.wAttr.intValue(), 4);
    }
    


  
    /* Test normal extractChEntrySidlist*/
    public void  testExtractChEntrySidlist() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtractChEntryListParam p = new Wbmd.WbmdExtractChEntryListParam();
        
        p.idsList =new int[3];
        p.idsList[0] = 1;
        p.idsList[1] = 2;
        p.idsList[2] = 3;
        
        Wbmd.WbmdChannelEntryList c = new Wbmd.WbmdChannelEntryList();
        Wbmd.SXMError err = s.extractChEntrySidlist(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        for(int i = 0; i < c.chn.length; i++) {
            checkChannel(c.chn[i], i + 1);
        }
       
    }
    
    /* Test extractChEntrySidlist with broken url. DlException expected*/
    public void testExtractChEntrySidlistBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdExtractChEntryListParam p = new Wbmd.WbmdExtractChEntryListParam();

            p.idsList =new int[3];
            p.idsList[0] = 1;
            p.idsList[1] = 2;
            p.idsList[2] = 3;
            
            Wbmd.WbmdChannelEntryList c = new Wbmd.WbmdChannelEntryList();
            Wbmd.SXMError err = s.extractChEntrySidlist(p, c);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }
    
    /* Test normal extractChEntryChanlist*/
    public void  testExtractChEntryChanlist() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtractChEntryListParam p = new Wbmd.WbmdExtractChEntryListParam();

        p.idsList =new int[3];
        p.idsList[0] = 1;
        p.idsList[1] = 2;
        p.idsList[2] = 3;
        
        Wbmd.WbmdChannelEntryList c = new Wbmd.WbmdChannelEntryList();
        Wbmd.SXMError err = s.extractChEntryChanlist(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        for(int i = 0; i < c.chn.length; i++) {
            checkChannel(c.chn[i], i + 1);
        }
       
    }
    
    /* Test extractChEntrySidlist with broken url. DlException expected*/
    public void testExtractChEntryChanlistBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdExtractChEntryListParam p = new Wbmd.WbmdExtractChEntryListParam();

            p.idsList =new int[3];
            p.idsList[0] = 1;
            p.idsList[1] = 2;
            p.idsList[2] = 3;
            
            Wbmd.WbmdChannelEntryList c = new Wbmd.WbmdChannelEntryList();
            Wbmd.SXMError err = s.extractChEntryChanlist(p, c);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }
    
    /* Test normal extractSuperCatId*/
    public void  testExtractSuperCatId() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdCatExtractParam p = new Wbmd.WbmdCatExtractParam();
        p.catId = 1;
        Wbmd.WbmdSuperCatIdList c = new Wbmd.WbmdSuperCatIdList();
        Wbmd.SXMError err = s.extractSuperCatId(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        for(int i = 0; i < c.superCatId.length; i++) {
            assertEquals("Wrong 'superCatId' field", i+1, c.superCatId[i]);
        }
    }
    
    /* Test extractSuperCatId with broken url. DlException expected*/
    public void testExtractSuperCatIdBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdCatExtractParam p = new Wbmd.WbmdCatExtractParam();
            p.catId = 1;
            Wbmd.WbmdSuperCatIdList c = new Wbmd.WbmdSuperCatIdList();
            Wbmd.SXMError err = s.extractSuperCatId(p, c);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }

    private void fillValidExtListExtractParam(Wbmd.WbmdExtListExtractParam param) {
        if (param != null) {
            param.extExtractFilter = Wbmd.WbmdExtExtractFilterType.SXM_WBMD_EXT_EXTRACT_FILTER_ESID;
            param.count = 1;
            param.playTime = 2;
            param.eSid = 3;
        }
    }

    static void checkExtProgram(Wbmd.WbmdExtProgram obj) {
        assertNotNull(obj.playTime);
        assertEquals(1, obj.playTime.intValue());
        assertNotNull(obj.eSid);
        assertEquals(2, obj.eSid.intValue());
        assertNotNull(obj.progTitle);
        assertEquals("title", obj.progTitle);
        assertNotNull(obj.progDesc);
        assertEquals("description", obj.progDesc);
        assertNotNull(obj.lang);
        assertEquals("language", obj.lang);
        assertNotNull(obj.league);
        assertEquals(3, obj.league.intValue());
        assertNotNull(obj.hTeam);
        assertEquals(4, obj.hTeam.intValue());
        assertNotNull(obj.vTeam);
        assertEquals(5, obj.vTeam.intValue());
        assertNotNull(obj.bias);
        assertEquals(6, obj.bias.intValue());
        assertNotNull(obj.keyword);
        assertEquals("Wrong 'keyword' array size", 1, obj.keyword.length);
        assertEquals("kw1", obj.keyword[0]);
    }

    /* Test normal extractExtPgList*/
    public void  testExtractExtPgList() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtListExtractParam in = new Wbmd.WbmdExtListExtractParam();
        Wbmd.WbmdExtPgExtractListResult out = new Wbmd.WbmdExtPgExtractListResult();

        //Check with empty input param
        Wbmd.SXMError err = s.extractExtPgList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with NULL output param
        fillValidExtListExtractParam(in);
        err = s.extractExtPgList(in, null);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with invalid extExtractFilter
        fillValidExtListExtractParam(in);
        in.extExtractFilter = Wbmd.WbmdExtExtractFilterType.SXM_WBMD_EXT_EXTRACT_FILTER_NEW;
        err = s.extractExtPgList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with invalid count
        fillValidExtListExtractParam(in);
        in.count = 10;
        err = s.extractExtPgList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with invalid playTime
        fillValidExtListExtractParam(in);
        in.playTime = 10;
        err = s.extractExtPgList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with invalid eSid
        fillValidExtListExtractParam(in);
        in.eSid = 10;
        err = s.extractExtPgList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check valid input params for returning error code with filled output object
        fillValidExtListExtractParam(in);
        in.count = 2;
        err = s.extractExtPgList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_RESOURCE, err);
        assertNotNull(out.retList);
        assertEquals("Wrong 'retList' array size", 1, out.retList.length);
        checkExtProgram(out.retList[0]);
        assertNotNull(out.maxCount);
        assertEquals(out.maxCount.intValue(), 10);

        //Check valid input params
        fillValidExtListExtractParam(in);
        err = s.extractExtPgList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertNotNull(out.retList);
        assertEquals("Wrong 'retList' array size", 1, out.retList.length);
        checkExtProgram(out.retList[0]);
        assertNotNull(out.maxCount);
        assertEquals(out.maxCount.intValue(), 10);
    }

    /* Test extractExtPgList with broken url. DlException expected*/
    public void testExtractExtPgListBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdExtListExtractParam in = new Wbmd.WbmdExtListExtractParam();
            fillValidExtListExtractParam(in);
            Wbmd.WbmdExtPgExtractListResult out = new Wbmd.WbmdExtPgExtractListResult();
            Wbmd.SXMError err = s.extractExtPgList(in, out);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }

    static void checkExtCut(Wbmd.WbmdExtCut obj) {
        assertNotNull(obj.playTime);
        assertEquals(1, obj.playTime.intValue());
        assertNotNull(obj.eSid);
        assertEquals(2, obj.eSid.intValue());
        assertNotNull(obj.playPoint);
        assertEquals(3, obj.playPoint.intValue());
        assertNotNull(obj.pid);
        assertEquals(4, obj.pid.intValue());
        checkPid(obj.dpid);
        assertNotNull(obj.song);
        assertEquals("Song", obj.song);
        assertNotNull(obj.artist);
        assertEquals("Artist", obj.artist);
        assertNotNull(obj.artistID);
        assertEquals(5, obj.artistID.intValue());
        assertNotNull(obj.album);
        assertEquals("Album", obj.album);
        assertNotNull(obj.info);
        assertEquals("Info", obj.info);
        assertNotNull(obj.score);
        assertEquals("Score", obj.score);
    }

    /* Test normal extractExtCutList*/
    public void  testExtractExtCutList() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtListExtractParam in = new Wbmd.WbmdExtListExtractParam();
        Wbmd.WbmdExtCutExtractListResult out = new Wbmd.WbmdExtCutExtractListResult();

        //Check with empty input param
        Wbmd.SXMError err = s.extractExtCutList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with NULL output param
        fillValidExtListExtractParam(in);
        err = s.extractExtCutList(in, null);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with invalid extExtractFilter
        fillValidExtListExtractParam(in);
        in.extExtractFilter = Wbmd.WbmdExtExtractFilterType.SXM_WBMD_EXT_EXTRACT_FILTER_NEW;
        err = s.extractExtCutList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with invalid count
        fillValidExtListExtractParam(in);
        in.count = 10;
        err = s.extractExtCutList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with invalid playTime
        fillValidExtListExtractParam(in);
        in.playTime = 10;
        err = s.extractExtCutList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with invalid eSid
        fillValidExtListExtractParam(in);
        in.eSid = 10;
        err = s.extractExtCutList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check valid input params for returning error code with filled output object
        fillValidExtListExtractParam(in);
        in.count = 2;
        err = s.extractExtCutList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_RESOURCE, err);
        assertNotNull(out.retList);
        assertEquals("Wrong 'retList' array size", 1, out.retList.length);
        checkExtCut(out.retList[0]);
        assertNotNull(out.maxCount);
        assertEquals(out.maxCount.intValue(), 10);

        //Check valid input params
        fillValidExtListExtractParam(in);
        err = s.extractExtCutList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertNotNull(out.retList);
        assertEquals("Wrong 'retList' array size", 1, out.retList.length);
        checkExtCut(out.retList[0]);
        assertNotNull(out.maxCount);
        assertEquals(out.maxCount.intValue(), 10);
    }

    /* Test extractExtCutList with broken url. DlException expected*/
    public void testExtractExtCutListBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdExtListExtractParam in = new Wbmd.WbmdExtListExtractParam();
            fillValidExtListExtractParam(in);
            Wbmd.WbmdExtCutExtractListResult out = new Wbmd.WbmdExtCutExtractListResult();
            Wbmd.SXMError err = s.extractExtCutList(in, out);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }

    /* Test normal setExtCacheTime*/
    public void  testSetExtCacheTimeSet() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtCacheTimeParam in = new Wbmd.WbmdExtCacheTimeParam();

        Wbmd.SXMError err = s.setExtCacheTime(in);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        in.duration = 100;
        err = s.setExtCacheTime(in);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
    }
    
    /* Test setExtCacheTime with broken url. DlException expected*/
    public void testSetExtCacheTimeSetBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdExtCacheTimeParam in = new Wbmd.WbmdExtCacheTimeParam();
            in.duration = 100;
            Wbmd.SXMError err = s.setExtCacheTime(in);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }

    /* Test normal extractExtChAll*/
    public void  testExtractExtChAll() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtChannel out = new Wbmd.WbmdExtChannel();

        Wbmd.SXMError err = s.extractExtChAll(null);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        err = s.extractExtChAll(out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        assertNotNull(out.chn);
        assertEquals("Wrong 'chn' array size", 3, out.chn.length);
        assertNotNull(out.chn[0].eSid);
        assertEquals(0, out.chn[0].eSid.intValue());
        assertNotNull(out.chn[0].chnNum);
        assertEquals(1, out.chn[0].chnNum.intValue());
        assertNotNull(out.chn[0].chnListOrder);
        assertEquals(2, out.chn[0].chnListOrder.intValue());
        assertNotNull(out.chn[0].lang);
        assertEquals(3, out.chn[0].lang.intValue());
        assertNotNull(out.chn[0].categoryId);
        assertEquals(4, out.chn[0].categoryId.intValue());
        assertNotNull(out.chn[0].chnName);
        assertEquals("chnName", out.chn[0].chnName);
        assertNotNull(out.chn[0].chnDesc);
        assertEquals("chnDesc", out.chn[0].chnDesc);
        assertNotNull(out.chn[0].chnTxt1);
        assertEquals("chnTxt1", out.chn[0].chnTxt1);
        assertNotNull(out.chn[0].chnSDesc);
        assertEquals("chnSDesc", out.chn[0].chnSDesc);
        assertNotNull(out.chn[0].chnShortName);
        assertEquals("chnShortName", out.chn[0].chnShortName);
    }
    
    /* Test extractExtChAll with broken url. DlException expected*/
    public void testExtractExtChAllBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdExtChannel out = new Wbmd.WbmdExtChannel();
            Wbmd.SXMError err = s.extractExtChAll(out);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }

    /* Test normal extractExtChVersion*/
    public void  testExtractExtChVersion() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdVerExtCh out = new Wbmd.WbmdVerExtCh();

        Wbmd.SXMError err = s.extractExtChVersion(null);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        err = s.extractExtChVersion(out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        assertNotNull(out.extChTabState);
        assertEquals(Wbmd.WbmdTableState.SXM_WBMD_TABLE_STATE_COLLECTING, out.extChTabState);
        assertNotNull(out.extChTabVer);
        assertEquals(2, out.extChTabVer.intValue());
    }
    
    /* Test extractExtChVersion with broken url. DlException expected*/
    public void testExtractExtChVersionBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdVerExtCh out = new Wbmd.WbmdVerExtCh();
            Wbmd.SXMError err = s.extractExtChVersion(out);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }

    /* Test normal extractExtVersion*/
    public void  testExtractExtVersion() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtVer out = new Wbmd.WbmdExtVer();

        Wbmd.SXMError err = s.extractExtVersion(null);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        err = s.extractExtVersion(out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        assertNotNull(out.integratedVer);
        assertEquals(10, out.integratedVer.intValue());
        assertNotNull(out.extCatMemVer);
        assertEquals(9, out.extCatMemVer.intValue());
        assertNotNull(out.extChVer);
        assertEquals(5, out.extChVer.intValue());
    }
    
    /* Test extractExtVersion with broken url. DlException expected*/
    public void testExtractExtVersionBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdExtVer out = new Wbmd.WbmdExtVer();
            Wbmd.SXMError err = s.extractExtVersion(out);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }
}
