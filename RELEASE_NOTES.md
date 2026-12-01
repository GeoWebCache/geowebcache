# GeoWebCache Release Notes

## GeoWebCache 2.0.2 (2026-10-15)

Maintenance release of the 2.0.x series, built against GeoTools 35.2.

### Improvements

- Upgrade to GeoTools 35.2
- Update to ImageN 0.9.3, using the imagen- prefixed artifacts
- Removed the gwc-sqlite module (SQLite and MBTiles blob stores); see upgrade notes. The gwc-mbtiles tile layer is not affected

### Fixes

- Validate GWC files for Raster Masking (#1594)

## GeoWebCache 2.0.1 (2026-08-14)


### Improvements

- Support [GEOS-12149] GeoServer WMTS capabilities put query parameters in the wrong place in generated URLs
- Library updates, Spring security 7.0.5, commons codec 1.22.0
- Allow parameter filters to be private and not exposed in capabilities OL preview and the like

## GeoWebCache 2.0.0 (2026-06-10)

GeoWebCache 2.0 was migrated to Jakarta EE 11, Spring 7 and Jackson 3. Other dependencies have been updated to follow up as well, along with cleanups such as removing obsolete H2 and gwc-distributed references, as well as the in memory cache. GeoWebCache 2.0 requires Java 17 as the minimum version, along with a Tomcat 11.

Since the 2.0-RC, the following additions have been made:

- Upgrade to GeoTools 35.0
- GWC improvements:better resolution choice and Support HintsLevel
- chore(deps): bump org.springframework:spring-framework-bom
- Do not close JNDI-resolved DataSource in JDBCQuotaStore.close()
- diskquota/jdbc: Testcontainers-backed integration tests + CI workflow
- diskquota/jdbc: fix renameLayer leaving TILESET.KEY stale (#1526)
- Improve logging message
- GWC make use of XMLUtils to make better use of GeoTools Hints (#1534)
- Improve dispatcher error logging for client errors
- Refactor seeder pool config: bean injection instead of SpEL
- Make seeder thread pool sizes configurable
- diskquota/jdbc: retry SERIALIZABLE aborts (#1527)
- diskquota/jdbc: make TILEPAGE FK migration crash- and race-safe
- Make use of XMLUtils.supportDTD to maintain WMS DTD support
- Align geowebcache.xml schema namespace to 2.0.0

## GeoWebCache 2.0-RC (2026-04-17)

GeoWebCache 2.0-RC was migrated to Jakarta EE 11, Spring 7 and Jackson 3. Other dependencies have been updated to follow up as well, along with cleanups such as removing obsolete H2 and gwc-distributed references, as well as the in memory cache. GeoWebCache 2.0-RC requires Java 17 as the minimum version, along with a Tomcat 11.

## GeoWebCache 2.0-SNAPSHOT (2026-03-01)

Initial 2.0 release.

### Improvements

- Migration to JakartaEE for compatibility with Tomcat 11

## GeoWebCache 1.28.6 (2026-10-16)

Maintenance release

### Improvements

- Validate GWC files for Raster Masking (#1595)
- Removing the gwc-sqlite module
- Import cloud-dependencies-bom for Azure, AWS, and GCS version management
- Upgrade cloud-dependencies-bom to 1.1.0

## GeoWebCache 1.28.5 (2026-08-14)

Maintenance release

### Improvements

- Supporting [GEOS-12149] GeoServer WMTS capabilities put query parameters in the wrong place in generated URLs
- Allow parameter filters to be private and not exposed in capabilities OL preview and the like
- Make seeder thread pool sizes configurable

## GeoWebCache 1.28.4 (2026-05-25)

### Improvements

- GWC improvements:better resolution choice and Support HintsLevel (#1519)
- Resolve Jackson 2.21.0 builder deprecation warning
- Do not close JNDI-resolved DataSource in JDBCQuotaStore.close()
- diskquota/jdbc: Testcontainers-backed integration tests + CI workflow
- diskquota/jdbc: fix renameLayer leaving TILESET.KEY stale (#1526)

## GeoWebCache 1.28.2 (2026-01-21)

### Improvements

- Removing debug console logging response
- FullWMS: support fusing transparent tiles and generating an opaque output
- Revised AzureBlobStore deletions

### Fixes

- fix(gwc-core): srs equals(..) should allow one-directional aliases

## GeoWebCache 1.28.1 (2025-11-24)


### Improvements

- Google Cloud Storage blob store implementation

### Fixes

- ImageN 0.9.1 update (allows co-existence of ImageN and JAI in the same process, if needed)

## GeoWebCache 1.28.0 (2025-10-12)

Initial release, this is the first release requiring a Java 17 enviornment.

### Improvements

- Update to Java 17 minimum, and apply OpenRewrite Improvements to codebase
- Migrate from JAI 1.1.3 to ImageN 0.9.0 image processing engine
- Use GeoTools ImageWorker transition to ImageN operators
- Use GeoTools bill-of-materials to manage library dependencies and third party dependencies

## GeoWebCache 1.28-M0 (2025-09-18)

Milestone release, GeoWebCache 1.28-M0 is the first release requiring a Java 17 environment.

### Improvements

- Update to Java 17 minimum, and apply OpenRewrite Improvements to codebase
- Migrate from JAI to ImageN image processing engine
- Use GeoTools ImageWorker transition to ImageN operators

### Updates

- Upgrade to GeoTools 34.x
- Migrate to ImageN 0.4.0

## GeoWebCache 1.27.6 (2026-10-16)

Maintenance release

### Improvements

- Validate GWC files for Raster Masking (#1596)
- Removing the gwc-sqlite module

## GeoWebCache 1.27.5 (2026-02-18)

Maintenance release

### Fixes

-  Don't hold locks forever, use a configurable timeout instead (#1472)

### Update

- Update to GeoTools 33.5

## GeoWebCache 1.27.4 (2025-12-19)

Maintenance release

### Improvements

- FullWMS: support fusing transparent tiles and generating an opaque output

### Fixes

- fix(gwc-core): srs equals(..) should allow one-directional aliases
- Revised AzureBlobStore deletions.
- Removing debug console logging response (#1463)

## GeoWebCache 1.27.3 (2025-10-20)

Maintenance release.

### Bug fixes

- Fix loadFromEmptyReadOnlyDirectoryFails test

Updates:
- Updating GWC to imageio-ext 1.4.16

## GeoWebCache 1.27.2 (2025-07-17)

Stable release

### Updates

- Update to GeoTools 33.2
- Upgrade postgresql from 42.7.5 to 42.7.6
- Upgrade commons-io from 2.18.0 to 2.19.0
- Upgrade jackson from 2.18.2 to 2.19.0
- Bump org.postgresql:postgresql from 42.7.6 to 42.7.7

## GeoWebCache 1.27.1 (2025-05-13)

Stable release

### Improvements

- Mime type: advertise preferred content disposition

### Fixes

- Limit number of S3 requests when truncating based on tile range
- Update to GeoTools 33.1

## GeoWebCache 1.27.0 (2025-04-02)

Stable release

### Improvements

- Enhanced vector tiles attribute display with improved formatting
- Added support for additional OGC API Tiles capabilities
- Improved tile seeding performance for larger datasets
- Extended WMTS REST API capabilities

### Fixes

- Fixed incorrect handling of SRS codes in tile requests
- Resolved issue with BlobStore configuration persistence
- Fixed memory leak in tile cache during high load operations
- Corrected vector tile boundary handling at high zoom levels
- Fixed metadata handling for S3-compatible storage backends

### Updates

- Upgraded to GeoTools 33.0
- Upgraded to Spring Framework 5.3.39
- Updated Jackson 2 libraries from 2.17.2 to 2.18.2
- Upgraded to JTS 1.20.0
- Updated ImageIO-EXT to 1.4.15
- Upgraded JAI-EXT to 1.31
- Updated Guava from 33.2.1 to 33.4.0
- Upgraded Azure SDK to 12.30.0
- Updated Apache Commons libraries to latest versions

### Internals

- Improved test coverage for vector tile capabilities
- Enhanced CI/CD pipeline with additional automated tests
- Upgraded JUnit from 4.13.2
- Updated Mockito to 5.15.2
- Improved JavaDoc documentation
- Upgraded SLF4J and Logback dependencies

## GeoWebCache 1.26.4 (2025-09-01)

Archive release of 1.26.x series.

### Improvements

- Updating GWC to imageio-ext 1.4.16

## GeoWebCache 1.26.3 (2025-05-13)

Maintenance release.

### Improvements

- Mime type: advertise preferred content disposition
- Support Environment Parametrization for WMSLayer Credentials
- Support loading the xml configuration from a read-only filesystem

### Fixes

- Limit number of S3 requests when truncating based on tile range

### Updates

- Update to GeoTools 33.1
- Updating to imageio-ext 1.4.15
- Updating jai-ext to 1.1.31
- Update commons-logging from 1.2 to 1.3.5
- Upgrade hazelcast from 5.3.6 to 5.3.8
- Update jai-ext to latest version (1.1.30)

## GeoWebCache 1.26.2 (2025-01-26)

Stable release of 1.26.x series.

### Fixes

- [GWC-1344] Hide version info on embedded GWC home page

### Updates

- Update to GeoTools 32.3
- Upgrading ImageIO-Ext to 1.4.14

### Internals

- Upgrading spotless and switching to Palantir

## GeoWebCache 1.26.1 (2024-11-18)

Stable release of the 1.26.x series.

### Fixes

- Make JDBCConfiguration.validateConfiguration public to allow checking of validation query
- Set disk quota store isolation to serializable

## GeoWebCache 1.26.0 (2024-09-18)

### Improvements

- Show vector tiles attributes on hover

### Fixes

- Fix Azure blobstore error instantiating AzureClient
- Support numeric grid names in vector tiles preview

### Updates

- Upgrading to Imageio-EXT 1.4.13
- Upgrading JAI-EXT 1.1.27
- Upgrading GeoTools 32.0
- Upgrade Azure Blobstore fromi legacy azure-sdk (11.0) to latest (12.27.0)
- Update to JTS 1.20.0 release
- Upgrade Spring version from 5.3.34 to 5.3.39
- [GWC-1288] Upgrade guava from 33.2.0 to 33.2.1
- Update Jackson 2 libs from 2.17.1 to 2.17.2
- Updating to EasyMock 5.3

### Internals

- Upgrade easymock from 5.3.0 to 5.4.0
- Upgrade mockito from 5.6.0 to 5.12.0
- Upgrade git-commit-id-plugin to 4.9.0 and set useNativeGit to not fail on git worktrees
- [GWC-1290] Upgrade commons-codec from 1.17.0 to 1.17.1
- [GWC-1293] Upgrade junit from 4.12 to 4.13.2
- Upgrade hamcrest from 1.3 to 3.0
- Updating PMD to 7.2.0

## GeoWebCache 1.25.4 (2025-02-17)

Maintenance release of the 1.25.x series.

### Improvements

- Reformatting the codebase with Palantir
- [GWC-1344] Hide version info on embedded GWC home page
- Update JAI-EXT to 1.1.28

## GeoWebCache 1.25.3 (2024-10-28)

Maintenance release of the 1.25.x series.

### Improvements

- Check disk query validation query is SELECT 1 for H2, and SELECT 1 FROM DUAL Oracle.
- Update Jackson 2 libs from 2.17.1 to 2.17.2
- Upgraded GeoTools dependencies to 31.4

### Fixes

- Avoid infinite number of calls to listBlobs when doing prefix removals (e..g, gridset or layer removals)
- Set disk quota store isolation to serializable

## GeoWebCache 1.25.2 (2024-06-15)

Stable release of the 1.25.x series.

### Improvements

- Upgrading to Imageio-EXT 1.4.11
- [GWC-1266] Upgrade jackson from 2.15.2 to 2.17.1
- [GWC-1261] Upgrade commons-text from 1.4 to 1.12.0
- [GWC-1259] Upgrade PostgreSQL driver from 42.7.2 to 42.7.3
- [GWC-1263] Upgrade commons-codec from 1.10 to 1.17.0
- Upgrade ImageIO-EXT to 1.4.12

## GeoWebCache 1.25.1 (2024-05-22)

Stable release of the 1.25.x series.

### Improvements

- Align FileBlobStore with parameter handling practice of S3/Azure
- Bump guava from 32.0.0 to 33.2.0
- Bump httpclient from 4.5.13 to 4.5.14
- Bump commons-collections4 from 4.2 to 4.4
- Bump commons-io from 2.12.0 to 2.16.1
- Upgraded GeoTools dependencies to 31.1
- Updating imageio-ext to 1.4.10

## GeoWebCache 1.25.0 (2024-03-19)

First stable release of the 1.25.x series

### Improvements

- Upgraded GeoTools dependencies to 31.0

## GeoWebCache 1.25-RC (2024-03-01)

Release candidate for 1.25.x series.

### Improvements

- Updating Spring to 5.3.32
- Bump org.postgresql:postgresql from 42.4.3 to 42.7.2
- Bump org.springframework.security:spring-security-config 5.7.11

### Fixes

- [GWC-1210] Improve input validation in ByteStreamController (#1211)

### Internals

- Upgrade spotbugs-maven-plugin:4.7.3.4 -> 4.8.2.0
- Fix PMD errors in core when run with Java 21
- Allow building with QA on Java 17 and 21

## GeoWebCache 1.24.5 (2024-08-21)

Maintenance release of the 1.24.x series

### Fixes

- Fix Azure blobstore error instantiating AzureClient

## GeoWebCache 1.24.4 (2024-06-16)

Maintenance release of the 1.24.x series

### Improvements

- Align FileBlobStore with parameter handling practice of S3/Azure
- [GWC-1248] Upgrade guava from 32.0.0 to 33.2.0
- [GWC-1244] Upgrade commons-collections4 from 4.2 to 4.4
- [GWC-1245] Upgrade httpclient from 4.5.13 to 4.5.14
- [GWC-1261] Upgrade commons-text from 1.4 to 1.12.0
- [GWC-1259] Upgrade PostgreSQL driver from 42.7.2 to 42.7.3
- [GWC-1263] Upgrade commons-codec from 1.10 to 1.17.0

## GeoWebCache 1.24.3 (2024-04-19)

Maintenance release of the 1.24.x series

### Improvements

- Update Spring to version 5.3.32
- Bump org.postgresql:postgresql from 42.4.3 to 42.7.2

### Fixes

- Avoid infinite number of calls to listBlobs when doing prefix removals (e..g, gridset or layer removals)

## GeoWebCache 1.24.2 (2024-01-23)

Stable release for 1.24.x series.

### Improvements

- [GWC-1198] Upgrade Hazelcast from 5.3.1 to 5.3.6
- Bump com.google.guava:guava from 27.0-jre to 32.0.0-jre

## GeoWebCache 1.24.1 (2023-11-23)

Stable release for 1.24.x series.

### Improvements

- Improve handling special characters in the GWC Seed Form
- Improve handling special characters in the GWC Demos Page
- Bump org.json:json from 20230618 to 20231013
- Bump org.springframework.security:spring-security-config to 5.7.10

### Fixes

- Fix for S3BlobStore bulk delete (without listener
- Fix mime type text/javascript

## GeoWebCache 1.24.0 (2023-10-13)

Initial release for 1.24.x series.

### Improvements

* Update to org.json:json to 20230618
* Update to GeoTools 30.0

## GeoWebCache 1.24-RC (2023-09-22)

Release candidate for the 1.24.x series.

### Improvements

- Follow up on GeoTools "org.opengis" package removal (now "org.geotools.api")
- Updated Hazelcast to 5.3.1
- Updated Jackson to 2.15.2
- Bump aws-java-sdk-s3 from 1.11.371 to 1.12.261
- Add support for HSQL disk quota database, and make H2 1.x dependency optional

### Fixes

- Startup DiskQuotaMonitor on context init, rather than immediatley after bean properties are set

## GeoWebCache 1.23.4 (2024-02-19)

Maintenance release for the 1.23.x series.

### Improvements

- [GWC-1210] Improve input validation in ByteStreamController
- Bump org.springframework.security:spring-security-config in from 5.7.10 to 5.7.11

## GeoWebCache 1.23.3 (2023-12-20)

Stable release for the 1.23.x series

### Improvements

- Bump com.google.guava:guava from 27.0-jre to 32.0.0-jre in /geowebcache
- Bump org.springframework.security:spring-security-config in /geowebcache
- [GWC-1171] Improve handling special characters in the GWC Demos Page

### Fixes

- Fix typo in TextMime for text/javascript

## GeoWebCache 1.23.2 (2023-10-30)

Stable release for the 1.23.x series

### Improvements

- Bump org.json:json from 20230618 to 20231013
- [GWC-1172] Improve handling special characters in the GWC Seed Form
- Update to sphinx-build 7, fixing style error

### Fixes

- #1157: Fix for S3BlobStore bulk delete (without listeners)

## GeoWebCache 1.23.1 (2023-07-20)

Stable release for the 1.23.x series

### Improvements

- Add hsql to disk quota make H2 optional

## GeoWebCache 1.23.0 (2023-04-03)

Initial release for the 1.23 series

### Improvements

- Java 11 minimum

### Fixes

- Seeding GWC doesn't work for layers with a dot in the name (GEOS-10006)

## GeoWebCache 1.23-RC1 (2023-03-09)

Release candidate for the 1.23 series.

### Improvements

- Upgraded Spring to 5.3.25
- Upgraded Spring security to 5.7.6

## GeoWebCache 1.22.1 (2023-02-20)

Stable release for 1.22.x series.

### Fixes

- GWC S3 Blobstore Parameters Get Converted back to plain text after GeoServer restart
- Return an empty response when no tile is found in MBTiles, with a 204 status, rather than an empty PNG

### Internals

- ant build for documentation with live preview

## GeoWebCache 1.22.0 (2022-11-17)

First stable release for the 1.22.x series.

### Improvements

Bump jackson-databind from 2.13.2.1 to 2.13.4.1

## GeoWebCache 1.21-RC (2022-05-05)

Release candidate for 1.21.x series.

### Improvements

 - Updated to imageio-ext-1.4.0 supporting GDAL 3

- Updated to imageio-ext-1.4.4 supporting GDAL 3 and S3 Urls
- Log4j 2 logging now available

### Internals

- Change from commons logging to java util logging (with log4j 2 backend)

## GeoWebCache 1.20.2 (2022-04-11)

Stable release for 1.20.x series.

### Improvements

- Update JAI-EXT to 1.1.22
- Update ImageIo-EXT to 1.3.12
- Update spring framework to 5.2.20.RELEASE
- Update to Jackson 2.13.2

### Fixes

- Use GeoTools to perform JNDI lookups

### Internals

- Switch formatting and check to Spotless

## GeoWebCache 1.20.1 (2022-01-22)

Stable release for 1.20.x series.

### Improvements

- Update JAI-EXT to 1.1.21
- TileSet collection in background

### Fixes

- Use custom log4j1 library that does not include remote appenders and does not include server socket related classes (closing door to remote code execution)

### Internal

- Repository includes .gitattributes file providing configuration for consistent line encoding
- Consistent line encoding for files in the repository

## GeoWebCache 1.20.0 (2021-10-12)

First stable release of the 1.20.x series.

### Improvements

- Upgraded GeoTools dependencies to 26.0

## GeoWebCache 1.20-RC (2021-09-11)

Release candidate for 1.20.x series.

### Improvements

- Adding OGC TileMatrixSet common gridsets (as well as x2 versions)
- Upgrade to GeoTools 26-RC
- Upgrade to JTS 1.18.2
- Upgrade to ImageIO-Ext 1.3.10

### Fixes

- Fix service metadata url when base URL already contains a query string parameters

### Internal

- Change default branch to main
- Consistent use of LF for XSD files
- Add PMD checks

## GeoWebCache 1.19.1 (2021-05-21)

Stable release of 1.19.1, with minor improvements.

### Improvements

- improve logging of if lock providers

### Internal

- automatic formatting of pom.xml with sortpom

## GeoWebCache 1.19.0 (2021-03-18)

Re-releasing 1.19-RC as 1.19.0, no new changes.

## GeoWebCache 1.19-RC (2021-03-01)

Release candidate for 1.19.x series.

### Improvements

- Introduce 512px tiles as possible alternative for the default gridsets
- Update to JTS 1.18.1
- Update JAIEXT 1.1.20
- Update Spring to v5.1.20.RELEASE and Spring security to 5.1.13.RELEASE

### Internal

- Enabled PMD checks on tests, Switch JUnit tests from v3 to v4
- Use geotools factory for http connections
- Cleaning up unnecessary casts
- Cleaning up unecessary type specifications
- Repalce iterator loops with enhanced for loops
- Use isEmpty instead of size() == 0
- Use try-with-resources replacing try/finally
- Replace use of Vector/Hashtable with ArrayList/HashMap

## GeoWebCache 1.18.2 (2021-01-18)

Stable release of the 1.18.x series

### Improvements

- In the seeding form, order threads count numerically instead of lexicographically
- Bounding box toString scales poorly due to internal synchornization of NumberFormat
- Creating a new UUID for each temp file scales poorly, reduce the calculation of those to a lower number, appending an atomic integer at the end
- Upgrading to jaiext 1.1.18, better BufferedImageAdapter (also improves scalability)

## GeoWebCache 1.18.1 (2020-11-18)

Stable release of the 1.18.x series

### Improvements

- Allow the S3 storage to work against Cohesity too, in addition to AWS S3 and Minio

## GeoWebCache 1.18.0

### Improvements

- Use of repo.osgeo.org

## GeoWebCache 1.18-RC (2020-09-01)

Release candidate.

### Improvements

* Include the default ServiceInfo into the WMS & WMTS GetCapabilities document
* Use of JTS 1.17.1

## GeoWebCache 1.17.4 (2020-12-20)

### Improvements

- Allow the S3 storage to work against Cohesity too.

## GeoWebCache 1.17.3 (2020-09-25)

First maintenance release of the 1.17.x series

### Improvements

- Upgraded JTS to 1.17.0
- Upgraded JAI-EXT to 1.1.17

### Fixes

- Dispose image reader in MetaTile (improves stability downstreams in GeoServer, when using GDAL image readers)

## GeoWebCache 1.17.2 (2020-07-19)

Stable release of 1.17.x series.

### Improvements

- Upgrade to PostgreSQL driver 42.2.14
- Upgrade to jai-ext 1.1.15
- Upgrade to spring-framework to 5.1.16 and spring-security to 5.1.11

## GeoWebCache 1.17.1 (2020-06-01)

Stable release of 1.17.x series.

### Improvements

- Upgrade to GeoTools 23.1.

## GeoWebCache 1.17.0 (2020-04-14)

Initial release of 1.17.x series.

### Improvements

- Use of repo.osgeo.org
- Upgraded jai-ext to 1.1.14

## GeoWebCache 1.17-RC (2020-03-11)

Release candidate 1.17 branch.

### New featuers

- Mass truncate added support to clear entire GWC cache through REST and GUI

### Improvements

- Updated HTTPComponents to 4.5.11
- Upgrade Spring framework to 5.1.13.RELEASE
- Upgrade spring security to 5.1.8.RELEASE

### Build improvements

- Use of https to resolve maven dependencies
- Use of maven checkstyle 3.1.1.
- Windows and macOS builds checked using github workflows

## GeoWebCache 1.16.2 (2020-01-20)

Third stable release of the 1.16.x series.

### Improvements

- Upgraded Jackson dependency to 2.10.1
- Make sure reference to Maven central use HTTPS in maven pom files

### Fixes

- GwC preview shows blurry tiles, #812

## GeoWebCache 1.16.1 (2019-11-21)

Stable release of the 1.16.x series.

### Improvements

- Upgrade to Jackson to 2.9.10

## GeoWebCache 1.16.0 (2019-09-18)

First stable release of the 1.16.x series. No changes since 1.16-RC

## GeoWebCache 1.16-RC (2019-08-23)

Release candidate for 1.6 series

### Improvements

- Runtime Parameterization of Azure Blobstore
- MapML support
- Faster 8 bit image quantization
- JAI-ext 1.1.12
- Jetty 9.4.18
- XStream 1.4.11.1

### Fixes

- Prevent focus stealing on MacOS

## GeoWebCache 1.15.2 (2019-06-27)

Stable release of 1.15 branch.

### Improvements

 - Updated to imageio-ext-1.2.2
 - Updated to Jackson 2.9.9
 - Updated to commons-fileupload 1.3.3
 - Updated to jai-ext 1.1.10
 - HTML content-type header and encoding improvements
 - Support TMS FlipY

## GeoWebCache 1.15.1 (2019-04-25)

Stable release of 1.15 branch.

### Improvements

- Upgrading to the jai-ext 1.1.9

## GeoWebCache 1.15.0 (2019-02-26)

First stable release of 1.15 branch

### Improvements

- WMTS REST integration followup - allow serving back requests with empty style

## GeoWebCache 1.15-RC (2019-01-25)

Release candidate for 1.15-RC

### Improvements

- Java 11 support
- PMD and ErrorProne integration and associated fixes

## GeoWebCache 1.15-M0 (2018-12-31)

Milestone release supporting Java 11.

### Improvements

- This release uses GeoTools 21-M0 which has been heavily repackaged for Java 11 support.

## GeoWebCache 1.14.2 (2019-01-18)

Stable release for 1.14 branch

### Improvements

- Update to jai-ext 1.1.6
- Update to imageio-ext 1.1.28
- WMTS REST integration updated and moved to /service/wmts/rest (previously /rest/wmts)

## GeoWebCache 1.14.1 (2018-11-19)

Stable release for 1.14 branch

### Improvements

- Update to jai-ext 1.1.3
- Update to imageio-ext 1.1.27
- Add support for modern application/vnd.mapbox-vector-tile mapbox vector tiles mime type
- Update demo page to use OpenLayers 5.3.0

## GeoWebCache 1.14.0 (2018-09-21)

First stable release of 1.14 branch

### Improvements

- Clean up of build dependencies

### Fixes

- Fix for downstream problem in GeoServer GEOS-8895

## GeoWebCache 1.14-RC (2018-08-21)

Release candidate for the 1.14 series

### Improvements

- Upgrade the Guava dependency to the latest version
- Updated commons-io to version 2.6
- Updated JTS to the 1.16 series (this includes a package name switch, from com.vividsolutions to org.locationtech)
- Fixes in the S3 support, espially work done to allow usage of S3-like storage (e.g. Minio)

### Fixes

- WMTS dimension identifiers now have the required OWS namespace
- Make the build pass on Windows again (still having intermittent failures, volunteer wanted to fix them)
- Prevent a blobstore from being created on top of an existing one and overwriting its contents
- Fixes in the seed UI, now kills the indicated thread
- Fixes and documentation for the new pluggable configuration API

## GeoWebCache 1.13-beta (2018-02-20)

Beta release for the 1.13 series

### Improvements

- Configuration subsystem overhaul
- Gridset management via REST
- Blob Store management via REST
- Global configuration management via REST
- ArcGISCache backed layers management via REST

## GeoWebCache 1.12.5 (2018-08-20)

Final maintenance release for 1.12.x branch

### Fixes

- Big bad reformat
- Enable formatting via coveo plugin
- Enable format checks in Travis
- Upgrade Guava to the latest version
- Resolves #665, Upgrade commons-io dependency to 2.6

## GeoWebCache 1.12.2 (2018-01-22)

Third stable release of 1.12 branch

### Fixes

- Mass truncate layer misleading 500 response when nothing is cached
- Fixes for downstream project GeoServer

## GeoWebCache 1.12.1 (2017-11-21)

Second stable release of 1.12 branch

### Fixes

- Blank page when submitting seed job
- Error when submitting seed job with default bounds
- Fix SeedController Post for embedded GWC
- Fix NPE when checking security of tile fuser requests

## GeoWebCache 1.12.0 (2017-10-09)

First stable release of 1.12 branch

### Improvements

- Imageio ext 1.1.18

### Fixes

- Fixed missing OpenLayers resources on Demo page

## GeoWebCache 1.12-RC1 (2017-09-27)

First candidate release for 1.12 series

### Improvements

- Update JAI-EXT to version 1.0.16
- Improved error reporting for integration tests

### Fixes

- Fixed bug affecting spring MVC controllers downstreeam in GeoServer.

## GeoWebCache 1.12-beta (2017-09-13)

Beta release for the 1.12 series.

### Improvements

- Update the Rest API to use Spring MVC
- Extension point for per tile security

### Fixes

- MemoryBlobStore fails to preserve the delegate store last modified date, breaking "If-Modified-Since"
- GWC_SEED_RETRY_WAIT not used correctly

## GeoWebCache 1.11-beta (2017-02-21)

Beta release for the 1.11 branch

### Improvements

- OpenLayers 3 based layer preview page with support for Vector Tiles
- Extension point for custom TMS capabilities documents
- Configurable schema for JDBC quota store

### Fixes

- Prevent negative quota being reccorded in JDBC qupta store
- Fixed misidentification of compatible tile formats
- Fixed error when caching 2 or 4 bit indexed PNGs

### Updated Dependencies

- GeoTools 17-beta
- jt-utilities 1.0.13
- imageio-ext 1.1.17

## GeoWebCache 1.10-beta (2016-09-19)

Beta release for 1.10 series.

### Improvements

- Custom WMTS operations
- MapBox PBF Vector tiles supported in MBTiles blob store

## GeoWebCache 1.10-M0 (2016-08-12)

Milestone release of development branch of GeoWebCache

### Improvements

- Framework for parameterization of certain configuration values.
- MBTiles blob store
- Extension points for WMTS GetCapabilities generation
- Support for JPEG/PNG dynamic image type caching

### Fixes

- Error when viewing runtime stats within a few seconds of startup
- Potential remote execution flaws in upstream dependencies
- MetaTile create tile operation should not perform a crop operation for BufferedImages
- Avoiding copying two times the blob data in MemoryBlobStore

## GeoWebCache 1.9-beta2 (2016-04-18)

Second Beta of 1.9

### Improvements

- Refactored S3 Store for easier testing
- Updated to Spring 4.2.5
- Updated from ACEGI Security to Spring Security 4.0.4
- Updated to Servlet 3.0.1 (note This means older application servers like Tomcat 6 are no longer supported)
- Updated to Commons Collections 3.2.2
- Extension point to allow plugins to reskin the UI

### Fixes

- Delete cached tiles when deleting a layer via rest
- Javascript fix on demo page
- Fixed Thread Exhaustion bug on repeated restarts

## GeoWebCache 1.9-beta1 (2016-02-26)

Beta of 1.9

### Improvements

- Build using Java 8
- Pinned joda-time dependency used by S3 Store

### Fixes

- Fixed typo in S3 Store pending deletes file
- Fixed REST DELETE with URL endoced names
- Fixed Oracle Diskquota init
- Fixed exception in disk-quota-config

## GeoWebCache 1.9-M0 (2015-12-17)

Tech Preview Milestone for 1.9.x

### Improvements

- Support for UTFGrid tiles
- Updated Postgres driver to 9.4
- Abstraction of configuration storage API

## GeoWebCache 1.8-beta (2015-08-28)

Beta release for 1.8.x

### Improvements

- Different strage back ends can be assigned to individual layers
- S3 storage back end
- WMTS capabilites includes a computer WGS84 bounding box for Google Mercator gridsets
- Support for reading ArcGIS 10.3 caches
- Allow applications embedding GWC to set the config directory

### Fixes

- Blocked remote code execution via REST.

## GeoWebCache 1.8-M0 (2015-05-26)

Tech Preview Milestone for 1.8.x

### Improvements

- StringParameterFilter and RegexParameterFilter support case normalization
- IntegerParameterFilter
- Additional configuration options for ArcGIS Cache
- TileObject API revised to remove unused properties
- Updated for GeoTools 14

### Fixes

- Fix for a issue in GS-GWC integrations's handling of DiskQuota
- Fixed missing assignment of TransientCache
- Doc Fixes

## GeoWebCache 1.7.1 (2015-05-19)

First maintenance release for the 1.7.x branch.

### Improvements

- Configure location of geowebcache.xml via property/environment variable

## GeoWebCache 1.7.0 (2015-03-19)

First stable relase of the 1.7 branch.

### Fixes

- Fixed errors in REST documentation
- Fixed typo with potential for infinite recursion

## GeoWebCache 1.7.0-RC1 (2015-02-20)

First release candidate for GeoWebCache 1.7.0.

### Fixes

- Bad string format for Time Remaining when seeding tiles
- HazelcastCacheProviderTest fails without multicast support
- Updated config schema for advertised and transient properties

## GeoWebCache 1.7-beta (2015-01-19)

Beta release for the 1.7.x branch

### Improvements

- Documentation Updates
- Mark layers as unadvertised to hide the from the capabilities documents
- Mark layers as transient so they are not persisted
- Clusterable in memory caching
- Prototype for OpenLayers 3 based layer preview

## GeoWebCache 1.6.1 (2015-01-19)

First maintenance release for the 1.6.x branch.

### Improvements

- Atomic File renaming on Windows.

### Fixes

- Correctly Initialize ImageIO SPIs

## GeoWebCache 1.6.0 (2014-09-24)

Final 1.6.0 version.

### Improvements

- GML3 MIME Type

### Fixes

- Fix double slashes in capabilities when gwc is deployed on root context '/'
- Transient Cache does not track removal of entries
- Transient Cache does not expire resources
- Parameters not passed down when running GetFeatureInfo
- Null checks on layer name when building conveyor

## GeoWebCache 1.6.0-RC1 (2014-08-18)

First release candidate for GeoWebCache 1.6.x.

### Improvements

- UTF-8 compiler setting
- Switch to new boundless maven repository

## GeoWebCache 1.6.0-beta (2014-07-21)

First beta release for GeoWebCache 1.6.x

### Improvements

- WMSTileFuser improvements
- Comprehensive proof reading of the docs
- Update to Java 7 (A Version 7 JRE is now required)
- Update to GeoTools 12
- Update to JTS 1.13
- Update to Guava 17
- Update to ImageIO-Ext 1.1.10
- Support for ArcGIS compact caches

### Fixes

- Fix ArcGISCompactCacheTest failure in path with spaces
- WMSTileFuser improvements

## GeoWebCache 1.5.3 (2014-07-21)

Third maintenance release of GeoWebCache 1.5.x

### Improvements

- Increase Layer name field in DiscQuota DB to 128 chars

### Fixes

- NioLock can fail to release the memory lock going with it in some cases
- Fixed support for STYLE parameter in WMTS
- Fixed unescaped XML characters in capabilities documents
- Exception thrown when calling getCoverageIntersections on a GridSubset
- GeoWebCache complains about unrecognized element gwcConfig on startup

## GeoWebCache 1.5.2 (2014-05-02)

Second maintenance release of GeoWebCache 1.5.x

### Fixes

- Fix a bug in FilePathFilter that prevented truncate tasks from running if the tile layer had a cache for more than one gridset
- Fixed a binary incompatible API change introduced in 1.5.1 by the additing of the abstract method TileLayer.getMetadataURLs(). Made it concrete and overridable by subclasses.
- Fixed config file schema version, was mistakenly set to 1.6.0 while it should be 1.5.0

## GeoWebCache 1.5.1 (2014-01-19)

First maintenance release of GeoWebCache 1.5.x

### Improvements

* Add MetadataURL elements in WMS GetCapabilities if the information is present in the upstream
  server
* Allow all layer types to cascade WMS requests other than GetMap/GetFeatureInfo
  by implementing the ProxyLayer interface
* Initialize default values of TileLayers created by GetCapabilitiesConfiguration.

### Fixes

- Make sure the mandatory Style element is always present in the WMTS capabilities document
- BDB DiskQuota store does not create version.txt

## GeoWebCache 1.5.0 (2013-08-18)

Final 1.5.0 version. (Same as beta)

## GeoWebCache 1.5.0-beta (2013-07-17)

The begining of the first release cycle to be synchronized with GeoTools and GeoServer.

### Improvements

- Configurable GetInfo MIME formats
- New ParameterFilter types can be added
- XStream configuration can be varied between REST and Config file contexts
- REST endpoint for mass truncating layers

### Notable Bug Fixes

- Code clean up, documentation, and revised dependencies

## GeoWebCache 1.4.0 (2013-07-09)

After more than a year without a release and with GeoServer shipping with a
milestone of the GeoWebCache master, we've decided to synchronize releases with
GeoServer and GeoTools once every 6 months starting with GeoWebCache 1.5 to be
released in conjuntion with GeoServer 2.4.  GeoWebCache 1.4 is based on the
milestone GeoServer was using and we are treating its use in GeoServer for
several months as being a successful release candidate.

### Improvements

- Metastore removed
- Ability to create meaningful names for capabilities files
- Allow for new subtypes of ParameterFilter, and other ParameterFilter fixes
- Pluggable URL Mangling
- Disk quota over JDBC
- list layers through REST API
- Documentation improvements

### Notable Bug Fixes

- Fix an XSS vulnerability in OWSExceptions
- fix XSS vulnerability in ExceptionReport
- Force TileBreeder to drain currentPool.
- ArrayIndexOutOfBoundsException when producing WMTS capabilities with layers
  that do cache grids
- Update global quota when a layer or a gridset is removed
- Fixed off by one error when converting between internal and WMTS coordinates
- Many other minor bug fixes

## GeoWebCache 1.3-RC3 (2012-05-07)

### Improvements

- Added documentation on how to manage layers with the REST API.
- Added documentation on how to configure min/max cached zoom levels and pass-through to the backend WMS for the rest of the published zoom levels.
- Avoid reloading the whole configuration (twice) when a layer is added/changed through the REST API.
- Report back tile cache miss/hit, crs, gridset, and bounds as HTTP response headers. E.g.:
 curl -v "http://localhost:8080/geowebcache/service/wms?LAYERS=.....
 < HTTP/1.1 200 OK
 < geowebcache-cache-result: HIT
 < geowebcache-tile-index: [3, 5, 3]
 < geowebcache-tile-bounds: -112.5,22.5,-90.0,45.0
 < geowebcache-gridset: EPSG:4326
 < geowebcache-crs: EPSG:4326
 < Content-Type: image/gif
 < Content-Length: 29083
- Various improvements to REST API to query and kill running tasks:
  * Querying for the status of seed/truncate tasks returns an array sized by the actual number of submitted tasks instead of the thread pool capacity;
  * Querying to /rest/seed.json returns the array of task status for all the layers, but querying to /rest/seed/.json returns only the submitted tasks for that specific layer;
  * The returned array contains both running and pending tasks, with two extra bits of information: the task id and the status (pending, running, finished, or aborted);
  * POST'ing to /rest/seed/ with the kill_all form parameter only kills tasks for that specific layer instead of for all layers;
  * POST'ing to /rest/seed with the kill_all form parameter kills tasks for all layers;
  * It is possible to specify whether to kill only the running tasks (previous behavior), pending tasks, or both running and pending.

### Bug fixes

- JDBC MetaStore can get NullPointerException inside H2 connection pool under concurrency.
- geowebcache_empty.xml template file is schema invalid in case of uncommenting.
- Error computing zoom level when truncating, metastore disabled, and gridset id not like `<XXX_NNN>`.
- Incompatibility in returned GetCapabilities document with WMS 1.1.1 DTD.
- Unable to run GeoWebCache with OpenJDK 6.
- Can't use two GridSets for the same CRS on a single layer.
- GWC_METASTORE_DISABLED parameter sometimes ignored.
- Layers mis-configured after adding a layer through the REST interface.

## GeoWebCache 1.3-RC2 (2011-12-20)

This is the second release candidate of the 1.3 series, bringing a number
of new functionalities and bug fixes.

Thanks to Miles Jordan and Just van den Broecke for the bug reports and patches.
Also a warm welcome to Ian Schneider from OpenGeo to the development team and
a big thanks for his contributions.

### New Functionality

- Support configurable min/max caching, so that only a subset of the served zoom levels gets saved to disk.
- Create template geowebcache.xml config at startup eliminates need to manually create config file from scratch.
- Document seeding and truncating with REST.
- Allow  ESRI aliases for web mercator ( EPSG:102113 or EPSG:102100 ).
- Allow seeding for parameter filters through the UI.
- Show available extra caches (through parameter filters) in the layer demo page.
- Support gathering disk quota stats for parameter filters.
- Allow to rename a layer at runtime.

### Notable bug fixes

- seeding error when using level attribute.
- zoomStart and zoomStop Break GWC Fucntionality.
- GetFeatureInfo FEATURE_COUNT is ignored.
- GEOWEBCACHE_CACHE_DIR cannot be set from environment variable.
- Tile height/width mismatch breaks non GetMap requests.
- GetFeatureInfo bbox is incorrect.
- GeoRSSPollTask: negative HTTP backend timeout due to int overflow.
- WMS GetCapabilities request throws NPE if missing `<serviceContact>`.
- Ignored styles TileSet property in getCapabilities for non default styles.
- REST seed request with GET method may return wrong tile count/total.

### Also

- Replace configuration element name `<keyword>` by `<string>` like used for the rest of the string properties.
- "wmsVersion" layer config property > 1.1.1 is not supported, make it explicit.

## GeoWebCache 1.3-RC1 (2011-10-03)

This is the first release candidate of the 1.3 series.

### New Functionality

- Allow to rename layers at runtime maintaining its cache and diskquota statistics.
- Allow seeding for parameter filters through the UI.
- Support gathering disk quota statistics for multiple parameter filters.
- Start of a FAQ section in the user documentation.

### Bug fixes and improvements

- Incorrect computation of BoundingBox.intersects for single point envelopes.
- Allow service implementations to be proxied by adding default constructors.
- FileBlobStore throws exception if requested to delete a tile range for a layer that has not been cached yet.
- Avoid flooding the logs with exception reports that are expected behaviour.
- GEOWEBCACHE_CACHE_DIR cannot be set from environment variable.
- GetFeatureInfo swaps WIDTH and HEIGHT parameters.
- GeoRSS poll task timeout setting integer overflow.

## GeoWebCache 1.2.6 (2011-04-19)

### Bug fix release

- Prevent stale thread locals when getTile is called with cache miss.
- Use layer's default mime type as FORMAT parameter for GetFeatureInfo, since the provided MimeType is valid only for INFO_FORMAT.
- Fixes to WMTS exception codes, locators and http status codes.
- Send HTTP basc authentication preemtively to backend WMS's to avoid double round-trip when seeding.
- Do not use JAI's crop operation if native JAI is no available and storage format is jpeg, the non native JAI operation is buggy.
- Allow to specify a different tile location than the config file for ArcGIS tiling schemes.

## GeoWebCache 1.2.5 (2011-04-02)

This release comes with a number of bug fixes and improvements (check the full list bellow), remarkably:

- Added an "enabled" property to the layer configuration XML schema, so that it's possible to keep a layer from being listed in the capabilities document or accessed through any of the provided service interfaces, but still being able of seeding it either through the web or the REST interfaces.
- New embedded, high performance storage mechanism for Disk Quota statistics based on the Berkeley DB JE no-SQL database engine.
- Possibility to define a GWC_DISKQUOTA_DISABLED=true environment variable to disable the usage of the disk quota module. Useful for load balanced deployments for the same reasons you need to disable the meta-store. This is a work around until "clustering" is supported for the disk quota storage.
- Improved DiskQuota documentation <https://geowebcache.osgeo.org/docs/current/configuration/diskquotas.html>
- REST API to configure the global disk quota settings <https://geowebcache.osgeo.org/docs/current/rest/diskquota.html>
- Implemented a CQL_FILTER parameter extension for the Google Maps service interface
- Fixed the computation of estimated and remaining seeding time and number of tiles to process reported by the web interface
- Improved the stability of the system by avoiding the unnecessary load of existing tiles into memory when re-seeding
- Seeding and truncating with parameter filters (i.e. for multiple styles or other WMS parameters)
- Failure tolerance control for seeding:  <https://geowebcache.osgeo.org/docs/current/production/index.html#seeding-and-truncating-the-cache>

## GeoWebCache 1.2.4 (2011-01-24)

Since the last official release (1.2.2), the GeoWebCache development of new features and bug
fixes continued, the project sources moved from SVN hosting to GIT[1], the code base was modularized,
and the documentation[2] also improved a lot (thanks to Mike Pumphrey from OpenGeo for the docs).

Thanks also to our oldest contributor, Arne Kepp, for his continued community support, our
newest one Miles Jordan, and Gabriel Roldan for some of the new features since joining the
development team last year.

In this release, besides numerous bug fixes, you'll find three new exciting features:
- the ability to control the maximum size of the cache with the new Disk Quota;
- the ability to serve tiles out of an ArcGIS Server cache directly from GeoWebCache;
- the ability to configure the service metadata for the GetCapabilities document.

[1] <https://github.com/GeoWebCache/geowebcache>
[2] <https://geowebcache.osgeo.org/docs/current>
