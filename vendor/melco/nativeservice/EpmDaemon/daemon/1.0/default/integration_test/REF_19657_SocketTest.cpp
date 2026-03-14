/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdIntegrationTest.h"

class REF_19657_SocketTest : public EpmdIntegrationTest {
};

TEST_F(REF_19657_SocketTest, connectSuccess)
{
    EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
    EXPECT_CALL(*callbackMock, linkToDeath(_, 0)).Times(1);

    EXPECT_TRUE(service->connect(interfaceName, callbackMock));
}

TEST_F(REF_19657_SocketTest, connectFailure)
{
    EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(false));
    EXPECT_CALL(*callbackMock, linkToDeath(_, 0)).Times(1);

    EXPECT_FALSE(service->connect(interfaceName, callbackMock));
}

TEST_F(REF_19657_SocketTest, disconnect)
{
    EXPECT_CALL(avtpReceiver, stop()).Times(1);

    service->disconnect();
}
