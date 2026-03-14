/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include <qcarcam_types.h>

#include "LVDS/Transfer/LvdsMsgReceiver.h"
#include "LVDS/Transfer/MockIQCarCamAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class LvdsMsgReceiverTest : public ::testing::Test {
protected:
    LvdsMsgReceiver mLvdsMsgReceiver;
    MockIQCarCamAdapter mQCarCamAdapter;

public:
    LvdsMsgReceiverTest()
        : mLvdsMsgReceiver{mQCarCamAdapter}
    {
    }
};

TEST_F(LvdsMsgReceiverTest, successReceive)
{
    std::vector<uint8_t> data;
    qcarcam_param_value_t outParam;

    for (size_t i = 0; i < sizeof(qcarcam_param_value_t::lvds_message); i++) {
        outParam.lvds_message[i] = i;
    }

    EXPECT_CALL(mQCarCamAdapter, receive(ELvdsMsgIds::SystemStatus, ::testing::_))
        .WillOnce(::testing::DoAll(::testing::SetArgReferee<1>(outParam), ::testing::Return(true)));
    EXPECT_TRUE(mLvdsMsgReceiver.receive(ELvdsMsgIds::SystemStatus, data));
    EXPECT_EQ(data.size(), sizeof(qcarcam_param_value_t::lvds_message) - 1);

    for (size_t i = 0; i < sizeof(qcarcam_param_value_t::lvds_message) - 1; i++) {
        EXPECT_EQ(outParam.lvds_message[i], i);
    }
}

TEST_F(LvdsMsgReceiverTest, receiveFailed)
{
    std::vector<uint8_t> data;

    EXPECT_CALL(mQCarCamAdapter, receive(ELvdsMsgIds::SystemStatus, ::testing::_))
        .WillOnce(::testing::Return(false));
    EXPECT_FALSE(mLvdsMsgReceiver.receive(ELvdsMsgIds::SystemStatus, data));
    EXPECT_EQ(data.size(), 0u);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
