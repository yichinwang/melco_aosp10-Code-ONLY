package com.siriusxm.emma.platform.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogFileCollectionNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogFileCollectionManager;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogFileCollectionNotificationListener;
import com.siriusxm.emma.platform.log.utils.LogMessage;
import com.siriusxm.emma.platform.log.utils.LogMessageCollector;

import java.time.LocalDateTime;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ScheduledLogger implements CclLogger.LoggerCallback, CclLogger.LoggerControl {
    private final String TAG = "EmmaScheduledLogger";
    private String mLogFolderPath;
    private int mWriteLogPeriod;
    private Runnable mWriteLogsTask;
    private ScheduledFuture<?> mWriteLogsFuture;
    private LogMessageCollector mLogMessageCollector;
    private ScheduledThreadPoolExecutor mScheduledThreadPoolExecutor = new ScheduledThreadPoolExecutor(1);
    private Context mContext = null;

    private final ILogdogFileCollectionNotificationListener mLogdogListener = new LogdogFileCollectionNotificationListener() {
        @Override
        public void onBackupTriggerd(int backupid) throws RemoteException {
            Log.d(TAG, "onBackupTriggerd started");
            stopTask();
            mWriteLogsTask.run();
            LogdogFileCollectionManager.getInstance().notifyLoggingComplete(backupid);
            startTask();
            Log.d(TAG, "onBackupTriggerd finished");
        }
    };

    private final ServiceConnection mExtSrvManagerConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (null == service) {
                Log.e(TAG, "ExtSrvManager binder is null");
                return;
            }
            Log.d(TAG, "ExtSrvManager connected");

            try {
                ExtSrvManager.setBinder(service);
                ExtSrvManager extSrvManager = ExtSrvManager.getInstance();

                IBinder iLogDogBinder = extSrvManager.getService(Const.LOGDOG_FILE_COLLECTION_SERVICE);
                LogdogFileCollectionManager.setBinder(iLogDogBinder);

                Log.d(TAG, mLogFolderPath + " path will handed to LogdogFileCollectionManager");
                LogdogFileCollectionManager.getInstance().registerListener(mLogdogListener, mLogFolderPath);

                mContext.unbindService(mExtSrvManagerConnection);
                mContext = null;
            } catch (RemoteException e) {
                e.printStackTrace();
                Log.e(TAG, "RemoteException in mExtSrvManagerConnection.onServiceConnected()");
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            try {
                LogdogFileCollectionManager.getInstance().unregisterListener(mLogdogListener);
                Log.d(TAG, "mExtSrvManagerConnection disconnected");
            } catch (RemoteException e) {
                e.printStackTrace();
                Log.e(TAG, "RemoteException in mExtSrvManagerConnection.onServiceDisconnected()");
            }
        }
    };

    public ScheduledLogger(LogMessageCollector collector, Runnable writeLogsTask, String logFolderPath, int writeLogPeriod, Context context) {
        mWriteLogsTask = writeLogsTask;
        mLogMessageCollector = collector;
        mWriteLogPeriod = writeLogPeriod;
        mLogFolderPath = logFolderPath;
        mScheduledThreadPoolExecutor.setRemoveOnCancelPolicy(true);

        startTask();

        Intent service = new Intent(Const.ESM_PACKAGE);
        service.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        mContext = context;
        mContext.bindService(service, mExtSrvManagerConnection, Context.BIND_AUTO_CREATE);
    }

    // CACDF-41904 fix. We need to unregister listener upon SXM deactivation
    @Override
    public void teardown() {
        try {
            LogdogFileCollectionManager.getInstance().unregisterListener(mLogdogListener);
            Log.d(TAG, "LogdogFileCollectionManager disconnected");
        } catch (RemoteException e) {
            e.printStackTrace();
            Log.e(TAG, "RemoteException in mLogdogConnection.onServiceDisconnected()");
        }
        
    }

    @Override
    public void init() {
        // Do nothing for now
    }

    private void startTask() {
        if (mWriteLogsFuture == null) {
            mWriteLogsFuture = mScheduledThreadPoolExecutor.scheduleWithFixedDelay(
                    mWriteLogsTask, mWriteLogPeriod, mWriteLogPeriod, TimeUnit.SECONDS);
        }
    }

    private void stopTask() {
        if (mWriteLogsFuture != null) {
            mWriteLogsFuture.cancel(true);
            mWriteLogsFuture = null;
        }
    }

    private void log(int priority, String tag, String message) {
        mLogMessageCollector.addLogMessage(new LogMessage(
                LocalDateTime.now(), message, tag, priority));
    }

    @Override
    public void e(String tag, String message, Throwable throwable) {
        log(CclLogger.PRIORITY_ERROR, tag, message);
    }

    @Override
    public void w(String tag, String message, Throwable throwable) {
        log(CclLogger.PRIORITY_WARNING, tag, message);
    }

    @Override
    public void i(String tag, String message, Throwable throwable) {
        log(CclLogger.PRIORITY_INFO, tag, message);
    }

    @Override
    public void d(String tag, String message, Throwable throwable) {
        log(CclLogger.PRIORITY_DEBUG, tag, message);
    }

    @Override
    public void v(String tag, String message, Throwable throwable) {
        log(CclLogger.PRIORITY_VERBOSE, tag, message);
    }
}
