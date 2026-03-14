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

#include "ConfigFileManager.h"

#include "fcntl_mock.h"
#include "unistd_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::ConfigFileManager;
using mitsubishielectric::ahu::logdogdaemon::SerialLogDefTable;

/* *********************** Unistd mock ************************************** */

struct inotify_event* unistd_inotify_events;
size_t unistd_read_mock_buf_size;
uint8_t unistd_read_fail = 1;

int mock_unistd_read(int fildes, void* buf, size_t nbyte)
{
    if (!unistd_read_fail)
    {
        memcpy(buf, unistd_inotify_events, unistd_read_mock_buf_size);
        return unistd_read_mock_buf_size;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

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

ConfigFileManager* config_obj = nullptr;

class ConfigFileManagerTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        unistd_mock_read_set(&mock_unistd_read);
        fcntl_mock_open_set(&mock_fcntl_open);

        // create thread object for the first call
        if (config_obj == nullptr)
        {
            config_obj = &ConfigFileManager::getInstance();
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        unistd_mock_read_set(nullptr);
        fcntl_mock_open_set(nullptr);
    }
};

TEST_F(ConfigFileManagerTest, readLogdogConfig)
{
    std::cerr << "ConfigFileManagerTest_0" << std::endl;
    config_obj->readLogdogConfig();
}

TEST_F(ConfigFileManagerTest, getCyclicLogDefTable)
{
    config_obj->getCyclicLogDefTable();
}

TEST_F(ConfigFileManagerTest, setDeviceConfig)
{
    config_obj->setDeviceConfig();

    config_obj->readCyclicLogDefTable();
    config_obj->setDeviceConfig();

    fcntl_open_fail = 0;
    config_obj->setDeviceConfig();
}

TEST_F(ConfigFileManagerTest, getConfigList)
{
    int configNum = 2;
    config_obj->getConfigList(configNum, nullptr);

    struct mld_log_definition log_def_obj[2];
    config_obj->getConfigList(configNum, log_def_obj);
}

TEST_F(ConfigFileManagerTest, addSerialConfigList)
{
    int configNum = 2;
    config_obj->addSerialConfigList(configNum, nullptr);

    config_obj->readSerialLogDefTable();

    struct mld_log_definition log_def_obj[2];
    config_obj->addSerialConfigList(configNum, log_def_obj);
}

TEST_F(ConfigFileManagerTest, Destructor)
{
    ConfigFileManager* obj = new ConfigFileManager;
    delete obj;
}

TEST_F(ConfigFileManagerTest, destructObject)
{
    std::cerr << "ConfigFileManagerTest_1" << std::endl;
    // delete obj;
}

} // namespace
