#include "OpenEncryptedDialog.h"

#include <QFileSystemModel>
#include <QMessageBox>
#include <QSortFilterProxyModel>

namespace {
    class ProxyModel : public QSortFilterProxyModel
    {
    protected:
        bool filterAcceptsRow(int sourceRow, const QModelIndex &sourceParent) const override
        {
            QModelIndex index = sourceModel()->index(sourceRow, 0, sourceParent);
            QFileSystemModel *fileModel = qobject_cast<QFileSystemModel *>(sourceModel());
            return !fileModel->fileName(index).endsWith("_enckey.enc")
                   && QSortFilterProxyModel::filterAcceptsRow(sourceRow, sourceParent);
        }
    };
}

OpenEncryptedDialog::OpenEncryptedDialog(QWidget *parent, QString workingDir)
    : QFileDialog(parent, "Select encrypted logs", workingDir, "Encrypted logs (*.enc)")
{
    setProxyModel(new ProxyModel());
    setFileMode(QFileDialog::ExistingFile);
}

const QFileInfo &OpenEncryptedDialog::logFileInfo() const
{
    return mLogFileInfo;
}

const QFileInfo &OpenEncryptedDialog::keyFileInfo() const
{
    return mKeyFileInfo;
}

void OpenEncryptedDialog::accept()
{
    QFileInfo selectedFile(selectedFiles()[0]);
    if (!selectedFile.isDir()) {
        mLogFileInfo = selectedFile;
        mKeyFileInfo = QFileInfo(mLogFileInfo.path() + "/" + mLogFileInfo.baseName() + "_enckey.enc");
        if (!mKeyFileInfo.exists()) {
            QMessageBox::critical(this, "File not found", "Can't find " + mKeyFileInfo.fileName());
            return;
        }
    }

    QFileDialog::accept();
}
