# Hiccup

## Development

### Tests

To run the unit tests:

    $ ./gradlew test

To create a coverage report based on the unit tests:

    $ ./gradlew createUnitTestCoverageReport

The generated reports can be found under app/build/reports/jacoco/.

To run the instrumented tests (requires a device to be connected via adb):

    $ ./gradlew connectedAndroidTest

To create a coverage report based on both the unit and the instrumented tests:

    $ ./gradlew createCombinedTestCoverageReport

The generated reports can be found under app/build/reports/jacoco/.
