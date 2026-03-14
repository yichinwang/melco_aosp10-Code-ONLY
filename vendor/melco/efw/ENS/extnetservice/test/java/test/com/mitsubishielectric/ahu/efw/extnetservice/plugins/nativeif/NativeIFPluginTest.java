package com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif;

import static com.mitsubishielectric.ahu.efw.extnetservice.Properties.set;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.SERIAL_NUMBER;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.PROP_NATIVE_IF_CHAIN_LOCK_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.PROP_NATIVE_IF_EXTRA_DATA_LOCK_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode.RC_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode.RC_OK;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.BUS_TYPE_USB;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.xmlpull.v1.XmlPullParser.END_DOCUMENT;
import static org.xmlpull.v1.XmlPullParser.END_TAG;
import static org.xmlpull.v1.XmlPullParser.START_DOCUMENT;
import static org.xmlpull.v1.XmlPullParser.START_TAG;
import static org.xmlpull.v1.XmlPullParser.TEXT;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import junit.framework.TestCase;

public class NativeIFPluginTest extends TestCase {

    private static final String TEST_STRING = "test";
    private static final Integer TEST_LOCK_TIMEOUT = 10;
    private ExtNetworkServiceBinderAdapter mExtServiceBinder;
    private ExtNetworkControllerBinderAdapter mExtControllerBinder;
    private Context mContext;
    private NativeIFPlugin mNativeIfPlugin;
    private ChainHolder mChainHolder;

    public void testRegisterListeners() {
        when(mExtServiceBinder.registerLinkEventListener(any(), any())).thenReturn(RC_OK.getCode());
        assertEquals(RC_OK.getCode(), mNativeIfPlugin.registerListeners());
    }

    public void testGetPluginConfig() throws Exception {
        Resources resources = mock(Resources.class);
        XmlResourceParser xmlResourceParser = mock(XmlResourceParser.class);

        when(mContext.getResources()).thenReturn(resources);
        doReturn(xmlResourceParser).when(resources).getXml(anyInt());
        when(xmlResourceParser.getEventType())
                .thenReturn(START_DOCUMENT)
                .thenReturn(START_TAG)
                .thenReturn(START_TAG)
                .thenReturn(TEXT)
                .thenReturn(END_TAG)
                .thenReturn(END_TAG)
                .thenReturn(END_DOCUMENT);
        when(xmlResourceParser.getName()).thenReturn("TAG1");
        when(xmlResourceParser.getAttributeCount()).thenReturn(0);
        when(xmlResourceParser.getText()).thenReturn("tagValue");

        IReader config = mNativeIfPlugin.getPluginConfig();
        assertNotNull(config);
        assertEquals("TAG1", config.getName());
    }

    public void testGetEntityController() {
        IEntityController entityController = mNativeIfPlugin.getEntityController();
        assertNotNull(entityController);
    }

    public void testChainPostActions() {
        ChainHolder chainHolder = mock(ChainHolder.class);
        mNativeIfPlugin = new NativeIFPlugin(mContext);
        assertTrue(mNativeIfPlugin.chainPostActions(chainHolder));
        assertEquals(chainHolder, mNativeIfPlugin.getChainHolder());
    }

