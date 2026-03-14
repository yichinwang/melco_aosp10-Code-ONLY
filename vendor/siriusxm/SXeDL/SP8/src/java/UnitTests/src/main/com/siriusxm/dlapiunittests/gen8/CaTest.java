package com.siriusxm.dlapiunittests.gen8;

import java.io.ByteArrayInputStream;
import com.sxm.sxedl.Binary;
import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.Ca;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;
import com.sxm.sxedl.remote.Executor;

import java.io.IOException;

public class CaTest extends DlTestCase {

    static final int gValidSize = 5;
    static final int gInvalidSize = 1;
    static final int gInvalidShift = 10;
    static final int gCaContainerMaxSize = 8183;

    static void checkCaError(Ca.CapErrorResponse err) {
        assertNotNull("Null AuthError", err);
        assertEquals("Wrong errorCode", Ca.CAErrorCode.CA_ERROR_CAP_RETURNED_AN_ERROR_CODE, err.errorCode);
        assertEquals("Wrong capErrorCode", Ca.CAPErrorCode.CAP_ERROR_CYNVHFAULT, err.capErrorCode);
        assertEquals("Wrong errorText", "error description", err.errorText);
    }

    static void checkAuth(Ca.AuthStatus out) {        
        assertEquals("Wrong Sid1 auth status", 1, out.aSID1.intValue());
        assertTrue("Wrong Sid1 mpfa pending status", out.aSID1SlotStatus.mpfaPending);
        assertTrue("Wrong Sid1 pending status", out.aSID1SlotStatus.pending);
        assertTrue("Wrong Sid1 expired status", out.aSID1SlotStatus.expired);
        assertEquals("Wrong Sid2 auth status", 3, out.aSID2.intValue());
        assertTrue("Wrong Sid2 mpfa pending status", out.aSID2SlotStatus.mpfaPending);
        assertTrue("Wrong Sid2 pending status", out.aSID2SlotStatus.pending);
        assertTrue("Wrong Sid2 expired status", out.aSID2SlotStatus.expired);
    }

    static void checkPackage(Ca.Package out) {
        assertEquals("Wrong selectionPellet", 0, out.selectionPellet[0]);
        assertEquals("Wrong selectionPellet", out.selectionPellet.length - 1, out.selectionPellet[out.selectionPellet.length - 1]);
        assertEquals(1, out.asid1.intValue());
        assertEquals(2, out.asid2.intValue());

        assertNotNull("Null buffer", out.buffer);
        assertEquals("Wrong buffer", 0, out.buffer[0]);
        assertEquals("Wrong buffer", out.buffer.length - 1, out.buffer[out.buffer.length - 1]);
    }
    
    private EventStream getEventStream() {
        return getEventStream(Ca.SERVICE_NAME, Ca.EVENTS);
    }

