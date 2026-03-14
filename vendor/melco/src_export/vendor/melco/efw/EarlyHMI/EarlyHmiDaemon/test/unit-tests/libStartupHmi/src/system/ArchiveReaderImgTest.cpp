/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ArchiveReaderImg.h"
#include "AssetFileCreator.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using com::mitsubishielectric::ahu::earlyhmi::lib::ArchiveReaderImg;
using com::mitsubishielectric::ahu::earlyhmi::lib::AssetFileCreator;

class ArchiveReaderImgTest : public ::testing::Test {
protected:
    const std::string RES_PATH = "/tmp/test";
    const std::string NAME_FILE = "shutdown.img";
    const std::string FILE_PATH = "/tmp/test/shutdown.img";
};

TEST_F(ArchiveReaderImgTest, readFile_OpenNotExistFile_ReturnNull)
{
    {
        AssetFileCreator assetFileCreator(RES_PATH);
    }
    ArchiveReaderImg arImg;
    EXPECT_EQ(arImg.readFile(FILE_PATH), nullptr);
}

TEST_F(ArchiveReaderImgTest, readFile_OpenEmptyFile_ReturnNull)
{
    AssetFileCreator assetFileCreator(RES_PATH);
    assetFileCreator.createFile("", NAME_FILE);

    ArchiveReaderImg arImg;
    EXPECT_EQ(arImg.readFile(FILE_PATH), nullptr);
}

TEST_F(ArchiveReaderImgTest, readFile_SecondReadFail_ReturnData)
{
    AssetFileCreator assetFileCreator(RES_PATH);
    std::string path = assetFileCreator.createFile("", NAME_FILE);
    assetFileCreator.createEmptyAnimationFile(path);
    char buf[] = {'t', 'e', 's', 't'};

    ArchiveReaderImg arImg;
    EXPECT_EQ(*arImg.readFile(FILE_PATH), *buf);
}

// Also check funtions getWidth(), getHeight(), getNumFrames(), getFps()
TEST_F(ArchiveReaderImgTest, readFile_ReadExistFile_ReturnData)
{
    AssetFileCreator assetFileCreator(RES_PATH);
    std::string path = assetFileCreator.createFile("", NAME_FILE);
    assetFileCreator.createAnimationFile(path);

    ArchiveReaderImg arImg;
    EXPECT_NE(arImg.readFile(FILE_PATH), nullptr);
    EXPECT_EQ(arImg.getWidth(), static_cast<uint32_t>(1280));
    EXPECT_EQ(arImg.getHeight(), static_cast<uint32_t>(768));
    EXPECT_EQ(arImg.getNumFrames(), static_cast<uint32_t>(30));
    EXPECT_EQ(arImg.getFps(), static_cast<uint32_t>(1));
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
