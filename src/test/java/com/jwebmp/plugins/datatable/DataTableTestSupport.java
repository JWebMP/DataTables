package com.jwebmp.plugins.datatable;

import com.jwebmp.core.base.angular.client.AppUtils;
import com.jwebmp.core.base.angular.client.annotations.angular.NgApp;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.services.interfaces.IComponent;
import com.jwebmp.core.base.angular.services.NGApplication;
import com.jwebmp.core.base.angular.services.compiler.setup.AngularAppSetup;
import com.jwebmp.core.base.html.TableCell;
import com.jwebmp.core.base.html.TableHeaderCell;
import com.jwebmp.core.base.html.TableHeaderGroup;
import com.jwebmp.core.base.html.TableRow;
import com.jwebmp.plugins.datatable.enumerations.DataTableThemes;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Renders the generated Angular client the same way the application does: the component TypeScript through
 * {@code renderClassTs()} and the manifest through {@link AngularAppSetup#processPackageJsonFile}.
 */
final class DataTableTestSupport {
    private static final Pattern IMPORT_SOURCE =
            Pattern.compile("^import\\s+(?:[^'\\n]*?\\s+from\\s+)?'([^']*)'", Pattern.MULTILINE);

    private static JsonNode packageJson;

    private DataTableTestSupport() {}

    @NgComponent("datatable-test-bootstrap")
    public static class BootstrapTable extends DataTable<TableRow<?>, BootstrapTable> {
        public BootstrapTable() {
            super("bootstrapTable", header());
        }
    }

    @NgComponent("datatable-test-default")
    public static class DefaultThemeTable extends DataTable<TableRow<?>, DefaultThemeTable> {
        public DefaultThemeTable() {
            super("defaultThemeTable", header());
            setTheme(DataTableThemes.DataTables);
        }
    }

    @NgApp(value = "datatable-test-app", bootComponent = BootstrapTable.class)
    public static class TestApp extends NGApplication<TestApp> {}

    static TableHeaderGroup<?> header() {
        TableHeaderGroup<?> group = new TableHeaderGroup<>();
        group.add(new TableRow<>()
                .add(new TableHeaderCell<>().setText("Name"))
                .add(new TableHeaderCell<>().setText("Score")));
        return group;
    }

    /**
     * Adds the rows that the sort and filter scenarios are about: names with scores 3, 1 and 2.
     */
    static <T extends DataTable<TableRow<?>, T>> T withRows(T table) {
        String[][] rows = {{"Alpha", "3"}, {"Bravo", "1"}, {"Charlie", "2"}};
        for (String[] row : rows) {
            table.getBodyGroup().add(new TableRow<>().add(new TableCell<>(row[0])).add(new TableCell<>(row[1])));
        }
        return table;
    }

    /**
     * Renders the TypeScript class file of the table.
     */
    static String renderTs(DataTable<?, ?> table) {
        prepare();
        table.toString(0);
        return table.renderClassTs().toString();
    }

    /**
     * Renders the HTML template markup of the table.
     */
    static String renderMarkup(DataTable<?, ?> table) {
        prepare();
        return table.toString(0);
    }

    private static void prepare() {
        IComponent.getCurrentAppFile().set(AppUtils.getAppPath(TestApp.class));
        IComponent.app.set(new TestApp());
    }

    /**
     * The package.json that the application generates, parsed.
     */
    static synchronized JsonNode packageJson() throws IOException {
        if (packageJson == null) {
            new AngularAppSetup(new TestApp()).processPackageJsonFile(TestApp.class);
            var file = AppUtils.getAppPackageJsonPath(TestApp.class, false);
            // the template renders the empty overrides object with a stray blank line, which is valid JSON
            packageJson = JsonMapper.builder().build().readTree(Files.readString(file.toPath()));
        }
        return packageJson;
    }

    /**
     * Every module specifier that the TypeScript imports, in order, subpaths included.
     */
    static Set<String> importSources(String typeScript) {
        Set<String> sources = new LinkedHashSet<>();
        Matcher matcher = IMPORT_SOURCE.matcher(typeScript);
        while (matcher.find()) {
            sources.add(matcher.group(1));
        }
        return sources;
    }

    /**
     * The npm package of a module specifier: {@code datatables.net-buttons/js/buttons.html5.mjs} is
     * {@code datatables.net-buttons}, {@code @angular/core} is {@code @angular/core}.
     */
    static String packageOf(String specifier) {
        String[] parts = specifier.split("/");
        return specifier.startsWith("@") ? parts[0] + "/" + parts[1] : parts[0];
    }
}
