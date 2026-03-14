package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Fuel;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class FuelTest extends DlTestCase {

    private Fuel.MBR getValidMbr() {
        Fuel.MBR mbr = new Fuel.MBR();
        mbr.ll = new Fuel.Point();
        mbr.ur = new Fuel.Point();
        mbr.ll.lat = 20.0;
        mbr.ll.lon = -130.0;
        mbr.ur.lat = 50.0;
        mbr.ur.lon = -60.0;
        return mbr;
    }

    private Fuel.Point getValidLocation() {
        Fuel.Point location = new Fuel.Point();
        location.lat = 30;
        location.lon = -100;
        return location;
    }

    private void startFuel(Fuel s) throws DlException {
        assertNotNull("Null Fuel", s);

        Fuel.DataServiceStartParams in = new Fuel.DataServiceStartParams();
        in.dbgLvl = 1;
        Fuel.SXMError err = s.start(in);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Fuel.SERVICE_NAME, Fuel.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        startFuel(s);
    }

    /* Test normal request with valid parameters */
    public void testRequest0() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        Fuel.GeoRequestParam in = new Fuel.GeoRequestParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        Fuel.SXMError err = s.request(in);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
    }

    /* Test request if missed location optional field */
    public void testRequest1() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        Fuel.GeoRequestParam in = new Fuel.GeoRequestParam();
        in.mbr = getValidMbr();

        Fuel.SXMError err = s.request(in);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
    }

    /* Test request if missed mbr required field */
    public void testRequest2() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        Fuel.GeoRequestParam in = new Fuel.GeoRequestParam();
        in.location = getValidLocation();
        Fuel.SXMError err = s.request(in);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequest3() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);
        Fuel.GeoRequestParam in = new Fuel.GeoRequestParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        try {
            Fuel.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal modify with valid parameters */
    public void testModify0() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        Fuel.GeoModifyParam in = new Fuel.GeoModifyParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        Fuel.SXMError err = s.modify(in);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal modify without optional parameters */
    public void testModify1() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        Fuel.GeoModifyParam in = new Fuel.GeoModifyParam();
        Fuel.SXMError err = s.modify(in);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
    }

    /* Test modify with broken url. DlException expected */
    public void testModify2() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);
        Fuel.GeoModifyParam in = new Fuel.GeoModifyParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        try {
            Fuel.SXMError err = s.modify(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal remove */
    public void testRemove0() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        Fuel.SXMError err = s.remove();
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemove1() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);
        try {
            Fuel.SXMError err = s.remove();
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get status */
    public void testStatus0() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        Fuel.Status status = new Fuel.Status();
        Fuel.SXMError err = s.status(status);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", status.service.value(), 1);
        assertEquals("Wrong data", status.substate.value(), 2);
    }

    /* Test get status with broken url. DlException expected */
    public void testStatus1() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);
        try {
            Fuel.Status status = new Fuel.Status();
            Fuel.SXMError err = s.status(status);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get version */
    public void testVersion0() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        Fuel.Version ver = new Fuel.Version();
        Fuel.SXMError err = s.version(ver);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", ver.version, 1);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersion1() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);
        try {
            Fuel.Version ver = new Fuel.Version();
            Fuel.SXMError err = s.version(ver);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get debug level */
    public void testGetDebug0() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        Fuel.DebugLevel db = new Fuel.DebugLevel();
        Fuel.SXMError err = s.getDebugLevel(db);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", db.level, 1);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebug1() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);
        try {
            Fuel.DebugLevel db = new Fuel.DebugLevel();
            Fuel.SXMError err = s.getDebugLevel(db);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal set debug level with valid parameters */
    public void testSetDebug0() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        Fuel.DebugLevel db = new Fuel.DebugLevel();
        db.level = 1;
        Fuel.SXMError err = s.setDebugLevel(db);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal set debug level without required parameters */
    public void testSetDebug1() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);
        Fuel.SXMError err = s.setDebugLevel(null);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebug2() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);
        try {
            Fuel.DebugLevel db = new Fuel.DebugLevel();
            db.level = 1;
            Fuel.SXMError err = s.setDebugLevel(db);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extract image with required parameters */
    public void testExtract0() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.GeoExtractParam in = new Fuel.GeoExtractParam();
        in.list_size = 1;
        Fuel.FuelExtractResult out = new Fuel.FuelExtractResult();

        Fuel.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        Fuel.FuelStation station = out.data[0];
        assertEquals("Wrong id", new Integer(1), station.id);
        assertEquals("Wrong extract_condition_flags", new Integer(2), station.extract_condition_flags);
        assertEquals("Wrong user_category_flags", new Integer(7), station.user_category_flags);
        assertEquals("Wrong lat", new Double(4.0), station.lat);
        assertEquals("Wrong lon", new Double(3.0), station.lon);
        assertEquals("Wrong distance", new Double(5.0), station.distance);
        assertEquals("Wrong version", new Integer(6), station.version);
        assertEquals("Wrong name", "name", station.name);
        assertEquals("Wrong address", "address", station.address);
        assertEquals("Wrong city", "city", station.city);
        assertEquals("Wrong zip", "zip", station.zip);
        assertEquals("Wrong phone", "phone", station.phone);
        assertEquals("Wrong brand", "lukoil", station.brand);
        assertEquals("Wrong state", "state", station.state);

        Fuel.FuelAmenities amen = station.amen;
        assertEquals("Wrong repairService", Fuel.RepairService.OIL_CHANGE, amen.repairService);
        assertEquals("Wrong roadService", Fuel.FuelFourState.FUEL_FOUR_STATE_TRUE, amen.roadService);
        assertEquals("Wrong interstateAccess", Fuel.InterstateAccess.ACCESSIBLE_LESS_THAN_HALF_MILE, amen.interstateAccess);
        assertEquals("Wrong cashDiscount", Fuel.FuelFourState.FUEL_FOUR_STATE_FALSE, amen.cashDiscount);
        assertEquals("Wrong open24h", Fuel.FuelFourState.FUEL_FOUR_STATE_RESERVED, amen.open24h);
        assertEquals("Wrong truckStop", Fuel.TruckStop.TRUCK_STOP_WITHOUT_HOTEL, amen.truckStop);
        assertEquals("Wrong store", Fuel.Store.CONVENIENCE_STORE, amen.store);
        assertEquals("Wrong food", Fuel.Food.SNACKS, amen.food);

        Fuel.FuelPrice[] prices = station.prices;
        assertNotNull("Null prices[]", prices);
        assertEquals("Wrong array size", 1, prices.length);
        Fuel.FuelPrice p = prices[0];
        assertEquals("Wrong price", new Double(1.0), p.price);
        assertEquals("Wrong age", Fuel.FuelAge.SXM_FUEL_AGE_2DAYS, p.age);
        assertEquals("Wrong fueltype", new Integer(1), p.fueltype);
        assertEquals("Wrong priceprint", "1.0", p.priceprint);
        assertEquals("Wrong fueltypename", "ecto", p.fueltypename);
    }

    /* Test normal extract without optional input parameters */
    public void testExtract1() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.FuelExtractResult out = new Fuel.FuelExtractResult();

        Fuel.SXMError err = s.extract(null, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal extract with broken url. DlException expected  */
    public void testExtract2() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);

        Fuel.GeoExtractParam in = new Fuel.GeoExtractParam();
        Fuel.FuelExtractResult out = new Fuel.FuelExtractResult();

        try {
            Fuel.SXMError err = s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extract with limited list size */
    public void testExtract4() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.GeoExtractParam in = new Fuel.GeoExtractParam();
        in.list_size = 0;
        Fuel.FuelExtractResult out = new Fuel.FuelExtractResult();

        Fuel.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
        assertNotNull(out.data);
        assertEquals(0, out.data.length);
    }

    /* Test normal extract with start index */
    public void testExtract5() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.GeoExtractParam in = new Fuel.GeoExtractParam();
        in.start_index = 1;
        Fuel.FuelExtractResult out = new Fuel.FuelExtractResult();

        Fuel.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
        assertNotNull(out.data);
        assertEquals(0, out.data.length);
    }


    /* Test normal get distance to closest edge of MBR with required parameters */
    public void testClosestMbrEdge0() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.Point in = new Fuel.Point();
        Fuel.CheckPointResponse out = new Fuel.CheckPointResponse();

        Fuel.SXMError err = s.closest(in, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal get distance to closest edge of MBR without input required parameters */
    public void testClosestMbrEdge1() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.CheckPointResponse out = new Fuel.CheckPointResponse();

        Fuel.SXMError err = s.closest(null, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test normal get distance to closest edge of MBR with broken url. DlException expected  */
    public void testClosestMbrEdge2() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);

        Fuel.Point in = new Fuel.Point();
        Fuel.CheckPointResponse out = new Fuel.CheckPointResponse();

        try {
            Fuel.SXMError err = s.closest(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal get distance to furthest edge of MBR with required parameters */
    public void testFurthestMbrEdge0() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.Point in = new Fuel.Point();
        //in.lat = 40.0;
        //in.lon = -100.0;
        Fuel.CheckPointResponse out = new Fuel.CheckPointResponse();

        Fuel.SXMError err = s.furthest(in, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal get distance to furthest edge of MBR without input required parameters */
    public void testFurthestMbrEdge1() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.CheckPointResponse out = new Fuel.CheckPointResponse();

        Fuel.SXMError err = s.furthest(null, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test normal get distance to furthest edge of MBR with broken url. DlException expected  */
    public void testFurthestMbrEdge2() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);

        Fuel.Point in = new Fuel.Point();
        Fuel.CheckPointResponse out = new Fuel.CheckPointResponse();

        try {
            Fuel.SXMError err = s.furthest(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal set ppoi without optional input parameters */
    public void testSetPPOI() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        // Check for null ppoiList
        Fuel.PpoiSetParam in = new Fuel.PpoiSetParam();
        in.ppoiList = null;
        Fuel.SXMError err = s.ppoiset(in);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);

        // Check for empty ppoiList
        Fuel.PpoiSpec[] empty_ppoiList = new Fuel.PpoiSpec[0];
        in.ppoiList = empty_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);

        // Check for invalid ppoiList
        Fuel.PpoiSpec ps = new Fuel.PpoiSpec();
        ps.ppoi_id = 0;
        ps.type_flags = 0;
        Fuel.PpoiSpec[] invalid_ppoiList = {ps};
        in.ppoiList = invalid_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_PARAM, err);

        // Check for valid ppoiList
        ps.ppoi_id = 7;
        ps.type_flags = 7;
        Fuel.PpoiSpec[] valid_ppoiList = {ps};
        in.ppoiList = valid_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
    }

    /* Test set ppoi with broken url. DlException expected  */
    public void testSetPPOIBroken() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);

        Fuel.PpoiSetParam in = new Fuel.PpoiSetParam();
        Fuel.PpoiSpec ps = new Fuel.PpoiSpec();
        ps.ppoi_id = 7;
        ps.type_flags = 7;
        Fuel.PpoiSpec[] valid_ppoiList = {ps};
        in.ppoiList = valid_ppoiList;

        try {
            Fuel.SXMError err = s.ppoiset(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extract ppoi image with required parameters */
    public void testExtractPPOI() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.PoiExtractParam in = new Fuel.PoiExtractParam();
        Fuel.FuelExtractResult out = new Fuel.FuelExtractResult();

        //Check for null mbr
        in.mbr = null;
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        Fuel.SXMError err = s.poiextract(in, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);

        //Check for invalid filters
        in.mbr = getValidMbr();
        in.extract_condition_flags = 0;
        in.user_category_flags = 0;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid mbr
        in.mbr = getValidMbr();
        in.mbr.ll.lat = 0;
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_PARAM, err);

        //Check normal extract without filtermask
        in.mbr = getValidMbr();
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);

        //Check for valid params
        in.mbr = getValidMbr();
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        Fuel.FuelStation station = out.data[0];
        assertEquals("Wrong id", new Integer(1), station.id);
        assertEquals("Wrong extract_condition_flags", new Integer(2), station.extract_condition_flags);
        assertEquals("Wrong user_category_flags", new Integer(7), station.user_category_flags);
        assertEquals("Wrong lat", new Double(4.0), station.lat);
        assertEquals("Wrong lon", new Double(3.0), station.lon);
        assertEquals("Wrong distance", new Double(5.0), station.distance);
        assertEquals("Wrong version", new Integer(6), station.version);
        assertEquals("Wrong name", "name", station.name);
        assertEquals("Wrong address", "address", station.address);
        assertEquals("Wrong city", "city", station.city);
        assertEquals("Wrong zip", "zip", station.zip);
        assertEquals("Wrong phone", "phone", station.phone);
        assertEquals("Wrong brand", "lukoil", station.brand);
        assertEquals("Wrong state", "state", station.state);

        Fuel.FuelAmenities amen = station.amen;
        assertEquals("Wrong repairService", Fuel.RepairService.OIL_CHANGE, amen.repairService);
        assertEquals("Wrong roadService", Fuel.FuelFourState.FUEL_FOUR_STATE_TRUE, amen.roadService);
        assertEquals("Wrong interstateAccess", Fuel.InterstateAccess.ACCESSIBLE_LESS_THAN_HALF_MILE, amen.interstateAccess);
        assertEquals("Wrong cashDiscount", Fuel.FuelFourState.FUEL_FOUR_STATE_FALSE, amen.cashDiscount);
        assertEquals("Wrong open24h", Fuel.FuelFourState.FUEL_FOUR_STATE_RESERVED, amen.open24h);
        assertEquals("Wrong truckStop", Fuel.TruckStop.TRUCK_STOP_WITHOUT_HOTEL, amen.truckStop);
        assertEquals("Wrong store", Fuel.Store.CONVENIENCE_STORE, amen.store);
        assertEquals("Wrong food", Fuel.Food.SNACKS, amen.food);

        Fuel.FuelPrice[] prices = station.prices;
        assertNotNull("Null prices[]", prices);
        assertEquals("Wrong array size", 1, prices.length);
        Fuel.FuelPrice p = prices[0];
        assertEquals("Wrong price", new Double(1.0), p.price);
        assertEquals("Wrong age", Fuel.FuelAge.SXM_FUEL_AGE_2DAYS, p.age);
        assertEquals("Wrong fueltype", new Integer(1), p.fueltype);
        assertEquals("Wrong priceprint", "1.0", p.priceprint);
        assertEquals("Wrong fueltypename", "ecto", p.fueltypename);
    }

    /* Test normal extract ppoi with broken url. DlException expected  */
    public void testExtractPPOIBroken() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);

        Fuel.PoiExtractParam in = new Fuel.PoiExtractParam();
        Fuel.FuelExtractResult out = new Fuel.FuelExtractResult();

        try {
            Fuel.SXMError err = s.poiextract(in, out);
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
             Fuel.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Fuel.SERVICE_NAME + "/.schema", null, out, CObject.class));

    }

    /* Check there is EvtDsFuelStatus event in "fuel" event stream. */
    public void testEvtDsFuelStatus() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();
        
        SxmEvent e = fetchEvent(s, Fuel.EvtDsFuelStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Fuel.EvtDsFuelStatus.NAME, e.getName());
        assertTrue(e instanceof Fuel.EvtDsFuelStatus);

        Fuel.EvtDsFuelStatus event  = (Fuel.EvtDsFuelStatus)e;

        assertEquals("Wrong status type", 1, event.getData().type.intValue());
        assertEquals("Wrong status param", 2, event.getData().param.intValue());
    }

    /* Check there is EvtDsFuelData event in "fuel" event stream. */
    public void testEvtDsFuelData() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();
        
        SxmEvent e = fetchEvent(s, Fuel.EvtDsFuelData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Fuel.EvtDsFuelData.NAME, e.getName());
        assertTrue(e instanceof Fuel.EvtDsFuelData);

        Fuel.EvtDsFuelData event  = (Fuel.EvtDsFuelData)e;
    }

    /* Check there is EvtDsFuelPpoi event in "fuel" event stream. */
    public void testEvtDsFuelPpoi() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();
        SxmEvent e = fetchEvent(s, Fuel.EvtDsFuelPpoi.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Fuel.EvtDsFuelPpoi.NAME, e.getName());
        assertTrue(e instanceof Fuel.EvtDsFuelPpoi);

        Fuel.EvtDsFuelPpoi event  = (Fuel.EvtDsFuelPpoi)e;

        assertEquals("Wrong PPOI flags", 0xFF, event.getData().flags.intValue());
    }

    /* Test normal get mbr */
    public void testGetMbr() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.MBR out = new Fuel.MBR();

        // null out
        Fuel.SXMError err = s.getMbr(null);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_PARAM, err);

        // normal out
        err = s.getMbr(out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null ll", out.ll);
        assertEquals("Wrong ll.lon value", 1.0, out.ll.lon);
        assertEquals("Wrong ll.lat value", 2.0, out.ll.lat);
        assertNotNull("Null ur", out.ur);
        assertEquals("Wrong ur.lon value", 3.0, out.ur.lon);
        assertEquals("Wrong ur.lat value", 4.0, out.ur.lat);
    }

    /* Test get mbr with broken url. DlException expected */
    public void testGetMbrBroken() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);

        Fuel.MBR out = new Fuel.MBR();

        try {
            Fuel.SXMError err = s.getMbr(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal getFuelBrands */
    public void testGetFuelBrands() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.FuelGetBrandsResult out = new Fuel.FuelGetBrandsResult();

        // null out
        Fuel.SXMError err = s.getFuelBrands(null);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_PARAM, err);

        // normal out
        err = s.getFuelBrands(out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
        Fuel.FuelBrands[] brands = out.data;
        assertNotNull("Null brands[]", brands);
        assertEquals("Wrong array size", 1, brands.length);
        Fuel.FuelBrands b = brands[0];
        assertEquals("Wrong text", "text", b.text);
    }

    /* Test getFuelBrands with broken url. DlException expected */
    public void testGetFuelBrandsBroken() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);

        Fuel.FuelGetBrandsResult out = new Fuel.FuelGetBrandsResult();

        try {
            Fuel.SXMError err = s.getFuelBrands(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal getFuelTypes */
    public void testGetFuelTypes() throws DlException {
        Fuel s = getFuel();
        assertNotNull("Null Fuel", s);

        Fuel.FuelGetTypesResult out = new Fuel.FuelGetTypesResult();

        // null out
        Fuel.SXMError err = s.getFuelTypes(null);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_PARAM, err);

        // normal out
        err = s.getFuelTypes(out);
        assertEquals("Wrong error code", Fuel.SXMError.SXM_ERR_OK, err);
        Fuel.FuelTypes[] types = out.data;
        assertNotNull("Null types[]", types);
        assertEquals("Wrong array size", 1, types.length);
        Fuel.FuelTypes t = types[0];
        assertEquals("Wrong text", "text", t.text);
        assertEquals("Wrong type", 1, t.type.intValue());
    }

    /* Test getFuelTypes with broken url. DlException expected */
    public void testGetFuelTypesBroken() throws DlException {
        Fuel s = getBrokenFuel();
        assertNotNull("Null Fuel", s);

        Fuel.FuelGetTypesResult out = new Fuel.FuelGetTypesResult();

        try {
            Fuel.SXMError err = s.getFuelTypes(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
}
