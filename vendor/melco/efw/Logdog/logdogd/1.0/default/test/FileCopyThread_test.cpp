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

#include <dirent.h>
#include <string.h>
#include <vector>

#include "FileCopyThread.h"

#include "dirent_mock.h"
#include "stdio_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::FileCopyThread;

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

/* ************************* Stdio mock ************************************* */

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

uint8_t stdio_fopen_fail = 1;
FILE stdio_file_obj;

FILE* mock_stdio_fopen(const char* filename, const char* mode)
{
    if (!stdio_fopen_fail)
    {
        return &stdio_file_obj;
    }
    else
    {
        return NULL;
    }
}

/* ************************************************************************** */

FileCopyThread* filecopy_thread_obj = nullptr;

class FileCopyThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        stdio_mock_fopen_set(&mock_stdio_fopen);
        stdio_mock_fclose_set(&mock_stdio_fclose);
        dirent_mock_scandir_set(&mock_dirent_scandir);
    }

    void TearDown() override
    {
        // revert system functions to default
        stdio_mock_fopen_set(nullptr);
        stdio_mock_fclose_set(nullptr);
        dirent_mock_scandir_set(nullptr);
    }
};

TEST_F(FileCopyThreadTest, initializeAndStartThread)
{
    std::cerr << "FileCopyThreadTest_0" << std::endl;
    filecopy_thread_obj = new FileCopyThread("src", "dst", 100);

    dirent_scandir_fail = 0;
    stdio_fopen_fail = 0;

    dirent_scandir_fail = 0;
    struct dirent dirent_obj1;
    strcpy(dirent_obj1.d_name, "dirname\0");
    dirent_scandir_namelist.push_back(dirent_obj1);

    filecopy_thread_obj->execFileCopy();

    filecopy_thread_obj->threadAbort();
    filecopy_thread_obj->execFileCopy();

    filecopy_thread_obj->threadStart();
    sleep(1);
}

TEST_F(FileCopyThreadTest, stopAndDeleteThread)
{
    filecopy_thread_obj->threadAbort();
    filecopy_thread_obj->threadJoin();
    delete filecopy_thread_obj;
    std::cerr << "FileCopyThreadTest_1" << std::endl;
}

} // namespace
