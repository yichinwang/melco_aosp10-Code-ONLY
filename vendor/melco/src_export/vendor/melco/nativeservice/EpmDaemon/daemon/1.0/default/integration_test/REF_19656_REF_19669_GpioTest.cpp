/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdIntegrationTest.h"

class REF_19656_REF_19669_GpioTest : public EpmdIntegrationTest {
};

TEST_F(REF_19656_REF_19669_GpioTest, enableEndpoint)
{
    {
        InSequence seq;

        EXPECT_CALL(loopbackGpio, get()).WillOnce(testing::Return(0));
        EXPECT_CALL(loopbackGpio, set(1)).Times(1);

        EXPECT_CALL(hwResetGpio, get()).WillOnce(testing::Return(0));
        EXPECT_CALL(hwResetGpio, set(1)).Times(1);

        EXPECT_CALL(vbusGpio, get()).WillOnce(testing::Return(0));
        EXPECT_CALL(vbusGpio, set(1)).Times(1);
    }

    service->enableEndpoint();
}

TEST_F(REF_19656_REF_19669_GpioTest, disableEndpoint)
{
    EXPECT_CALL(hwResetGpio, get()).WillOnce(testing::Return(1));
    EXPECT_CALL(hwResetGpio, set(0)).Times(1);

    service->disableEndpoint();
}

TEST_F(REF_19656_REF_19669_GpioTest, hwReset)
{
    {
        InSequence seq;

        EXPECT_CALL(hwResetGpio, get()).WillOnce(testing::Return(1));
        EXPECT_CALL(hwResetGpio, set(0)).Times(1);

        EXPECT_CALL(hwResetGpio, get()).WillOnce(testing::Return(0));
        EXPECT_CALL(hwResetGpio, set(1)).Times(1);
    }

    service->hwReset();
}
