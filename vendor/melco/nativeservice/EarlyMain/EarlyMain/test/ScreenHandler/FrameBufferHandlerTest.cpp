/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FrameBufferHandler.h"
#include "IDrmDeviceMock.h"

#include <Macros.h>
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <sys/mman.h>

#define PITCH 123
#define SIZE 234
#define HANDLE 345

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace ::testing;

class FrameBufferHandlerTest : public ::testing::Test {
public:
    FrameBufferHandlerTest()
        : mFrameBufferHandler(mIDrmDeviceMock)
    {
    }

protected:
    NiceMock<IDrmDeviceMock> mIDrmDeviceMock;
    FrameBufferHandler mFrameBufferHandler;
};

TEST_F(FrameBufferHandlerTest, allocateDrmBuffer_success_test)
{
    drm_mode_create_dumb createDumbArg;
    createDumbArg.size = 123; /*random value*/
    drm_mode_map_dumb mapDumbArg;
    mapDumbArg.offset = 234;        /*random value*/
    auto memoryPtr = (void*)345567; /*random value*/
    auto pointerToFile = nullptr;
    EXPECT_CALL(mIDrmDeviceMock, drmMmap(pointerToFile, createDumbArg.size, PROT_READ | PROT_WRITE,
                                         MAP_SHARED, mapDumbArg.offset))
        .WillOnce(Return(memoryPtr));
    auto returnValue = mFrameBufferHandler.allocateDrmBuffer(createDumbArg, mapDumbArg);
    EXPECT_EQ(returnValue, memoryPtr);
}

TEST_F(FrameBufferHandlerTest, allocateDrmBuffer_failed_test)
{
    drm_mode_create_dumb createDumbArg;
    createDumbArg.size = 123; /*random value*/
    drm_mode_map_dumb mapDumbArg;
    mapDumbArg.offset = 234; /*random value*/
    auto pointerToFile = nullptr;
    EXPECT_CALL(mIDrmDeviceMock, drmMmap(pointerToFile, createDumbArg.size, PROT_READ | PROT_WRITE,
                                         MAP_SHARED, mapDumbArg.offset))
        .WillOnce(Return(MAP_FAILED));
    auto returnValue = mFrameBufferHandler.allocateDrmBuffer(createDumbArg, mapDumbArg);
    EXPECT_EQ(returnValue, nullptr);
}

TEST_F(FrameBufferHandlerTest, createDumb_success_test)
{
    uint32_t width = 1234;  /*random value*/
    uint32_t height = 2345; /*random value*/
    constexpr auto SUCCESS_VALUE = 0;
    EXPECT_CALL(mIDrmDeviceMock, drmIoctl(DRM_IOCTL_MODE_CREATE_DUMB, _))
        .WillOnce(Return(SUCCESS_VALUE));
    auto createdDumb = mFrameBufferHandler.createDumb(width, height);
    constexpr uint32_t BPP = 24; /*bits per pixel*/
    EXPECT_EQ(createdDumb.bpp, BPP);
    EXPECT_EQ(createdDumb.width, width);
    EXPECT_EQ(createdDumb.height, height);
}

TEST_F(FrameBufferHandlerTest, createDumb_fail_test)
{
    uint32_t width = 1234;  /*random value*/
    uint32_t height = 2345; /*random value*/
    drm_mode_create_dumb testCreatedDumb;
    memset(&testCreatedDumb, 0, sizeof(testCreatedDumb));
    constexpr auto ERROR_VALUE = -1;
    EXPECT_CALL(mIDrmDeviceMock, drmIoctl(DRM_IOCTL_MODE_CREATE_DUMB, _))
        .WillOnce(Return(ERROR_VALUE));
    auto createdDumb = mFrameBufferHandler.createDumb(width, height);
    EXPECT_EQ(createdDumb.height, testCreatedDumb.height);
    EXPECT_EQ(createdDumb.width, testCreatedDumb.width);
    EXPECT_EQ(createdDumb.bpp, testCreatedDumb.bpp);
    EXPECT_EQ(createdDumb.flags, testCreatedDumb.flags);
    EXPECT_EQ(createdDumb.handle, testCreatedDumb.handle);
    EXPECT_EQ(createdDumb.pitch, testCreatedDumb.pitch);
    EXPECT_EQ(createdDumb.size, testCreatedDumb.size);
}

TEST_F(FrameBufferHandlerTest, mapDumb_success_test)
{
    uint32_t handle = 1234; /*random value*/
    constexpr auto SUCCESS_VALUE = 0;
    EXPECT_CALL(mIDrmDeviceMock, drmIoctl(DRM_IOCTL_MODE_MAP_DUMB, _))
        .WillOnce(Return(SUCCESS_VALUE));
    auto createdMapDumb = mFrameBufferHandler.mapDumb(handle);
    EXPECT_EQ(createdMapDumb.handle, handle);
}

TEST_F(FrameBufferHandlerTest, mapDumb_fail_test)
{
    auto handle = 2345; /*random value*/
    drm_mode_map_dumb testCreatedMapDumb;
    memset(&testCreatedMapDumb, 0, sizeof(testCreatedMapDumb));
    constexpr auto ERROR_VALUE = -1;
    EXPECT_CALL(mIDrmDeviceMock, drmIoctl(DRM_IOCTL_MODE_MAP_DUMB, _))
        .WillOnce(Return(ERROR_VALUE));
    auto createdMapDumb = mFrameBufferHandler.mapDumb(handle);
    EXPECT_EQ(createdMapDumb.handle, testCreatedMapDumb.handle);
    EXPECT_EQ(createdMapDumb.pad, testCreatedMapDumb.pad);
    EXPECT_EQ(createdMapDumb.offset, testCreatedMapDumb.offset);
}

