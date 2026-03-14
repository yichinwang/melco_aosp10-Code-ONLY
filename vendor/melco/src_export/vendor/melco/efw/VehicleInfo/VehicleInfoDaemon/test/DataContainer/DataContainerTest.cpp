/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include <DataContainer.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

TEST(DataContainerTest, trigger_all_destructors_for_different_memory_types)
{
    auto dataContainer{std::make_unique<DataContainer>()};
}

TEST(DataContainerTest, update_InsertDataTrue)
{
    DataContainer container;
    std::string givenName("keyName");
    std::vector<uint8_t> givenData{1, 2, 3, 4, 5};

    EXPECT_TRUE(container.update(givenName, givenData));
}

TEST(DataContainerTest, update_InsertDataFalse)
{
    DataContainer container;
    std::string givenName("keyName");
    std::vector<uint8_t> givenData{1, 2, 3, 4, 5};

    container.update(givenName, givenData);
    EXPECT_FALSE(container.update(givenName, givenData));
}

TEST(DataContainerTest, update_InsertDataEqual)
{
    DataContainer container;
    std::string givenName("keyName");
    std::vector<uint8_t> givenData{1, 2, 3, 4, 5};

    container.update(givenName, givenData);
    EXPECT_EQ(container.getValue(givenName), givenData);
}

TEST(DataContainerTest, update_UpdateDataTrue)
{
    DataContainer container;
    std::string givenName("keyName");
    std::vector<uint8_t> givenData1{1, 2, 3, 4, 5};
    std::vector<uint8_t> givenData2{3, 5, 4, 1, 2};

    container.update(givenName, givenData1);
    EXPECT_TRUE(container.update(givenName, givenData2));
}

TEST(DataContainerTest, update_UpdateDataWrongSize)
{
    DataContainer container;
    std::string givenName("keyName");
    std::vector<uint8_t> givenData1{1, 2, 3, 4, 5};
    std::vector<uint8_t> givenData2{3, 5, 4, 1, 2, 6};

    container.update(givenName, givenData1);
    EXPECT_FALSE(container.update(givenName, givenData2));
}

TEST(DataContainerTest, update_mustNotUpdateDataOnWrongSize)
{
    DataContainer container;
    std::string givenName("keyName");
    std::vector<uint8_t> givenData1{1, 2, 3, 4, 5};
    std::vector<uint8_t> givenData2{3, 5, 4, 1, 2, 6};

    container.update(givenName, givenData1);
    EXPECT_EQ(container.getValue(givenName), givenData1);
}

TEST(DataContainerTest, update_UpdateDataEqual)
{
    DataContainer container;
    std::string givenName("keyName");
    std::vector<uint8_t> givenData1{1, 2, 3, 4, 5};
    std::vector<uint8_t> givenData2{3, 5, 4, 1, 2};

    container.update(givenName, givenData1);
    container.update(givenName, givenData2);
    EXPECT_EQ(container.getValue(givenName), givenData2);
}

TEST(DataContainerTest, isKeyExist_True)
{
    DataContainer container;
    std::string givenName("keyName");
    std::vector<uint8_t> givenData{1, 2, 3, 4, 5};

    container.update(givenName, givenData);
    EXPECT_TRUE(container.isKeyExist(givenName));
}

TEST(DataContainerTest, isKeyExist_False)
{
    DataContainer container;
    std::string givenNameTrue("keyNameTrue");
    std::string givenNameFalse("keyNameFalse");
    std::vector<uint8_t> givenData{1, 2, 3, 4, 5};

    container.update(givenNameTrue, givenData);
    EXPECT_FALSE(container.isKeyExist(givenNameFalse));
}

TEST(DataContainerTest, getValue)
{
    DataContainer container;
    std::string givenName("keyName");
    std::vector<uint8_t> givenData{1, 2, 3, 4, 5};

    container.update(givenName, givenData);
    EXPECT_EQ(container.getValue(givenName), givenData);
}

TEST(DataContainerTest, getValue_WrongKey)
{
    DataContainer container;
    std::string givenNameTrue("keyNameTrue");
    std::string givenNameFalse("keyNameFalse");
    std::vector<uint8_t> givenData{1, 2, 3, 4, 5};

    container.update(givenNameTrue, givenData);
    EXPECT_EQ(0u, container.getValue(givenNameFalse).size());
}

TEST(DataContainerTest, replace_must_add_key_on_first_call)
{
    DataContainer container;
    std::string givenName("keyName");
    std::vector<uint8_t> givenData1{1, 2, 3, 4, 5};

    container.replace(givenName, givenData1);
    EXPECT_EQ(container.getValue(givenName), givenData1);
}

TEST(DataContainerTest, replace_must_replace_value_regardless_size)
{
    DataContainer container;
    std::string givenName("keyName");
    std::vector<uint8_t> givenData1{1, 2, 3, 4, 5};
    std::vector<uint8_t> givenData2{5, 4, 3, 2, 1, 0};

    container.replace(givenName, givenData1);
    container.replace(givenName, givenData2);
    EXPECT_EQ(container.getValue(givenName), givenData2);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
