/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MeDevinfo/CameraSubpartitionData.h"
#include "MeDevinfo/CameraSubpartitionReader.h"
#include "MeDevinfo/MeDevinfoConstants.h"

#include "Base/FileWrapper/MockIFileWrapper.h"
#include "Base/FileWrapper/MockIFileWrapperFactory.h"

#include <gtest/gtest.h>
#include <memory>

namespace {
std::string CAMERA_SUBPARTITION_DATA{"ffc 1024 768 0 0 2 1 0 0 0 0"};

std::string ANOTHER_SIGNATURE{"another "};
std::string ANOTHER_SUBPARTITION_DATA{"abc 123 456 0 0 2 1 0 0 0 0 0"};

std::string BIG_SIGNATURE{"qwertyuiop"};
std::string SMALL_SIGNATURE{"cam"};
std::string BAD_SUBPARTITION_DATA{"qwerty 42"};
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::ByMove;
using testing::DoAll;
using testing::Return;
using testing::SetArgReferee;

class MeDevinfoReaderTest : public testing::Test {
protected:
    void SetUp() override
    {
        CAMERA_SUBPARTITION_DATA.resize(me_devinfo::SUB_PARTITION_DATA_SIZE);
        ANOTHER_SUBPARTITION_DATA.resize(me_devinfo::SUB_PARTITION_DATA_SIZE);
    }

