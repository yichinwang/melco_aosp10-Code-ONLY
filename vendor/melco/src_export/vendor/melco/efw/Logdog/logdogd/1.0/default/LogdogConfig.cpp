/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <math.h>
#include "LogdogGeneralConfig.h"
#include "LogdogConfig.h"
#include "logdogd.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

using mitsubishielectric::ahu::logdogconfig::LogdogGeneralConfig;

/**
 * Constructor
 */
LogdogConfig::LogdogConfig()
 : m_doubleRecPreventionTime(LDD_DEFAULT_DOUBLE_REC_PREVENT_TIME)
{
    setDefaultParam(&m_configInfo);
}

/**
 * Destructor
 */
LogdogConfig::~LogdogConfig()
{
}

/**
 * Reading file.
 * @return 0: success, -1: failure
 */
int LogdogConfig::read()
{
    int ret = 0;

    int result = readConfig(&m_configInfo);
    if (result != 0)
    {
        LDD_ERROR_LOG("[%s] failed to read.", __FUNCTION__);
        ret = -1;
    }

    return ret;
}

/**
 * Getting device location
 * @return device location
 */
const std::string LogdogConfig::getDeviceLocation()
{
    return m_configInfo.deviceLocation;
}

/**
 * Getting backup trigger active/inactive
 * @param[in] type - target type
 * @return backup trigger active/inactive
 */
int LogdogConfig::getBackupTriggerEnabled(const enum LDD_BACKUP_TYPE type)
{
    return m_configInfo.backupTriggerEnabled[type];
}

/**
 * Getting file size of logcat log
 * @param[in] type - target type
 * @return file size of logcat log
 */
int LogdogConfig::getLogcatLogFileSize(const enum LDD_LOGCAT_LOG_TYPE type)
{
    return m_configInfo.logcatLogFileSize[type];
}

/**
 * Getting file size of kmsg log
 * @return file size of kmsg log
 */
int LogdogConfig::getKmsgLogFileSize()
{
    return m_configInfo.kmsgLogFileSize;
}

/**
 * Getting file size of event log
 * @return file size of event log
 */
int LogdogConfig::getEventLogFileSize()
{
    return m_configInfo.eventLogFileSize;
}

/**
 * Getting dumpsys backup active/inactive
 * @return dumpsys backup active/inactive
 */
int LogdogConfig::getDumpsysBackupEnabled()
{
    return m_configInfo.dumpsysBackupEnabled;
}

/**
 * Getting snapshot backup active/inactive
 * @return snapshot backup active/inactive
 */
int LogdogConfig::getSnapshotBackupEnabled()
{
    return m_configInfo.snapshotBackupEnabled;
}

/**
 * Getting logdog serial log backup active/inactive
 * @return logdog serial log backup active/inactive
 */
int LogdogConfig::getLogdogSerialLogBackupEnabled()
{
    return m_configInfo.logdogSerialLogBackupEnabled;
}

/**
 * Getting logcat log backup active/inactive
 * @return logcat log backup active/inactive
 */
int LogdogConfig::getLogcatLogBackupEnabled()
{
    return m_configInfo.logcatLogBackupEnabled;
}

/**
 * Getting number of directories for backup by trigger
 * @return number of directories for backup by trigger
 */
int LogdogConfig::getDirectoryNum()
{
    return m_configInfo.directoryNum;
}

/**
 * Getting number of ScreenCapture for backup by trigger
 * @return number of ScreenCapture for backup by trigger
 */
int LogdogConfig::getScreenCaptureNum()
{
    return m_configInfo.screenCaptureNum;
}

/**
 * Getting number of event log for backup
 * @return number of event log for backup
 */
int LogdogConfig::getEventLogBackupNum()
{
    return m_configInfo.eventLogBackupNum;
}

/**
 * Getting interval of output CPU/Memory status
 * @return interval of output CPU/Memory status
 */
int LogdogConfig::getStatusOutInterval()
{
    return m_configInfo.statusOutInterval;
}

/**
 * Getting threshold of output CPU utilization
 * @return Threshold of output CPU utilization
 */
float LogdogConfig::getStatusOutCpuThreshold()
{
    return m_configInfo.statusOutCpuThreshold;
}

/**
 * Getting threshold of output RES utilization
 * @return Threshold of output RES utilization
 */
float LogdogConfig::getStatusOutResThreshold()
{
    return m_configInfo.statusOutResThreshold;
}

/**
 * Getting SerialLog Level Output active/inactive
 * @param[in] type - target type
 * @return SerialLog Level Output active/inactive
 */
