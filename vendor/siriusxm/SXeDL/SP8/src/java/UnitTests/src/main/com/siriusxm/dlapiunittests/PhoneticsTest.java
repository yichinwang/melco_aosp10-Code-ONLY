
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Phonetics;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class PhoneticsTest extends DlTestCase {

    private void startPhonetics(Phonetics s) throws DlException {
        assertNotNull("Null Gd", s);
        Phonetics.DataServiceStartParams in = new Phonetics.DataServiceStartParams();
        in.dbgLvl = 1;
        Phonetics.SXMError err = s.start(in);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Phonetics.SERVICE_NAME, Phonetics.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Phonetics s = getPhonetics();
        assertNotNull("Null Phonetics", s);
        startPhonetics(s);
    }
    
    /* Test normal get version */
    public void testVersion() throws DlException {
        Phonetics s = getPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.Version out = new Phonetics.Version();

        Phonetics.SXMError err = s.version(out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 5, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        Phonetics s = getBrokenPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.Version out = new Phonetics.Version();

        try {
            Phonetics.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extract version */
    public void testExtractVersion() throws DlException {
        Phonetics s = getPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.Versions out = new Phonetics.Versions();

        Phonetics.SXMError err = s.extractVersion(out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null versions[]", out.versions);
        assertEquals("Wrong array size", 5, out.versions.length);
        assertNotNull("NULL element in array", out.versions[0]);

        assertEquals("Wrong versions[0] value", 1, out.versions[0]);
    }

    /* Test extract version with broken url. DlException expected */
    public void testVersionsBroken() throws DlException {
        Phonetics s = getBrokenPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.Versions out = new Phonetics.Versions();

        try {
            Phonetics.SXMError err = s.extractVersion(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        Phonetics s = getPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.DebugLevel out = new Phonetics.DebugLevel();

        Phonetics.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 55, out.level);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        Phonetics s = getBrokenPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.DebugLevel out = new Phonetics.DebugLevel();

        try {
            Phonetics.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        Phonetics s = getPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.DebugLevel in = new Phonetics.DebugLevel();

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        Phonetics.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_OK, err);

        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        Phonetics s = getBrokenPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.DebugLevel in = new Phonetics.DebugLevel();

        try {
            Phonetics.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        Phonetics s = getPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.Status out = new Phonetics.Status();

        Phonetics.SXMError err = s.status(out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        Phonetics s = getBrokenPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.Status out = new Phonetics.Status();

        try {
            Phonetics.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        Phonetics s = getPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.SXMError err = s.request();
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_OK, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        Phonetics s = getBrokenPhonetics();
        assertNotNull("Null Phonetics", s);

        try {
            Phonetics.SXMError err = s.request();
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal getTables */
    public void testGetTables() throws DlException {
        Phonetics s = getPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.PhnTables out = new Phonetics.PhnTables();

        Phonetics.SXMError err = s.tables(out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null tbl[]", out.tbl);
        assertEquals("Wrong array size", 1, out.tbl.length);
        assertNotNull("NULL element in array", out.tbl[0]);

        Phonetics.PhnTbl obj = out.tbl[0];
        assertNotNull("NULL curver", obj.curver);
        assertEquals("Wrong curver", new Integer(1), obj.curver);
        assertNotNull("NULL newver", obj.newver);
        assertEquals("Wrong newver", new Integer(2), obj.newver);

        assertNotNull("Null td[]", out.td);
        assertEquals("Wrong array size", 1, out.td.length);
        assertNotNull("NULL element in array", out.td[0]);

        Phonetics.PhnTD td = out.td[0];
        assertNotNull("NULL aumask", td.aumask);
        assertEquals("Wrong aumask", new Integer(1), td.aumask);
        assertNotNull("NULL autrack", td.autrack);
        assertEquals("Wrong autrack", new Integer(2), td.autrack);
        assertNotNull("NULL labels", td.labels);
        assertEquals("Wrong labels", new Integer(3), td.labels);
        assertNotNull("NULL version", td.version);
        assertEquals("Wrong version", new Integer(4), td.version);
    }

    /* Test getTables with broken url. DlException expected */
    public void testGetTablesBroken() throws DlException {
        Phonetics s = getBrokenPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.PhnTables out = new Phonetics.PhnTables();

        try {
            Phonetics.SXMError err = s.tables(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractString */
    public void testExtractString() throws DlException {
        Phonetics s = getPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.StringExParam in = new Phonetics.StringExParam();
        Phonetics.PhnObject out = new Phonetics.PhnObject();

        // check for invalid id
        in.id = 1;
        in.lid = 8;
        in.tid = Phonetics.PhoneticsTable.SXM_PHN_TRAFFIC;
        in.type = Phonetics.PhoneticsType.SXM_PHN_ALTERNATE;

        Phonetics.SXMError err = s.extractstring(in, out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_PARAM, err);

        // check for invalid lid
        in.id = 7;
        in.lid = 2;
        in.tid = Phonetics.PhoneticsTable.SXM_PHN_TRAFFIC;
        in.type = Phonetics.PhoneticsType.SXM_PHN_ALTERNATE;

        err = s.extractstring(in, out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_PARAM, err);

        // check for invalid tid
        in.id = 7;
        in.lid = 8;
        in.tid = Phonetics.PhoneticsTable.SXM_PHN_CATEGORY;
        in.type = Phonetics.PhoneticsType.SXM_PHN_ALTERNATE;

        err = s.extractstring(in, out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_PARAM, err);

        // check for invalid type
        in.id = 7;
        in.lid = 8;
        in.tid = Phonetics.PhoneticsTable.SXM_PHN_TRAFFIC;
        in.type = Phonetics.PhoneticsType.SXM_PHN_ALL;

        err = s.extractstring(in, out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_PARAM, err);

        // check for valid params
        in.id = 7;
        in.lid = 8;
        in.tid = Phonetics.PhoneticsTable.SXM_PHN_TRAFFIC;
        in.type = Phonetics.PhoneticsType.SXM_PHN_ALTERNATE;

        err = s.extractstring(in, out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null other[]", out.other);
        assertEquals("Wrong array size", 1, out.other.length);
        assertNotNull("NULL element in array", out.other[0]);

        Phonetics.Sampa obj = out.other[0];
        assertEquals("Wrong lang", Phonetics.PhoneticsLanguage.SXM_PHN_ENGLISH, obj.lang);
        assertEquals("Wrong sampa", "sampa", obj.sampa);

        assertEquals("Wrong tid", Phonetics.PhoneticsTable.SXM_PHN_CHANNEL, out.tid);
        assertNotNull("NULL version", out.version);
        assertEquals("Wrong version", new Integer(1), out.version);
        assertNotNull("NULL id", out.id);
        assertEquals("Wrong id", new Integer(2), out.id);
        assertNotNull("NULL type", out.type);
        assertEquals("Wrong id", Phonetics.PhoneticsObjectType.SXM_PHN_ICAT_TYPE_CATEGORY, out.type);

        assertNotNull("Null lgl[]", out.lgl);
        assertEquals("Wrong array size", 1, out.lgl.length);
        assertNotNull("NULL element in array", out.lgl[0]);
        assertEquals("Wrong lgl[0]", 3, out.lgl[0]);

        Phonetics.Sampa smp = out.sampa;
        assertEquals("Wrong lang", Phonetics.PhoneticsLanguage.SXM_PHN_ENGLISH, smp.lang);
        assertEquals("Wrong sampa", "sampa", smp.sampa);
    }

    /* Test extractString with broken url. DlException expected */
    public void testExtractStringBroken() throws DlException {
        Phonetics s = getBrokenPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.StringExParam in = new Phonetics.StringExParam();
        Phonetics.PhnObject out = new Phonetics.PhnObject();

        in.id = 7;
        in.lid = 8;
        in.tid = Phonetics.PhoneticsTable.SXM_PHN_TRAFFIC;
        in.type = Phonetics.PhoneticsType.SXM_PHN_ALTERNATE;

        try {
            Phonetics.SXMError err = s.extractstring(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractTable */
    public void testExtractTable() throws DlException {
        Phonetics s = getPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.TableExParam in = new Phonetics.TableExParam();
        Phonetics.PhoneticsExtractResult out = new Phonetics.PhoneticsExtractResult();

        // check for invalid num
        in.num = 1;
        in.tid = Phonetics.PhoneticsTable.SXM_PHN_LEAGUES;
        Phonetics.SXMError err = s.extracttable(in, out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_PARAM, err);

        // check for invalid tid
        in.num = 5;
        in.tid = Phonetics.PhoneticsTable.SXM_PHN_TEAMS;
        err = s.extracttable(in, out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_PARAM, err);

        // check for valid params
        in.num = 5;
        in.tid = Phonetics.PhoneticsTable.SXM_PHN_LEAGUES;
        err = s.extracttable(in, out);
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null other[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);
        assertNotNull("NULL element in array", out.data[0]);

        Phonetics.PhnObject po = out.data[0];

        assertNotNull("Null other[]", po.other);
        assertEquals("Wrong array size", 1, po.other.length);
        assertNotNull("NULL element in array", po.other[0]);

        Phonetics.Sampa obj = po.other[0];
        assertEquals("Wrong lang", Phonetics.PhoneticsLanguage.SXM_PHN_ENGLISH, obj.lang);
        assertEquals("Wrong sampa", "sampa", obj.sampa);

        assertEquals("Wrong tid", Phonetics.PhoneticsTable.SXM_PHN_CHANNEL, po.tid);
        assertNotNull("NULL version", po.version);
        assertEquals("Wrong version", new Integer(1), po.version);
        assertNotNull("NULL id", po.id);
        assertEquals("Wrong id", new Integer(2), po.id);

        assertNotNull("Null lgl[]", po.lgl);
        assertEquals("Wrong array size", 1, po.lgl.length);
        assertNotNull("NULL element in array", po.lgl[0]);
        assertEquals("Wrong lgl[0]", 3, po.lgl[0]);

        Phonetics.Sampa smp = po.sampa;
        assertEquals("Wrong lang", Phonetics.PhoneticsLanguage.SXM_PHN_ENGLISH, smp.lang);
        assertEquals("Wrong sampa", "sampa", smp.sampa);
    }

    /* Test extractTable with broken url. DlException expected */
    public void testExtractTableBroken() throws DlException {
        Phonetics s = getBrokenPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.TableExParam in = new Phonetics.TableExParam();
        Phonetics.PhoneticsExtractResult out = new Phonetics.PhoneticsExtractResult();

        in.num = 1;
        in.tid = Phonetics.PhoneticsTable.SXM_PHN_CATEGORY;

        try {
            Phonetics.SXMError err = s.extracttable(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal cleanCfile */
    public void testCleanCfile() throws DlException {
        Phonetics s = getPhonetics();
        assertNotNull("Null Phonetics", s);

        Phonetics.SXMError err = s.cleanCfile();
        assertEquals("Wrong error code", Phonetics.SXMError.SXM_ERR_OK, err);
    }

    /* Test cleanCfile with broken url. DlException expected */
    public void testCleanCfileBroken() throws DlException {
        Phonetics s = getBrokenPhonetics();
        assertNotNull("Null Phonetics", s);

        try {
            Phonetics.SXMError err = s.cleanCfile();
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Phonetics.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Phonetics.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsPhoneticsStatus event in "phonetics" event stream. */
    public void testEvtDsPhoneticsStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, Phonetics.EvtDsPhoneticsStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Phonetics.EvtDsPhoneticsStatus.NAME, e.getName());
        assertTrue(e instanceof Phonetics.EvtDsPhoneticsStatus);

        Phonetics.EvtDsPhoneticsStatus event = (Phonetics.EvtDsPhoneticsStatus) e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsPhoneticsData event in "phonetics" event stream. */
    public void testEvtDsPhoneticsData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, Phonetics.EvtDsPhoneticsData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Phonetics.EvtDsPhoneticsData.NAME, e.getName());
        assertTrue(e instanceof Phonetics.EvtDsPhoneticsData);

        Phonetics.EvtDsPhoneticsData event = (Phonetics.EvtDsPhoneticsData) e;

        assertEquals(Phonetics.PhoneticsTable.SXM_PHN_CATEGORY, event.getData().tid);
        assertEquals(1, event.getData().ver.intValue());
    }
}
