package org.utplsql.cli.exception;

public class InvalidReporterNameException extends IllegalArgumentException {

    public InvalidReporterNameException(String reporterName) {
        super("Invalid reporter name '" + reporterName + "'. " +
                "A reporter name is the name of a reporter type, optionally prefixed by its schema, " +
                "e.g. -f=ut_documentation_reporter or -f=my_schema.my_reporter. " +
                "An argument that starts with -f, e.g. -fcode=0, is read as -f followed by a reporter name.");
    }
}
