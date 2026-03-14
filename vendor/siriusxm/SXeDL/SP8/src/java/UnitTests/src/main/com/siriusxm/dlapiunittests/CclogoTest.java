
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Cclogo;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class CclogoTest extends DlTestCase {
    
    private void startCclogo(Cclogo s) throws DlException {
        assertNotNull("Null Cclogo", s);
        Cclogo.DataServiceStartParams in = new Cclogo.DataServiceStartParams();
        in.dbgLvl = 1;
        Cclogo.SXMError err = s.start(in);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Cclogo.SERVICE_NAME, Cclogo.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Cclogo s = getCclogo();
        assertNotNull("NullCclogo", s);
        startCclogo(s);
    }

    /* Tests normal get version */
    public void testVersion() throws DlException {
        Cclogo s = getCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.Version out = new Cclogo.Version();

        Cclogo.SXMError err = s.version(out);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Tests get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        Cclogo s = getBrokenCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.Version out = new Cclogo.Version();

        try {
            Cclogo.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests normal extractVersion */
    public void testExtractVersion() throws DlException {
        Cclogo s = getCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.CclogoVerExtractParam p = new Cclogo.CclogoVerExtractParam();
        p.type = Cclogo.CclogoTypes.SXM_CCLOGO_SUPER_CATEGORY_TABLE;
        Cclogo.Version out = new Cclogo.Version();

        Cclogo.SXMError err = s.extractVersion(p, out);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Tests extractVersion with broken url. DlException expected */
    public void testExtractVersionBroken() throws DlException {
        Cclogo s = getBrokenCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.CclogoVerExtractParam p = new Cclogo.CclogoVerExtractParam();
        p.type = Cclogo.CclogoTypes.SXM_CCLOGO_SUPER_CATEGORY_TABLE;
        Cclogo.Version out = new Cclogo.Version();

        try {
            Cclogo.SXMError err = s.extractVersion(p, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests normal get debug level */
    public void testGetDebugLevel() throws DlException {
        Cclogo s = getCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.DebugLevel out = new Cclogo.DebugLevel();

        Cclogo.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.level);
    }

    /* Tests get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        Cclogo s = getBrokenCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.DebugLevel out = new Cclogo.DebugLevel();

        try {
            Cclogo.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests normal set debug level */
    public void testSetDebugLevel() throws DlException {
        Cclogo s = getCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.DebugLevel in = new Cclogo.DebugLevel();

        /* Tests normal set debug level with valid parameters */
        in.level = 1;
        Cclogo.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_OK, err);

        /* Tests normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_PARAM, err);
    }

    /* Tests set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        Cclogo s = getBrokenCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.DebugLevel in = new Cclogo.DebugLevel();

        try {
            Cclogo.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests normal get status */
    public void testStatus() throws DlException {
        Cclogo s = getCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.Status out = new Cclogo.Status();

        Cclogo.SXMError err = s.status(out);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Tests get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        Cclogo s = getBrokenCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.Status out = new Cclogo.Status();

        try {
            Cclogo.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests normal request */
    public void testRequest() throws DlException {
        Cclogo s = getCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.SXMError err = s.request();
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_OK, err);
    }

    /* Tests request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        Cclogo s = getBrokenCclogo();
        assertNotNull("Null Cclogo", s);

        try {
            Cclogo.SXMError err = s.request();
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    private void checkCcLogoImage(Cclogo.CcLogoImage img) {
        assertNotNull("Null CcLogoImage object", img);

        assertEquals("Wrong imageType", Cclogo.CclogoTypes.SXM_CCLOGO_SUPER_CATEGORY_TABLE, img.type);
        assertEquals("Wrong id", 0, img.id);
        assertEquals("Wrong fallbackFlag", true, img.fallbackFlag);

        assertNotNull("Null img.img", img.img);
        final Cclogo.Image limg = img.img;
        assertEquals("Wrong igs image format", limg.format, Cclogo.ImageFormat.SXM_IMAGE_PNG);
        assertEquals("wrong igs image size", limg.size.intValue(), 15);

        assertNotNull("Null limg.desc", limg.desc);
        final Cclogo.ImageDesc limgdescr = limg.desc;
        assertEquals("wrong igs image type", limgdescr.type, "test_type");
        assertEquals("wrong igs image module", limgdescr.module, "test_module");
        assertEquals("wrong igs image file", limgdescr.file, "test.png");
    }

    /* Tests extract */
    public void testExtract() throws DlException {
        Cclogo s = getCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.CclogoExtractParam p = new Cclogo.CclogoExtractParam();
        Cclogo.CcLogoImage img = new Cclogo.CcLogoImage();
        p.type = Cclogo.CclogoTypes.SXM_CCLOGO_SUPER_CATEGORY_TABLE;
        p.id = 2;
        p.bckgnd = Cclogo.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_DARK;
        Cclogo.SXMError err = s.extract(p, img);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_OK, err);

        checkCcLogoImage(img);
    }

    /* Tests extract with broken url. DlException expected */
    public void testExtractBroken() throws DlException {
        Cclogo s = getBrokenCclogo();
        assertNotNull("Null Cclogo", s);

        try {
            Cclogo.CclogoExtractParam p = new Cclogo.CclogoExtractParam();
            Cclogo.CcLogoImage img = new Cclogo.CcLogoImage();
            p.type = Cclogo.CclogoTypes.SXM_CCLOGO_SUPER_CATEGORY_TABLE;
            p.id = 2;
            p.bckgnd = Cclogo.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_DARK;
            Cclogo.SXMError err = s.extract(p, img);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests extractById */
    public void testExtractById() throws DlException {
        Cclogo s = getCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.CclogoExtractByIdParam p = new Cclogo.CclogoExtractByIdParam();
        Cclogo.CcLogoImage img = new Cclogo.CcLogoImage();

        // check for invalid type
        p.type = Cclogo.CclogoTypes.SXM_CCLOGO_CATEGORY_TABLE;
        p.id = 2;
        p.bckgnd = Cclogo.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_DARK;
        p.version = 5;
        Cclogo.SXMError err = s.extractById(p, img);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_PARAM, err);

        // check for invalid id
        p.type = Cclogo.CclogoTypes.SXM_CCLOGO_SUPER_CATEGORY_TABLE;
        p.id = 3;
        p.bckgnd = Cclogo.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_DARK;
        p.version = 5;
        err = s.extractById(p, img);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_PARAM, err);

        // check for invalid bckgnd
        p.type = Cclogo.CclogoTypes.SXM_CCLOGO_SUPER_CATEGORY_TABLE;
        p.id = 2;
        p.bckgnd = Cclogo.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_LIGHT;
        p.version = 5;
        err = s.extractById(p, img);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_PARAM, err);

        // check for invalid version
        p.type = Cclogo.CclogoTypes.SXM_CCLOGO_SUPER_CATEGORY_TABLE;
        p.id = 2;
        p.bckgnd = Cclogo.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_LIGHT;
        p.version = 1;
        err = s.extractById(p, img);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_PARAM, err);

        // check for valid param
        p.type = Cclogo.CclogoTypes.SXM_CCLOGO_SUPER_CATEGORY_TABLE;
        p.id = 2;
        p.bckgnd = Cclogo.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_DARK;
        p.version = 5;
        err = s.extractById(p, img);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_OK, err);

        checkCcLogoImage(img);
    }

    /* Tests extractById with broken url. DlException expected */
    public void testExtractByIdBroken() throws DlException {
        Cclogo s = getBrokenCclogo();
        assertNotNull("Null Cclogo", s);

        try {
            Cclogo.CclogoExtractByIdParam p = new Cclogo.CclogoExtractByIdParam();
            Cclogo.CcLogoImage img = new Cclogo.CcLogoImage();
            p.type = Cclogo.CclogoTypes.SXM_CCLOGO_SUPER_CATEGORY_TABLE;
            p.id = 2;
            p.bckgnd = Cclogo.CclogoBckgndTypes.SXM_CCLOGO_BCKGND_DARK;
            p.version = 5;
            Cclogo.SXMError err = s.extractById(p, img);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    private void checkAssignmentData(Cclogo.CcLogoAssignmentData data) {
        assertNotNull("Null CcLogoAssignmentData object", data);

        assertNotNull("Null data.atype", data.atype);
        assertEquals(Cclogo.CclogoTypes.SXM_CCLOGO_CHANNEL_TABLE, data.atype);
        assertNotNull("Null data.version", data.version);
        assertEquals(1, data.version.intValue());
        assertNotNull("Null data.acnt", data.acnt);
        assertEquals(2, data.acnt.intValue());
        assertNotNull("Null data.logoID", data.logoID);
        assertTrue("Wrong array data.logoID", checkArray(data.logoID, 3));
        assertNotNull("Null data.logoVer", data.logoVer);
        assertTrue("Wrong array data.logoVer", checkArray(data.logoVer, 4));

        assertNotNull("Null data.chAssignGroupInfo", data.chAssignGroupInfo);
        assertEquals(1, data.chAssignGroupInfo.length);
        Cclogo.HqCcLogoChAssigntGroupInfo info = data.chAssignGroupInfo[0];

        assertNotNull("Null info", info);
        assertNotNull("Null info.baseEsid", info.baseEsid);
        assertEquals(5, info.baseEsid.intValue());
        assertNotNull("Null info.logoID", info.logoID);
        assertTrue("Wrong array logoID", checkArray(info.logoID, 6));
        assertNotNull("Null info.logoVer", info.logoVer);
        assertTrue("Wrong array info.logoVer", checkArray(info.logoVer, 7));
    }

    /* Tests extractAssignmentTable */
    public void testExtractAssignmentTable() throws DlException {
        Cclogo s = getCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.CcLogoAssignmentTable out = new Cclogo.CcLogoAssignmentTable();

        // null out
        Cclogo.SXMError err = s.extractAssignmentTable(null);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_FAULT, err);

        err = s.extractAssignmentTable(out);
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_OK, err);

        checkAssignmentData(out.chTable);
        checkAssignmentData(out.superCatTable);
        checkAssignmentData(out.catTable);
    }

    /* Tests extractAssignmentTable with broken url. DlException expected */
    public void testExtractAssignmentTableBroken() throws DlException {
        Cclogo s = getBrokenCclogo();
        assertNotNull("Null Cclogo", s);

        try {
            Cclogo.CcLogoAssignmentTable out = new Cclogo.CcLogoAssignmentTable();
            Cclogo.SXMError err = s.extractAssignmentTable(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests normal resetVersionTable */
    public void testResetVersionTable() throws DlException {
        Cclogo s = getCclogo();
        assertNotNull("Null Cclogo", s);

        Cclogo.SXMError err = s.resetVersionTable();
        assertEquals("Wrong error code", Cclogo.SXMError.SXM_ERR_OK, err);
    }

    /* Tests resetVersionTable with broken url. DlException expected */
    public void testResetVersionTableBroken() throws DlException {
        Cclogo s = getBrokenCclogo();
        assertNotNull("Null Cclogo", s);

        try {
            Cclogo.SXMError err = s.resetVersionTable();
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Cclogo.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Cclogo.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsCclogoStatus event in "cclogo" event stream. */
    public void testEvtDsCclogoStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, Cclogo.EvtDsCclogoStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Cclogo.EvtDsCclogoStatus.NAME, e.getName());
        assertTrue(e instanceof Cclogo.EvtDsCclogoStatus);

        Cclogo.EvtDsCclogoStatus event = (Cclogo.EvtDsCclogoStatus) e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsCclogoData event in "cclogo" event stream. */
    public void testEvtDsCclogoData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, Cclogo.EvtDsCclogoData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Cclogo.EvtDsCclogoData.NAME, e.getName());
        assertTrue(e instanceof Cclogo.EvtDsCclogoData);

        Cclogo.EvtDsCclogoData event = (Cclogo.EvtDsCclogoData) e;

        assertEquals(Cclogo.CclogoDataChangeType.SXM_CCLOGO_IMAGE_CHANGE, event.getData().type);
        assertEquals(Cclogo.CclogoTypes.SXM_CCLOGO_CATEGORY_TABLE, event.getData().param);
        assertEquals(3, event.getData().id);
        assertEquals(4, event.getData().version);
    }
}
