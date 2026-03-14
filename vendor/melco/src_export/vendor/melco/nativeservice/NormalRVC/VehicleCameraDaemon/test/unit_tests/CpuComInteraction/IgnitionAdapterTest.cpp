/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/IgnitionAdapter.h"
#include "IgnStatusSubscription/MockIIgnChangeListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;

class IgnitionAdapterTest : public ::testing::Test {
protected:
    IgnitionAdapterTest() { mIgnitionHandler.addListener(mListener); }

    MockIIgnChangeListener mListener;
    IgnitionAdapter<EIgnition, EIgnition::RUN> mIgnitionHandler;
};

TEST_F(IgnitionAdapterTest, onIgnitionChanged_initialization_test)
{
    mIgnitionHandler.onIgnitionChanged(EIgnition::RUN);
    EXPECT_CALL(mListener, onIgnStatusChanged(false)).Times(1);

    mIgnitionHandler.onIgnitionChanged(EIgnition::INITIALIZATION);
}

TEST_F(IgnitionAdapterTest, onIgnitionChanged_acc_test)
{
    mIgnitionHandler.onIgnitionChanged(EIgnition::RUN);

    EXPECT_CALL(mListener, onIgnStatusChanged(false)).Times(1);
    mIgnitionHandler.onIgnitionChanged(EIgnition::ACC);
}

TEST_F(IgnitionAdapterTest, onIgnitionChanged_lock_test)
{
    mIgnitionHandler.onIgnitionChanged(EIgnition::RUN);

    EXPECT_CALL(mListener, onIgnStatusChanged(false)).Times(1);
    mIgnitionHandler.onIgnitionChanged(EIgnition::IGN_LK);
}

TEST_F(IgnitionAdapterTest, onIgnitionChanged_sna_test)
{
    mIgnitionHandler.onIgnitionChanged(EIgnition::RUN);

    EXPECT_CALL(mListener, onIgnStatusChanged(false)).Times(1);
    mIgnitionHandler.onIgnitionChanged(EIgnition::SNA);
}

TEST_F(IgnitionAdapterTest, onIgnitionChanged_start_test)
{
    mIgnitionHandler.onIgnitionChanged(EIgnition::RUN);

    EXPECT_CALL(mListener, onIgnStatusChanged(false)).Times(1);
    mIgnitionHandler.onIgnitionChanged(EIgnition::START);
}

TEST_F(IgnitionAdapterTest, onIgnitionChanged_run_test)
{
    EXPECT_CALL(mListener, onIgnStatusChanged(true)).Times(1);
    mIgnitionHandler.onIgnitionChanged(EIgnition::RUN);
}

TEST_F(IgnitionAdapterTest, onIgnitionChanged_invalid_ignition_test)
{
    mIgnitionHandler.onIgnitionChanged(EIgnition::RUN);
    uint8_t invalid_ign = 0xFF;

    EXPECT_CALL(mListener, onIgnStatusChanged(false)).Times(1);
    mIgnitionHandler.onIgnitionChanged(static_cast<EIgnition>(invalid_ign));
}

TEST_F(IgnitionAdapterTest, onIgnitionChanged_same_ignition_status_test)
{
    EXPECT_CALL(mListener, onIgnStatusChanged(true)).Times(1);

    mIgnitionHandler.onIgnitionChanged(EIgnition::RUN);
    mIgnitionHandler.onIgnitionChanged(EIgnition::RUN);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
