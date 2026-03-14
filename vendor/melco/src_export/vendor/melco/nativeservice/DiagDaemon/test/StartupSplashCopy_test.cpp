#include "QSEEComAPI.h"
#include "StartupSplashCopyEvent.h"

#include <fstream>
#include <gtest/gtest.h>
#include <iostream>

extern int QSEE_flag;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

namespace common = com::mitsubishielectric::ahu::common;

class StartupSplashCopyTest : public ::testing::Test {
protected:
    StartupSplashCopyEvent event;
    SocketWorker sockWorker;
    BackupWorker backWorker;
    HashReaderWorker hashWorker;
    const char* mBackupSample = "vendor/melco/nativeservice/DiagDaemon/test/res/BackupSample";

    StartupSplashCopyTest()
        : event("StartupSplashCopyTest")
    {
    }

    // StartupSplashCopyEvent
    void eventSetup() { event.eventSetup(); }
    void notifyOK() { event.notifyOK(); }
    void notifyFAIL() { event.notifyFAIL(); }

    // SocketWorker
    void onClientConnected(std::shared_ptr<common::Socket> socket)
    {
        sockWorker.onClientConnected(socket);
    }
    void onClientDisconnected(std::shared_ptr<common::Socket> socket)
    {
        sockWorker.onClientDisconnected(socket);
    }
    void onReadyReadFromClient(std::shared_ptr<common::Socket> socket)
    {
        sockWorker.onReadyReadFromClient(socket);
    }
    void writeStrToSocket(std::shared_ptr<common::Socket> socket, const std::string& msg)
    {
        sockWorker.writeStrToSocket(socket, msg);
    }

    // BackupWorker
    bool checkBackup(const std::string& path) { return backWorker.checkBackup(path); }
    bool storeBackup(const std::string& src, const std::string& dst)
    {
        return backWorker.storeBackup(src, dst);
    }

    bool storePartitionTmp(int num)
    {
        return backWorker.storePartitionTmp(num);
    }

    std::string getCRC32(std::string& path) { return backWorker.getCRC32(path); }

    uint32_t getChecksum(const BackupData& data) { return backWorker.getChecksum(data); }

    BackupData populateBackup(const std::string& path) { return backWorker.populateBackup(path); }

    BackupData readBackup(const std::string& path) { return backWorker.readBackup(path); }

    int copySplash(const std::string& name) { return backWorker.copySplash(name); }

    int copyStartup(const std::string& name) { return backWorker.copyStartup(name); }

    int parseMessage(const std::string& message) { return backWorker.parseMessage(message); }

    int updateMdevInfo(int partition_num, const std::string& source, bool remove_flag)
    {
        return backWorker.updateMdevInfo(partition_num, source, remove_flag);
    }

