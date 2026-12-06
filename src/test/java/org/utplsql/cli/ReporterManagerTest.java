package org.utplsql.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.utplsql.cli.config.ReporterConfig;
import org.utplsql.cli.exception.InvalidReporterNameException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReporterManagerTest {

    private static ReporterConfig[] reporter(String name) {
        return new ReporterConfig[]{new ReporterConfig(name, null, false)};
    }

    @ParameterizedTest
    @ValueSource(strings = {"ut_documentation_reporter", "UT_COVERAGE_HTML_REPORTER", "my_schema.my_reporter", "rep$1#"})
    void validReporterNamesAreAccepted(String name) {
        ReporterManager reporterManager = new ReporterManager(reporter(name));

        assertEquals(name.toUpperCase(), reporterManager.getReporterOptionsList().get(0).getReporterName());
    }

    @ParameterizedTest
    @ValueSource(strings = {"code=0", "=ut_documentation_reporter", "1reporter", "a.b.c", "my reporter", ""})
    void invalidReporterNamesAreRejected(String name) {
        assertThrows(InvalidReporterNameException.class, () -> new ReporterManager(reporter(name)));
    }

    @Test
    void attachedValueOfShortOptionIsReportedAsInvalidReporterName() {
        InvalidReporterNameException e = assertThrows(InvalidReporterNameException.class,
                () -> new ReporterManager(TestHelper.parseRunConfig("run", "app/app@localhost:1521/XE", "-fcode=0").getReporters()));

        assertTrue(e.getMessage().contains("'code=0'"), e.getMessage());
    }
}
