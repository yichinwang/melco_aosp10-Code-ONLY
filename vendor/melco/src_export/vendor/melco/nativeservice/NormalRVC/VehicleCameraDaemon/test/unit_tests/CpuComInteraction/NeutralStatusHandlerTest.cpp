/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/NeutralStatusHandler.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class NeutralStatusHandlerTest : public ::testing::Test {
protected:
    NeutralStatusHandler mNeutralStatusHandler;
};

TEST_F(NeutralStatusHandlerTest, putValidValuesInDataConverter)
{
    std::vector<ENeutralStatus> validNeutralStatusHandlerValues = {
        ENeutralStatus::NOT_NEUTRAL, ENeutralStatus::NEUTRAL, ENeutralStatus::NOT_USED,
        ENeutralStatus::SNA};

    for (const auto& currentValue : validNeutralStatusHandlerValues) {
        ASSERT_TRUE(mNeutralStatusHandler.process({static_cast<uint8_t>(currentValue)}));
    }
}

TEST_F(NeutralStatusHandlerTest, putInvalidValueInDataConverter)
{
    ASSERT_FALSE(mNeutralStatusHandler.process({4}));
}

TEST_F(NeutralStatusHandlerTest, putEmptyValueInDataConverter)
{
    ASSERT_FALSE(mNeutralStatusHandler.process({}));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
