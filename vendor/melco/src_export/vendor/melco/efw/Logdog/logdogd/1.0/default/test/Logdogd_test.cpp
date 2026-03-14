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
#include "stat_mock.h"
#include "inotify_mock.h"
#include "dirent_mock.h"

#include "logdogd.cpp"          // Include .cpp to have substance in the test source.

namespace
{
/* *********************** Fcntl mock *************************************** */

uint8_t fcntl_open_fail = 1;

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

/* ************************* Stdio mock ************************************* */
uint8_t stdio_fdopen_fail = 1;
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

uint8_t stdio_feof_fail = 1;

int mock_stdio_feof(FILE* stream)
{
    if (!stdio_feof_fail)
    {
        return 0;               // not EOF
    }
    else
    {
        return -1;              // EOF
    }
}

uint8_t stdio_ferror_fail = 1;

int mock_stdio_ferror(FILE* stream)
{
    if (!stdio_ferror_fail)
    {
        return 0;               // not ferror
    }
    else
    {
        return -1;              // ferror
    }
}

extern "C" int __real_fprintf(FILE* stream, const char* format, ...);
uint8_t stdio_fprintf_fail = 1;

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
uint8_t stdio_fopen_rb_fail = 0;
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

/* *********************** Stdlib mock ************************************** */

extern "C" void* __real_malloc(size_t size);

uint8_t stdlib_malloc_fail = 1;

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

/* ************************ Epoll mock ************************************** */

uint8_t epoll_create_fail = 1;
uint8_t epoll_ctl_fail = 1;
uint8_t epoll_wait_fail = 1;

std::vector<struct epoll_event> epoll_events_list;

int mock_epoll_create(int size)
{
    if (!epoll_create_fail)
    {
        return 1; // returns file descriptor. It must be above zero for success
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
        return 0;
    }
    else
    {
        return -1;
    }
}

/* ************************* Stat mock ************************************** */

uint8_t stat_stat_fail = 1;

int mock_stat_stat(const char* path, struct stat* buf)
{
    if (!stat_stat_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

/* *********************** Inotify mock ************************************** */

uint8_t inotify_init_fail = 1;
uint8_t inotify_add_watch_fail = 1;

int mock_inotify_init()
{
    if (!inotify_init_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

int mock_inotify_add_watch()
{
    if (!inotify_add_watch_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

/* ************************* Dirent mock ************************************ */

uint8_t dirent_scandir_fail = 1;
std::vector<struct dirent> dirent_scandir_namelist;

int mock_dirent_scandir(const char* dirp, struct dirent*** namelist,
    int (*filter)(const struct dirent*),
    int (*compar)(const struct dirent**,
        const struct dirent**))
{
    if (!dirent_scandir_fail)
    {
        *namelist = (struct dirent**)malloc(
            sizeof(struct dirent*) * dirent_scandir_namelist.size());
        for (size_t i = 0; i < dirent_scandir_namelist.size(); ++i)
        {
            (*namelist)[i] = (struct dirent*)malloc(sizeof(struct dirent));
            strcpy((*namelist)[i]->d_name, dirent_scandir_namelist[i].d_name);
        }

        return dirent_scandir_namelist.size();
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

class LogdogdTest : public ::testing::Test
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
        stat_mock_stat_set(&mock_stat_stat);
        inotify_mock_init_set(&mock_inotify_init);
        inotify_mock_add_watch_set(&mock_inotify_add_watch);
        dirent_mock_scandir_set(&mock_dirent_scandir);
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
        stat_mock_stat_set(nullptr);
        inotify_mock_init_set(nullptr);
        inotify_mock_add_watch_set(nullptr);
        dirent_mock_scandir_set(nullptr);
    }
};

TEST_F(LogdogdTest, main)
{
    std::cerr << "LogdogdTest_0" << std::endl;

#if defined(SANDBOX_APP) || defined(UNIT_TEST)
// Test does not exit the loop.
//    app_main();
#else
// Test does not exit the loop.
//    main();
#endif
}

TEST_F(LogdogdTest, startDaemon)
{
    startDaemon();
}

TEST_F(LogdogdTest, startDaemonVpdIf)
{
// Test does not exit the loop.
//    startDaemonVpdIf();
}

TEST_F(LogdogdTest, startResourceLogger)
{
// Test does not exit the loop.
//    startResourceLogger();

    std::cerr << "LogdogdTest_1" << std::endl;
}

} // namespace
