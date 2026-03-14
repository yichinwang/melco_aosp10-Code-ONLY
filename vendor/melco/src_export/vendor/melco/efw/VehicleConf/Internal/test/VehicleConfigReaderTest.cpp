/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <memory>

#include "Error.h"
#include "ImplDataManager.h"
#include "VehicleConfigReaderInternal.h"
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

class VehicleConfigReaderTest : public ::testing::Test {
public:
    VehicleConfigReaderTest()
        : filesys(std::make_shared<mock_FileSys>())
        , reader(std::make_unique<ImplDataManager>(filesys, VCP, DVCP))
    {
    }

    void SetUp() { InitializeLibVehicleConfigInternalLogMessages(); }

    void TearDown() { TerminateLibVehicleConfigInternalLogMessages(); }

public:
    const std::shared_ptr<mock_FileSys> filesys;
    const VehicleConfigReaderInternal reader;

    const std::string vehicleConfigPartition = "/mnt/vendor/vehicleconfig/";
    const std::string vehicleDefConfigPartition = "/mnt/vendor/vehicledefcfg/";
};

TEST_F(VehicleConfigReaderTest, INVALID_KEY)
{
    std::string outString;
    std::vector<uint8_t> outByteArray;
    uint8_t outByte = 0;
    int32_t outInt = 0;

    std::string invalidKey = "invalid-key";
    EXPECT_EQ(reader.getByte(invalidKey, outByte), ERR_FAILED);
    EXPECT_EQ(reader.getInt(invalidKey, outInt), ERR_FAILED);
    EXPECT_EQ(reader.getString(invalidKey, outString), ERR_FAILED);
    EXPECT_EQ(reader.getByteArray(invalidKey, outByteArray), ERR_FAILED);

    invalidKey = "invalid@key";
    EXPECT_EQ(reader.getByte(invalidKey, outByte), ERR_FAILED);
    EXPECT_EQ(reader.getInt(invalidKey, outInt), ERR_FAILED);
    EXPECT_EQ(reader.getString(invalidKey, outString), ERR_FAILED);
    EXPECT_EQ(reader.getByteArray(invalidKey, outByteArray), ERR_FAILED);

    invalidKey = ".invalidkey";
    EXPECT_EQ(reader.getByte(invalidKey, outByte), ERR_FAILED);
    EXPECT_EQ(reader.getInt(invalidKey, outInt), ERR_FAILED);
    EXPECT_EQ(reader.getString(invalidKey, outString), ERR_FAILED);
    EXPECT_EQ(reader.getByteArray(invalidKey, outByteArray), ERR_FAILED);

    invalidKey = "invalidkey.";
    EXPECT_EQ(reader.getByte(invalidKey, outByte), ERR_FAILED);
    EXPECT_EQ(reader.getInt(invalidKey, outInt), ERR_FAILED);
    EXPECT_EQ(reader.getString(invalidKey, outString), ERR_FAILED);
    EXPECT_EQ(reader.getByteArray(invalidKey, outByteArray), ERR_FAILED);
}

TEST_F(VehicleConfigReaderTest, getByte)
{
    // Test case: default and correct behaviour.

    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".byte";
    size_t expectedSize = sizeof(uint8_t);
    std::vector<uint8_t> expectedRead = {123};
    uint8_t outByte = 0;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getByte(validKey, outByte), ERR_SUCCESS);
    EXPECT_EQ(outByte, expectedRead.at(0));
}

TEST_F(VehicleConfigReaderTest, getByte_FROM_DIRECTORY)
{
    // Test case: default and correct behaviour. Taeks dot-separated key and
    // expects reading from subdirectory.

    std::string validKey = "VIN";
    std::string validDir = "some_directory";
    std::string expectedPath = vehicleConfigPartition + validDir + "/" + validKey + ".byte";
    size_t expectedSize = sizeof(uint8_t);
    std::vector<uint8_t> expectedRead = {123};
    uint8_t outByte = 0;

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    // The acces to key in directories specified by dot ('.')
    EXPECT_EQ(reader.getByte(validDir + "." + validKey, outByte), ERR_SUCCESS);
    EXPECT_EQ(outByte, expectedRead.at(0));
}

