/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Base/VideoBufferHolder.h"
#include "ConfigProvider/MockIConfigProvider.h"
#include "DRM/MockIDRMUnit.h"
#include "QCarCam/MockIQCarCamUnit.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

using ::testing::_;
using ::testing::NotNull;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace com::mitsubishielectric::ahu::earlycamera {

namespace {
const Resolution16_t CAMERA_RESOLUTION{800, 600};
const ClippingRect CLIPPING{1, 2, 3, 4};
const ClippingRect DISPLAY_ADJ{5, 6, 7, 8};

qcarcam_color_fmt_t COLOR_FORMAT = QCARCAM_FMT_UYVY_8;

}  // namespace

class VideoBufferHolderTest : public ::testing::Test {
public:
    VideoBufferHolderTest()
        : mMockIDRMUnit{std::make_shared<MockIDRMUnit>()}
        , mMockIQCarCamUnit{std::make_shared<MockIQCarCamUnit>()}
        , mMockIConfigProvider{std::make_shared<MockIConfigProvider>()}

    {
    }

    void SetUp() override
    {
        ASSERT_NE(mMockIDRMUnit, nullptr);
        ASSERT_NE(mMockIQCarCamUnit, nullptr);
        ASSERT_NE(mMockIConfigProvider, nullptr);
    }

protected:
    std::shared_ptr<MockIDRMUnit> mMockIDRMUnit;
    std::shared_ptr<MockIQCarCamUnit> mMockIQCarCamUnit;
    std::shared_ptr<MockIConfigProvider> mMockIConfigProvider;
};

TEST_F(VideoBufferHolderTest, InitializeAndClearVideoBuffers)
{
    VideoBufferHolder holder(mMockIDRMUnit, mMockIQCarCamUnit, mMockIConfigProvider);

    EXPECT_CALL(*mMockIConfigProvider, getClipping()).WillOnce(Return(CLIPPING));
    EXPECT_CALL(*mMockIConfigProvider, getDisplayAdj()).WillOnce(Return(DISPLAY_ADJ));

    EXPECT_CALL(*mMockIQCarCamUnit, getInitBuffersInfo(_, _))
        .WillOnce(DoAll(SetArgReferee<0>(CAMERA_RESOLUTION), SetArgReferee<1>(COLOR_FORMAT),
                        Return(true)));

    EXPECT_CALL(*mMockIDRMUnit, initVideoBuffers(_, _, CLIPPING, DISPLAY_ADJ, _))
        .WillOnce(Return(true));

    EXPECT_CALL(*mMockIQCarCamUnit, setBuffersInfo(_)).WillOnce(Return(true));

    holder.initializeVideoBuffers();

    holder.clearVideoBuffers();

    EXPECT_FALSE(holder.provideVideoBuffers());
}

TEST_F(VideoBufferHolderTest, InitializeVideoBuffers_noProvider)
{
    std::shared_ptr<MockIConfigProvider> empty;

    VideoBufferHolder holder(mMockIDRMUnit, mMockIQCarCamUnit, empty);

    EXPECT_CALL(*mMockIQCarCamUnit, getInitBuffersInfo(_, _)).Times(0);

    EXPECT_CALL(*mMockIDRMUnit, initVideoBuffers(_, _, _, _, _)).Times(0);

    EXPECT_FALSE(holder.initializeVideoBuffers());
}

TEST_F(VideoBufferHolderTest, initializeVideoBuffers_noQCarCamUnit)
{
    std::shared_ptr<MockIQCarCamUnit> empty;

    VideoBufferHolder holder(mMockIDRMUnit, empty, mMockIConfigProvider);

    EXPECT_CALL(*mMockIQCarCamUnit, getInitBuffersInfo(_, _)).Times(0);

    EXPECT_CALL(*mMockIDRMUnit, initVideoBuffers(_, _, _, _, _)).Times(0);

    EXPECT_FALSE(holder.initializeVideoBuffers());
}

TEST_F(VideoBufferHolderTest, initializeVideoBuffers_noDRMUnit)
{
    std::shared_ptr<MockIDRMUnit> empty;

    VideoBufferHolder holder(empty, mMockIQCarCamUnit, mMockIConfigProvider);

    EXPECT_CALL(*mMockIQCarCamUnit, getInitBuffersInfo(_, _)).Times(0);

    EXPECT_CALL(*mMockIDRMUnit, initVideoBuffers(_, _, _, _, _)).Times(0);

    EXPECT_FALSE(holder.initializeVideoBuffers());
}

TEST_F(VideoBufferHolderTest, initializeVideoBuffers_no_init)
{
    VideoBufferHolder holder(mMockIDRMUnit, mMockIQCarCamUnit, mMockIConfigProvider);

    EXPECT_FALSE(holder.provideVideoBuffers());
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
