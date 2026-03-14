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

#include <cstdarg>
#include <string.h>

#include "epoll_mock.h"
#include "fcntl_mock.h"
#include "ioctl_mock.h"
#include "stdio_mock.h"
#include "stdlib_mock.h"
#include "unistd_mock.h"

#include "LogdogSerialManagerThread.h"

namespace
{
using mitsubishielectric::ahu::logdogdaemon::ConfigFileManager;
using mitsubishielectric::ahu::logdogdaemon::LogdogSerialManagerThread;

/* *********************** Fcntl mock *************************************** */

uint8_t fcntl_open_fail = 0;

int mock_fcntl_open(const char* pathname, int flags, ...)
{
    if (!fcntl_open_fail)
    {
        return 1;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

/* ************************* Unistd mock ************************************ */

uint8_t unistd_read_fail = 1;
char* unistd_read_buf;
size_t unistd_read_buf_size;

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

/* ************************* Stdio mock ************************************* */
uint8_t stdio_fdopen_fail = 0;
FILE stdio_fdopen_file_obj;

FILE* mock_stdio_fdopen(int fd, const char* mode)
{
    if (!stdio_fdopen_fail)
    {
        return &stdio_fdopen_file_obj;
    }
    else
    {
        return nullptr;
    }
}

uint8_t stdio_feof_fail = 0;

int mock_stdio_feof(FILE* stream)
{
    if (!stdio_feof_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

uint8_t stdio_ferror_fail = 0;

int mock_stdio_ferror(FILE* stream)
{
    if (!stdio_ferror_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

extern "C" int __real_fprintf(FILE* stream, const char* format, ...);

uint8_t stdio_fprintf_fail = 0;

int mock_stdio_fprintf(FILE* stream, const char* format, ...)
{
    if (!stdio_fprintf_fail)
    {
        va_list args;
        va_start(args, format);

        int ret = vfprintf(stream, format, args);

        va_end(args);
        return ret;
    }
    else
    {
        return 0;
    }
}

uint8_t stdio_fread_fail = 1;
size_t stdio_fread_ret = 1;
char* stdio_fread_buf = nullptr;

size_t mock_stdio_fread(void* ptr, size_t size, size_t count, FILE* stream)
{
    if (!stdio_fread_fail)
    {
        if (stdio_fread_buf != nullptr)
        {
            strcpy((reinterpret_cast<char*>(ptr)), stdio_fread_buf);
        }

        return stdio_fread_ret;
    }
    else
    {
        return 0;
    }
}

uint8_t stdio_fclose_fail = 1;

int mock_stdio_fclose(FILE* stream)
{
    if (!stdio_fclose_fail)
    {
        return 0;
    }
    else
    {
        return std::char_traits<char>::eof();
    }
}

uint8_t stdio_fseek_fail = 1;

int mock_stdio_fseek(FILE* stream, long int offset, int origin)
{
    if (!stdio_fseek_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

uint8_t stdio_fwrite_fail = 1;

size_t
mock_stdio_fwrite(const void* ptr, size_t size, size_t count, FILE* stream)
{
    if (!stdio_fwrite_fail)
    {
        return 1;
    }
    else
    {
        return 0;
    }
}

uint8_t stdio_fopen_fail = 1;
uint8_t stdio_fopen_rb_fail = 1;
FILE stdio_file_obj;

FILE* mock_stdio_fopen(const char* filename, const char* mode)
{
    if (!stdio_fopen_fail)
    {
        if (stdio_fopen_rb_fail && (strcmp("rb", mode) == 0))
        {
            return NULL;
        }
        else
        {
            return &stdio_file_obj;
        }
    }
    else
    {
        return NULL;
    }
}

/* ************************************************************************** */

/* *********************** Stdlib mock ************************************** */

extern "C" void* __real_malloc(size_t size);

uint8_t stdlib_malloc_fail = 0;

void* mock_stdlib_malloc(size_t size)
{
    if (!stdlib_malloc_fail)
    {
        return __real_malloc(size);
    }
    else
    {
        return nullptr;
    }
}

/* ************************************************************************** */

/* ************************* Ioctl mock ************************************* */

uint8_t ioctl_ioctl_fail = 1;
int ioctl_ioctl_ret = 1;

int mock_ioctl_ioctl(int fd, unsigned long request)
{
    if (!ioctl_ioctl_fail)
    {
        return ioctl_ioctl_ret;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

/* ************************ Epoll mock ************************************** */

uint8_t epoll_create_fail = 1;
uint8_t epoll_ctl_fail = 1;
uint8_t epoll_wait_fail = 1;
uint8_t epoll_wait_fail_next = 0;

std::vector<struct epoll_event> epoll_events_list;

int mock_epoll_create(int size)
{
    if (!epoll_create_fail)
    {
        return 1; // returns file descriptor. It must be above zero for
            // success
    }
    else
    {
        return -1;
    }
}

int mock_epoll_ctl(int epfd, int op, int fd, struct epoll_event* event)
{
    if (!epoll_ctl_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

int mock_epoll_wait(int epfd, struct epoll_event* events, int maxevents,
    int timeout)
{
    if (!epoll_wait_fail)
    {
        if (epoll_wait_fail_next)
        {
            epoll_wait_fail = 1;
        }
        return 0;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

LogdogSerialManagerThread* serial_manager_obj = nullptr;

class LogdogSerialManagerThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        epoll_mock_create_set(&mock_epoll_create);
        epoll_mock_ctl_set(&mock_epoll_ctl);
        epoll_mock_wait_set(&mock_epoll_wait);
        ioctl_mock_ioctl_set(&mock_ioctl_ioctl);
        stdlib_mock_malloc_set(&mock_stdlib_malloc);
        stdio_mock_fopen_set(&mock_stdio_fopen);
        stdio_mock_fread_set(&mock_stdio_fread);
        stdio_mock_fclose_set(&mock_stdio_fclose);
        stdio_mock_fprintf_set(&mock_stdio_fprintf);
        stdio_mock_fwrite_set(&mock_stdio_fwrite);
        stdio_mock_feof_set(&mock_stdio_feof);
        stdio_mock_ferror_set(&mock_stdio_ferror);
        stdio_mock_fdopen_set(&mock_stdio_fdopen);
        unistd_mock_read_set(&mock_unistd_read);
        fcntl_mock_open_set(&mock_fcntl_open);

        // create thread object for the first call
        if (serial_manager_obj == nullptr)
        {
            serial_manager_obj = &LogdogSerialManagerThread::getInstance();
        }
        else
        {
            // restart thread before each test (except the first one)
            serial_manager_obj->threadRestart();
            // do not put anything after sleep
            sleep(1);
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        epoll_mock_create_set(nullptr);
        epoll_mock_ctl_set(nullptr);
        epoll_mock_wait_set(nullptr);
        ioctl_mock_ioctl_set(nullptr);
        stdlib_mock_malloc_set(nullptr);
        stdio_mock_fopen_set(nullptr);
        stdio_mock_fread_set(nullptr);
        stdio_mock_fclose_set(nullptr);
        stdio_mock_fprintf_set(nullptr);
        stdio_mock_fwrite_set(nullptr);
        stdio_mock_feof_set(nullptr);
        stdio_mock_ferror_set(nullptr);
        stdio_mock_fdopen_set(nullptr);
        unistd_mock_read_set(nullptr);
        fcntl_mock_open_set(nullptr);
    }
};

/// TODO: fix random crash

//TEST_F(LogdogSerialManagerThreadTest, initializeAndStartThread)
//{
//    ConfigFileManager::getInstance().readSerialLogDefTable();
//    serial_manager_obj->initialize();

//    epoll_create_fail = 0;
//    serial_manager_obj->initialize();

//    serial_manager_obj->threadStart();
//    sleep(1);
//}

//TEST_F(LogdogSerialManagerThreadTest, backupLogdogSerialLog)
//{
//    serial_manager_obj->backupLogdogSerialLog("dirname");

//    serial_manager_obj->backupLogdogSerialLog("dirname", -2);

//    serial_manager_obj->backupLogdogSerialLog("dirname", 0);
//}

//TEST_F(LogdogSerialManagerThreadTest, backupLogdogSerialLogInt)
//{
//    // ioctl_ioctl_fail = 0;
//    // serial_manager_obj->backupLogdogSerialLog("dirname", -1, true);
//    //
//    // serial_manager_obj->backupLogdogSerialLog("dirname", -1, true, true);

//    stdlib_malloc_fail = 1;
//    serial_manager_obj->backupLogdogSerialLog("dirname", -1, false);
//    stdlib_malloc_fail = 0;

//    stdio_fopen_fail = 0;
//    stdio_fprintf_fail = 1;
//    serial_manager_obj->backupLogdogSerialLog("dirname");
//    stdio_fopen_fail = 1;
//    stdio_fprintf_fail = 0;
//}

//TEST_F(LogdogSerialManagerThreadTest, logdogSerialRead)
//{
//    stdio_fprintf_fail = 1;
//    stdio_fopen_fail = 0;

//    ioctl_ioctl_fail = 1;
//    serial_manager_obj->backupLogdogSerialLog("dirname");
//    ioctl_ioctl_fail = 0;

//    stdlib_malloc_fail = 1;
//    serial_manager_obj->backupLogdogSerialLog("dirname");
//    stdlib_malloc_fail = 0;

//    size_t logdog_serial_header_count = 1;
//    size_t msg_length = 6;
//    unistd_read_buf_size
//        = (sizeof(mld_logdog_serial_header) * logdog_serial_header_count)
//        + sizeof(unsigned int) + msg_length;
//    ioctl_ioctl_ret = unistd_read_buf_size;
//    unistd_read_buf = reinterpret_cast<char*>(malloc(unistd_read_buf_size));

//    unsigned int tmp = unistd_read_buf_size;
//    memcpy(unistd_read_buf, &tmp, sizeof(unsigned int));

//    mld_logdog_serial_header* tmp2
//        = reinterpret_cast<mld_logdog_serial_header*>(
//            unistd_read_buf + sizeof(unsigned int));
//    strcpy(tmp2->message, "abcd\0");

//    unistd_read_fail = 0;
//    stdio_fwrite_fail = 0;

//    serial_manager_obj->backupLogdogSerialLog("dirname");
//    tmp2->priority = ANDROID_LOG_VERBOSE;
//    serial_manager_obj->backupLogdogSerialLog("dirname");
//    tmp2->priority = ANDROID_LOG_DEBUG;
//    serial_manager_obj->backupLogdogSerialLog("dirname");
//    tmp2->priority = ANDROID_LOG_INFO;
//    serial_manager_obj->backupLogdogSerialLog("dirname");
//    tmp2->priority = ANDROID_LOG_WARN;
//    serial_manager_obj->backupLogdogSerialLog("dirname");
//    tmp2->priority = ANDROID_LOG_ERROR;
//    serial_manager_obj->backupLogdogSerialLog("dirname");
//    tmp2->priority = ANDROID_LOG_FATAL;
//    serial_manager_obj->backupLogdogSerialLog("dirname");
//    tmp2->priority = ANDROID_LOG_SILENT;
//    serial_manager_obj->backupLogdogSerialLog("dirname");

//    unistd_read_fail = 1;
//    stdio_fwrite_fail = 1;

//    stdio_fprintf_fail = 0;
//    stdio_fopen_fail = 1;
//    free(unistd_read_buf);
//}

//TEST_F(LogdogSerialManagerThreadTest, commandRead)
//{
//    ConfigFileManager::getInstance().readLogdogConfig();
//    epoll_wait_fail = 0;
//    stdio_fopen_fail = 0;
//    stdio_fopen_rb_fail = 0;
//    stdio_fread_fail = 0;

//    // *********

//    stdio_feof_fail = 1;
//    serial_manager_obj->threadRestart();
//    sleep(1);
//    stdio_feof_fail = 0;

//    // *********

//    stdio_ferror_fail = 1;
//    serial_manager_obj->threadRestart();
//    sleep(1);
//    stdio_ferror_fail = 0;

//    // *********

//    stdio_fread_ret = 33;
//    serial_manager_obj->threadRestart();
//    sleep(1);
//    stdio_fread_ret = 1;

//    // *********

//    stdio_feof_fail = 1;
//    stdio_fread_ret = 5;
//    stdio_fread_buf
//        = reinterpret_cast<char*>(malloc(sizeof(char) * stdio_fread_ret));

//    strcpy(stdio_fread_buf, "N0.0\0");
//    serial_manager_obj->threadRestart();
//    sleep(1);

//    strcpy(stdio_fread_buf, "B0.0\0");
//    serial_manager_obj->threadRestart();
//    sleep(1);

//    stdio_fwrite_fail = 1;
//    strcpy(stdio_fread_buf, "B0.0\0");
//    serial_manager_obj->threadRestart();
//    sleep(1);
//    stdio_fwrite_fail = 0;

//    stdio_fdopen_fail = 1;
//    strcpy(stdio_fread_buf, "B0.0\0");
//    serial_manager_obj->threadRestart();
//    sleep(1);
//    stdio_fdopen_fail = 0;

//    strcpy(stdio_fread_buf, "B0.0\0");
//    serial_manager_obj->threadRestart();
//    sleep(1);

//    /* ********* Leaving Test ******** */

//    ioctl_ioctl_fail = 0;
//    serial_manager_obj->backupLogdogSerialLog("dirname", -1, true);
//    serial_manager_obj->backupLogdogSerialLog("dirname", -1, true, true);

//    ioctl_ioctl_fail = 1;
//    stdio_fdopen_fail = 0;
//    strcpy(stdio_fread_buf, "B0.0\0");
//    serial_manager_obj->threadRestart();
//    sleep(1);
//    ioctl_ioctl_fail = 0;

//    ioctl_ioctl_fail = 1;
//    stdio_fdopen_fail = 1;
//    strcpy(stdio_fread_buf, "B0.0\0");
//    serial_manager_obj->threadRestart();
//    sleep(1);
//    ioctl_ioctl_fail = 0;
//    stdio_fdopen_fail = 0;

//    ioctl_ioctl_fail = 1;
//    stdio_fdopen_fail = 1;
//    unistd_read_fail = 1;
//    strcpy(stdio_fread_buf, "B0.0\0");
//    serial_manager_obj->threadRestart();
//    sleep(1);
//    ioctl_ioctl_fail = 0;
//    stdio_fdopen_fail = 0;
//    unistd_read_fail = 0;

//    ioctl_ioctl_fail = 1;
//    stdio_fdopen_fail = 0;
//    fcntl_open_fail = 1;
//    strcpy(stdio_fread_buf, "B0.0\0");
//    serial_manager_obj->threadRestart();
//    sleep(1);
//    ioctl_ioctl_fail = 0;
//    fcntl_open_fail = 0;

//    /* ******************************* */

//    free(stdio_fread_buf);
//    stdio_fread_buf = nullptr;
//    stdio_fread_ret = 0;
//    stdio_feof_fail = 0;

//    // *********

//    epoll_wait_fail = 1;
//    stdio_fopen_fail = 1;
//    stdio_fopen_rb_fail = 1;
//    stdio_fread_fail = 1;
//}

char* B00 = "B0.0\n";
char* N00 = "N0.0\n";

TEST_F(LogdogSerialManagerThreadTest, initial)
{
    std::cerr << "LogdogSerialManagerThreadTest_0" << std::endl;

    stdio_fopen_fail = 0;
    stdio_fread_fail = 0;
    stdio_fread_buf = B00;
    stdio_fread_ret = 5;
    stdio_fclose_fail = 1;
    stdio_feof_fail = 1;            // EOF
    serial_manager_obj->threadRestart();
    stdio_fopen_fail = 0;
    stdio_fread_fail = 0;
    stdio_fread_buf = N00;
    stdio_fread_ret = 5;
    stdio_fclose_fail = 0;
    stdio_feof_fail = 1;            // EOF
    serial_manager_obj->threadRestart();
    stdio_feof_fail = 0;            // not EOF(initial data)
}

struct {
    int size;
    char data[128];
} read_data = {
                16,
                { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H',
                  'I', 'K', 'L', 'M', 'N', 'O', 'P', '\n',
                  '\0' }
              };

TEST_F(LogdogSerialManagerThreadTest, additional_check)
{
    {
        stdio_fopen_fail = 1;
        stdio_fopen_rb_fail = 1;
        stdio_fdopen_fail = 1;
        stdio_fread_fail = 1;
        stdio_fprintf_fail = 1;
        std::string dirPath = "test";
        int buffId = -1;
        bool isOutputExLogger = true;
        bool isFirst = true;
        serial_manager_obj->backupLogdogSerialLog(dirPath, buffId, isOutputExLogger, isFirst);
    }

    char buff3[256] = {0};

    {
        stdio_fopen_fail = 0;
        stdio_fopen_rb_fail = 0;
        stdio_fdopen_fail = 0;
        stdio_fread_fail = 0;
        stdio_fread_buf = (char*)&read_data;
        stdio_fread_ret = 20;
        stdio_fprintf_fail = 1;
        unistd_read_fail = 0;
        unistd_read_buf = buff3;
        unistd_read_buf_size = sizeof(buff3);
        std::string dirPath = "test";
        int buffId = -1;
        bool isOutputExLogger;
        bool isFirst;
        isOutputExLogger = false;
        isFirst = false;
        serial_manager_obj->backupLogdogSerialLogInt(dirPath, buffId, isOutputExLogger, isFirst);
        isOutputExLogger = true;
        isFirst = true;
        serial_manager_obj->backupLogdogSerialLogInt(dirPath, buffId, isOutputExLogger, isFirst);
        unistd_read_fail = 1;
    }

    char buff1[256] = {0};

    {
        stdio_fread_fail = 0;
        stdio_fread_ret = mitsubishielectric::ahu::logdogdaemon::LDD_LOGDOGSERIAL_CMDBUFF_MAXSIZE;
        FILE fp;
        char* cmdBuff = buff1;
        stdio_feof_fail = 0;
        stdio_ferror_fail = 0;
        serial_manager_obj->commandRead(&fp,cmdBuff);
        stdio_feof_fail = 1;
        stdio_ferror_fail = 0;
        serial_manager_obj->commandRead(&fp,cmdBuff);
        stdio_feof_fail = 0;
        stdio_ferror_fail = 1;
        serial_manager_obj->commandRead(&fp,cmdBuff);
        stdio_feof_fail = 0;
        stdio_ferror_fail = 0;
    }

    {
        std::string cmd = "N0.0\n";
        char target = 0;
        int pid = 0;
        int buffId = 0;
        serial_manager_obj->commandParse(cmd, target, pid, buffId);
    }

    {
        std::string cmd = "N0.0\n";
        int buffId = 0;
        serial_manager_obj->execOutputLogdogSerial(cmd, buffId);
    }

    {
        std::string cmd = "N0.0\n";
        int buffId = 0;
        stdio_fopen_fail = 0;
        stdio_fdopen_fail = 0;
        stdio_fwrite_fail = 0;
        stdio_fclose_fail = 0;
        epoll_wait_fail = 1;
        serial_manager_obj->execOutputLogdogSerialContinuous(cmd, buffId);
        epoll_wait_fail = 0;
        epoll_wait_fail_next = 1;
        serial_manager_obj->execOutputLogdogSerialContinuous(cmd, buffId);
        epoll_wait_fail_next = 0;
    }

    {
        std::string cmd = "N0.0\n";
        int adbEnabled = 0;
        int buffId = 0;
        bool isOtherThreadRunning = true;
        stdio_fopen_fail = 0;
        stdio_fopen_rb_fail = 0;
        stdio_fdopen_fail = 0;
        stdio_fwrite_fail = 0;
        stdio_fclose_fail = 1;
        serial_manager_obj->outputLogdogSerialALL(cmd, adbEnabled, buffId, isOtherThreadRunning);
        stdio_fopen_fail = 0;
        stdio_fopen_rb_fail = 0;
        stdio_fdopen_fail = 0;
        stdio_fwrite_fail = 0;
        stdio_fclose_fail = 0;
        serial_manager_obj->outputLogdogSerialALL(cmd, adbEnabled, buffId, isOtherThreadRunning);
    }

    {
        std::string cmd = "N0.0\n";
        int adbEnabled = 0;
        int buffId = 0;
        stdio_fopen_fail = 0;
        stdio_fopen_rb_fail = 0;
        stdio_fdopen_fail = 0;
        stdio_fwrite_fail = 0;
        stdio_fclose_fail = 0;
        serial_manager_obj->outputLogdogSerialContinuous(cmd, adbEnabled, buffId);
    }

    {
        unsigned char* readData = nullptr;
        int* readSize = nullptr;
        int buffId = 0;
        bool isReadAll = true;
        bool isOtherThreadRunning = true;
        serial_manager_obj->logdogSerialRead(nullptr, nullptr, buffId,
                                             isReadAll, isOtherThreadRunning);
        ioctl_ioctl_fail = 1;
        serial_manager_obj->logdogSerialRead(&readData, readSize, buffId,
                                             isReadAll, isOtherThreadRunning);
        ioctl_ioctl_fail = 0;
        serial_manager_obj->logdogSerialRead(&readData, readSize, buffId,
                                             isReadAll, isOtherThreadRunning);
    }

    {
        int pri;
        pri = ANDROID_LOG_VERBOSE;
        serial_manager_obj->filterPriToChar(pri);
        pri = ANDROID_LOG_DEBUG;
        serial_manager_obj->filterPriToChar(pri);
        pri = ANDROID_LOG_INFO;
        serial_manager_obj->filterPriToChar(pri);
        pri = ANDROID_LOG_WARN;
        serial_manager_obj->filterPriToChar(pri);
        pri = ANDROID_LOG_ERROR;
        serial_manager_obj->filterPriToChar(pri);
        pri = ANDROID_LOG_FATAL;
        serial_manager_obj->filterPriToChar(pri);
        pri = ANDROID_LOG_SILENT;
        serial_manager_obj->filterPriToChar(pri);
        pri = ANDROID_LOG_UNKNOWN;
        serial_manager_obj->filterPriToChar(pri);
    }

    {
        FILE fp;
        mld_logdog_serial_header slog;
        serial_manager_obj->writeSerialHeader(&fp, slog);
    }

    {
        FILE fp;
        int size = 4;
        char* msg = "test";
        serial_manager_obj->writeSerial(&fp, size, msg);
    }

// CRASH
//    {
//        stdio_fprintf_fail = 1;
//        FILE fp;
//        serial_manager_obj->setAccOnLogStr(&fp);
//    }
}

TEST_F(LogdogSerialManagerThreadTest, Destructor)
{
    stdio_fclose_fail = 1;
    LogdogSerialManagerThread::Context* obj2 = new LogdogSerialManagerThread::Context;
    obj2->driverFd = 0;
    delete obj2;

    std::cerr << "LogdogSerialManagerThreadTest_1" << std::endl;
}

// CRASH
//TEST_F(LogdogSerialManagerThreadTest, stopAndDeleteThread)
//{
//    serial_manager_obj->threadAbort();
//    serial_manager_obj->threadJoin();
//    // delete serial_manager_obj;
//}

} // namespace
