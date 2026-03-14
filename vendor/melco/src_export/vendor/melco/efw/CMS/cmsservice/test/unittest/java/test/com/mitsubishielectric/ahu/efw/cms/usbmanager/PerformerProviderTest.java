/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.AOAP_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.AOAP_SWITCH;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.HOST_GENERAL;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.PERIPHERAL;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.PERIPHERAL_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.PERIPHERAL_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.VBUS_RESET;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCallbackManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.ICallbackListenerProvider;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.IRequestPerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.NoResponsePerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbAccessoryPerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbAoapCarlifePerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbHostPerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbPeripheralCarlifePerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbPeripheralCarplayPerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbPeripheralPerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbVbusResetPerformer;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;

import java.util.HashMap;
import java.util.Map;

public class PerformerProviderTest extends BaseLogCompareTest {

    private ICmsContext mCmsContext;
    private MediaHubDescriptorProvider mProvider;
    private ICallbackListenerProvider mListenerProvider;

    private static Map<Integer, Class<? extends IRequestPerformer>> getClassMap() {
        Map<Integer, Class<? extends IRequestPerformer>> requestToClass = new HashMap<>();
        requestToClass.put(PERIPHERAL, UsbPeripheralPerformer.class);
        requestToClass.put(PERIPHERAL_CARPLAY, UsbPeripheralCarplayPerformer.class);
        requestToClass.put(PERIPHERAL_CARLIFE, UsbPeripheralCarlifePerformer.class);
        requestToClass.put(VBUS_RESET, UsbVbusResetPerformer.class);
        requestToClass.put(AOAP_SWITCH, UsbAccessoryPerformer.class);
        requestToClass.put(AOAP_CARLIFE, UsbAoapCarlifePerformer.class);
        return requestToClass;
    }

    public void testPerformerProviding() {
        Map<Integer, Class<? extends IRequestPerformer>> requestToClass = getClassMap();

        PerformerProvider provider = new PerformerProvider(mCmsContext, mProvider,
                mListenerProvider);
        for (Map.Entry<Integer, Class<? extends IRequestPerformer>> pair :
                requestToClass.entrySet()) {
            IRequestPerformer performer = provider.provide(new UsbModeRequest(0, pair.getKey()));
            assertTrue(pair.getValue().isInstance(performer));
        }
    }

    public void testDeprecatedExecutors() {
        Map<Integer, Class<? extends IRequestPerformer>> requestToClass = getClassMap();

        PerformerProvider provider = new PerformerProvider(mCmsContext, mProvider,
                mListenerProvider);
        for (Map.Entry<Integer, Class<? extends IRequestPerformer>> pair :
                requestToClass.entrySet()) {
            IRequestPerformer performer = provider.provide(new UsbModeRequest(0, pair.getKey(), 0));
            assertFalse(pair.getValue().isInstance(performer));
            assertTrue(performer instanceof NoResponsePerformer);
        }
    }

    public void testHostPerformerProvidingWithWaitingFlag() {
        PerformerProvider provider = new PerformerProvider(mCmsContext, mProvider,
                mListenerProvider);
        IRequestPerformer performer = provider.provide(new UsbModeRequest(0, HOST_GENERAL));
        assertTrue(performer instanceof UsbHostPerformer);
    }

    public void testHostPerformerProvidingWithoutWaitingFlag() {
        PerformerProvider provider = new PerformerProvider(mCmsContext, mProvider,
                mListenerProvider);
        IRequestPerformer performer = provider.provide(new UsbModeRequest(0, HOST_GENERAL, 0));
        assertTrue(performer instanceof UsbHostPerformer);
    }

    @Override
    public void setUp() throws Exception {
        super.setUp();
        mCmsContext = mock(ICmsContext.class);
        mListenerProvider = mock(ICallbackListenerProvider.class);
        mProvider = mock(MediaHubDescriptorProvider.class);

        IUsbManager usbManager = mock(IUsbManager.class);
        when(mCmsContext.getLocalService(IUsbManager.class)).thenReturn(usbManager);

        ICallbackManager callbackManager = spy(new MockCallbackManager());
        when(mCmsContext.getLocalService(ICallbackManager.class)).thenReturn(callbackManager);

        IDeviceInfoManager deviceInformationManager = mock(IDeviceInfoManager.class);
        when(mCmsContext.getLocalService(IDeviceInfoManager.class)).thenReturn(
                deviceInformationManager);

        ICmsdClient cmsdClient = mock(ICmsdClient.class);
        when(mCmsContext.getLocalService(ICmsdClient.class)).thenReturn(cmsdClient);
    }
}
