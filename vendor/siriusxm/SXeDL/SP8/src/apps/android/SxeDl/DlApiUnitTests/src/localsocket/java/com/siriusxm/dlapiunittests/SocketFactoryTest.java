package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.remote.http.HttpConnectionFactory;
import com.sxm.sxedl.remote.http.HttpConnectionFamily;
import com.sxm.sxedl.remote.http.HttpExecutor;
import com.sxm.sxedl.remote.localsocket.DefaultLocalSocketConnectionFamily;
import java.io.IOException;
import java.net.HttpURLConnection;
import junit.framework.TestCase;

public class SocketFactoryTest extends TestCase  {

    private static final String TEST_ADDR = "$TestAddr";
    private TestConnectionFactory mTestConnectionFactory = new TestConnectionFactory();
    private TestSocketConnectionFamily mTestSocketConnectionFamily = new TestSocketConnectionFamily();

    public class TestConnectionFactory implements HttpConnectionFactory {
        @Override
        public HttpURLConnection getConnection(String path) throws IOException {
            return null;
        }
    }
 
    public class TestSocketConnectionFamily implements HttpConnectionFamily {
        @Override
        public HttpConnectionFactory getForAddress(String addr) {
            if (TEST_ADDR.equals(addr)) {
                return mTestConnectionFactory;
            }
            return null;
        }
    }
    
    public void testRegister()  {
        assertFalse(HttpExecutor.getConnectionFactory(TEST_ADDR) == mTestConnectionFactory);
        HttpExecutor.registerFamily(mTestSocketConnectionFamily);
        assertTrue(HttpExecutor.getConnectionFactory(TEST_ADDR) == mTestConnectionFactory);
        assertFalse(HttpExecutor.getConnectionFactory("not" + TEST_ADDR) == mTestConnectionFactory);
        HttpExecutor.unregisterFamily(mTestSocketConnectionFamily);
        assertFalse(HttpExecutor.getConnectionFactory(TEST_ADDR) == mTestConnectionFactory);
    }

    @Override
    protected void tearDown() throws Exception {
        HttpExecutor.unregisterFamily(mTestSocketConnectionFamily);
        super.tearDown();
    }

    @Override
    public void setUp() throws Exception {
        super.setUp();
    }

}
