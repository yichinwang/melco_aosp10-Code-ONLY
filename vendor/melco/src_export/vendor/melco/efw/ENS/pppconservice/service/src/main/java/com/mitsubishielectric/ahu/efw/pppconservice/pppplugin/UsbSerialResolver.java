/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// -->> The actual version of libs/com.mitsubishielectric.ahu.efw.lib.cms_classes.jar shall
// -->> be added to the project in the case of enabling of this functionality

// package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

// import static
// com.mitsubishielectric.ahu.efw.lib.cms.CapabilityResolverAdapter.EXTRA_CAPABILITIES;
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.Capabilities.CAP_ENS_LUF;
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.Capabilities.CAP_ENS_TCU;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.CapabilityStateRequest.REQ_CAP_ACTIVATE;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.CapabilityStateRequest.REQ_CAP_DEACTIVATE;
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation.EXTRA_DEV_PATH;
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation.EXTRA_SYS_ENT;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation.EXTRA_USB_CONFIG_NAME;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation.EXTRA_USB_TTY_INTERFACES;
// import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.LOWERS;
// import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_TYPE;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_TTY_CONTROL_DEVICE_PATH;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_TTY_DEVICE_PATH;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.SYSFS_REAL_DEVICE;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.USB_CONFIG_NAME;
// import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.WHEN_ADD;
// import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.NetworkType.TYPE_LUF;
// import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.NetworkType.TYPE_TCU;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.SPACE_DELIMITER;
// import static
// com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.WHEN_ADD_DETECTED;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_SYS_FS_TTY_DEV_TEMPLATE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_CAPABILITY_ACTIVATED;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_CAPABILITY_ALREADY_ACTIVE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_GET_LINK_BY_NAME;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_GET_LINK_BY_NAME_EXCEPTION;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_MATCH_DEVICE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_MATCH_DEVICE_NAME_IS_NULL;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_MATCH_DEVICE_NOT_FOUND;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_ON_REGISTER;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_REQUEST_CANCEL_CAPABILITY_STATE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE_DEVICE_MATCH;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE_NO_MATCH;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_CALLBACK;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_FAILED;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_PARAMETER_IS_NULL;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_TIMEOUT;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USB_SERIAL_RESOLVER_UPDATE_EXTRA_UNSUPPORTED_CAPABILITY;
// import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_ACTIVATE_CAPABILITY;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_ACTIVATE_CAPABILITY_NET_REG_FAILED;
// import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_GET_LINK_BY_NET_TYPE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_GET_LINK_BY_NET_TYPE_NO_LOWERS_IN_PATH;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_GET_LINK_BY_NET_TYPE_NO_LOWERS_IN_PATHNODE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_GET_LINK_BY_NET_TYPE_PATHNODE_LIST_EMPTY;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_GET_LINK_BY_NET_TYPE_PATH_LIST_EMPTY;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_GET_LINK_BY_NET_TYPE_SUCCESS;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_REQ_CAP_STATE_UNSUPPORTED_STATE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_RESOLVE_TTY_PATH_ENTITY_NOT_FOUND;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_RESOLVE_TTY_PATH_IF_NOT_FOUND;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_RESOLVE_TTY_PATH_WRONG_IF_NUM;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_TRY_REG_POSTPONED_NET;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_TRY_REG_POSTPONED_NET_NAME_IS_NULL;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_TRY_REG_POSTPONED_NET_NO_CHAINS_FOUND;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_UPDATE_TTY_CONTROL_PATH;
// import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.USR_UPDATE_TTY_DEV_PATH;
// import static com.mitsubishielectric.ahu.efw.pppconservice.PppUtils.toStringOrNull;

// import android.annotation.NonNull;
// import android.os.ConditionVariable;
// import android.os.RemoteException;
// import android.text.TextUtils;
// import android.util.Pair;
// import com.mitsubishielectric.ahu.efw.lib.cms.ICallback;
// import com.mitsubishielectric.ahu.efw.lib.cms.ICapabilityResolver;
// import com.mitsubishielectric.ahu.efw.lib.cms.IEventListener;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.Capabilities;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.CapabilityStateRequest;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.CapabilityUpdateRequest;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.Response;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.Result;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
// import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
// import com.mitsubishielectric.ahu.efw.pppconservice.PppLogWrapper;
// import com.mitsubishielectric.ahu.efw.pppconservice.Properties;
// import java.io.File;
// import java.util.ArrayList;
// import java.util.Collections;
// import java.util.List;
// import java.util.concurrent.atomic.AtomicBoolean;
// import java.util.regex.Matcher;
// import java.util.regex.Pattern;

