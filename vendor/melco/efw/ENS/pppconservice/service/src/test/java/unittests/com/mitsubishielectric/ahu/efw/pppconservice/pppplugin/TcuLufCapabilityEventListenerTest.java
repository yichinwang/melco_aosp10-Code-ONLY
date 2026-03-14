/// *
// * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
// * ALL RIGHTS RESERVED
// */
//
// package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;
//
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.Capabilities.CAP_ENS_TCU;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceChangedEvent.REASON_CHANGED_CAPABILITY;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceChangedEvent.REASON_CHANGED_EXTRA_DATA;
//
// import android.os.IBinder;
// import android.os.RemoteException;
// import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
// import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.Capabilities;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceChangedEvent;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation;
// import org.junit.Before;
// import org.junit.Test;
// import org.junit.runner.RunWith;
// import org.mockito.Mock;
// import org.mockito.Mockito;
// import org.mockito.junit.MockitoJUnitRunner;
//
// @RunWith(MockitoJUnitRunner.class)
// public class TcuLufCapabilityEventListenerTest {
//
//    @Mock private IConnectionManagementService.Stub mCms;
//
//    @Mock private DeviceChangedEvent mEvent;
//
//    @Mock private DeviceInformation mDeviceInformation;
//
//    private Capabilities mCapabilities;
//
//    private TcuLufCapabilityEventListener mListener;
//
//    @Before
//    public void setUp() {
//        String cmsBinderDescriptor = IConnectionManagementService.class.getCanonicalName();
//        Mockito.doAnswer(i -> mCms).when((IBinder) mCms).queryLocalInterface(cmsBinderDescriptor);
//        ConnectionManagementServiceManager.setBinder(mCms);
//        Mockito.verify(mCms).queryLocalInterface(cmsBinderDescriptor);
//
//        mCapabilities = new Capabilities();
//        mCapabilities.add(CAP_ENS_TCU);
//        Mockito.when(mDeviceInformation.getId()).thenReturn(0);
//        Mockito.when(mDeviceInformation.getCapabilities()).thenReturn(mCapabilities);
//        Mockito.when(mEvent.getDeviceInformation()).thenReturn(mDeviceInformation);
//        Mockito.when(mEvent.getReason()).thenReturn(REASON_CHANGED_CAPABILITY);
//        mListener = new TcuLufCapabilityEventListener(new Capabilities());
//    }
//
//    @Test
//    public void testRequestCapabilityStateSuccessful() throws RemoteException {
//        mListener.onDeviceChanged(mEvent);
//        Mockito.verify(mCms, Mockito.times(1)).requestCapabilityState(Mockito.any(),
// Mockito.any());
//        Mockito.verifyNoMoreInteractions(mCms);
//    }
//
//    @Test
//    public void testRequestCapabilityStateInvalidReason() {
//        Mockito.when(mEvent.getReason()).thenReturn(REASON_CHANGED_EXTRA_DATA);
//        mListener.onDeviceChanged(mEvent);
//        Mockito.verifyZeroInteractions(mCms);
//    }
//
//    @Test
//    public void testRequestCapabilityStateNullDeviceInformation() {
//        Mockito.when(mEvent.getDeviceInformation()).thenReturn(null);
//        mListener.onDeviceChanged(mEvent);
//        Mockito.verifyZeroInteractions(mCms);
//    }
//
//    @Test
//    public void testRequestCapabilityStateCapabilityAlreadyActivated() {
//        mListener = new TcuLufCapabilityEventListener(mCapabilities);
//        mListener.onDeviceChanged(mEvent);
//        Mockito.verifyZeroInteractions(mCms);
//    }
// }
