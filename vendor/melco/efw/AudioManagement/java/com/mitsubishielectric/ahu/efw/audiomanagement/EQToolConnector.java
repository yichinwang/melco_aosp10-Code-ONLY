package com.mitsubishielectric.ahu.efw.audiomanagement;

import android.os.SystemProperties;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.audiomanagement.internal.ResponseSynchronousQueue;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.QueuePoller;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EqParameterRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EqParameterResponse;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.Arrays;

import static com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService.VCPU_TIMEOUT_SECONDS;

/**
 * Implementation of EQTool Connector
 * CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_EQTool
 */
final class EQToolConnector {
    /**
     * Property name that specifies whether EQTool should be enabled
     */
    private static final String EQTOOL_ENABLED_PROPERTY = "persist.audio.amm.eqtool.enabled";

    /**
     * Property name that specifies build type
     */
    private static final String BUILD_TYPE_PROPERTY = "ro.build.type";

    /**
     * TCP socket number for connecting EQTool and EQToolConnector
     */
    public static final int EQ_TOOL_SOCKET = 2020;

    /**
     * Size of received and sent data according to
     * CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_EQTool
     */

    public static final int EQ_TOOL_DATA_SIZE = 248;
    /**
     * EQTool thread object
     */
    private Thread mEqToolThread;

    /**
     * Is thread of EQTool Connector already running
     */
    private boolean mEqToolIsRunning = false;

    /**
     * Object lock to synchronize access to {@link #mEqToolIsRunning}
     */
    private final Object mEqToolIsRunningLock = new Object();

    /**
     * Local instance of CpuComManager
     */
    private CpuComManager mCpuComManager;

    /**
     * Local instance of EqParameterResponse queue
     */
    private ResponseSynchronousQueue<EqParameterResponse> mEqParameterResponseQueue;

    /**
     * Local instance of DLog
     */
    private DLog mDLog;

    /**
     * ServerSocket that connects to {@link #EQ_TOOL_SOCKET}
     */
    private ServerSocket mEqToolServerSocket;

    /**
     * Socket that is obtained from {@link #mEqToolServerSocket}
     */
    private Socket mEqToolClientSocket;

    /**
     * Object lock to synchronize access to {@link #mEqToolClientSocket}
     */
    private final Object mEqToolClientSocketLock = new Object();

    /**
     * InputStream obtained from {@link #mEqToolClientSocket} to read data from EQTool
     */
    private DataInputStream mEqToolDataIn;

    /**
     * OutputStream obtained from {@link #mEqToolClientSocket} to write data to EQTool
     */
    private DataOutputStream mEqToolDataOut;