TEST_F(FrameBufferHandlerTest, modesetCreateFB_success_test)
{
    FrameBuffer buffer;
    buffer.width = 1234;
    buffer.height = 2345;
    constexpr uint32_t BITS_PER_PIXEL = 24;
    constexpr uint32_t DEPTH = 24;
    constexpr int SUCCESS_VALUE = 0;
    EXPECT_CALL(mIDrmDeviceMock, drmIoctl(DRM_IOCTL_MODE_CREATE_DUMB, _))
        .WillOnce(DoAll(Invoke([]([[maybe_unused]] unsigned int unusedVar, void* secondVar) {
                            auto createArgPtr = (drm_mode_create_dumb*)secondVar;
                            createArgPtr->pitch = PITCH;   /*rand value*/
                            createArgPtr->size = SIZE;     /*rand value*/
                            createArgPtr->handle = HANDLE; /*rand value*/
                        }),
                        Return(SUCCESS_VALUE)));
    EXPECT_CALL(mIDrmDeviceMock,
                drmModeAddFB(buffer.width, buffer.height, DEPTH, BITS_PER_PIXEL, PITCH, HANDLE, _))
        .WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmIoctl(DRM_IOCTL_MODE_MAP_DUMB, _))
        .WillOnce(Return(SUCCESS_VALUE));
    constexpr auto POINTER_TO_FILE = nullptr;
    constexpr auto MAP_BUMB_OFFSET = 0;
    void* memoryPtr = malloc(SIZE);
    EXPECT_CALL(mIDrmDeviceMock,
                drmMmap(POINTER_TO_FILE, SIZE, PROT_READ | PROT_WRITE, MAP_SHARED, MAP_BUMB_OFFSET))
        .WillOnce(Return(memoryPtr));
    int resultOfOperation = mFrameBufferHandler.modesetCreateFB(&buffer);
    EXPECT_EQ(resultOfOperation, SUCCESS_VALUE);
    for (int offset = 0; offset < SIZE; ++offset) {
        EXPECT_EQ(buffer.map[offset], 0);
    }
    free(memoryPtr);
}

TEST_F(FrameBufferHandlerTest, modesetCreateFB_fail_test)
{
    FrameBuffer buffer;
    buffer.width = 1234;
    buffer.height = 2345;
    constexpr uint32_t BITS_PER_PIXEL = 24;
    constexpr uint32_t DEPTH = 24;
    constexpr uint32_t SUCCESS_VALUE = 0;
    EXPECT_CALL(mIDrmDeviceMock, drmIoctl(DRM_IOCTL_MODE_CREATE_DUMB, _))
        .WillOnce(DoAll(Invoke([]([[maybe_unused]] unsigned int unusedVar, void* secondVar) {
                            auto createArgPtr = (drm_mode_create_dumb*)secondVar;
                            createArgPtr->pitch = PITCH;
                            createArgPtr->handle = HANDLE;
                        }),
                        Return(SUCCESS_VALUE)));
    constexpr int FAIL_VALUE = -1;
    EXPECT_CALL(mIDrmDeviceMock,
                drmModeAddFB(buffer.width, buffer.height, DEPTH, BITS_PER_PIXEL, PITCH, HANDLE, _))
        .WillOnce(Return(FAIL_VALUE));
    int resultOfOperation = mFrameBufferHandler.modesetCreateFB(&buffer);
    EXPECT_EQ(resultOfOperation, FAIL_VALUE);
}

TEST_F(FrameBufferHandlerTest, modesetCreateFB_fail_test_cannot_allocate_drm_buffer)
{
    FrameBuffer buffer;
    buffer.width = 1234;
    buffer.height = 2345;
    constexpr int SUCCESS_VALUE = 0;
    constexpr int FAIL_VALUE = -1;

    EXPECT_CALL(mIDrmDeviceMock, drmIoctl(DRM_IOCTL_MODE_CREATE_DUMB, _))
        .WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeAddFB(_, _, _, _, _, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmIoctl(DRM_IOCTL_MODE_MAP_DUMB, _))
        .WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmMmap(_, _, _, _, _)).WillOnce(Return(MAP_FAILED));

    EXPECT_EQ(mFrameBufferHandler.modesetCreateFB(&buffer), FAIL_VALUE);
}

TEST_F(FrameBufferHandlerTest, modesetDestroyFB_success_test)
{
    FrameBuffer buffer;
    buffer.map = (uint8_t*)45674567; /*random value*/
    buffer.size = 1346;              /*random value*/
    buffer.fb = 321;                 /*random value*/
    EXPECT_CALL(mIDrmDeviceMock, drmUnmap(buffer.map, buffer.size));
    EXPECT_CALL(mIDrmDeviceMock, drmModeRmFB(buffer.fb));
    EXPECT_CALL(mIDrmDeviceMock, drmIoctl(DRM_IOCTL_MODE_DESTROY_DUMB, _));
    mFrameBufferHandler.modesetDestroyFB(&buffer);
}

TEST_F(FrameBufferHandlerTest, modesetDestroyFB_fail_test)
{
    /*Nothing to expect as map = nullptr. Just for code coverage.*/
    FrameBuffer buffer;
    buffer.map = nullptr;
    mFrameBufferHandler.modesetDestroyFB(&buffer);
}

TEST_F(FrameBufferHandlerTest, trigger_all_destructors_test)
{
    std::make_unique<FrameBufferHandler>(mIDrmDeviceMock);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
