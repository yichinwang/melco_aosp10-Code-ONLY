/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <log/log.h>
#include <poll.h>
#include <unistd.h>
#include <errno.h>
#include <string.h>

#include <algorithm>
#include <string>
#include <vector>

#include "CheckLogcatCrashBufferThread.h"
#include "ConfigFileManager.h"
#include "CrashAppSkipTable.h"
#include "LogcatManager.h"
#include "common/CommandUtil.h"

namespace {
const size_t JavacrashAppSkipTableSize =
    sizeof(mitsubishielectric::ahu::logdogconfig::CrashAppSkipTable::JAVA_CRASHAPPSKIP_TABLE) /
    sizeof(mitsubishielectric::ahu::logdogconfig::CrashAppSkipTable::CRASHAPPSKIP_SET);

const size_t NativecrashAppSkipTableSize =
    sizeof(mitsubishielectric::ahu::logdogconfig::CrashAppSkipTable::NATIVE_CRASHAPPSKIP_TABLE) /
    sizeof(mitsubishielectric::ahu::logdogconfig::CrashAppSkipTable::CRASHAPPSKIP_SET);
}

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

CheckLogcatCrashBufferThread::CheckLogcatCrashBufferThread()
    : ThreadBase("logcatcrashbuff")
    , m_notifyBackupRequestCallback(nullptr)
{
    setSleepTime(100);
}

void CheckLogcatCrashBufferThread::initialize()
{
}

void CheckLogcatCrashBufferThread::threadProc()
{
    if (m_notifyBackupRequestCallback)
    {
        checkLogcatCrashBuffer();
    }
    else
    {
        LDD_DEBUG_LOG("[%s(%d)] NotifyBackupRequest Callback pointer is null!!.", __FUNCTION__, __LINE__);
    }
}

bool CheckLogcatCrashBufferThread::checkSkipList(const std::string &process, const int crash_type)
{
    bool ret = false;

    if (crash_type == LDD_JAVA_APPLICATION_CRASH) {
        for (size_t i = 0; i < JavacrashAppSkipTableSize; ++i) {
            if (process == mitsubishielectric::ahu::logdogconfig::CrashAppSkipTable::JAVA_CRASHAPPSKIP_TABLE[i].process) {
                ret = true;
                break;
            }
        }
    }
    else if (crash_type == LDD_NATIVE_APPLICATION_CRASH) {
        for (size_t i = 0; i < NativecrashAppSkipTableSize; ++i) {
            if (process == mitsubishielectric::ahu::logdogconfig::CrashAppSkipTable::NATIVE_CRASHAPPSKIP_TABLE[i].process) {
                ret = true;
                break;
            }
        }
    }

    return ret;
}

void CheckLogcatCrashBufferThread::checkLogcatCrashBuffer()
{
    struct logger_list* logger_list = android_logger_list_alloc(ANDROID_LOG_RDONLY, 0, 0);
    if (logger_list) {
        struct logger* logger = android_logger_open(logger_list, android_name_to_log_id("crash"));
        if (logger) {
            int ret;
            while (!isAbort()) {
                ret = android_logger_list_read(logger_list, &m_logMsg);
                if (!ret) {
                    LDD_ERROR_LOG("android_logger_list_read: unexpected EOF!");
                    break;
                }

                if (ret < 0) {
                    if (ret == -EAGAIN) {
                        // ok - no more messages
                        continue;
                    }
                    else if (ret == -EIO) {
                        LDD_ERROR_LOG("android_logger_list_read: unexpected EOF!");
                        break;
                    }
                    else if (ret == -EINVAL) {
                        LDD_ERROR_LOG("android_logger_list_read: unexpected length.");
                        break;
                    }
                    LDD_ERROR_LOG("android_logger_list_read: read failure %d", ret);
                    break;
                }

                LogcatEntry entry;
                if (!LogcatManager::parseLogEntry(m_logMsg, entry)) {
                    LDD_WARN_LOG("parseLogEntry failed, skip entry");
                    continue;
                }

                if (!entry.msg || !entry.msgLen) {
                    LDD_DEBUG_LOG("empty msg, skip entry");
                    continue;
                }

                std::string processName;
                if (isNeedNotifyByLogcatMessage(entry, processName)) {
                    std::replace_if(processName.begin(), processName.end(), [](const char &c) -> bool {
                        // Allowed chars for POSIX fully portable filenames
                        static const std::string allowedCharsForTag = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789._-";
                        return allowedCharsForTag.find(c) == std::string::npos;
                    }, '_');

                    // Notify
                    if (m_notifyBackupRequestCallback) {
                        m_notifyBackupRequestCallback(
                            LDD_OUTPUT_KIND_STANDARD,
                            LDD_EXT_KIND_SNAPSHOT,
                            LDD_TRIGGER_TYPE_CRASH,
                            LDD_PRIORITY_INTERNAL_HIGH,
                            LDD_TAG_STRING_CRASH + "_" + processName);
                    }
                }
            }
        }
        else {
            LDD_ERROR_LOG("android_logger_open(LOG_ID_CRASH) failed");
        }
        android_logger_list_close(logger_list);
    }
    else {
        LDD_ERROR_LOG("android_logger_list_alloc() failed");
    }
}

