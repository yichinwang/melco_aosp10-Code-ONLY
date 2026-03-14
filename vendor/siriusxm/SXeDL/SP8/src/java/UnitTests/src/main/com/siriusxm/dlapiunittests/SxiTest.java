package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.Sxi;
import com.sxm.sxedl.remote.Executor;

public class SxiTest extends DlTestCase {

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code",
                Sxi.SXMError.SXM_ERR_OK.value(),
                executor.doGet(Sxi.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }
}