TEST_F(VehicleConfigReaderTest, getByte_FROM_DEFAULT_PATRITION)
{
    // Test case: When file does not exist at VEHICLE CONFIG PARTITION (e.g.
    // '/vehicleconfig/'), it trys to read it form VEHICLE CONFIG DEFAULT
    // PARTITION (e.g. '/vehicleconfig/')

    std::string validKey = "VIN";
    std::string expectedPath = vehicleDefConfigPartition + validKey + ".byte";
    size_t expectedSize = sizeof(uint8_t);
    std::vector<uint8_t> expectedRead = {123};
    uint8_t outByte = 0;

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(_))
            .Times(2)
            .WillOnce(Return(false))
            .WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getByte(validKey, outByte), ERR_SUCCESS);
    EXPECT_EQ(outByte, expectedRead.at(0));
}

TEST_F(VehicleConfigReaderTest, getByte_SIZE_FAIL)
{
    // Test case: When file does not exist at VEHICLE CONFIG PARTITION (e.g.
    // '/vehicleconfig/'), and VEHICLE CONFIG DEFAULT PARTITION (e.g.
    // '/vehicleconfig/') partitions or user have no permission, we are
    // expecting ERROR returning.

    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".byte";
    uint8_t outByte = 0;

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode())
            .Times(1)
            .WillOnce(Return(ENOENT));  // No such file or directory
    }

    EXPECT_EQ(reader.getByte(validKey, outByte), ERR_FAILED);
}

TEST_F(VehicleConfigReaderTest, getByte_READ_FAIL)
{
    // Test case: When we got reading error, we expect ERROR return.

    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".byte";
    size_t expectedSize = 1;
    uint8_t outByte = 0;

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(_)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(reader.getByte(validKey, outByte), ERR_FAILED);
}

TEST_F(VehicleConfigReaderTest, getInt)
{
    // Test case: default and correct behaviour.

    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".int";
    size_t expectedSize = 1;
    std::vector<uint8_t> expectedRead = {123};
    int32_t outInt = 0;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getInt(validKey, outInt), ERR_SUCCESS);
    EXPECT_EQ(outInt, expectedRead.at(0));
}

TEST_F(VehicleConfigReaderTest, getInt_FROM_DIRECTORY)
{
    // Test case: default and correct behaviour. Taeks dot-separated key and
    // expects reading from subdirectory.

    std::string validKey = "VIN";
    std::string validDir = "some_directory";
    std::string expectedPath = vehicleConfigPartition + validDir + "/" + validKey + ".int";
    size_t expectedSize = 1;
    std::vector<uint8_t> expectedRead = {123};
    int32_t outInt = 0;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    // The acces to key in directories specified by dot ('.')
    EXPECT_EQ(reader.getInt(validDir + "." + validKey, outInt), ERR_SUCCESS);
    EXPECT_EQ(outInt, expectedRead.at(0));
}

TEST_F(VehicleConfigReaderTest, getInt_FROM_DEFAULT_PATRITION)
{
    // Test case: When file does not exist at VEHICLE CONFIG PARTITION (e.g.
    // '/vehicleconfig/'), it trys to read it form VEHICLE CONFIG DEFAULT
    // PARTITION (e.g. '/vehicleconfig/')

    std::string validKey = "VIN";
    std::string expectedPath = vehicleDefConfigPartition + validKey + ".int";
    size_t expectedSize = 1;
    std::vector<uint8_t> expectedRead = {123};
    int32_t outInt = 0;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(_))
            .Times(2)
            .WillOnce(Return(false))
            .WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getInt(validKey, outInt), ERR_SUCCESS);
    EXPECT_EQ(outInt, expectedRead.at(0));
}

