package io.jenkins.plugins.datatables;

import static io.jenkins.plugins.datatables.TableColumn.*;
import static io.jenkins.plugins.datatables.assertions.Assertions.*;
import static net.javacrumbs.jsonunit.assertj.JsonAssertions.*;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests the classes {@link TableColumn} and {@link ColumnBuilder}.
 *
 * @author Ullrich Hafner
 */
class TableColumnTest {
    private static final String LABEL = "label";
    private static final String RESPONSIVE_PRIORITY = "responsivePriority";
    private static final String DATA = "data";
    private static final String TYPE = "type";
    private static final String RENDER = "render";
    private static final String KEY = "one";
    private static final String VISIBLE = "visible";
    private static final String NAME = "name";
    private static final String CLASS_NAME = "className";

    @Test
    void shouldEnsureValidBuilderState() {
        ColumnBuilder builder = new ColumnBuilder();

        assertThatIllegalArgumentException().isThrownBy(() -> builder.withResponsivePriority(-1));

        assertThatIllegalArgumentException().isThrownBy(builder::build).withMessageContainingAll("withHeaderLabel");
        builder.withHeaderLabel(LABEL);

        assertThatIllegalArgumentException().isThrownBy(builder::build).withMessageContainingAll("withDataPropertyKey");
        builder.withDataPropertyKey(KEY);

        assertThat(builder.build()).hasHeaderLabel(LABEL).hasHeaderClass(StringUtils.EMPTY);
    }

    @Test
    void shouldCreateColumnWithSimpleDescription() {
        ColumnBuilder builder = new ColumnBuilder();

        TableColumn noPriority =
                builder.withHeaderLabel(LABEL).withDataPropertyKey(KEY).build();

        assertThat(noPriority).hasHeaderLabel(LABEL).hasHeaderClass(StringUtils.EMPTY);
        assertThatJson(noPriority.getDefinition()).node(DATA).isEqualTo(KEY);
        assertThatJson(noPriority.getDefinition()).node(RESPONSIVE_PRIORITY).isAbsent();

        TableColumn withPriority = builder.withHeaderLabel(LABEL)
                .withDataPropertyKey(KEY)
                .withResponsivePriority(1)
                .build();

        assertThatJson(withPriority.getDefinition()).node(RESPONSIVE_PRIORITY).isEqualTo(1);
    }

    @Test
    void shouldCreateColumnWithComplexDescription() {
        ColumnBuilder builder = new ColumnBuilder();

        TableColumn noPriority = builder.withHeaderLabel(LABEL)
                .withDataPropertyKey(KEY)
                .withType(ColumnType.STRING)
                .withDetailedCell()
                .build();

        assertThat(noPriority).hasHeaderLabel(LABEL).hasHeaderClass(StringUtils.EMPTY);
        assertThatJson(noPriority.getDefinition()).node(DATA).isEqualTo(KEY);
        assertThatJson(noPriority.getDefinition()).node(TYPE).isEqualTo("string");
        assertThatJson(noPriority.getDefinition()).node(RENDER).node("_").isEqualTo("display");
        assertThatJson(noPriority.getDefinition()).node(RENDER).node("sort").isEqualTo("sort");
        assertThatJson(noPriority.getDefinition()).node(RESPONSIVE_PRIORITY).isAbsent();

        TableColumn withPriority = builder.withResponsivePriority(1).build();
        assertThatJson(withPriority.getDefinition()).node(RESPONSIVE_PRIORITY).isEqualTo(1);
        assertThatJson(withPriority.getDefinition()).node(RENDER).node("_").isEqualTo("display");
        assertThatJson(withPriority.getDefinition()).node(RENDER).node("sort").isEqualTo("sort");

        TableColumn withSimple = builder.withPlainValueCell().build();
        assertThatJson(withSimple.getDefinition()).node(RENDER).isAbsent();
    }

    @Test
    void shouldCreateColumnWithOtherProperties() {
        ColumnBuilder builder = new ColumnBuilder();

        TableColumn column =
                builder.withHeaderLabel(LABEL).withDataPropertyKey(KEY).build();

        assertThat(column).hasHeaderLabel(LABEL);
        assertThatJson(column.getDefinition()).node(DATA).isEqualTo(KEY);
    }

    @Test
    void shouldCreateVisibleColumnWithoutNameAndClassesByDefault() {
        TableColumn column = new ColumnBuilder()
                .withHeaderLabel(LABEL)
                .withDataPropertyKey(KEY)
                .build();

        assertThatJson(column.getDefinition()).node(VISIBLE).isAbsent();
        assertThatJson(column.getDefinition()).node(NAME).isAbsent();
        assertThatJson(column.getDefinition()).node(CLASS_NAME).isAbsent();
    }

    @Test
    void shouldCreateHiddenColumnWithNameAndClasses() {
        TableColumn column = new ColumnBuilder()
                .withHeaderLabel(LABEL)
                .withDataPropertyKey(KEY)
                .withVisible(false)
                .withName("name")
                .withClassName("first", "second")
                .build();

        assertThat(column).hasHeaderLabel(LABEL).hasHeaderClass(StringUtils.EMPTY);
        assertThatJson(column.getDefinition()).node(VISIBLE).isEqualTo(false);
        assertThatJson(column.getDefinition()).node(NAME).isEqualTo("name");
        assertThatJson(column.getDefinition()).node(CLASS_NAME).isEqualTo("first second");
        assertThatJson(column.getDefinition()).node(DATA).isEqualTo(KEY);
    }

    @Test
    void shouldCreateExplicitlyVisibleColumn() {
        TableColumn column = new ColumnBuilder()
                .withHeaderLabel(LABEL)
                .withDataPropertyKey(KEY)
                .withVisible(false)
                .withVisible(true)
                .build();

        assertThatJson(column.getDefinition()).node(VISIBLE).isAbsent();
    }

    @Test
    void shouldKeepAlignmentOfNumbersWithCustomClasses() {
        ColumnBuilder builder = new ColumnBuilder()
                .withHeaderLabel(LABEL)
                .withDataPropertyKey(KEY)
                .withClassName("metric");

        assertThatJson(builder.withType(ColumnType.NUMBER).build().getDefinition())
                .node(CLASS_NAME)
                .isEqualTo("metric text-end");
        assertThatJson(builder.withHeaderClass(ColumnCss.PERCENTAGE).build().getDefinition())
                .node(CLASS_NAME)
                .isEqualTo("metric text-end");
        assertThatJson(builder.withHeaderClass(ColumnCss.NO_SORT).build().getDefinition())
                .node(CLASS_NAME)
                .isEqualTo("metric");
    }

    @Test
    void shouldVerifyCssStyle() {
        ColumnBuilder builder = new ColumnBuilder().withHeaderLabel(LABEL).withDataPropertyKey(KEY);

        assertThat(builder.withHeaderClass(ColumnCss.NO_SORT).build()).hasHeaderClass("nosort");

        assertThat(builder.withType(ColumnType.NUMBER).build()).hasHeaderClass("text-end");
        assertThat(builder.withHeaderClass(ColumnCss.PERCENTAGE).build()).hasHeaderClass("percentage");
        assertThat(builder.withType(ColumnType.FORMATTED_NUMBER).build()).hasHeaderClass("text-end");
    }
}