// public class UsbSerialResolver extends ICapabilityResolver.Stub {

//     private static final String USB_IF_REGEX = "(\\d{1,3}-\\d{1,3}:\\d{1,3}\\.\\d{1,3})";
//     private static final int LUF_TTY_IF_NUM = 1;
//     private static final int TCU_TTY_IF_NUM = 2;
//     private static final int TIMEOUT_MS = 500;
//     private final PppLogWrapper mLog = new PppLogWrapper();
//     private final Capabilities mActiveCapabilities = new Capabilities();
//     private final ExtNetworkControllerManager mExtNetworkControllerManager =
//             ExtNetworkControllerManager.getInstance();
//     private final ChainHolder mChainHolder;
//     private String mTcuLinkName;
//     private String mLufLinkName;

//     public UsbSerialResolver(ChainHolder holder) {
//         mChainHolder = holder;
//     }

//     @Override
//     public void onRegistered(Response response) {
//         mLog.i(USB_SERIAL_RESOLVER_ON_REGISTER, response.getResult().toString());
//     }

//     @Override
//     public void requestCapabilityState(
//             CapabilityStateRequest capabilityStateRequest, ICallback iCallback)
//             throws RemoteException {
//         mLog.i(
//                 USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE,
//                 "CapabilityStateRequest: " + capabilityStateRequest.toString());
//         Response response = new Response(Result.CANCELED);
//         int capabilityState = capabilityStateRequest.getState();

//         if (REQ_CAP_ACTIVATE == capabilityState) {
//             if (activateCapability(capabilityStateRequest)) {
//                 response.setResult(Result.SUCCEED);
//             }
//         } else if (REQ_CAP_DEACTIVATE == capabilityState) {
//             String capability = capabilityStateRequest.getCapability();
//             if (mActiveCapabilities.contains(capability)) {
//                 deactivateCapability(capability);
//                 response.setResult(Result.SUCCEED);
//             }
//         } else {
//             mLog.i(USR_REQ_CAP_STATE_UNSUPPORTED_STATE, String.valueOf(capabilityState));
//         }
//         if (iCallback != null) {
//             iCallback.onFinish(response);
//         }
//     }

//     @Override
//     public void requestCancelCapabilityState(int id) {
//         mLog.i(USB_SERIAL_RESOLVER_REQUEST_CANCEL_CAPABILITY_STATE, "Id: " + id);
//     }

//     @Override
//     public void requestCapabilityUpdate(
//             CapabilityUpdateRequest capabilityUpdateRequest, ICallback iCallback)
//             throws RemoteException {
//         mLog.i(
//                 USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE,
//                 "CapabilityUpdateRequest: " + capabilityUpdateRequest.toString());
//         Response response = new Response(Result.PLG_ERR);
//         DeviceInformation devInfo = capabilityUpdateRequest.getDeviceInformation();
//         String usbConfigName = devInfo.getExtraData(EXTRA_USB_CONFIG_NAME);
//         Capabilities capabilities = new Capabilities();

//         if (matchDevice(getLufLinkName(), usbConfigName)) {
//             resolveTtyDevicePaths(getLufLinkName(), devInfo);
//             capabilities.add(CAP_ENS_LUF);
//             mLog.i(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE_DEVICE_MATCH, getLufLinkName());
//         } else if (matchDevice(getTcuLinkName(), usbConfigName)) {
//             resolveTtyDevicePaths(getTcuLinkName(), devInfo);
//             capabilities.add(CAP_ENS_TCU);
//             mLog.i(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE_DEVICE_MATCH, getTcuLinkName());
//         } else {
//             mLog.i(USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE_NO_MATCH, usbConfigName);
//         }

//         if (capabilities.iterator().hasNext()) {
//             response.setResult(Result.SUCCEED);
//             response.setExtraData(EXTRA_CAPABILITIES, capabilities.iterator().next());
//         }
//         if (iCallback != null) {
//             iCallback.onFinish(response);
//         }
//     }

