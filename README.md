# Event Stream Analyzer

Java 17 Maven project for parsing and analyzing heterogeneous IoT event streams.

## Build

```bash
mvn clean test
mvn package
```

## Run

```bash
java -jar target/event-stream-analyzer-1.0-SNAPSHOT.jar --file events.txt
java -jar target/event-stream-analyzer-1.0-SNAPSHOT.jar --file events.txt --outdir results
```

`--file` is required. `--outdir` defaults to the current directory. The application writes
`{sensors,devices,access}.json` and creates the output directory if needed.

Sensor median uses the average of the two middle values for even-sized lists. Access durations
use nearest-rank percentiles: the value at `ceil(p / 100 * N) - 1`. Sensor decimal outputs are
rounded to one decimal place; integral values are emitted without a decimal point. Sensor
standard deviation uses population standard deviation (`N`, not `N-1`).

## Project layout

- `docs/design.pdf` - project design document
- `src/main/java/com/cmpe202/analyzer` - application source
- `src/test/java/com/cmpe202/analyzer` - automated tests
- `pom.xml` - Maven build configuration