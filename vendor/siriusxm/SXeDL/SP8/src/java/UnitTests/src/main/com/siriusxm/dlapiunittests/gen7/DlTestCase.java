package com.siriusxm.dlapiunittests.gen7;

import com.sxm.sxedl.Audio;
import com.sxm.sxedl.Dl;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.Fwu;
import com.sxm.sxedl.SxmEvent;
import com.sxm.sxedl.Epg;
import com.sxm.sxedl.IPAuth;
import com.sxm.sxedl.Sxe;
import com.sxm.sxedl.Sxi;
import com.sxm.sxedl.Wbmd;
import com.sxm.sxedl.remote.AudioRemote;
import com.sxm.sxedl.remote.DlRemote;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.remote.FwuRemote;
import com.sxm.sxedl.remote.EpgRemote;
import com.sxm.sxedl.remote.IPAuthRemote;
import com.sxm.sxedl.remote.SxeRemote;
import com.sxm.sxedl.remote.SxiRemote;
import com.sxm.sxedl.remote.WbmdRemote;

import com.siriusxm.dlapiunittests.ExecutionFactory;

import junit.framework.TestCase;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedList;


public abstract class DlTestCase extends TestCase {

    protected Executor getExecutor() {
        return ExecutionFactory.getExecutor();
    }

    protected Executor getBrokenExecutor() {
        return ExecutionFactory.getBrokenExecutor();
    }

    protected EventStream getEventStream(String name, Class<?>[] eventClasses) {
        EventStream eventStream = ExecutionFactory.getEventStream(name, eventClasses);
        synchronized (mOpenStreams) {
            mOpenStreams.add(eventStream);
            return eventStream;
        }
    }

    @Override
    protected void tearDown() throws Exception {
        synchronized (mOpenStreams) {
            for (EventStream stream : mOpenStreams) {
                stream.close();
            }
            mOpenStreams.clear();
        }

        if (mFwu != null) {
            mFwu.stop();
        }
		
		if(mEpg != null) {
            mEpg.stop();
        }


        Audio audio = new AudioRemote(getExecutor());
        Audio.AudioStopParams sp = new Audio.AudioStopParams();
        sp.pdMode = Audio.PowerDownMode.POWER_MODE_DOWN;
        audio.stop(sp);

        super.tearDown();
    }

    @Override
    public void setUp() throws Exception {
        super.setUp();

        Dl dl = new DlRemote(getExecutor());

        Dl.DlVersion ver = new Dl.DlVersion();
        dl.version(ver);
        if(ver.version.matches("SXE_DL(.{0,3})_V(.?)(\\.\\d{2})(\\.\\d{2}).*") != true) {
            throw new DlException("Unsupported DL Remote version (expected: SXE_DL[IPZ]_VW.XX.XX[SUFFIX]): " + ver.version);
        }
        if(ver.apiVersion.matches("\\d+.\\d{2}") != true) {
            throw new DlException("Unsupported DL Remote API version: " + ver.apiVersion);
        }
        if(ver.minorVersion <= 0) {
            throw new DlException("Unsupported DL Remote Minor version (expected integer value): " + ver.minorVersion);
        }
        if(ver.majorVersion <= 0) {
            throw new DlException("Unsupported DL Remote Major version (expected integer value): " + ver.majorVersion);
        }
        if(ver.incVersion < 0) {
            throw new DlException("Unsupported DL Remote Incremental version (expected integer value): " + ver.incVersion);
        }
        if(ver.releaseDay <= 0) {
            throw new DlException("Unsupported DL Remote Release Day (expected integer value): " + ver.releaseDay);
        }
        if(ver.releaseMonth <= 0) {
            throw new DlException("Unsupported DL Remote Release Month (expected integer value): " + ver.releaseMonth);
        }
        if(ver.releaseYear <= 0) {
            throw new DlException("Unsupported DL Remote Release Year (expected integer value): " + ver.releaseYear);
        }

        Audio audio = new AudioRemote(getExecutor());
        Audio.AudioStartParams sp = new Audio.AudioStartParams();
        audio.start(sp);
    }


