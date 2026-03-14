/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

// import static
// com.mitsubishielectric.ahu.efw.lib.cms.CapabilityResolverAdapter.EXTRA_CAPABILITIES;
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.Capabilities.CAP_ENS_LUF;
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.Capabilities.CAP_ENS_TCU;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.CapabilityStateRequest.INVALID_REQ_ID;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.CapabilityStateRequest.REQ_CAP_ACTIVATE;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.CapabilityStateRequest.REQ_CAP_DEACTIVATE;
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation.EXTRA_PID;
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation.EXTRA_SYS_ENT;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation.EXTRA_USB_CONFIG_NAME;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation.EXTRA_USB_TTY_INTERFACES;
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation.EXTRA_VID;
// import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.LOWERS;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_TTY_CONTROL_DEVICE_PATH;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_TTY_DEVICE_PATH;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.SYSFS_REAL_DEVICE;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.USB_CONFIG_NAME;
// import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.WHEN_ADD;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.WHEN_ADD_DETECTED;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.WHEN_ADD_STARTUP;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_SYS_FS_TTY_DEV_TEMPLATE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_ON_REGISTER;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_REQUEST_CANCEL_CAPABILITY_STATE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE;
// import static org.junit.Assert.assertEquals;
// import static org.junit.Assert.assertFalse;
// import static org.junit.Assert.assertNull;
// import static org.junit.Assert.assertTrue;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.ArgumentMatchers.eq;
// import static org.mockito.Mockito.doReturn;
// import static org.mockito.Mockito.mock;
// import static org.mockito.Mockito.spy;
// import static org.mockito.Mockito.times;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.when;

// import android.os.ConditionVariable;
// import android.os.ParcelUuid;
// import android.os.RemoteException;
// import android.util.Log;
// import com.mitsubishielectric.ahu.efw.lib.cms.ICallback;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.CapabilityStateRequest;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.CapabilityUpdateRequest;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.Response;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.Result;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerBinderAdapter;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkServiceBinderAdapter;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
// import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
// import com.mitsubishielectric.ahu.efw.pppconservice.Properties;
// import java.io.File;
// import java.io.IOException;
// import java.util.ArrayList;
// import java.util.Collections;
// import java.util.List;
// import java.util.UUID;
// import java.util.concurrent.atomic.AtomicBoolean;
// import org.junit.Before;
// import org.junit.Rule;
// import org.junit.Test;
// import org.junit.rules.TemporaryFolder;
// import org.mockito.Mockito;
// import org.mockito.stubbing.Answer;

// public class UsbSerialResolverTest {
//     private static final String TEST_STRING_MESSAGE = "test_string";
//     private static final String TEST_VID = "0525";
//     private static final String TEST_PID = "a4a7";
//     private static final String TCU_USB_CONFIG = "TCU LTE";
//     private static final String LUF_USB_CONFIG = "UDS";
//     private static final String TEST_CAPABILITY = "test.cap";
//     private static final String LUF_LINK_NAME = "hac_luf";
//     private static final String TCU_LINK_NAME = "tcu_link";
//     private static final String TEST_PATHNODE_NAME = "test_pathnode";
//     private static final int TEST_INT_VALUE = 404;
//     private static final int TIMEOUT_MS = 10;
//     private ParcelUuid mUuid;
//     private UsbSerialResolver mResolver;
//     private ChainHolder mChainHolder;
//     private ExtNetworkServiceBinderAdapter mServiceAdapter;
//     private ExtNetworkControllerBinderAdapter mControllerAdapter;

//     @Rule public final TemporaryFolder mTemporaryFolder = new TemporaryFolder();

//     @Test
//     public void testOnRegistered() {
//         Response response = mock(Response.class);
//         Result result = mock(Result.class);
//         when(response.getResult()).thenReturn(result);
//         when(result.toString()).thenReturn(TEST_STRING_MESSAGE);

//         mResolver.onRegistered(response);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_ON_REGISTER));
//     }

//     @Test
//     public void testRequestCapabilityStateInvalidState() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(INVALID_REQ_ID);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.CANCELED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };

//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         assertTrue(result.get());
//         verify(capStateRequest, times(1)).getState();
//     }

//     @Test
//     public void testRequestCapabilityStateUnsupportedCapability() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(REQ_CAP_ACTIVATE);
//         when(capStateRequest.getCapability()).thenReturn(TEST_CAPABILITY);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.CANCELED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };

//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         assertTrue(result.get());
//         verify(capStateRequest, times(1)).getState();
//         verify(capStateRequest, times(1)).getCapability();
//     }

//     @Test
//     public void testUpdateExtraDataOnActivationDevInfoOrLinkIsNull() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(REQ_CAP_ACTIVATE);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.CANCELED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };

//         when(capStateRequest.getCapability()).thenReturn(CAP_ENS_LUF);
//         DeviceInformation devInfo = mock(DeviceInformation.class);
//         List<Entity> entityList = new ArrayList<>();
//         Entity entity = mock(Entity.class);
//         entityList.add(entity);
//         when(capStateRequest.getDeviceInformation()).thenReturn(devInfo).thenReturn(null);
//         when(mServiceAdapter.getEntitiesByQuery(any()))
//                 .thenReturn(new ArrayList<>())
//                 .thenReturn(entityList);

