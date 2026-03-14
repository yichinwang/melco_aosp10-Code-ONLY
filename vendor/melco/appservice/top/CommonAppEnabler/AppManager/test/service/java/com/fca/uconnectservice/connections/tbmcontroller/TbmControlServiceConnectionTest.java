/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.tbmcontroller;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ComponentName;
import android.os.IBinder;

import com.fca.ahu.lib.tbmcontrollerlib.TBMController;
import com.fca.uconnectservice.connections.AppManagerLoader;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Objects;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        TbmControlServiceConnection.class,
        TbmControllerManager.class,
        MLog.class,
        IFcaTbmControlService.class,
        IFcaTbmControlService.Stub.class,
        AppManagerLoader.class,
        TBMController.class,
        ComponentName.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class TbmControlServiceConnectionTest {

    private TbmControlServiceConnection mTbmControlServiceConnection;

    private TbmControllerManager mManagerMock;

    private ComponentName mNameMock;

    private IBinder mIBinderMock;

    private IFcaTbmControlService mServiceMock;

    private AppManagerLoader mLoaderMock;

    private TBMController mControllerMock;

    @Before
    public void createInstance() throws Exception {
        mManagerMock = mock(TbmControllerManager.class);
        mNameMock = mock(ComponentName.class);
        mIBinderMock = mock(IBinder.class);
        mServiceMock = mock(IFcaTbmControlService.class);
        mLoaderMock = mock(AppManagerLoader.class);
        mControllerMock = mock(TBMController.class);
        mockStatic(AppManagerLoader.class);
        mockStatic(IFcaTbmControlService.Stub.class);
        mockStatic(MLog.class);

        whenNew(TbmControllerManager.class).withAnyArguments().thenReturn(mManagerMock);
        when(AppManagerLoader.getInstance()).thenReturn(mLoaderMock);

        Whitebox.setInternalState(TbmControlServiceConnection.class, "sConnection",
                (TbmControlServiceConnection) null);
        mTbmControlServiceConnection = TbmControlServiceConnection.getInstance();
    }

    @Test
    public void REF_30799_UT_001_getInstance_once() {
        Whitebox.setInternalState(TbmControlServiceConnection.class, "sConnection",
                (TbmControlServiceConnection) null);
        assertNotNull(TbmControlServiceConnection.getInstance());
    }

    @Test
    public void REF_30799_UT_002_getInstance_twice() {
        Whitebox.setInternalState(TbmControlServiceConnection.class, "sConnection",
                (TbmControlServiceConnection) null);
        assertNotNull("first invocation", TbmControlServiceConnection.getInstance());
        assertNotNull("second invocation", TbmControlServiceConnection.getInstance());
    }

    @Test
    public void REF_30799_UT_003_onServiceConnected_name_null_service_not_null() throws Exception {
        when(IFcaTbmControlService.Stub.asInterface(any()))
                .then(new Answer<IFcaTbmControlService>() {

            @Override
            public IFcaTbmControlService answer(InvocationOnMock invocation) throws Throwable {
                IBinder arg = invocation.getArgument(0);
                if (Objects.equals(arg, mIBinderMock)) {
                    return mServiceMock;
                } else {
                    throw new RuntimeException(
                        "mIBinderMock is ecpected to be passed" +
                        " to IFcaTbmControlService.Stub.asInterface");
                }
            }

        });
        whenNew(TBMController.class).withAnyArguments().then(new Answer<TBMController>() {

            @Override
            public TBMController answer(InvocationOnMock invocation) throws Throwable {
                IFcaTbmControlService arg = invocation.getArgument(0);
                if (Objects.equals(arg, mServiceMock)) {
                    return mControllerMock;
                } else {
                    throw new RuntimeException(
                        "mServiceMock is ecpected to be passed" +
                        " to TBMController's constructor");
                }
            }

        });

        mTbmControlServiceConnection.onServiceConnected(null, mIBinderMock);

        verify(mManagerMock).setService(mServiceMock);
        verify(mManagerMock).setController(mControllerMock);
        verify(mLoaderMock).launch();
    }

    @Test
    public void REF_30799_UT_004_onServiceConnected_name_not_null_service_not_null()
            throws Exception {
        when(IFcaTbmControlService.Stub.asInterface(any()))
                .then(new Answer<IFcaTbmControlService>() {

            @Override
            public IFcaTbmControlService answer(InvocationOnMock invocation) throws Throwable {
                IBinder arg = invocation.getArgument(0);
                if (Objects.equals(arg, mIBinderMock)) {
                    return mServiceMock;
                } else {
                    throw new RuntimeException(
                        "mIBinderMock is ecpected to be passed" +
                        " to IFcaTbmControlService.Stub.asInterface");
                }
            }

        });
        whenNew(TBMController.class).withAnyArguments().then(new Answer<TBMController>() {

            @Override
            public TBMController answer(InvocationOnMock invocation) throws Throwable {
                IFcaTbmControlService arg = invocation.getArgument(0);
                if (Objects.equals(arg, mServiceMock)) {
                    return mControllerMock;
                } else {
                    throw new RuntimeException(
                        "mServiceMock is ecpected to be passed" +
                        " to TBMController's constructor");
                }
            }

        });

        mTbmControlServiceConnection.onServiceConnected(mNameMock, mIBinderMock);

        verify(mManagerMock).setService(mServiceMock);
        verify(mManagerMock).setController(mControllerMock);
        verify(mLoaderMock).launch();
    }

    @Test
    public void REF_30799_UT_005_onServiceConnected_name_not_null_service_null() throws Exception {
        when(IFcaTbmControlService.Stub.asInterface(any()))
                .thenThrow(new RuntimeException(
                        "IFcaTbmControlService.Stub.asInterface should not be called"));
        whenNew(TbmControllerManager.class).withAnyArguments()
                .thenThrow(new RuntimeException("new TbmControllerManager should not be called"));
        whenNew(TBMController.class).withAnyArguments()
                .thenThrow(new RuntimeException("new TBMController should not be called"));

        mTbmControlServiceConnection.onServiceConnected(mNameMock, null);

        verify(mManagerMock, never()).setService(any());
        verify(mManagerMock, never()).setController(any());
        verify(mLoaderMock, never()).launch();
    }

    @Test
    public void REF_30799_UT_006_onServiceConnected_name_null_service_null() throws Exception {
        when(IFcaTbmControlService.Stub.asInterface(any()))
                .thenThrow(new RuntimeException(
                        "IFcaTbmControlService.Stub.asInterface should not be called"));
        whenNew(TbmControllerManager.class).withAnyArguments()
                .thenThrow(new RuntimeException("new TbmControllerManager should not be called"));
        whenNew(TBMController.class).withAnyArguments()
                .thenThrow(new RuntimeException("new TBMController should not be called"));

        mTbmControlServiceConnection.onServiceConnected(null, null);

        verify(mManagerMock, never()).setService(any());
        verify(mManagerMock, never()).setController(any());
        verify(mLoaderMock, never()).launch();
    }

    @Test
    public void REF_30799_UT_007_onServiceDisconnected_name_not_null() {
        mTbmControlServiceConnection.onServiceDisconnected(mNameMock);

        verify(mManagerMock).setService(null);
        verify(mManagerMock).setController(null);
    }

    @Test
    public void REF_30799_UT_008_onServiceDisconnected_name_null() {
        mTbmControlServiceConnection.onServiceDisconnected(null);

        verify(mManagerMock).setService(null);
        verify(mManagerMock).setController(null);
    }
}
