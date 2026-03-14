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

#include <future>

#include "ResourceLogger.h"

#include "cutils/properties.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::ResourceLogger;

#define PROPERTY_VALUE_NAME_SFFD "logdog.resourcelogger.sffd"

ResourceLogger* obj = nullptr;

class ResourceLoggerTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions

        // create thread object for the first call
        if (obj == nullptr)
        {
            obj = ResourceLogger::getInstance();
        }
    }

    void TearDown() override
    {
        // revert system functions to default
    }
};

TEST_F(ResourceLoggerTest, exec)
{
    std::cerr << "ResourceLoggerTest_0" << std::endl;
    property_set(PROPERTY_VALUE_NAME_SFFD, "123 5\0");

    // auto future_obj = std::async(std::launch::async, &ResourceLogger::exec,
    // obj);
    //
    // future_obj.wait_for(std::chrono::seconds(62));
}

TEST_F(ResourceLoggerTest, property)
{
    const std::string processName = "watchdogd";
    std::string pid = "";
    obj->getpid(processName, pid);
    std::string propertyName = "test.test.test";
    obj->setprop( propertyName, pid.c_str());
    std::string strValue = "";
    int propertyValue = 0;
    obj->getprop(propertyName, strValue, propertyValue);
}

TEST_F(ResourceLoggerTest, outputLogFile)
{
    obj->outputLogFile();
}

// CRASH
//TEST_F(ResourceLoggerTest, exec2)
//{
//    obj->exec();
//}

TEST_F(ResourceLoggerTest, Destructor)
{
    ResourceLogger* obj2 = new ResourceLogger;
    delete obj2;
}

TEST_F(ResourceLoggerTest, createAndDeleteManually)
{
// CRASH
//     ResourceLogger *obj_ = new ResourceLogger();
//     delete obj_;
    std::cerr << "ResourceLoggerTest_1" << std::endl;
}

} // namespace
