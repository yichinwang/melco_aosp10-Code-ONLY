package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.IOManager;
import com.sxm.sxedl.remote.Executor;

public class IOManagerTest extends DlTestCase {

    /* Test normal set debug level */
    public void testSetDebug0() throws DlException {
        IOManager s = getIOManager();
        assertNotNull("Null IOManager", s);
        IOManager.DebugLevel db = new IOManager.DebugLevel();

        db.level = 2;
        IOManager.SXMError err = s.setDebugLevel(db);
        assertEquals("Wrong error code", IOManager.SXMError.SXM_ERR_INVAL, err);

        db.level = -1;
        err = s.setDebugLevel(db);
        assertEquals("Wrong error code", IOManager.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal set debug level without required parameters */
    public void testSetDebug1() throws DlException {
        IOManager s = getIOManager();
        assertNotNull("Null IOManager", s);
        IOManager.SXMError err = s.setDebugLevel(null);
        assertEquals("Wrong error code", IOManager.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugBroken() throws DlException {
        IOManager s = getBrokenIOManager();
        assertNotNull("Null IOManager", s);

        try {
            IOManager.SXMError err = s.setDebugLevel(null);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }


    /* Test normal command */
    public void testCommand0() throws DlException {
        IOManager s = getIOManager();
        assertNotNull("Null IOManager", s);
        IOManager.IOManagerCommand in = new IOManager.IOManagerCommand();

        in.cmd = IOManager.IOManagerCommandEnum.SXM_IOMANAGER_RESUME;
        IOManager.SXMError err = s.command(in);
        assertEquals("Wrong error code", IOManager.SXMError.SXM_ERR_INVAL, err);

        in.cmd = IOManager.IOManagerCommandEnum.SXM_IOMANAGER_FORCE_SAVE;
        err = s.command(in);
        assertEquals("Wrong error code", IOManager.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal command without required parameters */
    public void testCommand1() throws DlException {
        IOManager s = getIOManager();
        assertNotNull("Null IOManager", s);
        IOManager.SXMError err = s.command(null);
        assertEquals("Wrong error code", IOManager.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test command with broken url. DlException expected */
    public void testCommandBroken() throws DlException {
        IOManager s = getBrokenIOManager();
        assertNotNull("Null IOManager", s);

        try {
            IOManager.SXMError err = s.command(null);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             IOManager.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(IOManager.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }
}
