/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "NCDMain/CarLineBase.h"

#include "HDCC_TRSC_CVPM_NCD_Notify_SVC_Guideline_when_wake_up_can_REF_18567.h"

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_CVPM_NCD_Notify_SVC_Guideline_when_wake_up_can_REF_18567_TEST
    : public ::testing::TestWithParam<vehiclepwrmgr::common::EVpdState> {
protected:
    HDCC_TRSC_CVPM_NCD_Notify_SVC_Guideline_when_wake_up_can_REF_18567 mSettings;
};

INSTANTIATE_TEST_CASE_P(PowerType,
                        HDCC_TRSC_CVPM_NCD_Notify_SVC_Guideline_when_wake_up_can_REF_18567_TEST,
                        testing::Values(vehiclepwrmgr::common::EVpdState::APP_START_COLDBOOT,
                                        vehiclepwrmgr::common::EVpdState::APP_RESUME,
                                        vehiclepwrmgr::common::EVpdState::APP_RESTART,
                                        vehiclepwrmgr::common::EVpdState::APP_STOP));

TEST_P(HDCC_TRSC_CVPM_NCD_Notify_SVC_Guideline_when_wake_up_can_REF_18567_TEST, test)
{
    mSettings.setPowerManagerState(GetParam());
    mSettings.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