TEST_F(VehicleConfigReaderTest, getInt_SIZE_FAIL)
{
    // Test case: When file does not exist at VEHICLE CONFIG PARTITION (e.g.
    // '/vehicleconfig/'), and VEHICLE CONFIG DEFAULT PARTITION (e.g.
    // '/vehicleconfig/') partitions or user have no permission, we are
    // expecting ERROR returning.

    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".int";
    int32_t outInt = 0;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EFBIG));  // File is too big
    }

    EXPECT_EQ(reader.getInt(validKey, outInt), ERR_FAILED);
}

TEST_F(VehicleConfigReaderTest, getInt_READ_FAIL)
{
    // Test case: When we got reading error, we expect ERROR return.

    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".int";
    size_t expectedSize = sizeof(int32_t);  // usually ints saved as 4 byte int
    int32_t outInt = 0;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(_)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode())
            .Times(1)
            .WillOnce(Return(ENOENT));  // No such file or directory
    }

    EXPECT_EQ(reader.getInt(validKey, outInt), ERR_FAILED);
}

TEST_F(VehicleConfigReaderTest, getString)
{
    // Test case: default and correct behaviour.

    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".str";
    std::string someString = "some, huge\n STRING\n";
    size_t expectedSize = someString.size();
    std::vector<uint8_t> expectedRead = {someString.begin(), someString.end()};
    std::string outString;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getString(validKey, outString), ERR_SUCCESS);
    EXPECT_EQ(outString, someString);
}

TEST_F(VehicleConfigReaderTest, getString_FROM_DIRECTORY)
{
    // Test case: default and correct behaviour. Taeks dot-separated key and
    // expects reading from subdirectory.

    std::string validKey = "VIN";
    std::string validDir = "some_directory";
    std::string expectedPath = vehicleConfigPartition + validDir + "/" + validKey + ".str";
    std::string someString = "some, huge\n STRING\n";
    size_t expectedSize = someString.size();
    std::vector<uint8_t> expectedRead = {someString.begin(), someString.end()};
    std::string outString;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getString(validDir + "." + validKey, outString), ERR_SUCCESS);
    EXPECT_EQ(outString, someString);
}

TEST_F(VehicleConfigReaderTest, getString_WA_READ_FAILED)
{
    std::string validKey = "LATE_APP_SERVICES_START_CONFIG";
    constexpr int waReadSize = 3;

    std::string firstExpectedPath = vehicleConfigPartition + validKey + ".str";
    std::string secondExpectedPath = vehicleDefConfigPartition + validKey + ".str";
    std::string someString = "some, huge\n STRING\n";
    size_t expectedSize = someString.size();
    std::vector<uint8_t> expectedRead = {someString.begin(), someString.end()};
    std::string outString = "";

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(firstExpectedPath)).WillOnce(Return(true));
        EXPECT_CALL(*filesys, read(firstExpectedPath, _, waReadSize, 0)).WillOnce(Return(false));

        EXPECT_CALL(*filesys, isFileExist(secondExpectedPath)).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(secondExpectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(secondExpectedPath, _, expectedSize, 0))
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getString(validKey, outString), ERR_SUCCESS);
    EXPECT_EQ(outString, someString);
}

TEST_F(VehicleConfigReaderTest, getString_WA_BAD_DATA)
{
    std::string validKey = "LATE_APP_SERVICES_START_CONFIG";
    constexpr int waReadSize = 3;

    std::string firstExpectedPath = vehicleConfigPartition + validKey + ".str";
    std::string secondExpectedPath = vehicleDefConfigPartition + validKey + ".str";
    std::string someString = "some, huge\n STRING\n";
    size_t expectedSize = someString.size();
    std::vector<uint8_t> expectedRead = {someString.begin(), someString.end()};
    std::vector<uint8_t> expectedBadData(waReadSize, 0);
    std::string outString = "";

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(firstExpectedPath)).WillOnce(Return(true));
        EXPECT_CALL(*filesys, read(firstExpectedPath, _, waReadSize, 0))
            .WillOnce(DoAll(SetArgReferee<1>(expectedBadData), Return(true)));

        EXPECT_CALL(*filesys, isFileExist(secondExpectedPath)).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(secondExpectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(secondExpectedPath, _, expectedSize, 0))
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getString(validKey, outString), ERR_SUCCESS);
    EXPECT_EQ(outString, someString);
}

