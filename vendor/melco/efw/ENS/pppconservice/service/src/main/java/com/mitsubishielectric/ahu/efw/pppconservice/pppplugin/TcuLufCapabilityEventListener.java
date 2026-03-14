/// *
// * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
// * ALL RIGHTS RESERVED
// */
//
// package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;
//
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.Capabilities.CAP_ENS_LUF;
// import static com.mitsubishielectric.ahu.efw.lib.cms.datatype.Capabilities.CAP_ENS_TCU;
// import static
// com.mitsubishielectric.ahu.efw.lib.cms.datatype.CapabilityStateRequest.REQ_CAP_ACTIVATE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.TCU_LUF_CAPABILITY_LISTENER_REQ_ACTIVATE;
// import static
// com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.TCU_LUF_CAPABILITY_LISTENER_REQ_STATE_ON_FINISH;
//
// import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
// import com.mitsubishielectric.ahu.efw.lib.cms.EventListenerAdapter;
// import com.mitsubishielectric.ahu.efw.lib.cms.ICallback;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.Capabilities;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.CapabilityStateRequest;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceChangedEvent;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.DeviceInformation;
// import com.mitsubishielectric.ahu.efw.lib.cms.datatype.Response;
// import com.mitsubishielectric.ahu.efw.pppconservice.PppLogWrapper;
// import java.util.Arrays;
// import java.util.List;
//
// final class TcuLufCapabilityEventListener extends EventListenerAdapter {
//
//    private static final List<String> SUPPORTED_CAPABILITIES =
//            Arrays.asList(CAP_ENS_TCU, CAP_ENS_LUF);
//    private final ConnectionManagementServiceManager mCms =
//            ConnectionManagementServiceManager.getInstance();
//    private final PppLogWrapper mLog = new PppLogWrapper();
//    private final Capabilities mActiveCapabilities;
//
//    TcuLufCapabilityEventListener(Capabilities capabilities) {
//        mActiveCapabilities = capabilities;
//    }
//
//    @Override
//    public void onDeviceChanged(DeviceChangedEvent deviceChangedEvent) {
//        if (deviceChangedEvent.getReason() == DeviceChangedEvent.REASON_CHANGED_CAPABILITY) {
//            DeviceInformation devInfo = deviceChangedEvent.getDeviceInformation();
//            if (devInfo != null) {
//                for (String capability : SUPPORTED_CAPABILITIES) {
//                    requestActivateCapability(devInfo, capability);
//                }
//            }
//        }
//    }
//
//    private void requestActivateCapability(DeviceInformation devInfo, String capability) {
//        Capabilities caps = devInfo.getCapabilities();
//        if (!mActiveCapabilities.contains(capability) && caps.contains(capability)) {
//            CapabilityStateRequest stateRequest =
//                    new CapabilityStateRequest(devInfo.getId(), capability, REQ_CAP_ACTIVATE);
//            stateRequest.setDeviceInformation(devInfo);
//            mLog.i(TCU_LUF_CAPABILITY_LISTENER_REQ_ACTIVATE, capability);
//            mCms.requestCapabilityState(
//                    stateRequest,
//                    new ICallback.Stub() {
//                        @Override
//                        public void onFinish(Response response) {
//                            mLog.i(
//                                    TCU_LUF_CAPABILITY_LISTENER_REQ_STATE_ON_FINISH,
//                                    "capability: "
//                                            + capability
//                                            + ", response: "
//                                            + response.getResult().toString());
//                        }
//                    });
//        }
//    }
// }
