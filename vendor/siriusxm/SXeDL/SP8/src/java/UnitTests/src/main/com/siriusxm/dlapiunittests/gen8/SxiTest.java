package com.siriusxm.dlapiunittests.gen8;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.Sxi;
import com.sxm.sxedl.remote.Executor;

public class SxiTest extends DlTestCase {

    /* Tests that extractRadio command works fine*/
    public void testExtractRadio() throws DlException {
        Sxi s = getSxi();
        assertNotNull("Null Sxi", s);
        Sxi.Radio out = new Sxi.Radio();
        Sxi.SXMError err = s.extractRadio(out);
        assertEquals("Wrong error code", Sxi.SXMError.SXM_ERR_OK, err);

        // radio
        assertEquals("Wrong 'moduleId' field", Sxi.ModuleId.GEN8_CE_TEST_PRODUCT, out.moduleId);
        assertEquals("Wrong 'tunerId' field", Sxi.TunerId.NXP_MODEL_TBD, out.tunerId);
        assertEquals("Wrong 'moduleHwVersion' field", 3, out.moduleHwVersion);
        assertEquals("Wrong 'tunerHwVersion' field", 4, out.tunerHwVersion);
        assertEquals("Wrong 'copfwVersionA' field", 5, out.copfwVersionA);
        assertEquals("Wrong 'copfwVersionB' field", 6, out.copfwVersionB);
        assertEquals("Wrong 'copfwVersionC' field", 7, out.copfwVersionC);
        assertEquals("Wrong 'capfwVersion' field", 8, out.capfwVersion);
        assertEquals("Wrong 'sxi8VersionA' field", 11, out.sxi8VersionA);
        assertEquals("Wrong 'sxi8VersionB' field", 12, out.sxi8VersionB);
        assertEquals("Wrong 'capabilities' field", 13, out.capabilities);
        assertEquals("Wrong 'max_smf' field", 17, out.max_smf);
        assertEquals("Wrong 'max_tmix' field", 18, out.max_tmix);
        assertEquals("Wrong 'max_sptfl' field", 19, out.max_sptfl);
        assertEquals("Wrong 'blen' field", 20, out.blen);
        assertEquals("Wrong 'tunerFWVersionA' field", 14, out.tunerFWVersionA);
        assertEquals("Wrong 'tunerFWVersionB' field", 15, out.tunerFWVersionB);
        assertEquals("Wrong 'tunerFWVersionC' field", 16, out.tunerFWVersionC);
    }

 /* Tests extractRadio command with broken server*/
    public void testExtractRadioBroken() throws DlException {
        Sxi s = getBrokenSxi();
        assertNotNull("Null Sxi", s);
        try {
            Sxi.Radio out = new Sxi.Radio();
            Sxi.SXMError err = s.extractRadio(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code",
                Sxi.SXMError.SXM_ERR_OK.value(),
                executor.doGet(Sxi.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }
}