TEST_F(VehicleConfigReaderTest, getString_WA_OK)
{
    std::string validKey = "LATE_APP_SERVICES_START_CONFIG";
    constexpr int waReadSize = 3;

    std::string firstExpectedPath = vehicleConfigPartition + validKey + ".str";
    std::string secondExpectedPath = vehicleDefConfigPartition + validKey + ".str";
    std::string someString = "some, huge\n STRING\n";
    size_t expectedSize = someString.size();
    std::vector<uint8_t> expectedRead = {someString.begin(), someString.end()};
    std::vector<uint8_t> expectedGoodData{expectedRead.begin(), expectedRead.begin() + 3};
    std::string outString = "";

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(firstExpectedPath)).WillOnce(Return(true));
        EXPECT_CALL(*filesys, read(firstExpectedPath, _, waReadSize, 0))
            .WillOnce(DoAll(SetArgReferee<1>(expectedGoodData), Return(true)));

        EXPECT_CALL(*filesys, size(firstExpectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(firstExpectedPath, _, expectedSize, 0))
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getString(validKey, outString), ERR_SUCCESS);
    EXPECT_EQ(outString, someString);
}

TEST_F(VehicleConfigReaderTest, getString_FROM_DEFAULT_PATRITION)
{
    // Test case: When file does not exist at VEHICLE CONFIG PARTITION (e.g.
    // '/vehicleconfig/'), it trys to read it form VEHICLE CONFIG DEFAULT
    // PARTITION (e.g. '/vehicleconfig/')

    std::string validKey = "VIN";
    std::string expectedPath = vehicleDefConfigPartition + validKey + ".str";
    std::string someString = "some, huge\n STRING\n";
    size_t expectedSize = someString.size();
    std::vector<uint8_t> expectedRead = {someString.begin(), someString.end()};
    std::string outString = "";

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(_))
            .Times(2)
            .WillOnce(Return(false))
            .WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getString(validKey, outString), ERR_SUCCESS);
    EXPECT_EQ(outString, someString);
}

TEST_F(VehicleConfigReaderTest, getString_SIZE_FAIL)
{
    // Test case: When file does not exist at VEHICLE CONFIG PARTITION (e.g.
    // '/vehicleconfig/'), and VEHICLE CONFIG DEFAULT PARTITION (e.g.
    // '/vehicleconfig/') partitions or user have no permission, we are
    // expecting ERROR returning.

    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".str";
    std::string outString;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode())
            .Times(1)
            .WillOnce(Return(ENOENT));  // No such file or directory
    }

    EXPECT_EQ(reader.getString(validKey, outString), ERR_FAILED);
}

TEST_F(VehicleConfigReaderTest, getString_READ_FAIL)
{
    // Test case: When we got reading error, we expect ERROR return.

    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".str";
    size_t expectedSize = 1;
    std::vector<uint8_t> expectedRead = {'\n'};
    std::string outString;
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(_)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode())
            .Times(1)
            .WillOnce(Return(ENOENT));  // No such file or directory
    }

    EXPECT_EQ(reader.getString(validKey, outString), ERR_FAILED);
}

TEST_F(VehicleConfigReaderTest, getByteArray)
{
    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".arr";
    std::vector<uint8_t> expectedRead = {0, 1, 2, 3};
    size_t expectedSize = expectedRead.size();
    std::vector<uint8_t> outByteArray(expectedSize);

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getByteArray(validKey, outByteArray), ERR_SUCCESS);
    EXPECT_EQ(outByteArray, expectedRead);
}

