/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Common/EarlyCameraSetup.h"
#include "StartUpSequence_REF_17763.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class StartUpSequence_REF_17763_Test : public ::testing::TestWithParam<EarlyCameraSetup> {
};

INSTANTIATE_TEST_CASE_P(StartUp,
                        StartUpSequence_REF_17763_Test,
                        testing::Values(ARVC_SETUP, DRVC_SETUP, SVC_SETUP, FFC_SETUP));

TEST_P(StartUpSequence_REF_17763_Test, EarlyCameraStartUp)
{
    StartUpSequence_REF_17763 startUpSequence;
    startUpSequence.setUpSequence(GetParam());
    startUpSequence.startEarlyCamera();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
