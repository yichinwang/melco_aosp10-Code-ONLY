/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.net.InterfaceConfiguration;
import android.os.IBinder;
import android.os.INetworkManagementService;
import android.os.Process;
import android.os.RemoteException;
import android.os.UserHandle;
import com.mitsubishielectric.ahu.efw.ens.environment.AndroidOsCumulativeMock;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironment;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.VehiclePowerManagerListener;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import java.lang.reflect.Field;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest(Process.class)
@RunWith(PowerMockRunner.class)
public class REF_4635_4636_4637_4638_VpsInteractionTest extends EnsEnvironment {

    static final String[] INTERFACES = new String[] {"ifname0", "ifname1"};
    static final int SEMAPHORE_WAIT_TIME = 5000; // in ms

    private Context mContext;
    private INetworkManagementService mNetworkManagementService;
    @Mock private UserHandle mUserHandle;
    private VehiclePowerManagerListener mListener;
    private Semaphore mOnAddUnknownInterfaceSemaphore;
    private Semaphore mOnRemoveLinkMonitoringTargetSemaphore;

    @Before
    public void setUp() throws Exception {
        AndroidOsCumulativeMock androidMock = getMock(AndroidOsCumulativeMock.class);
        Intent intent = androidMock.getIntent();
        mContext = androidMock.getContext();
        mNetworkManagementService = androidMock.getNetworkManagementService();

        setUpNetworkManagementService();

        ExtNetworkService service = new ExtNetworkService();

        Field contextField = ContextWrapper.class.getDeclaredField("mBase");
        contextField.setAccessible(true);
        contextField.set(service, mContext);
        contextField.setAccessible(false);

        service.onCreate();
        service.onStartCommand(intent, 0, 0);

        PowerMockito.mockStatic(Process.class);
        PowerMockito.when(Process.class, "myUserHandle").thenReturn(mUserHandle);

        Field listenerField = ExtNetworkService.class.getDeclaredField("mVpsListener");
        listenerField.setAccessible(true);
        mListener = spy((VehiclePowerManagerListener) listenerField.get(service));
    }

    @Test
    public void testOnAppStart() throws Exception {
        mListener.onAppStart();

        // verification of mService.mLinkMonitor.registerObserverSystem()
        verify(mNetworkManagementService).registerObserver(any());

        // verification of mService.sendVpmIntent()
        verify(mContext)
                .sendBroadcastAsUser(any(), eq(mUserHandle), eq(Const.ACCESS_MELCO_SERVICES));
    }

    @Test
    public void testOnAppResume() throws Exception {
        ILinkEventListener linkEventListener = setUpLinkEventListener();

        ExtNetworkManager manager = ExtNetworkManager.getInstance();
        manager.registerLinkEventListener(linkEventListener, new EntityQuery());

        clearInvocations(mNetworkManagementService);
        clearInvocations(linkEventListener);
        mListener.onAppResume();

        boolean acquired =
                mOnAddUnknownInterfaceSemaphore.tryAcquire(
                        SEMAPHORE_WAIT_TIME, TimeUnit.MILLISECONDS);
        if (!acquired) {
            fail("mListener.onAppResume() timed out");
        }

        // verification of mService.sendVpmIntent()
        verify(mContext)
                .sendBroadcastAsUser(any(), eq(mUserHandle), eq(Const.ACCESS_MELCO_SERVICES));
        // verification of mService.mLinkMonitor.registerObserverSystem()
        verify(mNetworkManagementService).registerObserver(any());

        // verification of mService.mLinkMonitor.updateLinks()
        verify(mNetworkManagementService).listInterfaces();
        for (String ifname : INTERFACES) {
            verify(mNetworkManagementService).getInterfaceConfig(ifname);
            verify(linkEventListener).onAddUnknownInterface(ifname);
        }
    }

