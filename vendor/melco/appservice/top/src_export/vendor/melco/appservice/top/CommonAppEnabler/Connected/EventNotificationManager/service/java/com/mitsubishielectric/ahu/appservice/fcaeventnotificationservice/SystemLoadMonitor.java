/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/*
 * This unit is responsible for providing information about
 * the current load on the CPU (considering all available cores).
 *
 * In the meanwhile, requests to obtain the current load can be restrained
 * (always indicating high load state) if the previously determined load is high.
 * It is performed not to aggravate the performance of the system even worse
 * because calculations that are performed in the scope of this unit are resource-intensive.
 * In this case, this unit performs periodic checks (user cannot interfere into this process)
 * on whether the load has lowered to reset high load state.
 * When the high load state is reset (load has lowered), then requests to obtain
 * the current load are executed as usual.
 */
package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.InterruptedException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;


public class SystemLoadMonitor {
    private static final SystemLoadMonitor INSTANCE = new SystemLoadMonitor();
    private static ScheduledExecutorService sMonitoringSystemStateThreadPool = null;

    // delay in milliseconds for subsequent, after the first, calculations CPU load
    private static final int MONITORING_PERIOD = 1000;
    // delay in milliseconds for the first iteration of calculation CPU load
    private static final int INITIAL_MONITORING_PERIOD = 100;
    // defines the acceptable level of CPU load in percents (90%)
    private static final int MAX_ACCEPTABLE_LOAD = 90;
    // defines the the maximum load of CPU in percents (100%)
    private static final int MAX_CORE_LOAD = 100;
    // the fourth column in /proc/stat is idle of CPU
    private static final int INDEX_OF_CPU_IDLE = 4;
    // for getting info about cpu load
    private Path mProcStatPath = Paths.get("/proc","stat");

    private AtomicBoolean mIsMonitroingActive = new AtomicBoolean(false);
    private AtomicInteger mCurrentSystemLoad = new AtomicInteger();
    private String[] mPreviousProcData = null;

    private SystemLoadMonitor() {}

    public static SystemLoadMonitor getInstance() {
        return INSTANCE;
    }

    /**
     * This method is responsible for providing the current CPU load status
     * of the system (whether it is high or acceptable).
     * This method should be called after running the monitoring
     * but if monitoring has not been started, return the false and run it
     * @return the boolean indicator that denotes whether
     * the current system load is high or not.
     */
    public boolean isSystemLoadHigh() {
        if (mIsMonitroingActive.get()) {
            return mCurrentSystemLoad.get() > MAX_ACCEPTABLE_LOAD;
        } else {
            startMonitoringSystemState();
            return false;
        }
    }

    /**
     * Since before that there was at least one iteration,
     * so you need to get only one new data, for the previous ones we take mPreviousProcData
     * and run of calculation algorithm
     */
    private void runNextIterationOfMonitoring() {
        String[] currentProcData = getProcData();
        updateLoadData(currentProcData);
    }

    /*
     * To calculate the load on the system needed to get two values from the proc/stat.
     * The percentage will be calculated from the difference of these two values. For accuracy it
     * is necessary to take with some minimum delay (in our case INITIAL_MONITORING_PERIOD)
     */
    private void runFirstIterationOfMonitoring() {
        mPreviousProcData = getProcData();

        try {
            Thread.sleep(INITIAL_MONITORING_PERIOD);
        } catch (InterruptedException ex) {
            MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_INTERRUPTED_EXCEPTION);
            Thread.currentThread().interrupt();
        }

        String[] currentProcData = getProcData();
        updateLoadData(currentProcData);
    }

    /**
     * The current load on the system is calculated according to the formula:
     * currentSysLoad = 100 - (idle * 100) / (user + nice + system + idle + iowait + irq + softirq)
     * where all variables are the difference according to these data obtained from /proс/stat with
     * a minimal difference in time. As in proc/stat are stored for all time from the moment of
     * start of system, therefore for calculation of current loading it is necessary to count for
     * the last minimum period of time.
     */
    private void updateLoadData(String[] currentProcData) {
        if (currentProcData == null) {
            MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_DETERMINE_CPU_LOAD_ERROR);
            return;
        }

        int result = -1;
        if (currentProcData.length == mPreviousProcData.length &&
            currentProcData.length > INDEX_OF_CPU_IDLE) {
            long idle1 = Long.parseLong(mPreviousProcData[INDEX_OF_CPU_IDLE]);
            long idle2 = Long.parseLong(currentProcData[INDEX_OF_CPU_IDLE]);
            long cpuTotal1 = 0;
            long cpuTotal2 = 0;
            for (int i = 1; i < currentProcData.length; i++) {
                cpuTotal1 += Long.parseLong(mPreviousProcData[i]);
                cpuTotal2 += Long.parseLong(currentProcData[i]);
            }
            if (cpuTotal1 > 0 && cpuTotal2 > 0 && (cpuTotal2 > cpuTotal1)) {
                result = MAX_CORE_LOAD - (int)(((idle2 - idle1) *
                        MAX_CORE_LOAD) / (cpuTotal2 - cpuTotal1));
            }
            MLog.d(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_CURRENT_SYSTEM_LOAD, result);
        } else {
            MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_DETERMINE_CPU_LOAD_ERROR);
        }

        if (result != -1) {
            mCurrentSystemLoad.set(result);
            mPreviousProcData = currentProcData.clone();
        }
    }

    private String[] getProcData() {
        String[] toks = null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader
                (new FileInputStream(mProcStatPath.toFile()), StandardCharsets.UTF_8))) {
            // get an array of type
            // "cpu"[0], user[1], nice[2], system[3], idle[4], iowait[5], irq[6], softirq[7]
            String load = reader.readLine();
            toks = load.split("\\s+");
        }  catch (IOException e) {
            MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_IOEXCEPTION);
        }
        return toks;
    }

    /**
     * Starts monitoring the load on the system,
     * if it has not been started before.
     * The first iteration starts with an interval of INITIAL_MONITORING_PERIOD,
     * all subsequent ones with an interval of MONITORING_PERIOD.
     * Call method startMonitoringSystemState should sync with
     * cancelMonitoringSystemState by the caller
     */
    public synchronized void startMonitoringSystemState() {
        if (mIsMonitroingActive.get()) {
            return;
        }
        mIsMonitroingActive.set(true);
        runFirstIterationOfMonitoring();
        sMonitoringSystemStateThreadPool = Executors.newSingleThreadScheduledExecutor();
        sMonitoringSystemStateThreadPool.scheduleAtFixedRate(() -> runNextIterationOfMonitoring(),
                MONITORING_PERIOD, MONITORING_PERIOD, TimeUnit.MILLISECONDS);
    }

    /**
     * If monitoring has been started before,
     * the method stops it and resets all data.
     * Call method cancelMonitoringSystemState should sync with
     * startMonitoringSystemState by the caller
     */
    public synchronized void cancelMonitoringSystemState() {
        if (mIsMonitroingActive.get()) {
            sMonitoringSystemStateThreadPool.shutdown();
            sMonitoringSystemStateThreadPool = null;
            mPreviousProcData = null;
            mIsMonitroingActive.set(false);
        }
    }
}
