
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Wxagw;
import com.sxm.sxedl.Binary;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class WxagwTest extends DlTestCase {

    private EventStream getEventStream() {
        return getEventStream(Wxagw.SERVICE_NAME, Wxagw.EVENTS);
    }

    public interface ExtractMetadataTestRunner {
        public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                throws DlException;
    }

    public interface ExtractRasterTestRunner {
        public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException;
    }

    public interface ExtractPlainTestRunner {
        public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                throws DlException;
    }

    public void generalTestExtractMetadata(ExtractMetadataTestRunner runner, Wxagw.GwsProductId id) throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        startWxagw(s);

        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();

        /* Test normal Extract with null name */
        in.name = null;
        Wxagw.SXMError err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_INVAL, err);
        
        /* Test normal Extract with null out */
        in.name = "name";
        err = runner.run(s, in, null);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_INVAL, err);

        /* Test normal Extract with invalid name */
        in.name = "invalid_name";
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test normal Extract with valid name */
        in.name = "name";
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);
        checkMetadata(out, id);
    }

    public void generalTestExtractMetadataBroken(ExtractMetadataTestRunner runner) throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);
        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        in.name = "name";
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();
        try {
            Wxagw.SXMError err = runner.run(s, in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    public void generalTestExtractRaster(ExtractRasterTestRunner runner) throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        startWxagw(s);

        Wxagw.GwsExtractTileParam in = new Wxagw.GwsExtractTileParam();
        Binary out = new Binary();

        /* Test Extractraster with null name */
        in.name = null;
        in.tileID = 2;
        in.issue = 1;
        in.extractRasterRawDataWithoutCropping = true;
        Wxagw.SXMError err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_INVAL, err);

        /* Test Extractraster with null out */
        in.name = "name";
        in.tileID = 2;
        in.issue = 1;
        in.extractRasterRawDataWithoutCropping = true;
        err = runner.run(s, in, null);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_INVAL, err);

        /* Test Extractraster with invalid name */
        in.name = "invalid_name";
        in.tileID = 2;
        in.issue = 1;
        in.extractRasterRawDataWithoutCropping = true;
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test Extractraster with invalid tile_index */
        in.name = "name";
        in.tileID = 0;
        in.issue = 1;
        in.extractRasterRawDataWithoutCropping = true;
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test Extractraster with invalid issue */
        in.name = "name";
        in.tileID = 2;
        in.issue = 0;
        in.extractRasterRawDataWithoutCropping = true;
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test Extractraster with invalid extractRasterRawDataWithoutCropping */
        in.name = "name";
        in.tileID = 2;
        in.issue = 0;
        in.extractRasterRawDataWithoutCropping = false;
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test Extractraster with valid params */
        in.name = "name";
        in.tileID = 2;
        in.issue = 1;
        in.extractRasterRawDataWithoutCropping = true;
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);
        assertTrue("Wrong data from input stream", checkBinary(out.getInputStream(), (byte) 1));
    }

    public void generalTestExtractRasterBroken(ExtractRasterTestRunner runner) throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractTileParam in = new Wxagw.GwsExtractTileParam();
        Binary out = new Binary();

        in.name = "name";
        in.issue = 1;
        in.tileID = 2;
        try {
            Wxagw.SXMError err = runner.run(s, in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    public void generalTestExtractPlain(ExtractPlainTestRunner runner, Object out) throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        Wxagw.GwsExtractTileParam in = new Wxagw.GwsExtractTileParam();
        startWxagw(s);

        /* Test Extractplain with null name */
        in.name = null;
        in.tileID = 2;
        in.issue = 1;
        in.extractRasterRawDataWithoutCropping = true;
        Wxagw.SXMError err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_INVAL, err);

        /* Test Extractplain with null out */
        in.name = "name";
        in.tileID = 2;
        in.issue = 1;
        in.extractRasterRawDataWithoutCropping = true;
        err = runner.run(s, in, null);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_INVAL, err);

        /* Test Extractplain with invalid name */
        in.name = "invalid_name";
        in.tileID = 2;
        in.issue = 1;
        in.extractRasterRawDataWithoutCropping = true;
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test Extractplain with invalid tile_index */
        in.name = "name";
        in.tileID = 0;
        in.issue = 1;
        in.extractRasterRawDataWithoutCropping = true;
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test Extractplain with invalid issue */
        in.name = "name";
        in.tileID = 2;
        in.issue = 0;
        in.extractRasterRawDataWithoutCropping = true;
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test Extractplain with invalid extractRasterRawDataWithoutCropping */
        in.name = "name";
        in.tileID = 2;
        in.issue = 0;
        in.extractRasterRawDataWithoutCropping = false;
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test Extractplain with valid params */
        in.name = "name";
        in.tileID = 2;
        in.issue = 1;
        in.extractRasterRawDataWithoutCropping = true;
        err = runner.run(s, in, out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);
    }

    public void generalTestExtractPlainBroken(ExtractPlainTestRunner runner, Object out) throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractTileParam in = new Wxagw.GwsExtractTileParam();

        in.name = "name";
        in.issue = 1;
        in.tileID = 2;
        in.extractRasterRawDataWithoutCropping = true;
        try {
            Wxagw.SXMError err = runner.run(s, in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    private void checkBufr(Wxagw.GwsTileListOfBufr out) {
        assertNotNull("Null bufrs[]", out.bufrs);
        assertEquals("Wrong array size", 1, out.bufrs.length);
        assertNotNull("Null element in array", out.bufrs[0]);
        Wxagw.GwsBufr b = out.bufrs[0];
        assertNotNull("Null reports[]", b.reports);
        assertEquals("Wrong array size", 1, b.reports.length);
        assertNotNull("Null element in array", b.reports[0]);
        Wxagw.GwsStationReport r = b.reports[0];
        assertNotNull("Null altimeter", r.altimeter);
        assertEquals("Wrong altimeter", new Double(1.0), r.altimeter);
        assertNotNull("Null cloudCoverage", r.cloudCoverage);
        assertEquals("Wrong cloudCoverage", Wxagw.CloudCoverType.ONE_OCTA_OR_LESS, r.cloudCoverage);
        assertNotNull("Null cloudObs[]", r.cloudObs);
        assertEquals("Wrong array size", 1, r.cloudObs.length);
        assertNotNull("Null element in array", r.cloudObs[0]);
        Wxagw.CloudObs co = r.cloudObs[0];
        assertNotNull("Null coverage", co.coverage);
        assertEquals("Wrong coverage", Wxagw.CloudDistributionForAviation.BROKEN_CD, co.coverage);
        assertNotNull("Null height", co.height);
        assertEquals("Wrong height", new Double(2.0), co.height);
        assertNotNull("Null type", co.type);
        assertEquals("Wrong type", Wxagw.CloudType.STRATOCUMULUS, co.type);
        assertNotNull("Null day", r.day);
        assertEquals("Wrong day", new Integer(1), r.day);
        assertNotNull("Null dewpoint", r.dewpoint);
        assertEquals("Wrong dewpoint", new Double(3.0), r.dewpoint);
        assertNotNull("Null highCloudType", r.highCloudType);
        assertEquals("Wrong highCloudType", Wxagw.CloudType.STRATUS, r.highCloudType);
        assertNotNull("Null horizontalVisibility", r.horizontalVisibility);
        assertEquals("Wrong horizontalVisibility", new Double(4.0), r.horizontalVisibility);
        assertNotNull("Null hour", r.hour);
        assertEquals("Wrong hour", new Integer(3), r.hour);
        assertNotNull("Null lat", r.lat);
        assertEquals("Wrong lat", new Double(5.0), r.lat);
        assertNotNull("Null locationId", r.locationId);
        assertEquals("Wrong locationId", new String("LOCATION"), r.locationId);
        assertNotNull("Null lon", r.lon);
        assertEquals("Wrong lon", new Double(6.0), r.lon);
        assertNotNull("Null lowCloudCoverage", r.lowCloudCoverage);
        assertEquals("Wrong lowCloudCoverage", new Integer(4), r.lowCloudCoverage);
        assertNotNull("Null lowCloudType", r.lowCloudType);
        assertEquals("Wrong lowCloudType", Wxagw.CloudType.CUMULUS, r.lowCloudType);
        assertNotNull("Null maxTemp24", r.maxTemp24);
        assertEquals("Wrong maxTemp24", new Double(7.0), r.maxTemp24);
        assertNotNull("Null maxTemp6", r.maxTemp6);
        assertEquals("Wrong maxTemp6", new Double(8.0), r.maxTemp6);
        assertNotNull("Null midCloudCoverage", r.midCloudCoverage);
        assertEquals("Wrong midCloudCoverage", new Integer(5), r.midCloudCoverage);
        assertNotNull("Null midCloudType", r.midCloudType);
        assertEquals("Wrong midCloudType", Wxagw.CloudType.CUMULONIMBUS, r.midCloudType);
        assertNotNull("Null minTemp24", r.minTemp24);
        assertEquals("Wrong minTemp24", new Double(9.0), r.minTemp24);
        assertNotNull("Null minTemp6", r.minTemp6);
        assertEquals("Wrong minTemp6", new Double(10.0), r.minTemp6);
        assertNotNull("Null minute", r.minute);
        assertEquals("Wrong minute", new Integer(6), r.minute);
        assertNotNull("Null month", r.month);
        assertEquals("Wrong month", new Integer(7), r.month);
        assertNotNull("Null numberOfCloudObs", r.numberOfCloudObs);
        assertEquals("Wrong numberOfCloudObs", new Integer(8), r.numberOfCloudObs);
        assertNotNull("Null numberOfRvrObs", r.numberOfRvrObs);
        assertEquals("Wrong numberOfRvrObs", new Integer(9), r.numberOfRvrObs);
        assertNotNull("Null numberOfWeatherObs", r.numberOfWeatherObs);
        assertEquals("Wrong numberOfWeatherObs", new Integer(10), r.numberOfWeatherObs);
        assertNotNull("Null numPrevObs", r.numPrevObs);
        assertEquals("Wrong numPrevObs", new Integer(11), r.numPrevObs);
        assertNotNull("Null peakWindDirection", r.peakWindDirection);
        assertEquals("Wrong peakWindDirection", new Integer(12), r.peakWindDirection);
        assertNotNull("Null peakWindHour", r.peakWindHour);
        assertEquals("Wrong peakWindHour", new Integer(13), r.peakWindHour);
        assertNotNull("Null peakWindMinute", r.peakWindMinute);
        assertEquals("Wrong peakWindMinute", new Integer(14), r.peakWindMinute);
        assertNotNull("Null peakWindSpeed", r.peakWindSpeed);
        assertEquals("Wrong peakWindSpeed", new Double(15.0), r.peakWindSpeed);
        assertNotNull("Null precip", r.precip);
        assertEquals("Wrong precip", new Double(11.0), r.precip);
        assertNotNull("Null precipLast24", r.precipLast24);
        assertEquals("Wrong precipLast24", new Double(12.0), r.precipLast24);
        assertNotNull("Null precipLast6", r.precipLast6);
        assertEquals("Wrong precipLast6", new Double(13.0), r.precipLast6);
        assertNotNull("Null precipLastHour", r.precipLastHour);
        assertEquals("Wrong precipLastHour", new Double(14.0), r.precipLastHour);
        assertNotNull("Null precipObs[]", r.precipObs);
        assertEquals("Wrong array size", 1, r.precipObs.length);
        assertNotNull("Null element in array", r.precipObs[0]);
        Wxagw.PrecipitationObs po = r.precipObs[0];
        assertNotNull("Null obsChar", po.obsChar);
        assertEquals("Wrong obsChar", Wxagw.CharacterOfObscuration.FREEZING, po.obsChar);
        assertNotNull("Null obscuration[]", po.obscuration);
        assertEquals("Wrong array size", 1, po.obscuration.length);
        assertNotNull("Null element in array", po.obscuration[0]);
        assertEquals("Wrong obscuration", new String("obscuration"), po.obscuration[0]);
        assertNotNull("Null occuranceTime[]", po.occuranceTime);
        assertEquals("Wrong array size", 1, po.occuranceTime.length);
        assertNotNull("Null element in array", po.occuranceTime[0]);
        assertEquals("Wrong occuranceTime", new String("occuranceTime"), po.occuranceTime[0]);
        assertNotNull("Null otherPhenom[]", po.otherPhenom);
        assertEquals("Wrong array size", 1, po.otherPhenom.length);
        assertNotNull("Null element in array", po.otherPhenom[0]);
        assertEquals("Wrong otherPhenom", new String("otherPhenom"), po.otherPhenom[0]);
        assertNotNull("Null precipChar", po.precipChar);
        assertEquals("Wrong precipChar", Wxagw.CharacterOfPrecipitation.DEPOSITION, po.precipChar);
        assertNotNull("Null precipIntents", po.precipIntents);
        assertEquals("Wrong precipIntents", Wxagw.IntensityOfPhenomenon.HEAVY, po.precipIntents);
        assertNotNull("Null precipType[]", po.precipType);
        assertEquals("Wrong array size", 1, po.precipType.length);
        assertNotNull("Null element in array", po.precipType[0]);
        assertEquals("Wrong precipType", new String("precipType"), po.precipType[0]);
        assertNotNull("Null precipTime", r.precipTime);
        assertEquals("Wrong precipTime", new Integer(16), r.precipTime);
        assertNotNull("Null pressureChange", r.pressureChange);
        assertEquals("Wrong pressureChange", new Double(15.0), r.pressureChange);
        assertNotNull("Null pressureTend", r.pressureTend);
        assertEquals("Wrong pressureTend", Wxagw.PressureTendencyType.INCREASING, r.pressureTend);
        assertNotNull("Null rvrObs[]", r.rvrObs);
        assertEquals("Wrong array size", 1, r.rvrObs.length);
        assertNotNull("Null element in array", r.rvrObs[0]);
        Wxagw.RvrObs ro = r.rvrObs[0];
        assertNotNull("Null runwayId", ro.runwayId);
        assertEquals("Wrong runwayId", new String("runwayId"), ro.runwayId);
        assertNotNull("Null tendancy", ro.tendancy);
        assertEquals("Wrong tendancy", Wxagw.TendancyOfRvr.DECREASING_RVR, ro.tendancy);
        assertNotNull("Null visualRange", ro.visualRange);
        assertEquals("Wrong visualRange", new Double(50.0), ro.visualRange);
        assertNotNull("Null seaLevelPressure", r.seaLevelPressure);
        assertEquals("Wrong seaLevelPressure", new Double(16.0), r.seaLevelPressure);
        assertNotNull("Null shipDirection", r.shipDirection);
        assertEquals("Wrong shipDirection", new Integer(17), r.shipDirection);
        assertNotNull("Null shipSpeed", r.shipSpeed);
        assertEquals("Wrong shipSpeed", new Integer(18), r.shipSpeed);
        assertNotNull("Null snowDepth", r.snowDepth);
        assertEquals("Wrong snowDepth", new Double(17.0), r.snowDepth);
        assertNotNull("Null startHourPrev", r.startHourPrev);
        assertEquals("Wrong startHourPrev", new Integer(19), r.startHourPrev);
        assertNotNull("Null startMinutePrev", r.startMinutePrev);
        assertEquals("Wrong startMinutePrev", new Integer(20), r.startMinutePrev);
        assertNotNull("Null stationId", r.stationId);
        assertEquals("Wrong stationId", new String("STATIONID"), r.stationId);
        assertNotNull("Null stationType", r.stationType);
        assertEquals("Wrong stationType", Wxagw.StationType.BUOY, r.stationType);
        assertNotNull("Null swellDirection1", r.swellDirection1);
        assertEquals("Wrong swellDirection1", new Integer(21), r.swellDirection1);
        assertNotNull("Null swellDirection2", r.swellDirection2);
        assertEquals("Wrong swellDirection2", new Integer(22), r.swellDirection2);
        assertNotNull("Null swellHeight1", r.swellHeight1);
        assertEquals("Wrong swellHeight1", new Integer(23), r.swellHeight1);
        assertNotNull("Null swellHeight2", r.swellHeight2);
        assertEquals("Wrong swellHeight2", new Integer(24), r.swellHeight2);
        assertNotNull("Null swellPeriod1", r.swellPeriod1);
        assertEquals("Wrong swellPeriod1", new Integer(25), r.swellPeriod1);
        assertNotNull("Null swellPeriod2", r.swellPeriod2);
        assertEquals("Wrong swellPeriod2", new Integer(26), r.swellPeriod2);
        assertNotNull("Null temperature", r.temperature);
        assertEquals("Wrong temperature", new Double(18.0), r.temperature);
        assertNotNull("Null tidalElevation", r.tidalElevation);
        assertEquals("Wrong tidalElevation", new Integer(27), r.tidalElevation);
        assertNotNull("Null variableWindDirection1", r.variableWindDirection1);
        assertEquals("Wrong variableWindDirection1", new Integer(28), r.variableWindDirection1);
        assertNotNull("Null variableWindDirection2", r.variableWindDirection2);
        assertEquals("Wrong variableWindDirection2", new Integer(29), r.variableWindDirection2);
        assertNotNull("Null verticalVisibility", r.verticalVisibility);
        assertEquals("Wrong verticalVisibility", new Double(19.0), r.verticalVisibility);
        assertNotNull("Null waterTemp", r.waterTemp);
        assertEquals("Wrong waterTemp", new Double(20.0), r.waterTemp);
        assertNotNull("Null waveHeight", r.waveHeight);
        assertEquals("Wrong waveHeight", new Double(21.0), r.waveHeight);
        assertNotNull("Null wavePeriod", r.wavePeriod);
        assertEquals("Wrong wavePeriod", new Integer(30), r.wavePeriod);
        assertNotNull("Null windDirection", r.windDirection);
        assertEquals("Wrong windDirection", new Integer(31), r.windDirection);
        assertNotNull("Null windGustSpeed", r.windGustSpeed);
        assertEquals("Wrong windGustSpeed", new Double(32.0), r.windGustSpeed);
        assertNotNull("Null windObs[]", r.windObs);
        assertEquals("Wrong array size", 1, r.windObs.length);
        assertNotNull("Null element in array", r.windObs[0]);
        Wxagw.WindObs wo = r.windObs[0];
        assertNotNull("Null direction", wo.direction);
        assertEquals("Wrong direction", new Integer(33), wo.direction);
        assertNotNull("Null speed", wo.speed);
        assertEquals("Wrong speed", new Double(34.0), wo.speed);
        assertNotNull("Null timeInc", wo.timeInc);
        assertEquals("Wrong timeInc", new Integer(35), wo.timeInc);
        assertNotNull("Null windSpeed", r.windSpeed);
        assertEquals("Wrong windSpeed", new Double(36.0), r.windSpeed);
        assertNotNull("Null windSpeed10", r.windSpeed10);
        assertEquals("Wrong windSpeed10", new Double(37.0), r.windSpeed10);
        assertNotNull("Null windSpeed20", r.windSpeed20);
        assertEquals("Wrong windSpeed20", new Double(38.0), r.windSpeed20);
        assertNotNull("Null windWaveHeight", r.windWaveHeight);
        assertEquals("Wrong windWaveHeight", new Double(39.0), r.windWaveHeight);
        assertNotNull("Null windWavePeriod", r.windWavePeriod);
        assertEquals("Wrong windWavePeriod", new Integer(40), r.windWavePeriod);
        assertNotNull("Null year", r.year);
        assertEquals("Wrong year", new Integer(2017), r.year);
    }

    private Wxagw.MBR getValidMBR() {
        Wxagw.MBR mbr = new Wxagw.MBR();
        mbr.ll = new Wxagw.Point();
        mbr.ll.lat = 20.0;
        mbr.ll.lon = -130.0;
        mbr.ur = new Wxagw.Point();
        mbr.ur.lat = 50.0;
        mbr.ur.lon = -60.0;
        return mbr;
    }

    private void startWxagw(Wxagw s) throws DlException {
        assertNotNull("Null wxagw", s);
        Wxagw.GwsStartParams in = new Wxagw.GwsStartParams();
        in.gwsType = Wxagw.GwsType.GWS_AUTOMOTIVE;
        Wxagw.SXMError err = s.start(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);
    }

    private int[] fillExtProdList(Wxagw.GwsProductId[] in) {
        int[] out = new int[in.length];
        
        for (int i = 0; i < in.length; i++) {

           out[i] = in[i].value();
       }
       return out;
    }

    /* Test normal request */
    public void testRequest() throws DlException, IOException {
        Wxagw.GwsProductId[] prod_valid = {
                Wxagw.GwsProductId.GWS_PROD_ID_NARM_CORE,
                Wxagw.GwsProductId.GWS_PROD_ID_NEXRAD,
                Wxagw.GwsProductId.GWS_PROD_ID_SFP_0H,
                Wxagw.GwsProductId.GWS_PROD_ID_TST,
                Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_COMP_0H,
                Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_0H
        };

        Wxagw.GwsProductId[] prod_invalid_size = {
                Wxagw.GwsProductId.GWS_PROD_ID_NARM_CORE,
                Wxagw.GwsProductId.GWS_PROD_ID_NEXRAD
        };

        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        startWxagw(s);

        Wxagw.GwsRequestParam in = new Wxagw.GwsRequestParam();

        /* Test request if missed all required field */
        in.mbr = null;
        in.name = null;
        in.prodList = null;
        in.extProdList = null;
        Wxagw.SXMError err = s.request(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test normal request with valid params */
        EventStream estream = getEventStream();
        SxmEvent e = estream.read(); // make sure it is connected and ready to receive events
        in.mbr = getValidMBR();
        in.name = "name";
        in.prodList = prod_valid;
        in.extProdList = fillExtProdList(prod_valid);
        err = s.request(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);
        while (e.getName().equals(Wxagw.EvtDsWxagwProduct.NAME) == false ||
               ((Wxagw.EvtDsWxagwProduct) e).getData().prod != Wxagw.GwsProductId.GWS_PROD_ID_NARM_CORE ||
               ((Wxagw.EvtDsWxagwProduct)e).getData().extProd.intValue() != Wxagw.GwsProductId.GWS_PROD_ID_NARM_CORE.value() ||
               ((Wxagw.EvtDsWxagwProduct)e).getData().enabled.booleanValue() != true) {
            e = estream.read();
        }
        estream.close();
        assertTrue(((Wxagw.EvtDsWxagwProduct) e).getData().enabled);

        /* Test normal request with invalid mbr */
        in.mbr = getValidMBR();
        in.mbr.ll.lon = 0.0;
        in.name = "name";
        in.prodList = prod_valid;
        in.extProdList = fillExtProdList(prod_valid);
        err = s.request(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test normal request with invalid name */
        in.mbr = getValidMBR();
        in.name = "invalid_name";
        in.prodList = prod_valid;
        in.extProdList = fillExtProdList(prod_valid);
        err = s.request(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test normal request with invalid prodList size */
        in.mbr = getValidMBR();
        in.name = "name";
        in.prodList = prod_invalid_size;
        in.extProdList = fillExtProdList(prod_valid);
        err = s.request(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test normal request with invalid extProdList size */
        in.mbr = getValidMBR();
        in.name = "name";
        in.prodList = prod_valid;
        in.extProdList = fillExtProdList(prod_invalid_size);
        err = s.request(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsRequestParam in = new Wxagw.GwsRequestParam();
        in.mbr = getValidMBR();

        try {
            Wxagw.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal modify */
    public void testModify() throws DlException {
        Wxagw.GwsProductId[] prod_valid = { Wxagw.GwsProductId.GWS_PROD_ID_NARM_CORE,
                Wxagw.GwsProductId.GWS_PROD_ID_NEXRAD, Wxagw.GwsProductId.GWS_PROD_ID_SFP_0H,
                Wxagw.GwsProductId.GWS_PROD_ID_TST, Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_COMP_0H,
                Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_0H };

        Wxagw.GwsProductId[] prod_invalid_size = { Wxagw.GwsProductId.GWS_PROD_ID_NARM_CORE,
                Wxagw.GwsProductId.GWS_PROD_ID_NEXRAD };

        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        startWxagw(s);

        Wxagw.GwsModifyParam in = new Wxagw.GwsModifyParam();

        /* Test modify if missed all required field */
        in.mbr = null;
        in.name = null;
        in.prodList = null;
        in.extProdList = null;
        Wxagw.SXMError err = s.modify(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test modify with valid params */
        in.mbr = getValidMBR();
        in.name = "name";
        in.prodList = prod_valid;
        in.extProdList = fillExtProdList(prod_valid);
        err = s.modify(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);

        /* Test modify with invalid mbr */
        in.mbr = getValidMBR();
        in.mbr.ll.lon = 0.0;
        in.name = "name";
        in.prodList = prod_valid;
        in.extProdList = fillExtProdList(prod_valid);
        err = s.modify(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test modify with invalid name */
        in.mbr = getValidMBR();
        in.name = "invalid_name";
        in.prodList = prod_valid;
        in.extProdList = fillExtProdList(prod_valid);
        err = s.modify(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test modify with invalid prodList size */
        in.mbr = getValidMBR();
        in.name = "name";
        in.prodList = prod_invalid_size;
        in.extProdList = fillExtProdList(prod_valid);
        err = s.modify(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test modify with invalid extProdList size */
        in.mbr = getValidMBR();
        in.name = "name";
        in.prodList = prod_valid;
        in.extProdList = fillExtProdList(prod_invalid_size);
        err = s.modify(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test modify with broken url. DlException expected */
    public void testModifyBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsModifyParam in = new Wxagw.GwsModifyParam();

        try {
            Wxagw.SXMError err = s.modify(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal remove */
    public void testRemove() throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        startWxagw(s);

        Wxagw.GwsRemoveParam in = new Wxagw.GwsRemoveParam();

        /* Test remove with null name */
        in.name = null;
        Wxagw.SXMError err = s.remove(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test remove with invalid name */
        in.name = "invalid_name";
        err = s.remove(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        /* Test remove with valid name */
        in.name = "name";
        err = s.remove(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemoveBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsRemoveParam in = new Wxagw.GwsRemoveParam();

        try {
            Wxagw.SXMError err = s.remove(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test get version */
    public void testVersion() throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        startWxagw(s);

        Wxagw.Version out = new Wxagw.Version();

        Wxagw.SXMError err = s.version(out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.Version out = new Wxagw.Version();

        try {
            Wxagw.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test config() */
    public void testConfig() throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        startWxagw(s);

        Wxagw.GwsConfig out = new Wxagw.GwsConfig();

        Wxagw.SXMError err = s.config(out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null gwsType", out.gwsType);
        assertEquals("Wrong gwsType", Wxagw.GwsType.GWS_AUTOMOTIVE, out.gwsType);

        assertNotNull("Null prodList[]", out.prodList);
        assertEquals("Wrong array size", 123, out.prodList.length);
        assertNotNull("Null element in array", out.prodList[0]);
        Wxagw.GwsProduct p = out.prodList[0];
        assertEquals("Wrong id", Wxagw.GwsProductId.GWS_PROD_ID_NARM_CORE, p.id);
        assertEquals("Wrong shortName", "nowrad", p.shortName);
        assertEquals("Wrong desc", "precipitation intensity data for NARM - core tiles", p.desc);
        assertEquals("Wrong raster", true, p.raster);
    }

    /* Test config with broken url. DlException expected */
    public void testConfigBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsConfig out = new Wxagw.GwsConfig();

        try {
            Wxagw.SXMError err = s.config(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test get debug level */
    public void testGetDebugLevel() throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        startWxagw(s);

        Wxagw.DebugLevel out = new Wxagw.DebugLevel();

        Wxagw.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.level);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.DebugLevel out = new Wxagw.DebugLevel();

        try {
            Wxagw.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        startWxagw(s);

        Wxagw.DebugLevel in = new Wxagw.DebugLevel();

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        Wxagw.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);

        /* Test normal set debug level with invalid parameters */
        in.level = 5;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.DebugLevel in = new Wxagw.DebugLevel();
        in.level = 1;
        try {
            Wxagw.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test get status */
    public void testStatus() throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        startWxagw(s);

        Wxagw.Status out = new Wxagw.Status();

        Wxagw.SXMError err = s.status(out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.Status out = new Wxagw.Status();

        try {
            Wxagw.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test getTiersStatus */
    public void testGetTiersStatus() throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);
        startWxagw(s);

        Wxagw.GwsTiers out = new Wxagw.GwsTiers();

        Wxagw.SXMError err = s.getTiersStatus(null);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, err);

        err = s.getTiersStatus(out);
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null tiers", out.tiers);
        assertEquals("Wrong array size", 1, out.tiers.length);
        assertNotNull("Null element in array", out.tiers[0]);
        assertNotNull("Null type", out.tiers[0].type);
        assertEquals("Wrong type value", Wxagw.GwsTierType.SXM_WXMA_AVIATION_TIER_B, out.tiers[0].type);
        assertNotNull("Null status", out.tiers[0].status);
        assertEquals("Wrong status value", Wxagw.GwsTierStatus.SXM_WXMA_TIER_ENABLED, out.tiers[0].status);
    }

    /* Test getTiersStatus with broken url. DlException expected */
    public void testGetTiersStatusBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsTiers out = new Wxagw.GwsTiers();

        try {
            Wxagw.SXMError err = s.getTiersStatus(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    public void checkMetadata(Wxagw.GwsTileMetadataExtractResult res, Wxagw.GwsProductId id) {
        assertNotNull("Null data[]", res.data);
        assertEquals("Wrong array size", 1, res.data.length);
        assertNotNull("Null element in array", res.data[0]);
        Wxagw.GwsTileMetadata m = res.data[0];

        assertEquals("Wrong url", "url", m.url);
        assertNotNull("Null header", m.header);
        Wxagw.GwsHeader h = m.header;
        assertEquals("Wrong id", id, h.id);
        assertNotNull("Null tile_index", h.tile_index);
        assertEquals("Wrong tile_index", new Integer(1), h.tile_index);
        assertNotNull("Null tile_count", h.tile_count);
        assertEquals("Wrong tile_count", new Integer(2), h.tile_count);
        assertNotNull("Null cropped", h.cropped);
        assertEquals("Wrong cropped", new Boolean(false), h.cropped);
        assertNotNull("Null type", h.type);
        assertEquals("Wrong type", Wxagw.ProductType.PRODUCT_TYPE_OTHER, h.type);
        assertNotNull("Null issue", h.issue);
        assertEquals("Wrong issue", new Integer(3), h.issue);
        assertNotNull("Null valid", h.valid);
        assertEquals("Wrong valid", new Integer(4), h.valid);

        assertNotNull("Null mbr", h.mbr);
        assertNotNull("Null ll", h.mbr.ll);
        assertNotNull("Null ur", h.mbr.ur);
        Wxagw.MBR mbr = h.mbr;
        assertNotNull("Null lon", mbr.ll.lon);
        assertEquals("Wrong ll.lon", new Double(1.0), mbr.ll.lon);
        assertNotNull("Null lon", mbr.ll.lon);
        assertEquals("Wrong ll.lat", new Double(2.0), mbr.ll.lat);
        assertNotNull("Null lon", mbr.ur.lon);
        assertEquals("Wrong ur.lon", new Double(3.0), mbr.ur.lon);
        assertNotNull("Null lat", mbr.ur.lat);
        assertEquals("Wrong ur.lat", new Double(4.0), mbr.ur.lat);

        assertNotNull("Null raster", m.raster);
        Wxagw.GwsRaster r = m.raster;
        assertNotNull("Null depth", r.depth);
        assertEquals("Wrong depth", new Integer(1), r.depth);
        assertNotNull("Null planes", r.planes);
        assertEquals("Wrong planes", new Integer(2), r.planes);
        assertNotNull("Null nrows", r.nrows);
        assertEquals("Wrong nrows", new Integer(3), r.nrows);
        assertNotNull("Null ncols", r.ncols);
        assertEquals("Wrong ncols", new Integer(4), r.ncols);
        assertNotNull("Null size", r.size);
        assertEquals("Wrong size", new Integer(5), r.size);
        assertNotNull("Null prec", r.prec);
        assertEquals("Wrong prec size", 1, r.prec.length);
        assertEquals("Wrong prec val", 1, r.prec[0]);
        assertNotNull("Null off", r.prec);
        assertEquals("Wrong off size", 1, r.off.length);
        assertEquals("Wrong off val", 1, r.off[0]);
    }

    public void checkDate(Wxagw.Time date, int year, int mon, int day, int hour, int min, int sec) {

        if (year >= 0) {
            assertNotNull("Null year", date.year);
            assertEquals("Wrong year", year, date.year);
        }

        if (mon >= 0) {
            assertNotNull("Null month", date.mon);
            assertEquals("Wrong month", mon, date.mon);
        }

        if (day >= 0) {
            assertNotNull("Null day", date.day);
            assertEquals("Wrong day", day, date.day);
        }

        if (hour >= 0) {
            assertNotNull("Null hour", date.hour);
            assertEquals("Wrong hour", hour, date.hour);
        }

        if (min >= 0) {
            assertNotNull("Null min", date.min);
            assertEquals("Wrong min", min, date.min);
        }

        if (sec >= 0) {
            assertNotNull("Null sec", date.sec);
            assertEquals("Wrong sec", sec, date.sec);
        }
    }

    public void checkLocation(Wxagw.Point point) {
        assertNotNull(point);
        assertNotNull("Null lat", point.lat);
        assertEquals("Wrong lat", 30.0, point.lat);
        assertNotNull("Null lon", point.lon);
        assertEquals("Wrong lon", -100.0, point.lon);
    }

    public void checkGrid(Wxagw.GwsGrid grid) {
        assertEquals("Wrong parameter", Wxagw.GwsGridType.GWS_GRID_TYPE_WIND_DIRECTION, grid.parameter);
        assertEquals("Wrong level_type", Wxagw.GwsGridPressureUnits.GWS_GRID_PRESSURE_IN_MILLIBARS, grid.level_type);
        assertEquals("Wrong level", 1, grid.level.intValue());
        assertNotNull(grid.model);
        checkDate(grid.model, 2017, 1, 2, 3, 4, -1);
        assertNotNull(grid.valid);
        checkDate(grid.valid, 2017, 1, 2, 3, 4, -1);
        assertNotNull(grid.nx);
        assertEquals("Wrong nx", 2, grid.nx.intValue());
        assertNotNull(grid.ny);
        assertEquals("Wrong ny", grid.ny.intValue(), 3);
        checkLocation(grid.start);
        checkLocation(grid.end);
        assertNotNull(grid.dlon);
        assertEquals("Wrong dlon" ,4.0, grid.dlon);
        assertNotNull(grid.dlat);
        assertEquals("Wrong dlat", 5.0, grid.dlat);
        checkArray(grid.grid, 3);
    }

    public void checkWeatherFlags(Wxagw.GwsWeatherFlags weather) {
        assertNotNull("Null obscurations", weather.obscurations);
        assertTrue("Wrong obscurations", weather.obscurations);

        assertNotNull("Null worst_weather", weather.worstWeather);
        assertEquals("Wrong worst_weather", Wxagw.GwsWorstWeather.GWS_WORST_WEATHER_SOLID_PRECIP, weather.worstWeather);

        assertNotNull("Null wind_speed", weather.windSpeed);
        assertEquals("Wrong wind_speed", 4, weather.windSpeed.intValue());

        assertNotNull("Null wind_dir", weather.windDir);
        assertEquals("Wrong wind_dir", 5, weather.windDir.intValue());
    }

    public void checkGraphicalReport(Wxagw.GwsGraphicalWeatherReport report) {
        assertNotNull("Null flight_rules", report.flightRules);
        assertEquals("Wrong flight_rules", Wxagw.GwsFlightRules.GWS_FLIGHT_RULES_VFR, report.flightRules);

        assertNotNull("Null weather", report.weather);
        checkWeatherFlags(report.weather);
    }

    public void checkMetar(Wxagw.GwsMetar metar) {
        assertNotNull("Null icao", metar.icao);
        assertEquals("Wrong icao", "icao", metar.icao);

        assertNotNull("Null issueTime", metar.issueTime);
        checkDate(metar.issueTime, 2017, 1, 2, 3, 4, -1);

        assertNotNull("Null graphicalReport", metar.graphicalReport);
        checkGraphicalReport(metar.graphicalReport);

        assertNotNull("Null metar", metar.metar);
        assertEquals("Wrong metar", "metar", metar.metar);
    }

    public void checkTafCondition(Wxagw.GwsTafCondition cond) {
        assertNotNull("Null start", cond.start);
        assertEquals("Wrong start", 1, cond.start.intValue());

        assertNotNull("Null end", cond.end);
        assertEquals("Wrong end", 2, cond.end.intValue());

        assertNotNull("Null graphicalReport", cond.graphicalReport);
        checkGraphicalReport(cond.graphicalReport);
    }

    public void checkTaf(Wxagw.GwsTaf taf) {
        assertNotNull("Null icao", taf.icao);
        assertEquals("Wrong icao", "icao", taf.icao);

        assertNotNull("Null issueTime", taf.issueTime);
        checkDate(taf.issueTime, 2017, 1, 2, 3, 4, -1);

        assertNotNull("Null prevailingConditions", taf.prevailingConditions);
        assertEquals("Wrong array size", 1, taf.prevailingConditions.length);
        checkTafCondition(taf.prevailingConditions[0]);

        assertNotNull("Null temporaryConditions", taf.temporaryConditions);
        assertEquals("Wrong array size", 1, taf.temporaryConditions.length);
        checkTafCondition(taf.temporaryConditions[0]);

        assertNotNull("Null probabilityConditions", taf.probabilityConditions);
        assertEquals("Wrong array size", 1, taf.probabilityConditions.length);
        checkTafCondition(taf.probabilityConditions[0]);

        assertNotNull("Null taf", taf.taf);
        assertEquals("Wrong taf text", "taf", taf.taf);
    }

    public void checkStationListData(Wxagw.GwsTileListOfStation data) {
        /* Check data object */
        assertNotNull("Null data[]", data.stations);
        assertEquals("Wrong array size", 1, data.stations.length);
        assertNotNull("Null element in array", data.stations[0]);
        Wxagw.GwsAviationStation obj = data.stations[0];
        assertNotNull("Null id object", obj.id);
        assertEquals("Wrong Subset ID", 1, obj.id.intValue());
        assertNotNull("Null version object", obj.version);
        assertEquals("Wrong Subset Version", 2, obj.version.intValue());
        assertNotNull("Null icao object", obj.icao);
        assertEquals("Wrong text", "icao", obj.icao);
        checkLocation(obj.point);
        assertEquals("Wrong declutter level",
            Wxagw.GwsAviationStationClass.GWS_AVIASTATION_CLASS_6_LEAST_IMPORTANT, obj.declutter);
        assertNotNull("Null name object", obj.name);
        assertEquals("Wrong text", "name", obj.name);
        assertNotNull("Null state object", obj.state);
        assertEquals("Wrong text", "state", obj.state);
    }

    /* Test normal nowradExtract */
    public void testNowradExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nowradExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_NARM_CORE);
    }

    /* Test nowradExtract with broken url. DlException expected */
    public void testNowradExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nowradExtract(in, out);
            }
        });
    }

    /* Test normal nowradExtractraster */
    public void testNowradExtractRaster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.nowradExtractraster(in, out);
            }
        });
    }

    /* Test nowradExtractraster with broken url. DlException expected */
    public void testNowradExtractRasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.nowradExtractraster(in, out);
            }
        });
    }

    /* Test normal fwlores0hExtract */
    public void testFwlores0hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_0H);
    }

    /* Test fwlores0hExtract with broken url. DlException expected */
    public void testFwlores0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores0hExtract(in, out);
            }
        });
    }

    /* Test normal fwlores0hExtractraster */
    public void testFwlores0hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwlores0hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwlores0hExtractraster */
    public void testFwlores0hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwlores0hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwlores3hExtract */
    public void testFwlores3hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores3hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_3H);
    }

    /* Test fwlores3hExtract with broken url. DlException expected */
    public void testFwlores3hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores3hExtract(in, out);
            }
        });
    }

    /* Test normal fwlores3hExtractraster */
    public void testFwlores3hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwlores3hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwlores3hExtractraster */
    public void testFwlores3hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwlores3hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwlores6hExtract */
    public void testFwlores6hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores6hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_6H);
    }

    /* Test fwlores6hExtract with broken url. DlException expected */
    public void testFwlores6hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores6hExtract(in, out);
            }
        });
    }

    /* Test normal fwlores6hExtractraster */
    public void testFwlores6hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwlores6hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwlores6hExtractraster */
    public void testFwlores6hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwlores6hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwlores9hExtract */
    public void testFwlores9hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores9hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_9H);
    }

    /* Test fwlores9hExtract with broken url. DlException expected */
    public void testFwlores9hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores9hExtract(in, out);
            }
        });
    }

    /* Test normal fwlores9hExtractraster */
    public void testFwlores9hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwlores9hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwlores9hExtractraster */
    public void testFwlores9hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwlores9hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwlores12hExtract */
    public void testFwlores12hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores12hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_12H);
    }

    /* Test fwlores12hExtract with broken url. DlException expected */
    public void testFwlores12hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores12hExtract(in, out);
            }
        });
    }

    /* Test normal fwlores12hExtractraster */
    public void testFwlores12hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwlores12hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwlores12hExtractraster */
    public void testFwlores12hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwlores12hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwlores18hExtract */
    public void testFwlores18hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores18hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_18H);
    }

    /* Test fwlores18hExtract with broken url. DlException expected */
    public void testFwlores18hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores18hExtract(in, out);
            }
        });
    }

    /* Test normal fwlores18hExtractraster */
    public void testFwlores18hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwlores18hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwlores18hExtractraster */
    public void testFwlores18hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwlores18hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwlores24hExtract */
    public void testFwlores24hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores24hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_24H);
    }

    /* Test fwlores24hExtract with broken url. DlException expected */
    public void testFwlores24hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores24hExtract(in, out);
            }
        });
    }

    /* Test normal fwlores24hExtractraster */
    public void testFwlores24hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwlores24hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwlores24hExtractraster */
    public void testFwlores24hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwlores24hExtractraster(in, out);
            }
        });
    }
    
    /* Test normal fwhires0hExtract */
    public void testFwhires0hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_HIRES_0H);
    }

    /* Test fwhires0hExtract with broken url. DlException expected */
    public void testFwhires0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires0hExtract(in, out);
            }
        });
    }

    /* Test normal fwhires0hExtractraster */
    public void testFwhires0hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwhires0hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwhires0hExtractraster */
    public void testFwhires0hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwhires0hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwhires3hExtract */
    public void testFwhires3hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires3hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_HIRES_3H);
    }

    /* Test fwhires3hExtract with broken url. DlException expected */
    public void testFwhires3hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires3hExtract(in, out);
            }
        });
    }

    /* Test normal fwhires3hExtractraster */
    public void testFwhires3hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwhires3hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwhires3hExtractraster */
    public void testFwhires3hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwhires3hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwhires6hExtract */
    public void testFwhires6hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires6hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_HIRES_6H);
    }

    /* Test fwhires6hExtract with broken url. DlException expected */
    public void testFwhires6hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires6hExtract(in, out);
            }
        });
    }

    /* Test normal fwhires6hExtractraster */
    public void testFwhires6hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwhires6hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwhires6hExtractraster */
    public void testFwhires6hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwhires6hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwhires9hExtract */
    public void testFwhires9hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires9hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_HIRES_9H);
    }

    /* Test fwhires9hExtract with broken url. DlException expected */
    public void testFwhires9hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires9hExtract(in, out);
            }
        });
    }

    /* Test normal fwhires9hExtractraster */
    public void testFwhires9hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwhires9hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwhires9hExtractraster */
    public void testFwhires9hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwhires9hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwhires12hExtract */
    public void testFwhires12hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires12hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_HIRES_12H);
    }

    /* Test fwhires12hExtract with broken url. DlException expected */
    public void testFwhires12hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires12hExtract(in, out);
            }
        });
    }

    /* Test normal fwhires12hExtractraster */
    public void testFwhires12hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwhires12hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwhires12hExtractraster */
    public void testFwhires12hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwhires12hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwhires18hExtract */
    public void testFwhires18hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires18hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_HIRES_18H);
    }

    /* Test fwhires18hExtract with broken url. DlException expected */
    public void testFwhires18hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires18hExtract(in, out);
            }
        });
    }

    /* Test normal fwhires18hExtractraster */
    public void testFwhires18hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwhires18hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwhires18hExtractraster */
    public void testFwhires18hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwhires18hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwhires24hExtract */
    public void testFwhires24hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires24hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_HIRES_24H);
    }

    /* Test fwhires24hExtract with broken url. DlException expected */
    public void testFwhires24hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwhires24hExtract(in, out);
            }
        });
    }

    /* Test normal fwhires24hExtractraster */
    public void testFwhires24hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwhires24hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwhires24hExtractraster */
    public void testFwhires24hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwhires24hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwlores36hExtract */
    public void testFwlores36hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores36hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_36H);
    }

    /* Test fwlores36hExtract with broken url. DlException expected */
    public void testFwlores36hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores36hExtract(in, out);
            }
        });
    }

    /* Test normal fwlores36hExtractraster */
    public void testFwlores36hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwlores36hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwlores36hExtractraster */
    public void testFwlores36hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwlores36hExtractraster(in, out);
            }
        });
    }

    /* Test normal fwlores48hExtract */
    public void testFwlores48hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores48hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_48H);
    }

    /* Test fwlores48hExtract with broken url. DlException expected */
    public void testFwlores48hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.fwlores48hExtract(in, out);
            }
        });
    }

    /* Test normal fwlores48hExtractraster */
    public void testFwlores48hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.fwlores48hExtractraster(in, out);
            }
        });
    }

    /* Test broken fwlores48hExtractraster */
    public void testFwlores48hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.fwlores48hExtractraster(in, out);
            }
        });
    }

    /* Test normal nexradExtract */
    public void testNexradExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nexradExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_NEXRAD);
    }

    /* Test nexradExtract with broken url. DlException expected */
    public void testNexradExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nexradExtract(in, out);
            }
        });
    }

    /* Test normal nexradExtractplain */
    public void testNexradExtractPlain() throws DlException {
        Wxagw.GwsTileListOfEchotop out = new Wxagw.GwsTileListOfEchotop();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.nexradExtractplain(in, (Wxagw.GwsTileListOfEchotop)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null echotops[]", out.echotops);
        assertEquals("Wrong array size", 1, out.echotops.length);
        assertNotNull("Null element in array", out.echotops[0]);
        Wxagw.GwsEchotop r = out.echotops[0];
        assertNotNull("Null echotop", r.echotop);
        assertEquals("Wrong echotop", new Integer(3), r.echotop);
        assertNotNull("Null hour", r.hour);
        assertEquals("Wrong hour", new Integer(1), r.hour);
        assertNotNull("Null heading", r.heading);
        assertEquals("Wrong heading", new Integer(4), r.heading);
        assertNotNull("Null id", r.id);
        assertEquals("Wrong id", new String("id"), r.id);
        assertNotNull("Null minute", r.minute);
        assertEquals("Wrong minute", new Integer(2), r.minute);
        assertNotNull("Null speed", r.speed);
        assertEquals("Wrong speed", new Integer(5), r.speed);
        assertNotNull("Null mesocyclonic", r.mesocyclonic);
        assertEquals("Wrong mesocyclonic", new Boolean(true), r.mesocyclonic);
        assertNotNull("Null hail_positive", r.hail_positive);
        assertEquals("Wrong hail_positive", new Boolean(false), r.hail_positive);
        assertNotNull("Null hail_probable", r.hail_probable);
        assertEquals("Wrong hail_probable", new Boolean(true), r.hail_probable);
        assertNotNull("Null tornadic", r.tornadic);
        assertEquals("Wrong tornadic", new Boolean(false), r.tornadic);
        assertNotNull("Null point", r.point);
        assertNotNull("Null lon", r.point.lon);
        assertEquals("Wrong lon", new Double(2.0), r.point.lon);
        assertNotNull("Null lat", r.point.lat);
        assertEquals("Wrong lat", new Double(1.0), r.point.lat);
    }

    /* Test nexradExtractplain with broken url. DlException expected */
    public void testNexradExtractPlainBroken() throws DlException {
        Wxagw.GwsTileListOfEchotop out = new Wxagw.GwsTileListOfEchotop();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.nexradExtractplain(in, (Wxagw.GwsTileListOfEchotop)out);
            }
        }, out);
    }

    /* Test normal esaExtract */
    public void testEsaExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.esaExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_ESA);
    }

    /* Test esaExtract with broken url. DlException expected */
    public void testEsaExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.esaExtract(in, out);
            }
        });
    }

    /* Test normal esaExtractplain */
    public void testEsaExtractPlain() throws DlException {
        Wxagw.GwsTileListOfStorm out = new Wxagw.GwsTileListOfStorm();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.esaExtractplain(in, (Wxagw.GwsTileListOfStorm)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null storms[]", out.storms);
        assertEquals("Wrong array size", 1, out.storms.length);
        assertNotNull("Null element in array", out.storms[0]);
        Wxagw.GwsStorm r = out.storms[0];
        assertNotNull("Null hour", r.hour);
        assertEquals("Wrong hour", new Integer(1), r.hour);
        assertNotNull("Null min", r.min);
        assertEquals("Wrong min", new Integer(2), r.min);

        assertNotNull("Null point", r.point);
        assertNotNull("Null lon", r.point.lon);
        assertEquals("Wrong lon", new Double(2.0), r.point.lon);
        assertNotNull("Null lat", r.point.lat);
        assertEquals("Wrong lat", new Double(1.0), r.point.lat);

        assertNotNull("Null echotop", r.echotop);
        assertEquals("Wrong echotop", new Integer(3), r.echotop);
        assertNotNull("Null heading", r.heading);
        assertEquals("Wrong heading", new Integer(4), r.heading);
        assertNotNull("Null speed", r.speed);
        assertEquals("Wrong speed", new Integer(5), r.speed);

        assertNotNull("Null isHailProbable", r.isHailProbable);
        assertEquals("Wrong isHailProbable", new Boolean(true), r.isHailProbable);
        assertNotNull("Null isHailPositive", r.isHailPositive);
        assertEquals("Wrong isHailPositive", new Boolean(false), r.isHailPositive);
        assertNotNull("Null isMesocyclonic", r.isMesocyclonic);
        assertEquals("Wrong isMesocyclonic", new Boolean(true), r.isMesocyclonic);
        assertNotNull("Null isTornadicVortexSignature", r.isTornadicVortexSignature);
        assertEquals("Wrong isTornadicVortexSignature", new Boolean(false), r.isTornadicVortexSignature);
        assertNotNull("Null isTornadicDebrisSignature", r.isTornadicDebrisSignature);
        assertEquals("Wrong isTornadicDebrisSignature", new Boolean(true), r.isTornadicDebrisSignature);

        assertNotNull("Null icao", r.icao);
        assertEquals("Wrong icao", new String("icao"), r.icao);
        assertNotNull("Null id", r.id);
        assertEquals("Wrong id", new String("id"), r.id);

        assertNotNull("Null startHour", r.startHour);
        assertEquals("Wrong startHour", new Integer(6), r.startHour);
        assertNotNull("Null startMin", r.startMin);
        assertEquals("Wrong startMin", new Integer(7), r.startMin);
        assertNotNull("Null vil", r.vil);
        assertEquals("Wrong vil", new Integer(8), r.vil);
        assertNotNull("Null vilDensity", r.vilDensity);
        assertEquals("Wrong vilDensity", new Integer(9), r.vilDensity);
        assertNotNull("Null maxDbz", r.maxDbz);
        assertEquals("Wrong maxDbz", new Integer(10), r.maxDbz);
        assertNotNull("Null maxHailSize", r.maxHailSize);
        assertEquals("Wrong maxHailSize", new Integer(11), r.maxHailSize);
        assertNotNull("Null g2gShear", r.g2gShear);
        assertEquals("Wrong g2gShear", new Integer(12), r.g2gShear);
    }

    /* Test esaExtractplain with broken url. DlException expected */
    public void testEsaExtractPlainBroken() throws DlException {
        Wxagw.GwsTileListOfStorm out = new Wxagw.GwsTileListOfStorm();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.esaExtractplain(in, (Wxagw.GwsTileListOfStorm)out);
            }
        }, out);
    }

    /* Test normal lightningExtractplain */
    public void testLightningExtractplain() throws DlException {
        Wxagw.GwsTileListOfPoint out = new Wxagw.GwsTileListOfPoint();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.lightningExtractplain(in, (Wxagw.GwsTileListOfPoint)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null points[]", out.points);
        assertEquals("Wrong array size", 1, out.points.length);
        assertNotNull("Null element in array", out.points[0]);
        Wxagw.Point p = out.points[0];
        assertNotNull("Null lon", p.lon);
        assertEquals("Wrong lon", new Double(2.0), p.lon);
        assertNotNull("Null lat", p.lat);
        assertEquals("Wrong lat", new Double(1.0), p.lat);
    }

    /* Test lightningExtractplain with broken url. DlException expected */
    public void testLightningExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfPoint out = new Wxagw.GwsTileListOfPoint();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.lightningExtractplain(in, (Wxagw.GwsTileListOfPoint)out);
            }
        }, out);
    }

    /* Test normal marineobsExtractplain */
    public void testMarineobsExtractplain() throws DlException {
        Wxagw.GwsTileListOfBufr out = new Wxagw.GwsTileListOfBufr();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.marineobsExtractplain(in, (Wxagw.GwsTileListOfBufr)out);
            }
        }, out);

        /* Check output object */
        checkBufr(out);
    }

    /* Test marineobsExtractplain with broken url. DlException expected */
    public void testMarineobsExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfBufr out = new Wxagw.GwsTileListOfBufr();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.marineobsExtractplain(in, (Wxagw.GwsTileListOfBufr)out);
            }
        }, out);
    }

    /* Test normal twsExtract */
    public void testTwsExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.twsExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_TWS);
    }

    /* Test twsExtract with broken url. DlException expected */
    public void testTwsExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.twsExtract(in, out);
            }
        });
    }

    /* Test normal twsExtractplain */
    public void testTwsExtractplain() throws DlException {
        Wxagw.GwsTileListOfMessage out = new Wxagw.GwsTileListOfMessage();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.twsExtractplain(in, (Wxagw.GwsTileListOfMessage)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null data[]", out.messages);
        assertEquals("Wrong array size", 1, out.messages.length);
        assertNotNull("Null element in array", out.messages[0]);
        assertEquals("Wrong message text", "Tropical Weather Statements", out.messages[0]);
    }

    /* Test twsExtractplain with broken url. DlException expected */
    public void testTwsExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfMessage out = new Wxagw.GwsTileListOfMessage();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.twsExtractplain(in, (Wxagw.GwsTileListOfMessage)out);
            }
        }, out);
    }

    /* Test normal canadamarineExtract */
    public void testCanadamarineExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.canadamarineExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_CANADA_MARINE);
    }

    /* Test canadamarineExtract with broken url. DlException expected */
    public void testCanadamarineExtractBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        in.name = "name";
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();

        try {
            Wxagw.SXMError err = s.canadamarineExtract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal canadamarineExtractplain */
    public void testCanadamarineExtractplain() throws DlException {
        Wxagw.GwsTileListOfCanMessage out = new Wxagw.GwsTileListOfCanMessage();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.canadamarineExtractplain(in, (Wxagw.GwsTileListOfCanMessage)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null data[]", out.messages);
        assertEquals("Wrong array size", 1, out.messages.length);
        assertNotNull("Null element in array", out.messages[0]);

        Wxagw.GwsCanMessage msg = out.messages[0];

        assertNotNull("Null start object", msg.start);
        checkDate(msg.start, 2017, 1, 2, 3, 4, -1);

        assertNotNull("Null end object", msg.end);
        checkDate(msg.end, 2017, 1, 2, 3, 4, -1);

        assertNotNull("Null data[]", msg.zones);
        assertEquals("Wrong array size", 1, msg.zones.length);
        assertNotNull("Null element in array", msg.zones[0]);
        assertEquals("Wrong zone ID", "430", msg.zones[0]);

        assertNotNull("Null type field", msg.type);
        assertEquals("Wrong message type", Wxagw.CanMsgBulletinType.TYPE_A, msg.type);

        assertNotNull("Null text field", msg.text);
        assertEquals("Wrong message text", "Canadian Marine Text", msg.text);
    }

    /* Test canadamarineExtractplain with broken url. DlException expected */
    public void testCanadamarineExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfCanMessage out = new Wxagw.GwsTileListOfCanMessage();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.canadamarineExtractplain(in, (Wxagw.GwsTileListOfCanMessage)out);
            }
        }, out);
    }

    /* Test normal narmrestExtract */
    public void testNarmrestExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.narmrestExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_NARM_REST);
    }

    /* Test narmrestExtract with broken url. DlException expected */
    public void testNarmrestExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.narmrestExtract(in, out);
            }
        });
    }

    /* Test normal narmrestExtractraster */
    public void testNarmrestExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.narmrestExtractraster(in, out);
            }
        });
    }

    /* Test narmrestExtractraster with broken url. DlException expected */
    public void testNarmrestExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.narmrestExtractraster(in, out);
            }
        });

    }

    public void checkAirmetSigmetWBoxData(Wxagw.GwsTileListOfAirmet data) throws DlException {
        /* Check data object */
        assertNotNull("Null data[]", data.lines);
        assertNotNull("Null data[]", data.polygons);
        assertNotNull("Null data[]", data.points);

        Wxagw.GwsWarningBulletinsArray[] arr = new Wxagw.GwsWarningBulletinsArray[] { data.lines, data.polygons,
                data.points };

        for (Wxagw.GwsWarningBulletinsArray f : arr) {

            assertNotNull("Null data[]", f.watchboxes);
            assertEquals("Wrong array size", 1, f.watchboxes.length);
            assertNotNull("Null element in array", f.watchboxes[0]);
            Wxagw.GwsWatchbox w = f.watchboxes[0];
            assertNotNull("Null sub_type", w.sub_type);
            assertEquals("Wrong sub_type", Wxagw.WatchboxSubType.TORNADO, w.sub_type);
            assertNotNull("Null warrning bulletin object", w.wb);
            Wxagw.GwsWarningBulletins wbw = w.wb;
            assertNotNull("Null issue object", wbw.issue);
            checkDate(wbw.issue, 2017, 1, 2, 3, 4, -1);
            assertNotNull("Null start object", wbw.start);
            checkDate(wbw.start, 2017, 1, 2, 3, 4, -1);
            assertNotNull("Null end object", wbw.end);
            checkDate(wbw.end, 2017, 1, 2, 3, 4, -1);
            assertNotNull("Null id field", wbw.id);
            assertEquals("Wrong id", "123456789", wbw.id);
            assertNotNull("Null data[]", wbw.points);
            assertEquals("Wrong array size", 1, wbw.points.length);
            assertNotNull("Null element in array", wbw.points[0]);
            Wxagw.Point pw = wbw.points[0];
            assertNotNull("Null lat", pw.lat);
            assertEquals("Wrong point lat", new Double(1.0), pw.lat);
            assertNotNull("Null lon", pw.lon);
            assertEquals("Wrong point lon", new Double(2.0), pw.lon);
            assertNotNull("Null text field", wbw.text);
            assertEquals("Wrong text", "Marine WatchBox", wbw.text);

            assertNotNull("Null data[]", f.airmets);
            assertEquals("Wrong array size", 1, f.airmets.length);
            assertNotNull("Null element in array", f.airmets[0]);
            Wxagw.GwsAirmet a = f.airmets[0];
            assertNotNull("Null sub_type", a.sub_type);
            assertEquals("Wrong sub_type", Wxagw.AirmetSubType.ICING, a.sub_type);
            assertNotNull("Null warrning bulletin object", a.wb);
            Wxagw.GwsWarningBulletins wba = a.wb;
            assertNotNull("Null issue object", wba.issue);
            checkDate(wba.issue, 2017, 1, 2, 3, 4, -1);
            assertNotNull("Null start object", wba.start);
            checkDate(wba.start, 2017, 1, 2, 3, 4, -1);
            assertNotNull("Null end object", wba.end);
            checkDate(wba.end, 2017, 1, 2, 3, 4, -1);
            assertNotNull("Null id field", wba.id);
            assertEquals("Wrong id", "123456789", wba.id);
            assertNotNull("Null data[]", wba.points);
            assertEquals("Wrong array size", 1, wba.points.length);
            assertNotNull("Null element in array", wba.points[0]);
            Wxagw.Point pa = wba.points[0];
            assertNotNull("Null lat", pa.lat);
            assertEquals("Wrong point lat", new Double(1.0), pa.lat);
            assertNotNull("Null lon", pa.lon);
            assertEquals("Wrong point lon", new Double(2.0), pa.lon);
            assertNotNull("Null text field", wba.text);
            assertEquals("Wrong text", "Airmet", wba.text);

            assertNotNull("Null data[]", f.sigmets);
            assertEquals("Wrong array size", 1, f.sigmets.length);
            assertNotNull("Null element in array", f.sigmets[0]);
            Wxagw.GwsSigmet si = f.sigmets[0];
            assertNotNull("Null sub_type", si.sub_type);
            assertEquals("Wrong sub_type", Wxagw.SigmetSubType.SURFACE_TURBULENCE, si.sub_type);
            assertNotNull("Null warrning bulletin object", si.wb);
            Wxagw.GwsWarningBulletins wbs = si.wb;
            assertNotNull("Null issue object", wbs.issue);
            checkDate(wbs.issue, 2017, 1, 2, 3, 4, -1);
            assertNotNull("Null start object", wbs.start);
            checkDate(wbs.start, 2017, 1, 2, 3, 4, -1);
            assertNotNull("Null end object", wbs.end);
            checkDate(wbs.end, 2017, 1, 2, 3, 4, -1);
            assertNotNull("Null id field", wbs.id);
            assertEquals("Wrong id", "123456789", wbs.id);
            assertNotNull("Null data[]", wbs.points);
            assertEquals("Wrong array size", 1, wbs.points.length);
            assertNotNull("Null element in array", wbs.points[0]);
            Wxagw.Point ps = wbs.points[0];
            assertNotNull("Null lat", ps.lat);
            assertEquals("Wrong point lat", new Double(1.0), ps.lat);
            assertNotNull("Null lon", ps.lon);
            assertEquals("Wrong point lon", new Double(2.0), ps.lon);
            assertNotNull("Null text field", wbs.text);
            assertEquals("Wrong text", "Sigmet", wbs.text);
        }
    }

    /* Test normal marinewatchboxExtract */
    public void testMarinewatchboxExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.marinewatchboxExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_MARINE_WATCHBOX);
    }

    /* Test marinewatchboxExtract with broken url. DlException expected */
    public void testMarinewatchboxExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.marinewatchboxExtract(in, out);
            }
        });
    }

    /* Test normal marinewatchboxExtractplain */
    public void testMarinewatchboxExtractplain() throws DlException {
        Wxagw.GwsTileListOfAirmet out = new Wxagw.GwsTileListOfAirmet();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.marinewatchboxExtractplain(in, (Wxagw.GwsTileListOfAirmet)out);
            }
        }, out);

        /* Check output object */
        checkAirmetSigmetWBoxData(out);
    }

    /* Test marinewatchboxExtractplain with broken url. DlException expected */
    public void testMarinewatchboxExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfAirmet out = new Wxagw.GwsTileListOfAirmet();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.marinewatchboxExtractplain(in, (Wxagw.GwsTileListOfAirmet)out);
            }
        }, out);
    }

    /* Test normal airmetExtract */
    public void testAirmetExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.airmetExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_AIRMET);
    }

    /* Test airmetExtract with broken url. DlException expected */
    public void testAirmetExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.airmetExtract(in, out);
            }
        });
    }

    /* Test normal airmetExtractplain */
    public void testAirmetExtractplain() throws DlException {
        Wxagw.GwsTileListOfAirmet out = new Wxagw.GwsTileListOfAirmet();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.airmetExtractplain(in, (Wxagw.GwsTileListOfAirmet)out);
            }
        }, out);

        /* Check output object */
        checkAirmetSigmetWBoxData(out);
    }

    /* Test airmetExtractplain with broken url. DlException expected */
    public void testAirmetExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfAirmet out = new Wxagw.GwsTileListOfAirmet();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.airmetExtractplain(in, (Wxagw.GwsTileListOfAirmet)out);
            }
        }, out);
    }

    /* Test normal airmetcanadaExtract */
    public void testAirmetCanadaExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.airmetcanadaExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_AIRMET_CANADA);
    }

    /* Test airmetcanadaExtract with broken url. DlException expected */
    public void testAirmetCanadaExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.airmetcanadaExtract(in, out);
            }
        });
    }

    /* Test normal airmetcanadaExtractplain */
    public void testAirmetCanadaExtractplain() throws DlException {
        Wxagw.GwsTileListOfAirmet out = new Wxagw.GwsTileListOfAirmet();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.airmetcanadaExtractplain(in, (Wxagw.GwsTileListOfAirmet)out);
            }
        }, out);

        /* Check output object */
        checkAirmetSigmetWBoxData(out);
    }

    /* Test airmetcanadaExtractplain with broken url. DlException expected */
    public void testAirmetCanadaExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfAirmet out = new Wxagw.GwsTileListOfAirmet();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.airmetcanadaExtractplain(in, (Wxagw.GwsTileListOfAirmet)out);
            }
        }, out);
    }

    /* Test normal airmetmexicoExtract */
    public void testAirmetMexicoExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.airmetmexicoExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_AIRMET_MEXICO);
    }

    /* Test airmetmexicoExtract with broken url. DlException expected */
    public void testAirmetMexicoExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.airmetmexicoExtract(in, out);
            }
        });
    }

    /* Test normal airmetmexicoExtractplain */
    public void testAirmetMexicoExtractplain() throws DlException {
        Wxagw.GwsTileListOfAirmet out = new Wxagw.GwsTileListOfAirmet();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.airmetmexicoExtractplain(in, (Wxagw.GwsTileListOfAirmet)out);
            }
        }, out);

        /* Check output object */
        checkAirmetSigmetWBoxData(out);
    }

    /* Test airmetmexicoExtractplain with broken url. DlException expected */
    public void testAirmetMexicoExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfAirmet out = new Wxagw.GwsTileListOfAirmet();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.airmetmexicoExtractplain(in, (Wxagw.GwsTileListOfAirmet)out);
            }
        }, out);
    }

    public void checkCwaData(Wxagw.GwsTileListOfAdvisories data) throws DlException {
        /* Check data object */
        assertNotNull("Null data[]", data.polygons);
        assertEquals("Wrong array size", 1, data.polygons.length);
        assertNotNull("Null element in array", data.polygons[0]);
        Wxagw.GwsWarningBulletins wb = data.polygons[0];
        assertNotNull("Null start object", wb.start);
        checkDate(wb.start, 2017, 1, 2, 3, 4, -1);
        assertNotNull("Null end object", wb.end);
        checkDate(wb.end, 2017, 1, 2, 3, 4, -1);
        assertNotNull("Null data[]", wb.points);
        assertEquals("Wrong array size", 1, wb.points.length);
        assertNotNull("Null element in array", wb.points[0]);
        Wxagw.Point pw = wb.points[0];
        assertNotNull("Null lat", pw.lat);
        assertEquals("Wrong point lat", new Double(1.0), pw.lat);
        assertNotNull("Null lon", pw.lon);
        assertEquals("Wrong point lon", new Double(2.0), pw.lon);
        assertNotNull("Null text field", wb.text);
        assertEquals("Wrong text", "CWA", wb.text);
    }

    /* Test normal cwaconusExtract */
    public void testCwaConusExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.cwaconusExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_CWA_CONUS);
    }

    /* Test cwaconusExtract with broken url. DlException expected */
    public void testCwaConusExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.cwaconusExtract(in, out);
            }
        });
    }

    /* Test normal cwaconusExtractplain */
    public void testCwaConusExtractplain() throws DlException {
        Wxagw.GwsTileListOfAdvisories out = new Wxagw.GwsTileListOfAdvisories();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.cwaconusExtractplain(in, (Wxagw.GwsTileListOfAdvisories)out);
            }
        }, out);

        /* Check output object */
        checkCwaData(out);
    }

    /* Test cwaconusExtractplain with broken url. DlException expected */
    public void testCwaConusExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfAdvisories out = new Wxagw.GwsTileListOfAdvisories();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.cwaconusExtractplain(in, (Wxagw.GwsTileListOfAdvisories)out);
            }
        }, out);
    }

    public void checkPirepAirepData(Wxagw.GwsPirepReportType type, Wxagw.GwsPirepReport data) throws DlException {
        /* Check data object */
        /*Header Portion:*/
        assertNotNull("Null header", data.header);
        assertNotNull("Null header.type", data.header.type);
        assertEquals("Wrong header.type", type, data.header.type);
        assertNotNull("Null header.navFix", data.header.navFix);
        assertEquals("Wrong header.navFix", "navFix", data.header.navFix);
        assertNotNull("Null header.range", data.header.range);
        assertEquals("Wrong header.range", new Integer(1), data.header.range);
        assertNotNull("Null header.direction", data.header.direction);
        assertEquals("Wrong header.direction", new Integer(2), data.header.direction);
        assertNotNull("Null header.location", data.header.location);
        assertNotNull("Null header.location.lat", data.header.location.lat);
        assertEquals("Wrong header.location.lat", new Double(3.0), data.header.location.lat);
        assertNotNull("Null header.location.lon", data.header.location.lon);
        assertEquals("Wrong header.location.lon", new Double(4.0), data.header.location.lon);
        assertNotNull("Null header.date", data.header.date);
        checkDate(data.header.date, 2017, 1, 2, 3, 4, -1);

        /*Weather Record Portion:*/
        assertNotNull("Null weather", data.weather);
        assertNotNull("Null weather.altitude", data.weather.altitude);
        assertEquals("Wrong weather.altitude", new Integer(5), data.weather.altitude);
        assertNotNull("Null weather.mode", data.weather.mode);
        assertEquals("Wrong weather.mode", Wxagw.GwsPirepFlightMode.PIREP_FLIGHT_MODE_ENROUTE, data.weather.mode);
        assertNotNull("Null weather.airTemp", data.weather.airTemp);
        assertEquals("Wrong weather.airTemp", new Integer(6), data.weather.airTemp);
        assertNotNull("Null weather.windSpeed", data.weather.windSpeed);
        assertEquals("Wrong weather.windSpeed", new Integer(7), data.weather.windSpeed);
        assertNotNull("Null weather.windDir", data.weather.windDir);
        assertEquals("Wrong weather.windDir", new Integer(8), data.weather.windDir);
        assertNotNull("Null weather.visibility", data.weather.visibility);
        assertEquals("Wrong weather.visibility", new Integer(9), data.weather.visibility);

        /*Icing Record Portion*/
        assertNotNull("Null icing[]", data.icing);
        assertEquals("Wrong array size", 1, data.icing.length);
        assertNotNull("Null element in array", data.icing[0]);
        Wxagw.GwsPirepIcingTurbulenceRecord ic = data.icing[0];
        assertNotNull("Null icing[0].urgent", ic.urgent);
        assertEquals("Wrong icing[0].urgent", new Boolean(true), ic.urgent);
        assertNotNull("Null icing[0].location", ic.location);
        assertNotNull("Null icing[0].location.lat", ic.location.lat);
        assertEquals("Wrong icing[0].location.lat", new Double(10.0), ic.location.lat);
        assertNotNull("Null icing[0].location.lon", ic.location.lon);
        assertEquals("Wrong icing[0].location.lon", new Double(11.0), ic.location.lon);
        assertNotNull("Null icing[0].upper", ic.upper);
        assertEquals("Wrong icing[0].upper", new Integer(12), ic.upper);
        assertNotNull("Null icing[0].lower", ic.lower);
        assertEquals("Wrong icing[0].lower", new Integer(13), ic.lower);
        assertNotNull("Null icing[0].intensity", ic.intensity);
        assertEquals("Wrong icing[0].intensity", Wxagw.GwsPirepITIntensity.PIREP_IT_INTENSITY_LIGHT, ic.intensity);
        assertNotNull("Null icing[0].type", ic.type);
        assertEquals("Wrong icing[0].type", Wxagw.GwsPirepITType.PIREP_ICING_TYPE_MIXED, ic.type);
        assertNotNull("Null icing[0].frequency", ic.frequency);
        assertEquals("Wrong icing[0].frequency", Wxagw.GwsPirepITFrequency.PIREP_IT_FREQ_OCCASIONAL, ic.frequency);

        /*Turbulence Record Portion*/
        assertNotNull("Null turbulence[]", data.turbulence);
        assertEquals("Wrong array size", 1, data.turbulence.length);
        assertNotNull("Null element in array", data.turbulence[0]);
        Wxagw.GwsPirepIcingTurbulenceRecord turb = data.turbulence[0];
        assertNotNull("Null turbulence[0].urgent", turb.urgent);
        assertEquals("Wrong turbulence[0].urgent", new Boolean(true), turb.urgent);
        assertNotNull("Null turbulence[0].location", turb.location);
        assertNotNull("Null turbulence[0].location.lat", turb.location.lat);
        assertEquals("Wrong turbulence[0].location.lat", new Double(10.0), turb.location.lat);
        assertNotNull("Null turbulence[0].location.lon", turb.location.lon);
        assertEquals("Wrong turbulence[0].location.lon", new Double(11.0), turb.location.lon);
        assertNotNull("Null turbulence[0].upper", turb.upper);
        assertEquals("Wrong turbulence[0].upper", new Integer(12), turb.upper);
        assertNotNull("Null turbulence[0].lower", turb.lower);
        assertEquals("Wrong turbulence[0].lower", new Integer(13), turb.lower);
        assertNotNull("Null turbulence[0].intensity", turb.intensity);
        assertEquals("Wrong turbulence[0].intensity", Wxagw.GwsPirepITIntensity.PIREP_IT_INTENSITY_EXTREME, turb.intensity);
        assertNotNull("Null turbulence[0].type", turb.type);
        assertEquals("Wrong turbulence[0].type", Wxagw.GwsPirepITType.PIREP_TURBULENCE_TYPE_TURBULENCE, turb.type);
        assertNotNull("Null turbulence[0].frequency", turb.frequency);
        assertEquals("Wrong turbulence[0].frequency", Wxagw.GwsPirepITFrequency.PIREP_IT_FREQ_OCCASIONAL, turb.frequency);

        /*Other Phenomena Record Portion*/
        assertNotNull("Null other[]", data.other);
        assertEquals("Wrong array size", 1, data.other.length);
        assertNotNull("Null element in array", data.other[0]);
        Wxagw.GwsPirepOtherPhenomenaRecord oth = data.other[0];
        assertNotNull("Null other[0].type", oth.type);
        assertEquals("Wrong other[0].type", Wxagw.GwsPirepUrgentPhenomenaType.PIREP_UPHEN_TYPE_LL_WS_REPORT, oth.type);
        assertNotNull("Null other[0].start", oth.start);
        assertEquals("Wrong other[0].start", new Integer(5), oth.start);
        assertNotNull("Null other[0].length", oth.length);
        assertEquals("Wrong other[0].length", new Integer(5), oth.length);

        /*Sky Condition Record Portion*/
        assertNotNull("Null skyCond[]", data.skyCond);
        assertEquals("Wrong array size", 1, data.skyCond.length);
        assertNotNull("Null element in array", data.skyCond[0]);
        Wxagw.GwsPirepSkyConditionRecord sky = data.skyCond[0];
        assertNotNull("Null skyCond[0].cloudCover", sky.cloudCover);
        assertEquals("Wrong skyCond[0].cloudCover", Wxagw.GwsPirepSCCloudCoverType.PIREP_CLCOVER_TYPE_SCATTERED, sky.cloudCover);
        assertNotNull("Null skyCond[0].cloudBase", sky.cloudBase);
        assertEquals("Wrong skyCond[0].cloudBase", new Integer(14), sky.cloudBase);
        assertNotNull("Null skyCond[0].cloudHeight", sky.cloudHeight);
        assertEquals("Wrong skyCond[0].cloudHeight", new Integer(15), sky.cloudHeight);
        assertNotNull("Null skyCond[0].comment", sky.comment);
        assertEquals("Wrong skyCond[0].comment", Wxagw.GwsPirepSCCommentType.PIREP_COMMENT_TYPE_VMC, sky.comment);

        /*Aircraft ID(ASCII):*/
        assertNotNull("Null acType", data.acType);
        assertEquals("Wrong acType", "acType", data.acType);
        /*Report Raw Text(ASCII):*/
        assertNotNull("Null raw", data.raw);
        assertEquals("Wrong raw", "RawRawRawRawRaw", data.raw);
        /*Report Decoded Text Table(ASCII):*/
        assertNotNull("Null formatted", data.formatted);
        assertEquals("Wrong formatted", "formatted", data.formatted);
    }

    /* Test normal pirepExtract */
    public void testPirepExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.pirepExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_PIREP);
    }

    /* Test pirepExtract with broken url. DlException expected */
    public void testPirepExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.pirepExtract(in, out);
            }
        });
    }

    /* Test normal pirepExtractplain */
    public void testPirepExtractplain() throws DlException {
        Wxagw.GwsTileListOfPirep out = new Wxagw.GwsTileListOfPirep();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.pirepExtractplain(in, (Wxagw.GwsTileListOfPirep)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null pireps[]", out.pireps);
        assertEquals("Wrong array size", 1, out.pireps.length);
        assertNotNull("Null element in array", out.pireps[0]);
        checkPirepAirepData(Wxagw.GwsPirepReportType.REPORT_TYPE_PIREP, out.pireps[0]);

        assertNotNull("Null aireps[]", out.aireps);
        assertEquals("Wrong array size", 1, out.aireps.length);
        assertNotNull("Null element in array", out.aireps[0]);
        checkPirepAirepData(Wxagw.GwsPirepReportType.REPORT_TYPE_AIREP, out.aireps[0]);
    }

    /* Test pirepExtractplain with broken url. DlException expected */
    public void testPirepExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfPirep out = new Wxagw.GwsTileListOfPirep();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.pirepExtractplain(in, (Wxagw.GwsTileListOfPirep)out);
            }
        }, out);
    }

    /* Test normal marinefcstExtractplain */
    public void testMarinefcstExtractplain() throws DlException {
        Wxagw.GwsTileListOfMessage out = new Wxagw.GwsTileListOfMessage();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.marinefcstExtractplain(in, (Wxagw.GwsTileListOfMessage)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null messages[]", out.messages);
        assertEquals("Wrong array size", 1, out.messages.length);
        assertNotNull("Null element in array", out.messages[0]);
        assertEquals("Wrong messages", new String("Marine Zone Forecast"), out.messages[0]);
    }

    /* Test marinefcstExtractplain with broken url. DlException expected */
    public void testMarinefcstExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfMessage out = new Wxagw.GwsTileListOfMessage();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.marinefcstExtractplain(in, (Wxagw.GwsTileListOfMessage)out);
            }
        }, out);
    }

    /* Test normal marinewarnExtractplain */
    public void testMarinewarnExtractplain() throws DlException {
        Wxagw.GwsTileListOfMessage out = new Wxagw.GwsTileListOfMessage();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.marinewarnExtractplain(in, (Wxagw.GwsTileListOfMessage)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null messages[]", out.messages);
        assertEquals("Wrong array size", 1, out.messages.length);
        assertNotNull("Null element in array", out.messages[0]);
        assertEquals("Wrong messages", new String("Marine Warnings"), out.messages[0]);
    }

    /* Test marinewarnExtractplain with broken url. DlException expected */
    public void testMarinewarnExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfMessage out = new Wxagw.GwsTileListOfMessage();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.marinewarnExtractplain(in, (Wxagw.GwsTileListOfMessage)out);
            }
        }, out);
    }

    /* Test normal nswhfcst0hExtract */
    public void testNswhfcst0hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_NSWH_FCST_0H);
    }

    /* Test nswhfcst0hExtract with broken url. DlException expected */
    public void testNswhfcst0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst0hExtract(in, out);
            }
        });
    }

    /* Test normal nswhfcst0hExtractraster */
    public void testNswhfcst0hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.nswhfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test broken nswhfcst0hExtractraster */
    public void testNswhfcst0hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.nswhfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test normal nswhfcst3hExtract */
    public void testNswhfcst3hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst3hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_NSWH_FCST_3H);
    }

    /* Test nswhfcst3hExtract with broken url. DlException expected */
    public void testNswhfcst3hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst3hExtract(in, out);
            }
        });
    }

    /* Test normal nswhfcst3hExtractraster */
    public void testNswhfcst3hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.nswhfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test broken nswhfcst3hExtractraster */
    public void testNswhfcst3hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.nswhfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test normal nswhfcst6hExtract */
    public void testNswhfcst6hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst6hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_NSWH_FCST_6H);
    }

    /* Test nswhfcst6hExtract with broken url. DlException expected */
    public void testNswhfcst6hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst6hExtract(in, out);
            }
        });
    }

    /* Test normal nswhfcst6hExtractraster */
    public void testNswhfcst6hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.nswhfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test broken nswhfcst6hExtractraster */
    public void testNswhfcst6hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.nswhfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test normal nswhfcst9hExtract */
    public void testNswhfcst9hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst9hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_NSWH_FCST_9H);
    }

    /* Test nswhfcst9hExtract with broken url. DlException expected */
    public void testNswhfcst9hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst9hExtract(in, out);
            }
        });
    }

    /* Test normal nswhfcst9hExtractraster */
    public void testNswhfcst9hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.nswhfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test broken nswhfcst9hExtractraster */
    public void testNswhfcst9hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.nswhfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test normal nswhfcst12hExtract */
    public void testNswhfcst12hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst12hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_NSWH_FCST_12H);
    }

    /* Test nswhfcst12hExtract with broken url. DlException expected */
    public void testNswhfcst12hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst12hExtract(in, out);
            }
        });
    }

    /* Test normal nswhfcst12hExtractraster */
    public void testNswhfcst12hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.nswhfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test broken nswhfcst12hExtractraster */
    public void testNswhfcst12hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.nswhfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test normal nswhfcst18hExtract */
    public void testNswhfcst18hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst18hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_NSWH_FCST_18H);
    }

    /* Test nswhfcst18hExtract with broken url. DlException expected */
    public void testNswhfcst18hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst18hExtract(in, out);
            }
        });
    }

    /* Test normal nswhfcst18hExtractraster */
    public void testNswhfcst18hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.nswhfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test broken nswhfcst18hExtractraster */
    public void testNswhfcst18hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.nswhfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test normal nswhfcst24hExtract */
    public void testNswhfcst24hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst24hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_NSWH_FCST_24H);
    }

    /* Test nswhfcst24hExtract with broken url. DlException expected */
    public void testNswhfcst24hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nswhfcst24hExtract(in, out);
            }
        });
    }

    /* Test normal nswhfcst24hExtractraster */
    public void testNswhfcst24hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.nswhfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test broken nswhfcst24hExtractraster */
    public void testNswhfcst24hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.nswhfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwhfcst0hExtract */
    public void testGlwhfcst0hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWH_FCST_0H);
    }

    /* Test glwhfcst0hExtract with broken url. DlException expected */
    public void testGlwhfcst0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst0hExtract(in, out);
            }
        });
    }

    /* Test normal glwhfcst0hExtractraster */
    public void testGlwhfcst0hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwhfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwhfcst0hExtractraster */
    public void testGlwhfcst0hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwhfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwhfcst3hExtract */
    public void testGlwhfcst3hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst3hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWH_FCST_3H);
    }

    /* Test glwhfcst3hExtract with broken url. DlException expected */
    public void testGlwhfcst3hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst3hExtract(in, out);
            }
        });
    }

    /* Test normal glwhfcst3hExtractraster */
    public void testGlwhfcst3hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwhfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwhfcst3hExtractraster */
    public void testGlwhfcst3hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwhfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwhfcst6hExtract */
    public void testGlwhfcst6hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst6hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWH_FCST_6H);
    }

    /* Test glwhfcst6hExtract with broken url. DlException expected */
    public void testGlwhfcst6hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst6hExtract(in, out);
            }
        });
    }

    /* Test normal glwhfcst6hExtractraster */
    public void testGlwhfcst6hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwhfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwhfcst6hExtractraster */
    public void testGlwhfcst6hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwhfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwhfcst9hExtract */
    public void testGlwhfcst9hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst9hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWH_FCST_9H);
    }

    /* Test glwhfcst9hExtract with broken url. DlException expected */
    public void testGlwhfcst9hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst9hExtract(in, out);
            }
        });
    }

    /* Test normal glwhfcst9hExtractraster */
    public void testGlwhfcst9hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwhfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwhfcst9hExtractraster */
    public void testGlwhfcst9hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwhfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwhfcst12hExtract */
    public void testGlwhfcst12hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst12hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWH_FCST_12H);
    }

    /* Test glwhfcst12hExtract with broken url. DlException expected */
    public void testGlwhfcst12hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst12hExtract(in, out);
            }
        });
    }

    /* Test normal glwhfcst12hExtractraster */
    public void testGlwhfcst12hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwhfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwhfcst12hExtractraster */
    public void testGlwhfcst12hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwhfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwhfcst18hExtract */
    public void testGlwhfcst18hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst18hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWH_FCST_18H);
    }

    /* Test glwhfcst18hExtract with broken url. DlException expected */
    public void testGlwhfcst18hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst18hExtract(in, out);
            }
        });
    }

    /* Test normal glwhfcst18hExtractraster */
    public void testGlwhfcst18hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwhfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwhfcst18hExtractraster */
    public void testGlwhfcst18hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwhfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwhfcst24hExtract */
    public void testGlwhfcst24hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst24hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWH_FCST_24H);
    }

    /* Test glwhfcst24hExtract with broken url. DlException expected */
    public void testGlwhfcst24hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwhfcst24hExtract(in, out);
            }
        });
    }

    /* Test normal glwhfcst24hExtractraster */
    public void testGlwhfcst24hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwhfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwhfcst24hExtractraster */
    public void testGlwhfcst24hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwhfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswhfcst0hExtract */
    public void testOswhfcst0hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWH_FCST_0H);
    }

    /* Test oswhfcst0hExtract with broken url. DlException expected */
    public void testOswhfcst0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst0hExtract(in, out);
            }
        });
    }

    /* Test normal oswhfcst0hExtractraster */
    public void testOswhfcst0hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswhfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswhfcst0hExtractraster */
    public void testOswhfcst0hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswhfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswhfcst3hExtract */
    public void testOswhfcst3hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst3hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWH_FCST_3H);
    }

    /* Test oswhfcst3hExtract with broken url. DlException expected */
    public void testOswhfcst3hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst3hExtract(in, out);
            }
        });
    }

    /* Test normal oswhfcst3hExtractraster */
    public void testOswhfcst3hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswhfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswhfcst3hExtractraster */
    public void testOswhfcst3hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswhfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswhfcst6hExtract */
    public void testOswhfcst6hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst6hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWH_FCST_6H);
    }

    /* Test oswhfcst6hExtract with broken url. DlException expected */
    public void testOswhfcst6hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst6hExtract(in, out);
            }
        });
    }

    /* Test normal oswhfcst6hExtractraster */
    public void testOswhfcst6hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswhfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswhfcst6hExtractraster */
    public void testOswhfcst6hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswhfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswhfcst9hExtract */
    public void testOswhfcst9hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst9hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWH_FCST_9H);
    }

    /* Test oswhfcst9hExtract with broken url. DlException expected */
    public void testOswhfcst9hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst9hExtract(in, out);
            }
        });
    }

    /* Test normal oswhfcst9hExtractraster */
    public void testOswhfcst9hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswhfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswhfcst9hExtractraster */
    public void testOswhfcst9hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswhfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswhfcst12hExtract */
    public void testOswhfcst12hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst12hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWH_FCST_12H);
    }

    /* Test oswhfcst12hExtract with broken url. DlException expected */
    public void testOswhfcst12hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst12hExtract(in, out);
            }
        });
    }

    /* Test normal oswhfcst12hExtractraster */
    public void testOswhfcst12hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswhfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswhfcst12hExtractraster */
    public void testOswhfcst12hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswhfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswhfcst18hExtract */
    public void testOswhfcst18hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst18hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWH_FCST_18H);
    }

    /* Test oswhfcst18hExtract with broken url. DlException expected */
    public void testOswhfcst18hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst18hExtract(in, out);
            }
        });
    }

    /* Test normal oswhfcst18hExtractraster */
    public void testOswhfcst18hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswhfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswhfcst18hExtractraster */
    public void testOswhfcst18hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswhfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswhfcst24hExtract */
    public void testOswhfcst24hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst24hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWH_FCST_24H);
    }

    /* Test oswhfcst24hExtract with broken url. DlException expected */
    public void testOswhfcst24hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst24hExtract(in, out);
            }
        });
    }

    /* Test normal oswhfcst24hExtractraster */
    public void testOswhfcst24hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswhfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswhfcst24hExtractraster */
    public void testOswhfcst24hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswhfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswhfcst36hExtract */
    public void testOswhfcst36hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst36hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWH_FCST_36H);
    }

    /* Test oswhfcst36hExtract with broken url. DlException expected */
    public void testOswhfcst36hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst36hExtract(in, out);
            }
        });
    }

    /* Test normal oswhfcst36hExtractraster */
    public void testOswhfcst36hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswhfcst36hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswhfcst36hExtractraster */
    public void testOswhfcst36hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswhfcst36hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswhfcst48hExtract */
    public void testOswhfcst48hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst48hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWH_FCST_48H);
    }

    /* Test oswhfcst48hExtract with broken url. DlException expected */
    public void testOswhfcst48hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswhfcst48hExtract(in, out);
            }
        });
    }

    /* Test normal oswhfcst48hExtractraster */
    public void testOswhfcst48hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswhfcst48hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswhfcst48hExtractraster */
    public void testOswhfcst48hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswhfcst48hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwdfcst0hExtract */
    public void testGlwdfcst0hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWD_FCST_0H);
    }

    /* Test glwdfcst0hExtract with broken url. DlException expected */
    public void testGlwdfcst0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst0hExtract(in, out);
            }
        });
    }

    /* Test normal glwdfcst0hExtractraster */
    public void testGlwdfcst0hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwdfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwdfcst0hExtractraster */
    public void testGlwdfcst0hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwdfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwdfcst3hExtract */
    public void testGlwdfcst3hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst3hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWD_FCST_3H);
    }

    /* Test glwdfcst3hExtract with broken url. DlException expected */
    public void testGlwdfcst3hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst3hExtract(in, out);
            }
        });
    }

    /* Test normal glwdfcst3hExtractraster */
    public void testGlwdfcst3hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwdfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwdfcst3hExtractraster */
    public void testGlwdfcst3hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwdfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwdfcst6hExtract */
    public void testGlwdfcst6hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst6hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWD_FCST_6H);
    }

    /* Test glwdfcst6hExtract with broken url. DlException expected */
    public void testGlwdfcst6hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst6hExtract(in, out);
            }
        });
    }

    /* Test normal glwdfcst6hExtractraster */
    public void testGlwdfcst6hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwdfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwdfcst6hExtractraster */
    public void testGlwdfcst6hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwdfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwdfcst9hExtract */
    public void testGlwdfcst9hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst9hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWD_FCST_9H);
    }

    /* Test glwdfcst9hExtract with broken url. DlException expected */
    public void testGlwdfcst9hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst9hExtract(in, out);
            }
        });
    }

    /* Test normal glwdfcst9hExtractraster */
    public void testGlwdfcst9hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwdfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwdfcst9hExtractraster */
    public void testGlwdfcst9hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwdfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwdfcst12hExtract */
    public void testGlwdfcst12hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst12hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWD_FCST_12H);
    }

    /* Test glwdfcst12hExtract with broken url. DlException expected */
    public void testGlwdfcst12hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst12hExtract(in, out);
            }
        });
    }

    /* Test normal glwdfcst12hExtractraster */
    public void testGlwdfcst12hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwdfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwdfcst12hExtractraster */
    public void testGlwdfcst12hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwdfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwdfcst18hExtract */
    public void testGlwdfcst18hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst18hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWD_FCST_18H);
    }

    /* Test glwdfcst18hExtract with broken url. DlException expected */
    public void testGlwdfcst18hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst18hExtract(in, out);
            }
        });
    }

    /* Test normal glwdfcst18hExtractraster */
    public void testGlwdfcst18hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwdfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwdfcst18hExtractraster */
    public void testGlwdfcst18hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwdfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwdfcst24hExtract */
    public void testGlwdfcst24hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst24hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWD_FCST_24H);
    }

    /* Test glwdfcst24hExtract with broken url. DlException expected */
    public void testGlwdfcst24hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwdfcst24hExtract(in, out);
            }
        });
    }

    /* Test normal glwdfcst24hExtractraster */
    public void testGlwdfcst24hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwdfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwdfcst24hExtractraster */
    public void testGlwdfcst24hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwdfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswdfcst0hExtract */
    public void testOswdfcst0hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWD_FCST_0H);
    }

    /* Test oswdfcst0hExtract with broken url. DlException expected */
    public void testOswdfcst0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst0hExtract(in, out);
            }
        });
    }

    /* Test normal oswdfcst0hExtractraster */
    public void testOswdfcst0hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswdfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswdfcst0hExtractraster */
    public void testOswdfcst0hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswdfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswdfcst3hExtract */
    public void testOswdfcst3hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst3hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWD_FCST_3H);
    }

    /* Test oswdfcst3hExtract with broken url. DlException expected */
    public void testOswdfcst3hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst3hExtract(in, out);
            }
        });
    }

    /* Test normal oswdfcst3hExtractraster */
    public void testOswdfcst3hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswdfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswdfcst3hExtractraster */
    public void testOswdfcst3hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswdfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswdfcst6hExtract */
    public void testOswdfcst6hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst6hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWD_FCST_6H);
    }

    /* Test oswdfcst6hExtract with broken url. DlException expected */
    public void testOswdfcst6hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst6hExtract(in, out);
            }
        });
    }

    /* Test normal oswdfcst6hExtractraster */
    public void testOswdfcst6hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswdfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswdfcst6hExtractraster */
    public void testOswdfcst6hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswdfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswdfcst9hExtract */
    public void testOswdfcst9hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst9hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWD_FCST_9H);
    }

    /* Test oswdfcst9hExtract with broken url. DlException expected */
    public void testOswdfcst9hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst9hExtract(in, out);
            }
        });
    }

    /* Test normal oswdfcst9hExtractraster */
    public void testOswdfcst9hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswdfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswdfcst9hExtractraster */
    public void testOswdfcst9hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswdfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswdfcst12hExtract */
    public void testOswdfcst12hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst12hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWD_FCST_12H);
    }

    /* Test oswdfcst12hExtract with broken url. DlException expected */
    public void testOswdfcst12hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst12hExtract(in, out);
            }
        });
    }

    /* Test normal oswdfcst12hExtractraster */
    public void testOswdfcst12hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswdfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswdfcst12hExtractraster */
    public void testOswdfcst12hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswdfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswdfcst18hExtract */
    public void testOswdfcst18hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst18hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWD_FCST_18H);
    }

    /* Test oswdfcst18hExtract with broken url. DlException expected */
    public void testOswdfcst18hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst18hExtract(in, out);
            }
        });
    }

    /* Test normal oswdfcst18hExtractraster */
    public void testOswdfcst18hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswdfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswdfcst18hExtractraster */
    public void testOswdfcst18hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswdfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswdfcst24hExtract */
    public void testOswdfcst24hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst24hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWD_FCST_24H);
    }

    /* Test oswdfcst24hExtract with broken url. DlException expected */
    public void testOswdfcst24hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst24hExtract(in, out);
            }
        });
    }

    /* Test normal oswdfcst24hExtractraster */
    public void testOswdfcst24hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswdfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswdfcst24hExtractraster */
    public void testOswdfcst24hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswdfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswdfcst36hExtract */
    public void testOswdfcst36hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst36hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWD_FCST_36H);
    }

    /* Test oswdfcst36hExtract with broken url. DlException expected */
    public void testOswdfcst36hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst36hExtract(in, out);
            }
        });
    }

    /* Test normal oswdfcst36hExtractraster */
    public void testOswdfcst36hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswdfcst36hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswdfcst36hExtractraster */
    public void testOswdfcst36hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswdfcst36hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswdfcst48hExtract */
    public void testOswdfcst48hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst48hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWD_FCST_48H);
    }

    /* Test oswdfcst48hExtract with broken url. DlException expected */
    public void testOswdfcst48hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswdfcst48hExtract(in, out);
            }
        });
    }

    /* Test normal oswdfcst48hExtractraster */
    public void testOswdfcst48hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswdfcst48hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswdfcst48hExtractraster */
    public void testOswdfcst48hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswdfcst48hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswpfcst0hExtract */
    public void testOswpfcst0hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWP_FCST_0H);
    }

    /* Test oswpfcst0hExtract with broken url. DlException expected */
    public void testOswpfcst0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst0hExtract(in, out);
            }
        });
    }

    /* Test normal oswpfcst0hExtractraster */
    public void testOswpfcst0hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswpfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswpfcst0hExtractraster */
    public void testOswpfcst0hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswpfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswpfcst3hExtract */
    public void testOswpfcst3hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst3hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWP_FCST_3H);
    }

    /* Test oswpfcst3hExtract with broken url. DlException expected */
    public void testOswpfcst3hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst3hExtract(in, out);
            }
        });
    }

    /* Test normal oswpfcst3hExtractraster */
    public void testOswpfcst3hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswpfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswpfcst3hExtractraster */
    public void testOswpfcst3hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswpfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswpfcst6hExtract */
    public void testOswpfcst6hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst6hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWP_FCST_6H);
    }

    /* Test oswpfcst6hExtract with broken url. DlException expected */
    public void testOswpfcst6hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst6hExtract(in, out);
            }
        });
    }

    /* Test normal oswpfcst6hExtractraster */
    public void testOswpfcst6hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswpfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswpfcst6hExtractraster */
    public void testOswpfcst6hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswpfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswpfcst9hExtract */
    public void testOswpfcst9hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst9hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWP_FCST_9H);
    }

    /* Test oswpfcst9hExtract with broken url. DlException expected */
    public void testOswpfcst9hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst9hExtract(in, out);
            }
        });
    }

    /* Test normal oswpfcst9hExtractraster */
    public void testOswpfcst9hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswpfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswpfcst9hExtractraster */
    public void testOswpfcst9hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswpfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswpfcst12hExtract */
    public void testOswpfcst12hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst12hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWP_FCST_12H);
    }

    /* Test oswpfcst12hExtract with broken url. DlException expected */
    public void testOswpfcst12hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst12hExtract(in, out);
            }
        });
    }

    /* Test normal oswpfcst12hExtractraster */
    public void testOswpfcst12hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswpfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswpfcst12hExtractraster */
    public void testOswpfcst12hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswpfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswpfcst18hExtract */
    public void testOswpfcst18hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst18hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWP_FCST_18H);
    }

    /* Test oswpfcst18hExtract with broken url. DlException expected */
    public void testOswpfcst18hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst18hExtract(in, out);
            }
        });
    }

    /* Test normal oswpfcst18hExtractraster */
    public void testOswpfcst18hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswpfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswpfcst18hExtractraster */
    public void testOswpfcst18hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswpfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswpfcst24hExtract */
    public void testOswpfcst24hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst24hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWP_FCST_24H);
    }

    /* Test oswpfcst24hExtract with broken url. DlException expected */
    public void testOswpfcst24hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst24hExtract(in, out);
            }
        });
    }

    /* Test normal oswpfcst24hExtractraster */
    public void testOswpfcst24hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswpfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswpfcst24hExtractraster */
    public void testOswpfcst24hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswpfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswpfcst36hExtract */
    public void testOswpfcst36hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst36hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWP_FCST_36H);
    }

    /* Test oswpfcst36hExtract with broken url. DlException expected */
    public void testOswpfcst36hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst36hExtract(in, out);
            }
        });
    }

    /* Test normal oswpfcst36hExtractraster */
    public void testOswpfcst36hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswpfcst36hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswpfcst36hExtractraster */
    public void testOswpfcst36hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswpfcst36hExtractraster(in, out);
            }
        });
    }

    /* Test normal oswpfcst48hExtract */
    public void testOswpfcst48hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst48hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OSWP_FCST_48H);
    }

    /* Test oswpfcst48hExtract with broken url. DlException expected */
    public void testOswpfcst48hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oswpfcst48hExtract(in, out);
            }
        });
    }

    /* Test normal oswpfcst48hExtractraster */
    public void testOswpfcst48hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.oswpfcst48hExtractraster(in, out);
            }
        });
    }

    /* Test broken oswpfcst48hExtractraster */
    public void testOswpfcst48hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.oswpfcst48hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwpfcst0hExtract */
    public void testGlwpfcst0hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWP_FCST_0H);
    }

    /* Test glwpfcst0hExtract with broken url. DlException expected */
    public void testGlwpfcst0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst0hExtract(in, out);
            }
        });
    }

    /* Test normal glwpfcst0hExtractraster */
    public void testGlwpfcst0hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwpfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwpfcst0hExtractraster */
    public void testGlwpfcst0hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwpfcst0hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwpfcst3hExtract */
    public void testGlwpfcst3hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst3hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWP_FCST_3H);
    }

    /* Test glwpfcst3hExtract with broken url. DlException expected */
    public void testGlwpfcst3hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst3hExtract(in, out);
            }
        });
    }

    /* Test normal glwpfcst3hExtractraster */
    public void testGlwpfcst3hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwpfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwpfcst3hExtractraster */
    public void testGlwpfcst3hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwpfcst3hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwpfcst6hExtract */
    public void testGlwpfcst6hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst6hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWP_FCST_6H);
    }

    /* Test glwpfcst6hExtract with broken url. DlException expected */
    public void testGlwpfcst6hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst6hExtract(in, out);
            }
        });
    }

    /* Test normal glwpfcst6hExtractraster */
    public void testGlwpfcst6hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwpfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwpfcst6hExtractraster */
    public void testGlwpfcst6hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwpfcst6hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwpfcst9hExtract */
    public void testGlwpfcst9hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst9hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWP_FCST_9H);
    }

    /* Test glwpfcst9hExtract with broken url. DlException expected */
    public void testGlwpfcst9hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst9hExtract(in, out);
            }
        });
    }

    /* Test normal glwpfcst9hExtractraster */
    public void testGlwpfcst9hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwpfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwpfcst9hExtractraster */
    public void testGlwpfcst9hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwpfcst9hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwpfcst12hExtract */
    public void testGlwpfcst12hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst12hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWP_FCST_12H);
    }

    /* Test glwpfcst12hExtract with broken url. DlException expected */
    public void testGlwpfcst12hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst12hExtract(in, out);
            }
        });
    }

    /* Test normal glwpfcst12hExtractraster */
    public void testGlwpfcst12hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwpfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwpfcst12hExtractraster */
    public void testGlwpfcst12hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwpfcst12hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwpfcst18hExtract */
    public void testGlwpfcst18hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst18hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWP_FCST_18H);
    }

    /* Test glwpfcst18hExtract with broken url. DlException expected */
    public void testGlwpfcst18hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst18hExtract(in, out);
            }
        });
    }

    /* Test normal glwpfcst18hExtractraster */
    public void testGlwpfcst18hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwpfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwpfcst18hExtractraster */
    public void testGlwpfcst18hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwpfcst18hExtractraster(in, out);
            }
        });
    }

    /* Test normal glwpfcst24hExtract */
    public void testGlwpfcst24hExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst24hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GLWP_FCST_24H);
    }

    /* Test glwpfcst24hExtract with broken url. DlException expected */
    public void testGlwpfcst24hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.glwpfcst24hExtract(in, out);
            }
        });
    }

    /* Test normal glwpfcst24hExtractraster */
    public void testGlwpfcst24hExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.glwpfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test broken glwpfcst24hExtractraster */
    public void testGlwpfcst24hExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.glwpfcst24hExtractraster(in, out);
            }
        });
    }

    /* Test normal sstExtract */
    public void testSstExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.sstExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_SEA_SURFACE_TEMPERATURE);
    }

    /* Test sstExtract with broken url. DlException expected */
    public void testSstExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.sstExtract(in, out);
            }
        });
    }

    /* Test normal sstExtractraster */
    public void testSstExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.sstExtractraster(in, out);
            }
        });
    }

    /* Test broken sstExtractraster */
    public void testSstExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.sstExtractraster(in, out);
            }
        });
    }

    /* Test normal sttracksExtract */
    public void testExtractSttracks() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.sttracksExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_TST);
    }

    /* Test sttracksExtract with broken url. DlException expected */
    public void testExtractSttracksBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.sttracksExtract(in, out);
            }
        });
    }

    /* Test normal sttracksExtractplain */
    public void testSttracksExtractPlain() throws DlException {
        Wxagw.GwsTileListOfShapeTST out = new Wxagw.GwsTileListOfShapeTST();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.sttracksExtractplain(in, (Wxagw.GwsTileListOfShapeTST)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null data[]", out.storm_tracks);
        assertEquals("Wrong array size", 1, out.storm_tracks.length);
        assertNotNull("Null element in array", out.storm_tracks[0]);

        Wxagw.GwsStormTrack track = out.storm_tracks[0];
        assertNotNull("Null track", track);
        Wxagw.GwsStormDesc desc = track.storm_desc;
        assertNotNull("Null storm_desc", desc);
        assertNotNull("Null id", desc.id);
        assertEquals("Wrong id", "id", desc.id);
        assertNotNull("Null name", desc.name);
        assertEquals("Wrong name", "name", desc.name);
        assertNotNull("Null storm_pos[]", track.storm_pos);
        assertEquals("Wrong array size", 1, track.storm_pos.length);
        Wxagw.GwsStormPos pos = track.storm_pos[0];
        assertNotNull("Null storm_pos[0]", pos);
        assertEquals("Wrong sequence", 1, pos.sequence);
        assertEquals("Wrong direction", new Integer(2), pos.direction);
        assertEquals("Wrong speed", new Integer(3), pos.speed);
        assertEquals("Wrong max_winds", 4, pos.max_winds);
        assertEquals("Wrong gusts", 5, pos.gusts);
        assertEquals("Wrong pressure", 6, pos.pressure);
        assertNotNull("Null position_type", pos.position_type);
        assertEquals("Wrong position_type", Wxagw.PositionType.CURRENT, pos.position_type);
        assertNotNull("Null storm_type", pos.storm_type);
        assertEquals("Wrong storm_type", Wxagw.StormType.TROPICAL_DISTURBANCE, pos.storm_type);
        assertEquals("Wrong year", 1, pos.date.year);
        assertEquals("Wrong mon", 2, pos.date.mon);
        assertEquals("Wrong day", 3, pos.date.day);
        assertEquals("Wrong hour", 4, pos.date.hour);
        assertEquals("Wrong min", 5, pos.date.min);
        assertNotNull("Null point", pos.point);
        assertNotNull("Null lon", pos.point.lon);
        assertEquals("Wrong lon", new Double(2.0), pos.point.lon);
        assertNotNull("Null lat", pos.point.lat);
        assertEquals("Wrong lat", new Double(1.0), pos.point.lat);
        assertNotNull("Null wind_radii[]", track.wind_radii);
        assertEquals("Wrong array size", 1, track.wind_radii.length);
        Wxagw.GwsWindRadii radii = track.wind_radii[0];
        assertNotNull("Null wind_radii[0]", radii);
        assertEquals("Wrong sequence", 1, radii.sequence);
        assertEquals("Wrong wind_speed", 2, radii.wind_speed);
        assertNotNull("Null points[]", radii.points);
        assertEquals("Wrong array size", 1, radii.points.length);
        Wxagw.Point p = radii.points[0];
        assertNotNull("Null point[0]", p);
        assertNotNull("Null lon", p.lon);
        assertEquals("Wrong lon", new Double(2.0), p.lon);
        assertNotNull("Null lat", p.lat);
        assertEquals("Wrong lat", new Double(1.0), p.lat);
    }

    /* Test sttracksExtractplain with broken url. DlException expected */
    public void testSttracksExtractPlainBroken() throws DlException {
        Wxagw.GwsTileListOfShapeTST out = new Wxagw.GwsTileListOfShapeTST();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.sttracksExtractplain(in, (Wxagw.GwsTileListOfShapeTST)out);
            }
        }, out);
    }

    public void checkSfpXhData(Wxagw.GwsTileListOfShapeSFP data) throws DlException {
        /* Check data object */
        // Front
        assertNotNull("Null fronts[]", data.fronts);
        assertEquals("Wrong array size", 1, data.fronts.length);
        assertNotNull("Null element in array", data.fronts[0]);
        Wxagw.GwsShapeFront f = data.fronts[0];
        assertNotNull("NULL front type", f.type);
        assertEquals("Wrong front type", 60, f.type.intValue());
        assertNotNull("Null front points", f.points);

        assertNotNull("Null lon", f.points[0].lon);
        assertNotNull("Null lat", f.points[0].lat);
        assertEquals("Wrong front point lon", new Double(1.0), f.points[0].lon);
        assertEquals("Wrong front point lat", new Double(2.0), f.points[0].lat);

        assertNotNull("Null lon", f.points[1].lon);
        assertNotNull("Null lat", f.points[1].lat);
        assertEquals("Wrong front point lon", new Double(1.111), f.points[1].lon);
        assertEquals("Wrong front point lat", new Double(2.111), f.points[1].lat);

        assertNotNull("Null lon", f.points[2].lon);
        assertNotNull("Null lat", f.points[2].lat);
        assertEquals("Wrong front point lon", new Double(1.222222), f.points[2].lon);
        assertEquals("Wrong front point lat", new Double(2.222222), f.points[2].lat);

        assertNotNull("Null lon", f.points[3].lon);
        assertNotNull("Null lat", f.points[3].lat);
        assertEquals("Wrong front point lon", new Double(1.333333333), f.points[3].lon);
        assertEquals("Wrong front point lat", new Double(2.333333333), f.points[3].lat);

        assertNotNull("Null lon", f.points[4].lon);
        assertNotNull("Null lat", f.points[4].lat);
        assertEquals("Wrong front point lon", new Double(1.4), f.points[4].lon);
        assertEquals("Wrong front point lat", new Double(2.4), f.points[4].lat);

        assertNotNull("Null lon", f.points[5].lon);
        assertNotNull("Null lat", f.points[5].lat);
        assertEquals("Wrong front point lon", new Double(1.5), f.points[5].lon);
        assertEquals("Wrong front point lat", new Double(2.5), f.points[5].lat);

        assertNotNull("Null lon", f.points[6].lon);
        assertNotNull("Null lat", f.points[6].lat);
        assertEquals("Wrong front point lon", new Double(1.6), f.points[6].lon);
        assertEquals("Wrong front point lat", new Double(2.6), f.points[6].lat);

        assertNotNull("Null lon", f.points[7].lon);
        assertNotNull("Null lat", f.points[7].lat);
        assertEquals("Wrong front point lon", new Double(1.7), f.points[7].lon);
        assertEquals("Wrong front point lat", new Double(2.7), f.points[7].lat);

        assertNotNull("Null lon", f.points[8].lon);
        assertNotNull("Null lat", f.points[8].lat);
        assertEquals("Wrong front point lon", new Double(1.8), f.points[8].lon);
        assertEquals("Wrong front point lat", new Double(2.8), f.points[8].lat);

        assertNotNull("Null lon", f.points[9].lon);
        assertNotNull("Null lat", f.points[9].lat);
        assertEquals("Wrong front point lon", new Double(1.9), f.points[9].lon);
        assertEquals("Wrong front point lat", new Double(2.9), f.points[9].lat);

        assertNotNull("Null lon", f.points[10].lon);
        assertNotNull("Null lat", f.points[10].lat);
        assertEquals("Wrong front point lon", new Double(2.0), f.points[10].lon);
        assertEquals("Wrong front point lat", new Double(3.0), f.points[10].lat);

        // Isobar
        assertNotNull("Null isobars[]", data.isobars);
        assertEquals("Wrong array size", 1, data.isobars.length);
        assertNotNull("Null element in array", data.isobars[0]);
        Wxagw.GwsShapeIsobar isb = data.isobars[0];
        assertNotNull("NULL isobar millibar", isb.millibar);
        assertEquals("Wrong isobar millibar", 70, isb.millibar.intValue());
        assertNotNull("Null isobar points", isb.points);

        assertNotNull("Null lon", isb.points[0].lon);
        assertNotNull("Null lat", isb.points[0].lat);
        assertEquals("Wrong isobar point lon", new Double(1.0), isb.points[0].lon);
        assertEquals("Wrong isobar point lat", new Double(2.0), isb.points[0].lat);

        assertNotNull("Null lon", isb.points[1].lon);
        assertNotNull("Null lat", isb.points[1].lat);
        assertEquals("Wrong isobar point lon", new Double(1.111), isb.points[1].lon);
        assertEquals("Wrong isobar point lat", new Double(2.111), isb.points[1].lat);

        assertNotNull("Null lon", isb.points[2].lon);
        assertNotNull("Null lat", isb.points[2].lat);
        assertEquals("Wrong isobar point lon", new Double(1.222222), isb.points[2].lon);
        assertEquals("Wrong isobar point lat", new Double(2.222222), isb.points[2].lat);

        assertNotNull("Null lon", isb.points[3].lon);
        assertNotNull("Null lat", isb.points[3].lat);
        assertEquals("Wrong isobar point lon", new Double(1.333333333), isb.points[3].lon);
        assertEquals("Wrong isobar point lat", new Double(2.333333333), isb.points[3].lat);

        assertNotNull("Null lon", isb.points[4].lon);
        assertNotNull("Null lat", isb.points[4].lat);
        assertEquals("Wrong isobar point lon", new Double(1.4), isb.points[4].lon);
        assertEquals("Wrong isobar point lat", new Double(2.4), isb.points[4].lat);

        assertNotNull("Null lon", isb.points[5].lon);
        assertNotNull("Null lat", isb.points[5].lat);
        assertEquals("Wrong isobar point lon", new Double(1.5), isb.points[5].lon);
        assertEquals("Wrong isobar point lat", new Double(2.5), isb.points[5].lat);

        assertNotNull("Null lon", isb.points[6].lon);
        assertNotNull("Null lat", isb.points[6].lat);
        assertEquals("Wrong isobar point lon", new Double(1.6), isb.points[6].lon);
        assertEquals("Wrong isobar point lat", new Double(2.6), isb.points[6].lat);

        assertNotNull("Null lon", isb.points[7].lon);
        assertNotNull("Null lat", isb.points[7].lat);
        assertEquals("Wrong isobar point lon", new Double(1.7), isb.points[7].lon);
        assertEquals("Wrong isobar point lat", new Double(2.7), isb.points[7].lat);

        assertNotNull("Null lon", isb.points[8].lon);
        assertNotNull("Null lat", isb.points[8].lat);
        assertEquals("Wrong isobar point lon", new Double(1.8), isb.points[8].lon);
        assertEquals("Wrong isobar point lat", new Double(2.8), isb.points[8].lat);

        assertNotNull("Null lon", isb.points[9].lon);
        assertNotNull("Null lat", isb.points[9].lat);
        assertEquals("Wrong isobar point lon", new Double(1.9), isb.points[9].lon);
        assertEquals("Wrong isobar point lat", new Double(2.9), isb.points[9].lat);

        assertNotNull("Null lon", isb.points[10].lon);
        assertNotNull("Null lat", isb.points[10].lat);
        assertEquals("Wrong isobar point lon", new Double(2.0), isb.points[10].lon);
        assertEquals("Wrong isobar point lat", new Double(3.0), isb.points[10].lat);

        // Pressure Center
        assertNotNull("Null pressure_centers[]", data.pressure_centers);
        assertEquals("Wrong array size", 1, data.pressure_centers.length);
        assertNotNull("Null element in array", data.pressure_centers[0]);
        Wxagw.GwsShapePressureCenter spc = data.pressure_centers[0];
        assertNotNull("NULL pressure center", spc.millibar);
        assertEquals("Wrong pressure center millibar", 80, spc.millibar.intValue());
        assertEquals("Wrong pressure center type", Wxagw.PressureType.PRESSURE_TYPE_HIGH, spc.type);
        assertNotNull("Null pressure center point", spc.point);
        assertEquals("Wrong pressure center point lon", new Double(1.50123456789), spc.point.lon);
        assertEquals("Wrong pressure center point lat", new Double(2.50123456789), spc.point.lat);

        //Freezing
        assertNotNull("Null freezing[]", data.freezing);
        assertEquals("Wrong array size", 1, data.freezing.length);
        assertNotNull("Null element in array", data.freezing[0]);
        Wxagw.GwsShapeFreezing freezing = data.freezing[0];
        assertEquals("Wrong freezing height", 1, freezing.height.intValue());
        assertNotNull("Null freezing points", freezing.points);
        assertEquals("Wrong array size", 1, freezing.points.length);
        assertNotNull("Null element in array", freezing.points[0]);
        assertEquals("Wrong freezing point lat", new Double(1.2), freezing.points[0].lat);
        assertEquals("Wrong freezing point lon", new Double(3.4), freezing.points[0].lon);

        //Visibility
        assertNotNull("Null visibility[]", data.visibility);
        assertEquals("Wrong array size", 1, data.visibility.length);
        assertNotNull("Null element in array", data.visibility[0]);
        Wxagw.GwsShapeVisibility visibility = data.visibility[0];
        assertEquals("Wrong visibility", 1, visibility.visibility.intValue());
        assertNotNull("Null visibility points", visibility.points);
        assertEquals("Wrong array size", 1, visibility.points.length);
        assertNotNull("Null element in array", visibility.points[0]);
        assertEquals("Wrong visibility point lat", new Double(5.6), visibility.points[0].lat);
        assertEquals("Wrong visibility point lon", new Double(7.8), visibility.points[0].lon);
    }

    /* Test normal spf0hExtract */
    public void testExtractSpf0h() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.spf0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_SFP_0H);
    }

    /* Test spf0hExtract with broken url. DlException expected */
    public void testSpf0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.spf0hExtract(in, out);
            }
        });
    }

    /* Test normal spf0hExtractplain */
    public void testSpf0hExtractPlain() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.spf0hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);

        /* Check output object */
        checkSfpXhData(out);
    }

    /* Test spf0hExtractplain with broken url. DlException expected */
    public void testSpf0hExtractPlainBroken() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.spf0hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);
    }

    /* Test normal spf12hExtract */
    public void testExtractSpf12h() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.spf12hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_SFP_12H);
    }

    /* Test spf12hExtract with broken url. DlException expected */
    public void testSpf12hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.spf12hExtract(in, out);
            }
        });
    }

    /* Test normal spf12hExtractplain */
    public void testSpf12hExtractPlain() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.spf12hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);

        /* Check output object */
        checkSfpXhData(out);
    }

    /* Test spf12hExtractplain with broken url. DlException expected */
    public void testSpf12hExtractPlainBroken() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.spf12hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);
    }

    /* Test normal spf24hExtract */
    public void testExtractSpf24h() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.spf24hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_SFP_24H);
    }

    /* Test spf24hExtract with broken url. DlException expected */
    public void testSpf24hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.spf24hExtract(in, out);
            }
        });
    }

    /* Test normal spf24hExtractplain */
    public void testSpf24hExtractPlain() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.spf24hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);

        /* Check output object */
        checkSfpXhData(out);
    }

    /* Test spf24hExtractplain with broken url. DlException expected */
    public void testSpf24hExtractPlainBroken() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.spf24hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);
    }

    /* Test normal spf36hExtract */
    public void testExtractSpf36h() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.spf36hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_SFP_36H);
    }

    /* Test spf36hExtract with broken url. DlException expected */
    public void testSpf36hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.spf36hExtract(in, out);
            }
        });
    }

    /* Test normal spf36hExtractplain */
    public void testSpf36hExtractPlain() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.spf36hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);

        /* Check output object */
        checkSfpXhData(out);
    }

    /* Test spf36hExtractplain with broken url. DlException expected */
    public void testSpf36hExtractPlainBroken() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.spf36hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);
    }

    /* Test normal spf48hExtract */
    public void testExtractSpf48h() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.spf48hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_SFP_48H);
    }

    /* Test spf48hExtract with broken url. DlException expected */
    public void testSpf48hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.spf48hExtract(in, out);
            }
        });
    }

    /* Test normal spf48hExtractplain */
    public void testSpf48hExtractPlain() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.spf48hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);

        /* Check output object */
        checkSfpXhData(out);
    }

    /* Test spf48hExtractplain with broken url. DlException expected */
    public void testSpf48hExtractPlainBroken() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.spf48hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);
    }

    /* Test normal windsExtract */
    public void testWindsExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.windsExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FW_LORES_COMP_0H);
    }

    /* Test windsExtract with broken url. DlException expected */
    public void testWindsExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.windsExtract(in, out);
            }
        });
    }

    /* Test normal windsExtractraster */
    public void testWindsExtractRaster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.windsExtractraster(in, out);
            }
        });
    }

    /* Test windsExtractraster with broken url. DlException expected */
    public void testWindsExtractRasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.windsExtractraster(in, out);
            }
        });
    }
    
    /* Test normal marinemetarExtractplain */
    public void testMarinemetarExtractplain() throws DlException {
        Wxagw.GwsTileListOfBufr out = new Wxagw.GwsTileListOfBufr();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.marinemetarExtractplain(in, (Wxagw.GwsTileListOfBufr)out);
            }
        }, out);

        /* Check output object */
        checkBufr(out);
    }

    /* Test marinemetarExtractplain with broken url. DlException expected */
    public void testMarinemetarExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfBufr out = new Wxagw.GwsTileListOfBufr();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.marinemetarExtractplain(in, (Wxagw.GwsTileListOfBufr)out);
            }
        }, out);
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Wxagw.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Wxagw.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsWxagwStatus event in "wxagw" event stream. */
    public void testEvtDsWxagwStatus0() throws DlException, IOException {
        final Wxagw sWxagw = getWxagw();
        assertNotNull("Null Wxagw", sWxagw);
        startWxagw(sWxagw);

        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Wxagw.EvtDsWxagwStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Wxagw.EvtDsWxagwStatus.NAME, e.getName());
        assertTrue(e instanceof Wxagw.EvtDsWxagwStatus);

        Wxagw.EvtDsWxagwStatus event = (Wxagw.EvtDsWxagwStatus) e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsWxagwData event in "wxagw" event stream. */
    public void testEvtDsWxagwData0() throws DlException, IOException {
        final Wxagw sWxagw = getWxagw();
        assertNotNull("Null Wxagw", sWxagw);
        startWxagw(sWxagw);

        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Wxagw.EvtDsWxagwData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Wxagw.EvtDsWxagwData.NAME, e.getName());
        assertTrue(e instanceof Wxagw.EvtDsWxagwData);

        Wxagw.EvtDsWxagwData event = (Wxagw.EvtDsWxagwData) e;
        assertEquals("name", event.getData().name);
        assertEquals(Wxagw.GwsProductId.GWS_PROD_ID_NARM_CORE, event.getData().prod);
        assertEquals(200, event.getData().extProd.intValue());
        assertEquals(1, event.getData().tile.intValue());
        assertEquals(2, event.getData().tileCnt.intValue());
    }

    /* Test normal cloudtopExtract */
    public void testCloudtopExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.cloudtopExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_CLOUD_TOP_IMAGE);
    }

    /* Test cloudtopExtract with broken url. DlException expected */
    public void testCloudtopExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.cloudtopExtract(in, out);
            }
        });
    }

    /* Test normal cloudtopExtractraster */
    public void testCloudtopExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.cloudtopExtractraster(in, out);
            }
        });
    }

    /* Test broken cloudtopExtractraster */
    public void testCloudtopExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.cloudtopExtractraster(in, out);
            }
        });
    }

    /* Test normal cloudtopenhancedExtract */
    public void testCloudtopEnhancedExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.cloudtopenhancedExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_ENHANCED_CLOUD);
    }

    /* Test cloudtopenhancedExtract with broken url. DlException expected */
    public void testCloudtopEnhancedExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.cloudtopenhancedExtract(in, out);
            }
        });
    }

    /* Test normal cloudtopenhancedExtractraster */
    public void testCloudtopEnhancedExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.cloudtopenhancedExtractraster(in, out);
            }
        });
    }

    /* Test broken cloudtopenhancedExtractraster */
    public void testCloudtopEnhancedExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.cloudtopenhancedExtractraster(in, out);
            }
        });
    }

    /* Test normal echotopExtract */
    public void testEchotopExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.echotopExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_ECHO_TOP);
    }

    /* Test echotopExtract with broken url. DlException expected */
    public void testEchotopExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.echotopExtract(in, out);
            }
        });
    }

    /* Test normal echotopExtractraster */
    public void testEchotopExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.echotopExtractraster(in, out);
            }
        });
    }

    /* Test broken echotopExtractraster */
    public void testEchotopExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.echotopExtractraster(in, out);
            }
        });
    }

    /* Test normal lightningExtract */
    public void testLightningExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.lightningExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_LIGHTNING);
    }

    /* Test lightningExtract with broken url. DlException expected */
    public void testLightningExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.lightningExtract(in, out);
            }
        });
    }

    /* Test normal marinefcstExtract */
    public void testMarinefcstExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.marinefcstExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_MARINE_FCST);
    }

    /* Test marinefcstExtract with broken url. DlException expected */
    public void testMarinefcstExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.marinefcstExtract(in, out);
            }
        });
    }

    /* Test normal marinemetarExtract */
    public void testMarinemetarExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.marinemetarExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_MARINE_METAR);
    }

    /* Test marinemetarExtract with broken url. DlException expected */
    public void testMarinemetarExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.marinemetarExtract(in, out);
            }
        });
    }

    /* Test normal marineobsExtract */
    public void testMarineobsExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.marineobsExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_MARINE_OBS);
    }

    /* Test marineobsExtract with broken url. DlException expected */
    public void testMarineobsExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.marineobsExtract(in, out);
            }
        });
    }

    /* Test normal marinewarnExtract */
    public void testMarinewarnExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.marinewarnExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_MARINE_WARN);
    }

    /* Test marinewarnExtract with broken url. DlException expected */
    public void testMarinewarnExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.marinewarnExtract(in, out);
            }
        });
    }

    /* Test normal nccrExtract */
    public void testNccrExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nccrExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_CR_CORE);
    }

    /* Test nccrExtract with broken url. DlException expected */
    public void testNccrExractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.nccrExtract(in, out);
            }
        });
    }

    /* Test normal nccrExtractraster */
    public void testNccrExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.nccrExtractraster(in, out);
            }
        });
    }

    /* Test broken nccrExtractraster */
    public void testNccrExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.nccrExtractraster(in, out);
            }
        });
    }

    /* Test normal hfrbrefconusExtract */
    public void testHfrbrefconusExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.hfrbrefconusExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_HFR_BREF_CONUS);
    }

    /* Test hfrbrefconusExtract with broken url. DlException expected */
    public void testHfrbrefconusExractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.hfrbrefconusExtract(in, out);
            }
        });
    }

    /* Test normal hfrbrefconusExtractraster */
    public void testHfrbrefconusExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.hfrbrefconusExtractraster(in, out);
            }
        });
    }

    /* Test broken hfrbrefconusExtractraster */
    public void testHfrbrefconusExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.hfrbrefconusExtractraster(in, out);
            }
        });
    }


    /* Test normal hfrbrefoconusExtract */
    public void testHfrbrefoconusExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.hfrbrefoconusExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_HFR_BREF_OCONUS);
    }

    /* Test hfrbrefoconusExtract with broken url. DlException expected */
    public void testHfrbrefoconusExractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.hfrbrefoconusExtract(in, out);
            }
        });
    }

    /* Test normal hfrbrefoconusExtractraster */
    public void testHfrbrefoconusExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.hfrbrefoconusExtractraster(in, out);
            }
        });
    }

    /* Test broken hfrbrefoconusExtractraster */
    public void testHfrbrefoconusExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.hfrbrefoconusExtractraster(in, out);
            }
        });
    }

    /* Test normal frcref30Extract */
    public void testFrcref30Extract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.frcref30Extract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FR_CREF_30);
    }

    /* Test frcref30Extract with broken url. DlException expected */
    public void testFrcref30ExractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.frcref30Extract(in, out);
            }
        });
    }

    /* Test normal frcref30Extractraster */
    public void testFrcref30Extractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.frcref30Extractraster(in, out);
            }
        });
    }

    /* Test broken frcref30Extractraster */
    public void testFrcref30ExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.frcref30Extractraster(in, out);
            }
        });
    }

    /* Test normal frbref180coreExtract */
    public void testFrbref180coreExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.frbref180coreExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FR_BREF_180_CORE);
    }

    /* Test frbref180coreExtract with broken url. DlException expected */
    public void testFrbref180coreExractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.frbref180coreExtract(in, out);
            }
        });
    }

    /* Test normal frbref180coreExtractraster */
    public void testFrbref180coreExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.frbref180coreExtractraster(in, out);
            }
        });
    }

    /* Test broken frbref180coreExtractraster */
    public void testFrbref180coreExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.frbref180coreExtractraster(in, out);
            }
        });
    }

    /* Test normal frbref180noncoreExtract */
    public void testFrbref180noncoreExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.frbref180noncoreExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FR_BREF_180_NON_CORE);
    }

    /* Test frbref180noncoreExtract with broken url. DlException expected */
    public void testFrbref180noncoreExractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.frbref180noncoreExtract(in, out);
            }
        });
    }

    /* Test normal frbref180noncoreExtractraster */
    public void testFrbref180noncoreExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.frbref180noncoreExtractraster(in, out);
            }
        });
    }

    /* Test broken frbref180noncoreExtractraster */
    public void testFrbref180noncoreExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.frbref180noncoreExtractraster(in, out);
            }
        });
    }

    public void checkTfrData(Wxagw.GwsTileListOfTfr data) throws DlException {
        /* Check data object */
        assertNotNull("Null data[]", data.tfrs);
        assertEquals("Wrong array size", 1, data.tfrs.length);
        assertNotNull("Null element in array", data.tfrs[0]);

        Wxagw.GwsTfr tfr = data.tfrs[0];
        assertNotNull("Null id field", tfr.id);
        assertEquals("Wrong id", "id", tfr.id);
        assertNotNull("Null type field", tfr.type);
        assertEquals("Wrong type", Wxagw.GwsTfrType.GWS_TFR_TYPE_NUCLEAR, tfr.type);

        //Region:
        assertNotNull("Null data[]", tfr.regions);
        assertEquals("Wrong array size", 1, tfr.regions.length);
        assertNotNull("Null element in array", tfr.regions[0]);
        Wxagw.GwsTfrRegion r = tfr.regions[0];

        assertNotNull("Null shape field", r.shape);
        assertEquals("Wrong shape", Wxagw.GwsTfrRegionShape.GWS_TFR_REG_SHAPE_POLYGON, r.shape);
        assertNotNull("Null datum field", r.datum);
        assertEquals("Wrong datum", Wxagw.GwsTfrAltitudeDatum.GWS_TFR_ALTDATUM_AGL, r.datum);
        assertNotNull("Null upper field", r.upper);
        assertEquals("Wrong upper", 10, r.upper.intValue());

        //Time range:
        assertNotNull("Null data[]", r.times);
        assertEquals("Wrong array size", 1, r.times.length);
        assertNotNull("Null element in array", r.times[0]);
        Wxagw.GwsTfrTimeRange t = r.times[0];

        assertNotNull("Null start object", t.start);
        checkDate(t.start, 2017, 1, 2, 3, 4, -1);
        assertNotNull("Null end object", t.end);
        checkDate(t.end, 2017, 1, 2, 3, 4, -1);

        //Point:
        assertNotNull("Null data[]", r.points);
        assertEquals("Wrong array size", 1, r.points.length);
        assertNotNull("Null element in array", r.points[0]);
        Wxagw.Point p = r.points[0];

        assertNotNull("Null lat", p.lat);
        assertEquals("Wrong point lat", new Double(1.0), p.lat);
        assertNotNull("Null lon", p.lon);
        assertEquals("Wrong point lon", new Double(2.0), p.lon);

        //Text:
        assertNotNull("Null text field", tfr.text);
        assertEquals("Wrong text", "text", tfr.text);
    }

    /* Test normal tfrExtract */
    public void testTfrExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.tfrExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_TFR);
    }

    /* Test tfrExtract with broken url. DlException expected */
    public void testTfrExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.tfrExtract(in, out);
            }
        });
    }

    /* Test normal tfrExtractplain */
    public void testTfrExtractplain() throws DlException {
        Wxagw.GwsTileListOfTfr out = new Wxagw.GwsTileListOfTfr();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.tfrExtractplain(in, (Wxagw.GwsTileListOfTfr)out);
            }
        }, out);

        /* Check output object */
        checkTfrData(out);
    }

    /* Test tfrExtractplain with broken url. DlException expected */
    public void testTfrExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfTfr out = new Wxagw.GwsTileListOfTfr();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.tfrExtractplain(in, (Wxagw.GwsTileListOfTfr)out);
            }
        }, out);
    }

    /* Test normal hirestfrExtract */
    public void testHirestfrExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.hirestfrExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_HIRES_TFR);
    }

    /* Test hirestfrExtract with broken url. DlException expected */
    public void testHirestfrExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.hirestfrExtract(in, out);
            }
        });
    }

    /* Test normal hirestfrExtractplain */
    public void testHirestfrExtractplain() throws DlException {
        Wxagw.GwsTileListOfTfr out = new Wxagw.GwsTileListOfTfr();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.hirestfrExtractplain(in, (Wxagw.GwsTileListOfTfr)out);
            }
        }, out);

        /* Check output object */
        checkTfrData(out);
    }

    /* Test hirestfrExtractplain with broken url. DlException expected */
    public void testHirestfrExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfTfr out = new Wxagw.GwsTileListOfTfr();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.hirestfrExtractplain(in, (Wxagw.GwsTileListOfTfr)out);
            }
        }, out);
    }

    /* Test normal suaconusExtract */
    public void testSuaconusExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.suaconusExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_SUA_CONUS);
    }

    /* Test suaconusExtract with broken url. DlException expected */
    public void testSuaconusExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.suaconusExtract(in, out);
            }
        });
    }

    /* Test normal suaconusExtractplain */
    public void testSuaconusExtractplain() throws DlException {
        Wxagw.GwsTileListOfTfr out = new Wxagw.GwsTileListOfTfr();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.suaconusExtractplain(in, (Wxagw.GwsTileListOfTfr)out);
            }
        }, out);

        /* Check output object */
        checkTfrData(out);
    }

    /* Test suaconusExtractplain with broken url. DlException expected */
    public void testSuaconusExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfTfr out = new Wxagw.GwsTileListOfTfr();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.suaconusExtractplain(in, (Wxagw.GwsTileListOfTfr)out);
            }
        }, out);
    }

    /* Test normal sstatlanticExtract */
    public void testSstatlanticExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.sstatlanticExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_SST_HIRES_ATLANTIC);
    }

    /* Test sstatlanticExtract with broken url. DlException expected */
    public void testSstatlanticExractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.sstatlanticExtract(in, out);
            }
        });
    }

    /* Test normal sstatlanticExtractraster */
    public void testSstatlanticExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.sstatlanticExtractraster(in, out);
            }
        });
    }

    /* Test broken sstatlanticExtractraster */
    public void testSstatlanticExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.sstatlanticExtractraster(in, out);
            }
        });
    }

    /* Test normal sstpacificExtract */
    public void testSstpacificExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.sstpacificExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_SST_HIRES_PACIFIC);
    }

    /* Test sstpacificExtract with broken url. DlException expected */
    public void testSstpacificExractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.sstpacificExtract(in, out);
            }
        });
    }

    /* Test normal sstpacificExtractraster */
    public void testSstpacificExtractraster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.sstpacificExtractraster(in, out);
            }
        });
    }

    /* Test broken sstpacificExtractraster */
    public void testSstpacificExtractrasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.sstpacificExtractraster(in, out);
            }
        });
    }

    /* Test normal windsaloftExtract */
    public void testWindsaloftExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.windsaloftExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_WINDS_ALOFT);
    }

    /* Test windsaloftExtract with broken url. DlException expected */
    public void testWindsaloftExtractBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        in.name = "name";
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();

        try {
            Wxagw.SXMError err = s.windsaloftExtract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal windsaloftExtractplain */
    public void testWindsaloftExtractplain() throws DlException {
        Wxagw.GwsTileListOfGrid out = new Wxagw.GwsTileListOfGrid();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.windsaloftExtractplain(in, (Wxagw.GwsTileListOfGrid)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null data[]", out.grids);
        assertEquals("Wrong array size", 1, out.grids.length);
        assertNotNull("Null element in array", out.grids[0]);
        checkGrid(out.grids[0]);
    }

    /* Test windsaloftExtractplain with broken url. DlException expected */
    public void testWindsaloftExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfGrid out = new Wxagw.GwsTileListOfGrid();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.windsaloftExtractplain(in, (Wxagw.GwsTileListOfGrid)out);
            }
        }, out);
    }

    /* Test normal tempsaloftExtract */
    public void testTempsaloftExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.tempsaloftExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_TEMPS_ALOFT);
    }

    /* Test tempsaloftExtract with broken url. DlException expected */
    public void testTempsaloftExtractBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        in.name = "name";
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();

        try {
            Wxagw.SXMError err = s.tempsaloftExtract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal tempsaloftExtractplain */
    public void testTempsaloftExtractplain() throws DlException {
        Wxagw.GwsTileListOfGrid out = new Wxagw.GwsTileListOfGrid();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.tempsaloftExtractplain(in, (Wxagw.GwsTileListOfGrid)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null data[]", out.grids);
        assertEquals("Wrong array size", 1, out.grids.length);
        assertNotNull("Null element in array", out.grids[0]);
        checkGrid(out.grids[0]);
    }

    /* Test tempsaloftExtractplain with broken url. DlException expected */
    public void testTempsaloftExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfGrid out = new Wxagw.GwsTileListOfGrid();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.tempsaloftExtractplain(in, (Wxagw.GwsTileListOfGrid)out);
            }
        }, out);
    }

    /* Test normal cityfcstExtract */
    public void testCityfcstExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.cityfcstExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_CITY_FCST);
    }

    /* Test cityfcstExtract with broken url. DlException expected */
    public void testCityfcstExtractBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        in.name = "name";
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();

        try {
            Wxagw.SXMError err = s.cityfcstExtract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal cityfcstExtractplain */
    public void testCityfcstExtractplain() throws DlException {
        Wxagw.GwsTileListOfCity out = new Wxagw.GwsTileListOfCity();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.cityfcstExtractplain(in, (Wxagw.GwsTileListOfCity)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null data[]", out.cities);
        assertEquals("Wrong array size", 1, out.cities.length);
        assertNotNull("Null element in array", out.cities[0]);
        Wxagw.GwsCity city = out.cities[0];
        assertNotNull("Null name field", city.name);
        assertEquals("Wrong name", "name", city.name);
        assertNotNull("Null time1 field", city.time1);
        assertEquals("Wrong time1", "time1", city.time1);
        assertNotNull("Null phrase1 field", city.phrase1);
        assertEquals("Wrong phrase1", "phrase1", city.phrase1);

        assertNotNull("Null time2 field", city.time2);
        assertEquals("Wrong time2", "time2", city.time2);
        assertNotNull("Null phrase2 field", city.phrase2);
        assertEquals("Wrong phrase2", "phrase2", city.phrase2);

        assertNotNull("Null time3 field", city.time3);
        assertEquals("Wrong time3", "time3", city.time3);
        assertNotNull("Null phrase3 field", city.phrase3);
        assertEquals("Wrong phrase3", "phrase3", city.phrase3);
    }

    /* Test cityfcstExtractplain with broken url. DlException expected */
    public void testCityfcstExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfCity out = new Wxagw.GwsTileListOfCity();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.cityfcstExtractplain(in, (Wxagw.GwsTileListOfCity)out);
            }
        }, out);
    }

    /* Test normal conusmetarExtract */
    public void testConusmetarExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.conusmetarExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_CONUS_METAR);
    }

    /* Test conusmetarExtract with broken url. DlException expected */
    public void testConusmetarExtractBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        in.name = "name";
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();

        try {
            Wxagw.SXMError err = s.conusmetarExtract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal conusmetarExtractplain */
    public void testConusmetarExtractplain() throws DlException {
        Wxagw.GwsTileListOfMetar out = new Wxagw.GwsTileListOfMetar();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.conusmetarExtractplain(in, (Wxagw.GwsTileListOfMetar)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null data[]", out.metars);
        assertEquals("Wrong array size", 1, out.metars.length);
        assertNotNull("Null element in array", out.metars[0]);
        checkMetar(out.metars[0]);
    }

    /* Test conusmetarExtractplain with broken url. DlException expected */
    public void testConusmetarExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfMetar out = new Wxagw.GwsTileListOfMetar();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.conusmetarExtractplain(in, (Wxagw.GwsTileListOfMetar)out);
            }
        }, out);
    }

    /* Test normal oconusmetarExtract */
    public void testOconusmetarExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oconusmetarExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OCONUS_METAR);
    }

    /* Test oconusmetarExtract with broken url. DlException expected */
    public void testOconusmetarExtractBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        in.name = "name";
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();

        try {
            Wxagw.SXMError err = s.oconusmetarExtract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal oconusmetarExtractplain */
    public void testOconusmetarExtractplain() throws DlException {
        Wxagw.GwsTileListOfMetar out = new Wxagw.GwsTileListOfMetar();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.oconusmetarExtractplain(in, (Wxagw.GwsTileListOfMetar)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null data[]", out.metars);
        assertEquals("Wrong array size", 1, out.metars.length);
        assertNotNull("Null element in array", out.metars[0]);
        checkMetar(out.metars[0]);
    }

    /* Test oconusmetarExtractplain with broken url. DlException expected */
    public void testOconusmetarExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfMetar out = new Wxagw.GwsTileListOfMetar();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.oconusmetarExtractplain(in, (Wxagw.GwsTileListOfMetar)out);
            }
        }, out);
    }

    /* Test normal freezing0hExtract */
    public void testExtractFreezing0h() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.freezing0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_FREEZING_0H);
    }

    /* Test freezing0hExtract with broken url. DlException expected */
    public void testFreezing0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.freezing0hExtract(in, out);
            }
        });
    }

    /* Test normal freezing0hExtractplain */
    public void testFreezing0hExtractPlain() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.freezing0hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);

        /* Check output object */
        checkSfpXhData(out);
    }

    /* Test freezing0hExtractplain with broken url. DlException expected */
    public void testFreezing0hExtractPlainBroken() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.freezing0hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);
    }

    /* Test normal sv0hExtract */
    public void testExtractSv0h() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.sv0hExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_SV_0H);
    }

    /* Test sv0hExtract with broken url. DlException expected */
    public void testSv0hExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.sv0hExtract(in, out);
            }
        });
    }

    /* Test normal sv0hExtractplain */
    public void testSv0hExtractPlain() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.sv0hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);

        /* Check output object */
        checkSfpXhData(out);
    }

    /* Test sv0hExtractplain with broken url. DlException expected */
    public void testSv0hExtractPlainBroken() throws DlException {
        Wxagw.GwsTileListOfShapeSFP out = new Wxagw.GwsTileListOfShapeSFP();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.sv0hExtractplain(in, (Wxagw.GwsTileListOfShapeSFP)out);
            }
        }, out);
    }

    /* Test normal conustafExtract */
    public void testConustafExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.conustafExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_CONUS_TAF);
    }

    /* Test conustafExtract with broken url. DlException expected */
    public void testConustafExtractBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        in.name = "name";
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();

        try {
            Wxagw.SXMError err = s.conustafExtract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal conustafExtractplain */
    public void testConustafExtractplain() throws DlException {
        Wxagw.GwsTileListOfTaf out = new Wxagw.GwsTileListOfTaf();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.conustafExtractplain(in, (Wxagw.GwsTileListOfTaf)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null data[]", out.tafs);
        assertEquals("Wrong array size", 1, out.tafs.length);
        assertNotNull("Null element in array", out.tafs[0]);
        checkTaf(out.tafs[0]);
    }

    /* Test conustafExtractplain with broken url. DlException expected */
    public void testConustafExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfTaf out = new Wxagw.GwsTileListOfTaf();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.conustafExtractplain(in, (Wxagw.GwsTileListOfTaf)out);
            }
        }, out);
    }

    /* Test normal oconustafExtract */
    public void testOconustafExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.oconustafExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_OCONUS_TAF);
    }

    /* Test oconustafExtract with broken url. DlException expected */
    public void testOconustafExtractBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        in.name = "name";
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();

        try {
            Wxagw.SXMError err = s.oconustafExtract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal oconustafExtractplain */
    public void testOconustafExtractplain() throws DlException {
        Wxagw.GwsTileListOfTaf out = new Wxagw.GwsTileListOfTaf();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.oconustafExtractplain(in, (Wxagw.GwsTileListOfTaf)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null data[]", out.tafs);
        assertEquals("Wrong array size", 1, out.tafs.length);
        assertNotNull("Null element in array", out.tafs[0]);
        checkTaf(out.tafs[0]);
    }

    /* Test oconustafExtractplain with broken url. DlException expected */
    public void testOconustafExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfTaf out = new Wxagw.GwsTileListOfTaf();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.oconustafExtractplain(in, (Wxagw.GwsTileListOfTaf)out);
            }
        }, out);
    }

    /* Test normal gtgExtract */
    public void testGtgExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.gtgExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_GTG);
    }

    /* Test gtgExtract with broken url. DlException expected */
    public void testGtgExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.gtgExtract(in, out);
            }
        });
    }

    /* Test normal gtgExtractraster */
    public void testGtgExtractRaster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.gtgExtractraster(in, out);
            }
        });
    }

    /* Test gtgExtractraster with broken url. DlException expected */
    public void testGtgExtractRasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.gtgExtractraster(in, out);
            }
        });
    }

    /* Test normal icingExtract */
    public void testIcingExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.icingExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_ICING);
    }

    /* Test icingExtract with broken url. DlException expected */
    public void testIcingExtractBroken() throws DlException {
        generalTestExtractMetadataBroken(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.icingExtract(in, out);
            }
        });
    }

    /* Test normal icingExtractraster */
    public void testIcingExtractRaster() throws DlException {
        generalTestExtractRaster(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out) throws DlException {
                return s.icingExtractraster(in, out);
            }
        });
    }

    /* Test icingExtractraster with broken url. DlException expected */
    public void testIcingExtractRasterBroken() throws DlException {
        generalTestExtractRasterBroken(new ExtractRasterTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Binary out)
                    throws DlException {
                return s.icingExtractraster(in, out);
            }
        });
    }

    /* Test normal radarcoverageExtract */
    public void testRadarcoverageExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.radarcoverageExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_RADAR_COVERAGE);
    }

    /* Test radarcoverageExtract with broken url. DlException expected */
    public void testRadarcoverageExtractBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        in.name = "name";
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();

        try {
            Wxagw.SXMError err = s.radarcoverageExtract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal radarcoverageExtractplain */
    public void testRadarcoverageExtractplain() throws DlException {
        Wxagw.GwsTileListOfRadarSiteStatus out = new Wxagw.GwsTileListOfRadarSiteStatus();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.radarcoverageExtractplain(in, (Wxagw.GwsTileListOfRadarSiteStatus)out);
            }
        }, out);

        /* Check output object */
        assertNotNull("Null data[]", out.records);
        assertEquals("Wrong array size", 1, out.records.length);
        assertNotNull("Null element in array", out.records[0]);
        Wxagw.GwsRadarSiteStatus object = out.records[0];
        assertNotNull(object.siteId);
        assertEquals("Wrong siteId", "SITE ID", object.siteId);

        assertNotNull(object.status);
        assertTrue("Wrong status",  object.status);
    }

    /* Test radarcoverageExtractplain with broken url. DlException expected */
    public void testRadarcoverageExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfRadarSiteStatus out = new Wxagw.GwsTileListOfRadarSiteStatus();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.radarcoverageExtractplain(in, (Wxagw.GwsTileListOfRadarSiteStatus)out);
            }
        }, out);
    }

    /* Test normal stationlistExtract */
    public void testStationlistExtract() throws DlException {
        generalTestExtractMetadata(new ExtractMetadataTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractParam in, Wxagw.GwsTileMetadataExtractResult out)
                    throws DlException {
                return s.stationlistExtract(in, out);
            }
        }, Wxagw.GwsProductId.GWS_PROD_ID_STATION_LIST);
    }

    /* Test stationlistExtract with broken url. DlException expected */
    public void testStationlistExtractBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractParam in = new Wxagw.GwsExtractParam();
        in.name = "name";
        Wxagw.GwsTileMetadataExtractResult out = new Wxagw.GwsTileMetadataExtractResult();

        try {
            Wxagw.SXMError err = s.stationlistExtract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal stationlistExtractplain */
    public void testStationlistExtractplain() throws DlException {
        Wxagw.GwsTileListOfStation out = new Wxagw.GwsTileListOfStation();

        generalTestExtractPlain(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out) throws DlException {
                return s.stationlistExtractplain(in, (Wxagw.GwsTileListOfStation)out);
            }
        }, out);

        /* Check output object */
        checkStationListData(out);
    }

    /* Test stationlistExtractplain with broken url. DlException expected */
    public void testStationlistExtractplainBroken() throws DlException {
        Wxagw.GwsTileListOfStation out = new Wxagw.GwsTileListOfStation();

        generalTestExtractPlainBroken(new ExtractPlainTestRunner() {
            public Wxagw.SXMError run(Wxagw s, Wxagw.GwsExtractTileParam in, Object out)
                    throws DlException {
                return s.stationlistExtractplain(in, (Wxagw.GwsTileListOfStation)out);
            }
        }, out);
    }

    /* Test normal extract */
    public void testExtract() throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractProductHeaderParam in = new Wxagw.GwsExtractProductHeaderParam();
        Wxagw.GwsProductHeader out = new Wxagw.GwsProductHeader();

        // Check for empty input param
        in.name = null;
        in.tile = 1;
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, s.extract(in, out));

        // Check for empty output param
        in.name = "reqName";
        in.tile = 1;
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, s.extract(in, null));

        // Check for invalid name
        in.name = "invalid";
        in.tile = 1;
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_INVAL, s.extract(in, out));

        // Check for invalid tile
        in.name = "reqName";
        in.tile = 99;
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_INVAL, s.extract(in, out));

        // Check for valid params
        in.name = "reqName";
        in.tile = 1;
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, s.extract(in, out));

        assertNotNull("Null header", out.header);
        Wxagw.GwsHeader h = out.header;
        assertEquals("Wrong id", Wxagw.GwsProductId.GWS_PROD_ID_NARM_CORE, h.id);
        assertNotNull("Null tile_index", h.tile_index);
        assertEquals("Wrong tile_index", new Integer(1), h.tile_index);
        assertNotNull("Null tile_count", h.tile_count);
        assertEquals("Wrong tile_count", new Integer(2), h.tile_count);
        assertNotNull("Null cropped", h.cropped);
        assertEquals("Wrong cropped", new Boolean(false), h.cropped);
        assertNotNull("Null type", h.type);
        assertEquals("Wrong type", Wxagw.ProductType.PRODUCT_TYPE_RASTER, h.type);
        assertNotNull("Null issue", h.issue);
        assertEquals("Wrong issue", new Integer(3), h.issue);
        assertNotNull("Null valid", h.valid);
        assertEquals("Wrong valid", new Integer(4), h.valid);

        assertNotNull("Null mbr", h.mbr);
        assertNotNull("Null ll", h.mbr.ll);
        assertNotNull("Null ur", h.mbr.ur);
        Wxagw.MBR mbr = h.mbr;
        assertNotNull("Null lon", mbr.ll.lon);
        assertEquals("Wrong ll.lon", new Double(1.0), mbr.ll.lon);
        assertNotNull("Null lon", mbr.ll.lon);
        assertEquals("Wrong ll.lat", new Double(2.0), mbr.ll.lat);
        assertNotNull("Null lon", mbr.ur.lon);
        assertEquals("Wrong ur.lon", new Double(3.0), mbr.ur.lon);
        assertNotNull("Null lat", mbr.ur.lat);
        assertEquals("Wrong ur.lat", new Double(4.0), mbr.ur.lat);

        assertNotNull("Null raster", out.raster);
        Wxagw.GwsRaster r = out.raster;
        assertNotNull("Null depth", r.depth);
        assertEquals("Wrong depth", new Integer(1), r.depth);
        assertNotNull("Null planes", r.planes);
        assertEquals("Wrong planes", new Integer(2), r.planes);
        assertNotNull("Null nrows", r.nrows);
        assertEquals("Wrong nrows", new Integer(3), r.nrows);
        assertNotNull("Null ncols", r.ncols);
        assertEquals("Wrong ncols", new Integer(4), r.ncols);
        assertNotNull("Null size", r.size);
        assertEquals("Wrong size", new Integer(5), r.size);
        assertNotNull("Null prec", r.prec);
        assertEquals("Wrong prec size", 1, r.prec.length);
        assertEquals("Wrong prec val", 1, r.prec[0]);
        assertNotNull("Null off", r.prec);
        assertEquals("Wrong off size", 1, r.off.length);
        assertEquals("Wrong off val", 1, r.off[0]);
    }

    /* Test extract with broken url. DlException expected */
    public void testExtractBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractProductHeaderParam in = new Wxagw.GwsExtractProductHeaderParam();
        Wxagw.GwsProductHeader out = new Wxagw.GwsProductHeader();
        in.name = "reqName";
        in.tile = 1;

        try {
            Wxagw.SXMError err = s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extract data */
    public void testExtractData() throws DlException {
        Wxagw s = getWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractRawDataParam in = new Wxagw.GwsExtractRawDataParam();
        Binary out = new Binary();

        // Check for empty input param
        in.name = null;
        in.tile = 1;
        in.issue = 1;
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, s.extractData(in, out));

        // Check for empty output param
        in.name = "reqName";
        in.tile = 1;
        in.issue = 2;
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_PARAM, s.extractData(in, null));

        // Check for invalid name
        in.name = "invalid";
        in.tile = 1;
        in.issue = 2;
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_INVAL, s.extractData(in, out));

        // Check for invalid tile
        in.name = "reqName";
        in.tile = 99;
        in.issue = 2;
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_INVAL, s.extractData(in, out));

        // Check for valid params
        in.name = "reqName";
        in.tile = 1;
        in.issue = 2;
        assertEquals("Wrong error code", Wxagw.SXMError.SXM_ERR_OK, s.extractData(in, out));
        assertTrue("Wrong data from input stream", checkBinary(out.getInputStream(), (byte) 1));
    }

    /* Test extract data with broken url. DlException expected */
    public void testExtractDataBroken() throws DlException {
        Wxagw s = getBrokenWxagw();
        assertNotNull("Null Wxagw", s);

        Wxagw.GwsExtractRawDataParam in = new Wxagw.GwsExtractRawDataParam();
        Binary out = new Binary();
        in.name = "reqName";
        in.tile = 1;
        in.issue = 2;
        try {
            Wxagw.SXMError err = s.extractData(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
}