//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//         assertTrue(result.get());
//         result.set(false);

//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//         assertTrue(result.get());
//         result.set(false);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(capStateRequest, times(2)).getState();
//         verify(capStateRequest, times(4)).getCapability();
//         verify(capStateRequest, times(2)).getDeviceInformation();
//     }

//     @Test
//     public void testGetLinkByNameNull() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(REQ_CAP_ACTIVATE);
//         when(capStateRequest.getCapability()).thenReturn(CAP_ENS_LUF);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.CANCELED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };

//         doReturn(LUF_LINK_NAME).doReturn(null).when(mResolver).getLufLinkName();
//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//         assertTrue(result.get());
//     }

//     @Test
//     public void testGetLinkByNameException() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(REQ_CAP_ACTIVATE);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.CANCELED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };

//         when(capStateRequest.getCapability()).thenReturn(CAP_ENS_LUF);
//         when(mServiceAdapter.getEntitiesByQuery(any())).thenThrow(new RemoteException());
//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//         assertTrue(result.get());
//         result.set(false);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(capStateRequest, times(1)).getState();
//         verify(capStateRequest, times(2)).getCapability();
//         verify(capStateRequest, times(1)).getDeviceInformation();
//     }

//     @Test
//     public void testUpdateExtraDataOnActivationCallbackTimeout() throws RemoteException {
//         mControllerAdapter = mock(ExtNetworkControllerBinderAdapter.class);
//         ExtNetworkControllerManager.setBinder(mControllerAdapter);
//         when(mControllerAdapter.getService()).thenReturn(mServiceAdapter);
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(REQ_CAP_ACTIVATE);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.CANCELED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };

//         when(capStateRequest.getCapability()).thenReturn(CAP_ENS_LUF);
//         DeviceInformation devInfo = mock(DeviceInformation.class);
//         List<Entity> entityList = new ArrayList<>();
//         Entity entity = mock(Entity.class);
//         entityList.add(entity);
//         when(entity.getId()).thenReturn(mUuid);
//         when(capStateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(mServiceAdapter.getEntitiesByQuery(any())).thenReturn(entityList);
//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//         assertTrue(result.get());
//         result.set(false);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(capStateRequest, times(1)).getState();
//         verify(capStateRequest, times(2)).getCapability();
//         verify(capStateRequest, times(1)).getDeviceInformation();
//         verify(mServiceAdapter, times(1)).getEntitiesByQuery(any());
//     }

//     @Test
//     public void testRequestCapabilityStateLufSuccess() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         activateCapability(capStateRequest, CAP_ENS_LUF);
//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(capStateRequest, times(1)).getState();
//         verify(capStateRequest, times(2)).getCapability();
//         verify(capStateRequest, times(1)).getDeviceInformation();
//         verify(mServiceAdapter, times(1)).getEntitiesByQuery(any());
//     }

//     @Test
//     public void testRequestCapabilityStateCapabilityAlreadyActivated() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(REQ_CAP_ACTIVATE);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.SUCCEED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };

//         when(capStateRequest.getCapability()).thenReturn(CAP_ENS_LUF);
//         DeviceInformation devInfo = mock(DeviceInformation.class);
//         List<Entity> entityList = new ArrayList<>();
//         Entity entity = mock(Entity.class);
//         entityList.add(entity);
//         when(entity.getId()).thenReturn(mUuid);
//         when(capStateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(mServiceAdapter.getEntitiesByQuery(any())).thenReturn(entityList);

//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//         assertTrue(result.get());

//         result.set(false);
//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//         assertTrue(result.get());

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(capStateRequest, times(2)).getState();
//         verify(capStateRequest, times(3)).getCapability();
//         verify(capStateRequest, times(1)).getDeviceInformation();
//         verify(mServiceAdapter, times(1)).getEntitiesByQuery(any());
//     }

//     @Test
//     public void testRequestCapabilityStateTcuSuccess() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         activateCapability(capStateRequest, CAP_ENS_TCU);
//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(capStateRequest, times(1)).getState();
//         verify(capStateRequest, times(2)).getCapability();
//         verify(capStateRequest, times(1)).getDeviceInformation();
//         verify(mServiceAdapter, times(1)).getEntitiesByQuery(any());
//     }

//     @Test
//     public void testRequestCapabilityStateTcuSuccessNullCallback() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(REQ_CAP_ACTIVATE);

//         when(capStateRequest.getCapability()).thenReturn(CAP_ENS_TCU);
//         DeviceInformation devInfo = mock(DeviceInformation.class);
//         List<Entity> entityList = new ArrayList<>();
//         Entity entity = mock(Entity.class);
//         entityList.add(entity);
//         when(entity.getId()).thenReturn(mUuid);
//         when(capStateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(mServiceAdapter.getEntitiesByQuery(any())).thenReturn(entityList);

