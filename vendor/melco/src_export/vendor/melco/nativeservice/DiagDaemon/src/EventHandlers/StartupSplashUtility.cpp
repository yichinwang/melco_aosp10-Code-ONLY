/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupSplashUtility.h"
#include "DtcManager.h"
#include "FuseReader.h"
#include "MeDevInfoConfig.h"
#include "StartupSplashCopyEvent.h"
#include <DiagDaemonLog.h>
#include <Log.h>
#include <array>
#include <cstring>
#include <fstream>
#include <iostream>
#include <regex>
#include <sstream>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

std::string BackupWorker::back_splash = "/data/vendor/diagdaemon/backup/splash.dat";
std::string BackupWorker::back_anime = "/data/vendor/diagdaemon/backup/startupAnim.dat";

void SocketWorker::onClientConnected(std::shared_ptr<common::Socket> /*socket*/)
{
    MLOGI(common::diag_daemon, StartupSplashCopy_Client_connected);
}

void SocketWorker::onClientDisconnected(std::shared_ptr<common::Socket> /*socket*/)
{
    MLOGI(common::diag_daemon, StartupSplashCopy_Client_disconnected);
}

void SocketWorker::onReadyReadFromClient(std::shared_ptr<common::Socket> socket)
{
    MLOGD(common::diag_daemon, StartupSplashCopy_writeStrToSocket);
    auto data = socket->readAll();
    int result = worker.result_FAIL;
    std::string message(data.cbegin(), data.cend());

    switch (static_cast<Task>(worker.parseMessage(message))) {
    case SocketWorker::Task::E_START:
        MLOGI(common::diag_daemon, StartupSplashCopy_gotStartSequence);
        writeStrToSocket(socket, worker.OK);
        break;
    case Task::E_SPLASH:
        result = worker.copySplash(message.substr(message.find(":") + 1, message.length()));
        DtcManager::create()->notificationHandler(CopySplashName, result);
        writeStrToSocket(socket, result == worker.result_SUCCESS ? worker.OK : worker.FAIL);
        break;
    case Task::E_STARTUP:
        result = worker.copyStartup(message.substr(message.find(":") + 1, message.length()));
        DtcManager::create()->notificationHandler(CopyStartupName, result);
        writeStrToSocket(socket, result == worker.result_SUCCESS ? worker.OK : worker.FAIL);
        break;
    case SocketWorker::Task::E_GETSPLASH: {
        BackupData splash = worker.readBackup(BackupWorker::back_splash);
        if (splash.fileSize != 0) {
            writeStrToSocket(socket, std::string(splash.fileName));
        }
        else {
            writeStrToSocket(socket, std::string("None"));
        }
        break;
    }
    case SocketWorker::Task::E_GETSTARTUP: {
        BackupData anim = worker.readBackup(BackupWorker::back_anime);
        if (anim.fileSize != 0) {
            writeStrToSocket(socket, std::string(anim.fileName));
        }
        else {
            writeStrToSocket(socket, std::string("None"));
        }
        break;
    }
    case SocketWorker::Task::E_CHECK: {
        std::string btype = message.substr(message.find(":") + 1, message.length());
        writeStrToSocket(socket, worker.checkBackup(btype) ? worker.OK : worker.FAIL);
        break;
    }
    case SocketWorker::Task::E_GETFUSE: {
        writeStrToSocket(socket, hashReaderWorker.get_eFuseStatus());
        break;
    }
    case SocketWorker::Task::E_MDEVINFO_UPD: {
        std::smatch match;
        std::regex_search(message, match, std::regex("[^0-9]*([0-9]+).*"));
        std::string tmp = message.substr(message.find(":") + 1, message.length());
        std::string addr = tmp.substr(tmp.find(":") + 1, tmp.length());
        result = worker.updateMdevInfo(std::stoi(match[1]), addr, true);
        writeStrToSocket(socket, result == worker.result_SUCCESS ? worker.OK : worker.FAIL);
        // writeStrToSocket(socket, worker.writeMeDevinfo(addr) ? worker.OK : worker.FAIL);
        break;
    }
    case SocketWorker::Task::E_MDEVINFO_CHK: {
        std::smatch match;
        std::regex_search(message, match, std::regex("[^0-9]*([0-9]+).*"));
        result = worker.checkMdevInfo(std::stoi(match[1]));
        writeStrToSocket(socket, result == worker.result_SUCCESS ? worker.OK : worker.FAIL);
        break;
    }
    case SocketWorker::Task::E_MDEVINFO_WRY: {
        // MLOGI(common::diag_daemon, StartupSplashCopy_crcFailStartup);
        std::string path = message.substr(message.find(":") + 1, message.length());
        writeStrToSocket(socket, worker.writeMeDevinfo(path) ? worker.OK : worker.FAIL);
        break;
    }
    default:
        writeStrToSocket(socket, worker.FAIL);
        break;
    }
}

