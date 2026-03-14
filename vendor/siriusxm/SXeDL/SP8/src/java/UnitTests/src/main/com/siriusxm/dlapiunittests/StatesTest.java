package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.States;
import com.sxm.sxedl.remote.Executor;

public class StatesTest extends DlTestCase {

    private States.MBR getValidMbr() {
        States.MBR mbr = new States.MBR();
        mbr.ll = new States.Point();
        mbr.ur = new States.Point();
        mbr.ll.lat = 20.0;
        mbr.ll.lon = -130.0;
        mbr.ur.lat = 50.0;
        mbr.ur.lon = -60.0;
        return mbr;
    }

    private States.MBR getInvalidMbr() {
        States.MBR mbr = new States.MBR();
        mbr.ll = new States.Point();
        mbr.ur = new States.Point();
        mbr.ll.lat = 21.0;
        mbr.ll.lon = -131.0;
        mbr.ur.lat = 51.0;
        mbr.ur.lon = -61.0;
        return mbr;
    }

    /**
     * Tests statesAbbr
     */
    public void testStatesAbbr() throws DlException {
        States s = getStates();
        assertNotNull("Null States", s);
        States.ParamId in = new States.ParamId();
        States.StateAbbrNameResult out = new States.StateAbbrNameResult();

        //negative test if id is set to 0
        in.id = 0;
        States.SXMError err = s.statesAbbr(in, out);
        assertEquals("Wrong error code", States.SXMError.SXM_ERR_PARAM, err);

        //normal test with valid id
        in.id = 7;
        err = s.statesAbbr(in, out);
        assertEquals("Wrong error code", States.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong result", "abbr", out.result);
    }

    /* Test statesAbbr with broken url. DlException expected */
    public void testStatesAbbrBroken() throws DlException {
        States s = getBrokenStates();
        assertNotNull("Null States", s);

        try {
            States.ParamId in = new States.ParamId();
            States.StateAbbrNameResult out = new States.StateAbbrNameResult();
            in.id = 7;
            States.SXMError err = s.statesAbbr(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /**
     * Tests statesInside
     */
    public void testStatesInside() throws DlException {
        States s = getStates();
        assertNotNull("Null States", s);
        States.StateInsideIn in = new States.StateInsideIn();
        States.StateInsideResult out = new States.StateInsideResult();

        //negative test if id is set to 0
        in.id = 0;
        States.Point p = new States.Point();
        p.lat = 5.0;
        p.lon = 7.0;
        in.point = p;
        States.SXMError err = s.statesInside(in, out);
        assertEquals("Wrong error code", States.SXMError.SXM_ERR_PARAM, err);

        //negative test if lat is invalid
        in.id = 9;
        p.lat = 3.0;
        p.lon = 7.0;
        in.point = p;
        err = s.statesInside(in, out);
        assertEquals("Wrong error code", States.SXMError.SXM_ERR_PARAM, err);

        //negative test if lon is invalid
        p.lat = 5.0;
        p.lon = 3.0;
        in.point = p;
        err = s.statesInside(in, out);
        assertEquals("Wrong error code", States.SXMError.SXM_ERR_PARAM, err);

        //normal test with valid params
        in.id = 9;
        p.lat = 5.0;
        p.lon = 7.0;
        in.point = p;
        err = s.statesInside(in, out);
        assertEquals("Wrong error code", States.SXMError.SXM_ERR_OK, err);
        assertTrue("Wrong result", out.result);
    }

    /* Test statesInside with broken url. DlException expected */
    public void testStatesInsideBroken() throws DlException {
        States s = getBrokenStates();
        assertNotNull("Null States", s);

        try {
            States.StateInsideIn in = new States.StateInsideIn();
            States.StateInsideResult out = new States.StateInsideResult();
            in.id = 9;
            States.Point p = new States.Point();
            p.lat = 5.0;
            p.lon = 7.0;
            States.SXMError err = s.statesInside(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /**
     * Tests statesLookup
     */
    public void testStatesLookup() throws DlException {
        States s = getStates();
        assertNotNull("Null States", s);
        States.StateLookupIn in = new States.StateLookupIn();
        States.StateLookupResult out = new States.StateLookupResult();

        //Check for invalid mbr
        in.mbr = getInvalidMbr();
        in.lvl = States.ChkLvl.CHECK_EACH_COUNTY_MBR;
        States.SXMError err = s.statesLookup(in, out);
        assertEquals("Wrong error code", States.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid doc
        in.mbr = getValidMbr();
        in.lvl = States.ChkLvl.CHECK_AT_STATE_MBR;
        err = s.statesLookup(in, out);
        assertEquals("Wrong error code", States.SXMError.SXM_ERR_PARAM, err);

        //normal test with valid params
        in.lvl = States.ChkLvl.CHECK_EACH_COUNTY_MBR;
        err = s.statesLookup(in, out);
        assertEquals("Wrong error code", States.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null array", out.states);
        assertTrue("Wrong error states", checkArray(out.states, 5));
    }

    /* Test statesLookup with broken url. DlException expected */
    public void testStatesLookupBroken() throws DlException {
        States s = getBrokenStates();
        assertNotNull("Null States", s);

        try {
            States.StateLookupIn in = new States.StateLookupIn();
            States.StateLookupResult out = new States.StateLookupResult();
            in.lvl = States.ChkLvl.CHECK_EACH_COUNTY_MBR;
            in.mbr = getValidMbr();
            States.SXMError err = s.statesLookup(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    /**
     * Tests statesName
     */
    public void testStatesName() throws DlException {
        States s = getStates();
        assertNotNull("Null States", s);
        States.ParamId in = new States.ParamId();
        States.StateAbbrNameResult out = new States.StateAbbrNameResult();

        //negative test if id is set to 0
        in.id = 0;
        States.SXMError err = s.statesName(in, out);
        assertEquals("Wrong error code", States.SXMError.SXM_ERR_PARAM, err);

        //normal test with valid id
        in.id = 7;
        err = s.statesName(in, out);
        assertEquals("Wrong error code", States.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong result", "name", out.result);
    }

    /* Test statesName with broken url. DlException expected */
    public void testStatesNameBroken() throws DlException {
        States s = getBrokenStates();
        assertNotNull("Null States", s);

        try {
            States.ParamId in = new States.ParamId();
            States.StateAbbrNameResult out = new States.StateAbbrNameResult();
            in.id = 7;
            States.SXMError err = s.statesName(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             States.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(States.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }
}
