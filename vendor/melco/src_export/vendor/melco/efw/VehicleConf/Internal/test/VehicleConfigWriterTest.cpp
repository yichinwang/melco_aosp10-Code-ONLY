/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <fcntl.h>
#include <gtest/gtest.h>
#include <memory>

#include "Error.h"
#include "ImplDataManager.h"
#include "VehicleConfigWriterInternal.h"
#include "libVehicleConfigInternal.h"
#include "mock/mock_FileSys.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

using common::ERR_FAILED;
using common::ERR_SUCCESS;

using ::testing::_;
using ::testing::DoAll;
using ::testing::InSequence;
using ::testing::Return;
using ::testing::SetArgReferee;

class VehicleConfigWriterTest : public ::testing::Test {
public:
    VehicleConfigWriterTest()
        : filesys(new mock_FileSys())
        , writer(std::make_unique<ImplDataManager>(filesys, VCP, DVCP))
    {
    }

    void SetUp() { InitializeLibVehicleConfigInternalLogMessages(); }

    void TearDown() { TerminateLibVehicleConfigInternalLogMessages(); }

public:
    const std::shared_ptr<mock_FileSys> filesys;
    const VehicleConfigWriterInternal writer;

    const std::string vhicleConfigPartition = "/mnt/vendor/vehicleconfig/";
    const std::string vhicleDefConfigPartition = "/mnt/vendor/vehicledefcfg/";
};

TEST_F(VehicleConfigWriterTest, INVALID_KEY)
{
    std::string inString = "Hello World!";
    std::vector<uint8_t> inByteArray{1, 2, 3, 4, 5};
    uint8_t inByte = 123;
    int32_t inInt = 1234;

    std::string invalidKey = "invalid-key";
    EXPECT_EQ(writer.setByte(invalidKey, inByte), ERR_FAILED);
    EXPECT_EQ(writer.setInt(invalidKey, inInt), ERR_FAILED);
    EXPECT_EQ(writer.setString(invalidKey, inString), ERR_FAILED);
    EXPECT_EQ(writer.setByteArray(invalidKey, inByteArray.data(), inByteArray.size()), ERR_FAILED);

    invalidKey = "invalid@key";
    EXPECT_EQ(writer.setByte(invalidKey, inByte), ERR_FAILED);
    EXPECT_EQ(writer.setInt(invalidKey, inInt), ERR_FAILED);
    EXPECT_EQ(writer.setString(invalidKey, inString), ERR_FAILED);
    EXPECT_EQ(writer.setByteArray(invalidKey, inByteArray.data(), inByteArray.size()), ERR_FAILED);

    invalidKey = ".invalidkey";
    EXPECT_EQ(writer.setByte(invalidKey, inByte), ERR_FAILED);
    EXPECT_EQ(writer.setInt(invalidKey, inInt), ERR_FAILED);
    EXPECT_EQ(writer.setString(invalidKey, inString), ERR_FAILED);
    EXPECT_EQ(writer.setByteArray(invalidKey, inByteArray.data(), inByteArray.size()), ERR_FAILED);

    invalidKey = "invalidkey.";
    EXPECT_EQ(writer.setByte(invalidKey, inByte), ERR_FAILED);
    EXPECT_EQ(writer.setInt(invalidKey, inInt), ERR_FAILED);
    EXPECT_EQ(writer.setString(invalidKey, inString), ERR_FAILED);
    EXPECT_EQ(writer.setByteArray(invalidKey, inByteArray.data(), inByteArray.size()), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setByte)
{
    // Test case: default and correct behaviour.

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".byte";
    uint8_t inByte = 123;
    std::vector<uint8_t> expectedWrite = {inByte};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(true));
    }

    EXPECT_EQ(writer.setByte(validKey, inByte), ERR_SUCCESS);
}

TEST_F(VehicleConfigWriterTest, setByte_IS_DIR_EXIST_FAILED)
{
    // Test case: check is VEHICLE CONFIG PARTITION is exist, otherwise expect
    // ERROR

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".byte";
    uint8_t inByte = 123;
    std::vector<uint8_t> expectedWrite = {inByte};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setByte(validKey, inByte), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setByte_MAKE_DIRS_IF_NEEDED_FAILED)
{
    // Test case: when  additional directories need to be created and ERROR
    // occurred.

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".byte";
    uint8_t inByte = 123;
    std::vector<uint8_t> expectedWrite = {inByte};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setByte(validKey, inByte), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setByte_IN_DIRECTORY)
{
    // Test case: default and correct behaviour. Taeks dot-separated key and
    // expects writing to subdirectory.

    std::string validKey = "VIN";
    std::string validDir = "some_directory";
    std::string expectedPath = vhicleConfigPartition + validDir + "/" + validKey + ".byte";
    uint8_t inByte = 123;
    std::vector<uint8_t> expectedWrite = {inByte};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(true));
    }

    EXPECT_EQ(writer.setByte(validDir + "." + validKey, inByte), ERR_SUCCESS);
}