std::string HashReaderWorker::get_eFuseStatus()
{
    std::string ret = FAIL;
    std::string hash_string;
    if (!readAndTransformHash(hash_string)) {
        std::ifstream file;
        std::string dev_hash, product_hash;

        file.open(dev_hash_file, std::ios::in);
        if (!file) {
            MLOGE(common::diag_daemon, StartupSplashCopy_NoFile, dev_hash_file);
        }
        else {
            std::getline(file, dev_hash);
            file.close();
        }

        file.open(product_hash_file, std::ios::in);
        if (!file) {
            MLOGE(common::diag_daemon, StartupSplashCopy_NoFile, product_hash_file);
        }
        else {
            std::getline(file, product_hash);
            file.close();
        }

        if (hash_string == dev_hash) {
            ret = DEVELOPMENT;
        }
        else if (hash_string == product_hash) {
            ret = PRODUCT;
        }
        else if (hash_string == null_hash_string) {
            ret = FUSES_NOT_BLOWN;
        }
        else {
            MLOGE(common::diag_daemon, FuseReader_unknownHash, hash_string);
        }
    }

    return ret;
}

int32_t HashReaderWorker::readAndTransformHash(std::string& hash_string)
{
    FuseReader fuseReader;
    int32_t ret = fuseReader.initialize();
    if (!ret) {
        std::vector<uint64_t> hash;

        /* Address of PK Hash 0 from 80-pg427-97_a_sm6150_qfprom_programming_reference_guide.xlsm */
        ret = fuseReader.readFuse(FUSE_ADDRESS_START, FUSE_ADDRESS_END, hash);
        if (!ret) {
            for (auto x : hash) {
                // translate hash to the string representation:
                for (uint32_t j = 0; j < FUSE_WORD_SIZE_BITS; j += 8) {
                    char buff[3];
                    sprintf(buff, "%02x", (unsigned char)((x >> j) & 0xFF));
                    hash_string += buff;
                }
            }
        }
    }

    return ret;
}

void SocketWorker::writeStrToSocket(std::shared_ptr<common::Socket> socket,
                                    const std::string& strToSend)
{
    MLOGD(common::diag_daemon, StartupSplashCopy_writeStrToSocket);
    if (socket->write(std::vector<uint8_t>(strToSend.begin(), strToSend.end())) > 0) {
        MLOGI(common::diag_daemon, StartupSplashCopy_SocketWriteOk);
    }
    else {
        MLOGE(common::diag_daemon, StartupSplashCopy_SocketWriteFail);
    }
}