    protected Epg mEpg;
    protected Fwu mFwu;

    protected final LinkedList<EventStream> mOpenStreams = new LinkedList<EventStream>();

    public Audio getAudio() throws DlException {
        Audio a = new AudioRemote(getExecutor());
        return a;
    }

    public Audio getBrokenAudio() throws DlException {
        Audio a = new AudioRemote(getBrokenExecutor());
        return a;
    }

    public Wbmd getWbmd() throws DlException {
        Wbmd a = new WbmdRemote(getExecutor());
        return a;
    }

    public Wbmd getBrokenWbmd() throws DlException {
        Wbmd a = new WbmdRemote(getBrokenExecutor());
        return a;
    }
	
	public synchronized Epg getEpg() throws DlException {
        if (mEpg == null) {
            mEpg = new EpgRemote(getExecutor());
        }
        return mEpg;
    }
	

    public Epg getBrokenEpg() throws DlException {
        Epg a = new EpgRemote(getBrokenExecutor());
        return a;
    }
	
	    public Fwu getFwu() throws DlException {
        if (mFwu == null) {
            mFwu = new FwuRemote(getExecutor());
        }
        return mFwu;
    }

    public Fwu getBrokenFwu() throws DlException {
        Fwu a = new FwuRemote(getBrokenExecutor());
        return a;
    }
	
	    public IPAuth getIPAuth() throws DlException {
        IPAuth a = new IPAuthRemote(getExecutor());
        return a;
    }

    public IPAuth getBrokenIPAuth() throws DlException {
        IPAuth a = new IPAuthRemote(getBrokenExecutor());
        return a;
    }
    
    public Sxe getSxe() throws DlException {
        Sxe a = new SxeRemote(getExecutor());
        return a;
    }

    public Sxe getBrokenSxe() throws DlException {
        Sxe a = new SxeRemote(getBrokenExecutor());
        return a;
    }
    public Sxi getSxi() throws DlException {
        Sxi a = new SxiRemote(getExecutor());
        return a;
    }

    public Sxi getBrokenSxi() throws DlException {
        Sxi a = new SxiRemote(getBrokenExecutor());
        return a;
    }

    public static SxmEvent fetchEvent(final EventStream es, String name, final long timeoutMs) throws DlException {
        Thread timeoutThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(timeoutMs);
                    if (!Thread.interrupted()) {
                        es.close();
                    }
                } catch (InterruptedException e) {
                } catch (IOException e) {
                }
            }
        });
        timeoutThread.start();

        SxmEvent e = es.read();
        for (; e.getName().equals(name) == false; e = es.read())
            ;

        timeoutThread.interrupt();

        if (e.getName().equals(name)) {
            return e;
        } else {
            return null;
        }
    }

    public static boolean checkBinary(InputStream inst, byte testValue) {
        boolean flag = true;
        byte[] b = new byte[1024];
        int k;
        try {
            while ((k = inst.read(b)) > 0) {
                for (int i = 0; i < k; i++) {
                    assertEquals(testValue, b[i]);
                    if (b[i] != testValue) {
                        flag = false;
                        break;
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            flag = false;
            fail(e.getMessage());
        }
        return flag;
    }

    public static boolean checkArray(int[] array, int expectedSize) {
        if(array == null || array.length != expectedSize) {
            return false;
        }
        for(int i = 0; i < expectedSize; i++) {
            if (array[i] != i + 1) {
                return false;
            }
        }
        return true;
    }
    
    public static int[] getArray(int size, int shift) {
        int[] array = new int[size];
        for(int i = 0; i < array.length; i++) {
            array[i] = i + shift;
        }
        return array;
    }
    
    public static int[] getArray(int size) {
        return getArray(size, 1);
    }
}