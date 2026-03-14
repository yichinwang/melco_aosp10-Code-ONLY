/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "LogEncryption.h"
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::logenc;

TEST(LogEncryptionImplTest, normalFlowTest) {
    LogEncryption logEnc;
    ASSERT_EQ(EncryptError::OK, logEnc.encryptLogFile(
                  std::string("/data/local/tmp/liblogenc/in"),
                  std::string("/data/local/tmp/liblogenc/out"),
                  std::string("/data/local/tmp/liblogenc/key")));
}

TEST(LogEncryptionImplTest, wrongLogFile) {
    LogEncryption logEnc;
    ASSERT_EQ(EncryptError::OPEN_FILE_ERROR, logEnc.encryptLogFile(
                  std::string(""),
                  std::string("/data/local/tmp/liblogenc/out"),
                  std::string("/data/local/tmp/liblogenc/key")));
}

TEST(LogEncryptionImplTest, wrongOutFile) {
    LogEncryption logEnc;
    ASSERT_EQ(EncryptError::OPEN_FILE_ERROR, logEnc.encryptLogFile(
                  std::string("/data/local/tmp/liblogenc/in"),
                  std::string(""),
                  std::string("/data/local/tmp/liblogenc/key")));
}

TEST(LogEncryptionImplTest, wrongKeyFile) {
    LogEncryption logEnc;
    ASSERT_EQ(EncryptError::OPEN_FILE_ERROR, logEnc.encryptLogFile(
                  std::string("/data/local/tmp/liblogenc/in"),
                  std::string("/data/local/tmp/liblogenc/out"),
                  std::string("")));
}

TEST(LogEncryptionImplTest, stressTest) {
    LogEncryption logEnc;
    for(int i = 0; i < 100; i++)
    {
        ASSERT_EQ(EncryptError::OK, logEnc.encryptLogFile(
                  std::string("/data/local/tmp/liblogenc/in"),
                  std::string("/data/local/tmp/liblogenc/out"),
                  std::string("/data/local/tmp/liblogenc/key")));
    }
}

int main(int argc, char **argv)
{
  testing::InitGoogleTest(&argc, argv);
  return RUN_ALL_TESTS();
}
