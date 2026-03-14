
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.BCatImage;
import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.BCatImage.BCatImgFVerForImageIdInfo;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class BCatImageTest extends DlTestCase {
    
    private void startBCatImage(BCatImage s) throws DlException {
        assertNotNull("Null BCatImage", s);

        BCatImage.DataServiceStartParams in = new BCatImage.DataServiceStartParams();
        in.dbgLvl = 1;
        BCatImage.SXMError err = s.start(in);
        assertEquals("Wrong error code", BCatImage.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(BCatImage.SERVICE_NAME, BCatImage.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        BCatImage s = getBCatImage();
        assertNotNull("Null BCatImage", s);
        startBCatImage(s);
    }

    /* Tests extractVersion */
    public void testExtractVersion() throws DlException {
        BCatImage s = getBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.BCatImageVersionExtractParam p = new BCatImage.BCatImageVersionExtractParam();
        BCatImage.Version ver = new BCatImage.Version();
        p.verSpecifier = BCatImage.BCatVersionTypeSpecifier.IMAGE_FILE_VERSION;
        BCatImage.SXMError err = s.extractVersion(p, ver);
        assertEquals("Wrong error code", BCatImage.SXMError.SXM_ERR_OK, err);
        assertEquals(1, ver.version);
    }

    /* Test extract version with broken url. DlException expected */
    public void testExtractVersionBroken() throws DlException {
        BCatImage s = getBrokenBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.Version out = new BCatImage.Version();
        BCatImage.BCatImageVersionExtractParam p = new BCatImage.BCatImageVersionExtractParam();
        p.verSpecifier = BCatImage.BCatVersionTypeSpecifier.IMAGE_FILE_VERSION;

        try {
            BCatImage.SXMError err = s.extractVersion(p, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get version */
    public void testVersion() throws DlException {
        BCatImage s = getBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.Version out = new BCatImage.Version();

        BCatImage.SXMError err = s.version(out);
        assertEquals("Wrong error code", BCatImage.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        BCatImage s = getBrokenBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.Version out = new BCatImage.Version();

        try {
            BCatImage.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests normal get debug level */
    public void testGetDebugLevel() throws DlException {
        BCatImage s = getBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.DebugLevel out = new BCatImage.DebugLevel();

        BCatImage.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", BCatImage.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 1, out.level);
    }

    /* Tests get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        BCatImage s = getBrokenBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.DebugLevel out = new BCatImage.DebugLevel();

        try {
            BCatImage.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests normal set debug level */
    public void testSetDebugLevel() throws DlException {
        BCatImage s = getBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.DebugLevel in = new BCatImage.DebugLevel();

        /* Tests normal set debug level with valid parameters */
        in.level = 1;
        BCatImage.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", BCatImage.SXMError.SXM_ERR_OK, err);

        /* Tests normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", BCatImage.SXMError.SXM_ERR_PARAM, err);
    }

    /* Tests set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        BCatImage s = getBrokenBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.DebugLevel in = new BCatImage.DebugLevel();

        try {
            BCatImage.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests normal get status */
    public void testStatus() throws DlException {
        BCatImage s = getBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.Status out = new BCatImage.Status();

        BCatImage.SXMError err = s.status(out);
        assertEquals("Wrong error code", BCatImage.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Tests get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        BCatImage s = getBrokenBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.Status out = new BCatImage.Status();

        try {
            BCatImage.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests normal request */
    public void testRequest() throws DlException {
        BCatImage s = getBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.SXMError err = s.request();
        assertEquals("Wrong error code", BCatImage.SXMError.SXM_ERR_OK, err);
    }

    /* Tests request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        BCatImage s = getBrokenBCatImage();
        assertNotNull("Null BCatImage", s);

        try {
            BCatImage.SXMError err = s.request();
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests extract */
    public void testExtract() throws DlException {
        BCatImage s = getBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.BCatImageExtractParam p = new BCatImage.BCatImageExtractParam();
        p.id = 2;
        BCatImage.BcatImage img = new BCatImage.BcatImage();
        BCatImage.SXMError err = s.extract(p, img);
        assertEquals("Wrong error code", BCatImage.SXMError.SXM_ERR_OK, err);

        assertEquals("wrong id", img.iId, 1);
        assertEquals("wrong version", img.iVer, 1);
        assertEquals("Wrong type", img.iType, BCatImage.BCatImageType.LANDSCAPE);

        final BCatImage.Image limg = img.img;
        assertEquals("Wrong igs image format", limg.format, BCatImage.ImageFormat.SXM_IMAGE_PNG);
        assertEquals("wrong igs image size", limg.size.intValue(), 15);

        final BCatImage.ImageDesc limgdescr = limg.desc;
        assertEquals("wrong igs image type", limgdescr.type, "test_type");
        assertEquals("wrong igs image module", limgdescr.module, "test_module");
        assertEquals("wrong igs image file", limgdescr.file, "test.png");
    }

    /* Tests extract with broken url. DlException expected */
    public void testExtractBroken() throws DlException {
        BCatImage s = getBrokenBCatImage();
        assertNotNull("Null BCatImage", s);

        try {
            BCatImage.BCatImageExtractParam p = new BCatImage.BCatImageExtractParam();
            p.id = 2;
            BCatImage.BcatImage img = new BCatImage.BcatImage();
            BCatImage.SXMError err = s.extract(p, img);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests extractVersion with broken url. DlException expected */
    public void testExtractLogoImageDataBroken() throws DlException {
        BCatImage s = getBrokenBCatImage();
        assertNotNull("Null BCatImage", s);

        try {
            BCatImage.BCatImageVersionExtractParam p = new BCatImage.BCatImageVersionExtractParam();
            BCatImage.Version ver = new BCatImage.Version();
            p.verSpecifier = BCatImage.BCatVersionTypeSpecifier.IMAGE_FILE_VERSION;
            BCatImage.SXMError err = s.extractVersion(p, ver);

            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests extract */
    public void testExtractByID() throws DlException {
        BCatImage s = getBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.BCatImgExtractByIdParam p = new BCatImage.BCatImgExtractByIdParam();
        p.id = 2;
        p.version = 1;
        BCatImage.BcatImage img = new BCatImage.BcatImage();
        BCatImage.SXMError err = s.extractById(p, img);
        assertEquals("Wrong error code", BCatImage.SXMError.SXM_ERR_OK, err);

        assertEquals("wrong id", img.iId, 1);
        assertEquals("wrong version", img.iVer, 1);
        assertEquals("Wrong type", img.iType, BCatImage.BCatImageType.LANDSCAPE);

        final BCatImage.Image limg = img.img;
        assertEquals("Wrong igs image format", limg.format, BCatImage.ImageFormat.SXM_IMAGE_PNG);
        assertEquals("wrong igs image size", limg.size.intValue(), 15);

        final BCatImage.ImageDesc limgdescr = limg.desc;
        assertEquals("wrong igs image type", limgdescr.type, "test_type");
        assertEquals("wrong igs image module", limgdescr.module, "test_module");
        assertEquals("wrong igs image file", limgdescr.file, "test.png");

    }

    /* Tests extract with broken url. DlException expected */
    public void testExtractByIDBroken() throws DlException {
        BCatImage s = getBrokenBCatImage();
        assertNotNull("Null BCatImage", s);

        try {
            BCatImage.BCatImgExtractByIdParam p = new BCatImage.BCatImgExtractByIdParam();
            p.id = 2;
            p.version = 1;
            BCatImage.BcatImage img = new BCatImage.BcatImage();
            BCatImage.SXMError err = s.extractById(p, img);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests extract */
    public void testExtractAssignmentTable() throws DlException {
        BCatImage s = getBCatImage();
        assertNotNull("Null BCatImage", s);

        BCatImage.BCatImageAssignmentTable p = new BCatImage.BCatImageAssignmentTable();
        BCatImage.SXMError err = s.extractAssignmentTable(p);
        assertEquals("Wrong error code", BCatImage.SXMError.SXM_ERR_OK, err);

        /*** assignmentInfo */
        BCatImage.BCatImgAssignData assignmentInfo = p.assignmentInfo;
        assertEquals(1, assignmentInfo.backver);

        BCatImage.BCatImgCAssignImageIdInfo assignImageIdInfo[] = assignmentInfo.catAssignImageIdArray;
        assertEquals(2, assignImageIdInfo.length);

        BCatImage.BCatImgCAssignImageIdInfo imageidinfo = assignImageIdInfo[0];
        assertEquals(1, imageidinfo.catAssignImageId);
        assertEquals(1, imageidinfo.valid);

        imageidinfo = assignImageIdInfo[1];
        assertEquals(2, imageidinfo.catAssignImageId);
        assertEquals(2, imageidinfo.valid);

        /*** version Info */
        BCatImage.BCatImageFileVerData versionInfo = p.versionInfo;
        assertEquals(3, versionInfo.updateFileVersion);

        BCatImgFVerForImageIdInfo[] fileVerForImageIdArray = versionInfo.fileVerForImageIdArray;
        assertEquals(2, fileVerForImageIdArray.length);

        assertEquals(1, fileVerForImageIdArray[0].fileVerForImageId);
        assertEquals(1, fileVerForImageIdArray[0].valid);

        assertEquals(2, fileVerForImageIdArray[1].fileVerForImageId);
        assertEquals(3, fileVerForImageIdArray[1].valid);
    }

    /* Tests extract with broken url. DlException expected */
    public void testExtracAssignmentTableBroken() throws DlException {
        BCatImage s = getBrokenBCatImage();
        assertNotNull("Null BCatImage", s);

        try {
            BCatImage.BCatImageAssignmentTable p = new BCatImage.BCatImageAssignmentTable();
            BCatImage.SXMError err = s.extractAssignmentTable(p);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             BCatImage.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(BCatImage.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsBcatimageStatus event in "bcatimage" event stream. */
    public void testEvtDsBcatimageStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, BCatImage.EvtDsBcatimageStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(BCatImage.EvtDsBcatimageStatus.NAME, e.getName());
        assertTrue(e instanceof BCatImage.EvtDsBcatimageStatus);

        BCatImage.EvtDsBcatimageStatus event = (BCatImage.EvtDsBcatimageStatus) e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsBcatimageData event in "bcatimage" event stream. */
    public void testEvtDsBcatimageData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, BCatImage.EvtDsBcatimageData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(BCatImage.EvtDsBcatimageData.NAME, e.getName());
        assertTrue(e instanceof BCatImage.EvtDsBcatimageData);

        BCatImage.EvtDsBcatimageData event = (BCatImage.EvtDsBcatimageData) e;

        assertEquals(BCatImage.BCatImageDataChangeType.SXM_BCATIMAGE_UPDATE, event.getData().type);
        assertEquals(BCatImage.BCatImageDataChangeDetail.SXM_BCATIMAGE_IMAGE_FILE_UPDATE, event.getData().param);
        assertEquals(3, event.getData().catId);
    }
}
