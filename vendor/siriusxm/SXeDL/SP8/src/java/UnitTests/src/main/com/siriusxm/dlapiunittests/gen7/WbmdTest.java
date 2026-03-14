
package com.siriusxm.dlapiunittests.gen7;

import com.sxm.sxedl.Wbmd;
import com.sxm.sxedl.DlException;

public class WbmdTest extends DlTestCase {
	
    public static void fillWbmdAudioStartParams(Wbmd.WbmdAudioStartParams in) {
        in.dbgLvl = 0xfefefefe;
        in.sid = 28;
        in.overrides = new Wbmd.Overrides();
        fillOverrides(in.overrides);
        in.sound = new Wbmd.AudioSoundObject();
        in.sound.volume = 10;
        in.sound.mute = true;
        in.sound.tone = new int[1];
        in.sound.tone[0] = 1;
        in.sound.equ = new int[1];
        in.sound.equ[0] = 2;
        in.preferLineupEvents = false;
        in.wbmdServices = new Wbmd.WbmdAudioServices();
        in.wbmdServices.pix = true;
        in.wbmdServices.cclogo = true;
        in.wbmdServices.bcatimage = true;
        in.wbmdServices.slogo = true;
        in.wbmdRequest = new Wbmd.WbmdRequestParam();
        in.wbmdRequest.filterData = true;
        in.wbmdRequest.filterPend = true;
        in.wbmdRequest.filterRepeatMref = true;
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);
        
        Wbmd.WbmdAudioStartParams in = new Wbmd.WbmdAudioStartParams();
        fillWbmdAudioStartParams(in);
        Wbmd.SXMError err = s.startAudio(in);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
    }

    private static void fillOverrides(Wbmd.Overrides o) {
        o.freetoair = true;
        o.skipped = true;
        o.locked = true;
        o.mature = true;
        o.unsubscribed = true;
        o.unrestricted = true;
    }
    
    private void checkWbmdId(Wbmd.WbmdId id, int expectedId) {
        assertEquals(expectedId, id.sid.intValue());
        assertEquals(expectedId + 1, id.chnNum.intValue());
        assertEquals(id.catId.intValue(), 1);
        assertEquals(id.wAttr.intValue(), 4);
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
    
    /* Test normal extractChWattrSortSidlist*/
    public void  testExtractChWattrSortSidlist() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtractChSortSidlistParam p = new Wbmd.WbmdExtractChSortSidlistParam();

        p.catId = 1;
        p.overrides = new Wbmd.Overrides();
        fillOverrides(p.overrides);
        p.sidList =new int[3];
        p.sidList[0] = 1;
        p.sidList[1] = 2;
        p.sidList[2] = 3;
        p.sort = Wbmd.ChanSortBy.SORT_CHNUM;
        Wbmd.WbmdChanAttr c = new Wbmd.WbmdChanAttr();
        Wbmd.SXMError err = s.extractChWattrSortSidlist(p, c);

        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        checkChHeader(c.header);
        for(int i = 0; i < c.wbmdId.length; i++) {
            checkWbmdId(c.wbmdId[i], i + 1);
        }
       
    }
    
    /* Test extractChWattrSortSidlist with broken url. DlException expected*/
    public void testExtractChWattrSortSidlistBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdExtractChSortSidlistParam p = new Wbmd.WbmdExtractChSortSidlistParam();

            p.catId = 1;
            p.overrides = new Wbmd.Overrides();
            fillOverrides(p.overrides);
            p.sidList =new int[3];
            p.sidList[0] = 1;
            p.sidList[1] = 2;
            p.sidList[2] = 3;
            p.sort = Wbmd.ChanSortBy.SORT_CHNUM;
            Wbmd.WbmdChanAttr c = new Wbmd.WbmdChanAttr();
            s.extractChWattrSortSidlist(p, c);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }
   
    
    /* Test normal extractChEntrySortSidlist*/
    public void  testExtractChEntrySortSidlist() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdExtractChSortSidlistParam p = new Wbmd.WbmdExtractChSortSidlistParam();

        p.catId = 1;
        p.overrides = new Wbmd.Overrides();
        fillOverrides(p.overrides);
        p.sidList =new int[3];
        p.sidList[0] = 1;
        p.sidList[1] = 2;
        p.sidList[2] = 3;
        p.sort = Wbmd.ChanSortBy.SORT_SIDNUM;
        Wbmd.WbmdChannel c = new Wbmd.WbmdChannel();
        Wbmd.SXMError err = s.extractChEntrySortSidlist(p, c);

        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        checkChHeader(c.header);
        for(int i = 0; i < c.chn.length; i++) {
            checkChannel(c.chn[i], i + 1);
        }
       
    }
    
    /* Test extractChEntrySortSidlist with broken url. DlException expected*/
    public void testExtractChEntrySortSidlistBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdExtractChSortSidlistParam p = new Wbmd.WbmdExtractChSortSidlistParam();
            p.catId = 1;
            p.overrides = new Wbmd.Overrides();
            fillOverrides(p.overrides);
            p.sidList =new int[3];
            p.sidList[0] = 1;
            p.sidList[1] = 2;
            p.sidList[2] = 3;
            p.sort = Wbmd.ChanSortBy.SORT_SIDNUM;
            Wbmd.WbmdChannel c = new Wbmd.WbmdChannel();
            s.extractChEntrySortSidlist(p, c);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }
}
