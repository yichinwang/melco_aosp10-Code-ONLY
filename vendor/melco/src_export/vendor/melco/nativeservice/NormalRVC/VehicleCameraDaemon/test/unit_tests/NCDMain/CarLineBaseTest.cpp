/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NCDMain/CarLineBase.h"
#include "NCDMain/INCD.h"
#include "NCDMain/NCDFacade.h"
#include "NCDMain/NCDFacadeBuilder.h"

#include "Base/FileWrapper/MockFileWrapperFactory.h"
#include <gtest/gtest.h>
#include <memory>

namespace com::mitsubishielectric::ahu::normalrvc {

class CarLineBaseTest : public ::testing::TestWithParam<CarlineType> {
protected:
    std::unique_ptr<NCDFacadeBuilder> mNCDFacadeBuilder = std::make_unique<NCDFacadeBuilder>();
    std::unique_ptr<INCD> mFacade;
};

TEST_P(CarLineBaseTest, facadeNotNull)
{
    mFacade = mNCDFacadeBuilder->build(GetParam(), *getMockFileWrapperFactory());
    ASSERT_NE(mFacade, nullptr);
}

INSTANTIATE_TEST_CASE_P(Carline,
                        CarLineBaseTest,
                        testing::Values(CarlineType::CL_D2,
                                        CarlineType::CL_DD,
                                        CarlineType::CL_DF,
                                        CarlineType::CL_DJ,
                                        CarlineType::CL_DP,
                                        CarlineType::CL_DT25,
                                        CarlineType::CL_DT,
                                        CarlineType::CL_DS,
                                        CarlineType::CL_RU));
}  // namespace com::mitsubishielectric::ahu::normalrvc