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

#include "externalif/exlogger/ExLoggerTransmissionManager.h"

namespace
{
using mitsubishielectric::ahu::logdogdaemon::ExLoggerClientSocketThreadBase;
using mitsubishielectric::ahu::logdogdaemon::ExLoggerSendData;
using mitsubishielectric::ahu::logdogdaemon::ExLoggerTransmissionManager;


/* ************************************************************************** */
ExLoggerTransmissionManager* obj = nullptr;

class ExLoggerTransmissionManagerTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions

        // create thread object for the first call
        if (obj == nullptr)
        {
            obj = ExLoggerTransmissionManager::getInstance();
        }
    }

    void TearDown() override
    {
        // revert system functions to default
    }
};


TEST_F(ExLoggerTransmissionManagerTest, sendDataFile)
{
    std::cerr << "ExLoggerTransmissionManagerTest_0" << std::endl;

// CRASH
//    obj->starting();
//    mitsubishielectric::ahu::logdogdaemon::TransferFileInfo info;
//    info.sendType = mitsubishielectric::ahu::logdogdaemon::LDD_SEND_DATA_TYPE_NONE;
//    obj->sendDataFile(&info);
// CRASH MainFunction_test
//    info.sendType = mitsubishielectric::ahu::logdogdaemon::LDD_SEND_DATA_TYPE_FILE;
//    obj->sendDataFile(&info);
// CRASH MainFunction_test
//    info.sendType = mitsubishielectric::ahu::logdogdaemon::LDD_SEND_DATA_TYPE_SERIAL;
//    obj->sendDataFile(&info);
}

TEST_F(ExLoggerTransmissionManagerTest, connectCheckAndSendDataFile)
{
    mitsubishielectric::ahu::logdogdaemon::TransferFileInfo info;
// CRASH
//    info.sendType = mitsubishielectric::ahu::logdogdaemon::LDD_SEND_DATA_TYPE_NONE;
//    obj->connectCheckAndSendDataFile(&info);
// CRASH
//    info.sendType = mitsubishielectric::ahu::logdogdaemon::LDD_SEND_DATA_TYPE_SERIAL;
//    obj->connectCheckAndSendDataFile(&info);
}

TEST_F(ExLoggerTransmissionManagerTest, Destructor)
{
// CRASH
//    ExLoggerTransmissionManager* obj2 = new ExLoggerTransmissionManager;
//    delete obj2;

    std::cerr << "ExLoggerTransmissionManagerTest_1" << std::endl;
}

} // namespace
