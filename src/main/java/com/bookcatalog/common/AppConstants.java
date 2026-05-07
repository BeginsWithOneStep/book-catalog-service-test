package com.bookcatalog.common;

public final class AppConstants {

    private AppConstants() {}

    // ========== HTTP Status Codes ==========
    public static final int CODE_SUCCESS = 200;
    public static final int CODE_BAD_REQUEST = 400;
    public static final int CODE_NOT_FOUND = 404;
    public static final int CODE_ERROR = 500;

    // ========== Response Messages ==========
    public static final String MSG_SUCCESS = "success";
    public static final String MSG_NOT_FOUND = " not found: ";

    // ========== Validation Messages ==========
    public static final String VALIDATION_TITLE_REQUIRED = "Book title is required";
    public static final String VALIDATION_NAME_REQUIRED = "Catalog name is required";
    public static final String MSG_CATALOG_NOT_FOUND = "Catalog not found: ";

    // ========== Business Constants ==========
    public static final long INITIAL_ID = 1L;
}
