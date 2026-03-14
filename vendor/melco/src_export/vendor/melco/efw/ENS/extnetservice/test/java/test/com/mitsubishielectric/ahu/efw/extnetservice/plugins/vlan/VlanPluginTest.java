package com.mitsubishielectric.ahu.efw.extnetservice.plugins.vlan;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.LOWERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.VLANPLG_VID;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.VLAN_IFNAME;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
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
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.ArrayList;
import junit.framework.TestCase;

public class VlanPluginTest extends TestCase {

    private static final String TEST_NAME = "test_name";
    private static final String TEST_VLAN_ID = "1";
    private static final String TEST_IFNAME = "eth0";
    private ExtNetworkControllerBinder mController;
    private ExtNetworkServiceBinderAdapter mExtServiceBinder;
    private ExtNetworkControllerBinderAdapter mExtControllerBinder;
    private Context mContext;
    private VlanPlugin mVlanPlugin;

    public void testGetConfig() throws Exception {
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

        IReader config = mVlanPlugin.getPluginConfig();
        assertNotNull(config);
        assertEquals("TAG1", config.getName());
    }

    public void testGetEntityController() throws RemoteException {
        IEntityController entityController = mVlanPlugin.getEntityController();
        assertNotNull(entityController);
        assertTrue(entityController.requestSetAvailable(mock(ParcelUuid.class), true));
    }

    public void testRegisterListeners() {
        ArrayList<Entity> entities = new ArrayList<>();
        Entity entity = new Entity(Entity.EntityType.LINK);
        entity.setExtraData(LOWERS, TEST_NAME);
        entities.add(entity);
        ChainHolder holder = mock(ChainHolder.class);
        when(holder.getEntityList(any())).thenReturn(entities);
        when(mExtServiceBinder.registerEntityEventListener(any(), any()))
                .thenReturn(ResultCode.RC_OK.getCode());
        mVlanPlugin.chainPostActions(holder);

        assertEquals(ResultCode.RC_OK.getCode(), mVlanPlugin.registerListeners());
    }

    public void testAddVlanByEntityNotEqualsDependsOnEntity() {
        ArrayList<Entity> entities = new ArrayList<>();
        Entity vlanLink = new Entity(Entity.EntityType.LINK);
        entities.add(vlanLink);
        Entity eventEntity = new Entity(Entity.EntityType.LINK);
        eventEntity.setName(TEST_NAME);
        ChainHolder holder = mock(ChainHolder.class);
        when(holder.getEntityList(any())).thenReturn(entities);
        mVlanPlugin.chainPostActions(holder);

        assertEquals(ResultCode.RC_ERROR.getCode(), mVlanPlugin.addVlanByEntity(eventEntity));
    }

    public void testAddVlanByEntityIfnameVlanIdNull() {
        ArrayList<Entity> entities = new ArrayList<>();
        Entity vlanLink = new Entity(Entity.EntityType.LINK);
        vlanLink.setExtraData(LOWERS, TEST_NAME);
        entities.add(vlanLink);
        Entity eventEntity = new Entity(Entity.EntityType.LINK);
        eventEntity.setName(TEST_NAME);
        ChainHolder holder = mock(ChainHolder.class);
        when(holder.getEntityList(any())).thenReturn(entities);
        mVlanPlugin.chainPostActions(holder);

        assertEquals(ResultCode.RC_ERROR.getCode(), mVlanPlugin.addVlanByEntity(eventEntity));
    }

    public void testAddVlanByEntityIfnameNull() {
        ArrayList<Entity> entities = new ArrayList<>();
        Entity vlanLink = new Entity(Entity.EntityType.LINK);
        vlanLink.setExtraData(LOWERS, TEST_NAME);
        vlanLink.setExtraData(VLANPLG_VID, TEST_VLAN_ID);
        entities.add(vlanLink);
        Entity eventEntity = new Entity(Entity.EntityType.LINK);
        eventEntity.setName(TEST_NAME);
        ChainHolder holder = mock(ChainHolder.class);
        when(holder.getEntityList(any())).thenReturn(entities);
        mVlanPlugin.chainPostActions(holder);

        assertEquals(ResultCode.RC_ERROR.getCode(), mVlanPlugin.addVlanByEntity(eventEntity));
    }

    public void testAddVlanByEntityVlanIdNull() {
        ArrayList<Entity> entities = new ArrayList<>();
        Entity vlanLink = new Entity(Entity.EntityType.LINK);
        vlanLink.setExtraData(LOWERS, TEST_NAME);
        entities.add(vlanLink);
        Entity eventEntity = new Entity(Entity.EntityType.LINK);
        eventEntity.setName(TEST_NAME);
        eventEntity.setExtraData(IFNAME, TEST_IFNAME);
        ChainHolder holder = mock(ChainHolder.class);
        when(holder.getEntityList(any())).thenReturn(entities);
        mVlanPlugin.chainPostActions(holder);

        assertEquals(ResultCode.RC_ERROR.getCode(), mVlanPlugin.addVlanByEntity(eventEntity));
    }