bool BackupWorker::checkBackup(const std::string& backup_type)
{
    std::string back_dat;
    std::string back_tmp;
    std::string storagename;
    BackupData storedBkDt;

    bool res = true;
    std::ifstream src;

    if (backup_type == "SS") {
        back_dat = back_splash;
        back_tmp = tmp_splash;
        storagename = out_splash;
    }

    else if (backup_type == "SA") {
        back_dat = back_anime;
        back_tmp = tmp_anime;
        storagename = out_anime;
    }

    else {
        // unknown backup to check
        res = false;
    }

    src.open(back_dat, std::ios::in | std::ios::binary);
    res = res && src;
    if (res) {
        src.read((char*)&storedBkDt, sizeof(storedBkDt));
        src.close();
    }

    // version mismatch
    res = res && (strcmp(storedBkDt.backupVersion, "V01") == 0);

    // CRC fail
    res = res && storeBackup(storagename, back_tmp);
    res = res && (getChecksum(populateBackup(back_tmp)) == storedBkDt.backupChecksum);
    res = res && (stoul(getCRC32(back_tmp), 0, 10) == storedBkDt.fileChecksum);

    remove(back_tmp.c_str());

    return res;
}

bool BackupWorker::storeBackup(const std::string& src, const std::string& dst)
{
    char buffer[512];
    FILE* pSrc;
    FILE* pDest;
    size_t result;
    uint32_t cntBlocks;

    pSrc = fopen(src.c_str(), "rb");
    if (pSrc == NULL)
        return false;
    pDest = fopen(dst.c_str(), "wb+");
    if (pDest == NULL) {
        fclose(pSrc);
        return false;
    }
    result = fread(buffer, 1, 512, pSrc);
    if (result != 512) {
        fclose(pSrc);
        fclose(pDest);
        return false;
    }
    cntBlocks = getBlocksCount(buffer, result);
    fwrite(buffer, 1, 512, pDest);
    for (int i = 0; i < cntBlocks; i++) {
        result = fread(buffer, 1, 512, pSrc);
        fwrite(buffer, 1, result, pDest);
    }
    fclose(pSrc);
    fclose(pDest);
    return true;
}

std::string BackupWorker::getCRC32(const std::string& path)
{
    std::array<char, 128> buffer;
    std::string result;
    char command[80];
    snprintf(command, sizeof(command), "cksum %s", path.c_str());
    std::unique_ptr<FILE, decltype(&pclose)> pipe(popen(command, "r"), pclose);
    while (fgets(buffer.data(), buffer.size(), pipe.get()) != nullptr) {
        result += buffer.data();
    }
    return result.substr(0, result.find(" "));
}

uint32_t BackupWorker::getChecksum(const BackupData& data)
{
    uint32_t table[256];
    std::string addr = data.fileName;
    crc32::generate_table(table);
    uint32_t crc = data.fileChecksum;
    crc = crc32::update(table, 0, addr.c_str(), addr.length());
    crc = crc32::update(table, 0, std::to_string(data.fileChecksum).c_str(),
                        std::to_string(data.fileChecksum).length());
    return crc;
}

BackupData BackupWorker::populateBackup(const std::string& addr)
{
    std::ifstream src;
    BackupData startup;
    src.open(addr, std::ios::binary | std::ios::ate);
    if (!src) {
        MLOGE(common::diag_daemon, StartupSplashCopy_NoFile, addr);
        strncpy(startup.fileName, addr.c_str(), sizeof(startup.fileName));
    }
    else {
        startup.fileChecksum = std::stoul(getCRC32(addr), 0, 10);
        startup.fileSize = src.tellg();
        strncpy(startup.fileName, addr.c_str(), sizeof(startup.fileName));
        startup.backupChecksum = getChecksum(startup);
        MLOGI(common::diag_daemon, StartupSplashCopy_BackupData, startup.fileChecksum,
            startup.fileSize, startup.backupChecksum);
    }
    return startup;
}

BackupData BackupWorker::readBackup(const std::string& addr)
{
    std::ifstream back_in;
    back_in.open(addr, std::ios::in | std::ios::binary);
    BackupData tmp;
    if (back_in.good()) {
        back_in.read((char*)&tmp, sizeof(tmp));
    }
    else {
        strncpy(tmp.fileName, addr.c_str(), sizeof(tmp.fileName));
    }
    return tmp;
}

