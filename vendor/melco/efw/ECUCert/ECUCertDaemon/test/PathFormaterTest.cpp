/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <gmock/gmock.h>

#include "PathFormatter.h"
#include "KeyOperations.h"

#include <string>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace ecucert {

using ::testing::SetArgReferee;
using ::testing::AtLeast;
using ::testing::Return;
using ::testing::DoAll;
using ::testing::_;

class PathFormaterTest: public ::testing::Test
{
public:
    PathFormaterTest()
    {
    }

    ~PathFormaterTest()
    {
    }

    void SetUp()
    {
    }

    void TearDown()
    {
    }
};

const std::string alias = "ecu";
const std::string keystorePath = "/data/misc/keystore/user_0/";
const int uid = 10138;

TEST_F(PathFormaterTest, formatKeyPath)
{
    std::string keyPath = "/data/misc/keystore/user_0/10138_USRPKEY_ecu";
    std::string res = PathFormatter::formatKeyPath(uid, alias, keystorePath, false);
    EXPECT_STREQ(keyPath.c_str(), res.c_str());
}

TEST_F(PathFormaterTest, formatKeyPathHidden)
{
    std::string keyPath = "/data/misc/keystore/user_0/.10138_chr_USRPKEY_ecu";
    std::string res = PathFormatter::formatKeyPath(uid, alias, keystorePath, true);
    EXPECT_STREQ(keyPath.c_str(), res.c_str());
}

TEST_F(PathFormaterTest, formatCertPath)
{
    std::string keyPath = "/data/misc/keystore/user_0/10138_USRCERT_ecu";
    std::string res = PathFormatter::formatCertPath(uid, alias, keystorePath);
    EXPECT_STREQ(keyPath.c_str(), res.c_str());
}

TEST_F(PathFormaterTest, formatCACertPath)
{
    std::string keyPath = "/data/misc/keystore/user_0/10138_CACERT_ecu";
    std::string res = PathFormatter::formatCACertPath(uid, alias, keystorePath);
    EXPECT_STREQ(keyPath.c_str(), res.c_str());
}

} // ecucert
} // ahu
} // mitsubishielectric
} // com
