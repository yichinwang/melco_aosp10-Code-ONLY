package com.mitsubishielectric.ahu.appservice.ota.arbiter;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.esm.EsmServiceConnection;
import com.mitsubishielectric.ahu.appservice.ota.common.vps.IVpsManagerListener;
import com.mitsubishielectric.ahu.appservice.ota.common.vps.VpsManagerListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"android.os.Bundle",
        "android.os.Binder"})
@PrepareForTest({ArbiterService.class,
        Bundle.class,
        ExtSrvManager.class,
        MelcoPL.class
    })
public class ArbiterServiceTest {

    @Mock private VpsManagerListener mockVpsManagerListener;
    @Mock private ArbiterServiceImpl mockArbiterServiceImpl;
    @Mock private EsmServiceConnection mockEsmServiceConnection;
    @Mock private IBinder mockIBinder;

    private ArbiterService service;

    @Before
    public void init() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Binder.class, "init"));
        service = spy(new ArbiterService());
        whenNew(VpsManagerListener.class).withAnyArguments().thenReturn(mockVpsManagerListener);
        whenNew(ArbiterServiceImpl.class).withAnyArguments().thenReturn(mockArbiterServiceImpl);
        whenNew(EsmServiceConnection.class).withAnyArguments().thenReturn(mockEsmServiceConnection);
    }

    @Test
    public void onBind(){
        Intent intent = new Intent();
        assertNull("onBind()", service.onBind(intent));
    }

    @Test
    public void onCreate(){
        assertNotNull(service);
        service.onCreate();
        verify((Service) service).onCreate();
        verify(mockArbiterServiceImpl).initialize(service);
    }

    @Test
    public void onDestroy(){
        assertNotNull(service);
        Whitebox.setInternalState(service, "mArbiterServiceImpl", mockArbiterServiceImpl);
        service.onDestroy();
        verify((Service) service).onDestroy();
        verify(mockArbiterServiceImpl).deinitialize();
    }

    @Test
    public void onStartCommand() throws Exception {
        assertNotNull(service);
        Intent mockIntent = mock(Intent.class);
        PowerMockito.doNothing().when(service, "bindToExtSrvManager",mockIntent);
        service.onStartCommand(mockIntent, 1, 1);

        verify((Service) service).onStartCommand(mockIntent, 1, 1);
        verifyPrivate(service).invoke("bindToExtSrvManager", mockIntent);
    }

    @Test
    public void bindToExtSrvManager_startIntentNull() throws Exception {
        ComponentName componentName = new ComponentName(ESM_PACKAGE, ESM_SERVICE);
        whenNew(ComponentName.class).withAnyArguments().thenReturn(componentName);

        Intent mockNewIntent = spy(new Intent());
        whenNew(Intent.class).withAnyArguments().thenReturn(mockNewIntent);
        PowerMockito.doReturn(true).when(service).bindService(any(Intent.class), any(EsmServiceConnection.class), eq(Context.BIND_AUTO_CREATE));

        service.onStartCommand(null, 1, 1);
        verify(mockNewIntent).setComponent(componentName);
        verifyPrivate(service).invoke("bindService", any(Intent.class), any(EsmServiceConnection.class), eq(Context.BIND_AUTO_CREATE));
    }

    @Test
    public void bindToExtSrvManager_startIntentNotNull() throws Exception {
        ComponentName componentName = new ComponentName(ESM_PACKAGE, ESM_SERVICE);
        whenNew(ComponentName.class).withAnyArguments().thenReturn(componentName);

        Intent newIntent = mock(Intent.class);
        whenNew(Intent.class).withAnyArguments().thenReturn(newIntent);
        PowerMockito.doReturn(true).when(service).bindService(any(Intent.class), any(EsmServiceConnection.class), eq(Context.BIND_AUTO_CREATE));

        Intent intent = mock(Intent.class);
        Bundle mockBundle = PowerMockito.mock(Bundle.class);

        when(intent.getExtras()).thenReturn(mockBundle);
        when(mockBundle.getBinder(ESM_SERVICE)).thenReturn(null);

        service.onStartCommand(intent, 1, 1);
        verify(newIntent).setComponent(eq(componentName));
        verifyPrivate(service).invoke("bindService", any(Intent.class), any(EsmServiceConnection.class), eq(Context.BIND_AUTO_CREATE));
    }

    @Test
    public void bindToExtSrvManager_startIntentNotNull_esmBinderNotNull() throws Exception {
        ComponentName componentName = new ComponentName(ESM_PACKAGE, ESM_SERVICE);
        whenNew(ComponentName.class).withAnyArguments().thenReturn(componentName);

        Intent intent = mock(Intent.class);
        Bundle mockBundle = PowerMockito.mock(Bundle.class);

        when(intent.getExtras()).thenReturn(mockBundle);
        when(mockBundle.getBinder(ESM_SERVICE)).thenReturn(mockIBinder);

        PowerMockito.doNothing().when(service, "onEsmConnected", mockIBinder);

        service.onStartCommand(intent, 1, 1);
        verify(service).onEsmConnected(mockIBinder);
    }

    @Test
    public void makeEsmIntent() throws Exception {
        Bundle mockBundle = PowerMockito.mock(Bundle.class);
        Intent mockIntent = mock(Intent.class);
        whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
        whenNew(Bundle.class).withAnyArguments().thenReturn(mockBundle);
        assertNotNull(Whitebox.invokeMethod(service, "makeEsmIntent", mockIBinder));
        verify(mockIntent).putExtras(any(Bundle.class));
        verify(mockBundle).putBinder(ESM_SERVICE, mockIBinder);
    }

    @Test
    public void onEsmConnected() throws Exception {
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(MelcoPL.class);
        Whitebox.setInternalState(service, "mArbiterServiceImpl", mockArbiterServiceImpl);
        Intent mockIntent = mock(Intent.class);
        whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
        Bundle mockBundle = PowerMockito.mock(Bundle.class);
        whenNew(Bundle.class).withAnyArguments().thenReturn(mockBundle);

        AtomicReference<IVpsManagerListener> iVpsManagerListener = new AtomicReference<>();
        when(mockVpsManagerListener, "setListener", any()).then(invocation -> {
            iVpsManagerListener.set(invocation.getArgumentAt(0, IVpsManagerListener.class));
            return null;
        });

        service.onEsmConnected(mockIBinder);

        PowerMockito.verifyStatic(MelcoPL.class, times(1));
        MelcoPL.initVCManager(mockIntent, service);

        PowerMockito.verifyStatic(ExtSrvManager.class, times(1));
        ExtSrvManager.setBinder(mockIBinder);

        verify(mockArbiterServiceImpl).onESMConnectionStateChanged(eq(true));
        verify(mockVpsManagerListener).setListener(any(IVpsManagerListener.class));

        //inside class test
        iVpsManagerListener.get().onAppResume();

        iVpsManagerListener.get().onAppStop();
        verify(mockVpsManagerListener).stopProcessingComplete();
    }

}
