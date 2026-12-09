package com.jwebmp.plugins.datatable.enumerations;

public enum DataTablePlugins {
    AutoFill("autoFill", true, true, "node_modules/datatables.net-autofill/js/dataTables.autoFill.min.js"),

    Buttons("buttons", true, true, "node_modules/datatables.net-buttons/js/dataTables.buttons.min.js"),

    ColReorder(
            "colReorder",
            "colreorder",
            true,
            true,
            "node_modules/datatables.net-colreorder/js/dataTables.colReorder.min.js"),
    FixedColumns(
            "fixedColumns",
            "fixedcolumns",
            true,
            true,
            "node_modules/datatables.net-fixedcolumns/js/dataTables.fixedColumns.min.js"),
    FixedHeader(
            "fixedHeader",
            "fixedheader",
            true,
            true,
            "node_modules/datatables.net-fixedheader/js/dataTables.fixedHeader.min.js"),
    KeyTable(
            "keyTable",
            "keytable",
            true,
            true,
            "node_modules/datatables.net-keytable/js/dataTables.keyTable.min.js"),
    Responsive("responsive", true, true, "node_modules/datatables.net-responsive/js/dataTables.responsive.min.js"),
    RowGroup(
            "rowGroup",
            "rowgroup",
            true,
            true,
            "node_modules/datatables.net-rowgroup/js/dataTables.rowGroup.min.js"),
    RowReorder(
            "rowReorder",
            "rowreorder",
            true,
            true,
            "node_modules/datatables.net-rowreorder/js/dataTables.rowReorder.min.js"),
    Scroller("scroller", true, true, "node_modules/datatables.net-scroller/js/dataTables.scroller.min.js"),
    Select("select", true, true, "node_modules/datatables.net-select/js/dataTables.select.min.js"),
    Sortable("sortable", false, false, null),
    ;

    private String filename;
    private String directoryName;
    private boolean isPlugin;
    private boolean isCss;
    private String pluginRootJSPath;

    DataTablePlugins(String filename) {
        this(filename, false);
    }

    DataTablePlugins(String filename, boolean isPlugin) {
        this(filename, isPlugin, false);
    }

    DataTablePlugins(String filename, boolean isPlugin, boolean isCss) {
        this(filename, isPlugin, isCss, null);
    }

    DataTablePlugins(String filename, boolean isPlugin, boolean isCss, String pluginRootJSPath) {
        this(filename, filename, isPlugin, isCss, pluginRootJSPath);
    }

    DataTablePlugins(String filename, String directoryName, boolean isPlugin, boolean isCss, String pluginRootJSPath) {
        this.pluginRootJSPath = pluginRootJSPath;
        this.directoryName = directoryName;
        this.filename = filename;
        this.isPlugin = isPlugin;
        this.isCss = isCss;
    }

    /**
     * @return the file name of the plugin script or stylesheet
     */
    public String getFilename() {
        return filename;
    }

    /**
     * @return {@code true} when this entry is an extension plugin rather than the core library
     */
    public boolean isPlugin() {
        return isPlugin;
    }

    /**
     * @return {@code true} when this entry is a stylesheet
     */
    public boolean isCss() {
        return isCss;
    }

    /**
     * @return the root path of the plugin script
     */
    public String getPluginRootJSPath() {
        return pluginRootJSPath;
    }

    /**
     * @return the directory the plugin is delivered in
     */
    public String getDirectoryName() {
        return directoryName;
    }
}
