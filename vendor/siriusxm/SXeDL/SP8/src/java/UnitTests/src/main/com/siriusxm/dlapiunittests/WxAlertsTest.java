package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Wxalerts;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class WxAlertsTest extends DlTestCase {

    private Wxalerts.MBR getValidMBR() {
        Wxalerts.MBR mbr = new Wxalerts.MBR();
        mbr.ll = new Wxalerts.Point();
        mbr.ll.lat = 20.0;
        mbr.ll.lon = -130.0;
        mbr.ur = new Wxalerts.Point();
        mbr.ur.lat = 50.0;
        mbr.ur.lon = -60.0;
        return mbr;
    }

    private static void checkTime(Wxalerts.Time time) {
        assertEquals("Wrong day", 15, time.day);
        assertEquals("Wrong hour", 10, time.hour);
        assertEquals("Wrong min", 11, time.min);
        assertEquals("Wrong mon", 1, time.mon);
        assertEquals("Wrong year", 2018, time.year);
}
    private void startWxalerts(Wxalerts s) throws DlException {
        assertNotNull("Null Wxalerts", s);
        Wxalerts.DataServiceStartParams in = new Wxalerts.DataServiceStartParams();
        Wxalerts.SXMError err = s.start(in);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Wxalerts.SERVICE_NAME, Wxalerts.EVENTS);
    }


    /* Test startService */
    public void testStartService() throws DlException {
        Wxalerts s = getWxAlerts();
        assertNotNull("Null Wxalerts", s);
        startWxalerts(s);
    }
    
    /* Test get version */
    public void testVersion() throws DlException {
        Wxalerts s = getWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.Version out = new Wxalerts.Version();

        Wxalerts.SXMError err = s.version(out);
        assertEquals("Wrong version value", 1, out.version);
    }
    
    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        Wxalerts s = getBrokenWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.Version out = new Wxalerts.Version();

        try {
            Wxalerts.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test get debug level */
    public void testGetDebugLevel() throws DlException {
        Wxalerts s = getWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.DebugLevel out = new Wxalerts.DebugLevel();

        Wxalerts.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_OK, err);
    }
    
    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        Wxalerts s = getBrokenWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.DebugLevel out = new Wxalerts.DebugLevel();

        try {
            Wxalerts.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        Wxalerts s = getWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.DebugLevel in = new Wxalerts.DebugLevel();
        
        /* Test normal set debug level with valid parameters */
        in.level = 1;
        Wxalerts.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_OK, err);
        
        /* Test normal set debug level with invalid parameters */
        in.level = 5;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_PARAM, err);
    }
    
    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        Wxalerts s = getBrokenWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.DebugLevel in = new Wxalerts.DebugLevel();
        in.level = 1;
        try {
            Wxalerts.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test get status */
    public void testStatus() throws DlException {
        Wxalerts s = getWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.Status out = new Wxalerts.Status();

        Wxalerts.SXMError err = s.status(out);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 1, out.substate.value());
    }
    
    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        Wxalerts s = getBrokenWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.Status out = new Wxalerts.Status();

        try {
            Wxalerts.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        Wxalerts s = getWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.WxAlertsRequestParam in = new Wxalerts.WxAlertsRequestParam();
        
        /* Test request if missed mbr required field */
        in.mbr = null;
        Wxalerts.SXMError err = s.request(in);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_PARAM, err);

        /* Test normal request with valid parameters */
        in.mbr = getValidMBR();
        err = s.request(in);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_OK, err);

        /* Test normal request with invalid parameters (invalid mbr) */
        in.mbr.ll.lon = 0;
        err = s.request(in);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_PARAM, err);

    }
    
    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        Wxalerts s = getBrokenWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.WxAlertsRequestParam in = new Wxalerts.WxAlertsRequestParam();
        in.mbr = getValidMBR();

        try {
            Wxalerts.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal modify */
    public void testModify() throws DlException {
        Wxalerts s = getWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.WxAlertsModifyParam in = new Wxalerts.WxAlertsModifyParam();
        
        /* Test modify if missed mbr required field */
        in.mbr = null;
        Wxalerts.SXMError err = s.modify(in);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_PARAM, err);

        /* Test normal modify with valid parameters */
        in.mbr = getValidMBR();
        err = s.modify(in);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_OK, err);
        
        /* Test normal modify with invalid parameters (invalid mbr) */
        in.mbr.ll.lon = 0;
        err = s.modify(in);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_PARAM, err);
    }
    
    /* Test modify with broken url. DlException expected */
    public void testModifyBroken() throws DlException {
        Wxalerts s = getBrokenWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.WxAlertsModifyParam in = new Wxalerts.WxAlertsModifyParam();
        in.mbr = getValidMBR();
        
        try {
            Wxalerts.SXMError err = s.modify(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extract */
    public void testExtract() throws DlException {
        Wxalerts s = getWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.WxAlertsExtractParam in = new Wxalerts.WxAlertsExtractParam();
        Wxalerts.WxAlertsExtractResult out = new Wxalerts.WxAlertsExtractResult();

        Wxalerts.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);
        
        Wxalerts.WxAlertObject obj = out.data[0];
        
        assertEquals("Wrong state", new Integer(1), obj.state);
        assertEquals("Wrong text", "text", obj.text);
        assertNotNull("Null time", obj.start_time);
        checkTime(obj.start_time);
        assertNotNull("Null time", obj.end_time);
        checkTime(obj.end_time);
        assertEquals("Wrong priority", new Integer(1), obj.priority);
        assertEquals("Wrong signature", new Integer(13), obj.signature);
        assertEquals("Wrong language", Wxalerts.WxAlertsLanguageEnum.SXM_WXALERTS_MSG_LANG_ENGLISH, obj.language);
        
        Wxalerts.WxAlertLocation[] locations = obj.locations;
        assertNotNull("Null locations[]", locations);
        assertEquals("Wrong array size", 1, locations.length);
        Wxalerts.WxAlertLocation l = locations[0];
        assertEquals("Wrong extref", "extref", l.extref);
        assertEquals("Wrong exttype", "exttype", l.exttype);
        assertEquals("Wrong locid", new Integer(1), l.locid);
        assertEquals("Wrong state", new Integer(1), l.state);
        assertEquals("Wrong type", Wxalerts.WxAlertLocationTypeEnum.SXM_WXALERTS_LOC_TYPE_STATE, l.type);
        assertEquals("Wrong text", "text", l.text);
        assertNotNull("Null points[]", l.points);
        assertEquals("Wrong array size", 1, l.points.length);
        assertEquals("Wrong lat", 1.0, l.points[0].lat);
        assertEquals("Wrong lon", 1.0, l.points[0].lon);
        
    
        Wxalerts.WxAlertPolygon[] polygons = obj.polygons;
        assertNotNull("Null polygons[]", polygons);
        assertEquals("Wrong array size", 1, polygons.length);
        Wxalerts.WxAlertPolygon p = obj.polygons[0];
        assertNotNull("Null points[]", p.points);
        assertEquals("Wrong array size", 1, p.points.length);
        assertEquals("Wrong lat", 1.0, p.points[0].lat);
        assertEquals("Wrong lon", 1.0, p.points[0].lon);
        
        Wxalerts.WxAlertType[] alerts = obj.alerts;
        assertNotNull("Null alerts[]", alerts);
        assertEquals("Wrong array size", 1, alerts.length);
        Wxalerts.WxAlertType a = obj.alerts[0];
        assertEquals("Wrong extref", "extref", a.extref);
        assertEquals("Wrong text", "text", a.text);
        assertEquals("Wrong code", new Integer(1), a.code);
        assertEquals("Wrong priority", new Integer(1), a.priority);
        
    }
    
    /* Test extract with broken url. DlException expected */
    public void testExtractBroken() throws DlException {
        Wxalerts s = getBrokenWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.WxAlertsExtractParam in = new Wxalerts.WxAlertsExtractParam();
        Wxalerts.WxAlertsExtractResult out = new Wxalerts.WxAlertsExtractResult();

        try {
            Wxalerts.SXMError err = s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal remove */
    public void testRemove() throws DlException {
        Wxalerts s = getWxAlerts();
        assertNotNull("Null WxAlerts", s);

        Wxalerts.SXMError err = s.remove();
        assertEquals("Wrong error code", Wxalerts.SXMError.SXM_ERR_OK, err);
    }
    
    /* Test remove with broken url. DlException expected */
    public void testRemoveBroken() throws DlException {
        Wxalerts s = getBrokenWxAlerts();
        assertNotNull("Null WxAlerts", s);

        try {
            Wxalerts.SXMError err = s.remove();
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Wxalerts.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Wxalerts.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsWxalertsStatus event in "wxalerts" event stream. */
    public void testEvtDsWxalertsStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();

        SxmEvent e = fetchEvent(s, Wxalerts.EvtDsWxalertsStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Wxalerts.EvtDsWxalertsStatus.NAME, e.getName());
        assertTrue(e instanceof Wxalerts.EvtDsWxalertsStatus);

        Wxalerts.EvtDsWxalertsStatus event = (Wxalerts.EvtDsWxalertsStatus)e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsWxalertsData event in "wxalerts" event stream. */
    public void testEvtDsWxalertsData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Wxalerts.EvtDsWxalertsData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Wxalerts.EvtDsWxalertsData.NAME, e.getName());
        assertTrue(e instanceof Wxalerts.EvtDsWxalertsData);

        Wxalerts.EvtDsWxalertsData event = (Wxalerts.EvtDsWxalertsData)e;

        assertTrue(event.getData().isMarine);
        assertEquals(3, event.getData().state.intValue());
        assertEquals(Wxalerts.WxAlertsStateActionEnum.SXM_WXALERTS_MODIFIED, event.getData().action);
    }
}
