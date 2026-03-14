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

#include "LogdogParamFileManager.h"
#include "logdogdDefine.h"

#include "dirent_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::LDD_PARAM_FILE_BASE_KEY;
using mitsubishielectric::ahu::logdogdaemon::LDD_PARAM_FILE_DEFAULT_PARAM;
using mitsubishielectric::ahu::logdogdaemon::LogdogParamFileManager;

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

LogdogParamFileManager* param_file_man_obj = nullptr;

class LogdogParamFileManagerTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        dirent_mock_scandir_set(&mock_dirent_scandir);

        // create thread object for the first call
        if (param_file_man_obj == nullptr)
        {
            param_file_man_obj = &LogdogParamFileManager::getInstance();
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        dirent_mock_scandir_set(nullptr);
    }
};

TEST_F(LogdogParamFileManagerTest, initializeObject)
{
    std::cerr << "LogdogParamFileManagerTest_0" << std::endl;
    LogdogParamFileManager* tmp = new LogdogParamFileManager();
    delete tmp;
}

TEST_F(LogdogParamFileManagerTest, readALLParamFileValue)
{
    dirent_scandir_fail = 0;
    struct dirent dirent_obj1, dirent_obj2;
    std::string dirname1(LDD_PARAM_FILE_LOGDOG_SERIAL_NUMBER_KEY
        + LDD_PARAM_FILE_BASE_KEY
        + LDD_PARAM_FILE_DEFAULT_PARAM);
    strcpy(dirent_obj1.d_name, dirname1.c_str());
    dirent_scandir_namelist.push_back(dirent_obj1);

    std::string dirname2("unknown_dir" + LDD_PARAM_FILE_BASE_KEY
        + "unknown_val");
    strcpy(dirent_obj2.d_name, dirname2.c_str());
    dirent_scandir_namelist.push_back(dirent_obj2);

    param_file_man_obj->readALLParamFileValue();
}

TEST_F(LogdogParamFileManagerTest, readParamFileValue)
{
    param_file_man_obj->readParamFileValue(
        LDD_PARAM_FILE_LOGDOG_SERIAL_NUMBER_KEY);
}

TEST_F(LogdogParamFileManagerTest, getParamFileValue)
{
    param_file_man_obj->getParamFileValue(
        LDD_PARAM_FILE_LOGDOG_SERIAL_NUMBER_KEY);
}

TEST_F(LogdogParamFileManagerTest, setParamFileValue)
{
    param_file_man_obj->setParamFileValue(
        LDD_PARAM_FILE_LOGDOG_SERIAL_NUMBER_KEY, "newVal1", true);
    param_file_man_obj->setParamFileValue("nonexistent_file", "newVal1",
        true);
    std::cerr << "LogdogParamFileManagerTest_1" << std::endl;
}

} // namespace
