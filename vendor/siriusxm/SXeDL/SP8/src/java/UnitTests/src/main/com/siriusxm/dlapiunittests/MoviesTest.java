package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Movies;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class MoviesTest extends DlTestCase {

    private Movies.MBR getValidMbr() {
        Movies.MBR mbr = new Movies.MBR();
        mbr.ll = new Movies.Point();
        mbr.ur = new Movies.Point();
        mbr.ll.lat = 20.0;
        mbr.ll.lon = -130.0;
        mbr.ur.lat = 50.0;
        mbr.ur.lon = -60.0;
        return mbr;
    }

    private Movies.Point getValidLocation() {
        Movies.Point location = new Movies.Point();
        location.lat = 30;
        location.lon = -100;
        return location;
    }
    
    private void startMovies(Movies s) throws DlException {
        assertNotNull("Null Movies", s);
        Movies.DataServiceStartParams in = new Movies.DataServiceStartParams();
        in.dbgLvl = 1;
        Movies.SXMError err = s.start(in);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Movies.SERVICE_NAME, Movies.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        startMovies(s);
    }

    /* Test normal request with valid parameters */
    public void testRequest0() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        Movies.GeoRequestParam in = new Movies.GeoRequestParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        Movies.SXMError err = s.request(in);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
    }

    /* Test request if missed location optional field */
    public void testRequest1() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        Movies.GeoRequestParam in = new Movies.GeoRequestParam();
        in.mbr = getValidMbr();

        Movies.SXMError err = s.request(in);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
    }

    /* Test request if missed mbr required field */
    public void testRequest2() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        Movies.GeoRequestParam in = new Movies.GeoRequestParam();
        in.location = getValidLocation();
        Movies.SXMError err = s.request(in);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequest3() throws DlException {
        Movies s = getBrokenMovies();
        assertNotNull("Null Movies", s);
        Movies.GeoRequestParam in = new Movies.GeoRequestParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        try {
            Movies.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal modify with valid parameters */
    public void testModify0() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        Movies.GeoModifyParam in = new Movies.GeoModifyParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        Movies.SXMError err = s.modify(in);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal modify without optional parameters */
    public void testModify1() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        Movies.GeoModifyParam in = new Movies.GeoModifyParam();
        Movies.SXMError err = s.modify(in);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
    }

    /* Test modify with broken url. DlException expected */
    public void testModify2() throws DlException {
        Movies s = getBrokenMovies();
        assertNotNull("Null Movies", s);
        Movies.GeoModifyParam in = new Movies.GeoModifyParam();
        in.mbr = getValidMbr();
        in.location = getValidLocation();
        try {
            Movies.SXMError err = s.modify(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal remove */
    public void testRemove0() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        Movies.SXMError err = s.remove();
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemove1() throws DlException {
        Movies s = getBrokenMovies();
        assertNotNull("Null Movies", s);
        try {
            Movies.SXMError err = s.remove();
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get status */
    public void testStatus0() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        Movies.Status status = new Movies.Status();
        Movies.SXMError err = s.status(status);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", status.service.value(), 1);
        assertEquals("Wrong data", status.substate.value(), 2);
    }

    /* Test get status with broken url. DlException expected */
    public void testStatus1() throws DlException {
        Movies s = getBrokenMovies();
        assertNotNull("Null Movies", s);
        try {
            Movies.Status status = new Movies.Status();
            Movies.SXMError err = s.status(status);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get version */
    public void testVersion0() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        Movies.Version ver = new Movies.Version();
        Movies.SXMError err = s.version(ver);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", ver.version, 1);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersion1() throws DlException {
        Movies s = getBrokenMovies();
        assertNotNull("Null Movies", s);
        try {
            Movies.Version ver = new Movies.Version();
            Movies.SXMError err = s.version(ver);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test get debug level */
    public void testGetDebug0() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        Movies.DebugLevel db = new Movies.DebugLevel();
        Movies.SXMError err = s.getDebugLevel(db);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", db.level, 1);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebug1() throws DlException {
        Movies s = getBrokenMovies();
        assertNotNull("Null Movies", s);
        try {
            Movies.DebugLevel db = new Movies.DebugLevel();
            Movies.SXMError err = s.getDebugLevel(db);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal set debug level with valid parameters */
    public void testSetDebug0() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        Movies.DebugLevel db = new Movies.DebugLevel();
        db.level = 1;
        Movies.SXMError err = s.setDebugLevel(db);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal set debug level without required parameters */
    public void testSetDebug1() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);
        Movies.SXMError err = s.setDebugLevel(null);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebug2() throws DlException {
        Movies s = getBrokenMovies();
        assertNotNull("Null Movies", s);
        try {
            Movies.DebugLevel db = new Movies.DebugLevel();
            db.level = 1;
            Movies.SXMError err = s.setDebugLevel(db);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extract image with required parameters */
    public void testExtract0() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);

        Movies.GeoExtractParam in = new Movies.GeoExtractParam();
        Movies.MoviesExtractResult out = new Movies.MoviesExtractResult();

        Movies.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        Movies.MovieTheater mc = out.data[0];
        assertEquals("Wrong name", "name", mc.name);
        assertEquals("Wrong id", new Integer(1), mc.id);
        assertEquals("Wrong extract_condition_flags", new Integer(2), mc.extract_condition_flags);
        assertEquals("Wrong user_category_flags", new Integer(12), mc.user_category_flags);

        Movies.MovieAmenities amenities = mc.amenity;
        assertEquals("Wrong stadiumseating", Movies.StadiumSeating.STADIUM_SEATING, amenities.stadiumseating);

        assertEquals("Wrong street", "street", mc.street);
        assertEquals("Wrong city", "city", mc.city);
        assertEquals("Wrong st", "st", mc.st);
        assertEquals("Wrong phone", "zip", mc.zip);
        assertEquals("Wrong showc", new Integer(3), mc.showc);
        assertEquals("Wrong lat", new Double(4.0), mc.lat);
        assertEquals("Wrong lon", new Double(5.0), mc.lon);
        assertEquals("Wrong distance", new Double(6.0), mc.distance);
        assertEquals("Wrong version", new Integer(7), mc.version);

        Movies.MovieList[] mlist = mc.show;
        assertNotNull("Null show[]", mlist);
        assertEquals("Wrong array size", 1, mlist.length);
        Movies.MovieList ml = mlist[0];
        assertEquals("Wrong mvid", new Integer(1), ml.mvid);
        assertEquals("Wrong rating", "rating", ml.rating);
        Movies.Time[] starttimes = ml.starttimes;
        assertNotNull("Null starttimes[]", starttimes);
        assertEquals("Wrong array size", 1, starttimes.length);
        Movies.Time t = starttimes[0];

        assertEquals("Wrong year", 2015, t.year);
        assertEquals("Wrong mon", 9, t.mon);
        assertEquals("Wrong day", 8, t.day);
        assertEquals("Wrong hour", 10, t.hour);
        assertEquals("Wrong min", 11, t.min);

        Movies.MovieObject movieobject = ml.movieinfo;
        assertEquals("Wrong id", new Integer(1), movieobject.id);
        assertEquals("Wrong title", "title", movieobject.title);
        assertEquals("Wrong runtimetype", Movies.RuntimeType.COMPUTED_DURATION, movieobject.runtimetype);
        assertEquals("Wrong runtime", new Integer(120), movieobject.runtime);

        String[] names = movieobject.anames;
        assertNotNull("Null anames[]", names);
        assertEquals("Wrong array size", 1, names.length);
        String actor = names[0];
        assertEquals("Wrong anames", "Actor", actor);

        assertEquals("Wrong synopsis", "synopsis", movieobject.synopsis);
    }

    /* Test normal extract without optional input parameters */
    public void testExtract1() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);

        Movies.MoviesExtractResult out = new Movies.MoviesExtractResult();

        Movies.SXMError err = s.extract(null, out);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal extract with broken url. DlException expected  */
    public void testExtract2() throws DlException {
        Movies s = getBrokenMovies();
        assertNotNull("Null Movies", s);

        Movies.GeoExtractParam in = new Movies.GeoExtractParam();
        Movies.MoviesExtractResult out = new Movies.MoviesExtractResult();

        try {
            Movies.SXMError err = s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extract ppoi image with required parameters */
    public void testExtractPPOI() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);

        Movies.PoiExtractParam in = new Movies.PoiExtractParam();
        Movies.MoviesExtractResult out = new Movies.MoviesExtractResult();

        //Check for null mbr
        in.mbr = null;
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        Movies.SXMError err = s.poiextract(in, out);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);

        //Check for invalid flags
        in.mbr = getValidMbr();
        in.extract_condition_flags = 0;
        in.user_category_flags = 0;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid mbr
        in.mbr = getValidMbr();
        in.mbr.ll.lat = 0;
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_PARAM, err);

        //Check normal extract without filtermask
        in.mbr = getValidMbr();
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);


        //Check for valid params
        in.mbr = getValidMbr();
        in.extract_condition_flags = 7;
        in.user_category_flags = 9;
        err = s.poiextract(in, out);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);

        Movies.MovieTheater mc = out.data[0];
        assertEquals("Wrong name", "name", mc.name);
        assertEquals("Wrong id", new Integer(1), mc.id);
        assertEquals("Wrong extract_condition_flags", new Integer(2), mc.extract_condition_flags);
        assertEquals("Wrong user_category_flags", new Integer(12), mc.user_category_flags);

        Movies.MovieAmenities amenities = mc.amenity;
        assertEquals("Wrong stadiumseating", Movies.StadiumSeating.STADIUM_SEATING, amenities.stadiumseating);

        assertEquals("Wrong street", "street", mc.street);
        assertEquals("Wrong city", "city", mc.city);
        assertEquals("Wrong st", "st", mc.st);
        assertEquals("Wrong phone", "zip", mc.zip);
        assertEquals("Wrong showc", new Integer(3), mc.showc);
        assertEquals("Wrong lat", new Double(4.0), mc.lat);
        assertEquals("Wrong lon", new Double(5.0), mc.lon);
        assertEquals("Wrong distance", new Double(6.0), mc.distance);
        assertEquals("Wrong version", new Integer(7), mc.version);

        Movies.MovieList[] mlist = mc.show;
        assertNotNull("Null show[]", mlist);
        assertEquals("Wrong array size", 1, mlist.length);
        Movies.MovieList ml = mlist[0];
        assertEquals("Wrong mvid", new Integer(1), ml.mvid);
        assertEquals("Wrong rating", "rating", ml.rating);
        Movies.Time[] starttimes = ml.starttimes;
        assertNotNull("Null starttimes[]", starttimes);
        assertEquals("Wrong array size", 1, starttimes.length);
        Movies.Time t = starttimes[0];

        assertEquals("Wrong year", 2015, t.year);
        assertEquals("Wrong mon", 9, t.mon);
        assertEquals("Wrong day", 8, t.day);
        assertEquals("Wrong hour", 10, t.hour);
        assertEquals("Wrong min", 11, t.min);

        Movies.MovieObject movieobject = ml.movieinfo;
        assertEquals("Wrong id", new Integer(1), movieobject.id);
        assertEquals("Wrong title", "title", movieobject.title);
        assertEquals("Wrong runtimetype", Movies.RuntimeType.COMPUTED_DURATION, movieobject.runtimetype);
        assertEquals("Wrong runtime", new Integer(120), movieobject.runtime);

        String[] names = movieobject.anames;
        assertNotNull("Null anames[]", names);
        assertEquals("Wrong array size", 1, names.length);
        String actor = names[0];
        assertEquals("Wrong anames", "Actor", actor);

        assertEquals("Wrong synopsis", "synopsis", movieobject.synopsis);
    }

    /* Test normal extract ppoi with broken url. DlException expected  */
    public void testExtractPPOIBroken() throws DlException {
        Movies s = getBrokenMovies();
        assertNotNull("Null Parking", s);

        Movies.PoiExtractParam in = new Movies.PoiExtractParam();
        Movies.MoviesExtractResult out = new Movies.MoviesExtractResult();

        try {
            Movies.SXMError err = s.poiextract(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }


    /* Test normal set ppoi without optional input parameters */
    public void testSetPPOI() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);

        // Check for null ppoiList
        Movies.PpoiSetParam in = new Movies.PpoiSetParam();
        in.ppoiList = null;
        Movies.SXMError err = s.ppoiset(in);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);

        // Check for empty ppoiList
        Movies.PpoiSpec[] empty_ppoiList = new Movies.PpoiSpec[0];
        in.ppoiList = empty_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
        
        // Check for invalid ppoiList
        Movies.PpoiSpec ps = new Movies.PpoiSpec();
        ps.ppoi_id = 0;
        ps.type_flags = 0;
        Movies.PpoiSpec[] invalid_ppoiList = {ps};
        in.ppoiList = invalid_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_PARAM, err);

        // Check for valid ppoiList
        ps.ppoi_id = 7;
        ps.type_flags = 7;
        Movies.PpoiSpec[] valid_ppoiList = {ps};
        in.ppoiList = valid_ppoiList;
        err = s.ppoiset(in);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
    }

    /* Test set ppoi with broken url. DlException expected  */
    public void testSetPPOIBroken() throws DlException {
        Movies s = getBrokenMovies();
        assertNotNull("Null Parking", s);

        Movies.PpoiSetParam in = new Movies.PpoiSetParam();
        Movies.PpoiSpec ps = new Movies.PpoiSpec();
        ps.ppoi_id = 7;
        ps.type_flags = 7;
        Movies.PpoiSpec[] valid_ppoiList = {ps};
        in.ppoiList = valid_ppoiList;

        try {
            Movies.SXMError err = s.ppoiset(in);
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
             Movies.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Movies.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsMoviesStatus event in "movies" event stream. */
    public void testEvtDsMoviesStatus() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Movies.EvtDsMoviesStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Movies.EvtDsMoviesStatus.NAME, e.getName());
        assertTrue(e instanceof Movies.EvtDsMoviesStatus);

        Movies.EvtDsMoviesStatus event  = (Movies.EvtDsMoviesStatus)e;

        assertEquals("Wrong status type", 1, event.getData().type.intValue());
        assertEquals("Wrong status param", 2, event.getData().param.intValue());
    }

    /* Check there is EvtDsMoviesData event in "movies" event stream. */
    public void testEvtDsMoviesData() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Movies.EvtDsMoviesData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Movies.EvtDsMoviesData.NAME, e.getName());
        assertTrue(e instanceof Movies.EvtDsMoviesData);

        Movies.EvtDsMoviesData event  = (Movies.EvtDsMoviesData)e;
    }

    /* Check there is EvtDsMoviesPpoi event in "movies" event stream. */
    public void testEvtDsMoviesPpoi() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Movies.EvtDsMoviesPpoi.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Movies.EvtDsMoviesPpoi.NAME, e.getName());
        assertTrue(e instanceof Movies.EvtDsMoviesPpoi);

        Movies.EvtDsMoviesPpoi event  = (Movies.EvtDsMoviesPpoi)e;

        assertEquals("Wrong PPOI flags", 0xFF, event.getData().flags.intValue());
    }
    /* Test normal get mbr */
    public void testGetMbr() throws DlException {
        Movies s = getMovies();
        assertNotNull("Null Movies", s);

        Movies.MBR out = new Movies.MBR();

        // null out
        Movies.SXMError err = s.getMbr(null);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_PARAM, err);

        // normal out
        err = s.getMbr(out);
        assertEquals("Wrong error code", Movies.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null ll", out.ll);
        assertEquals("Wrong ll.lon value", 1.0, out.ll.lon);
        assertEquals("Wrong ll.lat value", 2.0, out.ll.lat);
        assertNotNull("Null ur", out.ur);
        assertEquals("Wrong ur.lon value", 3.0, out.ur.lon);
        assertEquals("Wrong ur.lat value", 4.0, out.ur.lat);
    }

    /* Test get mbr with broken url. DlException expected */
    public void testGetMbrBroken() throws DlException {
        Movies s = getBrokenMovies();
        assertNotNull("Null Movies", s);

        Movies.MBR out = new Movies.MBR();

        try {
            Movies.SXMError err = s.getMbr(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
}
