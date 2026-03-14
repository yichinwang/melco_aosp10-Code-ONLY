
package com.siriusxm.dlapiunittests.gen7;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Epg;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class EpgTest extends DlTestCase {
	
    private EventStream getEventStream() {
        return getEventStream(Epg.SERVICE_NAME, Epg.EVENTS);
    }

    private void startEpg(Epg s) throws DlException {
        assertNotNull("Null Epg", s);
        Epg.DataServiceStartParams in = new Epg.DataServiceStartParams();
        in.dbgLvl = 1;
        Epg.SXMError err = s.start(in);
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_OK, err);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Epg s = getEpg();
        assertNotNull("NullEpg", s);
        startEpg(s);
    }

    /* Test normal get version */
    public void testVersion() throws DlException {
        Epg s = getEpg();
        assertNotNull("Null Epg", s);

        Epg.Version out = new Epg.Version();

        Epg.SXMError err = s.version(out);
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        Epg s = getBrokenEpg();
        assertNotNull("Null Epg", s);

        Epg.Version out = new Epg.Version();

        try {
            s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        Epg s = getEpg();
        assertNotNull("Null Epg", s);

        Epg.DebugLevel out = new Epg.DebugLevel();

        Epg.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.level);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        Epg s = getBrokenEpg();
        assertNotNull("Null Epg", s);

        Epg.DebugLevel out = new Epg.DebugLevel();

        try {
            s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        Epg s = getEpg();
        assertNotNull("Null Epg", s);

        Epg.DebugLevel in = new Epg.DebugLevel();

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        Epg.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_OK, err);

        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        Epg s = getBrokenEpg();
        assertNotNull("Null Epg", s);

        Epg.DebugLevel in = new Epg.DebugLevel();

        try {
            s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        Epg s = getEpg();
        assertNotNull("Null Epg", s);

        Epg.Status out = new Epg.Status();

        Epg.SXMError err = s.status(out);
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        Epg s = getBrokenEpg();
        assertNotNull("Null Epg", s);

        Epg.Status out = new Epg.Status();

        try {
            s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        Epg s = getEpg();
        assertNotNull("Null Epg", s);

        Epg.SXMError err = s.request();
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_OK, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        Epg s = getBrokenEpg();
        assertNotNull("Null Epg", s);

        try {
            s.request();
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal extract */
    public void testExtract() throws DlException {
        Epg s = getEpg();
        assertNotNull("Null Epg", s);

        Epg.EpgExtractParam in = new Epg.EpgExtractParam();
        Epg.EpgExtractResult out = new Epg.EpgExtractResult();

        // Check for null time
        in.time = null;
        in.sid = 1;
        in.day = 2;
        Epg.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid time
        in.time = 0;
        in.sid = 1;
        in.day = 2;
        err = s.extract(in, out);
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid sid
        in.time = 3;
        in.sid = 0;
        in.day = 2;
        err = s.extract(in, out);
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid day
        in.time = 3;
        in.sid = 1;
        in.day = 0;
        err = s.extract(in, out);
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.time = 3;
        in.sid = 1;
        in.day = 2;
        err = s.extract(in, out);
        assertEquals("Wrong error code", Epg.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);
        assertNotNull("NULL element in array", out.data[0]);

        Epg.EPGProgram prog = out.data[0];
        assertEquals("Wrong duration", 1, prog.duration);
        assertEquals("Wrong lpname", "lpname", prog.lpname);
        assertEquals("Wrong original_air_date", 6, prog.original_air_date);
        assertEquals("Wrong pdesc", "pdesc", prog.pdesc);
        assertEquals("Wrong program_id", 5, prog.program_id);
        assertEquals("Wrong sdesc", "sdesc", prog.sdesc);
        assertEquals("Wrong series_id", 4, prog.series_id);
        assertEquals("Wrong sid", 2, prog.sid);
        assertEquals("Wrong spname", "spname", prog.spname);
        assertNotNull("Null time", prog.start_time);
        Epg.Time t = prog.start_time;
        assertEquals("Wrong day", 15, t.day);
        assertEquals("Wrong hour", 10, t.hour);
        assertEquals("Wrong min", 11, t.min);
        assertEquals("Wrong mon", 1, t.mon);
        assertEquals("Wrong year", 2018, t.year);

        assertNotNull("Null topic[]", prog.topic);
        assertEquals("Wrong array size", 1, prog.topic.length);
        assertEquals("Wrong element in array", 1, prog.topic[0]);

        assertNotNull("Null flags", prog.flags);
        assertNotNull("Null featured", prog.flags.featured);
        assertEquals("Wrong featured", new Boolean(true), prog.flags.featured);
        assertNotNull("Null highlighted", prog.flags.highlighted);
        assertEquals("Wrong highlighted", new Boolean(false), prog.flags.highlighted);
        assertNotNull("Null live", prog.flags.live);
        assertEquals("Wrong live", new Boolean(true), prog.flags.live);
        assertNotNull("Null new_this", prog.flags.new_this);
        assertEquals("Wrong new_this", new Boolean(false), prog.flags.new_this);

        assertNotNull("Null eRecordingOption", prog.eRecordingOption);
        assertEquals("Wrong eRecordingOption", Epg.EpgRecordingOption.EPG_PROGRAM_RECORD_ALWAYS, prog.eRecordingOption);
    }

    /* Test extract with broken url. DlException expected */
    public void testExtractBroken() throws DlException {
        Epg s = getBrokenEpg();
        assertNotNull("Null Epg", s);

        Epg.EpgExtractParam in = new Epg.EpgExtractParam();
        Epg.EpgExtractResult out = new Epg.EpgExtractResult();

        in.time = 3;
        in.sid = 1;
        in.day = 2;

        try {
            s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Epg.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Epg.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsEpgStatus event in "epg" event stream. */
    public void testEvtDsEpgStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Epg.EvtDsEpgStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Epg.EvtDsEpgStatus.NAME, e.getName());
        assertTrue(e instanceof Epg.EvtDsEpgStatus);

        Epg.EvtDsEpgStatus event = (Epg.EvtDsEpgStatus)e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsEpgData event in "epg" event stream. */
    public void testEvtDsEpgData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Epg.EvtDsEpgData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Epg.EvtDsEpgData.NAME, e.getName());
        assertTrue(e instanceof Epg.EvtDsEpgData);

        Epg.EvtDsEpgData event = (Epg.EvtDsEpgData)e;

        assertEquals(1, event.getData().day.intValue());
    }
}
