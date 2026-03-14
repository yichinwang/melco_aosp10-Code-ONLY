package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Parking;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class ParkingTest extends DlTestCase {

    private Parking.MBR getValidMbr() {
        Parking.MBR mbr = new Parking.MBR();
        mbr.ll = new Parking.Point();
        mbr.ur = new Parking.Point();
        mbr.ll.lat = 20.0;
        mbr.ll.lon = -130.0;
        mbr.ur.lat = 50.0;
        mbr.ur.lon = -60.0;
        return mbr;
    }

    private Parking.Point getValidLocation() {
        Parking.Point location = new Parking.Point();
        location.lat = 30;
        location.lon = -100;
        return location;
    }
    
    private void startParking(Parking s) throws DlException {
        assertNotNull("Null Parking", s);
        Parking.DataServiceStartParams in = new Parking.DataServiceStartParams();
        in.dbgLvl = 1;
        Parking.SXMError err = s.start(in);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Parking.SERVICE_NAME, Parking.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        startParking(s);
    }

    /* Test normal request with valid parameters */
    public void testRequest0() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        Parking.GeoRequestParam in = new Parking.GeoRequestParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        Parking.SXMError err = s.request(in);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
    }

    /* Test request if missed location optional field */
    public void testRequest1() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        Parking.GeoRequestParam in = new Parking.GeoRequestParam();
        in.mbr = getValidMbr();

        Parking.SXMError err = s.request(in);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
    }

    /* Test request if missed mbr required field */
    public void testRequest2() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        Parking.GeoRequestParam in = new Parking.GeoRequestParam();
        in.location = getValidLocation();
        Parking.SXMError err = s.request(in);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequest3() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);
        Parking.GeoRequestParam in = new Parking.GeoRequestParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        try {
            Parking.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal modify with valid parameters */
    public void testModify0() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        Parking.GeoModifyParam in = new Parking.GeoModifyParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        Parking.SXMError err = s.modify(in);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal modify without optional parameters */
    public void testModify1() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        Parking.GeoModifyParam in = new Parking.GeoModifyParam();
        Parking.SXMError err = s.modify(in);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
    }

    /* Test modify with broken url. DlException expected */
    public void testModify2() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);
        Parking.GeoModifyParam in = new Parking.GeoModifyParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        try {
            Parking.SXMError err = s.modify(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal remove */
    public void testRemove0() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        Parking.SXMError err = s.remove();
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemove1() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);
        try {
            Parking.SXMError err = s.remove();
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get status */
    public void testStatus0() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        Parking.Status status = new Parking.Status();
        Parking.SXMError err = s.status(status);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", status.service.value(), 1);
        assertEquals("Wrong data", status.substate.value(), 2);
    }

    /* Test get status with broken url. DlException expected */
    public void testStatus1() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);
        try {
            Parking.Status status = new Parking.Status();
            Parking.SXMError err = s.status(status);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get version */
    public void testVersion0() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        Parking.Version ver = new Parking.Version();
        Parking.SXMError err = s.version(ver);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", ver.version, 1);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersion1() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);
        try {
            Parking.Version ver = new Parking.Version();
            Parking.SXMError err = s.version(ver);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get debug level */
    public void testGetDebug0() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        Parking.DebugLevel db = new Parking.DebugLevel();
        Parking.SXMError err = s.getDebugLevel(db);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", db.level, 1);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebug1() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);
        try {
            Parking.DebugLevel db = new Parking.DebugLevel();
            Parking.SXMError err = s.getDebugLevel(db);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal set debug level with valid parameters */
    public void testSetDebug0() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        Parking.DebugLevel db = new Parking.DebugLevel();
        db.level = 1;
        Parking.SXMError err = s.setDebugLevel(db);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal set debug level without required parameters */
    public void testSetDebug1() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);
        Parking.SXMError err = s.setDebugLevel(null);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebug2() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);
        try {
            Parking.DebugLevel db = new Parking.DebugLevel();
            db.level = 1;
            Parking.SXMError err = s.setDebugLevel(db);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extract image with required parameters */
    public void testExtract0() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);

        Parking.GeoExtractParam in = new Parking.GeoExtractParam();
        Parking.ParkingExtractResult out = new Parking.ParkingExtractResult();

        Parking.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        Parking.ParkingLocation Parkingloc = out.data[0];
        assertEquals("Wrong region", new Integer(1), Parkingloc.numtotal);
        assertEquals("Wrong psuid", new Integer(2), Parkingloc.id);
        assertEquals("Wrong lat", new Double(4.0), Parkingloc.lat);
        assertEquals("Wrong lon", new Double(3.0), Parkingloc.lon);
        assertEquals("Wrong lat_sec", new Double(8.0), Parkingloc.lat_sec);
        assertEquals("Wrong lon_sec", new Double(7.0), Parkingloc.lon_sec);
        assertEquals("Wrong distance", new Double(5.0), Parkingloc.distance);
        assertEquals("Wrong version", new Integer(6), Parkingloc.version);
        assertEquals("Wrong name", "name", Parkingloc.name);
        assertEquals("Wrong ldesc", "address_sec", Parkingloc.address_sec);
        assertEquals("Wrong addr", "address", Parkingloc.address);
        assertEquals("Wrong city", "city", Parkingloc.city);
        assertEquals("Wrong zip", "zip", Parkingloc.zip);
        assertEquals("Wrong phone", "phone", Parkingloc.phone);
        assertEquals("Wrong brand", "comment", Parkingloc.comment);
        assertEquals("Wrong state", "state", Parkingloc.state);

        String [] days = Parkingloc.days;
        assertNotNull("Null days[]", days);
        assertEquals("Wrong array size", 1, days.length);
        String d = days[0];
        assertEquals("Wrong day", "1", d);

        Parking.ParkingAmenities amen = Parkingloc.amen;
        assertEquals("Wrong airport", Parking.FourState.FOUR_STATE_TRUE, amen.airport);
        assertEquals("Wrong cash", Parking.FourState.FOUR_STATE_FALSE, amen.cash);
        assertEquals("Wrong creditDebitCards", Parking.FourState.FOUR_STATE_RESERVED, amen.creditDebitCards);
        assertEquals("Wrong open24h", Parking.FourState.FOUR_STATE_UNKNOWN, amen.open24h);
        assertEquals("Wrong metroLoc", Parking.FourState.FOUR_STATE_TRUE, amen.metroLoc);
        assertEquals("Wrong overnightParking", Parking.FourState.FOUR_STATE_TRUE, amen.overnightParking);
        assertEquals("Wrong parkingType", Parking.ParkingType.PARKING_STRUCTURE, amen.parkingType);
        assertEquals("Wrong reservations", Parking.FourState.FOUR_STATE_TRUE, amen.reservations);
        assertEquals("Wrong rv", Parking.FourState.FOUR_STATE_TRUE, amen.rv);
        assertEquals("Wrong security", Parking.FourState.FOUR_STATE_TRUE, amen.security);
        assertEquals("Wrong suvVan", Parking.FourState.FOUR_STATE_TRUE, amen.suvVan);
        assertEquals("Wrong tollTag", Parking.FourState.FOUR_STATE_TRUE, amen.tollTag);
        assertEquals("Wrong valetSelf", Parking.ValetAndSelfParking.SELF_PARKING_ONLY, amen.valetSelf);

        assertEquals("Wrong capacity", new Integer(9), Parkingloc.capacity);
        assertEquals("Wrong height", new Integer(10), Parkingloc.height);
        assertEquals("Wrong height_sec", new Integer(11), Parkingloc.height_sec);

        int [] wh = Parkingloc.weekday_hour;
        assertNotNull("Null wh[]", wh);
        assertEquals("Wrong array size", 1, wh.length);
        int weekdayhour = wh[0];
        assertEquals("Wrong weekday_hour", 1 , weekdayhour);

        int [] sh = Parkingloc.saturday_hour;
        assertNotNull("Null sh[]", sh);
        assertEquals("Wrong array size", 1, sh.length);
        int saturdayhour = sh[0];
        assertEquals("Wrong saturday_hour", 1 , saturdayhour);

        int [] sunday_hours = Parkingloc.sunday_hour;
        assertNotNull("Null sunday_hours[]", sunday_hours);
        assertEquals("Wrong array size", 1, sunday_hours.length);
        int sunday_hour = sunday_hours[0];
        assertEquals("Wrong sunday_hour", 1, sunday_hour);


        assertEquals("Wrong weekday_day", new Integer(12), Parkingloc.weekday_day);
        assertEquals("Wrong saturday_day", new Integer(13), Parkingloc.saturday_day);
        assertEquals("Wrong sunday_day", new Integer(14), Parkingloc.sunday_day);

        assertEquals("Wrong ebird", new Integer(15), Parkingloc.ebird);
        assertEquals("Wrong event", new Integer(16), Parkingloc.event);
        assertEquals("Wrong other", new Integer(17), Parkingloc.other);
        assertEquals("Wrong avail_time", new Integer(18), Parkingloc.avail_time);

        Parking.ParkingFullness pf = Parkingloc.fullness;
        assertEquals("Wrong full0", new Integer(1), pf.full0);
        assertEquals("Wrong full1", new Integer(2), pf.full1);
        assertEquals("Wrong full2", new Integer(3), pf.full2);
        assertEquals("Wrong full3", new Integer(4), pf.full3);
        assertEquals("Wrong full4", new Integer(5), pf.full4);


        assertEquals("Wrong price_hour", new Integer(19), Parkingloc.price_hour);
        assertEquals("Wrong price_day", new Integer(20), Parkingloc.price_day);
        assertEquals("Wrong status", Parking.StatusParking.PARKING_CLOSED, Parkingloc.status);
        assertEquals("Wrong extract_condition_flags", new Integer(21), Parkingloc.extract_condition_flags);
        assertEquals("Wrong user_category_flags", new Integer(22), Parkingloc.user_category_flags);
    }

    /* Test normal extract without optional input parameters */
    public void testExtract1() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);

        Parking.ParkingExtractResult out = new Parking.ParkingExtractResult();

        Parking.SXMError err = s.extract(null, out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal extract with broken url. DlException expected  */
    public void testExtract2() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);

        Parking.GeoExtractParam in = new Parking.GeoExtractParam();
        Parking.ParkingExtractResult out = new Parking.ParkingExtractResult();

        try {
            Parking.SXMError err = s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extract ppoi image with required parameters */
    public void testExtractPPOI() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);

        Parking.PoiExtractParam in = new Parking.PoiExtractParam();
        Parking.ParkingExtractResult out = new Parking.ParkingExtractResult();

        //Check for null mbr
        in.mbr = null;
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        Parking.SXMError err = s.poiextract(in, out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);

        //Check for invalid filters
        in.mbr = getValidMbr();
        in.extract_condition_flags = 0;
        in.user_category_flags = 0;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid mbr
        in.mbr = getValidMbr();
        in.mbr.ll.lat = 0;
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_PARAM, err);

        //Check normal extract without filtermask
        in.mbr = getValidMbr();
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);

        //Check for valid params
        in.mbr = getValidMbr();
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        Parking.ParkingLocation Parkingloc = out.data[0];
        assertEquals("Wrong region", new Integer(1), Parkingloc.numtotal);
        assertEquals("Wrong psuid", new Integer(2), Parkingloc.id);
        assertEquals("Wrong lat", new Double(4.0), Parkingloc.lat);
        assertEquals("Wrong lon", new Double(3.0), Parkingloc.lon);
        assertEquals("Wrong lat_sec", new Double(8.0), Parkingloc.lat_sec);
        assertEquals("Wrong lon_sec", new Double(7.0), Parkingloc.lon_sec);
        assertEquals("Wrong distance", new Double(5.0), Parkingloc.distance);
        assertEquals("Wrong version", new Integer(6), Parkingloc.version);
        assertEquals("Wrong name", "name", Parkingloc.name);
        assertEquals("Wrong ldesc", "address_sec", Parkingloc.address_sec);
        assertEquals("Wrong addr", "address", Parkingloc.address);
        assertEquals("Wrong city", "city", Parkingloc.city);
        assertEquals("Wrong zip", "zip", Parkingloc.zip);
        assertEquals("Wrong phone", "phone", Parkingloc.phone);
        assertEquals("Wrong brand", "comment", Parkingloc.comment);
        assertEquals("Wrong state", "state", Parkingloc.state);

        String [] days = Parkingloc.days;
        assertNotNull("Null days[]", days);
        assertEquals("Wrong array size", 1, days.length);
        String d = days[0];
        assertEquals("Wrong day", "1", d);

        Parking.ParkingAmenities amen = Parkingloc.amen;
        assertEquals("Wrong airport", Parking.FourState.FOUR_STATE_TRUE, amen.airport);
        assertEquals("Wrong cash", Parking.FourState.FOUR_STATE_FALSE, amen.cash);
        assertEquals("Wrong creditDebitCards", Parking.FourState.FOUR_STATE_RESERVED, amen.creditDebitCards);
        assertEquals("Wrong open24h", Parking.FourState.FOUR_STATE_UNKNOWN, amen.open24h);
        assertEquals("Wrong metroLoc", Parking.FourState.FOUR_STATE_TRUE, amen.metroLoc);
        assertEquals("Wrong overnightParking", Parking.FourState.FOUR_STATE_TRUE, amen.overnightParking);
        assertEquals("Wrong parkingType", Parking.ParkingType.PARKING_STRUCTURE, amen.parkingType);
        assertEquals("Wrong reservations", Parking.FourState.FOUR_STATE_TRUE, amen.reservations);
        assertEquals("Wrong rv", Parking.FourState.FOUR_STATE_TRUE, amen.rv);
        assertEquals("Wrong security", Parking.FourState.FOUR_STATE_TRUE, amen.security);
        assertEquals("Wrong suvVan", Parking.FourState.FOUR_STATE_TRUE, amen.suvVan);
        assertEquals("Wrong tollTag", Parking.FourState.FOUR_STATE_TRUE, amen.tollTag);
        assertEquals("Wrong valetSelf", Parking.ValetAndSelfParking.SELF_PARKING_ONLY, amen.valetSelf);

        assertEquals("Wrong capacity", new Integer(9), Parkingloc.capacity);
        assertEquals("Wrong height", new Integer(10), Parkingloc.height);
        assertEquals("Wrong height_sec", new Integer(11), Parkingloc.height_sec);

        int [] wh = Parkingloc.weekday_hour;
        assertNotNull("Null wh[]", wh);
        assertEquals("Wrong array size", 1, wh.length);
        int weekdayhour = wh[0];
        assertEquals("Wrong weekday_hour", 1 , weekdayhour);

        int [] sh = Parkingloc.saturday_hour;
        assertNotNull("Null sh[]", sh);
        assertEquals("Wrong array size", 1, sh.length);
        int saturdayhour = sh[0];
        assertEquals("Wrong saturday_hour", 1 , saturdayhour);

        int [] sunday_hours = Parkingloc.sunday_hour;
        assertNotNull("Null sunday_hours[]", sunday_hours);
        assertEquals("Wrong array size", 1, sunday_hours.length);
        int sunday_hour = sunday_hours[0];
        assertEquals("Wrong sunday_hour", 1, sunday_hour);


        assertEquals("Wrong weekday_day", new Integer(12), Parkingloc.weekday_day);
        assertEquals("Wrong saturday_day", new Integer(13), Parkingloc.saturday_day);
        assertEquals("Wrong sunday_day", new Integer(14), Parkingloc.sunday_day);

        assertEquals("Wrong ebird", new Integer(15), Parkingloc.ebird);
        assertEquals("Wrong event", new Integer(16), Parkingloc.event);
        assertEquals("Wrong other", new Integer(17), Parkingloc.other);
        assertEquals("Wrong avail_time", new Integer(18), Parkingloc.avail_time);

        Parking.ParkingFullness pf = Parkingloc.fullness;
        assertEquals("Wrong full0", new Integer(1), pf.full0);
        assertEquals("Wrong full1", new Integer(2), pf.full1);
        assertEquals("Wrong full2", new Integer(3), pf.full2);
        assertEquals("Wrong full3", new Integer(4), pf.full3);
        assertEquals("Wrong full4", new Integer(5), pf.full4);


        assertEquals("Wrong price_hour", new Integer(19), Parkingloc.price_hour);
        assertEquals("Wrong price_day", new Integer(20), Parkingloc.price_day);
        assertEquals("Wrong status", Parking.StatusParking.PARKING_CLOSED, Parkingloc.status);
        assertEquals("Wrong extract_condition_flags", new Integer(21), Parkingloc.extract_condition_flags);
        assertEquals("Wrong user_category_flags", new Integer(22), Parkingloc.user_category_flags);
    }

    /* Test normal extract ppoi with broken url. DlException expected  */
    public void testExtractPPOIBroken() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);

        Parking.PoiExtractParam in = new Parking.PoiExtractParam();
        Parking.ParkingExtractResult out = new Parking.ParkingExtractResult();

        try {
            Parking.SXMError err = s.poiextract(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal get distance to closest edge of MBR with required parameters */
    public void testClosestMbrEdge0() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);

        Parking.Point in = getValidLocation();
        Parking.CheckPointResponse out = new Parking.CheckPointResponse();

        Parking.SXMError err = s.closest(in, out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal get distance to closest edge of MBR without input required parameters */
    public void testClosestMbrEdge1() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);

        Parking.CheckPointResponse out = new Parking.CheckPointResponse();

        Parking.SXMError err = s.closest(null, out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test normal get distance to closest edge of MBR with broken url. DlException expected  */
    public void testClosestMbrEdge2() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);

        Parking.Point in = getValidLocation();
        Parking.CheckPointResponse out = new Parking.CheckPointResponse();

        try {
            Parking.SXMError err = s.closest(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal get distance to furthest edge of MBR with required parameters */
    public void testFurthestMbrEdge0() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);

        Parking.Point in = getValidLocation();
        Parking.CheckPointResponse out = new Parking.CheckPointResponse();

        Parking.SXMError err = s.furthest(in, out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal get distance to furthest edge of MBR without input required parameters */
    public void testFurthestMbrEdge1() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);

        Parking.CheckPointResponse out = new Parking.CheckPointResponse();

        Parking.SXMError err = s.furthest(null, out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test normal get distance to furthest edge of MBR with broken url. DlException expected  */
    public void testFurthestMbrEdge2() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);

        Parking.Point in = getValidLocation();
        Parking.CheckPointResponse out = new Parking.CheckPointResponse();

        try {
            Parking.SXMError err = s.furthest(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal set ppoi without optional input parameters */
    public void testSetPPOI() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);

        // Check for null ppoiList
        Parking.PpoiSetParam in = new Parking.PpoiSetParam();
        in.ppoiList = null;
        Parking.SXMError err = s.ppoiset(in);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);

        // Check for empty ppoiList
        Parking.PpoiSpec[] empty_ppoiList = new Parking.PpoiSpec[0];
        in.ppoiList = empty_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);

        // Check for invalid ppoiList
        Parking.PpoiSpec ps = new Parking.PpoiSpec();
        ps.ppoi_id = 0;
        ps.type_flags = 0;
        Parking.PpoiSpec[] invalid_ppoiList = {ps};
        in.ppoiList = invalid_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_PARAM, err);

        // Check for valid ppoiList
        ps.ppoi_id = 7;
        ps.type_flags = 7;
        Parking.PpoiSpec[] valid_ppoiList = {ps};
        in.ppoiList = valid_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
    }

    /* Test set ppoi with broken url. DlException expected  */
    public void testSetPPOIBroken() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);

        Parking.PpoiSetParam in = new Parking.PpoiSetParam();
        Parking.PpoiSpec ps = new Parking.PpoiSpec();
        ps.ppoi_id = 7;
        ps.type_flags = 7;
        Parking.PpoiSpec[] valid_ppoiList = {ps};
        in.ppoiList = valid_ppoiList;

        try {
            Parking.SXMError err = s.ppoiset(in);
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
             Parking.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Parking.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsParkingStatus event in "parking" event stream. */
    public void testEvtDsParkingStatus() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Parking.EvtDsParkingStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Parking.EvtDsParkingStatus.NAME, e.getName());
        assertTrue(e instanceof Parking.EvtDsParkingStatus);

        Parking.EvtDsParkingStatus event  = (Parking.EvtDsParkingStatus)e;

        assertEquals("Wrong status type", 1, event.getData().type.intValue());
        assertEquals("Wrong status param", 2, event.getData().param.intValue());
    }

    /* Check there is EvtDsParkingData event in "parking" event stream. */
    public void testEvtDsParkingData() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Parking.EvtDsParkingData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Parking.EvtDsParkingData.NAME, e.getName());
        assertTrue(e instanceof Parking.EvtDsParkingData);

        Parking.EvtDsParkingData event  = (Parking.EvtDsParkingData)e;
    }

    /* Check there is EvtDsParkingPpoi event in "parking" event stream. */
    public void testEvtDsParkingPpoi() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Parking.EvtDsParkingPpoi.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Parking.EvtDsParkingPpoi.NAME, e.getName());
        assertTrue(e instanceof Parking.EvtDsParkingPpoi);

        Parking.EvtDsParkingPpoi event  = (Parking.EvtDsParkingPpoi)e;

        assertEquals("Wrong PPOI flags", 0xFF, event.getData().flags.intValue());
    }

    /* Test normal get mbr */
    public void testGetMbr() throws DlException {
        Parking s = getParking();
        assertNotNull("Null Parking", s);

        Parking.MBR out = new Parking.MBR();

        // null out
        Parking.SXMError err = s.getMbr(null);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_PARAM, err);

        // normal out
        err = s.getMbr(out);
        assertEquals("Wrong error code", Parking.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null ll", out.ll);
        assertEquals("Wrong ll.lon value", 1.0, out.ll.lon);
        assertEquals("Wrong ll.lat value", 2.0, out.ll.lat);
        assertNotNull("Null ur", out.ur);
        assertEquals("Wrong ur.lon value", 3.0, out.ur.lon);
        assertEquals("Wrong ur.lat value", 4.0, out.ur.lat);
    }

    /* Test get mbr with broken url. DlException expected */
    public void testGetMbrBroken() throws DlException {
        Parking s = getBrokenParking();
        assertNotNull("Null Parking", s);

        Parking.MBR out = new Parking.MBR();

        try {
            Parking.SXMError err = s.getMbr(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
}
