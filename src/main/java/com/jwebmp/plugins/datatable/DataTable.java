package com.jwebmp.plugins.datatable;

import com.jwebmp.core.base.angular.client.annotations.constructors.NgConstructorParameter;
import com.jwebmp.core.base.angular.client.annotations.functions.NgOnDestroy;
import com.jwebmp.core.base.angular.client.annotations.references.NgComponentReference;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.structures.NgField;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDevDependency;
import com.jwebmp.core.base.angular.client.services.EventBusListenerDirective;
import com.jwebmp.core.base.angular.client.services.interfaces.AnnotationUtils;
import com.jwebmp.core.base.angular.client.services.interfaces.IComponent;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.client.services.interfaces.INgServiceProvider;
import com.jwebmp.core.base.html.*;
import com.jwebmp.core.plugins.ComponentInformation;
import com.jwebmp.plugins.datatable.enumerations.DataTableButtons;
import com.jwebmp.plugins.datatable.enumerations.DataTableThemes;
import com.jwebmp.plugins.datatable.options.DataTableOptions;
import com.jwebmp.plugins.datatable.options.buttons.DataTablesButtonButtonsOptions;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Objects;

import static com.jwebmp.core.base.angular.client.services.interfaces.AnnotationUtils.getNgComponentReference;

/**
 * The JWDataTable implementation
 *
 * @param <T> The table row type this table reflects
 * @param <J>
 * @author MMagon
 * @version 1.0
 * @since 2014 09 30
 */
@SuppressWarnings("MissingClassJavaDoc")
@ComponentInformation(
        name = "Data Tables",
        description = "The core data tables component",
        url = "https://www.datatables.net/")
