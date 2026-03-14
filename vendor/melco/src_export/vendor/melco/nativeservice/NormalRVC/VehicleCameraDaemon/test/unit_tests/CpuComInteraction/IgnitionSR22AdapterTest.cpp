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

class IgnitionSR22AdapterTest : public ::testing::Test {
protected:
    IgnitionSR22AdapterTest() { mIgnitionHandler.addListener(mListener); }

    MockIIgnChangeListener mListener;
    IgnitionAdapter<EIgnitionSR22, EIgnitionSR22::RUN> mIgnitionHandler;
};

TEST_F(IgnitionSR22AdapterTest, onIgnitionChanged_lock_test)
{
    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::RUN);

    EXPECT_CALL(mListener, onIgnStatusChanged(false)).Times(1);
    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::IGN_LK);
}

TEST_F(IgnitionSR22AdapterTest, onIgnitionChanged_acc_test)
{
    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::RUN);

    EXPECT_CALL(mListener, onIgnStatusChanged(false)).Times(1);
    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::OFF_ACC);
}

TEST_F(IgnitionSR22AdapterTest, onIgnitionChanged_sna_test)
{
    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::RUN);

    EXPECT_CALL(mListener, onIgnStatusChanged(false)).Times(1);
    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::SNA);
}

TEST_F(IgnitionSR22AdapterTest, onIgnitionChanged_start_test)
{
    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::RUN);

    EXPECT_CALL(mListener, onIgnStatusChanged(false)).Times(1);
    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::START);
}

TEST_F(IgnitionSR22AdapterTest, onIgnitionChanged_run_test)
{
    EXPECT_CALL(mListener, onIgnStatusChanged(true)).Times(1);
    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::RUN);
}

TEST_F(IgnitionSR22AdapterTest, onIgnitionChanged_invalid_ignition_test)
{
    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::RUN);
    uint8_t invalid_ign = 0xFF;

    EXPECT_CALL(mListener, onIgnStatusChanged(false)).Times(1);
    mIgnitionHandler.onIgnitionChanged(static_cast<EIgnitionSR22>(invalid_ign));
}

TEST_F(IgnitionSR22AdapterTest, onIgnitionChanged_same_ignition_status_test)
{
    EXPECT_CALL(mListener, onIgnStatusChanged(true)).Times(1);

    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::RUN);
    mIgnitionHandler.onIgnitionChanged(EIgnitionSR22::RUN);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
