package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.xmlpull.v1.XmlPullParser.END_DOCUMENT;
import static org.xmlpull.v1.XmlPullParser.END_TAG;
import static org.xmlpull.v1.XmlPullParser.START_DOCUMENT;
import static org.xmlpull.v1.XmlPullParser.START_TAG;
import static org.xmlpull.v1.XmlPullParser.TEXT;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.ArrayList;
import java.util.Collections;
import junit.framework.TestCase;

public class PppPluginTest extends TestCase {
    PppPlugin mPppPlugin;
    Context mContext;
    //    IConnectionManagementService mCmsBinder;
    ExtNetworkServiceBinderAdapter mExtServiceBinder;
    ExtNetworkControllerBinderAdapter mExtControllerBinder;

    public void testRegisterListeners() {
        ArrayList<Entity> entities = new ArrayList<>();
        Entity entity = new Entity(Entity.EntityType.LINK);
        entities.add(entity);
        ChainHolder holder = mock(ChainHolder.class);
        when(holder.getStartupLinks()).thenReturn(entities);
        when(mExtServiceBinder.registerLinkEventListener(any(), any()))
                .thenReturn(ResultCode.RC_OK.getCode());
        mPppPlugin.chainPostActions(holder);

        assertEquals(ResultCode.RC_OK.getCode(), mPppPlugin.registerListeners());
    }

    public void testChainPostActions() throws RemoteException {
        ChainHolder holder = mock(ChainHolder.class);

        assertTrue(mPppPlugin.chainPostActions(holder));
    }

    public void testRegisterListenersNoStartupLinks() {
        ChainHolder holder = mock(ChainHolder.class);
        when(holder.getStartupLinks()).thenReturn(Collections.emptyList());
        mPppPlugin.chainPostActions(holder);

        assertEquals(ResultCode.RC_OK.getCode(), mPppPlugin.registerListeners());
    }

    public void testGetEntityController() {
        assertNotNull(mPppPlugin.getEntityController());
    }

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
        when(xmlResourceParser.getName()).thenReturn("TAG1").thenReturn("TAG2");
        when(xmlResourceParser.getAttributeCount()).thenReturn(0);
        when(xmlResourceParser.getText()).thenReturn("tagValue");

        IReader config = mPppPlugin.getPluginConfig();
        assertNotNull(config);
        assertEquals("TAG1", config.getName());
    }

    //    public void testRegisterCapabilityResolverSuccess() throws RemoteException {
    //        mPppPlugin = new PppPlugin(mContext);
    //        ChainHolder holder = mock(ChainHolder.class);
    //        mPppPlugin.chainPostActions(holder);
    //        assertEquals(mPppPlugin.registerCapabilityResolver(), ResultCode.RC_OK.getCode());
    //
    //        verify(mCmsBinder, times(1)).registerCapabilityResolver(any(), anyInt(), any());
    //    }

    //    public void testRegisterCapabilityResolverFail() throws Exception {
    //        ChainHolder holder = mock(ChainHolder.class);
    //        mPppPlugin.chainPostActions(holder);
    //        doThrow(new RemoteException())
    //                .when(mCmsBinder)
    //                .registerCapabilityResolver(any(), anyInt(), any());
    //        assertEquals(mPppPlugin.registerCapabilityResolver(), ResultCode.RC_ERROR.getCode());
    //
    //        verify(mCmsBinder, times(1)).registerCapabilityResolver(any(), anyInt(), any());
    //    }

    //    public void testRegisterEventListenerFail() throws Exception {
    //        ChainHolder holder = mock(ChainHolder.class);
    //        mPppPlugin.chainPostActions(holder);
    //        doThrow(new RemoteException())
    //                .when(mCmsBinder)
    //                .registerEventListener(any(), anyInt(), anyInt());
    //        assertEquals(mPppPlugin.registerCapabilityResolver(), ResultCode.RC_ERROR.getCode());
    //        verify(mCmsBinder, times(1)).registerEventListener(any(), anyInt(), anyInt());
    //    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mContext = mock(Context.class);
        mExtServiceBinder = mock(ExtNetworkServiceBinderAdapter.class);
        mExtControllerBinder = mock(ExtNetworkControllerBinderAdapter.class);
        ExtNetworkControllerManager.setBinder(mExtControllerBinder);
        ExtNetworkManager.setBinder(mExtServiceBinder);

        when(mExtControllerBinder.getService()).thenReturn(mExtServiceBinder);
        mPppPlugin = new PppPlugin(mContext);

        //        mCmsBinder = Mockito.mock(IConnectionManagementService.Stub.class);
        //        String cmsBinderDescriptor =
        // IConnectionManagementService.class.getCanonicalName();
        //        assertNotNull(cmsBinderDescriptor);

        //        Mockito.doAnswer(i -> mCmsBinder)
        //                .when((IBinder) mCmsBinder)
        //                .queryLocalInterface(cmsBinderDescriptor);
        //        ConnectionManagementServiceManager.setBinder((IBinder) mCmsBinder);
    }
}