TEST_F(VehicleConfigReaderTest, getByteArray_FROM_DIRECTORY)
{
    // Test case: default and correct behaviour. Taeks dot-separated key and
    // expects reading from subdirectory.

    std::string validKey = "VIN";
    std::string validDir = "some_directory";
    std::string expectedPath = vehicleConfigPartition + validDir + "/" + validKey + ".arr";
    std::vector<uint8_t> expectedRead = {0, 1, 2, 3};
    size_t expectedSize = expectedRead.size();
    std::vector<uint8_t> outByteArray(expectedSize);

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getByteArray(validDir + "." + validKey, outByteArray), ERR_SUCCESS);
    EXPECT_EQ(outByteArray, expectedRead);
}

TEST_F(VehicleConfigReaderTest, getByteArray_FROM_DEFAULT_PARTITION)
{
    // Test case: When file does not exist at VEHICLE CONFIG PARTITION (e.g.
    // '/vehicleconfig/'), it trys to read it form VEHICLE CONFIG DEFAULT
    // PARTITION (e.g. '/vehicleconfig/')

    std::string validKey = "VIN";
    std::string expectedPath = vehicleDefConfigPartition + validKey + ".arr";
    std::vector<uint8_t> expectedRead = {3, 2, 1, 0, 255};
    size_t expectedSize = expectedRead.size();
    std::vector<uint8_t> outByteArray(expectedSize);
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(_))
            .Times(2)
            .WillOnce(Return(false))
            .WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedRead), Return(true)));
    }

    EXPECT_EQ(reader.getByteArray(validKey, outByteArray), ERR_SUCCESS);
    EXPECT_EQ(outByteArray, expectedRead);
}

TEST_F(VehicleConfigReaderTest, getByteArray_SIZE_FAIL)
{
    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".arr";
    std::vector<uint8_t> expectedRead = {1, 2};
    size_t expectedSize = expectedRead.size();
    std::vector<uint8_t> outByteArray(expectedSize);
    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(expectedPath)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode())
            .Times(1)
            .WillOnce(Return(ENOENT));  // No such file or directory
    }

    EXPECT_EQ(reader.getByteArray(validKey, outByteArray), ERR_FAILED);
}

TEST_F(VehicleConfigReaderTest, getByteArray_READ_FAIL)
{
    // Test case: When we got reading error, we expect ERROR return.

    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".arr";
    std::vector<uint8_t> expectedRead = {2, 1};
    size_t expectedSize = expectedRead.size();
    std::vector<uint8_t> outByteArray(expectedSize);

    {
        InSequence sequence;

        EXPECT_CALL(*filesys, isFileExist(_)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(expectedSize), Return(true)));

        EXPECT_CALL(*filesys, read(expectedPath, _, expectedSize, 0))
            .Times(1)
            .WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode())
            .Times(1)
            .WillOnce(Return(ENOENT));  // No such file or directory
    }

    EXPECT_EQ(reader.getByteArray(validKey, outByteArray), ERR_FAILED);
}

TEST_F(VehicleConfigReaderTest, getValueSizeInBytes)
{
    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".arr";
    size_t expectedSize = 0;
    {
        InSequence sequence;
        EXPECT_CALL(*filesys, isFileExist(_)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _)).Times(1).WillOnce(Return(true));
    }

    EXPECT_EQ(reader.getValueSizeInBytes(validKey, expectedSize), ERR_SUCCESS);
}

TEST_F(VehicleConfigReaderTest, getValueSizeInBytes_SIZE_FAILURE)
{
    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".arr";
    size_t expectedSize = 0;
    {
        InSequence sequence;
        EXPECT_CALL(*filesys, isFileExist(_)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _)).Times(1).WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode()).Times(1).WillOnce(Return(EACCES));  // Permission denied
    }

    EXPECT_EQ(reader.getValueSizeInBytes(validKey, expectedSize), ERR_FAILED);
}

