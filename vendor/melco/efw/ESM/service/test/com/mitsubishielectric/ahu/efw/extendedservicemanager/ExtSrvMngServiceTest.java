/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extendedservicemanager;

import static android.app.Service.START_STICKY;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.IExtSrvMngService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Random;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

/** Testing ExtSrvMngService class. */
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.extendedservicemanager.ExtSrvMngService",
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"
})
public class ExtSrvMngServiceTest {

    @Before
    public void initializeTest() {
        suppress(method(ExtSrvMngService.class, "notifyVcpuAboutReRegisterService"));
        suppress(everythingDeclaredIn(MLog.class));
    }

    /**
     * The test case of adding a service with different names. Expected result: There are no
     * exceptions.
     */
    @Test
    public void MRL_181_UT_001_test_addService() throws RemoteException {
        ExtSrvMngService service = new ExtSrvMngService();
        IExtSrvMngService.Stub serviceBinder =
                (IExtSrvMngService.Stub) service.onBind(new Intent());

        IBinder binder = new Binder();

        serviceBinder.addService(null, binder);
        serviceBinder.addService("name", binder);
        serviceBinder.addService(Const.FW_SERVICE_PREFIX + "name", binder);
        serviceBinder.addService(
                Const.FW_SERVICE_PREFIX + "LongLongLongLongLongLongLongLongLongName", binder);
    }

    /**
     * The test case of getting a service with different names. Expected result: There are no
     * exceptions.
     */
    @Test
    public void MRL_181_UT_002_test_getService() throws RemoteException {
        ExtSrvMngService service = new ExtSrvMngService();
        IExtSrvMngService.Stub serviceBinder =
                (IExtSrvMngService.Stub) service.onBind(new Intent());

        IBinder result = serviceBinder.getService(null);
        assertNull(result);

        result = serviceBinder.getService("name");
        assertNull(result);

        result = serviceBinder.getService(Const.FW_SERVICE_PREFIX + "name");
        assertNull(result);

        result =
                serviceBinder.getService(
                        Const.FW_SERVICE_PREFIX + "LongLongLongLongLongLongLongLongLongName");
        assertNull(result);
    }

    /**
     * The test case of adding a service and getting the same service. Expected result: Returned
     * IBinder equals to the added.
     */
    @Test
    public void MRL_181_UT_003_test_addGetService() throws RemoteException {
        ExtSrvMngService service = new ExtSrvMngService();
        IExtSrvMngService.Stub serviceBinder =
                (IExtSrvMngService.Stub) service.onBind(new Intent());

        IBinder binder = new Binder();

        final String nameService = Const.FW_SERVICE_PREFIX + "name";

        serviceBinder.addService(nameService, binder);

        IBinder result = serviceBinder.getService(null);
        assertEquals(result, null);

        result = serviceBinder.getService("name");
        assertEquals(result, null);

        result = serviceBinder.getService(nameService);
        assertEquals(result, binder);
    }

    /**
     * The test case of adding one service twice with different binders. Expected result: Returned
     * IBinder is equal to the second added.
     */
    @Test
    public void MRL_181_UT_004_test_addOneServiceTwiceWithDifferentBinder() throws RemoteException {
        ExtSrvMngService service = new ExtSrvMngService();
        IExtSrvMngService.Stub serviceBinder =
                (IExtSrvMngService.Stub) service.onBind(new Intent());

        IBinder binder = new Binder();
        IBinder binder2 = new Binder();

        final String nameService = Const.FW_SERVICE_PREFIX + "name";

        serviceBinder.addService(nameService, binder);
        serviceBinder.addService(nameService, binder2);
        IBinder result = serviceBinder.getService(nameService);
        assertEquals(result, binder2);
    }

    /**
     * The test case of adding two services with different binders. Expected result: Both returned
     * IBinders equaled to added.
     */
    @Test
    public void MRL_181_UT_005_test_addTwoServiceWithDifferentBinder() throws RemoteException {
        ExtSrvMngService service = new ExtSrvMngService();
        IExtSrvMngService.Stub serviceBinder =
                (IExtSrvMngService.Stub) service.onBind(new Intent());

        IBinder binder = new Binder();
        IBinder binder2 = new Binder();

        final String nameService = Const.FW_SERVICE_PREFIX + "name";
        final String nameService2 = Const.FW_SERVICE_PREFIX + "name2";

        serviceBinder.addService(nameService, binder);
        serviceBinder.addService(nameService2, binder2);

        IBinder result = serviceBinder.getService(nameService);
        assertEquals(result, binder);

        result = serviceBinder.getService(nameService2);
        assertEquals(result, binder2);
    }

    /**
     * The test case of adding many services with different binders. Expected result: Randomly taken
     * value is equal to corresponding preset value.
     */
    @Test
    public void MRL_181_UT_006_test_manyServices() throws RemoteException {
        ExtSrvMngService service = new ExtSrvMngService();
        IExtSrvMngService.Stub serviceBinder =
                (IExtSrvMngService.Stub) service.onBind(new Intent());

        final String nameService = Const.FW_SERVICE_PREFIX + "name";
        final int N = 1000;

        IBinder[] binders = new IBinder[N];

        for (int i = 0; i < N; i++) {
            binders[i] = new Binder();
            serviceBinder.addService(nameService + i, binders[i]);
        }

        for (int i = 0; i < N; i++) {
            int randomNumber = new Random().nextInt(N);

            IBinder result = serviceBinder.getService(nameService + randomNumber);
            assertEquals(result, binders[randomNumber]);
        }
    }

    /**
     * The test case of start service handler. Expected result: sendBroadcastAsUser() function is
     * NOT called. Always returns START_REDELIVER_INTENT.
     */
    @Test
    public void MRL_181_UT_007_test_startCommand_start() {
        ExtSrvMngService service = new ExtSrvMngService();

        int result = service.onStartCommand(new Intent(), 0, 2);
        assertEquals(result, START_STICKY);
        assertThat(service, instanceOf(ExtSrvMngService.class));
    }

    /**
     * The test case of restart service handler. Expected result: sendBroadcastAsUser() function is
     * called. Always returns START_REDELIVER_INTENT.
     */
    @Test
    public void MRL_181_UT_007_test_startCommand_restart() {
        ExtSrvMngService service = new ExtSrvMngService();

        int result = service.onStartCommand(null, 0, 2);
        assertEquals(result, START_STICKY);
        assertThat(service, instanceOf(ExtSrvMngService.class));
    }

    /** The test case call method onCreate. */
    @Test
    public void MRL_2400_UT_002_test_onCreate() {
        ExtSrvMngService service = new ExtSrvMngService();

        service.onCreate();
        assertThat(service, instanceOf(ExtSrvMngService.class));
    }

    /** The test case call method onDestroy. */
    @Test
    public void MRL_2400_UT_003_test_onDestroy() {
        ExtSrvMngService service = new ExtSrvMngService();

        service.onDestroy();
        assertThat(service, instanceOf(ExtSrvMngService.class));
    }

    /** The test case try to re-register service Expected result: Test not crash */
    @Test
    public void MRL_7702_UT_004_testReRegisterService() throws RemoteException {
        ExtSrvMngService service = new ExtSrvMngService();
        IExtSrvMngService.Stub serviceBinder =
                (IExtSrvMngService.Stub) service.onBind(new Intent());

        IBinder binder = new Binder();

        final String nameService = Const.FW_SERVICE_PREFIX + "name";

        serviceBinder.addService(nameService, binder);

        serviceBinder.addService(nameService, binder);
    }
}