int LogdogConfig::getSerialLevelOutput(const enum LDD_LOGLEVEL_POS type)
{
    if (type >= LDD_LOG_LEVEL_KIND_NUM)
    {
        LDD_WARN_LOG("[%s] Illegal input argument value [type: %d]", __FUNCTION__, type);
        return LDD_DEFAULT_INACTIVE;
    }
    else
    {
        return m_configInfo.serialLevelOuput[type];
    }
}

/**
 * Getting cyclic log ram save active/inactive
 * @return Cyclic log ram save active/inactive
 */
int LogdogConfig::getCyclicLogRamSaveEnabled()
{
    return m_configInfo.cyclicLogRamSaveEnabled;
}

/**
 * Getting kmsg ram save active/inactive
 * @return kmsg ram save active/inactive
 */
int LogdogConfig::getKmsgLogRamSaveEnabled()
{
    return m_configInfo.kmsgLogRamSaveEnabled;
}

/**
 * Getting event log ram save active/inactive
 * @return event log ram save active/inactive
 */
int LogdogConfig::getEventLogRamSaveEnabled()
{
    return m_configInfo.eventLogRamSaveEnabled;
}

/**
 * Getting serial adb output active/inactive
 * @return serial adb output active/inactive
 */
int LogdogConfig::getSerialAdbOutputEnabled()
{
    return m_configInfo.serialAdbOutputEnabled;
}

/**
 * Getting interval for double record prevention
 * @return interval for double record prevention
 */
int LogdogConfig::getDoubleRecPreventionTime()
{
    return m_doubleRecPreventionTime;
}

/**
 * Getting externalMemory backup special file snapshot
 * @return externalMemory backup special file snapshot
 */
const std::string& LogdogConfig::getExternalMemoryBackupSpecialFileSnapshot()
{
    return m_configInfo.externalMemoryBackupSpecialFileSnapshot;
}

/**
 * Getting externalMemory backup special file snapshot to usb
 * @return externalMemory backup special file snapshot to usb
 */
const std::string& LogdogConfig::getExternalMemoryBackupSpecialFileSnapshotToUsb()
{
    return m_configInfo.externalMemoryBackupSpecialFileSnapshotToUsb;
}

/**
 * Getting externalMemory backup special file usb
 * @return externalMemory backup special file usb
 */
const std::string& LogdogConfig::getExternalMemoryBackupSpecialFileUsb()
{
    return m_configInfo.externalMemoryBackupSpecialFileUsb;
}

/**
 * Getting externalMemory backup special file usb
 * @return externalMemory backup special file usb
 */
const std::string& LogdogConfig::getExternalMemoryBackupSpecialFileCopyUsb()
{
    return m_configInfo.externalMemoryBackupSpecialFileCopyUsb;
}

/**
 * Getting externalMemory backup special file bugreport
 * @return externalMemory backup special file bugreport
 */
const std::string& LogdogConfig::getExternalMemoryBackupSpecialFileBugreport()
{
    return m_configInfo.externalMemoryBackupSpecialFileBugreport;
}

/**
 * Getting externalMemory backup special file diag
 * @return externalMemory backup special file diag
 */
const std::string& LogdogConfig::getExternalMemoryBackupSpecialFileDiag()
{
    return m_configInfo.externalMemoryBackupSpecialFileDiag;
}

/**
 * Getting externalMemory backup special file logdog
 * @return externalMemory backup special file logdog
 */
const std::string& LogdogConfig::getExternalMemoryBackupSpecialFileLogdog()
{
    return m_configInfo.externalMemoryBackupSpecialFileLogdog;
}

const std::string& LogdogConfig::getExternalMemoryBackupSpecialFilePeriodic()
{
    return m_configInfo.externalMemoryBackupSpecialFilePeriodic;
}

/**
 * Getting externalMemory backup special file logdog
 * @return externalMemory backup special file logdog
 */
const std::string& LogdogConfig::getExternalMemoryBackupSpecialFileScreenCapture()
{
    return m_configInfo.externalMemoryBackupSpecialFileScreencapture;
}

/**
 * Getting Watching Serial Log Interval for External Logger
 * @return Watching Serial Log Interval for External Logger
 */
int LogdogConfig::getExternalLogdogWatchingSerialLogInterval()
{
    return m_configInfo.externalLogdogWatchingSerialLogInterval;
}

/**
 * Getting External Exlogger Reconnection Time
 * @return External Exlogger Reconnection Time
 */
int LogdogConfig::getExternalExloggerReconnectionTimeout()
{
    return m_configInfo.externalExloggerReconnectionTimeout;
}

/**
 * Getting check java crash active/inactive
 * @return check java crash active/inactive
 */
int LogdogConfig::getJavaApplicationCrashMonitorEnabled()
{
    return m_configInfo.javaApplicationCrashMonitorEnabled;
}

/**
 * Setting default parameter
 * @param[out] configInfo - LogdogConfigInfo object
 */
