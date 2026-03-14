/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_CHMSL_Disable_Camera_Icon_REF_20074.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_CHMSL_Disable_Camera_Icon_REF_20074_TEST : public testing::TestWithParam<EIgnitionSR22> {
protected:
    void SetUp() override { mDeactivateCameraIcon.setUpIgnition(GetParam()); }

    void TearDown() override { mDeactivateCameraIcon.stopSequence(); }

    HDCC_CHMSL_Disable_Camera_Icon_REF_20074 mDeactivateCameraIcon;
};

TEST_P(HDCC_CHMSL_Disable_Camera_Icon_REF_20074_TEST, test_MANUAL)
{
    mDeactivateCameraIcon.setUpTransmission(ETransmissionEquipped::MANUAL);
    mDeactivateCameraIcon.setUpSequence();
}

TEST_P(HDCC_CHMSL_Disable_Camera_Icon_REF_20074_TEST, test_AUTOMATIC)
{
    mDeactivateCameraIcon.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mDeactivateCameraIcon.setUpSequence();
}

INSTANTIATE_TEST_CASE_P(HDCC_CHMSL_Disable_Camera_Icon,
                        HDCC_CHMSL_Disable_Camera_Icon_REF_20074_TEST,
                        testing::Values(EIgnitionSR22::OFF_ACC,
                                        EIgnitionSR22::SNA,
                                        EIgnitionSR22::START,
                                        EIgnitionSR22::IGN_LK));
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
