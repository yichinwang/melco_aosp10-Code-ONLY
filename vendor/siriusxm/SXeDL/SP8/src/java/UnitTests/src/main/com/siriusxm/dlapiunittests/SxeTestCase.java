package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.Sxe;
import com.sxm.sxedl.DlException;

public class SxeTestCase extends DlTestCase {


    /* Test sdkCfilesClean  */
    public void testSdkCfilesClean() throws DlException  {
        Sxe s = getSxe();
        assertNotNull("Null Sxe", s);
        Sxe.SXMError err = s.sdkCfilesClean();
        assertEquals("Wrong error code", Sxe.SXMError.SXM_ERR_OK, err);
    }

    /* Test sdkCfilesClean with broken url. DlException expected. */
    public void testSdkCfilesCleanBroken() throws DlException  {
        Sxe s = getBrokenSxe();
        assertNotNull("Null Sxe", s);
        try {
            s.sdkCfilesClean();
            fail("Missing exception");
        } catch (DlException e) {
        }
    }
}
