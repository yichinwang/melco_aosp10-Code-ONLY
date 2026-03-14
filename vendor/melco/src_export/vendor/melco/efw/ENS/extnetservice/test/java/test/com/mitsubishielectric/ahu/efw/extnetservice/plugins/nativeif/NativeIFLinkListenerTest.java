package com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
import java.util.ArrayList;
import java.util.List;
import junit.framework.TestCase;

public class NativeIFLinkListenerTest extends TestCase {

    private static final String TEST_IFNAMNE = "eth0";
    private static final String TEST_NAME = "test_link";
    private ExtNetworkServiceBinderAdapter mExtServiceBinder;
    private ExtNetworkControllerBinderAdapter mExtControllerBinder;
    private ChainHolder mChainHolder;
    private NativeIFPlugin mPlugin;
    private NativeIFLinkListener mLinkListener;

    public void testOnAddUnknownInterfaceLinksEmpty() {
        mLinkListener.onAddUnknownInterface(TEST_IFNAMNE);

        assertTrue(true);
        verify(mExtServiceBinder, times(0)).getAllNetworksDeviceInformation();
    }

    public void testOnAddUnknownInterface() {
        mLinkListener.onAddUnknownInterface(TEST_IFNAMNE);

        assertTrue(true);
        verify(mPlugin, times(1)).registerPostponedChains();
    }

    public void testOnRemoveLinkMonitoringTarget() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        mLinkListener.onRemoveLinkMonitoringTarget(uuid);
        verify(mPlugin, times(1)).removeEntity(eq(uuid));
    }

    public void testOnAddMonitoringTarget() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        List<Entity> entities = new ArrayList<>();
        when(mExtServiceBinder.getEntitiesByQuery(any())).thenReturn(entities);
        // no links found
        mLinkListener.onAddMonitoringTarget(uuid);
        verify(mPlugin, times(1)).registerPostponedChains();

        // link found
        Entity link = new Entity(Entity.EntityType.LINK);
        entities.add(link);
        mLinkListener.onAddMonitoringTarget(uuid);
        verify(mPlugin, times(1)).registerPostponedChains();
    }

    public void testOnRemoveUnknownInterface() {
        Entity link = new Entity(Entity.EntityType.LINK);

        List<Entity> entities = new ArrayList<>();
        when(mExtServiceBinder.getEntitiesByQuery(any())).thenReturn(entities);

        // no entities
        mLinkListener.onRemoveUnknownInterface(TEST_IFNAMNE);
        verify(mPlugin, times(0)).removeEntity(link.getId());

        // entity found
        entities.add(link);
        mLinkListener.onRemoveUnknownInterface(TEST_IFNAMNE);
        verify(mPlugin, times(1)).removeEntity(link.getId());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        mExtServiceBinder = spy(new ExtNetworkServiceBinderAdapter());
        mExtControllerBinder = spy(new ExtNetworkControllerBinderAdapter());
        ExtNetworkControllerManager.setBinder(mExtControllerBinder);
        ExtNetworkManager.setBinder(mExtServiceBinder);

        when(mExtControllerBinder.getService()).thenReturn(mExtServiceBinder);

        mChainHolder = mock(ChainHolder.class);
        mPlugin = mock(NativeIFPlugin.class);
        mLinkListener = new NativeIFLinkListener(mChainHolder, mPlugin);
    }
}