int BackupWorker::copyStartup(const std::string& addr)
{
    std::string out_dest = out_anime;
    std::string back_dest = back_anime;
    std::string tmp_dest = tmp_anime;
    MLOGD(common::diag_daemon, StartupSplashCopy_copyStartup);

    BackupData startup = populateBackup(addr);
    if (startup.fileSize != 0) {
        std::ofstream back_out;
        back_out.open(back_dest, std::ios::out | std::ios::binary);
        back_out.write((char*)&startup, sizeof(startup));
        back_out.close();
    }
    else {
        return result_FAIL;
    }

    std::ofstream dst_bootan;
    std::ifstream src_bootan(addr, std::ios::binary);
    dst_bootan.open(out_dest, std::ios::binary);
    if (!dst_bootan) {
        MLOGE(common::diag_daemon, StartupSplashCopy_NoFile, "out_startupanim.img");
        return result_FAIL;
    }

    if (!(dst_bootan << src_bootan.rdbuf())) {
        MLOGE(common::diag_daemon, StartupSplashCopy_Fail_copy, out_dest);
        return result_FAIL;
    }
    else {
        dst_bootan.close();
        src_bootan.close();
    }
    if (storeBackup(out_dest, tmp_dest)) {
        std::ifstream back_in;
        back_in.open(back_dest, std::ios::in | std::ios::binary);
        BackupData tmp;
        back_in.read((char*)&tmp, sizeof(tmp));
        if (populateBackup(tmp_dest).backupChecksum == tmp.backupChecksum) {
            MLOGI(common::diag_daemon, StartupSplashCopy_crcSuccessStartup);
            MLOGI(common::diag_daemon, StartupSplashCopy_Success_copy, out_dest);
            remove(tmp_dest.c_str());
            return result_SUCCESS;
        }
        else {
            MLOGI(common::diag_daemon, StartupSplashCopy_crcFailStartup);
            return result_FAIL;
        }
    }
    else {
        MLOGE(common::diag_daemon, StartupSplashCopy_writeBackupFail, tmp_dest);
        return result_FAIL;
    }
}

int BackupWorker::copySplash(const std::string& addr)
{
    std::string out_dest = out_splash;
    std::string back_dest = back_splash;
    std::string tmp_dest = tmp_splash;
    MLOGD(common::diag_daemon, StartupSplashCopy_copySplash);

    BackupData splash = populateBackup(addr);
    if (splash.fileSize != 0) {
        std::ofstream back_out;
        back_out.open(back_dest, std::ios::out | std::ios::binary);
        back_out.write((char*)&splash, sizeof(splash));
        back_out.close();
    }
    else {
        return result_FAIL;
    }

    std::ofstream dst_splash;
    std::ifstream src_splash(addr, std::ios::binary);
    dst_splash.open(out_dest, std::ios::binary);
    if (!dst_splash) {
        MLOGE(common::diag_daemon, StartupSplashCopy_NoFile, "out_splash.img");
        return result_FAIL;
    }

    if (!(dst_splash << src_splash.rdbuf())) {
        MLOGE(common::diag_daemon, StartupSplashCopy_Fail_copy, out_dest);
        return result_FAIL;
    }
    else {
        dst_splash.close();
        src_splash.close();
    }
    if (storeBackup(out_dest, tmp_dest)) {
        std::ifstream back_in;
        back_in.open(back_dest, std::ios::in | std::ios::binary);
        BackupData tmp;
        back_in.read((char*)&tmp, sizeof(tmp));
        if (populateBackup(tmp_dest).backupChecksum == tmp.backupChecksum) {
            MLOGI(common::diag_daemon, StartupSplashCopy_crcSuccessStartup);
            MLOGI(common::diag_daemon, StartupSplashCopy_Success_copy, out_dest);
            remove(tmp_dest.c_str());
            return result_SUCCESS;
        }
        else {
            MLOGI(common::diag_daemon, StartupSplashCopy_crcFailStartup);
            return result_FAIL;
        }
    }
    else {
        MLOGE(common::diag_daemon, StartupSplashCopy_writeBackupFail, tmp_dest);
        return result_FAIL;
    }
}

