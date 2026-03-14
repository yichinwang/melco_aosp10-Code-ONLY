package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.FishMap;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class FishMapTest extends DlTestCase {

    static final int gValidSize = 5;
    static final int gInvalidSize = 1;
    static final int gInvalidShift = 10;

    private void checkTestProducts(FishMap.PTSProducts products) {
        assertNotNull("Null PTSProducts", products);
        assertTrue("Wrong products.contourProductIds", checkArray(products.contourProductIds, gValidSize));
        assertTrue("Wrong products.recommendationProductIds", checkArray(products.recommendationProductIds, gValidSize));
    }

    private FishMap.PTSProducts getValidProducts() {
        FishMap.PTSProducts products = new FishMap.PTSProducts();
        products.contourProductIds = getArray(gValidSize);
        products.recommendationProductIds = getArray(gValidSize);
        return products;
    }

    private FishMap.PTSProducts getInvalidProducts() {
        FishMap.PTSProducts products = new FishMap.PTSProducts();
        products.contourProductIds = getArray(gValidSize, gInvalidShift);
        products.recommendationProductIds = getArray(gValidSize, gInvalidShift);
        return products;
    }

    private FishMap.PTSProducts getInvalidSizeProducts() {
        FishMap.PTSProducts products = new FishMap.PTSProducts();
        products.contourProductIds = getArray(gInvalidSize);
        products.recommendationProductIds = getArray(gInvalidSize);
        return products;
    }

    private void checkTestLocation(FishMap.Point location) {
        assertNotNull("Null Point", location);

        assertEquals("Wrong location.lat", 30.0, location.lat);
        assertEquals("Wrong location.lon", -100.0, location.lon);
    }

    private void checkTestMbr(FishMap.MBR mbr) {
        assertNotNull("Null MBR", mbr);

        assertNotNull("Null MBR.ll", mbr.ll);
        assertEquals("Wrong mbr.ll.lat", 20.0, mbr.ll.lat);
        assertEquals("Wrong mbr.ll.lon", -130.0, mbr.ll.lon);

        assertNotNull("Null MBR.ur", mbr.ur);
        assertEquals("Wrong mbr.ur.lat", 50.0, mbr.ur.lat);
        assertEquals("Wrong mbr.ur.lon", -60.0, mbr.ur.lon);
    }

    private FishMap.MBR getValidMbr() {
        FishMap.MBR mbr = new FishMap.MBR();
        mbr.ll = new FishMap.Point();
        mbr.ur = new FishMap.Point();
        mbr.ll.lat = 20.0;
        mbr.ll.lon = -130.0;
        mbr.ur.lat = 50.0;
        mbr.ur.lon = -60.0;
        return mbr;
    }

    private FishMap.MBR getInvalidMbr() {
        FishMap.MBR mbr = new FishMap.MBR();
        mbr.ll = new FishMap.Point();
        mbr.ur = new FishMap.Point();
        mbr.ll.lat = 0.0;
        mbr.ll.lon = 0.0;
        mbr.ur.lat = 0.0;
        mbr.ur.lon = 0.0;
        return mbr;
    }

    private void checkTestTime(FishMap.Time date) {
        assertNotNull("Null Time", date);

        assertEquals("Wrong year", 2017, date.year);
        assertEquals("Wrong mon", 1, date.mon);
        assertEquals("Wrong day", 2, date.day);
        assertEquals("Wrong hour", 3, date.hour);
        assertEquals("Wrong min", 4, date.min);
    }

    private void checkTestMetadata(FishMap.PTSMetadata meta) {
        assertNotNull("Null PTSMetadata", meta);
        
        assertEquals("Wrong productId", 1, meta.productId.intValue());
        assertEquals("Wrong productType", FishMap.PTSProductType.SXM_PTS_RECOMMENDATION_AREAS, meta.productType);
        assertEquals("Wrong tileUid", 2, meta.tileUid.intValue());
        assertEquals("Wrong tileSignature", 3, meta.tileSignature.intValue());
        checkTestMbr(meta.tileMbr);
        assertEquals("Wrong internalSxeSize", 4, meta.internalSxeSize.intValue());
        assertEquals("Wrong internalSxeIndex", 5, meta.internalSxeIndex.intValue());
        checkTestTime(meta.issueTime);
        checkTestTime(meta.startTime);
        checkTestTime(meta.endTime);
        assertEquals("Wrong error", FishMap.SXMError.SXM_ERR_THREAD, meta.error);
    }

    private void startFishMap(FishMap s) throws DlException {
        assertNotNull("Null FishMap", s);

        FishMap.FishMapStartParams in = new FishMap.FishMapStartParams();
        in.dbgLvl = 1;
        in.isCFileUsed = true;
        FishMap.SXMError err = s.start(in);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(FishMap.SERVICE_NAME, FishMap.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);
        startFishMap(s);
    }

    /* Test normal get version */
    public void testVersion() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        assertEquals("Version method failed", FishMap.SXMError.SXM_ERR_PARAM, s.version(null));

        FishMap.Version out = new FishMap.Version();
        assertEquals("Version method failed", FishMap.SXMError.SXM_ERR_NO_DB, s.version(out));
        assertEquals("Wrong version value", 0, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.Version out = new FishMap.Version();
        try {
            FishMap.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.getDebugLevel(null));

        FishMap.DebugLevel out = new FishMap.DebugLevel();
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, s.getDebugLevel(out));
        assertEquals("Wrong debug level", 1, out.level);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.DebugLevel out = new FishMap.DebugLevel();

        try {
            FishMap.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.DebugLevel in = new FishMap.DebugLevel();

        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.setDebugLevel(in));

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, s.setDebugLevel(in));
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.DebugLevel in = new FishMap.DebugLevel();

        try {
            FishMap.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.status(null));

        FishMap.Status out = new FishMap.Status();

        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, s.status(out));
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", FishMap.ServiceStatus.SXM_SERVICE_STOPPED, out.service);
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", FishMap.ServiceSubStatus.SXM_SUBS_FULL, out.substate);
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.Status out = new FishMap.Status();

        try {
            FishMap.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapRequestParam in = new FishMap.FishMapRequestParam();

        // Check for empty parameters
        in.reqName = null;
        in.mbr = null;
        in.products = null;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.request(in));

        // Check for invalid name
        in.reqName = "invalid";
        in.mbr = getValidMbr();
        in.products = getValidProducts();
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.request(in));

        // Check for inavlid mbr
        in.reqName = "reqName";
        in.mbr = getInvalidMbr();
        in.products = getValidProducts();
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.request(in));

        // Check for invalid products
        in.reqName = "reqName";
        in.mbr = getValidMbr();
        in.products = getInvalidProducts();
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.request(in));

        // Check for invalid size products
        in.reqName = "reqName";
        in.mbr = getValidMbr();
        in.products = getInvalidSizeProducts();
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.request(in));

        // Check for valid params
        in.reqName = "reqName";
        in.mbr = getValidMbr();
        in.products = getValidProducts();
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, s.request(in));
    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapRequestParam in = new FishMap.FishMapRequestParam();
        in.reqName = "reqName";
        in.mbr = getValidMbr();
        in.products = getValidProducts();

        try {
            FishMap.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal modify */
    public void testModify() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapModifyParam in = new FishMap.FishMapModifyParam();

        // Check for empty parameters
        in.reqName = null;
        in.mbr = null;
        in.products = null;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.modify(in));

        // Check for invalid name
        in.reqName = "invalid";
        in.mbr = getValidMbr();
        in.products = getValidProducts();
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.modify(in));

        // Check for inavlid mbr
        in.reqName = "reqName";
        in.mbr = getInvalidMbr();
        in.products = getValidProducts();
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.modify(in));

        // Check for invalid products
        in.reqName = "reqName";
        in.mbr = getValidMbr();
        in.products = getInvalidProducts();
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.modify(in));

        // Check for invalid size products
        in.reqName = "reqName";
        in.mbr = getValidMbr();
        in.products = getInvalidSizeProducts();
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.modify(in));

        // Check for valid params
        in.reqName = "reqName";
        in.mbr = getValidMbr();
        in.products = getValidProducts();
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, s.modify(in));
    }

    /* Test modify with broken url. DlException expected */
    public void testModifyBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapModifyParam in = new FishMap.FishMapModifyParam();
        in.reqName = "reqName";
        in.mbr = getValidMbr();
        in.products = getValidProducts();

        try {
            FishMap.SXMError err = s.modify(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal remove */
    public void testRemove() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapRemoveParam in = new FishMap.FishMapRemoveParam();

        // Check for null name
        in.reqName = null;
        FishMap.SXMError err = s.remove(in);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid name
        in.reqName = "invalid";
        err = s.remove(in);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, err);

        // Check for valid name
        in.reqName = "reqName";
        err = s.remove(in);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemoveBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapRemoveParam in = new FishMap.FishMapRemoveParam();
        in.reqName = "reqName";

        try {
            FishMap.SXMError err = s.remove(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractInfo */
    public void testExtractInfo() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapExtractInfoParam in = new FishMap.FishMapExtractInfoParam();
        FishMap.PTSProductInfo out = new FishMap.PTSProductInfo();

        // Check for empty input param
        in.reqName = null;
        in.productId = 1;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.extractInfo(in, out));

        // Check for empty output param
        in.reqName = "reqName";
        in.productId = 1;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.extractInfo(in, null));

        // Check for invalid name
        in.reqName = "invalid";
        in.productId = 1;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.extractInfo(in, out));

        // Check for invalid productId
        in.reqName = "reqName";
        in.productId = 99;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.extractInfo(in, out));

        // Check for valid params
        in.reqName = "reqName";
        in.productId = 1;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, s.extractInfo(in, out));

        assertEquals("Wrong productId", 1, out.productId.intValue());
        assertEquals("Wrong productType", FishMap.PTSProductType.SXM_PTS_RECOMMENDATION_AREAS, out.productType);
        assertEquals("Wrong extractCount", 2, out.extractCount.intValue());
    }

    /* Test extractInfo with broken url. DlException expected */
    public void testExtractInfoBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapExtractInfoParam in = new FishMap.FishMapExtractInfoParam();
        FishMap.PTSProductInfo out = new FishMap.PTSProductInfo();
        in.reqName = "reqName";
        in.productId = 1;

        try {
            FishMap.SXMError err = s.extractInfo(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extract */
    public void testExtract() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapExtractParam in = new FishMap.FishMapExtractParam();
        FishMap.FishMapTilesMetadataExtractResult out = new FishMap.FishMapTilesMetadataExtractResult();

        // Check for empty input param
        in.reqName = null;
        in.productId = 1;
        in.tileUids = null;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.extract(in, out));

        // Check for empty output param
        in.reqName = "reqName";
        in.productId = 1;
        in.tileUids = getArray(gValidSize);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.extract(in, null));

        // Check for invalid name
        in.reqName = "invalid";
        in.productId = 1;
        in.tileUids = getArray(gValidSize);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.extract(in, out));

        // Check for invalid productId
        in.reqName = "reqName";
        in.productId = 99;
        in.tileUids = getArray(gValidSize);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.extract(in, out));

        // Check for invalid tileUids
        in.reqName = "reqName";
        in.productId = 1;
        in.tileUids = getArray(gValidSize, gInvalidShift);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.extract(in, out));

        // Check for invalid size tileUids
        in.reqName = "reqName";
        in.productId = 1;
        in.tileUids = getArray(gInvalidSize);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.extract(in, out));

        // Check for valid params
        in.reqName = "reqName";
        in.productId = 1;
        in.tileUids = getArray(gValidSize);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, s.extract(in, out));

        assertNotNull("Null headers[]", out.headers);
        assertEquals("Wrong array size", 1, out.headers.length);
        assertNotNull("NULL element in array", out.headers[0]);
        FishMap.PTSMetadata obj = out.headers[0];
        checkTestMetadata(obj);
    }

    /* Test extract with broken url. DlException expected */
    public void testExtractBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapExtractParam in = new FishMap.FishMapExtractParam();
        FishMap.FishMapTilesMetadataExtractResult out = new FishMap.FishMapTilesMetadataExtractResult();
        in.reqName = "reqName";
        in.productId = 1;
        in.tileUids = getArray(gValidSize);

        try {
            FishMap.SXMError err = s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractData */
    public void testExtractData() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapExtractParam in = new FishMap.FishMapExtractParam();
        FishMap.FishMapTilesExtractResult out = new FishMap.FishMapTilesExtractResult();

        // Check for empty input param
        in.reqName = null;
        in.productId = 1;
        in.tileUids = null;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.extractData(in, out));

        // Check for empty output param
        in.reqName = "reqName";
        in.productId = 1;
        in.tileUids = getArray(gValidSize);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.extractData(in, null));

        // Check for invalid name
        in.reqName = "invalid";
        in.productId = 1;
        in.tileUids = getArray(gValidSize);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.extractData(in, out));

        // Check for invalid productId
        in.reqName = "reqName";
        in.productId = 99;
        in.tileUids = getArray(gValidSize);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.extractData(in, out));

        // Check for invalid tileUids
        in.reqName = "reqName";
        in.productId = 1;
        in.tileUids = getArray(gValidSize, gInvalidShift);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.extractData(in, out));

        // Check for invalid size tileUids
        in.reqName = "reqName";
        in.productId = 1;
        in.tileUids = getArray(gInvalidSize);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.extractData(in, out));

        // Check for valid params
        in.reqName = "reqName";
        in.productId = 1;
        in.tileUids = getArray(gValidSize);
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, s.extractData(in, out));

        //Check Tile:
        assertNotNull("Null tiles[]", out.tiles);
        assertEquals("Wrong array size", 1, out.tiles.length);
        assertNotNull("NULL element in array", out.tiles[0]);
        FishMap.PTSTile obj = out.tiles[0];

        //tile header
        checkTestMetadata(obj.header);

        //contour
        assertNotNull("Null contours[]", obj.contours);
        assertEquals("Wrong array size", 1, obj.contours.length);
        assertNotNull("NULL element in array", obj.contours[0]);
        FishMap.PTSContour contour = obj.contours[0];
        assertEquals("Wrong contour value", 1.5, contour.value);
        assertNotNull("Null contour points[]", contour.points);
        assertEquals("Wrong array size", 1, contour.points.length);
        assertNotNull("NULL element in array", contour.points[0]);
        checkTestLocation(contour.points[0]);

        //recommendation
        assertNotNull("Null recommendations[]", obj.recommendations);
        assertEquals("Wrong array size", 1, obj.recommendations.length);
        assertNotNull("NULL element in array", obj.recommendations[0]);
        FishMap.PTSPolygon polygon = obj.recommendations[0];
        assertEquals("Wrong polygon recommendation", 1, polygon.recommendation.intValue());
        assertNotNull("Null polygon points[]", polygon.points);
        assertEquals("Wrong array size", 1, polygon.points.length);
        assertNotNull("NULL element in array", polygon.points[0]);
        checkTestLocation(polygon.points[0]);
    }

    /* Test extractData with broken url. DlException expected */
    public void testExtractDataBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapExtractParam in = new FishMap.FishMapExtractParam();
        FishMap.FishMapTilesExtractResult out = new FishMap.FishMapTilesExtractResult();
        in.reqName = "reqName";
        in.productId = 1;
        in.tileUids = getArray(gValidSize);

        try {
            FishMap.SXMError err = s.extractData(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractRetransmissionTime */
    public void testExtractRetransmissionTime() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapExtractRetransmissionTimeParam in = new FishMap.FishMapExtractRetransmissionTimeParam();
        FishMap.FishMapRetransmissionTimeUpdate out = new FishMap.FishMapRetransmissionTimeUpdate();

        // Check for empty output param
        in.productId = 1;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.extractRetransmissionTime(in, null));

        // Check for invalid productId
        in.productId = 99;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.extractRetransmissionTime(in, out));

        // Check for valid params
        in.productId = 1;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, s.extractRetransmissionTime(in, out));

        //Check output object:
        checkTestTime(out.timestamp);
        assertNull("Not Null productId", out.productId);
    }

    /* Test extractRetransmissionTime with broken url. DlException expected */
    public void testExtractRetransmissionTimeBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapExtractRetransmissionTimeParam in = new FishMap.FishMapExtractRetransmissionTimeParam();
        FishMap.FishMapRetransmissionTimeUpdate out = new FishMap.FishMapRetransmissionTimeUpdate();
        in.productId = 1;

        try {
            FishMap.SXMError err = s.extractRetransmissionTime(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal getProducts */
    public void testGetProducts() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapGetProductsParam in = new FishMap.FishMapGetProductsParam();
        FishMap.PTSProducts out = new FishMap.PTSProducts();

        // Check for empty input param
        in.productType = null;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.getProducts(in, out));

        // Check for empty output param
        in.productType = FishMap.PTSProductType.SXM_PTS_CONTOUR_LINE;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.getProducts(in, null));

        // Check for invalid productType
        in.productType = FishMap.PTSProductType.SXM_PTS_RECOMMENDATION_AREAS;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.getProducts(in, out));

        // Check for valid params
        in.productType = FishMap.PTSProductType.SXM_PTS_CONTOUR_LINE;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, s.getProducts(in, out));

        checkTestProducts(out);
    }

    /* Test getProducts with broken url. DlException expected */
    public void testGetProductsBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapGetProductsParam in = new FishMap.FishMapGetProductsParam();
        FishMap.PTSProducts out = new FishMap.PTSProducts();
        in.productType = FishMap.PTSProductType.SXM_PTS_CONTOUR_LINE;

        try {
            FishMap.SXMError err = s.getProducts(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal getProductsDescriptions */
    public void testGetProductsDescriptions() throws DlException {
        FishMap s = getFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapGetProductsDescsParam in = new FishMap.FishMapGetProductsDescsParam();
        FishMap.FishMapProductsDescsExtractResult out = new FishMap.FishMapProductsDescsExtractResult();

        // Check for empty input param
        in.products = null;
        in.extractContent = false;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.getProductsDescriptions(in, out));

        // Check for empty output param
        in.products = getValidProducts();
        in.extractContent = false;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_PARAM, s.getProductsDescriptions(in, null));

        // Check for invalid products
        in.products = getInvalidProducts();
        in.extractContent = false;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.getProductsDescriptions(in, out));

        // Check for invalid size products
        in.products = getInvalidSizeProducts();
        in.extractContent = false;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.getProductsDescriptions(in, out));

        // Check for invalid extractContent
        in.products = getValidProducts();
        in.extractContent = true;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_INVAL, s.getProductsDescriptions(in, out));

        // Check for valid params
        in.products = getValidProducts();
        in.extractContent = false;
        assertEquals("Wrong error code", FishMap.SXMError.SXM_ERR_OK, s.getProductsDescriptions(in, out));

        //Contour Product Description:
        assertNotNull("Null contourDescs[]", out.contourDescs);
        assertEquals("Wrong array size", 1, out.contourDescs.length);
        assertNotNull("NULL element in array", out.contourDescs[0]);
        FishMap.PTSContourProductDesc cpd = out.contourDescs[0];
        assertEquals("Wrong productId", 1, cpd.productId.intValue());
        assertEquals("Wrong productType", FishMap.PTSProductType.SXM_PTS_RECOMMENDATION_AREAS, cpd.productType);
        assertEquals("Wrong productName", "name", cpd.productName);
        assertEquals("Wrong productText", "text", cpd.productText);
        assertEquals("Wrong productSignature", 2, cpd.productSignature.intValue());

        assertNotNull("Null Contour Value Description", cpd.value);
        assertEquals("Wrong value min", 3, cpd.value.min.intValue());
        assertEquals("Wrong value max", 4, cpd.value.max.intValue());
        assertEquals("Wrong value unitName", "unitName", cpd.value.unitName);
        
        //Recommendation Product Description:
        assertNotNull("Null recommendationDescs[]", out.recommendationDescs);
        assertEquals("Wrong array size", 1, out.recommendationDescs.length);
        assertNotNull("NULL element in array", out.recommendationDescs[0]);
        FishMap.PTSRecommendationProductDesc rpd = out.recommendationDescs[0];
        assertEquals("Wrong productId", 1, rpd.productId.intValue());
        assertEquals("Wrong productType", FishMap.PTSProductType.SXM_PTS_RECOMMENDATION_AREAS, rpd.productType);
        assertEquals("Wrong productName", "name", rpd.productName);
        assertEquals("Wrong productText", "text", rpd.productText);
        assertEquals("Wrong productSignature", 2, rpd.productSignature.intValue());
        assertEquals("Wrong error", FishMap.SXMError.SXM_ERR_INVAL, rpd.error);

        assertNotNull("Null recommendations[]", rpd.recommendations);
        assertEquals("Wrong array size", 1, rpd.recommendations.length);
        assertNotNull("NULL element in array", rpd.recommendations[0]);
        FishMap.PTSRecommendation r = rpd.recommendations[0];
        assertEquals("Wrong recommendation name", "name", r.name);
        assertEquals("Wrong recommendation text", "text", r.text);
    }

    /* Test getProductsDescriptions with broken url. DlException expected */
    public void testGetProductsDescriptionsBroken() throws DlException {
        FishMap s = getBrokenFishMap();
        assertNotNull("Null FishMap", s);

        FishMap.FishMapGetProductsDescsParam in = new FishMap.FishMapGetProductsDescsParam();
        FishMap.FishMapProductsDescsExtractResult out = new FishMap.FishMapProductsDescsExtractResult();
        in.products = getValidProducts();
        in.extractContent = false;

        try {
            FishMap.SXMError err = s.getProductsDescriptions(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Check there is EvtDsFishmapStatus event in "fishmap" event stream. */
    public void testEvtDsFishmapStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, FishMap.EvtDsFishmapStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(FishMap.EvtDsFishmapStatus.NAME, e.getName());
        assertTrue(e instanceof FishMap.EvtDsFishmapStatus);

        FishMap.EvtDsFishmapStatus event = (FishMap.EvtDsFishmapStatus) e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsFishmapProductsUpdate event in "fishmap" event stream. */
    public void testEvtDsFishmapProductsUpdate0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, FishMap.EvtDsFishmapProductsUpdate.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(FishMap.EvtDsFishmapProductsUpdate.NAME, e.getName());
        assertTrue(e instanceof FishMap.EvtDsFishmapProductsUpdate);

        FishMap.EvtDsFishmapProductsUpdate event = (FishMap.EvtDsFishmapProductsUpdate) e;

        assertEquals(FishMap.PTSProductType.SXM_PTS_CONTOUR_LINE, event.getData().productType);
    }

    /* Check there is EvtDsFishmapData event in "fishmap" event stream. */
    public void testEvtDsFishmapData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, FishMap.EvtDsFishmapData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(FishMap.EvtDsFishmapData.NAME, e.getName());
        assertTrue(e instanceof FishMap.EvtDsFishmapData);

        FishMap.EvtDsFishmapData event = (FishMap.EvtDsFishmapData) e;

        assertEquals("reqName", event.getData().reqName);
        
        assertNotNull(event.getData().productInfo);
        FishMap.PTSProductInfo info = event.getData().productInfo;
        assertEquals("Wrong productId", 1, info.productId.intValue());
        assertEquals("Wrong productType", FishMap.PTSProductType.SXM_PTS_RECOMMENDATION_AREAS, info.productType);
        assertEquals("Wrong extractCount", 2, info.extractCount.intValue());
    }

    /* Check there is EvtDsFishmapRetransmissionTime event in "fishmap" event stream. */
    public void testEvtDsFishmapRetransmissionTime() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, FishMap.EvtDsFishmapRetransmissionTime.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(FishMap.EvtDsFishmapRetransmissionTime.NAME, e.getName());
        assertTrue(e instanceof FishMap.EvtDsFishmapRetransmissionTime);

        FishMap.EvtDsFishmapRetransmissionTime event = (FishMap.EvtDsFishmapRetransmissionTime) e;

        assertEquals("Wrong productId", 1, event.getData().productId.intValue());
        checkTestTime(event.getData().timestamp);
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             FishMap.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(FishMap.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }
}