//     public String getLufLinkName() {
//         if (TextUtils.isEmpty(mLufLinkName)) {
//             mLufLinkName = getLinkNameByNetworkType(TYPE_LUF);
//         }

//         return mLufLinkName;
//     }

//     public String getTcuLinkName() {
//         if (TextUtils.isEmpty(mTcuLinkName)) {
//             mTcuLinkName = getLinkNameByNetworkType(TYPE_TCU);
//         }

//         return mTcuLinkName;
//     }

//     public String getLinkNameByCapability(String capability) {
//         String result = null;

//         if (CAP_ENS_LUF.equals(capability)) {
//             result = getLufLinkName();
//         } else if (CAP_ENS_TCU.equals(capability)) {
//             result = getTcuLinkName();
//         } else {
//             mLog.i(USB_SERIAL_RESOLVER_UPDATE_EXTRA_UNSUPPORTED_CAPABILITY, capability);
//         }

//         return result;
//     }

//     private void resolveTtyDevicePaths(String linkName, DeviceInformation devInfo) {
//         String sysEnt = devInfo.getExtraData(EXTRA_SYS_ENT);
//         Pattern pattern = Pattern.compile(USB_IF_REGEX);
//         Matcher matcher = pattern.matcher(devInfo.getExtraData(EXTRA_USB_TTY_INTERFACES));
//         List<String> ttyDevicePaths = new ArrayList<>();
//         while (matcher.find()) {
//             String usbTtyInterface = matcher.group();
//             String path =
//                     String.format(
//                             Properties.getStringProp(PROP_SYS_FS_TTY_DEV_TEMPLATE),
//                             sysEnt,
//                             usbTtyInterface);
//             File rootTtyDir = new File(path);
//             File[] listOfFiles = rootTtyDir.listFiles();
//             for (File file : listOfFiles) {
//                 ttyDevicePaths.add(file.getName());
//             }
//         }
//         if (!ttyDevicePaths.isEmpty()) {
//             Collections.sort(ttyDevicePaths);
//             List<Entity> entities =
//                     mChainHolder.getEntityList(new EntityQuery().isLink().eqName(linkName));
//             if (!entities.isEmpty()) {
//                 updateTtyDevicePathsExtraData(entities.get(0), ttyDevicePaths);
//             } else {
//                 mLog.i(USR_RESOLVE_TTY_PATH_ENTITY_NOT_FOUND);
//             }
//         } else {
//             mLog.i(USR_RESOLVE_TTY_PATH_IF_NOT_FOUND);
//         }
//     }

//     private void updateTtyDevicePathsExtraData(Entity link, List<String> ttyDevicePaths) {
//         String devFsPrefix = "/dev/";
//         String ttyDeviceInterface = null;
//         String ttyControlInterface = null;
//         switch (ttyDevicePaths.size()) {
//             case LUF_TTY_IF_NUM:
//                 ttyDeviceInterface = devFsPrefix + ttyDevicePaths.get(0);
//                 break;
//             case TCU_TTY_IF_NUM:
//                 ttyDeviceInterface = devFsPrefix + ttyDevicePaths.get(0);
//                 ttyControlInterface = devFsPrefix + ttyDevicePaths.get(1);
//                 break;
//             default:
//                 mLog.i(USR_RESOLVE_TTY_PATH_WRONG_IF_NUM);
//                 break;
//         }
//         if (!TextUtils.isEmpty(ttyDeviceInterface)) {
//             mLog.i(USR_UPDATE_TTY_DEV_PATH, ttyDeviceInterface);
//             mChainHolder.setExtraData(link.getId(), PPPD_TTY_DEVICE_PATH, ttyDeviceInterface);
//         }
//         if (!TextUtils.isEmpty(ttyControlInterface)) {
//             mLog.i(USR_UPDATE_TTY_CONTROL_PATH, ttyControlInterface);
//             mChainHolder.setExtraData(
//                     link.getId(), PPPD_TTY_CONTROL_DEVICE_PATH, ttyControlInterface);
//         }
//     }

//     private String getLinkNameByNetworkType(int networkType) {
//         String result = null;
//         mLog.i(USR_GET_LINK_BY_NET_TYPE, String.valueOf(networkType));
//         EntityQuery query =
//                 new EntityQuery()
//                         .isPath()
//                         .matchExtraData(NETWORK_TYPE, Integer.toString(networkType));
//         List<Entity> entityList = mChainHolder.getEntityList(query);