    @Test
    public void testOnAppStop() throws Exception {
        ILinkEventListener linkEventListener = setUpLinkEventListener();
        ExtNetworkManager manager = ExtNetworkManager.getInstance();
        manager.registerLinkEventListener(linkEventListener, new EntityQuery());

        ExtNetworkControllerManager controllerManager = ExtNetworkControllerManager.getInstance();
        IEntityController controller = mock(IEntityController.class);
        when(controller.asBinder()).thenReturn(mock(IBinder.class));

        for (String ifname : INTERFACES) {
            Entity entity = new Entity(Entity.EntityType.PATH);
            entity.setName(ifname);
            entity.setExtraData(Constants.ExtraData.IFNAME, ifname);

            AsyncCallback callback = new AsyncCallback();
            callback.mSemaphore.acquire();
            controllerManager.addEntity(entity, controller, callback);
            callback.mSemaphore.acquire();
            controllerManager.addLinkMonitoringTarget(entity.getId(), callback);
            callback.mSemaphore.acquire();
        }

        clearInvocations(mNetworkManagementService);
        clearInvocations(mContext);
        clearInvocations(linkEventListener);
        mListener.onAppStop();

        boolean acquired =
                mOnRemoveLinkMonitoringTargetSemaphore.tryAcquire(
                        SEMAPHORE_WAIT_TIME, TimeUnit.MILLISECONDS);
        if (!acquired) {
            fail("mListener.onAppStop() timed out");
        }

        // verification of mService.sendVpmIntent()
        verify(mContext)
                .sendBroadcastAsUser(any(), eq(mUserHandle), eq(Const.ACCESS_MELCO_SERVICES));

        // verification of mService.mLinkMonitor.unregisterObserverSystem()
        verify(mNetworkManagementService).unregisterObserver(any());

        // verification of mService.mLinkMonitor.removeAllLinkMonitoringTargets()
        verify(linkEventListener, times(INTERFACES.length)).onRemoveLinkMonitoringTarget(any());
    }

    @Test
    public void testOnAppRestart() throws Exception {
        ILinkEventListener linkEventListener = setUpLinkEventListener();

        ExtNetworkManager manager = ExtNetworkManager.getInstance();
        manager.registerLinkEventListener(linkEventListener, new EntityQuery());

        clearInvocations(mNetworkManagementService);
        clearInvocations(linkEventListener);
        mListener.onAppRestart();

        boolean acquired =
                mOnAddUnknownInterfaceSemaphore.tryAcquire(
                        SEMAPHORE_WAIT_TIME, TimeUnit.MILLISECONDS);
        if (!acquired) {
            fail("mListener.onAppRestart() timed out");
        }

        // verification of mService.sendVpmIntent()
        verify(mContext)
                .sendBroadcastAsUser(any(), eq(mUserHandle), eq(Const.ACCESS_MELCO_SERVICES));
        // verification of mService.mLinkMonitor.registerObserverSystem()
        verify(mNetworkManagementService).registerObserver(any());

        // verification of mService.mLinkMonitor.updateLinks()
        verify(mNetworkManagementService).listInterfaces();
        for (String ifname : INTERFACES) {
            verify(mNetworkManagementService).getInterfaceConfig(ifname);
            verify(linkEventListener).onAddUnknownInterface(ifname);
        }
    }

    private void setUpNetworkManagementService() throws RemoteException {
        when(mNetworkManagementService.listInterfaces()).thenReturn(INTERFACES);
        when(mNetworkManagementService.getInterfaceConfig(anyString()))
                .thenReturn(mock(InterfaceConfiguration.class));
    }

    private ILinkEventListener setUpLinkEventListener()
            throws RemoteException, InterruptedException {
        ILinkEventListener linkEventListener = mock(ILinkEventListener.class);
        IBinder linkEventListenerBinder = mock(IBinder.class);
        when(linkEventListener.asBinder()).thenReturn(linkEventListenerBinder);

        // linkEventListener.onAddUnknownInterface() must be called twice in onResumeApp test.
        // Since VpmListener.onResumeApp() is asynchronous, it must be waited
        final int[] invocationCount = {0, 0};
        doAnswer(
                        invocation -> {
                            invocationCount[0] += 1;
                            if (invocationCount[0] == INTERFACES.length) {
                                mOnAddUnknownInterfaceSemaphore.release();
                            }
                            return null;
                        })
                .when(linkEventListener)
                .onAddUnknownInterface(anyString());
        mOnAddUnknownInterfaceSemaphore = new Semaphore(1, true);
        mOnAddUnknownInterfaceSemaphore.acquire();

        doAnswer(
                        invocation -> {
                            invocationCount[1] += 1;
                            if (invocationCount[1] == INTERFACES.length) {
                                mOnRemoveLinkMonitoringTargetSemaphore.release();
                            }
                            return null;
                        })
                .when(linkEventListener)
                .onRemoveLinkMonitoringTarget(any());
        mOnRemoveLinkMonitoringTargetSemaphore = new Semaphore(1, true);
        mOnRemoveLinkMonitoringTargetSemaphore.acquire();

        return linkEventListener;
    }

    static class AsyncCallback implements IResultCallback {
        public Semaphore mSemaphore = new Semaphore(1, true);

        @Override
        public void onFinish(int i, String s) {
            mSemaphore.release();
        }

        @Override
        public IBinder asBinder() {
            return null;
        }
    }
}
