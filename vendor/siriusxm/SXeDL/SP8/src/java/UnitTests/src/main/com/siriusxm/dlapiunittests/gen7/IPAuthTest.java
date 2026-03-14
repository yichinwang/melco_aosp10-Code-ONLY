package com.siriusxm.dlapiunittests.gen7;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.IPAuth;
import com.sxm.sxedl.SxmEvent;
import com.sxm.sxedl.remote.Executor;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import java.io.IOException;

public class IPAuthTest extends DlTestCase {
	
    private EventStream getEventStream() {
        return getEventStream(IPAuth.SERVICE_NAME, IPAuth.EVENTS);
    }

    /* Test normal state */
    public void testState() throws DlException {
        IPAuth s = getIPAuth();
        assertNotNull("Null IPAuth", s);

        IPAuth.SXMError err = s.authState();
        assertEquals("Wrong error code", IPAuth.SXMError.SXM_ERR_OK, err);
    }

    /* Test state with broken url. DlException expected */
    public void testStateBroken() throws DlException {
        IPAuth s = getBrokenIPAuth();
        assertNotNull("Null IPAuth", s);

        try {
            s.authState();
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal auth */
    public void testAuthOK() throws DlException {
        IPAuth s = getIPAuth();
        assertNotNull("Null IPAuth", s);

        IPAuth.IPDeviceAuthIn auth = new IPAuth.IPDeviceAuthIn();
        auth.challengeRequest = new int[1];
        auth.challengeRequest[0] = 1;
        IPAuth.SXMError err = s.deviceAuth(auth);
        assertEquals("Wrong error code", IPAuth.SXMError.SXM_ERR_OK, err);
    }

    /* Test auth with broken url. DlException expected */
    public void testAuthOKBroken() throws DlException {
        IPAuth s = getBrokenIPAuth();
        assertNotNull("Null IPAuth", s);

        try {
            IPAuth.IPDeviceAuthIn auth = new IPAuth.IPDeviceAuthIn();
            auth.challengeRequest = new int[1];
            auth.challengeRequest[0] = 1;
            s.deviceAuth(auth);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test invalid auth */
    public void testAuthNOK() throws DlException {
        IPAuth s = getIPAuth();
        assertNotNull("Null IPAuth", s);

        IPAuth.IPDeviceAuthIn auth = new IPAuth.IPDeviceAuthIn();
        auth.challengeRequest = new int[0];
        IPAuth.SXMError err = s.deviceAuth(auth);
        assertEquals("Wrong error code", IPAuth.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test invalid auth with broken url. DlException expected */
    public void testAuthNOKBroken() throws DlException {
        IPAuth s = getBrokenIPAuth();
        assertNotNull("Null IPAuth", s);

        try {
            IPAuth.IPDeviceAuthIn auth = new IPAuth.IPDeviceAuthIn();
            auth.challengeRequest = new int[0];
            s.deviceAuth(auth);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             IPAuth.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(IPAuth.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    static AtomicBoolean sIpauthFetchInProgress = new AtomicBoolean(true);
    static AtomicReference<SxmEvent> sIpauthFetchEventEvt = new AtomicReference();

    private SxmEvent ipauthFetchEvent(final EventStream es, final String name, final long timeoutMs) throws DlException, InterruptedException {
        sIpauthFetchInProgress.set(true);
        sIpauthFetchEventEvt.set(null);
        Thread timeoutThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    SxmEvent e;
                    for (e = es.read(); e.getName().equals(name) == false; e = es.read())
                        ;
                    
                    sIpauthFetchEventEvt.set(e);
                    sIpauthFetchInProgress.set(false);
                } catch (IOException ex) {
                }
            }
        });
        timeoutThread.start();

        Thread.sleep(10);

        IPAuth ip = getIPAuth();
        assertNotNull("Null IPAuth", ip);

        if (name.equals(IPAuth.EvtIpauthState.NAME)) {
            IPAuth.SXMError err = ip.authState();
            assertEquals("Wrong error code", IPAuth.SXMError.SXM_ERR_OK, err);
        } else if (name.equals(IPAuth.EvtIpauthDeviceauth.NAME)) {
            IPAuth.IPDeviceAuthIn auth = new IPAuth.IPDeviceAuthIn();
            auth.challengeRequest = new int[1];
            auth.challengeRequest[0] = 1;
            IPAuth.SXMError err = ip.deviceAuth(auth);
            assertEquals("Wrong error code", IPAuth.SXMError.SXM_ERR_OK, err);
        }

        long i = timeoutMs;
        while( sIpauthFetchInProgress.get() && i>0) {
            Thread.sleep(10);
            i -= 10;
        }

        timeoutThread.interrupt();

        if (sIpauthFetchEventEvt.get().getName().equals(name)) {
            return sIpauthFetchEventEvt.get();
        } else {
            return null;
        }
    }

    /* Check there is EvtIpauthState event in "ipauth" event stream. */
    public void testEvtIpauthState0() throws DlException, IOException, InterruptedException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        // stream-id event is the first event, wait for it to make sure stream is opened
        s.read(); 

        SxmEvent e = ipauthFetchEvent(s, IPAuth.EvtIpauthState.NAME, 2 * 1000);
        s.close();
        assertNotNull("Null SxmEvent", e);
        assertEquals(IPAuth.EvtIpauthState.NAME, e.getName());
        assertTrue(e instanceof IPAuth.EvtIpauthState);

        IPAuth.EvtIpauthState event = (IPAuth.EvtIpauthState)e;
        
        assertTrue("EvtIpauthState: authStatePellet.length <= 0", event.getData().authStatePellet.length > 0);
    }

    /* Check there is EvtIpauthDeviceauth event in "ipauth" event stream. */
    public void testEvtIpauthDeviceauth0() throws DlException, IOException, InterruptedException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        // stream-id event is the first event, wait for it to make sure stream is opened
        s.read();

        SxmEvent e = ipauthFetchEvent(s, IPAuth.EvtIpauthDeviceauth.NAME, 2 * 1000);
        s.close();
        assertNotNull("Null SxmEvent", e);
        assertEquals(IPAuth.EvtIpauthDeviceauth.NAME, e.getName());
        assertTrue(e instanceof IPAuth.EvtIpauthDeviceauth);

        IPAuth.EvtIpauthDeviceauth event = (IPAuth.EvtIpauthDeviceauth)e;
        
        assertTrue("EvtIpauthDeviceauth: challengeResponse.length <= 0", event.getData().challengeResponse.length > 0);
        assertEquals("EvtIpauthDeviceauth: challengeResponse[0] is incorrect", 1, event.getData().challengeResponse[0]);
    }
}
