/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Shutdown/ShutdownSequence_REF_17764.h"
#include <gtest/gtest.h>

#include "EventProcessor/EventProcessorUnit.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class ShutdownSequence_REF_17764_Test : public ::testing::TestWithParam<EarlyCameraSetup> {
protected:
    std::chrono::time_point<std::chrono::system_clock> mStartSequencePoint;
    std::chrono::time_point<std::chrono::system_clock> mFinishSequencePoint;

    int getMeasuredTime()
    {
        auto millis = std::chrono::duration_cast<std::chrono::milliseconds>(mFinishSequencePoint -
                                                                            mStartSequencePoint)
                          .count();
        return millis;
    }
};

INSTANTIATE_TEST_CASE_P(Shutdown,
                        ShutdownSequence_REF_17764_Test,
                        testing::Values(ARVC_SETUP, DRVC_SETUP, SVC_SETUP, FFC_SETUP));

TEST_P(ShutdownSequence_REF_17764_Test, EarlyCameraShutdownOnTerminate)
{
    ShutdownSequence_REF_17764 shutdownSequence;
    mStartSequencePoint = std::chrono::system_clock::now();
    shutdownSequence.expectTerminate();
    shutdownSequence.setUpSequence(GetParam());
    mFinishSequencePoint = std::chrono::system_clock::now();
    EXPECT_FALSE(getMeasuredTime() > ANSWER_TIMEOUT_MS);
}

TEST_P(ShutdownSequence_REF_17764_Test, EarlyCameraShutdownAfter10sec)
{
    ShutdownSequence_REF_17764 shutdownSequence;

    mStartSequencePoint = std::chrono::system_clock::now();
    // Nothing to expect, no one event should not come within 10sec to shutdown EarlyCamera
    shutdownSequence.setUpSequence(GetParam());
    mFinishSequencePoint = std::chrono::system_clock::now();
    EXPECT_TRUE(getMeasuredTime() > ANSWER_TIMEOUT_MS);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
