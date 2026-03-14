
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Stocks;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class StocksTest extends DlTestCase {
    
    private void startStocks(Stocks s) throws DlException {
        assertNotNull("Null Stocks", s);
        Stocks.DataServiceStartParams in = new Stocks.DataServiceStartParams();
        in.dbgLvl = 1;
        Stocks.SXMError err = s.start(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Stocks.SERVICE_NAME, Stocks.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);
        startStocks(s);
    }

    /* Test normal get version */
    public void testVersion() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        Stocks.Version out = new Stocks.Version();

        Stocks.SXMError err = s.version(out);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        Stocks.Version out = new Stocks.Version();

        try {
            Stocks.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        Stocks.DebugLevel out = new Stocks.DebugLevel();

        Stocks.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        Stocks.DebugLevel out = new Stocks.DebugLevel();

        try {
            Stocks.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        Stocks.DebugLevel in = new Stocks.DebugLevel();

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        Stocks.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);

        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        Stocks.DebugLevel in = new Stocks.DebugLevel();

        try {
            Stocks.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        Stocks.Status out = new Stocks.Status();

        Stocks.SXMError err = s.status(out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        Stocks.Status out = new Stocks.Status();

        try {
            Stocks.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        int[] ids_valid = {
            1, 1, 1
        };
        int[] ids_invalid = {
            0, 0, 0
        };
        int[] ids_invalid_size = {
            0, 0, 0, 0, 0
        };

        String[] names_valid = {
            "name_valid", "name_valid", "name_valid"
        };
        String[] names_invalid = {
            "n", "n", "n"
        };
        String[] names_invalid_size = {
            "n", "n", "n", "n"
        };

        Stocks.StockRequestParam in = new Stocks.StockRequestParam();

        // Check for null ids and null names
        in.ids = null;
        in.names = null;
        Stocks.SXMError err = s.request(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for null ids and valid names
        in.ids = ids_valid;
        in.names = null;
        err = s.request(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid ids and invalid names
        in.ids = ids_invalid;
        in.names = names_invalid;
        err = s.request(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid ids size and valid names
        in.ids = ids_invalid_size;
        in.names = names_valid;
        err = s.request(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for valid ids and invalid names size
        in.ids = ids_valid;
        in.names = names_invalid_size;
        err = s.request(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for valid ids and valid names
        in.ids = ids_valid;
        in.names = names_valid;
        err = s.request(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);

    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        Stocks.StockRequestParam in = new Stocks.StockRequestParam();

        try {
            Stocks.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal modify */
    public void testModify() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        int[] ids_valid = {
            1, 1, 1
        };
        int[] ids_invalid = {
            0, 0, 0
        };
        int[] ids_invalid_size = {
            0, 0, 0, 0, 0
        };

        String[] names_valid = {
            "name_valid", "name_valid", "name_valid"
        };
        String[] names_invalid = {
            "n", "n", "n"
        };
        String[] names_invalid_size = {
            "n", "n", "n", "n"
        };

        Stocks.StockModifyParam in = new Stocks.StockModifyParam();

        // Check for null ids and null names
        in.ids = null;
        in.names = null;
        Stocks.SXMError err = s.modify(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for null ids and valid names
        in.ids = ids_valid;
        in.names = null;
        err = s.modify(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid ids and invalid names
        in.ids = ids_invalid;
        in.names = names_invalid;
        err = s.modify(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid ids size and valid names
        in.ids = ids_invalid_size;
        in.names = names_valid;
        err = s.modify(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for valid ids and invalid names size
        in.ids = ids_valid;
        in.names = names_invalid_size;
        err = s.modify(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for valid ids and valid names
        in.ids = ids_valid;
        in.names = names_valid;
        err = s.modify(in);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);

    }

    /* Test modify with broken url. DlException expected */
    public void testModifyBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        Stocks.StockModifyParam in = new Stocks.StockModifyParam();

        try {
            Stocks.SXMError err = s.modify(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extract */
    public void testExtract() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        int[] ids_valid = {
            1, 1, 1
        };
        int[] ids_invalid = {
            0, 0, 0
        };
        int[] ids_invalid_size = {
            0, 0, 0, 0, 0
        };

        String[] names_valid = {
            "name_valid", "name_valid", "name_valid"
        };
        String[] names_invalid = {
            "n", "n", "n"
        };
        String[] names_invalid_size = {
            "n", "n", "n", "n"
        };

        Stocks.StockRequestParam in = new Stocks.StockRequestParam();
        Stocks.StocksExtractResult out = new Stocks.StocksExtractResult();

        // Check for null ids and null names
        in.ids = null;
        in.names = null;
        Stocks.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for null ids and valid names
        in.ids = ids_valid;
        in.names = null;
        err = s.extract(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid ids and invalid names
        in.ids = ids_invalid;
        in.names = names_invalid;
        err = s.extract(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid ids size and valid names
        in.ids = ids_invalid_size;
        in.names = names_valid;
        err = s.extract(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for valid ids and invalid names size
        in.ids = ids_valid;
        in.names = names_invalid_size;
        err = s.extract(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Check for valid ids and valid names
        in.ids = ids_valid;
        in.names = names_valid;
        err = s.extract(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 3, out.data.length);

        // Object with price
        Stocks.StockObject obj = out.data[0];
        assertEquals("Wrong symbol", "A", obj.symbol);
        assertEquals("Wrong symbol_valid", new Boolean(true), obj.symbol_valid);
        assertEquals("Wrong change", new Integer(3), obj.change);
        assertEquals("Wrong index", new Integer(1), obj.index);
        assertEquals("Wrong price", new Integer(2), obj.price);

        // Object without price
        obj = out.data[1];
        assertEquals("Wrong symbol", "B", obj.symbol);
        assertEquals("Wrong symbol_valid", new Boolean(false), obj.symbol_valid);
        assertEquals("Wrong change", new Integer(2), obj.change);
        assertEquals("Wrong index", new Integer(1), obj.index);
        assertEquals("Wrong price", null, obj.price);

        // Object with 0 price
        obj = out.data[2];
        assertEquals("Wrong symbol", "C", obj.symbol);
        assertEquals("Wrong symbol_valid", new Boolean(true), obj.symbol_valid);
        assertEquals("Wrong change", new Integer(2), obj.change);
        assertEquals("Wrong index", new Integer(1), obj.index);
        assertEquals("Wrong price", new Integer(0), obj.price);
    }

    /* Test extract with broken url. DlException expected */
    public void testExtractBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        Stocks.StockRequestParam in = new Stocks.StockRequestParam();
        Stocks.StocksExtractResult out = new Stocks.StocksExtractResult();

        try {
            Stocks.SXMError err = s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal index */
    public void testIndex() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        Stocks.StockIndexParam out = new Stocks.StockIndexParam();

        // Test index with invalid name
        Stocks.StockNameParam in = new Stocks.StockNameParam();
        in.name = "B";
        Stocks.SXMError err = s.index(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Test index with NULL name
        in = new Stocks.StockNameParam();
        in.name = null;
        err = s.index(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Test index with valid name
        in = new Stocks.StockNameParam();
        in.name = "A";
        err = s.index(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong index", 1, out.index);
    }

    /* Test index with broken url. DlException expected */
    public void testIndexBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        Stocks.StockNameParam in = new Stocks.StockNameParam();
        Stocks.StockIndexParam out = new Stocks.StockIndexParam();

        try {
            Stocks.SXMError err = s.index(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal name */
    public void testName() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        Stocks.StockNameParam out = new Stocks.StockNameParam();

        // Test name with invalid index
        Stocks.StockIndexParam in = new Stocks.StockIndexParam();
        in.index = 0;
        Stocks.SXMError err = s.name(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Test name with valid index
        in = new Stocks.StockIndexParam();
        in.index = 1;
        err = s.name(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong index", "A", out.name);
    }

    /* Test name with broken url. DlException expected */
    public void testNameBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        Stocks.StockNameParam out = new Stocks.StockNameParam();
        Stocks.StockIndexParam in = new Stocks.StockIndexParam();

        try {
            Stocks.SXMError err = s.name(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal symbols */
    public void testSymbols() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        Stocks.StockSymbolsExtractResult out = new Stocks.StockSymbolsExtractResult();

        // Test symbols with null index
        Stocks.StockPrefixParam in = new Stocks.StockPrefixParam();
        in.prefix = null;
        Stocks.SXMError err = s.symbols(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Test name with invalid index
        in = new Stocks.StockPrefixParam();
        in.prefix = "B";
        err = s.symbols(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_PARAM, err);

        // Test symbols with valid index
        in = new Stocks.StockPrefixParam();
        in.prefix = "A";
        err = s.symbols(in, out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);
        Stocks.StockSymbol obj = out.data[0];
        assertEquals("Wrong symbol", "AAA", obj.symbol);
    }

    /* Test symbols with broken url. DlException expected */
    public void testSymbolsBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        Stocks.StockSymbolsExtractResult out = new Stocks.StockSymbolsExtractResult();
        Stocks.StockPrefixParam in = new Stocks.StockPrefixParam();

        try {
            Stocks.SXMError err = s.symbols(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal provider */
    public void testProvider() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        Stocks.StocksProvider out = new Stocks.StocksProvider();

        Stocks.SXMError err = s.provider(out);
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong info", "info", out.info);
    }

    /* Test provider with broken url. DlException expected */
    public void testProviderBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        Stocks.StocksProvider out = new Stocks.StocksProvider();

        try {
            Stocks.SXMError err = s.provider(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal remove */
    public void testRemove() throws DlException {
        Stocks s = getStocks();
        assertNotNull("Null Stocks", s);

        Stocks.SXMError err = s.remove();
        assertEquals("Wrong error code", Stocks.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemoveBroken() throws DlException {
        Stocks s = getBrokenStocks();
        assertNotNull("Null Stocks", s);

        try {
            Stocks.SXMError err = s.remove();
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Stocks.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Stocks.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsStocksStatus event in "stocks" event stream. */
    public void testEvtDsStocksStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Stocks.EvtDsStocksStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Stocks.EvtDsStocksStatus.NAME, e.getName());
        assertTrue(e instanceof Stocks.EvtDsStocksStatus);

        Stocks.EvtDsStocksStatus event = (Stocks.EvtDsStocksStatus)e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsStocksData event in "stocks" event stream. */
    public void testEvtDsStocksData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Stocks.EvtDsStocksData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Stocks.EvtDsStocksData.NAME, e.getName());
        assertTrue(e instanceof Stocks.EvtDsStocksData);

        Stocks.EvtDsStocksData event = (Stocks.EvtDsStocksData)e;

        assertEquals(3, event.getData().index.intValue());
    }

    /* Check there is EvtDsStocksTable event in "stocks" event stream. */
    public void testEvtDsStocksTable0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Stocks.EvtDsStocksTable.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Stocks.EvtDsStocksTable.NAME, e.getName());
        assertTrue(e instanceof Stocks.EvtDsStocksTable);

        Stocks.EvtDsStocksTable event = (Stocks.EvtDsStocksTable)e;

        assertEquals(4, event.getData().type.intValue());
        assertEquals(5, event.getData().param.intValue());
    }
}
