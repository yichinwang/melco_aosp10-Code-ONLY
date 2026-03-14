/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.appservice.ota.common.Error ;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.AbstractVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;


import java.io.IOException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class VCPUUpdater implements IUpdater {
    private final String TAG = getClass().getSimpleName();

    private IUpdateListener mUpdateListener;
    private Context mContext;
    private final int OPERATION_TIMEOUT_SECS = 60;
    // Max block size to send with 'WRITE_SW_DATA' command
    private int mMaxBlockSize = 240; // 240 bytes
    private IBinder mEsmBinder;
    private IBinder mCpuBinder;
    private EsmServiceConnection mEsmConnection;
    private List<EVcpuUpdatePhase> mUpdatePhasesToInstall;
    private boolean mVcpuUpdateResult;
    private boolean mUseLDT;

    private final long ISM_NOTIFICATION_TIMEOUT_MSEC = 30000L; // 30 sec in milliseconds
    private final long ISM_NOTIFICATION_RECIEVED_DELAY_MSEC = 5000L; // 5 sec in milliseconds
    private Handler mHandler;

    private int mVcpuActivationType = 0;

    // values for displaying percentage of completion
    private static final int PERCENTS_FOR_VCPU_UPDATE = 99;
    private static int mCurrentPercentageValue = 100 - PERCENTS_FOR_VCPU_UPDATE;
    private static int mWriteOperationsPerOnePercent = 200;

    /**
     * DlVC_UC1.bin has been flashed successfully
     */
    public static final int UPDATE_COMPLETE_PHASE_1     = 0x01;
    /**
     * DlVC_UC1.bin has been flashed successfully
     */
    public static final int UPDATE_COMPLETE_PHASE_2     = 0x02;
    /**
     * DlVC_UC1.bin has been flashed successfully
     */
    public static final int UPDATE_COMPLETE_PHASE_3     = 0x03;
    /**
     * VCPU update is done successfully
     */
    public static final int UPDATE_COMPLETE_PHASE_FINAL = Integer.MAX_VALUE;

    // User shoud be able to detach USB drive
    // and end SWDL command will be sent on USB detach event
    public final static int VCPU_UPDATE_REBOOT_TIMEOUT_MSEC      = 10_000;
    // Forced reboot timeout for VCPU update failures
    public final static int VCPU_UPDATE_FAIL_REBOOT_TIMEOUT_MSEC = 30_000;

    // Communication with VCPU via UART
    private final byte UART_COMM = 0;
    // Communication with VCPU via SPI
    private final byte SPI_COMM  = 1;

    // VCPU operation result payload
    private final byte PAYLOAD_OK = 0x01;
    private final byte PAYLOAD_NG = 0x02;

    // Retry settings for V-CPU update
    private static final int START_SWDL_RETRY_COUNT = 5;
    private static final long START_SWDL_RETRY_DELAY_MSEC = 5000L;

    private static final int PREPARE_TO_MOVE_RETRY_COUNT = 5;
    private static final long PREPARE_TO_MOVE_RETRY_DELAY_MSEC = 5000L;

    private static final int START_SW_DATA_DOWNLOAD_RETRY_COUNT = 2;
    private static final long START_SW_DATA_DOWNLOAD_RETRY_DELAY_MSEC = 30000L;

    private static final int WRITE_SW_DATA_RETRY_COUNT = 5;
    private static final long WRITE_SW_DATA_RETRY_DELAY_MSEC = 5000L;

    private static final int SWDL_SECURITY_CHECK_RETRY_COUNT = 5;
    private static final long SWDL_SECURITY_CHECK_RETRY_DELAY_MSEC = 5000L;
    // End of retry settings

    private AbstractVersion mNewFwVersion = null;
    public boolean isSXMUpdatePresent;

    private final Runnable mStartUpdateTask = new Runnable() {

        @Override
        public void run() {
            if (mCpuBinder == null) {
                connectToEsm();
            }
        }
    };

    private ISMAdapter mIsmAdapter = new ISMAdapter() {

        @Override
        public void onIsmConnectAction(IInfotainmentStateManagerService ismService) {
            try {
                ismService.subscribeSMState(mIsmListener);

                // According to R1L_FOTA_SWDL_Feature_Implementation_System_Design
                // update should be started in 30 seconds after sending
                // the "V-CPU_Update_Notification" in case of no notification
                // from InfotainmentStateManager.
                mHandler.postDelayed(mStartUpdateTask, ISM_NOTIFICATION_TIMEOUT_MSEC);

                ismService.vcpuUpdateStateChanged(EVcpuUpdateState.ON);
            } catch (RemoteException ec) {
                CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
            }
        }
    };

    // TODO: #migration_fixme enable jni
    // Load writeBufferViaLDTNative method implementation
    // static {
    //     System.loadLibrary("vcpuupdater_jni");
    // }

    // TODO: #migration_fixme enable jni
    // private native boolean writeBufferViaLDTNative(byte buffer[]);

    public VCPUUpdater(IUpdateListener updateListener, Context context) {
        this(updateListener, context, EVcpuUpdatePhase.getAllPhasesList());
    }

    public VCPUUpdater(IUpdateListener updateListener, Context context, PackageVersionInfo packageVersionInfo) {
        this(updateListener, context, EVcpuUpdatePhase.getAllPhasesList());
        if (packageVersionInfo != null) {
            isSXMUpdatePresent = packageVersionInfo.isSXMUpdatePresent;
        } else {
            isSXMUpdatePresent = false;
        }
    }

    public VCPUUpdater(IUpdateListener updateListener, Context context, List<EVcpuUpdatePhase> updatePhases) {
        mUpdateListener = updateListener;
        mContext = context;
        mUpdatePhasesToInstall = updatePhases;
        mHandler = new Handler(mContext.getMainLooper());
    }

    @Override
    public void startUpdate(AbstractVersion version) {
        if (version != null) {
            CommonLog.i(LibOtaCommonLog.LogID.VU_VCPU_UPDATE_STARTED, version.getDisplayableString());
            mNewFwVersion = version;
        } else {
            CommonLog.i(LibOtaCommonLog.LogID.VU_VCPU_UPDATE_STARTED, "Null");
        }

        mIsmAdapter.connectToISM(mContext);
    }

    @Override
    public void startUpdate(AbstractVersion version, boolean useLDT) {
        mUseLDT = useLDT;
        startUpdate(version);
    }

    @Override
    public void startUnattendedUpdate(AbstractVersion version) {
        if (version != null) {
            CommonLog.i(LibOtaCommonLog.LogID.VU_UNATTENDED_VCPU_UPDATE_STARTED, version.getDisplayableString());
            mNewFwVersion = version;
        } else {
            CommonLog.i(LibOtaCommonLog.LogID.VU_UNATTENDED_VCPU_UPDATE_STARTED, "Null");
        }

        // There is no need to connect to CpuCom service because we already connected to it
        // during VCPU mode request
        new Thread(new Runnable() {
                public void run() {
                    applyUpdate();
                }
            }).start();
    }

    private final ISStateChangeListener mIsmListener = new ISStateChangeListener.Stub() {

        @Override
        public void onISStateChange(EISState state) {

            if (state == EISState.VcpuUpdate) {

                // Cancel scheduled task in case of timeout.
                mHandler.removeCallbacks(mStartUpdateTask);

                // According to R1L_FOTA_SWDL_Feature_Implementation_System_Design
                // update should be started in 5 seconds after receiving
                // the InfotainmentState[V-CPU Updating] Notification.
                mHandler.postDelayed(mStartUpdateTask, ISM_NOTIFICATION_RECIEVED_DELAY_MSEC);
            }
        }
    };

    private class EsmServiceConnection implements ServiceConnection {

        public EsmServiceConnection() {
        }

        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {

            if (iBinder == null) {
                CommonLog.w(LibOtaCommonLog.LogID.VU_ESM_BINDER_IS_NULL);
                return;
            }

            CommonLog.i(LibOtaCommonLog.LogID.VU_ESM_CONNECTED);

            mEsmBinder = iBinder;
            ExtSrvManager.setBinder(mEsmBinder);
            connectToCpu();

            new Thread(new Runnable() {
                public void run() {
                    applyUpdate();
                }
            }).start();
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
        }
    }

    private void connectToEsm() {
        CommonLog.i(LibOtaCommonLog.LogID.VU_CALL_CONNECT_TO_ESM);

        Intent intent = new Intent();
        intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        mEsmConnection = new EsmServiceConnection();
        mContext.bindService(intent, mEsmConnection, Context.BIND_AUTO_CREATE);
    }

    private void connectToCpu() {
        CommonLog.i(LibOtaCommonLog.LogID.VU_CALL_CONNECT_TO_CPUCOMM);

        mCpuBinder = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE);
        CpuComManager.setBinder(mCpuBinder);

        CommonLog.i(LibOtaCommonLog.LogID.VU_CPUCOM_CONNECTED);
    }

    private void applyUpdate() {
        Command_0x82_0x8D swdlResult = null;
        setDividerForUpdateProgressIndication(getListOfFilePaths());

        CommonLog.i(LibOtaCommonLog.LogID.VU_START_VCPU_UPDATE);

        try {

            mUpdateListener.onUpdateProgress(EEcuType.VCPU, mCurrentPercentageValue);

            startSwdl();

            prepareToMove(mUpdatePhasesToInstall.size());

            writeFiles(mUpdatePhasesToInstall);

            swdlResult = securityCheck();

            mVcpuUpdateResult = true;
        } catch (UpdateFailedException e) {
            CommonLog.w(LibOtaCommonLog.LogID.VU_START_VCPU_UPDATE, e.toString());
            int err = Error.ERROR_INSTALL_VCPU_BASE + e.getErrorCode();
            mUpdateListener.onUpdateError(EEcuType.VCPU, e.getMessage(), err);
            return;
        }

        if (mVcpuUpdateResult && swdlResult.isSuitable) {
            // If mVcpuUpdateResult == true then all commands were passed successfully.
            // Neither exception nor error code reply were returned.
            //
            // Check for the detailed error code if from the [0x82 0x8D] notification
            // 0x01 means OK
            // 0x02 means NG reply
            // Other values are reserved
            if (swdlResult.mSWDLResult == PAYLOAD_OK) {
                mUpdateListener.onUpdateCompletion(EEcuType.VCPU, UPDATE_COMPLETE_PHASE_FINAL);
            } else {
                mVcpuUpdateResult = false;
                mUpdateListener.onUpdateError(EEcuType.VCPU, swdlResult.getFullErrorMsg(), Error.ERROR_INSTALL_VCPU_BASE + swdlResult.mSWDLResultCode);
            }
        } else {
            // Probably will never reach here
            mVcpuUpdateResult = false;
            mUpdateListener.onUpdateError(EEcuType.VCPU, "Unknown VCPU error", Error.ERROR_INSTALL_VCPU_BASE);
        }
    }

    private void setDividerForUpdateProgressIndication(List<String> filesToWrite) {
        int dataFilesTotalSize = getUpdateFilesTotalSize(filesToWrite);
        int operationsCount = dataFilesTotalSize / mMaxBlockSize / PERCENTS_FOR_VCPU_UPDATE;
        if (operationsCount > 0) {
            mWriteOperationsPerOnePercent = operationsCount;
        }
    }

    private int getUpdateFilesTotalSize(List<String> filesToWrite) {
        int size = 0;
        try {
            for (String fileName : filesToWrite) {
                File currentFile = new File(fileName);
                size += currentFile.length();
            }
        } catch (SecurityException e) {
            CommonLog.e(LibOtaCommonLog.LogID.VU_VPU_UPDATE_ERROR_IS, e.toString());
            mUpdateListener.onUpdateError(EEcuType.VCPU, e.getMessage(), Error.ERROR_GENERAL_FILE_IO);
        }
        return size;
    }

    public List<String> getListOfFilePaths() {
        return mUpdatePhasesToInstall.stream()
                .map(EVcpuUpdatePhase::getFilePath)
                .collect(Collectors.toList());
    }

    private CpuCommand createCpuCommand(int command, int subCommand) {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = command;
        cpuCommand.subCmd = subCommand;

        return cpuCommand;
    }

    // Try to run CpuNotificationTask up to retryCount times with retryDelay interval.
    // Return response command buffer or null if reply command
    // doesnt contain data buffer
    private CpuCommand doWithRetry(CpuNotificationTask taskOrigin, String taskName, int retryCount, long retryDelay)
            throws UpdateFailedException {
        CpuNotificationTask tempTask = taskOrigin;

        do {
            try {
                if (tempTask.get(OPERATION_TIMEOUT_SECS, TimeUnit.SECONDS)) {
                    return tempTask.getResponseCommand();
                }

                tempTask = new CpuNotificationTask(taskOrigin);
                CommonLog.w(LibOtaCommonLog.LogID.VU_DO_TASK_ERROR_IS, taskName);
            } catch (InterruptedException e) {
                CommonLog.w(LibOtaCommonLog.LogID.VU_DO_TASK_INTERRUPT_IS, taskName);
                Thread.currentThread().interrupt();
            } catch (TimeoutException e) {
                CommonLog.w(LibOtaCommonLog.LogID.VU_DO_TASK_TIMEOUT_IS, taskName);
            }

            if (retryCount > 0) {
                try {
                    Thread.sleep(retryDelay);
                } catch (InterruptedException e) {
                    CommonLog.w(LibOtaCommonLog.LogID.VU_DO_TASK_INTERRUPT_IS, taskName);
                    Thread.currentThread().interrupt();
                }
            }
        } while (retryCount-- > 0);

        throw new UpdateFailedException("Update fail on phase " + taskName);
    }

    private void startSwdl() throws UpdateFailedException {
        CommonLog.d(LibOtaCommonLog.LogID.VU_START_SWDL);

        CpuCommand responseCpuCommand = createCpuCommand(
                VCpuRecvCodes.START_SWDL_CMD,
                VCpuRecvCodes.START_SWDL_SUB_CMD);

        CpuCommand sendCpuCommand = createCpuCommand(
                VCpuSendCodes.START_SWDL_CMD,
                VCpuSendCodes.START_SWDL_SUB_CMD);

        CpuNotificationTask task = new CpuNotificationTask(
                sendCpuCommand,
                responseCpuCommand);

        doWithRetry(task, "START SWDL", START_SWDL_RETRY_COUNT, START_SWDL_RETRY_DELAY_MSEC);
    }

    private void endSwdl() {
        if (!mVcpuUpdateResult) {
            // Sending SWDL error notification
            CommonLog.d(LibOtaCommonLog.LogID.VU_SWDL_ERROR_NOTIFICATION);
            CpuCommand errorSwdlCommand = createCpuCommand(VCpuSendCodes.SWDL_ERROR_CMD, VCpuSendCodes.SWDL_ERROR_SUB_CMD);
            CpuComManager.getInstance().sendCmd(errorSwdlCommand);
        }

        CpuCommand endSwdlCommand = createCpuCommand(VCpuSendCodes.END_SWDL_CMD, VCpuSendCodes.END_SWDL_SUB_CMD);

        if (mVcpuUpdateResult) {
            CommonLog.d(LibOtaCommonLog.LogID.VU_END_SWDL_SUCCESS);
            endSwdlCommand.data = new byte[] {PAYLOAD_OK};
        } else {
            CommonLog.d(LibOtaCommonLog.LogID.VU_END_SWDL_FAILURE);
            endSwdlCommand.data = new byte[] {PAYLOAD_NG};
        }

        CpuComManager.getInstance().sendCmd(endSwdlCommand);

        mIsmAdapter.vcpuUpdateStateChanged(EVcpuUpdateState.OFF);
    }

    private void prepareToMove(int filesToWrite) throws UpdateFailedException {
        CommonLog.d(LibOtaCommonLog.LogID.VU_PREPARE_TO_MOVE);

        CpuCommand responseCpuCommand = createCpuCommand(
                VCpuRecvCodes.PREPARE_TO_MOVE_CMD,
                VCpuRecvCodes.PREPARE_TO_MOVE_SUB_CMD);

        CpuCommand sendCpuCommand = createCpuCommand(
                VCpuSendCodes.PREPARE_TO_MOVE_CMD,
                VCpuSendCodes.PREPARE_TO_MOVE_SUB_CMD);

        // Format of the 0x82 0x02 command is
        // 1 byte of number of files to write
        sendCpuCommand.data = new byte[1];
        sendCpuCommand.data[0] = (byte)filesToWrite;

        CpuNotificationTask task = new CpuNotificationTask(sendCpuCommand, responseCpuCommand);

        CpuCommand respCommand = doWithRetry(task, "PREPARE TO MOVE", PREPARE_TO_MOVE_RETRY_COUNT, PREPARE_TO_MOVE_RETRY_DELAY_MSEC);
        byte[] buff = respCommand.data;

        // TODO Enable usage max block size from command respose
        // Usually PREPARE_TO_MOVE command report max block size as 3072 bytes.
        // But the WRITE command doesnt support such big block size and fails
        // Should be enabled after resolving that issue
        // if (buff != null) {
        //     mMaxBlockSize = (int)ByteBuffer.wrap(buff).getShort();
        //     CommonLog.d(LibOtaCommonLog.LogID.VU_PREPARE_TO_MOVE_COMMAND_IS, mMaxBlockSize, (int)buff[0], (int)buff[1]);
        // } else {
        //     CommonLog.w(LibOtaCommonLog.LogID.VU_MAX_BLOCK_SIZE_ERROR);
        // }
    }

    private void eraseFlash(String fileName) throws UpdateFailedException {
        CommonLog.d(LibOtaCommonLog.LogID.VU_ERASE_FLASH);

        CpuCommand responseCpuCommand = createCpuCommand(
                VCpuRecvCodes.START_SW_DATA_DOWNLOAD_CMD,
                VCpuRecvCodes.START_SW_DATA_DOWNLOAD_SUB_CMD);

        CpuCommand sendCpuCommand = createCpuCommand(
                VCpuSendCodes.START_SW_DATA_DOWNLOAD_CMD,
                VCpuSendCodes.START_SW_DATA_DOWNLOAD_SUB_CMD);

        CpuCommand swdlResultCpuCommand = createCpuCommand(
                VCpuRecvCodes.RESULT_OF_SWDL_CMD,
                VCpuRecvCodes.RESULT_OF_SWDL_SUB_CMD);

        File file = new File(fileName);

        long fileSize = file.length();

        long numberOfBlocks = fileSize / mMaxBlockSize;
        // Add additional block if need
        numberOfBlocks += fileSize % mMaxBlockSize > 0 ? 1 : 0;

        // Format of the 0x82 0x03 command is
        //
        // 4 bytes of the file size
        // 2 bytes of the total number of blocks
        // Max 13 bytes of the file name, including zero terminator as in C string
        // 1 byte of Communication method
        //   0: UART
        //   1: SPI
        // 10 bytes of VCPU version string

        int maxFileNameLength = file.getName().length() > 12 ? 12 : file.getName().length();
        ByteBuffer bb = ByteBuffer.allocate(4 + 2 + maxFileNameLength + 1 + 1 + 10);
        bb.putInt((int)fileSize);
        bb.putShort((short)numberOfBlocks);
        bb.put(file.getName().getBytes(), 0, maxFileNameLength);
        // zero terminator after file name
        bb.put((byte)0);
        // Communication method
        bb.put(mUseLDT ? SPI_COMM : UART_COMM);

        if (mNewFwVersion != null) {
            bb.put(mNewFwVersion.getBytes());
        }

        sendCpuCommand.data = bb.array();

        CommonLog.d(LibOtaCommonLog.LogID.VU_ERASE_FLASH_COMMAND_PAYLOAD_IS, Arrays.toString(bb.array()));

        CpuNotificationTask task = new CpuNotificationTask(
                sendCpuCommand,
                Arrays.asList(responseCpuCommand, swdlResultCpuCommand));

        CpuCommand respCommand = doWithRetry(task, "ERASE FLASH", START_SW_DATA_DOWNLOAD_RETRY_COUNT, START_SW_DATA_DOWNLOAD_RETRY_DELAY_MSEC);
        Command_0x82_0x8D C0x820x8D = new Command_0x82_0x8D(respCommand);
        // [0x82 0x8D] reply means that erase command was failed
        // Check for the [0x82 0x8D] reply
        if (C0x820x8D.isSuitable) {
            throw new UpdateFailedException("Update fail. Erase command failed for the " + fileName + C0x820x8D.getFullErrorMsg(), C0x820x8D.mSWDLResultCode);
        }
    }

    private void writeFiles(List<EVcpuUpdatePhase> updatePhases) throws UpdateFailedException {
        for (EVcpuUpdatePhase phase : updatePhases) {
            final String path = phase.getFilePath();
            CommonLog.d(LibOtaCommonLog.LogID.VU_WRITE_FILE, path);
            write(path);
            mUpdateListener.onUpdateCompletion(EEcuType.VCPU, phase.getValue());
            if (mUseLDT) {
                mCurrentPercentageValue += PERCENTS_FOR_VCPU_UPDATE / mUpdatePhasesToInstall.size() ; //Workaround to show VCPU update over LDT progress
                mUpdateListener.onUpdateProgress(EEcuType.VCPU, mCurrentPercentageValue);
            }
        }

        return;
    }

    private void write(String fileName) throws UpdateFailedException {
        eraseFlash(fileName);
        if (mUseLDT) {
            writeFileViaLDT(fileName);
        } else {
            writeFile(fileName);
        }
        endSwData();
    }

    private void endSwData() {
        CpuCommand endSWDataCommand = createCpuCommand(
                    VCpuSendCodes.END_SW_DATA_CMD,
                    VCpuSendCodes.END_SW_DATA_SUB_CMD);

        CpuComManager.getInstance().sendCmd(endSWDataCommand);

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            CommonLog.w(LibOtaCommonLog.LogID.VU_INTERRUPT_ERROR, e.toString());
            Thread.currentThread().interrupt();
        }
    }

    private void writeFile(String fileName) throws UpdateFailedException {
        InputStream inputStream;
        try {
            inputStream = new FileInputStream(fileName);
        } catch (FileNotFoundException e) {
            CommonLog.w(LibOtaCommonLog.LogID.VU_OPEN_FILE_ERROR, fileName + " with exception: " + e.toString());

            throw new UpdateFailedException(
                "Update fail. Unable to open file " + fileName);
        }

        int bytesCounter = 0;

        try {
            int availableBytes = inputStream.available();
            int blockNumber = 0;

            while (availableBytes > 0) {
                if (availableBytes > mMaxBlockSize) {
                    availableBytes = mMaxBlockSize;
                }

                // Data1    Number of block[] = [ byte#1 (MSB)
                // Data2    byte#2
                // Data3    byte#3
                // Data4    byte#4 ] (LSB)
                // Data5    Block Byte Line[] = [ byte#1
                // ～       ～
                // Data5+(n-1)    byte#n ]

                byte buffer[] = new byte[4 + availableBytes];
                ByteBuffer bb = ByteBuffer.wrap(buffer);
                bb.putInt(blockNumber);
                inputStream.read(buffer, 4, availableBytes);

                writeBuffer(buffer, fileName);

                bytesCounter += availableBytes;

                availableBytes = inputStream.available();

                blockNumber ++;

                if (blockNumber % mWriteOperationsPerOnePercent == 0) {
                    mCurrentPercentageValue += 1;
                    mUpdateListener.onUpdateProgress(EEcuType.VCPU, mCurrentPercentageValue);
                }
            }
        } catch (IOException e) {
            CommonLog.w(LibOtaCommonLog.LogID.VU_READ_FILE_ERROR, fileName + " with exception: " + e.toString());

            throw new UpdateFailedException(
                "Update fail. Unable to read from file " + fileName);
        } finally {

            CommonLog.i(LibOtaCommonLog.LogID.VU_BYTES_SENT, bytesCounter, fileName);

            try {
                inputStream.close();
            } catch (IOException e) {
            }
        }
    }

    private void writeBuffer(byte buffer[], String fileName) throws UpdateFailedException {

        CpuCommand responseCpuCommand = createCpuCommand(
                VCpuRecvCodes.WRITE_SW_DATA_CMD,
                VCpuRecvCodes.WRITE_SW_DATA_SUB_CMD);

        CpuCommand sendCpuCommand = createCpuCommand(
                VCpuSendCodes.WRITE_SW_DATA_CMD,
                VCpuSendCodes.WRITE_SW_DATA_SUB_CMD);

        CpuCommand swdlResultCpuCommand = createCpuCommand(
                VCpuRecvCodes.RESULT_OF_SWDL_CMD,
                VCpuRecvCodes.RESULT_OF_SWDL_SUB_CMD);

        sendCpuCommand.data = buffer;

        CpuNotificationTask task = new CpuNotificationTask(
                sendCpuCommand,
                Arrays.asList(responseCpuCommand, swdlResultCpuCommand));

        CpuCommand respCommand = doWithRetry(task, "WRITE the " + fileName, WRITE_SW_DATA_RETRY_COUNT, WRITE_SW_DATA_RETRY_DELAY_MSEC);
        Command_0x82_0x8D C0x820x8D = new Command_0x82_0x8D(respCommand);
        // [0x82 0x8D] reply means that write command was failed
        // Check for the [0x82 0x8D] reply
        if (C0x820x8D.isSuitable) {
            throw new UpdateFailedException("Update fail. Write command failed for the " + fileName + C0x820x8D.getFullErrorMsg(), C0x820x8D.mSWDLResultCode);
        }
    }

    private void writeFileViaLDT(String fileName) throws UpdateFailedException {
        int bytesCounter = 0;

        try {
            byte buffer[] = Files.readAllBytes(Paths.get(fileName));

            writeBufferViaLDT(buffer, fileName);

            bytesCounter = buffer.length;
        } catch (IOException e) {
            CommonLog.w(LibOtaCommonLog.LogID.VU_READ_FILE_ERROR, fileName + " with exception: " + e.toString());

            throw new UpdateFailedException(
                "Update fail. Unable to read from file " + fileName);
        } catch (OutOfMemoryError e) {
            CommonLog.w(LibOtaCommonLog.LogID.VU_READ_FILE_ERROR, fileName + " with exception: " + e.toString());

            throw new UpdateFailedException(
                "Update fail. Unable to read from file " + fileName);
        } finally {
            CommonLog.i(LibOtaCommonLog.LogID.VU_BYTES_SENT, bytesCounter, fileName);
        }
    }

    private void writeBufferViaLDT(byte buffer[], String fileName) throws UpdateFailedException {

        // TODO: #migration_fixme enable jni
        // if (!writeBufferViaLDTNative(buffer)) {
            throw new UpdateFailedException("Update fail. Write command failed for the " + fileName);
        // }
    }

    private Command_0x82_0x8D securityCheck() throws UpdateFailedException {
        CommonLog.d(LibOtaCommonLog.LogID.VU_SECURITY_CHECK);

        CpuCommand sendCpuCommand = createCpuCommand(
                VCpuSendCodes.SWDL_SECURITY_CHECK_CMD,
                VCpuSendCodes.SWDL_SECURITY_CHECK_SUB_CMD);

        CpuCommand securityCheckCpuCommand = createCpuCommand(
                VCpuRecvCodes.SWDL_SECURITY_CHECK_CMD,
                VCpuRecvCodes.SWDL_SECURITY_CHECK_SUB_CMD);

        CpuCommand swdlResultCpuCommand = createCpuCommand(
                VCpuRecvCodes.RESULT_OF_SWDL_CMD,
                VCpuRecvCodes.RESULT_OF_SWDL_SUB_CMD);

        // (1) Digital signature authentication
        //   0 : Check the previous data
        //   1 : RSASSA-PKCS#1 v1.5 (RSASSA-PKCS1-v1_5) with SHA-256, 1024-bit RSA key）
        //   15: Not authenticate
        // (2) Digest access authentication
        //   0 : Check the previous data
        //   1 : CRC32 digest verification
        //   2 : AES-CMAC (IETF RFC4493) digest verification）
        //   15 : Not authenticate

        // Supported value: 0xF0
        // Digest access           -> F: Not authenticate
        // Digital signature auth. -> 0: Check the previous data

        sendCpuCommand.data = new byte[] {(byte)0xF0};

        // SWDL result command usually is send very fast, during 1 msec.
        // So we decided to wait SWDL result notification while sending security check request
        CpuNotificationTask task = new CpuNotificationTask(sendCpuCommand, Arrays.asList(securityCheckCpuCommand, swdlResultCpuCommand), 2);

        CpuCommand respCommand = doWithRetry(task, "SECURITY CHECK", SWDL_SECURITY_CHECK_RETRY_COUNT, SWDL_SECURITY_CHECK_RETRY_DELAY_MSEC);

        return new Command_0x82_0x8D(respCommand);
    }

    public void finishUpdate() {
        endSwdl();
        unbindConnectedServicesIfNeeded();
    }

    public void unbindConnectedServicesIfNeeded() {
        if (mEsmBinder != null && mEsmConnection != null) {
            mContext.unbindService(mEsmConnection);
            mEsmBinder = null;
            mEsmConnection = null;
        }

        if (mIsmAdapter != null) {
            mIsmAdapter.disconnectISM(mContext);
            mIsmAdapter = null;
        }
    }

    private void populateProgress(int percent, int phase) {
        mUpdateListener.onUpdateProgress(EEcuType.VCPU, percent, phase);
    }
}
