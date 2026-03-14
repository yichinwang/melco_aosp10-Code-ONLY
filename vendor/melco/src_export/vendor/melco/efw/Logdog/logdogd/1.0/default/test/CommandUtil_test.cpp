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

#include "CommandUtil.h"

#include "stdio_mock.h"
#include "dirent_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::CommandUtil;
using mitsubishielectric::ahu::logdogdaemon::LDD_UTILS_DATE_SORT_ASC;
using mitsubishielectric::ahu::logdogdaemon::LDD_UTILS_DATE_SORT_NONE;
using mitsubishielectric::ahu::logdogdaemon::LDD_UTILS_DATE_SORT_DESC;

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
        const struct dirent *v;
        *namelist = (struct dirent**)malloc(
            sizeof(struct dirent*) * dirent_scandir_namelist.size());

        for (size_t i = 0; i < dirent_scandir_namelist.size(); ++i)
        {
            filter(&dirent_scandir_namelist[i]);
            v = &(dirent_scandir_namelist[i]);
            compar(&v, &v);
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

uint8_t stdio_fwrite_fail = 1;

size_t mock_stdio_fwrite(const void* ptr, size_t size, size_t count,
  FILE* stream)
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

uint8_t stdio_ftello_fail = 1;

off_t mock_stdio_ftello(FILE* stream)
{
    if (!stdio_ftello_fail)
    {
        return 1;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

class CommandUtilTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        stdio_mock_fopen_set(&mock_stdio_fopen);
        stdio_mock_fclose_set(&mock_stdio_fclose);
        stdio_mock_fwrite_set(&mock_stdio_fwrite);
        stdio_mock_fseek_set(&mock_stdio_fseek);
        stdio_mock_ftello_set(&mock_stdio_ftello);
        dirent_mock_scandir_set(&mock_dirent_scandir);
    }

    void TearDown() override
    {
        // revert system functions to default
        stdio_mock_fopen_set(nullptr);
        stdio_mock_fclose_set(nullptr);
        stdio_mock_fwrite_set(nullptr);
        stdio_mock_fseek_set(nullptr);
        stdio_mock_ftello_set(nullptr);
        dirent_mock_scandir_set(nullptr);
    }
};

TEST_F(CommandUtilTest, writeFileAppendOnly)
{
    stdio_fopen_fail = 0;
    stdio_fwrite_fail = 0;
    stdio_fclose_fail = 0;
    CommandUtil::writeFileAppendOnly("filePath", nullptr, 0);
}

TEST_F(CommandUtilTest, getFileSize)
{
    stdio_fseek_fail = 0;
    stdio_ftello_fail = 0;
    CommandUtil::getFileSize("filePath");
}

TEST_F(CommandUtilTest, selectDot_timeSort)
{
  dirent_scandir_fail = 0;
  std::vector<std::string> dirList;
  struct dirent dirent_obj1;

  strcpy(dirent_obj1.d_name, ".dirname\0");
  dirent_scandir_namelist.push_back(dirent_obj1);

  strcpy(dirent_obj1.d_name, "dirname\0");
  dirent_scandir_namelist.push_back(dirent_obj1);

  CommandUtil::getFileList("dirPath", dirList, LDD_UTILS_DATE_SORT_ASC);
  CommandUtil::getFileList("dirPath", dirList, LDD_UTILS_DATE_SORT_NONE);
  CommandUtil::getFileList("dirPath", dirList, LDD_UTILS_DATE_SORT_DESC);
}

} // namespace
