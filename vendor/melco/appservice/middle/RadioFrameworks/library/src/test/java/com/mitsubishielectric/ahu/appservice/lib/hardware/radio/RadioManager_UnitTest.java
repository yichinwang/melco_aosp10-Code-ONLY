package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.IBinderStub;
import com.test.TestUtils;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_UnitTest {

    @Mock
    IRadioService iRadioService = Mockito.mock(IRadioService.class);

    @Mock
    Context mContext = Mockito.mock(Context.class);

    @Mock
    IBinder mBinder = Mockito.mock(IBinder.class);

    @InjectMocks
    RadioManager mRadioManager;

    IRadioService mIRadioService;
    ITuner mITuner;
    ITunerDiag mITunerDiag;
    RadioTuner.Callback mCallback;
    RadioTunerDiag.Callback mDiagCalback;
    Handler mHandler;

    @Before
    public void setup() {
        try {
            mRadioManager = RadioManager.getInstance();
            mITuner = ITuner.Stub.asInterface(new IBinderStub());
            mITunerDiag = ITunerDiag.Stub.asInterface(new IBinderStub());
            mIRadioService = new IRadioServiceStubForOpenSession();
            mCallback = new RadioTuner.Callback(){};
            mDiagCalback = new RadioTunerDiag.Callback(){};
            mHandler = new Handler();
            Field field = mRadioManager.getClass().getDeclaredField("mService");
            field.setAccessible(true);
            field.set(mRadioManager, mIRadioService);
        } catch (Exception ex) {

        }
    }

    /*
     * UnitTest_openSession_1
     */

    @Test
    public void UnitTest_openSession_1() {
        RadioTuner radioTuner = mRadioManager.openSession(mCallback, mHandler);
        boolean result = false;
        if(radioTuner != null) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_openSession_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_openSession_2() {
        RadioTuner radioTuner = mRadioManager.openSession(null, mHandler);
        boolean result = false;
        if(radioTuner != null) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_openSession_3
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_openSession_3() {
        RadioTuner radioTuner = mRadioManager.openSession(mCallback, null);
        boolean result = false;
        if(radioTuner != null) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_openSession_4
     */

    @Test
    public void UnitTest_openSession_4() throws Exception  {
        TunerCallbackAdapter halCallback = new TunerCallbackAdapter(mCallback, mHandler);
        RadioManager radioManager = RadioManager.getInstance();

        IRadioServiceStubForOpenSession iRadioServiceStubForOpenSession = new IRadioServiceStubForOpenSession();
        iRadioServiceStubForOpenSession.setResultFlag(IRadioServiceStubForOpenSession.NULL_RESULT);

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, iRadioServiceStubForOpenSession);

        assertEquals( null, radioManager.openSession(mCallback, mHandler) );
    }

    /*
     * UnitTest_openSession_5
     */

    @Test
    public void UnitTest_openSession_5() throws Exception {
        TunerCallbackAdapter halCallback = new TunerCallbackAdapter(mCallback, mHandler);
        RadioManager radioManager = RadioManager.getInstance();

        IRadioServiceStubForOpenSession iRadioServiceStubForOpenSession = new IRadioServiceStubForOpenSession();
        iRadioServiceStubForOpenSession.setException(IRadioServiceStubForOpenSession.REMOTE_EXCEPTION);

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, iRadioServiceStubForOpenSession);

        assertEquals( null, radioManager.openSession(mCallback, mHandler) );
    }

    /*
     * UnitTest_openSession_6
     */

    @Test
    public void UnitTest_openSession_6() throws Exception {

        RadioManager radioManager = RadioManager.getInstance();
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, null);

        assertEquals( null, radioManager.openSession(mCallback, mHandler) );
    }

    /*
     * UnitTest_openSession_7
     */

    @Test
    public void UnitTest_openSession_7() throws Exception {
        TunerCallbackAdapter halCallback = new TunerCallbackAdapter(mCallback, mHandler);
        RadioManager radioManager = RadioManager.getInstance();

        IRadioServiceStubForOpenSession iRadioServiceStubForOpenSession = new IRadioServiceStubForOpenSession();
        iRadioServiceStubForOpenSession.setException(IRadioServiceStubForOpenSession.PROPERTIES_REMOTE_EXCEPTION);

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, iRadioServiceStubForOpenSession);

        assertEquals( null, radioManager.openSession(mCallback, mHandler) );
    }

    /*
     * UnitTest_openDiagSession_1
     */

    @Test
    public void UnitTest_openDiagSession_1() {
        assertNotNull(mRadioManager.openDiagSession(mDiagCalback, mHandler));
    }

    /*
     * UnitTest_openDiagSession_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_openDiagSession_2() {
        assertNull(mRadioManager.openSession(null, mHandler));
    }

    /*
     * UnitTest_openDiagSession_3
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_openDiagSession_3() {
        assertNull(mRadioManager.openSession(mCallback, null));
    }

    /*
     * UnitTest_openDiagSession_4
     */

    @Test
    public void UnitTest_openDiagSession_4()  throws Exception  {
        RadioManager radioManager = RadioManager.getInstance();

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, null);

        assertNull(radioManager.openDiagSession(mDiagCalback, mHandler));
    }

    /*
     * UnitTest_openDiagSession_5
     */

    @Test
    public void UnitTest_openDiagSession_5()  throws Exception  {
        //Mockito.when(iRadioService.openDiagSession(mDiagCalback)).thenReturn(RadioCommon.STATUS_OK);
        RadioTunerDiag.Callback callback = null;
        boolean result = false;
//        if(radioTunerDiag != null) {
//            result = true;
//        }
        try {
            RadioTunerDiag radioTunerDiag = mRadioManager.openDiagSession(callback, mHandler);
        }catch (IllegalArgumentException e){
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_openDiagSession_6
     */

    @Test
    public void UnitTest_openDiagSession_6()  throws Exception  {
        //Mockito.when(iRadioService.openDiagSession(mDiagCalback)).thenReturn(RadioCommon.STATUS_OK);
        boolean result = false;
        try {
            RadioTunerDiag radioTunerDiag = mRadioManager.openDiagSession(mDiagCalback, null);
        }catch (IllegalArgumentException e){
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_openDiagSession_7
     */

    @Test
    public void UnitTest_openDiagSession_7()  throws Exception  {
        RadioManager radioManager = RadioManager.getInstance();

        IRadioServiceStubForOpenSession iRadioServiceStubForOpenSession = new IRadioServiceStubForOpenSession();
        iRadioServiceStubForOpenSession.setException(IRadioServiceStubForOpenSession.REMOTE_EXCEPTION);

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, iRadioServiceStubForOpenSession);

        assertEquals(null, radioManager.openDiagSession(mDiagCalback, mHandler));
    }

    /*
     * UnitTest_openDiagSession_8
     */

    @Test
    public void UnitTest_openDiagSession_8()  throws Exception  {
        RadioManager radioManager = RadioManager.getInstance();

        IRadioServiceStubForOpenSession iRadioServiceStubForOpenSession = new IRadioServiceStubForOpenSession();
        iRadioServiceStubForOpenSession.setResultFlag(IRadioServiceStubForOpenSession.NULL_RESULT);

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, iRadioServiceStubForOpenSession);

        assertEquals(null, radioManager.openDiagSession(mDiagCalback, mHandler));
    }

    /*
     * UnitTest_openDiagSession_9
     */

    @Test
    public void UnitTest_openDiagSession_9()  throws Exception  {
        RadioManager radioManager = RadioManager.getInstance();

        IRadioServiceStubForOpenSession iRadioServiceStubForOpenSession = new IRadioServiceStubForOpenSession();
        iRadioServiceStubForOpenSession.setException(IRadioServiceStubForOpenSession.PROPERTIES_REMOTE_EXCEPTION);

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, iRadioServiceStubForOpenSession);

        assertEquals(null, radioManager.openDiagSession(mDiagCalback, mHandler));
    }

    /*
     * UnitTest_getProperties_1
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getProperties_1() throws Exception {

        // FM/AM/DAB
        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FM BandDescriptor
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AM BandDescriptor
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DAB
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.ModuleProperties moduleProperties = new RadioManager.ModuleProperties(
                    1,
                    "UnitTest",
        
                    "melco",
                    "ExtendedRadioFramework",
                    "00.00.01.00",
                    "14564812315",
        
                    bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
                    supportedIdentifierTypes,
                    vendorInfos,
                    tunerProperties
                );

        Mockito.when(iRadioService.getProperties()).thenReturn(moduleProperties);

        assertEquals(moduleProperties, mRadioManager.getProperties());
    }

    /*
     * UnitTest_getProperties_2
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getProperties_2() throws Exception {

        // FM/AM/DAB
        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMBandDescriptor
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                87500,
                10800,
                100,
                100,
                true,
                RadioStandard.DEEMPHASIS_D50,
                RadioStandard.RDS_TYPE_RDS
        ));
        // AMBandDescriptor
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                531,
                1629,
                9,
                9,
                true,
                false,                  // TI Support (japan only)
                false                   // TI Announcement Support (japan only)
        ));
        // DABBandDescriptor
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                0,
                0,
                0,
                0,
                false,
                null,
                RadioStandard.SERVICELINK_TYPE_ON
        ));

        int[] supportedIdentifierTypes = {
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
                ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
                ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.ModuleProperties moduleProperties = new RadioManager.ModuleProperties(
                1,
                "UnitTest",

                "melco",
                "ExtendedRadioFramework",
                "00.00.01.00",
                "14564812315",

                bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
                supportedIdentifierTypes,
                vendorInfos,
                tunerProperties
        );

        Mockito.when(iRadioService.getProperties()).thenReturn(moduleProperties);


        Field field = mRadioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(mRadioManager, null);

        RadioManager.ModuleProperties result = null;

        assertEquals(result, mRadioManager.getProperties());
    }

    /*
     * UnitTest_factoryReset_1
     */

    @Test
    public void UnitTest_factoryReset_1() throws Exception {

        Mockito.when(iRadioService.factoryReset(RadioManager.RESET_TYPE_FACTORY)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_OK, mRadioManager.factoryReset());
    }

    /*
     * UnitTest_factoryReset_2
     */

    @Test
    public void UnitTest_factoryReset_2() throws Exception {

        Mockito.when(iRadioService.factoryReset(RadioManager.RESET_TYPE_FACTORY)).thenReturn(RadioCommon.STATUS_OK);

        Field field = mRadioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(mRadioManager, null);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mRadioManager.factoryReset());
    }

    /*
     * UnitTest_factoryReset_3
     */

    @Test
    public void UnitTest_factoryReset_3() throws Exception {

        RadioManager radioManager = RadioManager.getInstance();

        IRadioServiceStubForOpenSession iRadioServiceStubForOpenSession = new IRadioServiceStubForOpenSession();
        iRadioServiceStubForOpenSession.setException(IRadioServiceStubForOpenSession.REMOTE_EXCEPTION);

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, iRadioServiceStubForOpenSession);

        assertEquals(RadioCommon.STATUS_ERROR, radioManager.factoryReset());
    }

    /*
     * UnitTest_userDataReset_1
     */

    @Test
    public void UnitTest_userDataReset_1() throws Exception {

        Mockito.when(iRadioService.factoryReset(RadioManager.RESET_TYPE_USERDATARESET)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioManager.RESET_TYPE_USERDATARESET, mRadioManager.userDataReset());
    }

    /*
     * UnitTest_userDataReset_2
     */

    @Test
    public void UnitTest_userDataReset_2() throws Exception {

        RadioManager radioManager = RadioManager.getInstance();

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, null);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, radioManager.userDataReset());
    }

    /*
     * UnitTest_userDataReset_3
     */

    @Test
    public void UnitTest_userDataReset_3() throws Exception {

        RadioManager radioManager = RadioManager.getInstance();

        IRadioServiceStubForOpenSession iRadioServiceStubForOpenSession = new IRadioServiceStubForOpenSession();
        iRadioServiceStubForOpenSession.setException(IRadioServiceStubForOpenSession.REMOTE_EXCEPTION);

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, iRadioServiceStubForOpenSession);

        assertEquals(RadioCommon.STATUS_ERROR, radioManager.userDataReset());
    }

    /*
     * UnitTest_setAnnouncementListener_1
     */

    @Test
    public void UnitTest_setAnnouncementListener_1() {

        RadioAnnouncement.onAnnouncementUpdatedListener listener = new RadioAnnouncement.onAnnouncementUpdatedListener(){

            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> arg0) {

            }
        };

        Set<Integer> enabledAnnouncementTypes = new HashSet<>();
        enabledAnnouncementTypes.add(1);

        assertEquals(RadioCommon.STATUS_OK, mRadioManager.setAnnouncementListener(enabledAnnouncementTypes, listener));
    }

    /*
     * UnitTest_setAnnouncementListener_2
     */

    @Test
    public void UnitTest_setAnnouncementListener_2() throws Exception {

        RadioAnnouncement.onAnnouncementUpdatedListener listener = new RadioAnnouncement.onAnnouncementUpdatedListener(){

            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> arg0) {

            }
        };

        Field field = mRadioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(mRadioManager, null);

        Set<Integer> enabledAnnouncementTypes = new HashSet<>();
        enabledAnnouncementTypes.add(1);

        assertEquals( RadioCommon.STATUS_INVALID_OPERATION, mRadioManager.setAnnouncementListener(enabledAnnouncementTypes, listener));
    }

    /*
     * UnitTest_setAnnouncementListener_3
     */

    @Test
    public void UnitTest_setAnnouncementListener_3() {

        RadioAnnouncement.onAnnouncementUpdatedListener listener = new RadioAnnouncement.onAnnouncementUpdatedListener(){

            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> arg0) {

            }
        };

        Set<Integer> enabledAnnouncementTypes = null;

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mRadioManager.setAnnouncementListener(enabledAnnouncementTypes, listener));
    }

    /*
     * UnitTest_setAnnouncementListener_4
     */

    @Test
    public void UnitTest_setAnnouncementListener_4() {

        RadioAnnouncement.onAnnouncementUpdatedListener listener = null;

        Set<Integer> enabledAnnouncementTypes = new HashSet<>();
        enabledAnnouncementTypes.add(1);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mRadioManager.setAnnouncementListener(enabledAnnouncementTypes, listener));
    }

    /*
     * UnitTest_setAnnouncementListener_5
     */

    @Test
    public void UnitTest_setAnnouncementListener_5() {

        Executor executor = Mockito.mock(Executor.class);
        RadioAnnouncement.onAnnouncementUpdatedListener listener = new RadioAnnouncement.onAnnouncementUpdatedListener(){

            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> arg0) {

            }
        };

        HashSet<Integer> announcement = new HashSet<Integer>();
        announcement.add(1);

        assertEquals(RadioCommon.STATUS_OK, mRadioManager.setAnnouncementListener(executor, announcement, listener));
    }

    /*
     * UnitTest_setAnnouncementListener_6
     */

    @Test
    public void UnitTest_setAnnouncementListener_6() throws Exception  {

        RadioAnnouncement.onAnnouncementUpdatedListener listener = new RadioAnnouncement.onAnnouncementUpdatedListener(){

            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> arg0) {

            }
        };

        RadioManager radioManager = Mockito.mock(RadioManager.class);
        Mockito.when(radioManager.setAnnouncementListener(any(), any(), any())).thenReturn(RadioCommon.STATUS_OK);
        HashSet<Integer> announcement = new HashSet<Integer>();
        announcement.add(1);

        Field field = mRadioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(mRadioManager, null);

        assertEquals(RadioCommon.STATUS_OK, radioManager.setAnnouncementListener(announcement, listener));
    }

    /*
     * UnitTest_setAnnouncementListener_7
     */

    @Test
    public void UnitTest_setAnnouncementListener_7() throws Exception {

        Executor executor = Mockito.mock(Executor.class);
        RadioAnnouncement.onAnnouncementUpdatedListener listener = new RadioAnnouncement.onAnnouncementUpdatedListener(){

            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> arg0) {

            }
        };

        HashSet<Integer> announcement = new HashSet<Integer>();
        announcement.add(1);

        IRadioServiceStubForOpenSession iRadioServiceStubForOpenSession = new IRadioServiceStubForOpenSession();
        iRadioServiceStubForOpenSession.setResultFlag(IRadioServiceStubForOpenSession.NULL_RESULT);

        Field field = mRadioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(mRadioManager, iRadioServiceStubForOpenSession);

        assertEquals(RadioCommon.STATUS_ERROR, mRadioManager.setAnnouncementListener(executor, announcement, listener));
    }

    /*
     * UnitTest_setAnnouncementListener_8
     */

    @Test
    public void UnitTest_setAnnouncementListener_8() throws Exception {

        Executor executor = Mockito.mock(Executor.class);
        RadioAnnouncement.onAnnouncementUpdatedListener listener = new RadioAnnouncement.onAnnouncementUpdatedListener(){

            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> arg0) {

            }
        };

        HashSet<Integer> announcement = new HashSet<Integer>();
        announcement.add(1);

        IRadioServiceStubForOpenSession iRadioServiceStubForOpenSession = new IRadioServiceStubForOpenSession();
        iRadioServiceStubForOpenSession.setException(IRadioServiceStubForOpenSession.REMOTE_EXCEPTION);

        Field field = mRadioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(mRadioManager, iRadioServiceStubForOpenSession);

        assertEquals(RadioCommon.STATUS_ERROR, mRadioManager.setAnnouncementListener(executor, announcement, listener));
    }

    /*
     * UnitTest_setAnnouncementListener_9
     */

    @Test
    public void UnitTest_setAnnouncementListener_9() throws Exception {

        Executor executor = Mockito.mock(Executor.class);
        RadioAnnouncement.onAnnouncementUpdatedListener listener = new RadioAnnouncement.onAnnouncementUpdatedListener(){

            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> arg0) {

            }
        };

        HashSet<Integer> announcement = new HashSet<Integer>();
        announcement.add(1);

        RadioManager radioManager = RadioManager.getInstance();

        ArrayList<IRadioCloseHandle> closeHandle = new ArrayList<IRadioCloseHandle>();
        IRadioCloseHandle iRadioCloseHandle = null;
        closeHandle.add(iRadioCloseHandle);

        Field field = radioManager.getClass().getDeclaredField("mCloseHandle");
        field.setAccessible(true);
        field.set(radioManager, closeHandle);
        radioManager.setAnnouncementListener(executor, announcement, listener);

        assertEquals(RadioCommon.STATUS_OK, radioManager.setAnnouncementListener(executor, announcement, listener));
    }

    /*
     * UnitTest_bindService_1
     */

    @Test
    public void UnitTest_bindService_1() {

        ServiceConnection connection = PowerMockito.mock(ServiceConnection.class);
        Mockito.when(mContext.bindService(any(), eq(connection), eq(Context.BIND_AUTO_CREATE))).thenReturn(true);

        assertEquals(RadioCommon.STATUS_OK, mRadioManager.bindService(mContext, connection));
    }

    /*
     * UnitTest_bindService_2
     */

    @Test
    public void UnitTest_bindService_2() {

        Context context = null;
        //�����p��ServiceConnection�𐶐�
        ServiceConnection connection = new ServiceConnection(){
        
            @Override
            public void onServiceDisconnected(ComponentName arg0) {
                
            }
        
            @Override
            public void onServiceConnected(ComponentName arg0, IBinder arg1) {
                
            }
        };
        
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mRadioManager.bindService(context, connection));
    }

    /*
     * UnitTest_bindService_3
     */

    @Test
    public void UnitTest_bindService_3() {

        ServiceConnection connection = null;
        
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mRadioManager.bindService(mContext, connection));
    }

    /*
     * UnitTest_bindService_4
     */

    @Test
    public void UnitTest_bindService_4() {

        ServiceConnection connection = PowerMockito.mock(ServiceConnection.class);
        Mockito.when(mContext.bindService(any(), eq(connection), eq(Context.BIND_AUTO_CREATE))).thenReturn(false);

        assertEquals(RadioCommon.STATUS_ERROR, mRadioManager.bindService(mContext, connection));
    }

    /*
     * UnitTest_setBinder_1
     */

    @Test
    public void UnitTest_setBinder_1() {
        
        assertEquals(RadioCommon.STATUS_OK, mRadioManager.setBinder(mBinder));
    }

    /*
     * UnitTest_setBinder_2
     */

    @Test
    public void UnitTest_setBinder_2() {
        
        IBinder binder = null;

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mRadioManager.setBinder(binder));
    }

    /*
     * UnitTest_setBinder_3
     */

    @Test
    public void UnitTest_setBinder_3() {

        IBinderStub binderStub = new IBinderStub();
        binderStub.setException(IBinderStub.CLASS_CAST_EXCEPTION);


        assertEquals(RadioCommon.STATUS_ERROR, mRadioManager.setBinder(binderStub));
    }

    /*
     * UnitTest_getInstance_1
     */

    @Test
    public void UnitTest_getInstance_1() {
        
        assertEquals(mRadioManager, RadioManager.getInstance());
    }

    /*
     * UnitTest_checkConfigFlag_1
     */

    @Test
    public void UnitTest_checkConfigFlag_1() {
        assertEquals(true, mRadioManager.checkConfigFlag(RadioManager.CONFIG_FLAG_FORCE_MONO));
    }

    /*
     * UnitTest_checkConfigFlag_2
     */

    @Test
    public void UnitTest_checkConfigFlag_2() {
        assertEquals(false, mRadioManager.checkConfigFlag(100));
    }

    /*
     * UnitTest_checkConfigFlag_3
     */

    @Test
    public void UnitTest_checkConfigFlag_3() {
        assertEquals(false, mRadioManager.checkConfigFlag(RadioManager.CANCEL_TYPE_CANCEL));
    }

    /*
     * UnitTest_checkTunerStatus_1
     */

    @Test
    public void UnitTest_checkTunerStatus_1() {
        assertEquals(true, mRadioManager.checkTunerStatus(RadioManager.TUNER_STATUS_IDLE));
    }

    /*
     * UnitTest_checkTunerStatus_2
     */

    @Test
    public void UnitTest_checkTunerStatus_2() {
        assertEquals(false, mRadioManager.checkTunerStatus(100));
    }

    /*
     * UnitTest_checkTunerStatus_3
     */

    @Test
    public void UnitTest_checkTunerStatus_3() {
        assertEquals(false, mRadioManager.checkTunerStatus(-1));
    }
    /*
     * UnitTest_checkDiagMode_1
     */

    @Test
    public void UnitTest_checkDiagMode_1() {
        assertEquals(true, mRadioManager.checkDiagMode(RadioManager.DIAG_MODE_DIAG));
    }

    /*
     * UnitTest_checkDiagMode_2
     */

    @Test
    public void UnitTest_checkDiagMode_2() {
        assertEquals(false, mRadioManager.checkDiagMode(5));
    }

    /*
     * UnitTest_checkDiagMode_3
     */

    @Test
    public void UnitTest_checkDiagMode_3() {
        assertEquals(false, mRadioManager.checkDiagMode(-2));
    }

    /*
     * UnitTest_checkCancelType_1
     */

    @Test
    public void UnitTest_checkCancelType_1() {
        assertEquals(true, mRadioManager.checkCancelType(RadioManager.CANCEL_TYPE_CANCEL));
    }

    /*
     * UnitTest_checkCancelType_2
     */

    @Test
    public void UnitTest_checkCancelType_2() {
        assertEquals(false, mRadioManager.checkCancelType(2));
    }

    /*
     * UnitTest_checkCancelType_3
     */

    @Test
    public void UnitTest_checkCancelType_3() {
        assertEquals(false, mRadioManager.checkCancelType(-1));
    }

    /*
     * UnitTest_getAnnoucemenType_1
     */

    @Test
    public void UnitTest_getAnnouncementType_1() throws Exception {
        
        int[] enableds = {RadioAnnouncement.TYPE_RDS_PTY_ALARM, RadioAnnouncement.TYPE_RDS_TRAFFIC, RadioAnnouncement.TYPE_DAB_ALARM};

        Set<Integer> setEnableds = new HashSet<Integer>();

        for(int i=0; i < enableds.length; i++){
            setEnableds.add(enableds[i]);
        }

        assertEquals(setEnableds, mRadioManager.getAnnouncementType());
    }

    /*
     * UnitTest_getAnnoucemenType_2
     */

    @Test
    public void UnitTest_getAnnouncementType_2() throws Exception {

        int[] enableds = {RadioAnnouncement.TYPE_RDS_PTY_ALARM, RadioAnnouncement.TYPE_RDS_TRAFFIC, RadioAnnouncement.TYPE_DAB_ALARM};

        Set<Integer> setEnableds = new HashSet<Integer>();

        for(int i=0; i < enableds.length; i++){
            setEnableds.add(enableds[i]);
        }

        Field field = mRadioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(mRadioManager, null);

        assertEquals(new HashSet<Integer>(), mRadioManager.getAnnouncementType());
    }

    /*
     * UnitTest_getAnnoucemenType_3
     */

    @Test
    public void UnitTest_getAnnouncementType_3() throws Exception {

        int[] enableds = {RadioAnnouncement.TYPE_RDS_PTY_ALARM, RadioAnnouncement.TYPE_RDS_TRAFFIC, RadioAnnouncement.TYPE_DAB_ALARM};

        Set<Integer> setEnableds = new HashSet<Integer>();

        for(int i=0; i < enableds.length; i++){
            setEnableds.add(enableds[i]);
        }

        IRadioServiceStubForOpenSession iRadioServiceStubForOpenSession = new IRadioServiceStubForOpenSession();
        iRadioServiceStubForOpenSession.setException(IRadioServiceStubForOpenSession.REMOTE_EXCEPTION);

        Field field = mRadioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(mRadioManager, iRadioServiceStubForOpenSession);

        assertEquals(new HashSet<Integer>(), mRadioManager.getAnnouncementType());
    }

    /*
     * UnitTest_setBroadcastProperties_1
     */

    @Test
    public void UnitTest_setBroadcastProperties_1() throws Exception {

        HashSet<Integer> enabledBandTypes = new HashSet<>();
        enabledBandTypes.add(RadioStandard.BAND_FM);
        enabledBandTypes.add(RadioStandard.BAND_AM);
        enabledBandTypes.add(RadioStandard.BAND_DAB);

        int[] types = enabledBandTypes.stream().mapToInt(Integer::intValue).toArray();

        Mockito.when(iRadioService.setBroadcastProperties(types)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_OK, mRadioManager.setBroadcastProperties(enabledBandTypes));
    }

    /*
     * UnitTest_setBroadcastProperties_2
     */

    @Test
    public void UnitTest_setBroadcastProperties_2() throws Exception {

        RadioManager radioManager = RadioManager.getInstance();
        HashSet<Integer> enabledBandTypes = new HashSet<>();
        enabledBandTypes.add(RadioStandard.BAND_FM);
        enabledBandTypes.add(RadioStandard.BAND_AM);
        enabledBandTypes.add(RadioStandard.BAND_DAB);

        int[] types = enabledBandTypes.stream().mapToInt(Integer::intValue).toArray();

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, null);

        Mockito.when(iRadioService.setBroadcastProperties(types)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, radioManager.setBroadcastProperties(enabledBandTypes));
    }

    /*
     * UnitTest_setBroadcastProperties_3
     */

    @Test
    public void UnitTest_setBroadcastProperties_3() {

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mRadioManager.setBroadcastProperties(null));
    }

    /*
     * UnitTest_setBroadcastProperties_4
     */

    @Test
    public void UnitTest_setBroadcastProperties_4() throws Exception {

        RadioManager radioManager = RadioManager.getInstance();
        HashSet<Integer> enabledBandTypes = new HashSet<>();
        enabledBandTypes.add(RadioStandard.BAND_FM);
        enabledBandTypes.add(RadioStandard.BAND_AM);
        enabledBandTypes.add(RadioStandard.BAND_DAB);

        int[] types = enabledBandTypes.stream().mapToInt(Integer::intValue).toArray();

        IRadioServiceStub iRadioServiceStub = new IRadioServiceStub();
        iRadioServiceStub.setException(IRadioServiceStub.REMOTE_EXCEPTION);

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, iRadioServiceStub);

        assertEquals(RadioCommon.STATUS_ERROR, radioManager.setBroadcastProperties(enabledBandTypes));
    }

    /*
     * UnitTest_setTunerProperties_1
     */

    @Test
    public void UnitTest_setTunerProperties_1() throws Exception {

        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        tunerPropertiesList.add(tunerProperties);

        Mockito.when(iRadioService.setTunerProperties(tunerPropertiesList)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK , mRadioManager.setTunerProperties(tunerPropertiesList));
    }

    /*
     * UnitTest_setTunerProperties_2
     */

    @Test
    public void UnitTest_setTunerProperties_2() throws Exception {

        RadioManager radioManager = RadioManager.getInstance();
        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        tunerPropertiesList.add(tunerProperties);

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, null);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION , radioManager.setTunerProperties(tunerPropertiesList));
    }

    /*
     * UnitTest_setTunerProperties_3
     */

    @Test
    public void UnitTest_setTunerProperties_3() {

        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        tunerPropertiesList.add(tunerProperties);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mRadioManager.setTunerProperties(null));
    }

    /*
     * UnitTest_setTunerProperties_4
     */

    @Test
    public void UnitTest_setTunerProperties_4() throws Exception {

        RadioManager radioManager = RadioManager.getInstance();
        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        tunerPropertiesList.add(tunerProperties);

        IRadioServiceStub iRadioServiceStub = new IRadioServiceStub();
        iRadioServiceStub.setException(IRadioServiceStub.REMOTE_EXCEPTION);

        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, iRadioServiceStub);

        assertEquals(RadioCommon.STATUS_ERROR, radioManager.setTunerProperties(tunerPropertiesList));
    }

    private class IRadioServiceStubForOpenSession extends IRadioServiceStub{
        public final static int NON_EXCEPTION = 0;
        public final static int UNSUPPORTED_OPERATION_EXCEPTION = 1;
        public final static int RUNTIME_EXCEPTION = 2;
        public final static int REMOTE_EXCEPTION = 3;
        public final static int OUT_OF_MEMORY_ERROR = 4;
        public final static int ILLEGAL_ARGUMENT_EXCEPTION = 5;
        public final static int PROPERTIES_REMOTE_EXCEPTION = 6;
        public final static int DEFAULT_RESULT = 0;
        public final static int NULL_RESULT = 1;

        private int mException = NON_EXCEPTION;
        private int mResultFlag = DEFAULT_RESULT;

        public void setException(int exception){
            mException = exception;
        }

        public void setResultFlag(int resultFlag){
            mResultFlag = resultFlag;
        }

        @Override
        public RadioManager.ModuleProperties getProperties() throws RemoteException {
            switch (mException){
                case PROPERTIES_REMOTE_EXCEPTION:
                    throw new RemoteException("failed to getProperties");
            }
            return TestUtils.getSampleModuleProperties();
        }

        @Override
        public ITuner openSession(ITunerCallback iTunerCallback) throws RemoteException {
            switch (mException){
                case REMOTE_EXCEPTION:
                    throw new RemoteException("failed to openSession");
                case ILLEGAL_ARGUMENT_EXCEPTION:
                    throw new IllegalArgumentException("failed to openSession");
                case UNSUPPORTED_OPERATION_EXCEPTION:
                    throw new UnsupportedOperationException("failed to openSession");
            }
            if(mResultFlag == NULL_RESULT){
                return null;
            }
            return mITuner;
        }

        @Override
        public ITunerDiag openDiagSession(ITunerDiagCallback iTunerDiagCallback) throws RemoteException {
            switch (mException){
                case REMOTE_EXCEPTION:
                    throw new RemoteException("failed to openDiagSession");
                case ILLEGAL_ARGUMENT_EXCEPTION:
                    throw new IllegalArgumentException("failed to openDiagSession");
                case UNSUPPORTED_OPERATION_EXCEPTION:
                    throw new UnsupportedOperationException("failed to openDiagSession");
            }
            if(mResultFlag == NULL_RESULT){
                return null;
            }
            return mITunerDiag;
        }

        @Override
        public int factoryReset(int reset_type) throws RemoteException {
            switch (mException){
                case REMOTE_EXCEPTION:
                    throw new RemoteException("failed to openDiagSession");
                case ILLEGAL_ARGUMENT_EXCEPTION:
                    throw new IllegalArgumentException("failed to openDiagSession");
                case UNSUPPORTED_OPERATION_EXCEPTION:
                    throw new UnsupportedOperationException("failed to openDiagSession");
            }
            return reset_type;
        }

        @Override
        public IRadioCloseHandle setAnnouncementListener(int[] ints, IRadioAnnouncementListener iRadioAnnouncementListener) throws RemoteException {
            if (mException == REMOTE_EXCEPTION){
                    throw new RemoteException("failed to openSession");
            }
            if(mResultFlag == NULL_RESULT){
                return null;
            }

            return new IRadioCloseHandleStub();
        }

        @Override
        public int[] getAnnouncementType() throws RemoteException{
            if (mException == REMOTE_EXCEPTION){
                throw new RemoteException("failed to openSession");
            }

            int announcement[] = {RadioAnnouncement.TYPE_RDS_PTY_ALARM, RadioAnnouncement.TYPE_RDS_TRAFFIC, RadioAnnouncement.TYPE_DAB_ALARM};
            return announcement;
        }

//        @Override
//        public @RadioCommon.Status int setBroadcastProperties() throws RemoteException{
//            if (mException == REMOTE_EXCEPTION){
//                throw new RemoteException("failed to openSession");
//            }
//
//            return RadioCommon.STATUS_OK;
//        }
    }
}