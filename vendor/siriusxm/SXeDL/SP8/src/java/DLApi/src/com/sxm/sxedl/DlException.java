package com.sxm.sxedl;

import java.io.IOException;

public class DlException extends IOException {
    public DlException() {
        super();
    }

    public DlException(String detailMessage) {
        super(detailMessage);
    }

    public DlException(String message, Throwable cause) {
        super(message, cause);
    }

    public DlException(Throwable cause) {
        super(cause);
    }
}
