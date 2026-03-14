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

#include "MainFunction.h"

#include <csignal>

#include "dirent_mock.h"
#include "fcntl_mock.h"
#include "stat_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::LDD_LOGDOGD_STATUS_APP_STOPPING;
using mitsubishielectric::ahu::logdogdaemon::LDD_LOGDOGD_STATUS_SUSPEND;
using mitsubishielectric::ahu::logdogdaemon::MainFunction;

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

/* ************************************************************************** */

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

/* **************************************************************************
 */

/* ************************* Dirent mock ************************************
 */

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

MainFunction* main_obj = nullptr;

class MainFunctionTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        fcntl_mock_open_set(&mock_fcntl_open);
        stat_mock_stat_set(&mock_stat_stat);
        dirent_mock_scandir_set(&mock_dirent_scandir);

        if (main_obj == nullptr)
        {
            main_obj = MainFunction::getInstance();
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        fcntl_mock_open_set(nullptr);
        stat_mock_stat_set(nullptr);
        dirent_mock_scandir_set(nullptr);
    }
};

TEST_F(MainFunctionTest, initializeObject)
{
    std::cerr << "MainFunctionTest_0" << std::endl;
    stat_stat_fail = 0;
    dirent_scandir_fail = 0;
    main_obj->exec();

    main_obj->initialize();

    fcntl_open_fail = 0;

    main_obj->initialize();

    /* Doesn't work because of static variable "initialized" */
    struct dirent dirent_obj1;
    strcpy(dirent_obj1.d_name, "dirname\0");
    dirent_scandir_namelist.push_back(dirent_obj1);
    main_obj->initialize();

    dirent_scandir_namelist.clear();

    fcntl_open_fail = 1;
}

TEST_F(MainFunctionTest, executeMainFunction)
{
    // raise(SIGINT);

    main_obj->exec();

    main_obj->notifyMainFunctionAppStop();
    main_obj->exec();

    main_obj->notifyMainFunctionRestart();
    main_obj->exec();

    main_obj->notifyMainFunctionAppStop();
    main_obj->setMainFunctionStatus(LDD_LOGDOGD_STATUS_APP_STOPPING);
    main_obj->setMainFunctionStatus(LDD_LOGDOGD_STATUS_SUSPEND);
    main_obj->exec();
    main_obj->isKernelPanic();
}

TEST_F(MainFunctionTest, execExternalLoggerConnectStartup)
{
    main_obj->execExternalLoggerConnectStartup();
}

TEST_F(MainFunctionTest, setSnapshotLogBackupDone)
{
    main_obj->setSnapshotLogBackupDone();
}

TEST_F(MainFunctionTest, backupEventLog)
{
    main_obj->backupEventLog();
}

TEST_F(MainFunctionTest, requestRebootMcpu)
{
     main_obj->requestRebootMcpu();
}

TEST_F(MainFunctionTest, Destructor)
{
    MainFunction* obj2 = new MainFunction;
    delete obj2;
}

TEST_F(MainFunctionTest, setPropertyPstoreClearRequest)
{
    main_obj->setPropertyPstoreClearRequest();
    std::cerr << "MainFunctionTest_1" << std::endl;
}

} // namespace
