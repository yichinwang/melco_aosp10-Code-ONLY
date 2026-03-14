#include "LogExtractor.h"

LogExtractor::LogExtractor()
    : mReader(archive_read_new(), archive_read_free)
    , mWriter(archive_write_disk_new(), archive_write_free)
{
    archive_read_support_format_tar(mReader.get());
    archive_read_support_filter_gzip(mReader.get());
}

bool LogExtractor::extract(const QByteArray &archive, const QString &dirPath, QString &errorMsg)
{
    int result = archive_read_open_memory(mReader.get(), archive.data(), archive.size());
    if (result < ARCHIVE_WARN) {
        errorMsg = archive_error_string(mReader.get());
        return false;
    }

    archive_entry *entry = nullptr;
    while ((result = archive_read_next_header(mReader.get(), &entry)) != ARCHIVE_EOF) {
        if (result < ARCHIVE_WARN) {
            errorMsg = archive_error_string(mReader.get());
            return false;
        }

        if (!extractFile(entry, dirPath, errorMsg)) {
            return false;
        }
    }

    return true;
}

bool LogExtractor::extractFile(archive_entry *entry, const QString &dirPath, QString &errorMsg)
{
    QString fullPath = dirPath + "/" + archive_entry_pathname(entry);
    archive_entry_set_pathname(entry, fullPath.toUtf8().data());

    int result = archive_write_header(mWriter.get(), entry);
    if (result < ARCHIVE_WARN) {
        errorMsg = archive_error_string(mWriter.get());
        return false;
    }

    if (archive_entry_size(entry) > 0) {
        if (!copyData(errorMsg)) {
            return false;
        }
    }

    result = archive_write_finish_entry(mWriter.get());
    if (result < ARCHIVE_WARN) {
        errorMsg = archive_error_string(mWriter.get());
        return false;
    }

    return true;
}

bool LogExtractor::copyData(QString &errorMsg)
{    const void *buffer;
     size_t size;
     la_int64_t offset;

     int result = ARCHIVE_OK;
     while ((result = archive_read_data_block(mReader.get(), &buffer, &size, &offset)) != ARCHIVE_EOF) {
         if (result < ARCHIVE_OK) {
             errorMsg = archive_error_string(mReader.get());
             return false;
         }

         result = archive_write_data_block(mWriter.get(), buffer, size, offset);
         if (result < ARCHIVE_OK) {
             errorMsg = archive_error_string(mWriter.get());
             return false;
         }
     }

     return true;
}
