package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.content.Context;
import android.content.ServiceConnection;
import android.hardware.broadcastradio.melco.V1_0.IMelcoAnnouncementListener;
import android.hardware.broadcastradio.melco.V1_0.IMelcoBroadcastRadioStub;
import android.hardware.broadcastradio.melco.V1_0.e_MeAnnouncementType;
import android.hardware.broadcastradio.melco.V1_0.e_MeBand;
import android.hardware.broadcastradio.melco.V1_0.e_MeIdentifierType;
import android.hardware.broadcastradio.melco.V1_0.t_MeAnnouncement;
import android.hardware.broadcastradio.melco.V1_0.t_MeVendorKeyValue;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import static com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.BAND_FM;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService_Prepare;
import com.test.IBinderStub;
import com.test.TestUtils;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({Context.class})
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_IntegrateTest {

    @BeforeClass
    public static void javasisst() throws Exception {

        try {
            ClassPool cp = ClassPool.getDefault();
            CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
            CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");
            cmEnforcePolicyAccess.setBody("{return;}");
            ccServiceImpl.writeFile("build\\classes");
            ccServiceImpl.toClass();
            ccServiceImpl.defrost();
        } catch (Exception e){
        }
    }

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    /*
     * IntegrateTest_openSession_1
     */

    @Test
    public void IntegrateTest_openSession_1() throws Exception {

        // melco\BroadcastRadioService$ServiceImplのインスタンスを取得
        Object serviceImpl = getServiceImpl();

        RadioManager radioManager = RadioManager.getInstance();

        // メンバ変数のスタブ化
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, serviceImpl);

        // openSession呼出し
        RadioTuner radioTuner = radioManager.openSession(new RadioTuner.Callback(){}, new Handler());
        boolean result = false;
        if(radioTuner != null) {
            result = true;
        }

        assertEquals(true, result);
    }

    /*
     * IntegrateTest_openDiagSession_1
     */

    @Test
    public void IntegrateTest_openDiagSession_1() throws Exception {

        // melco\BroadcastRadioService$ServiceImplのインスタンスを取得
        Object serviceImpl = getServiceImpl();

        RadioManager radioManager = RadioManager.getInstance();

        // メンバ変数のスタブ化
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, serviceImpl);

        // openSession呼出し
        RadioTunerDiag radioTunerDiag = radioManager.openDiagSession(new RadioTunerDiag.Callback(){}, new Handler());
        boolean result = false;
        if(radioTunerDiag != null) {
            result = true;
        }

        assertEquals(true, result);
    }

    /*
     * IntegrateTest_setAnnouncementListener_1
     */

    @Test
    public void IntegrateTest_setAnnouncementListener_1() throws Exception {

        // melco\BroadcastRadioService$ServiceImplのインスタンスを取得
        Object serviceImpl = getServiceImpl();

        RadioManager radioManager = RadioManager.getInstance();

        // メンバ変数のスタブ化
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, serviceImpl);

        RadioAnnouncement.onAnnouncementUpdatedListener listener = new RadioAnnouncement.onAnnouncementUpdatedListener(){

            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> arg0) {

            }
        };

        HashSet<Integer> announcement = new HashSet<Integer>();
        announcement.add(RadioAnnouncement.TYPE_RDS_PTY_ALARM);
        announcement.add(RadioAnnouncement.TYPE_RDS_TRAFFIC);
        announcement.add(RadioAnnouncement.TYPE_DAB_ALARM);

        int status = radioManager.setAnnouncementListener(announcement, listener);
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_factoryReset_1
     * 工場初期化
     */

    @Test
    public void IntegrateTest_factoryReset_1() throws Exception {

        // melco\BroadcastRadioService$ServiceImplのインスタンスを取得
        Object serviceImpl = getServiceImpl();

        RadioManager radioManager = RadioManager.getInstance();

        // メンバ変数のスタブ化
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, serviceImpl);

        int status = radioManager.factoryReset();
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_userDataReset_1
     * ユーザ設定初期化
     */

    @Test
    public void IntegrateTest_userDataReset_1() throws Exception {

        // melco\BroadcastRadioService$ServiceImplのインスタンスを取得
        Object serviceImpl = getServiceImpl();

        RadioManager radioManager = RadioManager.getInstance();

        // メンバ変数のスタブ化
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, serviceImpl);

        int status = radioManager.userDataReset();
        assertEquals(RadioCommon.STATUS_OK, status);
    }

    /*
     * IntegrateTest_getAnouncementType_1
     * 割り込み設定取得
     */

    @Test
    public void IntegrateTest_getAnouncementType_1() throws Exception {

        // melco\BroadcastRadioService$ServiceImplのインスタンスを取得
        Object serviceImpl = getServiceImpl();

        RadioManager radioManager = RadioManager.getInstance();

        // メンバ変数のスタブ化
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, serviceImpl);

        HashSet<Integer> announcement = new HashSet<Integer>();
        announcement.add(RadioAnnouncement.TYPE_RDS_PTY_ALARM);
        announcement.add(RadioAnnouncement.TYPE_RDS_TRAFFIC);
        announcement.add(RadioAnnouncement.TYPE_DAB_ALARM);

        RadioAnnouncement.onAnnouncementUpdatedListener listener = new RadioAnnouncement.onAnnouncementUpdatedListener(){

            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> arg0) {

            }
        };

        radioManager.setAnnouncementListener(announcement, listener);

        Set<Integer> announcementType = radioManager.getAnnouncementType();
        Object[] arraylist = announcementType.toArray();

        assertEquals(arraylist[0], RadioAnnouncement.TYPE_RDS_PTY_ALARM);
        assertEquals(arraylist[1], RadioAnnouncement.TYPE_RDS_TRAFFIC);
        assertEquals(arraylist[2], RadioAnnouncement.TYPE_DAB_ALARM);
    }

    /*
     * IntegrateTest_onListUpdated_1
     * 初めにsetAnnouncementListenerをコールして
     * パラメータにRadioAnnouncement.TYPE_RDS_PTY_ALARMがあれば
     * onListUpdatedを通知する仕組みになっている
     */

    @Test
    public void IntegrateTest_onListUpdated_1() throws Exception {
        // melco\BroadcastRadioService$ServiceImplのインスタンスを取得
        Object serviceImpl = getServiceImpl();

        RadioManager radioManager = RadioManager.getInstance();

        // メンバ変数のスタブ化
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, serviceImpl);

        HashSet<Integer> announcement = new HashSet<Integer>();
        announcement.add(RadioAnnouncement.TYPE_RDS_PTY_ALARM);

        RadioAnnouncement.onAnnouncementUpdatedListener listener = new RadioAnnouncement.onAnnouncementUpdatedListener(){

            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> arg0) {

                System.out.println("onListUpdated is Called !!" + arg0);
            }
        };

        radioManager.setAnnouncementListener(announcement, listener);

    }


    /*
     * IntegrateTest_getInstance_1
     * インスタンス取得
     */

    @Test
    public void IntegrateTest_getInstance_1() throws Exception {

        RadioManager radioManager = RadioManager.getInstance();
        assertEquals(true, radioManager instanceof RadioManager);
    }

    /*
     * IntegrateTest_bindService_1
     */

    @Test
    public void UnitTest_bindService_1() {

        RadioManager radioManager = RadioManager.getInstance();
        ServiceConnection connection = PowerMockito.mock(ServiceConnection.class);
        Context context = PowerMockito.mock(Context.class);
        PowerMockito.when(context.bindService(any(), any(), anyInt())).thenReturn(true);
        assertEquals(RadioCommon.STATUS_OK, radioManager.bindService(context, connection));
    }

    /*
     * IntegrateTest_setBinder_1
     */

    @Test
    public void IntegrateTest_setBinder_1() {

        RadioManager radioManager = RadioManager.getInstance();
        IBinder binder = new IBinderStub();
        assertEquals(RadioCommon.STATUS_OK, radioManager.setBinder(binder));
    }

    /*
     * IntegrateTest_setBroadcastProperties_1
     */

    @Test
    public void IntegrateTest_setBroadcastProperties_1 () throws Exception {

        // melco\BroadcastRadioService$ServiceImplのインスタンスを取得
        Object serviceImpl = getServiceImpl();

        RadioManager radioManager = RadioManager.getInstance();

        // メンバ変数のスタブ化
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, serviceImpl);

        HashSet<Integer> bantTypes = new HashSet<>();
        bantTypes.add(RadioStandard.BAND_AM);
        bantTypes.add(RadioStandard.BAND_FM);
        bantTypes.add(RadioStandard.BAND_DAB);
        assertEquals(RadioCommon.STATUS_OK, radioManager.setBroadcastProperties(bantTypes));
    }

    /*
     * IntegrateTest_setTunerProperties_1
     */

    @Test
    public void IntegrateTest_setTunerProperties_1 () throws Exception {

        // melco\BroadcastRadioService$ServiceImplのインスタンスを取得
        Object serviceImpl = getServiceImpl();

        RadioManager radioManager = RadioManager.getInstance();

        // メンバ変数のスタブ化
        Field field = radioManager.getClass().getDeclaredField("mService");
        field.setAccessible(true);
        field.set(radioManager, serviceImpl);

        RadioManager.TunerProperties  tunerProperties= new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);

        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        tunerPropertiesList.add(tunerProperties);
        assertEquals(RadioCommon.STATUS_OK, radioManager.setTunerProperties(tunerPropertiesList));
    }


    private Object getServiceImpl() throws Exception {
        int mode_modules = 1;

        // hal\BroadcastRadioServiceのインスタンス取得
        BroadcastRadioService_Prepare broadcastRadioService_prepare = new BroadcastRadioService_Prepare();
        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService melcoHal = broadcastRadioService_prepare.getMelcoHal();
        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService melcoHalSpy = Mockito.spy(melcoHal);

        // hal\BroadcastRadioServiceのloadRadioTunerModulesをスタブ化
        RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
        ArrayList<RadioManager.ModuleProperties> modules = new ArrayList<>();
        modules.add(moduleProperties);
        Mockito.doReturn(modules).when(melcoHalSpy).loadRadioTunerModules(ArgumentMatchers.anyInt());

        return getServiceImpl(mode_modules, melcoHalSpy);
    }

    private Object getServiceImpl(int mode_modules, com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService melcoHal) throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        // 内部クラスの取得
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);

        if(mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);
        }

        // メンバ変数を、hal\BroadcastRadioServiceのインスタンスに置き換え
        Field fieldMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        fieldMelcoHal.setAccessible(true);
        fieldMelcoHal.set(broadcastRadioService, melcoHal);

        Field fieldModuelId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
        fieldModuelId.setAccessible(true);
        fieldModuelId.set(broadcastRadioService, 0);

        return target;
    }
}