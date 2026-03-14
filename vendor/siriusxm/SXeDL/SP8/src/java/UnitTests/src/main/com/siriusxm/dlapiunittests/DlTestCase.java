
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.Audio;
import com.sxm.sxedl.Dl;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.Parking;
import com.sxm.sxedl.Sport;
import com.sxm.sxedl.SxmEvent;
import com.sxm.sxedl.V2vCrl;
import com.sxm.sxedl.Wxagw;
import com.sxm.sxedl.Wxalerts;
import com.sxm.sxedl.Fuel;
import com.sxm.sxedl.CanFuel;
import com.sxm.sxedl.Movies;
import com.sxm.sxedl.Ev;
import com.sxm.sxedl.Stocks;
import com.sxm.sxedl.WxTab;
import com.sxm.sxedl.Phonetics;
import com.sxm.sxedl.ApgTraffic;
import com.sxm.sxedl.Wbmd;
import com.sxm.sxedl.Wxma;
import com.sxm.sxedl.V2v;
import com.sxm.sxedl.Ivsm;
import com.sxm.sxedl.Ivsm.IvsmSubsType;
import com.sxm.sxedl.Cclogo;
import com.sxm.sxedl.BCatImage;
import com.sxm.sxedl.Gd;
import com.sxm.sxedl.SportsLogo;
import com.sxm.sxedl.Sxe;
import com.sxm.sxedl.Sxi;
import com.sxm.sxedl.States;
import com.sxm.sxedl.Promo;
import com.sxm.sxedl.IOManager;
import com.sxm.sxedl.Images;
import com.sxm.sxedl.FishMap;
import com.sxm.sxedl.remote.AudioRemote;
import com.sxm.sxedl.remote.DlRemote;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.remote.ParkingRemote;
import com.sxm.sxedl.remote.SportRemote;
import com.sxm.sxedl.remote.V2vCrlRemote;
import com.sxm.sxedl.remote.WxagwRemote;
import com.sxm.sxedl.remote.FuelRemote;
import com.sxm.sxedl.remote.CanFuelRemote;
import com.sxm.sxedl.remote.EvRemote;
import com.sxm.sxedl.remote.MoviesRemote;
import com.sxm.sxedl.remote.WxalertsRemote;
import com.sxm.sxedl.remote.StocksRemote;
import com.sxm.sxedl.remote.WxTabRemote;
import com.sxm.sxedl.remote.PhoneticsRemote;
import com.sxm.sxedl.remote.ApgTrafficRemote;
import com.sxm.sxedl.remote.WbmdRemote;
import com.sxm.sxedl.remote.WxmaRemote;
import com.sxm.sxedl.remote.V2vRemote;
import com.sxm.sxedl.remote.IvsmRemote;
import com.sxm.sxedl.remote.CclogoRemote;
import com.sxm.sxedl.remote.BCatImageRemote;
import com.sxm.sxedl.remote.GdRemote;
import com.sxm.sxedl.remote.SportsLogoRemote;
import com.sxm.sxedl.remote.SxeRemote;
import com.sxm.sxedl.remote.SxiRemote;
import com.sxm.sxedl.remote.StatesRemote;
import com.sxm.sxedl.remote.PromoRemote;
import com.sxm.sxedl.remote.IOManagerRemote;
import com.sxm.sxedl.remote.ImagesRemote;
import com.sxm.sxedl.remote.FishMapRemote;