//         if (!entityList.isEmpty()) {
//             String pathnodeName = entityList.get(0).getExtraData(LOWERS);
//             if (!TextUtils.isEmpty(pathnodeName)) {
//                 pathnodeName = pathnodeName.split(SPACE_DELIMITER)[0];
//                 query = new EntityQuery().isPathNode().eqName(pathnodeName);
//                 entityList = mChainHolder.getEntityList(query);
//                 if (!entityList.isEmpty()) {
//                     String linkName = entityList.get(0).getExtraData(LOWERS);
//                     if (!TextUtils.isEmpty(linkName)) {
//                         mLog.i(USR_GET_LINK_BY_NET_TYPE_SUCCESS, linkName);
//                         result = linkName;
//                     } else {
//                         mLog.i(USR_GET_LINK_BY_NET_TYPE_NO_LOWERS_IN_PATHNODE);
//                     }
//                 } else {
//                     mLog.i(USR_GET_LINK_BY_NET_TYPE_PATHNODE_LIST_EMPTY);
//                 }
//             } else {
//                 mLog.i(USR_GET_LINK_BY_NET_TYPE_NO_LOWERS_IN_PATH);
//             }
//         } else {
//             mLog.i(USR_GET_LINK_BY_NET_TYPE_PATH_LIST_EMPTY);
//         }

//         return result;
//     }

//     private boolean matchDevice(String linkName, @NonNull String usbConfig) {
//         mLog.i(
//                 USB_SERIAL_RESOLVER_MATCH_DEVICE,
//                 "name: " + toStringOrNull(linkName) + ", usbConfig: " + usbConfig);
//         boolean result = false;
//         if (!TextUtils.isEmpty(linkName)) {
//             if (!TextUtils.isEmpty(usbConfig)) {
//                 List<Entity> links =
//                         mChainHolder.getEntityList(new EntityQuery().isLink().eqName(linkName));
//                 result =
//                         links.stream()
//                                 .anyMatch(l ->
// usbConfig.equals(l.getExtraData(USB_CONFIG_NAME)));
//             }
//             if (!result) {
//                 mLog.i(USB_SERIAL_RESOLVER_MATCH_DEVICE_NOT_FOUND, linkName);
//             }
//         } else {
//             mLog.i(USB_SERIAL_RESOLVER_MATCH_DEVICE_NAME_IS_NULL);
//         }
//         return result;
//     }

//     private Entity getLinkByName(String name) {
//         Entity link = null;
//         mLog.i(USB_SERIAL_RESOLVER_GET_LINK_BY_NAME, toStringOrNull(name));

//         if (!TextUtils.isEmpty(name)) {
//             try {
//                 List<Entity> links =
//                         mExtNetworkControllerManager
//                                 .getService()
//                                 .getEntitiesByQuery(new EntityQuery().isLink().eqName(name));
//                 if (!links.isEmpty()) {
//                     link = links.get(0);
//                 }
//             } catch (RemoteException e) {
//                 mLog.e(USB_SERIAL_RESOLVER_GET_LINK_BY_NAME_EXCEPTION, e);
//             }
//         }

//         return link;
//     }

//     private boolean updateExtraDataOnActivation(CapabilityStateRequest capabilityStateRequest) {
//         mLog.i(USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA);
//         ConditionVariable condVar = new ConditionVariable();
//         AtomicBoolean result = new AtomicBoolean(false);
//         String capability = capabilityStateRequest.getCapability();
//         String linkName = getLinkNameByCapability(capability);
//         Entity link = getLinkByName(linkName);
//         DeviceInformation deviceInformation = capabilityStateRequest.getDeviceInformation();

