package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Ev;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class EvTest extends DlTestCase {

    private Ev.MBR getValidMbr() {
        Ev.MBR mbr = new Ev.MBR();
        mbr.ll = new Ev.Point();
        mbr.ur = new Ev.Point();
        mbr.ll.lat = 20.0;
        mbr.ll.lon = -130.0;
        mbr.ur.lat = 50.0;
        mbr.ur.lon = -60.0;
        return mbr;
    }

    private Ev.Point getValidLocation() {
        Ev.Point location = new Ev.Point();
        location.lat = 30;
        location.lon = -100;
        return location;
    }

    private void startEv(Ev s) throws DlException {
        assertNotNull("Null Ev", s);

        Ev.DataServiceStartParams in = new Ev.DataServiceStartParams();
        in.dbgLvl = 1;
        Ev.SXMError err = s.start(in);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Ev.SERVICE_NAME, Ev.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        startEv(s);
    }

    /* Test normal request with valid parameters */
    public void testRequest0() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        Ev.GeoRequestParam in = new Ev.GeoRequestParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        Ev.SXMError err = s.request(in);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
    }

    /* Test request if missed location optional field */
    public void testRequest1() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        Ev.GeoRequestParam in = new Ev.GeoRequestParam();
        in.mbr = getValidMbr();

        Ev.SXMError err = s.request(in);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
    }

    /* Test request if missed mbr required field */
    public void testRequest2() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        Ev.GeoRequestParam in = new Ev.GeoRequestParam();
        in.location = getValidLocation();
        Ev.SXMError err = s.request(in);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequest3() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);
        Ev.GeoRequestParam in = new Ev.GeoRequestParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        try {
            Ev.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal modify with valid parameters */
    public void testModify0() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        Ev.GeoModifyParam in = new Ev.GeoModifyParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        Ev.SXMError err = s.modify(in);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal modify without optional parameters */
    public void testModify1() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        Ev.GeoModifyParam in = new Ev.GeoModifyParam();
        Ev.SXMError err = s.modify(in);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
    }

    /* Test modify with broken url. DlException expected */
    public void testModify2() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);
        Ev.GeoModifyParam in = new Ev.GeoModifyParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        try {
            Ev.SXMError err = s.modify(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal remove */
    public void testRemove0() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        Ev.SXMError err = s.remove();
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemove1() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);
        try {
            Ev.SXMError err = s.remove();
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get status */
    public void testStatus0() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        Ev.Status status = new Ev.Status();
        Ev.SXMError err = s.status(status);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", status.service.value(), 1);
        assertEquals("Wrong data", status.substate.value(), 2);
    }

    /* Test get status with broken url. DlException expected */
    public void testStatus1() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);
        try {
            Ev.Status status = new Ev.Status();
            Ev.SXMError err = s.status(status);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get version */
    public void testVersion0() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        Ev.Version ver = new Ev.Version();
        Ev.SXMError err = s.version(ver);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", ver.version, 1);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersion1() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);
        try {
            Ev.Version ver = new Ev.Version();
            Ev.SXMError err = s.version(ver);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get debug level */
    public void testGetDebug0() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        Ev.DebugLevel db = new Ev.DebugLevel();
        Ev.SXMError err = s.getDebugLevel(db);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", db.level, 1);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebug1() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);
        try {
            Ev.DebugLevel db = new Ev.DebugLevel();
            Ev.SXMError err = s.getDebugLevel(db);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal set debug level with valid parameters */
    public void testSetDebug0() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        Ev.DebugLevel db = new Ev.DebugLevel();
        db.level = 1;
        Ev.SXMError err = s.setDebugLevel(db);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal set debug level without required parameters */
    public void testSetDebug1() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);
        Ev.SXMError err = s.setDebugLevel(null);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebug2() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);
        try {
            Ev.DebugLevel db = new Ev.DebugLevel();
            db.level = 1;
            Ev.SXMError err = s.setDebugLevel(db);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extract image with required parameters */
    public void testExtract0() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        Ev.GeoExtractParam in = new Ev.GeoExtractParam();
        Ev.EvExtractResult out = new Ev.EvExtractResult();

        Ev.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        Ev.EvLocation evloc = out.data[0];
        assertEquals("Wrong id", new Integer(1), evloc.id);
        assertEquals("Wrong extract_condition_flags", new Integer(2), evloc.extract_condition_flags);
        assertEquals("Wrong user_category_flags", new Integer(10), evloc.user_category_flags);
        assertEquals("Wrong lat", new Double(4.0), evloc.lat);
        assertEquals("Wrong lon", new Double(3.0), evloc.lon);
        assertEquals("Wrong distance", new Double(5.0), evloc.distance);
        assertEquals("Wrong version", new Integer(6), evloc.version);
        assertEquals("Wrong ctauver", new Integer(7), evloc.ctauver);
        assertEquals("Wrong logo", new Integer(8), evloc.logo);
        assertEquals("Wrong name", "name", evloc.name);
        assertEquals("Wrong ldesc", "ldesc", evloc.ldesc);
        assertEquals("Wrong addr", "address", evloc.addr);
        assertEquals("Wrong city", "city", evloc.city);
        assertEquals("Wrong zip", "zip", evloc.zip);
        assertEquals("Wrong phone", "phone", evloc.phone);
        assertEquals("Wrong time", new Integer(9), evloc.time);
        assertEquals("Wrong brand", "brand", evloc.brand);
        assertEquals("Wrong state", "state", evloc.state);

        Ev.EvAmenities amen = evloc.amenity;
        assertEquals("Wrong acceptCards", Ev.FourState.FOUR_STATE_TRUE, amen.acceptCards);
        assertEquals("Wrong acceptCash", Ev.FourState.FOUR_STATE_UNKNOWN, amen.acceptCash);
        assertEquals("Wrong acceptReservation", Ev.FourState.FOUR_STATE_FALSE, amen.acceptReservation);
        assertEquals("Wrong open24h", Ev.FourState.FOUR_STATE_RESERVED, amen.open24h);
        assertEquals("Wrong serviceCards", Ev.FourState.FOUR_STATE_TRUE, amen.serviceCards);

        Ev.EvCharger[] chargers = evloc.charger;
        assertNotNull("Null charger[]", chargers);
        assertEquals("Wrong array size", 1, chargers.length);
        Ev.EvCharger c = chargers[0];
        assertEquals("Wrong available", new Integer(1), c.available);

        Ev.EvChargerDesc desc = c.desc;
        assertEquals("Wrong ldesc", "ldesc", desc.ldesc);
        assertEquals("Wrong sdesc", "sdesc", desc.sdesc);

        assertEquals("Wrong inuse", new Integer(2), c.inuse);
        assertEquals("Wrong offline", new Integer(3), c.offline);
        assertEquals("Wrong total", new Integer(4), c.total);
        assertEquals("Wrong type", new Integer(5), c.type);
    }

    /* Test normal extract without optional input parameters */
    public void testExtract1() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        Ev.EvExtractResult out = new Ev.EvExtractResult();

        Ev.SXMError err = s.extract(null, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal extract with broken url. DlException expected  */
    public void testExtract2() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);

        Ev.GeoExtractParam in = new Ev.GeoExtractParam();
        Ev.EvExtractResult out = new Ev.EvExtractResult();

        try {
            Ev.SXMError err = s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal get distance to closest edge of MBR with required parameters */
    public void testClosestMbrEdge0() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        Ev.Point in = new Ev.Point();
        //in.lat = 40.0;
        //in.lon = -100.0;
        Ev.CheckPointResponse out = new Ev.CheckPointResponse();

        Ev.SXMError err = s.closest(in, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal get distance to closest edge of MBR without input required parameters */
    public void testClosestMbrEdge1() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        Ev.CheckPointResponse out = new Ev.CheckPointResponse();

        Ev.SXMError err = s.closest(null, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test normal get distance to closest edge of MBR with broken url. DlException expected  */
    public void testClosestMbrEdge2() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);

        Ev.Point in = new Ev.Point();
        Ev.CheckPointResponse out = new Ev.CheckPointResponse();

        try {
            Ev.SXMError err = s.closest(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal get distance to furthest edge of MBR with required parameters */
    public void testFurthestMbrEdge0() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        Ev.Point in = new Ev.Point();
        Ev.CheckPointResponse out = new Ev.CheckPointResponse();

        Ev.SXMError err = s.furthest(in, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal get distance to furthest edge of MBR without input required parameters */
    public void testFurthestMbrEdge1() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        Ev.CheckPointResponse out = new Ev.CheckPointResponse();

        Ev.SXMError err = s.furthest(null, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test normal get distance to furthest edge of MBR with broken url. DlException expected  */
    public void testFurthestMbrEdge2() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);

        Ev.Point in = new Ev.Point();
        Ev.CheckPointResponse out = new Ev.CheckPointResponse();

        try {
            Ev.SXMError err = s.furthest(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal get logo with required parameters */
    public void testGetLogo0() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        Ev.EvLogoRequestParam in = new Ev.EvLogoRequestParam();
        in.type = Ev.EvLogoType.TYPE_LOGO_HIRES;
        in.id = 0;
        Ev.EVLogo out = new Ev.EVLogo();

        Ev.SXMError err = s.logo(in, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
        
        final Ev.Image limg = out.img;
        assertEquals("Wrong igs image format", limg.format, Ev.ImageFormat.SXM_IMAGE_PNG);
        assertEquals("wrong igs image size", limg.size.intValue(), 15);
        
        final Ev.ImageDesc limgdescr = limg.desc;
        assertEquals("wrong igs image type", limgdescr.type, "test_type");
        assertEquals("wrong igs image module", limgdescr.module, "test_module");
        assertEquals("wrong igs image file", limgdescr.file, "test.png");
    }

    /* Test normal get logo with error parameters */
    public void testGetLogo1() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        Ev.EVLogo out = new Ev.EVLogo();
        Ev.SXMError err = s.logo(null, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test get logo with broken url. DlException expected */
    public void testGetLogo2() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);
        try {
            Ev.EvLogoRequestParam in = new Ev.EvLogoRequestParam();
            Ev.EVLogo out = new Ev.EVLogo();
            Ev.SXMError err = s.logo(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal set ppoi without optional input parameters */
    public void testSetPPOI() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        // Check for null ppoiList
        Ev.PpoiSetParam in = new Ev.PpoiSetParam();
        in.ppoiList = null;
        Ev.SXMError err = s.ppoiset(in);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);

        // Check for empty ppoiList
        Ev.PpoiSpec[] empty_ppoiList = new Ev.PpoiSpec[0];
        in.ppoiList = empty_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);

        // Check for invalid ppoiList
        Ev.PpoiSpec ps = new Ev.PpoiSpec();
        ps.ppoi_id = 0;
        ps.type_flags = 0;
        Ev.PpoiSpec[] invalid_ppoiList = {ps};
        in.ppoiList = invalid_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_PARAM, err);

        // Check for valid ppoiList
        ps.ppoi_id = 7;
        ps.type_flags = 7;
        Ev.PpoiSpec[] valid_ppoiList = {ps};
        in.ppoiList = valid_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
    }

    /* Test set ppoi with broken url. DlException expected  */
    public void testSetPPOIBroken() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);

        Ev.PpoiSetParam in = new Ev.PpoiSetParam();
        Ev.PpoiSpec ps = new Ev.PpoiSpec();
        ps.ppoi_id = 7;
        ps.type_flags = 7;
        Ev.PpoiSpec[] valid_ppoiList = {ps};
        in.ppoiList = valid_ppoiList;

        try {
            Ev.SXMError err = s.ppoiset(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extract ppoi image with required parameters */
    public void testExtractPPOI() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        Ev.PoiExtractParam in = new Ev.PoiExtractParam();
        Ev.EvExtractResult out = new Ev.EvExtractResult();

        //Check for null mbr
        in.mbr = null;
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        Ev.SXMError err = s.poiextract(in, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);

        //Check for invalid filters
        in.mbr = getValidMbr();
        in.extract_condition_flags = 0;
        in.user_category_flags = 0;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid mbr
        in.mbr = getValidMbr();
        in.mbr.ll.lat = 0;
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_PARAM, err);

        //Check normal extract without filtermask
        in.mbr = getValidMbr();
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);

        //Check for valid params
        in.mbr = getValidMbr();
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        Ev.EvLocation evloc = out.data[0];
        assertEquals("Wrong id", new Integer(1), evloc.id);
        assertEquals("Wrong extract_condition_flags", new Integer(2), evloc.extract_condition_flags);
        assertEquals("Wrong user_category_flags", new Integer(10), evloc.user_category_flags);
        assertEquals("Wrong lat", new Double(4.0), evloc.lat);
        assertEquals("Wrong lon", new Double(3.0), evloc.lon);
        assertEquals("Wrong distance", new Double(5.0), evloc.distance);
        assertEquals("Wrong version", new Integer(6), evloc.version);
        assertEquals("Wrong ctauver", new Integer(7), evloc.ctauver);
        assertEquals("Wrong logo", new Integer(8), evloc.logo);
        assertEquals("Wrong name", "name", evloc.name);
        assertEquals("Wrong ldesc", "ldesc", evloc.ldesc);
        assertEquals("Wrong addr", "address", evloc.addr);
        assertEquals("Wrong city", "city", evloc.city);
        assertEquals("Wrong zip", "zip", evloc.zip);
        assertEquals("Wrong phone", "phone", evloc.phone);
        assertEquals("Wrong time", new Integer(9), evloc.time);
        assertEquals("Wrong brand", "brand", evloc.brand);
        assertEquals("Wrong state", "state", evloc.state);

        Ev.EvAmenities amen = evloc.amenity;
        assertEquals("Wrong acceptCards", Ev.FourState.FOUR_STATE_TRUE, amen.acceptCards);
        assertEquals("Wrong acceptCash", Ev.FourState.FOUR_STATE_UNKNOWN, amen.acceptCash);
        assertEquals("Wrong acceptReservation", Ev.FourState.FOUR_STATE_FALSE, amen.acceptReservation);
        assertEquals("Wrong open24h", Ev.FourState.FOUR_STATE_RESERVED, amen.open24h);
        assertEquals("Wrong serviceCards", Ev.FourState.FOUR_STATE_TRUE, amen.serviceCards);

        Ev.EvCharger[] chargers = evloc.charger;
        assertNotNull("Null charger[]", chargers);
        assertEquals("Wrong array size", 1, chargers.length);
        Ev.EvCharger c = chargers[0];
        assertEquals("Wrong available", new Integer(1), c.available);

        Ev.EvChargerDesc desc = c.desc;
        assertEquals("Wrong ldesc", "ldesc", desc.ldesc);
        assertEquals("Wrong sdesc", "sdesc", desc.sdesc);

        assertEquals("Wrong inuse", new Integer(2), c.inuse);
        assertEquals("Wrong offline", new Integer(3), c.offline);
        assertEquals("Wrong total", new Integer(4), c.total);
        assertEquals("Wrong type", new Integer(5), c.type);
    }

    /* Test normal extract ppoi with broken url. DlException expected  */
    public void testExtractPPOIBroken() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);

        Ev.PoiExtractParam in = new Ev.PoiExtractParam();
        Ev.EvExtractResult out = new Ev.EvExtractResult();

        try {
            Ev.SXMError err = s.poiextract(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Ev.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Ev.SERVICE_NAME + "/.schema", null, out, CObject.class));

    }

    /* Check there is EvtDsEvStatus event in "ev" event stream. */
    public void testEvtDsEvStatus() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();
        
        SxmEvent e = fetchEvent(s, Ev.EvtDsEvStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Ev.EvtDsEvStatus.NAME, e.getName());
        assertTrue(e instanceof Ev.EvtDsEvStatus);

        Ev.EvtDsEvStatus event  = (Ev.EvtDsEvStatus)e;

        assertEquals("Wrong status type", 1, event.getData().type.intValue());
        assertEquals("Wrong status param", 2, event.getData().param.intValue());
    }

    /* Check there is EvtDsEvData event in "ev" event stream. */
    public void testEvtDsEvData() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();
        
        SxmEvent e = fetchEvent(s, Ev.EvtDsEvData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Ev.EvtDsEvData.NAME, e.getName());
        assertTrue(e instanceof Ev.EvtDsEvData);

        Ev.EvtDsEvData event  = (Ev.EvtDsEvData)e;
    }

    /* Check there is EvtDsEvPpoi event in "ev" event stream. */
    public void testEvtDsEvPpoi() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();
        
        SxmEvent e = fetchEvent(s, Ev.EvtDsEvPpoi.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Ev.EvtDsEvPpoi.NAME, e.getName());
        assertTrue(e instanceof Ev.EvtDsEvPpoi);

        Ev.EvtDsEvPpoi event  = (Ev.EvtDsEvPpoi)e;

        assertEquals("Wrong PPOI flags", 0xFF, event.getData().flags.intValue());
    }

    /* Test normal get mbr */
    public void testGetMbr() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        Ev.MBR out = new Ev.MBR();

        // null out
        Ev.SXMError err = s.getMbr(null);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_PARAM, err);

        // normal out
        err = s.getMbr(out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null ll", out.ll);
        assertEquals("Wrong ll.lon value", 1.0, out.ll.lon);
        assertEquals("Wrong ll.lat value", 2.0, out.ll.lat);
        assertNotNull("Null ur", out.ur);
        assertEquals("Wrong ur.lon value", 3.0, out.ur.lon);
        assertEquals("Wrong ur.lat value", 4.0, out.ur.lat);
    }

    /* Test get mbr with broken url. DlException expected */
    public void testGetMbrBroken() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);

        Ev.MBR out = new Ev.MBR();

        try {
            Ev.SXMError err = s.getMbr(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests getChargerDescList */
    public void testGetChargerDescList() throws DlException {
        Ev s = getEv();
        assertNotNull("Null Ev", s);

        Ev.EvChargerDescFullList out = new Ev.EvChargerDescFullList();

        // null out
        Ev.SXMError err = s.getChargerDescList(null);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_PARAM, err);

        // normal out
        err = s.getChargerDescList(out);
        assertEquals("Wrong error code", Ev.SXMError.SXM_ERR_OK, err);
        
        assertNotNull("Null descs[]", out.descs);
        assertEquals("Wrong array size", 1, out.descs.length);

        Ev.EvChargerDescFull obj = out.descs[0];
        assertEquals("Wrong type", 1, obj.type.intValue());
        assertEquals("Wrong ctauver", 2, obj.ctauver.intValue());
        
        assertNotNull("Null desc", obj.desc);
        assertEquals("Wrong short description", "sdesc", obj.desc.sdesc);
        assertEquals("Wrong long description", "ldesc", obj.desc.ldesc);
    }

    /* Test getChargerDescList with broken url. DlException expected */
    public void testGetChargerDescListBroken() throws DlException {
        Ev s = getBrokenEv();
        assertNotNull("Null Ev", s);

        Ev.EvChargerDescFullList out = new Ev.EvChargerDescFullList();

        try {
            Ev.SXMError err = s.getChargerDescList(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
}
