
package com.siriusxm.dlapiunittests.gen8;

import com.sxm.sxedl.Wbmd;
import com.sxm.sxedl.DlException;

public class WbmdTest extends DlTestCase {

    private static void fillOverrides(Wbmd.Overrides o) {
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
            Wbmd.SXMError err = s.extractChWattrSortSidlist(p, c);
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
            Wbmd.SXMError err = s.extractChEntrySortSidlist(p, c);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }    
    /* Test normal extractFlashPad*/
    public void  testExtractFlashPad() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdFlashPadExtractParam in = new Wbmd.WbmdFlashPadExtractParam();
        Wbmd.WbmdFlashPadEntry out = new Wbmd.WbmdFlashPadEntry();

        //Check with empty input param
        Wbmd.SXMError err = s.extractFlashPad(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with NULL output param
        in.campaignId = "HH";
        err = s.extractFlashPad(in, null);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with invalid campaignId
        in.campaignId = "AA";
        err = s.extractFlashPad(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_INVAL, err);

        //Check valid input params
        in.campaignId = "HH";
        err = s.extractFlashPad(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertNotNull(out.id);
        assertEquals("HH", out.id);
        assertNotNull(out.text1);
        assertEquals("text1", out.text1);
        assertNotNull(out.text2);
        assertEquals("text2", out.text2);
        assertNotNull(out.text3);
        assertEquals("text3", out.text3);
    }

    /* Test extractFlashPad with broken url. DlException expected*/
    public void testExtractFlashPadBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdFlashPadExtractParam in = new Wbmd.WbmdFlashPadExtractParam();
            in.campaignId = "HH";
            Wbmd.WbmdFlashPadEntry out = new Wbmd.WbmdFlashPadEntry();
            s.extractFlashPad(in, out);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }
    
    static void checkWbmdAct(Wbmd.WbmdAct obj) {
        assertNotNull(obj.mRef);
        assertEquals(1, obj.mRef.intValue());
        assertNotNull(obj.actionCode);
        assertEquals(2, obj.actionCode.intValue());
        assertNotNull(obj.actionParam0);
        assertEquals("actionParam0", obj.actionParam0);
        assertNotNull(obj.actionParam1);
        assertEquals("actionParam1", obj.actionParam1);
        assertNotNull(obj.actionParam2);
        assertEquals("actionParam2", obj.actionParam2);
        assertNotNull(obj.actionParam3);
        assertEquals("actionParam3", obj.actionParam3);
        assertNotNull(obj.actionParam4);
        assertEquals("actionParam4", obj.actionParam4);
        assertNotNull(obj.actionParam5);
        assertEquals("actionParam5", obj.actionParam5);
        assertNotNull(obj.actionParam6);
        assertEquals("actionParam6", obj.actionParam6);
        assertNotNull(obj.actionParam7);
        assertEquals("actionParam7", obj.actionParam7);
    }
    
    /* Test normal extractAct*/
    public void  testExtractAct() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdActExtractParam in = new Wbmd.WbmdActExtractParam();
        Wbmd.WbmdAct out = new Wbmd.WbmdAct();

        //Check with empty input param
        Wbmd.SXMError err = s.extractAct(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_INVAL, err);

        //Check with NULL output param
        in.mRef = 1;
        err = s.extractAct(in, null);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with invalid mRef
        in.mRef = 2;
        err = s.extractAct(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_INVAL, err);

        //Check valid input params
        in.mRef = 1;
        err = s.extractAct(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        checkWbmdAct(out);
    }

    /* Test extractAct with broken url. DlException expected*/
    public void testExtractActBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdActExtractParam in = new Wbmd.WbmdActExtractParam();
            in.mRef = 1;
            Wbmd.WbmdAct out = new Wbmd.WbmdAct();
            s.extractAct(in, out);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }
    
    /* Test normal extractActList*/
    public void  testExtractActList() throws DlException{
        Wbmd s = getWbmd();
        assertNotNull("Null Wbmd", s);

        Wbmd.WbmdActListExtractParam in = new Wbmd.WbmdActListExtractParam();
        Wbmd.WbmdActExtractListResult out = new Wbmd.WbmdActExtractListResult();

        //Check with empty input param
        Wbmd.SXMError err = s.extractActList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_INVAL, err);

        //Check with NULL output param
        in.sid = 1;
        in.count = 2;
        err = s.extractActList(in, null);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_PARAM, err);

        //Check with invalid sid
        in.sid = 10;
        in.count = 2;
        err = s.extractActList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_INVAL, err);

        //Check with invalid count
        in.sid = 1;
        in.count = 20;
        err = s.extractActList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_INVAL, err);

        //Check valid input params
        in.sid = 1;
        in.count = 2;
        err = s.extractActList(in, out);
        assertEquals("Wrong error code", Wbmd.SXMError.SXM_ERR_OK, err);
        assertNotNull(out.retList);
        assertEquals("Wrong 'retList' array size", 1, out.retList.length);
        checkWbmdAct(out.retList[0]);
        assertNotNull(out.maxCount);
        assertEquals(1, out.maxCount.intValue());
    }

    /* Test extractActList with broken url. DlException expected*/
    public void testExtractActListBroken() throws DlException {
        Wbmd s = getBrokenWbmd();
        assertNotNull("Null Wbmd", s);
        try {
            Wbmd.WbmdActListExtractParam in = new Wbmd.WbmdActListExtractParam();
            in.sid = 1;
            in.count = 2;
            Wbmd.WbmdActExtractListResult out = new Wbmd.WbmdActExtractListResult();
            s.extractActList(in, out);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }
}