    /**
     * EQToolConnector constructor
     *
     * @param queue ResponseSynchronousQueue to receive commands from V-CPU
     */
    public EQToolConnector(ResponseSynchronousQueue<EqParameterResponse> queue) {
        mCpuComManager = CpuComManager.getInstance();
        mEqParameterResponseQueue = queue;
        mDLog = DLog.getInstanceForAudModeSrv();
        mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20001);
        try {
            mEqToolServerSocket = new ServerSocket(EQ_TOOL_SOCKET);
        } catch (IOException e) {
            mDLog.w(DLog.LOG_ID_EQTOOLCONNECTOR_20013, e);
        }
    }

    /**
     * An attempt to establish a connection between EQToolConnector and EQTool is made until it's
     * connected.
     *
     * @param socket A ServerSocket connected to a {@link #EQ_TOOL_SOCKET}
     * @throws SocketException An exception when the thread is stopped
     */
    private void tryConnectToEqTool(ServerSocket socket) throws SocketException {
        mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20002);
        while (!connectToEqTool(socket)) {
            cleanupConnection();
        }
    }

    /**
     * Close client socket and streams associated with the socket in case connection failed.
     */
    private void cleanupConnection() {
        mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20003);
        try {
            synchronized (mEqToolClientSocketLock) {
                if (mEqToolClientSocket != null) {
                    mEqToolClientSocket.close();
                    mEqToolClientSocket = null;
                }
            }
            if (mEqToolDataOut != null) {
                mEqToolDataOut.close();
                mEqToolDataOut = null;
            }
            if (mEqToolDataIn != null) {
                mEqToolDataIn.close();
                mEqToolDataIn = null;
            }
        } catch (IOException e) {
            mDLog.w(DLog.LOG_ID_EQTOOLCONNECTOR_20004, e);
        }
    }

    /**
     * An attempt to write to EQTool. If the thread is stopped while being blocked by write
     * operation, SocketException is thrown. If connection was abruptly closed, then an IOException
     * is thrown.
     *
     * @param out  OutputStream to write data to
     * @param data Data to be sent to EQTool
     * @return true if operation was successful, otherwise false is returned
     * @throws SocketException An exception when the thread is stopped
     */
    private boolean writeToEqTool(@NonNull DataOutputStream out, @NonNull byte[] data)
            throws SocketException {
        mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20005);
        try {
            out.write(data);
        } catch (SocketException e) {
            mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20006, e);
            throw e;
        } catch (IOException e) {
            mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20007, e);
            return false;
        }
        return true;
    }

    /**
     * Send {@link EqParameterRequest} to V-CPU
     *
     * @param data Data packaged to {@link EqParameterRequest}
     * @return {@link EqParameterResponse} from V-CPU
     */
    private EqParameterResponse sendEqDataToVcpu(@NonNull byte[] data) {
        mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20008);
        QueuePoller<EqParameterResponse> poller = new QueuePoller<>(mEqParameterResponseQueue,
                mDLog);
        new EqParameterRequest(data).sendCmd(mCpuComManager);
        return poller.pollWithTimeout(VCPU_TIMEOUT_SECONDS, DLog.LOG_ID_EQTOOLCONNECTOR_20012);
    }

    /**
     * An attempt to read from EQTool. If the thread is stopped while being blocked by read
     * operation, SocketException is thrown. If connection was abruptly closed, then an IOException
     * is thrown.
     *
     * @param in  InputStream to read from
     * @param buf A buffer to store data from EQTool
     * @return If operation was successful, then the number of read bytes is returned, otherwise -
     * -1
     * @throws SocketException An exception when the thread is stopped
     */
    private int readFromEqTool(@NonNull DataInputStream in, @NonNull byte[] buf)
            throws SocketException {
        mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20009);
        int size;
        try {
            size = in.read(buf, 0, EQ_TOOL_DATA_SIZE);
        } catch (SocketException e) {
            mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_2000A, e);
            throw e;
        } catch (IOException e) {
            mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_2000B, e);
            size = -1;
        }
        return size;
    }

    /**
     * An attempt to connect to {@link #mEqToolServerSocket} that is connected to {@link
     * #EQ_TOOL_SOCKET}.
     *
     * @param socket A ServerSocket connected to a {@link #EQ_TOOL_SOCKET}
     * @return true if operation was successful, otherwise false is returned
     * @throws SocketException An exception when the thread is stopped
     */
    private boolean connectToEqTool(ServerSocket socket) throws SocketException {
        mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_2000C);
        if (socket == null) {
            throw new SocketException("ServerSocket is null");
        }
        try {
            mEqToolClientSocket = socket.accept();
            mEqToolDataIn = new DataInputStream(mEqToolClientSocket.getInputStream());
            mEqToolDataOut = new DataOutputStream(mEqToolClientSocket.getOutputStream());
        } catch (SocketException e) {
            mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_2000D, e);
            throw e;
        } catch (IOException e) {
            mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_2000E, e);
            return false;
        }
        return true;
    }

    /**
     * EQTool Connector thread start
     */
    private void runEqToolThread() {
        mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20014);
        try {
            tryConnectToEqTool(mEqToolServerSocket);
        } catch (SocketException e) {
            mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20015, e);
            cleanupConnection();
            return;
        }
        byte[] eqData = new byte[EQ_TOOL_DATA_SIZE];
        int bytesRead;
        while (mEqToolIsRunning) {
            try {
                bytesRead = readFromEqTool(mEqToolDataIn, eqData);
                if (bytesRead == -1) {
                    cleanupConnection();
                    tryConnectToEqTool(mEqToolServerSocket);
                    continue;
                } else if (bytesRead < EQ_TOOL_DATA_SIZE) {
                    Arrays.fill(eqData, bytesRead, EQ_TOOL_DATA_SIZE, (byte) 0);
                } else {
                    //do nothing
                }
                EqParameterResponse response = sendEqDataToVcpu(eqData);
                if (response == null) {
                    mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20016);
                    continue;
                }
                if (!writeToEqTool(mEqToolDataOut, response.getEqData())) {
                    cleanupConnection();
                    tryConnectToEqTool(mEqToolServerSocket);
                }
            } catch (SocketException e) {
                mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20015, e);
                break;
            }
        }
        cleanupConnection();
    }

    /**
     * Start EQTool thread if it's a userdebug build, EQTool is enabled and it's not already
     * running
     */
    public void startEqToolThread() {
        mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_2000F);
        synchronized (mEqToolIsRunningLock) {
            if (!mEqToolIsRunning) {
                mEqToolIsRunning = true;
                mEqToolThread = new Thread(this::runEqToolThread);
                mEqToolThread.start();
            }
        }
    }

    /**
     * Stop EQTool thread if it's running.
     */
    public void stopEqToolThread() {
        mDLog.i(DLog.LOG_ID_EQTOOLCONNECTOR_20010);
        mEqToolIsRunning = false;
        synchronized (mEqToolClientSocketLock) {
            if (mEqToolClientSocket != null) {
                try {
                    mEqToolClientSocket.close();
                } catch (IOException e) {
                    mDLog.w(DLog.LOG_ID_EQTOOLCONNECTOR_20011, e);
                }
                mEqToolClientSocket = null;
            }
        }
    }

    /**
     * Check if EQToolConnector thread can be run
     *
     * @return true if the thread can be run, otherwise false is returned
     */
    public static boolean canRun() {
        return "userdebug".equals(SystemProperties.get(BUILD_TYPE_PROPERTY)) &&
                "1".equals(SystemProperties.get(EQTOOL_ENABLED_PROPERTY));
    }
}
