/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_Enter_Chattering_Mode_Automatic_Transmission_REF_16336.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_DRVC_Enter_Chattering_Mode_Automatic_Transmission_REF_16336_TEST
    : public ::testing::TestWithParam<EShiftLeverPositionSR22> {
protected:
    HDCC_DRVC_Enter_Chattering_Mode_Automatic_Transmission_REF_16336 mEnterChatteringMode;
};

INSTANTIATE_TEST_CASE_P(LeverPosition,
                        HDCC_DRVC_Enter_Chattering_Mode_Automatic_Transmission_REF_16336_TEST,
                        testing::Values(EShiftLeverPositionSR22::REVERSE,
                                        EShiftLeverPositionSR22::SNA,
                                        EShiftLeverPositionSR22::PARK,
                                        EShiftLeverPositionSR22::DRIVE,
                                        EShiftLeverPositionSR22::NEUTRAL,
                                        EShiftLeverPositionSR22::NOT_R));

TEST_P(HDCC_DRVC_Enter_Chattering_Mode_Automatic_Transmission_REF_16336_TEST, test)
{
    mEnterChatteringMode.setUpLeverPosition(GetParam());
    mEnterChatteringMode.setUpSequence();
    mEnterChatteringMode.startSequence();
    mEnterChatteringMode.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com