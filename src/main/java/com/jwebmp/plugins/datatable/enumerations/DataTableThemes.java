package com.jwebmp.plugins.datatable.enumerations;

/**
 * All the themes for data tables
 */
public enum DataTableThemes {
    DataTables("dt", "dataTables", "jquery.dataTables"),
    Bootstrap("bs", "bootstrap"),
    Bootstrap4("bs4", "bootstrap4"),
    JQueryUI("jqui", "jqueryui"),
    ;

    private String data;
    private String filename;
    private String filenameOverride;

    DataTableThemes(String data, String filename) {
        this.data = data;
        this.filename = filename;
    }

    DataTableThemes(String data, String filename, String filenameOverride) {
        this.data = data;
        this.filename = filename;
        this.filenameOverride = filenameOverride;
    }

    /**
     * Returns the suffix of the npm theme build for this theme, such as {@code bs5} for
     * {@code datatables.net-bs5} and {@code datatables.net-buttons-bs5}. Only the DataTables 2.x builds that this
     * plugin declares as dependencies are supported by {@link com.jwebmp.plugins.datatable.DataTable#setTheme}.
     *
     * @return the npm suffix, or null when no supported npm build exists for this theme
     */
    public String getNpmSuffix() {
        return switch (this) {
            case DataTables -> "dt";
            case Bootstrap -> "bs5";
            case Bootstrap4, JQueryUI -> null;
        };
    }

    /**
     * Returns the short name data for the given theme
     *
     * @return
     */
    public String getData() {
        return data;
    }

    @Override
    public String toString() {
        return name().toLowerCase();
    }

    /**
     * Returns the filename portion of the data table
     *
     * @return
     */
    public String getFilename() {
        return filename;
    }

    /**
     * Returns the overriding name (data tables uses jquery. format plugins don't)
     *
     * @return
     */
    public String getFilenameOverride() {
        return filenameOverride;
    }
}
