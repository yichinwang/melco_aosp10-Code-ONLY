package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.V2vCrl;
import com.sxm.sxedl.Binary;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class V2vCrlTest extends DlTestCase {

    private void startV2vCrl(V2vCrl s) throws DlException {
        assertNotNull("Null V2vCrl", s);
        V2vCrl.DataServiceStartParams in = new V2vCrl.DataServiceStartParams();
        in.dbgLvl = 1;
        V2vCrl.SXMError err = s.start(in);
        assertEquals("Wrong error code", V2vCrl.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(V2vCrl.SERVICE_NAME, V2vCrl.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        V2vCrl s = getV2vCrl();
        assertNotNull("Null Sport", s);
        startV2vCrl(s);
    }
    
    /* Test normal request with valid parameters */
    public void testRequest0() throws DlException {
        V2vCrl s = getV2vCrl();
        assertNotNull("Null V2vCrl", s);

        V2vCrl.V2vCrlRequestParam in = new V2vCrl.V2vCrlRequestParam();
        V2vCrl.SXMError err = s.request(in);
        assertEquals("Wrong error code", V2vCrl.SXMError.SXM_ERR_OK, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequest1() throws DlException {
        V2vCrl s = getBrokenV2vCrl();
        assertNotNull("Null V2vCrl", s);

        V2vCrl.V2vCrlRequestParam in = new V2vCrl.V2vCrlRequestParam();

        try {
            V2vCrl.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal remove */
    public void testRemove0() throws DlException {
        V2vCrl s = getV2vCrl();
        assertNotNull("Null V2vCrl", s);
        V2vCrl.SXMError err = s.remove();
        assertEquals("Wrong error code", V2vCrl.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemove1() throws DlException {
        V2vCrl s = getBrokenV2vCrl();
        assertNotNull("Null V2vCrl", s);
        try {
            V2vCrl.SXMError err = s.remove();
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test get status */
    public void testStatus0() throws DlException {
        V2vCrl s = getV2vCrl();
        assertNotNull("Null V2vCrl", s);

        V2vCrl.Status out = new V2vCrl.Status();

        V2vCrl.SXMError err = s.status(out);
        assertEquals("Wrong error code", V2vCrl.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatus1() throws DlException {
        V2vCrl s = getBrokenV2vCrl();
        assertNotNull("Null V2vCrl", s);

        V2vCrl.Status out = new V2vCrl.Status();

        try {
            V2vCrl.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test get version */
    public void testVersion0() throws DlException {
        V2vCrl s = getV2vCrl();
        assertNotNull("Null V2vCrl", s);

        V2vCrl.Version out = new V2vCrl.Version();

        V2vCrl.SXMError err = s.version(out);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersion1() throws DlException {
        V2vCrl s = getBrokenV2vCrl();
        assertNotNull("Null V2vCrl", s);

        V2vCrl.Version out = new V2vCrl.Version();

        try {
            V2vCrl.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test get debug level */
    public void testGetDebug0() throws DlException {
        V2vCrl s = getV2vCrl();
        assertNotNull("Null V2vCrl", s);

        V2vCrl.DebugLevel out = new V2vCrl.DebugLevel();

        V2vCrl.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", V2vCrl.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong level", out.level, 1);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebug1() throws DlException {
        V2vCrl s = getBrokenV2vCrl();
        assertNotNull("Null V2vCrl", s);

        V2vCrl.DebugLevel out = new V2vCrl.DebugLevel();

        try {
            V2vCrl.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level with valid parameters */
    public void testSetDebug0() throws DlException {
        V2vCrl s = getV2vCrl();
        assertNotNull("Null V2vCrl", s);
        V2vCrl.DebugLevel db = new V2vCrl.DebugLevel();
        db.level = 1;
        V2vCrl.SXMError err = s.setDebugLevel(db);
        assertEquals("Wrong error code", V2vCrl.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal set debug level without required parameters */
    public void testSetDebug1() throws DlException {
        V2vCrl s = getV2vCrl();
        assertNotNull("Null V2vCrl", s);
        V2vCrl.SXMError err = s.setDebugLevel(null);
        assertEquals("Wrong error code", V2vCrl.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebug2() throws DlException {
        V2vCrl s = getBrokenV2vCrl();
        assertNotNull("Null V2vCrl", s);
        try {
            V2vCrl.DebugLevel db = new V2vCrl.DebugLevel();
            db.level = 1;
            V2vCrl.SXMError err = s.setDebugLevel(db);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }
    /* Test normal extractcrl */
    public void testExtractCrl() throws DlException {
        V2vCrl s = getV2vCrl();
        assertNotNull("Null V2vCrl", s);

        V2vCrl.V2vCrlExtractParam in = new V2vCrl.V2vCrlExtractParam();
        Binary out = new Binary();

        //check for null name
        in.name = null;
        V2vCrl.SXMError err = s.extractcrl(in, out);
        assertEquals("Wrong error code", V2vCrl.SXMError.SXM_ERR_PARAM, err);

        //check for invalid name
        in.name = "invalidname";
        err = s.extractcrl(in, out);
        assertEquals("Wrong error code", V2vCrl.SXMError.SXM_ERR_PARAM, err);

        //check for valid name
        in.name = "name";
        err = s.extractcrl(in, out);
        assertEquals("Wrong error code", V2vCrl.SXMError.SXM_ERR_OK, err);


        assertTrue("Wrong data from input stream", checkBinary(out.getInputStream(), (byte) 1));
    }

    /* Test extractcrl with broken url. DlException expected */
    public void testExtractCrlBroken() throws DlException {
        V2vCrl s = getBrokenV2vCrl();
        assertNotNull("Null V2vCrl", s);
        try {
            V2vCrl.V2vCrlExtractParam in = new V2vCrl.V2vCrlExtractParam();
            Binary out = new Binary();
            V2vCrl.SXMError err = s.extractcrl(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extractcrl */
    public void testExtract() throws DlException {
        V2vCrl s = getV2vCrl();
        assertNotNull("Null V2vCrl", s);

        V2vCrl.V2vCrlExtractResult out = new V2vCrl.V2vCrlExtractResult();
        V2vCrl.SXMError err = s.extract(out);
        assertEquals("Wrong error code", V2vCrl.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null name", out.name);
        assertEquals("Wrong name value", "name", out.name);
        assertNotNull("Null url", out.url);
        assertEquals("Wrong url value", "url", out.url);
    }

    /* Test extractcrl with broken url. DlException expected */
    public void testExtractBroken() throws DlException {
        V2vCrl s = getBrokenV2vCrl();
        assertNotNull("Null V2vCrl", s);
        try {
            V2vCrl.V2vCrlExtractResult out = new V2vCrl.V2vCrlExtractResult();
            V2vCrl.SXMError err = s.extract(out);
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
             V2vCrl.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(V2vCrl.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsV2vcrlStatus event in "v2vcrl" event stream. */
    public void testEvtDsV2vcrlStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, V2vCrl.EvtDsV2vcrlStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(V2vCrl.EvtDsV2vcrlStatus.NAME, e.getName());
        assertTrue(e instanceof V2vCrl.EvtDsV2vcrlStatus);

        V2vCrl.EvtDsV2vcrlStatus event = (V2vCrl.EvtDsV2vcrlStatus)e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsV2vcrlData event in "v2vcrl" event stream. */
    public void testEvtDsV2vcrlData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, V2vCrl.EvtDsV2vcrlData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(V2vCrl.EvtDsV2vcrlData.NAME, e.getName());
        assertTrue(e instanceof V2vCrl.EvtDsV2vcrlData);

        V2vCrl.EvtDsV2vcrlData event = (V2vCrl.EvtDsV2vcrlData)e;
    }

    /* Check there is EvtDsV2vcrlProgress event in "v2vcrl" event stream. */
    public void testEvtDsV2vcrlProgress0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, V2vCrl.EvtDsV2vcrlProgress.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(V2vCrl.EvtDsV2vcrlProgress.NAME, e.getName());
        assertTrue(e instanceof V2vCrl.EvtDsV2vcrlProgress);

        V2vCrl.EvtDsV2vcrlProgress event = (V2vCrl.EvtDsV2vcrlProgress)e;

        assertEquals(3, event.getData().permilComplete);
    }
}