//         if (deviceInformation != null && link != null) {
//             String devicePath = deviceInformation.getExtraData(EXTRA_DEV_PATH);
//             IResultCallback callback =
//                     new IResultCallback.Stub() {
//                         @Override
//                         public void onFinish(int i, String s) {
//                             if (i == ResultCode.RC_OK.getCode()) {
//                                 mLog.i(
//                                         USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_CALLBACK,
//                                         ResultCode.getStringRepresentationFor(i));
//                                 result.set(true);
//                             }
//                             condVar.open();
//                         }
//                     };
//             mExtNetworkControllerManager.setExtraData(
//                     link.getId(), SYSFS_REAL_DEVICE, devicePath, callback);
//             if (!condVar.block(TIMEOUT_MS)) {
//                 mLog.i(USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_TIMEOUT);
//             }
//         } else {
//             mLog.i(
//                     USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_PARAMETER_IS_NULL,
//                     "devInfo: "
//                             + toStringOrNull(deviceInformation)
//                             + ", link: "
//                             + toStringOrNull(link));
//         }

//         return result.get();
//     }

//     private boolean tryRegisterPostponedNetwork(String name) {
//         boolean result = false;
//         mLog.i(USR_TRY_REG_POSTPONED_NET, toStringOrNull(name));

//         if (!TextUtils.isEmpty(name)) {
//             List<Entity> linkList =
//                     mChainHolder.getEntityList(
//                             new EntityQuery()
//                                     .isLink()
//                                     .eqName(name)
//                                     .matchExtraData(WHEN_ADD, WHEN_ADD_DETECTED));
//             if (!linkList.isEmpty()) {
//                 mChainHolder.registerPostponedChain(name);
//             } else {
//                 mLog.i(USR_TRY_REG_POSTPONED_NET_NO_CHAINS_FOUND, name);
//             }
//             result = true;
//         } else {
//             mLog.i(USR_TRY_REG_POSTPONED_NET_NAME_IS_NULL);
//         }

//         return result;
//     }

//     private boolean activateCapability(CapabilityStateRequest capabilityStateRequest) {
//         boolean result = false;
//         String capability = capabilityStateRequest.getCapability();
//         mLog.i(USR_ACTIVATE_CAPABILITY, capability);

//         if (!mActiveCapabilities.contains(capability)) {
//             if (tryRegisterPostponedNetwork(getLinkNameByCapability(capability))) {
//                 if (updateExtraDataOnActivation(capabilityStateRequest)) {
//                     result = true;
//                     mActiveCapabilities.add(capability);
//                     mLog.i(USB_SERIAL_RESOLVER_CAPABILITY_ACTIVATED, capability);
//                 } else {
//                     mLog.i(USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_FAILED);
//                 }
//             } else {
//                 mLog.i(
//                         USR_ACTIVATE_CAPABILITY_NET_REG_FAILED,
//                         "Network Name: "
//                                 + getLinkNameByCapability(capability)
//                                 + ", cap: "
//                                 + capability);
//             }
//         } else {
//             result = true;
//             mLog.i(USB_SERIAL_RESOLVER_CAPABILITY_ALREADY_ACTIVE, capability);
//         }

//         return result;
//     }

//     private void deactivateCapability(String capability) {
//         mLog.i(USR_DEACTIVATE_CAPABILITY, capability);
//         String linkName = getLinkNameByCapability(capability);
//         Entity link = getLinkByName(linkName);
//         if (link != null) {
//             if (WHEN_ADD_DETECTED.equals(link.getExtraData(WHEN_ADD))) {
//                 mLog.i(USR_DEACTIVATE_CAPABILITY_REMOVE_ENTITY, linkName);
//                 mExtNetworkControllerManager.removeEntity(
//                         link.getId(),
//                         new IResultCallback.Stub() {
//                             @Override
//                             public void onFinish(int code, String message) {
//                                 mLog.i(
//                                         USR_DEACTIVATE_CAPABILITY_REMOVE_ENTITY_FINISHED,
//                                         ResultCode.getStringRepresentationFor(code));
//                                 if (code == ResultCode.RC_OK.getCode()) {
//                                     mActiveCapabilities.remove(capability);
//                                 }
//                             }
//                         });
//             } else {
//                 mLog.i(USR_DEACTIVATE_CAPABILITY_CLEAR_EXTRA_DATA, linkName);
//                 mExtNetworkControllerManager.setExtraDataWithoutRequest(
//                         link.getId(), SYSFS_REAL_DEVICE, null);
//                 mActiveCapabilities.remove(capability);
//             }
//         } else {
//             mLog.i(USR_DEACTIVATE_CAPABILITY_ENTITY_NOT_FOUND, capability);
//         }
//     }
// }
