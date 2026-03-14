package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.annotation.NonNull;
import android.os.Build;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import junit.framework.TestCase;

public class BasePluginTest extends TestCase {
    private ExtNetworkControllerBinderAdapter mIExtNetworkControllerBinder;
    private ExtNetworkServiceBinderAdapter mIExtNetworkServiceBinder;

    private IEntityController mController;
    private IReader mConfig;
    private TestPlugin mPlugin;

    public void testRegisterListenersDefaultImpl() {
        assertEquals(mPlugin.registerListeners(), ResultCode.RC_OK.getCode());
    }

    public void testRegisterCapabilityResolverDefaultImpl() {
        assertEquals(mPlugin.registerCapabilityResolver(), ResultCode.RC_OK.getCode());
    }

    public void testCheckCustomOptionsDefaultImpl() {
        assertEquals(mPlugin.checkCustomOptions(), ResultCode.RC_OK.getCode());
    }

    public void testOnRegisterControllerNullUserdebug() throws RemoteException {
        Build.setBuildTypeDebug();
        mPlugin = spy(new TestPlugin());
        // base case without any outcomes but with log initialization
        mPlugin.onRegister(null);

        verify(mIExtNetworkControllerBinder, times(0)).asBinder();
    }

    public void testOnRegister() throws RemoteException {
        when(mIExtNetworkControllerBinder.getService()).thenReturn(mIExtNetworkServiceBinder);
        mPlugin.onRegister(mIExtNetworkControllerBinder);

        verify(mIExtNetworkControllerBinder, times(2)).asBinder();
        verify(mIExtNetworkServiceBinder, times(2)).asBinder();
        verify(mIExtNetworkControllerBinder, times(4)).getService();
    }

    public void testOnRegisterServiceNull() throws RemoteException {
        mPlugin.onRegister(mIExtNetworkControllerBinder);

        verify(mIExtNetworkControllerBinder, times(1)).asBinder();
        verify(mIExtNetworkServiceBinder, times(0)).asBinder();
    }

    public void testOnRegisterCheckCustomOptionsError() throws RemoteException {
        when(mIExtNetworkControllerBinder.getService()).thenReturn(mIExtNetworkServiceBinder);
        when(mPlugin.checkCustomOptions()).thenReturn(ResultCode.RC_ERROR.getCode());
        mPlugin.onRegister(mIExtNetworkControllerBinder);

        verify(mPlugin, times(1)).checkCustomOptions();
        verify(mPlugin, times(0)).registerListeners();
    }

    public void testOnRegisterListenersError() throws RemoteException {
        when(mIExtNetworkControllerBinder.getService()).thenReturn(mIExtNetworkServiceBinder);
        when(mPlugin.registerListeners()).thenReturn(ResultCode.RC_ERROR.getCode());
        mPlugin.onRegister(mIExtNetworkControllerBinder);

        verify(mPlugin, times(1)).checkCustomOptions();
        verify(mPlugin, times(1)).registerListeners();
        verify(mPlugin, times(0)).registerCapabilityResolver();
    }

    public void testOnRegisterCapabilityResolverError() throws RemoteException {
        when(mIExtNetworkControllerBinder.getService()).thenReturn(mIExtNetworkServiceBinder);
        when(mPlugin.registerCapabilityResolver()).thenReturn(ResultCode.RC_ERROR.getCode());
        mPlugin.onRegister(mIExtNetworkControllerBinder);

        verify(mPlugin, times(1)).checkCustomOptions();
        verify(mPlugin, times(1)).registerListeners();
        verify(mPlugin, times(1)).registerCapabilityResolver();
    }

    public class TestPlugin extends BasePlugin {

        public TestPlugin() {
            super("TestPlugin");
        }

        @Override
        public IReader getPluginConfig() {
            return mConfig;
        }

        @Override
        public IEntityController getEntityController() {
            return mController;
        }

        @Override
        public boolean chainPostActions(@NonNull ChainHolder chainHolder) {
            return true;
        }
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mController = mock(IEntityController.class);
        mConfig = mock(IReader.class);
        mPlugin = spy(new TestPlugin());

        mIExtNetworkControllerBinder = spy(new ExtNetworkControllerBinderAdapter());
        mIExtNetworkServiceBinder = spy(new ExtNetworkServiceBinderAdapter());
    }
}
