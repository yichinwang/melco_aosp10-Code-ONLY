/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.fssadapter;

import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class FssConnectorTest {

    @Mock
    private Context mContext;

    private MockContext mMockContext;
    private IFeatureSetService mFeatureSetService;
    private IBinder mFssBinder;
    private FssConnector mFssConnector;

    @Before
    public void setUp() {
        mFssBinder = Mockito.mock(IBinder.class);
        mFeatureSetService = Mockito.mock(IFeatureSetService.class);
        Mockito.when(mFssBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mFeatureSetService);
        mMockContext = Mockito.spy(new MockContext(mContext));
        mFssConnector = new FssConnector(mMockContext);
    }

    @Test
    public void testBindFssSuccessfully() {
        mMockContext.invokeServiceConnected(mFssBinder);
        IFeatureSetService service = mFssConnector.getFeatureSetService();
        Assert.assertNotNull(service);
        Assert.assertSame(mFeatureSetService, service);
        Mockito.verify(mMockContext, Mockito.times(1)).bindService(
                Mockito.any(), Mockito.any(), Mockito.anyInt());
    }

    @Test
    public void testBindFssSuccessfullyWithReconnection() {
        mMockContext.invokeServiceConnected(mFssBinder);
        IFeatureSetService service = mFssConnector.getFeatureSetService();
        Assert.assertNotNull(service);
        Assert.assertSame(mFeatureSetService, service);
        Mockito.verify(mMockContext, Mockito.times(1)).bindService(
                Mockito.any(), Mockito.any(), Mockito.anyInt());

        mMockContext.invokeServiceDisconnected();
        Assert.assertNull(mFssConnector.getFeatureSetService());

        mMockContext.invokeServiceConnected(mFssBinder);
        service = mFssConnector.getFeatureSetService();
        Assert.assertNotNull(service);
        Assert.assertSame(mFeatureSetService, service);
    }

    @Test
    public void testBindFssNullBinderReceived() {
        mMockContext.invokeServiceConnected(null);
        Assert.assertNull(mFssConnector.getFeatureSetService());
    }

    @Test
    public void testBindFssServiceNotFound() {
        Mockito.when(mMockContext.bindService(Mockito.any(), Mockito.any(), Mockito.anyInt()))
                .thenReturn(false);
        mFssConnector = new FssConnector(mMockContext);
        Assert.assertNull(mFssConnector.getFeatureSetService());
    }

    private static class MockContext extends ContextWrapper {

        private final ComponentName mComponentName = new ComponentName(
                Const.FEATURE_SET_SERVICE_PACKAGE,
                Const.FEATURE_SET_SERVICE_CLASS_NAME);

        private ServiceConnection mServiceConnection;

        public MockContext(Context base) {
            super(base);
        }

        @Override
        public boolean bindService(Intent service, ServiceConnection conn, int flags) {
            mServiceConnection = conn;
            return true;
        }

        public void invokeServiceConnected(IBinder binder) {
            mServiceConnection.onServiceConnected(mComponentName, binder);
        }

        public void invokeServiceDisconnected() {
            mServiceConnection.onServiceDisconnected(mComponentName);
        }
    }
}
