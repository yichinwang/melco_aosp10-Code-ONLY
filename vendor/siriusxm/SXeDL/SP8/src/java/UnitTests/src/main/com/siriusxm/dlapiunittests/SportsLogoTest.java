
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.SportsLogo;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class SportsLogoTest extends DlTestCase {

    private void startSportsLogo(SportsLogo s) throws DlException {
        assertNotNull("Null SportsLogo", s);
        SportsLogo.DataServiceStartParams in = new SportsLogo.DataServiceStartParams();
        in.dbgLvl = 1;
        SportsLogo.SXMError err = s.start(in);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(SportsLogo.SERVICE_NAME, SportsLogo.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        SportsLogo s = getSportsLogo();
        assertNotNull("Null SportsLogo", s);
        startSportsLogo(s);
    }
    
    /* Test normal get version */
    public void testVersion() throws DlException {
        SportsLogo s = getSportsLogo();
        assertNotNull("Null SportsLogo", s);

        SportsLogo.Version out = new SportsLogo.Version();

        SportsLogo.SXMError err = s.version(out);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        SportsLogo s = getBrokenSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.Version out = new SportsLogo.Version();

        try {
            SportsLogo.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extract version */
    public void testExtractVersion() throws DlException {
        SportsLogo s = getSportsLogo();
        assertNotNull("Null SportsLogo", s);

        SportsLogo.SportsLogoVersionParam in = new SportsLogo.SportsLogoVersionParam();
        SportsLogo.Version out = new SportsLogo.Version();

        // check with empty params
        SportsLogo.SXMError err = s.extractVersion(in, out);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_PARAM, err);

        // check with invalid params
        in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_MLB;
        err = s.extractVersion(in, out);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_PARAM, err);

        // check with valid params
        in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_NFL;
        err = s.extractVersion(in, out);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_OK, err);
    }

    /* Test extract version with broken url. DlException expected */
    public void testExtractVersionBroken() throws DlException {
        SportsLogo s = getBrokenSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.SportsLogoVersionParam in = new SportsLogo.SportsLogoVersionParam();
        SportsLogo.Version out = new SportsLogo.Version();

        try {
            in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_NFL;
            SportsLogo.SXMError err = s.extractVersion(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        SportsLogo s = getSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.DebugLevel out = new SportsLogo.DebugLevel();

        SportsLogo.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_OK, err);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        SportsLogo s = getBrokenSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.DebugLevel out = new SportsLogo.DebugLevel();

        try {
            SportsLogo.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        SportsLogo s = getSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.DebugLevel in = new SportsLogo.DebugLevel();

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        SportsLogo.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_OK, err);

        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        SportsLogo s = getBrokenSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.DebugLevel in = new SportsLogo.DebugLevel();

        try {
            SportsLogo.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        SportsLogo s = getSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.Status out = new SportsLogo.Status();

        SportsLogo.SXMError err = s.status(out);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        SportsLogo s = getBrokenSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.Status out = new SportsLogo.Status();

        try {
            SportsLogo.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        SportsLogo s = getSportsLogo();
        assertNotNull("Null Sport", s);
        SportsLogo.SXMError err = s.request();
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_OK, err);

    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        SportsLogo s = getBrokenSportsLogo();
        assertNotNull("Null Sport", s);

        try {
            SportsLogo.SXMError err = s.request();
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    private void checkSportsLogoImage(SportsLogo.SportsLogoImage out) {
        assertNotNull("Null SportsLogoImage object", out);

        assertEquals("wrong id", out.lId, 0);
        assertEquals("wrong version", out.lVer, 1);
        assertEquals("wrong ll", out.ll, 2);
        assertEquals("wrong fallbackLogoFlag", out.fallbackLogoFlag, true);

        assertNotNull("Null out.img", out.img);
        final SportsLogo.Image limg = out.img;
        assertEquals("Wrong igs image format", limg.format, SportsLogo.ImageFormat.SXM_IMAGE_PNG);
        assertEquals("wrong igs image size", limg.size.intValue(), 15);

        assertNotNull("Null limg.desc", limg.desc);
        final SportsLogo.ImageDesc limgdescr = limg.desc;
        assertEquals("wrong igs image type", limgdescr.type, "test_type");
        assertEquals("wrong igs image module", limgdescr.module, "test_module");
        assertEquals("wrong igs image file", limgdescr.file, "test.png");
    }

    /* Test normal extractTeamLogo */
    public void testExtractteamlogo() throws DlException {
        SportsLogo s = getSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.SportsLogoExtractLeagueTeamLogoParam in = new SportsLogo.SportsLogoExtractLeagueTeamLogoParam();
        SportsLogo.SportsLogoImage out = new SportsLogo.SportsLogoImage();

        // Test extract with invalid params
        in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_MLB;
        in.bType = SportsLogo.SportsLogoBType.DARK;
        in.teamId = 0;
        SportsLogo.SXMError err = s.extractTeamLogo(in, out);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_PARAM, err);

        // Test extract with valid params
        in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_NFL;
        in.bType = SportsLogo.SportsLogoBType.LIGHT;
        in.teamId = 4;
        err = s.extractTeamLogo(in, out);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_OK, err);

        checkSportsLogoImage(out);
    }

    /* Test extractTeamLogo with broken url. DlException expected */
    public void testExtractteamlogoBroken() throws DlException {
        SportsLogo s = getBrokenSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.SportsLogoExtractLeagueTeamLogoParam in = new SportsLogo.SportsLogoExtractLeagueTeamLogoParam();
        SportsLogo.SportsLogoImage out = new SportsLogo.SportsLogoImage();

        try {
            in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_NFL;
            in.bType = SportsLogo.SportsLogoBType.LIGHT;
            in.teamId = 4;
            SportsLogo.SXMError err = s.extractTeamLogo(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractLeagueLogo */
    public void testExtractleaguelogo() throws DlException {
        SportsLogo s = getSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.SportsLogoExtractLeagueLogoParam in = new SportsLogo.SportsLogoExtractLeagueLogoParam();
        SportsLogo.SportsLogoImage out = new SportsLogo.SportsLogoImage();

        // Test extract with invalid params
        in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_MLB;
        in.bType = SportsLogo.SportsLogoBType.DARK;
        SportsLogo.SXMError err = s.extractLeagueLogo(in, out);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_PARAM, err);

        // Test extract with valid params
        in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_NFL;
        in.bType = SportsLogo.SportsLogoBType.LIGHT;
        err = s.extractLeagueLogo(in, out);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_OK, err);

        checkSportsLogoImage(out);
    }

    /* Test extractLeagueLogo with broken url. DlException expected */
    public void testExtractleaguelogoBroken() throws DlException {
        SportsLogo s = getBrokenSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.SportsLogoExtractLeagueLogoParam in = new SportsLogo.SportsLogoExtractLeagueLogoParam();
        SportsLogo.SportsLogoImage out = new SportsLogo.SportsLogoImage();

        try {
            in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_NFL;
            in.bType = SportsLogo.SportsLogoBType.LIGHT;
            SportsLogo.SXMError err = s.extractLeagueLogo(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractLogo */
    public void testExtractlogo() throws DlException {
        SportsLogo s = getSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.SportsLogoExtractImageParam in = new SportsLogo.SportsLogoExtractImageParam();
        SportsLogo.SportsLogoImage out = new SportsLogo.SportsLogoImage();

        // Test extract with invalid params
        in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_MLB;
        in.bType = SportsLogo.SportsLogoBType.DARK;
        in.lId = 0;
        in.lVer = 0;
        SportsLogo.SXMError err = s.extractLogo(in, out);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_PARAM, err);

        // Test extract with null output param:
        in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_NFL;
        in.bType = SportsLogo.SportsLogoBType.LIGHT;
        in.lId = 1;
        in.lVer = 2;
        err = s.extractLogo(in, null);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_PARAM, err);

        // Test extract with valid params
        err = s.extractLogo(in, out);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_OK, err);

        checkSportsLogoImage(out);
    }

    /* Test extractLogo with broken url. DlException expected */
    public void testExtractlogoBroken() throws DlException {
        SportsLogo s = getBrokenSportsLogo();
        assertNotNull("Null Sport", s);

        SportsLogo.SportsLogoExtractImageParam in = new SportsLogo.SportsLogoExtractImageParam();
        SportsLogo.SportsLogoImage out = new SportsLogo.SportsLogoImage();

        try {
            in.leagueId = SportsLogo.SportsLogoLeagueId.SXM_NFL;
            in.bType = SportsLogo.SportsLogoBType.LIGHT;
            in.lId = 1;
            in.lVer = 2;
            SportsLogo.SXMError err = s.extractLogo(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             SportsLogo.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(SportsLogo.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    static void checkAssignmentInfoArr(SportsLogo.SportsLogoIdAssignmentInfoForLeague[] infoArr) {
        assertNotNull("Null infoArr", infoArr);
        assertEquals(1, infoArr.length);

        SportsLogo.SportsLogoIdAssignmentInfoForLeague leagueInfo = infoArr[0];
        assertNotNull("Null leagueInfo.leagueId", leagueInfo.leagueId);
        assertEquals(SportsLogo.SportsLogoLeagueId.SXM_NFL, leagueInfo.leagueId);
        assertNotNull("Null leagueInfo.laver", leagueInfo.laver);
        assertEquals(1, leagueInfo.laver.intValue());
        assertNotNull("Null leagueInfo.sportsLogoAssignLogoId", leagueInfo.sportsLogoAssignLogoId);
        assertEquals(1, leagueInfo.sportsLogoAssignLogoId.length);

        SportsLogo.SportsLogoAssignIdInfo logoId = leagueInfo.sportsLogoAssignLogoId[0];
        assertNotNull("Null logoId.valid", logoId.valid);
        assertEquals(1, logoId.valid.intValue()); //true
        assertNotNull("Null logoId.sportsLogoId", logoId.sportsLogoId);
        assertEquals(2, logoId.sportsLogoId.intValue());
    }

    static void checkVerInfo(SportsLogo.SportsLogoVerInfo verInfo) {
        assertNotNull("Null SportsLogoVerInfo object", verInfo);

        assertNotNull("Null verInfo.valid", verInfo.valid);
        assertEquals(1, verInfo.valid.intValue()); //true
        assertNotNull("Null verInfo.logoVer", verInfo.logoVer);
        assertEquals(22, verInfo.logoVer.intValue());
    }

    static void checkVerInfoArr(SportsLogo.SportsLogoVerInfoArray verInfoAr) {
        assertNotNull("Null SportsLogoVerInfoArray object", verInfoAr);

        assertNotNull("Null verInfoAr.leagueId", verInfoAr.leagueId);
        assertEquals(SportsLogo.SportsLogoLeagueId.SXM_NFL, verInfoAr.leagueId);

        assertNotNull("Null verInfoAr.logoVerInfoArray", verInfoAr.logoVerInfoArray);
        assertEquals(1, verInfoAr.logoVerInfoArray.length);
        checkVerInfo(verInfoAr.logoVerInfoArray[0]);
    }

    /* Tests extract */
    public void testExtractAssignmentTable() throws DlException {
        SportsLogo s = getSportsLogo();
        assertNotNull("Null SportsLogo", s);

        SportsLogo.SportsLogoAssignmentTable table = new SportsLogo.SportsLogoAssignmentTable();

        SportsLogo.SXMError err = s.extractAssignmentTable(null);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_PARAM, err);

        err = s.extractAssignmentTable(table);
        assertEquals("Wrong error code", SportsLogo.SXMError.SXM_ERR_OK, err);

        /***  assignmentInfo */
        assertNotNull("Null table.assignmentInfo", table.assignmentInfo);
        checkAssignmentInfoArr(table.assignmentInfo.assignmentInfoLeague);
        checkAssignmentInfoArr(table.assignmentInfo.assignmentInfoLeagueNCAA);

        /*** version Info */
        assertNotNull("Null table.versionInfo", table.versionInfo);
        checkVerInfo(table.versionInfo.fallbackVerInfo);
        assertNotNull("Null table.versionInfo.logoVerInfo", table.versionInfo.logoVerInfo);
        assertEquals(1, table.versionInfo.logoVerInfo.length);
        checkVerInfoArr(table.versionInfo.logoVerInfo[0]);

        checkVerInfoArr(table.versionInfoNCAA);
    }

    /* Tests extract with broken url. DlException expected */
    public void testExtracAssignmentTableBroken() throws DlException {
        SportsLogo s = getBrokenSportsLogo();
        assertNotNull("Null BCatImage", s);

        try {
            SportsLogo.SportsLogoAssignmentTable p = new SportsLogo.SportsLogoAssignmentTable();
            SportsLogo.SXMError err = s.extractAssignmentTable(p);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Check there is EvtDsSportslogoStatus event in "sportslogo" event stream. */
    public void testEvtDsSportslogoStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, SportsLogo.EvtDsSportslogoStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(SportsLogo.EvtDsSportslogoStatus.NAME, e.getName());
        assertTrue(e instanceof SportsLogo.EvtDsSportslogoStatus);

        SportsLogo.EvtDsSportslogoStatus event = (SportsLogo.EvtDsSportslogoStatus) e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsSportslogoData event in "sportslogo" event stream. */
    public void testEvtDsSportslogoData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, SportsLogo.EvtDsSportslogoData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(SportsLogo.EvtDsSportslogoData.NAME, e.getName());
        assertTrue(e instanceof SportsLogo.EvtDsSportslogoData);

        SportsLogo.EvtDsSportslogoData event = (SportsLogo.EvtDsSportslogoData) e;

        assertEquals(SportsLogo.SportsLogoDataEventType.SXM_SPORTSLOGO_UPDATE, event.getData().type);
        assertEquals(SportsLogo.SportsLogoDataEventParam.SXM_SPORTSLOGO_LOGO_FILE_UPDATE, event.getData().param);
        assertEquals(3, event.getData().logoId.intValue());
        assertEquals(4, event.getData().logoVer.intValue());
    }
}