    public void testAddVlanByEntityAddVlanFailed() {
        ArrayList<Entity> entities = new ArrayList<>();
        Entity vlanLink = new Entity(Entity.EntityType.LINK);
        vlanLink.setExtraData(LOWERS, TEST_NAME);
        vlanLink.setExtraData(VLANPLG_VID, TEST_VLAN_ID);
        entities.add(vlanLink);
        Entity eventEntity = new Entity(Entity.EntityType.LINK);
        eventEntity.setName(TEST_NAME);
        eventEntity.setExtraData(IFNAME, TEST_IFNAME);
        ChainHolder holder = mock(ChainHolder.class);
        when(holder.getEntityList(any())).thenReturn(entities);
        mVlanPlugin.chainPostActions(holder);

        doAnswer(
                        invocation -> {
                            IResultCallback cb = invocation.getArgument(2);
                            cb.onFinish(ResultCode.RC_ERROR.getCode(), null);
                            return false;
                        })
                .when(mExtControllerBinder)
                .addVlan(anyString(), anyInt(), any(IResultCallback.class));

        assertEquals(ResultCode.RC_ERROR.getCode(), mVlanPlugin.addVlanByEntity(eventEntity));
    }

    public void testAddVlanByEntity() {
        ArrayList<Entity> entities = new ArrayList<>();
        Entity vlanLink = new Entity(Entity.EntityType.LINK);
        vlanLink.setExtraData(LOWERS, TEST_NAME);
        vlanLink.setExtraData(VLANPLG_VID, TEST_VLAN_ID);
        entities.add(vlanLink);
        Entity eventEntity = new Entity(Entity.EntityType.LINK);
        eventEntity.setName(TEST_NAME);
        eventEntity.setExtraData(IFNAME, TEST_IFNAME);
        ChainHolder holder = mock(ChainHolder.class);
        when(holder.getEntityList(any())).thenReturn(entities);
        mVlanPlugin.chainPostActions(holder);

        assertEquals(ResultCode.RC_OK.getCode(), mVlanPlugin.addVlanByEntity(eventEntity));
    }

    public void testRemoveVlanByEntity() {
        Entity eventLink = new Entity(Entity.EntityType.LINK);
        eventLink.setExtraData(VLAN_IFNAME, TEST_IFNAME);
        mVlanPlugin.removeVlanByEntity(eventLink);
        verify(mExtControllerBinder, times(1)).removeVlan(eq(TEST_IFNAME), any());
    }

    public void testCheckCustomOptionsAddVlanError() {
        ArrayList<Entity> ensEntities = new ArrayList<>();
        Entity ensLink = new Entity(Entity.EntityType.LINK);
        ensLink.setName(TEST_NAME);
        ensLink.setExtraData(IFNAME, TEST_IFNAME);
        ensEntities.add(ensLink);
        when(mExtServiceBinder.getEntitiesByQuery(any())).thenReturn(ensEntities);

        ArrayList<Entity> vlanEntities = new ArrayList<>();
        Entity vlanLink = new Entity(Entity.EntityType.LINK);
        vlanLink.setExtraData(LOWERS, TEST_NAME);
        vlanEntities.add(vlanLink);

        ChainHolder holder = mock(ChainHolder.class);
        when(holder.getEntityList(any())).thenReturn(vlanEntities);
        mVlanPlugin.chainPostActions(holder);

        assertEquals(ResultCode.RC_OK.getCode(), mVlanPlugin.checkCustomOptions());
        verify(mExtServiceBinder, times(1)).getEntitiesByQuery(any());
        verify(mExtControllerBinder, times(0)).addVlan(anyString(), anyInt(), any());
    }

    public void testCheckCustomOptions() {
        ArrayList<Entity> ensEntities = new ArrayList<>();
        Entity ensLink = new Entity(Entity.EntityType.LINK);
        ensLink.setName(TEST_NAME);
        ensLink.setExtraData(IFNAME, TEST_IFNAME);
        ensEntities.add(ensLink);
        when(mExtServiceBinder.getEntitiesByQuery(any())).thenReturn(ensEntities);

        ArrayList<Entity> vlanEntities = new ArrayList<>();
        Entity vlanLink = new Entity(Entity.EntityType.LINK);
        vlanLink.setExtraData(LOWERS, TEST_NAME);
        vlanLink.setExtraData(VLANPLG_VID, TEST_VLAN_ID);
        vlanEntities.add(vlanLink);

        ChainHolder holder = mock(ChainHolder.class);
        when(holder.getEntityList(any())).thenReturn(vlanEntities);
        mVlanPlugin.chainPostActions(holder);

        assertEquals(ResultCode.RC_OK.getCode(), mVlanPlugin.checkCustomOptions());
        verify(mExtServiceBinder, times(1)).getEntitiesByQuery(any());
        verify(mExtControllerBinder, times(1)).addVlan(anyString(), anyInt(), any());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mContext = mock(Context.class);
        mExtServiceBinder = spy(new ExtNetworkServiceBinderAdapter());
        mExtControllerBinder = spy(new ExtNetworkControllerBinderAdapter());
        ExtNetworkControllerManager.setBinder(mExtControllerBinder);
        ExtNetworkManager.setBinder(mExtServiceBinder);

        when(mExtControllerBinder.getService()).thenReturn(mExtServiceBinder);
        mVlanPlugin = new VlanPlugin(mContext);
    }
}
