/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "unistd_mock.h"

#include "LogcatManager.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::LogcatInfo;
using mitsubishielectric::ahu::logdogdaemon::LogcatManager;

/* ************************* Unistd mock ************************************ */
uint8_t unistd_read_fail = 1;
char* unistd_read_buf = nullptr;
size_t unistd_read_buf_size = 0;

int mock_unistd_read(int fildes, void* buf, size_t nbyte)
{
    if (!unistd_read_fail)
    {
        memcpy(buf, unistd_read_buf, unistd_read_buf_size);
        return unistd_read_buf_size;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

class LogcatManagerTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        unistd_mock_read_set(&mock_unistd_read);
    }

    void TearDown() override
    {
        // revert system functions to default
        unistd_mock_read_set(nullptr);
    }
};

TEST(LogcatManagerTest, test)
{
    std::cerr << "LogcatManagerTest_0" << std::endl;
    LogcatManager* obj = &LogcatManager::getInstance();

    obj->setRingBufferSize();
    obj->collectFile("dirPath");

    LogcatInfo info_obj;

    // parseLogEntry
    {
        char ebuf[256];
        log_msg* log = (log_msg*)ebuf;
        mitsubishielectric::ahu::logdogdaemon::LogcatEntry entry;
        log->entry_v1.len = 0;
        obj->parseLogEntry(*log, entry);
        log->entry_v1.len = 3;
        log->entry_v1.msg[0] = '1';
        log->entry_v1.msg[1] = ':';
        log->entry_v1.msg[2] = '2';
        log->entry_v2.hdr_size = 0;
        obj->parseLogEntry(*log, entry);
        log->entry_v1.msg[0] = '1';
        log->entry_v1.msg[1] = '2';
        log->entry_v1.msg[2] = '3';
        obj->parseLogEntry(*log, entry);
        log->entry_v1.len = sizeof(logger_entry);
        log->entry_v2.hdr_size = sizeof(logger_entry_v2);
        obj->parseLogEntry(*log, entry);
        log->entry_v2.hdr_size = sizeof(logger_entry_v4);
        obj->parseLogEntry(*log, entry);
    }

    // parseBinaryLogEvent
    {
        size_t dataSize;
        char wbuff[256];
        char* buff = wbuff;
        size_t buffSize = sizeof(wbuff);

        uint8_t data_int[] = { 0, 0, 0, 0, 0, 0, 0, 0, 0 };
        const uint8_t* data_i = data_int;
        dataSize = 9;
        obj->parseBinaryLogEvent(data_i, dataSize, buff, buffSize);
        uint8_t data_long[] = { 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
        const uint8_t* data_l = data_long;
        dataSize = 17;
        obj->parseBinaryLogEvent(data_l, dataSize, buff, buffSize);
        uint8_t data_float[] = { 4, 0, 0, 0, 0, 0, 0, 0, 0 };
        const uint8_t* data_f = data_float;
        dataSize = 9;
        obj->parseBinaryLogEvent(data_f, dataSize, buff, buffSize);
        uint8_t data_utf8[] = { 2, 6, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
        const uint8_t* data_u = data_utf8;
        dataSize = 11;
        obj->parseBinaryLogEvent(data_u, dataSize, buff, buffSize);
        uint8_t data_utf8_small[] = { 2, 16, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
        const uint8_t* data_u_small = data_utf8_small;
        dataSize = 11;
        size_t buffSize_small = 4;
        obj->parseBinaryLogEvent(data_u_small, dataSize, buff, buffSize_small);
        uint8_t data_list[] = { 3, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
        const uint8_t* data_li = data_list;
        dataSize = 12;
        obj->parseBinaryLogEvent(data_li, dataSize, buff, buffSize);
        uint8_t data_err[] = { 9, 0, 0, 0, 0, 0, 0, 0, 0 };
        const uint8_t* data_e = data_err;
        dataSize = 9;
        obj->parseBinaryLogEvent(data_e, dataSize, buff, buffSize);
    }

    // parseBinaryLogEntry
    {
        char buf[256];
        log_msg* log = (log_msg*)buf;
        mitsubishielectric::ahu::logdogdaemon::LogcatEntry entry;
        char buff[256];
        size_t buffSize;
        buffSize = sizeof(buff);
        log->entry_v3.lid = LOG_ID_SECURITY;
        log->entry_v1.len = 0;
        obj->parseBinaryLogEntry(*log, entry, buff, buffSize);
        log->entry_v1.len = 4;
        log->entry_v1.msg[0] = '1';
        log->entry_v1.msg[1] = ':';
        log->entry_v1.msg[2] = '2';
        log->entry_v1.msg[3] = ':';
        log->entry_v2.hdr_size = 0;
        obj->parseBinaryLogEntry(*log, entry, buff, buffSize);
        log->entry_v1.msg[0] = '1';
        log->entry_v1.msg[1] = '2';
        log->entry_v1.msg[2] = '3';
        log->entry_v1.msg[3] = '4';
        obj->parseBinaryLogEntry(*log, entry, buff, buffSize);
        log->entry_v1.len = 9;
        log->entry_v2.hdr_size = sizeof(logger_entry_v2);
        log->entry_v2.msg[0] = 10;
        log->entry_v2.msg[1] = 0;
        log->entry_v2.msg[2] = 0;
        log->entry_v2.msg[3] = 0;
        log->entry_v2.msg[4] = 0;
        obj->parseBinaryLogEntry(*log, entry, buff, buffSize);
        log->entry_v2.hdr_size = sizeof(logger_entry_v4);
        log->entry_v3.lid = LOG_ID_SECURITY;
        log->entry_v3.hdr_size = sizeof(logger_entry_v3);
        log->entry_v4.uid = 1234;
        obj->parseBinaryLogEntry(*log, entry, buff, buffSize);
        buffSize = 4;
        obj->parseBinaryLogEntry(*log, entry, buff, buffSize);
        log->entry_v1.len = 9;
        log->entry_v2.hdr_size = 0;
        log->entry_v1.msg[0] = 10;
        log->entry_v1.msg[1] = 0;
        log->entry_v1.msg[2] = 0;
        log->entry_v1.msg[3] = 0;
        log->entry_v1.msg[4] = 0;
        std::string key = "ABC";
        obj->m_logcatTags.insert(std::make_pair(1, key));
        obj->m_logcatTags.insert(std::make_pair(10, key));
        obj->m_logcatTags.insert(std::make_pair(2, key));
        buffSize = sizeof(buff);
        obj->parseBinaryLogEntry(*log, entry, buff, buffSize);
        buffSize = 4;
        obj->parseBinaryLogEntry(*log, entry, buff, buffSize);
    }

    // printLogEntry
    {
        int fd = 1;
        mitsubishielectric::ahu::logdogdaemon::LogcatEntry entry;
        char msg[256] = "ABCDEFGHIJKLMN\n";
        entry.msg = msg;
        entry.msgLen = 15;
        char tag[256];
        entry.tag = tag;
        entry.tagLen = sizeof(tag);
        entry.prio = ANDROID_LOG_VERBOSE;
        obj->printLogEntry(fd, entry);
        entry.prio = ANDROID_LOG_DEBUG;
        obj->printLogEntry(fd, entry);
        entry.prio = ANDROID_LOG_INFO;
        obj->printLogEntry(fd, entry);
        entry.prio = ANDROID_LOG_WARN;
        obj->printLogEntry(fd, entry);
        entry.prio = ANDROID_LOG_ERROR;
        obj->printLogEntry(fd, entry);
        entry.prio = ANDROID_LOG_FATAL;
        obj->printLogEntry(fd, entry);
        entry.prio = ANDROID_LOG_SILENT;
        obj->printLogEntry(fd, entry);
        entry.prio = ANDROID_LOG_UNKNOWN;
        obj->m_printBuff.resize(20);
        obj->printLogEntry(fd, entry);
        obj->m_printBuff.resize(5 * 1024);
    }

    std::cerr << "LogcatManagerTest_1" << std::endl;
}

TEST(LogcatManagerTest, Destructor)
{
    char wbuff[1024];

    unistd_read_fail = 0;
    unistd_read_buf = wbuff;
    unistd_read_buf_size = sizeof(wbuff);
    LogcatManager* obj2 = new LogcatManager();
    delete obj2;
}

} // namespace
