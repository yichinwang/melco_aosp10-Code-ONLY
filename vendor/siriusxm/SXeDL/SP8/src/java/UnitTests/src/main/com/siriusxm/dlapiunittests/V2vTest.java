
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.V2v;
import com.sxm.sxedl.Binary;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class V2vTest extends DlTestCase {
    
    private void startV2v(V2v s) throws DlException {
        assertNotNull("Null V2v", s);
        V2v.DataServiceStartParams in = new V2v.DataServiceStartParams();
        V2v.SXMError err = s.start(in);
        assertEquals("Wrong error code", V2v.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(V2v.SERVICE_NAME, V2v.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        V2v s = getV2v();
        assertNotNull("Null Sport", s);
        startV2v(s);
    }
    
    /* Test normal get version */
    public void testVersion() throws DlException {
        V2v s = getV2v();
        assertNotNull("Null V2v", s);

        V2v.Version out = new V2v.Version();

        V2v.SXMError err = s.version(out);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        V2v s = getBrokenV2v();
        assertNotNull("Null V2v", s);

        V2v.Version out = new V2v.Version();

        try {
            V2v.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        V2v s = getV2v();
        assertNotNull("Null V2v", s);

        V2v.DebugLevel out = new V2v.DebugLevel();

        V2v.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", V2v.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong level", out.level, 1); 
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        V2v s = getBrokenV2v();
        assertNotNull("Null V2v", s);

        V2v.DebugLevel out = new V2v.DebugLevel();

        try {
            V2v.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        V2v s = getV2v();
        assertNotNull("Null V2v", s);

        V2v.DebugLevel in = new V2v.DebugLevel();

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        V2v.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", V2v.SXMError.SXM_ERR_OK, err);

        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", V2v.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        V2v s = getBrokenV2v();
        assertNotNull("Null V2v", s);

        V2v.DebugLevel in = new V2v.DebugLevel();

        try {
            V2v.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        V2v s = getV2v();
        assertNotNull("Null V2v", s);

        V2v.Status out = new V2v.Status();

        V2v.SXMError err = s.status(out);
        assertEquals("Wrong error code", V2v.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        V2v s = getBrokenV2v();
        assertNotNull("Null V2v", s);

        V2v.Status out = new V2v.Status();

        try {
            V2v.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        V2v s = getV2v();
        assertNotNull("Null V2v", s);

        V2v.SXMError err = s.request();
        assertEquals("Wrong error code", V2v.SXMError.SXM_ERR_OK, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        V2v s = getBrokenV2v();
        assertNotNull("Null V2v", s);

        try {
            V2v.SXMError err = s.request();
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal extract */
    public void testExtract() throws DlException {
        V2v s = getV2v();
        assertNotNull("Null V2v", s);

        V2v.V2vExtractParam in = new V2v.V2vExtractParam();
        Binary out = new Binary();

        // Check for invalid name
        in.bundleSetID = 0;
        V2v.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", V2v.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.bundleSetID = 1;
        err = s.extract(in, out);
        assertEquals("Wrong error code", V2v.SXMError.SXM_ERR_OK, err);
        assertTrue("Wrong data from input stream", checkBinary(out.getInputStream(), (byte) 1));

    }

    /* Test extract with broken url. DlException expected */
    public void testExtractBroken() throws DlException {
        V2v s = getBrokenV2v();
        assertNotNull("Null V2v", s);

        V2v.V2vExtractParam in = new V2v.V2vExtractParam();
        Binary out = new Binary();
        in.bundleSetID = 1;

        try {
            V2v.SXMError err = s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal remove */
    public void testRemove() throws DlException {
        V2v s = getV2v();
        assertNotNull("Null V2v", s);

        V2v.SXMError err = s.remove();
        assertEquals("Wrong error code", V2v.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemoveBroken() throws DlException {
        V2v s = getBrokenV2v();
        assertNotNull("Null V2v", s);

        try {
            V2v.SXMError err = s.remove();
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             V2v.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(V2v.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsV2vStatus event in "v2v" event stream. */
    public void testEvtDsV2vStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, V2v.EvtDsV2vStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(V2v.EvtDsV2vStatus.NAME, e.getName());
        assertTrue(e instanceof V2v.EvtDsV2vStatus);

        V2v.EvtDsV2vStatus event = (V2v.EvtDsV2vStatus)e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsV2vReceived event in "v2v" event stream. */
    public void testEvtDsV2vReceived0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, V2v.EvtDsV2vReceived.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(V2v.EvtDsV2vReceived.NAME, e.getName());
        assertTrue(e instanceof V2v.EvtDsV2vReceived);

        V2v.EvtDsV2vReceived event = (V2v.EvtDsV2vReceived)e;

        assertEquals(3, event.getData().bundleSetID);
    }

    /* Check there is EvtDsV2vProgress event in "v2v" event stream. */
    public void testEvtDsV2vProgress0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, V2v.EvtDsV2vProgress.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(V2v.EvtDsV2vProgress.NAME, e.getName());
        assertTrue(e instanceof V2v.EvtDsV2vProgress);

        V2v.EvtDsV2vProgress event = (V2v.EvtDsV2vProgress)e;

        assertNotNull(event.getData().progress);
        assertEquals(4, event.getData().progress.percentDone);
        assertEquals(5, event.getData().progress.seqNum);
    }
}