    std::unique_ptr<CameraSubpartitionReader> mCameraSubpartitionReader;
    std::unique_ptr<MockIFileWrapper> unMockIFileWrapper = std::make_unique<MockIFileWrapper>();
    MockIFileWrapper* mFileWrapper = unMockIFileWrapper.get();
    MockIFileWrapperFactory mFileWrapperFactory;
};

TEST_F(MeDevinfoReaderTest, ReadSuccess_FirstSubpartition)
{
    EXPECT_CALL(mFileWrapperFactory, createFileWrapper(_, EOpenMode::ReadFromFile))
        .WillOnce((Return(ByMove(std::move(unMockIFileWrapper)))));

    EXPECT_CALL(*mFileWrapper, readFile(_, _))
        .WillOnce(DoAll(SetArgReferee<0>(me_devinfo::CAMERA_SIGNATURE),
                        Return(me_devinfo::CAMERA_SIGNATURE.size())))
        .WillOnce(DoAll(SetArgReferee<0>(CAMERA_SUBPARTITION_DATA),
                        Return(CAMERA_SUBPARTITION_DATA.size())));
    EXPECT_CALL(*mFileWrapper, seekFile(0, FilePosition::Start));

    mCameraSubpartitionReader = std::make_unique<CameraSubpartitionReader>("", mFileWrapperFactory);
    CameraSubpartitionData data = mCameraSubpartitionReader->getSubpartitionData();

    EXPECT_TRUE(data.isValid());
}

TEST_F(MeDevinfoReaderTest, ReadSuccess_SecondSubpartition)
{
    EXPECT_CALL(mFileWrapperFactory, createFileWrapper(_, EOpenMode::ReadFromFile))
        .WillOnce((Return(ByMove(std::move(unMockIFileWrapper)))));

    EXPECT_CALL(*mFileWrapper, readFile(_, _))
        .WillOnce(DoAll(SetArgReferee<0>(ANOTHER_SIGNATURE), Return(ANOTHER_SIGNATURE.size())))
        .WillOnce(DoAll(SetArgReferee<0>(me_devinfo::CAMERA_SIGNATURE),
                        Return(me_devinfo::CAMERA_SIGNATURE.size())))
        .WillOnce(DoAll(SetArgReferee<0>(CAMERA_SUBPARTITION_DATA),
                        Return(CAMERA_SUBPARTITION_DATA.size())));
    EXPECT_CALL(*mFileWrapper, seekFile(me_devinfo::SUB_PARTITION_DATA_SIZE, FilePosition::Current))
        .WillOnce(Return(true));
    EXPECT_CALL(*mFileWrapper, seekFile(0, FilePosition::Start)).WillOnce(Return(true));

    mCameraSubpartitionReader = std::make_unique<CameraSubpartitionReader>("", mFileWrapperFactory);
    CameraSubpartitionData data = mCameraSubpartitionReader->getSubpartitionData();

    EXPECT_TRUE(data.isValid());
}

TEST_F(MeDevinfoReaderTest, OpenDeviceFailed)
{
    EXPECT_CALL(mFileWrapperFactory, createFileWrapper(_, EOpenMode::ReadFromFile))
        .WillOnce((Return(ByMove(nullptr))));

    mCameraSubpartitionReader = std::make_unique<CameraSubpartitionReader>("", mFileWrapperFactory);
    CameraSubpartitionData data = mCameraSubpartitionReader->getSubpartitionData();

    EXPECT_FALSE(data.isValid());
}

TEST_F(MeDevinfoReaderTest, ReadFailed_BadAnotherSubpartitionDataSize_SeekEof)
{
    EXPECT_CALL(mFileWrapperFactory, createFileWrapper(_, EOpenMode::ReadFromFile))
        .WillOnce((Return(ByMove(std::move(unMockIFileWrapper)))));

    EXPECT_CALL(*mFileWrapper, readFile(_, _))
        .WillOnce(DoAll(SetArgReferee<0>(ANOTHER_SIGNATURE), Return(ANOTHER_SIGNATURE.size())));
    // No requested subpartition after previous one (EOF)
    EXPECT_CALL(*mFileWrapper, seekFile(me_devinfo::SUB_PARTITION_DATA_SIZE, FilePosition::Current))
        .WillOnce(Return(false));

    mCameraSubpartitionReader = std::make_unique<CameraSubpartitionReader>("", mFileWrapperFactory);
    CameraSubpartitionData data = mCameraSubpartitionReader->getSubpartitionData();

    EXPECT_FALSE(data.isValid());
}

TEST_F(MeDevinfoReaderTest, ReadFailed_ReadEOF)
{
    EXPECT_CALL(mFileWrapperFactory, createFileWrapper(_, EOpenMode::ReadFromFile))
        .WillOnce((Return(ByMove(std::move(unMockIFileWrapper)))));

    // Expect camera signature, but small signature read
    EXPECT_CALL(*mFileWrapper, readFile(_, me_devinfo::CAMERA_SIGNATURE.size()))
        // Small signature
        .WillOnce(DoAll(SetArgReferee<0>(SMALL_SIGNATURE), Return(SMALL_SIGNATURE.size())));

    mCameraSubpartitionReader = std::make_unique<CameraSubpartitionReader>("", mFileWrapperFactory);
    CameraSubpartitionData data = mCameraSubpartitionReader->getSubpartitionData();

    EXPECT_FALSE(data.isValid());
}

TEST_F(MeDevinfoReaderTest, ReadFailed_BigSignature)
{
    EXPECT_CALL(mFileWrapperFactory, createFileWrapper(_, EOpenMode::ReadFromFile))
        .WillOnce((Return(ByMove(std::move(unMockIFileWrapper)))));

    EXPECT_CALL(*mFileWrapper, readFile(_, _))
        // Big signature
        .WillOnce(DoAll(SetArgReferee<0>(BIG_SIGNATURE), Return(BIG_SIGNATURE.size())));

    mCameraSubpartitionReader = std::make_unique<CameraSubpartitionReader>("", mFileWrapperFactory);
    CameraSubpartitionData data = mCameraSubpartitionReader->getSubpartitionData();

    EXPECT_FALSE(data.isValid());
}

TEST_F(MeDevinfoReaderTest, ReadFailed_BigSecondSignature)
{
    EXPECT_CALL(mFileWrapperFactory, createFileWrapper(_, EOpenMode::ReadFromFile))
        .WillOnce((Return(ByMove(std::move(unMockIFileWrapper)))));

    EXPECT_CALL(*mFileWrapper, readFile(_, _))
        .WillOnce(DoAll(SetArgReferee<0>(ANOTHER_SIGNATURE), Return(ANOTHER_SIGNATURE.size())))
        // Big signature
        .WillOnce(DoAll(SetArgReferee<0>(BIG_SIGNATURE), Return(BIG_SIGNATURE.size())));
    EXPECT_CALL(*mFileWrapper, seekFile(me_devinfo::SUB_PARTITION_DATA_SIZE, FilePosition::Current))
        .WillOnce(Return(true));

    mCameraSubpartitionReader = std::make_unique<CameraSubpartitionReader>("", mFileWrapperFactory);
    CameraSubpartitionData data = mCameraSubpartitionReader->getSubpartitionData();

    EXPECT_FALSE(data.isValid());
}

TEST_F(MeDevinfoReaderTest, ReadFailed_BadSubpartition)
{
    EXPECT_CALL(mFileWrapperFactory, createFileWrapper(_, EOpenMode::ReadFromFile))
        .WillOnce((Return(ByMove(std::move(unMockIFileWrapper)))));

    EXPECT_CALL(*mFileWrapper, readFile(_, _))
        .WillOnce(DoAll(SetArgReferee<0>(me_devinfo::CAMERA_SIGNATURE),
                        Return(me_devinfo::CAMERA_SIGNATURE.size())))
        // Wrong subpartition data size
        .WillOnce(
            DoAll(SetArgReferee<0>(BAD_SUBPARTITION_DATA), Return(BAD_SUBPARTITION_DATA.size())));

    mCameraSubpartitionReader = std::make_unique<CameraSubpartitionReader>("", mFileWrapperFactory);
    CameraSubpartitionData data = mCameraSubpartitionReader->getSubpartitionData();

    EXPECT_FALSE(data.isValid());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
