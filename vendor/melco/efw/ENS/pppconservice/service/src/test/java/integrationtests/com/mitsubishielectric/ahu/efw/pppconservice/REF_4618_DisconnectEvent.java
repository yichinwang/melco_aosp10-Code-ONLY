// package com.mitsubishielectric.ahu.efw.pppconservice;
//
// import static org.junit.Assert.fail;
// import static org.mockito.Mockito.any;
// import static org.mockito.Mockito.doAnswer;
// import static org.mockito.Mockito.mock;
// import static org.mockito.Mockito.spy;
// import static org.mockito.Mockito.times;
// import static org.mockito.Mockito.verify;
//
// import android.os.RemoteException;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.PluginsHelper;
// import com.mitsubishielectric.ahu.efw.pppconservice.environment.PppEnvironment;
// import com.mitsubishielectric.ahu.efw.pppconservice.pppplugin.PppEntityController;
// import org.junit.Before;
// import org.junit.Test;
// import org.junit.runner.RunWith;
// import org.mockito.junit.MockitoJUnitRunner;
//
// @RunWith(MockitoJUnitRunner.class)
// public class REF_4618_DisconnectEvent extends PppEnvironment {
//
//    ExtNetworkManager mExtNetworkManager;
//    ExtNetworkControllerManager mController;
//    PppEntityController mPppEntityController;
//    Entity mPppEntity;
//
//    private class Plugin extends IExtNetworkPlugin.Stub {
//        private final PluginsHelper helper;
//
//        public Plugin() {
//            helper = new PluginsHelper(mControllerBinder);
//        }
//
//        @Override
//        public void onRegister(IExtNetworkControllerBinder iExtNetworkControllerBinder) {
//            ExtNetworkControllerManager.setBinder(iExtNetworkControllerBinder.asBinder());
//            mController = ExtNetworkControllerManager.getInstance();
//        }
//
//        public void registerEntity(Entity entity) {
//            helper.registerEntity(entity, mPppEntityController, mock(IResultCallback.class));
//        }
//    }
//
//    @Before
//    public void setUp() {
//        super.setUp();
//
//        mExtNetworkManager = ExtNetworkManager.getInstance();
//        mController = spy(ExtNetworkControllerManager.getInstance());
//        mPppEntityController = new PppEntityController(mActionWrapper, mPppConfigurationHelper);
//
//        mPppEntity = spy(new Entity(Entity.EntityType.LINK));
//        mPppEntity.setName("tcu_link");
//
//        mControllerBinder.setTargetEntityController(mPppEntityController);
//
//        doAnswer(
//                        invocation -> {
//                            IExtNetworkPlugin plugin = invocation.getArgument(0);
//                            plugin.onRegister(mControllerBinder);
//                            return ResultCode.RC_OK.getCode();
//                        })
//                .when(mServiceBinder)
//                .registerPlugin(any());
//    }
//
//    @Test
//    @DiagramReference("REF-4420")
//    public void testSetAvailableWithoutRequestCalled() {
//        Plugin plugin = new Plugin();
//        mExtNetworkManager.registerPlugin(plugin);
//        mController.setAvailable(mPppEntity.getId(), true, mock(IResultCallback.class));
//        mController.addLinkMonitoringTarget(mPppEntity.getId(), mock(IResultCallback.class));
//        plugin.registerEntity(mPppEntity);
//
//        try {
//            verify(mServiceBinder).registerLinkEventListener(any(), any());
//            ILinkEventListener listener = mServiceBinder.getLinkEventListener();
//            listener.onRemoveLinkMonitoringTarget(mPppEntity.getId());
//        } catch (RemoteException e) {
//            fail();
//        }
//
//        verify(mControllerBinder, times(1)).setAvailableWithoutRequest(mPppEntity.getId(), false);
//    }
// }
