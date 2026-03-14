/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "C2D2/C2D2FunctionMockHolder.h"

#include "DRM/Renderer/c2d/C2DYUVSurface.h"
#include "DRM/helpers/ColorFormats/QCarCamColorFormatInfo.h"

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgPointee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

const Resolution16_t CAMERA_RESOLUTION(1024, 768);
const QCarCamColorFormatInfo mQCarCamColorFormat{QCARCAM_FMT_UYVY_8};

class C2DYUVSurfaceTest : public ::testing::Test {
public:
    C2DYUVSurfaceTest()
        : mDummyBuffer(0, 1, nullptr, mQCarCamColorFormat.copy(), CAMERA_RESOLUTION)
    {
    }

protected:
    C2D2FunctionMockHolder mC2D2MockHolder;

    uint32 mDummyNumber = 15;
    uint32* mDummyPointer = &mDummyNumber;

    IonBufferMemObject mDummyBuffer;
};

TEST_F(C2DYUVSurfaceTest, operations_order)
{
    C2DYUVSurface surface;

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dMapAddr(_, _, _, _, _, _))
        .WillOnce(DoAll(SetArgPointee<5>(mDummyPointer), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _))
        .WillOnce(DoAll(SetArgPointee<0>(mDummyNumber), Return(C2D_STATUS_OK)));

    EXPECT_FALSE(surface.update(mDummyBuffer, C2D_COLOR_FORMAT_422_UYVY));

    EXPECT_TRUE(surface.create(mDummyBuffer, C2D_COLOR_FORMAT_422_UYVY));
    EXPECT_FALSE(surface.create(mDummyBuffer, C2D_COLOR_FORMAT_422_UYVY));

    EXPECT_EQ(mDummyNumber, surface.getSurfaceId());
    EXPECT_TRUE(surface.isSurfaceCreated());

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUpdateSurface(mDummyNumber, _, _, _))
        .WillOnce(Return(C2D_STATUS_OK));
    EXPECT_TRUE(surface.update(mDummyBuffer, C2D_COLOR_FORMAT_422_UYVY));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUpdateSurface(mDummyNumber, _, _, _))
        .WillOnce(Return(C2D_STATUS_TIMEOUT));
    EXPECT_FALSE(surface.update(mDummyBuffer, C2D_COLOR_FORMAT_422_UYVY));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mDummyNumber));
    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer));

    surface.free();
    surface.free();
}

TEST_F(C2DYUVSurfaceTest, surface_not_created)
{
    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mDummyNumber)).Times(0);
    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer)).Times(0);

    std::unique_ptr<C2DSurfaceBase<C2D_YUV_FORMAT>> surface = std::make_unique<C2DYUVSurface>();

    EXPECT_EQ(0u, surface->getSurfaceId());
    EXPECT_FALSE(surface->isSurfaceCreated());

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUpdateSurface(_, _, _, _)).Times(0);
    EXPECT_FALSE(surface->update(mDummyBuffer, C2D_COLOR_FORMAT_422_UYVY));
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
