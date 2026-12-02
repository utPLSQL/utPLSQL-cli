package org.utplsql.cli;

import org.junit.jupiter.api.Test;
import org.utplsql.api.TestRunner;
import org.utplsql.cli.config.RunCommandConfig;

import java.util.ArrayList;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RunCommandConfigParamsArePassedToTestRunnerTest {

    @Test
    void tags() {
        RunCommandConfig config = new RunCommandConfig.Builder()
                .tags(new String[]{"tag1", "tag2"})
                .create();
        TestRunner testRunner = new RunAction(config).newTestRunner(new ArrayList<>());
        assertThat( testRunner.getOptions().tags, contains("tag1", "tag2") );
    }

    @Test
    void coverageSchemes() {
        RunCommandConfig config = new RunCommandConfig.Builder()
                .coverageSchemes(new String[]{"schema1", "another_schema", "and-another-one"})
                .create();
        TestRunner testRunner = new RunAction(config).newTestRunner(new ArrayList<>());
        assertThat( testRunner.getOptions().coverageSchemes, contains("schema1", "another_schema", "and-another-one") );
    }

    @Test
    void oraStuckTimeout() {
        RunCommandConfig config = new RunCommandConfig.Builder()
                .oraStuckTimeout(2)
                .create();
        TestRunner testRunner = new RunAction(config).newTestRunner(new ArrayList<>());
        assertThat( testRunner.getOptions().oraStuckTimeout, equalTo(2) );
    }

    @Test
    void expressionFilters() {
        RunCommandConfig config = new RunCommandConfig.Builder()
                .includeSchemaExpr("^APP$")
                .excludeSchemaExpr("^APP_TEST$")
                .includeObjectExpr("^PKG_")
                .excludeObjectExpr("_TMP$")
                .create();
        TestRunner testRunner = new RunAction(config).newTestRunner(new ArrayList<>());
        assertThat( testRunner.getOptions().includeSchemaExpr, equalTo("^APP$") );
        assertThat( testRunner.getOptions().excludeSchemaExpr, equalTo("^APP_TEST$") );
        assertThat( testRunner.getOptions().includeObjectExpr, equalTo("^PKG_") );
        assertThat( testRunner.getOptions().excludeObjectExpr, equalTo("_TMP$") );
    }

    @Test
    void supportInfoIsOnByDefault() {
        RunCommandConfig config = new RunCommandConfig.Builder()
                .create();
        TestRunner testRunner = new RunAction(config).newTestRunner(new ArrayList<>());
        assertTrue( testRunner.getOptions().supportInfo );
    }

    @Test
    void supportInfoSwitchedOff() {
        RunCommandConfig config = new RunCommandConfig.Builder()
                .supportInfo(false)
                .create();
        TestRunner testRunner = new RunAction(config).newTestRunner(new ArrayList<>());
        assertFalse( testRunner.getOptions().supportInfo );
    }
}
