/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DebugAuthSocketListener.h"
#include <gtest/gtest.h>
#include <log/log.h>
#include <unistd.h>

using namespace com::mitsubishielectric::ahu::dauthlib;

#define IGNORED 0
#define ON 1
#define OFF 2

int res = IGNORED;

void notify(bool enableFeature, uint32_t seqId)
{
    if (enableFeature)
    {
        ALOGD("Security feature enabled. SeqId: %u", seqId);
        res = ON;
    }
    else
    {
        ALOGD("Security feature disabled. SeqId: %u", seqId);
        res = OFF;
    }
}

TEST(DauthTest, testOn)
{
    std::unique_ptr<IDebugAuthClient> da_client(DebugAuthSocketBuilder::createDebugAuthClient(notify));

    da_client->start();
    sleep(5);
    da_client->stop();
    ASSERT_EQ(ON, res);
}

TEST(DauthTest, testOff)
{
    std::unique_ptr<IDebugAuthClient> da_client(DebugAuthSocketBuilder::createDebugAuthClient(notify));

    da_client->start();
    sleep(5);
    da_client->stop();
    ASSERT_EQ(OFF, res);
}

TEST(DauthTest, testStartStopStart)
{
    std::unique_ptr<IDebugAuthClient> da_client(DebugAuthSocketBuilder::createDebugAuthClient(notify));

    da_client->start();
    da_client->stop();

    /* reset after first connection */
    res = IGNORED;

    da_client->start();
    sleep(5);
    ASSERT_EQ(ON, res);
}

TEST(DauthTest, testStartStopStress)
{
    std::unique_ptr<IDebugAuthClient> da_client(DebugAuthSocketBuilder::createDebugAuthClient(notify));

    for (int i = 0; i < 10; i++)
    {
        da_client->start();
        da_client->stop();
    }

    /* reset after all previous connections */
    res = IGNORED;

    da_client->start();
    sleep(5);
    ASSERT_EQ(ON, res);
}

TEST(DauthTest, testTwoStarts)
{
    std::unique_ptr<IDebugAuthClient> da_client(DebugAuthSocketBuilder::createDebugAuthClient(notify));

    da_client->start();
    sleep(5);
    ASSERT_EQ(ON, res);

    /* reset after first connections */
    res = IGNORED;

    da_client->start();
    sleep(5);

    /* second start with no stop failed */
    ASSERT_EQ(IGNORED, res);
}

int main(int argc, char **argv)
{
    testing::InitGoogleTest(&argc, argv);
    return RUN_ALL_TESTS();
}
