/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/NormalIgnitionAdapter.h"
#include "IgnStatusSubscription/MockIIgnChangeListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;

class NormalIgnitionAdapterTest : public ::testing::Test {
protected:
    NormalIgnitionAdapterTest() { mNormalIgnitionAdapter.addListener(mListener); }

    MockIIgnChangeListener mListener;
    NormalIgnitionAdapter<EIgnition> mNormalIgnitionAdapter{{EIgnition::START, EIgnition::RUN},
                                                            {EIgnition::IGN_LK, EIgnition::SNA}};
};

TEST_F(NormalIgnitionAdapterTest, onIgnition_INITIALIZATION)
{
    EXPECT_CALL(mListener, onIgnStatusChanged(_)).Times(0);
    mNormalIgnitionAdapter.onIgnitionChanged(EIgnition::INITIALIZATION);
}

TEST_F(NormalIgnitionAdapterTest, onIgnition_ACC)
{
    EXPECT_CALL(mListener, onIgnStatusChanged(_)).Times(0);
    mNormalIgnitionAdapter.onIgnitionChanged(EIgnition::ACC);
}

TEST_F(NormalIgnitionAdapterTest, onIgnition_IGN_LK)
{
    EXPECT_CALL(mListener, onIgnStatusChanged(false));
    mNormalIgnitionAdapter.onIgnitionChanged(EIgnition::IGN_LK);
}

TEST_F(NormalIgnitionAdapterTest, onIgnition_SNA)
{
    EXPECT_CALL(mListener, onIgnStatusChanged(false));
    mNormalIgnitionAdapter.onIgnitionChanged(EIgnition::SNA);
}

TEST_F(NormalIgnitionAdapterTest, onIgnition_START)
{
    EXPECT_CALL(mListener, onIgnStatusChanged(true));
    mNormalIgnitionAdapter.onIgnitionChanged(EIgnition::START);
}

TEST_F(NormalIgnitionAdapterTest, onIgnition_RUN)
{
    EXPECT_CALL(mListener, onIgnStatusChanged(true));
    mNormalIgnitionAdapter.onIgnitionChanged(EIgnition::RUN);
}

TEST_F(NormalIgnitionAdapterTest, repeated_commands)
{
    EXPECT_CALL(mListener, onIgnStatusChanged(true)).Times(2);

    mNormalIgnitionAdapter.onIgnitionChanged(EIgnition::RUN);
    mNormalIgnitionAdapter.onIgnitionChanged(EIgnition::RUN);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