void LogdogConfig::setDefaultParam(struct LogdogConfigInfo* configInfo)
{
    if (configInfo != nullptr)
    {
        configInfo->deviceLocation = LDD_DEFAULT_DEVICE_LOCATION;

        for (int i = 0; i < LDD_BACKUP_TRIGGER_KIND_NUM; i++)
        {
            configInfo->backupTriggerEnabled[i] = LDD_DEFAULT_ACTIVE;
        }

        for (int i = 0; i < LDD_LOGCAT_LOG_KIND_NUM; i++)
        {
            configInfo->logcatLogFileSize[i] = LDD_DEFAULT_FILE_SIZE;
        }

        configInfo->kmsgLogFileSize = LDD_DEFAULT_FILE_SIZE;
        configInfo->eventLogFileSize = LDD_DEFAULT_EVENT_LOG_FILE_SIZE;

        configInfo->dumpsysBackupEnabled = LDD_DEFAULT_ACTIVE;
        configInfo->snapshotBackupEnabled = LDD_DEFAULT_ACTIVE;
        configInfo->logdogSerialLogBackupEnabled = LDD_DEFAULT_ACTIVE;
        configInfo->logcatLogBackupEnabled = LDD_DEFAULT_ACTIVE;

        configInfo->directoryNum = LDD_DEFAULT_DIRECTORY_NUM;
        configInfo->screenCaptureNum = LDD_DEFAULT_SCREENCAPTURE_NUM;
        configInfo->eventLogBackupNum = LDD_DEFAULT_EVENT_LOG_BACKUP_NUM;

        configInfo->statusOutInterval = LDD_DEFAULT_STATUS_OUT_INTERVAL;

        configInfo->statusOutCpuThreshold = LDD_DEFAULT_STATUS_OUT_CPU_THRESHOLD;
        configInfo->statusOutResThreshold = LDD_DEFAULT_STATUS_OUT_RES_THRESHOLD;

        for (int i = 0; i < LDD_LOG_LEVEL_KIND_NUM; i++)
        {
            configInfo->serialLevelOuput[i] = LDD_DEFAULT_ACTIVE;
        }

        configInfo->cyclicLogRamSaveEnabled = LDD_DEFAULT_ACTIVE;
        configInfo->kmsgLogRamSaveEnabled   = LDD_DEFAULT_ACTIVE;
        configInfo->eventLogRamSaveEnabled  = LDD_DEFAULT_ACTIVE;
        configInfo->serialAdbOutputEnabled  = LDD_DEFAULT_INACTIVE;

        configInfo->externalMemoryBackupSpecialFileSnapshot = LDD_DEFAULT_EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_SNAPSHOT;
        configInfo->externalMemoryBackupSpecialFileSnapshotToUsb = LDD_DEFAULT_EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_SNAPSHOT_TO_USB;
        configInfo->externalMemoryBackupSpecialFileUsb = LDD_DEFAULT_EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_USB;
        configInfo->externalMemoryBackupSpecialFileCopyUsb = LDD_DEFAULT_EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_COPY_USB;
        configInfo->externalMemoryBackupSpecialFileBugreport = LDD_DEFAULT_EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_BUGREPORT;
        configInfo->externalMemoryBackupSpecialFileDiag = LDD_DEFAULT_EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_DIAG;
        configInfo->externalMemoryBackupSpecialFileLogdog = LDD_DEFAULT_EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_LOGDOG;
        configInfo->externalMemoryBackupSpecialFilePeriodic = LDD_DEFAULT_EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_PERIODIC;
        configInfo->externalMemoryBackupSpecialFileScreencapture = LDD_DEFAULT_EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_SCREENCAPTURE;

        configInfo->externalLogdogWatchingSerialLogInterval = LDD_DEFAULT_EXTERNAL_LOGDOG_WATCHING_SERIAL_LOG_INTERVAL;
        configInfo->externalExloggerReconnectionTimeout = LDD_DEFAULT_EXTERNAL_EXLOGGER_RECONNECTION_TIMEOUT;

        configInfo->javaApplicationCrashMonitorEnabled = LDD_DEFAULT_ACTIVE;
    }
    else
    {
        LDD_ERROR_LOG("[%s] argument illegal", __FUNCTION__);
    }
}

/**
 * Reading a parameter
 * @param[in] ifs - ifstream object
 * @param[out] configInfo - LogdogConfigInfo object
 * @return 0: success, -1: failure
 */
