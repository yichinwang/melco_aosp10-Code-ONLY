/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <drm_fourcc.h>
#include <gtest/gtest.h>

#include "C2D2/C2D2FunctionMockHolder.h"

#include "DRM/Renderer/c2d/C2DRGBSurface.h"
#include "DRM/helpers/ColorFormats/DRMColorFormatInfo.h"

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgPointee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

const Resolution16_t CAMERA_RESOLUTION(1024, 768);
const DRMColorFormatInfo mDRMColorFormat{DRM_FORMAT_ABGR8888};

class C2DRGBSurfaceTest : public ::testing::Test {
public:
    C2DRGBSurfaceTest()
        : mDummyBuffer(0, 1, nullptr, mDRMColorFormat.copy(), CAMERA_RESOLUTION)
    {
    }

protected:
    C2D2FunctionMockHolder mC2D2MockHolder;

    uint32 mDummyNumber = 15;
    uint32* mDummyPointer = &mDummyNumber;

    IonBufferMemObject mDummyBuffer;
};

TEST_F(C2DRGBSurfaceTest, operations_order)
{
    C2DRGBSurface surface;

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dMapAddr(_, _, _, _, _, _))
        .WillOnce(DoAll(SetArgPointee<5>(mDummyPointer), Return(C2D_STATUS_OK)));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dCreateSurface(_, _, _, _))
        .WillOnce(DoAll(SetArgPointee<0>(mDummyNumber), Return(C2D_STATUS_OK)));

    EXPECT_FALSE(surface.update(mDummyBuffer, C2D_COLOR_FORMAT_8888_RGBA));

    EXPECT_TRUE(surface.create(mDummyBuffer, C2D_COLOR_FORMAT_8888_RGBA));
    EXPECT_FALSE(surface.create(mDummyBuffer, C2D_COLOR_FORMAT_8888_RGBA));

    EXPECT_EQ(mDummyNumber, surface.getSurfaceId());
    EXPECT_TRUE(surface.isSurfaceCreated());

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUpdateSurface(mDummyNumber, _, _, _))
        .WillOnce(Return(C2D_STATUS_OK));
    EXPECT_TRUE(surface.update(mDummyBuffer, C2D_COLOR_FORMAT_8888_RGBA));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUpdateSurface(mDummyNumber, _, _, _))
        .WillOnce(Return(C2D_STATUS_TIMEOUT));
    EXPECT_FALSE(surface.update(mDummyBuffer, C2D_COLOR_FORMAT_8888_RGBA));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mDummyNumber));
    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer));

    surface.free();
    surface.free();
}

TEST_F(C2DRGBSurfaceTest, surface_not_created)
{
    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mDummyNumber)).Times(0);
    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(mDummyPointer)).Times(0);

    std::unique_ptr<C2DSurfaceBase<C2D_RGB_FORMAT>> surface = std::make_unique<C2DRGBSurface>();

    EXPECT_EQ(0u, surface->getSurfaceId());
    EXPECT_FALSE(surface->isSurfaceCreated());

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUpdateSurface(_, _, _, _)).Times(0);

    EXPECT_FALSE(surface->update(mDummyBuffer, C2D_COLOR_FORMAT_8888_RGBA));
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
