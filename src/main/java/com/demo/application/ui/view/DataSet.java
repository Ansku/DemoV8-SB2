package com.demo.application.ui.view;

/**
 * Enumerates the data sources available in views that support toggling between
 * mock (in-memory) data and database-backed data.
 */
public enum DataSet {

    /** In-memory mock data. */
    MOCK,

    /** Data loaded from the database via the application data cache. */
    DATABASE
}