int LogdogConfig::readConfig(struct LogdogConfigInfo* configInfo)
{
    int ret = 0;
    if (configInfo != nullptr)
    {
        setDefaultParam(configInfo);

        // Device Location
        configInfo->deviceLocation = LogdogGeneralConfig::DEVICE_LOCATION;
        LDD_INFO_LOG("[%s] device_location:%s", __FUNCTION__, configInfo->deviceLocation.c_str());

        // Backup trigger active/inactive
        if ((LogdogGeneralConfig::BACKUP_TRIGGER_1_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::BACKUP_TRIGGER_1_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_REGULAR_BACKUP] = LogdogGeneralConfig::BACKUP_TRIGGER_1_ENABLED;
        }
        LDD_INFO_LOG("[%s] backupTriggerEnabled[%d]:%d", __FUNCTION__, LDD_BACKUP_TYPE_REGULAR_BACKUP, configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_REGULAR_BACKUP]);

        if ((LogdogGeneralConfig::BACKUP_TRIGGER_2_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::BACKUP_TRIGGER_2_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_EXTERNAL_TRIGGER] = LogdogGeneralConfig::BACKUP_TRIGGER_2_ENABLED;
        }
        LDD_INFO_LOG("[%s] backupTriggerEnabled[%d]:%d", __FUNCTION__, LDD_BACKUP_TYPE_EXTERNAL_TRIGGER, configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_EXTERNAL_TRIGGER]);

        if ((LogdogGeneralConfig::BACKUP_TRIGGER_3_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::BACKUP_TRIGGER_3_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_EXTERNAL_TRIGGER_COPY] = LogdogGeneralConfig::BACKUP_TRIGGER_3_ENABLED;
        }
        LDD_INFO_LOG("[%s] backupTriggerEnabled[%d]:%d", __FUNCTION__, LDD_BACKUP_TYPE_EXTERNAL_TRIGGER_COPY, configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_EXTERNAL_TRIGGER_COPY]);

        if ((LogdogGeneralConfig::BACKUP_TRIGGER_4_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::BACKUP_TRIGGER_4_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_FROM_CYCLIC_LOG] = LogdogGeneralConfig::BACKUP_TRIGGER_4_ENABLED;
        }
        LDD_INFO_LOG("[%s] backupTriggerEnabled[%d]:%d", __FUNCTION__, LDD_BACKUP_TYPE_FROM_CYCLIC_LOG, configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_FROM_CYCLIC_LOG]);

        if ((LogdogGeneralConfig::BACKUP_TRIGGER_5_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::BACKUP_TRIGGER_5_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_NUMBER_OF_TOMBSTONE_FILES] = LogdogGeneralConfig::BACKUP_TRIGGER_5_ENABLED;
        }
        LDD_INFO_LOG("[%s] backupTriggerEnabled[%d]:%d", __FUNCTION__, LDD_BACKUP_TYPE_NUMBER_OF_TOMBSTONE_FILES, configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_NUMBER_OF_TOMBSTONE_FILES]);

        if ((LogdogGeneralConfig::BACKUP_TRIGGER_6_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::BACKUP_TRIGGER_6_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_SHUTDOWN_REBOOT] = LogdogGeneralConfig::BACKUP_TRIGGER_6_ENABLED;
        }
        LDD_INFO_LOG("[%s] backupTriggerEnabled[%d]:%d", __FUNCTION__, LDD_BACKUP_TYPE_SHUTDOWN_REBOOT, configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_SHUTDOWN_REBOOT]);

        if ((LogdogGeneralConfig::BACKUP_TRIGGER_7_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::BACKUP_TRIGGER_7_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_REQUEST_OF_LOG_SERVICE] = LogdogGeneralConfig::BACKUP_TRIGGER_7_ENABLED;
        }
        LDD_INFO_LOG("[%s] backupTriggerEnabled[%d]:%d", __FUNCTION__, LDD_BACKUP_TYPE_REQUEST_OF_LOG_SERVICE, configInfo->backupTriggerEnabled[LDD_BACKUP_TYPE_REQUEST_OF_LOG_SERVICE]);

        // File size of logcat log
        if ((LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_MAIN >= LDD_MIN_LOGCAT_LOG_FILE_SIZE) &&
            (LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_MAIN <= LDD_MAX_LOGCAT_LOG_FILE_SIZE))
        {
            configInfo->logcatLogFileSize[LDD_LOGCAT_LOG_TYPE_MAIN] = LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_MAIN;
        }
        LDD_INFO_LOG("[%s] logcat_log_file_size[%d]:%d", __FUNCTION__, LDD_LOGCAT_LOG_TYPE_MAIN, configInfo->logcatLogFileSize[LDD_LOGCAT_LOG_TYPE_MAIN]);

        if ((LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_RADIO >= LDD_MIN_LOGCAT_LOG_FILE_SIZE) &&
            (LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_RADIO <= LDD_MAX_LOGCAT_LOG_FILE_SIZE))
        {
            configInfo->logcatLogFileSize[LDD_LOGCAT_LOG_TYPE_RADIO] = LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_RADIO;
        }
        LDD_INFO_LOG("[%s] logcat_log_file_size[%d]:%d", __FUNCTION__, LDD_LOGCAT_LOG_TYPE_RADIO, configInfo->logcatLogFileSize[LDD_LOGCAT_LOG_TYPE_RADIO]);

        if ((LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_EVENTS >= LDD_MIN_LOGCAT_LOG_FILE_SIZE) &&
            (LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_EVENTS <= LDD_MAX_LOGCAT_LOG_FILE_SIZE))
        {
            configInfo->logcatLogFileSize[LDD_LOGCAT_LOG_TYPE_EVENTS] = LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_EVENTS;
        }
        LDD_INFO_LOG("[%s] logcat_log_file_size[%d]:%d", __FUNCTION__, LDD_LOGCAT_LOG_TYPE_EVENTS, configInfo->logcatLogFileSize[LDD_LOGCAT_LOG_TYPE_EVENTS]);

        if ((LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_CRASH >= LDD_MIN_LOGCAT_LOG_FILE_SIZE) &&
            (LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_CRASH <= LDD_MAX_LOGCAT_LOG_FILE_SIZE))
        {
            configInfo->logcatLogFileSize[LDD_LOGCAT_LOG_TYPE_CRASH] = LogdogGeneralConfig::LOGCAT_LOG_FILE_SIZE_CRASH;
        }
        LDD_INFO_LOG("[%s] logcat_log_file_size[%d]:%d", __FUNCTION__, LDD_LOGCAT_LOG_TYPE_CRASH, configInfo->logcatLogFileSize[LDD_LOGCAT_LOG_TYPE_CRASH]);

        // File size of kmsg log
        if ((LogdogGeneralConfig::KMSG_FILE_SIZE >= LDD_MIN_KMSG_LOG_FILE_SIZE) &&
            (LogdogGeneralConfig::KMSG_FILE_SIZE <= LDD_MAX_KMSG_LOG_FILE_SIZE))
        {
            configInfo->kmsgLogFileSize = LogdogGeneralConfig::KMSG_FILE_SIZE;
        }
        LDD_INFO_LOG("[%s] kmsg_log_file_size:%d", __FUNCTION__, configInfo->kmsgLogFileSize);

        // File size of event log
        if ((LogdogGeneralConfig::EVENTLOG_FILE_SIZE >= LDD_MIN_EVENT_LOG_FILE_SIZE) &&
            (LogdogGeneralConfig::EVENTLOG_FILE_SIZE <= LDD_MAX_EVENT_LOG_FILE_SIZE))
        {
            configInfo->eventLogFileSize = LogdogGeneralConfig::EVENTLOG_FILE_SIZE;
        }
        LDD_INFO_LOG("[%s] event_log_file_size:%d", __FUNCTION__, configInfo->eventLogFileSize);

        // Dumpsys backup active/inactive
        if ((LogdogGeneralConfig::DUMPSYS_BACKUP_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::DUMPSYS_BACKUP_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->dumpsysBackupEnabled = LogdogGeneralConfig::DUMPSYS_BACKUP_ENABLED;
        }
        LDD_INFO_LOG("[%s] dumpsys_backup_enabled:%d", __FUNCTION__, configInfo->dumpsysBackupEnabled);

        // Snapshot backup active/inactive
        if ((LogdogGeneralConfig::SNAPSHOT_BACKUP_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::SNAPSHOT_BACKUP_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->snapshotBackupEnabled = LogdogGeneralConfig::SNAPSHOT_BACKUP_ENABLED;
        }
        LDD_INFO_LOG("[%s] snapshot_backup_enabled:%d", __FUNCTION__, configInfo->snapshotBackupEnabled);

        // Logdog serial log backup active/inactive
        if ((LogdogGeneralConfig::LOGDOG_SERIAL_LOG_BACKUP_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::LOGDOG_SERIAL_LOG_BACKUP_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->logdogSerialLogBackupEnabled = LogdogGeneralConfig::LOGDOG_SERIAL_LOG_BACKUP_ENABLED;
        }
        LDD_INFO_LOG("[%s] logdog_serial_log_backup_enabled:%d", __FUNCTION__, configInfo->logdogSerialLogBackupEnabled);

        // Logcat log backup active/inactive
        if ((LogdogGeneralConfig::LOGCAT_LOG_BACKUP_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::LOGCAT_LOG_BACKUP_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->logcatLogBackupEnabled = LogdogGeneralConfig::LOGCAT_LOG_BACKUP_ENABLED;
        }
        LDD_INFO_LOG("[%s] logcat_log_backup_enabled:%d", __FUNCTION__, configInfo->logcatLogBackupEnabled);

        // Number of directory for backup by trigger
        if ((LogdogGeneralConfig::DIRECTORY_NUM >= LDD_MIN_DIRECTORY_NUM) &&
            (LogdogGeneralConfig::DIRECTORY_NUM <= LDD_MAX_DIRECTORY_NUM))
        {
            configInfo->directoryNum = LogdogGeneralConfig::DIRECTORY_NUM;
        }
        LDD_INFO_LOG("[%s] directory_num:%d", __FUNCTION__, configInfo->directoryNum);

        // Number of ScreenCapture for backup by trigger
        if ((LogdogGeneralConfig::SCREENCAPTURE_NUM >= LDD_MIN_SCREENCAPTURE_NUM) &&
            (LogdogGeneralConfig::SCREENCAPTURE_NUM <= LDD_MAX_SCREENCAPTURE_NUM))
        {
            configInfo->screenCaptureNum = LogdogGeneralConfig::SCREENCAPTURE_NUM;
        }
        LDD_INFO_LOG("[%s] screencapture_num:%d", __FUNCTION__, configInfo->screenCaptureNum);

        // Number of event log for backup
        if ((LogdogGeneralConfig::EVENTLOG_BACKUP_NUM >= LDD_MIN_EVENT_LOG_BACKUP_NUM) &&
            (LogdogGeneralConfig::EVENTLOG_BACKUP_NUM <= LDD_MAX_EVENT_LOG_BACKUP_NUM))
        {
            configInfo->eventLogBackupNum = LogdogGeneralConfig::EVENTLOG_BACKUP_NUM;
        }
        LDD_INFO_LOG("[%s] event_log_backup_num:%d", __FUNCTION__, configInfo->eventLogBackupNum);

        // Interval of output CPU/Memory status
        if ((LogdogGeneralConfig::STATUS_OUT_INTERVAL >= LDD_MIN_STATUS_OUT_INTERVAL) &&
            (LogdogGeneralConfig::STATUS_OUT_INTERVAL <= LDD_MAX_STATUS_OUT_INTERVAL))
        {
            configInfo->statusOutInterval = LogdogGeneralConfig::STATUS_OUT_INTERVAL;
        }
        LDD_INFO_LOG("[%s] status_out_interval:%d", __FUNCTION__, configInfo->statusOutInterval);

        // Threshold of output CPU utilization
        if (isWithin(LogdogGeneralConfig::STATUS_OUT_CPU_THRESHOLD, LDD_MIN_STATUS_OUT_CPU_THRESHOLD, LDD_MAX_STATUS_OUT_CPU_THRESHOLD))
        {
            configInfo->statusOutCpuThreshold = LogdogGeneralConfig::STATUS_OUT_CPU_THRESHOLD;
        }
        LDD_INFO_LOG("[%s] status_out_cpu_threshold:%g", __FUNCTION__, configInfo->statusOutCpuThreshold);

        // Threshold of output RES utilization
        if (isWithin(LogdogGeneralConfig::STATUS_OUT_RES_THRESHOLD, LDD_MIN_STATUS_OUT_RES_THRESHOLD, LDD_MAX_STATUS_OUT_RES_THRESHOLD))
        {
            configInfo->statusOutResThreshold = LogdogGeneralConfig::STATUS_OUT_RES_THRESHOLD;
        }
        LDD_INFO_LOG("[%s] status_out_res_threshold:%g", __FUNCTION__, configInfo->statusOutResThreshold);

        // Serial Level Output active/inactive
        if ((LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_FATAL == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_FATAL == LDD_DEFAULT_ACTIVE))
        {
            configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_FATAL] = LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_FATAL;
        }
        LDD_INFO_LOG("[%s] serialLevelOuput[%d]:%d", __FUNCTION__, LDD_LOGLEVEL_POS_FATAL, configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_FATAL]);

        if ((LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_ERROR == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_ERROR == LDD_DEFAULT_ACTIVE))
        {
            configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_ERROR] = LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_ERROR;
        }
        LDD_INFO_LOG("[%s] serialLevelOuput[%d]:%d", __FUNCTION__, LDD_LOGLEVEL_POS_ERROR, configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_ERROR]);

        if ((LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_WARN == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_WARN == LDD_DEFAULT_ACTIVE))
        {
            configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_WARN] = LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_WARN;
        }
        LDD_INFO_LOG("[%s] serialLevelOuput[%d]:%d", __FUNCTION__, LDD_LOGLEVEL_POS_WARN, configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_WARN]);

        if ((LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_INFO == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_INFO == LDD_DEFAULT_ACTIVE))
        {
            configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_INFO] = LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_INFO;
        }
        LDD_INFO_LOG("[%s] serialLevelOuput[%d]:%d", __FUNCTION__, LDD_LOGLEVEL_POS_INFO, configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_INFO]);

        if ((LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_DEBUG == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_DEBUG == LDD_DEFAULT_ACTIVE))
        {
            configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_DEBUG] = LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_DEBUG;
        }
        LDD_INFO_LOG("[%s] serialLevelOuput[%d]:%d", __FUNCTION__, LDD_LOGLEVEL_POS_DEBUG, configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_DEBUG]);

        if ((LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_VERBOSE == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_VERBOSE == LDD_DEFAULT_ACTIVE))
        {
            configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_VERBOSE] = LogdogGeneralConfig::LOGDOG_SERIAL_LEVEL_OUTPUT_VERBOSE;
        }
        LDD_INFO_LOG("[%s] serialLevelOuput[%d]:%d", __FUNCTION__, LDD_LOGLEVEL_POS_VERBOSE, configInfo->serialLevelOuput[LDD_LOGLEVEL_POS_VERBOSE]);

        // Cyclic log ram save active/inactive
        if ((LogdogGeneralConfig::CYCLIC_RAM_SAVE_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::CYCLIC_RAM_SAVE_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->cyclicLogRamSaveEnabled = LogdogGeneralConfig::CYCLIC_RAM_SAVE_ENABLED;
        }
        LDD_INFO_LOG("[%s] cyclic_ram_save_enabled:%d", __FUNCTION__, configInfo->cyclicLogRamSaveEnabled);

        // kmsg ram save active/inactive
        if ((LogdogGeneralConfig::KMSG_RAM_SAVE_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::KMSG_RAM_SAVE_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->kmsgLogRamSaveEnabled = LogdogGeneralConfig::KMSG_RAM_SAVE_ENABLED;
        }
        LDD_INFO_LOG("[%s] kmsg_ram_save_enabled:%d", __FUNCTION__, configInfo->kmsgLogRamSaveEnabled);

        // Event ram save active/inactive
        if ((LogdogGeneralConfig::EVENTLOG_RAM_SAVE_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::EVENTLOG_RAM_SAVE_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->eventLogRamSaveEnabled = LogdogGeneralConfig::EVENTLOG_RAM_SAVE_ENABLED;
        }
        LDD_INFO_LOG("[%s] eventlog_ram_save_enabled:%d", __FUNCTION__, configInfo->eventLogRamSaveEnabled);

        // serial adb output active/inactive
        if ((LogdogGeneralConfig::SERIAL_ADB_OUTPUT_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::SERIAL_ADB_OUTPUT_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->serialAdbOutputEnabled = LogdogGeneralConfig::SERIAL_ADB_OUTPUT_ENABLED;
        }
        LDD_INFO_LOG("[%s] serial_adb_output_enabled:%d", __FUNCTION__, configInfo->serialAdbOutputEnabled);

        // Checking duplicate value of external memory special file
        if (isUniqueValue<std::string>({LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_SNAPSHOT,
                                        LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_TO_USB,
                                        LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_USB,
                                        LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_COPY_USB,
                                        LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_BUGREPORT,
                                        LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_DIAG,
                                        LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_LOGDOG,
                                        LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_PERIODIC,
                                        LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_SCREENCAPTURE}))
        {
            // External memory backup special file
            configInfo->externalMemoryBackupSpecialFileSnapshot = LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_SNAPSHOT;
            configInfo->externalMemoryBackupSpecialFileSnapshotToUsb = LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_TO_USB;
            configInfo->externalMemoryBackupSpecialFileUsb = LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_USB;
            configInfo->externalMemoryBackupSpecialFileCopyUsb = LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_COPY_USB;
            configInfo->externalMemoryBackupSpecialFileBugreport = LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_BUGREPORT;
            configInfo->externalMemoryBackupSpecialFileDiag = LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_DIAG;
            configInfo->externalMemoryBackupSpecialFileLogdog = LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_LOGDOG;
            configInfo->externalMemoryBackupSpecialFilePeriodic = LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_PERIODIC;
            configInfo->externalMemoryBackupSpecialFileScreencapture = LogdogGeneralConfig::EXTERNAL_MEMORY_BACKUP_SPECIAL_FILE_SCREENCAPTURE;
        }
        LDD_INFO_LOG("[%s] external_memory_backup_special_file_snapshot:%s", __FUNCTION__, configInfo->externalMemoryBackupSpecialFileSnapshot.c_str());
        LDD_INFO_LOG("[%s] external_memory_backup_special_file_snapshot_to_usb:%s", __FUNCTION__, configInfo->externalMemoryBackupSpecialFileSnapshotToUsb.c_str());
        LDD_INFO_LOG("[%s] external_memory_backup_special_file_usb:%s", __FUNCTION__, configInfo->externalMemoryBackupSpecialFileUsb.c_str());
        LDD_INFO_LOG("[%s] external_memory_backup_special_file_copy_usb:%s", __FUNCTION__, configInfo->externalMemoryBackupSpecialFileUsb.c_str());
        LDD_INFO_LOG("[%s] external_memory_backup_special_file_bugreport:%s", __FUNCTION__, configInfo->externalMemoryBackupSpecialFileBugreport.c_str());
        LDD_INFO_LOG("[%s] external_memory_backup_special_file_diag:%s", __FUNCTION__, configInfo->externalMemoryBackupSpecialFileDiag.c_str());
        LDD_INFO_LOG("[%s] external_memory_backup_special_file_logdog:%s", __FUNCTION__, configInfo->externalMemoryBackupSpecialFileLogdog.c_str());
        LDD_INFO_LOG("[%s] external_memory_backup_special_file_periodic:%s", __FUNCTION__, configInfo->externalMemoryBackupSpecialFilePeriodic.c_str());
        LDD_INFO_LOG("[%s] external_memory_backup_special_file_screencapture:%s", __FUNCTION__, configInfo->externalMemoryBackupSpecialFileScreencapture.c_str());

        // External Logdog Watching Serial Log Interval
        if ((LogdogGeneralConfig::EXTERNAL_LOGDOG_WATCHING_SERIAL_LOG_INTERVAL >= LDD_MIN_EXTERNAL_LOGDOG_WATCHING_SERIAL_LOG_INTERVAL) &&
            (LogdogGeneralConfig::EXTERNAL_LOGDOG_WATCHING_SERIAL_LOG_INTERVAL <= LDD_MAX_EXTERNAL_LOGDOG_WATCHING_SERIAL_LOG_INTERVAL))
        {
            configInfo->externalLogdogWatchingSerialLogInterval = LogdogGeneralConfig::EXTERNAL_LOGDOG_WATCHING_SERIAL_LOG_INTERVAL;
        }
        LDD_INFO_LOG("[%s] external_logdog_watching_serial_log_interval:%d", __FUNCTION__, configInfo->externalLogdogWatchingSerialLogInterval);

        // External Exlogger Reconnection Timeout
        if ((LogdogGeneralConfig::EXTERNAL_LOGGER_RECONNECTION_TIMEOUT >= LDD_MIN_EXTERNAL_EXLOGGER_RECONNECTION_TIMEOUT) &&
            (LogdogGeneralConfig::EXTERNAL_LOGGER_RECONNECTION_TIMEOUT <= LDD_MAX_EXTERNAL_EXLOGGER_RECONNECTION_TIMEOUT))
        {
            configInfo->externalExloggerReconnectionTimeout = LogdogGeneralConfig::EXTERNAL_LOGGER_RECONNECTION_TIMEOUT;
        }
        LDD_INFO_LOG("[%s] external_exlogger_reconnection_timeout:%d", __FUNCTION__, configInfo->externalExloggerReconnectionTimeout);

        if ((LogdogGeneralConfig::JAVA_APPLICATION_CRASH_MONITOR_ENABLED == LDD_DEFAULT_INACTIVE) ||
            (LogdogGeneralConfig::JAVA_APPLICATION_CRASH_MONITOR_ENABLED == LDD_DEFAULT_ACTIVE))
        {
            configInfo->javaApplicationCrashMonitorEnabled = LogdogGeneralConfig::JAVA_APPLICATION_CRASH_MONITOR_ENABLED;
        }
        LDD_INFO_LOG("[%s] java_application_crash_monitor_enabled:%d", __FUNCTION__, configInfo->javaApplicationCrashMonitorEnabled);
    }
    else
    {
        LDD_ERROR_LOG("[%s] argument illegal", __FUNCTION__);
        ret = -1;
    }

    return ret;
}

/**
 * Whether or not within the range
 * @param[in] val - check value
 * @param[in] min - range min
 * @param[in] max - range max
 */
bool LogdogConfig::isWithin(const float val, const float min, const float max)
{
    bool ret = false;
    float val_f = floorf(val * 10);
    if ( (floorf(min * 10) <= val_f) && (val_f <= floorf(max * 10)) )
    {
        ret = true;
    }

    return ret;
}

/**
 * Checking unique value
 * @param[in] value_list - LogdogConfigInfo parameters
 * @return true: Unique, false: Duplicate
 */
template<typename T>
bool LogdogConfig::isUniqueValue(std::initializer_list<T> value_list)
{
    std::unordered_map<T, bool> uniq_list;
    for (T v : value_list)
    {
        uniq_list.insert({v, true});
    }

    return (value_list.size() == uniq_list.size());
}

}
}
}
