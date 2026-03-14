package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.Dl;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.remote.DlRemote;

import java.io.IOException;

public class ConnectionTest extends DlTestCase {
    @Override
    protected void tearDown() throws Exception {

        super.tearDown();
    }

    @Override
    public void setUp() throws Exception {
        super.setUp();

    }

    public void testConnectionTimeout() throws DlException, IOException, InterruptedException {
        Dl dl = new DlRemote(getExecutor());

        Dl.DlVersion ver = new Dl.DlVersion();
        assertEquals("Wrong error code", Dl.SXMError.SXM_ERR_OK, dl.version(ver));

        // This test only makes sense when SXEDL_CONNECTION_TIMEOUT_SEC and SXEDL_CONNECTION_CHECK_PERIOD_SEC are set to 1
        Thread.sleep(3000);

        assertEquals("Wrong error code", Dl.SXMError.SXM_ERR_OK, dl.version(ver));

    }

}
