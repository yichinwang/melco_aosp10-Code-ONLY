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
using ::testing::Return;
using ::testing::SetArgReferee;

namespace com::mitsubishielectric::ahu::earlycamera {

namespace {
const struct Resolution16_s DUMMY_CAMERA_RESOLUTION {
    800, 600
};
const int BUFFERS_NUM = 3;
}  // namespace

class VideoBuffersInfoTest : public ::testing::Test {
public:
    VideoBuffersInfoTest() {}

protected:
};

TEST_F(VideoBuffersInfoTest, test_UYVY_8_calculations)
{
    VideoBuffersInfo videoBuffersInfo(DUMMY_CAMERA_RESOLUTION, QCARCAM_FMT_UYVY_8);

    EXPECT_EQ(videoBuffersInfo.getColorFormat(), QCARCAM_FMT_UYVY_8);
    EXPECT_EQ(videoBuffersInfo.getHeight(), DUMMY_CAMERA_RESOLUTION.height);
    EXPECT_EQ(videoBuffersInfo.getWidth(), DUMMY_CAMERA_RESOLUTION.width);
    size_t stride = videoBuffersInfo.getCalculatedStride();
    EXPECT_EQ(stride, 2 * DUMMY_CAMERA_RESOLUTION.width);
    EXPECT_EQ(videoBuffersInfo.getCalculatedSize(), stride * DUMMY_CAMERA_RESOLUTION.height);
}

TEST_F(VideoBuffersInfoTest, test_YUYV_8_calculations)
{
    VideoBuffersInfo videoBuffersInfo(DUMMY_CAMERA_RESOLUTION, QCARCAM_FMT_YUYV_8);

    EXPECT_EQ(videoBuffersInfo.getColorFormat(), QCARCAM_FMT_YUYV_8);
    EXPECT_EQ(videoBuffersInfo.getHeight(), DUMMY_CAMERA_RESOLUTION.height);
    EXPECT_EQ(videoBuffersInfo.getWidth(), DUMMY_CAMERA_RESOLUTION.width);
    size_t stride = videoBuffersInfo.getCalculatedStride();
    EXPECT_EQ(stride, 2 * DUMMY_CAMERA_RESOLUTION.width);
    EXPECT_EQ(videoBuffersInfo.getCalculatedSize(), stride * DUMMY_CAMERA_RESOLUTION.height);
}

TEST_F(VideoBuffersInfoTest, test_unsupported_color)
{
    VideoBuffersInfo videoBuffersInfo(DUMMY_CAMERA_RESOLUTION, QCARCAM_FMT_MIPIRAW_8);

    EXPECT_EQ(videoBuffersInfo.getColorFormat(), QCARCAM_FMT_MIPIRAW_8);
    EXPECT_EQ(videoBuffersInfo.getHeight(), DUMMY_CAMERA_RESOLUTION.height);
    EXPECT_EQ(videoBuffersInfo.getWidth(), DUMMY_CAMERA_RESOLUTION.width);

    EXPECT_EQ(videoBuffersInfo.getCalculatedStride(), 0);
    EXPECT_EQ(videoBuffersInfo.getCalculatedSize(), 0);
}

TEST_F(VideoBuffersInfoTest, test_buffers)
{
    VideoBuffersInfo videoBuffersInfo(DUMMY_CAMERA_RESOLUTION, QCARCAM_FMT_UYVY_8);

    for (int i = 1; i <= BUFFERS_NUM; i++) {
        videoBuffersInfo.addBuffer(1);
    }
    std::vector<VideoBuffer> buffers = videoBuffersInfo.getBuffers();

    EXPECT_EQ(buffers.size(), BUFFERS_NUM);

    int idx = 1;
    for (auto buffer : buffers) {
        EXPECT_EQ(buffer.getSize(), videoBuffersInfo.getCalculatedSize());
        EXPECT_EQ(buffer.getStride(), videoBuffersInfo.getCalculatedStride());
        EXPECT_EQ(buffer.getFD(), idx);
    }
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
