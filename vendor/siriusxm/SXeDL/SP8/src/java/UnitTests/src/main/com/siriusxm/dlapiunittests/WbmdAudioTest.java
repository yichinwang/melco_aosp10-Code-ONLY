
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.Wbmd;
import com.sxm.sxedl.DlException;

public class WbmdAudioTest extends DlTestCase {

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

    private void checkChHeader(Wbmd.WbmdChannelHeader h) {
        assertEquals(2, h.maxBackSkip.intValue());
        assertEquals(3, h.maxFwdSkip.intValue());
        assertEquals(4, h.backSkipDur.intValue());
        assertEquals(5, h.fwdSkipDur.intValue());
        assertEquals(6, h.maxLovedSongsDur.intValue());
        assertEquals(7, h.maxLovedSongCount.intValue());
    }

    private void checkChannel(Wbmd.WbmdChannelEntry c, int expectedId) {
        assertEquals(expectedId, c.sid.intValue());
        assertEquals(expectedId + 1, c.chnNum.intValue());
        assertEquals("channel name", c.chnName);
        assertEquals("channel description", c.chnDesc);
        assertEquals(3, c.xL.intValue());
        assertEquals(4, c.chnListOrder.intValue());
        assertEquals(5, c.playOnSelect.intValue());
        assertEquals(6, c.chnConType.intValue());
        assertEquals(7, c.iRNavClass.intValue());
        assertEquals(8, c.lang.intValue());
        assertEquals(9, c.primaryCat.intValue());
        assertEquals("ch txt1", c.chnTxt1);
        assertEquals("ch name", c.chnShortName);
        assertEquals(10, c.aff2.length);
        for(int i = 0; i < c.aff2.length; i++) {
            assertEquals(i + 1, c.aff2[i]);
        }
    }

    private void checkAudioChannel(Wbmd.WbmdAudioChannelObject c) {
        checkChHeader(c.chHeader);
        checkChannel(c.chEntry, 1);
        assertTrue(c.attr.freetoair);
        assertFalse(c.attr.unavailable);
        assertNotNull(c.chanLogo);
        assertNotNull(c.catLogo);
        assertNotNull(c.scatLogo);
    }