TEST_F(VehicleConfigWriterTest, setByte_WRITE_ERROR)
{
    // Test case: When we got writing error, we expect ERROR return.

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".byte";
    uint8_t inByte = 123;
    std::vector<uint8_t> expectedWrite = {inByte};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setByte(validKey, inByte), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setInt)
{
    // Test case: default and correct behaviour.

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".int";
    union {
        uint8_t b[sizeof(int32_t)];
        int32_t i;
    } inValue;
    inValue.i = 1234567;
    std::vector<uint8_t> expectedWrite = {inValue.b, inValue.b + sizeof(int32_t)};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(true));
    }

    EXPECT_EQ(writer.setInt(validKey, inValue.i), ERR_SUCCESS);
}

TEST_F(VehicleConfigWriterTest, setInt_IN_DIRECTORY)
{
    // Test case: default and correct behaviour. Taeks dot-separated key and
    // expects writing to subdirectory.

    std::string validKey = "VIN";
    std::string validDir = "some_directory";
    std::string expectedPath = vhicleConfigPartition + validDir + "/" + validKey + ".int";
    union {
        uint8_t b[sizeof(int32_t)];
        int32_t i;
    } inValue;
    inValue.i = 12345678;
    std::vector<uint8_t> expectedWrite = {inValue.b, inValue.b + sizeof(int32_t)};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(true));
    }

    EXPECT_EQ(writer.setInt(validDir + "." + validKey, inValue.i), ERR_SUCCESS);
}

TEST_F(VehicleConfigWriterTest, setInt_IS_DIR_EXIST_FAILED)
{
    // Test case: check is VEHICLE CONFIG PARTITION is exist, otherwise expect
    // ERROR

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".int";
    union {
        uint8_t b[sizeof(int32_t)];
        int32_t i;
    } inValue;
    inValue.i = 1234567;
    std::vector<uint8_t> expectedWrite = {inValue.b, inValue.b + sizeof(int32_t)};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setInt(validKey, inValue.i), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setInt_MK_DIRS_IF_NEEDED_FAIL)
{
    // Test case:  trys to make necessary subdirectories, otherwise expect ERROR

    std::string validKey = "VIN";
    std::string validDir = "some_directory";
    std::string expectedPath = vhicleConfigPartition + validDir + "/" + validKey + ".int";
    union {
        uint8_t b[sizeof(int32_t)];
        int32_t i;
    } inValue;
    inValue.i = 1234567;
    std::vector<uint8_t> expectedWrite = {inValue.b, inValue.b + sizeof(int32_t)};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setInt(validDir + "." + validKey, inValue.i), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setInt_WRITE_ERROR)
{
    // Test case: When we got writing error, we expect ERROR return.

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".int";
    union {
        uint8_t b[sizeof(int32_t)];
        int32_t i;
    } inValue;
    inValue.i = 1234567;
    std::vector<uint8_t> expectedWrite = {inValue.b, inValue.b + sizeof(int32_t)};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setInt(validKey, inValue.i), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setString)
{
    // Test case: default and correct behaviour.

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".str";
    std::string inString = "Some string.";
    std::vector<uint8_t> expectedWrite = {inString.begin(), inString.end()};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(true));
    }

    EXPECT_EQ(writer.setString(validKey, inString), ERR_SUCCESS);
}

TEST_F(VehicleConfigWriterTest, setString_IN_DIRECTORY)
{
    // Test case: default and correct behaviour. Taeks dot-separated key and
    // expects writing to subdirectory.

    std::string validKey = "VIN";
    std::string validDir = "some_directory";
    std::string expectedPath = vhicleConfigPartition + validDir + "/" + validKey + ".str";
    std::string inString = "Some huge string";
    std::vector<uint8_t> expectedWrite = {inString.begin(), inString.end()};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(true));
    }

    EXPECT_EQ(writer.setString(validDir + "." + validKey, inString), ERR_SUCCESS);
}