    // Utility
    void changeValues(std::string out = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/splash.tmp")
    {
        backWorker.back_splash = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/splash.bk";
        backWorker.out_splash = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/splash.o";
        backWorker.tmp_splash = out;
        backWorker.back_anime = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/anime.bk";
        backWorker.out_anime = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/anime.o";
        backWorker.tmp_anime = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/anime.tmp";
        sockWorker = SocketWorker(backWorker, hashWorker);
    }

    void changeOut()
    {
        backWorker.back_splash = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/splash.bk";
        backWorker.out_splash = "/usr/123";
        backWorker.tmp_splash = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/splash.tmp";
        backWorker.back_anime = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/anime.bk";
        backWorker.out_anime = "/usr/22";
        backWorker.tmp_anime = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/anime.tmp";
        sockWorker = SocketWorker(backWorker, hashWorker);
    }

    void changeSubpartitions(const std::string& path)
    {
        sockWorker = SocketWorker(backWorker, hashWorker);
    }
};

TEST_F(StartupSplashCopyTest, MRL_XXXX_001)
{
    eventSetup();
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_XXXX_002)
{
    onClientConnected(std::make_shared<common::Socket>());
}

TEST_F(StartupSplashCopyTest, MRL_XXXX_003)
{
    onClientDisconnected(std::make_shared<common::Socket>());
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_001)
{
    diagdaemon::BackupData data;
    ASSERT_EQ(std::string(data.backupVersion), "V01");
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_002)

{
    uint32_t crc;
    uint32_t table[256];
    diagdaemon::crc32::generate_table(table);
    crc = diagdaemon::crc32::update(table, 0, 0, 0);
    ASSERT_EQ(crc, 0);
    std::string tst = "1";
    crc = diagdaemon::crc32::update(table, 0, tst.c_str(), tst.length());
    ASSERT_EQ(crc, 2212294583);
}

// TEST_F(StartupSplashCopyTest, MRL_8014_UT_003) { ASSERT_TRUE(start()); }

TEST_F(StartupSplashCopyTest, MRL_8014_UT_004) { ASSERT_FALSE(checkBackup("ZZ")); }

TEST_F(StartupSplashCopyTest, MRL_8014_UT_005) { ASSERT_FALSE(checkBackup("SS")); }

TEST_F(StartupSplashCopyTest, MRL_8014_UT_006) { ASSERT_FALSE(checkBackup("SA")); }

TEST_F(StartupSplashCopyTest, MRL_8014_UT_007)
{
    ASSERT_FALSE(storeBackup("kappa", "vendor/melco/nativeservice/DiagDaemon/test/outfiles/Makefile"));
    ASSERT_FALSE(storeBackup(".gitignore", "vendor/melco/nativeservice/DiagDaemon/test/outfiles/Makefile"));
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_008)
{
    std::string path = mBackupSample;
    ASSERT_NE(getCRC32(path), "0");
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_009)
{
    uint32_t table[256];
    std::string path = mBackupSample;
    std::ifstream src;
    BackupData backup = {};
    src.open(path, std::ios::binary | std::ios::ate);
    backup.fileChecksum = std::stoul(getCRC32(path), 0, 10);
    backup.fileSize = src.tellg();
    strncpy(backup.fileName, path.c_str(), sizeof(backup.fileName) - 1);
    std::string addr = backup.fileName;
    crc32::generate_table(table);
    uint32_t crc = backup.fileChecksum;
    crc = crc32::update(table, 0, addr.c_str(), addr.length());
    crc = crc32::update(table, 0, std::to_string(backup.fileChecksum).c_str(),
                        std::to_string(backup.fileChecksum).length());

    auto data = populateBackup(path);
    ASSERT_EQ(getChecksum(data), crc);
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_010)
{
    ASSERT_NE(std::make_shared<BackupData>(readBackup(mBackupSample)), nullptr);
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_011) { ASSERT_EQ(copySplash(mBackupSample), -1); }

TEST_F(StartupSplashCopyTest, MRL_8014_UT_012) { ASSERT_EQ(copySplash("ZZ"), -1); }

TEST_F(StartupSplashCopyTest, MRL_8014_UT_013) { ASSERT_EQ(copyStartup(mBackupSample), -1); }

TEST_F(StartupSplashCopyTest, MRL_8014_UT_014) { ASSERT_EQ(copyStartup("ZZ"), -1); }

TEST_F(StartupSplashCopyTest, MRL_8014_UT_015)
{
    ASSERT_EQ(parseMessage("diagService_Started"), 0);
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_016)
{
    ASSERT_EQ(parseMessage("requestUpdate_Splash:/aaa/bbb/ccc/sp0001.img"), 1);
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_017)
{
    ASSERT_EQ(parseMessage("requestUpdate_StartupAnime:/aaa/bbb/ccc/sp0001.img"), 2);
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_018)
{
    ASSERT_EQ(parseMessage("getCurrentFileName_SS"), 3);
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_019)
{
    ASSERT_EQ(parseMessage("getCurrentFileName_SA"), 4);
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_020)
{
    ASSERT_EQ(parseMessage("request_check_SSSAdata:SS"), 5);
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_021) { ASSERT_EQ(parseMessage("Error"), 99); }

TEST_F(StartupSplashCopyTest, MRL_8014_UT_022)
{
    notifyOK();
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_023)
{
    notifyFAIL();
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_024)
{
    onClientConnected(nullptr);
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_025)
{
    onClientDisconnected(nullptr);
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_026)
{
    onReadyReadFromClient(std::make_shared<common::Socket>(0));
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_027)
{
    onReadyReadFromClient(std::make_shared<common::Socket>(1));
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_028)
{
    onReadyReadFromClient(std::make_shared<common::Socket>(2));
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_029)
{
    onReadyReadFromClient(std::make_shared<common::Socket>(3));
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_030)
{
    onReadyReadFromClient(std::make_shared<common::Socket>(4));
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_031)
{
    onReadyReadFromClient(std::make_shared<common::Socket>(5));
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_032)
{
    onReadyReadFromClient(std::make_shared<common::Socket>(9));
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_0033)
{
    changeValues();
    onReadyReadFromClient(std::make_shared<common::Socket>(1));
    onReadyReadFromClient(std::make_shared<common::Socket>(2));
    onReadyReadFromClient(std::make_shared<common::Socket>(3));
    onReadyReadFromClient(std::make_shared<common::Socket>(4));
    onReadyReadFromClient(std::make_shared<common::Socket>(5));
    onReadyReadFromClient(std::make_shared<common::Socket>(6));
    QSEE_flag = 3;
    onReadyReadFromClient(std::make_shared<common::Socket>(6));
    writeStrToSocket(std::make_shared<common::Socket>(9), "");
    onReadyReadFromClient(std::make_shared<common::Socket>(8));
    onReadyReadFromClient(std::make_shared<common::Socket>(9));
    SUCCEED();
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_0034)
{
    changeValues();
    BackupData data = populateBackup("vendor/melco/nativeservice/DiagDaemon/test/outfiles/splash.bk");
    strcpy(data.backupVersion, "V02");
    data.backupChecksum = 123;
    std::ofstream back_out;
    back_out.open("vendor/melco/nativeservice/DiagDaemon/test/outfiles/splash.bk",
                  std::ios::out | std::ios::binary);
    back_out.write((char*)&data, sizeof(data));
    back_out.close();
    checkBackup("SS");
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_0035)
{
    changeValues();
    BackupData data = populateBackup("vendor/melco/nativeservice/DiagDaemon/test/outfiles/splash.bk");
    data.backupChecksum = 123;
    std::ofstream back_out;
    back_out.open("vendor/melco/nativeservice/DiagDaemon/test/outfiles/splash.bk",
                  std::ios::out | std::ios::binary);
    back_out.write((char*)&data, sizeof(data));
    back_out.close();
    checkBackup("SS");
}
TEST_F(StartupSplashCopyTest, MRL_8014_UT_0036)
{
    changeValues("/usr/lib/123");
    checkBackup("SS");
}
TEST_F(StartupSplashCopyTest, MRL_8014_UT_0037)
{
    backWorker.back_splash = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/splash.bk";
    backWorker.out_splash = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/splash.o";
    backWorker.tmp_splash = "/usr/123";
    sockWorker = SocketWorker(backWorker, hashWorker);
    copySplash("vendor/melco/nativeservice/DiagDaemon/test/res/sp01");
}
TEST_F(StartupSplashCopyTest, MRL_8014_UT_0038)
{
    backWorker.back_anime = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/anime.bk";
    backWorker.out_anime = "vendor/melco/nativeservice/DiagDaemon/test/outfiles/anime.o";
    backWorker.tmp_anime = "/usr/123";
    sockWorker = SocketWorker(backWorker, hashWorker);
    copyStartup("vendor/melco/nativeservice/DiagDaemon/test/res/st01");
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_039) { ASSERT_EQ(copyStartup("ZugZug"), -1); }

TEST_F(StartupSplashCopyTest, MRL_8014_UT_040)
{
    changeSubpartitions("vendor/melco/nativeservice/DiagDaemon/test/res/st01");
    ASSERT_FALSE(storePartitionTmp(1));
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_041)
{
    changeSubpartitions("vendor/melco/nativeservice/DiagDaemon/test/res/st01");
    storePartitionTmp(1);
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_042)
{
    changeSubpartitions("vendor/melco/nativeservice/DiagDaemon/test/res/123.txt");
    storePartitionTmp(1);
}

TEST_F(StartupSplashCopyTest, MRL_8014_UT_043)
{
    changeSubpartitions("vendor/melco/nativeservice/DiagDaemon/test/res/123.txt");
    updateMdevInfo(1, "some/source", true);
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
