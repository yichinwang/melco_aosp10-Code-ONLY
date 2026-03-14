
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.WxTab;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class WxTabTest extends DlTestCase {

    private WxTab.MBR getValidMbr() {
        WxTab.MBR mbr = new WxTab.MBR();
        mbr.ll = new WxTab.Point();
        mbr.ur = new WxTab.Point();
        mbr.ll.lat = 20.0;
        mbr.ll.lon = -130.0;
        mbr.ur.lat = 50.0;
        mbr.ur.lon = -60.0;
        return mbr;
    }

    private WxTab.Point getValidLocation() {
        WxTab.Point location = new WxTab.Point();
        location.lat = 30.0;
        location.lon = -100.0;
        return location;
    }

    private void startWxtab(WxTab s) throws DlException {
        assertNotNull("Null WxTab", s);

        WxTab.DataServiceStartParams in = new WxTab.DataServiceStartParams();
        WxTab.SXMError err = s.start(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(WxTab.SERVICE_NAME, WxTab.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);
        startWxtab(s);
    }

    /* Test normal get version */
    public void testVersion() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.Version out = new WxTab.Version();

        WxTab.SXMError err = s.version(out);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.Version out = new WxTab.Version();

        try {
            WxTab.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.DebugLevel out = new WxTab.DebugLevel();

        WxTab.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.DebugLevel out = new WxTab.DebugLevel();

        try {
            WxTab.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.DebugLevel in = new WxTab.DebugLevel();

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        WxTab.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.DebugLevel in = new WxTab.DebugLevel();

        try {
            WxTab.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.Status out = new WxTab.Status();

        WxTab.SXMError err = s.status(out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.Status out = new WxTab.Status();

        try {
            WxTab.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.GeoRequestParam in = new WxTab.GeoRequestParam();

        // Check for null mbr and null location
        in.mbr = null;
        in.location = null;
        WxTab.SXMError err = s.request(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // Check for null mbr and valid location
        in.mbr = null;
        in.location = getValidLocation();
        err = s.request(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // Check for valid mbr and null location
        in.mbr = getValidMbr();
        in.location = null;
        err = s.request(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        // Check for valid mbr and valid location
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        err = s.request(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        // Check for invalid mbr and valid location
        in.mbr = getValidMbr();
        in.mbr.ll.lon = 0;
        in.location = getValidLocation();
        err = s.request(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // Check for valid mbr and invalid location
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        in.location.lat = 0;
        err = s.request(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.GeoRequestParam in = new WxTab.GeoRequestParam();
        in.mbr = getValidMbr();

        try {
            WxTab.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal modify */
    public void testModify() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.GeoModifyParam in = new WxTab.GeoModifyParam();

        // Check for null mbr and null location
        in.mbr = null;
        in.location = null;
        WxTab.SXMError err = s.modify(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        // Check for null mbr and valid location
        in.mbr = null;
        in.location = getValidLocation();
        err = s.modify(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        // Check for valid mbr and null location
        in.mbr = getValidMbr();
        in.location = null;
        err = s.modify(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        // Check for valid mbr and valid location
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        err = s.modify(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        // Check for invalid mbr and valid location
        in.mbr = getValidMbr();
        in.mbr.ll.lon = 0;
        in.location = getValidLocation();
        err = s.modify(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // Check for valid mbr and invalid location
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        in.location.lat = 0;
        err = s.modify(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

    }

    /* Test modify with broken url. DlException expected */
    public void testModifyBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.GeoModifyParam in = new WxTab.GeoModifyParam();
        in.mbr = getValidMbr();

        try {
            WxTab.SXMError err = s.modify(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractWeather */
    public void testExtractWeather() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.WxTabWeatherExtractResult out = new WxTab.WxTabWeatherExtractResult();

        WxTab.SXMError err;

        WxTab.WxTabExtractParam in = new WxTab.WxTabExtractParam();
        in.fc = new WxTab.WxTabForecastsExtractParam();

        in.lat = 30.0;
        in.lon = -100.0;

        // ExtractWeather with null fc_weekly
        in.fc.fc_03_hours = true;
        in.fc.fc_36_hours = true;
        in.fc.fc_current = true;
        err = s.extractweather(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // ExtractWeather with invalid fc_03_hours
        in.fc.fc_03_hours = false;
        in.fc.fc_36_hours = true;
        in.fc.fc_current = true;
        in.fc.fc_sunday = true;
        in.fc.fc_monday = true;
        in.fc.fc_tuesday = true;
        in.fc.fc_wednesday = true;
        in.fc.fc_thursday = true;
        in.fc.fc_friday = true;
        in.fc.fc_saturday = true;
        err = s.extractweather(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // ExtractWeather with invalid fc_36_hours
        in.fc.fc_03_hours = true;
        in.fc.fc_36_hours = false;
        in.fc.fc_current = true;
        err = s.extractweather(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // ExtractWeather with invalid fc_current
        in.fc.fc_03_hours = true;
        in.fc.fc_36_hours = true;
        in.fc.fc_current = false;
        err = s.extractweather(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // ExtractWeather with invalid fc_weekly values
        in.fc.fc_sunday = false;
        in.fc.fc_monday = false;
        in.fc.fc_tuesday = false;
        in.fc.fc_wednesday = false;
        in.fc.fc_thursday = false;
        in.fc.fc_friday = false;
        in.fc.fc_saturday = false;
        err = s.extractweather(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // ExtractWeather with invalid lat
        in.fc.fc_sunday = true;
        in.fc.fc_monday = true;
        in.fc.fc_tuesday = true;
        in.fc.fc_wednesday = true;
        in.fc.fc_thursday = true;
        in.fc.fc_friday = true;
        in.fc.fc_saturday = true;
        in.lat = 0.0;
        in.lon = -100.0;
        err = s.extractweather(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // ExtractWeather with invalid lon
        in.lat = 30.0;
        in.lon = 0.0;
        err = s.extractweather(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // ExtractWeather with all valid params
        in.fc.fc_03_hours = true;
        in.fc.fc_36_hours = true;
        in.fc.fc_current = true;
        in.fc.fc_sunday = true;
        in.fc.fc_monday = true;
        in.fc.fc_tuesday = true;
        in.fc.fc_wednesday = true;
        in.fc.fc_thursday = true;
        in.fc.fc_friday = true;
        in.fc.fc_saturday = true;
        in.lat = 30.0;
        in.lon = -100.0;
        err = s.extractweather(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        WxTab.WxTabWeather obj = out.data[0];

        assertNotNull("Null location", obj.location);
        WxTab.WxTabLocation l = obj.location;
        assertEquals("Wrong distance", new Double(5.0), l.distance);
        assertEquals("Wrong icao", "icao", l.icao);
        assertEquals("Wrong icod", new Double(6.0), l.icod);
        assertEquals("Wrong id", new Integer(2), l.id);
        assertEquals("Wrong lat", new Double(4.0), l.lat);
        assertEquals("Wrong lon", new Double(3.0), l.lon);
        assertEquals("Wrong wind", "name", l.name);
        assertEquals("Wrong state", new Integer(1), l.state);

        assertNotNull("Null data", obj.data);
        assertEquals("Wrong array size", 1, obj.data.length);
        WxTab.WxTabForecast f = obj.data[0];
        assertEquals("Wrong airq", new Integer(13), f.airq);
        assertEquals("Wrong amount", new Integer(7), f.amount);
        assertEquals("Wrong cloud", new Integer(11), f.cloud);
        assertEquals("Wrong event", new Integer(1), f.event);
        assertEquals("Wrong forecast_id",
                WxTab.WxForecastType.SXM_WXTAB_FORECAST_0_3_HOURS,
                f.forecast_id);
        assertEquals("Wrong humidity", new Integer(10), f.humidity);
        assertEquals("Wrong pollen", new Integer(14), f.pollen);
        assertEquals("Wrong pop", new Integer(5), f.pop);
        assertEquals("Wrong ptype", new Integer(6), f.ptype);
        assertEquals("Wrong temp_cur", new Integer(3), f.temp_cur);
        assertEquals("Wrong temp_max", new Integer(4), f.temp_max);
        assertEquals("Wrong temp_min", new Integer(2), f.temp_min);
        assertEquals("Wrong uv", new Integer(12), f.uv);
        assertEquals("Wrong wdir", new Integer(9), f.wdir);
        assertEquals("Wrong id", new Integer(8), f.wspeed);
    }

    /* Test ExtractWeather with broken url. DlException expected */
    public void testExtractWeatherBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.WxTabExtractParam in = new WxTab.WxTabExtractParam();
        WxTab.WxTabWeatherExtractResult out = new WxTab.WxTabWeatherExtractResult();

        try {
            WxTab.SXMError err = s.extractweather(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractSki */
    public void testExtractSki() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.WxTabSkiExtractResult out = new WxTab.WxTabSkiExtractResult();

        // ExtractSki with invalid lat
        WxTab.WxTabExtractParam in = new WxTab.WxTabExtractParam();
        in.lat = 0.0;
        in.lon = -100.0;
        WxTab.SXMError err = s.extractski(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // ExtractSki with invalid lon
        in = new WxTab.WxTabExtractParam();
        in.lat = 30.0;
        in.lon = 0.0;
        err = s.extractski(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // ExtractSki with all valid params
        in = new WxTab.WxTabExtractParam();
        in.lat = 30.0;
        in.lon = -100.0;
        err = s.extractski(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        WxTab.WxTabSki obj = out.data[0];

        assertNotNull("Null conditions", obj.conditions);
        WxTab.WxTabSkiConditions c = obj.conditions;
        assertEquals("Wrong bmax", new Integer(7), c.bmax);
        assertEquals("Wrong bmin", new Integer(6), c.bmin);
        assertEquals("Wrong boarding", new Integer(14), c.boarding);
        assertEquals("Wrong event", new Integer(2), c.event);
        assertEquals("Wrong grooming", new Integer(12), c.grooming);
        assertEquals("Wrong lifts", new Integer(9), c.lifts);
        assertEquals("Wrong making", new Integer(11), c.making);
        assertEquals("Wrong new_snow", new Integer(8), c.new_snow);
        assertEquals("Wrong night", new Integer(13), c.night);
        assertEquals("Wrong snow", new Integer(5), c.snow);
        assertEquals("Wrong status", new Integer(1), c.status);
        assertEquals("Wrong temp", new Integer(3), c.temp);
        assertEquals("Wrong trails", new Integer(10), c.trails);
        assertEquals("Wrong wind", new Integer(4), c.wind);

        assertNotNull("Null location", obj.location);
        WxTab.WxTabLocation l = obj.location;
        assertEquals("Wrong distance", new Double(5.0), l.distance);
        assertEquals("Wrong icao", "icao", l.icao);
        assertEquals("Wrong icod", new Double(6.0), l.icod);
        assertEquals("Wrong id", new Integer(2), l.id);
        assertEquals("Wrong lat", new Double(4.0), l.lat);
        assertEquals("Wrong lon", new Double(3.0), l.lon);
        assertEquals("Wrong wind", "name", l.name);
        assertEquals("Wrong state", new Integer(1), l.state);
    }

    /* Test ExtractSki with broken url. DlException expected */
    public void testExtractSkiBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.WxTabExtractParam in = new WxTab.WxTabExtractParam();
        WxTab.WxTabSkiExtractResult out = new WxTab.WxTabSkiExtractResult();

        try {
            WxTab.SXMError err = s.extractski(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractLocations */
    public void testExtractLocation() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.WxTabLocationExtractResult out = new WxTab.WxTabLocationExtractResult();

        // Extract locations with default parameters (The state and type are not set)
        // Default state = 0; type = EXTRACT_WEATHER_LOCATIONS
        WxTab.WxTabExtractParam in = new WxTab.WxTabExtractParam();
        WxTab.SXMError err = s.extractlocations(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 5, out.data.length);

        // Set wrong state value (state > 5)
        in.state = 7;
        err = s.extractlocations(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // Set zero state value to get locations from all states
        in.state = 0;
        err = s.extractlocations(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 5, out.data.length);

        // Get weather location from state 3
        in.state = 3;
        in.type = WxTab.LocationType.SXM_WXTAB_EXTRACT_WEATHER;
        err = s.extractlocations(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        WxTab.WxTabLocation l = out.data[0];
        assertEquals("Wrong distance", new Double(5.0), l.distance);
        assertEquals("Wrong icao", "icao", l.icao);
        assertEquals("Wrong icod", new Double(6.0), l.icod);
        assertEquals("Wrong id", new Integer(2), l.id);
        assertEquals("Wrong lat", new Double(4.0), l.lat);
        assertEquals("Wrong lon", new Double(3.0), l.lon);
        assertEquals("Wrong name", "weather", l.name);
        assertEquals("Wrong state", new Integer(3), l.state);

        // Get ski location from state 5
        in.state = 5;
        in.type = WxTab.LocationType.SXM_WXTAB_EXTRACT_SKI;
        err = s.extractlocations(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        l = out.data[0];
        assertEquals("Wrong distance", new Double(5.0), l.distance);
        assertEquals("Wrong icao", "icao", l.icao);
        assertEquals("Wrong icod", new Double(6.0), l.icod);
        assertEquals("Wrong id", new Integer(2), l.id);
        assertEquals("Wrong lat", new Double(4.0), l.lat);
        assertEquals("Wrong lon", new Double(3.0), l.lon);
        assertEquals("Wrong name", "ski", l.name);
        assertEquals("Wrong state", new Integer(5), l.state);
    }

    /* Test ExtractLocation with broken url. DlException expected */
    public void testExtractLocationBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.WxTabExtractParam in = new WxTab.WxTabExtractParam();
        WxTab.WxTabLocationExtractResult out = new WxTab.WxTabLocationExtractResult();

        try {
            WxTab.SXMError err = s.extractlocations(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal closest */
    public void testClosest() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        // test closest with valid params
        WxTab.Point in = getValidLocation();
        WxTab.CheckPointResponse out = new WxTab.CheckPointResponse();
        WxTab.SXMError err = s.closest(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong distance", new Double(1), out.distance);

        // test closest with invalid lat
        in = getValidLocation();
        in.lat = 0;
        out = new WxTab.CheckPointResponse();
        err = s.closest(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // test closest with invalid lon
        in = getValidLocation();
        in.lon = 0;
        out = new WxTab.CheckPointResponse();
        err = s.closest(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test closest with broken url. DlException expected */
    public void testClosestBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.Point in = getValidLocation();
        WxTab.CheckPointResponse out = new WxTab.CheckPointResponse();

        try {
            WxTab.SXMError err = s.closest(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal furthest */
    public void testFurthest() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        // Test furthest with valid params
        WxTab.Point in = getValidLocation();
        WxTab.CheckPointResponse out = new WxTab.CheckPointResponse();
        WxTab.SXMError err = s.furthest(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong distance", new Double(1), out.distance);

        // Test furthest with invalid lat
        in = getValidLocation();
        in.lat = 0;
        out = new WxTab.CheckPointResponse();
        err = s.furthest(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // Test furthest with invalid lon
        in = getValidLocation();
        in.lon = 0;
        out = new WxTab.CheckPointResponse();
        err = s.furthest(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test furthest with broken url. DlException expected */
    public void testFurthestBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.Point in = getValidLocation();
        WxTab.CheckPointResponse out = new WxTab.CheckPointResponse();

        try {
            WxTab.SXMError err = s.furthest(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal remove */
    public void testRemove() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.SXMError err = s.remove();
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemoveBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        try {
            WxTab.SXMError err = s.remove();
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set ppoi */
    public void testSetPpoi() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        // Check for null ppoiList
        WxTab.PpoiSetParam in = new WxTab.PpoiSetParam();
        in.ppoiList = null;
        WxTab.SXMError err = s.ppoiset(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        // Check for empty ppoiList
        WxTab.PpoiSpec[] empty_ppoiList = new WxTab.PpoiSpec[0];
        in.ppoiList = empty_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        // Check for invalid ppoiList
        WxTab.PpoiSpec ps = new WxTab.PpoiSpec();
        ps.ppoi_id = 0;
        ps.type_flags = 0;
        WxTab.PpoiSpec[] invalid_ppoiList = {ps};
        in.ppoiList = invalid_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // Check for valid ppoiList
        ps.ppoi_id = 7;
        ps.type_flags = 7;
        WxTab.PpoiSpec[] valid_ppoiList = {ps};
        in.ppoiList = valid_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
    }

    /* Test set ppoi with broken url. DlException expected  */
    public void testSetPpoiBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.PpoiSetParam in = new WxTab.PpoiSetParam();
        WxTab.PpoiSpec ps = new WxTab.PpoiSpec();
        ps.ppoi_id = 7;
        ps.type_flags = 7;
        WxTab.PpoiSpec[] valid_ppoiList = {ps};
        in.ppoiList = valid_ppoiList;

        try {
            WxTab.SXMError err = s.ppoiset(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal poi extract weather */
    public void testPoiExtarctWeather() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.PoiExtractWeatherParam in = new WxTab.PoiExtractWeatherParam();
        WxTab.WxTabWeatherExtractResult out = new WxTab.WxTabWeatherExtractResult();

        //Check for invalid filters
        in.fc = new WxTab.WxTabForecastsExtractParam();
        in.fc.fc_03_hours = true;
        in.fc.fc_36_hours = true;
        in.fc.fc_current = true;
        in.fc.fc_sunday = true;
        in.fc.fc_monday = true;
        in.fc.fc_tuesday = true;
        in.fc.fc_wednesday = true;
        in.fc.fc_thursday = true;
        in.fc.fc_friday = true;
        in.fc.fc_saturday = true;
        in.mbr = getValidMbr();
        in.extract_condition_flags = 0;
        in.user_category_flags = 0;
        WxTab.SXMError err = s.poiextractweather(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid mbr
        in.mbr = getValidMbr();
        in.mbr.ll.lat = 0;
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextractweather(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        //Check for valid params
        in.mbr = getValidMbr();
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextractweather(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        WxTab.WxTabWeather obj = out.data[0];

        assertNotNull("Null location", obj.location);
        WxTab.WxTabLocation l = obj.location;
        assertEquals("Wrong distance", new Double(5.0), l.distance);
        assertEquals("Wrong icao", "icao", l.icao);
        assertEquals("Wrong icod", new Double(6.0), l.icod);
        assertEquals("Wrong id", new Integer(2), l.id);
        assertEquals("Wrong lat", new Double(4.0), l.lat);
        assertEquals("Wrong lon", new Double(3.0), l.lon);
        assertEquals("Wrong wind", "name", l.name);
        assertEquals("Wrong state", new Integer(1), l.state);

        assertNotNull("Null data", obj.data);
        assertEquals("Wrong array size", 1, obj.data.length);
        WxTab.WxTabForecast f = obj.data[0];
        assertEquals("Wrong airq", new Integer(13), f.airq);
        assertEquals("Wrong amount", new Integer(7), f.amount);
        assertEquals("Wrong cloud", new Integer(11), f.cloud);
        assertEquals("Wrong event", new Integer(1), f.event);
        assertEquals("Wrong forecast_id",
                WxTab.WxForecastType.SXM_WXTAB_FORECAST_0_3_HOURS,
                f.forecast_id);
        assertEquals("Wrong humidity", new Integer(10), f.humidity);
        assertEquals("Wrong pollen", new Integer(14), f.pollen);
        assertEquals("Wrong pop", new Integer(5), f.pop);
        assertEquals("Wrong ptype", new Integer(6), f.ptype);
        assertEquals("Wrong temp_cur", new Integer(3), f.temp_cur);
        assertEquals("Wrong temp_max", new Integer(4), f.temp_max);
        assertEquals("Wrong temp_min", new Integer(2), f.temp_min);
        assertEquals("Wrong uv", new Integer(12), f.uv);
        assertEquals("Wrong wdir", new Integer(9), f.wdir);
        assertEquals("Wrong id", new Integer(8), f.wspeed);
    }

    /* Test normal extract weather poi with broken url. DlException expected  */
    public void testExtractWeatherPoiBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.PoiExtractWeatherParam in = new WxTab.PoiExtractWeatherParam();
        WxTab.WxTabWeatherExtractResult out = new WxTab.WxTabWeatherExtractResult();

        try {
            WxTab.SXMError err = s.poiextractweather(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal poi extract ski */
    public void testPoiExtarctSki() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.PoiExtractParam in = new WxTab.PoiExtractParam();
        WxTab.WxTabSkiExtractResult out = new WxTab.WxTabSkiExtractResult();

        //Check for invalid filters
        in.mbr = getValidMbr();
        in.extract_condition_flags = 0;
        in.user_category_flags = 0;
        WxTab.SXMError err = s.poiextractski(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid mbr
        in.mbr = getValidMbr();
        in.mbr.ll.lat = 0;
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextractski(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        //Check for valid params
        in.mbr = getValidMbr();
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextractski(in, out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        WxTab.WxTabSki obj = out.data[0];

        assertNotNull("Null conditions", obj.conditions);
        WxTab.WxTabSkiConditions c = obj.conditions;
        assertEquals("Wrong bmax", new Integer(7), c.bmax);
        assertEquals("Wrong bmin", new Integer(6), c.bmin);
        assertEquals("Wrong boarding", new Integer(14), c.boarding);
        assertEquals("Wrong event", new Integer(2), c.event);
        assertEquals("Wrong grooming", new Integer(12), c.grooming);
        assertEquals("Wrong lifts", new Integer(9), c.lifts);
        assertEquals("Wrong making", new Integer(11), c.making);
        assertEquals("Wrong new_snow", new Integer(8), c.new_snow);
        assertEquals("Wrong night", new Integer(13), c.night);
        assertEquals("Wrong snow", new Integer(5), c.snow);
        assertEquals("Wrong status", new Integer(1), c.status);
        assertEquals("Wrong temp", new Integer(3), c.temp);
        assertEquals("Wrong trails", new Integer(10), c.trails);
        assertEquals("Wrong wind", new Integer(4), c.wind);

        assertNotNull("Null location", obj.location);
        WxTab.WxTabLocation l = obj.location;
        assertEquals("Wrong distance", new Double(5.0), l.distance);
        assertEquals("Wrong icao", "icao", l.icao);
        assertEquals("Wrong icod", new Double(6.0), l.icod);
        assertEquals("Wrong id", new Integer(2), l.id);
        assertEquals("Wrong lat", new Double(4.0), l.lat);
        assertEquals("Wrong lon", new Double(3.0), l.lon);
        assertEquals("Wrong wind", "name", l.name);
        assertEquals("Wrong state", new Integer(1), l.state);
    }

    /* Test normal extract poi with broken url. DlException expected  */
    public void testPoiExtractSkiBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.PoiExtractParam in = new WxTab.PoiExtractParam();
        WxTab.WxTabSkiExtractResult out = new WxTab.WxTabSkiExtractResult();

        try {
            WxTab.SXMError err = s.poiextractski(in, out);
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
             WxTab.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(WxTab.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsWxtabStatus event in "wxtab" event stream. */
    public void testEvtDsWxtabStatus() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        WxTab a = getWxTab();
        assertNotNull("Null WxTab", a);
        
        startWxtab(a);
        
        SxmEvent e = fetchEvent(s, WxTab.EvtDsWxtabStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(WxTab.EvtDsWxtabStatus.NAME, e.getName());
        assertTrue(e instanceof WxTab.EvtDsWxtabStatus);

        WxTab.EvtDsWxtabStatus event  = (WxTab.EvtDsWxtabStatus)e;

        assertEquals("Wrong status type", 1, event.getData().type.intValue());
        assertEquals("Wrong status param", 2, event.getData().param.intValue());
    }

    /* Check there is EvtDsWxtabData event in "wxtab" event stream. */
    public void testEvtDsWxtabData() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        WxTab a = getWxTab();
        assertNotNull("Null WxTab", a);
        
        startWxtab(a);
        
        SxmEvent e = fetchEvent(s, WxTab.EvtDsWxtabData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(WxTab.EvtDsWxtabData.NAME, e.getName());
        assertTrue(e instanceof WxTab.EvtDsWxtabData);

        WxTab.EvtDsWxtabData event  = (WxTab.EvtDsWxtabData)e;
    }

    /* Check there is EvtDsWxtabPpoi event in "wxtab" event stream. */
    public void testEvtDsWxtabPpoi() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        WxTab a = getWxTab();
        assertNotNull("Null WxTab", a);
        
        startWxtab(a);
        
        SxmEvent e = fetchEvent(s, WxTab.EvtDsWxtabPpoi.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(WxTab.EvtDsWxtabPpoi.NAME, e.getName());
        assertTrue(e instanceof WxTab.EvtDsWxtabPpoi);

        WxTab.EvtDsWxtabPpoi event  = (WxTab.EvtDsWxtabPpoi)e;

        assertEquals("Wrong PPOI flags", 0xFF, event.getData().flags.intValue());
    }

    /* Test normal get mbr */
    public void testGetMbr() throws DlException {
        WxTab s = getWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.MBR out = new WxTab.MBR();

        // null out
        WxTab.SXMError err = s.getMbr(null);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_PARAM, err);

        // normal out
        err = s.getMbr(out);
        assertEquals("Wrong error code", WxTab.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null ll", out.ll);
        assertEquals("Wrong ll.lon value", 1.0, out.ll.lon);
        assertEquals("Wrong ll.lat value", 2.0, out.ll.lat);
        assertNotNull("Null ur", out.ur);
        assertEquals("Wrong ur.lon value", 3.0, out.ur.lon);
        assertEquals("Wrong ur.lat value", 4.0, out.ur.lat);
    }

    /* Test get mbr with broken url. DlException expected */
    public void testGetMbrBroken() throws DlException {
        WxTab s = getBrokenWxTab();
        assertNotNull("Null WxTab", s);

        WxTab.MBR out = new WxTab.MBR();

        try {
            WxTab.SXMError err = s.getMbr(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
}
