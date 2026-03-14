/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.getProjectionCapabilities;

import android.os.Message;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;
import java.util.Objects;

/**
 * Actions that can be used in state transition table. Also this enum provides mapped
 * ActionConsumers which should be invoke during transitions.
 */
public enum TransitionAction {
    ACT_FAIL {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ActionConsumer() {
                @Override
                public boolean run(@NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.generateFail(msg.arg1);
                }

                @Override
                public boolean revert(
                        @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
                    return false;
                }
            };
        }
    },
    ACT_NOP {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return (deviceMng, msg) -> deviceMng.nop(msg.arg1);
        }
    },
    ACT_NOTIFY {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return (deviceMng, msg) -> deviceMng.notify(msg.arg1, data);
        }
    },
    ACT_GOTO {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int state) {
            return (deviceMng, msg) -> deviceMng.setState(msg.arg1, state);
        }
    },
    ACT_DISACTIVE_CAP {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_ACTIVE_CAP, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    boolean result = false;
                    int deviceId = msg.arg1;
                    TransitionDeviceCapability capability =
                            TransitionDeviceCapability.findByOrdinal(data);

                    if (capability != null) {
                        boolean projectionCap =
                                getProjectionCapabilities()
                                        .contains(capability.getRepresentation());
                        if (!projectionCap) {
                            result =
                                    deviceMng.setCapabilityState(
                                            deviceId,
                                            capability.getRepresentation(),
                                            DeviceCapabilityState.DISACTIVE);
                        } else {
                            result = true;
                        }
                    }
                    return result;
                }
            };
        }
    },
    ACT_ACTIVE_CAP {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_DISACTIVE_CAP, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    boolean result = false;
                    int deviceId = msg.arg1;
                    TransitionDeviceCapability capability =
                            TransitionDeviceCapability.findByOrdinal(data);

                    if (capability != null) {
                        boolean projectionCap =
                                getProjectionCapabilities()
                                        .contains(capability.getRepresentation());
                        if (!projectionCap) {
                            result =
                                    deviceMng.setCapabilityState(
                                            deviceId,
                                            capability.getRepresentation(),
                                            DeviceCapabilityState.ACTIVE);
                        } else {
                            result = true;
                        }
                    }
                    return result;
                }
            };
        }
    },
    ACT_START_CARPLAY {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(ACT_STOP_CARPLAY, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startCarplay(msg.arg1);
                }
            };
        }
    },
    ACT_START_CARPLAY_AUTO {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(ACT_STOP_CARPLAY, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startCarplayAuto(msg.arg1);
                }
            };
        }
    },
    ACT_STOP_CARPLAY {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(
                    ACT_GOTO, TransitionState.DISCONNECTED_ALL.ordinal()) {
                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
                    return actionProvider.stopCarplay(msg.arg1);
                }
            };
        }
    },
    ACT_START_WIFI_CARPLAY {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(ACT_STOP_WIFI_CARPLAY, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startWifiCarplay(msg.arg1);
                }
            };
        }
    },
    ACT_START_WIFI_CARPLAY_AUTO {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(ACT_STOP_WIFI_CARPLAY, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startWifiCarplayAuto(msg.arg1);
                }
            };
        }
    },
    ACT_STOP_WIFI_CARPLAY {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(
                    ACT_GOTO, TransitionState.DISCONNECTED_ALL.ordinal()) {
                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
                    return actionProvider.stopWifiCarplay(msg.arg1);
                }
            };
        }
    },
    ACT_START_CARLIFE {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(ACT_STOP_CARLIFE, data) {
                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startCarlife(msg.arg1);
                }
            };
        }
    },
    ACT_START_CARLIFE_AUTO {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(ACT_STOP_CARLIFE, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startCarlifeAuto(msg.arg1);
                }
            };
        }
    },
    ACT_STOP_CARLIFE {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(
                    ACT_GOTO, TransitionState.DISCONNECTED_ALL.ordinal()) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
                    return actionProvider.stopCarlife(msg.arg1);
                }
            };
        }
    },
    ACT_START_WIFI_CARLIFE {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_STOP_WIFI_CARLIFE, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startWifiCarlife(msg.arg1);
                }
            };
        }
    },
    ACT_START_WIFI_CARLIFE_AUTO {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_STOP_WIFI_CARLIFE, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startWifiCarlifeAuto(msg.arg1);
                }
            };
        }
    },
    ACT_STOP_WIFI_CARLIFE {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(
                    ACT_GOTO, TransitionState.DISCONNECTED_ALL.ordinal()) {
                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
                    return actionProvider.stopWifiCarlife(msg.arg1);
                }
            };
        }
    },
    ACT_START_ANDROID_AUTO {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_STOP_ANDROID_AUTO, data) {
                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startAndroidAuto(msg.arg1);
                }
            };
        }
    },
    ACT_START_ANDROID_AUTO_AUTO {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_STOP_ANDROID_AUTO, data) {
                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startAndroidAutoAuto(msg.arg1);
                }
            };
        }
    },
    ACT_STOP_ANDROID_AUTO {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(
                    ACT_GOTO, TransitionState.DISCONNECTED_ALL.ordinal()) {
                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
                    return actionProvider.stopAndroidAuto(msg.arg1);
                }
            };
        }
    },
    ACT_START_WIFI_ANDROID_AUTO {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_STOP_ANDROID_AUTO, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startWifiAndroidAuto(msg.arg1);
                }
            };
        }
    },
    ACT_START_WIFI_ANDROID_AUTO_AUTO {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_STOP_ANDROID_AUTO, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
                    return deviceMng.startWifiAndroidAutoAuto(msg.arg1);
                }
            };
        }
    },
    ACT_STOP_WIFI_ANDROID_AUTO {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(
                    ACT_GOTO, TransitionState.DISCONNECTED_ALL.ordinal()) {
                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
                    return actionProvider.stopWifiAndroidAuto(msg.arg1);
                }
            };
        }
    },
    ACT_START_IPOD {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_STOP_IPOD, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceManager, @NonNull Message msg) {
                    return deviceManager.startIpod(msg.arg1);
                }
            };
        }
    },
    ACT_STOP_IPOD {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return (deviceMng, msg) -> deviceMng.stopIpod(msg.arg1);
        }
    },
    ACT_STOP_PROJECTION_AP {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return (deviceMng, msg) -> deviceMng.stopProjectionAp();
        }
    },
    ACT_DISABLE_WIFI_CLIENT_MODE {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return (deviceMng, msg) -> deviceMng.disableWifiClientMode();
        }
    },
    ACT_DISCONNECT_HFP {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return (deviceMng, msg) -> deviceMng.disconnectHfp(msg.arg1);
        }
    },
    ACT_DISCONNECT_A2DP {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return (deviceMng, msg) -> deviceMng.disconnectA2dp(msg.arg1);
        }
    },
    ACT_IF {
        @Nullable
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return null;
        }
    },
    ACT_UNLESS {
        @Nullable
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return null;
        }
    },
    ACT_DISABLE_HFP_DETECTION {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_ENABLE_HFP_DETECTION, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceManager, @NonNull Message msg) {
                    return deviceManager.disableHtpDetection(msg.arg1);
                }
            };
        }
    },
    ACT_ENABLE_HFP_DETECTION {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_DISABLE_HFP_DETECTION, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceManager, @NonNull Message msg) {
                    return deviceManager.enableHtpDetection(msg.arg1);
                }
            };
        }
    },
    ACT_DISABLE_A2DP_DETECTION {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_ENABLE_A2DP_DETECTION, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceManager, @NonNull Message msg) {
                    return deviceManager.disableA2dpDetection(msg.arg1);
                }
            };
        }
    },
    ACT_ENABLE_A2DP_DETECTION {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return new ConsumerWithRevertAction(TransitionAction.ACT_DISABLE_A2DP_DETECTION, data) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceManager, @NonNull Message msg) {
                    return deviceManager.enableA2dpDetection(msg.arg1);
                }
            };
        }
    },
    ACT_START_MTP {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return (deviceMng, msg) -> deviceMng.startMtp(msg.arg1);
        }
    },
    ACT_STOP_MTP {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return (deviceMng, msg) -> deviceMng.stopMtp(msg.arg1);
        }
    },
    ACT_REJECT_A2DP {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return (deviceMng, msg) -> deviceMng.rejectA2dp(data);
        }
    },
    ACT_WAIT_USB_CONNECT {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int deviceId) {
            return new ConsumerWithRevertAction(
                    TransitionAction.ACT_GOTO, TransitionState.DISCONNECTED_ALL.ordinal()) {

                @Override
                protected boolean doRun(
                        @NonNull ISmActionProvider deviceManager, @NonNull Message msg) {
                    return deviceManager.waitForUsbAction(msg.arg1);
                }
            };
        }
    },
    ACT_REJECT_A2DP_FROM {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return (deviceMng, msg) -> deviceMng.setProjectionA2dpRejectAddress(msg.arg1);
        }
    },
    ACT_DEFER {
        @Nullable
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return null;
        }
    },
    ACT_CHECK_USB_STATE {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return ((actionProvider, msg) -> actionProvider.checkUsbState(msg.arg1));
        }
    },
    ACT_START_WIFI_ANDROID_AUTO_MDREQ {
        @NonNull
        @Override
        public ActionConsumer getActionConsumer(int data) {
            return ((actionProvider, msg) -> actionProvider.startWifiAndroidAutoMd(msg.arg1));
        }
    };

    @NonNull
    public TransitionAction getOpposite() {
        return ACT_NOP;
    }

    /**
     * Find TransitionAction by string representation.
     *
     * @param name
     * @return found action or <code>{@link #ACT_FAIL}</code> if name is unknown.
     */
    @Nullable
    public static TransitionAction findActionByName(@Nullable String name) {
        TransitionAction result = null;
        if (name != null) {
            try {
                result = valueOf(name);
            } catch (IllegalArgumentException e) {
                // result is already set to null
            }
        }
        return result;
    }

    /** Prepare consumer to be invoked according to actions. */
    @Nullable
    public abstract ActionConsumer getActionConsumer(int data);

    private abstract static class ConsumerWithRevertAction implements ActionConsumer {
        private final TransitionAction mOppositeAction;
        private final int mActionData;

        private ConsumerWithRevertAction(@NonNull TransitionAction oppositeAction, int data) {
            mOppositeAction = oppositeAction;
            mActionData = data;
        }

        protected abstract boolean doRun(
                @NonNull ISmActionProvider actionProvider, @NonNull Message msg);

        @Override
        public final boolean run(@NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
            return doRun(actionProvider, msg);
        }

        @Override
        public boolean revert(@NonNull ISmActionProvider deviceMng, @NonNull Message msg) {
            return Objects.requireNonNull(mOppositeAction.getActionConsumer(mActionData))
                    .run(deviceMng, msg);
        }
    }
}
