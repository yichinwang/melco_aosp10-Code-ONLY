/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_IP_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_PASSWORD;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_SERVER;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_USERNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_ARGS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_CHAP_SECRETS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_CHAT_SCRIPT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_CUSTOM_AT_COMMAND;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_OPTIONS_FILE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_PID;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_TTY_DEVICE_PATH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_CAR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_CTL_CAR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_CTL_DSR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_CTL_DTR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_CTL_RTS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_DSR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_DTR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.MODEM_RTS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.SYNC_MODEM_FLAGS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.USE_CHAP_AUTH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.USE_CUSTOM_AT_COMMAND;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.Ppp.DEFAULT_PATH_TO_RESOLV_CONF_FILE_FORMAT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.LINK;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_DEFAULT_CHAT_SCRIPT_PATH;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_DEFAULT_PPP_OPTIONS_PATH;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PPP_ESTABLISHMENT_TIMEOUT_MS;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PPP_MODEM_FLAG_OP_TIMEOUT_MS;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ENTITY_CONTROLLER_CHANGE_MODEM_FLAG;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ENTITY_CONTROLLER_EXTRA_DATA_KEY_NULL;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ENTITY_CONTROLLER_EXTRA_DATA_RESULT;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ENTITY_CONTROLLER_GET_MODEM_FLAG;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ENTITY_CONTROLLER_MODEM_FLAG_OPERATION_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ENTITY_CONTROLLER_MODEM_FLAG_OPERATION_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ENTITY_CONTROLLER_ON_CREATE;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ENTITY_CONTROLLER_REQUEST_REMOVE;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ENTITY_CONTROLLER_REQUEST_SET_AVAILABLE;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ENTITY_CONTROLLER_REQUEST_SET_EXTRA_DATA;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ENTITY_CONTROLLER_REQUEST_SET_FLAG;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppUtils.toStringOrNull;