//         mResolver.requestCapabilityState(capStateRequest, null);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(capStateRequest, times(1)).getState();
//         verify(capStateRequest, times(2)).getCapability();
//         verify(capStateRequest, times(1)).getDeviceInformation();
//         verify(mServiceAdapter, times(1)).getEntitiesByQuery(any());
//     }

//     @Test
//     public void testRequestCapabilityStateCallbackNotOk() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(REQ_CAP_ACTIVATE);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.CANCELED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };

//         when(capStateRequest.getCapability()).thenReturn(CAP_ENS_LUF);
//         DeviceInformation devInfo = mock(DeviceInformation.class);
//         List<Entity> entityList = new ArrayList<>();
//         Entity entity = mock(Entity.class);
//         entityList.add(entity);
//         when(entity.getId()).thenReturn(mUuid);
//         when(capStateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(mServiceAdapter.getEntitiesByQuery(any())).thenReturn(entityList);
//         Answer<Void> cbAnswer =
//                 invocation -> {
//                     IResultCallback resultCallback = invocation.getArgument(3);
//                     resultCallback.onFinish(ResultCode.RC_ERROR.getCode(), TEST_STRING_MESSAGE);
//                     return null;
//                 };
//         Mockito.doAnswer(cbAnswer)
//                 .when(mControllerAdapter)
//                 .setExtraData(any(), any(), any(), any());

//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//         assertTrue(result.get());

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(capStateRequest, times(1)).getState();
//         verify(capStateRequest, times(2)).getCapability();
//         verify(capStateRequest, times(1)).getDeviceInformation();
//         verify(mServiceAdapter, times(1)).getEntitiesByQuery(any());
//     }

//     @Test
//     public void testRequestCancelCapabilityState() {
//         mResolver.requestCancelCapabilityState(TEST_INT_VALUE);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CANCEL_CAPABILITY_STATE));
//     }