bool CheckLogcatCrashBufferThread::isNeedNotifyByLogcatMessage(const LogcatEntry &entry, std::string &processName)
{
    int crash_type = LDD_UNKNOWN_APPLICATION_CRASH;
    std::string tag(entry.tag, entry.tagLen);
    std::string msg(entry.msg, entry.msgLen);
    // AndroidRuntime
    if (entry.prio == ANDROID_LOG_ERROR &&
        tag.find("AndroidRuntime") == 0 &&
        msg.find("FATAL EXCEPTION: ") == 0) {
        /// INFO: /frameworks/base/core/java/com/android/internal/os/RuntimeInit.java:92

        if (!ConfigFileManager::getInstance().getLogdogConfig()
                ->getJavaApplicationCrashMonitorEnabled()) {
            return false;
        }

        const std::string pattern1 = "Process: ";
        size_t pos1 = msg.find(pattern1);
        if (pos1 != std::string::npos && pos1 < (SIZE_MAX - pattern1.size())) {
            size_t pos2 = msg.find(", PID: ", pos1 + pattern1.size());
            if (pos2 != std::string::npos && (pos2 > pos1 && (pos2 - pos1) > pattern1.size())) {
                // application id9
                processName = msg.substr(pos1 + pattern1.size(), pos2 - pos1 - pattern1.size());
                crash_type = LDD_JAVA_APPLICATION_CRASH;
            }
        }
    }
    // AndroidRuntime SYSTEM PROCESS
    else if (entry.prio == ANDROID_LOG_ERROR &&
        tag.find("AndroidRuntime") == 0 &&
        msg.find("*** FATAL EXCEPTION IN SYSTEM PROCESS: ") == 0) {
        /// INFO: /frameworks/base/core/java/com/android/internal/os/RuntimeInit.java:86
        processName = "_SYSTEM_PROCESS";
        crash_type = LDD_JAVA_APPLICATION_CRASH;
    }
    // libc: 1st step
    else if (entry.prio == ANDROID_LOG_FATAL &&
        tag.find("libc") == 0 &&
        msg.find("Fatal signal ") == 0 &&
        msg.find("), pid ") != std::string::npos) {
        /// INFO: /system/core/debuggerd/handler/debuggerd_handler.cpp:201
        /// "Fatal signal %d (%s), code %d (%s%s)%s in tid %d (%s), pid %d (%s)"
        const std::string pattern1 = "), pid ";
        size_t pos1 = msg.find(pattern1);
        if (pos1 != std::string::npos && pos1 < (SIZE_MAX - pattern1.size())) {
            const std::string pattern2 = "(";
            size_t pos2 = msg.find(pattern2, pos1 + pattern1.size());
            if (pos2 != std::string::npos && pos2 < (SIZE_MAX - pattern2.size())) {
                size_t pos3 = msg.find(')', pos2 + pattern2.size());
                if (pos3 != std::string::npos && ((pos3 > pos2) && (pos3 - pos2) > pattern2.size())) {
                    // main thread name
                    m_lastProcName = msg.substr(pos2 + pattern2.size(), pos3 - pos2 - pattern2.size());
                    return false; // force return, need catch second message for second step
                }
            }
        }
    }
    // libc: 2nd step
    else if (entry.prio == ANDROID_LOG_FATAL &&
        !m_lastProcName.empty() &&
        tag.find("DEBUG") == 0 &&
        msg.find("pid: ") == 0 &&
        msg.find(std::string(", name: ") + m_lastProcName + "  >>> ") !=  std::string::npos) {

        std::string lastProcName;
        m_lastProcName.swap(lastProcName);

        /// INFO: /system/core/debuggerd/libdebuggerd/tombstone.cpp:152
        /// "pid: %d, tid: %d, name: %s  >>> %s <<<\n"
        const std::string pattern1 = "  >>> ";
        size_t pos1 = msg.find(pattern1);
        if (pos1 != std::string::npos && pos1 < (SIZE_MAX - pattern1.size())) {
            size_t pos2 = msg.find(" <<<", pos1 + pattern1.size());
            if (pos2 != std::string::npos && (pos2 > pos1 && (pos2 - pos1) > pattern1.size())) {
                // part of cmdline
                processName = msg.substr(pos1 + pattern1.size(), pos2 - pos1 - pattern1.size());
                crash_type = LDD_NATIVE_APPLICATION_CRASH;
            }
        }

        if (processName.empty()) {
            processName.swap(lastProcName); // rollback process name
        }
    }

    // check in skip list
    if (processName.empty() || checkSkipList(processName, crash_type)) {
        return false;
    }
    return true;
}

}
}
}