    public void testSetUsbExtraDataLinkNull() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        NetworkDeviceInformation info = mock(NetworkDeviceInformation.class);
        assertEquals(RC_ERROR.getCode(), mNativeIfPlugin.setUsbExtraData(uuid, info));
    }

    public void testSetUsbExtraDataBusTypeNull() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        NetworkDeviceInformation info = mock(NetworkDeviceInformation.class);
        Entity entity = mock(Entity.class);
        when(mExtServiceBinder.getEntity(uuid)).thenReturn(entity);
        assertEquals(RC_ERROR.getCode(), mNativeIfPlugin.setUsbExtraData(uuid, info));
    }

    public void testSetUsbExtraData() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        NetworkDeviceInformation info = mock(NetworkDeviceInformation.class);
        Entity entity = mock(Entity.class);
        when(mExtServiceBinder.getEntity(uuid)).thenReturn(entity);
        when(info.getBusType()).thenReturn(BUS_TYPE_USB);
        assertEquals(RC_OK.getCode(), mNativeIfPlugin.setUsbExtraData(uuid, info));
    }

    public void testSetUsbExtraDataCallbackTimeout() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        NetworkDeviceInformation info = mock(NetworkDeviceInformation.class);
        Entity entity = mock(Entity.class);

        when(mExtServiceBinder.getEntity(uuid)).thenReturn(entity);
        when(info.getBusType()).thenReturn(BUS_TYPE_USB);
        doNothing().when(mExtControllerBinder).setExtraData(any(), anyString(), anyString(), any());

        assertEquals(RC_OK.getCode(), mNativeIfPlugin.setUsbExtraData(uuid, info));
    }

    public void testCheckCustomOptionsEntityListIsEmpty() {
        assertEquals(RC_OK.getCode(), mNativeIfPlugin.checkCustomOptions());
        verify(mChainHolder, times(1)).getEntityList(any());
        verify(mChainHolder, times(0)).registerPostponedChain(anyString());
    }

    public void testCheckCustomOptionsMatchFailed() {
        List<Entity> entityList = new ArrayList<>();
        Entity e = mock(Entity.class);

        entityList.add(e);
        when(mChainHolder.getEntityList(any())).thenReturn(entityList);

        assertEquals(RC_OK.getCode(), mNativeIfPlugin.checkCustomOptions());
        verify(mChainHolder, times(1)).getEntityList(any());
        verify(mChainHolder, times(0)).registerPostponedChain(anyString());
    }

    public void testCheckCustomOptions() {
        List<Entity> entityList = new ArrayList<>();
        Entity e = mock(Entity.class);
        List<NetworkDeviceInformation> infoList = new ArrayList<>();
        NetworkDeviceInformation info = mock(NetworkDeviceInformation.class);

        when(e.getExtraData(SERIAL_NUMBER)).thenReturn(TEST_STRING);
        when(e.getName()).thenReturn(TEST_STRING);
        when(e.getId()).thenReturn(new ParcelUuid(UUID.randomUUID()));
        when(info.getSerialNumber()).thenReturn(TEST_STRING);
        entityList.add(e);
        infoList.add(info);
        when(mChainHolder.getEntityList(any())).thenReturn(entityList);
        when(mExtServiceBinder.getAllNetworksDeviceInformation()).thenReturn(infoList);

        assertEquals(RC_OK.getCode(), mNativeIfPlugin.checkCustomOptions());
        verify(mChainHolder, times(1)).getEntityList(any());
        verify(mChainHolder, times(1)).registerPostponedChain(anyString());
    }

    public void testRegisterPostponedChainsLockTimeout() {
        mNativeIfPlugin.tryLockChain();
        mNativeIfPlugin.registerPostponedChains();
        verify(mChainHolder, times(0)).getEntityList(any());
    }

    //    public void testRegisterPostponedChainsAlreadyRegistered() {
    //        Entity postponedLink = spy(new Entity(Entity.EntityType.LINK));
    //        when(postponedLink.getExtraData(SERIAL_NUMBER)).thenReturn(TEST_STRING);
    //        when(mChainHolder.getEntityList(any()))
    //                .thenReturn(Collections.singletonList(postponedLink));
    //
    //        NetworkDeviceInformation info = mock(NetworkDeviceInformation.class);
    //        when(info.getSerialNumber()).thenReturn(TEST_STRING);
    //        when(mExtServiceBinder.getAllNetworksDeviceInformation())
    //                .thenReturn(Collections.singletonList(info));
    //        when(mExtServiceBinder.getEntitiesByQuery(any()))
    //                .thenReturn(Collections.singletonList(postponedLink));
    //
    //        mNativeIfPlugin.registerPostponedChains();
    //
    //        verify(mChainHolder, times(0)).registerPostponedChain(anyString());
    //    }

    public void testRegisterPostponedChains() {
        Entity postponedLink = spy(new Entity(Entity.EntityType.LINK));
        when(postponedLink.getExtraData(SERIAL_NUMBER)).thenReturn(TEST_STRING);
        when(mChainHolder.getEntityList(any()))
                .thenReturn(Collections.singletonList(postponedLink));

        NetworkDeviceInformation info = mock(NetworkDeviceInformation.class);
        when(info.getBusType()).thenReturn(BUS_TYPE_USB);
        when(info.getSerialNumber()).thenReturn(TEST_STRING);
        when(info.getModAlias()).thenReturn(TEST_STRING);
        when(info.getIfname()).thenReturn(TEST_STRING);
        when(mExtServiceBinder.getAllNetworksDeviceInformation())
                .thenReturn(Collections.singletonList(info));
        when(mExtServiceBinder.getEntity(postponedLink.getId())).thenReturn(postponedLink);

        mNativeIfPlugin.registerPostponedChains();

        verify(mExtControllerBinder, times(7)).setExtraData(any(), anyString(), anyString(), any());
    }

    public void testRemoveEntityLockTimeout() {
        mNativeIfPlugin.tryLockChain();

        mNativeIfPlugin.removeEntity(new ParcelUuid(UUID.randomUUID()));
        verify(mExtControllerBinder, times(0)).removeEntity(any(), any());
    }

    public void testRemoveEntity() {
        mNativeIfPlugin.removeEntity(new ParcelUuid(UUID.randomUUID()));
        verify(mExtControllerBinder, times(1)).removeEntity(any(), any());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        set(PROP_NATIVE_IF_CHAIN_LOCK_TIMEOUT, TEST_LOCK_TIMEOUT);
        set(PROP_NATIVE_IF_EXTRA_DATA_LOCK_TIMEOUT, TEST_LOCK_TIMEOUT);
        mContext = mock(Context.class);
        mExtServiceBinder = spy(new ExtNetworkServiceBinderAdapter());
        mExtControllerBinder = spy(new ExtNetworkControllerBinderAdapter());
        ExtNetworkControllerManager.setBinder(mExtControllerBinder);
        ExtNetworkManager.setBinder(mExtServiceBinder);

        when(mExtControllerBinder.getService()).thenReturn(mExtServiceBinder);
        mNativeIfPlugin = new NativeIFPlugin(mContext);
        mChainHolder = mock(ChainHolder.class);
        mNativeIfPlugin.chainPostActions(mChainHolder);
    }
}