//     @Test
//     public void testRequestCapabilityUpdateLufMatch() throws RemoteException {
//         CapabilityUpdateRequest capUpdateRequest = mock(CapabilityUpdateRequest.class);
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (CAP_ENS_LUF.equals(r.getExtraData(EXTRA_CAPABILITIES))) {
//                             result.set(true);
//                         }
//                     }
//                 };
//         DeviceInformation devInfo = mock(DeviceInformation.class);

//         when(capUpdateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(devInfo.getExtraData(EXTRA_USB_CONFIG_NAME)).thenReturn(LUF_USB_CONFIG);
//         when(devInfo.getExtraData(EXTRA_USB_TTY_INTERFACES)).thenReturn("");

//         List<Entity> entityList = new ArrayList<>();
//         Entity testEntity = mock(Entity.class);
//         entityList.add(testEntity);
//         when(testEntity.getExtraData(USB_CONFIG_NAME)).thenReturn(LUF_USB_CONFIG);
//         when(testEntity.getName()).thenReturn(LUF_LINK_NAME);
//         when(mChainHolder.getEntityList(any())).thenReturn(entityList);

//         mResolver.requestCapabilityUpdate(capUpdateRequest, iResultCallback);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE));
//         verify(testEntity, times(1)).getExtraData(anyString());
//         verify(capUpdateRequest, times(1)).getDeviceInformation();
//         verify(mChainHolder, times(1)).getEntityList(any());
//         assertTrue(result.get());
//     }

//     @Test
//     public void testRequestCapabilityUpdateLufMatchWithDynamicTtyDetection()
//             throws RemoteException, IOException {
//         CapabilityUpdateRequest capUpdateRequest = mock(CapabilityUpdateRequest.class);
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (CAP_ENS_LUF.equals(r.getExtraData(EXTRA_CAPABILITIES))) {
//                             result.set(true);
//                         }
//                     }
//                 };
//         DeviceInformation devInfo = mock(DeviceInformation.class);

//         when(capUpdateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(devInfo.getExtraData(EXTRA_USB_CONFIG_NAME)).thenReturn(LUF_USB_CONFIG);
//         when(devInfo.getExtraData(EXTRA_SYS_ENT)).thenReturn("1-1");
//         when(devInfo.getExtraData(EXTRA_USB_TTY_INTERFACES)).thenReturn("[1-1:2.0]");
//         File mockedSysFsRoot = mTemporaryFolder.newFolder("test-dir");
//         mTemporaryFolder.newFolder("test-dir", "1-1", "1-1:2.0", "tty", "ttyACM1");
//         Properties.set(
//                 PROP_SYS_FS_TTY_DEV_TEMPLATE, mockedSysFsRoot.getAbsolutePath() + "/%s/%s/tty");

//         List<Entity> entityList = new ArrayList<>();
//         ParcelUuid uuid = new ParcelUuid(UUID.randomUUID());
//         Entity testEntity = mock(Entity.class);
//         entityList.add(testEntity);
//         when(testEntity.getId()).thenReturn(uuid);
//         when(testEntity.getExtraData(USB_CONFIG_NAME)).thenReturn(LUF_USB_CONFIG);
//         when(testEntity.getName()).thenReturn(LUF_LINK_NAME);
//         when(mChainHolder.getEntityList(any())).thenReturn(entityList);

//         mResolver.requestCapabilityUpdate(capUpdateRequest, iResultCallback);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE));
//         verify(testEntity, times(1)).getExtraData(anyString());
//         verify(capUpdateRequest, times(1)).getDeviceInformation();
//         verify(mChainHolder, times(2)).getEntityList(any());
//         verify(mChainHolder, times(1)).setExtraData(uuid, PPPD_TTY_DEVICE_PATH, "/dev/ttyACM1");
//         assertTrue(result.get());
//     }

//     @Test
//     public void testRequestCapabilityUpdateTcuMatch() throws RemoteException {
//         CapabilityUpdateRequest capUpdateRequest = mock(CapabilityUpdateRequest.class);
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (CAP_ENS_TCU.equals(r.getExtraData(EXTRA_CAPABILITIES))) {
//                             result.set(true);
//                         }
//                     }
//                 };
//         DeviceInformation devInfo = mock(DeviceInformation.class);

//         when(capUpdateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(devInfo.getExtraData(EXTRA_USB_CONFIG_NAME)).thenReturn(TCU_USB_CONFIG);
//         when(devInfo.getExtraData(EXTRA_USB_TTY_INTERFACES)).thenReturn("");

//         List<Entity> entityList = new ArrayList<>();
//         Entity testEntity = mock(Entity.class);
//         entityList.add(testEntity);
//         when(testEntity.getExtraData(USB_CONFIG_NAME)).thenReturn(TCU_USB_CONFIG);
//         when(testEntity.getName()).thenReturn(TCU_LINK_NAME);
//         when(mChainHolder.getEntityList(any()))
//                 .thenReturn(new ArrayList<>())
//                 .thenReturn(entityList);

//         mResolver.requestCapabilityUpdate(capUpdateRequest, iResultCallback);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE));
//         verify(testEntity, times(1)).getExtraData(anyString());
//         verify(capUpdateRequest, times(1)).getDeviceInformation();
//         verify(mChainHolder, times(2)).getEntityList(any());
//         assertTrue(result.get());
//     }

//     @Test
//     public void testRequestCapabilityUpdateTcuMatchWithDynamicTtyDetection()
//             throws RemoteException, IOException {
//         CapabilityUpdateRequest capUpdateRequest = mock(CapabilityUpdateRequest.class);
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (CAP_ENS_TCU.equals(r.getExtraData(EXTRA_CAPABILITIES))) {
//                             result.set(true);
//                         }
//                     }
//                 };
//         DeviceInformation devInfo = mock(DeviceInformation.class);

//         when(capUpdateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(devInfo.getExtraData(EXTRA_USB_CONFIG_NAME)).thenReturn(TCU_USB_CONFIG);
//         when(devInfo.getExtraData(EXTRA_SYS_ENT)).thenReturn("1-1");
//         when(devInfo.getExtraData(EXTRA_USB_TTY_INTERFACES)).thenReturn("[1-1:2.0, 1-1:2.2]");
//         File mockedSysFsRoot = mTemporaryFolder.newFolder("test-dir");
//         mTemporaryFolder.newFolder("test-dir", "1-1", "1-1:2.0", "tty", "ttyACM1");
//         mTemporaryFolder.newFolder("test-dir", "1-1", "1-1:2.2", "tty", "ttyACM2");
//         Properties.set(
//                 PROP_SYS_FS_TTY_DEV_TEMPLATE, mockedSysFsRoot.getAbsolutePath() + "/%s/%s/tty");

//         List<Entity> entityList = new ArrayList<>();
//         ParcelUuid uuid = new ParcelUuid(UUID.randomUUID());
//         Entity testEntity = mock(Entity.class);
//         entityList.add(testEntity);
//         when(testEntity.getId()).thenReturn(uuid);
//         when(testEntity.getExtraData(USB_CONFIG_NAME)).thenReturn(TCU_USB_CONFIG);
//         when(testEntity.getName()).thenReturn(TCU_LINK_NAME);
//         when(mChainHolder.getEntityList(any()))
//                 .thenReturn(new ArrayList<>())
//                 .thenReturn(entityList);

//         mResolver.requestCapabilityUpdate(capUpdateRequest, iResultCallback);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE));
//         verify(testEntity, times(1)).getExtraData(anyString());
//         verify(testEntity, times(1)).getExtraData(anyString());
//         verify(capUpdateRequest, times(1)).getDeviceInformation();
//         verify(mChainHolder, times(3)).getEntityList(any());
//         verify(mChainHolder, times(1)).setExtraData(uuid, PPPD_TTY_DEVICE_PATH, "/dev/ttyACM1");
//         verify(mChainHolder, times(1))
//                 .setExtraData(uuid, PPPD_TTY_CONTROL_DEVICE_PATH, "/dev/ttyACM2");
//         assertTrue(result.get());
//     }

//     @Test
//     public void testRequestCapabilityUpdateTcuMatchWithDynamicTtyDetectionEntityNotFound()
//             throws RemoteException, IOException {
//         CapabilityUpdateRequest capUpdateRequest = mock(CapabilityUpdateRequest.class);
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (CAP_ENS_TCU.equals(r.getExtraData(EXTRA_CAPABILITIES))) {
//                             result.set(true);
//                         }
//                     }
//                 };
//         DeviceInformation devInfo = mock(DeviceInformation.class);

//         when(capUpdateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(devInfo.getExtraData(EXTRA_USB_CONFIG_NAME)).thenReturn(TCU_USB_CONFIG);
//         when(devInfo.getExtraData(EXTRA_SYS_ENT)).thenReturn("1-1");
//         when(devInfo.getExtraData(EXTRA_USB_TTY_INTERFACES)).thenReturn("[1-1:2.0, 1-1:2.2]");
//         File mockedSysFsRoot = mTemporaryFolder.newFolder("test-dir");
//         mTemporaryFolder.newFolder("test-dir", "1-1", "1-1:2.0", "tty", "ttyACM1");
//         mTemporaryFolder.newFolder("test-dir", "1-1", "1-1:2.2", "tty", "ttyACM2");
//         Properties.set(
//                 PROP_SYS_FS_TTY_DEV_TEMPLATE, mockedSysFsRoot.getAbsolutePath() + "/%s/%s/tty");

//         List<Entity> entityList = new ArrayList<>();
//         ParcelUuid uuid = new ParcelUuid(UUID.randomUUID());
//         Entity testEntity = mock(Entity.class);
//         entityList.add(testEntity);
//         when(testEntity.getId()).thenReturn(uuid);
//         when(testEntity.getExtraData(USB_CONFIG_NAME)).thenReturn(TCU_USB_CONFIG);
//         when(testEntity.getName()).thenReturn(TCU_LINK_NAME);
//         when(mChainHolder.getEntityList(any()))
//                 .thenReturn(new ArrayList<>())
//                 .thenReturn(entityList)
//                 .thenReturn(Collections.emptyList());

//         mResolver.requestCapabilityUpdate(capUpdateRequest, iResultCallback);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE));
//         verify(testEntity, times(1)).getExtraData(anyString());
//         verify(testEntity, times(1)).getExtraData(anyString());
//         verify(capUpdateRequest, times(1)).getDeviceInformation();
//         verify(mChainHolder, times(3)).getEntityList(any());
//         verify(mChainHolder, times(0)).setExtraData(any(), anyString(), anyString());
//         assertTrue(result.get());
//     }

//     @Test
//     public void testRequestCapabilityUpdateTcuMatchWithDynamicTtyDetectionWrongNumOfInterfaces()
//             throws RemoteException, IOException {
//         CapabilityUpdateRequest capUpdateRequest = mock(CapabilityUpdateRequest.class);
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (CAP_ENS_TCU.equals(r.getExtraData(EXTRA_CAPABILITIES))) {
//                             result.set(true);
//                         }
//                     }
//                 };
//         DeviceInformation devInfo = mock(DeviceInformation.class);

//         when(capUpdateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(devInfo.getExtraData(EXTRA_USB_CONFIG_NAME)).thenReturn(TCU_USB_CONFIG);
//         when(devInfo.getExtraData(EXTRA_SYS_ENT)).thenReturn("1-1");
//         when(devInfo.getExtraData(EXTRA_USB_TTY_INTERFACES))
//                 .thenReturn("[1-1:2.0, 1-1:2.2, 1-1:2.4]");
//         File mockedSysFsRoot = mTemporaryFolder.newFolder("test-dir");
//         mTemporaryFolder.newFolder("test-dir", "1-1", "1-1:2.0", "tty", "ttyACM1");
//         mTemporaryFolder.newFolder("test-dir", "1-1", "1-1:2.2", "tty", "ttyACM2");
//         mTemporaryFolder.newFolder("test-dir", "1-1", "1-1:2.4", "tty", "ttyACM3");
//         Properties.set(
//                 PROP_SYS_FS_TTY_DEV_TEMPLATE, mockedSysFsRoot.getAbsolutePath() + "/%s/%s/tty");

//         List<Entity> entityList = new ArrayList<>();
//         ParcelUuid uuid = new ParcelUuid(UUID.randomUUID());
//         Entity testEntity = mock(Entity.class);
//         entityList.add(testEntity);
//         when(testEntity.getId()).thenReturn(uuid);
//         when(testEntity.getExtraData(USB_CONFIG_NAME)).thenReturn(TCU_USB_CONFIG);
//         when(testEntity.getName()).thenReturn(TCU_LINK_NAME);
//         when(mChainHolder.getEntityList(any()))
//                 .thenReturn(new ArrayList<>())
//                 .thenReturn(entityList);

//         mResolver.requestCapabilityUpdate(capUpdateRequest, iResultCallback);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE));
//         verify(testEntity, times(1)).getExtraData(anyString());
//         verify(testEntity, times(1)).getExtraData(anyString());
//         verify(capUpdateRequest, times(1)).getDeviceInformation();
//         verify(mChainHolder, times(3)).getEntityList(any());
//         verify(mChainHolder, times(0)).setExtraData(any(), anyString(), anyString());
//         assertTrue(result.get());
//     }

//     @Test
//     public void testRequestCapabilityUpdateTcuMatchNullCallback() throws RemoteException {
//         CapabilityUpdateRequest capUpdateRequest = mock(CapabilityUpdateRequest.class);
//         DeviceInformation devInfo = mock(DeviceInformation.class);

//         when(capUpdateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(devInfo.getExtraData(EXTRA_USB_CONFIG_NAME)).thenReturn(TCU_USB_CONFIG);
//         when(devInfo.getExtraData(EXTRA_USB_TTY_INTERFACES)).thenReturn("");

//         List<Entity> entityList = new ArrayList<>();
//         Entity testEntity = mock(Entity.class);
//         entityList.add(testEntity);
//         when(testEntity.getExtraData(USB_CONFIG_NAME)).thenReturn(TCU_USB_CONFIG);
//         when(testEntity.getName()).thenReturn(TCU_LINK_NAME);
//         when(mChainHolder.getEntityList(any()))
//                 .thenReturn(new ArrayList<>())
//                 .thenReturn(entityList);

//         mResolver.requestCapabilityUpdate(capUpdateRequest, null);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE));
//         verify(testEntity, times(1)).getExtraData(anyString());
//         verify(capUpdateRequest, times(1)).getDeviceInformation();
//         verify(mChainHolder, times(2)).getEntityList(any());
//     }

//     @Test
//     public void testRequestCapabilityUpdateMatchDeviceNameIsNull() throws RemoteException {
//         CapabilityUpdateRequest capUpdateRequest = mock(CapabilityUpdateRequest.class);
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (CAP_ENS_TCU.equals(r.getExtraData(EXTRA_CAPABILITIES))
//                                 || CAP_ENS_LUF.equals(r.getExtraData(EXTRA_CAPABILITIES))) {
//                             result.set(true);
//                         }
//                     }
//                 };
//         DeviceInformation devInfo = mock(DeviceInformation.class);

//         when(capUpdateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(devInfo.getExtraData(EXTRA_VID)).thenReturn(TEST_VID);
//         when(devInfo.getExtraData(EXTRA_PID)).thenReturn(TEST_PID);
//         doReturn(null).when(mResolver).getLufLinkName();

//         mResolver.requestCapabilityUpdate(capUpdateRequest, iResultCallback);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE));
//         assertFalse(result.get());
//     }

//     @Test
//     public void testRequestCapabilityUpdateChainHolderIsNull() throws RemoteException {
//         CapabilityUpdateRequest capUpdateRequest = mock(CapabilityUpdateRequest.class);
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 spy(
//                         new ICallback.Stub() {
//                             @Override
//                             public void onFinish(Response r) {
//                                 if (CAP_ENS_TCU.equals(r.getExtraData(EXTRA_CAPABILITIES))
//                                         ||
// CAP_ENS_LUF.equals(r.getExtraData(EXTRA_CAPABILITIES))) {
//                                     result.set(true);
//                                 }
//                             }
//                         });
//         DeviceInformation devInfo = mock(DeviceInformation.class);

//         when(capUpdateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(devInfo.getExtraData(EXTRA_VID)).thenReturn(TEST_VID);
//         when(devInfo.getExtraData(EXTRA_PID)).thenReturn(TEST_PID);

//         mResolver.requestCapabilityUpdate(capUpdateRequest, iResultCallback);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE));

//         verify(capUpdateRequest, times(1)).getDeviceInformation();
//         verify(iResultCallback, times(1)).onFinish(any());
//         assertFalse(result.get());
//     }

//     @Test
//     public void testGetTcuLufLinkName() {
//         assertEquals(TCU_LINK_NAME, mResolver.getTcuLinkName());
//         assertEquals(LUF_LINK_NAME, mResolver.getLufLinkName());
//     }

//     @Test
//     public void testRequestCapabilityStateDeactivate() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(REQ_CAP_DEACTIVATE);
//         when(capStateRequest.getCapability()).thenReturn(CAP_ENS_LUF);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.CANCELED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };

//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         assertTrue(result.get());
//         verify(capStateRequest, times(1)).getState();
//         verify(capStateRequest, times(1)).getCapability();
//     }

//     @Test
//     public void testGetLufTcuLinkNameEmptyPathEntityList() {
//         mResolver = new UsbSerialResolver(mChainHolder);
//         when(mChainHolder.getEntityList(any())).thenReturn(new ArrayList<>());

//         assertNull(mResolver.getLufLinkName());
//         assertNull(mResolver.getTcuLinkName());
//     }

//     @Test
//     public void testGetLufLinkNameEmptyPathLowers() {
//         mResolver = new UsbSerialResolver(mChainHolder);
//         Entity pathEntity = mock(Entity.class);

//
// when(mChainHolder.getEntityList(any())).thenReturn(Collections.singletonList(pathEntity));

//         assertNull(mResolver.getLufLinkName());
//     }

//     @Test
//     public void testGetLufLinkNameEmptyPathnodeEntityList() {
//         mResolver = new UsbSerialResolver(mChainHolder);
//         Entity pathEntity = mock(Entity.class);

//         when(pathEntity.getExtraData(LOWERS)).thenReturn(TEST_PATHNODE_NAME);
//         when(mChainHolder.getEntityList(any()))
//                 .thenReturn(Collections.singletonList(pathEntity))
//                 .thenReturn(Collections.emptyList());

//         assertNull(mResolver.getLufLinkName());
//     }

//     @Test
//     public void testGetLufLinkNameEmptyPathnodeLowers() {
//         mResolver = new UsbSerialResolver(mChainHolder);
//         Entity entity = mock(Entity.class);
//         when(entity.getExtraData(LOWERS)).thenReturn(TEST_PATHNODE_NAME).thenReturn(null);

//         when(mChainHolder.getEntityList(any())).thenReturn(Collections.singletonList(entity));

//         assertNull(mResolver.getLufLinkName());
//     }

//     @Test
//     public void testGetLufLinkName() {
//         mResolver = new UsbSerialResolver(mChainHolder);
//         Entity entity = mock(Entity.class);
//
// when(entity.getExtraData(LOWERS)).thenReturn(TEST_PATHNODE_NAME).thenReturn(LUF_LINK_NAME);

//         when(mChainHolder.getEntityList(any())).thenReturn(Collections.singletonList(entity));

//         assertEquals(LUF_LINK_NAME, mResolver.getLufLinkName());
//         verify(mChainHolder, times(2)).getEntityList(any());

//         // case mLufLinkName is not empty
//         assertEquals(LUF_LINK_NAME, mResolver.getLufLinkName());
//         verify(mChainHolder, times(2)).getEntityList(any());
//     }

//     @Test
//     public void testGetTcuLinkName() {
//         mResolver = new UsbSerialResolver(mChainHolder);
//         Entity entity = mock(Entity.class);
//
// when(entity.getExtraData(LOWERS)).thenReturn(TEST_PATHNODE_NAME).thenReturn(TCU_LINK_NAME);

//         when(mChainHolder.getEntityList(any())).thenReturn(Collections.singletonList(entity));

//         assertEquals(TCU_LINK_NAME, mResolver.getTcuLinkName());
//         verify(mChainHolder, times(2)).getEntityList(any());

//         // case mTcuLinkName is not empty
//         assertEquals(TCU_LINK_NAME, mResolver.getTcuLinkName());
//         verify(mChainHolder, times(2)).getEntityList(any());
//     }

//     @Test
//     public void testTryRegisterPostponedNetwork() throws RemoteException {
//         CapabilityStateRequest capStateRequest = mock(CapabilityStateRequest.class);
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(REQ_CAP_ACTIVATE);
//         when(capStateRequest.getCapability()).thenReturn(CAP_ENS_LUF);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.SUCCEED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };

//         List<Entity> entityList = new ArrayList<>();
//         Entity entity = mock(Entity.class);
//         entityList.add(entity);

//         when(mChainHolder.getEntityList(any())).thenReturn(entityList);

//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//         assertFalse(result.get());
//         verify(mChainHolder, times(1)).getEntityList(any());
//         verify(capStateRequest, times(1)).getDeviceInformation();

//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//         assertFalse(result.get());
//         verify(mChainHolder, times(2)).getEntityList(any());
//         verify(capStateRequest, times(2)).getDeviceInformation();
//     }

//     @Test
//     public void testDeactivateCapabilityDetectedCaseSuccess() throws RemoteException {
//         CapabilityStateRequest activateRequest = mock(CapabilityStateRequest.class);
//         activateCapability(activateRequest, CAP_ENS_LUF);

//         CapabilityStateRequest deactivateRequest = mock(CapabilityStateRequest.class);
//         Entity testEntity = mock(Entity.class);
//         when(testEntity.getId()).thenReturn(mock(ParcelUuid.class));
//         when(testEntity.getExtraData(WHEN_ADD)).thenReturn(WHEN_ADD_DETECTED);
//         when(testEntity.getName()).thenReturn(LUF_LINK_NAME);
//         deactivateCapability(deactivateRequest, testEntity);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(deactivateRequest, times(1)).getState();
//         verify(deactivateRequest, times(1)).getCapability();
//         verify(mControllerAdapter, times(1))
//                 .removeEntity(any(ParcelUuid.class), any(IResultCallback.class));
//     }

//     @Test
//     public void testDeactivateCapabilityDetectedCaseError() throws RemoteException {
//         CapabilityStateRequest activateRequest = mock(CapabilityStateRequest.class);
//         activateCapability(activateRequest, CAP_ENS_LUF);

//         CapabilityStateRequest deactivateRequest = mock(CapabilityStateRequest.class);
//         Entity testEntity = mock(Entity.class);
//         when(testEntity.getId()).thenReturn(mock(ParcelUuid.class));
//         when(testEntity.getExtraData(WHEN_ADD)).thenReturn(WHEN_ADD_DETECTED);
//         when(testEntity.getName()).thenReturn(LUF_LINK_NAME);
//         Answer<Void> cbAnswer =
//                 invocation -> {
//                     IResultCallback resultCallback = invocation.getArgument(1);
//                     resultCallback.onFinish(ResultCode.RC_ERROR.getCode(), TEST_STRING_MESSAGE);
//                     return null;
//                 };
//         Mockito.doAnswer(cbAnswer)
//                 .when(mControllerAdapter)
//                 .removeEntity(any(ParcelUuid.class), any(IResultCallback.class));

//         deactivateCapability(deactivateRequest, testEntity);
//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(deactivateRequest, times(1)).getState();
//         verify(deactivateRequest, times(1)).getCapability();
//         verify(mControllerAdapter, times(1))
//                 .removeEntity(any(ParcelUuid.class), any(IResultCallback.class));
//     }

//     @Test
//     public void testDeactivateCapabilityStartupCaseSuccess() throws RemoteException {
//         CapabilityStateRequest activateRequest = mock(CapabilityStateRequest.class);
//         activateCapability(activateRequest, CAP_ENS_LUF);

//         CapabilityStateRequest deactivateRequest = mock(CapabilityStateRequest.class);
//         Entity testEntity = mock(Entity.class);
//         when(testEntity.getId()).thenReturn(mock(ParcelUuid.class));
//         when(testEntity.getExtraData(WHEN_ADD)).thenReturn(WHEN_ADD_STARTUP);
//         when(testEntity.getName()).thenReturn(LUF_LINK_NAME);
//         deactivateCapability(deactivateRequest, testEntity);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(deactivateRequest, times(1)).getState();
//         verify(deactivateRequest, times(1)).getCapability();
//         verify(mControllerAdapter, times(1))
//                 .setExtraDataWithoutRequest(any(ParcelUuid.class), eq(SYSFS_REAL_DEVICE),
// eq(null));
//     }

//     @Test
//     public void testDeactivateCapabilityNullEntity() throws RemoteException {
//         CapabilityStateRequest activateRequest = mock(CapabilityStateRequest.class);
//         activateCapability(activateRequest, CAP_ENS_LUF);
//         CapabilityStateRequest deactivateRequest = mock(CapabilityStateRequest.class);
//         deactivateCapability(deactivateRequest, null);

//         assertTrue(MLog.checkLogIdCalled(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE));
//         verify(deactivateRequest, times(1)).getState();
//         verify(deactivateRequest, times(1)).getCapability();
//         verify(mControllerAdapter, times(0))
//                 .removeEntity(any(ParcelUuid.class), any(IResultCallback.class));
//         verify(mControllerAdapter, times(0))
//                 .setExtraDataWithoutRequest(any(ParcelUuid.class), eq(SYSFS_REAL_DEVICE),
// eq(null));
//     }

//     private void activateCapability(CapabilityStateRequest capStateRequest, String capability)
//             throws RemoteException {
//         when(capStateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(capStateRequest.getState()).thenReturn(REQ_CAP_ACTIVATE);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.SUCCEED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };

//         when(capStateRequest.getCapability()).thenReturn(capability);
//         DeviceInformation devInfo = mock(DeviceInformation.class);
//         List<Entity> entityList = new ArrayList<>();
//         Entity entity = mock(Entity.class);
//         entityList.add(entity);
//         when(entity.getId()).thenReturn(mUuid);
//         when(capStateRequest.getDeviceInformation()).thenReturn(devInfo);
//         when(mServiceAdapter.getEntitiesByQuery(any())).thenReturn(entityList);

//         mResolver.requestCapabilityState(capStateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//         assertTrue(result.get());
//     }

//     private void deactivateCapability(CapabilityStateRequest deactivateRequest, Entity entity)
//             throws RemoteException {
//         when(deactivateRequest.toString()).thenReturn(TEST_STRING_MESSAGE);
//         when(deactivateRequest.getState()).thenReturn(REQ_CAP_DEACTIVATE);
//         when(deactivateRequest.getCapability()).thenReturn(CAP_ENS_LUF);

//         List<Entity> entityList = new ArrayList<>();
//         entityList.add(entity);
//         when(mServiceAdapter.getEntitiesByQuery(any())).thenReturn(entityList);

//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         ICallback iResultCallback =
//                 new ICallback.Stub() {
//                     @Override
//                     public void onFinish(Response r) {
//                         if (Result.SUCCEED.equals(r.getResult())) {
//                             result.set(true);
//                         }
//                         condVar.open();
//                     }
//                 };
//         mResolver.requestCapabilityState(deactivateRequest, iResultCallback);
//         condVar.block(TIMEOUT_MS);
//     }

//     @Before
//     public void setUp() {
//         mChainHolder = mock(ChainHolder.class);
//         mResolver = spy(new UsbSerialResolver(mChainHolder));
//         doReturn(LUF_LINK_NAME).when(mResolver).getLufLinkName();
//         doReturn(TCU_LINK_NAME).when(mResolver).getTcuLinkName();
//         mUuid = new ParcelUuid(UUID.randomUUID());
//         MLog.resetLogIdCallList();
//         Log.resetMessageList();
//         mServiceAdapter = spy(new ExtNetworkServiceBinderAdapter());
//         mControllerAdapter = spy(new ExtNetworkControllerBinderAdapter());
//         ExtNetworkControllerManager.setBinder(mControllerAdapter);
//         when(mControllerAdapter.getService()).thenReturn(mServiceAdapter);
//     }
// }