TEST_F(VehicleConfigReaderTest, getValueSizeInBytes_FROM_DIRECTORY)
{
    // Test case: default and correct behaviour. Taeks dot-separated key and
    // expects reading from subdirectory.

    std::string validKey = "VIN";
    std::string validDir = "some_directory";
    std::string expectedPath = vehicleConfigPartition + validDir + "/" + validKey + ".arr";
    size_t expectedSize = 0;
    {
        InSequence sequence;
        EXPECT_CALL(*filesys, isFileExist(_)).Times(1).WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _)).Times(1).WillOnce(Return(true));
    }

    EXPECT_EQ(reader.getValueSizeInBytes(validDir + "." + validKey, expectedSize), ERR_SUCCESS);
}

TEST_F(VehicleConfigReaderTest, getValueSizeInBytes_FROM_DEFAULT_PARTITION)
{
    // Test case: When file does not exist at VEHICLE CONFIG PARTITION (e.g.
    // '/vehicleconfig/'), it trys to read it form VEHICLE CONFIG DEFAULT
    // PARTITION (e.g. '/vehicleconfig/')

    std::string validKey = "VIN";
    std::string expectedPath = vehicleDefConfigPartition + validKey + ".arr";
    size_t expectedSize = 0;
    {
        InSequence sequence;
        EXPECT_CALL(*filesys, isFileExist(_))
            .Times(2)
            .WillOnce(Return(false))
            .WillOnce(Return(true));

        EXPECT_CALL(*filesys, size(expectedPath, _)).Times(1).WillOnce(Return(true));
    }

    EXPECT_EQ(reader.getValueSizeInBytes(validKey, expectedSize), ERR_SUCCESS);
}

TEST_F(VehicleConfigReaderTest, getValueSizeInBytes_FILE_DOES_NOT_EXIST)
{
    // Test case: if file, according key does not exist, expect ERROR

    std::string validKey = "VIN";
    std::string expectedPath = vehicleConfigPartition + validKey + ".arr";
    size_t expectedSize = 0;
    {
        InSequence sequence;
        EXPECT_CALL(*filesys, isFileExist(_))
            .Times(2)
            .WillOnce(Return(false))
            .WillOnce(Return(false));

        EXPECT_CALL(*filesys, errCode())
            .Times(1)
            .WillOnce(Return(ENOENT));  // No such file or directory
    }

    EXPECT_EQ(reader.getValueSizeInBytes(validKey, expectedSize), ERR_FAILED);
}

TEST_F(VehicleConfigReaderTest, getAllKeys)
{
    std::vector<std::string> defConfigFiles = {"AAA.byte", "BBB.int", "CCC.str", "DDD.arr"};
    std::vector<std::string> configFiles = {
        "AAA.byte",        "BBB.byte",        "AAA_DIR/AAA.byte", "BBB_DIR/BBB.int",
        "CCC_DIR/CCC.str", "DDD_DIR/DDD.arr", "NOT_CONFIG"};
    std::vector<KeyInfo> expectedKeys = {{"AAA", KeyType::Byte},
                                         {"AAA_DIR.AAA", KeyType::Byte},
                                         {"BBB", KeyType::Byte},
                                         {"BBB", KeyType::Int},
                                         {"BBB_DIR.BBB", KeyType::Int},
                                         {"CCC", KeyType::String},
                                         {"CCC_DIR.CCC", KeyType::String},
                                         {"DDD", KeyType::ByteArray},
                                         {"DDD_DIR.DDD", KeyType::ByteArray}};

    EXPECT_CALL(*filesys, getDirFileList(vehicleDefConfigPartition, _))
        .WillOnce(DoAll(SetArgReferee<1>(defConfigFiles), Return(true)));
    EXPECT_CALL(*filesys, getDirFileList(vehicleConfigPartition, _))
        .WillOnce(DoAll(SetArgReferee<1>(configFiles), Return(true)));

    std::vector<KeyInfo> keys;
    EXPECT_EQ(reader.getAllKeys(keys), ERR_SUCCESS);
    EXPECT_EQ(keys, expectedKeys);
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
