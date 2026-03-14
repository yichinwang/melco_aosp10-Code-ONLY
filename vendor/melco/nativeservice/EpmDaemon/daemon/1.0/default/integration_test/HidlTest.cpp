/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdIntegrationTest.h"

class HidlTest : public EpmdIntegrationTest {
};

TEST_F(HidlTest, callbackDied)
{
    android::sp<NiceMock<MockIEpmdCallback>> callbackMock = new NiceMock<MockIEpmdCallback>{};

    EXPECT_CALL(avtpReceiver, stop()).Times(1);

    service->serviceDied(0, callbackMock);
}
