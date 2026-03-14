package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.ComponentName;
import android.content.ContextWrapper;
import android.content.ServiceConnection;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.IBinder;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.esmadapter.ExtendedServiceManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.notifiers.AllServicesStartedNotifier;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.IExtSrvMngService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService"
})
@PrepareForTest({
    IInfotainmentStateManagerService.Stub.class,
    IExtSrvMngService.Stub.class,
    MLog.class,
    ArrayMap.class,
    AllServicesStartedNotifier.class,
    Bundle.class,
    ExtSrvManager.class,
    PopupManager.class,
    VehiclePowerServiceManager.class,
    AsyncTask.class,
    ContextWrapper.class,
    ComponentName.class
})
public class InfotainmentStateServiceTest_ServiceConnection {
    private InfotainmentStateService mInfotainmentStateService;
    private ServiceConnection uut;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        PowerMockito.suppress(
                MemberMatcher.everythingDeclaredIn(IInfotainmentStateManagerService.Stub.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(IExtSrvMngService.Stub.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ArrayMap.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(AsyncTask.class));

        PowerMockito.suppress(MemberMatcher.methods(ContextWrapper.class, "bindService"));

        mInfotainmentStateService = new InfotainmentStateService();
        uut =
                (ServiceConnection)
                        Whitebox.getField(InfotainmentStateService.class, "mServiceConnection")
                                .get(mInfotainmentStateService);

        PowerMockito.whenNew(ExtendedServiceManagerAdapter.class)
                .withAnyArguments()
                .thenReturn(mock(ExtendedServiceManagerAdapter.class));
        PowerMockito.whenNew(AllServicesStartedNotifier.class)
                .withAnyArguments()
                .thenReturn(mock(AllServicesStartedNotifier.class));
    }

    @Test
    public void onServiceDisconnected() {
        uut.onServiceDisconnected(mock(ComponentName.class));
    }

    @Test
    public void onServiceConnected() {
        IBinder binderMock = mock(IBinder.class);

        uut.onServiceConnected(mock(ComponentName.class), binderMock);
    }

    @Test
    public void onServiceConnected_nullBinder() {
        IBinder binderNull = null;

        uut.onServiceConnected(mock(ComponentName.class), binderNull);
    }
}