TEST_F(VehicleConfigWriterTest, setString_IS_DIR_EXIST_FAILED)
{
    // Test case: check is VEHICLE CONFIG PARTITION is exist, otherwise expect
    // ERROR

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".str";
    std::string inString = "Some huge string";
    std::vector<uint8_t> expectedWrite = {inString.begin(), inString.end()};

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setString(validKey, inString), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setString_MAKE_DIRS_IF_NEEDED_FAILED)
{
    // Test case: when  additional directories need to be created and ERROR
    // occured.

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".str";
    std::string inString = "Some string.";
    std::vector<uint8_t> expectedWrite = {inString.begin(), inString.end()};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setString(validKey, inString), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setString_WRITE_ERROR)
{
    // Test case: When we got writing error, we expect ERROR return.

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".str";
    std::string inString = "Some string.";
    std::vector<uint8_t> expectedWrite = {inString.begin(), inString.end()};
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setString(validKey, inString), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setByteArray)
{
    // Test case: default and correct behaviour.

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".arr";
    std::vector<uint8_t> inByteArray = {1, 2, 3, 4, 5, 6, 7, 8, 9, 0};
    std::vector<uint8_t> expectedWrite = inByteArray;
    size_t inSize = inByteArray.size();
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(true));
    }

    EXPECT_EQ(writer.setByteArray(validKey, inByteArray.data(), inSize), ERR_SUCCESS);
}

TEST_F(VehicleConfigWriterTest, setByteArray_IN_DIRECTORY)
{
    // Test case: default and correct behaviour. Taeks dot-separated key and
    // expects writing to subdirectory.

    std::string validKey = "VIN";
    std::string validDir = "some_directory";
    std::string expectedPath = vhicleConfigPartition + validDir + "/" + validKey + ".arr";
    std::vector<uint8_t> inByteArray = {1, 2, 3, 4, 5, 6, 7, 8, 9, 0};
    size_t inSize = inByteArray.size();
    std::vector<uint8_t> expectedWrite = inByteArray;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(true));
    }

    EXPECT_EQ(writer.setByteArray(validDir + "." + validKey, inByteArray.data(), inSize),
              ERR_SUCCESS);
}

TEST_F(VehicleConfigWriterTest, setByteArray_IS_DIR_EXIST_FAILED)
{
    // Test case: check is VEHICLE CONFIG PARTITION is exist, otherwise expect
    // ERROR

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".str";
    std::vector<uint8_t> inByteArray = {1, 2, 3, 4, 5, 6, 7, 8, 9, 0};
    size_t inSize = inByteArray.size();
    std::vector<uint8_t> expectedWrite = inByteArray;

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setByteArray(validKey, inByteArray.data(), inSize), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setByteArray_MAKE_DIRS_IF_NEEDED_FAILED)
{
    // Test case: when  additional directories need to be created and ERROR
    // occured.

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".arr";
    std::vector<uint8_t> inByteArray = {1, 2, 3, 4, 5, 6, 7, 8, 9, 0};
    size_t inSize = inByteArray.size();
    std::vector<uint8_t> expectedWrite = inByteArray;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setByteArray(validKey, inByteArray.data(), inSize), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, setByteArray_WRITE_ERROR)
{
    // Test case: When we got writing error, we expect ERROR return.

    std::string validKey = "VIN";
    std::string expectedPath = vhicleConfigPartition + validKey + ".arr";
    std::vector<uint8_t> inByteArray = {1, 2, 3, 4, 5, 6, 7, 8, 9, 0};
    size_t inSize = inByteArray.size();
    std::vector<uint8_t> expectedWrite = inByteArray;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isDirExist(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, mkDirsIfNeeded(expectedPath, _)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, write(expectedPath, expectedWrite, 0))
            .Times(1)
            .WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.setByteArray(validKey, inByteArray.data(), inSize), ERR_FAILED);
}

TEST_F(VehicleConfigWriterTest, initializeAllConfig)
{
    // Test case: default and correct behaviour.

    EXPECT_CALL(*filesys, cleanDir(vhicleConfigPartition)).Times(1).WillOnce(Return(true));

    EXPECT_EQ(writer.initializeAllConfig(), ERR_SUCCESS);
}

TEST_F(VehicleConfigWriterTest, initializeAllConfig_CLEANDIR_FAIL)
{
    // Test case: trys to clean vehicleconfig partition. In case unsuccessful completion,
    // log error
    {
        InSequence sequence;
        EXPECT_CALL(*filesys, cleanDir(vhicleConfigPartition)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(writer.initializeAllConfig(), ERR_FAILED);
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
