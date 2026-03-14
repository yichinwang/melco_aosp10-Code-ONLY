/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode/DefaultCurrentConfig/DefaultCameraClippingProvider.h"
#include "EngineeringMode/DefaultCurrentConfig/CameraClippingDetectionConstants.h"
#include "MeDevinfo/MockIMeDevInfoReader.h"

#include "Utils/Matchers.h"
#include "Utils/Randomizer.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using matchers::IsBetween;
using testing::Return;

class DefaultCameraClippingProviderTest : public testing::Test {
protected:
    std::shared_ptr<MockIMeDevInfoReader<CameraSubpartitionData>> mDevInfoReader;

    std::unique_ptr<DefaultCameraClippingProvider> mCameraClipping;

    void SetUp() override
    {
        mDevInfoReader = std::make_shared<MockIMeDevInfoReader<CameraSubpartitionData>>();

        mCameraClipping = std::make_unique<DefaultCameraClippingProvider>(
            CarlineType::CL_WL, CamType::CT_DRVC, mDevInfoReader);
    }
};

TEST_F(DefaultCameraClippingProviderTest, Positive_LowRes)
{
    CameraSubpartitionData data = {"svc none none none 1024 768 0 0 2 1 100 100 100 100"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = mCameraClipping->getCameraClipping();

    using namespace clipping_ranges::low_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, Positive_HighRes)
{
    CameraSubpartitionData data = {"svc none none none 1024 768 0 0 2 1 350 350 500 500"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = mCameraClipping->getCameraClipping();

    using namespace clipping_ranges::high_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineDT25_Positive_MidRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_DT25, CamType::CT_DRVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {
        "drvc aux none none aux none none 1024 768 0 0 2 1 350 350 500 500"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::mid_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineDT_Positive_MidRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_DT, CamType::CT_DRVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {
        "drvc aux none none aux none none 1024 768 0 0 2 1 350 350 500 500"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::mid_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineWL_CamTypeDrvc_Positive_HighRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_WL, CamType::CT_DRVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"drvc aux none none 1280 800 0 0 2 1 350 350 500 500"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::high_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineWL_CamTypeSvc_Positive_MidRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_WL, CamType::CT_SVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"svc none none none 1024 768 0 0 2 1 350 350 500 500"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::mid_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineD2_CamTypeArvc_Positive_LowRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_D2, CamType::CT_ARVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"arvc aux none none 720 507 0 0 2 1 100 100 100 100"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::low_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineD2_CamTypeSvc_Positive_MidRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_D2, CamType::CT_SVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"svc none none none 1024 768 0 0 2 1 350 350 500 500"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::mid_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineDD_CamTypeArvc_Positive_LowRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_DD, CamType::CT_ARVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"arvc aux none none 720 507 0 0 2 1 100 100 100 100"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::low_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineDD_CamTypeSvc_Positive_MidRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_DD, CamType::CT_SVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"svc none none none 1024 768 0 0 2 1 350 350 500 500"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::mid_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineDF_CamTypeArvc_Positive_LowRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_DF, CamType::CT_ARVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"arvc aux none none 720 507 0 0 2 1 100 100 100 100"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::low_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineDF_CamTypeSvc_Positive_MidRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_DF, CamType::CT_SVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"svc none none none 1024 768 0 0 2 1 350 350 500 500"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::mid_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineDP_CamTypeArvc_Positive_LowRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_DP, CamType::CT_ARVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"arvc aux none none 720 507 0 0 2 1 100 100 100 100"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::low_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineDP_CamTypeSvc_Positive_MidRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_DP, CamType::CT_SVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"svc none none none 1024 768 0 0 2 1 350 350 500 500"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::mid_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineDJ_CamTypeArvc_Positive_LowRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_DJ, CamType::CT_ARVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"arvc aux none none 720 507 0 0 2 1 100 100 100 100"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::low_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, CarlineDJ_CamTypeSvc_Positive_MidRes)
{
    std::unique_ptr<DefaultCameraClippingProvider> clippingProvider =
        std::make_unique<DefaultCameraClippingProvider>(CarlineType::CL_DJ, CamType::CT_SVC,
                                                        mDevInfoReader);
    CameraSubpartitionData data = {"svc none none none 1024 768 0 0 2 1 350 350 500 500"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = clippingProvider->getCameraClipping();

    using namespace clipping_ranges::mid_res;
    EXPECT_THAT(clipping.top, IsBetween(TOP_FROM, TOP_TO));
    EXPECT_THAT(clipping.bottom, IsBetween(BOTTOM_FROM, BOTTOM_TO));
    EXPECT_THAT(clipping.left, IsBetween(LEFT_FROM, LEFT_TO));
    EXPECT_THAT(clipping.right, IsBetween(RIGHT_FROM, RIGHT_TO));
    EXPECT_FALSE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, Negative_LowRes_OutOfRange)
{
    CameraSubpartitionData data = {"svc none none none 1024 768 0 0 2 1 -1 508 -2 800"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = mCameraClipping->getCameraClipping();

    EXPECT_EQ(clipping.top, 0);
    EXPECT_EQ(clipping.bottom, 0);
    EXPECT_EQ(clipping.left, 0);
    EXPECT_EQ(clipping.right, 0);
    EXPECT_TRUE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, Negative_HighRes_OutOfRange)
{
    CameraSubpartitionData data = {"svc none none none 1024 768 0 0 2 1 -1 721 -2 1281"};

    EXPECT_CALL(*mDevInfoReader, getSubpartitionData()).WillOnce(Return(data));

    NCDRect clipping = mCameraClipping->getCameraClipping();

    EXPECT_EQ(clipping.top, 0);
    EXPECT_EQ(clipping.bottom, 0);
    EXPECT_EQ(clipping.left, 0);
    EXPECT_EQ(clipping.right, 0);
    EXPECT_TRUE(clipping.isDefault());
}

TEST_F(DefaultCameraClippingProviderTest, Positive_HighResolution)
{
    using namespace clipping_ranges::high_res;

    Randomizer rand;

    NCDRect clipping{rand(TOP_FROM, TOP_TO), rand(BOTTOM_FROM, BOTTOM_TO), rand(LEFT_FROM, LEFT_TO),
                     rand(RIGHT_FROM, RIGHT_TO)};
    EXPECT_TRUE(mCameraClipping->checkClippingRange(clipping));
}

TEST_F(DefaultCameraClippingProviderTest, Negative_HighResolution)
{
    using namespace clipping_ranges::high_res;

    NCDRect clipping{TOP_FROM - 1, BOTTOM_FROM - 1, LEFT_FROM - 1, RIGHT_FROM - 1};
    EXPECT_FALSE(mCameraClipping->checkClippingRange(clipping));
}

TEST_F(DefaultCameraClippingProviderTest, Negative_WrongCarline)
{
    using namespace clipping_ranges::low_res;

    mCameraClipping = std::make_unique<DefaultCameraClippingProvider>(
        static_cast<CarlineType>(100500), CamType::CT_DRVC, mDevInfoReader);

    Randomizer rand;

    NCDRect clipping{rand(TOP_FROM, TOP_TO), rand(BOTTOM_FROM, BOTTOM_TO), rand(LEFT_FROM, LEFT_TO),
                     rand(RIGHT_FROM, RIGHT_TO)};
    EXPECT_FALSE(mCameraClipping->checkClippingRange(clipping));
}

TEST_F(DefaultCameraClippingProviderTest, Positive_ResolutionAccordance)
{
    NCDRect clipping{10, 10, 10, 10};
    Resolution resolution{1000, 1000};

    EXPECT_TRUE(mCameraClipping->checkAccordanceToResolution(clipping, resolution));
}

TEST_F(DefaultCameraClippingProviderTest, Negative_ResolutionAccordance_EqualsResolution)
{
    NCDRect clipping{10, 10, 10, 10};
    Resolution resolution{20, 20};

    EXPECT_FALSE(mCameraClipping->checkAccordanceToResolution(clipping, resolution));
}

TEST_F(DefaultCameraClippingProviderTest, Negative_ResolutionAccordance_GreaterThanResolution)
{
    NCDRect clipping{11, 11, 11, 11};
    Resolution resolution{20, 20};

    EXPECT_FALSE(mCameraClipping->checkAccordanceToResolution(clipping, resolution));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
