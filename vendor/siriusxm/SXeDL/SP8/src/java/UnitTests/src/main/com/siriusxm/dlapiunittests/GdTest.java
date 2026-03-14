
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Gd;
import com.sxm.sxedl.Binary;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class GdTest extends DlTestCase {

    private void startGd(Gd s) throws DlException {
        assertNotNull("Null Gd", s);
        Gd.DataServiceStartParams in = new Gd.DataServiceStartParams();
        in.dbgLvl = 1;
        Gd.SXMError err = s.start(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Gd.SERVICE_NAME, Gd.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Gd s = getGd();
        assertNotNull("Null Gd", s);
        startGd(s);
    }

    /* Test normal get version */
    public void testVersion() throws DlException {
        Gd s = getGd();
        assertNotNull("Null Gd", s);

        Gd.Version out = new Gd.Version();

        // null out
        Gd.SXMError err = s.version(null);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_FAULT, err);
        
        // normal out
        err = s.version(out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null version", out.version);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        Gd s = getBrokenGd();
        assertNotNull("Null Gd", s);

        Gd.Version out = new Gd.Version();

        try {
            Gd.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        Gd s = getGd();
        assertNotNull("Null Gd", s);

        Gd.DebugLevel out = new Gd.DebugLevel();

        // null out
        Gd.SXMError err = s.getDebugLevel(null);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_FAULT, err);
        
        // normal out
        err = s.getDebugLevel(out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null level", out.level);
        assertEquals("Wrong level", out.level, 1); 
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        Gd s = getBrokenGd();
        assertNotNull("Null Gd", s);

        Gd.DebugLevel out = new Gd.DebugLevel();

        try {
            Gd.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        Gd s = getGd();
        assertNotNull("Null Gd", s);

        Gd.DebugLevel in = new Gd.DebugLevel();

        // null in
        Gd.SXMError err = s.setDebugLevel(null);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        /* Test normal set debug level with empty parameters */
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        /* Test normal set debug level with valid parameters */
        in.level = 1;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);

    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        Gd s = getBrokenGd();
        assertNotNull("Null Gd", s);

        Gd.DebugLevel in = new Gd.DebugLevel();

        try {
            Gd.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        Gd s = getGd();
        assertNotNull("Null Gd", s);

        Gd.Status out = new Gd.Status();

        // null out
        Gd.SXMError err = s.status(null);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_FAULT, err);
        
        // normal out
        err = s.status(out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        Gd s = getBrokenGd();
        assertNotNull("Null Gd", s);

        Gd.Status out = new Gd.Status();

        try {
            Gd.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        Gd s = getGd();
        assertNotNull("Null Gd", s);

        Gd.GdRequestParam in = new Gd.GdRequestParam();
        
        // null in
        Gd.SXMError err = s.request(null);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        // empty params
        err = s.request(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        // invalid name
        in.name = "invalid";
        in.type = Gd.GdDataType.SXM_GD_XMAPP_DATA_TYPE;
        in.dsi = 1;
        in.maxau = 2;
        in.count = 3;
        err = s.request(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_ERROR, err);
        
        // invalid dsi
        in.name = "test";
        in.type = Gd.GdDataType.SXM_GD_XMAPP_DATA_TYPE;
        in.dsi = -1;
        in.maxau = 2;
        in.count = 3;
        err = s.request(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_INVAL, err);
        
        // invalid maxau
        in.name = "test";
        in.type = Gd.GdDataType.SXM_GD_XMAPP_DATA_TYPE;
        in.dsi = 1;
        in.maxau = -1;
        in.count = 3;
        err = s.request(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_INVAL, err);
        
        // invalid count
        in.name = "test";
        in.type = Gd.GdDataType.SXM_GD_XMAPP_DATA_TYPE;
        in.dsi = 1;
        in.maxau = 2;
        in.count = -1;
        err = s.request(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_INVAL, err);
        
        // valid params
        in.name = "test";
        in.type = Gd.GdDataType.SXM_GD_XMAPP_DATA_TYPE;
        in.dsi = 1;
        in.maxau = 2;
        in.count = 3;
        err = s.request(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        Gd s = getBrokenGd();
        assertNotNull("Null Gd", s);

        try {
            Gd.GdRequestParam in = new Gd.GdRequestParam();
            Gd.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal modify */
    public void testModify() throws DlException {
        Gd s = getGd();
        assertNotNull("Null Gd", s);

        Gd.GdModifyParam in = new Gd.GdModifyParam();
        
        // null in
        Gd.SXMError err = s.modify(null);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        // empty params
        err = s.modify(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        // invalid name
        in.name = "invalid";
        err = s.modify(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_NOENT, err);
        
        // null dmis - clear filters
        in.name = "test";
        err = s.modify(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
        
        // empty dmis - clear filters
        in.name = "test";
        in.dmis = new int[0];
        err = s.modify(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
        
        // invalid dmis value
        in.name = "test";
        in.dmis = new int[1];
        in.dmis[0] = -1;
        err = s.modify(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_INVAL, err);
        
        // valid params
        in.name = "test";
        in.dmis = new int[2];
        in.dmis[0] = 1;
        in.dmis[1] = 2;
        err = s.modify(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
    }

    /* Test modify with broken url. DlException expected */
    public void testModifyBroken() throws DlException {
        Gd s = getBrokenGd();
        assertNotNull("Null Gd", s);

        try {
            Gd.GdModifyParam in = new Gd.GdModifyParam();
            Gd.SXMError err = s.modify(in);
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal getDmis */
    public void testGetDmis() throws DlException {
        Gd s = getGd();
        assertNotNull("Null Gd", s);

        Gd.GdGetDmisParam in = new Gd.GdGetDmisParam();
        Gd.GdDmis out = new Gd.GdDmis();
        
        // empty params
        Gd.SXMError err = s.getDmis(in, out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        // null out
        err = s.getDmis(in, null);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);

        // null in
        err = s.getDmis(null, out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        // invalid name
        in.name = "invalid";
        err = s.getDmis(in, out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_NOENT, err);
        
        // valid params
        in.name = "test";
        err = s.getDmis(in, out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null dmis", out.dmis);
        assertEquals("Wrong length", 1, out.dmis.length);
        assertEquals("Wrong value", 1, out.dmis[0]);

    }

    /* Test getDmis with broken url. DlException expected */
    public void testGetDmisBroken() throws DlException {
        Gd s = getBrokenGd();
        assertNotNull("Null Gd", s);

        Gd.GdGetDmisParam in = new Gd.GdGetDmisParam();
        Gd.GdDmis out = new Gd.GdDmis();

        try {
            Gd.SXMError err = s.getDmis(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extract */
    public void testExtract() throws DlException {
        Gd s = getGd();
        assertNotNull("Null Gd", s);

        Gd.GdExtractParam in = new Gd.GdExtractParam();
        Binary out = new Binary();

        // Check for empty params
        Gd.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        // Check for null out
        err = s.extract(in, null);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        // Check for null out
        err = s.extract(null, out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        // Check for invalid name
        in.name = "invalid";
        err = s.extract(in, out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_NOENT, err);

        // Check for valid params
        in.name = "test";
        err = s.extract(in, out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
        assertTrue("Wrong data from input stream", checkBinary(out.getInputStream(), (byte) 1));
        
        // Check for valid params - skip payload
        in.name = "test";
        in.skipCurrentPayload = true;
        err = s.extract(in, out);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
    }

    /* Test extract with broken url. DlException expected */
    public void testExtractBroken() throws DlException {
        Gd s = getBrokenGd();
        assertNotNull("Null Gd", s);

        Gd.GdExtractParam in = new Gd.GdExtractParam();
        Binary out = new Binary();

        try {
            Gd.SXMError err = s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal remove */
    public void testRemove() throws DlException {
        Gd s = getGd();
        assertNotNull("Null Gd", s);
        
        Gd.GdRemoveParam in = new Gd.GdRemoveParam();
        
        // null in
        Gd.SXMError err = s.remove(null);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        // empty params
        err = s.remove(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_PARAM, err);
        
        // invalid name
        in.name = "invalid";
        err = s.remove(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_NOENT, err);
        
        // valid params
        in.name = "test";
        err = s.remove(in);
        assertEquals("Wrong error code", Gd.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemoveBroken() throws DlException {
        Gd s = getBrokenGd();
        assertNotNull("Null Gd", s);

        try {
            Gd.GdRemoveParam in = new Gd.GdRemoveParam();
            Gd.SXMError err = s.remove(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Gd.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Gd.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsGdStatus event in "gd" event stream. */
    public void testEvtDsGdStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Gd.EvtDsGdStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Gd.EvtDsGdStatus.NAME, e.getName());
        assertTrue(e instanceof Gd.EvtDsGdStatus);

        Gd.EvtDsGdStatus event = (Gd.EvtDsGdStatus)e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsGdNotification event in "gd" event stream. */
    public void testEvtDsGdNotification0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Gd.EvtDsGdNotification.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Gd.EvtDsGdNotification.NAME, e.getName());
        assertTrue(e instanceof Gd.EvtDsGdNotification);

        Gd.EvtDsGdNotification event = (Gd.EvtDsGdNotification)e;

        assertEquals("name", event.getData().name);
        assertEquals(3, event.getData().type);
        assertEquals(4, event.getData().param1);
        assertEquals(5, event.getData().param2);
    }
}
