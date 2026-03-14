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

#include "DebugAuthNotifier.h"
#include "DebugAuthSocketListener.h"
#include "DebugAuthClient.h"

using namespace mitsubishielectric::ahu::logdogdaemon;
using namespace com::mitsubishielectric::ahu::dauthlib;

class DebugAuthNotifierTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
    }

    void TearDown() override
    {
        // revert system functions to default
    }
};

TEST_F(DebugAuthNotifierTest, InitAndAccept)
{
    IDebugAuthClient *da_clientPtr = DebugAuthSocketBuilder::createDebugAuthClient(
            std::bind(&DebugAuthNotifier::notify, DebugAuthNotifier::getInstance(),
                    std::placeholders::_1, std::placeholders::_2));

    da_clientPtr->start();

    (static_cast<DebugAuthClient*>(da_clientPtr))->Notify(true, 1);
    (static_cast<DebugAuthClient*>(da_clientPtr))->Notify(false, 2);
    (static_cast<DebugAuthClient*>(da_clientPtr))->Notify(true, 1);

    da_clientPtr->stop();
    delete da_clientPtr;
    delete &DebugAuthNotifier::getInstance();
}