    private void checkCut(Wbmd.WbmdCut c) {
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

    private void checkSeg(Wbmd.WbmdSegment s) {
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

    private void checkPg(Wbmd.WbmdProgram p) {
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


    /* Test normal get version */
    public void testVersion() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.Version out = new Wbmd.Version();

        Wbmd.SXMError err = s.version(out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.version);
    }


    /* Test extractCat() */
    public void testExtractAudioCategory() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtractAudioCategoryIn p = new Wbmd.WbmdExtractAudioCategoryIn();
        p.catId = 1;
        Wbmd.WbmdAudioCategoryObject c = new Wbmd.WbmdAudioCategoryObject();
        Wbmd.SXMError err = s.extractAudioCategory(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkCat(c.catInfo, 2);
    }

    /* Test extractCat() with broken url. DlException expected  */
    public void testExtractAudioCategoryBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdExtractAudioCategoryIn p = new Wbmd.WbmdExtractAudioCategoryIn();
            p.catId = 1;
            Wbmd.WbmdAudioCategoryObject c = new Wbmd.WbmdAudioCategoryObject();
            Wbmd.SXMError err = s.extractAudioCategory(p, c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractAudioCategoryList() */
    public void testExtractAudioCategoryList() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtractAudioCategoryListIn p = new Wbmd.WbmdExtractAudioCategoryListIn();
        p.subscribedOnly = true;
        Wbmd.WbmdAudioCategoryList l = new Wbmd.WbmdAudioCategoryList();
        Wbmd.SXMError err = s.extractAudioCategoryList(p, l);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        Wbmd.WbmdAllCat c = l.catList;

        assertEquals(3, c.cat.length);
        for(int i = 0; i < c.cat.length; i++) {
            checkCat(c.cat[i], i + 1);
        }
    }

    /* Test extractAudioCategoryList() with broken url. DlException expected  */
    public void testExtractAudioCategoryListBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdExtractAudioCategoryListIn p = new Wbmd.WbmdExtractAudioCategoryListIn();
            Wbmd.WbmdAudioCategoryList l = new Wbmd.WbmdAudioCategoryList();
            Wbmd.SXMError err = s.extractAudioCategoryList(p, l);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }


    /* Test extractAudioSuperCategory() */
    public void testExtractAudioSuperCategory() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtractAudioSuperCategoryIn p = new Wbmd.WbmdExtractAudioSuperCategoryIn();
        p.superCatId = 1;
        Wbmd.WbmdAudioSuperCategoryObject c = new Wbmd.WbmdAudioSuperCategoryObject();
        Wbmd.SXMError err = s.extractAudioSuperCategory(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkSuperCategory(c.superCatInfo, 2);
    }

    /* Test extractAudioSuperCategory() with broken url. DlException expected  */
    public void testExtractAudioSuperCategoryBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdExtractAudioSuperCategoryIn p = new Wbmd.WbmdExtractAudioSuperCategoryIn();
            p.superCatId = 1;
            Wbmd.WbmdAudioSuperCategoryObject c = new Wbmd.WbmdAudioSuperCategoryObject();
            Wbmd.SXMError err = s.extractAudioSuperCategory(p, c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractAudioSuperCategoryList() */
    public void testExtractAudioSuperCategoryList() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdAudioSuperCategoryList c = new Wbmd.WbmdAudioSuperCategoryList();
        Wbmd.SXMError err = s.extractAudioSuperCategoryList(c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        assertEquals(3, c.superCatList.cat.length);
        for(int i = 0; i < c.superCatList.cat.length; i++) {
            checkSuperCategory(c.superCatList.cat[i], i + 1);
        }
    }

    /* Test extractAudioSuperCategoryList() with broken url. DlException expected  */
    public void testExtractAudioSuperCategoryListBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdAudioSuperCategoryList c = new Wbmd.WbmdAudioSuperCategoryList();
            Wbmd.SXMError err = s.extractAudioSuperCategoryList(c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractAudioChannel() */
    public void testExtractAudioChannel() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtractAudioChannelIn p = new Wbmd.WbmdExtractAudioChannelIn();
        p.sid = 1;
        p.subscribedOnly = true;
        p.bckgnd = Wbmd.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_LIGHT;
        Wbmd.WbmdAudioChannelObject c = new Wbmd.WbmdAudioChannelObject();
        Wbmd.SXMError err = s.extractAudioChannel(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        checkAudioChannel(c);
    }

    /* Test extractAudioChannel() with broken url. DlException expected  */
    public void testExtractAudioChannelBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdExtractAudioChannelIn p = new Wbmd.WbmdExtractAudioChannelIn();
            p.sid = 1;
            p.subscribedOnly = true;
            p.bckgnd = Wbmd.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_LIGHT;
            Wbmd.WbmdAudioChannelObject c = new Wbmd.WbmdAudioChannelObject();
            Wbmd.SXMError err = s.extractAudioChannel(p, c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractAudioChannelList() */
    public void testExtractAudioChannelList() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtractAudioChannelListIn p = new Wbmd.WbmdExtractAudioChannelListIn();
        p.category = 1;
        p.subscribedOnly = true;
        Wbmd.WbmdAudioChannelList c = new Wbmd.WbmdAudioChannelList();
        Wbmd.SXMError err = s.extractAudioChannelList(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkChHeader(c.channelInfo.header);

        assertEquals(3, c.channelInfo.chn.length);
        for(int i = 0; i < c.channelInfo.chn.length; i++) {
            checkChannel(c.channelInfo.chn[i], i + 1);
        }
        for(int i = 0; i < c.attribInfo.length; i++) {
            assertTrue(c.attribInfo[i].attr.freetoair);
            assertFalse(c.attribInfo[i].attr.unavailable);
        }
    }

    /* Test extractAudioChannelList() with broken url. DlException expected  */
    public void testExtractAudioChannelListBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdExtractAudioChannelListIn p = new Wbmd.WbmdExtractAudioChannelListIn();
            p.category = 1;
            p.subscribedOnly = true;
            Wbmd.WbmdAudioChannelList c = new Wbmd.WbmdAudioChannelList();
            Wbmd.SXMError err = s.extractAudioChannelList(p, c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractAudioContent() */
    public void testExtractAudioContent() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtractAudioContentIn p = new Wbmd.WbmdExtractAudioContentIn();
        p.sid = 1;
        p.bckgnd = Wbmd.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_LIGHT;
        Wbmd.WbmdAudioContentObject c = new Wbmd.WbmdAudioContentObject();
        Wbmd.SXMError err = s.extractAudioContent(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkAudioChannel(c.ch);
        checkCut(c.cut);
        checkSeg(c.seg);
        checkPg(c.prog);
        checkCut(c.cutLA);
        checkSeg(c.segLA);
        checkPg(c.progLA);
    }

    /* Test extractAudioContentBroken() with broken url. DlException expected  */
    public void testExtractAudioContentBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdExtractAudioContentIn p = new Wbmd.WbmdExtractAudioContentIn();
            p.sid = 1;
            p.bckgnd = Wbmd.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_LIGHT;
            Wbmd.WbmdAudioContentObject c = new Wbmd.WbmdAudioContentObject();
            Wbmd.SXMError err = s.extractAudioContent(p, c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractAudioNowPlayContent() */
    public void testExtractAudioNowPlayContent() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtractAudioNowPlayContentIn p = new Wbmd.WbmdExtractAudioNowPlayContentIn();
        p.bckgnd = Wbmd.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_DARK;
        Wbmd.WbmdAudioContentObject c = new Wbmd.WbmdAudioContentObject();
        Wbmd.SXMError err = s.extractAudioNowPlayContent(p, c);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);

        checkAudioChannel(c.ch);
        checkCut(c.cut);
        checkSeg(c.seg);
        checkPg(c.prog);
        checkCut(c.cutLA);
        checkSeg(c.segLA);
        checkPg(c.progLA);
    }

    /* Test extractAudioNowPlayContentBroken() with broken url. DlException expected  */
    public void testExtractAudioNowPlayContentBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);

        try {
            Wbmd.WbmdExtractAudioNowPlayContentIn p = new Wbmd.WbmdExtractAudioNowPlayContentIn();
            p.bckgnd = Wbmd.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_LIGHT;
            Wbmd.WbmdAudioContentObject c = new Wbmd.WbmdAudioContentObject();
            Wbmd.SXMError err = s.extractAudioNowPlayContent(p, c);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

}