@TsDevDependency(value = "@types/pdfmake", version = "*")
@NgImportReference(value = "jszip", reference = "jszip", wrapValueInBraces = false)
@NgImportReference(value = "pdfmake", reference = "pdfmake", wrapValueInBraces = false)
@NgImportReference(value = "DateTime", reference = "datatables.net-datetime", wrapValueInBraces = false)
@NgImportReference(value = "ElementRef, ViewChild", reference = "@angular/core")
@NgImportReference(value = "Location", reference = "@angular/common")
@NgConstructorParameter("public location: Location")
@NgField("@ViewChild('datatable')\n" + "  private tableRef? : ElementRef;")
@NgField("private datatable? :any;")
@NgImportReference(value = "Subscription", reference = "rxjs")
@NgField("private subscription? : Subscription")
@NgOnDestroy("this.subscription?.unsubscribe();")
@NgOnDestroy("this.datatable?.destroy();")
@NgImportReference(value = "ChangeDetectorRef", reference = "@angular/core")
@NgConstructorParameter("private cdref : ChangeDetectorRef")
@NgComponentReference(EventBusListenerDirective.class)
public abstract class DataTable<T extends TableRow<?>, J extends DataTable<T, J>> extends Table<J>
        implements IDataTable<T, J>, INgComponent<J> {
    /**
     * The extension packages that exist as a {@code datatables.net-<name>-<theme>} build for every supported theme.
     */
    private static final List<String> THEME_EXTENSIONS = List.of(
            "autofill",
            "buttons",
            "colreorder",
            "fixedcolumns",
            "fixedheader",
            "responsive",
            "rowgroup",
            "rowreorder",
            "scroller",
            "searchbuilder",
            "searchpanes",
            "select",
            "staterestore");

    /**
     * The theme independent Buttons modules that ship inside {@code datatables.net-buttons}.
     */
    private static final List<String> BUTTONS_MODULES =
            List.of("buttons.colVis.mjs", "buttons.html5.mjs", "buttons.print.mjs");

    private static final char NEW_LINE = (char) 10;

    private INgServiceProvider<?> dataService;

    /**
     * The theme build that is imported into the generated component, Bootstrap 5 unless changed
     */
    private DataTableThemes theme = DataTableThemes.Bootstrap;

    private DataTableOptions<?> options;
    /**
     * The header grouping for a data table
     */
    private TableHeaderGroup<?> headerGroup;
    /**
     * The footer grouping for a data table
     */
    private TableFooterGroup<?> footerGroup;
    /**
     * The table grouping for a data table
     */
    private TableBodyGroup<?> bodyGroup;
    /**
     * The caption item for a table
     */
    private TableCaption<?> captionOfTable;

    /**
     * Construct a new interactive table that is theme compatible, with cell spacing and padding as 0. Sets dynamic feature to disabled
     * <p>
     *
     * @param headerGroup The table header group creating for
     */
    public DataTable(String id, TableHeaderGroup<?> headerGroup) {
        this(id, headerGroup, null);
    }

    public DataTable(String id, TableHeaderGroup<?> headerGroup, INgServiceProvider<?> dataService) {
        setHeaderGroup(headerGroup);
        setID(id);
        this.dataService = dataService;
        if (this.dataService != null) {
            addConfiguration(
                    AnnotationUtils.getNgComponentReference((Class<? extends IComponent<?>>) dataService.getClass()));
        }
    }

    @Override
    public List<NgComponentReference> getComponentReferences() {
        List<NgComponentReference> out = INgComponent.super.getComponentReferences();
        if (this.dataService != null) {
            out.add(getNgComponentReference((Class<? extends IComponent<?>>) this.dataService.getClass()));
        }
        return out;
    }

    /**
     * Returns this class as a trimmed down accessor for ease of use
     *
     * @return
     */
    public IDataTable<T, J> asMe() {
        return this;
    }

    @Override
    public List<String> globalFields() {
        return List.of(
                //  "declare var $:any;"
                );
    }

    @Override
    protected void init() {
        addAttribute("#datatable", "");
        super.init();
    }

    /**
     * Whether the table markup itself is rendered; subclasses may override to suppress it.
     *
     * @return {@code true} by default
     */
    public boolean renderTable() {
        return true;
    }

    /**
     * The theme build of DataTables that is imported into the generated component.
     *
     * @return the theme, {@link DataTableThemes#Bootstrap} (the {@code -bs5} packages) unless changed
     */
    @NotNull
    public DataTableThemes getTheme() {
        return theme;
    }

    /**
     * Selects the theme build of DataTables that the generated component imports. Bootstrap (the default) imports
     * {@code datatables.net-bs5} and the {@code -bs5} extensions, DataTables imports {@code datatables.net-dt} and the
     * {@code -dt} extensions. No stylesheet is added: the theme's CSS ({@code dataTables.bootstrap5.css} or
     * {@code dataTables.dataTables.css}) is supplied by the application.
     *
     * @param theme {@link DataTableThemes#Bootstrap} or {@link DataTableThemes#DataTables}
     * @return this table
     * @throws NullPointerException     when the theme is null
     * @throws IllegalArgumentException when the theme has no supported npm build ({@link DataTableThemes#Bootstrap4},
     *                                  {@link DataTableThemes#JQueryUI})
     */
    @SuppressWarnings("unchecked")
    @NotNull
    public J setTheme(@NotNull DataTableThemes theme) {
        Objects.requireNonNull(theme, "A data table theme is required");
        if (theme.getNpmSuffix() == null) {
            throw new IllegalArgumentException("DataTables theme " + theme + " has no supported npm build; use "
                    + DataTableThemes.Bootstrap + " or " + DataTableThemes.DataTables);
        }
        this.theme = theme;
        return (J) this;
    }

    /**
     * Renders the theme dependent imports. The core and every extension are imported for the selected theme only.
     * They are rendered as plain statements because the generated component imports of a side effect module cannot be
     * expressed through {@code @NgImportReference(direct = true)}, which the component renderer turns into
     * {@code import {name} from ''}.
     */
    @Override
    public String renderBeforeClass() {
        String suffix = theme.getNpmSuffix();
        StringBuilder out = new StringBuilder();
        out.append("import DataTable from 'datatables.net-").append(suffix).append("';").append(NEW_LINE);
        for (String extension : THEME_EXTENSIONS) {
            out.append("import 'datatables.net-")
                    .append(extension)
                    .append('-')
                    .append(suffix)
                    .append("';")
                    .append(NEW_LINE);
        }
        for (String module : BUTTONS_MODULES) {
            out.append("import 'datatables.net-buttons/js/").append(module).append("';").append(NEW_LINE);
        }
        return out.toString();
    }

    @Override
    public List<String> onInit() {
        List<String> out = INgComponent.super.onInit();
        out.add(
                // "\t\tthis." + getServiceName() + ".checkData();\n" +
                "\t\tthis.subscription =  this." + getServiceName() + ".onUpdate\n" + ""
                        + "\t\t.subscribe(data => {\n"
                        + "\t\t\t if (data) {\n"
                        +
                        //   "                alert('new data in');\n" +
                        "\t\t\t\tthis.cdref.detectChanges();\n"
                        +
                        //   "\t\t\t\tthis.isNew = true;\n" +
                        // "\t\t\t\tthis.datatable.destroy();" +

                        (!renderTable()
                                ? ""
                                : "\t\t\t\tsetTimeout(()=> {\n"
                                        + "                     this.datatable = new DataTable('#' + this.tableRef?.nativeElement.id, {...this.dtOptions});\n"
                                        + "                },50);\n")
                        + "\t\t\t}\n"
                        + "\t\t});\n");
        return out;
    }

    @Override
    public List<String> methods() {
        List<String> out = INgComponent.super.methods();
        out.add("""
                public renderTable() {
                        this.datatable = new DataTable('#' + this.tableRef?.nativeElement.id, {...this.dtOptions});
                }
                """);

        return out;
    }

    @Override
    public List<String> constructorBody() {
        List<String> out = INgComponent.super.constructorBody();

        //	out.add("this." + getServiceName() + ".checkData();");
        return out;
    }

    @Override
    public List<String> afterViewInit() {
        List<String> strings = INgComponent.super.afterViewInit();
        strings.add("this." + getServiceName() + ".checkData();");
        return strings;
    }

    @Override
    public List<String> afterViewChecked() {
        List<String> out = INgComponent.super.afterViewInit();
        /*	out.add("if(this.isNew && this." + getServiceName() + "." + dataService.getAnnotation().variableName() + ".length > 0) {\n" +
        "            try {\n" +
        "                this.datatable = $('#' + this.tableRef?.nativeElement.id).DataTable({\n" +
        "                    ...this.dtOptions\n" +
        "                });\n" +
        "            } catch (e) {\n" +
        "                console.log('error on dt', e);\n" +
        "            }\n" +
        "            this.isNew = false;\n" +
        "        }");*/
        // out.add("this." + getServiceName() + ".fetchData();");
        return out;
    }

    @Override
    public List<String> afterContentChecked() {
        List<String> out = INgComponent.super.afterContentChecked();
        // out.add("this.cdref.detectChanges();");
        return out;
    }

    /**
     * Creates a new row with the variable 'data' available
     *
     * @return
     */
    @Override
    public TableRow<?> addDataRow() {
        return addDataRow("data");
    }

    /**
     * Creates a new row with the variable 'data' available
     *
     * @return
     */
    @Override
    public TableRow<?> addDataRow(String innerLoopVariableName) {
        // addAttribute("*ngIf",getServiceName() + "." + dataService.getAnnotation().variableName() + "[0]");
        TableRow<?> tableRow = new TableRow<>()
                .addAttribute(
                        "*ngFor",
                        "let " + innerLoopVariableName + " of " + getServiceName() + "."
                                + dataService.getAnnotation().variableName());
        getBodyGroup().add(tableRow);
        return tableRow;
    }

    @Override
    public List<String> fields() {
        List<String> out = INgComponent.super.fields();
        out.add("private dtOptions :any = " + getOptions().toJson() + ";");
        return out;
    }

    /**
     * Whether the data service provider is reset when the Angular component is destroyed.
     *
     * @return {@code true} by default; override to keep the provider state between navigations
     */
    public boolean resetProviderOnDestroy() {
        return true;
    }

    @Override
    public List<String> onDestroy() {
        List<String> out = INgComponent.super.onDestroy();
        if (resetProviderOnDestroy()) {
            out.add("this." + getServiceName() + ".reset();");
        }
        return out;
    }

    @Override
    public DataTableOptions<?> getOptions() {
        if (options == null) {
            options = new DataTableOptions<>();
        }
        return options;
    }

    /**
     * Adds the Buttons extension copy button to the table.
     *
     * @param className optional CSS class for the button, ignored when {@code null}
     * @return this component
     */
    @SuppressWarnings("unchecked")
    @NotNull
    public J addCopyButton(String className) {
        DataTablesButtonButtonsOptions dt = new DataTablesButtonButtonsOptions<>().setExtend(DataTableButtons.Copy);
        if (className != null) {
            dt.setClassName(className);
        }
        getOptions().getButtons().add(dt);
        return (J) this;
    }

    /**
     * Adds the Buttons extension CSV export button to the table.
     *
     * @param className optional CSS class for the button, ignored when {@code null}
     * @return this component
     */
    @SuppressWarnings("unchecked")
    @NotNull
    public J addCsvButton(String className) {
        DataTablesButtonButtonsOptions dt = new DataTablesButtonButtonsOptions<>().setExtend(DataTableButtons.Csv);
        if (className != null) {
            dt.setClassName(className);
        }
        getOptions().getButtons().add(dt);
        return (J) this;
    }

    /**
     * Adds the Buttons extension Excel export button to the table.
     *
     * @param className optional CSS class for the button, ignored when {@code null}
     * @return this component
     */
    @SuppressWarnings("unchecked")
    @NotNull
    public J addExcelButton(String className) {
        DataTablesButtonButtonsOptions dt = new DataTablesButtonButtonsOptions<>().setExtend(DataTableButtons.Excel);
        if (className != null) {
            dt.setClassName(className);
        }
        getOptions().getButtons().add(dt);
        return (J) this;
    }

    /**
     * Adds the Buttons extension PDF export button to the table.
     *
     * @param className optional CSS class for the button, ignored when {@code null}
     * @return this component
     */
    @SuppressWarnings("unchecked")
    @NotNull
    public J addPdfButton(String className) {
        DataTablesButtonButtonsOptions dt = new DataTablesButtonButtonsOptions<>().setExtend(DataTableButtons.Pdf);
        if (className != null) {
            dt.setClassName(className);
        }
        getOptions().getButtons().add(dt);
        return (J) this;
    }

    /**
     * Adds the Buttons extension print button to the table.
     *
     * @param className optional CSS class for the button, ignored when {@code null}
     * @return this component
     */
    @SuppressWarnings("unchecked")
    @NotNull
    public J addPrintButton(String className) {
        DataTablesButtonButtonsOptions dt = new DataTablesButtonButtonsOptions<>().setExtend(DataTableButtons.Print);
        if (className != null) {
            dt.setClassName(className);
        }
        getOptions().getButtons().add(dt);
        return (J) this;
    }

    /**
     * Gets the header group for this Data Table
     *
     * @return
     */
    @Override
    @NotNull
    public TableHeaderGroup<?> getHeaderGroup() {
        if (headerGroup == null) {
            setHeaderGroup(new TableHeaderGroup<>());
        }
        return headerGroup;
    }

    /**
     * Sets the header group for this table
     * <p>
     *
     * @param headerGroup
     */
    @Override
    @SuppressWarnings({"unchecked"})
    @NotNull
    public J setHeaderGroup(TableHeaderGroup<?> headerGroup) {
        getChildren().remove(this.headerGroup);
        this.headerGroup = headerGroup;
        if (!getChildren().contains(headerGroup)) {
            add(headerGroup);
        }

        return (J) this;
    }

    /**
     * Gets the footer group for this data table
     *
     * @return
     */
    @Override
    @NotNull
    public TableFooterGroup<?> getFooterGroup() {
        if (footerGroup == null) {
            setFooterGroup(new TableFooterGroup<>());
        }
        return footerGroup;
    }

    /**
     * sets the footer group for this table
     * <p>
     *
     * @param footerGroup
     */
    @Override
    @SuppressWarnings({"unchecked"})
    @NotNull
    public J setFooterGroup(TableFooterGroup<?> footerGroup) {
        getChildren().remove(this.footerGroup);
        this.footerGroup = footerGroup;
        if (!getChildren().contains(footerGroup)) {
            add(footerGroup);
        }
        return (J) this;
    }

    /**
     * Gets the body group for this data table
     *
     * @return
     */
    @Override
    @NotNull
    public TableBodyGroup<?> getBodyGroup() {
        if (bodyGroup == null) {
            setBodyGroup(new TableBodyGroup<>());
        }
        return bodyGroup;
    }

    /**
     * Returns the Table Caption associated with this object plus positioning utilities
     *
     * @return
     */
    @Override
    public TableCaption<?> getCaptionOfTable() {
        if (captionOfTable == null) {
            setCaptionOfTable(new TableCaption<>(null));
        }
        return captionOfTable;
    }

    /**
     * Sets the caption for the table
     *
     * @param captionOfTable
     */
    @Override
    @SuppressWarnings({"unchecked"})
    @NotNull
    public J setCaptionOfTable(TableCaption<?> captionOfTable) {
        this.captionOfTable = captionOfTable;
        return (J) this;
    }

    /**
     * Sets the body group for the table
     * <p>
     *
     * @param bodyGroup
     */
    @Override
    @SuppressWarnings({"unchecked"})
    @NotNull
    public J setBodyGroup(TableBodyGroup<?> bodyGroup) {
        bodyGroup.setID(getID() + "_bodygroup");
        getChildren().remove(this.bodyGroup);
        this.bodyGroup = bodyGroup;
        if (!getChildren().contains(bodyGroup)) {
            add(bodyGroup);
        }
        return (J) this;
    }

    /**
     * The name of the Angular data service injected into the component.
     *
     * @return the reference name of the configured data service, or {@code dataTableDataService} when none is set
     */
    public String getServiceName() {
        if (dataService == null) {
            return "dataTableDataService";
        }
        return dataService.getAnnotation().referenceName();
    }
}