import junit.framework.TestCase;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

        if (mWxagw != null) {
            mWxagw.stop();
        }
        if (mFuel != null) {
            mFuel.stop();
        }
        if (mCanFuel != null) {
            mCanFuel.stop();
        }
        if (mMovies != null) {
            mMovies.stop();
        }
        if (mWxalerts != null) {
            mWxalerts.stop();
        }
        if (mStocks != null) {
            mStocks.stop();
        }
        if (mWxTab != null) {
            mWxTab.stop();
        }
        if (mParking != null) {
            mParking.stop();
        }
        if (mPhonetics != null) {
            mPhonetics.stop();
        }
        if (mApgTraffic != null) {
            mApgTraffic.stop();
        }
        if (mSport != null) {
            mSport.stop();
        }
        if (mWxma != null) {
            mWxma.stop();
        }
        if (mV2v != null) {
            mV2v.stop();
        }
        if (mV2vCrl != null) {
            mV2vCrl.stop();
        }
        if (mWbmd != null) {
            mWbmd.stop();
        }
        if (mIvsm != null) {
            mIvsm.stop();
        }
        if (mCclogo != null) {
            mCclogo.stop();
        }
        if (mBCatImage != null) {
            mBCatImage.stop();
        }
        if (mGd != null) {
            mGd.stop();
        }
        if (mSportsLogo != null) {
            mSportsLogo.stop();
        }
        if(mEv != null) {
            mEv.stop();
        }
        if(mPromo != null) {
            mPromo.stop();
        }
        if (mFishMap != null) {
            mFishMap.stop();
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
        Audio.SXMError err = audio.start(sp);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
    }


    protected Wxagw mWxagw;

    protected Fuel mFuel;

    protected CanFuel mCanFuel;

    protected Movies mMovies;

    protected Ev mEv;

    protected Wxalerts mWxalerts;

    protected Stocks mStocks;

    protected WxTab mWxTab;

    protected Parking mParking;
    protected Phonetics mPhonetics;

    protected ApgTraffic mApgTraffic;

    protected Sport mSport;

    protected Wxma mWxma;

    protected V2v mV2v;

    protected V2vCrl mV2vCrl;

    protected Wbmd mWbmd;

    protected Ivsm mIvsm;

    protected BCatImage mBCatImage;

    protected Cclogo mCclogo;

    protected Gd mGd;

    protected SportsLogo mSportsLogo;

    protected Promo mPromo;

    protected Sxe mSxe;

    protected FishMap mFishMap;

    protected final LinkedList<EventStream> mOpenStreams = new LinkedList<EventStream>();

    public Audio getAudio() throws DlException {
        Audio a = new AudioRemote(getExecutor());
        return a;
    }

    public Audio getBrokenAudio() throws DlException {
        Audio a = new AudioRemote(getBrokenExecutor());
        return a;
    }

    public synchronized BCatImage getBCatImage() throws DlException {
        if (mBCatImage == null) {
            mBCatImage = new BCatImageRemote(getExecutor());
        }
        return mBCatImage;
    }

    public BCatImage getBrokenBCatImage() throws DlException {
        BCatImage a = new BCatImageRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Cclogo getCclogo() throws DlException {
        if (mCclogo == null) {
            mCclogo = new CclogoRemote(getExecutor());
        }
        return mCclogo;
    }

    public Cclogo getBrokenCclogo() throws DlException {
        Cclogo a = new CclogoRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Wxagw getWxagw() throws DlException {
        if (mWxagw == null) {
            mWxagw = new WxagwRemote(getExecutor());
        }
        return mWxagw;
    }

    public Wxagw getBrokenWxagw() throws DlException {
        Wxagw a = new WxagwRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Fuel getFuel() throws DlException {
        if (mFuel == null) {
            mFuel = new FuelRemote(getExecutor());
        }
        return mFuel;
    }

    public Fuel getBrokenFuel() throws DlException {
        Fuel a = new FuelRemote(getBrokenExecutor());
        return a;
    }

    public synchronized CanFuel getCanFuel() throws DlException {
        if (mCanFuel == null) {
            mCanFuel = new CanFuelRemote(getExecutor());
        }
        return mCanFuel;
    }

    public CanFuel getBrokenCanFuel() throws DlException {
        CanFuel a = new CanFuelRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Movies getMovies() throws DlException {
        if (mMovies == null) {
            mMovies = new MoviesRemote(getExecutor());
        }
        return mMovies;
    }

    public Movies getBrokenMovies() throws DlException {
        Movies a = new MoviesRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Ev getEv() throws DlException {
        if (mEv == null) {
            mEv = new EvRemote(getExecutor());
        }
        return mEv;
    }

    public Ev getBrokenEv() throws DlException {
        Ev a = new EvRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Wxalerts getWxAlerts() throws DlException {
        if (mWxalerts == null) {
            mWxalerts = new WxalertsRemote(getExecutor());
        }
        return mWxalerts;
    }

    public Wxalerts getBrokenWxAlerts() throws DlException {
        Wxalerts a = new WxalertsRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Stocks getStocks() throws DlException {
        if (mStocks == null) {
            mStocks = new StocksRemote(getExecutor());
        }
        return mStocks;
    }

    public Stocks getBrokenStocks() throws DlException {
        Stocks a = new StocksRemote(getBrokenExecutor());
        return a;
    }

    public synchronized WxTab getWxTab() throws DlException {
        if (mWxTab == null) {
            mWxTab = new WxTabRemote(getExecutor());
        }
        return mWxTab;
    }

    public WxTab getBrokenWxTab() throws DlException {
        WxTab a = new WxTabRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Parking getParking() throws DlException {
        if (mParking == null) {
            mParking = new ParkingRemote(getExecutor());
        }
        return mParking;
    }

    public Parking getBrokenParking() throws DlException {
        Parking a = new ParkingRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Phonetics getPhonetics() throws DlException {
        if (mPhonetics == null) {
            mPhonetics = new PhoneticsRemote(getExecutor());
        }
        return mPhonetics;
    }

    public Phonetics getBrokenPhonetics() throws DlException {
        Phonetics a = new PhoneticsRemote(getBrokenExecutor());
        return a;
    }

    public synchronized ApgTraffic getApgTraffic() throws DlException {
        if (mApgTraffic == null) {
            mApgTraffic = new ApgTrafficRemote(getExecutor());
        }
        return mApgTraffic;
    }

    public ApgTraffic getBrokenApgTraffic() throws DlException {
        ApgTraffic a = new ApgTrafficRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Sport getSports() throws DlException {
        if (mSport == null) {
            mSport = new SportRemote(getExecutor());
        }
        return mSport;
    }

    public Sport getBrokenSports() throws DlException {
        Sport a = new SportRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Wxma getWxma() throws DlException {
        if (mWxma == null) {
            mWxma = new WxmaRemote(getExecutor());
        }
        return mWxma;
    }

    public Wxma getBrokenWxma() throws DlException {
        Wxma a = new WxmaRemote(getBrokenExecutor());
        return a;
    }

    public synchronized V2v getV2v() throws DlException {
        if (mV2v == null) {
            mV2v = new V2vRemote(getExecutor());
        }
        return mV2v;
    }

    public V2v getBrokenV2v() throws DlException {
        V2v a = new V2vRemote(getBrokenExecutor());
        return a;
    }

    public synchronized V2vCrl getV2vCrl() throws DlException {
        if (mV2vCrl == null) {
            mV2vCrl = new V2vCrlRemote(getExecutor());
        }
        return mV2vCrl;
    }

    public V2vCrl getBrokenV2vCrl() throws DlException {
        V2vCrl a = new V2vCrlRemote(getBrokenExecutor());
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

    public synchronized Ivsm getIvsm() throws DlException {
        if (mIvsm == null) {
            mIvsm = new IvsmRemote(getExecutor());
        }
        return mIvsm;
    }

    public Ivsm getBrokenIvsm() throws DlException {
        Ivsm a = new IvsmRemote(getBrokenExecutor());
        return a;
    }

    public synchronized Gd getGd() throws DlException {
        if (mGd == null) {
            mGd = new GdRemote(getExecutor());
        }
        return mGd;
    }

    public Gd getBrokenGd() throws DlException {
        Gd a = new GdRemote(getBrokenExecutor());
        return a;
    }

    public synchronized SportsLogo getSportsLogo() throws DlException {
        if (mSportsLogo == null) {
            mSportsLogo = new SportsLogoRemote(getExecutor());
        }
        return mSportsLogo;
    }

    public SportsLogo getBrokenSportsLogo() throws DlException {
        SportsLogo a = new SportsLogoRemote(getBrokenExecutor());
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

    public States getStates() throws DlException {
        States a = new StatesRemote(getExecutor());
        return a;
    }

    public States getBrokenStates() throws DlException {
        States a = new StatesRemote(getBrokenExecutor());
        return a;
    }

    public Promo getPromo() throws DlException {
        if (mPromo == null) {
            mPromo = new PromoRemote(getExecutor());
        }
        return mPromo;
    }

    public Promo getBrokenPromo() throws DlException {
        Promo a = new PromoRemote(getBrokenExecutor());
        return a;
    }

    public IOManager getIOManager() throws DlException {
        IOManager a = new IOManagerRemote(getExecutor());
        return a;
    }

    public IOManager getBrokenIOManager() throws DlException {
        IOManager a = new IOManagerRemote(getBrokenExecutor());
        return a;
    }

    public Images getImages() throws DlException {
        Images a = new ImagesRemote(getExecutor());
        return a;
    }

    public Images getBrokenImages() throws DlException {
        Images a = new ImagesRemote(getBrokenExecutor());
        return a;
    }

    public synchronized FishMap getFishMap() throws DlException {
        if (mFishMap == null) {
            mFishMap = new FishMapRemote(getExecutor());
        }
        return mFishMap;
    }

    public FishMap getBrokenFishMap() throws DlException {
        FishMap a = new FishMapRemote(getBrokenExecutor());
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