int BackupWorker::parseMessage(const std::string& message)
{
    MLOGD(common::diag_daemon, StartupSplashCopy_parseMessage);
    if (message == "diagService_Started") {
        return 0;
    }
    else if (message.substr(0, message.find(":")) == "requestUpdate_Splash") {
        return 1;
    }
    else if (message.substr(0, message.find(":")) == "requestUpdate_StartupAnime") {
        return 2;
    }
    else if (message.substr(0, message.find(":")) == "getCurrentFileName_SS") {
        return 3;
    }
    else if (message.substr(0, message.find(":")) == "getCurrentFileName_SA") {
        return 4;
    }
    else if (message.substr(0, message.find(":")) == "request_check_SSSAdata") {
        return 5;
    }
    else if (message.substr(0, message.find(":")) == "get_eFuseStatus") {
        return 6;
    }
    else if (message.substr(0, message.find(":")) == "requestUpdate_SubPartition") {
        return 7;
    }
    else if (message.substr(0, message.find(":")) == "request_check_subpartitiondata") {
        return 8;
    }
    else if (message.substr(0, message.find(":")) == "request_write_me-devinfo") {
        return 9;
    }
    else {
        return 99;
    }
}

bool BackupWorker::storePartitionTmp(int partition)
{
    return mMeDevInfoDevice.storePartitionTmp(partition);
}

int BackupWorker::updateMdevInfo(int partition_num, const std::string& source,
    bool remove_flag)
{
    if (mMeDevInfoDevice.storePartition(partition_num, source)) {
        if (storePartitionTmp(partition_num)) {
            BackupData devinfo = populateBackup(mMeDevInfoConfig->getBackupTmpPath());
            if (devinfo.fileSize != 0) {
                std::ofstream back_out;
                back_out.open(mMeDevInfoConfig->getBackupPath(), std::ios::out | std::ios::binary);
                back_out.write((char*)&devinfo, sizeof(devinfo));
                back_out.close();

                if (remove_flag) {
                    removeMdevBackupTmp();
                }
                return result_SUCCESS;
            }
        }
    }
    MLOGW(common::diag_daemon, SubpartitionUpdate_UpdateMDEVFail);
    return result_FAIL;
}

int BackupWorker::checkMdevInfo(int partition)
{
    BackupData tmp, backup;

    backup = readBackup(mMeDevInfoConfig->getBackupPath());
    storePartitionTmp(partition);
    tmp = populateBackup(mMeDevInfoConfig->getBackupTmpPath());
    if (backup.fileChecksum != tmp.fileChecksum) {
        MLOGW(common::diag_daemon, SubpartitionUpdate_ChecksumMismatch, backup.fileChecksum,
            tmp.fileChecksum);
        removeMdevBackupTmp();
        return result_FAIL;
    }
    else if (std::string(backup.backupVersion) != "V01") {
        MLOGW(common::diag_daemon, SubpartitionUpdate_VersionMismatch);
        removeMdevBackupTmp();
        return result_FAIL;
    }
    removeMdevBackupTmp();
    return result_SUCCESS;
}

bool BackupWorker::writeMeDevinfo(const std::string& path)
{
    return mMeDevInfoDevice.storePartition(1, path);
}

void BackupWorker::removeMdevBackupTmp()
{
    (void)remove(mMeDevInfoConfig->getBackupTmpPath());
}

uint32_t BackupWorker::getBlocksCount(const char* bufSrc, uint32_t bufSize) const
{
    const uint32_t MAX_BLOCKS_COUNT = 400000;
    if (bufSrc == nullptr || bufSize < 36)
        return 0;
    uint32_t cntBlocks = bufSrc[32] + (bufSrc[33] << 8) + (bufSrc[34] << 16) +
        (static_cast<unsigned int>(bufSrc[35]) << 24);
    if (cntBlocks > MAX_BLOCKS_COUNT)
        cntBlocks = MAX_BLOCKS_COUNT;
    return cntBlocks;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