import android.os.ParcelUuid;
import android.support.annotation.NonNull;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.FileUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.pppconservice.PppLogWrapper;
import com.mitsubishielectric.ahu.efw.pppconservice.Properties;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class PppEntityController extends IEntityController.Stub {

    public static final int PPPD_START_TIMEOUT_MS =
            Properties.getIntProp(PROP_PPP_ESTABLISHMENT_TIMEOUT_MS);
    private static final int MODEM_CTRL_FLAG_TIMEOUT_MS =
            Properties.getIntProp(PROP_PPP_MODEM_FLAG_OP_TIMEOUT_MS);

    private final ExtNetworkControllerManager mController =
            ExtNetworkControllerManager.getInstance();
    private final ExtNetworkManager mService = ExtNetworkManager.getInstance();
    private final PppLogWrapper mLog = new PppLogWrapper();
    private final PppActionWrapper mPppActionWrapper;
    private final PppConfigurationHelper mPppConfigurationHelper;

    private boolean mUseCustomAtCommand = false;

    public PppEntityController(
            PppActionWrapper wrapper, PppConfigurationHelper pppConfigurationHelper) {
        mLog.i(PPP_ENTITY_CONTROLLER_ON_CREATE);
        mPppActionWrapper = wrapper;
        mPppConfigurationHelper = pppConfigurationHelper;
    }

    @Override
    public boolean requestSetAvailable(ParcelUuid parcelUuid, boolean available) {
        mLog.i(
                PPP_ENTITY_CONTROLLER_REQUEST_SET_AVAILABLE,
                parcelUuid.toString() + ", " + available);
        boolean result = false;
        Entity entity = mService.getEntity(parcelUuid);
        if (entity != null) {
            if (entity.getType() == LINK) {
                result = setLinkAvailability(entity, available);
            } else {
                List<Entity> lowers = mService.getLowerEntities(parcelUuid);
                if (lowers.iterator().hasNext()) {
                    Entity lower = lowers.iterator().next();
                    mController.setExtraDataWithoutRequest(
                            entity.getId(), IFNAME, lower.getExtraData(IFNAME));
                }
                result = true;
            }
        }
        return result;
    }

    @Override
    public boolean requestSetExtraData(@NonNull ParcelUuid parcelUuid, String key, String value) {
        mLog.i(
                PPP_ENTITY_CONTROLLER_REQUEST_SET_EXTRA_DATA,
                "uuid: " + parcelUuid + ", key: " + key + ", value: " + toStringOrNull(value));

        boolean result = false;

        if (!TextUtils.isEmpty(key)) {
            result = true;
        } else {
            mLog.i(PPP_ENTITY_CONTROLLER_EXTRA_DATA_KEY_NULL);
        }

        mLog.i(PPP_ENTITY_CONTROLLER_EXTRA_DATA_RESULT, Boolean.toString(result));
        return result;
    }

    @Override
    public boolean requestSetFlag(ParcelUuid parcelUuid, String flag, boolean addNotRemove) {
        mLog.i(
                PPP_ENTITY_CONTROLLER_REQUEST_SET_FLAG,
                "uuid: "
                        + parcelUuid.toString()
                        + ", flag: "
                        + flag
                        + ", addNotRemove: "
                        + addNotRemove);
        boolean result = false;
        Entity entity = mService.getEntity(parcelUuid);
        if (entity != null && !TextUtils.isEmpty(flag)) {
            switch (flag) {
                case USE_CUSTOM_AT_COMMAND:
                    if (entity.getType() == LINK) {
                        mUseCustomAtCommand = addNotRemove;
                        result = true;
                    }
                    break;
                case MODEM_CTL_DTR:
                case MODEM_CTL_CAR:
                case MODEM_CTL_DSR:
                case MODEM_CTL_RTS:
                    result = performModemControlFlagOperation(false, entity, flag, addNotRemove);
                    break;
                case SYNC_MODEM_FLAGS:
                case MODEM_DTR:
                case MODEM_CAR:
                case MODEM_DSR:
                case MODEM_RTS:
                    result = performModemControlFlagOperation(true, entity, flag, addNotRemove);
                    break;
                case USE_CHAP_AUTH:
                    result = (entity.getType() == LINK);
                    break;
                default:
                    break;
            }
        }
        return result;
    }

    @Override
    public boolean requestRemove(ParcelUuid parcelUuid) {
        mLog.i(PPP_ENTITY_CONTROLLER_REQUEST_REMOVE, parcelUuid.toString());
        return false;
    }

    private boolean setLinkAvailability(Entity entity, boolean isAvailable) {
        boolean result = false;
        boolean wait = true;

        // Fail-safe: Kills PPPD if it is still pending on the next connection trial.
        clearPppdIfNeeded(entity, isAvailable);

        String ifname = entity.getExtraData(IFNAME);
        if (!isAvailable && !mService.getNetworkInterfaces().containsKey(ifname)) {
            wait = false;
        }

        Semaphore semaphore = new Semaphore(1);
        semaphore.acquireUninterruptibly();

        PppLinkListener linkListener = new PppLinkListener(entity, isAvailable, semaphore);
        mService.registerLinkEventListener(linkListener, null);

        PppConnectionCommand pppCommand = getPppConfFromEntity(entity);
        if (pppCommand != null) {
            result = mPppActionWrapper.doAction(entity.getId(), isAvailable, pppCommand);
            mLog.i(
                    PPP_ENTITY_CONTROLLER_REQUEST_SET_AVAILABLE,
                    "received result from ActionWrapper=" + result);
        } else {
            mLog.i(PPP_ENTITY_CONTROLLER_REQUEST_SET_AVAILABLE, "Command is empty!");
        }

        try {
            if (wait && !semaphore.tryAcquire(PPPD_START_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                mLog.i(PPP_ENTITY_CONTROLLER_REQUEST_SET_AVAILABLE, "Request timeout");
                result = false;
            }
        } catch (InterruptedException e) {
            mLog.i(
                    PPP_ENTITY_CONTROLLER_REQUEST_SET_AVAILABLE,
                    "Exception during action performing" + e.getMessage());
            result = false;
            Thread.currentThread().interrupt();
        } finally {
            semaphore.release();
        }

        if (isAvailable && result) {
            setDnsServers(entity);
        }

        mService.unregisterLinkEventListener(linkListener);
        return result;
    }

    private void clearPppdIfNeeded(Entity entity, boolean isAvailable) {
        String pidStr = entity.getExtraData(PPPD_PID);
        if (isAvailable && !TextUtils.isEmpty(pidStr)) {
            int pid = 0;
            try {
                pid = Integer.decode(pidStr);
            } catch (NumberFormatException nfe) {
                // Should never get here, ignore
            }
            if (pid != 0) {
                mController.removePpp(pid, new PluginCallback());
                mController.setExtraDataWithoutRequest(entity.getId(), PPPD_PID, null);
            }
        }
    }

    private boolean performModemControlFlagOperation(
            boolean isSync, Entity entity, String flag, boolean flagValue) {
        AtomicBoolean result = new AtomicBoolean(false);
        Semaphore semaphore = new Semaphore(1);
        String ttyDevicePath = entity.getExtraData(PPPD_TTY_DEVICE_PATH);
        if (!TextUtils.isEmpty(ttyDevicePath)) {
            semaphore.acquireUninterruptibly();
            if (isSync) {
                mController.getModemControlFlags(
                        ttyDevicePath,
                        new IResultCallback.Stub() {
                            @Override
                            public void onFinish(int code, String message) {
                                mLog.i(
                                        PPP_ENTITY_CONTROLLER_GET_MODEM_FLAG,
                                        ResultCode.getStringRepresentationFor(code));
                                boolean execSuccess = code == ResultCode.RC_OK.getCode();
                                if (execSuccess) {
                                    Thread worker =
                                            new Thread(
                                                    new FlagsNotifier(
                                                            entity.getId(), flag, message));
                                    worker.start();
                                }
                                result.set(execSuccess);
                                semaphore.release();
                            }
                        });
            } else {
                mController.changeModemControlFlag(
                        ttyDevicePath,
                        flag,
                        flagValue,
                        new IResultCallback.Stub() {
                            @Override
                            public void onFinish(int code, String message) {
                                mLog.i(
                                        PPP_ENTITY_CONTROLLER_CHANGE_MODEM_FLAG,
                                        ResultCode.getStringRepresentationFor(code));
                                result.set(code == ResultCode.RC_OK.getCode());
                                semaphore.release();
                            }
                        });
            }
            try {
                if (!semaphore.tryAcquire(MODEM_CTRL_FLAG_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                    mLog.i(PPP_ENTITY_CONTROLLER_MODEM_FLAG_OPERATION_TIMEOUT);
                }
            } catch (InterruptedException e) {
                mLog.e(PPP_ENTITY_CONTROLLER_MODEM_FLAG_OPERATION_EXCEPTION, e);
                Thread.currentThread().interrupt();
            } finally {
                semaphore.release();
            }
        }
        return result.get();
    }

    private PppConnectionCommand getPppConfFromEntity(@NonNull Entity entity) {
        PppConnectionCommand command = null;
        String ttyDeviceName = entity.getExtraData(PPPD_TTY_DEVICE_PATH);
        String pathToChatScript =
                mPppConfigurationHelper.getFilesystemConfigPath(
                        entity.getExtraData(PPPD_CHAT_SCRIPT));
        String pathToChapSecrets =
                mPppConfigurationHelper.getFilesystemConfigPath(
                        entity.getExtraData(PPPD_CHAP_SECRETS));
        String customAtCommand = null;
        if (mUseCustomAtCommand) {
            customAtCommand = entity.getExtraData(PPPD_CUSTOM_AT_COMMAND);
        }
        String defaultChat = null;
        if (TextUtils.isEmpty(pathToChatScript) && TextUtils.isEmpty(customAtCommand)) {
            defaultChat =
                    mPppConfigurationHelper.getDefaultConfigFromFile(
                            Properties.getStringProp(PROP_DEFAULT_CHAT_SCRIPT_PATH));
        }

        if (!(TextUtils.isEmpty(ttyDeviceName)
                || (TextUtils.isEmpty(pathToChatScript)
                        && TextUtils.isEmpty(defaultChat)
                        && TextUtils.isEmpty(customAtCommand)))) {
            String pathToOptionsFile =
                    mPppConfigurationHelper.getFilesystemConfigPath(
                            entity.getExtraData(PPPD_OPTIONS_FILE));
            String options = entity.getExtraData(PPPD_ARGS);
            if (TextUtils.isEmpty(pathToOptionsFile)) {
                String defaultOptions =
                        mPppConfigurationHelper.getDefaultConfigFromFile(
                                Properties.getStringProp(PROP_DEFAULT_PPP_OPTIONS_PATH));
                options =
                        Stream.of(options, defaultOptions)
                                .filter(Objects::nonNull)
                                .collect(Collectors.joining(" "));
            }

            if (!(TextUtils.isEmpty(pathToOptionsFile) && TextUtils.isEmpty(options))) {
                command =
                        new PppConnectionCommand(
                                ttyDeviceName,
                                pathToChatScript,
                                defaultChat,
                                pathToOptionsFile,
                                options,
                                customAtCommand,
                                pathToChapSecrets);
                String pppId = entity.getExtraData(PPPD_PID);
                if (pppId != null) {
                    command.setPppId(Integer.parseInt(pppId));
                }
                if (entity.hasFlag(USE_CHAP_AUTH) || TextUtils.isEmpty(pathToChapSecrets)) {
                    command.setChapUsername(entity.getExtraData(CHAP_USERNAME));
                    command.setChapPassword(entity.getExtraData(CHAP_PASSWORD));
                    command.setChapServer(entity.getExtraData(CHAP_SERVER));
                    command.setChapIpAddress(entity.getExtraData(CHAP_IP_ADDRESS));
                }
            }
        }
        return command;
    }

    private void setDnsServers(Entity entity) {
        String peerDnsServers = getPeerDnsServers(entity.getExtraData(Constants.ExtraData.IFNAME));
        String oldDnsServers = entity.getExtraData(Constants.ExtraData.DNS_SERVERS);
        if (!TextUtils.isEmpty(peerDnsServers) && !peerDnsServers.equals(oldDnsServers)) {
            int resultCode =
                    mController.setExtraDataWithoutRequest(
                            entity.getId(), Constants.ExtraData.DNS_SERVERS, peerDnsServers);
            mLog.d(
                    "set DNS extradata result: "
                            + ResultCode.getStringRepresentationFor(resultCode));
        }
    }

    private String getPeerDnsServers(String ifName) {
        String dnsServers = "";
        String fileName = String.format(DEFAULT_PATH_TO_RESOLV_CONF_FILE_FORMAT, ifName);

        List<String> fileContent = FileUtils.readFile(fileName);

        if (!fileContent.isEmpty()) {
            dnsServers = fileContent.get(0);
        }

        return dnsServers;
    }
}