    /* Test getAuthPellet */
    public void testGetAuthPellet() throws DlException {
        Ca s = getCa();
        assertNotNull("Null Ca", s);
        Ca.AuthPelletExtractResult out = new Ca.AuthPelletExtractResult();

        /* Check for empty output param */
        Ca.SXMError err = s.getAuthPellet(null);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        /* Test normal command with valid parameters */
        err = s.getAuthPellet(out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null authPellet", out.authPellet);
        assertTrue("Wrong authStatePellet", checkArray(out.authPellet.authStatePellet, gValidSize));
        assertNotNull("Null authError", out.authError);
        checkCaError(out.authError);
    }


    /* Test getAuthPellet with broken url. DlException expected */
    public void testGetAuthPelletBroken() throws DlException {
        Ca s = getBrokenCa();
        assertNotNull("Null Ca", s);
        Ca.AuthPelletExtractResult out = new Ca.AuthPelletExtractResult();
        try {
            Ca.SXMError err = s.getAuthPellet(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractAuthStatus */
    public void testExtractAuthStatus() throws DlException {
        Ca s = getCa();
        assertNotNull("Null Ca", s);

        Ca.AuthStatus out = new Ca.AuthStatus();

        /* Check for empty output param */
        Ca.SXMError err = s.extractAuthStatus(null);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        /* Test normal command with valid parameters */
        err = s.extractAuthStatus(out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_OK, err);
        checkAuth(out);
    }


    /* Test extractAuthStatus with broken url. DlException expected */
    public void testExtractAuthStatusBroken() throws DlException {
        Ca s = getBrokenCa();
        assertNotNull("Null Ca", s);
        Ca.AuthStatus out = new Ca.AuthStatus();
        try {
            Ca.SXMError err = s.extractAuthStatus(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test extractAuthDetailedStatus */
    public void testAuthDetailedStatus() throws DlException {
        Ca s = getCa();
        assertNotNull("Null Ca", s);

        Ca.AuthDetailedStatus out = new Ca.AuthDetailedStatus();

        /* Check for empty output param */
        Ca.SXMError err = s.extractAuthDetailedStatus(null);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        /* Test normal command with valid parameters */
        err = s.extractAuthDetailedStatus(out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong Sid1 auth status", 1, out.aSid1.intValue());
        assertTrue("Wrong Sid1 mpfa pending status", out.aSid1SlotStatus.mpfaPending);
        assertTrue("Wrong Sid1 pending status", out.aSid1SlotStatus.pending);
        assertTrue("Wrong Sid1 expired status", out.aSid1SlotStatus.expired);
        assertEquals("Wrong Sid1 expiry days count status", 0xFFFF, out.aSid1SlotStatus.expiryDayCount.intValue());
        assertEquals("Wrong Sid1 expiry dayfractions count status", 0xFF, out.aSid1SlotStatus.expiryDayFrac.intValue());
        checkArray(out.aSid1DmiVector, 3);
        checkArray(out.aSid1SidVector, 3);
        assertEquals("Wrong Sid2 auth status", 3, out.aSid2.intValue());
        assertTrue("Wrong Sid2 mpfa pending status", out.aSid2SlotStatus.mpfaPending);
        assertTrue("Wrong Sid2 pending status", out.aSid2SlotStatus.pending);
        assertTrue("Wrong Sid2 expired status", out.aSid2SlotStatus.expired);
        assertEquals("Wrong Sid2 expiry days count status", 0xFFFF, out.aSid2SlotStatus.expiryDayCount.intValue());
        assertEquals("Wrong Sid2 expiry dayfractions count status", 0xFF, out.aSid2SlotStatus.expiryDayFrac.intValue());
        checkArray(out.aSid2DmiVector, 3);
        checkArray(out.aSid2SidVector, 3);
        assertTrue("Wrong global status blocked", out.globalStatus.blocked);
        assertTrue("Wrong global status defaultPending", out.globalStatus.defaultPending);
        assertTrue("Wrong global status dmiDelta", out.globalStatus.dmiDelta);
        assertTrue("Wrong global status keyed", out.globalStatus.keyed);
        assertTrue("Wrong global status mpfaPreselect", out.globalStatus.mpfaPreselect);
        assertTrue("Wrong global status scMismatch", out.globalStatus.scMismatch);
        assertTrue("Wrong global status sidDelta", out.globalStatus.sidDelta);
        assertTrue("Wrong global status latched", out.globalStatus.latched);
        checkArray(out.defaultDmiVector, 3);
        checkArray(out.defaultSidVector, 3);
    }


    /* Test extractAuthDetailedStatus with broken url. DlException expected */
    public void testAuthDetailedStatusBroken() throws DlException {
        Ca s = getBrokenCa();
        assertNotNull("Null Ca", s);
        Ca.AuthDetailedStatus out = new Ca.AuthDetailedStatus();
        try {
            Ca.SXMError err = s.extractAuthDetailedStatus(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test getIpDeviceAuth */
    public void testGetIpDeviceAuth() throws DlException {
        Ca s = getCa();
        assertNotNull("Null Ca", s);
        Ca.IPDeviceAuthIn in = new Ca.IPDeviceAuthIn();
        Ca.IpDeviceAuthExtractResult out = new Ca.IpDeviceAuthExtractResult();

        //Check for empty input params
        Ca.SXMError err = s.getIpDeviceAuth(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        //Check for empty output param
        in.challengeRequest = getArray(gValidSize);
        err = s.getIpDeviceAuth(in, null);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid challengeRequest
        in.challengeRequest = getArray(gValidSize, gInvalidShift);
        err = s.getIpDeviceAuth(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_ERROR, err);
        assertNotNull("Null authError", out.authError);
        checkCaError(out.authError);

        //Check for invalid challengeRequest
        in.challengeRequest = getArray(gInvalidSize);
        err = s.getIpDeviceAuth(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_ERROR, err);
        assertNotNull("Null authError", out.authError);
        checkCaError(out.authError);

        /* Test extract with valid parameters */
        in.challengeRequest = getArray(gValidSize);
        err = s.getIpDeviceAuth(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null authState", out.ipDeviceAuth);
        assertTrue("Wrong challengeResponse", checkArray(out.ipDeviceAuth.challengeResponse, gValidSize));
    }


    /* Test getIpDeviceAuth with broken url. DlException expected */
    public void testGetIpDeviceAuthBroken() throws DlException {
        Ca s = getBrokenCa();
        assertNotNull("Null Ca", s);
        Ca.IPDeviceAuthIn in = new Ca.IPDeviceAuthIn();
        in.challengeRequest = getArray(gValidSize);
        Ca.IpDeviceAuthExtractResult out = new Ca.IpDeviceAuthExtractResult();
        try {
            Ca.SXMError err = s.getIpDeviceAuth(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests setCaContainer */
    public void testSetCaContainer() throws DlException {
        Ca s = getCa();
        assertNotNull("Null Ca", s);
        Binary in = new Binary();
        Ca.CapErrorResponse out = new Ca.CapErrorResponse();

        //Check null-length binary input
        byte[] arr = new byte[]{};
        ByteArrayInputStream is = new ByteArrayInputStream(arr);
        in.setInputStream(is, arr.length);
        Ca.SXMError err = s.setCaContainer(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        //Check for empty output param
        arr = new byte[gCaContainerMaxSize];
        for(int i = 0; i < arr.length; i++) {
            arr[i] = (byte)i;
        }
        is = new ByteArrayInputStream(arr);
        in.setInputStream(is, arr.length);
        err = s.setCaContainer(in, null);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        /* Test with valid parameters */
        is = new ByteArrayInputStream(arr);
        in.setInputStream(is, arr.length);
        err = s.setCaContainer(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_OK, err);

        /* Test with invalid container */
        arr = new byte[gCaContainerMaxSize + 1];
        for(int i = 0; i < arr.length; i++) {
            arr[i] = (byte)i;
        }
        is = new ByteArrayInputStream(arr);
        in.setInputStream(is, arr.length);
        err = s.setCaContainer(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_ERROR, err);
        checkCaError(out);
    }


    /* Test setCaContainer with broken url. DlException expected */
    public void testSetCaContainerBroken() throws DlException {
        Ca s = getBrokenCa();
        assertNotNull("Null Ca", s);
        Binary in = new Binary();
        Ca.CapErrorResponse out = new Ca.CapErrorResponse();
        try {
            Ca.SXMError err = s.setCaContainer(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }
    
    /**
     * Tests extractPackage
     */
    public void testExtractPackage() throws DlException {
        Ca s = getCa();
        assertNotNull("Null Ca", s);

        Ca.Package out = new Ca.Package();

        Ca.SXMError err = s.extractPackage(out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_OK, err);
        checkPackage(out);
    }

    /**
     * Tests broken extractPackage
     */
    public void testExtractPackageBroken() throws DlException {
        Ca s = getBrokenCa();
        assertNotNull("Null Ca", s);
        Ca.Package out = new Ca.Package();
        try {
            Ca.SXMError err = s.extractPackage(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests selectPackage
     */
    public void testSelectPackage() throws DlException {
        Ca s = getCa();
        assertNotNull("Null Ca", s);
        Ca.SelectPackageIn in = new Ca.SelectPackageIn();
        Ca.SXMError err;

        err = s.selectPackage(in, null);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_INVAL, err);

        Ca.CapErrorResponse out = new Ca.CapErrorResponse();
        err = s.selectPackage(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        in.command = Ca.SelectPackageCommand.SELECT_PACKAGE_PELLET_REQUEST;
        err = s.selectPackage(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        in.command = Ca.SelectPackageCommand.SELECT_PACKAGE_FACTORY_ACTIVATION;
        in.index = 0;
        err = s.selectPackage(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_OK, err);
        assertNull("Not null error", out.errorText);

        in.command = Ca.SelectPackageCommand.SELECT_PACKAGE_FACTORY_ACTIVATION;
        in.index = 1;
        err = s.selectPackage(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_ERROR, err);
        checkCaError(out);
    }

    /**
     * Tests broken selectPackage
     */
    public void testSelectPackageBroken() throws DlException {
        Ca s = getBrokenCa();
        assertNotNull("Null Ca", s);
        Ca.SelectPackageIn in = new Ca.SelectPackageIn();
        Ca.CapErrorResponse out = new Ca.CapErrorResponse();
        try {
            Ca.SXMError err = s.selectPackage(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests EvtCaAuth event
     */
    public void testEvtCaAuth() throws DlException, IOException {
        EventStream es = getEventStream();
        assertNotNull("Null EventStream", es);
        es.read();

        Ca s = getCa();
        assertNotNull("Null Ca", s);
        Ca.SelectPackageIn in = new Ca.SelectPackageIn();
        Ca.SXMError err;
        Ca.CapErrorResponse out = new Ca.CapErrorResponse();
        in.command = Ca.SelectPackageCommand.SELECT_PACKAGE_PELLET_REQUEST;
        err = s.selectPackage(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        SxmEvent e = fetchEvent(es, Ca.EvtCaAuth.NAME, 2 * 1000);
        es.close();
        assertNotNull(e);
        assertEquals(Ca.EvtCaAuth.NAME, e.getName());
        assertTrue(e instanceof Ca.EvtCaAuth);
        Ca.EvtCaAuth event = (Ca.EvtCaAuth)e;
        checkAuth(event.getData());
    }

    /**
     * Tests EvtCaAuthdetail event
     */
    public void testEvtCaAuthdetail() throws DlException, IOException {
        EventStream es = getEventStream();
        assertNotNull("Null EventStream", es);
        es.read();

        Ca s = getCa();
        assertNotNull("Null Ca", s);
        Ca.SelectPackageIn in = new Ca.SelectPackageIn();
        Ca.SXMError err;
        Ca.CapErrorResponse out = new Ca.CapErrorResponse();
        in.command = Ca.SelectPackageCommand.SELECT_PACKAGE_PELLET_REQUEST;
        err = s.selectPackage(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        SxmEvent e = fetchEvent(es, Ca.EvtCaAuthdetail.NAME, 2 * 1000);
        es.close();
        assertNotNull(e);
        assertEquals(Ca.EvtCaAuthdetail.NAME, e.getName());
        assertTrue(e instanceof Ca.EvtCaAuthdetail);
        Ca.EvtCaAuthdetail event = (Ca.EvtCaAuthdetail)e;
    }

    /**
     * Tests EvtCaPackage event
     */
    public void testEvtCaPackage() throws DlException, IOException {
        EventStream es = getEventStream();
        assertNotNull("Null EventStream", es);
        es.read();

        Ca s = getCa();
        assertNotNull("Null Ca", s);
        Ca.SelectPackageIn in = new Ca.SelectPackageIn();
        Ca.SXMError err;
        Ca.CapErrorResponse out = new Ca.CapErrorResponse();
        in.command = Ca.SelectPackageCommand.SELECT_PACKAGE_PELLET_REQUEST;
        err = s.selectPackage(in, out);
        assertEquals("Wrong error code", Ca.SXMError.SXM_ERR_PARAM, err);

        SxmEvent e = fetchEvent(es, Ca.EvtCaPackage.NAME, 2 * 1000);
        es.close();
        assertNotNull(e);
        assertEquals(Ca.EvtCaPackage.NAME, e.getName());
        assertTrue(e instanceof Ca.EvtCaPackage);
        Ca.EvtCaPackage event = (Ca.EvtCaPackage)e;
        checkPackage(event.getData());

    }
        
    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Ca.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Ca.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }
}
