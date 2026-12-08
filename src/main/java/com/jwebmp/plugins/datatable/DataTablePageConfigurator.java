package com.jwebmp.plugins.datatable;

import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.plugins.PluginStatus;
import com.jwebmp.core.services.IPage;
import com.jwebmp.core.services.IPageConfigurator;
import com.jwebmp.plugins.datatable.enumerations.DataTablesSortables;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * DataTables page configurator — registers DataTables.net dependencies for
 * advanced interactive HTML tables with sorting, filtering, pagination, and extensions.
 * <p>
 * <b>Dependency set.</b> A {@link DataTable} imports the theme build ({@code datatables.net-bs5} by default,
 * {@code datatables.net-dt} for {@link com.jwebmp.plugins.datatable.enumerations.DataTableThemes#DataTables}) and the
 * thirteen matching extension packages, so both families are declared here. The Angular plugin collects
 * {@code @TsDependency} from every scanned class and cannot attach it to a component's theme selection, therefore the
 * unused theme family is installed too (install size only; the bundle contains just the imported theme).
 * <p>
 * <b>Version line.</b> Everything is held on the DataTables 2.x line (baseline 2.3.8). The extension packages version
 * independently of the core and their newest majors (for example {@code datatables.net-buttons-bs5} 4.x,
 * {@code datatables.net-fixedcolumns-bs5} 6.x, {@code datatables.net-datetime} 2.x) depend on
 * {@code datatables.net-bs5@^3}; mixing them with a 2.x core installs two copies of {@code datatables.net} and the
 * extensions then register against the wrong one. The ranges below are the newest releases whose declared core
 * dependency is satisfied by 2.x, and the core builds carry an npm override as a second guard. Moving to the 3.x core
 * means moving every package here to its 3.x-compatible major in one change.
 */
@PluginInformation(
        pluginName = "Data Tables",
        pluginUniqueName = "data-tables",
        pluginDescription =
                "DataTables is a jQuery plug-in that adds advanced interaction controls to HTML tables — sorting, filtering, pagination, AJAX data loading, and dozens of extensions.",
        pluginVersion = "2.3.8",
        pluginDependancyUniqueIDs = "jquery",
        pluginCategories = "jquery, datatables, tables, ui, web, framework",
        pluginSubtitle =
                "Advanced interaction controls for HTML tables with sorting, filtering, pagination, and extensions.",
        pluginGitUrl = "https://github.com/JWebMP/JWebMP",
        pluginSourceUrl = "https://datatables.net/",
        pluginWikiUrl = "https://datatables.net/manual/",
        pluginOriginalHomepage = "https://www.datatables.net/",
        pluginDownloadUrl = "https://mvnrepository.com/artifact/com.jwebmp.plugins/data-tables",
        pluginIconUrl = "",
        pluginIconImageUrl = "",
        pluginLastUpdatedDate = "2026/05/04",
        pluginGroupId = "com.jwebmp.plugins",
        pluginArtifactId = "data-tables",
        pluginModuleName = "com.jwebmp.plugins.datatable",
        pluginStatus = PluginStatus.Released)
// Core line: DataTables 2.x. The three theme builds are pinned with "overrides" so that every extension, which
// declares its own range on the theme build, resolves to the one datatables.net copy (see the class comment).
@TsDependency(value = "datatables.net", version = "^2.3.8", overrides = true)
@TsDependency(value = "datatables.net-dt", version = "^2.3.8", overrides = true)
@TsDependency(value = "datatables.net-bs5", version = "^2.3.8", overrides = true)
@TsDependency(value = "datatables.net-datetime", version = "^1.6.3")
@TsDependency(value = "datatables.net-buttons", version = "^3.2.6")
@TsDependency(value = "jszip", version = "^3.10.1")
@TsDependency(value = "pdfmake", version = "^0.3.7")
@TsDependency(value = "datatables.net-autofill-bs5", version = "^2.7.1")
@TsDependency(value = "datatables.net-buttons-bs5", version = "^3.2.6")
@TsDependency(value = "datatables.net-colreorder-bs5", version = "^2.1.2")
@TsDependency(value = "datatables.net-fixedcolumns-bs5", version = "^5.0.5")
@TsDependency(value = "datatables.net-fixedheader-bs5", version = "^4.0.6")
@TsDependency(value = "datatables.net-responsive-bs5", version = "^3.0.8")
@TsDependency(value = "datatables.net-rowgroup-bs5", version = "^1.6.0")
@TsDependency(value = "datatables.net-rowreorder-bs5", version = "^1.5.1")
@TsDependency(value = "datatables.net-scroller-bs5", version = "^2.4.3")
@TsDependency(value = "datatables.net-searchbuilder-bs5", version = "^1.8.4")
@TsDependency(value = "datatables.net-searchpanes-bs5", version = "^2.3.5")
@TsDependency(value = "datatables.net-select-bs5", version = "^3.1.3")
@TsDependency(value = "datatables.net-staterestore-bs5", version = "^1.4.3")
@TsDependency(value = "datatables.net-autofill-dt", version = "^2.7.1")
@TsDependency(value = "datatables.net-buttons-dt", version = "^3.2.6")
@TsDependency(value = "datatables.net-colreorder-dt", version = "^2.1.2")
@TsDependency(value = "datatables.net-fixedcolumns-dt", version = "^5.0.5")
@TsDependency(value = "datatables.net-fixedheader-dt", version = "^4.0.6")
@TsDependency(value = "datatables.net-responsive-dt", version = "^3.0.8")
@TsDependency(value = "datatables.net-rowgroup-dt", version = "^1.6.0")
@TsDependency(value = "datatables.net-rowreorder-dt", version = "^1.5.1")
@TsDependency(value = "datatables.net-scroller-dt", version = "^2.4.3")
@TsDependency(value = "datatables.net-searchbuilder-dt", version = "^1.8.4")
@TsDependency(value = "datatables.net-searchpanes-dt", version = "^2.3.5")
@TsDependency(value = "datatables.net-select-dt", version = "^3.1.3")
@TsDependency(value = "datatables.net-staterestore-dt", version = "^1.4.3")
public class DataTablePageConfigurator implements IPageConfigurator<DataTablePageConfigurator> {
    private static Set<DataTablesSortables> sortables;

    /**
     * Returns the sortables to apply
     *
     * @return
     */
    public static Set<DataTablesSortables> getSortables() {
        if (DataTablePageConfigurator.sortables == null) {
            DataTablePageConfigurator.sortables = new LinkedHashSet<>();
        }
        return DataTablePageConfigurator.sortables;
    }

    @Override
    public IPage<?> configure(IPage<?> page) {
        return page;
    }

    @Override
    public boolean enabled() {
        return true;
    }
}
